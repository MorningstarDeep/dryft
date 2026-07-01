# P2 — UI Foundation — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: use superpowers:subagent-driven-development (or executing-plans) to implement task-by-task. Steps use checkbox (`- [ ]`) syntax. Always use the **ponytail** approach (laziest working solution — but *never* trim the requested motion/perf polish) and **test properly**. Research-first + official-docs-first (`CLAUDE.md`): re-check each library's latest docs at execution and pin versions then.

**Goal:** Build the reusable **UI foundation** every v1 screen sits on — the design system (tokens, circadian value-glow engine, targeted glass, motion primitives, iconography), the **buttery motion + performance stack** (M3 Expressive springs, shared-element + predictive-back nav, Baseline Profile + jank verification), and the **3-tab app shell** — proven on a real phone in a Design Gallery. **North star (design-spec §1.7):** an app people would install for the feel, that makes an Android phone feel like the latest iPhone — **and never drops a frame (120fps / P99 < 8ms)**. No feature screens yet (Today is P3).

**Architecture:** A new **`core:designsystem`** Android-library module holds theme + reusable components (reusable by every future feature). The shell (Navigation-Compose + `SharedTransitionLayout`, glass bottom nav, empty Today/Merchants/Story scaffolds, Profile, the retained P1 debug screen, the Design Gallery) lives in **`:app`**. **`core:data`** gains a shared **`AppInfoResolver`** (app label + icon). A **`:baselineprofile`** Macrobenchmark module generates the Baseline Profile and hosts the jank/frame-timing checks. Clean Architecture + feature modules (ADR-0006); UI state = immutable `UiState` via `StateFlow`, consumed with `collectAsStateWithLifecycle()`.

**Locked design inputs (do not re-decide — research already done):** design-spec §2 (dark money-terminal + circadian value-glow), §3 (3-tab nav), §4 (Today — *built in P3*, but its canvas/hero primitives are foundation here), §5 (glass = **Haze**), §8 (color/type/spacing + **iconography = Material Symbols Rounded variable + Rive-later**), §11 (**Motion & performance engineering** — M3 Expressive `MotionScheme`, `SharedTransitionLayout` + Navigation-Compose + predictive back, choreography principles, 120fps draw-phase rule, Baseline Profile + strong-skipping + Macrobenchmark/JankStats). ADR-0007 (visual direction), ADR-0010 (phase decomposition + build-as-needed).

## Global constraints
- **minSdk 26, compileSdk/targetSdk 36+** (pin latest stable at execution). Java 17.
- **Everything ambient/animated is GPU-cheap:** animate via `graphicsLayer` (alpha/scale/translate) and read animated state in the **draw phase** (`drawBehind`/`drawWithCache`) — never recompose/relayout in an animation loop; **zero allocation** in the loop. (design-spec §11)
- **All motion springs from `MotionScheme.expressive()`** — no ad-hoc `tween` durations for interactive motion (ambient glow is the exception: a slow clock-driven interpolation).
- **Accessibility is not optional:** every circadian phase holds text/UI contrast **≥ 4.5:1** on base `#0D0E12` (validated by a unit test); honor **reduce-motion** (springs → `snap()` + haptic) and **reduce-transparency** (glass → opaque scrim); ship in-app transparency + static-accent controls; touch targets ≥ 48dp.
- **Circadian tint / brand hue = identity only, never a performance signal** (design-spec §6/§8).
- **Pure logic** (circadian color mapping, contrast math, odometer digit/direction, resolver cache) lives in plain-Kotlin form that is **JVM-unit-testable without Android** (use ARGB `Long` + a pure WCAG contrast fn; map to Compose `Color` only at the composable boundary).
- **Fonts bundled, not fetched:** Inter variable + Material Symbols Rounded variable as font resources (both OFL). No runtime font download.
- **Frugal by default (design-spec §1.8 / §11 Battery):** the 120Hz is spent **only on brief interactions**; the ambient glow renders at a **low frame rate** and **pauses when unseen**; one **`QualityTier` (Full→Reduced→Static)** driven by battery level + `isPowerSaveMode()` + `getThermalHeadroom()` degrades glow/blur/motion gracefully (unified with reduce-motion/-transparency). Glass stays targeted (no stacked blur / overdraw). Background stays as ADR-0009 (no persistent service). Battery draw is **measured**, not assumed.

## File / module structure
```
settings.gradle.kts                         (+ :core:designsystem, :baselineprofile)
gradle/libs.versions.toml                   (+ nav, haze, material3/BOM bump, benchmark, jankstats, profileinstaller)

core/designsystem/                          (Android library, Compose)
  src/main/kotlin/com/dryft/core/designsystem/
    theme/Color.kt  theme/Type.kt  theme/Spacing.kt  theme/DryftTheme.kt
    circadian/CircadianAccent.kt            (PURE: argb keyframes + interpolation + WCAG contrast)
    glow/AmbientGlowCanvas.kt               (radial ShaderBrush in drawBehind)
    glass/GlassSurface.kt                   (Haze + barrier + scrim fallback)
    motion/Motion.kt                        (rememberReducedMotion + haptic + spring specs)
    motion/Odometer.kt  motion/PostingRow.kt  motion/Stamp.kt  motion/StaggeredReveal.kt
    icon/DryftIcon.kt                       (Material Symbols variable-font glyph, animatable FILL/weight)
  src/main/res/font/                        (inter_variable.ttf, material_symbols_rounded.ttf)
  src/test/kotlin/...                       (JVM: CircadianAccent, contrast, odometer math)

core/data/  (+) usage/AppInfoResolver.kt    (PackageManager label+icon, cached)

app/
  src/main/kotlin/com/dryft/
    MainActivity.kt                         (hosts DryftApp; was DebugLedgerScreen)
    ui/DryftApp.kt                          (NavHost in SharedTransitionLayout + predictive back)
    ui/shell/BottomNav.kt  ui/shell/DryftNavHost.kt
    ui/today/TodayScaffold.kt  ui/merchants/MerchantsScaffold.kt  ui/story/StoryScaffold.kt
    ui/profile/ProfileScreen.kt             (settings + links to Debug ledger + Design Gallery)
    ui/gallery/DesignGalleryScreen.kt       (the P2 proof)
    perf/JankReporter.kt                    (JankStats, debug)

baselineprofile/                            (Macrobenchmark module)
  src/main/kotlin/... BaselineProfileGenerator.kt  StartupBenchmark.kt  ScrollJankBenchmark.kt
```

---

## Milestone A — Design-system module, theme, tokens, dependencies

### Task A1: Modules + version catalog + deps
**Files:** `settings.gradle.kts`, `gradle/libs.versions.toml`, `core/designsystem/build.gradle.kts`, `app/build.gradle.kts` (add deps).

- [ ] **Step 1:** Add `:core:designsystem` (android-library + kotlin-android + compose) and `:baselineprofile` (test module — see Milestone E) to `settings.gradle.kts`.
- [ ] **Step 2:** Version-catalog additions (**pin latest stable at execution; verify official docs**):
  - `androidx.navigation:navigation-compose` (predictive back needs ≥ 2.8).
  - `dev.chrisbanes.haze:haze` + `dev.chrisbanes.haze:haze-materials` (latest).
  - **Compose BOM bump** so `material3` exposes `MotionScheme.expressive()` (material3 **≥ 1.4.0 stable**) and Compose UI **≥ 1.9** exposes the adaptive-refresh modifier. **SPIKE:** confirm both minimums at execution.
  - `androidx.profileinstaller:profileinstaller`; `androidx.benchmark:benchmark-macro-junit4`; `androidx.metrics:metrics-performance` (JankStats).
- [ ] **Step 3:** `core/designsystem/build.gradle.kts` — android lib, `buildFeatures { compose = true }`, compose BOM, material3, ui, ui-graphics, haze; `implementation(project(":core:domain"))` only if needed (keep it UI-pure). Java 17.
- [ ] **Step 4:** `app/build.gradle.kts` — add `:core:designsystem`, navigation-compose, haze, jankstats, profileinstaller; enable **Compose strong skipping** (Kotlin 2.x compose compiler default) and reference a `compose_stability.conf` (Task E1).
- [ ] **Step 5: Build** `:app:assembleDebug` → BUILD SUCCESSFUL (empty module compiles). **Commit** — `chore: designsystem + baselineprofile modules, P2 deps`.

### Task A2: Tokens + `DryftTheme`
**Files:** `theme/Color.kt`, `theme/Spacing.kt`, `theme/Type.kt`, `theme/DryftTheme.kt`; bundle `inter_variable.ttf`.

- [ ] **Step 1:** `Color.kt` — the surface ramp (`#0D0E12`→`#16181F`→`#1E212B`→`#262A36`), text (`#ECECF1`/`#A6A8B3`/`#6E707C`), neutral-trend slate, amber-warning. Dark `ColorScheme`. (design-spec §8)
- [ ] **Step 2:** `Spacing.kt` — 8pt scale as a small immutable holder + `CompositionLocal` (`LocalSpacing`).
- [ ] **Step 3:** `Type.kt` — Inter variable `FontFamily` with **tabular figures** (`FontFeatureSetting("tnum")` / tabular axis); the type scale (Display 48–64 … Caption). No thin weights < 13px.
- [ ] **Step 4:** `DryftTheme.kt` — wrap `MaterialExpressiveTheme(colorScheme = dark, motionScheme = MotionScheme.expressive(), typography = …)`; provide `LocalSpacing` and a `LocalCircadianAccent` (filled in Milestone B). **This is the single entry point every screen uses.**
- [ ] **Step 5: Commit** — `feat(designsystem): dark tokens + Inter tabular type + DryftTheme (M3 Expressive springs)`.

---

## Milestone B — Circadian accent + value-glow engine (TDD)

### Task B1: `CircadianAccent` — pure color engine (TDD)
**Files:** `circadian/CircadianAccent.kt`, test `circadian/CircadianAccentTest.kt`.

**Produces (pure, ARGB `Long`, no Android):**
`object CircadianAccent { fun accentAt(minuteOfDay: Int): Long; fun contrastOnBase(argb: Long): Double; val phases: List<Phase> }` — the sun-following cycle (dawn-blue → morning-yellow → midday → afternoon-orange → golden → evening-teal → dusk-twilight → night-indigo → loop), smooth interpolation between keyframes, wrap-around at midnight.

- [ ] **Step 1: Failing tests:** keyframe minute → exact hue; midpoint interpolates between neighbours; **wrap-around** (23:59→00:00 continuous, no jump); **contrast invariant** — `for every minute, contrastOnBase(accentAt(m)) >= 4.5` (this is the accessibility guarantee, esp. the yellow phase); phases list ordered + covers 24h.
- [ ] **Step 2: Run — FAIL.**
- [ ] **Step 3: Implement** — keyframe list of (minute, argb); linear interpolation in a perceptually-OK space (interpolate in sRGB is fine for v1; note upgrade to OKLab if a phase looks muddy — `// ponytail: sRGB lerp; OKLab if a phase reads muddy`); `contrastOnBase` = pure WCAG 2.1 relative-luminance ratio vs `#0D0E12`. If any keyframe fails 4.5:1, lighten it until it passes (that's why the test exists).
- [ ] **Step 4: Run — PASS. Commit** — `feat(designsystem): pure circadian accent engine + WCAG contrast invariant`.

### Task B2: `AmbientGlowCanvas` composable
**Files:** `glow/AmbientGlowCanvas.kt`.

- [ ] **Step 1:** A `Modifier`/composable that draws the value-glow behind content: a **radial `ShaderBrush`** (`RadialGradientShader`) whose center-color = the live accent and whose radius/intensity tracks a `remainingFraction` param — drawn in **`drawWithCache { onDrawBehind { … } }`** so the color read stays in the **draw phase** (no recomposition). ([Brush docs](https://developer.android.com/develop/ui/compose/graphics/draw/brush))
- [ ] **Step 2:** Drive the accent from the clock: interpolate `CircadianAccent.accentAt(nowMinute)` and animate it **slowly** (an `Animatable`/`animateColorAsState` over a long duration, or recompute per-minute) — no visible jumps. Add the value to `LocalCircadianAccent` so glass + icons can tint from it.
- [ ] **Step 3 (frugal):** the glow reads **`QualityTier`** (Task C3): `STATIC` → indigo-anchor, no animation; `REDUCED` → lower glow-fps; `FULL` → normal. **Lifecycle-pause** the animation when not visible (screen-off / backgrounded / off-screen). Render at a **low frame rate** (the glow drifts over hours — request LOW via the frame-rate modifier, never 120Hz for ambient). Expose a `staticAccent` settings override. (design-spec §11 Battery)
- [ ] **Step 4:** Gallery-verified (Milestone E). **Commit** — `feat(designsystem): ambient value-glow canvas (draw-phase, circadian-driven)`.

---

## Milestone C — Glass, motion primitives, iconography

### Task C1: `GlassSurface` (Haze)
**Files:** `glass/GlassSurface.kt`.

- [ ] **Step 1:** A `GlassSurface` composable wrapping **Haze** (`hazeSource`/`hazeEffect` per the library's current API — verify at execution) + a **barrier layer** (10–30% tint) so text stays ≥ 4.5:1; blur 15–40px; it **catches `LocalCircadianAccent`** (subtle tint shifts with the day).
- [ ] **Step 2 (frugal):** reads **`QualityTier`** (Task C3): `REDUCED` → thinner/less blur; `STATIC` / below API 31 / **reduce-transparency** → Haze's scrim (opaque low-opacity fill). Expose in-app **transparency intensity** (0 = opaque). **Never stack blurred layers** (overdraw); one blur pass per surface. (design-spec §5/§11)
- [ ] **Step 3: Commit** — `feat(designsystem): GlassSurface on Haze + barrier + scrim fallback`.

### Task C2: `Odometer` (TDD on the pure part)
**Files:** `motion/Odometer.kt`, test `motion/OdometerTest.kt`.

- [ ] **Step 1: Failing tests** on pure helpers: `digitsOf(value): List<Int>` (padding/grouping); `direction(old, new)` derived from the **full number** (so 319→320 rolls *up* even though the ones digit drops).
- [ ] **Step 2: Implement** + composable: a `Row` of per-digit `AnimatedContent` sliding vertically (`slideInVertically`/`fadeIn`) using the **MotionScheme** spring; Inter **tabular** figures so widths don't jitter; direction from the pure helper. ([Animation docs](https://developer.android.com/develop/ui/compose/animation/composables-modifiers))
- [ ] **Step 3: Run — PASS. Commit** — `feat(designsystem): odometer (per-digit spring roll, tabular)`.

### Task C3: Motion primitives + reduce-motion + the adaptive `QualityTier`
**Files:** `motion/Motion.kt`, `perf/QualityTier.kt`, `motion/PostingRow.kt`, `motion/Stamp.kt`, `motion/StaggeredReveal.kt`.

- [ ] **Step 1a:** `Motion.kt` — `rememberReducedMotion()` (reads `Settings.Global.ANIMATOR_DURATION_SCALE == 0`; **SPIKE:** confirm best signal + also expose an in-app toggle) and a `hapticTick()` helper; expose the standard spring specs pulled from `MotionScheme`.
- [ ] **Step 1b:** `perf/QualityTier.kt` — `enum QualityTier { FULL, REDUCED, STATIC }` + `rememberQualityTier()` that unifies the frugality signals (design-spec §11 Battery): **battery level** (BatteryManager), **`PowerManager.isPowerSaveMode()`** (+ observe `ACTION_POWER_SAVE_MODE_CHANGED`), **`getThermalHeadroom()`** (API 30+; degrade before OS throttling — **SPIKE:** device support/forecast), and reduce-motion/-transparency → the tier. Also a `preferredFrameRate` helper: HIGH only for active interactions, LOW for the ambient glow. **This is the single switch the glow (B2), glass (C1), and springs read** — one place, graceful degradation everywhere.
- [ ] **Step 2:** `StaggeredReveal` (index-delayed entrance for lists/cards), `PostingRow` (slide/fade-in + soft haptic — the "transaction posts" moment; a secondary-action glow pulse hook), `Stamp` (scale-overshoot + haptic — the seal/Day-Type stamp). All spring-based; all collapse to `snap()` + haptic under reduce-motion.
- [ ] **Step 3: Commit** — `feat(designsystem): staggered reveal + posting + stamp + reduced-motion`.

### Task C4: Iconography — `DryftIcon` (Material Symbols variable)
**Files:** `icon/DryftIcon.kt`; bundle `material_symbols_rounded.ttf`.

- [ ] **Step 1:** `DryftIcon` renders a Material Symbols **codepoint** as `Text` with animatable **`FontVariation.Settings`** (FILL 0→1, weight, grade, optical-size); a `selected` param springs **FILL 0→1** (outlined→filled morph) via the MotionScheme; optional circadian tint from `LocalCircadianAccent`. **SPIKE:** verify FontVariation FILL/weight axes render on target devices/API (fallback: two static glyphs cross-faded). ([official-docs-first at execution.])
- [ ] **Step 2:** A small named-icon map for the icons P2 needs (the 3 nav tabs + avatar/back/settings). Rive pipeline deferred to the first animated-icon phase (note in code).
- [ ] **Step 3: Commit** — `feat(designsystem): DryftIcon (Material Symbols variable, animatable fill morph)`.

---

## Milestone D — App shell, navigation, shared transitions, resolver

### Task D1: `AppInfoResolver`
**Files:** `core/data/.../usage/AppInfoResolver.kt`, light test.

- [ ] **Step 1:** Resolve package → **label + icon** via `PackageManager`, **in-memory cached** (icons are expensive); return label + a Compose-loadable icon (`Drawable`→`ImageBitmap`/painter). Small interface so UI depends on the abstraction; Hilt-provided.
- [ ] **Step 2:** Unit-test the **cache** logic with a fake PackageManager (hit/miss/uninstalled → graceful fallback label). **Commit** — `feat(data): cached app label+icon resolver`.

### Task D2: App shell — NavHost + SharedTransitionLayout + glass nav
**Files:** `ui/DryftApp.kt`, `ui/shell/DryftNavHost.kt`, `ui/shell/BottomNav.kt`, `ui/{today,merchants,story}/*Scaffold.kt`, `ui/profile/ProfileScreen.kt`, `MainActivity.kt`.

- [ ] **Step 1:** `DryftApp` — `SharedTransitionLayout { NavHost(...) }`; top-level destinations **Today / Merchants / Story** (empty scaffolds on the `AmbientGlowCanvas`) + **Profile** + **Debug** + **Gallery**; saved-state per tab; subtle top-level transitions; **predictive back** enabled (default on 15+; verify NavHost `popExit/popEnter`). ([predictive back](https://developer.android.com/develop/ui/compose/system/predictive-back))
- [ ] **Step 2:** `BottomNav` — a **GlassSurface** bar with 3 `DryftIcon`s doing the **fill-morph on select** + circadian tint; 48dp targets; header **avatar** → Profile.
- [ ] **Step 3:** `ProfileScreen` — settings stubs (sleep window edit reusing `SettingsRepository`; transparency + static-accent + reduce-motion toggles) + links to the **retained P1 debug ledger** and the **Design Gallery**.
- [ ] **Step 4:** `MainActivity` now hosts `DryftApp()` inside `DryftTheme` (replaces the direct `DebugLedgerScreen`; the debug screen moves behind Profile→Debug).
- [ ] **Step 5: Build + run.** **Commit** — `feat(app): shell — glass 3-tab nav + shared-transition scope + predictive back`.

### Task D3: Prove one shared-element drill-down
**Files:** in `DesignGalleryScreen` (Task E3) or a temp gallery card.

- [ ] **Step 1:** One card → detail **`sharedBounds`/`sharedElement`** morph through the NavHost (the pattern P4's merchant→sheet and P5's Today→seal will reuse); confirm predictive-back scrubs it smoothly. One `SharedTransitionLayout` only. **Commit** — `feat(app): shared-element drill-down reference transition`.

---

## Milestone E — Performance harness + Design Gallery + done

### Task E1: Baseline Profile + Compose stability
**Files:** `baselineprofile/…`, `compose_stability.conf`.

- [ ] **Step 1:** `:baselineprofile` Macrobenchmark module (`BaselineProfileGenerator` journey: cold start → land on Today → open a tab → scroll the gallery list). Wire `profileinstaller`. ([Baseline Profiles](https://developer.android.com/topic/performance/baselineprofiles/overview))
- [ ] **Step 2:** Enable **Compose strong-skipping** (compiler default on Kotlin 2.x — verify) + a `compose_stability.conf` marking our immutable token/UiState classes stable.
- [ ] **Step 3:** Generate + apply the profile; **Commit** — `perf: baseline profile + compose stability config`.

### Task E2: Jank + power verification (the god-speed + frugal gate)
**Files:** `perf/JankReporter.kt`, `baselineprofile/ScrollJankBenchmark.kt`, `StartupBenchmark.kt`, `baselineprofile/GlowPowerBenchmark.kt`.

- [ ] **Step 1:** Wire **JankStats** in debug (log janky frames). Frame-rate budgeting (Task C3 helper): request **HIGH (120Hz)** only while an *interaction* animates (odometer, drill-down, predictive back); the **ambient glow requests LOW** — verify it does **not** hold high refresh at idle.
- [ ] **Step 2 (jank gate):** `StartupBenchmark` (cold-start) + `ScrollJankBenchmark` (frame durations scrolling the glass-over-list gallery). **Gate:** **P99 < 8ms @ 120Hz**, no dropped frames in the first seconds (with the Baseline Profile). ([JankStats](https://developer.android.com/topic/performance/jankstats))
- [ ] **Step 3 (power gate):** measure with the **Macrobenchmark Power metric** (+ Perfetto power rails / `dumpsys batterystats` for spot checks — Battery Historian is deprecated) the **idle-glow-on-Today** draw and an interaction burst; record a **budget** and assert no gross regression. Sanity-check the `QualityTier` degradation actually lowers draw (power-save/thermal → Reduced/Static). ([Power Profiler](https://developer.android.com/topic/performance/power/battery-historian))
- [ ] **Step 4: Commit** — `perf: jankstats + macrobenchmark jank & power gates (P99<8ms; idle-glow budget)`.

### Task E3: Design Gallery (the P2 proof)
**Files:** `ui/gallery/DesignGalleryScreen.kt`.

- [ ] **Step 1:** One debug screen (behind Profile→Design Gallery) demonstrating **every** foundation piece, all buttery: the **glow drift** with a *fast-forward-clock slider* (scrub the whole circadian cycle to eyeball each phase's contrast); **glass over a scrolling list**; the **odometer** with +/− buttons; **staggered reveal**; the **shared-element drill-down** + predictive back; **reduce-motion** + **reduce-transparency** toggles live; a **live FPS/jank overlay** (from JankReporter). This screen is how a human confirms "iPhone-grade feel."
- [ ] **Step 2: Commit** — `feat(app): design gallery — the P2 foundation proof`.

### Task E4: Done-criteria pass + README
- [ ] **Step 1:** Run the full done-criteria (below) on the **real phone**. Update `README.md` (how to run the gallery, the benchmarks, generate the profile).
- [ ] **Step 2: Commit** — `docs(p2): README + P2 done-criteria verified`.

---

## P2 — Definition of done
- **Runs on device:** shell launches, 3 tabs switch with saved state, avatar→Profile, P1 debug ledger still reachable (Profile→Debug).
- **The signature is live:** the `AmbientGlowCanvas` glows and **drifts through the full circadian cycle** (fast-forwardable in the gallery); glass surfaces render, catch the glow, and **fall back** (reduce-transparency/API<31/battery); `DryftIcon` does the outlined→filled **fill-morph** on tab select.
- **Buttery motion:** odometer roll, posting slide+haptic, stamp, staggered reveal, and one **shared-element drill-down + predictive back** all feel iPhone-grade; springs come from `MotionScheme.expressive()` and **redirect on interruption**.
- **God-speed, verified (not claimed):** Baseline Profile applied; Compose strong-skipping on; **Macrobenchmark + JankStats show P99 < 8ms @ 120Hz** and jank-free first seconds on the test phone.
- **Frugal, verified:** ambient glow renders at a **low rate** (does not hold 120Hz at idle) and **pauses when unseen**; the **`QualityTier`** degrades glow/blur/motion under power-save / low battery / thermal pressure (unified with reduce-motion/-transparency); glass is single-pass (no stacked-blur overdraw); the **idle-glow power draw sits within budget** (Macrobenchmark power metric). Background unchanged (ADR-0009).
- **Accessible:** the contrast-invariant unit test is green (every circadian phase ≥ 4.5:1); reduce-motion → snap+haptic; reduce-transparency → opaque; static-accent option works; 48dp targets.
- **Tests:** JVM unit tests green (`CircadianAccent` + contrast, odometer digit/direction, resolver cache); benchmarks run.

## Self-review notes
- **Spec coverage:** design-spec §2 aesthetic (glow) ✓ B; §3 nav shell ✓ D; §5 glass=Haze ✓ C1; §8 tokens/type/spacing ✓ A2, iconography ✓ C4; §11 full motion+perf stack ✓ A2/C/E; §1.7 north-star (feel + 120fps) ✓ E. ADR-0007 ✓, ADR-0010 build-as-needed (nav pulled forward) ✓.
- **Deferred & flagged (build-as-needed, ADR-0010):** Rive animated icons (first animated-icon phase); real Today/Merchants/Story content (P3/P4/P5); Navigation deep-links from widgets (P7). The scaffolds + nav graph exist now so those phases just fill them.
- **Open spikes (official-docs-first at execution):** material3 `MotionScheme.expressive()` min version; Compose adaptive-refresh / `preferredFrameRate` min version (≈1.9); Haze current API names; `FontVariation` FILL/weight axis rendering on target devices (fallback: cross-fade two glyphs); best reduce-motion signal on Android; `getThermalHeadroom()` support + forecast window on the test device (fallback: battery-level + power-save only for `QualityTier`); Macrobenchmark power-metric availability on the test phone.
- **Ponytail ceilings noted in code:** sRGB accent lerp (→ OKLab if muddy); in-memory (not disk) icon cache (→ disk if cold-start icons lag); one shared-element reference (screens add their own).
