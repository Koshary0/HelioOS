ifneq ($(TARGET_HELIO_EXCLUDE_DOLBY),true)
ifneq ($(wildcard hardware/dolby/dolby.mk),)
$(call inherit-product, hardware/dolby/dolby.mk)
PRODUCT_PACKAGES += HelioRemovePackages
endif
endif
