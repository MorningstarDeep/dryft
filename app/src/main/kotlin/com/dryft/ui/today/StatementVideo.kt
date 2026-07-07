package com.dryft.ui.today

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Shader
import android.media.Image
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

/**
 * Turns a captured statement card into a short animated MP4 (no external dependency — MediaCodec H.264 +
 * MediaMuxer), so it can be shared to Instagram Stories as a *moving* card: a slow zoom + a diagonal shine
 * sweep. IG Stories accepts video backgrounds (H.264, ≥720×1280, 9:16, ≤20s) — we render 1080×1920 / 5s.
 *
 * ponytail: byte-buffer encode via getInputImage() (stride/pixel-stride aware, so it works on both
 * planar and semi-planar devices). If a specific OEM encoder rejects byte-buffer mode, the caller falls
 * back to the still image — upgrade path is an EGL input-surface encoder.
 */
private const val VW = 1080
private const val VH = 1920
private const val FPS = 30
private const val DURATION_S = 5
private const val BITRATE = 10_000_000

/** Renders [card] into a shareable MP4 and returns its FileProvider Uri, or null if encoding failed. */
fun renderStatementVideo(context: Context, card: Bitmap): Uri? = runCatching {
    yuvSelfCheck() // cheap once-per-export guard on the colour math
    val dir = File(context.cacheDir, "shared").apply { mkdirs() }
    val file = File(dir, "dryft-statement.mp4")
    if (file.exists()) file.delete()

    val format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, VW, VH).apply {
        setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible)
        setInteger(MediaFormat.KEY_BIT_RATE, BITRATE)
        setInteger(MediaFormat.KEY_FRAME_RATE, FPS)
        setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
    }
    val codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
    codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
    codec.start()
    val muxer = MediaMuxer(file.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)

    val info = MediaCodec.BufferInfo()
    val total = FPS * DURATION_S
    var frame = 0
    var trackIndex = -1
    var muxing = false
    var inEos = false
    var outEos = false
    val frameBmp = Bitmap.createBitmap(VW, VH, Bitmap.Config.ARGB_8888)

    while (!outEos) {
        if (!inEos) {
            val inIndex = codec.dequeueInputBuffer(10_000)
            if (inIndex >= 0) {
                if (frame >= total) {
                    codec.queueInputBuffer(inIndex, 0, 0, frame * 1_000_000L / FPS, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                    inEos = true
                } else {
                    drawFrame(frameBmp, card, frame.toFloat() / total)
                    val image = codec.getInputImage(inIndex)!!
                    fillYuv(image, frameBmp)
                    codec.queueInputBuffer(inIndex, 0, VW * VH * 3 / 2, frame * 1_000_000L / FPS, 0)
                    frame++
                }
            }
        }
        val outIndex = codec.dequeueOutputBuffer(info, 10_000)
        when {
            outIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                trackIndex = muxer.addTrack(codec.outputFormat)
                muxer.start()
                muxing = true
            }
            outIndex >= 0 -> {
                if (info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG != 0) info.size = 0 // SPS/PPS already in track
                if (info.size > 0 && muxing) {
                    val out = codec.getOutputBuffer(outIndex)!!
                    out.position(info.offset)
                    out.limit(info.offset + info.size)
                    muxer.writeSampleData(trackIndex, out, info)
                }
                codec.releaseOutputBuffer(outIndex, false)
                if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) outEos = true
            }
        }
    }
    frameBmp.recycle()
    codec.stop(); codec.release()
    muxer.stop(); muxer.release()
    FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}.getOrNull()

/** One frame: the card scaled to COVER the 9:16 frame, with a slow zoom and a diagonal shine sweep. */
private fun drawFrame(dst: Bitmap, card: Bitmap, t: Float) {
    val cv = Canvas(dst)
    cv.drawColor(android.graphics.Color.BLACK)
    val zoom = 1f + 0.06f * t
    // COVER: fill the frame, cropping the overflow (no letterbox).
    val scale = maxOf(VW.toFloat() / card.width, VH.toFloat() / card.height) * zoom
    val drawW = card.width * scale
    val drawH = card.height * scale
    val m = Matrix().apply {
        postScale(scale, scale)
        postTranslate((VW - drawW) / 2f, (VH - drawH) / 2f)
    }
    cv.drawBitmap(card, m, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
    // A soft white diagonal band that crosses the card once over the clip.
    val x = -VW + t * 2.2f * VW
    val shine = Paint().apply {
        shader = LinearGradient(
            x, 0f, x + VW * 0.55f, VH.toFloat(),
            intArrayOf(0x00FFFFFF, 0x22FFFFFF, 0x00FFFFFF), floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP,
        )
    }
    cv.drawRect(0f, 0f, VW.toFloat(), VH.toFloat(), shine)
}

/** ARGB bitmap → the codec's YUV420 input Image, honouring each plane's row/pixel stride (BT.601). */
private fun fillYuv(image: Image, bmp: Bitmap) {
    val w = image.width
    val h = image.height
    val argb = IntArray(w * h)
    bmp.getPixels(argb, 0, w, 0, 0, w, h)
    val yP = image.planes[0]; val uP = image.planes[1]; val vP = image.planes[2]
    val yBuf = yP.buffer; val uBuf = uP.buffer; val vBuf = vP.buffer
    val yRow = yP.rowStride; val uRow = uP.rowStride; val vRow = vP.rowStride
    val uPix = uP.pixelStride; val vPix = vP.pixelStride
    for (j in 0 until h) {
        val yLine = j * yRow
        val row = j * w
        for (i in 0 until w) {
            val c = argb[row + i]
            val r = (c shr 16) and 0xFF; val g = (c shr 8) and 0xFF; val b = c and 0xFF
            yBuf.put(yLine + i, (((66 * r + 129 * g + 25 * b + 128) shr 8) + 16).coerceIn(0, 255).toByte())
            if (j and 1 == 0 && i and 1 == 0) {
                val u = ((-38 * r - 74 * g + 112 * b + 128) shr 8) + 128
                val v = ((112 * r - 94 * g - 18 * b + 128) shr 8) + 128
                uBuf.put((j / 2) * uRow + (i / 2) * uPix, u.coerceIn(0, 255).toByte())
                vBuf.put((j / 2) * vRow + (i / 2) * vPix, v.coerceIn(0, 255).toByte())
            }
        }
    }
}

/** ponytail self-check (debug only): BT.601 primaries land on their known luma/chroma values. */
private fun yuvSelfCheck() {
    fun y(r: Int, g: Int, b: Int) = ((66 * r + 129 * g + 25 * b + 128) shr 8) + 16
    check(y(0, 0, 0) == 16) { "black luma" }
    check(y(255, 255, 255) == 235) { "white luma" }
    check(y(0, 255, 0) in 144..146) { "green luma" }
}
