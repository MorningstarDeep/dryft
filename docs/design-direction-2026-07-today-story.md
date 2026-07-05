# DRYFT — Today as a Story: "The Day, Narrated"
### 2026-07-04 · Today-screen deep design pass (Fable) · builds on "The Living Statement" (2026-07-02)

A beat-by-beat design for the Today screen as a **chronological, narrated day-story** — a report with
chapters, not a stat dashboard. It designs against the *current* truth (time is the unit, ADR-0012; hero =
solid circadian + uniform frost; most-used = solid brand color; everything else ink-first until the founder
assigns color). Where this doc proposes moving something the founder previously ordered, it is **flagged as
a founder call** with the argument attached.

Research base for this pass: Wrapped's pacing discipline (few stats, one per screen, a beginning-middle-end
arc, personal over exhaustive), editorial scrollytelling craft (the text triggers the visual; let beats
breathe; restraint beats spectacle; mobile-first pares to essentials), Gentler Streak's "flowing narrative,
not numbers" daily recap and kind copywriting, count-up/odometer practice (count up when scale matters,
land the number, keep it short), and Compose/M3-Expressive motion mechanics (LazyColumn items animate on
first composition ≈ viewport-entry; spatial springs for movement, effects springs for alpha/color).
Sources at the end.

---

## 0. The one-line thesis

**Today is the day's statement read aloud.** The hero states the balance; then the page walks the day in
order — *you started here, then this, then that* — pausing on the few moments that earned a line, and ends
where every good statement ends: the receipts, and a wink. Every beat is ONE idea: one sentence of
narration (Space Grotesk — the voice), one number that matters (Inter tabular — the clerk), air on both
sides. The user reads it the way they'd read a well-written bank letter about themselves: not because they
need the data, but because it's *about them* and it's *funny on purpose*.

Three laws every beat obeys:

1. **The sentence leads, the number lands.** Narration sets up; the big figure pays off. Never a naked
   stat, never a paragraph.
2. **A beat exists only if the data earns it.** Thin data = no beat, no placeholder, no apology
   (Wrapped's "signal over noise"). The story is different every day *because the day was*.
3. **Chronology is the spine; patterns are the digressions.** Acts II reads in clock order. The
   non-clock insights (sits, reflexes, the share) are grouped after it, framed as the accountant
   stepping back from the timeline.

---

## 1. The arc — four acts

```
ACT I    THE BALANCE      masthead · greeting · HERO (colored) · the hinge line
ACT II   THE CHRONICLE    first open · [small hours] · MORNING → AFTERNOON → EVENING → NIGHT
                          (each chapter + its interleaved moments) · the 24-hour tape
ACT III  THE PATTERNS     sits · [the long sit] · [reflex checks] · [ping-pong] · [home screen]
                          off the books · THE SHARE (the day's most honest number)
ACT IV   THE STATEMENT    the headliner (most-used card, colored) · the other end ·
                          where it went · the receipts · the closer
```

**Where the two existing colored cards sit.** The hero stays exactly where it is — it *is* Act I.
**Founder call (recommended):** move the most-used card from position 2 down to Act IV as **"the
headliner"** — the climax of the statement, right before the category tape and receipts. Two arguments:
(a) it repairs a rule the current order breaks — hero (colored) and most-used (colored) sit adjacent today
and **share a viewport**, which the founder's own law forbids; moving the headliner deep puts ~6 viewports
of ink between the only two colored surfaces; (b) narratively, revealing the top merchant in the first
half-scroll spends the day's biggest reveal before the story starts — Wrapped holds "top artist" for the
back half for exactly this reason. Fallback if the founder keeps it at position 2: Act IV's climax becomes
the allocation tape, and the headliner beat becomes a one-line callback ("Instagram, but you knew that").

**The hero's PICKUPS / QUICK mini-stats stay** — they're the trailer; Act III is the movie. A number may
appear twice when the first time is a glance and the second is the joke.

---

## 2. The beat anatomy (one primitive, five slots)

Every new beat is the same vertical anatomy — recognizable rhythm, like verses of one poem:

```
  [RULE]      13sp tracked-uppercase TextFaint + hairline    (acts & chapters only)
  KICKER      Space Grotesk Medium 18/26, TextMedium         the narration sentence
  FIGURE      Inter SemiBold tabular, TextHigh               the one number (size per beat, below)
  LABEL       Inter Medium 13sp +8%, uppercase, TextFaint    what the figure is
  FOOT        Inter Regular 14–15sp, TextMedium              context: app icon (28dp) + name, clock time
```

Not every beat uses every slot (a kicker-only beat is legal; the hinge and the closer are exactly that).
Numbers never render in Grotesk; Grotesk never drops below 16sp; every informational text ≥ 4.5:1
(TextFaint floor). All beats sit **directly on Base** — no cards, no boxes; hairline Rules and air do the
structure (the document language). The only containers on the whole screen remain: the hero, the
most-used card, and the category/receipt rows already built.

**Figure scale — three sizes plus two bookends** (extends the Living Statement type ramp, unchanged
elsewhere):

| Role | Style | Used by |
|---|---|---|
| **Bookend** | Inter SemiBold `tnum` 58/60, −2% (Display XL) | Hero "spent today" (built) — and nothing else in Acts I–II |
| **Chapter figure** | Inter SemiBold `tnum` 44/48, −2% (Display M) | First open clock, each chapter's spent-time, the share's companion line |
| **Moment figure** | Inter Medium `tnum` 34/38, −1% (Display S) | Break, long sit, sits count, reflex count, ping-pong, home screen, off-the-books |
| **The verdict** | Inter SemiBold `tnum` 54/58, −2% | THE SHARE's percentage only — the one figure allowed to rhyme with the hero, because it bookends it (opened with what you spent; closes with what it meant) |
| Tape/receipts | as built (Title/Body scale) | rhythm tape stats, category cards, ledger rows |

---

## 3. Spacing & pacing — "one thing at a time," measured

The current 22dp uniform item spacing reads as a dashboard. The story needs metered air:

| Gap | Value | Where |
|---|---|---|
| Intra-beat | 10dp kicker→figure · 6dp figure→label · 12dp →foot | inside every beat |
| **Beat gap** | **48dp** | between beats within an act |
| Chapter gap | 56dp | between chapter beats (chapters breathe more than moments) |
| **Act gap** | **72dp above the act Rule, 28dp below it** | the four act boundaries |
| Hero→hinge | 40dp | the story's first breath |
| Closer padding | 64dp above, existing 128dp bottom inset below | the sign-off floats |

Rationale: at ~740dp of usable viewport, a typical beat (kicker + 44sp figure + foot ≈ 130–170dp) plus
48dp air puts **at most two beats on screen at once**, and an act Rule always enters with clear headroom —
the "one idea at a time" feel is literally a layout constant. (Pudding's craft note: don't rush; let each
era breathe.)

The whole screen stays ONE `LazyColumn`; every beat is an `item` with a stable key (`b_hero`,
`b_ch_morning`, `b_share`…), conditional beats simply not emitted. No nested scrolling, no pager.

---

## 4. The sequence — master table

Copy cells show one example; full pools with variants are in §5. "Cond." = the beat renders only when true.

| # | Beat (key) | Data | Example line | Figure / visual | Type | Motion (on first view) | Cond. |
|---|---|---|---|---|---|---|---|
| 1 | Masthead + greeting (`b_greeting`) | name, hour | (existing pool) | — | Headline S Grotesk 24 | existing StaggeredReveal | always |
| 2 | **HERO** (`b_hero`) | spent, remaining, pickups, quick | (existing captions) | 58sp + drain bar | as built | as built (odometer lives) | always |
| 3 | The hinge (`b_hinge`) | first-open time | "That's the balance. Here's how it happened." | kicker only | Grotesk 18 | fade+rise | spent ≥ 10m |
| — | **RULE: THE DAY, IN ORDER** | | | hairline draws | Label M 13 | rule-draw 250ms | Act II nonempty |
| 4 | First open (`b_first_open`) | first app + time | "The day opened at 7:42 — WhatsApp, before coffee." | clock 44sp; foot: icon+app | Display M | fade+rise, clock does NOT count up (it's a fact, not a quantity) | any usage |
| 5 | Small hours (`b_small_hours`) | hourly tape 00–04 sum | "A word about 1 am: 24 minutes, mostly on the books." | 34sp | Display S | fade+rise + count-up | Σ(0–4h) ≥ 10m AND first open ≥ 5am (else first-open copy tells it) |
| 6 | MORNING (`b_ch_morning`) | part-of-day 5–12 + top app | "Between coffee and noon: 1h 12m, most of it Instagram's." | 44sp count-up; foot: top app | chapter Rule + Display M | chapter choreography (§6) | now ≥ 5:00; "· SO FAR" pill logic in §5 |
| 6a | ↳ moment slot | best break / busiest hour if inside 5–12 | "At 10:32 you put it down and didn't come back for 1h 41m." | 34sp | Display S | fade+rise + count-up | break ≥ 45m · busiest hr ≥ 45m |
| 7 | AFTERNOON (`b_ch_afternoon`) + slot | 12–17 | "The afternoon picked up the pace: 1h 40m, YouTube leading." | 44sp | Display M | chapter choreography | now ≥ 12:00 |
| 8 | EVENING (`b_ch_evening`) + slot | 17–21 | "The sun went down and the spending went up — 2h 03m." | 44sp | Display M | chapter choreography | now ≥ 17:00 |
| 9 | NIGHT (`b_ch_night`) + slot | 21–5 (post-21:00 share) | "After nine: another 58 minutes — the day's nightcap." | 44sp | Display M | chapter choreography | now ≥ 21:00 |
| 10 | The tape (`b_tape`) | 24 hourly buckets + first/busiest/last | "The whole day, on one strip." | 24-bar tape + 3 stats | kicker + tape 44dp + Title S | bars grow left→right, 12ms/bar wave | ≥ 2 nonzero hours |
| — | **RULE: HOW IT WAS SPENT** | | | | Label M | rule-draw | Act III nonempty |
| 11 | Sits (`b_sits`) | session count, average | "It took 74 separate sits to spend all that." | 74 at 34sp; foot: "average sit 3m" | Display S | fade+rise + count-up | sessions ≥ 5 |
| 12 | The long sit (`b_long_sit`) | longest session + app | "One sit ran long: 48 minutes, all of it YouTube." | 34sp; foot: icon+app | Display S | fade+rise + count-up | longest ≥ 25m |
| 13 | Reflex checks (`b_reflex`) | quick-check count | "31 pickups lasted under fifteen seconds — pure reflex." | 34sp | Display S | fade+rise + count-up | quick ≥ 15 or ≥ 30% of pickups |
| 14 | Ping-pong (`b_pingpong`) | rapid-switch count | "You hopped app-to-app 26 times; the ledger got dizzy." | 34sp | Display S | fade+rise + count-up | switches > 10 |
| 15 | Home screen (`b_home`) | home seconds | "19 minutes reading the menu without ordering." | 34sp | Display S | fade+rise | ≥ 15m (locked) |
| 16 | Off the books (`b_offphone`) | offline + sleep | "Untouched since midnight: 9h 40m — 7h 12m of it asleep." | 34sp; foot: sleep split | Display S | fade+rise + count-up | total > 0 |
| 17 | **THE SHARE** (`b_share`) | spent ÷ awake | "The phone's cut of your waking hours: 26%." | **54sp %**; foot: "4h 6m of 15h 40m awake" | Verdict 54 | fade+rise + count-up (the one slow one, 500ms) | awake data present; else fallback copy (§5) |
| 17b | ↳ future slot | vs-average (later) | *"your usual take appears here once there's a week on the books"* | one faint line, 13sp | Label S TextFaint | none | reserved, ships disabled |
| — | **RULE: THE STATEMENT** | | | | Label M | rule-draw | always |
| 18 | The headliner (`b_headliner`) | top app (card) | kicker: "Every day has a headliner." + existing card | brand-color card, as built | kicker + card | fade+rise (card whole; no internal stagger — it's one object) | ≥ 1 app · **placement = founder call (§1)** |
| 19 | The other end (`b_least`) | least-used app | "And at the bottom of the receipt: Duolingo, 2 minutes." | ink row, as built | existing | fade+rise | ≥ 2 apps |
| 20 | Where it went (`b_alloc`) | categories + tape | "The full allocation, by aisle." | allocation tape + category cards (built) | kicker + built | tape sweeps 0→100% in 350ms, cards fade+rise | ≥ 2 categories |
| 21 | The receipts (`b_receipts`) | transactions top-5 + see-all + misc | "Every merchant, every minute." | ledger rows (built) | built | rows use existing PostingRow for live posts only | any usage |
| 22 | The closer (`b_closer`) | now-time | "And now you're here — reading about your phone, on it." | kicker + faint foot: "the books close at midnight" | Grotesk 18 + Label S | fade+rise, 200ms extra delay (comedic timing) | always |

---

## 5. The copy — voice rules and pools per beat

Voice rules (all locked behaviors, restated for this screen): **one sentence, ever**; banking vocabulary
(books, ledger, statement, billed, tab, line item, merchant, receipt) but never finance-bro; the wit is
dry and *on the phone's side of the desk* — the accountant who likes you; **never shame** ("no judgment;
just arithmetic" is the ceiling of edge); time-aware (real clock times and day-parts in the line);
numbers inside copy use the human bracket ("1h 41m"). Lines rotate per app-open like the greeting pool,
never repeating the previous pick per beat.

**3 · The hinge** (turns the dashboard into a story — kicker only)
- "That's the balance. Here's how it happened."
- "Every statement has a story; yours starts at {first_open}."
- "Now, the itemized version."
- *Thin-day variant (spent < 30m):* "Not much on the books yet — here's the little there is."

**4 · First open**
- "The day opened at {time} — {app}, before your feet hit the floor."
- "First transaction: {time}, {app}. The books never wait."
- "You were up at {time}, and {app} knew it by {time+1m}."
- *Pre-5am first open (absorbs the small-hours beat):* "The day started early — {time}, {app}, while yesterday was technically still in the room."

**5 · Small hours** (00:00–04:59 usage, from the hourly tape)
- "A word about {peak_hour}: {duration}, while the rest of the ledger slept."
- "The small hours billed {duration} before the day even started."
- "Technically the midnight scroll belongs to today's books, so: {duration}."

**6–9 · Chapters.** Anatomy: Rule (`MORNING · 5–12`, with `· SO FAR` appended while the window is open),
kicker, 44sp figure (part-of-day spent), foot = top app of that part with 28dp icon ("top merchant:
Instagram · 41m"). Each chapter has three copy registers, chosen by the data — **the light register is a
feature, not a fallback** (celebration without moralizing):

| Register | Rule | Morning examples | Afternoon | Evening | Night |
|---|---|---|---|---|---|
| Standard | 15m ≤ t | "Between coffee and noon: {t}, most of it {app}'s." / "The morning ran a steady tab — {t}." | "The afternoon picked up the pace: {t}, {app} leading." / "Lunch came with a side of {app} — {t} worth." | "Evening: {t}, and {app} took the golden hour." / "The sun went down and the spending went up — {t}." | "After nine: another {t} — the day's nightcap." / "Night shift: {t}, mostly {app} in the dark." |
| Light (< 15m) | celebrate | "The morning barely made the books — {t}. Respect." | "The afternoon mostly happened off-screen. {t}, all told." | "The evening stayed quiet: {t}." | "The night's been cheap: {t}." |
| Zero (window fully past, 0m) | brag on user's behalf | "The whole morning, off the books." | "An afternoon the ledger never saw." | "Not one evening transaction. Noted, with respect." | — (night zero isn't special; omit) |
| So-far (window open now) | present tense | "The morning's still open — {t} so far." | "The afternoon's at {t} and counting." | "The evening's running a {t} tab so far." | "The nightcap stands at {t} — the statement's watching." |

**6a/7a/8a/9a · Interleaved moments** — placed *inside the chronicle, after the chapter they happened in*
(by start-time for the break, by hour index for the busiest hour; if both land in one chapter, break
first — relief before intensity):

*The best break* (longest phone-free while awake, ≥ 45m)
- "At {start} you put it down and didn't come back for {duration}."
- "From {start} to {end}, the ledger heard nothing from you."
- "Your best run: {duration}, starting {start}. The phone survived."

*The expensive hour* (busiest hour, ≥ 45m of it on-screen)
- "{range} was the expensive hour — {duration} of it on-screen."
- "The {hour} hour alone billed {duration}."
- "Peak trading: {range}. {duration} moved."

**10 · The tape** (Act II closer — the chronicle in one visual)
- "The whole day, on one strip."
- "Here's the day as the ledger saw it."
- "Twenty-four hours, one tape."
Foot row keeps the built FIRST OPEN · BUSIEST HOUR · LAST OPEN cells.

**11 · Sits**
- "It took {n} separate sits to spend all that."
- "You and the phone met {n} times today — most visits were brief."
- "{n} pickups; the average sit lasted {avg}."

**12 · The long sit**
- "One sit ran long: {duration}, all of it {app}."
- "The single biggest line item: one {duration} {app} sitting."
- "Somewhere in there, {app} held you for {duration} straight."

**13 · Reflex checks**
- "{n} pickups lasted under fifteen seconds — pure reflex."
- "You checked the phone {n} times without actually using it."
- "{n} glances, each costing almost nothing, which is how habits invoice."

**14 · Ping-pong**
- "You hopped app-to-app {n} times; the ledger got dizzy."
- "{n} rapid switches today — commission-free, at least."
- "The phone changed hands with itself {n} times."

**15 · Home screen**
- "{t} on the home screen — reading the menu without ordering."
- "{t} spent deciding what to spend on."
- "The lobby of the phone got {t} of your day."

**16 · Off the books**
- "Untouched since midnight: {t} — {sleep} of it asleep."
- "The phone spent {t} of today in your pocket."
- "Off the books entirely: {t}. The quietest holding you own."

**17 · The share** (the verdict — biggest new number on the page)
- "The phone's cut of your waking hours: {p}%."
- "Of the {awake} you've been awake, the screen took {p}%."
- "Roughly {a fraction in words: 'a quarter' / 'a third'} of your waking day went through the screen — no judgment; just arithmetic."
- *Fallback (no sleep window yet):* switch figure to spent-since-first-open share, foot: "counting from your first open at {time}".
- Future slot beneath, faint, disabled until averages exist: "your usual take appears here once there's a week on the books."

**18 · The headliner** (kicker above the existing most-used card; card copy stays as built)
- "Every day has a headliner."
- "One merchant took the biggest cut."
- "Top of the bill, as if there were doubt:"

**19 · The other end**
- "And down at the bottom of the receipt: {app}, {t}."
- "Meanwhile {app} got {t} — the ledger's quietest line."
- "{app}: {t}. Somebody has to be the rounding error."

**20 · Where it went**
- "The full allocation, by aisle."
- "Where it all went, sorted."
- "Your spending, shelved by category."

**21 · The receipts**
- "Every merchant, every minute."
- "The receipts, itemized."
- "Signed, stamped, itemized:"

**22 · The closer** (self-aware, always last, always lands)
- "And now you're here — reading about your phone, on your phone."
- "This scroll goes on tomorrow's statement, obviously."
- "You've reached the bottom of the day so far; the day hasn't."
- *Late variant (≥ 22:00):* "The books close at midnight — the last page writes itself."
- Faint foot line under all variants: "the statement seals at midnight" (13sp Label S, TextFaint) — the daily hook back to the seal moment.

---

## 6. Motion — "the page prints itself as you read"

One system, three moves, zero loops. All springs come from the existing `DryftMotion` (M3 Expressive
`MotionScheme`): **spatial** specs for anything that moves or grows, **effects** specs for alpha and
count-ups (non-spatial, no overshoot — a number must never overshoot and tick back; it lands). Everything
is `graphicsLayer`/draw-phase; no layout animation anywhere. Reduce-motion (OS or in-app) renders every
beat instantly at final values. QualityTier low: reveals stay (they're two cheap properties), count-ups
and draw-ons render final state.

### 6.1 The reveal primitive — `StoryReveal(key)`

The Compose translation of framer-motion's `whileInView`: a LazyColumn composes an item only when it
scrolls near the viewport, so **animating on first composition IS the viewport-entry reveal**. Per beat:

- **Enter:** alpha 0→1 (effects spec) + translationY 24dp→0 (default spatial spec) — the fade+rise. ~350ms
  perceived. Same DNA as the built `StaggeredReveal`, minus the index delay.
- **Intra-beat stagger:** slots fire 40ms apart in reading order — kicker → figure (+40ms) → foot (+80ms).
  The sentence appears, *then* the number answers it: setup → punchline, mechanically enforced. Max 3
  staggered slots per beat (M3 guidance: small stagger groups or it reads as lag).
- **Once, ever.** A screen-level `rememberSaveable` set of revealed beat keys; scroll-back never replays
  (scrollytelling rule: reveals are page-turns, not fidgets), process-restore doesn't replay either.
  Act I (greeting/hero) keeps its existing index-staggered entrance on screen-open; `StoryReveal` governs
  everything below the fold.

### 6.2 The count-up

Applies **only** to duration/count figures marked in §4 (chapters, sits, long sit, reflex, ping-pong,
off-the-books, small hours, the share). Clock times, app names, and the hero (which already has the
odometer) never count.

- Value animates 0→N with the **effects** spec, 400ms (the share alone: 500ms — the one deliberate
  slow-down on the page), starting with the figure's stagger slot.
- Durations count in display units ("0m → 1h 40m" formatting live via the existing `humanBracket`);
  tabular Inter means zero horizontal jitter.
- Fires once per beat key (same seen-set), never on data refresh — live updates after reveal just swap
  text (the hero is the only live-ticking number on the page; two tickers = a casino).

### 6.3 The draw-ons

- **Rules:** each act/chapter hairline draws left→right, 250ms, draw-phase (already specced in the Living
  Statement; reused verbatim — the page ruling itself off).
- **The tape (beat 10):** 24 bars scale up from the baseline with a 12ms/bar cascade left→right (~290ms
  total wave + spring settle) — *the day drawing itself in order*, the motion literally restating the
  chronology. Busiest-hour bar lands last visually because it's tallest; its three stat cells fade in
  after the wave (+120ms).
- **The allocation tape (beat 20):** one 350ms 0→100% sweep, segments clipped by shared progress —
  a single printed stroke, not per-segment confetti.
- **The drain bar** (hero) stays as built.

### 6.4 Choreography per beat type (summary)

| Beat type | Choreography |
|---|---|
| Kicker-only (hinge, closer) | fade+rise, single slot; closer adds +200ms delay before entering — a beat of comedic silence |
| Standard beat | kicker → figure(+count-up) → foot, 40ms stagger |
| Chapter | Rule draws (250ms) → kicker → 44sp figure count-up → top-app foot; moments in its slot reveal as their own beats |
| Tape | kicker → bar cascade → stat cells |
| Card beats (hero, headliner) | whole card as one object: fade+rise only, no internal stagger (objects arrive assembled; text prints) |
| Receipts | existing rows + `PostingRow` for live posts only; no entry stagger per row (a receipt is read, not performed) |

Budget check: every animation ≤ 500ms, event-driven, alpha/translate/draw only; the app-wide single
ambient loop (the ledger pulse dot) is untouched; nothing here competes with it.

---

## 7. Conditional logic — the story guarantees

- **Any hour of day, the page reads complete.** Chapters render only once their window has started; the
  open chapter says "SO FAR"; unearned moments are absent, not empty. At 7am the story is: greeting, hero,
  hinge (thin-day variant), first open, morning-so-far, receipts, closer — short, honest, done.
- **Nothing fires twice.** First open before 5am absorbs the small-hours beat; the busiest-hour moment
  suppresses itself if that hour's figure already led its chapter's foot (same app, same window); pickups
  in the hero don't stop the sits beat (glance vs. narration, §1).
- **Thresholds recap:** small hours ≥ 10m · chapter light-register < 15m · break ≥ 45m · expensive hour
  ≥ 45m · sits ≥ 5 sessions · long sit ≥ 25m · reflex ≥ 15 or ≥ 30% of pickups · ping-pong > 10 ·
  home screen ≥ 15m (locked) · tape ≥ 2 nonzero hours · least-used ≥ 2 apps · categories ≥ 2.
- **Day-1 partial data:** hero already wears the `DAY 1 · PARTIAL` pill; no other beat mentions it.
- **No historical averages yet:** the one reserved slot (17b) is designed, labeled, and dormant.

---

## 8. Color — ink now, and where color would be *earned* (proposals only)

Everything new in this doc ships **ink-first** (TextHigh figures, TextMedium narration, TextFaint labels,
hairlines). The founder assigns color after seeing the structure. Three places color would be earned by
content, ranked, for that decision:

1. **Chapter figures in their own hour's circadian anchor.** MORNING's 44sp figure in the morning-gold
   anchor, EVENING's in golden-hour, NIGHT's in the deep teal/violet — the color wheel is already the
   app's clock, so each chapter *quoting its own hour* is content-driven color in the Spotify-home sense,
   not decoration. Text-level color only (all 24 anchors hold 4.5:1 on Base), no surfaces; chapters sit
   viewports apart from both colored cards.
2. **The share's 54sp percentage in the *current* accent** — the verdict stamped in "now" color, tying the
   page's biggest new number to the live clock the hero opened with.
3. **The closer's last word** ("on your phone") in the current accent — the wink signed in the day's ink.

If the founder takes none, the page still works: the two cards carry all the color, exactly one per act
half, never sharing a viewport.

---

## 9. Why it reads as a story (the design note)

- **It has a narrator.** Every beat opens in the first-person-adjacent voice of the accountant who likes
  you — the same voice as the greeting, so Act I flows into Act II without a register change. Dashboards
  have labels; this has *sentences*, and the sentences carry the connective tissue ("then", "meanwhile",
  "a word about 1 am", "and down at the bottom of the receipt").
- **It has time's arrow.** Act II is in strict clock order, moments filed under the chapter where they
  happened — the founder's "you started here, then went here, did this, then that" is the literal item
  order of the LazyColumn.
- **It has an arc.** Balance (what) → chronicle (when) → patterns (how) → statement (where) → wink. The
  two biggest numbers bookend it: 58sp *what you spent* at the top, 54sp *what it meant* near the end —
  setup and verdict.
- **It has rarity.** Conditional beats mean a binge-day story and a quiet-day story are different reads;
  Wrapped's core trick (only the impactful stats, personally selected) applied daily. The reader learns
  the page is *edited*, which is why they come back — something might have made the cut today.
- **It has comedic timing.** The sentence-then-number stagger is a joke structure; the closer's 200ms
  hesitation is a pause before the punchline; the reveals are page-turns that never replay. Motion is the
  pacing device, not the spectacle (Pudding's rule: restraint beats spectacle).
- **And it stays a document.** No new containers, no charts beyond the two tapes, everything ruled and
  tabular — the Living Statement language, now read aloud.

---

## 10. Implementation notes (for the build pass, not a spec change)

- One `LazyColumn`; beats = keyed items; `Arrangement.spacedBy` replaced with explicit per-beat top
  padding to realize the §3 rhythm (spacing varies by beat class).
- New designsystem primitives: `StoryReveal(key, slots…)` (generalizes `StaggeredReveal` with a
  screen-level seen-set via `rememberSaveable`), `CountUpText(target, format = humanBracket)` (effects
  spec, once-per-key), `TapeDraw` progress for the two tapes. All draw/layer-phase; ~3 small files.
- Existing components reused untouched: hero card, most-used card, least-used row, category cards, ledger
  rows + `PostingRow`, `SectionRule` (gains the draw-on), `DrainBar`, `Odometer`, greeting pool pattern
  (each beat's copy pool = same rotate-and-exclude mechanism, one `todayStoryCopy.kt`).
- Part-of-day, break, ping-pong, awake-share fields land in `TodayContent` per the in-flight data work;
  the small-hours figure derives from the existing hourly tape (hours 0–4) — no new query.

---

### Sources (research pass, 2026-07-04)

- Wrapped pacing & selection: [Figures & Figures — How Spotify Wrapped nails data storytelling](https://figuresandfigures.substack.com/p/how-spotify-wrapped-nails-data-storytelling), [StorySoft — Data storytelling: how Spotify Wrapped hooks the world](https://storysoft.io/data-storytelling-spotify-wrapped/), [The Brand Hopper — Spotify Wrapped case study](https://thebrandhopper.com/2025/06/10/a-case-study-on-spotify-wrapped-the-storytelling-phenomenon/), [Spotify Newsroom — How your Wrapped is made](https://newsroom.spotify.com/2025-12-03/how-your-wrapped-is-made/)
- Scrollytelling craft: [The Pudding — How to implement scrollytelling](https://pudding.cool/process/how-to-implement-scrollytelling/), [The Pudding — Responsive scrollytelling best practices](https://pudding.cool/process/responsive-scrollytelling/), [Maglr — Best scrollytelling examples](https://www.maglr.com/blog/best-scrollytelling-examples), [The City Journal — The art of scrollytelling](https://thecityjournal.net/innovation/technology-reflections-2022/the-art-of-scrollytelling/)
- Kind daily-summary narration: [Apple Developer — Behind the Design: Gentler Streak](https://developer.apple.com/news/?id=3m0ht22s), [Sketch — How Gentler Streak brings kindness to fitness](https://www.sketch.com/blog/gentler-streak/), [9to5Mac — Gentler Streak activity journal](https://9to5mac.com/2024/09/02/gentler-streak-update-turns-the-app-into-a-workout-journal/)
- Count-up/odometer practice: [KPI Studio — Odometer number animation](https://kpistudio.app/chart-types/odometer-animation), [CountUp.js](https://www.npmjs.com/package/countup.js)
- Compose & M3 Expressive motion: [Android Developers — Lazy lists](https://developer.android.com/develop/ui/compose/lists), [Material 3 — Motion: how it works](https://m3.material.io/styles/motion/overview/how-it-works), [Material 3 blog — M3 Expressive motion theming](https://m3.material.io/blog/m3-expressive-motion-theming), [MotionScheme API (Compose M3)](https://composables.com/docs/androidx.compose.material3/material3/interfaces/MotionScheme), [Kőrössy — Animating LazyList items](https://medium.com/@gregkorossy/animating-lazylist-items-in-jetpack-compose-6b40f94aaa1a)

*Nothing here modifies code, specs, or ADRs; it is a design direction for the Today story build. The two
flagged founder calls: (1) the headliner's move to Act IV, (2) the three earned-color candidates in §8.*
