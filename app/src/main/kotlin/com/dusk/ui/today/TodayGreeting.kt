package com.dusk.ui.today

/**
 * The greeting (dry-wit, product-spec §10) — time-accurate, witty, **one single sentence** (never two),
 * and a **different line every open** (the caller excludes the last one shown). Personalized when a name
 * is set. Never shaming, never "usage".
 */
internal fun greetingPool(hour: Int): List<String> = when (hour) {
    in 5..7 -> listOf(
        "Twenty-four fresh hours, straight from the vault",
        "Dawn, and the account just refilled",
        "Up before the day can tax you",
        "Early bird, full balance",
        "Sunrise on a wallet full of hours",
        "The day's hours have just landed",
    )
    in 8..11 -> listOf(
        "Morning, let's see where this goes",
        "A whole day of hours, still unspent",
        "The day's wide open and so is your feed",
        "Coffee first, transactions later",
        "Morning, the ledger's still empty",
        "A full day's balance, quietly counting down",
    )
    in 12..16 -> listOf(
        "Afternoon, and the budget's under review",
        "Midday, and the morning's already gone",
        "Half the day, half the balance, allegedly",
        "The afternoon scroll is approaching",
        "Post-lunch, the phone starts calling",
        "The ledger's warming up nicely",
    )
    in 17..20 -> listOf(
        "Evening, the statement's taking shape",
        "Winding down, or just getting started",
        "Golden hour, and the balance is half gone",
        "The day's nearly balanced",
        "Dinner and a doomscroll, then",
        "The ledger's about to close",
    )
    in 21..23 -> listOf(
        "Late, and the statement drops soon",
        "Burning the midnight hours, are we",
        "Night owl, duly noted",
        "The day's almost fully spent",
        "One more scroll before the statement",
        "Still awake and still accounted for",
    )
    else -> listOf(
        "Late enough that the account noticed",
        "3am has entered the chat",
        "Still up, bold move",
        "Sleep is also a holding, you know",
        "The ledger won't judge, much",
        "Who needs sleep with a phone this good",
    )
}

private fun namedPool(hour: Int, n: String): List<String> = when (hour) {
    in 5..7 -> listOf("Morning, $n, a fresh day awaits", "Up early, $n", "Rise and shine, $n", "Dawn already, $n", "Good morning, $n")
    in 8..11 -> listOf("Good morning, $n", "Morning, $n, spend it well", "$n, the day's wide open", "Coffee first, $n", "Morning, $n, let's see where this goes")
    in 12..16 -> listOf("Good afternoon, $n", "$n, how's the budget holding", "Midday check-in, $n", "Half the day gone, $n", "Afternoon, $n")
    in 17..20 -> listOf("Good evening, $n", "Evening, $n, the ledger's filling in", "$n, winding down?", "Golden hour, $n", "Evening, $n")
    in 21..23 -> listOf("Evening, $n, the statement's near", "Still going, $n?", "Late one, $n", "$n, the day's nearly spent", "Night owl, $n")
    else -> listOf("Still up, $n?", "It's late, $n", "$n, 3am already?", "Sleep's a holding too, $n", "Burning the midnight hours, $n?")
}

/** Witty, non-time greetings — so it isn't *only* "good morning" (founder: like Claude's new-chat page). */
private fun generalPool(): List<String> = listOf(
    "back for the numbers, are we",
    "another day, another twenty-four hours",
    "your time, itemized",
    "let's see the damage",
    "the ledger never lies",
    "welcome back to the books",
    "the day so far, in receipts",
    "here's where it's all going",
    "the accounting never sleeps",
    "clocking in to check the books",
)

private fun namedGeneralPool(n: String): List<String> = listOf(
    "back again, $n",
    "the numbers missed you, $n",
    "let's see the damage, $n",
    "another day, $n, spend it wisely",
    "$n, your day in receipts",
    "the books are open, $n",
    "welcome back, $n",
    "the ledger's been waiting, $n",
)

/** The statement's greeting — night mode, after the seal. */
internal fun nightGreeting(name: String): String {
    val n = name.trim()
    val pool = if (n.isEmpty()) listOf(
        "The day's books are closed",
        "Statement's in — read it slowly",
        "11 o'clock, and the accountant's done",
        "The ledger just signed off on today",
    ) else listOf(
        "The day's books are closed, $n",
        "Statement's in, $n — read it slowly",
        "11 o'clock, $n, the accountant's done",
        "Today's signed and filed, $n",
    )
    return pool.pickOfDay()
}

/** The reveal hour, casual ("11", "10", "12") — for in-line mentions. */
internal fun revealHourLabel(minute: Int): String = (if ((minute / 60) % 12 == 0) 12 else (minute / 60) % 12).toString()

/** The reveal time, full ("11 PM", "10:30 PM", "12 AM") — for labels/badges. */
internal fun revealClockLabel(minute: Int): String {
    val h = minute / 60; val m = minute % 60
    val h12 = if (h % 12 == 0) 12 else h % 12
    val ap = if (h < 12) "AM" else "PM"
    return if (m == 0) "$h12 $ap" else "%d:%02d %s".format(h12, m, ap)
}

/** The daytime teaser line under the unpressed stamp (rotates per open). */
internal fun teaserLine(isFirstDay: Boolean, minuteOfDay: Int, sealMinute: Int): String {
    val at = revealHourLabel(sealMinute)
    return when {
        isFirstDay -> "Your first statement arrives tonight at $at."
        minuteOfDay >= sealMinute - 120 -> "Nearly closing time. The story's almost typeset."
        else -> listOf(
            "The full story of today is still being written.",
            "Your statement's being prepared. The ink's wet.",
            "Chapters, patterns, the verdict — all of it, at $at.",
            "The accountant's still at the desk. Come back at $at.",
        ).pickOfDay()
    }
}

/**
 * A witty, time-and-name-aware greeting — a mix of time-of-day lines and general fun ones, guaranteed
 * **different from [exclude]** (the last one shown) when the pool has more than one option.
 */
internal fun pickGreeting(hour: Int, spentSeconds: Long, name: String, exclude: String? = null): String {
    val n = name.trim()
    val pool = mutableListOf<String>()
    if (n.isEmpty()) {
        pool += greetingPool(hour); pool += generalPool()
    } else {
        pool += namedPool(hour, n); pool += namedGeneralPool(n)
    }
    if (spentSeconds >= 5 * 3600) {
        pool += if (n.isEmpty()) listOf("a busy day, by the looks of it", "the phone's seen a lot of you today")
        else listOf("busy day, $n", "the phone's seen a lot of you today, $n")
    }
    val choices = if (pool.size > 1 && exclude != null) pool.filterNot { it == exclude } else pool
    return choices.random()
}
