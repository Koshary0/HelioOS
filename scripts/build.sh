#!/bin/bash
set -e
DEVICE="${1:?usage: build.sh <device-codename> [source-dir]}"
SOURCE_DIR="${2:-$HOME/android/helio}"
cd "$SOURCE_DIR"
source build/envsetup.sh
source vendor/helio/build/envsetup.sh
helio "$DEVICE" userdebug
