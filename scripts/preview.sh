#!/bin/bash
set -e
LUNCH_COMBO="${1:?Usage: preview.sh <lunch-combo> [serial]}"
SERIAL="${2:-}"
cd "${ANDROID_BUILD_TOP:-$(pwd)}"
source build/envsetup.sh
lunch "$LUNCH_COMBO"
m HelioParts AxionParts AxQuickLook
PRODUCT_OUT="$(get_build_var PRODUCT_OUT)"
for app in HelioParts AxionParts; do
    apk="$(find "$PRODUCT_OUT" -path "*priv-app/$app/$app.apk" -print -quit)"
    if [ -n "$apk" ]; then
        echo "Built: $apk"
        if [ -n "$SERIAL" ]; then
            adb -s "$SERIAL" install -r "$apk" || echo "Install failed for $app (signature or privilege restrictions); the APK above can be pushed to an emulator system image instead."
        else
            adb install -r "$apk" || echo "Install failed for $app (signature or privilege restrictions); the APK above can be pushed to an emulator system image instead."
        fi
    else
        echo "APK not found for $app under $PRODUCT_OUT"
    fi
done
