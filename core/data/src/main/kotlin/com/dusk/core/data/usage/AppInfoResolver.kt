package com.dusk.core.data.usage

import android.content.pm.PackageManager
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import java.util.concurrent.ConcurrentHashMap

/**
 * A resolved app: display label + a Compose-loadable icon (null when unavailable / uninstalled).
 * [installed] is false when the package no longer resolves — the app was uninstalled, but its usage
 * still counts toward today, so the UI keeps showing it and badges it as uninstalled.
 */
data class AppInfo(
    val packageName: String,
    val label: String,
    val icon: ImageBitmap?,
    val installed: Boolean = true,
)

/** UI depends on this abstraction, not the PackageManager. */
interface AppInfoResolver {
    fun resolve(packageName: String): AppInfo
}

/**
 * Caches resolutions in memory (icons are expensive to rasterize — do it once). The loader is injected
 * so the cache logic is JVM-unit-testable without a real PackageManager.
 *
 * ponytail: in-memory (not disk) cache — add a disk layer only if cold-start icon loads visibly lag.
 */
class CachingAppInfoResolver(
    private val loader: (String) -> AppInfo,
) : AppInfoResolver {
    private val cache = ConcurrentHashMap<String, AppInfo>()
    override fun resolve(packageName: String): AppInfo =
        cache.getOrPut(packageName) { loader(packageName) }
}

/** Graceful label when a package can't be resolved (uninstalled, Sleep/Offline pseudo-holdings, …). */
fun fallbackLabel(packageName: String): String =
    packageName.substringAfterLast('.').replaceFirstChar { it.uppercase() }

/** The real loader: reads label + icon from [pm]; falls back gracefully if the package is gone. */
fun loadAppInfoFromPackageManager(pm: PackageManager, packageName: String): AppInfo =
    try {
        @Suppress("DEPRECATION") // int-flags overload is fine on all API levels we target
        val ai = pm.getApplicationInfo(packageName, 0)
        val label = pm.getApplicationLabel(ai).toString()
        val icon = runCatching { pm.getApplicationIcon(ai).toBitmap(96, 96).asImageBitmap() }.getOrNull()
        AppInfo(packageName, label, icon)
    } catch (_: PackageManager.NameNotFoundException) {
        // Package is gone (uninstalled) — keep the usage, flag it so the UI can badge it.
        AppInfo(packageName, fallbackLabel(packageName), null, installed = false)
    }
