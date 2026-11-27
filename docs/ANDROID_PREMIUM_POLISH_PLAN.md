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

## Remaining phases
2. Navigation/header/insets and usable viewport.
3. Buttons, sheets, forms, filters and keyboard.
4. Cards, lists and information hierarchy.
5. Main and high-frequency screens.
6. Specialized workflows (contracts, handover, content studio, agency, extraction, marketplace, AI, etc.).
7. Light/dark contrast and readability.
8. Motion and micro-interactions.
9. Feedback, notifications and system states.
10. Visual regression, performance, CI, device validation and release preparation.

For each phase: inspect current main, reuse existing components, record changed files and actual checks, avoid repeated work, and preserve behavior.
