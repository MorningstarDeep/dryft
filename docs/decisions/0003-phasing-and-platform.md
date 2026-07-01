# ADR-0003: Phasing & platform
Status: Accepted (2026-06-30)

## Context
Worldwide app, eventually Android + iOS. iOS heavily restricts cross-app usage data.

## Decision
- **v1 Awareness** (Android only, native, true per-second tracking) → **v2 Control** (app blocking + iOS) → **v3 Productivity** (planner + Intentionality score).
- **iOS tracking (v2)** uses the Screen Time API **`DeviceActivityMonitor` threshold-reconstruction** technique (register fine-grained thresholds, count `eventDidReachThreshold` callbacks via a shared App Group → exportable, minute-resolution). Blocking via `ManagedSettings`.
- iOS is built only after v1 clears **~$1,000** (self-funds the build + the FamilyControls entitlement review).

## Rationale
Solve the pain (overuse) before adding productivity. Android gives full per-second data + widgets; iOS sandboxes usage data — the `DeviceActivityReport` extension can't export, but the `DeviceActivityMonitor` extension + threshold-counting can. Blocking is iOS's strong suit and the proven revenue tier. (Spotify Wrapped is first-party self-tracking — not a model for cross-app tracking.)

## Rejected alternatives
- iOS feature parity (impossible — the sandbox won't expose per-second data).
- VPN-based iOS tracking (Apple's 2019 crackdown; App-Store rejection risk).
- Planner (productivity) before control.

## Consequences
iOS is a coarser (minute-level) tracking product + best-in-class blocking; some texture (quick-checks, background "Listening", the smooth live-drain) is Android-only.
