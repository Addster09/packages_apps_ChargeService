#
# Copyright (C) 2026 Addster09
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
# http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.
#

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
