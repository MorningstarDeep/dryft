# ADR-0004: Data model — apps + Sleep + Offline, per-second precedence, two layers
Status: Accepted (2026-06-29)

## Context
The 86,400 model requires every second to land somewhere, including non-phone time.

## Decision
Resolve each second by **precedence**: (1) scheduled task window [v3] → task; (2) phone foreground active → app; (3) declared sleep window → Sleep; (4) else → Offline. Foreground screen-on **spends** Rifts; background audio/nav is **non-spending metadata** ("Listening" / "On the road").

**Two aggregation layers that do NOT sum:** Layer 1 = day-allocation (sums to the day); Layer 2 = merchant tally (cross-cutting per-app usage incl. background). Sessions use a ~45s grace gap; pickups and quick-checks (<~10–15s) are first-class.

## Rationale
User-declared sleep removes fragile sleep-detection. Tasks (v3) own their window even with phone glances (preserving intentional blocks), while the merchant tally still records the app. Two layers answer two different questions: "where did my day go?" vs "how much do I use each app?".

## Rejected alternatives
- Phone-only tracking (loses the whole-day money metaphor — "a nicer screen-time app").
- Single "Offline" bucket (a grey blob; thin story).
- Automatic sleep detection (fragile heuristic).

## Consequences
The UI must never present the two layers as if they sum. Background audio during the sleep window stays Sleep (+ "Listening" metadata).
