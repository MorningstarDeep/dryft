package com.dusk.ui.today

import com.dusk.core.domain.today.humanBracket

/**
 * Deterministic "pick of the day" — the stable replacement for `List.random()` on caption/quote pools.
 * Seeded by the calendar day (plus any extra keys), so a chosen line stays fixed for the whole day and
 * survives recomposition, LazyColumn scroll, and tab switches, yet still rotates day to day. Fixes captions
 * that used to re-roll (or snap back to a default) whenever a card left and re-entered composition.
 */
internal fun <T> List<T>.pickOfDay(vararg keys: Any?): T {
    var h = java.time.LocalDate.now().toEpochDay()
    for (k in keys) h = h * 31 + (k?.hashCode()?.toLong() ?: 0L)
    return this[Math.floorMod(h, size.toLong()).toInt()]
}

/**
 * The dry-wit personality of Today (product-spec §10): the "most time spent" app gets a caption that
 * reacts to *what* the app is (time-sink vs productive) AND *how much* the day cost — a gentle roast, a
 * wry compliment, or an off-hand remark. Never shaming; the data carries the weight, the voice adds a smile.
 */
internal enum class AppTone { WASTE, PRODUCTIVE, NEUTRAL }

// ponytail: a small bundled seed list; the real category system (P4) will supersede this classification.
private val WASTE_APPS = setOf(
    "com.instagram.android", "com.zhiliaoapp.musically", "com.ss.android.ugc.trill", "com.google.android.youtube",
    "com.facebook.katana", "com.facebook.lite", "com.snapchat.android", "com.twitter.android", "com.x.android",
    "com.reddit.frontpage", "com.netflix.mediaclient", "tv.twitch.android.app", "com.pinterest",
    "com.tinder", "com.discord", "in.mohalla.sharechat", "com.google.android.apps.youtube.music",
)
private val PRODUCTIVE_APPS = setOf(
    "com.google.android.apps.docs", "com.google.android.apps.docs.editors.docs", "com.google.android.gm",
    "com.google.android.calendar", "com.microsoft.office.outlook", "notion.id", "com.duolingo",
    "com.amazon.kindle", "com.google.android.keep", "com.Slack", "com.microsoft.teams", "com.todoist",
    "com.google.android.apps.classroom", "com.microsoft.office.word", "com.anydo", "com.github.android",
    "com.google.android.apps.docs.editors.sheets", "org.coursera.android", "com.linkedin.android",
)

internal fun appTone(pkg: String?): AppTone = when (pkg) {
    in WASTE_APPS -> AppTone.WASTE
    in PRODUCTIVE_APPS -> AppTone.PRODUCTIVE
    else -> AppTone.NEUTRAL
}

/** A coarse band for the spent total, so the caption stays stable within a session. */
internal fun spentBand(spentSeconds: Long): Int = when {
    spentSeconds < 45 * 60 -> 0
    spentSeconds < 2 * 3600 -> 1
    spentSeconds < 4 * 3600 -> 2
    spentSeconds < 6 * 3600 -> 3
    else -> 4
}

/** A witty one-liner about the *total* time spent, tuned to how heavy the day ran. */
internal fun spentCaption(spentSeconds: Long): String = when (spentBand(spentSeconds)) {
    0 -> listOf("barely touched the phone today, who even are you", "a featherlight day on the phone", "the phone practically sat untouched")
    1 -> listOf("a light, respectable day on the phone", "easy does it, nicely done", "the phone mostly stayed in your pocket")
    2 -> listOf("a solid chunk of the day, but who's counting", "a fair bit of screen, all things considered", "the phone got a decent shift in")
    3 -> listOf("that's a real slice of the day gone", "the phone's been busy, hasn't it", "a heavy pour of hours today")
    else -> listOf("that's basically a part-time job on the phone", "the phone clocked in full-time today", "a lot of hours, and the day isn't even sealed yet")
}.pickOfDay()

/** The hinge — the narration line that turns the balance into a story. */
internal fun hingeLine(spentSeconds: Long): String =
    if (spentSeconds < 30 * 60) listOf(
        "Not much on the books yet — here's the little there is.",
        "A quiet ledger so far; the itemized version is short.",
    ).pickOfDay()
    else listOf(
        "That's the balance. Here's how it happened.",
        "Now, the itemized version.",
        "Every statement has a story. Yours goes like this.",
    ).pickOfDay()

/** First open of the day — the books never wait. */
internal fun firstOpenCaption(app: String, clock: String): String = listOf(
    "the day opened at $clock — $app, before anything else",
    "first transaction: $clock, $app; the books never wait",
    "you were up at $clock, and $app knew it immediately",
).pickOfDay()

/** The small hours (00:00–05:00) usage, when it's notable. Data-matched, one sentence. */
internal fun smallHoursCaption(bracket: String): String = listOf(
    "$bracket on the phone between midnight and 5 am, while the rest of the ledger slept",
    "the midnight scroll billed $bracket before the day even started",
    "$bracket spent in the small hours — technically today's books",
).pickOfDay()

/** The expensive hour — the busiest hour, with its real range + cost in the sentence. */
internal fun expensiveHourCaption(range: String, bracket: String): String = listOf(
    "$range was the expensive hour — $bracket of it on this screen",
    "the $range hour alone billed $bracket",
    "peak trading at $range: $bracket moved",
).pickOfDay()

/** The one long sitting — the app and the duration, in plain words. */
internal fun longSitCaption(app: String, bracket: String): String = listOf(
    "one sitting ran $bracket — all of it $app",
    "your single biggest line item: $bracket of $app, unbroken",
    "$app held you for $bracket straight, somewhere in there",
).pickOfDay()

/** Reflex checks — real counts in the sentence. */
internal fun reflexCaption(quick: Int, pickups: Int): String = listOf(
    "$quick of your $pickups pickups lasted under fifteen seconds — pure reflex",
    "you checked the phone $quick times without actually using it",
    "$quick glances out of $pickups pickups: checked, saw nothing, pocketed it again",
).pickOfDay()

/** The sittings beat — count + average, as one readable sentence. */
internal fun sittingsCaption(sits: Int, avg: String): String = listOf(
    "$sits separate sits today, about $avg each",
    "you and the phone properly sat down $sits times, averaging $avg",
    "$sits sittings on the books, $avg apiece",
).pickOfDay()

/** The hook: how old the day was when the phone joined it. */
internal fun wakeTouchCaption(min: Int): String = when {
    min <= 5 -> listOf(
        "your day was $min minutes old when the phone joined it",
        "the phone was in your hand $min minutes after your sleep window ended",
    ).pickOfDay()
    min <= 30 -> listOf(
        "$min phone-free minutes before the day's first transaction — not bad",
        "the day ran $min minutes before the phone got a word in",
    ).pickOfDay()
    else -> listOf(
        "a full ${humanBracket(min * 60L)} awake before the phone joined — genuinely rare",
        "the phone waited ${humanBracket(min * 60L)} this morning; respect",
    ).pickOfDay()
}

/** The doorman — the app that greets you after unlocking. */
internal fun doormanCaption(app: String, count: Int, matched: Int): String = listOf(
    "$count of $matched unlocks went straight to $app — the doorman of your phone",
    "$app answered the door on $count of your $matched unlocks",
    "unlock, $app, repeat: $count times out of $matched today",
).pickOfDay()

/** The boomerang — the app you kept coming back to. */
internal fun boomerangCaption(app: String, n: Int): String = listOf(
    "you came back to $app $n separate times today",
    "$n visits to $app — the ledger's most reopened account",
    "$app: closed and reopened $n times, like a fridge",
).pickOfDay()

/** The nightcap — the last sitting of the day. */
internal fun nightcapCaption(app: String, clock: String, bracket: String): String = listOf(
    "the day signed off with $bracket of $app at $clock",
    "last entry: $app, $clock — a $bracket nightcap",
    "$app closed the books at $clock, $bracket on the tab",
).pickOfDay()

/** The pulse — how long the phone ever waited. */
internal fun pulseCaption(avgBracket: String, fastestSec: Long): String = listOf(
    "on average the phone waited $avgBracket between pickups; once, only ${fastestSec}s",
    "the longest the phone sat ignored, on average: $avgBracket — its shortest wait, ${fastestSec}s",
    "pickups came about every $avgBracket; the quickest return took ${fastestSec} seconds",
).pickOfDay()

/** The two-app orbit. */
internal fun orbitCaption(pct: Int, apps: String): String = listOf(
    "$pct% of your screen time lived in just two apps — $apps",
    "two apps ($apps) took $pct% of the whole day",
    "$apps between them: $pct% of everything",
).pickOfDay()

/** The window-shoppers — the under-a-minute apps. */
internal fun windowShoppersCaption(n: Int): String = listOf(
    "$n apps got under a minute — browsed, not bought",
    "$n apps were opened and abandoned inside a minute",
    "the rounding errors: $n apps, less than a minute each",
).pickOfDay()

/** The untouchable hour. */
internal fun untouchableCaption(range: String): String = listOf(
    "$range — the one hour the phone never won",
    "not a single second of screen between $range",
    "$range passed entirely off the books",
).pickOfDay()

/** The year projection — the day's biggest realization. */
internal fun yearCaption(days: Int): String = listOf(
    "at today's pace, that's $days full days of this year on this screen",
    "today × 365 = $days days — the arithmetic doesn't blink",
    "run today for a year and the screen collects $days entire days",
).pickOfDay()

/** Escalations — quick checks that became sittings. */
internal fun escalationsCaption(n: Int): String = listOf(
    "$n quick checks quietly became full sittings",
    "$n \"just checking\" moments ran long today",
    "the ledger caught $n check-ins that turned into stays",
).pickOfDay()

/** The median sit — the honesty stat. */
internal fun medianCaption(bracket: String): String = listOf(
    "half your sits lasted under $bracket — the binges skew the rest",
    "the typical sit: $bracket, whatever the average claims",
).pickOfDay()

/** The best break — the start time and how long freedom lasted. */
internal fun breakDataCaption(clock: String?, bracket: String): String = when {
    clock != null -> listOf(
        "you put it down at $clock and didn't come back for $bracket",
        "from $clock, the ledger heard nothing from you for $bracket",
        "$bracket of freedom, starting $clock — the phone survived",
    ).pickOfDay()
    else -> listOf(
        "your longest stretch away: $bracket",
        "$bracket without the phone — the day's best act of restraint",
    ).pickOfDay()
}

/** App ping-pong — the count inside the sentence. */
internal fun pingPongDataCaption(n: Int): String = listOf(
    "$n rapid app-to-app hops today; the ledger got dizzy",
    "you switched apps within seconds $n times — commission-free, at least",
    "the phone changed hands with itself $n times",
).pickOfDay()

/** The whole-day tape kicker. */
internal fun tapeCaption(): String = listOf(
    "the whole day, on one strip",
    "here's the day as the ledger saw it",
    "twenty-four hours, one tape",
).pickOfDay()

/** The narration line before the allocation section. */
internal fun allocationCaption(): String = listOf(
    "the full allocation, by aisle",
    "where it all went, sorted",
    "your spending, shelved by category",
).pickOfDay()

/** The narration line before the receipts. */
internal fun receiptsCaption(): String = listOf(
    "every merchant, every minute",
    "the receipts, itemized",
    "signed, stamped, itemized:",
).pickOfDay()

/** A witty line for a day chapter (Small hours/Morning/Afternoon/Evening/Night), given its top app. */
internal fun chapterCaption(part: String, topApp: String?): String {
    val app = topApp ?: "nothing much"
    return when (part) {
        "Small hours" -> listOf(
            "past midnight, $app was still on the clock",
            "the midnight scroll: $app, while the rest of the ledger slept",
            "$app carried last night's tail into today's books",
        ).pickOfDay()
        "Morning" -> listOf("the morning belonged to $app", "$app got you out of bed, apparently", "first shift of the day: $app").pickOfDay()
        "Afternoon" -> listOf("the afternoon went to $app", "$app carried the midday hours", "post-lunch, it was all $app").pickOfDay()
        "Evening" -> listOf("the evening was $app's turn", "$app ran the evening shift", "as the sun went down, $app clocked in").pickOfDay()
        else -> listOf("the night shift went to $app", "$app kept you company after dark", "lights low, $app up").pickOfDay()
    }
}

/** A witty line for the longest phone-free stretch of the day. */
internal fun breakCaption(): String = listOf(
    "your longest stretch of freedom today",
    "the phone survived without you",
    "a genuine breather, well done",
    "the day's best act of restraint",
).pickOfDay()

/** A witty line for the app ping-pong count (only shown when it's notable). */
internal fun pingPongCaption(): String = listOf(
    "back and forth, and back again",
    "the great app shuffle",
    "couldn't quite settle, could we",
    "that's a lot of tab-flipping energy",
).pickOfDay()

/** A witty line for the awake-share stat (spent ÷ awake). */
internal fun awakeShareCaption(pct: Int): String = when {
    pct >= 50 -> listOf("more than half your waking day, on this glass", "the screen won the day, narrowly or not").pickOfDay()
    pct >= 30 -> listOf("a healthy chunk of your waking hours", "roughly a third of today went through this screen").pickOfDay()
    else -> listOf("most of your day happened off this screen", "the real world got the majority today").pickOfDay()
}

/** The self-aware closing line of the statement. */
internal fun closerCaption(name: String): String {
    val n = name.trim()
    val pool = if (n.isEmpty()) listOf(
        "and now you're here, reading about your phone, on your phone",
        "that's the day so far — see you at the next pickup",
        "statement continues as the day does",
    ) else listOf(
        "and now you're here, $n, reading about your phone, on your phone",
        "that's the day so far, $n — see you at the next pickup",
        "the ledger keeps writing itself, $n",
    )
    return pool.pickOfDay()
}

/** A witty line for time on the home screen (counted separately, not as an app — the "app between apps"). */
internal fun homeScreenCaption(): String = listOf(
    "what were you even doing on the home screen",
    "the home screen got a suspicious amount of attention",
    "staring at the home screen, plotting the next tap",
    "the home screen, that app between the apps",
    "a lot of home-screen time, looking for something?",
).pickOfDay()

/** A wry line for the least-used app (the one that got ignored today). One sentence. */
internal fun leastAppCaption(appName: String): String = listOf(
    "$appName barely got a look today",
    "$appName, almost forgotten",
    "least loved today: $appName",
    "$appName got the cold shoulder",
    "$appName, opened once out of guilt maybe",
).pickOfDay()

/** A witty caption for the top app, tuned to its tone and whether the day ran heavy. One sentence. */
internal fun topAppCaption(tone: AppTone, appName: String, spentSeconds: Long): String {
    val heavy = spentSeconds >= 4 * 3600
    val pool = when (tone) {
        AppTone.WASTE -> if (heavy) listOf(
            "$appName really had you today",
            "damn, what did $appName do to earn all that",
            "a whole lot of $appName, no judgment (okay, a little judgment)",
            "$appName is basically a roommate now",
        ) else listOf(
            "a little $appName never hurt anyone",
            "$appName, in moderation, apparently",
            "$appName kept it light today",
        )
        AppTone.PRODUCTIVE -> if (heavy) listOf(
            "productive, sure, but your eyes must hurt",
            "$appName all day, hustle or just busy-looking",
            "technically productive, still a lot of screen",
            "respectable on paper, $appName ran long",
        ) else listOf(
            "look at you, being productive on $appName",
            "$appName, responsibly, respect",
            "a tidy little session on $appName",
        )
        AppTone.NEUTRAL -> if (heavy) listOf(
            "$appName ran the whole show today",
            "today basically belonged to $appName",
            "$appName, front and centre, all day",
        ) else listOf(
            "$appName led the day, quietly",
            "$appName took the crown today",
            "$appName, your pick of the day",
        )
    }
    return pool.pickOfDay()
}
