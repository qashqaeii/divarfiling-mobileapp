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

## Remaining phases
3. Buttons, sheets, forms, filters and keyboard.
4. Cards, lists and information hierarchy.
5. Main and high-frequency screens.
6. Specialized workflows (contracts, handover, content studio, agency, extraction, marketplace, AI, etc.).
7. Light/dark contrast and readability.
8. Motion and micro-interactions.
9. Feedback, notifications and system states.
10. Visual regression, performance, CI, device validation and release preparation.

For each phase: inspect current main, reuse existing components, record changed files and actual checks, avoid repeated work, and preserve behavior.
