HELIO_VERSION := 1.0
HELIO_VERSION_DISPLAY := 1.0
HELIO_BUILD_TYPE := UNOFFICIAL
HELIO_BUILD_VARIANT := vanilla

PRODUCT_SYSTEM_PROPERTIES += \
    ro.helio.android.version=16 \
    ro.helio.lineage.version=23.2 \
    ro.helio.version=$(HELIO_VERSION) \
    ro.helio.version.display=$(HELIO_VERSION_DISPLAY) \
    ro.helio.buildtype=$(HELIO_BUILD_TYPE) \
    ro.helio.build.variant=$(HELIO_BUILD_VARIANT) \
    ro.modversion=HelioOS-$(HELIO_VERSION)
