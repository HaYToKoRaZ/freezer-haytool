package com.haytool.freezer.backup

import android.content.Context
import android.net.Uri
import com.haytool.freezer.BuildConfig
import com.haytool.freezer.data.AppRepository
import com.haytool.freezer.data.PrefsStore
import com.haytool.freezer.i18n.LocaleManager
import com.haytool.freezer.profiles.ProfileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object BackupManager {

    fun defaultBackupFileName(): String {
        val stamp = SimpleDateFormat("yyyy-MM-dd_HH-mm", Locale.US).format(Date())
        return "freezer_haytool_backup_$stamp.json"
    }

    suspend fun collectCurrentPayload(context: Context): BackupPayload = withContext(Dispatchers.IO) {
        val apps = AppRepository.loadInstalledApps(context)
        val frozenPackages = apps.filter { it.isFrozen }.map { it.packageName }
        val widgets = PrefsStore.getAllWidgetMappings(context).mapIndexed { index, entry ->
            WidgetBackupEntry(
                packageName = entry.packageName,
                label = entry.label,
                order = index
            )
        }
        val iso = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).format(Date())
        BackupPayload(
            appVersion = BuildConfig.VERSION_NAME,
            exportedAtIso = iso,
            preferredBackend = PrefsStore.getPreferredBackend(context).name,
            languageTag = LocaleManager.getCurrentLanguage().tag,
            frozenPackages = frozenPackages,
            widgets = widgets,
            profiles = ProfileRepository.getAll(context)
        )
    }

    suspend fun exportToUri(context: Context, uri: Uri): BackupPayload = withContext(Dispatchers.IO) {
        val payload = collectCurrentPayload(context)
        val json = toJson(payload).toString(2)
        context.contentResolver.openOutputStream(uri)?.use { stream ->
            OutputStreamWriter(stream, Charsets.UTF_8).use { writer ->
                writer.write(json)
            }
        } ?: error("Cannot open output stream for backup URI")
        payload
    }

    suspend fun importFromUri(context: Context, uri: Uri): BackupPayload = withContext(Dispatchers.IO) {
        val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
            BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
        } ?: error("Cannot open input stream for backup URI")
        fromJson(JSONObject(raw))
    }

    fun toJson(payload: BackupPayload): JSONObject {
        val frozenArray = JSONArray()
        payload.frozenPackages.forEach { frozenArray.put(it) }

        val widgetsArray = JSONArray()
        payload.widgets.forEach { w ->
            widgetsArray.put(
                JSONObject().apply {
                    put("packageName", w.packageName)
                    put("label", w.label)
                    put("order", w.order)
                }
            )
        }

        return JSONObject().apply {
            put("schemaVersion", payload.schemaVersion)
            put("appVersion", payload.appVersion)
            put("exportedAtIso", payload.exportedAtIso)
            put("preferredBackend", payload.preferredBackend)
            put("languageTag", payload.languageTag)
            put("frozenPackages", frozenArray)
            put("widgets", widgetsArray)
            put("profiles", ProfileRepository.toJsonArray(payload.profiles))
        }
    }

    fun fromJson(obj: JSONObject): BackupPayload {
        val frozenList = mutableListOf<String>()
        val frozenArr = obj.optJSONArray("frozenPackages")
        if (frozenArr != null) {
            for (i in 0 until frozenArr.length()) {
                val pkg = frozenArr.optString(i, "")
                if (pkg.isNotBlank()) frozenList.add(pkg)
            }
        }

        val widgetList = mutableListOf<WidgetBackupEntry>()
        val widgetsArr = obj.optJSONArray("widgets")
        if (widgetsArr != null) {
            for (i in 0 until widgetsArr.length()) {
                val item = widgetsArr.optJSONObject(i) ?: continue
                val pkg = item.optString("packageName", "")
                if (pkg.isBlank()) continue
                widgetList.add(
                    WidgetBackupEntry(
                        packageName = pkg,
                        label = item.optString("label", pkg),
                        order = item.optInt("order", i)
                    )
                )
            }
        }

        return BackupPayload(
            schemaVersion = obj.optInt("schemaVersion", BackupPayload.CURRENT_SCHEMA_VERSION),
            appVersion = obj.optString("appVersion", "0.1.0"),
            exportedAtIso = obj.optString("exportedAtIso", ""),
            preferredBackend = obj.optString("preferredBackend", "AUTO"),
            languageTag = obj.optString("languageTag", ""),
            frozenPackages = frozenList,
            widgets = widgetList.sortedBy { it.order },
            profiles = obj.optJSONArray("profiles")?.let { ProfileRepository.fromJsonArray(it) }.orEmpty()
        )
    }
}
