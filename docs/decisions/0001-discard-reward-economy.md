# ADR-0001: Discard the reward-economy engine; single Rift ledger
Status: Accepted (2026-06-29)

## Context
The original idea doc layered a reward economy on the 86,400-Rifts model: Savings Rifts, Dividends, per-app reward points, borrow-from-tomorrow, and a 3-layer override.

## Decision
Remove the entire reward economy. v1 uses a **single Rift ledger**: Rifts = seconds, 86,400/day, the live balance counts down to midnight; no second currency, no savings, no overrides.

## Rationale
The economy was internally contradictory: a Rift is a second of *today*, so it cannot be hoarded ("Savings"), carried, or borrowed across days. One currency cannot be both "expires nightly" and "accumulates." These contradictions produced the fallacies the user flagged.

## Rejected alternatives
- Per-app reward points — paid users to use "bad" apps and double-counted with the baseline.
- Rolling-baseline scoring — death-spiral (reward shrinks as you improve) and gameable both ways.
- Borrow-from-tomorrow — breaks the invariant "balance = seconds left in the day."

## Consequences
v1 currency is trivial and consistent. Any future reward token (v2/v3) must be a clearly separate, persistent currency — never conflated with Rifts.
