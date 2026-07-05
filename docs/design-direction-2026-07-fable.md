# DRYFT — Design Direction: "The Living Statement"
### 2026-07-02 · whole-app visual direction pass (Fable)

A direction document, not a spec change. It builds on the locked decisions (design-spec §2–§12, ADR-0007 + amendment) and the founder's three asks this pass: a real color system with roles and restraint, a distinctive non-generic look, and one cohesive language across Today / Merchants / Story. Where it proposes amending a previously locked detail, that is **explicitly flagged** — nothing here silently contradicts the specs.

Research base: fintech color-system practice (one neutral system + one action color + tight semantic set; accent reserved for affordances), the documented "generic AI design" fingerprint (Inter-everywhere, lavender accent, glass-as-default, gradient washes, identical rounded-card grids, hero-metric template), the receipt/ledger editorial trend (financial-document styling: ruled lines, tabular numerals, statement typography — "a well-designed tax report, not a pitch deck"), and Wrapped's data-storytelling principles (few highlights, card-by-card pacing, screenshot-first, gigantic type). Sources at the end. Every contrast ratio quoted below was **computed** (WCAG 2.1 relative luminance), not estimated.

---

## 0. The point of view (read this first — everything derives from it)

**Dryft is not a dashboard. It is a document.**

Every screen-time app renders the same dashboard: a big metric, a donut, a grid of rounded cards. Dryft's metaphor — a bank for your seconds — hands us a completely different visual ancestor: **the printed financial document.** Bank statements. Passbooks. Receipts. The terminal printout. Documents built from *ruled lines, tabular columns, ink tiers, and one stamp* — where hierarchy comes from typography and ruling, not from boxes and color.

The through-line, in one sentence:

> **Ink first, light second.** Structure and hierarchy are carried by neutrals, type, and ruled lines — like ink on dark paper. Color is light, and light is *spent* like Rifts are: deliberately, scarcely, and in exactly one big place per screen.

Three consequences that drive every decision below:

1. **Rules, not boxes.** Data lives in ruled, tabular, full-bleed lists (the ledger pattern already on Today) — hairlines and columns, not card grids. Cards exist, but only for *objects* (the hero, a wrap, a merchant tile), never as a default container for information.
2. **The accent is a stamp, not a wash.** The circadian accent — the signature — appears the way a foil stamp appears on a premium document: one large sanctioned surface per screen at most, plus a tiny fixed budget of markers. Everything else is neutral.
3. **Affordances don't drift; atmosphere does.** The circadian hue tells the *time*; it must never be the thing that tells you *what's tappable*. Interactive color is static (the indigo anchor), identical at 9 AM and 9 PM. This one split is what lets the accent stay magical without being everywhere.

The motion vocabulary follows the same ancestor: things **post**, **print**, **rule off**, and **stamp** — the app behaves like a beautiful machine that keeps books, not like floating jelly.

---

## 1. Color system

### 1.1 Philosophy & hierarchy

Four layers, strictly ordered. Lower layers do the work; higher layers are rationed.

| Layer | What it is | Share of any screen |
|---|---|---|
| **1 · Paper** (surface ramp) | The dark slate neutrals everything sits on | ~70–80% |
| **2 · Ink** (text tiers + hairlines) | All reading, all structure | ~15–25% |
| **3 · Signal** (static roles: Primary-indigo, Seal-gold, Amber, Neutral-trend, category + brand hues) | Meaning: actions, seals, warnings, identity | ≤ 5% |
| **4 · The Stamp** (live circadian accent) | Time made visible — the signature | one vivid surface max + ≤ 5 small markers |

The test for any new use of color: *"is this ink, signal, or stamp?"* If it's decoration, it's none of them — delete it.

### 1.2 The palette (all values verified on the dark base)

**Paper — the surface ramp** (elevation = lighter surface, never shadow; locked §8, extended):

| Token | Hex | Use |
|---|---|---|
| `Well` | `#0A0B0E` | *New.* Recessed zones: behind the heatmap, statement "paper" backdrops, chart plots — the one step *below* Base |
| `Base` | `#0D0E12` | App background (locked) |
| `Card` | `#16181F` | Panels, tiles (locked) |
| `Elevated` | `#1E212B` | Raised panels, segmented controls (locked) |
| `Overlay` | `#262A36` | Sheets, modals (locked) |
| `Hairline` | `#232733` | *New token.* All rules/dividers at 1dp (today improvised as `Elevated`-ish; give it a name) |
| `HairlineStrong` | `#2E3342` | Section rules, table header rules |

**Ink — text tiers** (comfort off-white, never pure white; locked, with one fix):

| Token | Hex | Contrast (Base / Card / Elevated) | Use |
|---|---|---|---|
| `TextHigh` | `#ECECF1` | 16.4 / 15.1 / 13.6 | Numbers, names, primary reading |
| `TextMedium` | `#A6A8B3` | 8.2 / 7.5 / 6.8 | Secondary lines, brackets, subtitles |
| `TextFaint` | `#868A98` | 5.6 / 5.2 / 4.7 | *New.* Labels, section headers, metadata — the **4.5:1 floor tier** |
| `TextDisabled` | `#6E707C` | 3.9 / 3.6 / 3.3 | Disabled + placeholder **only** (WCAG-exempt inactive states) |
| `TextGhost` | `#3A3D49` | ~1.8 | **Decorative only** — the oversized ghost numerals (§3.5); never carries information |
| `Ink` | `#0C0D12` | ≥ 7.1 on every circadian phase | Dark ink on vivid accent surfaces (hero card) |

> ⚠ **Audit finding (fix during implementation):** current `TextLow #6E707C` is used for *informational* small labels (day-card labels, "TRANSACTIONS") but only reaches **3.6–3.9:1** — below the locked 4.5:1. Rule going forward: any text that carries information uses `TextFaint #868A98` or better; `#6E707C` is demoted to disabled/placeholder. (On `Overlay` sheets, labels step up to `TextMedium` — `TextFaint` is 4.2 there.)

**Signal — the static roles:**

| Token | Hex | Contrast on Base | Role |
|---|---|---|---|
| `Primary` (indigo anchor) | `#9A9AF2` | 7.6 (ink-on-fill: 7.7) | **All interaction:** buttons, text links, toggles, focus, selected filters, editable affordances. Static — never drifts |
| `SealGold` | `#C9A96A` | 8.6 | *New — the second brand color.* **Sealed / archival / record** moments only: the nightly seal stamp, Day-Type stamp, "★ biggest holding", personal records, locked-wrap "SEALS TONIGHT", Pro marks. The wax seal on the document |
| `Amber` | `#E0A83A` | 9.0 | Warnings only (permission lost, data gap), sparingly (locked). Distinct role from SealGold: Amber interrupts, Gold rewards |
| `NeutralTrend` | `#8A8D9A` | 5.8 | ↑/↓/→ + "% vs your average", always with arrow + label (locked) |
| Brand hues | runtime | n/a | Merchant identity tint: icon-derived hue at **12–14% alpha over `Card`**, chroma-capped. Verified worst case (pure `#FF0000` at 14%): TextHigh 13.9, TextMedium 6.9 — safe. Identity only, never a signal (locked) |

**The Stamp — the live circadian accent** (locked engine, 8 anchors, indigo brand anchor): unchanged. Verified: dark `Ink` holds **7.1–12.0:1 across all eight phases** (worst: dusk-twilight 7.07), so the solid vivid hero surface is safe at every hour.

**Category palette** — *new; needed by the Merchants allocation bar and category tags.* Fourteen desaturated, mid-luminance hues (relative luminance 0.17–0.36, so no segment screams and none vanishes; used for adjacency, never as text, always labeled — colorblind-safe by redundancy):

| Category | Hex | | Category | Hex |
|---|---|---|---|---|
| Sleep | `#6D6FA8` slate-indigo | | Learning | `#6FAE94` mint |
| Offline | `#8A8072` warm taupe | | Gaming | `#9B84C6` violet |
| Social | `#C77E93` rose | | News | `#B3A175` sand |
| Entertainment | `#C98A6B` coral | | Shopping | `#A87FA6` mauve |
| Communication | `#6FA3C9` sky | | Finance | `#A98F58` brass |
| Productivity | `#7C8DA4` steel | | Health | `#8AAA7C` sage |
| Navigation | `#5F9E9B` teal | | Utilities | `#7E838F` gray |

Sleep and Offline deliberately sit closest to the surface neutrals — they are the "quiet holdings." No category color is ever red or green (locked: no good/bad coloring).

**Heatmap ramp** (Story calendar; intensity = spend, decorative-redundant since every cell is tappable): `Primary` indigo over `Well` at 5 steps — `#1B1C29 → #32334E → #525280 → #7676B9 → #9A9AF2`.

### 1.3 Usage rules — the rationing (the founder's "how much, where")

**The Stamp (live circadian accent) — a fixed whitelist.** Per screen it may appear on, at most:

1. **One vivid surface** — the *only* place it renders as a solid fill: Today's hero card. Merchants gets **none**. Story gets one only on the featured-wrap cover (as a duotone, §5.3).
2. The **selected nav chip** (icon+label tint + 15%-alpha fill — as built).
3. The **user's name** in the greeting (as built).
4. **Live markers** — the drain bar fill (when it appears outside the hero), the "live" pulse dot on Today's ledger header.
5. **Glass tint** — the 6%-alpha whisper inside `GlassSurface` (as built).

Everything else that currently borrows the accent migrates: buttons and the avatar tint → `Primary` indigo; ledger monograms → merchant brand hue (fallback: `Elevated` fill + `TextMedium` initial); day-card tints stay but are capped (§4.2).

**Numbers, not vibes:** outside Today's hero, the live accent covers **≤ 5% of painted pixels** on any screen. On Today, the hero is sanctioned to take **~25–30% of the first viewport** — the one big spend. That contrast — one saturated object on a quiet page — is what makes it feel premium instead of themed.

**`Primary` indigo:** interactive elements only. Never used to decorate a static element; never as a large fill except the primary button.

**`SealGold`:** **at most one gold element visible per screen.** Gold marks *completed, archival, record* — never live data, never actions. If two things want gold, the rarer one wins.

**`Amber`:** at most one, only when something is actually wrong.

**Brand hues:** only inside merchant tiles/rows (tile tint + monogram); never on chrome, never over the accent.

### 1.4 How it coexists with the circadian signature

The circadian accent stops being *the* color of the app and becomes the app's **clock**. Because the rest of the interface is disciplined slate + static indigo + rare gold, the drifting hue reads as *information* ("it's golden hour") rather than *theme*. The brand stays anchored: indigo is both the `Primary` and the accent's midnight phase, so the static and living systems share one root — marketing, app icon, and 3 AM all look like Dryft.

---

## 2. Typography system

Two families, locked (Inter for data, Space Grotesk for voice). The direction sharpens *where each speaks* and adds the document register.

**The rule of registers:** Space Grotesk is **the voice** (greeting, wrap headlines, wordmark, witty section titles — anywhere Dryft *talks*). Inter is **the clerk** (every number, every label, every row — anywhere Dryft *records*). A number is never set in Grotesk (no `tnum`, digits jitter); Grotesk never appears below 16sp.

| Style | Family / weight | Size / leading | Tracking | Use |
|---|---|---|---|---|
| **Display XL** | Inter SemiBold `tnum` | 58/60 | −2% | The hero odometer (as built) |
| **Display M** | Inter SemiBold `tnum` | 44/48 | −2% | Sealed-statement total, merchant-detail big number |
| **Display S** | Inter Medium `tnum` | 34/38 | −1% | Summary "portfolio value", wrap stat numbers |
| **Headline L** | Grotesk SemiBold | 32/36 | −2% | Wrap card headlines (in-app) |
| **Headline M** | Grotesk Medium | 30/34 | −2% | Screen voice moments |
| **Headline S** | Grotesk SemiBold | 24/28 | −2% | The greeting (as built) |
| **Title L/M/S** | Inter SemiBold/Med | 22 / 16 / 14 | −1% / 0 | Row values, tile values, app names |
| **Body L/M/S** | Inter Regular | 16 / 14 / 12 | 0 | Prose, brackets, subtitles |
| **Label L** | Inter Medium | 14 | +4% | Nav label, button text |
| **Label M/S** | Inter Medium, UPPERCASE | 13 | +8% / +10% | Section headers, card labels, column heads — **the ledger voice** (13sp floor, locked) |
| **Story Display** | Grotesk Bold | 64–96, fit-to-width | −3% | Wrap/share cards only: gigantic single-thought type (Wrapped principle) |
| **Ghost** | Inter SemiBold `tnum` | 96–160 | −3% | Decorative ghost numerals, `TextGhost`, clipped/cropped (§3.5) |

Craft constants (mostly as built, now named): negative tracking scales with size (−1% ≥ 22sp, −2% ≥ 30sp, −3% ≥ 64sp); `LineHeightStyle.Trim.Both` on all display type; tracked-uppercase Inter labels are the *structural* voice — they mark sections the way a statement marks columns, and they always come with a hairline (§3.1).

**Dual-display law rendering** (product-spec §2): the Rift value leads in `TextHigh` tabular; the human bracket follows in `TextMedium` — `5,420 · 1h 30m`, sizes one step apart, never the same color. This two-tone pattern is itself a recognizable Dryft texture.

---

## 3. Component language

### 3.1 The Rule — the core structural motif

A 13sp tracked-uppercase `TextFaint` label + 1dp `Hairline` extending to the margin (Today's `TRANSACTIONS` header, promoted to the *system-wide* section primitive). Every section on every screen is opened by a Rule — Merchants' witty categories, Story's shelves, statement sections, Profile groups. Optionally a right-slot (count, "see all ›", period). The Rule replaces the "card grid with card titles" pattern wherever data is listed — it's what makes the app read as a document.

### 3.2 Surfaces — exactly three, plus glass chrome

1. **Sheet of paper (default):** no container at all. Rows and sections sit directly on `Base`, separated by hairlines. Dense data never gets boxed.
2. **Panel:** `Card` fill, **20dp radius**, 1dp `White 5%` border, no shadow. For *objects*: day cards, merchant tiles, insight cards, wrap-shelf entries. Interior padding 16dp; may carry a whisper tint (accent ≤ 10% lerp, brand hue ≤ 14% alpha — both verified for contrast).
3. **The Vivid Surface:** solid live-accent fill, **30dp radius**, `Ink` content, 1dp `White 8%` border, 24dp padding. **One per screen maximum.** Today's hero (as built); a wrap cover in Story.

**Glass (`GlassSurface`) is chrome-only:** the nav pill, sheets/modals, and the seal-statement overlay.
> **Proposed amendment (flagged; founder decides):** design-spec §6/§5 lists *merchant cards* as glass. Recommend merchant tiles become **solid Panels + brand-hue tint** instead, reserving glass for floating chrome. Rationale: (a) glass-as-default is the top "generic AI" tell in current audits; (b) the founder's own hero revision found "solid reads richer/cleaner"; (c) dozens of blurred tiles in a scrolling grid is the exact overdraw case §5 warns about. The *detail sheet* stays glass — it floats. This follows the founder's trajectory; record as an ADR-0007 note if adopted.

### 3.3 Rows (the ledger family)

One row anatomy everywhere data lists: `[36dp icon/monogram] [name (+sub)] ......... [value column]` — value column **right-aligned, tabular, two-tone** (Rift value over bracket). 12dp vertical padding, 1dp hairline between rows at 60% alpha, no hover-card, no chevrons (the whole row is the target, ripple = `White 4%`). Monograms: brand hue at 16% fill + brand-hue initial (fallback `Elevated` + `TextMedium`). Variants: ledger row (as built), all-apps row (+ trend arrow slot), statement row (+ time column, `TextFaint` 13sp — receipt-style), insight row.

### 3.4 Controls

- **Primary button:** solid `Primary` indigo, `Ink` text (7.7:1), **14dp radius** — deliberately squarer than the pill; reads as a terminal *key*, not a web CTA. 48dp min height.
- **Secondary:** 1dp `HairlineStrong` outline, `TextHigh` label, transparent fill.
- **Tertiary / link:** `Primary` text, no container.
- **Segmented period selector** (Today · Week · Month): `Card` track, selected segment = `Elevated` fill + `TextHigh`, 10dp radius. **Deliberately neutral** — switching periods is navigation, not celebration.
- **Chips/tags:** 8dp radius (squarer = document tags), hairline outline, `TextMedium`; selected = indigo outline + indigo text (no fill).
- **Sheets:** `Overlay` (glass when floating over content), 28dp top radius, 32dp grabber, title as a Rule.
- **The Stamp component:** `SealGold` 1.5dp border + gold tracked-uppercase text, 10dp radius, rotated **−4°**, stamped in with the existing `Stamp` motion + haptic. Used for the seal, Day-Type, records. The single most Dryft-owned component — treat it like the logo.

Focus/pressed states: indigo focus ring (2dp, 2dp offset); pressed = surface step-up (`Card`→`Elevated`), never opacity dips.

### 3.5 The ghost numeral (signature texture)

Backgrounds stay solid (no gradient washes — locked out), so *typography itself is the texture*: a huge cropped `TextGhost` tabular numeral or word bleeding off a corner — the sealed statement's date across the statement head like a watermark, Story's month heatmap with a ghost `JUL`, a wrap cover with the year cropped at the edge. At ~1.8:1 it's felt more than read (always decorative, never information, `contentDescription = null`). GPU-cheap — it's just text — and it makes screens unmistakably Dryft in a screenshot.

---

## 4. Per-screen direction

### 4.1 Today — "the live page of the book" (structure locked; refinements only)

```
  DRYFT                                    ◉ avatar(indigo)
  Evening, Deep — the ledger's             ← Grotesk voice; name = live accent
  about to close.
 ┌──────────────────────────────────────┐
 │ WEDNESDAY, 2 JUL          DAY 1 PILL │  ← THE vivid surface (solid live hue)
 │ RIFTS REMAINING                      │
 │ 31,442                               │  ← Ink odometer 58sp
 │ 8h 44m left today                    │
 │ ▓▓▓▓▓▓▓▓░░░░░░░░░░  (ink drain bar)  │
 │ SPENT 54,958 · 15h16m   PICKUPS  QUICK│
 └──────────────────────────────────────┘
 ┌──────────────┐  ┌──────────────┐
 │ TOP APP      │  │ SLEEP        │        ← Panels, whisper tint
 │ ▣ YouTube    │  │ 7h 12m       │
 │ 2h 41m       │  │ rested       │
 └──────────────┘  └──────────────┘
 ┌──────────────┐  ┌──────────────┐
 │ OFFLINE      │  │ LEAST USED   │
 └──────────────┘  └──────────────┘
  TRANSACTIONS ● ───────────────────────   ← Rule + live pulse dot (accent)
  ▣ YouTube            9,660               ← ruled rows, two-tone values
                       2h 41m
  ──────────────────────────────────────
  ▣ WhatsApp           4,320 · 1h 12m
```

Refinements: day-card labels move `TextDisabled`→`TextFaint` (the contrast fix); day-card accent tint capped at 10% lerp (verified: TextMedium 6.1–6.4:1) with the top-app card keeping its 40% accent border as the one louder tile; ledger monogram drops the accent for brand hue; the ledger Rule gains a 6dp live-accent pulse dot (breathes ~2s, draw-phase, pauses per QualityTier) — the page is *alive*, stated in one dot instead of a glow.

**The seal (the day's climax):** at reveal time a hairline **draws across** the screen under the hero, the ledger settles, and the sealed statement crossfades in place: hero drains to `Card` neutral (its ink inverts to `TextHigh`), a ghost date watermarks the head, and the **gold Stamp** slams in with the existing stamp motion + haptic. Gold appears at night, when the page is done — the reward color, earned daily. Statement rows pick up the receipt-style time column.

### 4.2 Merchants — "the holdings register" (calm, columnar, zero vivid accent)

The disciplined screen: pure Paper + Ink + brand hues. Its distinctiveness is **columnar rigor** — it should feel like the register pages of a private bank's book. No vivid surface anywhere; the star graphic is the **allocation tape**.

```
  MERCHANTS                     [Today|Week|Month]   ◉
  PORTFOLIO ────────────────────────────────────
  54,958 · 15h 16m spent               → vs avg      ← Display S + NeutralTrend
  ████▓▓▓▓▒▒▒▒░░░░░░  ← the allocation tape
  ● Sleep 7h  ● Social 3h  ● Ent 2h41m  ● Offline …
  THIS WEEK ────────────────────────────── ‹ dots ›
  ┌────────────────────────────┐ ┌──────────
  │ BIGGEST PURCHASE           │ │ 147 REFLEX   ← peek
  │ Instagram · Sunday         │ │ CHECKS…
  └────────────────────────────┘ └──────────
  THE FEED · SOCIAL ──────────────────  see all ›
  ┌─────────────┐  ┌─────────────┐
  │ ▣ Instagram │  │ ▣ X         │    ← Panels, brand-hue tint 12–14%
  │ 6,840 · 1h54│  │ 2,100 · 35m │
  │ ~~~~ ↑ 12%  │  │ ~~~~ → avg  │    ← slate sparkline + neutral trend
  └─────────────┘  └─────────────┘
  ALL MERCHANTS ────────────────────── A–Z ⇅
  ▣ Chrome              3,540 · 59m  ↓
  ──────────────────────────────────────
  ▣ Spotify    34m on screen · 2h14m listening
```

- **The allocation tape** (summary "portfolio value" card, locked content): a single 8dp-tall stacked bar in the category palette, 4dp radius, hairline-framed on `Well`, labeled legend beneath (color never alone). This is Merchants' signature graphic — the whole day in one strip of muted pigment.
- Witty category sections are **Rules, not cards** — *THE FEED · SOCIAL* as tracked label with the real category after the interpunct; content = 2-col Panels (locked layout).
- Sparklines: 1.5dp `NeutralTrend` stroke, no fill, no dots. Trend = arrow + % + label, slate always (locked).
- Sleep/Offline holdings may wear the **gold ★** ("your best holding") — the screen's single gold element.
- **Detail sheet** (glass, floating — per spec): merchant name + brand-hue monogram, Display M number for Today, neutral single-hue line chart (indigo 60%, on `Well` plot, hairline gridlines only), stat rows as ruled ledger lines ("Performance"/"Fundamentals" as Rules). Chart carries no red/green anywhere (locked).

### 4.3 Story — "the archive" (the one room with a different light)

The hub sits on **`Well`**, one step darker than the rest of the app — walking into the archive room. Calm structured shelf; the loud Wrapped register lives *inside* the wraps only (locked).

```
  STORY                                        ◉
 ┌──────────────────────────────────────┐
 │  YOUR WEEK            (duotone cover)│  ← the vivid surface: accent→Ink
 │  IS READY.            ghost "27"     │     duotone + Grotesk 40sp + ghost numeral
 │  ▸ open wrap                         │
 └──────────────────────────────────────┘
  WRAPS ────────────────────────────────
  ┌────────┐ ┌────────┐ ┌────────┐
  │ WEEKLY │ │MONTHLY │ │ YEARLY │        ← Panels; locked ones carry
  │  ready │ │⟐ SEALS │ │⟐ 179   │           a gold wax-dot + countdown
  └────────┘ │ JUL 31 │ │ DAYS   │
  INSIGHTS ──────────────────────────────
  ▪ Your Instagram doubles after 10 PM
  ──────────────────────────────────────
  ▪ Fridays cost twice what Mondays do
  YOUR DAYS ──────────────────  ghost "JUL"
  ▢▢▣▣▢▦▣  ▣▢▢▦▣▣▢  (indigo heatmap
  ▢▣▦▣▢▢▣   on Well; tap → statement)
```

- **Featured wrap cover** — Story's sanctioned vivid surface: a **duotone** (flat accent field + `Ink` type + one ghost numeral; flat, not gradient) so it shares DNA with Today's hero but reads editorial — a magazine cover, not a metric card.
- **Locked wraps**: `SealGold` wax-dot + countdown ("SEALS JUL 31") — anticipation styled as archival, not as a lock icon. Gold budget: the seals are the screen's gold.
- **Insights** are ruled rows, not cards — one line each, <5s reads (locked content).
- **Heatmap**: the verified 5-step indigo ramp on `Well`, 3dp-radius cells, tap → that day's sealed statement via shared-element.
- **Inside a wrap** (story register, locked direction): full-bleed phase-colored flats, Story Display Grotesk at 64–96sp, one thought per card, Inter tabular for every number, built 9:16 screenshot-first; share cards watermark = the wordmark + gold stamp.

---

## 5. Motion — "post · print · rule · stamp"

The feel: **a beautiful machine keeping books.** Nothing floats or bounces for fun; every animation is the ledger doing its job. All on the existing foundation (M3 Expressive springs, SharedTransitionLayout, reduce-motion → snap+haptic, QualityTier ladder — locked §11).

| Moment | Motion | Cost |
|---|---|---|
| Balance | Odometer digit roll (as built) — the heartbeat | draw-phase |
| Transaction posts | Row slides in + settles + soft haptic; the ledger pulse dot blinks once (secondary action) | transform/alpha |
| Screen open | StaggeredReveal (as built), ~40ms steps, ≤4 groups | alpha/translate |
| Section reveal | The Rule's hairline **draws** left→right (~250ms) as its section first appears — the page printing itself. Once per entrance, never on scroll-back | draw-phase line |
| The seal | Rule-off draws across → hero desaturates to Card → gold Stamp (scale-overshoot + rotate to −4° + haptic) | existing Stamp |
| Drill-down | sharedBounds morph: tile → sheet, heatmap cell → statement, wrap card → full-bleed; predictive-back scrubbed | shared elements |
| Nav select | Pill expand + icon FILL morph (as built) | as built |
| Circadian drift | Over hours, imperceptible (locked); the *one* ambient loop = the 6dp pulse dot, 2s alpha breathe, paused off-screen/low tier | draw-phase alpha |
| Wrap cards | Card-by-card manual swipe; per-card type reveals (mask-up + tracking-settle ≤400ms) — cinematic titles, not slideshows | transform/alpha |

Budget: exactly **one** ambient loop app-wide (the pulse dot). Everything else is event-driven and ≤500ms. This is both the battery discipline (§1.8) and the taste discipline.

---

## 6. Why this isn't generic

The known AI-design fingerprint and Dryft's answer, point by point:

| The tell | Dryft |
|---|---|
| Soft glow / gradient-wash backgrounds | Solid slate paper; atmosphere comes from *one* drifting solid surface and typography, not washes |
| Identical rounded-card grid | Rules and ruled rows for all data; Panels only for objects; exactly one vivid surface per screen |
| Hero-metric template (big number + icon cards) | The hero is a *solid circadian object* with dark ink — a stamped note, not a stat card; and it seals nightly into a document |
| Glassmorphism-as-default | Glass on chrome only (nav, sheets); tiles are solid |
| Inter-everywhere | Two-register system: Grotesk voice / Inter clerk, with the tracked-uppercase ledger label as a third texture |
| Lavender-accent-on-everything | The stamp economy: accent whitelisted to 5 uses; interaction is static indigo; gold is earned nightly |
| Green-good / red-bad | Slate trend + arrows; category pigments; no red anywhere (locked) |

But the deeper answer is the through-line, not the avoidance list: **Dryft is a document, and its colors behave like money.** Ink does the work; light is spent sparingly; gold is earned when the day seals. No competitor owns "the living statement" — a page that fills all day, rules off, and stamps shut — and every primitive here (the Rule, the two-tone value, the Stamp, the ghost numeral, the allocation tape, the one vivid surface) is a restatement of that single idea. That is what makes it cohesive across Today, Merchants, and Story, and what makes it recognizable from a single cropped screenshot.

**Implementation order (all GPU-cheap, mostly token work):** 1) color tokens (`Well`, `Hairline`, `TextFaint`, `SealGold`, category palette) + the TextLow/TextFaint fix and button/avatar/monogram migration to `Primary`/brand-hue; 2) the Rule + row family as designsystem components; 3) the Stamp; 4) Merchants on the register language; 5) Story hub + duotone covers; 6) ghost numerals + rule-draw motion last (pure polish).

---

### Sources (research pass, 2026-07-02)

- Fintech color-system practice & accent restraint: [The Skins Factory — Fintech UI/UX 2026](https://www.theskinsfactory.com/uiux-design-blog/fintech-ui-ux-design), [Muzli — Dark-mode design systems](https://muz.li/blog/dark-mode-design-systems-a-complete-guide-to-patterns-tokens-and-hierarchy/), [Skills UI — Dark luxury UI](https://www.skillsui.app/blog/dark-luxury-ui-design), [Inspo AI — Fintech palettes](https://www.inspoai.io/blog/best-color-palette-for-fintech-app)
- The generic-AI fingerprint & counters: [superdesign.dev — Why AI design looks generic](https://superdesign.dev/blog/why-ai-design-looks-generic), [BSWEN — AI UI anti-patterns](https://docs.bswen.com/blog/2026-03-20-ai-generated-ui-anti-patterns/), [The Adpharm — Claude design without the slop](https://www.theadpharm.com/insights/claude-design-without-the-ai-slop-look)
- Ledger/terminal editorial aesthetic: [Tubik — UI trends 2026](https://blog.tubikstudio.com/ui-design-trends-2026/), [Fuselab — Fintech UX 2026](https://fuselabcreative.com/fintech-ux-design-guide-2026-user-experience/), [Eleken — Fintech patterns that build trust](https://www.eleken.co/blog-posts/modern-fintech-design-guide)
- Story register: [UX Playbook — Wrapped UX lessons](https://uxplaybook.org/articles/spotify-wrapped-ux-design-lessons), [Envato — Wrapped aesthetic evolution](https://elements.envato.com/learn/spotify-wrapped-design-aesthetic)
- Craft bar: Copilot Money (Apple Design Award finalist) — premium via native detail + restraint, [copilot.money](https://www.copilot.money/)

*All contrast figures computed against WCAG 2.1 (scripted check, same formula as `CircadianAccentTest`). Nothing in this document weakens a locked guarantee; the two flagged proposals (merchant tiles solid, TextFaint fix) await founder sign-off.*
