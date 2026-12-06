PRODUCT_PACKAGES += \
    HelioAccentOverlay

ifeq ($(HELIO_GMS_VARIANT),gapps)
include vendor/helio/config/gms.mk
endif
