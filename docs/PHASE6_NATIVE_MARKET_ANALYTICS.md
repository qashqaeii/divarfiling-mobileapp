# Phase 6 — Native market analytics (implementation increment)

## Implemented
- Reuse canonical Django insights engine; additive price_analysis and metric_col fields in mobile API (older clients unaffected).
- Preserve depth, area groups, neighborhoods, coverage, data quality and market sentiment in Android.
- Native dataset analytics: median, mean, central 50% interval, spread, sample counts, quality and confidence, relative market distribution and amenity coverage.
- Compare neighborhood/area groups with a single selected metric, ascending/descending sorting, top five/expand; no synthetic zeros or mixing sale and rent metrics.
- Compare 2–3 listings from the same dataset across pages and filters; opt-in mode, persistent bottom action bar, explicit unknown amenity state.
- Explicit share of aggregate summary only; no owner phone or exact addresses.
- Compatibility and edge case tests added (Android and Django). Existing opportunity and negotiation sections retained.

## Acceptance still required
- Deploy compatible backend API to staging; run Django mobile filing API tests and Android full build (testDirectDebugUnitTest, signed release).
- Device QA: sale, lease, empty/limited sample, older API, narrow and wide screens, RTL, font scaling, dark mode, pull refresh, multi-page selection and dismissal.
- Phase 5 account connection remains subject to full build and live-device verification; do not claim release readiness.
- Remaining phase 6 work: individual opportunity drilldown and dedicated outlier detail, optional access-score comparisons (not currently in listing list payload), AI-assisted analytics summaries with consent, cross-dataset comparison and richer export, plus device UI polish.
- No automatic production deployment or version bump in this increment.
