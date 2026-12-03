#!/usr/bin/env bash
set -euo pipefail
umask 077
ZIP="${1:-$HOME/Downloads/ChargeGuardian-Mobile-Connected-v1.0.zip}"
[[ -f "$ZIP" ]] || { echo "Missing ZIP: $ZIP" >&2; exit 1; }
ZIP="$(cd "$(dirname "$ZIP")" && pwd)/$(basename "$ZIP")"
if [[ "$(uname -s)" != Darwin ]]; then echo 'This helper targets macOS.' >&2; exit 1; fi
JDK="$(/usr/libexec/java_home -v 17 2>/dev/null || true)"
[[ -x "$JDK/bin/java" ]] || { echo 'Install a JDK 17 (e.g. Eclipse Temurin 17), then rerun.' >&2; exit 1; }
export JAVA_HOME="$JDK" PATH="$JDK/bin:$PATH"
SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/Library/Android/sdk}}"
export ANDROID_HOME="$SDK" ANDROID_SDK_ROOT="$SDK"
[[ -f "$SDK/platforms/android-37/android.jar" && -x "$SDK/build-tools/36.0.0/apksigner" ]] || { echo 'In Android Studio > SDK Manager, install Android API 37 and Android SDK Build-Tools 36.0.0 (Show Package Details). Then rerun.' >&2; exit 1; }
BASE="$HOME/Desktop/ChargeGuardian-Mobile-Builds"
mkdir -p "$BASE"
WORK="$(mktemp -d "$BASE/build-XXXXXXXX")"
echo "Build directory: $WORK"
unzip -tq "$ZIP"
unzip -q "$ZIP" -d "$WORK"
cd "$WORK/ChargeGuardian-Mobile"
shasum -a 256 -c validation/SOURCE_MANIFEST.sha256
# Use a pinned Gradle distribution and verify the official distribution checksum.
GVER=9.3.1
GZIP="$WORK/gradle-$GVER-bin.zip"
URL="https://services.gradle.org/distributions/gradle-$GVER-bin.zip"
curl --fail --location --retry 2 --connect-timeout 20 -o "$GZIP.sha256" "$URL.sha256"
curl --fail --location --retry 2 --connect-timeout 20 -o "$GZIP" "$URL"
EXPECTED="$(tr -d '[:space:]' < "$GZIP.sha256")"
[[ "$EXPECTED" =~ ^[a-fA-F0-9]{64}$ ]]
ACTUAL="$(shasum -a 256 "$GZIP" | awk '{print $1}')"
[[ "$ACTUAL" == "$EXPECTED" ]] || { echo 'Gradle checksum mismatch' >&2; exit 1; }
unzip -q "$GZIP" -d "$WORK"
GRADLE="$WORK/gradle-$GVER/bin/gradle"
"$GRADLE" --no-daemon --version
"$GRADLE" --no-daemon :core:check :app:lintDebug :app:assembleDebug 2>&1 | tee "$WORK/build.log"
APK="$PWD/app/build/outputs/apk/debug/app-debug.apk"
[[ -s "$APK" ]]
"$SDK/build-tools/36.0.0/apksigner" verify --verbose --print-certs "$APK" | tee "$WORK/signature.log"
"$SDK/build-tools/36.0.0/aapt" dump badging "$APK" > "$WORK/apk-info.txt"
grep -F "package: name='com.chargeguardian.mobile'" "$WORK/apk-info.txt"
grep -Fx "sdkVersion:'28'" "$WORK/apk-info.txt"
grep -Fx "targetSdkVersion:'37'" "$WORK/apk-info.txt"
OUT="$WORK/ChargeGuardian-Mobile-v1.0-debug.apk"
cp "$APK" "$OUT"
shasum -a 256 "$OUT" | tee "$WORK/APK_SHA256.txt"
echo "APK BUILD AND SIGNATURE CHECK COMPLETE"
echo "$OUT"
open -R "$OUT"
