package com.dryft.core.domain.today

/**
 * App categories (product-spec §4). A bundled seed map for popular apps + a fallback — the full
 * user-editable category system arrives in P4; this is enough for Today's "where it went" breakdown.
 */
enum class Category(val label: String) {
    Social("Social"),
    Entertainment("Entertainment"),
    Communication("Communication"),
    Productivity("Productivity"),
    Learning("Learning"),
    Gaming("Gaming"),
    News("News"),
    Shopping("Shopping"),
    Finance("Finance"),
    Health("Health"),
    Navigation("Navigation"),
    Utilities("Utilities"),
}

private val CATEGORY_MAP: Map<String, Category> = buildMap {
    listOf(
        "com.instagram.android", "com.facebook.katana", "com.facebook.lite", "com.twitter.android",
        "com.x.android", "com.snapchat.android", "com.reddit.frontpage", "com.pinterest",
        "com.linkedin.android", "in.mohalla.sharechat", "com.tinder", "com.bumble.app",
    ).forEach { put(it, Category.Social) }
    listOf(
        "com.google.android.youtube", "com.netflix.mediaclient", "com.zhiliaoapp.musically",
        "com.ss.android.ugc.trill", "tv.twitch.android.app", "com.spotify.music",
        "com.google.android.apps.youtube.music", "com.amazon.avod.thirdpartyclient",
        "in.startv.hotstar", "com.disney.disneyplus", "com.google.android.videos",
    ).forEach { put(it, Category.Entertainment) }
    listOf(
        "com.whatsapp", "com.google.android.gm", "org.telegram.messenger", "com.facebook.orca",
        "com.microsoft.office.outlook", "com.google.android.apps.tachyon", "com.skype.raider",
        "com.discord", "com.viber.voip", "com.google.android.apps.messaging",
    ).forEach { put(it, Category.Communication) }
    listOf(
        "com.google.android.apps.docs", "com.google.android.apps.docs.editors.docs",
        "com.google.android.apps.docs.editors.sheets", "com.microsoft.office.word", "notion.id",
        "com.google.android.keep", "com.todoist", "com.Slack", "com.microsoft.teams",
        "com.github.android", "com.google.android.calendar", "com.anydo", "com.dropbox.android",
    ).forEach { put(it, Category.Productivity) }
    listOf(
        "com.duolingo", "com.amazon.kindle", "org.coursera.android", "com.udemy.android",
        "com.google.android.apps.classroom", "com.brilliant.android", "com.khanacademy.android",
    ).forEach { put(it, Category.Learning) }
    listOf(
        "com.king.candycrushsaga", "com.supercell.clashofclans", "com.miHoYo.GenshinImpact",
        "com.roblox.client", "com.mojang.minecraftpe", "com.dts.freefireth",
        "com.activision.callofduty.shooter", "com.supercell.brawlstars",
    ).forEach { put(it, Category.Gaming) }
    listOf("com.google.android.apps.magazines", "flipboard.app", "bbc.mobile.news.ww", "com.cnn.mobile.android.phone").forEach { put(it, Category.News) }
    listOf("com.amazon.mShop.android.shopping", "com.flipkart.android", "com.myntra.android", "com.ebay.mobile", "com.einnovation.temu").forEach { put(it, Category.Shopping) }
    listOf("com.google.android.apps.walletnfcrel", "com.phonepe.app", "net.one97.paytm", "com.google.android.apps.nbu.paisa.user", "com.coinbase.android").forEach { put(it, Category.Finance) }
    listOf("com.google.android.apps.fitness", "com.fitbit.FitbitMobile", "com.myfitnesspal.android", "com.strava", "cc.forestapp").forEach { put(it, Category.Health) }
    listOf("com.google.android.apps.maps", "com.ubercab", "com.olacabs.customer", "com.waze").forEach { put(it, Category.Navigation) }
}

/** Best-effort category for a package (bundled map; unknown → Utilities). */
fun categoryOf(pkg: String?): Category = CATEGORY_MAP[pkg] ?: Category.Utilities

data class CategoryTally(val category: Category, val seconds: Long)

/** Today's app time grouped by category, biggest first (drops empties). */
fun categoryBreakdown(appSeconds: List<Pair<String, Long>>): List<CategoryTally> =
    appSeconds.groupBy { categoryOf(it.first) }
        .map { (c, list) -> CategoryTally(c, list.sumOf { it.second }) }
        .filter { it.seconds > 0 }
        .sortedByDescending { it.seconds }
