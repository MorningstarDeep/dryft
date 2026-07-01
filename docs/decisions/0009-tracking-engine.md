# ADR-0009: Tracking engine — WorkManager-first + in-app live loop (no persistent service in v1)
Status: Accepted (2026-06-30)

## Context
v1 must derive per-app sessions, pickups/unlocks, quick-checks, and background activity, and show a **live balance** in-app — battery-optimally and Play-Store-safely.

## Decision
- **Data source:** `UsageStatsManager.queryEvents()` — pair `ACTIVITY_RESUMED` / `ACTIVITY_PAUSED` at the **package** level (handle `END_OF_DAY` roll-over at midnight, multiple activities per app, multi-window, and the ~45s grace-gap). Derive pickups / unlocks / quick-checks from screen-interactive / keyguard events where available (else a light `SCREEN_ON` / `SCREEN_OFF` / `USER_PRESENT` receiver). **Never Accessibility** (Play policy risk).
- **Background:** **WorkManager** (~15-min periodic roll-ups) + a re-query on **app-open** and **screen-off**. UsageStats records events even when we're not running, so retroactive re-query reconstructs the full ledger accurately. **No persistent foreground service in v1.**
- **In-app live loop (foreground only):** while Dryft is visible, a ViewModel-scoped ticker runs the per-second **clock countdown** (remaining balance, smooth odometer) + a light UsageStats re-query (~1–2s) to update the live "spent + where." Runs only while on-screen → no battery/stability cost.
- **Widgets:** update on the ~15-min cadence (Android's widget refresh limit anyway).

## Rationale
UsageStats is retroactively queryable, so tracking needs no always-on service; the live feel comes free from clock math + cheap foreground-only polling. Persistent foreground services drain battery and get killed by OEMs (a team cut battery ~70% moving off one). Accessibility risks Play rejection.

## Rejected alternatives
- Persistent foreground service polling 1–2s for v1 (battery, OEM kills, permanent notification) — deferred to **v2**, where live blocking truly needs it.
- AccessibilityService (Play Store policy scrutiny / rejection risk; heavy consent flow).

## Consequences
Background "spent" data is fresh to ~15 min (fine for awareness); truly second-by-second only while the app is open. v2 blocking will add the foreground service. Pickup/unlock counting depends on screen-interactive/keyguard event availability per API level — verify, with a receiver fallback.
