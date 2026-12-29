# Android input hotfix — device acceptance

Baseline: Compose BOM 2024.10.01, Android application version 2.7.15 (65).
This is a defensive fix, not a confirmed Samsung-specific crash diagnosis. Keep the
same Design System and server payload contracts. No dependency upgrade.

## Automated checks

From the android directory:
```sh
./gradlew testDirectDebugUnitTest lintDirectDebug assembleDirectDebug
```

Unit regression: localized digits, separators, Long/Int boundaries, every original
and transformed offset including empty/leading zeros/overflow, selection and
composition, middle delete/paste/replace, external model changes, decimal parsing,
and diagnostic redaction. These tests are not physical IME/device tests.

## Physical device acceptance (required before production release)

- Samsung Galaxy A14 SM-A145F/DS, Samsung Keyboard; record Android/One UI, keyboard
  version, app version and keyboard language (Persian, Arabic, English).
- Repeat with Gboard on the same handset, and Xiaomi/Gboard as regression control.
- On both themes and default/large font/display zoom: open listing edit and
  personal property forms, contact create/edit, agency property/contact forms,
  financial and contract forms, filing filters, extraction filters and search.
- Enter 145000000000 and localized equivalents; delete from the middle, select
  forward/backward, replace/paste formatted amounts, rapidly type/delete, move
  caret at every grouping separator, clear, switch languages and change focus.
- Verify zero, Long.MAX_VALUE, invalid characters and overflow do not crash or
  erase last valid value; verify a leading-zero phone/postcode is not shortened.
- Verify decimal area/frontage/coordinates and signed coordinate values; save
  and reopen. Check server amounts in toman with no rounding or truncation.
- Open/close keyboard repeatedly, scroll to the focused field and submit using
  the action in short viewport; rotate, use back, reopen edit; verify ordinary
  Persian text can compose, select and delete correctly.
- Record the result; do not mark as device-verified unless tested.

## Privacy-safe crash triage

The fatal handler emits a short `DfInputCrash` Logcat entry with app version/code,
SDK, non-unique manufacturer/model, exception class and bounded class/method/line frames only. It delegates to
Android's existing handler, never catches ordinary UI errors to hide a crash,
does not upload anything, and has no persistent report store. Android's own
normal crash logging remains unchanged.

For an authorized QA device connected via USB, reproduce then capture only:
```sh
adb logcat -d -s DfInputCrash:E '*:S'
```
Review the output before sending it; do not share raw Logcat, screenshots of
personal property records, credentials or user identifiers. If no tag is
available on the older build, reproduce on the hotfix debug build instead.


## 2.7.15 targeted regressions

Known-good device APK: 2.7.10 (60), Actions #753; the first report was Dec 21,
before the 2.7.14 changes. This does not prove a specific historical commit
caused the crash. The Dec 13 adaptive sheet change moved the scroll modifier
between the form and its ancestor as the IME resized the window. Keep a single
bounded scrolling node; move only header/footer chrome. The editor must also
compare rapid IME edits to its latest accepted TextFieldValue rather than to
the parent String captured in an earlier frame.

- Repeat the rapid insert/backspace sequence (including an edit back to the
  original text before the next frame) with ordinary, numeric and money fields.
- Toggle the keyboard and rotate or resize while a middle caret is active;
  verify fixed actions on roomy layouts and scrollable actions on short layouts.
- Open edit forms on a device with unavailable speech recognition; confirm
  typing works without a microphone and failed dictation does not crash.
- Test upgrading from both 2.7.10 and 2.7.14 without clearing app data.
- Collect only the bounded diagnostic tag if a crash remains.

## 2.7.17 (67) — reported device acceptance, 2026-12-29

The product owner confirmed that the Samsung user who previously reported
typing and deletion problems received APK 2.7.17 (versionCode 67) and reported
those problems resolved. This is customer-reported acceptance of the original
symptoms, not a complete execution of the physical-device matrix above.

Keep this build as the regression reference for future changes. In particular,
retain the accepted shared text/money editor behavior, selection/composition
handling, and keyboard viewport layout; keep new sharing and gallery features
out of those primitives. Re-run the physical-device matrix and the rapid typing,
middle deletion, selection and paste checks on the Samsung keyboard before
shipping the next APK. Do not treat an unbuilt commit as a device-verified APK.
