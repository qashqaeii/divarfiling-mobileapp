# Forum Super-Premium Android — implementation and QA

## Implemented (native Compose, existing Django API unchanged)

- Tap message bubble: contextual inline reactions (👍 ❤️ 👏 😂 🙏), reply, more.
- Long-press bubble: compact action sheet with role-aware actions and confirmation for destructive actions.
- Swipe horizontally in either direction: reply; threshold, haptic feedback and animated return, without using the vertical swipe gesture.
- Thread messages: refined RTL bubble grouping, Persian-digit Tehran clock, Jalali day separators, inline quoted-message preview and jump to a loaded quoted message.
- Existing reaction pills: toggle the selected emoji, server response remains authoritative.
- Composer: single-outline multi-line input, reply excerpt, keyboard focus, send progress, edit cancellation, failed-send retry/cancel.
- A pending bubble is shown while sending; it is replaced by the authoritative server message on success.
- Search: request cancellation/debouncing, paginated results, message actions in search, server results with no fabricated posts.
- Pinned notices: collapsible; pinned messages can navigate to a currently loaded item.
- Reporting: explicit reason selection, optional note, one request at a time.
- Profile editor: compact sheet with deliberate save; no public profile API changes.
- Deleted messages: no reaction/edit/reply affordances.
- Tests: gesture threshold, deleted-message action policy, Tehran local dates/clocks, timeline clustering.

## Pre-release automated checks

Run from the `android/` directory:

```bash
./gradlew testDirectDebugUnitTest --no-daemon
./gradlew assembleDirectDebug --no-daemon
```

These commands are **required**; adding tests and checking Kotlin delimiters is not equivalent to successful compilation.

## Physical-phone acceptance matrix

| Scenario | Expected |
| --- | --- |
| 360dp and 412dp RTL phones | No clipped message, sheet or composer; long texts wrap |
| Tap ordinary message | Inline reaction tray appears next to that message |
| Tap same/another message | Toggles the old tray or moves the tray to new message |
| Hold a message | Compact actions sheet; copy/reply/react; role-specific edit, delete, pin and report |
| Swipe either horizontal direction | Reply preview opens; chat can still scroll vertically |
| Reply to an older message | Keyboard focuses; quote label and excerpt are visible |
| Tap quote to a loaded item | Scrolls to original message; does not crash if not loaded |
| React then tap same emoji | React toggles off; count follows API response |
| React while offline | No fake success; recoverable network error |
| Send, slow server, or network failure | Pending bubble, progress, retry and cancel; no duplicate send |
| Edit own message | Existing text in composer, save and cancel clear the edit state |
| Delete own message | Confirmation, no deleted-message actions afterward |
| Moderator pins and unpins | Pinned notice updates and jump action works |
| Report another user | Select reason, optional note, confirm, cannot double-submit |
| 100+ messages with pagination | Older messages load while preserving scroll anchor |
| Search with rapid query changes | No stale results; pagination does not duplicate messages |
| Midnight in Asia/Tehran | Date separator and times use Tehran local Jalali/Persian output |
| Keyboard & gesture nav | Input and buttons remain above IME and system navbar |
| Dark/light theme, font scaling | Sufficient contrast and no overlapping controls |
| Loss of connectivity / expired auth | Clear error and retry where API allows |

## Backend boundary

The existing Django forum supports text, reactions, replies, edit/delete, reporting, pinned messages, search and sync. This redesign intentionally does **not** pretend that WhatsApp-style files, voice, GIFs, presence, read receipts or media calls have been implemented: these would require a separate, secure server-side feature specification, upload and moderation rules.

## Release confidence

Native UI changes and commits are present. This file is a QA checklist, **not** evidence that the APK was built or tested on a phone.
