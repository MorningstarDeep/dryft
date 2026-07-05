# ADR-0007: Visual direction — dark money-terminal + circadian value-glow
Status: Accepted (2026-06-30)

## Context
Resolve the banking-vs-stock identity, and make a *time* app (wearing a money metaphor) feel unique without hurting clarity.

## Decision
**Dual-register design:** a calm dark "money-terminal" base (one accent, numbers-first, glass) + a bold Wrapped "story" register for reveals/wraps. Signature: an ambient **value-glow** canvas + a **circadian, sun-following accent** (one engine: dawn-blue → yellow → orange → teal → twilight → indigo; anchor = indigo/twilight; with a static-accent option). **Targeted glassmorphism** + per-app **brand-hue glass cards** (hue = identity only, never a signal).

## Rationale
Research: trust = clarity, color-as-signal, dual-register fits the hybrid identity, and Wrapped wins by making data an identity story. The circadian glow makes the passage of time *felt* and is uniquely ownable for an app named after drift.

## Rejected alternatives
- **Hourglass / sand metaphor — reads as a timer, not a bank. Do not revisit.**
- Light-minimal base (less distinctive).
- Bold-everywhere (fights the fintech clarity rule on daily screens).

## Consequences
Must validate text contrast across **every** circadian phase (lighter hues like yellow are the risk); glass needs a transparency control + a reduce-transparency fallback.

## Amendment (2026-07-02): value-glow is *scoped*, not app-wide
Founder direction after seeing P3 on device: the ambient value-glow as a **full-screen background** recolored the whole app and read generic. **The glow is now scoped to the single surface that owns the balance — the Today hero card** (the app background is the solid dark base). This *keeps* the signature (dark money-terminal + circadian accent, felt on the balance) while making it purposeful rather than a wash. The circadian **accent** still tints chrome app-wide (glass nav, icons) via `LocalCircadianAccent`; only the *glow render* is scoped. See design-spec §2/§4 (revised).
