#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
command -v cargo >/dev/null || { echo "Rust cargo is required for TinyASR native build" >&2; exit 1; }
command -v cargo-ndk >/dev/null || { echo "Install cargo-ndk for TinyASR Android build" >&2; exit 1; }
root="$PWD"
output="$root/app/build/generated/tinyasr/jniLibs"
mkdir -p "$output"
# Remove stale 32-bit artifacts from previous builds.
rm -rf "$output/armeabi-v7a"
# cargo-ndk invokes cargo metadata before forwarding build options, so it must
# run from the wrapper crate directory (not the Android Gradle project root).
cd native/tinyasr-jni
if [ -n "${ANDROID_HOME:-}" ] && [ -d "$ANDROID_HOME/ndk/27.2.12479018" ]; then
  export ANDROID_NDK_HOME="$ANDROID_HOME/ndk/27.2.12479018"
fi
export RUSTFLAGS="${RUSTFLAGS:-} -C link-arg=-Wl,-z,max-page-size=16384"
cargo ndk -t arm64-v8a -t x86_64 --platform 26 -o "$output" build --release
for arch in arm64-v8a x86_64; do
  test -s "$output/$arch/libdivarfiling_tinyasr.so"
done
