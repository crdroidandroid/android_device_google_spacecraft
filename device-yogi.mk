#
# SPDX-FileCopyrightText: 2021 The Android Open-Source Project
# SPDX-FileCopyrightText: The LineageOS Project
# SPDX-FileCopyrightText: The Calyx Institute
# SPDX-License-Identifier: Apache-2.0
#

# Kernel
TARGET_LINUX_KERNEL_VERSION ?= 6.12
TARGET_KERNEL_DEVICE := spacecraft
TARGET_KERNEL_DIR := device/google/$(TARGET_KERNEL_DEVICE)-kernels/$(TARGET_LINUX_KERNEL_VERSION)-yogi

ifneq ($(TARGET_BOOTS_16K),true)
ifneq ($(wildcard $(TARGET_KERNEL_DIR)/16kb/),)
PRODUCT_16K_DEVELOPER_OPTION := true
endif
endif

# Inherit from malibu
include device/google/malibu/common.mk

# Foldable device state policy provider
PRODUCT_SYSTEM_SERVER_JARS_EXTRA += \
    system_ext:yogi-services

# Extreme Charging
PRODUCT_PACKAGES += \
    ExtremeCharging

# IMS
PRODUCT_PACKAGES += \
    android.hardware.telephony.ims.prebuilt.xml

# Overlays
PRODUCT_PACKAGES += \
    FrameworkResOverlayProductSpacecraft \
    SafetyRegulatoryInfoOverlayProductSpacecraft \
    SystemUIGoogleOverlayVendorSpacecraft

PRODUCT_PACKAGES += \
    DMServiceOverlayVendorYogi \
    FrameworkResOverlayProductYogi \
    FrameworkResOverlayVendorYogi \
    GRilServiceOverlayYogi \
    LargeScreenConfigOverlayYogi \
    PixelDisplayServiceOverlayProductYogi \
    PixelNfcOverlayYogi \
    PixelSystemServiceOverlayProductYogi \
    PixelUwbOverlayPKK4 \
    PixelWifiOverlay2026Yogi \
    SettingsYogiOverlay \
    SystemUIGoogleOverlayProductYogi \
    SystemUIGoogleOverlayVendorYogi

PRODUCT_PACKAGES += \
    ApertureOverlayYogi

# PowerShare
include hardware/google/pixel/powershare/device.mk

# Preinstalled packages
PRODUCT_COPY_FILES += \
    $(DEVICE_PATH)/sysconfig/preinstalled-packages-prebuilt-product.xml:$(TARGET_COPY_OUT_PRODUCT)/etc/sysconfig/preinstalled-packages-prebuilt-product.xml \
    $(DEVICE_PATH)/sysconfig/preinstalled-packages-prebuilt-system_ext.xml:$(TARGET_COPY_OUT_SYSTEM_EXT)/etc/sysconfig/preinstalled-packages-prebuilt-system_ext.xml

# Properties
TARGET_PRODUCT_PROP += $(DEVICE_PATH)/$(DEVICE_CODENAME)/product.prop
TARGET_SYSTEM_EXT_PROP += $(DEVICE_PATH)/$(DEVICE_CODENAME)/system_ext.prop
TARGET_VENDOR_PROP += $(DEVICE_PATH)/$(DEVICE_CODENAME)/vendor.prop

# Recovery
PRODUCT_COPY_FILES += \
    $(DEVICE_PATH)/recovery/init.recovery.device.rc:$(TARGET_COPY_OUT_RECOVERY)/root/init.recovery.yogi.rc \
    $(TARGET_KERNEL_DIR)/aoc_tbn_service_dev.ko:$(TARGET_COPY_OUT_RECOVERY)/root/modules/touch/aoc_tbn_service_dev.ko \
    $(TARGET_KERNEL_DIR)/touch_bus_negotiator.ko:$(TARGET_COPY_OUT_RECOVERY)/root/modules/touch/touch_bus_negotiator.ko \
    $(TARGET_KERNEL_DIR)/heatmap.ko:$(TARGET_COPY_OUT_RECOVERY)/root/modules/touch/heatmap.ko \
    $(TARGET_KERNEL_DIR)/touch_offload.ko:$(TARGET_COPY_OUT_RECOVERY)/root/modules/touch/touch_offload.ko \
    $(TARGET_KERNEL_DIR)/goog_touch_interface.ko:$(TARGET_COPY_OUT_RECOVERY)/root/modules/touch/goog_touch_interface.ko \
    $(TARGET_KERNEL_DIR)/fst2.ko:$(TARGET_COPY_OUT_RECOVERY)/root/modules/touch/fst2.ko \
    $(TARGET_KERNEL_DIR)/sec_touch.ko:$(TARGET_COPY_OUT_RECOVERY)/root/modules/touch/sec_touch.ko \
    $(VENDOR_PATH)/proprietary/vendor/firmware/st_fts.ubin:$(TARGET_COPY_OUT_RECOVERY)/root/lib/firmware/st_fts.ubin \
    $(VENDOR_PATH)/proprietary/vendor/firmware/s6e3ft0_img.bin:$(TARGET_COPY_OUT_RECOVERY)/root/lib/firmware/s6e3ft0_img.bin \
    $(VENDOR_PATH)/proprietary/vendor/firmware/s6e3ft0_img_vrr.bin:$(TARGET_COPY_OUT_RECOVERY)/root/lib/firmware/s6e3ft0_img_vrr.bin

# Satellite
PRODUCT_COPY_FILES += \
    $(DEVICE_PATH)/conf/allowlist_satellite.xml:$(TARGET_COPY_OUT_PRODUCT)/etc/sysconfig/allowlist_satellite.xml \
    frameworks/native/data/etc/android.hardware.telephony.satellite.xml:$(TARGET_COPY_OUT_PRODUCT)/etc/permissions/android.hardware.telephony.satellite.xml

# Soong namespaces
PRODUCT_SOONG_NAMESPACES += \
    $(DEVICE_PATH)

# Thread HAL
PRODUCT_PACKAGES += \
    com.android.hardware.threadnetwork

$(call soong_config_set,threadnetwork_apex,init_rc_namespace,device/google/spacecraft)

# VINTF
DEVICE_PRODUCT_COMPATIBILITY_MATRIX_FILE += \
    $(DEVICE_PATH)/vintf/device_framework_matrix_product.xml
