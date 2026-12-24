package com.haytool.freezer.core

import android.app.admin.DeviceAdminReceiver

/**
 * Opsiyonel Device Owner (ADB) desteği:
 * adb shell dpm set-device-owner com.haytool.freezer/.core.FreezerDeviceAdminReceiver
 */
class FreezerDeviceAdminReceiver : DeviceAdminReceiver()
