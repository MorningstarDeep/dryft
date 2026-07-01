# ADR-0008: Merchants — neutral trend + time-series graphs (green=good solved)
Status: Accepted (2026-06-30)

## Context
Stock-style "up/down" coloring is moralized (green=good), but spending more on Instagram is "up" yet not "good"; red/green is also colorblind-hostile and culturally ambiguous.

## Decision
**No green-up / red-down anywhere.**
- List trend = a single **neutral** accent + arrow + "% vs your average" (direction only; the user assigns meaning).
- Per-app detail = a **neutral time-series graph** — Today = a big number; Week = a line (default); toggle to day-wise bars.
- App cards carry a **brand hue** (identity only, strictly separate from trend signaling).

## Rationale
A time-series of your *own* usage has no inherent good/bad, so the graph carries the meaning and the green=good trap dissolves entirely. Pairing direction with arrows + labels (not color alone) is the data-viz best practice for "up isn't always good."

## Rejected alternatives
- Green/red P&L coloring (moralizes; colorblind-hostile).
- An "Overvalued" judgment badge (parked as a v2 / opt-in idea).

## Consequences
Brand-hue card tints must stay strictly separate from trend signaling, so green=good can never sneak back in.
