# Android UI/UX release acceptance — phase 10

Baseline: `2f15d220cffd230910b34da64d94fffdb15b023b` (phase 9). Code changes do not constitute visual or release acceptance. Never mark an unexecuted check as passed.

## Build gate
- Push/PR: `cd android && ./gradlew lintDirectDebug testDirectDebugUnitTest assembleDirectDebug --no-daemon`.
- Manual Actions full mode: lint + unit tests + signed direct release APK + signature verification. Fast mode is for visual testing only.
- If a run fails before a runner or step starts, inspect the Actions run annotations and repository/account Actions availability, including quota/billing and runner availability. Do not infer Kotlin errors without logs.
- Preserve QA reports and link the successful run and exact SHA before release. Do not increase the app version or deploy until acceptance is signed off.

## Visual matrix (pending device execution)
Test a narrow phone (320–359 dp), a typical phone (360–411 dp), and a large phone/tablet. Test light/dark, Persian RTL, font scale 1.0 and 1.5, gesture and three-button navigation, landscape where supported, keyboard open/closed, and slow/offline data.

| Area | Acceptance |
| --- | --- |
| Personal properties | Files visible without unnecessary introductory scrolling; search, edit, archive and restore accessible |
| CRM and owners | Search, filters, contact details and saved preferences intact |
| Filing and listings | Dataset and listing controls visible; loading, empty, error and pagination states |
| Detail screens | Single header, accessible back action, no clipped actions, original actions preserved |
| Home, Today, Calendar | Primary tasks visible; Jalali dates, reminder actions and navigation |
| Map and analysis | Map tap, layer controls, legend and listing panel; no bottom-nav overlap |
| Extraction | Existing filter controls, schedule and license gate unchanged |
| Deals, contracts, agency, marketplace | Stage change, contract drafts, finance and role-dependent actions |
| Tools, settings, subscription, support | Calculations, payment flow, notification filters and ticket reply |
| Shared components | RTL headers and chips, selected filter announced by TalkBack, 48 dp targets, sheet footer visible with IME, font scaling, reduced motion |

Regression checks: no changes to server API, licensing, permissions, payment calculations or persistence are required for the phase 10 shared UI patch. Record each device, build SHA, observed result, screenshot and defect severity. All release-critical failures must be resolved before shipping.

## Initial CI observation
Phase 9 run 46382919427 failed within four seconds; lint job logs were unavailable (404), and the release job was skipped by its manual-dispatch condition. Root cause and actual compilation status remain unverified.
