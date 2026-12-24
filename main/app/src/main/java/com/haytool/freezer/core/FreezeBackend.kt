package com.haytool.freezer.core

enum class FreezeBackend {
    AUTO,
    ROOT,
    SHIZUKU,
    DEVICE_OWNER
}

data class FreezeResult(
    val success: Boolean,
    val newFrozenState: Boolean,
    val backendUsed: FreezeBackend? = null,
    val errorMessage: String? = null
)

data class BackendStatus(
    val rootAvailable: Boolean,
    val shizukuRunning: Boolean,
    val shizukuGranted: Boolean,
    val deviceOwnerActive: Boolean,
    val resolvedBackend: FreezeBackend?
)
