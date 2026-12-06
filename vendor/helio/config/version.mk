HELIO_VERSION := 1.0
HELIO_BUILD_TYPE ?= UNOFFICIAL
HELIO_GMS_VARIANT := vanilla
HELIO_VERSION_DISPLAY := $(HELIO_VERSION)-$(HELIO_BUILD_TYPE)-$(HELIO_GMS_VARIANT)

PRODUCT_SYSTEM_PROPERTIES += \
    ro.helio.android.version=16 \
    ro.helio.lineage.version=23.2 \
    ro.helio.version=$(HELIO_VERSION) \
    ro.helio.version.display=$(HELIO_VERSION_DISPLAY) \
    ro.helio.buildtype=$(HELIO_BUILD_TYPE) \
    ro.helio.build.variant=$(HELIO_GMS_VARIANT) \
    ro.modversion=HelioOS-$(HELIO_VERSION_DISPLAY)
