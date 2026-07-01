# ADR-0011: Pin material3 to 1.5.0-alpha for the public Expressive motion API
Status: Accepted (2026-07-01)

## Context
design-spec §11 **LOCKS** Material 3 Expressive `MotionScheme.expressive()` as the spring foundation — every motion in Dryft pulls interruptible/retargetable spring tokens from it via `MaterialExpressiveTheme` in `DryftTheme`. The P2 plan flagged this as an open spike: "material3 `MotionScheme.expressive()` min version."

Executing it exposed the reality: in **material3 1.4.0 (the current stable, mapped by Compose BOM 2026.06.00)**, `MaterialExpressiveTheme`, `MotionScheme`, and `ExperimentalMaterial3ExpressiveApi` are compiled **`internal`** — not callable from app code. The Expressive theme + motion API is *public* only from the **1.5.0-alpha** line (`MotionScheme` graduated to stable in 1.5.0-alpha15; `MaterialExpressiveTheme` promoted in 1.5.0-alpha18). Latest is **1.5.0-alpha22** (2026-06-17), the same month as our BOM.

## Decision
**Pin `androidx.compose.material3:material3` to `1.5.0-alpha22`**, overriding the version the Compose BOM 2026.06.00 would supply (1.4.0), while every other Compose artifact stays BOM-managed on stable (compose-ui 1.11.3). The pin lives in the version catalog with a comment pointing here; it applies to both `:app` and `:core:designsystem` (one version, no split-brain).

## Rationale
- The design signature (iPhone-grade, interruptible expressive springs) is a **locked, co-equal north star** — not negotiable down to a hand-rolled approximation.
- **Blast radius (corrected at execution):** material3 1.5.0-alpha22 *transitively requires* **compose-ui 1.12.0-alpha03**, which is higher than the BOM's stable 1.11.3 — so Gradle resolves the **whole Compose UI stack (ui, foundation, animation) to 1.12.0-alpha03**, not just material3. You cannot take the alpha Expressive API without an alpha-compatible Compose. Verified building: `:app` + `:core:designsystem` `BUILD SUCCESSFUL` on `ui 1.12.0-alpha03` + `material3 1.5.0-alpha22`. (An earlier draft of this ADR wrongly claimed only material3 would go alpha; reality is the full Compose UI stack rides the alpha channel until material3 Expressive ships stable.)
- The alternative (hand-defining spring tokens to mimic Expressive on stable material3) duplicates a first-party system Google is actively shipping, and would drift from it — more code, less correct, against ponytail + "no obsolete/DIY-what-the-platform-does."

## Rejected alternatives
- **Stay on material3 1.4.0 stable, hand-roll `DryftMotion` spring specs** — reproduces internal Google tokens by hand, diverges over time, and still isn't "MotionScheme.expressive()". Rejected: the spec locks the real API; springs are interruptible regardless, but the token source should be first-party.
- **Force compose-ui back to stable 1.11.3 while keeping material3 alpha22** — unsupported: alpha material3 compiles against alpha compose APIs; downgrading UI would break it. Accepting the transitive alpha Compose is the coherent choice.

## Consequences
- We track the material3 1.5.0-alpha line **and the transitively-pulled compose-ui 1.12.0-alpha line** until Expressive stabilises (expected material3 1.5.0 stable). Revisit the pins at each phase; once a stable material3 exposes the Expressive API, drop the pin and fold back to BOM-managed stable Compose.
- alpha API surface may shift between alphas — motion code centralises spring access (`motion/Motion.kt` `DryftMotion`) so a rename touches one file. This session already hit one such rename (`preferredFrameRate`, not `requestedFrameRate`).
- Does not affect ADR-0006 (stack) or ADR-0007 (visual direction); this is a version-sourcing decision for a locked API. Whole-stack alpha risk is the accepted cost of the locked Expressive motion signature in a pre-launch build.
