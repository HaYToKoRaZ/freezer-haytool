package com.haytool.freezer.data

data class AppInfo(
    val packageName: String,
    val label: String,
    val isSystemApp: Boolean,
    val isFrozen: Boolean,
    val firstInstallTime: Long = 0L,
    val apkSizeBytes: Long = 0L
)
