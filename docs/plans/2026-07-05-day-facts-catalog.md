# The Day-Facts Catalog — "things you never realized about your own day"
*Research pass 2026-07-05. Input for the night statement's next depth build. Sources: population baselines (reviews.org 186 pickups/day; Amerisleep 38m bedtime scroll, 231h sleep/yr lost; screentox), peak-end rule (Kahneman via thedecisionlab/yukaichou), data-story arc (effectivedatastorytelling), + prior passes (Wrapped/Duolingo/Strava/Monzo pacing; OffScreen/StayFree stat sets; Gentler Streak narration; Opal gaps).*

## The wow-engine: four framings that make a fact land
1. **Annualize** — "today × 365": *"at today's pace, that's 62 full days of this year on this screen."* The single strongest "never thought about it" trigger.
2. **Densify** — rate per waking hour: *"4.7 pickups every waking hour — one every 13 minutes."*
3. **Self-compare** — your morning vs your evening, your top-2 vs the rest. No population shaming; Dryft compares you to you.
4. **Name the habit** — give a recurring behavior a noun (the doorman, the boomerang, the window-shoppers, the nightcap). Naming is what makes it *relatable* instead of data.

## TIER 1 — derivable NOW from events we already collect (build next)
| # | Fact | Example line | Wow |
|---|---|---|---|
| 1 | **The year projection** (spent × 365) | "at today's pace: 62 days of your year, on this glass" | ★★★ |
| 2 | **The doorman** — first app after unlock, share of unlocks | "7 of 10 unlocks went straight to WhatsApp — the doorman of your phone" | ★★★ |
| 3 | **The boomerang** — most-returned-to app (session-count leader ≠ time leader) | "you came back to WhatsApp 23 separate times today" | ★★★ |
| 4 | **Wake-to-first-touch** — sleep end → first unlock | "your day was 4 minutes old when the phone joined it" | ★★★ |
| 5 | **The nightcap** — last session before the sleep window + its length | "the day signed off with 34m of Instagram at 12:40 am" | ★★★ |
| 6 | **Pickup pulse** — avg gap between pickups (waking) + fastest re-pickup | "on average the phone waited 12 minutes; once, only 11 seconds" | ★★★ |
| 7 | **The two-app orbit** — top-2 share of screen time | "62% of your screen time lived in just two apps" | ★★ |
| 8 | **The window-shoppers** — apps opened for <1m total | "9 apps got under a minute — browsed, not bought" | ★★ |
| 9 | **Escalations** — quick checks that became 15m+ sits | "3 quick checks quietly became sittings" | ★★★ |
| 10 | **The untouchable hour** — quietest waking hour | "2–3 pm: the one hour the phone never won" | ★★ |
| 11 | **Loyalty streak** — longest run of consecutive same-app sessions | "5 sessions in a row, all Instagram" | ★★ |
| 12 | **Morning-half vs night-half split** | "after sunset you spent 2.1× your morning" | ★★ |
| 13 | **Longest screen streak** across apps (screen never off) | "1h 51m without the screen once going dark" | ★★ |
| 14 | **First waking hour composition** | "your first hour awake: 22m phone, 38m world" | ★★ |
| 15 | **Median sit** (vs the mean — the honesty stat) | "half your sits lasted under 47 seconds" | ★ |

## TIER 2 — needs day-over-day history (accumulating automatically; unlocks this week)
vs-yesterday delta · weekday personality ("your Tuesdays run heavy") · personal records ("longest break in 9 days" — gold Stamp material) · streaks ("3 evenings under 1h") · the weekly wrap's whole spine.

## TIER 3 — needs new collectors (decide later, each is an ADR)
**Notifications** (NotificationListenerService permission): "apps interrupted you 214 times; you answered 31" — the single biggest unlock we don't have, and the interruption→pickup causality ("19 pickups were summoned, 55 were reflex"). **Charging ritual** (battery intents): "plugged in at 11:20 pm, 1% panic at 6 pm". Both deferred — v1 ships on Tier 1+2.

## THE ORDER — where the story starts, peaks, and ends (research-locked)
Principles: a data story opens with a **hook** ("hmm moment"), builds through causality to the **aha peak**, then resolves to action/warmth. **Peak-end rule**: memory keeps the most intense beat + the final beat — so the biggest wow belongs ~75% deep, never first, and the ending must be warm. Wrapped's sequence does exactly this (opens personal-small, holds top-artist late, ends identity-warm).

**The night statement's refined arc:**
1. **HOOK (open personal-small, not big):** greeting → sealed hero → *wake-to-first-touch* ("your day was 4 minutes old when the phone joined it") — intimate, instantly relatable, unshowy.
2. **SPINE (chronology = causality):** first open → small hours → chapters with interleaved moments (expensive hour, best break) → the tape. *"Then… then… meanwhile"* is what makes it a story, not a report.
3. **RISE (patterns, escalating specificity):** doorman → boomerang → sittings → escalations → long sit (brand card) → reflex → ping-pong → orbit/window-shoppers.
4. **PEAK (the aha, ~75%):** the **verdict** (% of waking hours) immediately followed by the **year projection** — the two-punch: *"26% of your waking day… at this pace, 62 days of your year."* Biggest type, most air, slowest count-up.
5. **RESOLVE (the statement):** headliner → allocation → receipts (the calm, factual comedown).
6. **END WARM (peak-end):** the nightcap fact → the self-aware closer → "the books close at midnight." Never end on the peak number — end on the wink.

**Placement rules:** one fact per beat, ★★★ facts never adjacent (space the wows), conditional beats keep rarity ("something different made the cut today"), every fact self-explanatory in one sentence with its real names/numbers (locked founder rule).

---

# THE FORMS — how every piece of data gets shown (research pass 2, 2026-07-05)
*Method: the dataviz form heuristic ("the data's job picks the form; sometimes the right form is not a chart" — stat tile / hero figure / meter / emphasis / table), + unit-chart & pictogram research (Isotype: icons make numbers countable and memorable; waffle = percentages as a countable grid; radial fits daily cycles but linear beats radial on phones), + everything locked (type-as-hero, flat vivid, one idea per beat, count-ups, no rainbow).*

## The five laws of showing data on the statement
1. **The number is the picture, until counting beats reading.** Most beats stay hero figures (type-as-hero — already right per the heuristic). A *visual* earns its place only when it makes the quantity **felt**: countable units, a visible gap, a filled share.
2. **Units over abstractions.** Dots/ticks/cells (unit charts) over pies/donuts/gauges — "74 dots you can count" lands; "an arc at 41%" doesn't. This is the Isotype insight and it is exactly the wow the founder wants.
3. **Emphasis, not rainbow.** Every visual = ink/Elevated marks + ONE meaningful colour (the live accent, the hour's anchor, or the app's brand). Identity comes from labels and position, never from many hues. (Category tape is the one sanctioned multi-hue — identity is its job.)
4. **Linear beats radial on a phone.** The day is a strip, not a clock face (mobile guidance + our document language: tapes and rules, not dials).
5. **The reveal is part of the form.** Units fill in sequence on first view (dots popping in ~8ms stagger, strips sweeping) — the count-up generalized. Once-ever, reduce-motion = instant, draw-phase only.

## Beat → form (the complete statement)
| Beat | Form | The move |
|---|---|---|
| Hero / spent | **Hero figure** (as built) | biggest type; no chart — correct per heuristic |
| Drain / left today | **Meter bar** (as built) | single-ratio-vs-limit = meter |
| Chapters | **Hero figure on hour-tinted page** (as built) | type + colour IS the visual |
| Hour-by-hour | **Column tape with emphasis** (as built) | busiest bar in its hour's anchor, rest Elevated — the heuristic's emphasis form, already right |
| **The day-strip** (upgrade of off-phone + best-break + untouchable-hour context) | **24h tri-tone strip** midnight→midnight: screen (accent) · sleep (deep indigo) · offline (Elevated); the best break glows as the visible quiet span; the untouchable hour is the visible hole | one strip tells four facts spatially — "the shape of your day" |
| **Pickups / pickup pulse** | **The barcode**: one thin baseline across the card, a 2px tick per pickup at its real time | 74 real moments, positioned in time — dense morning clusters vs quiet gaps are *visible*; ownable signature form |
| **Reflex checks** | **Dot grid** (unit chart): one dot per pickup, quick-checks lit in accent | "31 of 74" as something you can literally count |
| **The doorman** | **Pictogram row**: 10 unlock glyphs, N tinted + the app's icon | "7 of 10 unlocks" as icons — Isotype, instantly read |
| **The verdict (% waking)** | **Waffle**: 10×10 grid of cells, N filled in the live accent, count-up fills them | the % becomes a countable surface — peak beat's picture |
| **The year projection** | **365-dot field**, N lit ("62 of 365 days") | the single most "never realized" visual in the app — a year you can see |
| **Escalations** | **Dumbbell** per escalation: small tick → long bar ("4m → 51m") | before→after = dumbbell (heuristic) |
| **Two-app orbit** | **Emphasis stacked bar**: top-2 segments in their brand hues, the rest one gray block | part-to-whole with the point highlighted |
| Boomerang / loyalty / streaks / median / wake-to-touch / nightcap / first-open | **Stat beats** (figure + icon + data sentence, as built) | the sentence is the chart; adding one would dilute |
| Categories / allocation | **Stacked tape + category cards** (as built) | correct part-to-whole; the one multi-hue |
| Sessions/sittings | **Stat + average**, optional tick-strip of sits by length with the median marked | only if it stays quiet |
| Transactions | **Table/list** (as built) | >7 entities = a table, never more colours |
| Morning-vs-night split | **Two-segment meter** (morning tone vs night tone) | tiny, mirrored, self-evident |

## Craft rules for the unit forms (Compose)
- All marks draw-phase (`Canvas`/`drawBehind`); dots ≥3dp with 2dp gaps; ticks 2×10dp; cells 8dp rounded 2dp; never more than ~400 marks per beat (365 is the ceiling case).
- Fill choreography: sequential fill following the count-up fraction (dots light left→right/top→bottom); the barcode sweeps midnight→now; once-ever per beat key.
- Every visual keeps its **data sentence** beneath — the visual makes it felt, the sentence makes it understood (founder's comprehension rule).
- Labels/values always in text tokens (TextHigh/Medium/Faint), never in the mark colour; colour never carries meaning alone (a lit dot always has the sentence naming the count).
- No pies, no donuts, no gauges, no dual axes, no radial clocks, no rainbow. (Anti-patterns list honoured.)

## The signature five (build order, wow-per-effort)
1. **365-dot year field** (the projection's picture) 2. **The barcode of pickups** 3. **The verdict waffle** 4. **The doorman pictogram row** 5. **The day-strip**. These five + the existing type-led beats make the statement visually unmistakable — countable, personal, and impossible to confuse with any dashboard.

---

# THE CARD GRAMMAR (research pass 3) + THE STATEMENT BLUEPRINT (the synthesis)

## The card grammar — one card, one realization
Card research (Eleken/UX Collective/Mobbin/Figr): a card is a self-contained unit for ONE concept/decision; hierarchy by size/weight/position (never decoding); minimal text, scannable in a glance; extra detail behind tap-disclosure; visual weight matches importance. Combined with our locked rules (cards for everything · one idea per beat · data sentences · prominent captions · colour earned by content):

**Every statement card = five slots, top→bottom (any slot may be absent, order never changes):**
1. **LABEL** — 13sp tracked caps, `TextFaint` (or ink-faint on coloured cards): *names the fact* ("THE DOORMAN", "BEST BREAK").
2. **FIGURE** — the one number, Inter tabular; size = story rank (peak 54–58sp · chapter 44sp · moment 34sp). Count-up once-ever.
3. **VISUAL** — only where counting beats reading (the signature five + dumbbells + emphasis bar); fills in sequence on reveal; one meaningful colour.
4. **SENTENCE** — the data sentence (real names + numbers, Grotesk `titleMedium`, `TextHigh` .92): *makes it understood*.
5. **FOOT** — app icon + secondary figure, or tap-disclosure (category-card precedent) for the "show me more" tail.

**What a card never holds:** a second fact, a second visual, population comparisons, judgment words, more than one accent colour, anything the sentence doesn't explain.

**Colour assignment (all locked precedents, unified):** surface colour only when the content IS the colour — chapter pages (their hour), long-sit/most-used (the app's brand), teaser (11 PM violet), verdict figure + closer tail (live accent), best-break figure + stamp (gold = records). Everything else `Card`/`#090A0E` ink with ONE tinted mark in its visual. Coloured surfaces never adjacent.

## THE STATEMENT BLUEPRINT — final order × fact × form × card (the build spec)
| # | Beat | Form + card treatment |
|---|---|---|
| — | **ACT I · THE HOOK** | |
| 1 | Night greeting | narration, no card |
| 2 | Sealed hero ("prepared for {name}", gold stamp) | hero figure card (built) |
| 3 | **Wake-to-first-touch** ← the hook | stat card, small + intimate; clock figure |
| 4 | Hinge narration | bare Grotesk line |
| — | **ACT II · THE CHRONICLE** (plate: first-open hour colour) | |
| 5 | First open | stat card, hour-tinted clock + app icon (built) |
| 6 | Small hours (cond) | stamp card |
| 7–10 | Chapters (Morning→Night) as hour-tinted **pages**, with **expensive hour** + **escalation dumbbells** interleaved after their chapter | pages (built) + stamps + dumbbell rows |
| 11 | **The day-strip** (absorbs off-phone card at night; best break = the lit quiet span, gold; untouchable hour = the hole) | 24h tri-tone strip card + sentence |
| 12 | Hour-by-hour tape (emphasis bar in its hour's anchor) | column tape card (built) |
| — | **ACT III · THE PATTERNS** (plate: busiest-hour colour) | |
| 13 | **The doorman** | pictogram-row card (10 unlock glyphs + app icon) |
| 14 | **The boomerang** | stat card + app icon |
| 15 | Sittings + median sit | stat card ("74 sits · half under 47s") |
| 16 | **The barcode** (pickup pulse + fastest re-pickup) | tick-per-pickup strip card |
| 17 | The long sit | brand-colour card (built) |
| 18 | Reflex checks | **dot-grid card** (quick-checks lit) |
| 19 | Ping-pong (cond) | stamp card |
| 20 | Two-app orbit + window-shoppers | emphasis-bar card + tail sentence |
| — | **THE PEAK (~75%)** | |
| 21 | **The verdict** — % of waking hours | **waffle card**, accent fill, 54sp, slow count |
| 22 | **The year projection** | **365-dot field card**, biggest air on the page |
| — | **ACT IV · THE STATEMENT** (plate: live accent) | |
| 23 | Headliner ("Every day has a headliner.") + most-used card | narration + brand card (built) |
| 24 | The other end (least-used) | card (built) |
| 25 | Allocation narration + category cards (tap-expand) | built |
| 26 | Receipts (top-5 + see-all + misc) | table card (built) |
| — | **THE WARM END** | |
| 27 | **The nightcap** | stat card, soft ("the day signed off with 34m of Instagram") |
| 28 | Closer (accent tail) + "the books close at midnight" foot | built |
*Star facts (#3, 13, 16, 21, 22) never adjacent — spacing enforced by the acts. Morning-vs-night split, loyalty streak, first-hour composition, longest screen streak = rotating bench: at most ONE joins Act III per night (rarity keeps the edit fresh).*
