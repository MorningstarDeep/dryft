package com.dryft.core.data.usage

import org.junit.Test
import kotlin.test.assertEquals

class AppInfoResolverTest {

    @Test fun `caches — loader runs once per package (hit vs miss)`() {
        val calls = HashMap<String, Int>()
        val resolver = CachingAppInfoResolver { pkg ->
            calls[pkg] = (calls[pkg] ?: 0) + 1
            AppInfo(pkg, "Label:$pkg", null)
        }

        resolver.resolve("com.a")
        resolver.resolve("com.a") // hit — loader NOT called again
        resolver.resolve("com.b")

        assertEquals(1, calls["com.a"])
        assertEquals(1, calls["com.b"])
        assertEquals("Label:com.a", resolver.resolve("com.a").label)
    }

    @Test fun `uninstalled package falls back to a graceful label`() {
        // simulates the loader's NameNotFound path
        val resolver = CachingAppInfoResolver { pkg -> AppInfo(pkg, fallbackLabel(pkg), null) }
        assertEquals("Android", resolver.resolve("com.unknown.android").label)
        assertEquals("Whatsapp", fallbackLabel("com.whatsapp"))
    }
}
