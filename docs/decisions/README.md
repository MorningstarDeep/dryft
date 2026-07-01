# Decision Records (ADRs)

Append-only log of significant decisions and their **rationale** — the *why*, the constraints, and what was **rejected**. The specs hold the *what*; ADRs hold the *why*.

## Discipline
- **One decision per record.** Keep it concise.
- **Append-only / immutable:** never edit an Accepted record. If a decision changes, write a NEW ADR that **supersedes** the old one and link both — this preserves the history of *when and why* the direction shifted.
- **Status:** Proposed | Accepted | Superseded by ADR-XXXX.
- Capture contested/foundational decisions here; routine detail stays in the specs.

## Template
```
# ADR-XXXX: Title
Status: Accepted (YYYY-MM-DD)
## Context
## Decision
## Rationale
## Rejected alternatives
## Consequences
```

## Index
- [0001](0001-discard-reward-economy.md) — Discard the reward-economy engine; single Rift ledger
- [0002](0002-awareness-no-loss.md) — Awareness-first, no-loss (no moral score in v1/v2)
- [0003](0003-phasing-and-platform.md) — Phasing & platform (Android v1, iOS v2 via Screen Time threshold technique)
- [0004](0004-data-model.md) — Data model: apps + Sleep + Offline, per-second precedence, two layers
- [0005](0005-monetization.md) — Monetization: wraps free, Pro = polish, Vault (v2 blocking) = revenue tier
- [0006](0006-native-stack.md) — Native Kotlin/Compose stack + architecture
- [0007](0007-visual-direction.md) — Visual direction: dark money-terminal + circadian value-glow (hourglass rejected)
- [0008](0008-merchants-neutral-trend.md) — Merchants: neutral trend + time-series graphs (green=good solved)
- [0009](0009-tracking-engine.md) — Tracking engine: WorkManager-first + in-app live loop (no persistent service in v1)
- [0010](0010-build-phase-decomposition.md) — v1 build-phase decomposition (UI Foundation before screens; seal with identity) + build-as-needed planning
- [0011](0011-material3-expressive-alpha-pin.md) — Pin material3 to 1.5.0-alpha for the public Expressive motion API (MotionScheme.expressive() is internal in 1.4.0)

**Candidate future ADRs** (rationale currently in the specs): targeted glassmorphism; opt-in anonymous community / hybrid privacy; onboarding flow; dry-wit voice.
