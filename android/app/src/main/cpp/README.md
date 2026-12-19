# TinyASR Android native build

The JNI bridge in `tinyasr_jni.c` uses the **version 8** public C API from
`dkaraush/tinyasr` pinned at commit
`4171b3adb0b5fbeb99864435910d21cc40057652`.

This source file alone is **not** a working Android runtime. Before enabling
the new voice pipeline:

1. Cross-compile upstream Rust crate as a `staticlib` for Android arm64-v8a
   (`aarch64-linux-android`) with a compatible NDK and Rust target.
2. Link the resulting `libtinyasr.a` with `tinyasr_jni.c` through CMake into
   `libdf_tinyasr.so`, and package it under `jniLibs/arm64-v8a`.
3. Verify the resulting .so exports the five JNI symbols defined here, and
   smoke-test model loading on a physical ARM64 Android device.
4. Supply a **verified uncompressed** Lombalo `.tzf` and Silero VAD
   `.onnx` (not the upstream `.gz` assets) through `VoiceModelStore`.
5. Wire `TinyAsrNativeRuntime` into `SpeechRecognizerManager` only after
   successful device tests; do not enable a false-ready flag.

The Rust archive must be compiled against Android's target ABI, not copied
from a Linux desktop build. Never put the unverified native library in the
release APK. Test recording permissions, interruption, memory pressure,
multiple sessions and Persian recognition before rollout.

Tiny-Ava is a separate ONNX Runtime Android integration; this folder does
not provide its synthesizer, Persian G2P models, or frontend.
