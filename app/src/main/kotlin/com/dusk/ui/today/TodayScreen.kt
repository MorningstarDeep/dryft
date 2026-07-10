package com.dusk.ui.today

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dusk.core.designsystem.circadian.CircadianAccent
import com.dusk.core.designsystem.component.DrainBar
import com.dusk.core.designsystem.icon.DuskIcon
import com.dusk.core.designsystem.motion.PostingRow
import com.dusk.core.designsystem.motion.StaggeredReveal
import com.dusk.core.designsystem.motion.rememberHapticTick
import com.dusk.core.designsystem.motion.rememberReducedMotion
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.dusk.core.designsystem.theme.DuskColors
import com.dusk.core.designsystem.theme.LocalCircadianAccent
import com.dusk.core.designsystem.theme.SpaceGroteskFamily
import com.dusk.core.domain.model.BucketKind
import com.dusk.core.domain.today.Category
import com.dusk.core.domain.today.CategoryTally
import com.dusk.core.domain.today.humanBracket
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Today — the live day (design-spec §4, revised with founder direction): a rotating dry-wit greeting, a
 * **rich, fully-colored hero card** whose circadian glow **slowly drifts**, four day cards (top app ·
 * Sleep · Offline · least-used), then a ledger of on-screen transactions. The per-second countdown is a
 * separate stream so only the odometer/drain recompose — the rest of the screen stays perfectly still.
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    content: TodayContent,
    remaining: Long,
    greeting: String,
    mode: TodayMode,
    minuteOfDay: Int,
    sealMinute: Int = TodayViewModel.SEAL_MINUTE,
    onSealDone: () -> Unit,
    onOpenSeal: () -> Unit = {},
    onOpenYesterday: () -> Unit = {},
    onExitStatement: () -> Unit = {},
    sealedToday: Boolean = false,
    storyPlaying: Boolean = false,
    onStoryDone: () -> Unit = {},
    onImmersive: (Boolean) -> Unit = {},
    onOpenProfile: () -> Unit,
    onGrant: () -> Unit,
) {
    if (!content.granted) {
        PermissionPrompt(onGrant)
        return
    }

    // The seal ritual — the doorway between the day register and the statement (plays once per day).
    if (mode == TodayMode.SEALING && content.loaded) {
        LaunchedEffect(Unit) { onImmersive(true) } // the ritual is full-screen too — hide the nav
        SealingRitual(spentSeconds = content.spentSeconds, onDone = onSealDone)
        return
    }

    val accent = LocalCircadianAccent.current
    val appHoldings = content.holdings.filter { it.kind == BucketKind.APP }
    val topApp = appHoldings.firstOrNull()
    val leastApp = if (appHoldings.size >= 2) appHoldings.last() else null
    val sleep = content.holdings.firstOrNull { it.kind == BucketKind.SLEEP }
    val offline = content.holdings.firstOrNull { it.kind == BucketKind.OFFLINE }

    val seen = remember { mutableStateOf(emptySet<String>()) }
    var firstLoad by remember { mutableStateOf(true) }
    // Founder interaction: "See all" opens the full ledger as a sheet that drags down to collapse.
    var showAllTxns by remember { mutableStateOf(false) }

    // A new day gets a fresh story — reveals replay tomorrow, never today.
    if (content.dayStartMs > 0 && storySeenDay != content.dayStartMs) {
        storySeenDay = content.dayStartMs
        storySeen.value = emptySet()
    }
    LaunchedEffect(appHoldings) {
        if (appHoldings.isNotEmpty()) {
            seen.value = seen.value + appHoldings.map { it.key }
            firstLoad = false
        }
    }

    val listState = rememberLazyListState()
    // Night mode is the statement's register: the same page, wider air (one beat at a time).
    val night = mode == TodayMode.NIGHT

    // A quiet watermark behind the hero — one calm motif, slow-drifting, re-picked each app-open (founder).
    val heroMotif = remember(greeting) {
        listOf(StoryMotif.CONTOURS, StoryMotif.STRATA, StoryMotif.MESH, StoryMotif.LATTICE, StoryMotif.HALFTONE, StoryMotif.WAVES).random()
    }

    // The first view after the seal plays as the full-screen STORY; the top-of-scroll button replays it.
    var replaying by rememberSaveable { mutableStateOf(false) }
    // Gate on storyPlaying directly, NOT on `night`: the mode flips a frame late (it waits on the
    // async-persisted seal), so requiring `night` here flashed the day view before the story. Replay
    // still needs the night statement to exist.
    val showStory = content.loaded && (storyPlaying || (night && replaying))
    // A full-screen story → ask the shell to hide the bottom nav (it overlays every top-level route).
    LaunchedEffect(showStory) { onImmersive(showStory) }
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { onImmersive(false) } }
    if (showStory) {
        StatementStory(content, topApp, onFinish = { replaying = false; onStoryDone() })
        return
    }

    val shownGreeting = if (night) remember(content.userName) { nightGreeting(content.userName) } else greeting

    LazyColumn(
        Modifier.fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 0.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(if (night) 40.dp else 22.dp),
    ) {
        item {
            Column {
                TopBar(onOpenProfile)
                StaggeredReveal(index = 0) {
                    Text(
                        greetingAnnotated(shownGreeting, content.userName, accent),
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
                        modifier = Modifier.padding(top = 2.dp, bottom = 2.dp),
                    )
                }
            }
        }
        if (!night) {
            // DAY MODE — the teller window (seal design §2): balance, the top cards, the raw receipts,
            // and the hook to 11 PM. The story itself works nights.
            item { Reveal("hero") { HeroCard(content, remaining, heroMotif) } }
            // When the statement is REVEALED (armed) but not yet read, surface its access card right under
            // the hero so it's impossible to miss; once read (sealed) it drops back to the bottom (founder).
            val statementReady = minuteOfDay >= sealMinute && !sealedToday
            if (statementReady) {
                item(key = "teaser-top") {
                    TeaserRow(content.isFirstDay, minuteOfDay, sealMinute, armed = true, sealed = false, onOpenSeal)
                }
            }
            if (topApp != null) item { Reveal("top") { TopAppCard(topApp, content.spentSeconds) } }
            if (leastApp != null) item { Reveal("least") { LeastAppCard(leastApp) } }
            item { Reveal("offphone") { OffPhoneCard(sleep, offline) } }
            if (content.homeSeconds >= 15 * 60) item { Reveal("home") { HomeScreenCard(content.homeSeconds) } }
            item {
                TransactionsCard(
                    appHoldings = appHoldings,
                    misc = content.misc,
                    loaded = content.loaded,
                    expanded = false,
                    firstLoad = firstLoad,
                    seen = seen.value,
                    onToggle = { showAllTxns = true },
                )
            }
            // The teaser lives at the bottom during the day and after it's been read; only when it's
            // freshly ready (armed, unread) does it jump up under the hero (see "teaser-top" above).
            if (!statementReady) {
                item {
                    TeaserRow(
                        isFirstDay = content.isFirstDay,
                        minuteOfDay = minuteOfDay,
                        sealMinute = sealMinute,
                        armed = minuteOfDay >= sealMinute,
                        sealed = sealedToday,
                        onOpenSeal = onOpenSeal,
                    )
                }
            }
            if (!content.isFirstDay) item { YesterdayRow(onOpenYesterday) }
        } else {
            // The way OUT of the story + a way to REPLAY the full-screen story (founder).
            item { StatementTopBar(onExit = onExitStatement, onReplay = { replaying = true }) }
            // NIGHT — ACT I, THE HOOK: the sealed head, then the most intimate fact first (peak-end
            // rule: open personal-small, save the big number for the ~75% peak).
            item { Reveal("nhero") { NightHeroCard(content) } }
            content.facts.wakeToTouchMin?.let { min ->
                item {
                    Reveal("waketouch") {
                        StampCard("THE FIRST MINUTES", "${min}m", remember(min) { wakeTouchCaption(min) }, alignEnd = false)
                    }
                }
            }
            if (content.loaded && content.spentSeconds > 0) {
                item { Reveal("hinge") { NarrationLine(remember(content.spentSeconds / 1800) { hingeLine(content.spentSeconds) }) } }
            }
        }

        // ACT II — THE DAY, IN ORDER: the chronicle, chapter by chapter, moments interleaved.
        val busiestPart = content.rhythm.busiestHour?.let { h ->
            when (h) { in 0..4 -> "Small hours"; in 5..11 -> "Morning"; in 12..16 -> "Afternoon"; in 17..20 -> "Evening"; else -> "Night" }
        }
        if (night && content.chapters.isNotEmpty()) {
            item(key = "plate2") {
                Spacer(Modifier.height(24.dp))
                ActPlate(
                    title = "THE DAY,\nIN ORDER",
                    kicker = remember { listOf("it started before coffee.", "from the first open to the last.", "the chronicle, hour by hour.").pickOfDay() },
                    color = Color(CircadianAccent.accentAt((content.rhythm.firstMinute ?: 420)).toInt()),
                    ghost = content.rhythm.firstClock?.substringBefore(" ") ?: "24h",
                    listState = listState,
                    itemKey = "plate2",
                )
            }
            if (content.rhythm.firstLabel != null && content.rhythm.firstClock != null) {
                item {
                    Reveal("first") {
                        FirstOpenCard(
                            content.rhythm.firstLabel!!,
                            content.rhythm.firstIcon,
                            content.rhythm.firstClock!!,
                            content.rhythm.firstMinute,
                            bled = content.facts.startedAtMidnight,
                        )
                    }
                }
            }
            content.chapters.forEach { ch ->
                // The small hours only earn a page when they actually happened (they're never "unwritten").
                if (ch.label == "Small hours" && ch.seconds < 5 * 60) return@forEach
                item(key = "ch-${ch.label}") { Reveal("ch-${ch.label}") { ChapterCard(ch) } }
                // The expensive hour lands right after the chapter it happened in.
                if (busiestPart == ch.label && content.rhythm.busiestSeconds >= 45 * 60) {
                    item(key = "busy-${ch.label}") {
                        Reveal("busy") {
                            StampCard(
                                "THE EXPENSIVE HOUR",
                                hourRange(content.rhythm.busiestHour!!),
                                remember {
                                    expensiveHourCaption(hourRange(content.rhythm.busiestHour!!), humanBracket(content.rhythm.busiestSeconds))
                                },
                                alignEnd = false,
                            )
                        }
                    }
                }
            }
            if (content.bestBreakSeconds >= 45 * 60) {
                item {
                    Reveal("break") {
                        StampCard(
                            "BEST BREAK",
                            humanBracket(content.bestBreakSeconds),
                            remember(content.bestBreakSeconds / 600) {
                                breakDataCaption(content.bestBreakClock, humanBracket(content.bestBreakSeconds))
                            },
                            alignEnd = true,
                            figureColor = DuskColors.SealGold, // the day's earned rest, in the record colour
                        )
                    }
                }
            }
            if (content.facts.escalations > 0) {
                item {
                    Reveal("escal") {
                        StampCard(
                            "ESCALATIONS",
                            content.facts.escalations.toString(),
                            remember { escalationsCaption(content.facts.escalations) },
                            alignEnd = false,
                        )
                    }
                }
            }
            // The shape of the day — screen/sleep/world on one strip; the gold line is the best break.
            item {
                Reveal("daystrip") {
                    DayStripCard(
                        hourly = content.rhythm.hourly,
                        sleepStartMin = content.facts.sleepStartMin,
                        sleepEndMin = content.facts.sleepEndMin,
                        breakStartMin = content.facts.bestBreakStartMin,
                        breakSeconds = content.bestBreakSeconds,
                        offBracket = humanBracket((sleep?.seconds ?: 0) + (offline?.seconds ?: 0)),
                        sleepBracket = humanBracket(sleep?.seconds ?: 0),
                    )
                }
            }
            if (content.rhythm.hourly.isNotEmpty()) item { Reveal("tape") { TapeCard(content.rhythm) } }
            content.facts.untouchableHour?.let { h ->
                item {
                    Reveal("untouchable") {
                        StampCard("THE UNTOUCHABLE HOUR", hourRange(h), remember(h) { untouchableCaption(hourRange(h)) }, alignEnd = true)
                    }
                }
            }
        }

        // ACT III — HOW IT WAS SPENT: the patterns, one stamp at a time (night only).
        val quick = content.glance.quickChecks
        val showReflex = night && (quick >= 15 || (content.glance.pickups > 0 && quick * 100 / content.glance.pickups >= 30))
        if (night && content.spentSeconds > 0) {
            item(key = "plate3") {
                Spacer(Modifier.height(24.dp))
                ActPlate(
                    title = "HOW IT\nWAS SPENT",
                    kicker = remember { listOf("the patterns behind the hours.", "the accountant steps back.", "habits, itemized.").pickOfDay() },
                    color = Color(CircadianAccent.accentAt((content.rhythm.busiestHour ?: 20) * 60).toInt()),
                    ghost = content.sessions.sessions.toString(),
                    listState = listState,
                    itemKey = "plate3",
                )
            }
            if (content.facts.doormanLabel != null && content.facts.doormanUnlocks >= 5) {
                item {
                    Reveal("doorman") {
                        DoormanCard(content.facts.doormanLabel!!, content.facts.doormanIcon, content.facts.doormanCount, content.facts.doormanUnlocks)
                    }
                }
            }
            if (content.facts.boomerangLabel != null) {
                item {
                    Reveal("boomerang") {
                        StampCard(
                            "THE BOOMERANG",
                            content.facts.boomerangCount.toString(),
                            remember { boomerangCaption(content.facts.boomerangLabel!!, content.facts.boomerangCount) },
                            alignEnd = true,
                        )
                    }
                }
            }
        }
        if (night && content.sessions.sessions >= 5) {
            item {
                Reveal("sits") {
                    StampCard(
                        "SITTINGS",
                        content.sessions.sessions.toString(),
                        remember { sittingsCaption(content.sessions.sessions, humanBracket(content.sessions.averageSeconds)) },
                        alignEnd = false,
                        sub = content.facts.medianSitSec.takeIf { it > 0 }?.let { medianCaption(humanBracket(it)) },
                    )
                }
            }
            if (content.facts.pickupMinutes.size >= 8) {
                item {
                    Reveal("barcodecard") {
                        BarcodeCard(
                            pickupMinutes = content.facts.pickupMinutes,
                            pulseAvgSec = content.facts.pulseAvgSec,
                            fastestSec = content.facts.pulseFastestSec,
                            pickups = content.glance.pickups,
                        )
                    }
                }
            }
        }
        if (night && content.sessions.longestSeconds >= 25 * 60 && content.sessions.longestLabel != null) {
            item { Reveal("longsit") { LongSitCard(content.sessions) } }
        }
        if (showReflex) {
            item { Reveal("reflex") { ReflexGridCard(quick, content.glance.pickups) } }
        }
        if (night && content.switches > 10) {
            item {
                Reveal("pingpong") {
                    StampCard(
                        "APP PING-PONG",
                        content.switches.toString(),
                        remember { pingPongDataCaption(content.switches) },
                        alignEnd = true,
                    )
                }
            }
        }
        if (night && content.facts.orbitTop2 != null && content.facts.orbitPct >= 50) {
            item {
                Reveal("orbit") {
                    StampCard(
                        "THE TWO-APP ORBIT",
                        "${content.facts.orbitPct}%",
                        remember { orbitCaption(content.facts.orbitPct, content.facts.orbitTop2!!) },
                        alignEnd = false,
                        sub = content.facts.windowShoppers.takeIf { it >= 4 }?.let { windowShoppersCaption(it) },
                    )
                }
            }
        }
        content.facts.bench?.takeIf { night }?.let { b ->
            item { Reveal("bench") { StampCard(b.label, b.figure, b.sentence, alignEnd = true) } }
        }

        // THE PEAK (~75%): the verdict, then the year — the two-punch, biggest air on the page.
        if (night && content.loaded && content.spentSeconds > 0) {
            item { Reveal("verdict") { WaffleVerdictCard(content.awakePct) } }
            if (content.facts.yearDays > 0) {
                item { Reveal("yearfieldcard") { YearFieldCard(content.facts.yearDays, humanBracket(content.spentSeconds)) } }
            }
        }

        // ACT IV — THE STATEMENT: the headliner, the allocation, the receipts, the sign-off (night only).
        if (night) {
            item(key = "plate4") {
                Spacer(Modifier.height(24.dp))
                ActPlate(
                    title = "THE\nSTATEMENT",
                    kicker = remember { listOf("where it all went, signed.", "the closing pages.", "read, then rest.").pickOfDay() },
                    color = accent, // the live night accent — the statement act in Dusk's own colour
                    ghost = humanBracket(content.spentSeconds),
                    listState = listState,
                    itemKey = "plate4",
                )
            }
            // The headliner — the day's top merchant, held for the climax (Wrapped holds top-artist too).
            if (topApp != null) {
                item { Reveal("headline-n") { NarrationLine(remember { "Every day has a headliner." }) } }
                item { Reveal("headliner") { TopAppCard(topApp, content.spentSeconds) } }
            }
            if (leastApp != null) item { Reveal("otherend") { LeastAppCard(leastApp) } }
            if (content.categories.isNotEmpty()) {
                item { Reveal("alloc-n") { NarrationLine(remember { allocationCaption() }) } }
                item { Reveal("cats") { CategoriesSection(content.categories) } }
            }
            // The leaderboard — the day's top apps ranked with bars (Wrapped's top-5, before the full receipts).
            if (appHoldings.size >= 2) {
                item { Reveal("top5-n") { NarrationLine(remember { "The order they finished in." }) } }
                item { Reveal("top5") { TopFiveCard(appHoldings) } }
            }
            item { Reveal("rec-n") { NarrationLine(remember { receiptsCaption() }) } }
            item {
                Reveal("txn") {
                    TransactionsCard(
                        appHoldings = appHoldings,
                        misc = content.misc,
                        loaded = content.loaded,
                        expanded = false,
                        firstLoad = firstLoad,
                        seen = seen.value,
                        onToggle = { showAllTxns = true },
                    )
                }
            }
            // THE WARM END (peak-end rule: never end on the peak number — end on the wink).
            if (content.rhythm.lastLabel != null && content.facts.nightcapDurSec >= 120 && content.rhythm.lastClock != null) {
                item {
                    Reveal("nightcap") {
                        StampCard(
                            "THE NIGHTCAP",
                            humanBracket(content.facts.nightcapDurSec),
                            remember {
                                nightcapCaption(content.rhythm.lastLabel!!, content.rhythm.lastClock!!, humanBracket(content.facts.nightcapDurSec))
                            },
                            alignEnd = false,
                            sub = content.facts.dayEndClock?.let {
                                if (content.facts.dayEndBled) "the screen finally went dark at $it — past midnight, technically tomorrow's books"
                                else "the screen went dark at $it, and the day was done"
                            },
                        )
                    }
                }
            }
            item { Reveal("closer") { CloserCard(content.userName) } }

            // Sharing lives in the story (per-card) — the scroll stays a clean read. Replay to share.
            item { ReplayStoryCard { replaying = true } }
            // The story's back door — a clear, warm way home.
            item { ExitStatementButton(onExitStatement) }
        }
    }

    // The full ledger — a sheet that occupies the screen and drags down to collapse (founder interaction).
    if (showAllTxns) {
        androidx.compose.material3.ModalBottomSheet(
            onDismissRequest = { showAllTxns = false },
            sheetState = androidx.compose.material3.rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = DuskColors.Overlay,
        ) {
            LazyColumn(
                Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 48.dp),
            ) {
                item { SectionRule("ALL TRANSACTIONS") }
                items(appHoldings, key = { "sheet-${it.key}" }) { h -> LedgerRow(h) }
                if (content.misc.isNotEmpty()) item { MiscGroup(content.misc) }
            }
        }
    }
}

/**
 * A ghost watermark figure that is ALWAYS whole: one line, auto-shrunk to fit its space — never "12:0/0",
 * never "Mornin/g" (founder). Decorative only.
 */
@Composable
private fun GhostFigure(
    text: String,
    maxSize: androidx.compose.ui.unit.TextUnit,
    color: Color,
    modifier: Modifier = Modifier,
    align: TextAlign = TextAlign.End,
) {
    androidx.compose.foundation.text.BasicText(
        text = text,
        style = MaterialTheme.typography.displayLarge.copy(
            fontWeight = FontWeight.SemiBold,
            fontSize = maxSize,
            textAlign = align,
            color = color,
        ),
        maxLines = 1,
        autoSize = androidx.compose.foundation.text.TextAutoSize.StepBased(
            minFontSize = 20.sp,
            maxFontSize = maxSize,
            stepSize = 2.sp,
        ),
        modifier = modifier,
    )
}

// Beats that have already told their story — reveals/count-ups fire ONCE (page-turns, not fidgets).
// Process-lifetime; resets when the day rolls over. ponytail: file-private singleton, one screen owns it.
private val storySeen = androidx.compose.runtime.mutableStateOf(setOf<String>())
private var storySeenDay = 0L

/**
 * Scroll-entry reveal, once per beat: the first time a beat scrolls into view it rises in (and its
 * numbers count up); scrolling away and back never replays.
 */
@Composable
private fun Reveal(key: String, content: @Composable () -> Unit) {
    val already = remember { key in storySeen.value }
    LaunchedEffect(Unit) { storySeen.value = storySeen.value + key }
    if (already) content() else StaggeredReveal(index = 0, content = content)
}

@Composable
private fun TopBar(onOpenProfile: () -> Unit) {
    val accent = LocalCircadianAccent.current
    Box(Modifier.fillMaxWidth().statusBarsPadding().padding(top = 8.dp, bottom = 2.dp)) {
        Text(
            "DUSK",
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Medium,
                letterSpacing = 3.sp,
            ),
            color = DuskColors.TextMedium,
            modifier = Modifier.align(Alignment.Center),
        )
        DuskIcon(
            icon = DuskIcon.Avatar,
            contentDescription = "Profile",
            tint = accent, // follows the circadian rhythm (founder call — overrides the static-indigo rationing)
            size = 30.dp,
            modifier = Modifier.align(Alignment.CenterEnd).clickable(onClick = onOpenProfile),
        )
    }
}

@Composable
private fun HeroCard(content: TodayContent, remaining: Long, motif: StoryMotif = StoryMotif.CONTOURS) {
    val accent = LocalCircadianAccent.current
    val date = remember { LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMM")) }
    val shape = RoundedCornerShape(30.dp)
    // The one vivid card — the day's SPEND in time (ADR-0012), on frosted glass, with left-today + the
    // day-drain integrated. Near-black ink (the frosted accent stays light).
    val ink = Color(0xFF0C0D12)
    val caption = remember(spentBand(content.spentSeconds)) { spentCaption(content.spentSeconds) }
    val fraction = (remaining.toFloat() / 86_400f).coerceIn(0f, 1f)
    // A very slow drift, read only in the draw phase so it never triggers recomposition (calm + cheap).
    val motifPhase by androidx.compose.animation.core.rememberInfiniteTransition(label = "heromotif").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            androidx.compose.animation.core.tween(28000, easing = androidx.compose.animation.core.LinearEasing),
        ),
        label = "hp",
    )
    Column(
        Modifier
            .fillMaxWidth()
            .frostedGlass(accent, shape)
            .clip(shape)
            .drawBehind { drawStoryMotif(motif, ink.copy(alpha = 0.055f), motifPhase) }
            .padding(24.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(date.uppercase(), style = MaterialTheme.typography.labelMedium, color = ink.copy(alpha = 0.7f))
            Spacer(Modifier.weight(1f))
            if (content.isFirstDay) PillOn(ink, "DAY 1 · PARTIAL")
        }
        Spacer(Modifier.height(24.dp))
        Text("SPENT TODAY", style = MaterialTheme.typography.labelSmall, color = ink.copy(alpha = 0.65f))
        Spacer(Modifier.height(6.dp))
        Text(
            humanBracket(content.spentSeconds),
            style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.SemiBold),
            color = ink,
        )
        Spacer(Modifier.height(8.dp))
        Text(caption, style = MaterialTheme.typography.titleLarge.copy(fontFamily = SpaceGroteskFamily, lineHeight = 28.sp), color = ink.copy(alpha = 0.85f))
        Spacer(Modifier.height(22.dp))
        DrainBar(fraction = fraction, height = 6.dp, color = ink, track = ink.copy(alpha = 0.16f))
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            HeroStat(ink, "LEFT TODAY", humanBracket(remaining))
            Spacer(Modifier.weight(1f))
            HeroStat(ink, "PICKUPS", content.glance.pickups.toString(), end = true)
            Spacer(Modifier.width(22.dp))
            HeroStat(ink, "QUICK", content.glance.quickChecks.toString(), end = true)
        }
    }
}

@Composable
private fun HeroStat(ink: Color, label: String, value: String, end: Boolean = false) {
    Column(horizontalAlignment = if (end) Alignment.End else Alignment.Start) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = ink.copy(alpha = 0.6f))
        Text(value, style = MaterialTheme.typography.titleSmall, color = ink)
    }
}

/** A muted micro-badge for an app the user has since uninstalled — its usage still counts today. */
@Composable
private fun UninstalledTag(color: Color = DuskColors.TextFaint) {
    Text(
        "UNINSTALLED",
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp),
        color = color,
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 6.dp, vertical = 2.dp),
    )
}

/** The least-used app — its own small card so it isn't hidden (founder note), with a wry line. */
@Composable
private fun LeastAppCard(h: Holding) {
    val caption = remember(h.key) { leastAppCaption(h.label) }
    val shape = RoundedCornerShape(20.dp)
    Column(
        Modifier.fillMaxWidth().clip(shape).background(DuskColors.Card).border(1.dp, Color.White.copy(alpha = 0.05f), shape).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (h.icon != null) Image(h.icon, null, Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)))
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text("LEAST USED", style = MaterialTheme.typography.labelSmall, color = DuskColors.TextFaint)
                Text(h.label, style = MaterialTheme.typography.titleMedium, color = DuskColors.TextHigh, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (!h.installed) { Spacer(Modifier.height(4.dp)); UninstalledTag() }
            }
            Text(humanBracket(h.seconds), style = MaterialTheme.typography.titleMedium, color = DuskColors.TextHigh)
        }
        Text(caption, style = MaterialTheme.typography.titleLarge.copy(fontFamily = SpaceGroteskFamily, lineHeight = 28.sp), color = DuskColors.TextHigh.copy(alpha = 0.92f))
    }
}

/** The star of the page: the most-used app as a solid, rich brand-coloured card with a witty line. */
@Composable
private fun TopAppCard(h: Holding, spentSeconds: Long) {
    val accent = LocalCircadianAccent.current
    val brand = h.brandColorArgb?.let { Color(it) } ?: accent
    // Solid rich brand colour, deepened just enough for off-white ink (glass is the hero's alone).
    val cardColor = lerp(brand, DuskColors.Base, 0.45f)
    val ink = DuskColors.TextHigh
    val caption = remember(h.key, spentSeconds >= 4 * 3600) { topAppCaption(appTone(h.key), h.label, spentSeconds) }
    val shape = RoundedCornerShape(24.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(cardColor)
            .border(1.dp, Color.White.copy(alpha = 0.08f), shape)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (h.icon != null) Image(h.icon, null, Modifier.size(44.dp).clip(RoundedCornerShape(13.dp)))
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text("MOST TIME SPENT", style = MaterialTheme.typography.labelSmall, color = ink.copy(alpha = 0.6f))
                Text(h.label, style = MaterialTheme.typography.titleLarge, color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (!h.installed) { Spacer(Modifier.height(4.dp)); UninstalledTag(ink.copy(alpha = 0.75f)) }
            }
            Text(humanBracket(h.seconds), style = MaterialTheme.typography.titleLarge, color = ink)
        }
        Text(
            caption,
            style = MaterialTheme.typography.titleLarge.copy(fontFamily = SpaceGroteskFamily, lineHeight = 28.sp),
            color = ink.copy(alpha = 0.92f),
        )
    }
}

/** The day's leaderboard — top apps ranked with proportional bars (the Wrapped top-5, in the scroll). */
@Composable
private fun TopFiveCard(apps: List<Holding>) {
    val five = apps.take(5)
    if (five.size < 2) return
    val accent = LocalCircadianAccent.current
    val max = five.first().seconds.coerceAtLeast(1)
    val shape = RoundedCornerShape(20.dp)
    Column(
        Modifier.fillMaxWidth().clip(shape).background(DuskColors.Card).border(1.dp, Color.White.copy(alpha = 0.05f), shape).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp),
    ) {
        Text("YOUR TOP ${five.size}", style = MaterialTheme.typography.labelSmall, color = DuskColors.TextFaint)
        five.forEachIndexed { i, h ->
            val brand = h.brandColorArgb?.let { Color(it) } ?: accent
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${i + 1}",
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold),
                    color = if (i == 0) accent else DuskColors.TextFaint,
                    modifier = Modifier.width(20.dp),
                )
                if (h.icon != null) {
                    Image(h.icon, null, Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)))
                    Spacer(Modifier.width(12.dp))
                } else {
                    Spacer(Modifier.width(8.dp))
                }
                Column(Modifier.weight(1f)) {
                    Text(h.label, style = MaterialTheme.typography.bodyLarge, color = DuskColors.TextHigh, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (!h.installed) { Spacer(Modifier.height(3.dp)); UninstalledTag() }
                    Spacer(Modifier.height(5.dp))
                    Box(Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)).background(DuskColors.Hairline)) {
                        Box(Modifier.fillMaxWidth((h.seconds.toFloat() / max).coerceIn(0.04f, 1f)).fillMaxHeight().clip(RoundedCornerShape(2.dp)).background(brand))
                    }
                }
                Text(humanBracket(h.seconds), style = MaterialTheme.typography.titleMedium, color = DuskColors.TextHigh, modifier = Modifier.padding(start = 12.dp))
            }
        }
    }
}

/** Home-screen time gets its own witty mention (it isn't a "merchant", so it's kept out of the app total). */
@Composable
private fun HomeScreenCard(seconds: Long) {
    val caption = remember(seconds / 300) { homeScreenCaption() }
    val shape = RoundedCornerShape(20.dp)
    Column(
        Modifier.fillMaxWidth().clip(shape).background(DuskColors.Card).border(1.dp, Color.White.copy(alpha = 0.05f), shape).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("HOME SCREEN", style = MaterialTheme.typography.labelSmall, color = DuskColors.TextFaint, modifier = Modifier.weight(1f))
            Text(humanBracket(seconds), style = MaterialTheme.typography.titleMedium, color = DuskColors.TextHigh)
        }
        Text(caption, style = MaterialTheme.typography.titleLarge.copy(fontFamily = SpaceGroteskFamily, lineHeight = 28.sp), color = DuskColors.TextHigh.copy(alpha = 0.92f))
    }
}

/**
 * Sleep + Offline combined — dark, big, readable (the ink between colored moments; the full colored-
 * chapter rhythm arrives with Today's full-insights build, and colored sections never share a viewport).
 */
@Composable
private fun OffPhoneCard(sleep: Holding?, offline: Holding?) {
    val sleepSec = sleep?.seconds ?: 0L
    val totalSec = sleepSec + (offline?.seconds ?: 0L)
    if (totalSec <= 0) return
    val shape = RoundedCornerShape(20.dp)
    Column(
        Modifier.fillMaxWidth().clip(shape).background(Color(0xFF090A0E)).border(1.dp, Color.White.copy(alpha = 0.05f), shape).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text("OFF THE PHONE · SINCE MIDNIGHT", style = MaterialTheme.typography.labelSmall, color = DuskColors.TextFaint)
        Text(humanBracket(totalSec), style = MaterialTheme.typography.displaySmall, color = DuskColors.TextHigh)
        Text(
            if (sleepSec > 0) "${humanBracket(sleepSec)} of it was sleep" else "none of it logged as sleep",
            style = MaterialTheme.typography.titleLarge.copy(fontFamily = SpaceGroteskFamily, lineHeight = 28.sp),
            color = DuskColors.TextHigh.copy(alpha = 0.92f),
        )
    }
}

/** The ledger's "see all ›" / "show less" toggle row (top 5 lead; the rest expand in place). */
@Composable
private fun SeeAllRow(expanded: Boolean, hiddenCount: Int, onToggle: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(onClick = onToggle).padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            if (expanded) "Show less" else "See all · $hiddenCount more",
            style = MaterialTheme.typography.labelLarge,
            color = DuskColors.TextMedium,
        )
        Text(
            if (expanded) "  ▴" else "  ▾",
            style = MaterialTheme.typography.labelLarge,
            color = DuskColors.TextFaint,
        )
    }
}

/** Non-launchable usage (share sheet, Play services, OEM tools) — one quiet group, tap to expand. */
@Composable
private fun MiscGroup(misc: List<Holding>) {
    var open by remember { mutableStateOf(false) }
    val total = misc.sumOf { it.seconds }
    Column {
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { open = !open }.padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Monogram("•")
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text("Miscellaneous", style = MaterialTheme.typography.bodyLarge, color = DuskColors.TextMedium)
                Text("${misc.size} system bits · tap to ${if (open) "hide" else "see"}", style = MaterialTheme.typography.bodySmall, color = DuskColors.TextFaint)
            }
            Text(humanBracket(total), style = MaterialTheme.typography.titleMedium, color = DuskColors.TextMedium)
        }
        if (open) {
            misc.forEach { h ->
                Row(
                    Modifier.fillMaxWidth().padding(start = 50.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(h.label, style = MaterialTheme.typography.bodyMedium, color = DuskColors.TextMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    Text(humanBracket(h.seconds), style = MaterialTheme.typography.bodyMedium, color = DuskColors.TextMedium)
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(DuskColors.Hairline))
    }
}

/** The Rule — a tracked-uppercase label + a hairline to the margin. Opens every section (Fable direction). */
@Composable
private fun SectionRule(text: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(text, style = MaterialTheme.typography.labelMedium, color = DuskColors.TextFaint)
        Spacer(Modifier.width(12.dp))
        Box(Modifier.weight(1f).height(1.dp).background(DuskColors.Hairline))
    }
}

/** The narrator speaks between cards — bare Grotesk on the base, the story's connective tissue. */
@Composable
private fun NarrationLine(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleLarge.copy(fontFamily = SpaceGroteskFamily),
        color = DuskColors.TextHigh,
        modifier = Modifier.fillMaxWidth().padding(top = 22.dp, bottom = 2.dp, start = 2.dp, end = 8.dp),
    )
}

/** An act boundary — extra air above, then the rule. */
@Composable
private fun ActRule(text: String) {
    Column(Modifier.padding(top = 34.dp)) { SectionRule(text) }
}

/** Once-EVER count-up (450ms, reduce-motion → instant): first scroll-in animates, revisits land final. */
@Composable
private fun countUpFraction(key: String): Float {
    val reduced = rememberReducedMotion()
    val already = remember { "c-$key" in storySeen.value }
    val p = remember { Animatable(if (reduced || already) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (!reduced && !already) p.animateTo(1f, tween(450))
        storySeen.value = storySeen.value + "c-$key"
    }
    return p.value
}

/** Each chapter quotes its own hour of the circadian wheel (content-earned colour, text only). */
private fun chapterTint(label: String): Color = when (label) {
    "Small hours" -> Color(CircadianAccent.accentAt(2 * 60 + 30).toInt())
    "Morning" -> Color(CircadianAccent.accentAt(9 * 60).toInt())
    "Afternoon" -> Color(CircadianAccent.accentAt(14 * 60).toInt())
    "Evening" -> Color(CircadianAccent.accentAt(18 * 60 + 30).toInt())
    else -> Color(CircadianAccent.accentAt(22 * 60 + 30).toInt())
}

/**
 * A chapter of the day — a **storybook page** (night register): the whole card wears a deep, rich shade
 * of its own hour's colour; a huge ghost hour-word bleeds off the corner; the figure counts up.
 */
@Composable
private fun ChapterCard(ch: ChapterUi) {
    val tint = chapterTint(ch.label)
    // A chapter whose window hasn't begun: a slim promise, not an empty page.
    if (!ch.started) {
        val shape = RoundedCornerShape(20.dp)
        Row(
            Modifier.fillMaxWidth().clip(shape).background(DuskColors.Card).border(1.dp, Color.White.copy(alpha = 0.05f), shape).padding(horizontal = 22.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                ch.label,
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = SpaceGroteskFamily),
                color = lerp(tint, Color.White, 0.35f).copy(alpha = 0.6f),
                modifier = Modifier.weight(1f),
            )
            Text("still unwritten", style = MaterialTheme.typography.bodyLarge.copy(fontFamily = SpaceGroteskFamily), color = DuskColors.TextFaint)
        }
        return
    }
    val page = lerp(tint, DuskColors.Base, 0.58f) // deep rich page of the chapter's own hour
    val titleInk = lerp(tint, Color.White, 0.35f)
    val caption = remember(ch.label, ch.topLabel) {
        if (ch.seconds == 0L) "the whole ${ch.label.lowercase()}, off the books — respect"
        else chapterCaption(ch.label, ch.topLabel)
    }
    val f = countUpFraction("ch-${ch.label}")
    val shape = RoundedCornerShape(26.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(page)
            .border(1.dp, Color.White.copy(alpha = 0.09f), shape),
    ) {
        // The chapter's name, huge and ghosted — always whole, set across the full page width.
        GhostFigure(
            ch.label.uppercase(),
            maxSize = 64.sp,
            color = Color.White.copy(alpha = 0.06f),
            modifier = Modifier.align(Alignment.TopEnd).fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
        )
        Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                ch.label,
                style = MaterialTheme.typography.headlineSmall.copy(fontFamily = SpaceGroteskFamily),
                color = titleInk,
            )
            Text(
                humanBracket((ch.seconds * f).toLong()),
                style = MaterialTheme.typography.displayMedium,
                color = DuskColors.TextHigh,
            )
            Text(
                caption,
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = SpaceGroteskFamily, lineHeight = 28.sp),
                color = DuskColors.TextHigh.copy(alpha = 0.94f),
            )
            if (ch.topLabel != null) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                    if (ch.topIcon != null) {
                        Image(ch.topIcon, null, Modifier.size(30.dp).clip(RoundedCornerShape(9.dp)))
                        Spacer(Modifier.width(10.dp))
                    }
                    // Two rows so a long app name is never cut: small kicker, then the name a touch bigger.
                    Column(Modifier.weight(1f)) {
                        Text(
                            "TOP MERCHANT",
                            style = MaterialTheme.typography.labelSmall,
                            color = DuskColors.TextHigh.copy(alpha = 0.6f),
                        )
                        Text(
                            ch.topLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = DuskColors.TextHigh,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(humanBracket(ch.topSeconds), style = MaterialTheme.typography.titleSmall, color = DuskColors.TextHigh)
                }
            }
        }
    }
}

/** The day's opening entry — the clock is the figure, tinted in the colour of that very hour. */
@Composable
private fun FirstOpenCard(app: String, icon: ImageBitmap?, clock: String, minuteOfDay: Int?, bled: Boolean = false) {
    val caption = remember(app, bled) {
        if (bled) listOf(
            "carried straight over from yesterday — $app was still open at midnight",
            "the day started where yesterday ended: $app, mid-scroll at 12:00 am",
            "no first open today — $app never closed from last night",
        ).pickOfDay()
        else firstOpenCaption(app, clock)
    }
    val clockTint = minuteOfDay?.let { Color(CircadianAccent.accentAt(it).toInt()) } ?: DuskColors.TextHigh
    val shape = RoundedCornerShape(20.dp)
    Column(
        Modifier.fillMaxWidth().clip(shape).background(DuskColors.Card).border(1.dp, Color.White.copy(alpha = 0.05f), shape).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("FIRST OPEN", style = MaterialTheme.typography.labelSmall, color = DuskColors.TextFaint)
        Text(clock, style = MaterialTheme.typography.displayMedium, color = clockTint)
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Image(icon, null, Modifier.size(26.dp).clip(RoundedCornerShape(8.dp)))
                Spacer(Modifier.width(10.dp))
            }
            Text(
                caption,
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = SpaceGroteskFamily, lineHeight = 28.sp),
                color = DuskColors.TextHigh.copy(alpha = 0.92f),
            )
        }
    }
}

/** The one long sitting — a card in the app's OWN brand colour, its icon front and centre. */
@Composable
private fun LongSitCard(s: SessionsUi) {
    val accent = LocalCircadianAccent.current
    val brand = s.longestBrandArgb?.let { Color(it) } ?: accent
    val page = lerp(brand, DuskColors.Base, 0.45f)
    val caption = remember(s.longestLabel) { longSitCaption(s.longestLabel ?: "one app", humanBracket(s.longestSeconds)) }
    val shape = RoundedCornerShape(24.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(page)
            .border(1.dp, Color.White.copy(alpha = 0.09f), shape)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (s.longestIcon != null) {
                Image(s.longestIcon, null, Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)))
                Spacer(Modifier.width(12.dp))
            }
            Column(Modifier.weight(1f)) {
                Text("THE LONG SIT", style = MaterialTheme.typography.labelSmall, color = DuskColors.TextHigh.copy(alpha = 0.7f))
                if (s.longestLabel != null) {
                    Text(s.longestLabel, style = MaterialTheme.typography.titleMedium, color = DuskColors.TextHigh, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Text(humanBracket(s.longestSeconds), style = MaterialTheme.typography.displaySmall, color = DuskColors.TextHigh)
        }
        Text(
            caption,
            style = MaterialTheme.typography.titleLarge.copy(fontFamily = SpaceGroteskFamily, lineHeight = 28.sp),
            color = DuskColors.TextHigh.copy(alpha = 0.94f),
        )
    }
}

/**
 * A compact "stamp" for a singular moment — smaller than a chapter, alternating alignment so the middle
 * of the scroll never reads as a uniform list.
 */
@Composable
private fun StampCard(
    label: String,
    figure: String,
    caption: String,
    alignEnd: Boolean,
    figureColor: Color = DuskColors.TextHigh,
    sub: String? = null,
) {
    val f = countUpFraction("st-$label")
    val shape = RoundedCornerShape(18.dp)
    val align = if (alignEnd) Alignment.End else Alignment.Start
    Column(
        Modifier
            .fillMaxWidth(0.86f)
            .clip(shape)
            .background(Color(0xFF090A0E))
            .border(1.dp, Color.White.copy(alpha = 0.06f), shape)
            .padding(18.dp),
        horizontalAlignment = align,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = DuskColors.TextFaint, textAlign = if (alignEnd) TextAlign.End else TextAlign.Start)
        Text(
            figure.let { if (it.all(Char::isDigit)) (it.toLong() * f).toLong().toString() else it },
            style = MaterialTheme.typography.displaySmall,
            color = figureColor,
        )
        Text(
            caption,
            style = MaterialTheme.typography.titleLarge.copy(fontFamily = SpaceGroteskFamily, lineHeight = 28.sp),
            color = DuskColors.TextHigh.copy(alpha = 0.9f),
            textAlign = if (alignEnd) TextAlign.End else TextAlign.Start,
        )
        if (sub != null) {
            Text(
                sub,
                style = MaterialTheme.typography.bodyMedium,
                color = DuskColors.TextMedium,
                textAlign = if (alignEnd) TextAlign.End else TextAlign.Start,
            )
        }
    }
}

/** The chronicle's closing visual: the whole day on one strip, plus the ledger's last entry. */
@Composable
private fun TapeCard(r: RhythmUi) {
    val kicker = remember { tapeCaption() }
    val f = countUpFraction("tape")
    val shape = RoundedCornerShape(24.dp)
    Column(
        Modifier.fillMaxWidth().clip(shape).background(DuskColors.Card).border(1.dp, Color.White.copy(alpha = 0.05f), shape).padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            kicker,
            style = MaterialTheme.typography.titleLarge.copy(fontFamily = SpaceGroteskFamily, lineHeight = 28.sp),
            color = DuskColors.TextHigh.copy(alpha = 0.92f),
        )
        Row(
            Modifier.fillMaxWidth().height(88.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            r.hourly.forEachIndexed { h, sec ->
                val target = (sec / 3600f).coerceIn(0.04f, 1f)
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight((target * f).coerceAtLeast(0.04f))
                        .clip(RoundedCornerShape(2.dp))
                        // The busiest bar glows in ITS OWN hour's circadian colour (content-earned).
                        .background(
                            if (h == r.busiestHour) Color(CircadianAccent.accentAt(h * 60).toInt())
                            else DuskColors.Elevated,
                        ),
                )
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            for (axis in listOf("12 am", "6 am", "12 pm", "6 pm", "11 pm")) {
                Text(axis, style = MaterialTheme.typography.labelSmall, color = DuskColors.TextFaint)
            }
        }
        if (r.lastLabel != null && r.lastClock != null) {
            Text(
                "last entry: ${r.lastLabel} at ${r.lastClock}",
                style = MaterialTheme.typography.bodyLarge,
                color = DuskColors.TextMedium,
            )
        }
    }
}

/** The plain card shell used by the receipts. */
@Composable
private fun BeatCard(label: String, content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        Modifier.fillMaxWidth().clip(shape).background(DuskColors.Card).border(1.dp, Color.White.copy(alpha = 0.05f), shape).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = DuskColors.TextFaint)
        content()
    }
}

/** The whole ledger in one card: top 5, see-all expansion, misc at the very end when expanded. */
@Composable
private fun TransactionsCard(
    appHoldings: List<Holding>,
    misc: List<Holding>,
    loaded: Boolean,
    expanded: Boolean,
    firstLoad: Boolean,
    seen: Set<String>,
    onToggle: () -> Unit,
) {
    BeatCard("TRANSACTIONS") {
        if (appHoldings.isEmpty()) {
            EmptyLedger(loaded)
            return@BeatCard
        }
        val shown = if (expanded) appHoldings else appHoldings.take(5)
        Column {
            shown.forEach { h ->
                val postIn = remember(h.key) { !firstLoad && h.key !in seen }
                if (postIn) PostingRow { LedgerRow(h) } else LedgerRow(h)
            }
            if (expanded && misc.isNotEmpty()) MiscGroup(misc)
            if (appHoldings.size > 5 || misc.isNotEmpty()) {
                SeeAllRow(
                    expanded = expanded,
                    hiddenCount = (appHoldings.size - 5).coerceAtLeast(0) + misc.size,
                    onToggle = onToggle,
                )
            }
        }
    }
}

// ————————————— PLAY YOUR STATEMENT — the full-screen story (Spotify-Wrapped-grade) —————————————

private enum class StoryKind { COVER, STAT, CLOSER }

/** Organic watermark motifs drawn behind each card (topographic contours, water, mountains…). */
private enum class StoryMotif { NONE, CONTOURS, WAVES, PEAKS, ARCS, RINGS, MESH, STRATA, ORBIT, BLOOM, LATTICE, SPINE, HALFTONE }

/** A real data visual featured as the card's hero (the "dots of everyday"). */
private enum class StoryViz { NONE, YEAR_DOTS, WAFFLE }

/** A ranked row on a list card (top-5 apps, a category's apps). */
private data class StoryRow(val label: String, val value: String, val icon: ImageBitmap?)

private data class StoryCard(
    val kicker: String,
    val figure: String,
    val line: String,
    val bg: Color,
    val ink: Color,
    val icon: ImageBitmap? = null,
    val kind: StoryKind = StoryKind.STAT,
    val motif: StoryMotif = StoryMotif.CONTOURS,
    val viz: StoryViz = StoryViz.NONE,
    val vizValue: Int = 0, // lit days (365) / percent (100)
    val items: List<StoryRow> = emptyList(), // ranked list (top-5 apps, category apps)
    val listHero: Boolean = false, // render items[0] as a big hero section, the rest as a list below
    val shareLine: String = "",
)

/** The curated highlight reel — the peaks of the day, in narrative order (Wrapped keeps it to the best ~9). */
@Composable
private fun rememberStoryReel(content: TodayContent, topApp: Holding?): List<StoryCard> {
    val accent = LocalCircadianAccent.current
    val name = content.userName.trim()
    val date = remember { LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM")) }
    return remember(content.dayStartMs, content.spentSeconds) {
        val ink = Color(0xFF0C0D12)
        val cover = Color(0xFF0E0E16)
        fun vivid(c: Color) = if (c.luminance() < 0.30f) lerp(c, Color.White, 0.34f) else c
        val apps = content.holdings.filter { it.kind == BucketKind.APP }
        buildList {
            add(StoryCard("YOUR STATEMENT · ${date.uppercase()}", if (name.isEmpty()) "Today,\nsealed." else "$name,\nyour day\nis sealed.", "tap through your day →", cover, Color.White, kind = StoryKind.COVER, motif = StoryMotif.RINGS))
            if (content.spentSeconds > 0) {
                add(StoryCard("YOU SPENT", humanBracket(content.spentSeconds), awakeShareCaption(content.awakePct), vivid(accent), ink, motif = StoryMotif.CONTOURS, shareLine = "I spent ${humanBracket(content.spentSeconds)} on my phone today."))
            }
            // Top apps — the Wrapped centerpiece (a ranked list, #1's brand colour).
            if (apps.isNotEmpty()) {
                val top5 = apps.take(5)
                add(StoryCard("YOUR TOP APPS", "", "${top5.first().label} led the day", vivid(top5.first().brandColorArgb?.let { Color(it) } ?: accent), ink, motif = StoryMotif.STRATA, items = top5.map { StoryRow(it.label, humanBracket(it.seconds), it.icon) }, listHero = true, shareLine = "My top apps today: " + top5.mapIndexed { i, h -> "${i + 1}. ${h.label}" }.joinToString(", ") + "."))
            }
            // Favourite aisle — the #1 category and the apps inside it.
            content.categories.firstOrNull()?.let { cat ->
                add(StoryCard("WHERE IT WENT MOST", cat.category.label, "${humanBracket(cat.seconds)} across ${cat.topApps.size} app${if (cat.topApps.size == 1) "" else "s"}", vivid(categoryColor(cat.category)), ink, motif = StoryMotif.LATTICE, items = cat.topApps.map { StoryRow(it.label, humanBracket(it.seconds), it.icon) }, shareLine = "My top category today: ${cat.category.label}, ${humanBracket(cat.seconds)}."))
            }
            // Favourite time — the hour you lived in the phone most.
            content.rhythm.busiestHour?.takeIf { content.rhythm.busiestSeconds >= 10 * 60 }?.let { h ->
                add(StoryCard("YOUR GOLDEN HOUR", hourRange(h), "${humanBracket(content.rhythm.busiestSeconds)} — your most-lived-in hour", vivid(Color(CircadianAccent.accentAt(h * 60).toInt())), ink, motif = StoryMotif.ARCS, shareLine = "My peak phone hour today: ${hourRange(h)}."))
            }
            content.facts.wakeToTouchMin?.let { m ->
                add(StoryCard("THE DAY WAS THIS OLD WHEN THE PHONE JOINED", "${m}m", wakeTouchCaption(m), vivid(Color(CircadianAccent.accentAt(7 * 60).toInt())), ink, motif = StoryMotif.BLOOM))
            }
            if (content.facts.doormanLabel != null && content.facts.doormanUnlocks >= 5) {
                add(StoryCard("THE DOORMAN", content.facts.doormanLabel!!, doormanCaption(content.facts.doormanLabel!!, content.facts.doormanCount, content.facts.doormanUnlocks), vivid(Color(CircadianAccent.accentAt(9 * 60).toInt())), ink, icon = content.facts.doormanIcon, motif = StoryMotif.ORBIT))
            }
            if (content.sessions.sessions >= 3) {
                add(StoryCard("AVERAGE SITTING", humanBracket(content.sessions.averageSeconds), "across ${content.sessions.sessions} times you picked it up", vivid(Color(CircadianAccent.accentAt(15 * 60).toInt())), ink, motif = StoryMotif.SPINE, shareLine = "My average phone sitting today: ${humanBracket(content.sessions.averageSeconds)}."))
            }
            if (content.bestBreakSeconds >= 45 * 60) {
                add(StoryCard("BEST BREAK", humanBracket(content.bestBreakSeconds), breakDataCaption(content.bestBreakClock, humanBracket(content.bestBreakSeconds)), DuskColors.SealGold, ink, motif = StoryMotif.PEAKS))
            }
            if (content.spentSeconds > 0) {
                add(StoryCard("THE PHONE'S CUT OF YOUR WAKING HOURS", "${content.awakePct}%", awakeShareCaption(content.awakePct), vivid(accent), ink, motif = StoryMotif.MESH, viz = StoryViz.WAFFLE, vizValue = content.awakePct, shareLine = "The phone took ${content.awakePct}% of my waking hours today."))
            }
            if (content.facts.yearDays > 0) {
                add(StoryCard("AT THIS PACE, IN A YEAR", "${content.facts.yearDays} days", yearCaption(content.facts.yearDays), vivid(Color(CircadianAccent.accentAt(TodayViewModel.SEAL_MINUTE).toInt())), ink, motif = StoryMotif.HALFTONE, viz = StoryViz.YEAR_DOTS, vizValue = content.facts.yearDays, shareLine = "At today's pace, that's ${content.facts.yearDays} days of my year on this screen."))
            }
            add(StoryCard("THE BOOKS ARE CLOSED", closerCaption(name), "see you at the next pickup", cover, Color.White, kind = StoryKind.CLOSER, motif = StoryMotif.WAVES))
        }
    }
}

/**
 * The story player (founder: user-paced): full-screen vivid cards advanced by a single floating glass
 * circle — no auto-advance. Fade+scale entry per card, static position bar, per-card image share.
 */
@Composable
private fun StatementStory(content: TodayContent, topApp: Holding?, onFinish: () -> Unit) {
    val cards = rememberStoryReel(content, topApp)
    if (cards.isEmpty()) {
        LaunchedEffect(Unit) { onFinish() }
        return
    }
    val reduced = rememberReducedMotion()
    var index by remember { mutableStateOf(0) }
    val enter = remember { Animatable(0f) }
    // Slow looping phase → the organic motifs drift/flow (fluid design, founder).
    val drift by androidx.compose.animation.core.rememberInfiniteTransition(label = "drift").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            androidx.compose.animation.core.tween(9000, easing = androidx.compose.animation.core.LinearEasing),
        ),
        label = "phase",
    )
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val shareLayer = rememberGraphicsLayer()

    fun go(to: Int) {
        when {
            to < 0 -> {}
            to >= cards.size -> onFinish()
            else -> index = to
        }
    }

    LaunchedEffect(index) {
        enter.snapTo(0f)
        enter.animateTo(1f, tween(if (reduced) 0 else 460, easing = androidx.compose.animation.core.EaseOutCubic))
    }

    val card = cards[index]
    val chrome = card.ink
    Box(Modifier.fillMaxSize().background(card.bg)) {
        // The card body — recorded (with its bg) so Share exports the clean card, no chrome.
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = enter.value
                    val s = 0.95f + 0.05f * enter.value
                    scaleX = s; scaleY = s
                }
                .drawWithContent {
                    shareLayer.record { this@drawWithContent.drawContent() }
                    drawLayer(shareLayer)
                },
        ) {
            StoryCardBody(card, if (reduced) 0f else drift)
        }

        // Instagram-style tap zones: left third → back, right two-thirds → next (chrome/buttons sit on top).
        Row(Modifier.fillMaxSize()) {
            Box(
                Modifier.weight(1f).fillMaxHeight().clickable(
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                    indication = null,
                ) { go(index - 1) },
            )
            Box(
                Modifier.weight(2f).fillMaxHeight().clickable(
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                    indication = null,
                ) { go(index + 1) },
            )
        }

        // Top chrome: static position bar + back + close (never captured).
        Column(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 14.dp, vertical = 10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                cards.indices.forEach { i ->
                    Box(Modifier.weight(1f).height(3.dp).clip(RoundedCornerShape(2.dp)).background(chrome.copy(alpha = if (i <= index) 0.9f else 0.25f)))
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.weight(1f))
                Text(
                    "✕",
                    style = MaterialTheme.typography.titleMedium,
                    color = chrome.copy(alpha = 0.8f),
                    modifier = Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onFinish).padding(8.dp),
                )
            }
        }

        // Bottom: just the share actions, lifted well clear of the card's baked-in DUSK branding.
        // (Navigation is by tapping left/right; DUSK + tagline live inside the captured card itself.)
        Box(Modifier.align(Alignment.BottomStart).fillMaxWidth().navigationBarsPadding().padding(start = 20.dp, end = 20.dp, bottom = 58.dp)) {
            if (card.kind == StoryKind.STAT) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "share",
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = SpaceGroteskFamily),
                        color = chrome,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(chrome.copy(alpha = 0.14f))
                            .clickable {
                                scope.launch {
                                    val bmp = shareLayer.toImageBitmap()
                                    shareStatementImage(ctx, bmp, (card.shareLine.ifEmpty { "${card.figure} — ${card.line}" }) + "\nMy day, tracked with Dusk.")
                                }
                            }
                            .padding(horizontal = 16.dp, vertical = 9.dp),
                    )
                    if (remember { instagramInstalled(ctx) }) {
                        Text(
                            "Instagram Story",
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = SpaceGroteskFamily),
                            color = card.bg,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(chrome.copy(alpha = 0.92f))
                                .clickable { scope.launch { shareToInstagramStory(ctx, shareLayer.toImageBitmap()) } }
                                .padding(horizontal = 16.dp, vertical = 9.dp),
                        )
                    }
                }
            } else {
                Text(
                    "skip to the statement ›",
                    style = MaterialTheme.typography.labelLarge,
                    color = chrome.copy(alpha = 0.6f),
                    modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable(onClick = onFinish).padding(vertical = 4.dp),
                )
            }
        }
    }
}

/** One full-screen story card: an organic motif watermark, kicker, a featured viz or huge figure, the wit. */
@Composable
private fun StoryCardBody(card: StoryCard, phase: Float) {
    Box(
        Modifier
            .fillMaxSize()
            .background(card.bg)
            .drawBehind { drawStoryMotif(card.motif, card.ink.copy(alpha = 0.09f), phase) }
            .padding(28.dp),
    ) {
        // The organic motif IS the watermark now — no repeating ghost-number echo (founder).
        Column(
            Modifier.align(Alignment.CenterStart).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(if (card.kind == StoryKind.COVER) 20.dp else 16.dp),
        ) {
            if (card.kind == StoryKind.COVER) StampBadge("SEALED", pressed = true)
            Text(card.kicker, style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp), color = card.ink.copy(alpha = 0.65f))
            when {
                card.kind != StoryKind.STAT -> {
                    Text(
                        card.figure,
                        style = MaterialTheme.typography.displayMedium.copy(fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold, lineHeight = 46.sp),
                        color = card.ink,
                    )
                    Text(card.line, style = MaterialTheme.typography.titleMedium.copy(fontFamily = SpaceGroteskFamily), color = card.ink.copy(alpha = 0.7f))
                }
                card.items.isNotEmpty() && card.listHero -> {
                    // Two-section card (founder): #1 as its own hero on top, the rest as a list below.
                    val hero = card.items.first()
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        if (hero.icon != null) Image(hero.icon, null, Modifier.size(64.dp).clip(RoundedCornerShape(18.dp)))
                        Column(Modifier.weight(1f).padding(start = 16.dp)) {
                            Text("#1 · MOST USED", style = MaterialTheme.typography.labelSmall, color = card.ink.copy(alpha = 0.55f))
                            Text(hero.label, style = MaterialTheme.typography.displaySmall.copy(fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold), color = card.ink, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                            Text(hero.value, style = MaterialTheme.typography.titleLarge.copy(fontFamily = SpaceGroteskFamily), color = card.ink)
                        }
                    }
                    if (card.items.size > 1) {
                        Box(Modifier.fillMaxWidth().height(1.dp).background(card.ink.copy(alpha = 0.16f)))
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                            card.items.drop(1).forEachIndexed { i, row ->
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                    Text("${i + 2}", style = MaterialTheme.typography.titleMedium.copy(fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold), color = card.ink.copy(alpha = 0.42f), modifier = Modifier.width(26.dp))
                                    if (row.icon != null) {
                                        Image(row.icon, null, Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)))
                                        Spacer(Modifier.width(12.dp))
                                    } else {
                                        Spacer(Modifier.width(6.dp))
                                    }
                                    Text(row.label, style = MaterialTheme.typography.bodyLarge.copy(fontFamily = SpaceGroteskFamily), color = card.ink, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                    Text(row.value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = card.ink)
                                }
                            }
                        }
                    }
                    Text(card.line, style = MaterialTheme.typography.titleMedium.copy(fontFamily = SpaceGroteskFamily), color = card.ink.copy(alpha = 0.72f))
                }
                card.items.isNotEmpty() -> {
                    // A Wrapped-style ranked list (a category's apps) under its name.
                    if (card.figure.isNotBlank()) {
                        Text(card.figure, style = MaterialTheme.typography.displayMedium.copy(fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold, lineHeight = 44.sp), color = card.ink)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
                        card.items.forEachIndexed { i, row ->
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Text("${i + 1}", style = MaterialTheme.typography.titleLarge.copy(fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold), color = card.ink.copy(alpha = 0.42f), modifier = Modifier.width(30.dp))
                                if (row.icon != null) {
                                    Image(row.icon, null, Modifier.size(38.dp).clip(RoundedCornerShape(11.dp)))
                                    Spacer(Modifier.width(12.dp))
                                } else {
                                    Spacer(Modifier.width(6.dp))
                                }
                                Text(row.label, style = MaterialTheme.typography.titleMedium.copy(fontFamily = SpaceGroteskFamily), color = card.ink, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                Text(row.value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = card.ink)
                            }
                        }
                    }
                    Text(card.line, style = MaterialTheme.typography.titleMedium.copy(fontFamily = SpaceGroteskFamily), color = card.ink.copy(alpha = 0.72f))
                }
                card.viz != StoryViz.NONE -> {
                    // The figure sits atop its own real data visual (the "dots of everyday").
                    Text(card.figure, style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Bold, fontSize = 60.sp), color = card.ink)
                    StoryVizVisual(card.viz, card.vizValue, card.ink, phase)
                    Text(card.line, style = MaterialTheme.typography.titleMedium.copy(fontFamily = SpaceGroteskFamily), color = card.ink.copy(alpha = 0.9f))
                }
                else -> {
                    if (card.icon != null) Image(card.icon, null, Modifier.size(52.dp).clip(RoundedCornerShape(15.dp)))
                    GhostFigure(card.figure, maxSize = 96.sp, color = card.ink, align = TextAlign.Start, modifier = Modifier.fillMaxWidth())
                    Text(
                        card.line,
                        style = MaterialTheme.typography.headlineSmall.copy(fontFamily = SpaceGroteskFamily, fontSize = 23.sp, lineHeight = 30.sp),
                        color = card.ink.copy(alpha = 0.92f),
                    )
                }
            }
        }
        // Branding baked INTO the captured card, so a shared image reads as "my phone usage, from Dusk".
        if (card.kind == StoryKind.STAT) {
            Row(Modifier.align(Alignment.BottomStart).navigationBarsPadding(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "DUSK",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = SpaceGroteskFamily, letterSpacing = 2.5.sp, fontWeight = FontWeight.Bold),
                    color = card.ink,
                )
                Text(
                    "   ·   my screen time, itemized",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = SpaceGroteskFamily),
                    color = card.ink.copy(alpha = 0.62f),
                )
            }
        }
    }
}

/** The featured data visual on a story card — the year field of dots, or the waking-hours waffle. */
@Composable
private fun StoryVizVisual(viz: StoryViz, value: Int, ink: Color, phase: Float) {
    when (viz) {
        StoryViz.YEAR_DOTS -> androidx.compose.foundation.Canvas(Modifier.fillMaxWidth().aspectRatio(30f / 13f)) {
            val cols = 30
            val gap = 4.dp.toPx()
            val d = (size.width - gap * (cols - 1)) / cols
            for (i in 0 until 365) {
                val row = i / cols; val col = i % cols
                // a gentle wave of brightness travels through the field
                val lit = i < value
                val tw = 0.5f + 0.5f * kotlin.math.sin(phase * 6.2832f + i * 0.20f)
                drawCircle(
                    color = if (lit) ink.copy(alpha = 0.55f + 0.45f * tw) else ink.copy(alpha = 0.12f),
                    radius = d * 0.40f,
                    center = androidx.compose.ui.geometry.Offset(col * (d + gap) + d / 2, row * (d + gap) + d / 2),
                )
            }
        }
        StoryViz.WAFFLE -> androidx.compose.foundation.Canvas(Modifier.size(210.dp)) {
            val gap = 4.dp.toPx()
            val cell = (size.width - gap * 9) / 10
            val r = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx())
            for (i in 0 until 100) {
                val row = i / 10; val col = i % 10
                drawRoundRect(
                    color = if (i < value) ink else ink.copy(alpha = 0.14f),
                    topLeft = androidx.compose.ui.geometry.Offset(col * (cell + gap), row * (cell + gap)),
                    size = androidx.compose.ui.geometry.Size(cell, cell),
                    cornerRadius = r,
                )
            }
        }
        StoryViz.NONE -> {}
    }
}

/** Generative organic watermark motifs (contours, water, mountains, sunrise arcs, ripples). Draw-phase. */
private fun DrawScope.drawStoryMotif(motif: StoryMotif, color: Color, phase: Float) {
    val w = size.width
    val h = size.height
    val tau = 6.2832f
    when (motif) {
        StoryMotif.CONTOURS -> {
            val lines = 16
            val amp = h * 0.045f
            for (i in 0..lines) {
                val baseY = h * (i / lines.toFloat())
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(0f, baseY)
                    var x = 0f
                    val step = w / 40f
                    while (x <= w) {
                        val y = baseY + amp * kotlin.math.sin(x / w * tau * 2f + phase * tau + i * 0.5f)
                        lineTo(x, y); x += step
                    }
                }
                drawPath(path, color, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5.dp.toPx()))
            }
        }
        StoryMotif.WAVES -> {
            for (b in 0 until 5) {
                val baseY = h * (0.5f + b * 0.11f)
                val amp = h * 0.03f
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(0f, h); lineTo(0f, baseY)
                    var x = 0f
                    val step = w / 40f
                    while (x <= w) {
                        lineTo(x, baseY + amp * kotlin.math.sin(x / w * tau * 1.4f + phase * tau + b * 0.7f)); x += step
                    }
                    lineTo(w, h); close()
                }
                drawPath(path, color.copy(alpha = color.alpha * (0.35f + b * 0.12f)))
            }
        }
        StoryMotif.PEAKS -> {
            val heights = listOf(0.30f, 0.62f, 0.40f, 0.78f, 0.5f, 0.9f, 0.55f)
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, h)
                heights.forEachIndexed { i, ph -> lineTo(w * (i / (heights.size - 1f)), h * (1f - ph)) }
                lineTo(w, h); close()
            }
            drawPath(path, color)
        }
        StoryMotif.ARCS -> {
            val cx = w * 0.5f; val cy = h * 1.02f
            for (i in 1..8) {
                val r = size.minDimension * (0.13f * i) * (1f + 0.02f * kotlin.math.sin(phase * tau))
                drawArc(color, 180f, 180f, false, topLeft = androidx.compose.ui.geometry.Offset(cx - r, cy - r), size = androidx.compose.ui.geometry.Size(r * 2, r * 2), style = androidx.compose.ui.graphics.drawscope.Stroke(1.5.dp.toPx()))
            }
        }
        StoryMotif.RINGS -> {
            val cx = w * 0.82f; val cy = h * 0.22f
            for (i in 1..9) {
                val r = size.minDimension * (0.12f * i) * (1f + 0.015f * kotlin.math.sin(phase * tau + i))
                drawCircle(color, r, androidx.compose.ui.geometry.Offset(cx, cy), style = androidx.compose.ui.graphics.drawscope.Stroke(1.5.dp.toPx()))
            }
        }
        StoryMotif.MESH -> {
            // A gently warped wireframe grid — quiet, technical.
            val stroke = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx())
            val cols = 8; val rows = 15
            for (c in 0..cols) {
                val x = w * c / cols
                val dx = w * 0.03f * kotlin.math.sin(phase * tau + c * 0.6f)
                drawLine(color, androidx.compose.ui.geometry.Offset(x - dx, 0f), androidx.compose.ui.geometry.Offset(x + dx, h), stroke.width)
            }
            for (r in 0..rows) {
                val y = h * r / rows
                drawLine(color.copy(alpha = color.alpha * 0.7f), androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(w, y), stroke.width)
            }
        }
        StoryMotif.STRATA -> {
            // Sediment bands — many thin wavy layers stacked (the ledger's strata).
            for (b in 0 until 9) {
                val baseY = h * (0.22f + b * 0.085f)
                val amp = h * 0.010f
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(0f, baseY)
                    var x = 0f; val step = w / 48f
                    while (x <= w) { lineTo(x, baseY + amp * kotlin.math.sin(x / w * tau * 2.2f + phase * tau + b)); x += step }
                }
                drawPath(path, color.copy(alpha = color.alpha * (0.5f + 0.05f * b)), style = androidx.compose.ui.graphics.drawscope.Stroke(1.2.dp.toPx()))
            }
        }
        StoryMotif.ORBIT -> {
            // Tilted orbital ellipses around a low point.
            val cx = w * 0.72f; val cy = h * 0.74f
            for (i in 1..5) {
                val rx = size.minDimension * 0.18f * i
                val ry = rx * 0.42f
                rotate(28f + 8f * kotlin.math.sin(phase * tau + i), androidx.compose.ui.geometry.Offset(cx, cy)) {
                    drawOval(color, topLeft = androidx.compose.ui.geometry.Offset(cx - rx, cy - ry), size = androidx.compose.ui.geometry.Size(rx * 2, ry * 2), style = androidx.compose.ui.graphics.drawscope.Stroke(1.5.dp.toPx()))
                }
            }
        }
        StoryMotif.BLOOM -> {
            // A sunburst of rays from the top-left corner.
            val cx = w * 0.12f; val cy = h * 0.08f
            val rays = 26
            for (i in 0 until rays) {
                val a = (i / rays.toFloat()) * (tau * 0.42f) + 0.15f
                val len = size.minDimension * (0.7f + 0.12f * kotlin.math.sin(phase * tau + i * 0.5f))
                drawLine(color, androidx.compose.ui.geometry.Offset(cx, cy), androidx.compose.ui.geometry.Offset(cx + len * kotlin.math.cos(a), cy + len * kotlin.math.sin(a)), 1.dp.toPx())
            }
        }
        StoryMotif.LATTICE -> {
            // Diagonal crosshatch weave.
            val stroke = 1.dp.toPx()
            val gap = w * 0.12f
            var d = -h
            while (d < w + h) {
                val sh = gap * 0.15f * kotlin.math.sin(phase * tau + d / gap)
                drawLine(color, androidx.compose.ui.geometry.Offset(d + sh, 0f), androidx.compose.ui.geometry.Offset(d + h + sh, h), stroke)
                drawLine(color.copy(alpha = color.alpha * 0.6f), androidx.compose.ui.geometry.Offset(w - d - sh, 0f), androidx.compose.ui.geometry.Offset(w - d - h - sh, h), stroke)
                d += gap
            }
        }
        StoryMotif.SPINE -> {
            // Vertical reeds of varying height from the base (a quiet equalizer).
            val bars = 26
            for (i in 0..bars) {
                val x = w * i / bars
                val ph = 0.35f + 0.5f * kotlin.math.abs(kotlin.math.sin(i * 0.7f + phase * tau))
                drawLine(color, androidx.compose.ui.geometry.Offset(x, h), androidx.compose.ui.geometry.Offset(x, h * (1f - ph * 0.55f)), 2.dp.toPx())
            }
        }
        StoryMotif.HALFTONE -> {
            // A field of dots whose size swells in a slow diagonal wave.
            val cols = 13; val gap = w / cols
            var y = gap * 0.5f
            while (y < h) {
                var x = gap * 0.5f
                while (x < w) {
                    val s = 0.5f + 0.5f * kotlin.math.sin((x + y) / w * tau * 1.6f + phase * tau)
                    drawCircle(color, gap * 0.10f + gap * 0.16f * s, androidx.compose.ui.geometry.Offset(x, y))
                    x += gap
                }
                y += gap
            }
        }
        StoryMotif.NONE -> {}
    }
}

/** Bottom-of-scroll CTA: replay the full-screen story (where per-card sharing lives). */
@Composable
private fun ReplayStoryCard(onReplay: () -> Unit) {
    val accent = LocalCircadianAccent.current
    val shape = RoundedCornerShape(20.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(lerp(accent, DuskColors.Base, 0.82f))
            .border(1.dp, accent.copy(alpha = 0.30f), shape)
            .clickable(onClick = onReplay)
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(46.dp).clip(androidx.compose.foundation.shape.CircleShape).background(accent.copy(alpha = 0.16f)).border(1.5.dp, accent, androidx.compose.foundation.shape.CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text("▶", style = MaterialTheme.typography.titleMedium, color = accent)
        }
        Column(Modifier.weight(1f).padding(start = 14.dp)) {
            Text("REPLAY YOUR STATEMENT", style = MaterialTheme.typography.labelSmall, color = DuskColors.TextFaint)
            Text("play it back — and share the moments", style = MaterialTheme.typography.titleMedium.copy(fontFamily = SpaceGroteskFamily), color = DuskColors.TextHigh)
        }
    }
}

/** Writes [bitmap] to a shareable PNG and returns its FileProvider content Uri. */
private fun saveShareBitmap(context: android.content.Context, bitmap: ImageBitmap): android.net.Uri {
    val dir = java.io.File(context.cacheDir, "shared").apply { mkdirs() }
    val file = java.io.File(dir, "dusk-statement.png")
    // toImageBitmap() hands back a HARDWARE bitmap; copy to software ARGB_8888 so the PNG exports full,
    // clean pixels (crisp HD share, no readback artefacts).
    val src = bitmap.asAndroidBitmap()
    val soft = if (src.config == android.graphics.Bitmap.Config.HARDWARE) src.copy(android.graphics.Bitmap.Config.ARGB_8888, false) else src
    file.outputStream().use { soft.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    return androidx.core.content.FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}

/** Opens the system share sheet as an IMAGE — every app (IG story/post, WhatsApp, X, LinkedIn…) takes it. */
private fun shareStatementImage(context: android.content.Context, bitmap: ImageBitmap, caption: String) {
    runCatching {
        val uri = saveShareBitmap(context, bitmap)
        val send = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(android.content.Intent.EXTRA_STREAM, uri)
            putExtra(android.content.Intent.EXTRA_TEXT, caption)
            addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(android.content.Intent.createChooser(send, "Share your statement").apply {
            addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    }
}

/** True when Instagram is installed (so we can offer the direct Story deep-link). */
private fun instagramInstalled(context: android.content.Context): Boolean =
    runCatching { context.packageManager.getPackageInfo("com.instagram.android", 0); true }.getOrDefault(false)

/** Direct deep-link into the Instagram Stories composer with the card as the background (Spotify-style). */
private fun shareToInstagramStory(context: android.content.Context, bitmap: ImageBitmap) {
    runCatching {
        val uri = saveShareBitmap(context, bitmap)
        val intent = android.content.Intent("com.instagram.share.ADD_TO_STORY").apply {
            setDataAndType(uri, "image/png")
            setPackage("com.instagram.android")
            putExtra("source_application", context.packageName)
            addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.grantUriPermission("com.instagram.android", uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        if (intent.resolveActivity(context.packageManager) != null) {
            context.startActivity(intent)
        } else {
            shareStatementImage(context, bitmap, "My day, tracked with Dusk.") // fallback to the sheet
        }
    }.onFailure { shareStatementImage(context, bitmap, "My day, tracked with Dusk.") }
}

/** The statement signs off — self-aware, the last words signed in the day's ink (the live accent). */
@Composable
private fun CloserCard(name: String) {
    val accent = LocalCircadianAccent.current
    val caption = remember(name) { closerCaption(name) }
    val shape = RoundedCornerShape(20.dp)
    val annotated = remember(caption, accent) {
        val words = caption.split(" ")
        val split = (words.size - 3).coerceAtLeast(0)
        buildAnnotatedString {
            withStyle(SpanStyle(color = Color(0xFFECECF1))) { append(words.take(split).joinToString(" ") + if (split > 0) " " else "") }
            withStyle(SpanStyle(color = accent)) { append(words.drop(split).joinToString(" ")) }
        }
    }
    Box(
        Modifier.fillMaxWidth().clip(shape).background(DuskColors.Card).border(1.dp, Color.White.copy(alpha = 0.05f), shape).padding(vertical = 26.dp, horizontal = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            annotated,
            style = MaterialTheme.typography.titleLarge.copy(fontFamily = SpaceGroteskFamily, lineHeight = 28.sp),
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * "Where it went" — the allocation tape, then a **card per category** with its top app featured (same
 * anatomy as the most-used card, ink surface; the category's palette dot/label carries the colour).
 */
@Composable
private fun CategoriesSection(categories: List<CategoryRowUi>) {
    val total = categories.sumOf { it.seconds }.coerceAtLeast(1)
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionRule("WHERE IT WENT")
        Row(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp))) {
            categories.forEach { c ->
                Box(Modifier.weight(c.seconds.toFloat()).fillMaxHeight().background(categoryColor(c.category)))
            }
        }
        categories.take(6).forEach { c -> CategoryCard(c, total) }
    }
}

/**
 * One category as a card: the category itself is the headline (name in its colour + time + share), its
 * top app inline — and tapping expands it into mini cards for its most-used apps (up to 3).
 */
@Composable
private fun CategoryCard(c: CategoryRowUi, totalSeconds: Long) {
    var open by remember(c.category) { mutableStateOf(false) }
    val catColor = categoryColor(c.category)
    // The card wears its category's colour (founder call) — deepened so off-white ink stays crisp.
    val cardColor = lerp(catColor, DuskColors.Base, 0.42f)
    val top = c.topApps.firstOrNull()
    val shape = RoundedCornerShape(20.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(cardColor)
            .border(1.dp, Color.White.copy(alpha = 0.08f), shape)
            .clickable { open = !open }
            .animateContentSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // The category IS the headline.
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(12.dp).clip(RoundedCornerShape(50)).background(catColor))
            Text(
                c.category.label,
                style = MaterialTheme.typography.titleLarge,
                color = DuskColors.TextHigh,
                modifier = Modifier.weight(1f).padding(start = 12.dp),
            )
            Column(horizontalAlignment = Alignment.End) {
                Text(humanBracket(c.seconds), style = MaterialTheme.typography.titleMedium, color = DuskColors.TextHigh)
                Text(
                    "${c.seconds * 100 / totalSeconds}% of screen time",
                    style = MaterialTheme.typography.bodySmall,
                    color = DuskColors.TextMedium,
                )
            }
        }
        if (!open && top != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (top.icon != null) {
                    Image(top.icon, null, Modifier.size(30.dp).clip(RoundedCornerShape(9.dp)))
                    Spacer(Modifier.width(10.dp))
                }
                Text(
                    top.label,
                    style = MaterialTheme.typography.titleSmall,
                    color = DuskColors.TextHigh,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(humanBracket(top.seconds), style = MaterialTheme.typography.titleSmall, color = DuskColors.TextHigh)
                Text("  ▾", style = MaterialTheme.typography.labelLarge, color = DuskColors.TextFaint)
            }
        }
        if (open) {
            c.topApps.take(3).forEach { app ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (app.icon != null) {
                        Image(app.icon, null, Modifier.size(30.dp).clip(RoundedCornerShape(9.dp)))
                        Spacer(Modifier.width(10.dp))
                    }
                    Text(
                        app.label,
                        style = MaterialTheme.typography.titleSmall,
                        color = DuskColors.TextHigh,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(humanBracket(app.seconds), style = MaterialTheme.typography.titleSmall, color = DuskColors.TextHigh)
                }
            }
            Text("tap to fold", style = MaterialTheme.typography.labelSmall, color = DuskColors.TextFaint)
        }
    }
}

/** Hour index → "9–10 pm" range label. */
private fun hourRange(h: Int): String {
    fun f(x: Int): String {
        val ampm = if (x % 24 < 12) "am" else "pm"
        val v = x % 12
        return "${if (v == 0) 12 else v} $ampm"
    }
    return "${f(h)}–${f(h + 1)}"
}

/** Fable's muted category palette — adjacency colour only, never a good/bad signal, always labelled. */
private fun categoryColor(c: Category): Color = when (c) {
    Category.Social -> Color(0xFFC77E93)
    Category.Entertainment -> Color(0xFFC98A6B)
    Category.Communication -> Color(0xFF6FA3C9)
    Category.Productivity -> Color(0xFF7C8DA4)
    Category.Learning -> Color(0xFF6FAE94)
    Category.Gaming -> Color(0xFF9B84C6)
    Category.News -> Color(0xFFB3A175)
    Category.Shopping -> Color(0xFFA87FA6)
    Category.Finance -> Color(0xFFA98F58)
    Category.Health -> Color(0xFF8AAA7C)
    Category.Navigation -> Color(0xFF5F9E9B)
    Category.Utilities -> Color(0xFF7E838F)
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun LedgerRow(h: Holding) {
    // Tap a merchant → every visit's exact time (founder: "show when exactly I opened it").
    var open by remember(h.key) { mutableStateOf(false) }
    Column(
        Modifier
            .fillMaxWidth()
            .then(if (h.openMinutes.isNotEmpty()) Modifier.clickable { open = !open } else Modifier)
            .animateContentSize(),
    ) {
        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            if (h.icon != null) {
                Image(h.icon, null, Modifier.size(36.dp).clip(RoundedCornerShape(11.dp)))
            } else {
                Monogram(h.label)
            }
            Column(Modifier.weight(1f).padding(start = 14.dp, end = 12.dp)) {
                Text(
                    h.label,
                    style = MaterialTheme.typography.bodyLarge,
                    color = DuskColors.TextHigh,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!h.installed) { Spacer(Modifier.height(3.dp)); UninstalledTag() }
                if (h.openMinutes.isNotEmpty()) {
                    Text(
                        "opened ${h.openMinutes.size}× ${if (open) "▴" else "▾"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = DuskColors.TextFaint,
                    )
                }
            }
            Text(humanBracket(h.seconds), style = MaterialTheme.typography.titleMedium, color = DuskColors.TextHigh)
        }
        if (open && h.openMinutes.isNotEmpty()) {
            androidx.compose.foundation.layout.FlowRow(
                Modifier.fillMaxWidth().padding(start = 50.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                h.openMinutes.forEach { m ->
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(DuskColors.Elevated)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Text(minuteClock(m), style = MaterialTheme.typography.labelMedium, color = DuskColors.TextMedium)
                    }
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(DuskColors.Hairline))
    }
}

/** Minute-of-day → "1:04 pm". */
private fun minuteClock(m: Int): String {
    val h24 = m / 60
    val min = m % 60
    val ampm = if (h24 < 12) "am" else "pm"
    val h = (h24 % 12).let { if (it == 0) 12 else it }
    return "%d:%02d %s".format(h, min, ampm)
}

@Composable
private fun Monogram(label: String) {
    Box(
        Modifier.size(36.dp).clip(RoundedCornerShape(11.dp)).background(DuskColors.Elevated),
        contentAlignment = Alignment.Center,
    ) {
        Text(label.take(1).uppercase(), style = MaterialTheme.typography.titleMedium, color = DuskColors.TextMedium)
    }
}

@Composable
private fun EmptyLedger(loaded: Boolean) {
    Text(
        if (loaded) "No screen time yet today." else "Reading your day…",
        style = MaterialTheme.typography.bodyMedium,
        color = DuskColors.TextMedium,
        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun PermissionPrompt(onGrant: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Your day is already spending.", style = MaterialTheme.typography.headlineMedium, color = DuskColors.TextHigh, textAlign = TextAlign.Center)
        Spacer(Modifier.height(14.dp))
        Text(
            "Dusk reads Android's Usage Access to show where your time goes. It stays on your phone; nothing leaves it.",
            style = MaterialTheme.typography.bodyLarge, color = DuskColors.TextMedium, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(28.dp))
        Button(onClick = onGrant, colors = ButtonDefaults.buttonColors(containerColor = DuskColors.IndigoAnchor, contentColor = DuskColors.Base)) {
            Text("Grant Usage Access")
        }
    }
}

@Composable
private fun PillOn(ink: Color, text: String) {
    Box(Modifier.clip(RoundedCornerShape(50)).background(ink.copy(alpha = 0.14f)).padding(horizontal = 10.dp, vertical = 4.dp)) {
        Text(text, style = MaterialTheme.typography.labelSmall, color = ink)
    }
}

/**
 * The hero's exclusive glass (founder direction): a bright rich SOLID colour with one **uniform** milky
 * frost film over it — like the nav bar's frosted glass. No gradients, no light-glow spots, no
 * lighter-top/darker-bottom shading; just colour + an even frost + a glass rim.
 */
private fun Modifier.frostedGlass(color: Color, shape: Shape): Modifier = this
    .clip(shape)
    .drawBehind {
        drawRect(color)                              // the bright, rich, solid colour
        drawRect(Color.White.copy(alpha = 0.22f))    // one even frost film — uniform, navbar-style
    }
    .border(1.dp, Color.White.copy(alpha = 0.35f), shape)

/**
 * The seal ritual (seal design §3): the live hero drains to document neutral, the ghost date watermarks
 * in, the gold stamp lands with a spring + heavy haptic, and the label becomes THE DAY'S STATEMENT.
 * One master timeline; tap anywhere skips; reduce-motion = short crossfade + the haptic.
 */
@Composable
private fun SealingRitual(spentSeconds: Long, onDone: () -> Unit) {
    val accent = LocalCircadianAccent.current
    val reduced = rememberReducedMotion()
    val haptic = rememberHapticTick()
    val scope = rememberCoroutineScope()
    val date = remember { LocalDate.now().format(DateTimeFormatter.ofPattern("EEE d MMM")) }
    val p = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        if (reduced) {
            p.snapTo(1f)
            haptic()
            delay(500)
        } else {
            runCatching { p.animateTo(1f, tween(2100)) }
            delay(300)
        }
        onDone()
    }
    // Haptics on the beats: a tick when the page rules off, a double at the stamp's impact.
    LaunchedEffect(Unit) {
        var ruled = false
        var stamped = false
        snapshotFlow { p.value }.collect { v ->
            if (!ruled && v >= 0.17f) { ruled = true; haptic() }
            if (!stamped && v >= 0.62f) { stamped = true; haptic(); haptic() }
        }
    }

    fun phase(a: Float, b: Float) = ((p.value - a) / (b - a)).coerceIn(0f, 1f)
    val drain = phase(0.24f, 0.50f)
    val cardColor = lerp(accent, DuskColors.Card, drain)
    val ink = lerp(Color(0xFF0C0D12), DuskColors.TextHigh, drain)
    val shape = RoundedCornerShape(30.dp)

    Box(
        Modifier
            .fillMaxSize()
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                scope.launch { p.snapTo(1f) }
            }
            .padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column {
            // The rule-off: the accountant rules the page before sealing it.
            Box(Modifier.fillMaxWidth(phase(0f, 0.17f)).height(1.dp).background(DuskColors.HairlineStrong))
            Spacer(Modifier.height(28.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .drawBehind {
                        drawRect(cardColor)
                        drawRect(Color.White.copy(alpha = 0.22f * (1f - drain))) // the frost lifts as it drains
                    }
                    .border(1.dp, Color.White.copy(alpha = 0.08f), shape)
                    .padding(24.dp),
            ) {
                GhostFigure(
                    date.uppercase(),
                    maxSize = 56.sp,
                    color = Color.White.copy(alpha = 0.08f * phase(0.43f, 0.55f)),
                    align = TextAlign.Start,
                    modifier = Modifier.align(Alignment.TopStart).fillMaxWidth().padding(top = 6.dp),
                )
                Column {
                    Box {
                        Text(
                            "SPENT TODAY",
                            style = MaterialTheme.typography.labelSmall,
                            color = ink.copy(alpha = 0.65f * (1f - phase(0.74f, 1f))),
                        )
                        Text(
                            "THE DAY'S STATEMENT",
                            style = MaterialTheme.typography.labelSmall,
                            color = DuskColors.SealGold.copy(alpha = phase(0.74f, 1f)),
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        humanBracket(spentSeconds),
                        style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = ink,
                    )
                }
                val sp = phase(0.52f, 0.74f)
                if (sp > 0f) {
                    StampBadge(
                        date,
                        pressed = true,
                        rotate = false,
                        modifier = Modifier.align(Alignment.TopEnd).graphicsLayer {
                            alpha = sp
                            val s = 1.4f - 0.4f * sp
                            scaleX = s; scaleY = s
                            rotationZ = -4f * sp
                        },
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
            Text(
                "sealing the day…",
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = SpaceGroteskFamily, lineHeight = 28.sp),
                color = DuskColors.TextMedium.copy(alpha = 1f - phase(0.8f, 1f)),
            )
        }
    }
}

/** The wax seal, both ends of the day: outline = not yet (the teaser), pressed = the record (−4°). */
@Composable
private fun StampBadge(
    text: String,
    pressed: Boolean,
    modifier: Modifier = Modifier,
    rotate: Boolean = pressed,
    color: Color = DuskColors.SealGold,
) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier
            .then(if (rotate) Modifier.graphicsLayer { rotationZ = -4f } else Modifier)
            .clip(shape)
            .background(if (pressed) color.copy(alpha = 0.14f) else Color.Transparent)
            .border(1.5.dp, color, shape)
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        Text(
            text.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = color,
        )
    }
}

/**
 * Day mode's closer: the statement's open loop (seal §2.3) — a gold-lit invitation card. Deep gold-tinted
 * surface, the unpressed wax stamp, a ghost "11" bleeding off the edge: something is clearly waiting.
 */
@Composable
private fun TeaserRow(isFirstDay: Boolean, minuteOfDay: Int, sealMinute: Int, armed: Boolean, sealed: Boolean = false, onOpenSeal: () -> Unit) {
    val line = when {
        sealed -> "sealed for the night — tap to read it again"
        armed -> "tap to seal the day and read it"
        else -> remember(minuteOfDay >= sealMinute - 120) { teaserLine(isFirstDay, minuteOfDay, sealMinute) }
    }
    val label = when {
        sealed -> "THE DAY'S STATEMENT"
        armed -> "THE STATEMENT IS READY"
        minuteOfDay >= sealMinute - 15 -> "SEALS IN ${sealMinute - minuteOfDay}M — LAST ENTRIES POSTING"
        minuteOfDay >= sealMinute - 120 -> {
            val left = sealMinute - minuteOfDay
            "SEALS IN ${left / 60}H ${left % 60}M"
        }
        else -> "THE DAY'S STATEMENT · TONIGHT AT ${revealClockLabel(sealMinute)}"
    }
    // The teaser wears TONIGHT's colour. Before the reveal: a rich deep violet. At reveal it LIGHTS UP —
    // the full bright anchor, and the tap (never the clock) opens the statement.
    val nightViolet = Color(CircadianAccent.accentAt(sealMinute).toInt())
    val cardColor = if (armed) nightViolet else lerp(nightViolet, DuskColors.Base, 0.45f)
    val shape = RoundedCornerShape(22.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(cardColor)
            .border(1.dp, Color.White.copy(alpha = if (armed) 0.28f else 0.10f), shape)
            .then(if (armed) Modifier.clickable(onClick = onOpenSeal) else Modifier),
    ) {
        // The ghost reveal-hour — oversized, whispering what's coming; fully inside the card.
        val ink = if (armed) Color(0xFF0C0D12) else DuskColors.TextHigh
        Text(
            revealHourLabel(sealMinute),
            style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.SemiBold, fontSize = 100.sp),
            color = ink.copy(alpha = 0.10f),
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 10.dp),
        )
        Row(
            Modifier.padding(horizontal = 18.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StampBadge(if (armed) "SEAL" else revealClockLabel(sealMinute), pressed = armed, color = ink)
            Column(Modifier.padding(start = 14.dp)) {
                Text(label, style = MaterialTheme.typography.labelMedium, color = ink.copy(alpha = 0.85f))
                Spacer(Modifier.height(3.dp))
                Text(
                    line,
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = SpaceGroteskFamily, lineHeight = 28.sp),
                    color = ink,
                )
            }
        }
    }
}

/** The statement scroll's top bar: leave to the day (left) + replay the full-screen story (right). */
@Composable
private fun StatementTopBar(onExit: () -> Unit, onReplay: () -> Unit) {
    val accent = LocalCircadianAccent.current
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Row(
            Modifier.clip(RoundedCornerShape(12.dp)).clickable(onClick = onExit).padding(vertical = 6.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("‹", style = MaterialTheme.typography.titleLarge, color = DuskColors.TextMedium)
            Text("back to the day", style = MaterialTheme.typography.labelLarge, color = DuskColors.TextMedium, modifier = Modifier.padding(start = 6.dp))
        }
        Spacer(Modifier.weight(1f))
        Row(
            Modifier
                .clip(RoundedCornerShape(50))
                .background(accent.copy(alpha = 0.14f))
                .clickable(onClick = onReplay)
                .padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("↺", style = MaterialTheme.typography.titleMedium, color = accent)
            Text("Replay", style = MaterialTheme.typography.labelLarge.copy(fontFamily = SpaceGroteskFamily), color = accent, modifier = Modifier.padding(start = 6.dp))
        }
    }
}

/** The statement's exit, bottom: the warm way home after the story is read. */
@Composable
private fun ExitStatementButton(onExit: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(DuskColors.Elevated)
            .clickable(onClick = onExit)
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            "back to today ›",
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = SpaceGroteskFamily),
            color = DuskColors.TextHigh,
        )
    }
}

/** Yesterday's statement, always one tap away (ADR-0013: available for the day after). */
@Composable
private fun YesterdayRow(onOpen: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onOpen)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StampBadge("SEALED", pressed = true)
        Text(
            "Yesterday's statement",
            style = MaterialTheme.typography.bodyLarge,
            color = DuskColors.TextHigh,
            modifier = Modifier.weight(1f).padding(start = 14.dp),
        )
        Text("read ›", style = MaterialTheme.typography.labelLarge, color = DuskColors.TextMedium)
    }
}

/** Night's Act I object: the sealed hero — neutral surface, ghost date, the gold stamp, frozen figure. */
@Composable
private fun NightHeroCard(content: TodayContent) {
    // The statement's OWN date (yesterday's statement wears yesterday's date), and its close state.
    val date = remember(content.dayStartMs) {
        java.time.Instant.ofEpochMilli(if (content.dayStartMs > 0) content.dayStartMs else System.currentTimeMillis())
            .atZone(java.time.ZoneId.systemDefault()).toLocalDate()
            .format(DateTimeFormatter.ofPattern("EEE d MMM"))
    }
    val booksClosed = remember(content.dayStartMs) {
        content.dayStartMs > 0 && content.dayStartMs + 86_400_000L <= System.currentTimeMillis()
    }
    val shape = RoundedCornerShape(30.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(DuskColors.Card)
            .border(1.dp, Color.White.copy(alpha = 0.08f), shape)
            .padding(24.dp),
    ) {
        GhostFigure(
            date.uppercase(),
            maxSize = 56.sp,
            color = Color.White.copy(alpha = 0.06f),
            align = TextAlign.Start,
            modifier = Modifier.align(Alignment.TopStart).padding(top = 4.dp, end = 8.dp).fillMaxWidth(),
        )
        StampBadge(date, pressed = true, modifier = Modifier.align(Alignment.TopEnd))
        Column {
            Text("THE DAY'S STATEMENT", style = MaterialTheme.typography.labelSmall, color = DuskColors.SealGold)
            if (content.userName.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    "prepared for ${content.userName.trim()}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = SpaceGroteskFamily),
                    color = DuskColors.TextMedium,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                humanBracket(content.spentSeconds),
                style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.SemiBold),
                color = DuskColors.TextHigh,
            )
            Text("spent, in full", style = MaterialTheme.typography.bodyLarge, color = DuskColors.TextMedium)
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(if (booksClosed) "BOOKS" else "BOOKS CLOSE", style = MaterialTheme.typography.labelSmall, color = DuskColors.TextFaint)
                    Text(if (booksClosed) "CLOSED" else "MIDNIGHT", style = MaterialTheme.typography.titleSmall, color = DuskColors.TextHigh)
                }
                Spacer(Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.End) {
                    Text("PICKUPS", style = MaterialTheme.typography.labelSmall, color = DuskColors.TextFaint)
                    Text(content.glance.pickups.toString(), style = MaterialTheme.typography.titleSmall, color = DuskColors.TextHigh)
                }
                Spacer(Modifier.width(22.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text("QUICK", style = MaterialTheme.typography.labelSmall, color = DuskColors.TextFaint)
                    Text(content.glance.quickChecks.toString(), style = MaterialTheme.typography.titleSmall, color = DuskColors.TextHigh)
                }
            }
            if (!booksClosed) {
                Spacer(Modifier.height(10.dp))
                Text(
                    "late entries post to the receipts until midnight",
                    style = MaterialTheme.typography.labelSmall,
                    color = DuskColors.TextFaint,
                )
            }
        }
    }
}

/**
 * A full-bleed act plate (seal §4.2): flat vivid circadian solid, huge Grotesk title in dark ink, a ghost
 * numeral whispering the act's biggest figure — with capped parallax so the plate has depth as you scroll.
 */
@Composable
private fun ActPlate(
    title: String,
    kicker: String,
    color: Color,
    ghost: String,
    listState: LazyListState,
    itemKey: Any,
) {
    val ink = Color(0xFF0C0D12)
    val reduced = rememberReducedMotion()
    val ghostFactor = if (reduced) 0f else 0.25f
    val titleFactor = if (reduced) 0f else 0.10f
    Box(
        Modifier
            .fullBleed()
            .fillMaxWidth() // fill the EXPANDED width — without this the plate wraps content and looks cut
            .height(200.dp)
            .background(color),
    ) {
        GhostFigure(
            ghost,
            maxSize = 92.sp,
            color = ink.copy(alpha = 0.12f),
            // The full plate width — the figure sets as large as one whole line allows.
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .storyParallax(listState, itemKey, ghostFactor),
        )
        Column(
            Modifier
                .align(Alignment.CenterStart)
                .padding(start = 30.dp, end = 24.dp) // comfortable distance from the phone's edge
                .storyParallax(listState, itemKey, titleFactor),
        ) {
            Text(
                title,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 40.sp,
                    lineHeight = 44.sp,
                ),
                color = ink,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                kicker,
                style = MaterialTheme.typography.bodyLarge.copy(fontFamily = SpaceGroteskFamily),
                color = ink.copy(alpha = 0.8f),
            )
        }
    }
}

/**
 * Expands past the list's 20dp content padding — a plate is a section of the page, not an object on it.
 * No manual shift: Compose auto-centres a child that measures wider than its constraints, which lands the
 * ±20dp overflow exactly over both padding gutters (a manual -pad shift double-compensates and drifts left).
 */
private fun Modifier.fullBleed(): Modifier = layout { measurable, constraints ->
    val pad = 20.dp.roundToPx()
    val expanded = measurable.measure(constraints.copy(maxWidth = constraints.maxWidth + pad * 2))
    layout(expanded.width, expanded.height) { expanded.place(0, 0) }
}

/**
 * Capped parallax (seal §4.3): translates a layer against scroll by [factor], read in the layer phase —
 * scrolling redraws without recomposing. Decoration + marquee figures only; never structure.
 */
private fun Modifier.storyParallax(state: LazyListState, key: Any, factor: Float): Modifier = graphicsLayer {
    if (factor == 0f) return@graphicsLayer
    val info = state.layoutInfo
    val item = info.visibleItemsInfo.firstOrNull { it.key == key } ?: return@graphicsLayer
    val viewportCenter = (info.viewportStartOffset + info.viewportEndOffset) / 2f
    translationY = ((item.offset + item.size / 2f) - viewportCenter) * -factor
}

// ————————————————— The signature visuals (blueprint: units over abstractions) —————————————————

/** THE YEAR FIELD — 365 dots, [litDays] of them lit: a year you can see. The projection's picture. */
@Composable
private fun YearFieldCard(litDays: Int, spentBracket: String) {
    val accent = LocalCircadianAccent.current
    val caption = remember(litDays) { yearCaption(litDays) }
    val f = countUpFraction("yearfield")
    BeatCard("IF EVERY DAY LOOKED LIKE TODAY") {
        Text("$litDays days", style = MaterialTheme.typography.displayMedium, color = accent)
        Spacer(Modifier.height(6.dp))
        val litNow = (litDays * f).toInt()
        // 365 dots in 30 columns = 13 rows; aspect keeps every row visible at any width.
        androidx.compose.foundation.Canvas(Modifier.fillMaxWidth().aspectRatio(30f / 13f)) {
            val cols = 30
            val gap = 3.dp.toPx()
            val d = (size.width - gap * (cols - 1)) / cols
            for (i in 0 until 365) {
                val row = i / cols
                val col = i % cols
                drawCircle(
                    color = if (i < litNow) accent else Color.White.copy(alpha = 0.10f),
                    radius = d * 0.38f,
                    center = androidx.compose.ui.geometry.Offset(col * (d + gap) + d / 2, row * (d + gap) + d / 2),
                )
            }
        }
        Text(
            caption,
            style = MaterialTheme.typography.titleLarge.copy(fontFamily = SpaceGroteskFamily, lineHeight = 28.sp),
            color = DuskColors.TextHigh.copy(alpha = 0.94f),
        )
    }
}

/** THE VERDICT WAFFLE — the % of waking hours as a 10×10 grid filling cell by cell. The peak's picture. */
@Composable
private fun WaffleVerdictCard(pct: Int) {
    val accent = LocalCircadianAccent.current
    val caption = remember(pct / 10) { awakeShareCaption(pct) }
    val f = countUpFraction("verdict")
    val shape = RoundedCornerShape(26.dp)
    Column(
        Modifier.fillMaxWidth().clip(shape).background(DuskColors.Card).border(1.dp, Color.White.copy(alpha = 0.06f), shape).padding(vertical = 28.dp, horizontal = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("THE PHONE'S CUT OF YOUR WAKING HOURS", style = MaterialTheme.typography.labelSmall, color = DuskColors.TextFaint, textAlign = TextAlign.Center)
        Text(
            "${(pct * f).toInt()}%",
            style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.SemiBold),
            color = accent,
        )
        val litNow = (pct * f).toInt()
        androidx.compose.foundation.Canvas(Modifier.size(190.dp)) {
            val gap = 3.dp.toPx()
            val cell = (size.width - gap * 9) / 10
            val r = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx())
            for (i in 0 until 100) {
                val row = i / 10
                val col = i % 10
                drawRoundRect(
                    color = if (i < litNow) accent else Color.White.copy(alpha = 0.08f),
                    topLeft = androidx.compose.ui.geometry.Offset(col * (cell + gap), row * (cell + gap)),
                    size = androidx.compose.ui.geometry.Size(cell, cell),
                    cornerRadius = r,
                )
            }
        }
        Text(
            caption,
            style = MaterialTheme.typography.titleLarge.copy(fontFamily = SpaceGroteskFamily, lineHeight = 28.sp),
            color = DuskColors.TextHigh.copy(alpha = 0.94f),
            textAlign = TextAlign.Center,
        )
    }
}

/** THE BARCODE — a tick for every pickup at its real time: the day's pulse, visible. */
@Composable
private fun BarcodeCard(pickupMinutes: List<Int>, pulseAvgSec: Long, fastestSec: Long, pickups: Int) {
    val accent = LocalCircadianAccent.current
    val caption = remember(pickups) {
        if (pulseAvgSec > 0) pulseCaption(humanBracket(pulseAvgSec), fastestSec)
        else "every tick is one pickup, placed at the minute it happened"
    }
    val f = countUpFraction("barcode")
    BeatCard("THE BARCODE") {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(pickups.toString(), style = MaterialTheme.typography.displaySmall, color = DuskColors.TextHigh)
            Text(
                "  pickups, printed at their exact minute",
                style = MaterialTheme.typography.bodyLarge,
                color = DuskColors.TextMedium,
                modifier = Modifier.padding(bottom = 5.dp),
            )
        }
        Spacer(Modifier.height(6.dp))
        androidx.compose.foundation.Canvas(Modifier.fillMaxWidth().height(72.dp)) {
            // baseline
            drawRect(Color.White.copy(alpha = 0.14f), topLeft = androidx.compose.ui.geometry.Offset(0f, size.height - 1.5f.dp.toPx()), size = androidx.compose.ui.geometry.Size(size.width, 1.5f.dp.toPx()))
            val sweep = 1440 * f
            for (m in pickupMinutes) {
                if (m > sweep) continue
                val x = size.width * (m / 1440f)
                drawRoundRect(
                    color = accent,
                    topLeft = androidx.compose.ui.geometry.Offset(x, 4.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size(2.5f.dp.toPx(), size.height - 10.dp.toPx()),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.dp.toPx()),
                )
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            for (axis in listOf("12 am", "6 am", "12 pm", "6 pm", "12 am")) {
                Text(axis, style = MaterialTheme.typography.labelSmall, color = DuskColors.TextFaint)
            }
        }
        Text(
            caption,
            style = MaterialTheme.typography.titleLarge.copy(fontFamily = SpaceGroteskFamily, lineHeight = 28.sp),
            color = DuskColors.TextHigh.copy(alpha = 0.94f),
        )
    }
}

/** THE DOORMAN — ten unlock squares, N tinted, the app's icon beside: who answers the door. */
@Composable
private fun DoormanCard(label: String, icon: ImageBitmap?, count: Int, matched: Int) {
    val accent = LocalCircadianAccent.current
    val caption = remember(label) { doormanCaption(label, count, matched) }
    val outOfTen = if (matched > 0) (count * 10 + matched / 2) / matched else 0
    val f = countUpFraction("doorman")
    BeatCard("THE DOORMAN") {
        Row(verticalAlignment = Alignment.CenterVertically) {
            androidx.compose.foundation.Canvas(Modifier.weight(1f).height(26.dp)) {
                val gap = 5.dp.toPx()
                val cell = (size.width - gap * 9) / 10
                val litNow = (outOfTen * f).toInt()
                val r = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx())
                for (i in 0 until 10) {
                    drawRoundRect(
                        color = if (i < litNow) accent else Color.White.copy(alpha = 0.10f),
                        topLeft = androidx.compose.ui.geometry.Offset(i * (cell + gap), (size.height - cell) / 2),
                        size = androidx.compose.ui.geometry.Size(cell, cell),
                        cornerRadius = r,
                    )
                }
            }
            if (icon != null) {
                Spacer(Modifier.width(12.dp))
                Image(icon, null, Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)))
            }
        }
        Text(
            caption,
            style = MaterialTheme.typography.titleLarge.copy(fontFamily = SpaceGroteskFamily, lineHeight = 28.sp),
            color = DuskColors.TextHigh.copy(alpha = 0.94f),
        )
    }
}

/** THE REFLEX DOT GRID — one dot per pickup, the quick-checks lit: countable reflexes. */
@Composable
private fun ReflexGridCard(quick: Int, pickups: Int) {
    val accent = LocalCircadianAccent.current
    val caption = remember(quick) { reflexCaption(quick, pickups) }
    val f = countUpFraction("reflexgrid")
    val total = pickups.coerceAtMost(120)
    val lit = quick.coerceAtMost(total)
    BeatCard("REFLEX CHECKS") {
        Spacer(Modifier.height(2.dp))
        val rows = (total + 19) / 20
        // Pitch derives from width; aspect keeps all rows visible.
        androidx.compose.foundation.Canvas(Modifier.fillMaxWidth().aspectRatio(20f / rows.coerceAtLeast(1))) {
            val cols = 20
            val gap = 4.dp.toPx()
            val d = (size.width - gap * (cols - 1)) / cols
            val litNow = (lit * f).toInt()
            for (i in 0 until total) {
                val row = i / cols
                val col = i % cols
                drawCircle(
                    color = if (i < litNow) accent else Color.White.copy(alpha = 0.12f),
                    radius = d * 0.32f,
                    center = androidx.compose.ui.geometry.Offset(col * (d + gap) + d / 2, row * (d + gap) + d / 2),
                )
            }
        }
        Text(
            caption,
            style = MaterialTheme.typography.titleLarge.copy(fontFamily = SpaceGroteskFamily, lineHeight = 28.sp),
            color = DuskColors.TextHigh.copy(alpha = 0.94f),
        )
    }
}

/** THE DAY-STRIP — midnight→midnight in three tones; the best break glows gold. Four facts, one picture. */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun DayStripCard(
    hourly: List<Long>,
    sleepStartMin: Int,
    sleepEndMin: Int,
    breakStartMin: Int?,
    breakSeconds: Long,
    offBracket: String,
    sleepBracket: String,
) {
    val accent = LocalCircadianAccent.current
    val night = Color(0xFF7476E0)
    val f = countUpFraction("daystrip")
    BeatCard("THE SHAPE OF THE DAY") {
        Spacer(Modifier.height(6.dp))
        androidx.compose.foundation.Canvas(Modifier.fillMaxWidth().height(52.dp)) {
            val w = size.width
            val stripH = 26.dp.toPx()
            val top = 4.dp.toPx()
            fun minuteInSleep(m: Int): Boolean =
                if (sleepStartMin <= sleepEndMin) m in sleepStartMin..sleepEndMin
                else m >= sleepStartMin || m <= sleepEndMin
            // 96 quarter-hour cells, coloured by what owned that slice.
            val cells = 96
            val sweep = cells * f
            for (i in 0 until cells) {
                if (i > sweep) break
                val midMinute = i * 15 + 7
                val hour = midMinute / 60
                val screenSec = hourly.getOrElse(hour) { 0L }
                val c = when {
                    screenSec >= 900 -> accent                       // a screen-heavy slice
                    minuteInSleep(midMinute) -> night.copy(alpha = 0.55f)
                    else -> Color.White.copy(alpha = 0.10f)          // offline world
                }
                val x = w * (i / cells.toFloat())
                drawRect(c, topLeft = androidx.compose.ui.geometry.Offset(x, top), size = androidx.compose.ui.geometry.Size(w / cells - 1.dp.toPx(), stripH))
            }
            // the best break — a gold underline across its span
            if (breakStartMin != null && breakSeconds > 0) {
                val bx = w * (breakStartMin / 1440f)
                val bw = w * ((breakSeconds / 60f) / 1440f)
                drawRect(
                    Color(0xFFC9A96A),
                    topLeft = androidx.compose.ui.geometry.Offset(bx, top + stripH + 5.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size(bw.coerceAtLeast(3.dp.toPx()), 3.dp.toPx()),
                )
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            for (axis in listOf("12 am", "6 am", "12 pm", "6 pm", "12 am")) {
                Text(axis, style = MaterialTheme.typography.labelSmall, color = DuskColors.TextFaint)
            }
        }
        // A proper legend — dots, not a sentence to decode.
        androidx.compose.foundation.layout.FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            LegendDot(accent, "screen")
            LegendDot(night.copy(alpha = 0.8f), "sleep")
            LegendDot(Color.White.copy(alpha = 0.25f), "the world")
            if (breakStartMin != null && breakSeconds > 0) LegendDot(Color(0xFFC9A96A), "best break")
        }
        Text(
            "off the phone $offBracket · $sleepBracket of it asleep",
            style = MaterialTheme.typography.titleLarge.copy(fontFamily = SpaceGroteskFamily, lineHeight = 28.sp),
            color = DuskColors.TextHigh.copy(alpha = 0.94f),
        )
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(9.dp).clip(RoundedCornerShape(50)).background(color))
        Text(label, style = MaterialTheme.typography.labelMedium, color = DuskColors.TextMedium, modifier = Modifier.padding(start = 6.dp))
    }
}

/** Greeting in white, with the user's name colored (the accent, which shifts through the day). */
private fun greetingAnnotated(greeting: String, name: String, nameColor: Color): AnnotatedString =
    buildAnnotatedString {
        val base = DuskColors.TextHigh
        val n = name.trim()
        if (n.isEmpty()) {
            withStyle(SpanStyle(color = base)) { append(greeting) }
            return@buildAnnotatedString
        }
        var idx = 0
        while (true) {
            val found = greeting.indexOf(n, idx)
            if (found < 0) {
                withStyle(SpanStyle(color = base)) { append(greeting.substring(idx)) }
                break
            }
            if (found > idx) withStyle(SpanStyle(color = base)) { append(greeting.substring(idx, found)) }
            withStyle(SpanStyle(color = nameColor)) { append(n) }
            idx = found + n.length
        }
    }
