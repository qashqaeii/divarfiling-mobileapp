# Phase 6 — Native market analytics (feature implementation; validation pending)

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
- Follow-up implemented: opportunity and excluded-row drilldown (first 30 actual excluded rows, explicit cap); same-transaction comparison of two scoped datasets with shared metrics and relative median delta; aggregate CSV export through Android document picker; consented AI summary from numeric aggregates only with separate quota and explicit fallback; on-demand canonical accessibility score comparisons for up to three selected listings at 1 km radius.
- AI deployment requires backend migration ai_workspace/0006_aiquota_market_analysis_used; confirm AI provider configuration and licensed access. No provider request without consent.
- Added Android regression tests for metric compatibility, CSV formula escaping, optional score and outlier payload; Django tests for consent, aggregate-only context, ownership lookup and canonical geo scoring. Tests written, not yet executed.
- Acceptance: verify score availability and real map coverage, exact dataset/listing navigation, large/empty datasets, comparison and CSV save after rotation, AI disabled/quota/fallback and actual UI on device. Latest verified APK predates phases 5–6; no claim of completed device QA.
- No automatic production deployment or version bump. Release workflow remains manual by design; build mode full required.
