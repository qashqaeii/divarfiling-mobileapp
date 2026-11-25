# Unified Android action system (before workspace phase 05)

## Problem
The existing Liquid Glass primary brush blended translucent purple into white; disabled controls also faded into the sheet. Save/cancel footers in listing notes, owner contact and listing edit all use the common DfSheetActions. Their source paths were checked and now delegate to DfUnifiedSheetActions.

## Visual contract
- Primary: opaque brand purple, theme-aware foreground, 52 dp minimum height.
- Secondary: opaque theme surface with a clearly visible 1 dp outline, neutral foreground.
- Tonal: brand container, for a contextual action such as linking to Divar.
- Destructive: semantic error container; filled error action for explicit destructive confirmations.
- Text: transparent background for low-emphasis actions, readable purple label; semantic success/warning/info variants where appropriate.
- Disabled: neutral surface and secondary text (text actions stay transparent); native disabled semantics. Loading blocks duplicate taps and shows progress plus readable text.
- 14 dp corner radius, 48 dp minimum compact touch target, standard typography and native Material ripple. Footer primary/secondary ratio 1.8:1, with vertical layout on narrow devices or large text.
- Explicit light/dark theme is respected by DfThemeColors.
- Cards, brand artwork, navigation, domain-specific selection controls and icons keep their semantic role; a gradient in decorative artwork is not a button.

## Implementation
DfUnifiedButton and dfButtonPalette are the semantic source of truth. Legacy DfPrimaryButton, DfSecondaryButton, DfDestructiveButton, DfGlassButton, DfGlassTextButton, DfGlassIconButton, DfGlassChip, DfActionButton, DfFab, DfExtendedFab, DfFilterApplyButton and the phase 01–04 feature actions have been aligned. DfSheetActions, DealsSheetActions and DfFeatureSheetActions share the responsive footer.
Direct Material3 Button/OutlinedButton/TextButton call sites found through repository code search were reviewed and migrated to DfMaterialActions when applicable; custom content and callbacks are retained. Dedicated contract, deal, listing extraction, owner-phone, owner-link, discount, login and agency actions were checked. Native icon-only controls keep their touch/ripple behavior. No backend, authentication behavior, feature API or phase 05 development is included.

## Verification and follow-up
- Repository tree inventory and targeted source searches; not an exhaustive rendered audit of every screen or bespoke clickable surface.
- UnifiedButtonPaletteTest exercises each semantic palette and enabled/disabled state for both themes; secondary border contrast test.
- DfUnifiedButtonPreview includes 360 dp light and dark, 300 dp large-font previews.
- Independent palette calculations yielded minimum text contrast 6.06:1 light and 5.63:1 dark; secondary outlines 4.76:1 light and 3.43:1 dark against their surfaces.
- Tests and actual APK rendering have not yet been executed in this session. Build only through the existing GitHub Actions workflow. Verify note, listing edit, owner contact, CRM, deals, contracts, agency, tools, support, marketplace and subscription flows on device, with light/dark, keyboard visible, long labels and font scaling. Check actions still work, disabled states remain non-interactive, loading cannot double submit, and destructive confirmation remains distinct.
- Do not advance to phase 05 until the device review is accepted.
