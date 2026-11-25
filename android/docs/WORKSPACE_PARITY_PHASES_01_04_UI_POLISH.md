# UI polish — workspace parity phases 01–04

This is a dedicated Android-only polish pass. Phase 05 is deliberately not started by this change.

## Visual system
- New shared feature components: single-inset panels, solid primary/outlined secondary actions, readable disabled states, semantic status chips, search, filters, section headers and feature top bars.
- Uses existing light/dark theme palette, type scale and icons. No new visual dependency.
- Compact opt-in bottom sheet header/body, reduced redundant scroll clearance and section-specific scroll reset; existing sheets keep their default layout.
- Theme contrast regression tests added. Actual runtime rendering still needs device validation.

## Phase 01 — geographic intelligence
- Compact property location, address suggestion and AI accessibility panels.
- Score ring and expandable category breakdown, expandable POI groups and consistent distance formatting.
- Standalone geo tool uses clearer map action, radius chips, address confidence, metrics and retry states. Existing map lifecycle and callbacks are preserved.

## Phase 02 — marketplace
- Compact dashboard with essential KPIs, expandable full stats, expiry warning and quick storefront/inbox shortcuts.
- Search and filters, compact property listing with image, price, publication state, expiry and engagement on one card.
- Publication sheet prioritizes management and consent; expandable public preview and bulk eligibility list, visible disabled action explanation and result summary.
- Consistent status and entry cards in personal properties.

## Phase 03 — storefront
- Compact profile/cover, grouped media operations in the image menu, copy/share/open actions and explicit copy feedback.
- Direct profile/inbox tabs before the hero; inbox no longer requires scrolling past profile.
- Editor split into four sections (identity, contact, appearance/listings, publication), one persistent draft, validation and scroll reset.
- Compact request cards and public preview.

## Phase 04 — customer requests
- Compact inbox, clear source/status filters, lead status and CRM ownership; detailed sheet and activity timeline.
- Matched request card shows separate rental budget values; follow-up, assignment, conversion and linked records retained.
- Existing notification navigation preserved.

## Device acceptance before moving to Phase 05
- Build direct release APK using existing manual Actions workflow. No build initiated by this polish task.
- Check narrow phones, RTL, large font scale and light/dark themes; verify no clipped labels and readable enabled/disabled actions.
- Verify marketplace filters, search clear, pagination, individual/bulk publishing, preview, consent, editing, pause and renewal.
- Verify storefront profile, media upload/delete, share/copy, four editor sections and draft retention, inbox tabs and permissions.
- Verify lead details, conversion, advisor selection, follow-up and timeline; separate purchase/rent budget display.
- Verify geo radius/map, score, category expansion, copy/apply/retry and AI summary, plus map lifecycle during navigation.
- Run FeaturePaletteContrastTest in the full build. Source-level wiring and selected palette contrast calculations were checked; no device rendering or actual Gradle test result is claimed.

No backend changes, migrations, deployment or phase 05 changes in this pass.
