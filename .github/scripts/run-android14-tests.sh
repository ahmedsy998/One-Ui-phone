#!/bin/sh
set -eu

if ! command -v adb >/dev/null 2>&1; then
    SDK_ROOT="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-/usr/local/lib/android/sdk}}"
    export PATH="$SDK_ROOT/platform-tools:$PATH"
fi

adb wait-for-device

for i in $(seq 1 90); do
    BOOT_COMPLETED=$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r' || true)

    if [ "$BOOT_COMPLETED" = "1" ]; then
        echo "Android emulator boot completed successfully."
        break
    fi

    if [ "$i" -eq 90 ]; then
        echo "Android emulator failed to boot within the timeout."
        exit 1
    fi

    sleep 2
done

adb shell input keyevent 82 || true

./gradlew :app:connectedDebugAndroidTest --stacktrace
