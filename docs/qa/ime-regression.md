# Android input hotfix — device acceptance

Baseline: Compose BOM 2024.10.01, Android application version 2.7.14 (64).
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

The fatal handler emits a short `DfInputCrash` Logcat entry with app version,
SDK, exception class and bounded class/method/line frames only. It delegates to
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
