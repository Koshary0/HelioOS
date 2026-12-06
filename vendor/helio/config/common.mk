$(call inherit-product, vendor/lineage/config/common_full_phone.mk)

include vendor/helio/config/version.mk
include vendor/helio/config/packages.mk
include vendor/helio/config/ota.mk

DEVICE_PACKAGE_OVERLAYS += vendor/helio/overlay/common

PRODUCT_COPY_FILES += \
    vendor/helio/bootanimation/bootanimation.zip:$(TARGET_COPY_OUT_SYSTEM)/media/bootanimation.zip
