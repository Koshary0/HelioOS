PRODUCT_PACKAGES += \
    HelioParts \
    AxThemePicker \
    AxWallpaperEffects \
    AxDiagnostics \
    GameSpace

ifneq ($(TARGET_HELIO_EXCLUDE_AXIONPARTS),true)
PRODUCT_PACKAGES += \
    AxionParts \
    AxQuickLook
endif

ifneq ($(TARGET_HELIO_EXCLUDE_BCR),true)
PRODUCT_PACKAGES += BCR
endif

ifneq ($(TARGET_HELIO_EXCLUDE_SANDBOX),true)
PRODUCT_PACKAGES += \
    AxSandbox \
    AppLocker
endif
