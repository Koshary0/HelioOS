#!/bin/bash
set -e
cd "${ANDROID_BUILD_TOP:-$(pwd)}"
GSI_DIR="device/helio/gsi"
mkdir -p "$GSI_DIR"
cat > "$GSI_DIR/helio_gsi_arm64.mk" <<'MK'
$(call inherit-product, $(SRC_TARGET_DIR)/product/core_64_bit.mk)
$(call inherit-product, $(SRC_TARGET_DIR)/product/aosp_base_telephony.mk)
$(call inherit-product, vendor/lineage/config/common_full_phone.mk)
PRODUCT_NAME := helio_gsi_arm64
PRODUCT_DEVICE := generic_arm64
PRODUCT_BRAND := HelioOS
PRODUCT_MODEL := HelioOS GSI
PRODUCT_MANUFACTURER := HelioOS
PRODUCT_SYSTEM_DEFAULT_PROPERTIES += ro.system.helio.gsi=true
BUILD_BROKEN_DUP_RULES := true
MK
cat > "$GSI_DIR/AndroidProducts.mk" <<'MK'
PRODUCT_MAKEFILES := $(LOCAL_DIR)/helio_gsi_arm64.mk
COMMON_LUNCH_CHOICES := helio_gsi_arm64-userdebug
MK
source build/envsetup.sh
lunch helio_gsi_arm64-userdebug
m systemimage -j"$(nproc --all)"
echo "GSI system image: $ANDROID_PRODUCT_OUT/system.img"
echo "Boot it without flashing: install DSU Sideloader on the device, select this system.img, and reboot into the DSU session. A normal reboot returns to the installed system."
