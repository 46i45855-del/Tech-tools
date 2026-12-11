#!/usr/bin/env bash
# Builds Tech Tools without Gradle: aapt2, javac, d8, zipalign, apksigner.
# Needs ANDROID_HOME pointing at an Android SDK with platform 34 and build-tools.
set -euo pipefail

here="$(cd "$(dirname "$0")" && pwd)"
cd "$here"

: "${ANDROID_HOME:?ANDROID_HOME is not set}"
VERSION_NAME="${VERSION_NAME:-1.0}"
VERSION_NAME="${VERSION_NAME#v}"
VERSION_CODE="${VERSION_CODE:-1}"

BT="$(ls -d "$ANDROID_HOME"/build-tools/* | sort -V | tail -1)"
AJ="$ANDROID_HOME/platforms/android-34/android.jar"
if [ ! -f "$AJ" ]; then
  echo "android-34 platform is missing; install it with: sdkmanager 'platforms;android-34'" >&2
  exit 1
fi

OUT="$here/build"
rm -rf "$OUT"
mkdir -p "$OUT/gen" "$OUT/classes" "$OUT/dex"

"$BT/aapt2" compile --dir app/res -o "$OUT/res.zip"
"$BT/aapt2" link -o "$OUT/base.apk" -I "$AJ" --manifest app/AndroidManifest.xml \
  --java "$OUT/gen" --min-sdk-version 24 --target-sdk-version 34 \
  --version-code "$VERSION_CODE" --version-name "$VERSION_NAME" "$OUT/res.zip"

javac -encoding UTF-8 -source 8 -target 8 -bootclasspath "$AJ" -d "$OUT/classes" \
  app/src/com/techtools/*.java "$OUT/gen/com/techtools/R.java"

"$BT/d8" --lib "$AJ" --min-api 24 --output "$OUT/dex" $(find "$OUT/classes" -name '*.class')

( cd "$OUT/dex" && zip -q ../base.apk classes.dex )
"$BT/zipalign" -f -p 4 "$OUT/base.apk" "$OUT/aligned.apk"

UNSIGNED="$OUT/TechTools-${VERSION_NAME}-unsigned.apk"
mv "$OUT/aligned.apk" "$UNSIGNED"

if [ -n "${KEYSTORE_PATH:-}" ] && [ -f "${KEYSTORE_PATH}" ]; then
  "$BT/apksigner" sign --ks "$KEYSTORE_PATH" \
    --ks-pass "pass:${KEYSTORE_PASSWORD:?KEYSTORE_PASSWORD is not set}" \
    --key-pass "pass:${KEY_PASSWORD:-$KEYSTORE_PASSWORD}" \
    --out "$OUT/TechTools-${VERSION_NAME}.apk" "$UNSIGNED"
  "$BT/apksigner" verify --print-certs "$OUT/TechTools-${VERSION_NAME}.apk"
  echo "Signed APK: $OUT/TechTools-${VERSION_NAME}.apk"
else
  echo "No keystore given, so the APK is unsigned: $UNSIGNED" >&2
  echo "Set KEYSTORE_PATH (and KEYSTORE_PASSWORD) to sign it." >&2
fi
