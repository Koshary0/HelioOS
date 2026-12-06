#!/bin/bash
set -e
SOURCE_DIR="${1:-$HOME/android/helio}"
CERT_DIR="${2:-$SOURCE_DIR/vendor/helio-priv/keys}"
SUBJECT="/CN=HelioOS/O=HelioOS/C=EG"
mkdir -p "$CERT_DIR"
for key in releasekey platform shared media networkstack verity otakey testkey sdk_sandbox bluetooth nfc; do
    if [ ! -f "$CERT_DIR/$key.pk8" ]; then
        "$SOURCE_DIR/development/tools/make_key" "$CERT_DIR/$key" "$SUBJECT"
    fi
done
ls -l "$CERT_DIR"
