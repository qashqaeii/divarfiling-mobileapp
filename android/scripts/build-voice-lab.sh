#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
: "${SDK:?Android SDK is required}"
NDK="$SDK/ndk/27.2.12479018"
TOOLCHAIN="$NDK/toolchains/llvm/prebuilt/linux-x86_64/bin"
DEST="${VOICE_LAB_TINYASR_ROOT:-$ROOT/build/voice-lab/tinyasr}"
REV=4171b3adb0b5fbeb99864435910d21cc40057652
test -x "$TOOLCHAIN/aarch64-linux-android26-clang"
mkdir -p "$(dirname "$DEST")"
if [ ! -d "$DEST/.git" ]; then
  git init "$DEST"
  git -C "$DEST" remote add origin https://github.com/dkaraush/tinyasr.git
fi
git -C "$DEST" fetch --depth 1 origin "$REV"
git -C "$DEST" checkout --detach "$REV"
rustup target add aarch64-linux-android
export CARGO_TARGET_AARCH64_LINUX_ANDROID_LINKER="$TOOLCHAIN/aarch64-linux-android26-clang"
export CARGO_TARGET_DIR="$DEST/target"
cargo build --manifest-path "$DEST/Cargo.toml" --release --target aarch64-linux-android --features c-api
test -s "$DEST/target/aarch64-linux-android/release/libtinyasr.a"
