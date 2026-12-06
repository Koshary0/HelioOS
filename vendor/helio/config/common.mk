include vendor/helio/config/version.mk
include vendor/helio/config/packages.mk
include vendor/helio/config/ota.mk
include vendor/helio/config/dolby.mk
include vendor/helio/config/performance.mk

DEVICE_PACKAGE_OVERLAYS += vendor/helio/overlay/common

SYSTEM_EXT_PRIVATE_SEPOLICY_DIRS += vendor/helio/sepolicy/system_ext/private

HELIO_BOOTANIMATION := $(firstword $(wildcard vendor/helio/bootanimation/$(TARGET_SCREEN_WIDTH)/bootanimation.zip) vendor/helio/bootanimation/1080/bootanimation.zip)

PRODUCT_COPY_FILES += \
    $(HELIO_BOOTANIMATION):$(TARGET_COPY_OUT_SYSTEM)/media/bootanimation.zip \
    vendor/helio/prebuilt/common/addon.d/50-helio.sh:$(TARGET_COPY_OUT_SYSTEM)/addon.d/50-helio.sh \
    vendor/helio/prebuilt/common/etc/permissions/privapp-permissions-bcr.xml:$(TARGET_COPY_OUT_SYSTEM)/etc/permissions/privapp-permissions-bcr.xml

PRODUCT_SYSTEM_PROPERTIES += \
    ro.config.ringtone=Callisto.ogg \
    ro.config.notification_sound=Argon.ogg \
    ro.config.alarm_alert=Timer.ogg
