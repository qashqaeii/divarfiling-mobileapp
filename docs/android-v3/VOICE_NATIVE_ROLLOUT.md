# Native voice rollout — implementation status

## Required product architecture

- Capture: `NativePcmCapture` (Android AudioRecord, mono 16 kHz PCM16 -> Float32).
- ASR: same upstream `dkaraush/tinyasr` engine and Lombalo `en-fa.tzf` weights as the Django web voice runtime; native Android ARM64 build via NDK/JNI, with Silero VAD.
- TTS: same pinned Tiny-Ava model/voice assets as Django web, with a verified Android inference runtime and native AudioTrack playback.
- UI: existing Compose microphone sheet, real audio levels, partial/final transcripts, explicit stop/cancel, accessibility and lifecycle cleanup.
- Storage: `VoiceModelStore` installs HTTPS same-origin model assets into private app storage using pinned SHA-256 and atomic rename.

## Implemented

- `NativePcmCapture.kt`: microphone capture and RMS; not yet wired to an ASR runtime.
- `VoiceModelStore.kt`: safe model download/verification; not yet wired to a model manifest.
- Existing dictation uses Android `SpeechRecognizer`, **not** TinyASR.
- Conversation and speech synthesis still use the existing WebView-based runtime.

## Release blockers (do not claim completed)

1. Build and link upstream TinyASR native sources for Android ARM64 via CMake/NDK and JNI, preserving exact feature processing, sample rate, model format and streaming semantics.
2. Produce and validate the native Silero VAD inference path.
3. Confirm Tiny-Ava model format, Android-compatible runtime, Persian phonemizer/G2P and voice parity; add PCM playback with interruption support.
4. Publish immutable same-origin model URLs with actual SHA-256 values; the web `models.json` currently has `ready:false` and missing SHA-256 values. Do not invent hashes.
5. Wire capture/model lifecycle into `SpeechRecognizerManager` and both dictation/conversation paths, then remove WebView/Android SpeechRecognizer fallbacks **only after** parity tests pass.
6. Verify upstream GPL-3.0-or-later and Tiny-Ava distribution terms before distributing bundled native code and weights.
7. Build CI and test on physical ARM64 Android devices (permission denial, background, interruption, repeated sessions, low memory, slow download, no network, Persian STT accuracy, TTS pronunciation, model checksum failure).

**Security:** never upload raw audio without an explicit product decision and user consent. No silent fallback to Google speech or browser runtime should be represented as native on-device ASR.
