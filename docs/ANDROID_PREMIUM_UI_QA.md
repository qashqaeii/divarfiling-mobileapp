# Android premium UI quality gate

The latest UI passes standardize shared sheets, buttons, menus, forms, navigation and page-specific CRM, filing, calendar, contracts, analytics, marketplace, agency, AI, support and license components. Changes are committed separately on main. This is a source-level review, not proof of a rendered or production-tested APK.

## Automated gate

Run from android:
```sh
./gradlew lintDirectDebug testDirectDebugUnitTest assembleDirectDebug --no-daemon --build-cache -Dkotlin.daemon.jvmargs=-Xmx4096m
```
The last run for the final commit must be successful. Superseded/cancelled workflow runs are not a pass. AdaptiveKpiLayoutTest covers width and font-scale breakpoints; DfAdaptiveUiPreview provides compact, dark, large-text and wide fixtures.

## Device acceptance (pending until observed)

Test on 320/360/412 dp phone widths and 600 dp tablet; light and dark; font scales 1.0, 1.3, 1.5, 2.0; RTL; gesture and three-button navigation. Check landscape and keyboard visible where relevant.

| Area | Acceptance criteria |
|---|---|
| Shared modal / form | Header, scroll body and footer visible; keyboard does not obscure save; no accidental dismissal while saving; long Persian labels wrap. |
| Home / filing / CRM | KPI values remain readable; cards wrap predictably; selection and touch targets work; zero / loading / error states do not clip. |
| Matching | Both directions preserve filters, result counts, selection, budget and send actions; test long names and no results. |
| Calendar / contracts | Jalali date and time selection, day/week/month controls, contract party and financial input, final confirmation. |
| Analytics | Large price ranges, unavailable values, zero and invalid chart denominators; sharing preserves meaning. |
| Marketplace / storefront | Consent and preview remain clear; publication and save actions cannot dismiss in flight; retry works. |
| Agency | Owner / secretary / advisor permission-specific pages; seat assignment, member profiles and actions. |
| AI / voice | Start, pause between phrases, stop, final transcript, cancellation and denied permission; preserve text; no indefinite processing. |
| Settings / support / license | Profile update, ticket status and replies, plan pricing and payment verification; test long amounts and names. |
| Motion | First appearance, scrolling, live list reordering, animation scale zero, no repeated flicker or excessive delayed entry. |

Record device, OS version, APK commit, screenshot and actual outcome for each issue. Do not declare visual parity or release readiness until all applicable cases pass. No version bump or release is implied by this audit.
