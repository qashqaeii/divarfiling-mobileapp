# Android Premium UI/UX Refinement

Scope: preserve Bold Premium, brand #5B4FCF, Vazirmatn, existing imagery, navigation and API contracts. No palette redesign or version bump.

## Phase 1 — visual foundations
Baseline: 4aee9dddb8dea12e2c194d2607ad1fdfaa50fa88.

Implemented:
- Shared opaque neutral/emphasized card outline derived from existing theme tokens; adopted by premium, feature, glass, Home and Filing card surfaces.
- Home/Filing near-opaque surfaces share one resolver; retained workspace artwork.
- Restrained legacy glass primary highlight and removed unnecessary dark-mode glass shadows.
- Compact section header spacing with existing spacing tokens.
- Personal properties header reserves row space for selection action.
- Expanded visual preview across normal light, dark, 320dp and 1.5x font scale; render with actual workspace background.
- Added JVM card-outline tests.

Verification: source review and GitHub diff inspection performed; Gradle, emulator screenshots and physical-device QA not run in the connector session. CI results must be checked before sign-off. Phase 1 visual acceptance remains pending; do not claim all screens have been audited.

## Phase 2 — navigation, headers and viewport
Baseline: 938260964d9964e20ce5a50ed971d0a183dd536d.

Implemented:
- Shared header responds to actual available width and font scale, preserving the title and all interactive actions before decorative icons/avatar.
- Shared header action touch size is 48dp; title/subtitle gap reduced from 4dp to 2dp.
- Feature headers reuse the compact back action and section title scale.
- Bottom navigation uses the existing 64dp minimum height token instead of 72dp, retaining five destinations and selected indicator; larger text may expand it.
- Navigation strip hides while IME is visible; parent Scaffold padding is consumed to avoid duplicated system insets in children.
- More hub consumes its own Scaffold padding before status-bar padding.
- Added JVM tests for header width/font-scale boundaries. Existing adaptive previews cover compact, dark, large-text and wide layouts.

Verification: source review and commit diff inspection only; Gradle/CI completion and actual keyboard, scroll, gesture navigation and screen rendering still need verification. Phase 1 visual acceptance also remains pending. No navigation routes, API contracts, palette, font or version changed.

## Phase 3 — sheets, actions and form refinement
Baseline: efa3afe0f35e9008ae4958cd182dd22b47e01811.

Implemented:
- Shared modal state reads the latest dismiss policy; busy confirmations/import cannot be swiped away while submitting.
- Smaller handle/footer spacing; responsive action layout uses available width, font scale and action label lengths.
- Busy buttons keep semantic action colors and their labels with a spinner, disabled clicks and accessibility state description.
- Shared text field supports explicit text direction/style; dropdowns reuse it and close when disabled.
- Search field highlights focus.
- Divar link import uses shared sheet scaffold, fields and sticky preview/save/retry/cancel controls. License purchase and duplicate handling preserved.
- Money editor rejects invalid/overflowing edits without clearing the existing value, retaining grouped Persian display.
- Added tests for action layout and monetary input/offsets.

Verification: static source/diff review only; new tests have not been run. Verify Gradle CI, real IME, long forms, modal dismissal, font scaling and accessibility on device. Previous phases also await visual sign-off. No backend, brand, version or dependency changes.

## Phase 4 — cards, lists and information hierarchy
Baseline: 1a0e879ec653739fb03e02b111f7507b7dbfddb9.

Implemented:
- Filing listing cards: more room for primary/secondary prices, better contrast over photos, adaptive image height for larger text, 48dp quick-action targets and shared spacing.
- Personal property cards: stronger opaque selection treatment, consistent card outlines, readable prices and Persian photo count.
- Contact cards: status badges wrap below identity, clearer selection treatment and 48dp selection control; semantic warning text.
- Deal cards: adaptive financial metric layout using existing KPI row, balanced weights and readable amounts; standardized outer card.
- Contract cards: wrap status/version/signature in their own row, preserve title width, align card outline/radius.
- Property KPIs: prominent numbers, separate icon placement and expanded narrow/large-text/dark preview fixtures.
- Shared badges: theme-aware defaults and two-line labels.

Verification: source review, compare diff, existing adaptive layout implementation reused. No Gradle execution, rendered preview or device test in connector session. CI and visual acceptance pending for phases 1–4. No API, version, brand palette or dependency changes. Other specialized list surfaces remain for phases 5–7.

## Phase 5 — Filing, Listings & Extraction (MASTER EXECUTION scope)
Baseline: b6f9a83b1e01039cbe3e1f2d35c830d734b13b45.

Implemented:
- Filing hub: individually keyed lazy dataset cards within existing location groups, rather than composing an entire group as one item. Existing grouping and actions retained.
- Listings: search/filter controls before optional comparison action; no empty comparison item; repeated pagination taps disabled while loading.
- Cross-dataset search: horizontally scrollable mode/dataset/filter controls for narrow widths; Persian filter counts.
- Listing details: retention warnings before quick actions; key property specifications before secondary sections; less vertical separation.
- Device extraction: progress, result and errors near top; existing robot artwork retained; measured footer replaces fixed 224dp reserved space; keyboard inset and adaptive range fields. On completion, the result card opens the saved dataset and the footer allows starting another extraction. Cancel has separate semantic color/icon.
- Scheduled extraction: keep existing schedules visible when background loading occurs.
- Cloud extraction: keep existing jobs visible during refresh; distinguish pending/queued and running labels; clamp progress and use semantic foreground colors.
- Filing/extraction screen Scaffold padding consumed to avoid repeated system insets.

Verification: source review and commit comparison only. Android CI/lint/unit tests, screenshot rendering, live extraction/cancel, pagination, actual IME and devices not verified in connector session. No new assets or dependencies needed; existing GIF retained. No API, license, version or brand changes. Phase 5 implementation slice is committed; not final visual acceptance. Remaining filing checks include favorites, dedicated image gallery and map interactions, full filter/selector regression and actual result rendering.

## Phase 6 — CRM & Daily Workflow (MASTER EXECUTION scope)
Baseline: 044121fe8f1458144b52197bd0f92e3d951be6ac.

Implemented:
- Contacts: consume Scaffold padding and remove unused extended-FAB list clearance (create action is inline).
- Contact dossier: retain loaded data during refresh, namespace lazy item keys for reminders, deals, properties, documents and listings, tighten vertical padding.
- Today: filter-specific empty states and recovery actions, Persian completed count, hide phone/WhatsApp controls when no phone exists, hide completion/postpone for completed tasks, wrap badges independently of title, use semantic completed/warning colors and 48dp action targets. New-task sheet blocks dismissal during actual submission.
- Requirement forms: existing money field preserved; numeric ranges now reuse shared text fields and adaptive layout.
- Matching: contact-to-property selection toolbar wraps; full-width shared suggestion CTA with busy state; dismissal guarded during submit. Property-to-contact footer separates count and wrapping selection controls; existing dismissal guard retained.
- Calendar: retain cached selected-day reminders during refresh/error where available; balance summary columns and date heading.
- Deal and property details: retain already-loaded content during refresh; deal contextual actions remain present for non-terminal deals. Consume Scaffold insets across affected CRM screens.

Verification: static source review, commit comparison and targeted source reread. No Gradle/CI success or device rendering confirmed. Actual matching pagination, selection, submit/share, reminder actions, calendar month/week/day, form accessibility and refresh behavior require runtime QA. No API or model changes, no dependencies or version bump, no new image assets. Existing artwork retained. Phase 6 is a focused implementation slice, not exhaustive screen-by-screen acceptance; remaining CRM hub and advanced form/workflow visual checks stay open for final QA.

## Phase 7 — Agency, Analytics & Professional Tools (MASTER EXECUTION scope)
Baseline: a20130044bdad0818b3c7ff256dc178e97105cc1.

Implemented:
- Agency hub: existing attention panel precedes quick actions and seat summary; role/capability checks and action handlers preserved.
- Agency performance: scrollable period selector, remove empty summary item while loading, display refresh errors even when member data exists.
- Agency operations/Advisor 360/seats: consume Scaffold padding in existing screens, without changing access decisions.
- Agency space: show load errors even with existing results; disable load-more during refresh/loading.
- Team contracts: condition loading and stats rendering on available data; guard pagination during refresh. Existing ViewModel clears results on refresh/filter change; no change to that behavior.
- Dataset insights: retain existing insights if available during loading; adaptive overview KPI row with clearer labels.
- Professional tools: adaptive sale/rent comparison modes, shared calculate/reset buttons, more readable validation, IME handling and clearer reset label (resets to defaults, not empty values). Tools hub category description can wrap.
- AI assistant: Persian title, distinguish actual submission from initial loading, handle IME and remove excess bottom space.
- Marketplace publisher: adaptive KPI/actions, distinguish filtered empty state from no listings, shared error/retry banner.
- Handover wizard: adaptive previous/continue controls, IME handling, lighter footer elevation and stable action labels during submission.
- Content studio: Persian crop/reset/template labels, consume Scaffold insets.

Verification: source review and targeted reread; commit comparison to be recorded at handoff. No confirmed CI/build/lint, rendered screenshot or device execution in this session. No new assets, dependencies, API changes or version bump. Full agency role/seat flows, Advisor 360 content polish, financial/analytics visual validation, calculator result scrolling, AI result workflow, contract wizard and content editor canvas interaction remain for runtime/visual QA. This is a targeted phase implementation, not exhaustive final acceptance.

## Phase 8 — System Experiences (MASTER EXECUTION scope)
Baseline: 4d3478eeab2c485aeec205548310d6863fc2adeb.

Implemented:
- Notifications: update banner visible independently of notification list contents, retain loaded notifications during loading, prevent overlapping refresh/pagination and deduplicate notification IDs.
- Support: preserve loaded tickets, filter reset action, guarded create-sheet close, keyboard insets; reply composer has label and disables attachment removal during submission; scroll to latest only when ticket or last message changes instead of every refresh, with synchronous header count.
- Settings: remove unused bottom FAB clearance and consume Scaffold padding.
- License checkout: adaptive order summary, stable verification label, theme-aware footer border/elevation, keyboard insets and checkout disabled during verification.
- Post-call: theme-aware permission states, adaptive footer action pairs, retain primary busy action instead of replacing it with navigation/close controls, theme-aware duplicate-contact selection.
- In-app update: guard dismiss callback for mandatory update/install, retain scroll when progressing through download/install, phase-specific dashboard labels.

Verification: targeted source inspection and GitHub comparison only; no confirmed CI/build/lint or device execution. Existing APK verification, distribution, notification delivery, post-call service, license pricing, checkout, and API contracts remain unchanged. Real-device checks for system overlays, push notifications, forced update, APK installation permissions, payment return, support keyboard and dark/light visual regression are pending. No version bump, dependency changes or new assets.

## Phase 9 — Visual Assets, Motion & Responsive Refinement
Baseline: 481e668199469769d6270d7504d950b53c11ebf1.

Implemented:
- Text palette: retain brand purple, background, surfaces and Vazirmatn; refine muted light/dark and secondary dark text tokens for readability. Calculated sRGB WCAG contrast of muted text against solid standard surfaces: light white 6.22:1 (was 2.56:1), dark surface 6.66:1 (was 3.43:1). Light surface variant 5.68:1; dark surface variant 5.90:1.
- Shared image states: use theme-aware placeholder/shimmer/retry colors. Retry recreates the image composition without appending a query parameter to the original URL.
- Shared reveal motion: reduce maximum stagger, start with visible content, use density-correct offsets for consistent physical layout. No claim of reduced-motion system setting coverage or frame performance without device validation.
- Login: existing hero/logo/art preserved; wrap feature labels, adaptive authentication mode buttons, 48dp targets, two-line labels, shared loading button.
- Home: reduce extra bottom clearance, adaptive quick-action rows and wrapping labels, remove redundant spoken icon labels; add dark and compact large-text preview configurations.
- Add TextContrastTest (two JVM tests, 18 foreground/background pairs) for opaque standard surfaces.

Verification: calculated color contrast and source/commit inspection; tests, Android Gradle CI, preview rendering and actual device UI remain unverified. Contrast figures apply to solid token pairs, not every rendered composited surface. Existing artwork references retained; no new assets generated because a specific replacement need was not established from source inspection. Actual visual asset quality, full screen motion, onboarding/login behavior and accessibility acceptance remain for phase 10. No API, brand identity, dependency or version changes.

## Phase 10 — Final Product Quality Assurance
Baseline: d2275a11b93a6cfcaf9ca1a7acf13f36f0fba0ba. Prior nine phases: 96 commits relative to 4aee9dddb8dea12e2c194d2607ad1fdfaa50fa88.

Implemented:
- Targeted cross-phase source audit of shared Compose APIs and affected screen imports, adaptive layouts and callback contracts.
- Remove duplicate clickable import in reverse matching sheet.
- Wait for lazy list measurement before scrolling to calculator results and latest support message; avoid relying solely on pre-layout item offsets.
- Give grouped filing location titles bounded width so count remains readable.
- Existing push/PR debug CI still requires lint, unit tests and assemble; retain available reports and record the verification step outcome even on failure.
- Record final device acceptance matrix and release gates in [ANDROID_FINAL_QA.md](ANDROID_FINAL_QA.md).

Status: phase 10 source hardening is committed; release acceptance is OPEN. No confirmed main-push workflow result through the connector (commit workflow lookup filters to PR runs), no Android build or unit tests executed locally, no actual APK or emulator/device screenshots, no runtime performance measurements. The audit is targeted and does not prove absence of compile or UI errors across the complete app. Version and signed-release workflow remain unchanged. Do not mark device acceptance or release readiness passed until evidence exists.

## Cross-app premium motion polish
Baseline: 9e177bb402ea3d267b86d4bac84c85c8939bb93a.

- Extend existing DfMotion (no new dependency): Staggered, Split, SoftScale, Progressive and FinalCta presets. Default preset duration 260–300 ms, bounded stagger 0–126 ms; all preset entrances start visibly, no delayed layout or disabled actions.
- Reveal waits for clipped window bounds (at least min(20% element height, 24dp)); saveable consumed state respects the navigation entry and stable lazy-item key. Mark before delay, cancel/finish if the element moves offscreen, remove layout observation and graphics layer after completion. Unkeyed/recreated destinations may naturally replay; stable identity is required for cross-recomposition persistence.
- Use Android animator-scale off preference through one observer per theme; brief navigation crossfades on both hosts and matching press/count behavior. This is not a claim that all existing bespoke animations or Android accessibility settings were audited.
- Shared premium/feature cards, section titles, hub/feature headers, sheet sections/footer, empty-state illustration/text/action; suppress nested card reveals. Existing Home/Filing/Extract/CRM reveals adopt new policy.
- Explicit coverage: contact/property/deal/today cards, calendar reminders, notifications, contracts, plans/checkout, login hero/CTA, extraction CTA, calculator result, More, support tickets, agency dashboard and operational cards. Shared cards cover additional screens (including AI/settings); custom map/media/WebView content intentionally not blanket animated.
- Central saveable KPI count policy used by home, filing, dataset summary and contacts; fix dataset counter's previously unattached reveal state.
- Add DfMotionPolicyTest for visibility thresholds, bounded stagger and preset limits.
- QA pending: exact main SHA CI, real-device fast scroll/revisit/back-stack and state restoration, reduced motion, TalkBack, split/CTA timing, dark/light, 320dp/large font, frame pacing and memory. No measured jank/FPS claim, no version/dependency/API changes.

## Revised remaining scope (MASTER EXECUTION PROMPT)
The original first four phases above remain intact; do not repeat already committed work. Home/onboarding/login page-specific review (MASTER phase 4) remains open and must be tracked separately.
10. Final acceptance remains open: confirm CI for exact main SHA, run the device matrix, resolve any failures, review actual visuals and authorize version/release separately.

For each phase: inspect current main, reuse existing components, record changed files and actual checks, avoid repeated work, and preserve behavior.
