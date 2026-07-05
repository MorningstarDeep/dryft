# DRYFT — Design Spec
### Version 0.1 (in progress) · June 29, 2026

Companion to `product-spec.md` (the product/logic single-source). This is the **design single-source** — visual direction, IA, design system, screens. Every subjective design choice here is made research-first (see the rule in project memory).

---

## 1. Design principles (research-backed)

1. **Trust via clarity.** Numbers instantly legible; hierarchy earned by importance; every pixel accountable. *(Fintech UX 2026 — trust is the product.)*
2. **Dual register.** A **calm base** to live in (Wallet, transactions, merchant pages) + a **story register** to share (reveal, wraps, cards). Same app, two voices.
3. **Color as signal, not decoration.** Neutral foundation + one Rift accent; reserve meaning-colors (up/down) for where meaning matters.
4. **Minimalism is functional.** Daily screens reduce cognitive load; no chart-clutter on the home screen.
5. **Data as identity.** Reveals/wraps frame stats as "who you are," story-format, few highlights, built for screenshots. *(Spotify Wrapped.)*
6. **Progressive disclosure.** One choice at a time; drill down on demand. *(Robinhood/Groww.)*
7. **North star — installed for the feel, and it never drops a frame.** Dryft aims for a pinnacle where people would keep the app for its *aesthetic, motion, and philosophy* even apart from tracking — **and** god-speed: heavy beauty that holds **120fps / P99 < 8ms**. The bar: **make an Android phone feel like the latest iPhone** — instant, zero-lag, buttery. Design quality and performance are **co-equal, non-negotiable** (see §11). "Fast and best," never one at the other's expense.
8. **Frugal by default — beauty that respects the battery.** A continuously-glowing app must be a *good battery citizen* or it defeats itself. The 120fps is spent **only on brief interactions**; the ambient layer is deliberately **low-rate** and **pauses when unseen**; power-save / low battery degrades gracefully to static + opaque. Frugality is a **locked constraint**, not an afterthought (see §11). *(Background tracking is already battery-light — ADR-0009: no persistent service.)*

---

## 2. Aesthetic direction — LOCKED

**"Dark-first, time-reactive money terminal."**

- **Calm base:** near-black premium surface, ONE vivid Rift accent, high-contrast numerals, generous negative space; color only as signal.
- **Signature — the ambient "value-glow" canvas:** instead of any object/timer metaphor, the background is a soft ambient glow (à la YouTube Ambient Mode) driven by two things: **time of day** (warmer/brighter by day, softening to deep dark at night — a "companion" feel, per adaptive-theming research) and **remaining balance** (fuller/warmer when the day's Rifts are high; receding and cooling as you spend down). The day's passage and your spending are *felt* as atmosphere — money-framed (your value glowing/dimming), never a clock. Ambient layer only; data layer stays high-contrast (WCAG ≥4.5:1); a manual theme toggle is always available. **(Revised 2026-07-02: the glow *renders* only on the Today hero card, not as a full-screen background — see §4 revision + ADR-0007 amendment. The circadian accent still tints chrome app-wide.)** *(An hourglass / sand metaphor was considered and **rejected** — it reads as a timer, not a bank. Do not revisit.)*
- **Story register:** full-bleed bold typography + gradients, Wrapped-style, for the nightly reveal, wraps, and shareable cards.

Rationale: combines fintech clarity (dark + one accent + numbers-first), Wrapped's data-as-identity story mode, and a unique time-expressing signature that no competitor uses — fitting a *time* app wearing a money metaphor.

---

## 3. Navigation & home philosophy — LOCKED

**Home philosophy — "a day that closes."** The home is **Today**: one living object at two phases. By day it is a live draining ledger (balance counting down, transactions accreting, the canvas deepening toward midnight). At a set time / midnight it **seals in place** into the dry-wit daily statement — the nightly reveal IS the home transforming, not a separate destination. Wallet and the daily statement are the **same surface**, not two screens.

Rationale: research shows the dashboard is the part users ignore, and the audience's real need is the *felt cost* + a retrospective moment (per last30days: people want the feeling and the alternative, not a metric board). The in-place "seal" delivers both and is unique to the category. "Today" pattern itself is validated (MyFitnessPal/Welltory/Hermes); the sealing transition is the improvisation.

**Navigation — 3 tabs + avatar** (bottom bar, thumb-zone, persistent; research sweet spot is 3–5, kept deliberately lean):
- **Today** — live ledger → sealed daily statement. Default landing / hero.
- **Merchants** — where it goes; per-app holdings & trends (the "portfolio" deep-dive).
- **Story** — everything retrospective & shareable: past statements, weekly/monthly/yearly wraps, insights, opt-in community.
- **Profile / settings** — behind a header avatar (low-frequency; not a tab).

*(Revised 2026-07-02: the bottom nav is a **floating glass pill** (wrap-width, centered, hovering over content) rather than a full-width slab — the selected tab expands to an accent chip with its label; unselected tabs are icon-only. Same 3 tabs + avatar.)*

## 4. Today screen (hero) — LOCKED

Calm/dark register on the time-reactive canvas. Default landing.

- **Header:** date · daily Day-Type chip (once detected) · profile avatar (right, opens Profile/settings).
- **Hero:** **Remaining Rifts** (large) + "Xh Ym left today"; a smaller secondary line "spent today: Xh Ym". A thin, calm, **monotonic** drain bar — never bounces up; resets only at midnight. Accent stays calm — **never alarm-red** (no-shame rule).
- **Ambient (anti-anxiety):** the value-glow canvas (time-of-day + remaining-balance reactive) is the balancing element that keeps the bare countdown from feeling anxious — don't let the raw bar dominate; pair it with ambient context.
- **Satisfying motion (money-native):** the balance ticks down as a smooth **odometer**; each new transaction **posts** into the ledger (slide/fade + soft haptic, like a bank notification landing); the seal **stamps** the statement shut; Story holds a **heatmap** of days by spend. All ≤500ms, GPU-cheap (opacity/transform), 30fps ambient, with a **reduce-motion** fallback (static + haptic) and back-off on low battery.
- **Living ledger:** today's transactions accreting (merchant · Rifts · time bracket), with **Sleep and Offline as the biggest holdings**. No charts on home.
- **At-a-glance footer:** biggest purchase · pickups · quick-checks (reflexes) · longest session.
- **The seal (day→night):** at reveal time the surface **rules off** — a line draws across, the day "stamps shut," and the dry-wit daily statement crossfades in **in place** (Material/View-Transitions motion: slow the change, draw the eye). The nightly reveal is the home transforming, not a separate screen.

> **Revised 2026-07-02 (founder direction, after P3 on device — supersedes the layout above where they differ):** Today, top→bottom, is now:
> 1. **Rotating dry-wit greeting** (Claude-style, time-of-day + light spend context; a fresh line each open; product-spec §10 voice).
> 2. **Hero card** — the **only** place the circadian glow renders now (scoped, not an app-wide wash — see ADR-0007 amendment + §2): date · remaining-Rifts odometer · "Xh Ym left" · drain bar · spent · a small pickups/quick-checks line.
> 3. **Four day cards** — **Top app · Sleep · Offline · Least-used app** (this is the at-a-glance layer now; biggest-purchase/longest-session fold in later or into Merchants).
> 4. **Ledger** — every **on-screen transaction** sorted, **Sleep & Offline excluded** (they're the cards above); pure phone foreground time. New transactions still *post* in.
> Rationale: the app-wide glow + rounded-card grid read as generic AI design; scoping the glow and giving Today a real *statement* structure (greeting → hero → cards → ruled ledger) makes it distinctive. Launcher/System UI are relabeled ("Home screen"/"System"), not shown by raw package label (product-spec §3).
>
> **Revised 2026-07-04 — the seal is BUILT (ADR-0013; detail in `docs/design-direction-2026-07-today-story.md` + `docs/design-direction-2026-07-seal.md`):** Today now has **two registers**: a lean **day mode** (hero, top cards, transactions, and a gold "TONIGHT AT 11" teaser) and, after the **23:00 seal ritual** (rule-off → hero drains → gold stamp + haptic), the **night statement** — the full narrated day-story (acts, chapters in their own hour's colours, full-bleed circadian act plates with ghost-numeral parallax, the most-used "headliner" held for Act IV, self-aware closer). Statement lifecycle: late entries post until midnight; after 00:00 it becomes yesterday's statement (available ~24h) and the teaser returns. Weekly/monthly wraps (P6) = Story tab, **Spotify-style full-screen card-by-card pager** + a home entry point; the nightly statement itself stays a scroll.
>
> **Revised again 2026-07-02 (founder direction):** the **hero card is a solid, richly colored surface** — a deep tone of the live circadian accent (deepened for lighter hues so off-white ink holds ≥4.5:1 across the cycle) — **no glow on it**; it simply **shifts hue slowly** as the accent drifts through the day. (A drifting in-card glow was tried and removed at the founder's request: solid reads richer/cleaner.) Top bar = a subtle **"Dryft" wordmark** (left) + avatar (right). The greeting is **personalized** with a local, user-set name (Profile → "Your name"; empty ⇒ witty no-name). Four day cards carry a matching subtle accent glow. **Flash fix:** the per-second countdown is a **separate stream** so only the odometer recomposes (state-hoisting), and **`preferredFrameRate` was removed** (see §11 note).

## 5. Material — targeted glassmorphism — LOCKED

Adopt frosted glass as a **hybrid accent** (the dominant 2026 pattern: flat-dark base, glass on selected high-impact surfaces). It pairs natively with the value-glow canvas — frosted surfaces **catch the ambient glow** (like a player tinting to album art), so glass subtly recolors as balance/time shift. Dark glassmorphism is specifically endorsed for fintech dashboards.

**Use glass on (chrome + floating surfaces):**
- Bottom nav bar
- Merchant cards & detail sheets (Merchants page)
- Widgets (translucent/tinted; note: Android widgets can't truly backdrop-blur the wallpaper — faux-glass)
- Modals, overlays, and the nightly-reveal / seal statement card

**Do NOT glass:** dense ledger rows and the critical hero numbers — those sit on a **barrier layer** (solid low-opacity fill) or solid surface so text stays crisp.

**Guardrails (research-locked):**
- Contrast: tint/barrier layer (10–30% opacity) so text ≥ WCAG 4.5:1; never thin glass under critical numbers.
- Blur 15–40px; don't stack many blurred layers (overdraw/jank); opaque fallback below Android 12 (RenderEffect is API 31+); iOS uses native `.thinMaterial` / `.ultraThinMaterial`.
- Honor OS **Reduce Transparency** → solidify to opaque; ship an in-app **transparency/intensity control** (the concession Apple made after the Liquid-Glass backlash).
- Dark theme makes it pop and saves battery.

**Implementation — LOCKED:** the [**Haze**](https://chrisbanes.me/posts/haze-1.0/) library (chrisbanes/haze). It wraps native `RenderEffect` on API 31+ (same hardware path, no perf penalty), **auto-falls back to a translucent scrim** below 31 / under reduce-transparency / low battery — covering our fallbacks for free — and correctly blurs the *backdrop over scrolling content* (nav bar over the ledger; cards/sheets over content), the case hand-rolled `RenderEffect` handles poorly. Chosen over rolling our own backdrop capture (research-decided). One well-maintained dependency; the reusable `GlassSurface` in `core:designsystem` is built on it.

## 6. Merchants screen ("your holdings") — LOCKED

The analytical "where it goes" surface. Glass cards over the value-glow.

- **Header:** title · period selector (Today / Week / Month) · sort & filter · avatar.
- **Summary card (glass) — the "portfolio value":** total Rifts spent this period across all holdings + time bracket, a **neutral** "vs your average" reading, and the **allocation bar** beneath — a single horizontal stacked bar of the period's split across Sleep / Social / Entertainment / Work / Offline … ("your allocation"). Calm, portfolio-native, no clinical line chart. (Groww's Holdings summary card, as time.)
- **Primarily structured & vertical (the Groww layout — effortless to read), with sparse horizontal scroll.** Summary card fixed on top; sections below are vertical / 2-col grids by default so data takes no effort to scan. Horizontal scroll is used **only** in 1–2 places that earn it — not everything scrolls (all-horizontal works against the design).
  - **"This week" highlights strip** — the **one** deliberate swipeable carousel of witty stat cards (*Biggest purchase · Instagram*, *Most expensive day · Sunday*, *147 reflex checks*, *Sleep — your best holding*). Best card first; peek next; dots; **manual swipe, no auto-advance** (auto-rotating slideshows are a UX anti-pattern). Doubles as shareable-card previews.
  - **Most time spent** — top 4 holdings as a **2-col grid** (vertical, all visible at once).
  - **Witty category sections** — each: dry-wit headline + real category subtitle (*The Feed · Social*, *The Lounge · Entertainment*, *The Group Chat · Communication*, *The Grind · Productivity*, *The Library · Learning*, *The Arcade · Gaming*, *The Headlines · News*) with its top apps as cards in a **2-col grid**; **horizontal-scroll only when a category overflows** with many apps, else a "see all ›". Tap → all apps in that category. Names tunable; categories user-editable.
  - **All apps** — full **vertical** sortable list (A–Z / by spend); it's for comparison, which carousels hurt.
- **App card style — glass + brand hue:** each app card is frosted glass **plus a subtle color hue/shade derived from the app's brand/icon color** (Instagram pink, YouTube red, WhatsApp green…), tinting the frosted surface so cards are instantly recognizable and the screen feels alive (reads as the glass "catching" each app's color). **Guardrail:** the hue is **identity/decoration only — never a performance signal** (kept fully distinct from the neutral trend, so green=good never sneaks back), and stays subtle enough to hold text contrast ≥ 4.5:1.
- **Card content:** app icon · name · Rifts + bracket · neutral mini-sparkline · neutral trend.
- **Trend — solves the green=good trap:** a **single neutral accent + arrow (↑/↓/→) + "% vs your average"** — direction only, never green-up/red-down. The user assigns good/bad. Colorblind-safe and always paired with arrow + label (per data-viz research: "up isn't always good"; avoid red/green; diverge around the user's own baseline in non-red/green hues).
- **Sleep / Offline appear as holdings too** (often the biggest) — flagged e.g. "★ biggest holding".
- **Tap → glass detail sheet (Groww-style IA, neutral palette):**
  - **Period selector:** Today · Week · Month · … (capped to data available).
  - **Today → a big number** (Rifts spent today + bracket); no chart (a one-point graph is meaningless).
  - **Week (default) → a neutral line graph** of daily Rifts; **toggle to day-wise bars**. Longer periods → line.
  - **Single neutral accent, no red/green** — a time-series of *your own* usage has no inherent good/bad, so the graph carries the meaning and the color trap disappears entirely (the cleanest solution to green=good).
  - Below the chart (the "Performance/Fundamentals" equivalent): daily average · longest session · sessions · quick-checks · first/last open · background "Listening" · **Recurring** flag · category (editable).
- **No "Overvalued" badge in v1** — it's a judgment; parked as a v2/opt-in idea.

## 7. Story screen ("your time, over time") — LOCKED (direction)

The retrospective + shareable + identity tab. The **hub landing is calm/structured (cards)**; opening any wrap or statement enters the **bold story register** (full-bleed, gradient, big type, swipeable — the Wrapped experience). Reserve the loud register for the moments, not the whole tab.

- **Featured wrap (hero):** a bold full-bleed entry to the latest emotional moment ("Your week is ready"). Tap → the swipeable wrap. The tab's hook.
- **Wraps shelf:** entry cards — Weekly · Monthly · Yearly · **Financial Obituary**. Monthly / Yearly / Obituary are **locked-until-available with a teaser/countdown** (builds anticipation). A wrap is ~6–10 swipeable highlight cards (few, not many), data-as-identity, screenshot-built (all FREE, watermarked).
- **Insights:** small calm-register discovery cards ("Instagram doubles after 10 PM") in a short feed/grid.
- **Your days — heatmap calendar:** the archive browser. A neutral calendar heatmap (cell intensity = that day's spend) — "your year at a glance"; tap a cell → that day's sealed statement. (Heatmaps tested as a beloved retrospective.)
- **Community (opt-in):** anonymous benchmarking ("less than 73% of users on Social") + the **Black Market** weekly confessional. Gated behind the onboarding opt-in; hidden if off.

Direction set; details (exact wrap card sequence, heatmap metric/coloring, community layout) to be refined in build.

## 8. Design system — LOCKED

### Color — dark, layered, one *living* accent
- **Surface ramp (not pure black; elevation = lighter, not shadow):** Base `#0D0E12` → Card `#16181F` → Elevated `#1E212B` → Overlay `#262A36`. (Hexes are starting points, tuned in build.)
- **Glass:** translucent tint of the ramp + blur, with a barrier layer under text.
- **Text:** high `#ECECF1` · medium `#A6A8B3` · low `#6E707C` (comfort-based contrast; never pure white).
- **The Rift accent — a circadian, sun-following cycle (the signature):** the accent and the value-glow are ONE engine that drifts through rich colors across the day, looping: **dawn blue → morning yellow → midday → afternoon orange → golden / sky-blue → evening teal → dusk twilight → night indigo → repeat**. **Indigo/twilight is the brand anchor** (logo, static/marketing, default); the in-app *live* accent breathes through the cycle. Drives the live-balance glow, the value-glow canvas, and highlights. Tied to local clock (optionally real sunrise/sunset).
  - **Guardrails:** transitions slow + seamless (shifts over hours, no jarring jumps); curated palette stays "Dryft" at every phase; every phase holds text/UI contrast ≥ 4.5:1 on the dark base (lighter hues like yellow need care — validate at build); GPU-cheap, infrequent updates; offer a **static-accent option** (reduce-motion/preference).
- **Neutral trend:** a single slate/gray for ↑/↓ — never green/red.
- **Brand-hue tokens:** per-app shade from the app's icon color, desaturated + low-opacity over the glass card. Identity only, never a signal.
- **No alarm red;** warnings use amber, sparingly.

### Type — numbers-first
- **Primary:** Inter (or IBM Plex Sans), variable, **tabular lining figures**, clear zero. Data + calm register; essential for the odometer so digits don't jitter.
- **Scale (mobile base 16):** Display (hero balance ~48–64) · Title · Headline · Body 16/14 · Caption (metadata). No thin weights under ~13px.
- **Story register:** heavy/expressive weights of the same family for the bold Wrapped moments; a distinct display face is an optional later flourish.

> **Revised 2026-07-02 (typography research + founder "typography matters"):** adopted a **two-family split** — **Inter** (variable, tabular `tnum`) for all **data/numbers/body/labels** (the odometer needs tabular so digits don't jitter), and **Space Grotesk** (variable, OFL, bundled) as the **voice/display face** for the greeting, headlines, and the wordmark — a grotesk with terminal/fintech character that breaks Inter's monotony (Inter-everywhere is itself an "AI-generic" tell). Craft details applied: negative tracking on large display, positive tracking on small-caps labels, tightened line-height/leading-trim, 13sp label floor held.

### Spacing
- **8pt grid** (values multiples of 4/8); 16px screen margins; 16px card gutters (24px when cards are info-dense).

### Iconography — LOCKED
- **Base set: Material Symbols Rounded, variable.** Native, comprehensive, and its **FILL / weight / grade / optical-size axes are animatable** — a tab select is an outlined→filled **spring morph**, and icons tint with the live circadian accent. Distinctive (Expressive micro-interaction you can't get from a static SVG set) without hand-drawing an icon set. (Phosphor / Hugeicons were the fintech-favored alternatives; Material Symbols wins here for the animatable axes + native fit.)
- **The Rift glyph** stays a **custom vector** (the identity pass, §13).
- **Rive** (not Lottie) is the pipeline for later **signature animated icons** — its interactive **state machines** (idle / press / success) and gesture-scrub beat Lottie for UI micro-interactions. Introduced when the first animated icon lands (a screen phase), not in the foundation.
- **Guardrail:** the circadian tint on icons is identity/atmosphere, **never a performance signal** (same rule as brand-hue cards).

## 9. Widgets — LOCKED

Glanceable — each answers ONE question without opening the app (Apple's principle: "what changed / what's left / what to remember"). Utility over decoration. Dark, tabular figures, **accent = the live circadian color** (so the home/lock screen subtly shifts with the day), monotonic drain, tap → Today. Faux-glass/translucent (widgets can't truly backdrop-blur; iOS uses system materials).

**Lead with time SPENT and WHERE — not time left.** The clock already shows time remaining, so a countdown doesn't earn a widget slot; the differentiated, useful glance is where your Rifts went.

**Home:**
- **Today's spend (2×2, default)** — *"Where's today going?"* Total spent + top 2 merchants (icon · bracket), circadian glow.
- **Top transactions (4×2)** — *"Where exactly?"* Spent total + top 3–4 transactions (merchant · Rifts · bracket).
- **Allocation (2×2)** — *"How's my day split?"* A small donut/bar of today's category split (Sleep · Social · Ent · Offline).
- **Merchant pin (2×2)** — pin one app: today vs your average (for active reduction).
- **Day Type (2×2)** — *"What kind of day?"* Day Type + one headline stat.
- **Balance / time-left (2×2)** — *optional, secondary* (acknowledged as clock-like; no longer the default).

**Lock screen (~0.3s of awareness every unlock — still spent + where, not just left):**
- **Inline** (above clock) — `Spent 6h 12m · Instagram 2h` (spent + top merchant).
- **Circular gauge** — a ring that **fills as you spend** (% of day spent), circadian-colored.
- **Rectangular** — spent today + top app + a thin allocation bar.

Tiering: Free = Today's spend + Lock-screen; Pro = all.

## 10. Onboarding — LOCKED

~5 fast screens (~60s) + the Usage-Access hand-off, with a progress indicator. Value-first, no account, anticipation-driven, **no surprise paywall** (a hidden step breaks the mental loop; conversion comes later, after 2 weekly wraps). Bold story register for the emotional screens; calm register for the permission screen (trust = clarity).

1. **Hook** — "Every day you receive 86,400 Rifts. You've never counted them. Until now." (bold, no logo).
2. **The reframe** — "You track every rupee you spend. Never your time. Every second's a transaction, every app a merchant, every night a statement — a bank, for your life."
3. **Permission priming → guided hand-off** — explain WHY + privacy before the system flow ("To show where your time goes, Dryft needs Usage Access. Local-first by default — no account, nothing sold"), then a **guided hand-off** to Settings ▸ Usage access with a **visual of the exact toggle** (it's a clunky multi-step special-access screen, not a runtime prompt) and **return-detection** to continue once granted. Activation make-or-break.
4. **Community opt-in** — a light, skippable toggle ("Compare anonymously to other users? Only anonymized aggregates ever leave your phone").
5. **The wait (instant payoff + anticipation)** — the live wallet **already counting down**: "Tracking started. Your first statement arrives tonight at 11 PM." The draining balance is time-to-first-value (<60s); the statement tonight is the open loop that brings them back.

Research-applied: time-to-first-value is THE metric; ≤~5 screens; never spring a hidden step; no forced signup.

## 11. Motion — LOCKED

Purposeful, calm, performant. Micro-interactions ≤500ms; ambient effects 30fps; GPU-cheap (animate opacity/transform, never layout); honor **prefers-reduced-motion** (→ instant state + haptic); back off on low battery.

- **Circadian value-glow:** shifts over *hours*, seamlessly — never a visible jump.
- **The day→night seal:** the live ledger "rules off," the day stamps shut, the statement crossfades in place (clip/crossfade — slow the change, draw the eye).
- **Odometer balance:** smooth digit roll on the tabular balance.
- **Transaction posting:** each new transaction slides/fades into the ledger + a soft haptic.
- **Cards & carousels:** tap → scale/transition to detail; carousels are **manual swipe only** (no auto-advance), peek the next.
- **Stamps:** Day-Type / statement stamp-in is a satisfying moment.

### Motion & performance engineering — LOCKED (v1 build)
The stack that delivers "buttery, flawless, installed-for-the-feel" **and** god-speed (§1 north star). Foundation laid in P2 (UI Foundation), applied by every screen phase.

- **Spring foundation: Material 3 Expressive `MotionScheme`** (`MotionScheme.expressive()` in `DryftTheme`). All motion pulls spring tokens from it → physical, consistent, and **interruptible/retargetable** (tap mid-animation and it redirects, never restarts). This is what feels *alive* vs *timed*.
- **Cross-screen: `SharedTransitionLayout` + Navigation-Compose + predictive back.** One shared-transition scope wraps the shell; `sharedElement`/`sharedBounds` morph drill-downs (merchant→sheet, Today→seal, Story card→wrap) with no cut; predictive-back is gesture-scrubbed (default on Android 15+). Navigation-Compose is pulled forward to P2 (was P7) because these need the NavHost path — build-as-needed (ADR-0010).
- **Choreography principles** (from award/motion-reel work — Awwwards/Framer/Godly/Mobbin — + the classic 12 animation principles), baked into reusable primitives: **staggered entrances**, **spring overshoot + settle** (follow-through), **secondary action** (glow pulses when a transaction posts), **shared-element continuity**, **gesture-scrubbed** motion (predictive back / the seal), subtle **depth/parallax** (glass catching the glow), **haptic-synced** key moments, **number/text reveals** (odometer).
- **120fps rule (the discipline that keeps beauty cheap):** animate via `graphicsLayer` (alpha/scale/translate) and read animated state in the **draw phase** (`drawBehind`/`drawWithCache`) — never trigger recomposition/layout in an animation loop; no allocation in the loop. Request 120Hz via the Compose 1.9 adaptive-refresh modifier on animating composables.
- **God-speed craft (verified, not hoped):** ship a **Baseline Profile** (20–40% faster cold start, lowest-risk win); enable **Compose strong-skipping** + a stability config; measure with **Macrobenchmark + JankStats** — target **P99 frame < 8ms @ 120Hz**, jank-free the critical first seconds. Performance is a **done-criterion**, not a nicety.
- **Fallbacks:** system "remove animations" (or low battery) → springs collapse to `snap()` + haptic; static-accent option for the circadian cycle; Haze → scrim (§5).
- **Inspiration board** (browse / the motion "reels"): [Awwwards Motion](https://www.awwwards.com/websites/motion/) · [Framer Motion](https://www.awwwards.com/websites/framer-motion/) · [GSAP](https://www.awwwards.com/websites/gsap/) · [Godly](https://godly.website/) · [Mobbin Finance](https://mobbin.com/explore/mobile/app-categories/finance) · [Mobbin Awards](https://mobbin.com/awards) · [Muzli Motion](https://muz.li/inspiration/motion-design/) · [Motion Design Awards](https://www.motiondesignawards.com/). Mine for *principles*, translate to GPU-cheap Compose — never copy web-only tricks.

### Battery & adaptive quality — LOCKED (§1.8 "frugal by default")
A continuously-glowing, glass, 120Hz-capable app must be *frugal* or it frustrates users. Strategy, research-decided (official-docs-first):

- **Frame-rate budgeting (biggest render lever).** Request **HIGH (120Hz)** only for *brief interactions* (odometer roll, drill-downs, predictive back); the **ambient glow runs LOW** — it drifts over *hours*, so it renders at a low rate, never 120Hz. Use Android 15+ **Adaptive Refresh Rate** + the `preferredFrameRate()`/frame-rate-category modifier (default low, boost on demand → up to ~40% display power saved passively). ([ARR](https://developer.android.com/develop/ui/views/animations/adaptive-refresh-rate))
  > **Revised 2026-07-02:** `preferredFrameRate` is **removed for now** — on the test device it caused a **periodic screen flicker/flash** when animating content shared the surface (adaptive-refresh switching). Steady refresh beats the micro-optimized rate; revisit ARR later with per-device validation. Frugality now leans on: glow **paused under reduce-motion / off-screen**, single-pass draw, and the `QualityTier` ladder (unchanged).
- **Pause when unseen.** All ambient/looping animation is **lifecycle-aware** — stops on screen-off, app-backgrounded, or composable off-screen. Never animate what can't be seen.
- **Targeted blur / low overdraw.** Transparency + `RenderEffect` blur = alpha-blending + offscreen rasterization = real GPU/battery cost. Keep glass to the **locked surfaces only** (§5), never stack blurred layers, verify with the GPU-overdraw tool; drop blur first under pressure. True-dark OLED base + off-white text already saves panel power.
- **Adaptive quality ladder (the signature strategy — ADPF thinking for a consumer app).** One **`QualityTier`** — **Full → Reduced → Static** — driven by **battery level**, **`PowerManager.isPowerSaveMode()`** (+ `ACTION_POWER_SAVE_MODE_CHANGED`), and **`PowerManager.getThermalHeadroom()`** (proactively degrade *before* the OS throttles — API 30+, forecast on API 36). Full = glow + blur + springs; Reduced = lower glow-fps + thinner/less blur; Static = no ambient animation, opaque scrim, snap motion. **Unifies** with reduce-motion / reduce-transparency (§12) — one switch degrades everything gracefully. ([Thermal API](https://developer.android.com/games/optimize/adpf/thermal))
- **Background is already frugal (ADR-0009):** WorkManager 15-min best-effort + foreground-only live loop, **no persistent service**, no wakelocks → Doze / App-Standby-friendly. Behave well in *any* App-Standby bucket; don't fight bucketing.
- **Verified, not hoped:** measure with the **Macrobenchmark Power metric / Power Profiler** + **Perfetto power rails (ODPM)** (Battery Historian is deprecated) — budget the idle-glow-on-Today draw and interaction draw; regressions fail the gate. Same "prove it" ethos as the 120fps gate.

## 12. Accessibility — LOCKED

- **Contrast:** body/essential text ≥ WCAG 4.5:1 (large ≥3:1); comfort-based (off-white, not pure white). **Validate across every phase of the circadian accent** (lighter hues like yellow are the risk).
- **Glass:** honor OS **Reduce Transparency** → solidify to opaque; barrier layers under text; in-app transparency control.
- **Motion:** honor **Reduce Motion** → static states + haptic; **static-accent option** for the circadian cycle.
- **Color-blind safe:** never rely on color alone — the neutral trend is always paired with an **arrow + label**; no red/green signals anywhere.
- **Dynamic Type / font scaling** supported; min touch targets 48dp; haptics as non-visual feedback for key moments.

## 13. Currency symbol & visual identity — DIRECTION (final mark = focused identity exercise)

Principles (research): **simple + scalable** — must read at ~12px inline (in "5,420 ⟁") and as an app icon; design the glyph to **match the numerals'** weight/width/height so it sits harmoniously beside digits; avoid generic coin/$/arrow clichés — a distinctive **geometric mark**; ship a **responsive system** (wordmark → monogram → glyph/app-icon).

- **The Rift glyph (direction):** a clean geometric mark evoking *drift / a rift in the day / a unit of time* — e.g. a horizon line with a rift, or a delta (Δ = change), tuned to pair with the Inter tabular figures. (The provisional ⟁ from the vision doc is a placeholder.)
- **Wordmark:** "DRYFT" in the primary type, heavy weight; the glyph as the icon.
- **Color:** dark base + the **indigo/twilight anchor** (the static brand color); the app icon may subtly carry the circadian idea.
- **Deliverable:** the literal vector mark + icon set is a dedicated identity pass (using the design galleries + tooling), not a markdown artifact.

---

## Design pass — COMPLETE

§1–13 cover the full v1 design: principles · aesthetic (dark money-terminal + circadian value-glow + targeted glass) · navigation (Today · Merchants · Story) · all three screens · design system (color/type/spacing) · widgets · onboarding · motion · accessibility · identity direction. Next domain: **build-setup research** (project structure + persistent cross-session memory architecture) before any code.
