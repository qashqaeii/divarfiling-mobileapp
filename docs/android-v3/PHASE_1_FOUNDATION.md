# Phase 1 — Compact Design Foundation

Base: `417f30a682ea66ad088bae51ddf5e1cbfb86028c` (Phase 0).
Scope: existing `core/design` only, JVM token test and debug CI trigger. No feature screen, navigation route, ViewModel, API, data persistence, permission, signing or version changes.

## Foundation
- Keep Vazirmatn, Persian RTL and brand purple; theme-aware opaque workspace surface instead of decorative artwork. Actual property photos are untouched.
- Card padding 12dp, card gap 8dp, section gap 16dp, horizontal screen padding 16dp. Shared card radius 12dp; primary/compact action minimum 48dp, fields 56dp, rows 64dp. Preserve FAB and sticky CTA clearance.
- Page title 20sp/28sp, section 17sp/24sp, card 16sp/23sp, body 15sp/22sp, secondary 14sp/20sp, metadata 12sp/18sp. No fixed text height introduced.
- Semantic controls use stronger outlines and text colors for both themes. Shared cards, buttons, input/search, rows, banners, skeletons and sheet spacing use common tokens. Remove ambient animated shimmer and card reveal from the common card path; keep meaningful feedback.
- Public composable names and inputs remain compatible; navigation/header redesign is deferred to Phase 2.

## Validation
- Static source audit and palette calculation: 26/26 text/control contrast pairs above their respective 4.5:1/3:1 thresholds (not an end-to-end accessibility audit).
- `CompactFoundationTest` covers density/touch/clearance constants and semantic contrast; existing tests retained. Review debug CI on the branch for lint, unit tests, APK assembly.
- Preview fixtures: 360/393/600dp, dark, font scale 1.5/2.0; preview rendering, real device TalkBack/IME, before/after screenshot measurements, jank and regression journeys **NOT RUN** in the editing environment (Android SDK/Gradle unavailable). No measured density or performance percentage is claimed.
- Phase 1 implementation is ready for verification; leave the global acceptance checklist unchecked until device evidence and successful build are recorded. Shared changes affect existing callers, so validate all downstream routes during their respective slices.
