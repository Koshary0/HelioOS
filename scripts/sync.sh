#!/bin/bash
set -e
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"
SOURCE_DIR="${1:-$HOME/android/helio}"
mkdir -p "$SOURCE_DIR"
cd "$SOURCE_DIR"
repo init -u https://github.com/LineageOS/android.git -b lineage-23.2 --git-lfs --no-clone-bundle
mkdir -p .repo/local_manifests
cp "$PROJECT_DIR/manifest/helio.xml" .repo/local_manifests/helio.xml
repo sync -c -j"$(nproc --all)"
