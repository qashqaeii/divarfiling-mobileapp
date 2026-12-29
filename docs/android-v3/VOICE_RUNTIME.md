# Voice runtime — TinyASR v10 native Android + local browser WASM

Android now uses the successful Jibik native Rust/JNI design for Persian dictation,
CRM smart commands, and speech-to-text in the public assistant. It does not depend on
Android SpeechRecognizer, Google speech, WebView microphone capture, or audio upload.

* Exact Jibik engine pin: `dkaraush/tinyasr@39021c5372df3d311c9968583c60331e03ab097b`.
* Persian-only `fa.tzf.gz` (35,815,700 bytes) and `silero_vad.onnx.gz`
  (1,936,861 bytes) are downloaded from the same commit, verified against the
  pinned Git blob checksums, decompressed with size limits, and installed in
  private no-backup files. Subsequent sessions work offline.
* 16kHz mono PCM16, streaming partials from the cached native model, actual PCM
  level waveform, a final session flush, explicit stop/cancel and a 30-second
  record limit. Dictation never auto-ends because of a pause; the public
  question flow retains a 2-second post-speech endpoint.
* One microphone/inference session at a time; screen dismissal/background
  and superseded sessions cancel pending audio and callbacks.
* Existing CRM parse/preview/confirmation remains intact. Public product
  questions use only the completed text and the existing public-assistant
  quotas/CSRF endpoint. There is no native automatic TTS.

## Build and installation

Android SDK 35, JDK 17, NDK 27.2.12479018, Rust stable and cargo-ndk 4.1.2:
```sh
rustup target add aarch64-linux-android x86_64-linux-android
cargo install cargo-ndk --version 4.1.2 --locked
sdkmanager --install "ndk;27.2.12479018"
cd android
./gradlew testDirectDebugUnitTest assembleDirectDebug
```
Gradle generates both `arm64-v8a` and `x86_64` JNI libraries before APK packaging.
The generated APK targets 64-bit native ABIs; 32-bit-only devices may not install it.
On Windows use a bash and Android NDK setup which has Cargo on PATH.
The first model installation needs HTTPS access to raw.githubusercontent.com.
Deploy the matching web main (collectstatic) before testing public assistant text
handoff. Browser dictation uses the existing first-party verified WASM/model
manifest; the browser ABI/weights intentionally remain those already staged for web.

## Physical-device acceptance before distribution

Check Galaxy A14 and another ARM64 device: first download progress, offline
second run, mic permission denial, short and long speech, Persian numbers
(especially millions/billions and property dimensions), silence, manual stop,
field switching, cancellation during download, background, release/R8 and
16KB page-size compatibility. Confirm raw audio is never sent and no CRM
action occurs until the existing UI confirmation. Real microphone accuracy,
memory and latency require physical-device testing. Review the upstream
GPL-3.0-or-later distribution obligations before shipping the native library.
