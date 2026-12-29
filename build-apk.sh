#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
SDK="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-}}"
: "${SDK:?Set ANDROID_HOME to Android SDK}"
BT="$SDK/build-tools/35.0.0"
PL="$SDK/platforms/android-35/android.jar"

OUT=build/manual
rm -rf "$OUT"
mkdir -p "$OUT"/{classes,dex,res}
"$BT/aapt2" compile --dir app/src/main/res -o "$OUT/resources.zip"
"$BT/aapt2" link -I "$PL" --manifest app/src/main/AndroidManifest.xml -o "$OUT/base.apk" --java "$OUT/res" "$OUT/resources.zip"
mapfile -t SOURCES < <(find app/src/main/java "$OUT/res" -name '*.java')
javac -source 8 -target 8 -bootclasspath "$PL:$BT/core-lambda-stubs.jar" -d "$OUT/classes" "${SOURCES[@]}"
mapfile -t CLASSES < <(find "$OUT/classes" -name '*.class')
"$BT/d8" --release --lib "$PL" --min-api 26 --output "$OUT/dex" "${CLASSES[@]}"
cp "$OUT/base.apk" "$OUT/unsigned.apk"
(cd "$OUT/dex" && zip -q ../unsigned.apk classes.dex)
"$BT/zipalign" -f 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"
echo "Unsigned APK: $OUT/aligned.apk"
