#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
if [ -x ./gradlew ]; then
    GRADLE=./gradlew
elif command -v gradle >/dev/null 2>&1; then
    GRADLE=gradle
else
    echo 'BLOCKED: Gradle 8.7 or a generated Gradle wrapper is required.' >&2
    exit 2
fi
if [ ! -f local.properties ] && [ -z "${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}" ]; then
    echo 'BLOCKED: Configure Android SDK 34 in Android Studio or set ANDROID_HOME.' >&2
    exit 2
fi
"$GRADLE" --version
"$GRADLE" --no-daemon :core:check :app:assembleDebug :app:lintDebug
APK=app/build/outputs/apk/debug/app-debug.apk
test -f "$APK"
shasum -a 256 "$APK"
echo 'Android compile/lint completed. Stationary emulator acceptance remains separate.'
