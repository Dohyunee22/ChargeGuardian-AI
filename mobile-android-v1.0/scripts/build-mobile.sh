#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
if [[ -x ./gradlew ]]; then
    RUN=(./gradlew)
elif command -v gradle >/dev/null 2>&1; then
    RUN=(gradle)
else
    echo 'Gradle 9.3.1 is required. Open the project in Android Studio (Panda 3 Patch 1 or later).'
    exit 1
fi
"${RUN[@]}" --version
"${RUN[@]}" :core:check :app:lintDebug :app:assembleDebug
APK=app/build/outputs/apk/debug/app-debug.apk
test -s "$APK"
echo "Debug APK: $PWD/$APK"
