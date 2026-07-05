# DRYFT — The Nightly Seal: "Two Registers, One Page"
### 2026-07-04 · Today's day/night split + the 11 PM reveal (Fable) · builds on "The Day, Narrated" (2026-07-04) and "The Living Statement" (2026-07-02)

The founder's brief: **Today runs lean during the day — transactions and the top data cards — and at ~11 PM
the day's full narrated story reveals as the statement, Wrapped-grade.** This document designs the three
things that brief creates: the **day mode** (what stays, plus the anticipation teaser), the **seal moment**
(the 11 PM transformation ritual the spec always promised — "rules off, stamps shut, crossfades in place",
design-spec §3/§4/§11), and the **night mode** (the built story, elevated to an event). Everything stays
one LazyColumn on the existing primitives; the short list of new primitives is at the end.

The deep win of the split, stated once: **it resolves the two-register tension for free.** Design-spec §1.2
demands a calm base *and* a story register on the same home. Until now the story ran all day, which meant
it was always half-written ("SO FAR" chapters, unearned beats) and never an event. Now the calm register
owns daylight, the story register owns the night, and the seal is the doorway between them. The reveal
stops being a screen you scroll past and becomes a **thing that happens to your day** — Wrapped's core
trick (a moment you wait for), compressed from yearly to nightly.

---

## 1. Research — what makes a wrap an EVENT (principles extracted)

From Spotify Wrapped 2023–2025, Duolingo Year in Review, Strava Year in Sport, Monzo's Year in Monzo,
Apple Music Replay / YouTube Recap, wrap psychology write-ups, and scrollytelling/parallax craft
(sources at the end):

1. **One idea per screen, full stop.** Wrapped reveals card by card and never shows two stats at once;
   pacing *is* the design. Our translation: near one-beat-per-viewport at night, enforced by spacing
   constants, not hope (§4.4).
2. **Type is the hero; the number is the picture.** Every wrap sets the stat gigantic and the label small.
   The chart is optional; the type never is. We already own this (the beat anatomy); night mode turns it up
   one notch, never three.
3. **Color-block chapters, flat and vivid.** Wrapped's chapters are full-bleed solid color plates; notably,
   2025's acclaimed redesign went *reduced palette, flat, tactile* — away from the 2024 "AI-slop" gradient
   hyper-color that got critiqued. This **validates the founder's vetoes** (vivid solids, no washes, no
   muted tones) as the current best practice, not a constraint to work around. Night mode's act plates are
   flat vivid solids (§4.2).
4. **The event is manufactured from scarcity + anticipation.** Wrapped works because it *arrives* — a
   known moment, teased beforehand, gone-until-next-time. Monzo and Duolingo drop theirs the same way.
   Ours: the story is **not available before 11**, the teaser counts toward it all day, and the seal
   plays **once** (§2.3, §3). An always-available story is a report; a story that arrives is a gift.
5. **The unwrapping is choreographed, not just shown.** Wrapped opens with an entrance sequence before any
   data; Strava paces a 3-minute animated arc. The reveal needs a *ritual* — our seal choreography is that
   entrance, built from the spec's own verbs: rule off, drain, stamp (§3).
6. **Reveal = setup then payoff.** Wrapped's motion team builds each card as anticipation → punchline;
   animations "support meaning, transitions guide emotion." Our kicker→figure stagger already is this
   joke structure; night mode adds the slower count-up on the marquee numbers only (§4.5).
7. **Gesture pacing: tap performs, scroll reads.** Wrapped is tap-through (performer-paced, stories
   pattern) and 2025 even added speed controls because users wanted *reader* control back. A statement is
   read, not performed: **we keep scroll** — the once-only reveals give the tap-like one-at-a-time rhythm
   while the reader keeps the pace. (Also: one LazyColumn, zero new nav surface.)
8. **Identity, not analytics.** "It doesn't feel like an analytics report. It feels like memory. Ritual.
   Closure." The night story must read as *who you were today*, which the narrated voice already does; the
   seal adds the closure.
9. **Tone is a feature.** Monzo lets users pick "nice or savage"; Strava designs to be "celebratory for
   both ends of the spectrum." Ours is fixed dry-wit with the light/zero registers for thin days — already
   built; night mode changes none of it.
10. **Parallax: small, singular, optional.** Craft consensus: speed deltas of 0.1–0.3 feel natural on
    mobile text, one subtle effect per page beats many, transform-only for compositor smoothness, and
    reduce-motion fallback is mandatory (vestibular triggers). Our spec: factors ≤ 0.25, two layers max
    per plate, `graphicsLayer` only, factor → 0 under reduce-motion (§4.3).
11. **Shareability is 9:16 and reverse-engineered from the platforms.** Wrapped designs the share card
    first. v1 ships no share sheet; the sealed hero is deliberately composed to *become* the share card in
    a later pass (§4.7) — nothing to design twice.

---

## 2. DAY MODE — the teller window

### 2.1 What stays (and the argument)

The founder named "transactions and the top data cards." Interpreted and decided:

| # | Beat | Kept? | Why |
|---|---|---|---|
| 1 | Masthead + greeting | **Yes** | The voice never leaves the page; day greeting pool as built |
| 2 | Hero (vivid, live odometer, drain bar) | **Yes** | The live balance is the day register's whole job |
| 3 | Most-used card (brand color) | **Yes** | The founder's "top data cards", literally; glanceable answer to "where is today going" |
| 4 | Least-used card | **Yes** | Its pair; founder placed it here deliberately |
| 5 | Off-phone card | **Yes** | The biggest holding belongs on the day view (no-guilt counterweight to the hero) |
| 6 | Home-screen card (≥15m) | **Yes** | Part of the built day-card family; threshold already locked |
| 7 | TRANSACTIONS (top-5 + see-all + misc) | **Yes** | Founder explicit; the raw ledger is the daytime utility |
| 8 | **The teaser** (new, §2.3) | **Yes** | Day mode's closer — the hook to 11 PM |
| — | Categories ("where it went") | **No — night only** | The aggregation is the *statement's* reveal. Day already answers "where" at merchant grain (transactions + top card); serving the category cut at 2 PM spends one of the night's genuine payoffs. Wrapped rule: what you can see all day is not a reveal. |
| — | Hinge, chronicle, chapters, tape, patterns, verdict, narration lines, closer | **No — night only** | The entire story register moves behind the seal. Mid-day these run half-written ("SO FAR", unearned beats) — moving them to 11 PM means every chapter is closed and every stat lands final. The story gets *better* by being withheld. |

Day mode is therefore **exactly the built Act I + the receipts + one new row** — no new layout work, only
item filtering. It reads in under two viewports: balance → cards → ledger → "tonight." The register is the
clerk's: numbers, hairlines, captions on cards, **no narration lines between items** (the narrator works
nights). Card wit stays (the cards' own caption lines are part of the cards, founder-approved as built).

**A resolved founder call, for free:** "The Day, Narrated" flagged moving the most-used card to Act IV (two
colored surfaces sharing the first viewport; spending the top-merchant reveal early). The split resolves it
without choosing: **day mode keeps most-used at position 2** (founder's glanceable order — and in day mode
that's correct: a dashboard leads with its answer), **night mode holds it for the Act IV headliner slot**
(the story's climax, Wrapped-style). Same card, two homes, no duplication — beats simply mount in different
positions per mode. The hero/most-used viewport-sharing concern also softens in day mode: a lean dashboard
is allowed adjacent color; the *story* is where colored sections must never share a viewport.

### 2.2 Day-mode order

```
  DRYFT                                        ◉
  Afternoon, Deep. The tab's running.          ← greeting (day pool, as built)
 ┌──────────────────────────────────────────┐
 │ FRIDAY, 4 JUL                            │  ← HERO — vivid frosted accent, live
 │ SPENT TODAY   3h 12m  (odometer)         │
 │ ▓▓▓▓▓▓▓░░░░░░░░  LEFT · PICKUPS · QUICK  │
 └──────────────────────────────────────────┘
 [ MOST TIME SPENT · YouTube · 1h 41m ]        ← brand-color card, as built
 [ LEAST USED · Duolingo · 2m ]
 [ OFF THE PHONE · 9h 40m ]
 [ HOME SCREEN · 19m ]                         (≥15m only)
  TRANSACTIONS ────────────────────────────
  ▣ YouTube  ▣ WhatsApp  ▣ Chrome … see all
  ─────────────────────────────────────────
  ⟐  THE FULL STORY SEALS AT 11              ← the teaser (§2.3)
     "Still being written. The ink's wet."
```

### 2.3 The teaser — "statement arrives tonight at 11"

The last element of day mode, every daytime visit — the open loop that brings them back (onboarding §10
already promises exactly this: *"Your first statement arrives tonight at 11 PM"*; the teaser is that
promise made permanent furniture).

**The look — the unpressed stamp.** A quiet full-width row on `Base` (no card): left, the **Stamp
component in its unpressed state** — `SealGold` at 1.5dp **outline only, no fill, 0° rotation** — a wax
seal that hasn't been pressed yet. At 11 PM this exact glyph becomes the filled, −4°-rotated stamp on the
hero (§3): the teaser and the seal are one object at two times, and a daily user learns to read the
outline as "not yet." Anatomy:

```
  ⟐  TONIGHT AT 11                              ← Label M 13sp tracked, SealGold
     The full story of today is still           ← Grotesk 16sp, TextMedium
     being written.
```

- The outlined stamp glyph is 28dp, `SealGold` stroke; the row is the **day screen's single gold element**
  (Living Statement gold budget: one per screen — day mode's is the teaser, night mode's is the pressed
  stamp).
- **No live countdown ticker.** The hero odometer is the page's only live number (two tickers = a casino).
  The label steps, minute-granularity, only inside the final two hours: `TONIGHT AT 11` → (from 21:00)
  `SEALS IN 1H 42M` → (from 22:45) `SEALS IN 15M — LAST ENTRIES POSTING`.
- **Copy pool** (rotates per open, same mechanism as the greeting; one line, dry, anticipatory):
  - "The full story of today is still being written."
  - "Your statement's being prepared. The ink's wet."
  - "Chapters, patterns, the verdict — all of it, at 11."
  - "The accountant's still at the desk. Come back at 11."
  - *Day 1:* "Your first statement arrives tonight at 11." (the onboarding echo, verbatim)
  - *After 21:00:* "Nearly closing time. The story's almost typeset."
- Not tappable in v1 (nothing to open yet). When reveal-time settings ship, tapping opens the time picker.

---

## 3. THE SEAL MOMENT — the ritual

### 3.1 When it plays

Once per day, keyed by day-start (a DataStore stamp `lastSealDay`), the **first time Today is visible at or
after 23:00 local**:

- **App already open at 23:00** → plays in place (with the mid-scroll guard, §5.3).
- **First open at 23:05 (or 23:59)** → day-mode Act I composes and *holds for ~600ms*, then the ritual
  plays. The unwrap needs a wrapped present: showing the live vivid hero for one breath, then sealing it,
  is the whole drama. Never skip straight to the sealed state on a first post-11 open.
- **Tap anywhere during the ritual** → skip: timeline snaps to end state, one confirm haptic. (An event
  invites; it never detains.)
- Missed entirely (no open between 23:00 and the §5.2 boundary) → no ritual later; the day seals silently.

### 3.2 The choreography — timeline

One master timeline (a single `Animatable` 0→1, ~2.1s full length) drives every phase by progress range;
all effects are alpha / translate / scale / rotate / color-lerp in the draw or layer phase — zero layout
animation (the hero's layout never changes; only its paint does).

| t (ms) | Phase | What happens | How (GPU-cheap) | Haptic |
|---|---|---|---|---|
| 0 | **Hold** | Input becomes "tap = skip"; scroll pins; hero still live and vivid | — | — |
| 0–350 | **The rule-off** | A 1dp `HairlineStrong` line draws left→right across the full width directly under the hero — the accountant ruling off the page | draw-phase line, fraction of width | tick (CLOCK_TICK) at 350 |
| 200–650 | **Clearing the desk** | Every day-mode item below the hero fades and eases down: alpha 1→0, translationY 0→+12dp, staggered 40ms top-to-bottom | `graphicsLayer` per item | — |
| 500–1050 | **The drain** | The hero's frosted accent drains to document neutral: surface color lerps live-accent→`Card`, frost film alpha 0.22→0, dark ink lerps → `TextHigh`, drain bar recolors to `Elevated`; the odometer stops rolling and the figure freezes on screen | the existing `drawBehind` paints a lerped color — same draw, different input | — |
| 900–1150 | **The watermark** | The ghost date (`FRI 4 JUL`, Inter SemiBold ~120sp, `TextGhost`) fades in behind the hero's head, cropped by the card bounds | `drawBehind` + `TextMeasurer`, alpha 0→1 | — |
| 1100–1550 | **THE STAMP** | The gold Stamp lands top-right of the hero: alpha 0→1, scale 1.4→1.0 with spring overshoot, rotation 0→−4°. Text: the date (`FRI 4 JUL` — gold marks the archival record, not the word "sealed"). The teaser's outline glyph is gone from the page; this is it, pressed | `graphicsLayer` scale/rotate/alpha, M3 spatial spring | **heavy** (double-tick / CONFIRM) at impact ≈1250 |
| 1550–2100 | **The story arrives** | The hero's label crossfades `SPENT TODAY` → `THE DAY'S STATEMENT`; below the ruled-off line, the hinge and the first night beats fade+rise in (60ms stagger); scroll unlocks at ~1800 | alpha/translate | — |
| any | **Skip (tap)** | Timeline snaps to 1.0; everything at final values | — | one confirm |

**Reduce-motion / QualityTier Static:** the entire ritual is a 200ms crossfade day-state→sealed-state +
the heavy haptic + the stamp appearing at rest (−4°, full gold). The *moment* survives as a haptic and a
changed page; only the theater is skipped. QualityTier Reduced: full sequence at 0.75× length, stamp
spring → tween.

### 3.3 The sealed hero (night mode's Act I object)

Identical layout to the live hero — the ritual repaints it, never reflows it:

- Surface `Card`, 1dp `White 8%` border, 30dp radius (unchanged geometry). No frost, no accent — **the
  page's vivid budget is released to the night plates (§4.2)**. The one big color leaving the hero is what
  makes the stamp land: gold on neutral.
- Ghost date watermark behind the head (decorative, `contentDescription = null`).
- Label `THE DAY'S STATEMENT` · figure = spent total, same 58sp position (continuity through the drain) ·
  the gold Stamp sits top-right at −4°.
- Foot row swaps meaning, not layout: `LEFT TODAY` → **`BOOKS CLOSE · MIDNIGHT`** (before 00:00) or
  **`BOOKS CLOSED`** (after); PICKUPS / QUICK stay (they're final-ish stats).
- Beneath the hero, one faint line (13sp, `TextFaint`), pre-midnight only: *"late entries post to the
  receipts until midnight."* — the honesty line that lets us reveal at 11 without lying about the day
  (§5.1).

---

## 4. NIGHT MODE — the story, elevated

The built narrated scroll ("The Day, Narrated") is the content and the order; night mode is a
**presentation pass** on it. Register reconciliation, stated deliberately: design-spec §2 allows the story
register "full-bleed bold typography + gradients." We take **full-bleed and bold typography at full
strength, and leave gradients out entirely** — the founder's vivid-flat-solids veto is *ahead* of the
curve (Wrapped 2025's celebrated move was exactly this: reduced palette, flat, tactile — while 2024's
gradient hyper-color drew the "AI-slop" critique). Flat vivid plates + huge Grotesk + ink is the Dryft
story register. If a gradient is ever wanted, the only sanctioned form is the Living Statement's duotone
(accent→deepened-same-accent) on act plates — **default off, founder call**.

### 4.1 Night order (beats re-homed, nothing duplicated)

```
ACT I    masthead · night greeting · SEALED HERO (stamp) · hinge
ACT II   ▉ PLATE: THE DAY, IN ORDER (first-open hour color)
         first open · [small hours] · MORNING→NIGHT chapters + interleaved
         stamps (expensive hour · gold best break) · the 24-bar tape (full-bleed)
ACT III  ▉ PLATE: HOW IT WAS SPENT (busiest-hour color)
         sittings · long sit · reflex · ping-pong · home screen · off the books · VERDICT
ACT IV   ▉ PLATE: THE STATEMENT (night-anchor indigo)
         headliner kicker + MOST-USED card · the other end (least-used) ·
         where it went (categories) · the receipts · the closer
```

Re-homings (day cards taking their story seats at night): most-used → Act IV headliner (with its kicker
line, "Every day has a headliner."); least-used → Act IV "the other end"; off-phone → Act III "off the
books" slot; home-screen → Act III pattern slot. Day mode owns their glanceable positions; night mode owns
their narrative ones. Everything else keeps the built order.

Greeting gets a **night pool** (same mechanism): "The day's books are closed, Deep." / "Statement's in,
Deep. Read it slowly." / "11 o'clock. The accountant's done." / *(post-midnight, viewing yesterday:)*
"Yesterday, signed and filed."

### 4.2 The act plates — color-block chapters (new primitive)

The three act Rules upgrade at night to **plates**: full-bleed, flat, vivid solid color blocks — the
Wrapped chapter card in Dryft's language. Day mode and the plates never coexist, so the Living Statement's
one-vivid-surface budget is honored *per register*: by day the hero is the vivid surface; by night the
hero goes neutral and the plates take the color. Anatomy:

- **Full-bleed:** edge-to-edge (0 horizontal margin), ~200dp tall, **0dp radius** (a plate is a section of
  the page, not an object on it — squared edges are what make it read full-bleed).
- **Surface:** one flat vivid solid from the 24-anchor circadian wheel — **each plate quotes the hour it
  narrates**, so the scroll replays the day's own colors in order (content-earned, the wheel as the app's
  clock):
  - Act II plate → the **first-open hour's** anchor (your day's dawn, whatever hour it was)
  - Act III plate → the **busiest hour's** anchor (the day's peak heat)
  - Act IV plate → the **live night accent** (now — always near the indigo brand anchor at 11 PM, so the
    statement act is stamped in Dryft's own color every single night: a nightly brand moment, unforced)
- **Ink:** the dark `Ink #0C0D12` (verified ≥4.5:1 on all 24 anchors by the existing `CircadianAccentTest`
  guarantee — same ink the vivid hero uses).
- **Type:** act title in **Grotesk Bold 44/48, −2%** (the Story Display register entering the app for the
  first time) + one kicker line (Grotesk 16, ink at 80%).
- **The ghost layer:** a huge cropped Inter tabular numeral in ink at ~10% alpha bleeding off the plate's
  corner — Act II: the first-open clock (`7:42`); Act III: the sits count (`74`); Act IV: the day's total
  (`4h06m`). Felt, not read; each plate whispers its act's biggest number before the act says it.
- **Parallax inside the plate (§4.3):** the ghost numeral translates at −0.25, the title at −0.10 — two
  layers of depth from two text draws, zero blur, zero images.
- Colored sections never share a viewport: plates are 200dp islands with ≥96dp of `Base` air on both
  sides, and the beats between them are ink; the only near-neighbor color is each plate's own ghost layer.

```
 ▉▉▉▉▉▉▉▉▉▉▉▉▉▉▉▉▉▉▉▉▉▉▉▉▉▉▉▉▉▉▉▉  ← flat vivid, edge to edge
 ▉                              7:▉
 ▉  THE DAY,                   42 ▉  ← ghost clock, cropped, slow layer
 ▉  IN ORDER                      ▉  ← Grotesk Bold 44, dark ink
 ▉  it started before coffee.     ▉
 ▉▉▉▉▉▉▉▉▉▉▉▉▉▉▉▉▉▉▉▉▉▉▉▉▉▉▉▉▉▉▉▉
```

**The tape goes full-bleed too** (Act II's closing visual): edge-to-edge strip, bars as built — the one
data graphic that earns the full width. Everything else keeps its 20dp margins.

### 4.3 Parallax — the spec

The founder asked for parallax; research caps it. The rule: **parallax lives on decoration and marquee
figures only, at factors that suggest depth rather than perform it.**

| Layer | Factor (× scroll delta, opposing) | Where |
|---|---|---|
| Plate ghost numerals | **−0.25** | the three plates |
| Plate titles | **−0.10** | the three plates |
| Marquee figures | **−0.08** | chapter 44sp figures, the verdict %, the sealed hero's figure |
| Everything else | 0 | body, cards, rows, receipts — documents don't float |

- Implementation: one modifier, `Modifier.storyParallax(listState, key, factor)` — reads the item's offset
  from `LazyListState.layoutInfo` **inside the `graphicsLayer{}` block** (block form defers the read to
  the layer phase: scrolling re-draws the layer without a single recomposition), translates by
  `(itemCenter − viewportCenter) × −factor`. Transform-only, compositor-cheap, ~15 lines (§6).
- Never on horizontal axes, never on scale, never more than two moving layers in one viewport.
- **Reduce-motion or QualityTier ≤ Reduced: factor = 0 everywhere** (vestibular safety is mandatory, not
  courteous). The page is designed to be complete with parallax off — depth is seasoning, not structure.

### 4.4 Pacing — one beat per viewport, measured

Night mode widens the story's air so a ~740dp viewport almost never holds two beats:

| Gap | Day-story value (built) | **Night value** |
|---|---|---|
| Intra-beat (kicker→figure→foot) | 10/6/12dp | unchanged (a beat is one thought) |
| Beat gap | 22dp (current uniform) | **64dp** |
| Chapter gap | — | **80dp** |
| Plate air | — | **96dp above · 96dp below** |
| Verdict | — | **96dp above and below** — the one number that sits alone, centered, mid-viewport |
| Closer | — | 72dp above + existing 128dp bottom inset |

(The "Day, Narrated" §3 rhythm — 48/56/72 — was specced for the all-day story; night mode supersedes it
upward since the story now only ever renders as the event.) Day mode keeps the current tight 22dp
dashboard rhythm — lean is the point.

### 4.5 Type & count-ups at night

| Moment | Style | Change vs day story |
|---|---|---|
| Plate title | **Grotesk Bold 44/48 −2%** | new — Story Display enters the app |
| Plate ghost | Inter SemiBold `tnum` 120–160, ink 10% | new, decorative |
| Sealed hero figure | Inter SemiBold 58 (unchanged position) | frozen, no odometer |
| Chapter figures | Display M 44 | unchanged size; **count-up 450→700ms** |
| The verdict % | 54sp, live accent | **count-up 900ms** — the page's one long breath |
| Moment figures | Display S 34 | unchanged, 450ms |
| Closer | Grotesk 20 (up from 16) | the last line speaks up slightly |

Count-ups remain **once-ever per beat key** (the built seen-set); night grants the two marquee moments a
longer draw because at 11 PM the numbers are final — a count-up to a final number is a reveal; to a live
number it's a refresh. Everything else: the built reveal system (fade+rise, kicker→figure→foot stagger,
once-only) is already the right grammar and ships unchanged.

### 4.6 What night mode does NOT do

No glow washes, no gradients (default), no pink, no muted tones on plates, no auto-advance, no video-style
takeover, no second ambient loop, no tap-through pager, no chart types beyond the two tapes, no per-beat
sound. The story is louder **only** in: plate color blocks, one register of bigger Grotesk, wider air,
three whispering ghost layers, and two slower count-ups. Wrapped-grade is a pacing achievement, not an
effects budget.

### 4.7 Share (noted, not built)

The sealed hero — neutral card, gold stamp, ghost date, one figure — is already a composed 4:3 share
object, and the verdict beat is the natural 9:16 second card. When sharing ships (Story-tab era), these
two render to bitmap with the wordmark + stamp watermark; nothing about tonight's design needs rework.
Deliberately deferred.

---

## 5. THE RULES

### 5.1 Reveal time & the 11 PM–midnight window

- **Default reveal: 23:00 local** — consistent with the onboarding promise ("tonight at 11 PM", §10).
  v1 ships it fixed; the settings hook (Profile → "Statement time", clamped 21:00–23:30) is designed but
  deferred.
- **The day does not end at 11, and the design says so honestly:** the story reveals at 23:00 with the
  numbers as they stand; until midnight, late usage still posts quietly — receipts rows post in (existing
  `PostingRow`), figures **swap text without re-animating** (count-ups have already fired; the built
  once-only mechanism handles this for free). The sealed hero's foot reads `BOOKS CLOSE · MIDNIGHT` and
  the faint line under it says late entries post below. At 00:00 the numbers freeze and the foot flips to
  `BOOKS CLOSED`. The stamp is the *reveal's* seal; midnight is the *ledger's* close — two different
  facts, both true on the page.

### 5.2 After midnight — where yesterday's statement lives (v1)

The story tab is future; v1 needs an answer tonight. Two rules, one recommendation:

- **The small-hours window (recommended): presentation day rolls at 04:00, data day at midnight.** Between
  00:00 and 03:59, Today still shows **yesterday's sealed statement** (night mode, frozen) — with a pill
  under the masthead: `TODAY'S BOOKS ARE OPEN · 0h 12m ›` (tap → flips to the new day's day mode; state
  remembered for the session). If the seal was never seen and the user opens at 00:40, **the ritual still
  plays** on yesterday's statement — the event shouldn't be missable by going to bed at 12:10. Rationale:
  the bed-scroll session after midnight *is* the previous evening to a human (the story's own small-hours
  beat already treats 00–04 as liminal); sleep products roll their days at 3–4 AM for exactly this reason.
  The data day stays midnight everywhere (product-spec truth untouched) — this is purely which page greets
  you.
- **From 04:00, the new day owns Today** (day mode). Yesterday remains reachable until noon via one quiet
  gold-ruled row under the greeting: `⟐ YESTERDAY, SEALED · read the statement ›` — tap pushes a
  `statement/{date}` route that **reuses the same composable in night mode with yesterday's content**
  (the repo's daily rollups already answer per-day queries; one nav route, zero new screens). After noon
  the row retires; from then until the Story tab exists, past days wait in the archive unlisted.
  - *Fallback if the founder wants zero new routes in v1:* the row simply doesn't ship, and yesterday's
    statement is only visible in the 00:00–04:00 window. Honest, smaller, slightly crueler.

### 5.3 Opening at 11:05 PM mid-scroll (and the never-yank law)

- If Today is foreground when 23:00 arrives and the user is **at rest near the top** (first item visible,
  no active gesture): the ritual plays in place after a 1.5s idle grace.
- If they're **mid-scroll or below the hero**: never yank. The teaser row (wherever it is on screen)
  flips live to its armed state — glyph fills gold, copy becomes `THE STATEMENT IS READY — TAP TO SEAL
  THE DAY` — and the ritual waits. Tap → smooth-scroll to top → ritual. No tap → the ritual plays on the
  next entry to Today instead.
- An active scroll gesture is never interrupted by anything, ever.
- If the user opens mid-ritual-eligible time deep-linked elsewhere (Merchants etc.), nothing happens until
  Today is actually visible — the seal is Today's event, not the app's.

### 5.4 Reduce-motion & quality ladder (summary of what's specced above)

| Setting | Ritual | Reveals/count-ups | Parallax | Plates |
|---|---|---|---|---|
| Full | full 2.1s choreography | as specced | on | on |
| Reduced tier | 0.75× length, tween stamp | on | **off** | on |
| Reduce-motion / Static tier | 200ms crossfade + haptic | instant final values | off | static (still colored — color is not motion) |

---

## 6. New primitives (all GPU-cheap, ~5 small files)

1. **`Modifier.storyParallax(state: LazyListState, key: Any, factor: Float)`** — the whole parallax
   system:
   ```kotlin
   fun Modifier.storyParallax(state: LazyListState, key: Any, factor: Float) = graphicsLayer {
       // block form: read deferred to layer phase — scroll redraws, never recomposes
       val item = state.layoutInfo.visibleItemsInfo.firstOrNull { it.key == key } ?: return@graphicsLayer
       val viewportCenter = (state.layoutInfo.viewportStartOffset + state.layoutInfo.viewportEndOffset) / 2f
       translationY = ((item.offset + item.size / 2f) - viewportCenter) * -factor
   }
   ```
   Factor comes pre-zeroed from a `LocalStoryMotion` (reduce-motion / tier aware).
2. **`ActPlate(title, kicker, color, ghost)`** — full-bleed Box: `drawBehind { drawRect(color) }`, ghost
   numeral via `TextMeasurer` in the same draw (cropped by clip), title/kicker as children; two
   `storyParallax` calls at −0.25/−0.10. No image, no blur — two text draws on a rect.
3. **`Stamp(text, pressed: Boolean)`** — the Living Statement §3.4 component, finally built: `SealGold`
   1.5dp border, tracked-uppercase gold text, 10dp radius; `pressed=false` → outline, 0° (the teaser);
   `pressed=true` → fill wash + −4°; stamp-in = scale 1.4→1 spring + rotate + heavy haptic. One
   composable, both ends of the day.
4. **`SealTimeline`** — one `Animatable(0f)` in `TodayViewModel` scope + a phase mapper
   (`fun sealPhase(p: Float, range: ClosedRange<Float>) = ((p - range.start) / (range.endInclusive - range.start)).coerceIn(0f, 1f)`);
   the hero's `drawBehind`, the day-items' `graphicsLayer`, the rule-off line, and the stamp all read
   slices of the same progress in the draw/layer phase. Tap-to-skip = `snapTo(1f)`. Persistence: one
   `lastSealDay: Long` in the existing SettingsDataStore.
5. **`TodayMode`** — `Day / Night / Sealing`, derived in the ViewModel from clock + `lastSealDay` +
   the §5.2 window; the LazyColumn emits beats per mode (item filtering — the beats themselves are the
   built composables).
6. **Full-bleed support** — mechanical: LazyColumn horizontal `contentPadding` → 0; existing beats wrap in
   a shared `Modifier.pagePadding()` (20dp); plates and the tape don't. One sweep, no visual change to
   any existing beat.

Existing and reused untouched: every built beat composable, `Reveal`/seen-set, `countUpFraction` (gains a
duration param), `PostingRow`, `SectionRule` (remains the *intra*-act rule at night), the greeting pool
mechanism (gains night + teaser pools), the circadian anchor lookup (`CircadianAccent.accentAt`).

---

### Sources (research pass, 2026-07-04)

- Wrapped evolution & 2025's flat turn: [Envato — Wrapped design aesthetic 2025 verdict](https://elements.envato.com/learn/spotify-wrapped-design-aesthetic), [Envato — Wrapped 2024 deep dive](https://elements.envato.com/learn/spotify-wrapped-2024), [Fast Company — Wrapped 2025 goes analog](https://www.fastcompany.com/91451332/spotify-wrapped-2025-goes-analog-in-the-age-of-ai), [It's Nice That — "No grid, no rules" (2023 identity)](https://www.itsnicethat.com/features/spotify-wrapped-campaign-identity-2023-graphic-design-301123), [Spotify Newsroom — a decade of Wrapped](https://newsroom.spotify.com/2024-12-04/10-years-spotify-wrapped/)
- Wrapped motion & interaction: [Spotify Design — Making Moves: motion for 2022 Wrapped](https://spotify.design/article/making-moves-designing-motion-for-2022-wrapped), [Spotify Engineering — the animation landscape of 2023 Wrapped](https://engineering.atspotify.com/2024/01/exploring-the-animation-landscape-of-2023-wrapped), [Spotify Newsroom — 2025 Wrapped experience (speed controls, stories)](https://newsroom.spotify.com/2025-12-03/2025-wrapped-user-experience/), [Rive — Spotify used Rive for Wrapped 2025](https://rive.app/blog/spotify-used-rive-for-spotify-wrapped-2025), [UX Playbook — Wrapped UX lessons](https://uxplaybook.org/articles/spotify-wrapped-ux-design-lessons)
- The event/ritual psychology: [Growth.Design — Wrapped's 6 psychology principles](https://growth.design/case-studies/spotify-wrapped-psychology), [Irrational Labs — the behavioral science of Wrapped](https://irrationallabs.com/blog/spotify-wrapped-behavioral-science/), [Naveen Mathew — the UX psychology behind a viral ritual](https://medium.com/@naveen19mathew/why-we-crave-spotify-wrapped-the-ux-psychology-behind-a-viral-ritual-fc2fd758ae5a), [NoGood — Wrapped marketing strategy](https://nogood.io/blog/spotify-wrapped-marketing-strategy/)
- Other wraps: [Duolingo — building Year in Review](https://blog.duolingo.com/year-in-review-behind-the-scenes/), [Manual — Strava Year in Sport design system](https://manualcreative.com/work/strava), [It's Nice That — Strava "Athletes don't quit"](https://www.itsnicethat.com/articles/manual-strava-year-in-sport-graphic-design-150321), [Monzo — how we wrote 5 million Years in Monzo](https://monzo.com/blog/how-we-wrote-5-million-years-in-monzo), [Monzo — writing Year in Monzo 2024 (nice/savage)](https://monzo.com/blog/writing-year-in-monzo-2024), [ScreenRant — Wrapped vs Replay vs YouTube Recap](https://screenrant.com/spotify-wrapped-vs-apple-music-replay-vs-youtube-music-my-year-in-review/)
- Scrollytelling & parallax craft: [Lovable — 8 scrolling patterns 2026](https://lovable.dev/guides/scrolling-designs-patterns-when-to-use), [UI Deploy — complete scrollytelling guide](https://ui-deploy.com/blog/complete-scrollytelling-guide-how-to-create-interactive-web-narratives-2025), [Builder.io — parallax in 2026 (factors, reduced-motion)](https://www.builder.io/blog/parallax-scrolling-effect), [Webflow — parallax scrolling](https://webflow.com/blog/parallax-scrolling)
- Compose parallax mechanics: [Chris Banes — parallax effect in Compose](https://chrisbanes.me/posts/parallax-effect-compose/), [Julien Salvi — parallax made simple with Compose](https://juliensalvi.medium.com/parallax-effect-made-it-simple-with-jetpack-compose-d19bde5688fc), [droidcon — parallax in Jetpack Compose](https://www.droidcon.com/2022/06/20/parallax-in-jetpack-compose/)

*Nothing here modifies code, specs, or ADRs. Founder calls flagged in this pass: (1) the §5.2 small-hours
window (recommended) vs the zero-route fallback; (2) the optional duotone on act plates (default off);
(3) the yesterday-row `statement/{date}` route. The locked vetoes — vivid solids only, no washes, no pink,
no muted, cards + narration language, colored sections never sharing a viewport — are honored throughout
and, per the 2025 Wrapped research, are the current state of the art rather than a cost.*
