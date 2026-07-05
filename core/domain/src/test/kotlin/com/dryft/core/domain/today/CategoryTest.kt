package com.dryft.core.domain.today

import kotlin.test.Test
import kotlin.test.assertEquals

class CategoryTest {

    @Test fun known_apps_map_and_unknown_falls_back() {
        assertEquals(Category.Social, categoryOf("com.instagram.android"))
        assertEquals(Category.Entertainment, categoryOf("com.google.android.youtube"))
        assertEquals(Category.Communication, categoryOf("com.whatsapp"))
        assertEquals(Category.Utilities, categoryOf("com.some.unknown.app"))
        assertEquals(Category.Utilities, categoryOf(null))
    }

    @Test fun breakdown_aggregates_by_category_and_sorts_desc() {
        val b = categoryBreakdown(
            listOf(
                "com.instagram.android" to 100L, // Social
                "com.twitter.android" to 50L,    // Social
                "com.google.android.youtube" to 200L, // Entertainment
            ),
        )
        assertEquals(2, b.size)
        assertEquals(Category.Entertainment, b[0].category) // 200 is biggest
        assertEquals(200L, b[0].seconds)
        assertEquals(Category.Social, b[1].category)
        assertEquals(150L, b[1].seconds) // 100 + 50 aggregated
    }
}
