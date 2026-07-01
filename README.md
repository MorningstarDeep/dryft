# Dryft

Reframes phone usage as money — **86,400 Rifts/day, one per second** — to make time-spending visible, without guilt. See `docs/` for product, design, and decision records; `CLAUDE.md` for working rules.

**P1 = the headless tracking engine.** **P2 (current) = the UI foundation** — the design system + app shell everything sits on. The live Today / Merchants / Story screens land in P3–P6; for now they're empty scaffolds on the real shell, and a **Design Gallery** proves every foundation piece.

## Stack

Native Android · Kotlin 2.3.21 · Jetpack Compose (BOM 2026.06.00) · Hilt 2.60 · Room 2.8.4 · WorkManager 2.11.2 · DataStore · Coroutines/Flow · **AGP 9.2 / Gradle 9.6.1 / JDK 17 toolchain** (KSP 2.3.9, no kapt). Clean Architecture in three modules:

- `core:domain` — pure Kotlin/JVM, zero Android imports (the ledger logic; JVM-unit-tested).
- `core:data` — Android: `UsageStatsManager` source, Room, DataStore, WorkManager, Hilt, `AppInfoResolver`.
- `core:designsystem` — the UI foundation (P2): tokens + `DryftTheme`, the pure circadian-accent engine, ambient value-glow, glass (Haze), motion primitives + odometer, `DryftIcon`. UI-pure, no Hilt.
- `app` — DI root + the app shell (Nav-Compose + `SharedTransitionLayout` + glass nav), Profile, the Design Gallery, and the retained debug screen.
- `baselineprofile` — Macrobenchmark module (startup / jank / power + Baseline Profile generator).

P2 adds Navigation-Compose 2.9, Haze 1.7.2, and pins **material3 1.5.0-alpha** for the public M3 Expressive `MotionScheme.expressive()` (ADR-0011; this transitively pulls Compose UI to the 1.12.0-alpha line).

The ledger is **always reconstructed on demand** from `UsageStatsManager.queryEvents()` (self-healing); WorkManager (~15 min) and the foreground-only in-app loop are best-effort refreshers, never the source of truth (ADR-0009). No AccessibilityService, no persistent foreground service in v1.

## Build & run

Requires the Android SDK (API 36) and JDK 17+ (the build provisions a 17 toolchain via Foojay). The Gradle wrapper handles Gradle itself.

```bash
./gradlew :app:assembleDebug          # build the APK
./gradlew installDebug                 # install on a connected device
```

The app opens on the **shell**: the value-glow background drifting with the time of day, three glass tabs (Today / Merchants / Story), and a header avatar. Tap the avatar → **Profile** → **Design Gallery** to see every P2 foundation piece live: the scrubbable circadian glow (with its live WCAG-contrast readout), the odometer, glass-over-content, the motion primitives, the shared-element drill-down, the accessibility/frugality toggles, and a live jank overlay. **Profile → Debug ledger** reaches the retained P1 engine screen (grant Usage Access there to see the real day ledger).

> Use a **real phone**, not an emulator — Dryft reads real app-usage data an emulator doesn't have.

### Performance harness (Baseline Profile + Macrobenchmark)

The `:baselineprofile` module hosts the startup/jank/power benchmarks + the Baseline Profile generator:

```bash
./gradlew :baselineprofile:connectedBenchmarkAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.class=com.dryft.baselineprofile.ScrollJankBenchmark
```

> **AGP 9.2 note:** the automated `androidx.baselineprofile` Gradle plugin is temporarily dropped — v1.4.1 rejects AGP 9.2. **Fix:** bump `benchmark` to **1.5.0-alpha06** (adds AGP/R8 9.1+ support), then re-add the plugin. The macrobenchmark module still runs directly. Meanwhile the performance *engineering* (Compose strong-skipping, draw-phase-only animation, low-rate + lifecycle-paused ambient glow, the adaptive `QualityTier`) ships in the app, and the Design Gallery's **live JankStats overlay** shows real on-device frame health.

## Tests

```bash
./gradlew test                         # JVM unit tests (domain logic + data orchestration) — no device
./gradlew connectedDebugAndroidTest    # instrumented tests (Room + engine smoke) — needs a device/emulator
```

- **JVM (fast, on your computer):** `SessionBuilder` (grace gap), `PickupBuilder` (quick-checks), `DayAllocator` (precedence + Layer-1-sums-to-elapsed + midnight clip), `LiveBalance`, day boundaries, `LedgerRepositoryImpl` orchestration via fakes, and (P2) `CircadianAccent` (WCAG ≥4.5:1 at every minute + smooth wrap), `OdometerMath` (digits + full-number direction), `AppInfoResolver` cache.
- **Instrumented (on a device):** `LedgerDao` round-trip; `EngineSmokeTest` reconstructs today's ledger and asserts Layer-1 buckets sum to elapsed seconds (skips if Usage Access isn't granted).

## P1 — definition of done

- `./gradlew test` green; `connectedDebugAndroidTest` green on a device.
- Debug screen shows an accurate day ledger: Layer-1 buckets sum to elapsed seconds, remaining counts down per second, Sleep/Offline/apps/pickups/quick-checks populate, and data survives killing/reopening the app (self-healing reconstruct).
- UsageStats-only; no AccessibilityService; no persistent foreground service.

## P2 — definition of done

- **Shell runs on device:** 3 glass tabs with saved state, avatar → Profile, P1 debug ledger reachable (Profile → Debug). ✓ verified on a real phone.
- **The signature is live:** the `AmbientGlowCanvas` glows and drifts through the full circadian cycle (fast-forwardable in the gallery); glass surfaces render and catch the glow, with reduce-transparency / API<31 / low-battery opaque fallbacks; `DryftIcon` does the outlined→filled morph on tab select. ✓
- **Buttery motion:** odometer roll, posting slide+haptic, stamp, staggered reveal, and one shared-element drill-down + predictive back — springs from `MotionScheme.expressive()`. ✓
- **Accessible:** the contrast-invariant unit test is green (every circadian phase ≥ 4.5:1); reduce-motion → snap+haptic; reduce-transparency → opaque; static-accent works; 48dp targets. ✓
- **Frugal (in code):** ambient glow renders at a low rate and pauses when unseen; the `QualityTier` degrades glow/blur/motion under power-save / low battery / thermal; glass is single-pass. ✓
- **God-speed:** Baseline Profile *harness* + Compose strong-skipping + stability config in place; live JankStats overlay shows on-device frame health. **Deferred:** the automated Macrobenchmark P99 / power *gate numbers* + applying the generated Baseline Profile — blocked on benchmark tooling vs AGP 9.2 (fix noted above: `benchmark` 1.5.0-alpha06).
- **Tests:** JVM unit tests green (`CircadianAccent` + contrast, `OdometerMath`, `AppInfoResolver` cache).
