#!/bin/bash
set -e
SOURCE_DIR="${1:-$HOME/android/helio}"
mkdir -p "$SOURCE_DIR"
cd "$SOURCE_DIR"
repo init -u https://github.com/Koshary0/android.git -b lineage-23.2 --git-lfs --no-clone-bundle
repo sync -c -j"$(nproc --all)"
