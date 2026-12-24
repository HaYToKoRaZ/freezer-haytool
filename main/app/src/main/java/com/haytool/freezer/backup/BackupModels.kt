package com.haytool.freezer.backup

import com.haytool.freezer.profiles.FreezeProfile

data class WidgetBackupEntry(
    val packageName: String,
    val label: String,
    val order: Int
)

data class BackupPayload(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val appVersion: String,
    val exportedAtIso: String,
    val preferredBackend: String,
    val languageTag: String,
    val frozenPackages: List<String>,
    val widgets: List<WidgetBackupEntry>,
    val profiles: List<FreezeProfile> = emptyList()
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 2
    }
}
