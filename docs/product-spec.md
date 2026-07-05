# DRYFT — v1 Product Spec (Awareness)
### Version 2.0 · June 29, 2026
*Confidential & Proprietary*

> *Your time is drifting. Now you can see it.*

This document supersedes the engine described in the original vision doc (archived at `archive/original-vision-doc.md`). The contradictory economy (Savings as hoarded seconds, per-app reward points, borrow-from-tomorrow, baseline scoring) is **removed** and replaced by the simpler, internally-consistent model below.

---

## 1. What v1 is

Dryft reframes phone usage as money: every day you get **86,400 Rifts** (one per second) and Dryft shows you where they went. v1 is the **awareness layer only** — a beautiful, automatic mirror of your day, with a nightly reveal you actually want to read.

**The core bet:** the money reframe changes awareness without any productivity scoring, guilt, or "good app / bad app" judgment. There is no way to *lose*.

### Phasing
| Phase | Theme | Adds |
|---|---|---|
| **v1** | Awareness | Automatic whole-day tracking + nightly reveal (this doc) |
| **v2** | Control | Blocking / responsibility tools for overuse |
| **v3** | Productivity | Planner, task scheduling, and the 0–100 Intentionality (anti-drift) score |

The Intentionality score and any user-entered tasks live in **v3** — they require "claimed" time, which v1/v2 don't have. So **v1 and v2 carry no moral score at all.**

### Platform & tracking reality
- **v1 = Android only.** `UsageStatsManager` gives true per-second, per-app foreground data — the full vision (live drain, exact transactions, quick-checks, background "Listening", benchmarking).
- **v2 onward = Android + iOS.** iOS uses Apple's Screen Time API (FamilyControls / DeviceActivity / ManagedSettings).
  - **Tracking via the threshold-reconstruction technique:** register fine-grained `DeviceActivity` thresholds (top apps/categories, ~1–5 min) and count `eventDidReachThreshold` callbacks in the **`DeviceActivityMonitor`** extension, which shares an App Group with the app — so the estimate **is** usable and exportable. Enables transactions, wraps, and benchmarking at **minute-level** resolution. (The `DeviceActivityReport` extension is fully sandboxed — display-only, no export.)
  - **Coarser / dropped on iOS:** per-second precision (→ ~1 min), quick-checks (<15s), background "Listening", the smooth live-drain (→ periodic updates), and a cap on monitored apps (track top-N + categories).
  - **Blocking (ManagedSettings shields) is first-class on iOS** — arguably better than Android.
  - **Do not use VPN-based tracking** (Apple's 2019 crackdown; App-Store rejection risk).
- **iOS build gate:** start iOS only after v1 (Android) clears **~$1,000 revenue** — it self-funds the iOS build and the FamilyControls entitlement review. Note: Spotify-style "Wrapped" is first-party self-tracking and is **not** a model for cross-app tracking.

---

## 2. The core model

> **⚠ SUPERSEDED 2026-07-02 — ADR-0012: "Rifts"/seconds retired; TIME is the unit.** Everything below that says "Rift" or "second" now reads in **time (hours & minutes)**. The banking metaphor — merchants, transactions, statement, "spent", holdings, biggest purchase, dry wit — is **unchanged**; only the *unit* changed (a bank for your time, denominated in time). The live **per-second countdown is dropped**: Today leads with the day's **spend in time**, and "time left" is a calm, non-ticking secondary. The **dual-display law collapses to just time** (e.g. "1h 30m", no "· 5,420 Rifts"). "86,400 seconds / 24 hours" survives only as an optional onboarding reveal. Read the rest of this doc with "Rifts → time" substituted throughout.

### Rifts *(retired — see banner; kept for history)*
- **1 Rift = 1 second.** A normal day = **86,400 Rifts**, granted at local midnight.
- The **live balance counts down to midnight** — it is the part of today that hasn't happened yet, not a budget you protect.
- **One ledger. No Savings, no second currency, no carry-forward, no overrides.** (All of that was the removed economy.)
- **Dual display (law):** always lead with the Rift value, always show the human time bracket beside it (e.g. *5,420 Rifts · 1h 30m*), and never make the user do the math.
- Currency symbol: parked, decided with visual identity. Name: **Rifts** (provisional).

### How a day is partitioned — four sources, resolved per second by precedence
For every second, ask in order and stop at the first match:

1. **Phone in active (foreground, screen-on) use?** → that **app**.
2. *(v3 only — task window)* → the task's category.
3. **Inside the user's declared sleep window?** → **Sleep**. *(Phone use here still wins at step 1 — you're awake.)*
4. **None of the above** → **Offline**.

Every second lands in exactly one bucket, so **the day always sums to the day's length.** Sleep is an optional single onboarding setting (a window, e.g. 11 PM–7 AM); if unset, that time simply falls to Offline.

### Two aggregation layers (they do **not** sum together)
- **Layer 1 — Day allocation** (the 86,400 partition): apps + Sleep + Offline. Always sums to the day.
- **Layer 2 — Merchant tally** (cross-cutting): per-app usage stats, including background activity. Used for merchant pages and trends.

Background activity is **Layer 2 only** — it never debits the day. The UI must never present the two layers as if they add up.

---

## 3. What counts as usage

### Foreground (spends Rifts)
An app spends Rifts **only** while it is in the foreground with the screen on. This is the only thing that debits the 86,400.

### Background (metadata, non-spending)
Background audio, navigation, and similar are tracked separately and shown on the merchant page with an **app-type-aware label**, never debiting the day:
- Music / podcasts → **"Listening"**
- Navigation → **"On the road"**
- Video → **"Playing"**
- Unknown background → **"Active in background"** (fallback)

Example merchant line: *"Spotify — 34m on screen · 2h 14m listening."*
*(Build note: background labels derive from Android media/audio-focus + foreground-service signals — reliable for major apps, occasionally blank for obscure ones.)*

### Primitives
- **Pickup (unlock)** = screen-on → screen-off. Counts "unlocks/pickups today."
- **App session** = continuous foreground time on one app, with a **~45s grace gap**: leaving and returning within the gap continues the same session; a longer gap starts a new one. Enables honest "started as 4m, became 51m" stats.
- **Quick check** ("the itch") = a pickup with screen-on time under ~10–15s (unlock → glance → lock). A first-class, shareable stat, with a per-app cut on merchant pages. Final label tunable (reflex / phantom / anxiety check).
- **Longest session**, **first/last app of the day**, **session count** all derive from the above.

### Launcher / system UI
The home screen and system UI are **not merchants**. Their on-screen time is folded into a minor **"System"** line, kept out of the merchant transaction list.

---

## 4. Categories

Apps are auto-categorized from a bundled mapping of popular apps; unknown apps fall back to their Play Store category. **The user can recategorize any app at any time** — recategorization is never a required setup step.

Categories: **Entertainment · Social · Communication · Learning · Productivity · Finance · Health · Navigation · Shopping · Gaming · News · Utilities**, plus the system buckets **Sleep** and **Offline**.

*(Social is split out from Entertainment so the "Social Bird" archetype and "Doomscroll Day" can key off it cleanly; Gaming and News are added to support their archetypes.)*

Tasks/activities (v3) feed the same category system, so "Learning" will eventually unify the Kindle app and a logged book.

---

## 5. App structure (v1)

Four sections. Banking-style language throughout (see §10).

### 5.1 Wallet (home)
Live draining balance + time bracket, and today's transactions as a bank-style list (top merchants, plus **Sleep** and **Offline** as the biggest holdings). At-a-glance footer: biggest purchase, longest session, pickups, quick checks. No charts on the home screen.

### 5.2 Transactions & Merchants
- **Transactions:** every session as a timestamped line, groupable by category.
- **Merchant page (per app):** total this period (with time bracket), daily average, **trend vs your own past** (neutral direction arrow — see below), longest session, session count, quick-check count, first/last open today, background metadata, category (editable), and a **"Recurring"** flag for apps opened every day.

> **Trend semantics (resolves the green=good trap):** in v1 a merchant arrow shows **only direction vs your own average** (more / less than usual). It is **not** color-coded good/bad — no app is "bad." Up on Sleep and up on Instagram look identical; the user assigns the meaning.

*(Deferred to design: whether merchant pages adopt a Groww-style graph/holdings treatment. Content is fixed here; visual metaphor is an open design item — see §12.)*

### 5.3 Statements (the nightly reveal — the core loop)
The single most important surface. See §6.

### 5.4 Insights
Weekly cards of surprising **self-patterns**, each readable in <5s, derived only from the user's own data:
- *"Your Instagram doubles after 10 PM."*
- *"Fridays cost twice what Mondays do."*
- *"Your average pickup lasts 9 minutes."*

### 5.5 Profile / Identity
Lifetime stats, personal records, current Spender Type, and Spender-Type history. See §7.

---

## 6. The Nightly Reveal

Fires at a user-set time (default **11 PM**). Reads in ~10 seconds. Voice: **dry wit** (§10).

1. **Headline / Day Type** — today in one line, often the witty Day Type (§7): *"🍿 Movie Day. 6h 12m on your phone — Netflix took most of it."*
2. **Where it went** — short transaction list + **Sleep and Offline as the biggest holdings** (full day accounted).
3. **Rotating spotlight** — one surprising stat that **changes nightly** so it never goes stale: biggest purchase · longest session · pickups · quick checks · "started as 4m, became 51m" · a background-listening note · first/last app. The app picks the most interesting one for that day.
4. **You vs you** — the self-referential trend (v1's stand-in for a score): *"1,800 Rifts under your daily average — your calmest day this week."* Never judges an app.
5. **Share** — one tap → an Instagram-Story-sized card (watermarked on Free; clean on Pro).

**Day 1** is a partial day, clearly labeled; income = seconds remaining from install. First full reveal lands that night, as promised in onboarding.

Weekly recap follows the same structure over a 7-day window (story-style; visual treatment deferred).

---

## 7. Identity (two layers)

**Persistent — Spender Type** (who you are): one shareable archetype assigned after **~7 days** of data, **evolving** as behavior changes. The "tag a Night Trader" acquisition engine.

Archetypes come from **two families**, and the app picks whichever signal you deviate **most** from the norm on as your **primary** type; the other family supplies an optional **secondary trait** (so a card can read *"Binge-Watcher · Night Owl"*).

*Behavioral* (how / when you use):
| Type | Trigger |
|---|---|
| Night Trader | majority of spend after 10 PM |
| Early Bird | majority before noon |
| Minimalist | low total daily phone spend |
| Impulse Buyer | long average sessions |
| The Itch | very high quick-check count |
| Loyal Investor | same few merchants every day |
| Diversified | no single merchant dominates |

*Category* (what you use most — derived from your top category/merchant):
| Type | Dominant category |
|---|---|
| The Binge-Watcher | Entertainment / video (YouTube, Netflix, Hotstar) |
| Social Bird | Social (Instagram, X, Facebook) |
| The Audiophile | Music / podcasts (heavy background listening) |
| The Connector | Communication (WhatsApp, Telegram, calls) |
| The Scholar | Learning |
| The Operator | Productivity |
| The Window-Shopper | Shopping |
| The Broker | Finance |
| The Nomad | Navigation |
| The Grinder | Gaming |
| Headline Junkie | News |

Names are illustrative and tunable with the rest of the copy; the selection logic (most-distinctive signal → primary, other family → secondary) is the fixed part.

**Daily — Day Type** (what today was): a witty, content-aware label computed each night from the day's category mix — *Movie Day 🍿 · Doomscroll Day · Soundtrack Day · Touched-Grass Day*. Doubles as the reveal headline.

**App of the Day:** when one merchant dominates → *"Today belonged to WhatsApp."*

---

## 8. Widgets (v1)

| Widget | Size | Content |
|---|---|---|
| **Balance** (default) | 2×2 | Live draining balance, countdown, thin drain bar |
| **Lock-screen line** | banner | `DRYFT · 43,280 Rifts · ████░░░░` — one glance, every unlock (Android 13+) |
| **Today's top 3** | 4×2 | Top 3 transactions so far + balance |
| **Day Type** | 2×2 | Today's Day Type + headline stat |

Refresh every 15 min (Android limit). Tap → relevant screen. Auto dark/light. **Free** gets Balance + Lock-screen; **Pro** gets all four.

---

## 9. Notifications (v1)

User-controlled, configured **after the first reveal** (not during onboarding), always editable. Dry-wit, never shaming, never spammy.

| Notification | Trigger | Default |
|---|---|---|
| Daily reveal ready | user-set reveal time | On |
| Long-session receipt | a single session passes a threshold (e.g. 30m) | Opt-in |
| Balance warning | balance drops below a set % of the day (e.g. 25%) | Opt-in |
| Weekly recap ready | Sunday night | On |

No late-night-tax / quest / dividend notifications — those belong to the removed economy / later phases.

---

## 10. Voice & language

**Voice: dry wit / knowing friend.** Factual and accurate; occasional understated personality that lands the punch the numbers set up. Never meme-y, never shaming. The data carries the weight; the voice adds the smile.

**Banking language system (the product's soul - every word in the app passes through this):**

| Never say | Always say |
|---|---|
| Screen time | Expenses |
| Apps | Merchants |
| Usage | Transactions |
| Summary | Statement |
| Habit | Recurring |
| Good usage | Investment |
| Used Instagram | Spent on Instagram |
| App blocked | Merchant frozen *(v2)* |

Keep the spell: never "usage", never "productive", never guilt. The moment a user reads "usage" instead of "expense", the metaphor breaks.

---

## 11. Monetization (v1)

| Tier | Price | Gets |
|---|---|---|
| **Free** | ₹0 | The full awareness + viral loop: live wallet, nightly reveal, Day/Spender Types, merchant pages, Insights, **Weekly + Monthly + Yearly Wrap and the Financial Obituary**, **watermarked** shareable cards, Balance + Lock-screen widgets, benchmarking (% only) |
| **Pro** | ~₹999/yr | Depth + polish only: **clean (no-watermark)** cards, full history & past-year archive, all widgets, full Spender-Type history, full benchmarking **percentile** |

The whole loop is free so the viral engine isn't throttled — **free users spreading watermarked cards is the growth channel.** Pricing for v2 (Control) and v3 (Productivity) tiers decided when those ship.

---

## 12. Edge-case ruleset (v1)

| Case | Rule |
|---|---|
| **Time zone / DST / travel** | Day = device-local calendar day; reset at local midnight. A DST/travel day has its real length — we grant the **actual seconds** that day (e.g. ~90,000 or ~82,800), and never claim "exactly 86,400" on those days. Honesty over a round number. |
| **Session across midnight** | Split at midnight across both days' ledgers. |
| **First day** | Partial day, labeled; income = seconds from install to midnight. |
| **Multiple devices** | v1 is single Android device. Time on other devices is invisible → counts as Offline. Known limitation; resolved in later cross-device phases. |
| **Sleep window vs reality** | The declared window is an approximation; phone use during it always wins (you're awake). Manual adjustment available. Naps / shift work tolerated as imperfect in v1. |
| **App uninstalled** | Historical data retained on a tombstoned merchant page; no longer accrues. |
| **Background audio during sleep** | Screen off + inside the sleep window = the second stays **Sleep** (background audio never breaks sleep; only foreground/screen-on does). The media app still gets non-spending **"Listening"** metadata, optionally surfaced as a witty *"fell asleep to music — 47m"* stat. If the phone is picked up (foreground) mid-window, that slice breaks off as app time and the rest stays Sleep. |
| **Quick-check / session thresholds** | ~10–15s quick check, ~45s session grace gap — both tunable knobs, not hard-coded truths. |

---

## 13. What v1 is NOT
- Not a productivity app (no "productive," no score).
- Not a shaming app (no red alerts, no guilt; dry wit, never cruel).
- Not a blocker (that's v2).
- Not a planner (that's v3).
- Not a social network - community is **anonymous, aggregated, and opt-in only**; no feeds, no follows, no profiles.
- Not a real-money product.

---

## 14. Success metrics
- Users describe time in financial language unprompted ("spent," not "used") — the core hypothesis.
- D7 retention > 40%.
- Shareable cards shared per active user.
- Nightly-reveal open rate.

---

## 15. Deferred / open items
- **Visual design language** — entire UI look, including whether merchant pages go Groww-style (graphs/holdings) or stay banking-list. Content is fixed; visual metaphor is open.
- **Currency symbol** — with visual identity.
- **Final word for "quick check."**
- **v2/v3 pricing.**
- **Intentionality score, tasks/planner** — designed in v3.

---

## 16. Carried from the vision doc (v1 additions)

Features from the original idea doc that run on tracking data alone and strengthen v1 without reviving the removed economy.

### 16.1 Shareable card catalog
Auto-generated from statements; watermarked on Free, clean on Pro:
- **Biggest Purchase** - top merchant + Rifts + bracket
- **Most / Least Expensive Day** - of the week or month
- **Longest Scroll** - longest single session
- **Monthly Spend** - "47 hours on Instagram this month"
- **Spender Type / Day Type** - your identity
- **App of the Day**
- **What You Could've Done** - reframes the biggest expense into human alternatives ("= 2 novels, or a flight to Dubai")
- **Community Rank** (opt-in only) - "less than 73% of users on Instagram"

### 16.2 Longer statements
- **Monthly Wrap** - Wrapped-style swipeable recap. **Free** (this is the growth engine; do not paywall it).
- **Yearly Wrap** - the signature year-in-review. **Free.** Pure tracking data, no economy.
- **Financial Obituary** (yearly, opt-in) - the dark-comedy honest accounting ("89 days you'll never get back"). **Free.** Dry-wit, honest-not-cruel; the "never shame" rule means honest, not mean. Highest viral potential in the product.

> **Monetization principle:** never gate the *emotional/shareable moment* (wraps, obituary, cards exist for everyone). Pro sells *removing the watermark, depth, history, and power-user surfaces* - vanity and utility, not the feeling.

### 16.3 Onboarding - 6 screens, ~60s, pure anticipation
1. **Hook** - "Every day you receive 86,400 Rifts. You've never counted them. Until now."
2. **Reframe** - you track every rupee you spend, but never the one thing worth more than money.
3. **Concept** - every second is a transaction, every app a merchant, every night a statement.
4. **Permission** - UsageStats grant + privacy: local-first by default.
5. **Community opt-in** - one clear toggle: compare anonymously to other users? (only anonymized aggregates ever leave the device).
6. **The wait** - live wallet already counting down; "your first statement arrives tonight."

### 16.4 Community - opt-in, hybrid privacy
- **Privacy model:** local-first by default - no account, nothing leaves the device. Community is an **explicit opt-in** surfaced at onboarding (screen 5). Opting in sends only **anonymized, aggregated** stats - never raw transactions, never identity-linked per-app detail. A prominent opt-in keeps the benchmark pool large enough to be meaningful.
- **Anonymous Benchmarking** - "you spent less than 73% of users on Social this month." Free sees the %, Pro sees full percentile rank.
- **The Black Market** - weekly anonymous confessional: pick your guiltiest merchant; results shown as aggregates ("Instagram - 67% of users this week"). Removes shame by showing everyone overspends on the same things - community with no social graph.

---

*DRYFT — v1 Product Spec v2.0 — June 29, 2026*
*Your time is drifting. Now you can see it.*
