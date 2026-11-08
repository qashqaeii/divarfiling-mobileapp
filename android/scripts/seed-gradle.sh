#!/usr/bin/env bash
# Seeds Gradle 8.7 into the local/CI Wrapper cache so ./gradlew skips CDN download.
set -euo pipefail

ANDROID_ROOT="$(cd "$(dirname "$0")/.." && pwd)"
DEFAULT_ZIP="$ANDROID_ROOT/gradle/distributions/gradle-8.7-bin.zip"
ZIP_PATH="${1:-}"

if [[ -z "$ZIP_PATH" ]]; then
  if [[ -f "$DEFAULT_ZIP" ]]; then
    ZIP_PATH="$DEFAULT_ZIP"
  else
    echo "Usage: $0 [/path/to/gradle-8.7-bin.zip]" >&2
    echo "Or place zip at: $DEFAULT_ZIP" >&2
    exit 1
  fi
fi

# Hash for distributionUrl=https://services.gradle.org/distributions/gradle-8.7-bin.zip
HASH_DIR="bhs2wmbdwecv87pi65oeuq5iu"
GRADLE_HOME="${GRADLE_USER_HOME:-$HOME/.gradle}"
DEST="$GRADLE_HOME/wrapper/dists/gradle-8.7-bin/$HASH_DIR"

mkdir -p "$DEST"
cp -f "$ZIP_PATH" "$DEST/gradle-8.7-bin.zip"
touch "$DEST/gradle-8.7-bin.zip.ok"

echo "Seeded Gradle 8.7 into: $DEST"
