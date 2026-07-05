# ADR-0013: The nightly seal in P3, the statement lifecycle, and the wrap architecture
Status: Accepted (2026-07-04)
Builds on design-spec §3/§4 (the seal was always the plan — this decides *when built* and *the exact lifecycle*). Design detail: `docs/design-direction-2026-07-seal.md`.

## Context
Today had become an all-day narrated story ("The Day, Narrated"). Read at 2 PM it was permanently half-written (chapters "so far", unearned beats) and never an event. The founder decided the story should *arrive*, Wrapped-style — and defined the full lifecycle.

## Decision
1. **Two registers on one Today (the seal, pulled forward from P5 into P3):**
   - **Day mode** — the lean teller window: greeting, live hero, most-used, least-used, off-phone, home-screen (≥15m), transactions, and a **teaser** (unpressed gold stamp: "TONIGHT AT 11", countdown labels from 21:00).
   - **The seal ritual at 23:00** — once per day (persisted `lastSealDay`): the page rules off, the hero drains from the live circadian colour to document neutral, the ghost date watermarks in, the **gold stamp lands** (spring + heavy haptic), the label becomes THE DAY'S STATEMENT. Tap skips; reduce-motion = crossfade + haptic.
   - **Night mode** — the full narrated statement: sealed hero (neutral + gold stamp), the story acts with **full-bleed flat circadian act plates** (each quoting the hour it narrates: first-open hour / busiest hour / the live night accent), ghost numerals with capped parallax (≤0.25, layer-phase), the most-used card held back as the Act-IV **headliner**, wider air (~one beat per viewport).
2. **Statement lifecycle (founder-defined):** teaser all day → reveal at 23:00 → statement live in place, **late entries still post until midnight** ("books close · midnight") → after 00:00 it becomes **yesterday's statement, available for ~24h**, and Today returns to day mode with the teaser. Yesterday's statement is always reachable from home while available.
3. **Wraps architecture:** the nightly statement IS "today's wrap" (in-place, scrolling). **Weekly/monthly (later yearly) wraps live in the Story tab** and are **Spotify-style full-screen, card-by-card tap-through** experiences (the one place the pager pattern is used), with an **entry point surfaced on the home screen** when a wrap is ready. (P6 builds them; the seal establishes the register.)

## Rationale
Scarcity + anticipation is what makes Wrapped an event (research: Growth.Design, Spotify Design, Monzo). A story that arrives nightly closes the loop the spec always wanted ("the nightly reveal IS the home transforming"). Splitting registers also resolves the calm-base vs story-register tension (§1.2) structurally: day = calm, night = story, the seal = the doorway. Research bonus: Wrapped 2025's celebrated redesign moved to flat vivid solids — the founder's no-gradients/no-muted vetoes are current best practice.

## Consequences
- P5 shrinks (its seal work is done here); P5 keeps Spender/Day Types + statement *content* depth; P6 gets the Spotify-style wrap pager + home entry + Story shelf.
- Reveal time fixed at 23:00 in v1; Profile setting (21:00–23:30) later.
- **v1 gaps, tracked:** yesterday's-statement access (row + `statement/yesterday` view) not yet built; the small-hours window (00:00–04:00 showing yesterday's statement by default) recommended by the seal design but deferred; wrap pager is P6.

## Rejected alternatives
- Always-available full story (a report, not a gift; half-written all day).
- Tap-through pager for the nightly statement (a statement is read at the reader's pace; the pager register is reserved for weekly/monthly wraps).
- Midnight reveal (23:00 keeps the ritual inside the evening; midnight is the ledger's close, not the reader's).
