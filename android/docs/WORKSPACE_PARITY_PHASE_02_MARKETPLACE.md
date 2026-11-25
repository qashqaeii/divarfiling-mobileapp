# Phase 02 — Native marketplace publisher

Scope: publisher functions only; public buyer browsing, favorites, storefront editing and lead conversion belong to separate phases.

## Implemented
- Individual owner publication from property detail, sanitized public preview, server-configured duration and affirmative privacy consent.
- Multi-select from personal properties, read-only batch eligibility preview (max 100), eligible-only submit, individual failures and success counts.
- Existing publication state, independent settings update (no renewal or reactivation), pause confirmation, renew and republish, link copy, existing file editor.
- Marketplace status chips on owned personal-property cards; owner-only marketplace detail capability.
- Native publisher dashboard with totals, visibility and interaction metrics, pagination, title/location search and status filters including expiry within 7 days.
- Persian/Jalali labels, shared theme, images, responsive full-width sheets, errors/retry/progress and explicit mutation feedback.
- No separate publishing engine: Django remains source of truth for eligibility, privacy, counters and expiry.

## API compatibility
Existing publisher responses retain legacy top-level keys and add a standard mobile data envelope. New GET owner property state and paginated publisher listings endpoints. Management adds action update, preserving expiry/status. Exact address, internal notes, Divar link and precise location are not exposed in the public preview. Publication server policy remains fail-closed.

## Verification
Android JSON contract tests and Django permission/consent/dispatch tests added. Build, test execution and visual/device acceptance are not verified here. No deployment performed. Existing server marketplace flag must be enabled.

Device checklist: publish eligible file; reject missing photo/price; confirm privacy; batch preview mixed eligibility; verify partial failure; pause without deleting personal property; edit options without extending expiry; renew; test suspended/read-only file; check counters, filters, search and pagination; inspect dark/light RTL and small displays.

Next: phase 03, consultant and agency storefront management.
