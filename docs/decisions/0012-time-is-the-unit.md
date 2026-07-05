# ADR-0012: Time is the unit — retire "Rifts" as the currency
Status: Accepted (2026-07-02)
Supersedes the Rifts model in **product-spec §2** (and the "86,400 Rifts/day = one per second" framing in `CLAUDE.md`, the archived vision doc, and design-spec §4/§13's currency references).

## Context
Dryft's core reframe was a proprietary currency: **1 Rift = 1 second, 86,400 granted per day**, spent on "merchants", with a live balance counting down to midnight (product-spec §2). In real use during P3 (founder testing on device), the reframe **did not land where it mattered most — the balance countdown**: a giant number ticking down every second reads as an abstract figure, and the eye goes straight to the human bracket ("8h left") underneath. "43,000 Rifts" means nothing until you convert it to time in your head. Making the number *static* (a considered alternative) freezes the abstraction but doesn't make it concrete — you still read the time.

Tellingly, the spec **already half-knew this**: §9 (widgets) says *"Lead with time SPENT and WHERE — not time left; the clock already shows time remaining, so a countdown doesn't earn a slot."* The Today hero was the one surface contradicting that better instinct.

The founder (who built the metaphor) reads time, not Rifts. If the most-invested person doesn't internalize the currency, users with none won't either.

## Decision
**Denominate everything in TIME — hours & minutes.** Retire "Rifts"/seconds as the unit and the per-second live countdown.

**Keep the entire banking-statement metaphor** — merchants, transactions, the nightly statement, "spent", biggest purchase, holdings, dry wit, awareness-without-guilt. All of it works *better* in time: *"you spent 2h 41m at YouTube today"* is an expense anyone feels instantly. **A bank for your time, denominated in time itself** — universal, zero-explanation, still fully differentiated from a screen-time bar chart.

- **Today's hero leads with the day's SPEND (in time)**, not a remaining countdown. "Time left" may appear as a calm secondary (static, updates on open), never as a ticking headline.
- The **"86,400 / 24 hours" idea survives only as an optional onboarding reveal** ("your day is 24 hours — where do they go?"), not the everyday unit.
- The **dual-display law collapses** to just time (no more "5,420 Rifts · 1h 30m" — just "1h 30m").

## Consequences
- **product-spec §2** (Rifts model) is superseded; §5.1 hero leads with spent-time; §6 merchant/holdings values are time; §9 is already aligned; §13's "currency symbol/Rift glyph" is no longer a currency mark (the Dryft glyph remains a brand mark only).
- **Onboarding simplifies** — no "what's a Rift?" step.
- **Removes the per-second live-drain machinery** (odometer countdown, 1s ticker, `remainingSeconds` stream) — which also retires a whole class of the earlier flash/perf issues.
- **Copy:** "Rifts" leaves the UI; "spent / transactions / statement / merchants / holdings" stay.
- **Motion:** the odometer digit-roll is no longer the heartbeat; time figures update on open/refresh, not per second.

## Rejected alternatives
- **Keep Rifts but make the balance static + more money-styled** — freezes the abstraction without making it concrete; the founder would still read the time.
- **Time-first, Rifts as subtle flavour** — still ships a unit nobody reads; the friction (a proprietary second-currency) with none of the payoff.
