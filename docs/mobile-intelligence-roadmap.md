# Mobile Intelligence V2 — implementation ledger

Baseline: Django ecb328c, Android b636336. Server contract commit 12182af.

## Stages 1–4 (foundation, partial)
- [x] Confirm current native insights and osmdroid map paths; retain current routes and legacy APIs.
- [x] Add Django JWT snapshot V2 and single-dataset viewport V3 endpoints using the Workspace engines.
- [x] Add Kotlin serialization contracts for snapshot, cohorts, counts, map points, cells and layer metadata.
- [x] Add Retrofit and repository methods, schema gates, cancellation-safe error mapping and viewport query encoding.
- [x] Add contract fixtures/tests. Execution pending CI/device.
- [ ] Add V2/V3 feature state holders and integrate them with native screens.
- [ ] Confirm server deployment and parity tests before selecting new endpoints by default.

## Stages 5–16
5. Shared dataset navigation and preserved state.
6. Native overview and scoped filter UI.
7. Specialized price charts.
8. Geographic atlas, history, and quality.
9. Opportunity and competition radar.
10. Valuation Studio API and native form/results.
11. CRM matching/reminders and evidence-based assistant APIs/UI.
12. Native viewport renderer, clusters, request generations.
13. Layer picker, legends, metric cells.
14. Geo search drawing.
15. Results and property preview.
16. Audit remaining features, device QA and release.

Design: reuse DfThemeColors, DfModalBottomSheet, DfScreenScaffold, DfAdaptiveKpiRow, DfMotion. Never open IME on sheet entry, reserve insets once, minimum 48dp touch target, RTL, Jalali, Persian numerals, light/dark, no WebView. Do not label missing data as zero or unknown advertisers as owners. No version bump before acceptance.
Legacy API remains selected by existing UI in this commit; no user-facing redesign is claimed. Detailed section DTOs will be completed with each consumer.

## Stage 4–5 implementation
- Add cancellation-safe V2 snapshot state and V3 viewport state; the V3 renderer is intentionally still legacy until cluster/cell support lands.
- Shared native three-destination navigation in listings, insights and map. Export remains secondary; listings entry is retained on sibling switching. Map and analysis state persistence across sibling replacement is still pending.
- Show V2 real summary above legacy analysis when its endpoint is deployed; explicitly show independent errors, retry and stale status. Legacy analytics, compare and AI retained. Full scoped filters and native sections are next.
- Gradle and device QA are still required; no release version bump.

## Stage 6 — scoped native overview
- Independent V2 workspace loads even if legacy endpoint is unavailable; legacy compare/report remains separately expandable and explicitly unfiltered.
- Native filter sheet: search/location, financial and physical ranges, publication dates, advertiser and recorded health, amenities, geo/favorites, outlier policy. Draft applies atomically; numeric validation; server validates all input. SavedStateHandle preserves submitted filters within restored destination.
- Overview, price distribution summaries, advertiser composition and quality tabs; sale/rent cohort selector. Correct p25/p75 serialization. Remaining six advanced sections and full chart UI are not implemented yet.
- Added filter/contract tests; execution and device QA pending.

## Stage 7 — Price Intelligence Studio
- Typed server histogram, Tukey box, aggregated density, segment and amenity contracts. Native metric picker, selectable bins/cells, Persian monetary labels and bounded horizontal chart scroll. No generated sample observations or recomputed statistics.
- Server summary and full chart details retain true zero rent/deposit and suppress missing data; comparisons explicitly descriptive. Added tests for null/zero and malformed geometry. Build/device QA pending.

## Stage 8 — geographic intelligence, timeline and dataset health
- Typed geo aggregate cells/groups/coverage, 10 selectable layers (density plus nine metrics), proportional north-up schematic atlas without basemap, cell selection and scoped neighborhood drilldown using server filters. Separate street rankings; no administrative boundary claim.
- Publication versus observed price history, Jalali week selection, partial weeks and missing-value gaps, event counts. Dataset completeness, freshness, check recency and recorded status.
- Added projection/gap unit tests. Prior release workflow lint job failed and logs could not be retrieved (run 46262641555); no build or release claim. Device QA remains pending.

## Stage 9 — opportunity and competition radar
- Typed server views, independent candidate categories, bounded pagination in the UI, explainable follow-up scores and native evidence sheet. No inference that an unknown listing is active or that score predicts a deal. Native listing navigation is pending a token/ID contract; CRM and valuation actions belong to subsequent phases.
- Neighborhood competition uses the selected cohort's actionable groups, preserves unknown population, and supports server-scoped drilldown. Added contract tests (not executed).
- CI investigation: previous job completed in three seconds with no runner name or recorded steps; logs return BlobNotFound. Cannot establish a Kotlin error or certify build; do not change CI settings or bypass checks.

## Stage 10 — valuation
- Django mobile valuation v1 catalog and form endpoint (70782e3), strict owned dataset and active license checks. Native typed catalog/result, explicit form, three-state amenities, price inputs, radar prefill with subject exclusion, cancellation-safe state, no global-filter mixing. Result distinguishes unavailable estimates and broader neighborhood reference; shows heuristic evidence, scenarios, peers and street comparisons. Type must be selected rather than inferred from title. No native peer detail route yet (server returns listing id only). Tests added, CI/device QA pending.

## Stage 11 — CRM and evidence assistant
- Shared Django adapters, typed mobile contracts, batch selection up to eight radar listings, matching reasons, explicit reminder scheduling with server deduplication, evidence-only answers and manager/customer reports via Android share sheet. Assistant responses gated by revision/mode and invalidated on refresh. Customer report uses the restricted server response. No native contact-detail or peer-detail deep links yet. Tests added, not run; CI and device QA remain release blockers.

## Stage 12 — native V3 viewport map
- New private bootstrap API (Django 0e00de1) provides aggregate bounds and count, no initial full marker list. V3 is default on the single-dataset route; explicit previous map remains available for older servers and features. Multi-dataset/CRM maps unchanged.
- Native osmdroid renderer: server clusters with seller rings, page-limited points, sale price labels for small pages, marker/cell sheets, zoom and fit controls, three existing base maps. Reuse lifecycle-safe ComposeOwnedMapView. No overlay rebuild for loading-only state.
- Debounced 280ms viewport, request generations, duplicate geometry key, server filters, explicit point paging and saved camera on destination recreation. No cross-sibling navigation persistence guarantee. Dedicated analytic layers, drawing and richer results/preview remain stages 13–15.
- Contract/geometry tests added; CI/device QA and live deployment still required.

## Stage 13 — native analytic map layers
- All 19 server layers plus markers; grouped native layer picker, no editable controls or autofocus, explicit apply; live server metadata, same web thresholds and colors (inclusive middle, gray unknown); separate legend with scope, coverage and minimum sample.
- Render valid server cell bounds as clickable translucent osmdroid polygons with metric badges; degenerate edge cells retain clickable badges. Point pages use layer colors and details. Return from even one point page to cells. Reject mismatched layer/page/scope metadata. Tests added, not executed. No Django change needed. CI and device QA pending.

## Stage 14 — Geo Search Studio
- Native polygon (3–24 vertices), rectangle (two corners) and circle (50 m–100 km radius presets); tap or center crosshair, undo, edit, cancel and explicit apply. Client validates same Iran envelope, bounds, duplicate points, polygon intersection and backtracking as shared server; Django remains authoritative. Selection geometry is rendered separately from point/atlas overlays.
- Drawing hides secondary navigation, layers and result strip; weighted map and bottom action panel; suppress viewport fetches while drawing. Applied shape is saveable; query uses existing geo_shape JSON and checks response geo_scope and comparison_scope. Pan in fixed selection only saves camera, zoom can refresh aggregation. All existing layers work on the selection; full cross-navigation into Intelligence V2 and results sheet remain next. Tests added, not executed; no Django change; CI/device QA still pending.

## Stage 15 — native results, property preview and scoped handoff
- Lazy results sheet with thumbnail cards, explicit server pagination and clearly page-local search/sort; one sheet at a time, locate marker with highlight, price/peer and location preview, native detail token, CRM and valuation handoff. Back from analysis preserves the map destination. Valuation prefill omits inferred type and unknown rent equivalent.
- Geometry handoff to Intelligence V2 via validated route payload (Django b4c231c); only shape transferred, not map filters; explicit independent analysis methodology and removable scope. Tests added, not executed. No global result search/sort or exact cell-only result list claimed. CI and device QA remain blockers.

## Stage 16 — final polish / release gate
Compact map chrome for short/narrow windows; controls and legend remain reachable; results preserve search, ordering and scroll on preview back; native marker selection uses a separate overlay rather than rebuilding the grid; shared reduced-motion-aware reveal on result cards and analysis navigation; stale analysis sections hidden while refreshing/error, independent CRM and valuation still available; legacy report lazy-loaded. CI runner jobs have no steps and logs return BlobNotFound; APK and device acceptance are not verified. Version stays unchanged until successful CI and device checks.

### Release acceptance checklist (manual, not yet executed)
- Android portrait 320/360/411dp, landscape, system font scale 1.0/1.3/1.5, Persian RTL, light/dark, animator scale off.
- Empty, sale, rent, mixed, 800+ points, missing images and network failure; all 19 layers plus base markers; unknown/zero metrics; 3 drawing modes and page results; rotate, Back, reopen preview, return from analysis, retry.
- Verify current revision on assistant, restricted customer report, CRM deduped reminders, exact geometry scope, and original legacy paths. Verify installation/update preserves user data. Do not mark passed without evidence.
- Android pull refresh requests legacy report only when shown; independent V2 refresh clears spinner. Analysis navigation adapts to narrow/high-font screens. Signed release and version bump blocked pending green builds and acceptance.

## Device feedback — map stabilization
Reproduced the persistent spinner and overlap from the supplied screenshots and four-second video. Stable two-row footer (including loading/error), compact single strip, clipping in Compose and native View, hidden duplicate osmdroid zoom buttons, native idle debounce and relative viewport tolerance, explicit 25-second timeout, no clearing a tapped preview on response arrival, and taps allowed on visible current-filter overlays while refreshing. Settings grouped into compact cards with fixed footer; cell actions pinned. Device re-test required; no claim of visual verification after patch.

Mobile clustering preference enabled; explicit point mode can always return to overview even for single-page results. Locate zooms to at least 15 so a selected property can be distinguished. Backend f456bd6 is required for adaptive overview; earlier servers ignore the preference.
