# ADR-0006: Native Kotlin/Compose stack + architecture
Status: Accepted (2026-06-30)

## Context
The core is deep OS integration — UsageStatsManager, widgets, lock-screen, background work; later the Screen Time API.

## Decision
- **v1: Native Kotlin + Jetpack Compose.** Clean Architecture + feature modules; Hilt DI; **Room** (local ledger/sessions/merchants); Coroutines/Flow; **WorkManager** (CoroutineWorker) roll-ups + a **foreground service** for live figures; repository pattern over the two-layer aggregation.
- **v2 iOS: native Swift/SwiftUI.**
- **Shared = the benchmarking backend only.**

## Rationale
For deep-OS-integration apps, native is the gold standard; the tracking/blocking APIs are platform-native anyway, so cross-platform buys little and delays access to new OS APIs. UsageStats is polled (not streamed), so WorkManager + a foreground service fit; constraint-aware background work cuts system process-kills materially.

## Rejected alternatives
- Flutter / React Native — weaker/slower native access for the very thing that *is* the app.
- KMP business-logic sharing in v1 — unneeded complexity for a single-platform v1 (revisit when iOS lands).

## Consequences
Two native codebases (Android, later iOS) sharing only a backend. KMP can be reconsidered for v2.

> **Note (2026-06-30):** the "foreground service for live figures" mechanism above is refined by **ADR-0009** — v1 uses a foreground-only in-app live loop, **not** a persistent foreground service. The foreground service moves to v2 (live blocking).

> **Validated (2026-06-30):** library choices checked against alternatives and Google's official Modern-Android / *Now in Android* reference (which uses this exact stack). **Hilt** chosen over **Koin** (runtime-resolution → errors at runtime, not compile time) and **Metro** (new/unproven; multiplatform edge not needed since iOS is separate native Swift). **Room** chosen over **SQLDelight** (Android-first fit + Jetpack/Flow/Compose integration + compile-time-checked SQL; no KMP need in v1). UI state pattern (for P2+): **immutable `UiState` exposed via `StateFlow`, consumed with `collectAsStateWithLifecycle()`**.
