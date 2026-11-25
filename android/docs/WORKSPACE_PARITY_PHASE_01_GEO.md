# Phase 01 — Property geographic intelligence

Implementation committed to main in Android and Django. Runtime acceptance is pending the user's Android build and server tests; no production deployment or workflow wait was performed.

## Scope implemented

| Requirement | Android implementation |
|---|---|
| Property Access Score | Server score and grade, valid zero retained |
| Group dashboard | Server group labels, scores and progress |
| Nearby distance and quality | Existing nearest facilities with distance and estimated walking time, group scores |
| Reverse geocoding | Property detail context and native retry action |
| Address confidence and precision | Qualitative labels from the engine |
| Street / neighborhood suggestions | Resolved or suggested names, former road name, available road distance |
| Copy / apply address | Native clipboard, explicit confirmation sheet; server verifies current snapshot before replacing address |
| Automatic processing | Existing server automation plus bounded mobile status polling, pending/failure and disabled states |
| Standalone map tool | Native Compose map picker, selectable radii, server POI markers, category filtering, nearest facilities and reverse address; no WebView |
| AI summary | Existing Django context builder plus structured accessibility snapshot displayed independently of generated prose |

## Backend contract

- `GET crm/properties/{id}` adds editor-only reverse context.
- `POST crm/properties/{id}/geo-reverse` retries reverse geocoding; explicit `confirm_address` validates the address against the stored snapshot and locks the property before update.
- `POST tools/geo/accessibility` and `POST tools/geo/reverse` reuse workspace engines, active-license checks and mobile throttling.
- `POST ai/summarize-property` includes the real accessibility snapshot in the structured summary, with a masked-share guard.
- No new independent geo engine or database migration. The server must have its existing geo data and flags configured; reverse-disabled UI is explicit.

## Verification

- Static cross-file contract and UI callback wiring checked against current main on both repositories.
- Added `GeoToolsJsonTest.kt` and Django `mobile_api/tests/test_geo_mobile_tools.py`; test execution and build results not verified in this session.
- Device acceptance: choose and change location; verify map center does not reset; allow background processing; verify real score including zero; retry failed/disabled service; confirm/cancel suggested address; test no-license and read-only access; check category map markers and radius changes; generate summary with current accessibility; inspect RTL, narrow screens, dark/light themes and rotation.
- Next phase: property marketplace publisher, including single/bulk publication, management and analytics.
