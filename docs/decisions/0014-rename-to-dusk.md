# 0014 — App renamed to Dusk

**Status:** Accepted (2026-07-08)

## Context

The app shipped through development under the name **Dryft** (a respelling of "drift"). A prominent app already holds that name on the Google Play Store, making it unavailable for our launch. After a research-led naming pass (phonaesthetics, the "real word used in an unexpected domain" pattern à la Opal/Arc/Craft, and live store + domain + trademark-space checks), we selected a replacement that both evokes the product and is ownable as a search term.

> This ADR is the **single, deliberate exception** to the "the old name appears nowhere" rule: it names the prior codename once, here, for provenance. Everywhere else in the codebase, resources, docs, and history the old name has been scrubbed.

## Decision

The app is named **Dusk** — the calm twilight moment when the day's statement is revealed, which is literally the app's nightly-reveal ritual. Backronym of record: **D**aily **U**sage, **S**een **K**indly.

- `applicationId` / package namespace: **`com.dusk`** (flat, chosen over `com.trilumos.dusk`; re-confirm global uniqueness at first Play upload).
- Display name (`app_name`), in-app wordmark, all brand copy: **Dusk** / **DUSK**.
- All Kotlin packages moved to `com.dusk.*`; brand-prefixed symbols/files → `Dusk*`; Room schema folder + DB class renamed; docs/specs/ADRs/README scrubbed.
- Verified: full `clean assembleDebug test` green; on-device launch shows the **DUSK** wordmark.

## Consequences

- Pre-launch, changing `applicationId` is free (nothing was ever published under the old id).
- A fresh install under `com.dusk` starts with an empty Room DB — acceptable, no real users.
- The GitHub repo and the local working folder are renamed separately (outside the source tree).
- Supersedes the naming implied by earlier ADRs; those were scrubbed to "Dusk" for consistency, with provenance preserved here.
