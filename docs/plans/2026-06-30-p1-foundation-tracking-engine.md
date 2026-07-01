# P1 — Foundation + Tracking Engine — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking. Always use the **ponytail** approach (laziest working solution) and **test properly** — see `CLAUDE.md`.

**Goal:** Build the headless core of Dryft v1 — a native Android project that accurately tracks where each of the day's 86,400 Rifts (seconds) go (apps + Sleep + Offline), persists the ledger, and exposes a live balance — verifiable via a debug screen, with no real UI yet.

**Architecture:** Clean Architecture in three Gradle modules — `core:domain` (pure Kotlin, JVM-unit-tested: session/pickup derivation + per-second allocation), `core:data` (Android: `UsageStatsManager` source, Room, WorkManager, DataStore, Hilt), and `app` (DI root + a debug verification screen). The ledger is **always reconstructed on demand from `UsageStatsManager.queryEvents()`** (self-healing); WorkManager and the in-app loop are best-effort refreshers, never the source of truth (ADR-0009).

**Tech Stack:** Kotlin 2.x, Jetpack Compose, Hilt, Room, WorkManager (CoroutineWorker), DataStore (Preferences), Coroutines/Flow, JUnit + kotlin.test (JVM), AndroidJUnit4 + Room in-memory (instrumented).

## Global Constraints

- **minSdk 26**, compileSdk/targetSdk **36** (pin to latest stable at execution). Java 17 toolchain.
- **Data source = `UsageStatsManager.queryEvents()` only. NEVER AccessibilityService** (Play policy risk — ADR-0009).
- **No persistent foreground service in v1** (ADR-0009). Background = WorkManager periodic (~15 min) + re-query on app-open / screen-off; in-app live loop runs **foreground-only**.
- **1 Rift = 1 second.** Day = local calendar day; a session crossing local midnight is **split at midnight** across both days.
- **Session grace gap = `45_000` ms** (leaving an app and returning within this continues the same session).
- **Quick-check threshold = `15_000` ms** (a pickup with screen-on time below this is a "quick check"). Tunable constants, not magic numbers.
- **Two aggregation layers that must NEVER be summed together:** Layer 1 day-allocation (apps + Sleep + Offline; sums to elapsed day seconds) vs Layer 2 merchant tally (per-app foreground, cross-cutting). (ADR-0004)
- **Event model:** `ACTIVITY_RESUMED`(int 1) ≡ `MOVE_TO_FOREGROUND`; `ACTIVITY_PAUSED`(int 2) ≡ `MOVE_TO_BACKGROUND`. Map both for cross-API support.
- **Self-healing:** never assume the worker ran. Any read reconstructs the ledger from `queryEvents()` over the requested window. Reschedule on `BOOT_COMPLETED`.
- All pure logic lives in `core:domain` with **zero Android imports** so it is JVM-unit-testable without Robolectric.

---

## v1 build-phase roadmap (context)

- **P1 — Foundation + Tracking Engine** *(this plan)*: scaffold, ledger domain logic, UsageStats engine, persistence, rollups, live loop, debug screen.
- **P2** — Today screen (live ledger, value-glow, odometer, day→night seal).
- **P3** — Merchants screen (Explore, holdings, neutral graphs) + categories.
- **P4** — Story screen + statement/wrap generation + Spender/Day Types.
- **P5** — Widgets + onboarding + notifications + shareable cards.
- **P6** — Community (opt-in benchmarking + Black Market) + backend + Free/Pro.

Each later phase gets its own plan. Refs: `docs/product-spec.md`, `docs/design-spec.md`, `docs/decisions/`.

## P1 scope

**In:** project scaffold; the pure ledger logic (sessions w/ grace gap, pickups, quick-checks, per-second precedence allocation, midnight split); Room persistence; `UsageStatsManager` source + Usage-Access permission helper; WorkManager rollups + boot reschedule; the foreground-only live loop (clock countdown + cheap re-query); a debug screen to verify.

**Out (explicitly deferred):** background "Listening"/nav detection (audio-focus — a dedicated later task); category mapping (P3); Spender/Day Types (P4); all real UI/theme (P2+); widgets/onboarding (P5); community/backend (P6).

---

## File / module structure

```
settings.gradle.kts                      (modules: :app, :core:domain, :core:data)
gradle/libs.versions.toml                (version catalog)
build.gradle.kts                         (root)

core/domain/                             (pure Kotlin/JVM — no Android)
  build.gradle.kts
  src/main/kotlin/com/dryft/core/domain/
    model/Ledger.kt                      (UsageEvent, EventType, AppSession, Pickup, BucketKind, DayBucket, MerchantTally, DayLedger, SleepWindow)
    time/Clock.kt                        (Clock interface, DayBoundaries)
    tracking/SessionBuilder.kt           (events -> app sessions, grace gap)
    tracking/PickupBuilder.kt            (screen events -> pickups + quick-checks)
    tracking/DayAllocator.kt             (sessions+sleep+day -> Layer1 buckets + Layer2 tally, precedence, midnight clip)
    repo/LedgerRepository.kt             (interface)
    repo/SettingsRepository.kt           (interface)
    repo/UsageEventSource.kt             (interface)
  src/test/kotlin/com/dryft/core/domain/ (JVM unit tests + fakes)

core/data/                               (Android library)
  build.gradle.kts
  src/main/kotlin/com/dryft/core/data/
    usage/AndroidUsageEventSource.kt
    usage/UsageAccess.kt                 (permission check + intent)
    db/entities.kt  db/Daos.kt  db/DryftDatabase.kt
    settings/SettingsDataStore.kt
    repo/LedgerRepositoryImpl.kt
    work/RollupWorker.kt  work/BootReceiver.kt  work/RollupScheduler.kt
    di/DataModule.kt
  src/androidTest/kotlin/com/dryft/core/data/ (Room instrumented tests)

app/
  build.gradle.kts
  src/main/AndroidManifest.xml           (PACKAGE_USAGE_STATS, RECEIVE_BOOT_COMPLETED, FOREGROUND? no)
  src/main/kotlin/com/dryft/
    DryftApplication.kt                  (@HiltAndroidApp + WorkManager config)
    MainActivity.kt                      (debug screen host)
    debug/DebugLedgerScreen.kt  debug/DebugViewModel.kt
```

---

## Milestone A — Project scaffold

### Task 1: Gradle project, version catalog, modules

**Files:**
- Create: `settings.gradle.kts`, `build.gradle.kts`, `gradle/libs.versions.toml`, `gradle.properties`

- [ ] **Step 1: Create the version catalog** `gradle/libs.versions.toml` (pin to latest stable at execution; representative):

```toml
[versions]
agp = "8.7.0"
kotlin = "2.0.21"
hilt = "2.52"
room = "2.6.1"
work = "2.9.1"
datastore = "1.1.1"
coroutines = "1.9.0"
composeBom = "2024.10.00"
coreKtx = "1.13.1"
lifecycle = "2.8.6"
activityCompose = "1.9.3"
junit = "4.13.2"
androidxTestJunit = "1.2.1"

[libraries]
core-ktx = { module = "androidx.core:core-ktx", version.ref = "coreKtx" }
coroutines = { module = "org.jetbrains.kotlinx:kotlinx-coroutines-android", version.ref = "coroutines" }
coroutines-test = { module = "org.jetbrains.kotlinx:kotlinx-coroutines-test", version.ref = "coroutines" }
hilt-android = { module = "com.google.dagger:hilt-android", version.ref = "hilt" }
hilt-compiler = { module = "com.google.dagger:hilt-compiler", version.ref = "hilt" }
hilt-work = { module = "androidx.hilt:hilt-work", version = "1.2.0" }
hilt-work-compiler = { module = "androidx.hilt:hilt-compiler", version = "1.2.0" }
room-runtime = { module = "androidx.room:room-runtime", version.ref = "room" }
room-ktx = { module = "androidx.room:room-ktx", version.ref = "room" }
room-compiler = { module = "androidx.room:room-compiler", version.ref = "room" }
room-testing = { module = "androidx.room:room-testing", version.ref = "room" }
work-runtime = { module = "androidx.work:work-runtime-ktx", version.ref = "work" }
datastore-prefs = { module = "androidx.datastore:datastore-preferences", version.ref = "datastore" }
lifecycle-viewmodel-compose = { module = "androidx.lifecycle:lifecycle-viewmodel-compose", version.ref = "lifecycle" }
activity-compose = { module = "androidx.activity:activity-compose", version.ref = "activityCompose" }
compose-bom = { module = "androidx.compose:compose-bom", version.ref = "composeBom" }
compose-material3 = { module = "androidx.compose.material3:material3" }
compose-ui-tooling = { module = "androidx.compose.ui:ui-tooling" }
compose-ui-tooling-preview = { module = "androidx.compose.ui:ui-tooling-preview" }
junit = { module = "junit:junit", version.ref = "junit" }
androidx-test-junit = { module = "androidx.test.ext:junit", version.ref = "androidxTestJunit" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
android-library = { id = "com.android.library", version.ref = "agp" }
kotlin-android = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }
kotlin-jvm = { id = "org.jetbrains.kotlin.jvm", version.ref = "kotlin" }
kotlin-kapt = { id = "org.jetbrains.kotlin.kapt", version.ref = "kotlin" }
hilt = { id = "com.google.dagger.hilt.android", version.ref = "hilt" }
```

- [ ] **Step 2: Create** `settings.gradle.kts`:

```kotlin
pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral() }
}
rootProject.name = "Dryft"
include(":app", ":core:domain", ":core:data")
```

- [ ] **Step 3: Create** root `build.gradle.kts`:

```kotlin
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.kapt) apply false
    alias(libs.plugins.hilt) apply false
}
```

- [ ] **Step 4: Create** `gradle.properties` (standard AndroidX/Compose flags):

```
org.gradle.jvmargs=-Xmx4g -Dfile.encoding=UTF-8
android.useAndroidX=true
kotlin.code.style=official
```

- [ ] **Step 5: Commit** — `git init && git add -A && git commit -m "chore: gradle scaffold + version catalog + 3 modules"`

### Task 2: `core:domain` module gradle (pure Kotlin)

**Files:** Create `core/domain/build.gradle.kts`

- [ ] **Step 1:** Write it (pure JVM library — the key is NO Android plugin, so tests run on the JVM):

```kotlin
plugins {
    alias(libs.plugins.kotlin.jvm)
}
dependencies {
    implementation(libs.coroutines)
    testImplementation(libs.junit)
    testImplementation(kotlin("test"))
    testImplementation(libs.coroutines.test)
}
java { toolchain { languageVersion.set(JavaLanguageVersion.of(17)) } }
```

- [ ] **Step 2: Commit** — `git add core/domain/build.gradle.kts && git commit -m "chore: core:domain (pure kotlin) module"`

### Task 3: `core:data` module gradle (Android library)

**Files:** Create `core/data/build.gradle.kts`

- [ ] **Step 1:** Write it:

```kotlin
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.kapt)
    alias(libs.plugins.hilt)
}
android {
    namespace = "com.dryft.core.data"
    compileSdk = 36
    defaultConfig {
        minSdk = 26
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation(project(":core:domain"))
    implementation(libs.core.ktx)
    implementation(libs.coroutines)
    implementation(libs.room.runtime); implementation(libs.room.ktx); kapt(libs.room.compiler)
    implementation(libs.work.runtime)
    implementation(libs.datastore.prefs)
    implementation(libs.hilt.android); kapt(libs.hilt.compiler)
    implementation(libs.hilt.work); kapt(libs.hilt.work.compiler)
    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.room.testing)
    androidTestImplementation(libs.coroutines.test)
}
```

- [ ] **Step 2: Commit** — `git add core/data/build.gradle.kts && git commit -m "chore: core:data (android) module"`

### Task 4: `app` module gradle + manifest + Application + MainActivity stub

**Files:** Create `app/build.gradle.kts`, `app/src/main/AndroidManifest.xml`, `DryftApplication.kt`, `MainActivity.kt`

- [ ] **Step 1: `app/build.gradle.kts`** — application, Compose, Hilt; depends on both core modules.

```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.kapt)
    alias(libs.plugins.hilt)
}
android {
    namespace = "com.dryft"
    compileSdk = 36
    defaultConfig { applicationId = "com.dryft"; minSdk = 26; targetSdk = 36; versionCode = 1; versionName = "0.1.0" }
    buildFeatures { compose = true }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation(project(":core:domain")); implementation(project(":core:data"))
    implementation(libs.core.ktx); implementation(libs.activity.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.material3); implementation(libs.compose.ui.tooling.preview)
    debugImplementation(libs.compose.ui.tooling)
    implementation(libs.hilt.android); kapt(libs.hilt.compiler)
    implementation(libs.work.runtime)
}
```

- [ ] **Step 2: `AndroidManifest.xml`** — declare the special-access permission + boot receiver:

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools">
    <uses-permission android:name="android.permission.PACKAGE_USAGE_STATS"
        tools:ignore="ProtectedPermissions" />
    <uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED" />
    <application android:name=".DryftApplication" android:label="Dryft" android:theme="@style/Theme.Material3.DynamicColors.DayNight">
        <activity android:name=".MainActivity" android:exported="true">
            <intent-filter><action android:name="android.intent.action.MAIN"/>
                <category android:name="android.intent.category.LAUNCHER"/></intent-filter>
        </activity>
        <receiver android:name="com.dryft.core.data.work.BootReceiver" android:exported="true">
            <intent-filter><action android:name="android.intent.action.BOOT_COMPLETED"/></intent-filter>
        </receiver>
    </application>
</manifest>
```

- [ ] **Step 3: `DryftApplication.kt`** — Hilt + custom WorkManager config (Hilt worker factory):

```kotlin
@HiltAndroidApp
class DryftApplication : Application(), Configuration.Provider {
    @Inject lateinit var workerFactory: HiltWorkerFactory
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()
}
```

- [ ] **Step 4: `MainActivity.kt`** — Hilt entry hosting the debug screen (filled in Task 18):

```kotlin
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { DebugLedgerScreen() } }
    }
}
```

- [ ] **Step 5: Build to verify scaffold compiles** — Run: `./gradlew :app:assembleDebug` — Expected: BUILD SUCCESSFUL (DebugLedgerScreen will be a stub until Task 18; add a temporary `@Composable fun DebugLedgerScreen() {}` to compile, replaced later).
- [ ] **Step 6: Commit** — `git commit -am "chore: app module, manifest, Application, MainActivity stub"`

---

## Milestone B — Domain models + pure ledger logic (TDD, JVM)

### Task 5: Domain models + Clock

**Files:** Create `core/domain/.../model/Ledger.kt`, `core/domain/.../time/Clock.kt`

**Interfaces — Produces:** `UsageEvent(pkg: String?, type: EventType, timestampMs: Long)`; `EventType{APP_RESUMED, APP_PAUSED, SCREEN_ON, SCREEN_OFF, USER_PRESENT}`; `AppSession(pkg, startMs, endMs)` with `durationMs`; `Pickup(startMs, endMs)` with `durationMs`, `isQuickCheck(thresholdMs)`; `BucketKind{APP, SLEEP, OFFLINE}`; `DayBucket(kind, key, seconds)`; `MerchantTally(pkg, foregroundSeconds, sessionCount, longestSessionSec, quickCheckCount)`; `DayLedger(dayStartMs, elapsedSeconds, buckets, merchants, pickups, quickChecks)`; `SleepWindow(startMinute, endMinute)`; `Clock{ nowMs(): Long }`; `DayBoundaries.of(nowMs, zoneOffsetMs)`.

- [ ] **Step 1: Write a small test** `model/LedgerTest.kt` for the value objects:

```kotlin
class LedgerTest {
    @Test fun pickup_quickCheck_threshold() {
        assertTrue(Pickup(0, 10_000).isQuickCheck(15_000))
        assertFalse(Pickup(0, 20_000).isQuickCheck(15_000))
    }
    @Test fun session_duration() { assertEquals(5_000, AppSession("ig", 1_000, 6_000).durationMs) }
}
```

- [ ] **Step 2: Run — Expected FAIL** (classes undefined): `./gradlew :core:domain:test`
- [ ] **Step 3: Implement** `model/Ledger.kt`:

```kotlin
package com.dryft.core.domain.model

enum class EventType { APP_RESUMED, APP_PAUSED, SCREEN_ON, SCREEN_OFF, USER_PRESENT }
data class UsageEvent(val pkg: String?, val type: EventType, val timestampMs: Long)
data class AppSession(val pkg: String, val startMs: Long, val endMs: Long) { val durationMs get() = endMs - startMs }
data class Pickup(val startMs: Long, val endMs: Long) {
    val durationMs get() = endMs - startMs
    fun isQuickCheck(thresholdMs: Long) = durationMs < thresholdMs
}
enum class BucketKind { APP, SLEEP, OFFLINE }
data class DayBucket(val kind: BucketKind, val key: String?, val seconds: Long)
data class MerchantTally(val pkg: String, val foregroundSeconds: Long, val sessionCount: Int, val longestSessionSec: Long, val quickCheckCount: Int)
data class DayLedger(
    val dayStartMs: Long, val elapsedSeconds: Long,
    val buckets: List<DayBucket>, val merchants: List<MerchantTally>,
    val pickups: Int, val quickChecks: Int,
)
data class SleepWindow(val startMinute: Int, val endMinute: Int)
```

- [ ] **Step 4: Implement** `time/Clock.kt`:

```kotlin
package com.dryft.core.domain.time
interface Clock { fun nowMs(): Long }
/** Local-day boundaries. zoneOffsetMs = current UTC offset in ms (DST-aware, supplied by the Android layer). */
data class DayBoundaries(val startMs: Long, val endMs: Long) {
    companion object {
        fun of(nowMs: Long, zoneOffsetMs: Int): DayBoundaries {
            val local = nowMs + zoneOffsetMs
            val dayStartLocal = local - (local % 86_400_000L)
            val startMs = dayStartLocal - zoneOffsetMs
            return DayBoundaries(startMs, startMs + 86_400_000L)
        }
    }
}
```

- [ ] **Step 5: Run — Expected PASS** then **Commit** — `git commit -am "feat(domain): ledger models + clock/day boundaries"`

### Task 6: SessionBuilder (events → app sessions, 45s grace gap)

**Files:** Create `core/domain/.../tracking/SessionBuilder.kt`, test `tracking/SessionBuilderTest.kt`

**Interfaces — Produces:** `class SessionBuilder(graceGapMs: Long = 45_000)` with `fun build(events: List<UsageEvent>): List<AppSession>`.

- [ ] **Step 1: Write failing tests** covering: simple resume→pause; app switch closes prior; brief switch-away within grace merges; long gap splits; unclosed session ignored (no synthetic end here — closing at "now" is the allocator's job via clipping).

```kotlin
class SessionBuilderTest {
    private val b = SessionBuilder(graceGapMs = 45_000)
    private fun ev(p: String?, t: EventType, ts: Long) = UsageEvent(p, t, ts)

    @Test fun single_session() {
        val s = b.build(listOf(ev("ig", APP_RESUMED, 0), ev("ig", APP_PAUSED, 10_000)))
        assertEquals(listOf(AppSession("ig", 0, 10_000)), s)
    }
    @Test fun switch_closes_previous() {
        val s = b.build(listOf(
            ev("ig", APP_RESUMED, 0), ev("ig", APP_PAUSED, 5_000),
            ev("yt", APP_RESUMED, 5_000), ev("yt", APP_PAUSED, 9_000)))
        assertEquals(listOf(AppSession("ig", 0, 5_000), AppSession("yt", 5_000, 9_000)), s)
    }
    @Test fun brief_switch_within_grace_merges_same_app() {
        val s = b.build(listOf(
            ev("ig", APP_RESUMED, 0), ev("ig", APP_PAUSED, 60_000),
            ev("wa", APP_RESUMED, 60_000), ev("wa", APP_PAUSED, 65_000),  // 5s detour
            ev("ig", APP_RESUMED, 65_000), ev("ig", APP_PAUSED, 120_000)))
        assertEquals(2, s.size)
        assertEquals(AppSession("ig", 0, 120_000), s.first { it.pkg == "ig" }) // ig merged across the 5s detour
        assertEquals(AppSession("wa", 60_000, 65_000), s.first { it.pkg == "wa" })
    }
    @Test fun long_gap_splits_same_app() {
        val s = b.build(listOf(
            ev("ig", APP_RESUMED, 0), ev("ig", APP_PAUSED, 10_000),
            ev("ig", APP_RESUMED, 70_000), ev("ig", APP_PAUSED, 80_000))) // 60s gap > grace
        assertEquals(listOf(AppSession("ig", 0, 10_000), AppSession("ig", 70_000, 80_000)), s)
    }
}
```

- [ ] **Step 2: Run — Expected FAIL.**
- [ ] **Step 3: Implement** `SessionBuilder.kt` — build raw segments by pairing RESUMED/PAUSED (a new RESUMED closes any open segment at its timestamp), then a merge pass joins adjacent **same-package** segments whose gap `< graceGapMs`:

```kotlin
package com.dryft.core.domain.tracking
import com.dryft.core.domain.model.*
import com.dryft.core.domain.model.EventType.*

class SessionBuilder(private val graceGapMs: Long = 45_000) {
    fun build(events: List<UsageEvent>): List<AppSession> {
        val app = events.filter { it.type == APP_RESUMED || it.type == APP_PAUSED }
            .sortedBy { it.timestampMs }
        val raw = mutableListOf<AppSession>()
        var openPkg: String? = null; var openStart = 0L
        for (e in app) {
            when (e.type) {
                APP_RESUMED -> {
                    if (openPkg != null && e.timestampMs > openStart) raw += AppSession(openPkg!!, openStart, e.timestampMs)
                    openPkg = e.pkg; openStart = e.timestampMs
                }
                APP_PAUSED -> if (openPkg == e.pkg) {
                    if (e.timestampMs > openStart) raw += AppSession(openPkg!!, openStart, e.timestampMs)
                    openPkg = null
                }
                else -> {}
            }
        }
        // merge adjacent same-package segments with gap < graceGap
        val byPkgSorted = raw.sortedWith(compareBy({ it.pkg }, { it.startMs }))
        val merged = mutableListOf<AppSession>()
        for (s in byPkgSorted) {
            val last = merged.lastOrNull()
            if (last != null && last.pkg == s.pkg && s.startMs - last.endMs < graceGapMs) {
                merged[merged.size - 1] = last.copy(endMs = maxOf(last.endMs, s.endMs))
            } else merged += s
        }
        return merged.sortedBy { it.startMs }
    }
}
```

- [ ] **Step 4: Run — Expected PASS.** **Commit** — `git commit -am "feat(domain): SessionBuilder w/ 45s grace gap"`

### Task 7: PickupBuilder (screen events → pickups + quick-checks)

**Files:** Create `tracking/PickupBuilder.kt`, test `tracking/PickupBuilderTest.kt`

**Interfaces — Produces:** `class PickupBuilder(quickCheckMs: Long = 15_000)` with `fun build(events: List<UsageEvent>): List<Pickup>` and `fun quickCheckCount(pickups: List<Pickup>): Int`.

- [ ] **Step 1: Failing tests** — a SCREEN_ON→SCREEN_OFF pair is a pickup; a <15s pickup is a quick check; unmatched ON closed by next ON.

```kotlin
class PickupBuilderTest {
    private val b = PickupBuilder(quickCheckMs = 15_000)
    private fun ev(t: EventType, ts: Long) = UsageEvent(null, t, ts)
    @Test fun pickup_pair() {
        val p = b.build(listOf(ev(SCREEN_ON, 0), ev(SCREEN_OFF, 9_000)))
        assertEquals(listOf(Pickup(0, 9_000)), p)
    }
    @Test fun quick_check_count() {
        val p = b.build(listOf(ev(SCREEN_ON, 0), ev(SCREEN_OFF, 9_000),
            ev(SCREEN_ON, 20_000), ev(SCREEN_OFF, 60_000)))
        assertEquals(1, b.quickCheckCount(p)) // only the 9s one
    }
}
```

- [ ] **Step 2: Run — Expected FAIL.**
- [ ] **Step 3: Implement:**

```kotlin
package com.dryft.core.domain.tracking
import com.dryft.core.domain.model.*
import com.dryft.core.domain.model.EventType.*

class PickupBuilder(private val quickCheckMs: Long = 15_000) {
    fun build(events: List<UsageEvent>): List<Pickup> {
        val scr = events.filter { it.type == SCREEN_ON || it.type == SCREEN_OFF }.sortedBy { it.timestampMs }
        val out = mutableListOf<Pickup>(); var start: Long? = null
        for (e in scr) when (e.type) {
            SCREEN_ON -> { if (start != null) {} ; start = e.timestampMs }
            SCREEN_OFF -> if (start != null) { if (e.timestampMs > start!!) out += Pickup(start!!, e.timestampMs); start = null }
            else -> {}
        }
        return out
    }
    fun quickCheckCount(pickups: List<Pickup>) = pickups.count { it.isQuickCheck(quickCheckMs) }
}
```

- [ ] **Step 4: Run — Expected PASS.** **Commit** — `git commit -am "feat(domain): PickupBuilder + quick-check count"`

### Task 8: DayAllocator (precedence allocation → Layer 1 + Layer 2)

**Files:** Create `tracking/DayAllocator.kt`, test `tracking/DayAllocatorTest.kt`

**Interfaces — Produces:** `class DayAllocator` with
`fun allocate(sessions: List<AppSession>, sleep: List<LongRange>, dayStartMs: Long, nowMs: Long): Pair<List<DayBucket>, List<MerchantTally>>`.
Helper input: sleep windows already resolved to absolute `[startMs, endMs]` ranges clipped to the day (the data layer resolves `SleepWindow` → ranges; keep allocator pure).

- [ ] **Step 1: Failing tests** — precedence (app beats sleep), Layer-1 sums to elapsed, midnight clipping, merchant tally durations.

```kotlin
class DayAllocatorTest {
    private val a = DayAllocator()
    private val day0 = 0L
    private val now = 100_000L // 100s elapsed today
    @Test fun buckets_sum_to_elapsed_and_app_beats_sleep() {
        // sleep covers [0,100k]; ig used [10k,30k] inside sleep -> ig=20s, sleep=80s, offline=0
        val (buckets, _) = a.allocate(
            sessions = listOf(AppSession("ig", 10_000, 30_000)),
            sleep = listOf(0L..100_000L), dayStartMs = day0, nowMs = now)
        val total = buckets.sumOf { it.seconds }
        assertEquals(100L, total) // 100k ms = 100 s
        assertEquals(20L, buckets.first { it.kind == BucketKind.APP && it.key == "ig" }.seconds)
        assertEquals(80L, buckets.first { it.kind == BucketKind.SLEEP }.seconds)
    }
    @Test fun offline_is_remainder() {
        val (buckets, _) = a.allocate(listOf(AppSession("ig", 0, 40_000)), emptyList(), day0, now)
        assertEquals(60L, buckets.first { it.kind == BucketKind.OFFLINE }.seconds) // 100-40
    }
    @Test fun session_clipped_to_now() {
        val (_, tally) = a.allocate(listOf(AppSession("ig", 50_000, 200_000)), emptyList(), day0, now)
        assertEquals(50L, tally.first().foregroundSeconds) // clipped at now=100k -> 50s
    }
}
```

- [ ] **Step 2: Run — Expected FAIL.**
- [ ] **Step 3: Implement** using interval arithmetic (clip to `[dayStart, min(now, dayStart+86_400_000)]`; app intervals take precedence; sleep = sleepRanges − appIntervals; offline = day − app − sleep):

```kotlin
package com.dryft.core.domain.tracking
import com.dryft.core.domain.model.*

class DayAllocator {
    fun allocate(sessions: List<AppSession>, sleep: List<LongRange>, dayStartMs: Long, nowMs: Long)
        : Pair<List<DayBucket>, List<MerchantTally>> {
        val dayEnd = minOf(nowMs, dayStartMs + 86_400_000L)
        fun clip(s: Long, e: Long) = maxOf(s, dayStartMs) to minOf(e, dayEnd)

        // app intervals (clipped), per package
        val appByPkg = LinkedHashMap<String, MutableList<Pair<Long, Long>>>()
        for (s in sessions) { val (cs, ce) = clip(s.startMs, s.endMs); if (ce > cs) appByPkg.getOrPut(s.pkg){mutableListOf()} += cs to ce }
        val appIntervals = appByPkg.values.flatten().sortedBy { it.first }
        val appUnion = union(appIntervals)

        // sleep minus app
        val sleepClipped = sleep.map { clip(it.first, it.last) }.filter { it.second > it.first }
        val sleepMinusApp = subtract(union(sleepClipped), appUnion)

        // offline = day - app - sleep
        val dayUnion = listOf(dayStartMs to dayEnd)
        val offline = subtract(subtract(dayUnion, appUnion), sleepMinusApp)

        fun secs(iv: List<Pair<Long, Long>>) = iv.sumOf { (it.second - it.first) } / 1000

        val buckets = buildList {
            appByPkg.forEach { (pkg, iv) -> add(DayBucket(BucketKind.APP, pkg, secs(union(iv)))) }
            val sl = secs(sleepMinusApp); if (sl > 0) add(DayBucket(BucketKind.SLEEP, null, sl))
            val off = secs(offline); if (off > 0) add(DayBucket(BucketKind.OFFLINE, null, off))
        }
        val tally = appByPkg.map { (pkg, iv) ->
            val u = union(iv)
            MerchantTally(pkg, foregroundSeconds = secs(u), sessionCount = u.size,
                longestSessionSec = (u.maxOfOrNull { it.second - it.first } ?: 0) / 1000, quickCheckCount = 0)
        }
        return buckets to tally
    }

    private fun union(iv: List<Pair<Long, Long>>): List<Pair<Long, Long>> {
        if (iv.isEmpty()) return emptyList()
        val s = iv.sortedBy { it.first }; val out = mutableListOf(s.first())
        for (cur in s.drop(1)) { val last = out.last()
            if (cur.first <= last.second) out[out.size-1] = last.first to maxOf(last.second, cur.second) else out += cur }
        return out
    }
    private fun subtract(a: List<Pair<Long, Long>>, b: List<Pair<Long, Long>>): List<Pair<Long, Long>> {
        var cur = union(a); for (sub in union(b)) cur = cur.flatMap { (s, e) ->
            when { sub.second <= s || sub.first >= e -> listOf(s to e)
                else -> listOfNotNull(if (s < sub.first) s to sub.first else null, if (sub.second < e) sub.second to e else null) } }
        return cur
    }
}
```

- [ ] **Step 4: Run — Expected PASS.** **Commit** — `git commit -am "feat(domain): DayAllocator precedence + two-layer output"`

### Task 9: Repository + source interfaces

**Files:** Create `repo/UsageEventSource.kt`, `repo/LedgerRepository.kt`, `repo/SettingsRepository.kt`

- [ ] **Step 1:** Define (pure interfaces; `Flow` from coroutines is allowed in domain):

```kotlin
package com.dryft.core.domain.repo
import com.dryft.core.domain.model.*
import kotlinx.coroutines.flow.Flow

interface UsageEventSource {
    /** Normalized events in [startMs, endMs]. Includes app + screen + user-present events. */
    suspend fun events(startMs: Long, endMs: Long): List<UsageEvent>
    /** Current local UTC offset (ms) for [endMs] — DST aware. */
    fun zoneOffsetMs(atMs: Long): Int
}
interface SettingsRepository {
    val sleepWindow: Flow<SleepWindow>
    suspend fun setSleepWindow(w: SleepWindow)
}
interface LedgerRepository {
    /** Reconstructs today's ledger from source (self-healing) and caches it. */
    suspend fun refreshToday(): DayLedger
    /** Live: emits the cached ledger; the live balance/elapsed is derived in the use case via the clock. */
    fun todayLedger(): Flow<DayLedger>
}
```

- [ ] **Step 2: Commit** — `git commit -am "feat(domain): source + repository interfaces"`

---

## Milestone C — Data layer (Room + DataStore + UsageStats)

### Task 10: Room entities, DAOs, database

**Files:** Create `db/entities.kt`, `db/Daos.kt`, `db/DryftDatabase.kt`

- [ ] **Step 1:** Entities — store the derived ledger per day (recomputed/upserted on refresh), so reads are instant and history survives:

```kotlin
package com.dryft.core.data.db
import androidx.room.*

@Entity(tableName = "day_bucket", primaryKeys = ["dayStartMs", "kind", "appKey"])
data class DayBucketEntity(val dayStartMs: Long, val kind: String, val appKey: String, val seconds: Long)

@Entity(tableName = "merchant_daily", primaryKeys = ["dayStartMs", "pkg"])
data class MerchantDailyEntity(val dayStartMs: Long, val pkg: String, val foregroundSeconds: Long,
    val sessionCount: Int, val longestSessionSec: Long, val quickCheckCount: Int)

@Entity(tableName = "day_summary")
data class DaySummaryEntity(@PrimaryKey val dayStartMs: Long, val pickups: Int, val quickChecks: Int, val lastRefreshMs: Long)
```

- [ ] **Step 2:** DAOs (`@Upsert`, queries returning `Flow`):

```kotlin
@Dao interface LedgerDao {
    @Upsert suspend fun upsertBuckets(b: List<DayBucketEntity>)
    @Upsert suspend fun upsertMerchants(m: List<MerchantDailyEntity>)
    @Upsert suspend fun upsertSummary(s: DaySummaryEntity)
    @Query("DELETE FROM day_bucket WHERE dayStartMs=:day") suspend fun clearBuckets(day: Long)
    @Query("DELETE FROM merchant_daily WHERE dayStartMs=:day") suspend fun clearMerchants(day: Long)
    @Query("SELECT * FROM day_bucket WHERE dayStartMs=:day") fun buckets(day: Long): kotlinx.coroutines.flow.Flow<List<DayBucketEntity>>
    @Query("SELECT * FROM merchant_daily WHERE dayStartMs=:day") fun merchants(day: Long): kotlinx.coroutines.flow.Flow<List<MerchantDailyEntity>>
    @Query("SELECT * FROM day_summary WHERE dayStartMs=:day") fun summary(day: Long): kotlinx.coroutines.flow.Flow<DaySummaryEntity?>
}
```

- [ ] **Step 3:** Database:

```kotlin
@Database(entities = [DayBucketEntity::class, MerchantDailyEntity::class, DaySummaryEntity::class], version = 1, exportSchema = true)
abstract class DryftDatabase : RoomDatabase() { abstract fun ledgerDao(): LedgerDao }
```

- [ ] **Step 4: Commit** — `git commit -am "feat(data): room entities, daos, database"`

### Task 11: Room instrumented test

**Files:** Create `core/data/src/androidTest/.../db/LedgerDaoTest.kt`

- [ ] **Step 1: Write** an in-memory DB test (runs on emulator):

```kotlin
@RunWith(AndroidJUnit4::class)
class LedgerDaoTest {
    private lateinit var db: DryftDatabase; private lateinit var dao: LedgerDao
    @Before fun setup() { val ctx = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(ctx, DryftDatabase::class.java).build(); dao = db.ledgerDao() }
    @After fun teardown() = db.close()
    @Test fun upsert_and_read_buckets() = runTest {
        dao.upsertBuckets(listOf(DayBucketEntity(0, "APP", "ig", 20)))
        assertEquals(20L, dao.buckets(0).first().first().seconds)
    }
}
```

- [ ] **Step 2: Run — Expected PASS** (needs emulator/device): `./gradlew :core:data:connectedDebugAndroidTest`
- [ ] **Step 3: Commit** — `git commit -am "test(data): LedgerDao instrumented test"`

### Task 12: SettingsDataStore

**Files:** Create `settings/SettingsDataStore.kt`

- [ ] **Step 1:** Implement `SettingsRepository` over DataStore Preferences; defaults sleep `23:00–07:00` (1380–420):

```kotlin
class SettingsDataStore(private val ds: DataStore<Preferences>) : SettingsRepository {
    private val START = intPreferencesKey("sleep_start"); private val END = intPreferencesKey("sleep_end")
    override val sleepWindow = ds.data.map { SleepWindow(it[START] ?: 1380, it[END] ?: 420) }
    override suspend fun setSleepWindow(w: SleepWindow) { ds.edit { it[START] = w.startMinute; it[END] = w.endMinute } }
}
```

- [ ] **Step 2: Commit** — `git commit -am "feat(data): settings datastore (sleep window)"`

### Task 13: AndroidUsageEventSource + Usage-Access helper

**Files:** Create `usage/AndroidUsageEventSource.kt`, `usage/UsageAccess.kt`

- [ ] **Step 1: `UsageAccess.kt`** — check + intent (the special-access permission is granted in Settings, not a runtime dialog):

```kotlin
object UsageAccess {
    fun isGranted(ctx: Context): Boolean {
        val aom = ctx.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = aom.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, android.os.Process.myUid(), ctx.packageName)
        return mode == AppOpsManager.MODE_ALLOWED
    }
    fun settingsIntent() = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
}
```

- [ ] **Step 2: `AndroidUsageEventSource.kt`** — map `UsageEvents.Event` → `UsageEvent`. Map `MOVE_TO_FOREGROUND/ACTIVITY_RESUMED`(1)→APP_RESUMED, `MOVE_TO_BACKGROUND/ACTIVITY_PAUSED`(2)→APP_PAUSED, `SCREEN_INTERACTIVE`→SCREEN_ON, `SCREEN_NON_INTERACTIVE`→SCREEN_OFF, `KEYGUARD_HIDDEN`/`USER_INTERACTION`→USER_PRESENT (availability varies — see spike):

```kotlin
class AndroidUsageEventSource(private val ctx: Context) : UsageEventSource {
    private val usm get() = ctx.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
    override suspend fun events(startMs: Long, endMs: Long): List<UsageEvent> {
        val out = ArrayList<UsageEvent>()
        val it = usm.queryEvents(startMs, endMs); val e = UsageEvents.Event()
        while (it.hasNextEvent()) {
            it.getNextEvent(e)
            val type = when (e.eventType) {
                UsageEvents.Event.MOVE_TO_FOREGROUND -> EventType.APP_RESUMED   // == ACTIVITY_RESUMED (1)
                UsageEvents.Event.MOVE_TO_BACKGROUND -> EventType.APP_PAUSED     // == ACTIVITY_PAUSED (2)
                UsageEvents.Event.SCREEN_INTERACTIVE -> EventType.SCREEN_ON
                UsageEvents.Event.SCREEN_NON_INTERACTIVE -> EventType.SCREEN_OFF
                UsageEvents.Event.KEYGUARD_HIDDEN -> EventType.USER_PRESENT
                else -> null
            } ?: continue
            out += UsageEvent(e.packageName, type, e.timeStamp)
        }
        return out
    }
    override fun zoneOffsetMs(atMs: Long): Int = java.util.TimeZone.getDefault().getOffset(atMs)
}
```

> **SPIKE (verify at execution):** confirm `SCREEN_INTERACTIVE`/`KEYGUARD_HIDDEN` events are emitted on target devices/API 26–36. If unreliable, add a fallback `BroadcastReceiver` for `SCREEN_ON`/`SCREEN_OFF`/`USER_PRESENT` writing to a small events table the source merges in. Pickups/quick-checks depend on this (ADR-0009).

- [ ] **Step 3: Commit** — `git commit -am "feat(data): UsageStatsManager source + usage-access helper"`

---

## Milestone D — Orchestration + background

### Task 14: LedgerRepositoryImpl (source → builders → Room → Flow)

**Files:** Create `repo/LedgerRepositoryImpl.kt`

- [ ] **Step 1: Write a JVM unit test** in `core:data`'s `test/` using **fakes** (FakeUsageEventSource returns scripted events; an in-memory fake DAO or Robolectric-free fake) to assert `refreshToday()` produces the expected `DayLedger`. (Pure orchestration is testable without an emulator by faking the DAO behind a small interface; keep the DAO calls behind a thin `LedgerStore` the impl depends on, with a fake in tests.)

```kotlin
// Verifies: events -> SessionBuilder -> DayAllocator -> ledger; ig used 20s inside a 100s day.
@Test fun refreshToday_builds_ledger() = runTest {
    val src = FakeUsageEventSource(events = listOf(
        UsageEvent("ig", APP_RESUMED, 10_000), UsageEvent("ig", APP_PAUSED, 30_000)),
        offset = 0, dayStart = 0, now = 100_000)
    val repo = LedgerRepositoryImpl(src, FakeLedgerStore(), FakeSettings(SleepWindow(1380,420)),
        clock = { 100_000L }, scope = this)
    val l = repo.refreshToday()
    assertEquals(20L, l.merchants.first { it.pkg == "ig" }.foregroundSeconds)
}
```

- [ ] **Step 2: Run — Expected FAIL.**
- [ ] **Step 3: Implement** — orchestrate: compute day boundaries from clock+offset; pull events; build sessions + pickups; resolve `SleepWindow`→absolute ranges for the day; allocate; merge quick-check counts into the tally; upsert to store; expose `todayLedger()` as a Flow off the store. (Full code: ~60 lines; mirror the test's data flow, persist via the `LedgerStore` interface that `LedgerDao` implements in prod.)
- [ ] **Step 4: Run — Expected PASS.** **Commit** — `git commit -am "feat(data): LedgerRepositoryImpl (self-healing reconstruct)"`

### Task 15: RollupWorker + scheduler + BootReceiver

**Files:** Create `work/RollupWorker.kt`, `work/RollupScheduler.kt`, `work/BootReceiver.kt`

- [ ] **Step 1: `RollupWorker`** (HiltWorker) calls `ledgerRepository.refreshToday()`; returns `Result.success()` (or `retry()` on transient error):

```kotlin
@HiltWorker
class RollupWorker @AssistedInject constructor(
    @Assisted ctx: Context, @Assisted params: WorkerParameters,
    private val repo: LedgerRepository,
) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result = try { repo.refreshToday(); Result.success() } catch (e: Exception) { Result.retry() }
}
```

- [ ] **Step 2: `RollupScheduler`** — enqueue unique periodic work (15 min, `KEEP`), no network constraint (UsageStats is local), `ExistingPeriodicWorkPolicy.KEEP`. Expose `schedule(ctx)` and `runOnceNow(ctx)`:

```kotlin
object RollupScheduler {
    private const val NAME = "dryft-rollup"
    fun schedule(ctx: Context) {
        val req = PeriodicWorkRequestBuilder<RollupWorker>(15, TimeUnit.MINUTES).build()
        WorkManager.getInstance(ctx).enqueueUniquePeriodicWork(NAME, ExistingPeriodicWorkPolicy.KEEP, req)
    }
    fun runOnceNow(ctx: Context) =
        WorkManager.getInstance(ctx).enqueue(OneTimeWorkRequestBuilder<RollupWorker>().build())
}
```

- [ ] **Step 3: `BootReceiver`** — reschedule after reboot (self-healing against OEM kills — research):

```kotlin
@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) RollupScheduler.schedule(ctx)
    }
}
```

- [ ] **Step 4:** Call `RollupScheduler.schedule(this)` in `DryftApplication.onCreate()` and `RollupScheduler.runOnceNow(this)` + `repo.refreshToday()` on app-open (MainActivity) — so data is never stale-dependent on the worker firing (research: WorkManager is best-effort).
- [ ] **Step 5: Commit** — `git commit -am "feat(data): rollup worker + 15min schedule + boot reschedule"`

### Task 16: Live balance use case (foreground-only)

**Files:** Create `core/domain/.../tracking/LiveBalance.kt`, test `LiveBalanceTest.kt`

**Interfaces — Produces:** `data class LiveBalance(remainingSeconds: Long, spentSeconds: Long)`; `fun liveBalanceOf(ledger: DayLedger, nowMs: Long, dayStartMs: Long): LiveBalance` (pure; remaining = secondsUntilMidnight; spent = phone foreground seconds so far).

- [ ] **Step 1: Failing test:**

```kotlin
@Test fun remaining_is_seconds_to_midnight() {
    val ledger = DayLedger(0, 100, buckets = listOf(DayBucket(BucketKind.APP, "ig", 40)),
        merchants = emptyList(), pickups = 0, quickChecks = 0)
    val lb = liveBalanceOf(ledger, nowMs = 100_000, dayStartMs = 0)
    assertEquals(86_300L, lb.remainingSeconds)  // 86400 - 100
    assertEquals(40L, lb.spentSeconds)           // phone foreground
}
```

- [ ] **Step 2–4: Implement (sum APP buckets for spent; `86_400 − elapsedSeconds` for remaining), run PASS, commit.** The Android live loop (foreground ViewModel ticker) is wired in Task 18; the per-second countdown is pure clock math over this value.

### Task 17: Hilt wiring

**Files:** Create `di/DataModule.kt`

- [ ] **Step 1:** Provide `DryftDatabase` (+ DAO), `DataStore<Preferences>`, and **bind** `UsageEventSource`→`AndroidUsageEventSource`, `SettingsRepository`→`SettingsDataStore`, `LedgerRepository`→`LedgerRepositoryImpl`. Provide a `Clock` from `System::currentTimeMillis`. (`@Module @InstallIn(SingletonComponent::class)`.)
- [ ] **Step 2: Build to verify DI graph** — `./gradlew :app:assembleDebug` — Expected: BUILD SUCCESSFUL.
- [ ] **Step 3: Commit** — `git commit -am "feat(data): hilt module wiring"`

---

## Milestone E — Verifiable deliverable

### Task 18: Debug ledger screen (manual verification)

**Files:** Create `app/.../debug/DebugViewModel.kt`, `app/.../debug/DebugLedgerScreen.kt` (replaces the Task-4 stub)

- [ ] **Step 1: `DebugViewModel`** (Hilt) — exposes `StateFlow<DayLedger?>`; on init calls `repo.refreshToday()`; collects `repo.todayLedger()`; runs a 1s foreground ticker computing `liveBalanceOf(...)`; exposes `usageAccessGranted` + a `requestUsageAccess()` that launches `UsageAccess.settingsIntent()`.
- [ ] **Step 2: `DebugLedgerScreen`** — plain Material3 list (no design system yet): if `!granted` show a "Grant Usage Access" button; else show remaining (live, ticking), spent, the Layer-1 buckets (Sleep / Offline / each app with seconds), top merchants, pickups, quick checks, and `lastRefreshMs`. This is the **proof P1 works**.
- [ ] **Step 3: Run on a device, grant access, use a couple apps, reopen** — Expected: buckets roughly match reality, remaining counts down smoothly, Sleep/Offline present, pickups/quick-checks plausible.
- [ ] **Step 4: Commit** — `git commit -am "feat(app): debug ledger screen for P1 verification"`

### Task 19: P1 smoke + README

**Files:** Create `core/data/src/androidTest/.../EngineSmokeTest.kt`, update `README.md`

- [ ] **Step 1:** Instrumented smoke test: with Usage Access granted on the test device, `LedgerRepositoryImpl.refreshToday()` returns a ledger whose Layer-1 buckets sum to `elapsedSeconds` (the core invariant). (Skip/ignore gracefully if access not granted in CI.)
- [ ] **Step 2:** `README.md` — how to build, grant Usage Access, run unit tests (`./gradlew test`) and instrumented tests (`./gradlew connectedDebugAndroidTest`), and the P1 "definition of done."
- [ ] **Step 3: Commit** — `git commit -am "test(p1): engine smoke + README"`

---

## P1 — Definition of done
- `./gradlew test` (JVM domain + data orchestration) green; `connectedDebugAndroidTest` green on an emulator.
- Debug screen on a real device shows an accurate day ledger: Layer-1 buckets **sum to elapsed seconds**, remaining counts down per second, Sleep/Offline/apps/pickups/quick-checks all populate, and data survives killing/reopening the app (self-healing reconstruct).
- No AccessibilityService; no persistent foreground service; UsageStats-only.

## Self-review notes
- **Spec coverage:** apps + Sleep + Offline + precedence + two layers (Tasks 8, 14) ✓; sessions/grace gap (6) ✓; pickups/quick-checks (7) ✓; midnight clip (8) ✓; persistence (10) ✓; live balance (16) ✓; rollups + self-healing + boot (14,15) ✓; permission (13) ✓. **Deferred & flagged:** background "Listening", categories, Spender/Day Types, real UI, widgets, onboarding, community.
- **Open spikes:** screen/keyguard event availability per API (Task 13) — receiver fallback specified.
- **Types:** `UsageEventSource.events()`, `LedgerRepository.refreshToday()/todayLedger()`, `DayAllocator.allocate()`, `liveBalanceOf()` are consistent across consuming tasks.
