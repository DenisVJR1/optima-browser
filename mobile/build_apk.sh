#!/usr/bin/env bash
# Builds the Optima Browser mobile APK without Gradle.
# Requires: JDK 17+, Android SDK with build-tools;34.0.0 and platforms;android-34.
#
#   export JAVA_HOME=/path/to/jdk17
#   export ANDROID_HOME=/path/to/android-sdk
#   ./build_apk.sh
set -euo pipefail

HERE="$(cd "$(dirname "$0")" && pwd)"
BUILD="$HERE/build"
OUT="$HERE/releases"
BT="$ANDROID_HOME/build-tools/34.0.0"
PLATFORM="$ANDROID_HOME/platforms/android-34/android.jar"
MIN_API=24

rm -rf "$BUILD"
mkdir -p "$BUILD/gen" "$BUILD/classes" "$OUT"

"$BT/aapt2" compile --dir "$HERE/res" -o "$BUILD/res.zip"
"$BT/aapt2" link \
    -o "$BUILD/base.apk" \
    -I "$PLATFORM" \
    --manifest "$HERE/AndroidManifest.xml" \
    -R "$BUILD/res.zip" \
    --java "$BUILD/gen" \
    --auto-add-overlay

find "$HERE/java" "$BUILD/gen" -name "*.java" > "$BUILD/sources.txt"
javac -source 8 -target 8 \
    -bootclasspath "$PLATFORM:$BT/core-lambda-stubs.jar" \
    -classpath "$PLATFORM" \
    -d "$BUILD/classes" \
    @"$BUILD/sources.txt"

"$BT/d8" --release --lib "$PLATFORM" --min-api "$MIN_API" \
    --output "$BUILD" $(find "$BUILD/classes" -name "*.class")

cd "$BUILD"
cp base.apk unsigned.apk
zip -qj unsigned.apk classes.dex
mkdir -p assets
cp "$HERE/assets/start.html" assets/
zip -qr unsigned.apk assets

"$BT/zipalign" -f -p 4 unsigned.apk aligned.apk

KEYSTORE="${OPTIMA_KEYSTORE:-$HOME/.optima-mobile.keystore}"
if [ ! -f "$KEYSTORE" ]; then
    keytool -genkeypair -keystore "$KEYSTORE" -storepass optima -keypass optima \
        -alias optima -keyalg RSA -keysize 2048 -validity 10000 \
        -dname "CN=Optima Browser Mobile, O=Optima, C=UA"
fi
"$BT/apksigner" sign --ks "$KEYSTORE" --ks-pass pass:optima \
    --min-sdk-version "$MIN_API" --out "$OUT/OptimaBrowser-mobile-v1.0.apk" aligned.apk

"$BT/aapt" dump badging "$OUT/OptimaBrowser-mobile-v1.0.apk" | head -5
echo "APK: $OUT/OptimaBrowser-mobile-v1.0.apk"
