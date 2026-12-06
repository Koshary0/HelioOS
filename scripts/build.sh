#!/bin/bash
set -e
DEVICE="${1:?usage: build.sh <device-codename> [vanilla|gapps] [source-dir]}"
FLAVOUR="${2:-vanilla}"
SOURCE_DIR="${3:-$HOME/android/helio}"
cd "$SOURCE_DIR"
source build/envsetup.sh
source vendor/helio/build/envsetup.sh
helio "$DEVICE" userdebug "$FLAVOUR"
