# ChargeService makefile (placeholder text)

# ChargeService path
CHARGESERVICE_PATH := packages/apps/ChargeService

# Soong Namespace
PRODUCT_SOONG_NAMESPACES += \
   $(CHARGESERVICE_PATH)

# SEPolicy
SYSTEM_EXT_PUBLIC_SEPOLICY_DIRS += $(CHARGESERVICE_PATH)/sepolicy/public
SYSTEM_EXT_PRIVATE_SEPOLICY_DIRS += $(CHARGESERVICE_PATH)/sepolicy/private
BOARD_VENDOR_SEPOLICY_DIRS += $(CHARGESERVICE_PATH)/sepolicy/vendor

# ChargeService
PRODUCT_PACKAGES += \
    ChargeService
