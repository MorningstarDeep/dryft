# ADR-0010: v1 build-phase decomposition + build-as-needed planning
Status: Accepted (2026-07-01)

## Context
The original v1 build list sliced phases **by screen** — P2 Today, P3 Merchants, P4 Story, P5 widgets/onboarding/notifications, P6 community. Planning P2 exposed the flaw: "P2 = Today" secretly also had to bootstrap the *entire* design system (theme, the circadian value-glow engine, glass, type, motion primitives, the 3-tab shell, app label/icon resolution) — a cross-cutting foundation every screen sits on — **and** the day→night seal, whose content (Day Type, spotlight, you-vs-you, share) is identity + card work that lives phases away. One phase was silently overloaded, and one feature was filed in the wrong drawer. (This is a build-planning decision; it does **not** touch ADR-0003 platform phasing or ADR-0007's locked circadian signature — only *when* things are built.)

## Decision
**1. Re-slice the v1 build phases at their real joints** (see `build-guide.md` for the live list):
- P1 — Foundation + Tracking Engine *(built)*
- **P2 — UI Foundation** *(extracted, in front of the screens)*: design tokens, the circadian accent + value-glow engine (static-accent option), targeted glass + reduce-transparency fallback, motion primitives, the 3-tab app shell + avatar, the app label+icon resolver.
- P3 — Today (live day side)
- P4 — Merchants + Categories
- **P5 — Identity + Nightly Statement + the Seal** *(the seal moved here, to the identity it depends on)*
- P6 — Story: Wraps + Insights + Shareable cards
- P7 — Widgets + onboarding + notifications
- P8 — Community + backend + Free/Pro

**2. Build-as-needed planning (provisional boundaries).** Phase boundaries are not a frozen contract. At the start of each phase, re-check the map against what is actually needed and actually built. If a phase needs something not yet built, **restructure the phases to build it then, where it belongs** — never pre-decide the whole tree and then keep deferring pieces. Build a thing when a phase needs it.

## Rationale
Cut at real joints, not screen names: a cross-cutting foundation earns its own phase before the screens that consume it; a feature belongs with its dependencies, not the screen it visually lives on. Each phase is then coherent, right-sized, and ends in something verifiable on-device. Build-as-needed keeps the plan honest — it prevents both the "overloaded first screen" failure and the opposite "defer everything forever" failure, and lets what earlier phases teach us reshape later ones.

## Rejected alternatives
- **Keep the screen-sliced phases, hack intra-phase splits/deferrals into P2** — papers over the mis-sliced boundary with jargon; the overload just moves around. (This is what the re-plan replaces.)
- **One giant "all UI" phase** — unshippable, unverifiable, defeats phase-by-phase learning.
- **Fully pre-plan P2–P8 in detail now** — violates plan-just-before-build; earlier phases change later ones.

## Consequences
Two more phases than the old list (UI Foundation extracted; Story-wraps split from identity/seal), each coherent. The old screen-based numbering is superseded by the list in `build-guide.md`. Each phase still gets its own plan, written just before it's built, and may re-shape the phases after it.
