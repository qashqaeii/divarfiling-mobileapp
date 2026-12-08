#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
root="$PWD/build/voice-lab/tiny-ava"
revision=cfc21c2fda8c5808096db5e5fbb6d10ff36adbbf
mkdir -p "$root"
git -C "$root" init -q
git -C "$root" fetch --depth=1 https://github.com/mallahyari/tiny-ava.git "$revision"
git -C "$root" checkout --detach FETCH_HEAD
test "$(git -C "$root" rev-parse HEAD)" = "$revision"
git -C "$root" lfs pull
src="$root/android-app/app/src/main"
out="$PWD/build/voice-lab/ava-bundle"
mkdir -p "$out/java/com/oncillaai/tinyava" "$out/assets"
cp -R "$src/java/com/oncillaai/tinyava/engine" "$src/java/com/oncillaai/tinyava/data" "$out/java/com/oncillaai/tinyava/"
cp -R "$src/assets/models" "$out/assets/"
for file in g2p_encoder.onnx g2p_decoder.onnx tiny-ava-v2.onnx en/lexicon_en.tsv; do
  test "$(wc -c < "$out/assets/models/$file")" -gt 100000
done
mkdir -p "$out/assets/licenses"
cp "$root/LICENSE" "$out/assets/licenses/tiny-ava-LICENSE.txt"
printf '%s\n' 'Powered by tiny-ava (Mehdi Allahyari / OncillaAI)' 'https://huggingface.co/mehdi-hf/tiny-ava' 'Model weights: CC BY 4.0; code: Apache-2.0.' 'Persian G2P: mehdi-hf/persian-g2p-tiny (MIT); English lexicon: n4ze3m/tiny-voca.' > "$out/assets/licenses/tiny-ava-NOTICE.txt"
