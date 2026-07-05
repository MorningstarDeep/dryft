# Dryft — Project Guide (read first)

Dryft is a **bank statement for your day** — it reframes phone time with banking language (merchants, transactions, statement, "spent"), denominated in **time itself (hours & minutes)**, to make time-spending visible WITHOUT guilt. Awareness-first, no-loss, never moralizes about apps. *(The "Rifts"/seconds currency was **retired 2026-07-02 — ADR-0012**; time is the unit. "86,400 seconds / 24 hours" survives only as an optional onboarding reveal, not the everyday unit.)*

## Single sources of truth — do NOT create duplicate specs
- **Product / logic:** `docs/product-spec.md`
- **Design:** `docs/design-spec.md`
- **The *why* behind decisions (append-only):** `docs/decisions/` (ADRs)
- **How to build it + "what's next":** `docs/build-guide.md` (the founder playbook — phase order, session rhythm; pair with memory's live "Current stage")
- Update the single source; record contested/foundational decisions as ADRs. The original idea doc is archived at `docs/archive/original-vision-doc.md` — superseded (its reward economy was discarded; see ADR-0001).

## Phasing
- **v1 Awareness** — Android only, native, true per-second tracking.
- **v2 Control** — app blocking + iOS (Screen Time API threshold technique).
- **v3 Productivity** — planner + the 0–100 anti-drift Intentionality score.

## Stack (ADR-0006)
v1: Native **Kotlin + Jetpack Compose**, Clean Architecture + feature modules, Hilt, Room, Coroutines/Flow, WorkManager (roll-ups) + a foreground service (live figures). v2 iOS: native Swift/SwiftUI. Shared = benchmarking backend only.

## Working rules (locked by the user)
1. **Research-first (iron rule):** at every UI/UX/design/feature/tooling/implementation crossroad, research BEFORE deciding or showing options. Three lenses: best practices (WebSearch + design skills), real audience sentiment (`last30days` skill), concrete visual references (galleries — Mobbin / UI Sources / Dribbble / Screenlane / Pinterest first; Godly / Awwwards / Landingfolio / Siteinspire secondary). Never decide a subjective call from memory. **Never ship generic/templated design** — use the design-intelligence skills (`frontend-design`, `impeccable`, `ui-ux-pro-max`) + research to make every design distinctive and out-of-the-box.
2. **Code:** always use the **ponytail** skill (laziest working solution; no over-engineering). Always **test** properly.
3. **Before any code:** research the best project/memory setup first (done — this file + ADRs).
4. **Never assume — confirm.** Help the user decide (recommendation + rationale), even when showing options.
5. **Consistency:** no contradictions, no duplicate specs, never forget locked decisions. When a decision changes, **supersede** its ADR (don't silently edit). **Keep the context current as you go (iron rule):** whenever you improvise, decide, or change course, immediately update the durable context it touches — the relevant **ADR, specs, `CLAUDE.md`, and/or memory** — so future chats know the *what* and the *why*. Never move on leaving the record stale; an undocumented improvisation is a decision lost.
6. **Official-docs-first (iron rule):** before writing ANY code for something — a library, API, config, or fix — check its **official / latest documentation first**. Never code it from memory or assumption. Same when hitting an error. Never use outdated, obsolete, or deprecated practices, versions, dependencies, or code. **When a fix fails, go to the official docs — don't reiterate (iron rule):** the moment an attempted fix doesn't work, STOP trying variations of the same thing; go straight to the **official docs / release notes / issue tracker** for the exact root cause and fix, *then* act once. Never brute-force the same class of error repeatedly. **Improvise on spikes & surprises (iron rule):** whenever a plan's open spike resolves differently than predicted, or docs/reality/an error diverge from what was expected, **adapt on the spot** — resolve it against current reality and record the deviation (a new/superseding ADR or a code note per rule 5) — never force a stale prediction, and never stall waiting when a sound, research-backed path forward exists.
7. **Communicate simply:** answers and explanations in plain, precise language — no needless jargon, no overcomplication.
8. **Device operations — ask first (locked):** never install / run / launch / tap / screenshot / navigate on the physical test device without **asking and getting confirmation first**, and only when it's genuinely **necessary**. When device interaction is warranted, use the **android CLI** (`android screen capture`, `android layout` for element-accurate targeting) — not raw `adb` with guessed coordinates. Building, compiling, and running unit tests need no such confirmation; touching the real phone does.

## Discarded for good (do not revive)
The reward economy: Savings Rifts, Dividends, per-app reward points, borrow-from-tomorrow, the 3-layer override (ADR-0001). The hourglass/sand visual metaphor (ADR-0007).

## Claude memory
Durable rules/overview also live in Claude memory: `MEMORY.md` + the `dryft-*` files.
