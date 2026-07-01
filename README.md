# Dryft

Reframes phone usage as money — **86,400 Rifts/day, one per second** — to make time-spending visible, without guilt. See `docs/` for product, design, and decision records; `CLAUDE.md` for working rules.

**P1 (this build) = the headless tracking engine + foundation.** No real UI yet — a debug screen proves the engine works. Later phases add the Today / Merchants / Story screens.

## Stack

Native Android · Kotlin 2.3.21 · Jetpack Compose (BOM 2026.06.00) · Hilt 2.60 · Room 2.8.4 · WorkManager 2.11.2 · DataStore · Coroutines/Flow · **AGP 9.2 / Gradle 9.6.1 / JDK 17 toolchain** (KSP 2.3.9, no kapt). Clean Architecture in three modules:

- `core:domain` — pure Kotlin/JVM, zero Android imports (the ledger logic; JVM-unit-tested).
- `core:data` — Android: `UsageStatsManager` source, Room, DataStore, WorkManager, Hilt.
- `app` — DI root + the debug verification screen.

The ledger is **always reconstructed on demand** from `UsageStatsManager.queryEvents()` (self-healing); WorkManager (~15 min) and the foreground-only in-app loop are best-effort refreshers, never the source of truth (ADR-0009). No AccessibilityService, no persistent foreground service in v1.

## Build & run

Requires the Android SDK (API 36) and JDK 17+ (the build provisions a 17 toolchain via Foojay). The Gradle wrapper handles Gradle itself.

```bash
./gradlew :app:assembleDebug          # build the APK
./gradlew installDebug                 # install on a connected device
```

On first launch, tap **Grant Usage Access** → enable Dryft in the system list → return. Use a couple of apps, reopen Dryft: the day ledger populates and the remaining balance counts down per second.

> Use a **real phone**, not an emulator — Dryft reads real app-usage data an emulator doesn't have.

## Tests

```bash
./gradlew test                         # JVM unit tests (domain logic + data orchestration) — no device
./gradlew connectedDebugAndroidTest    # instrumented tests (Room + engine smoke) — needs a device/emulator
```

- **JVM (fast, on your computer):** `SessionBuilder` (grace gap), `PickupBuilder` (quick-checks), `DayAllocator` (precedence + Layer-1-sums-to-elapsed + midnight clip), `LiveBalance`, day boundaries, and `LedgerRepositoryImpl` orchestration via fakes.
- **Instrumented (on a device):** `LedgerDao` round-trip; `EngineSmokeTest` reconstructs today's ledger and asserts Layer-1 buckets sum to elapsed seconds (skips if Usage Access isn't granted).

## P1 — definition of done

- `./gradlew test` green; `connectedDebugAndroidTest` green on a device.
- Debug screen shows an accurate day ledger: Layer-1 buckets sum to elapsed seconds, remaining counts down per second, Sleep/Offline/apps/pickups/quick-checks populate, and data survives killing/reopening the app (self-healing reconstruct).
- UsageStats-only; no AccessibilityService; no persistent foreground service.
