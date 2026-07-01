# Dryft — Build Guide (Founder Playbook)

**What this is:** your step-by-step guide to building Dryft — the order of work, when to open a new chat, when to plan vs build, and how to know "what's next."

**For future chats:** when the founder asks **"what's next?"**, read this phase list + the live status in project memory (`dryft-project-overview` → the "Current stage" line), then reply with the phase list (with status) and **one line: "→ Next: <the single next action>"** and what to type to start it. Keep it plain and short.

---

## Tech stack (locked — see ADR-0006)

- **Language:** Kotlin · **UI:** Jetpack Compose
- **Architecture:** Clean Architecture, 3 modules — `domain` (pure logic), `data` (Android), `app`
- **DI:** Hilt · **Database:** Room · **Background:** WorkManager · **Settings:** DataStore · **Async:** Coroutines/Flow
- **Build:** Gradle (Kotlin DSL) + version catalog · **Tests:** JUnit/kotlin.test (fast, on your computer) + Room instrumented (on a device)
- **Runs on:** Android 8.0+ (API 26), targets latest Android (API 36)
- iOS (v2, later): Swift/SwiftUI — not now.

## Dev environment — one-time setup (what YOU install)

1. **Android Studio** (latest stable) — one install gives you the JDK (17), Kotlin, Gradle, the Android SDK, the emulator, and Google's own AI **Gemini Agent Mode**. Needed even when building from the CLI.
2. **Android CLI 1.0** (Google's agent-first command-line toolchain, shipped at I/O 2026) — on **Windows**, run this in an **Administrator** terminal (official Google installer from `dl.google.com`):
   ```
   curl.exe -fsSL https://dl.google.com/android/cli/latest/windows_x86_64/install_admin.cmd -o "%TEMP%\i.cmd" && "%TEMP%\i.cmd"
   ```
   (WinGet is an alternative; check the official Android CLI docs if the command changes.) **This is the key piece for how we build:** Claude Code uses it to scaffold, build, run, manage the emulator, render Compose previews, and run UI tests *without opening the IDE*. Google built it for AI agents like Claude Code (~70% fewer tokens, ~3× faster than driving the IDE). **Implementation sessions should prefer the Android CLI** (`android build` / `android run` / `android test` / `android studio …`); `./gradlew` remains the underlying build and still works.
3. In Android Studio → SDK Manager (or via the Android CLI): install the **Android SDK Platform (API 36)** + build tools.
4. **A real Android phone for testing** (Developer Options → USB debugging on). Use a real phone, *not* just an emulator — Dryft reads real app-usage data, which an emulator doesn't have.
5. **Git** for version control (bundled with Android Studio). Optional: a private GitHub repo for backup.

That's it. **The project itself (Gradle files, modules, dependencies, manifest) is NOT set up by hand** — the "implement P1" session builds all of it automatically as its first tasks (Milestone A of the P1 plan), driven via the Android CLI.

## How we build — the 5-step loop (repeat for every phase)

1. **Plan** — research first (the 3 lenses), then write a phase plan in `docs/plans/`. One phase = one plan.
2. **Build** — in a fresh chat, implement the plan task-by-task (subagent-driven, test-driven, ponytail).
3. **Verify** — run the app + tests; confirm the phase's "definition of done."
4. **Record** — log big decisions as ADRs (`docs/decisions/`); update the specs + memory status.
5. **Next** — move to the next phase. Repeat.

## v1 phases (build in this order)

- **P1 — Foundation + Tracking Engine** — the core that tracks where time goes. *(plan done: `docs/plans/2026-06-30-p1-foundation-tracking-engine.md`)*
- **P2 — Today screen** — the live home that seals into the nightly statement.
- **P3 — Merchants screen** — where your time goes, app by app (+ categories).
- **P4 — Story screen + wraps + identity** — weekly/monthly/yearly wraps, Financial Obituary, Spender/Day Types.
- **P5 — Widgets + onboarding + notifications + shareable cards.**
- **P6 — Community (opt-in) + backend + Free/Pro.**
- Then: **polish → Play Store launch.**

(Live status of which phase is done / in progress / next lives in memory's "Current stage.")

## When to start a NEW chat

- **One new chat per phase build.** Keeps context clean and the chat fast.
- Also start fresh when a chat gets very long/slow, or when switching from planning to building.
- You won't lose context: every new chat auto-loads `CLAUDE.md`, the ADRs, the specs, and memory. The new chat already knows the project.

## When to plan vs build

- **Plan each phase just before you build it — not all upfront.** Earlier phases teach you things; plan with that knowledge.
- P1 is planned. Plan P2 only when you're ready to build P2.

## What to type to start each step

- **"What's next?"** → the chat shows the phase list + the next action.
- **"Plan P2"** (or P3…) → research + write that phase's plan.
- **"Implement P1"** (or whichever phase is planned) → build it task-by-task.
- **"Verify P1"** → run it and check the done-criteria.

## Decision discipline (so nothing is ever lost)

- Big/contested decisions → a new ADR in `docs/decisions/` (append-only; supersede, never overwrite).
- The specs (`docs/product-spec.md`, `docs/design-spec.md`) are the single source of truth for *what*.
- Memory carries the live *status*. No duplicate specs.

## After v1 is built

1. **Launch** on the Play Store.
2. **Watch the kill metric:** D30 retention + share rate. If awareness alone doesn't retain, pull v2 (blocking) forward.
3. **Gate:** once v1 clears ~$1,000, start **v2** (iOS + app blocking). Then **v3** (planner + intentionality score).

## Pre-launch checklist (do in parallel with P5/P6)

- Logo + brand assets (the one visual artifact still pending).
- Play Store listing: screenshots from the real app, description, category (Finance vs Productivity — TBD).
- Privacy policy (covers the opt-in anonymized community data).
- Pricing set up (Free / Pro).

---

*Stable methodology lives here; live status lives in memory. When in doubt: research-first, plan before build, one phase at a time, record the why.*
