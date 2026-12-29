# Native voice

The former v8 C/CMake pilot is retired. Android now uses the Jibik TinyASR v10
Rust/JNI streaming crate at `android/native/tinyasr-jni`. Build via
`android/scripts/build_tinyasr_android.sh` (automatically wired into Gradle).
See `docs/android-v3/VOICE_RUNTIME.md` for current setup, pinned model
artifacts and physical-device acceptance. No CMake, Android SpeechRecognizer
or native TTS is part of the active dictation pipeline.
