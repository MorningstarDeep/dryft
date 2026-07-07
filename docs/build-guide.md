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

Re-sliced at the real joints (ADR-0010): the UI foundation is pulled in front of the screens, and the day→night seal sits with the identity it needs — so no phase is secretly overloaded and nothing is deferred for its own sake.

- **P1 — Foundation + Tracking Engine** — the headless core that tracks where time goes. *(plan: `docs/plans/2026-06-30-p1-foundation-tracking-engine.md`; built + committed)*
- **P2 — UI Foundation** — the design system everything sits on: color/type/spacing tokens, the circadian accent + value-glow engine (static-accent option), targeted glass + reduce-transparency fallback, motion primitives (odometer/post/stamp), the 3-tab app shell (Today/Merchants/Story + avatar) with empty scaffolds, and the app label+icon resolver. *(built + committed; verified on device)*
  - **↳ DEFERRED todo (P2 tail):** **generate + commit the Baseline Profile.** The harness + `ReportDrawn` + the AGP-9.2 dependency fix are all in place; the profiling runner just **hangs on the Vivo test phone** (custom OEM ROM + alpha benchmark tooling). Generate it on a **Pixel or an AOSP emulator (API 33+)**: `./gradlew :app:generateBaselineProfile -Pandroid.testInstrumentationRunnerArguments.class=com.dryft.baselineprofile.BaselineProfileGenerator`, then commit `app/src/release/generated/baselineProfiles/`. `profileinstaller` already consumes it. (See memory `dryft-agp9-benchmark-fix`.)
- **P3 — Today** — grew far beyond its original slice (founder-driven): the two-register home — lean live day + the 11 PM seal ritual + the full narrated night statement (chapters, day-facts, signature visuals, share cards, yesterday's statement). Time-as-unit (ADR-0012) and the seal (ADR-0013, pulled from P5) landed here. *(plans: `docs/plans/2026-07-02-p3-today.md` + `docs/plans/2026-07-05-day-facts-catalog.md`; **built + verified on device + committed**. Full-screen STORY player (tap L/R nav, per-card HD image share to sheet + IG-story deep-link, DRYFT branding baked into the card), Wrapped-grade cards (two-section top-5, category, golden hour, average sitting) + scroll leaderboard, distinct per-card watermark motifs + a subtle app-open-varied motif behind the home hero — all done. Reveal-time setting (user-chosen seal hour, Profile → Statement) + 00–04 small-hours window (Today shows yesterday's sealed statement until 4 AM) — done. **P3 COMPLETE.**)*
  - **↳ KNOWN ISSUE (flagged, deferred — tracking accuracy, not a P3 blocker):** UsageStats **attribution** under-counts some apps — the reproduced case is Gemini showing **"0s"** for a real ~30s cleanly-closed session (and pickups/opens miscounting). This is *not* the frozen-past-day gap already fixed by `refreshDay` — a cleanly-closed session still reads 0s, pointing at an Android event-attribution quirk (multi-process/activity apps logging foreground under a different package/window). **Next step to root-cause:** capture a **raw `UsageEvents` dump** from the device for a session of known duration, then decide on a `queryUsageStats().totalTimeInForeground` supplement for the per-app tally — ADR-level, because it must not break the Layer-1 "buckets sum to elapsed" invariant. Owner: revisit before Play-Store polish.
- **P4 — Merchants + Categories** — where your time goes, app by app: category system, holdings list, brand-hue glass cards, neutral trend + detail sheet.
- **P5 — Identity** — Spender/Day Types + App of the Day, deepening the statement's content. *(The seal + nightly statement themselves were pulled forward and built in P3 — ADR-0013.)*
- **P6 — Story: Wraps + Insights + Shareable cards** — Weekly/Monthly/Yearly wraps + Financial Obituary, insights, heatmap archive, Story hub, and the shareable-card export pipeline.
- **P7 — Widgets + onboarding + notifications.**
- **P8 — Community (opt-in) + backend + Free/Pro.**
- Then: **polish → Play Store launch.**

(Live status of which phase is done / in progress / next lives in memory's "Current stage.")

## When to start a NEW chat

- **One new chat per phase build.** Keeps context clean and the chat fast.
- Also start fresh when a chat gets very long/slow, or when switching from planning to building.
- You won't lose context: every new chat auto-loads `CLAUDE.md`, the ADRs, the specs, and memory. The new chat already knows the project.

## When to plan vs build

- **Plan each phase just before you build it — not all upfront.** Earlier phases teach you things; plan with that knowledge.
- **Phase boundaries are provisional; build as you need things (ADR-0010).** At the start of each phase, re-check the map against what's actually needed and actually built. If a phase turns out to need something not yet built, **restructure the phases** to build it now — never pre-decide everything and then keep deferring. Build a thing when a phase needs it, where it belongs.
- P1 is built. Plan the next phase only when you're ready to build it.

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
