package com.dusk.ui.today

import android.content.Context
import android.content.Intent
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dusk.core.data.usage.AppInfoResolver
import com.dusk.core.data.usage.UsageAccess
import com.dusk.core.domain.model.BucketKind
import com.dusk.core.domain.model.DayBucket
import com.dusk.core.domain.model.DayLedger
import com.dusk.core.domain.repo.LedgerRepository
import com.dusk.core.domain.repo.SettingsRepository
import com.dusk.core.domain.time.Clock
import com.dusk.core.domain.time.DayBoundaries.Companion.MILLIS_PER_DAY
import com.dusk.core.domain.model.SleepWindow
import com.dusk.core.domain.today.Category
import com.dusk.core.domain.today.DayPart
import com.dusk.core.domain.today.atAGlance
import com.dusk.core.domain.today.busiestHour
import com.dusk.core.domain.today.humanBracket
import com.dusk.core.domain.today.sessionStats
import com.dusk.core.domain.today.topAppsPerCategory
import com.dusk.core.domain.today.todayHoldings
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.util.Calendar
import javax.inject.Inject

/** A holding row ready to render — label + icon resolved off the main thread. */
data class Holding(
    val key: String,
    val label: String,
    val icon: ImageBitmap?,
    val kind: BucketKind,
    val seconds: Long,
    val isTop: Boolean,
    val installed: Boolean = true, // false when the app was uninstalled — usage still shown, badged
    val brandColorArgb: Int? = null, // dominant colour of the app icon, for the "top app" card
    val openMinutes: List<Int> = emptyList(), // when exactly it was opened (transactions dropdown)
)

/** The at-a-glance footer, labels resolved. */
data class GlanceUi(
    val biggestPurchaseLabel: String?,
    val biggestPurchaseSeconds: Long,
    val pickups: Int,
    val quickChecks: Int,
    val longestSessionLabel: String?,
    val longestSessionSeconds: Long,
)

/** The day's rhythm — first/last real-app open, the busiest hour, the 24h activity tape. */
data class RhythmUi(
    val firstLabel: String?,
    val firstIcon: ImageBitmap?,
    val firstClock: String?,
    val firstMinute: Int?, // minute-of-day of the first open (tints its clock in that hour's colour)
    val lastLabel: String?,
    val lastClock: String?,
    val busiestHour: Int?, // 0..23
    val busiestSeconds: Long,
    val hourly: List<Long>,
) {
    companion object { val EMPTY = RhythmUi(null, null, null, null, null, null, null, 0, emptyList()) }
}

/** Session figures (real apps only): how many sits, the average sit, and the single longest. */
data class SessionsUi(
    val sessions: Int,
    val averageSeconds: Long,
    val longestLabel: String?,
    val longestIcon: ImageBitmap?,
    val longestBrandArgb: Int?,
    val longestSeconds: Long,
) {
    companion object { val EMPTY = SessionsUi(0, 0, null, null, null, 0) }
}

/** Today's two registers + the doorway between them (the nightly seal). */
enum class TodayMode { DAY, SEALING, NIGHT }

/** An app inside a category card: label + icon + time. */
data class CatApp(val label: String, val icon: ImageBitmap?, val seconds: Long)

/** One chapter of the day's story — all four always exist; [started] = its window has begun. */
data class ChapterUi(
    val label: String,
    val seconds: Long,
    val topLabel: String?,
    val topIcon: ImageBitmap?,
    val topSeconds: Long,
    val started: Boolean = true,
)

/** One category: its total + its top apps (resolved), for the WHERE IT WENT category cards. */
data class CategoryRowUi(
    val category: Category,
    val seconds: Long,
    val topApps: List<CatApp>,
)

/** A rotating bench fact — at most one joins the statement per night (rarity keeps the edit fresh). */
data class BenchFact(val label: String, val figure: String, val sentence: String)

/** The day-facts (docs/plans/2026-07-05-day-facts-catalog.md), resolved and ready to narrate. */
data class FactsUi(
    val wakeToTouchMin: Int?,
    val doormanLabel: String?,
    val doormanIcon: ImageBitmap?,
    val doormanCount: Int,
    val doormanUnlocks: Int,
    val boomerangLabel: String?,
    val boomerangIcon: ImageBitmap?,
    val boomerangCount: Int,
    val nightcapDurSec: Long,
    val pulseAvgSec: Long,
    val pulseFastestSec: Long,
    val pickupMinutes: List<Int>,
    val escalations: Int,
    val orbitPct: Int,
    val orbitTop2: String?,
    val windowShoppers: Int,
    val untouchableHour: Int?,
    val yearDays: Int,
    val medianSitSec: Long,
    val bestBreakStartMin: Int?,
    val sleepStartMin: Int,
    val sleepEndMin: Int,
    /** When the last session actually ENDED — the day's true sign-off. */
    val dayEndClock: String?,
    /** The sign-off crossed midnight — the day bled into the next one. */
    val dayEndBled: Boolean,
    /** First usage was already running AT midnight — the day started where yesterday ended. */
    val startedAtMidnight: Boolean,
    val bench: BenchFact?,
) {
    companion object {
        val EMPTY = FactsUi(
            null, null, null, 0, 0, null, null, 0, 0, 0, 0,
            emptyList(), 0, 0, null, 0, null, 0, 0, null, 1380, 420, null, false, false, null,
        )
    }
}

/**
 * The slow-changing content (holdings, footer, name…). Deliberately excludes the per-second countdown —
 * that lives in [TodayViewModel.remainingSeconds] so the ticking odometer recomposes alone and the rest
 * of the screen stays still (the fix for the periodic full-screen flash — Android state-hoisting guidance).
 */
data class TodayContent(
    val granted: Boolean,
    val spentSeconds: Long,
    val holdings: List<Holding>,
    val glance: GlanceUi,
    val isFirstDay: Boolean,
    val loaded: Boolean,
    val dayStartMs: Long,
    val userName: String,
    val categories: List<CategoryRowUi>,
    val homeSeconds: Long,
    /** Non-launchable usage (share sheet, Play services, OEM tools) — one expandable ledger group. */
    val misc: List<Holding>,
    val rhythm: RhythmUi,
    val sessions: SessionsUi,
    // The day-story beats:
    val chapters: List<ChapterUi>,
    val bestBreakClock: String?,
    val bestBreakSeconds: Long,
    val switches: Int,
    val awakePct: Int, // spent ÷ awake, percent
    val facts: FactsUi,
)

/**
 * Everything that changes only on a ledger refresh — icon resolution happens here, never per tick.
 * Deliberately excludes the ledger's ever-incrementing `elapsedSeconds` so two refreshes over an
 * unchanged usage window compare **equal** and [distinctUntilChanged] suppresses the re-render.
 */
private data class Snapshot(
    val loaded: Boolean,
    val dayStartMs: Long,
    val holdings: List<Holding>,
    val glance: GlanceUi,
    val spentSeconds: Long,
    val categories: List<CategoryRowUi>,
    val homeSeconds: Long,
    val misc: List<Holding>,
    val rhythm: RhythmUi,
    val sessions: SessionsUi,
    val chapters: List<ChapterUi>,
    val bestBreakClock: String?,
    val bestBreakSeconds: Long,
    val switches: Int,
    val awakePct: Int,
    val facts: FactsUi,
) {
    companion object {
        val EMPTY = Snapshot(
            false, 0L, emptyList(), GlanceUi(null, 0, 0, 0, null, 0), 0, emptyList(), 0, emptyList(),
            RhythmUi.EMPTY, SessionsUi.EMPTY, emptyList(), null, 0, 0, 0, FactsUi.EMPTY,
        )
    }
}

/**
 * Today's live state (design-spec §4). The countdown is **clock-only** (ticks every second, shows
 * instantly before the ledger loads); holdings/footer come from the self-healing ledger, refreshed on
 * resume and every ~15s while the screen is subscribed (ADR-0009 — no service; the loop dies with the
 * screen). Icon/label resolution runs off the main thread so per-second ticks stay cheap.
 */
@HiltViewModel
class TodayViewModel @Inject constructor(
    @param:ApplicationContext private val app: Context,
    private val repo: LedgerRepository,
    private val clock: Clock,
    private val resolver: AppInfoResolver,
    private val settings: SettingsRepository,
) : ViewModel() {

    private val granted = MutableStateFlow(UsageAccess.isGranted(app))

    private val installMs: Long = runCatching {
        app.packageManager.getPackageInfo(app.packageName, 0).firstInstallTime
    }.getOrDefault(0L)

    // Home/launcher packages (usually one, sometimes a few OEM variants) — relabeled, not shown by name.
    private val launcherPkgs: Set<String> = runCatching {
        val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        app.packageManager.queryIntentActivities(home, 0).map { it.activityInfo.packageName }.toSet()
    }.getOrDefault(emptySet())

    // Apps a user can actually open (they have a launcher icon). Usage from anything else — share sheet,
    // Play services surfaces, OEM "app manager" — is real screen time but not a merchant the user chose:
    // it groups under "Miscellaneous" in the ledger (tap to expand).
    private val launchablePkgs: Set<String> = runCatching {
        val main = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        app.packageManager.queryIntentActivities(main, 0).map { it.activityInfo.packageName }.toSet()
    }.getOrDefault(emptySet())

    // Subscription-bound periodic refresh: only alive while Today is collected (frugal, foreground-only).
    private val autoRefresh = flow {
        while (true) {
            if (granted.value) runCatching { repo.refreshToday() }
            emit(Unit)
            delay(30_000)
        }
    }.flowOn(Dispatchers.IO)

    private val snapshot = repo.todayLedger()
        .map { buildSnapshot(it) }
        .distinctUntilChanged() // unchanged usage → no re-emit → no periodic re-render
        .flowOn(Dispatchers.Default)

    /** Slow-changing content — recomposes only on real change (icons resolved off-main, deduped). */
    val content: StateFlow<TodayContent> =
        combine(snapshot, granted, settings.userName, autoRefresh) { snap, isGranted, name, _ ->
            TodayContent(
                granted = isGranted,
                spentSeconds = snap.spentSeconds,
                holdings = snap.holdings,
                glance = snap.glance,
                isFirstDay = snap.loaded && installMs >= snap.dayStartMs,
                loaded = snap.loaded,
                dayStartMs = snap.dayStartMs,
                userName = name,
                categories = snap.categories,
                homeSeconds = snap.homeSeconds,
                misc = snap.misc,
                rhythm = snap.rhythm,
                sessions = snap.sessions,
                chapters = snap.chapters,
                bestBreakClock = snap.bestBreakClock,
                bestBreakSeconds = snap.bestBreakSeconds,
                switches = snap.switches,
                awakePct = snap.awakePct,
                facts = snap.facts,
            )
        }.distinctUntilChanged().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            TodayContent(
                granted.value, 0, emptyList(), Snapshot.EMPTY.glance, false, false, 0L, "",
                emptyList(), 0, emptyList(), RhythmUi.EMPTY, SessionsUi.EMPTY, emptyList(), null, 0, 0, 0,
                FactsUi.EMPTY,
            ),
        )

    /** Seconds left in the local day (clock-derived) — a calm, non-ticking figure, refreshed with content. */
    fun remainingSecondsNow(dayStartMs: Long, loaded: Boolean): Long {
        val now = clock.nowMs()
        val dayStart = if (loaded) dayStartMs else localDayStartMs(now)
        return ((dayStart + MILLIS_PER_DAY - now) / 1000L).coerceAtLeast(0L)
    }

    // ——— The nightly seal (design-direction-2026-07-seal): Day → Sealing (once) → Night ———

    private val minuteTick = flow { while (true) { emit(Unit); delay(60_000) } }

    /** Current minute-of-day, minute resolution — drives the mode flip and the teaser countdown. */
    val minuteOfDay: StateFlow<Int> =
        minuteTick.map { LocalTime.now().let { t -> t.hour * 60 + t.minute } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LocalTime.now().let { it.hour * 60 + it.minute })

    // Dev preview (Profile → Developer): walk the seal + statement now, WITHOUT consuming the real one.
    private val preview = MutableStateFlow(false)
    private val previewSealed = MutableStateFlow(false)

    // The ritual NEVER auto-plays (founder): at 23:00 the teaser ARMS; tapping it requests the seal.
    private val sealRequested = MutableStateFlow(false)

    // The statement is a place you can LEAVE (founder): closing it returns to the live day view;
    // the teaser then reads "sealed — read it again" and reopens without replaying the ritual.
    private val statementOpen = MutableStateFlow(true)

    // The first view after the seal plays as a full-screen STORY (Spotify-Wrapped style); it then drops
    // into the scroll. A replay button re-launches it. This flag = "auto-play the story now" (set by the
    // seal reveal, cleared when the story finishes).
    private val playStory = MutableStateFlow(false)
    val storyPlaying: StateFlow<Boolean> = playStory

    /** The story finished (or was skipped) — fall through to the scroll statement. */
    fun storyDone() {
        playStory.value = false
    }

    fun setPreview(active: Boolean) {
        preview.value = active
        if (!active) previewSealed.value = false // next preview replays the ritual
    }

    /** The teaser was tapped — open the statement (the ritual plays only the first time). */
    fun openSeal() {
        sealRequested.value = true
        statementOpen.value = true
    }

    /** "Back to the day" from inside the statement — also drops the dev preview so the exit works there. */
    fun closeStatement() {
        statementOpen.value = false
        preview.value = false
        previewSealed.value = false
    }

    /** True once today's seal has been pressed — drives the teaser's "read it again" state. */
    val sealedToday: StateFlow<Boolean> =
        combine(content, settings.lastSealDay) { c, sealDay ->
            val dayStart = if (c.loaded) c.dayStartMs else localDayStartMs(clock.nowMs())
            sealDay == dayStart
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    private data class SealFlags(val preview: Boolean, val previewSealed: Boolean, val requested: Boolean, val open: Boolean)

    private val sealFlags =
        combine(preview, previewSealed, sealRequested, statementOpen) { p, ps, r, o -> SealFlags(p, ps, r, o) }

    /** Day = lean live view (teaser arms at the reveal minute) · Sealing = ritual (tap-invited) · Night = statement. */
    val mode: StateFlow<TodayMode> =
        combine(content, settings.lastSealDay, minuteOfDay, sealFlags, settings.sealMinute) { c, sealDay, minute, f, sealMin ->
            when {
                f.preview -> if (f.previewSealed) TodayMode.NIGHT else TodayMode.SEALING
                minute < sealMin -> TodayMode.DAY
                else -> {
                    val dayStart = if (c.loaded) c.dayStartMs else localDayStartMs(clock.nowMs())
                    when {
                        sealDay == dayStart -> if (f.open) TodayMode.NIGHT else TodayMode.DAY
                        f.requested -> TodayMode.SEALING
                        else -> TodayMode.DAY // armed — waits for the tap, never yanks
                    }
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TodayMode.DAY)

    /** The small-hours window (00:00–04:00): the day the user just lived is still "today", so the Today tab
     *  shows yesterday's sealed statement rather than a near-empty fresh day. Dev preview overrides it. */
    val smallHours: StateFlow<Boolean> =
        combine(minuteOfDay, preview) { m, p -> !p && m < SMALL_HOURS_END }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    /** The user-chosen reveal minute (drives the teaser copy + the day→night flip). */
    val sealMinute: StateFlow<Int> =
        settings.sealMinute.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SEAL_MINUTE)

    /** The ritual finished (or was skipped). Real seal persists; a preview seal only lasts the session. */
    fun sealDone() {
        playStory.value = true // the seal reveal → the first view auto-plays as the full-screen story
        if (preview.value) {
            previewSealed.value = true
            return
        }
        sealRequested.value = false
        statementOpen.value = true
        val dayStart = content.value.dayStartMs.takeIf { it > 0 } ?: localDayStartMs(clock.nowMs())
        viewModelScope.launch { settings.setLastSealDay(dayStart) }
    }

    /** Re-query + rebuild yesterday from UsageStats — heals a frozen past-day statement (the Gemini-0s fix). */
    fun healYesterday() {
        val yStart = localDayStartMs(clock.nowMs()) - 86_400_000L
        viewModelScope.launch(Dispatchers.IO) { runCatching { repo.refreshDay(yStart) } }
    }

    /** Yesterday's sealed statement — same mapper, yesterday's ledger (available all day, ADR-0013). */
    val yesterdayContent: StateFlow<TodayContent> = run {
        val yStart = localDayStartMs(clock.nowMs()) - 86_400_000L
        combine(
            repo.ledger(yStart).map { buildSnapshot(it) }.flowOn(Dispatchers.Default),
            settings.userName,
        ) { snap, name ->
            TodayContent(
                granted = true, spentSeconds = snap.spentSeconds, holdings = snap.holdings,
                glance = snap.glance, isFirstDay = false,
                loaded = snap.loaded && snap.spentSeconds > 0,
                dayStartMs = yStart, userName = name, categories = snap.categories,
                homeSeconds = snap.homeSeconds, misc = snap.misc, rhythm = snap.rhythm,
                sessions = snap.sessions, chapters = snap.chapters,
                bestBreakClock = snap.bestBreakClock, bestBreakSeconds = snap.bestBreakSeconds,
                switches = snap.switches, awakePct = snap.awakePct, facts = snap.facts,
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            TodayContent(
                true, 0, emptyList(), Snapshot.EMPTY.glance, false, false, 0L, "",
                emptyList(), 0, emptyList(), RhythmUi.EMPTY, SessionsUi.EMPTY, emptyList(), null, 0, 0, 0,
                FactsUi.EMPTY,
            ),
        )
    }

    private val sleepWindowState =
        settings.sleepWindow.stateIn(viewModelScope, SharingStarted.Eagerly, SleepWindow(1380, 420))

    private fun sleepWindowEndMinute(): Int = sleepWindowState.value.endMinute

    /** The rotating bench: at most ONE of these joins the statement per night (rarity — blueprint). */
    private fun benchFact(ledger: DayLedger, wakeHour: Int?): BenchFact? {
        val candidates = buildList {
            val morning = ledger.parts.firstOrNull { it.part == DayPart.MORNING }?.seconds ?: 0
            val evening = (ledger.parts.firstOrNull { it.part == DayPart.EVENING }?.seconds ?: 0) +
                (ledger.parts.firstOrNull { it.part == DayPart.NIGHT }?.seconds ?: 0)
            if (morning >= 300 && evening >= 300) {
                val ratio = evening.toFloat() / morning
                if (ratio >= 1.5f) {
                    add(BenchFact("AFTER DARK", "%.1f×".format(ratio), "after 5 pm you spent %.1f× your morning".format(ratio)))
                } else if (ratio <= 0.67f) {
                    add(BenchFact("MORNING PERSON", "%.1f×".format(1 / ratio), "your morning outspent the whole evening, %.1f to 1".format(1 / ratio)))
                }
            }
            ledger.loyalty?.let { l ->
                if (l.runLength >= 3) {
                    add(BenchFact("LOYALTY STREAK", "${l.runLength}", "${resolver.resolve(l.pkg).label} held you for ${l.runLength} sittings in a row"))
                }
            }
            if (wakeHour != null) {
                val firstHour = ledger.hourlySeconds.getOrElse(wakeHour) { 0L }
                if (firstHour >= 300) {
                    add(BenchFact("THE FIRST HOUR", humanBracket(firstHour), "your first waking hour: ${humanBracket(firstHour)} phone, ${humanBracket(3600 - firstHour)} world"))
                }
            }
            if (ledger.screenStreakSec >= 45 * 60) {
                add(BenchFact("THE MARATHON", humanBracket(ledger.screenStreakSec), "${humanBracket(ledger.screenStreakSec)} without the screen once going dark"))
            }
        }
        if (candidates.isEmpty()) return null
        return candidates[((ledger.dayStartMs / 86_400_000L) % candidates.size).toInt()]
    }

    companion object {
        /** Default reveal time — 23:00 local (design seal §5.1). Now user-settable via SettingsRepository. */
        const val SEAL_MINUTE = 23 * 60

        /** Before this minute (04:00), the just-lived day is still "today" — the small-hours window shows
         *  yesterday's sealed statement instead of a near-empty fresh day (ADR-0013 tail). */
        const val SMALL_HOURS_END = 4 * 60
    }

    private var lastGreeting: String? = null
    private val greetingRoll = MutableStateFlow(0L)

    /**
     * A witty, always-personalised greeting. It changes **only when the app comes to the foreground**
     * ([rollGreeting], driven by ProcessLifecycleOwner) — never on tab switches, scrolling, or ticks — and
     * uses the latest name as it loads. Never the same line twice in a row.
     */
    val greeting: StateFlow<String> =
        combine(greetingRoll, settings.userName) { roll, name ->
            if (roll == 0L) ""
            else pickGreeting(LocalTime.now().hour, content.value.spentSeconds, name.trim(), exclude = lastGreeting)
                .also { lastGreeting = it }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

    /** Called when the app enters the foreground — rolls a fresh greeting (kept out of the per-resume path). */
    fun rollGreeting() {
        greetingRoll.value++
    }

    /** Re-check permission (e.g. returning from Settings) and self-heal today's ledger. Called on resume. */
    fun refresh() {
        granted.value = UsageAccess.isGranted(app)
        if (granted.value) {
            viewModelScope.launch(Dispatchers.IO) { runCatching { repo.refreshToday() } }
        }
    }

    private fun isSystemPkg(pkg: String?): Boolean =
        pkg != null && (pkg in launcherPkgs || pkg == "com.android.systemui" || pkg.endsWith(".systemui"))

    /** Average the icon's opaque, non-greyscale pixels → the app's "brand" colour (off-main; cheap). */
    private fun dominantColorArgb(bmp: ImageBitmap?): Int? {
        if (bmp == null) return null
        return runCatching {
            val buf = IntArray(bmp.width * bmp.height)
            bmp.readPixels(buf)
            var r = 0L; var g = 0L; var b = 0L; var n = 0L
            for (p in buf) {
                if (((p ushr 24) and 0xFF) < 128) continue // transparent
                val rr = (p ushr 16) and 0xFF; val gg = (p ushr 8) and 0xFF; val bb = p and 0xFF
                val mx = maxOf(rr, gg, bb); val mn = minOf(rr, gg, bb)
                if (mx - mn < 24 && (mx > 225 || mx < 45)) continue // skip near-white/near-black greys
                r += rr; g += gg; b += bb; n++
            }
            if (n == 0L) return@runCatching null
            (0xFF shl 24) or (((r / n).toInt()) shl 16) or (((g / n).toInt()) shl 8) or ((b / n).toInt())
        }.getOrNull()
    }

    private fun buildSnapshot(ledger: DayLedger): Snapshot {
        // Home screen + System UI are not "apps" (product-spec §3) — keep them out of the ledger, the
        // cards, and the spent-time total. This is the main reason Dusk read higher than Digital Wellbeing.
        val allHoldings = todayHoldings(ledger)
        val ordered = allHoldings.filterNot { it.kind == BucketKind.APP && isSystemPkg(it.key) }
        val homeSeconds = allHoldings.filter { it.kind == BucketKind.APP && it.key in launcherPkgs }.sumOf { it.seconds }
        // Real merchants (launchable apps) vs "Miscellaneous" (share sheet, Play services, OEM tools…).
        // An uninstalled-but-still-used app is kept as its own (badged) row, not buried in Miscellaneous.
        val (main, miscBuckets) = ordered.partition { b ->
            b.kind != BucketKind.APP || b.key == null || b.key in launchablePkgs ||
                (b.key?.let { !resolver.resolve(it).installed } ?: false)
        }
        fun toHolding(b: DayBucket, isTop: Boolean): Holding {
            val (label, icon, installed) = resolveHolding(b)
            return Holding(
                key = b.key ?: b.kind.name.lowercase(),
                label = label,
                icon = icon,
                kind = b.kind,
                seconds = b.seconds,
                isTop = isTop,
                installed = installed,
                brandColorArgb = if (b.kind == BucketKind.APP) dominantColorArgb(icon) else null,
                openMinutes = ledger.merchants.firstOrNull { it.pkg == b.key }?.openMinutes ?: emptyList(),
            )
        }
        val holdings = main.mapIndexed { i, b -> toHolding(b, isTop = i == 0 && b.seconds > 0) }
        val misc = miscBuckets.map { toHolding(it, isTop = false) }
        val g = atAGlance(ledger)
        val glance = GlanceUi(
            biggestPurchaseLabel = g.biggestPurchaseKey?.let { resolver.resolve(it).label },
            biggestPurchaseSeconds = g.biggestPurchaseSeconds,
            pickups = g.pickups,
            quickChecks = g.quickChecks,
            longestSessionLabel = g.longestSessionKey?.let { resolver.resolve(it).label },
            longestSessionSeconds = g.longestSessionSeconds,
        )
        val spent = ordered.filter { it.kind == BucketKind.APP }.sumOf { it.seconds } // apps only (no home/system)
        val appPairs = ordered.filter { it.kind == BucketKind.APP }.mapNotNull { b -> b.key?.let { it to b.seconds } }
        // WHERE IT WENT: each category + its top apps fully resolved (label + icon) for the category cards.
        val categories = topAppsPerCategory(appPairs, topN = 3).map { (tally, apps) ->
            CategoryRowUi(
                tally.category,
                tally.seconds,
                apps.map { (pkg, sec) -> resolver.resolve(pkg).let { CatApp(it.label, it.icon, sec) } },
            )
        }
        // THE DAY'S RHYTHM: first/last real-app open + the 24h activity tape.
        val rhythm = RhythmUi(
            firstLabel = ledger.firstOpen?.pkg?.let { resolver.resolve(it).label },
            firstIcon = ledger.firstOpen?.pkg?.let { resolver.resolve(it).icon },
            firstClock = ledger.firstOpen?.timestampMs?.let(::clockLabel),
            firstMinute = ledger.firstOpen?.timestampMs?.let { ms ->
                java.time.Instant.ofEpochMilli(ms).atZone(java.time.ZoneId.systemDefault())
                    .toLocalTime().let { it.hour * 60 + it.minute }
            },
            lastLabel = ledger.lastOpen?.pkg?.let { resolver.resolve(it).label },
            lastClock = ledger.lastOpen?.timestampMs?.let(::clockLabel),
            busiestHour = busiestHour(ledger.hourlySeconds),
            busiestSeconds = ledger.hourlySeconds.maxOrNull() ?: 0,
            hourly = ledger.hourlySeconds,
        )
        // SESSIONS over real, launchable apps only (a Play-services "session" isn't a sit-down).
        val stats = sessionStats(
            ledger.copy(merchants = ledger.merchants.filter { it.pkg in launchablePkgs && !isSystemPkg(it.pkg) }),
        )
        val sessions = SessionsUi(
            sessions = stats.sessions,
            averageSeconds = stats.averageSeconds,
            longestLabel = stats.longestPkg?.let { resolver.resolve(it).label },
            longestIcon = stats.longestPkg?.let { resolver.resolve(it).icon },
            longestBrandArgb = stats.longestPkg?.let { pkg -> holdings.firstOrNull { it.key == pkg }?.brandColorArgb },
            longestSeconds = stats.longestSeconds,
        )
        // The day-story: ALL FOUR chapters always (founder) — upcoming ones read "still unwritten".
        val isToday = ledger.dayStartMs == localDayStartMs(clock.nowMs())
        val hourNow = LocalTime.now().hour
        fun windowStarted(label: String): Boolean = !isToday || when (label) {
            "Small hours" -> true // its window is the day's start; always past
            "Morning" -> hourNow >= 5
            "Afternoon" -> hourNow >= 12
            "Evening" -> hourNow >= 17
            else -> hourNow >= 21
        }
        val chapters = ledger.parts.map { p ->
            val info = p.topPkg?.let { resolver.resolve(it) }
            ChapterUi(
                p.part.label, p.seconds, info?.label, info?.icon, p.topSeconds,
                started = windowStarted(p.part.label) || p.seconds > 0,
            )
        }
        val sleepSec = ledger.buckets.firstOrNull { it.kind == BucketKind.SLEEP }?.seconds ?: 0
        val awake = (ledger.elapsedSeconds - sleepSec).coerceAtLeast(1)

        // ——— The day-facts (blueprint) ———
        val realMerchants = ledger.merchants.filter { it.pkg in launchablePkgs && !isSystemPkg(it.pkg) }
        val boomerang = realMerchants.maxByOrNull { it.sessionCount }?.takeIf { it.sessionCount >= 3 }
        val mainApps = holdings.filter { it.kind == BucketKind.APP } // resolved: label + seconds
        val top2 = mainApps.take(2)
        val orbitPct = if (spent > 0 && top2.size == 2) ((top2.sumOf { it.seconds }) * 100 / spent).toInt() else 0
        val wakeHour = ledger.firstOpen?.let { ((it.timestampMs - ledger.dayStartMs) / 3_600_000L).toInt() }
        // For a past day (yesterday's statement) the whole 24h counts; for today, only hours so far.
        val nowHour = if (ledger.dayStartMs == localDayStartMs(clock.nowMs())) LocalTime.now().hour else 24
        val untouchable = if (wakeHour != null && nowHour - wakeHour >= 4) {
            (wakeHour + 1 until nowHour).firstOrNull { h -> ledger.hourlySeconds.getOrElse(h) { 1L } == 0L }
        } else null
        val bench = benchFact(ledger, wakeHour)
        val facts = FactsUi(
            wakeToTouchMin = rhythm.firstMinute?.let { fm ->
                (fm - sleepWindowEndMinute()).takeIf { it in 0..600 && fm != 0 } // a midnight bleed isn't a wake
            },
            doormanLabel = ledger.doorman?.pkg?.let { resolver.resolve(it).label },
            doormanIcon = ledger.doorman?.pkg?.let { resolver.resolve(it).icon },
            doormanCount = ledger.doorman?.count ?: 0,
            doormanUnlocks = ledger.doorman?.unlocksMatched ?: 0,
            boomerangLabel = boomerang?.pkg?.let { resolver.resolve(it).label },
            boomerangIcon = boomerang?.pkg?.let { resolver.resolve(it).icon },
            boomerangCount = boomerang?.sessionCount ?: 0,
            nightcapDurSec = ledger.lastOpenDurSec,
            pulseAvgSec = ledger.pulse?.averageGapSeconds ?: 0,
            pulseFastestSec = ledger.pulse?.fastestRepickupSeconds ?: 0,
            pickupMinutes = ledger.pickupMinutes,
            escalations = ledger.escalations,
            orbitPct = orbitPct,
            orbitTop2 = top2.takeIf { it.size == 2 }?.joinToString(" + ") { it.label },
            windowShoppers = mainApps.count { it.seconds in 1..59 },
            untouchableHour = untouchable,
            yearDays = ((spent * 365) / 86_400L).toInt(),
            medianSitSec = ledger.medianSitSec,
            bestBreakStartMin = ledger.bestBreak?.startMs?.let { ((it - ledger.dayStartMs) / 60_000L).toInt().coerceIn(0, 1439) },
            sleepStartMin = sleepWindowState.value.startMinute,
            sleepEndMin = sleepWindowState.value.endMinute,
            dayEndClock = ledger.lastOpen?.let { clockLabel(it.timestampMs + ledger.lastOpenDurSec * 1000) },
            dayEndBled = ledger.lastOpen?.let {
                it.timestampMs + ledger.lastOpenDurSec * 1000 > ledger.dayStartMs + 86_400_000L
            } ?: false,
            startedAtMidnight = rhythm.firstMinute == 0,
            bench = bench,
        )
        return Snapshot(
            loaded = true, dayStartMs = ledger.dayStartMs, holdings = holdings, glance = glance,
            spentSeconds = spent, categories = categories, homeSeconds = homeSeconds, misc = misc,
            rhythm = rhythm, sessions = sessions,
            chapters = chapters,
            bestBreakClock = ledger.bestBreak?.startMs?.let(::clockLabel),
            bestBreakSeconds = ledger.bestBreak?.seconds ?: 0,
            switches = ledger.rapidSwitches,
            awakePct = (spent * 100 / awake).toInt().coerceIn(0, 100),
            facts = facts,
        )
    }

    private fun resolveHolding(b: DayBucket): Triple<String, ImageBitmap?, Boolean> = when (b.kind) {
        BucketKind.APP -> {
            val pkg = b.key
            when {
                pkg == null -> Triple("App", null, true)
                // Launcher / system UI aren't merchants (product-spec §3) — plain, honest names.
                pkg in launcherPkgs -> Triple("Home screen", null, true)
                pkg == "com.android.systemui" || pkg.endsWith(".systemui") -> Triple("System", null, true)
                else -> resolver.resolve(pkg).let { Triple(it.label, it.icon, it.installed) }
            }
        }
        BucketKind.SLEEP -> Triple("Sleep", null, true)
        BucketKind.OFFLINE -> Triple("Offline", null, true)
    }

    /** Epoch ms → local "7:12 am" style clock label. */
    private fun clockLabel(ms: Long): String =
        java.time.Instant.ofEpochMilli(ms).atZone(java.time.ZoneId.systemDefault())
            .format(java.time.format.DateTimeFormatter.ofPattern("h:mm a"))

    // ponytail: device-local midnight via Calendar mirrors DayBoundaries closely enough for the countdown;
    // the ledger itself uses the DST-aware offset from the source.
    private fun localDayStartMs(now: Long): Long {
        val c = Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return c.timeInMillis
    }
}
