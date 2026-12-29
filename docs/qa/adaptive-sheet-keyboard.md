# Adaptive sheet keyboard regression

The shared DfSheetScaffold uses measured height, IME visibility and font scale.
In cramped scrollable modals the entire form and action area share a single scroll viewport. The same bounded scroll node and form subtree stay mounted when IME visibility changes; only header/footer chrome changes placement.
Large accessibility text remains enabled; buttons may stack without starving the form.

## Device acceptance checklist (not yet executed)

- Samsung One UI / Samsung Keyboard; Xiaomi HyperOS or MIUI / Gboard; Pixel emulator.
- Compact portrait, landscape, split-screen; Android 11–35+ where available.
- Default and maximum font/display size; Persian keyboard and numeric keyboard.
- Create/edit personal property and contact: focus title, phone, price and tags in sequence.
- Confirm focused input can be brought into view, scroll to the final field and both actions with IME visible.
- Close and reopen IME; verify typed values remain, no clipped controls, no double bottom gap.
- Verify save and cancel work, disabled save still follows validation, and no nested-scroll crash.
- Verify non-scrollable lazy-list sheets keep their existing bounded child viewport.
- Unit tests: DfSheetViewportTest; previews: DfShortFormSheetPreview.

