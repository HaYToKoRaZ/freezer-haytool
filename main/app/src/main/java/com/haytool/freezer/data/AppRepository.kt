package com.haytool.freezer.data

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Build
import com.haytool.freezer.core.FreezerDeviceAdminReceiver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

object AppRepository {

    suspend fun loadInstalledApps(context: Context): List<AppInfo> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val selfPkg = context.packageName
        val flags = PackageManager.MATCH_DISABLED_COMPONENTS or PackageManager.MATCH_UNINSTALLED_PACKAGES

        val rawApps = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getInstalledApplications(PackageManager.ApplicationInfoFlags.of(flags.toLong()))
        } else {
            @Suppress("DEPRECATION")
            pm.getInstalledApplications(flags)
        }

        rawApps.asSequence()
            .filter { it.packageName != selfPkg }
            .map { info ->
                val label = runCatching { pm.getApplicationLabel(info).toString() }
                    .getOrDefault(info.packageName)
                val isSystem = (info.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                val isFrozen = isApplicationFrozen(context, pm, info)
                val installTime = runCatching {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        pm.getPackageInfo(info.packageName, PackageManager.PackageInfoFlags.of(0)).firstInstallTime
                    } else {
                        @Suppress("DEPRECATION")
                        pm.getPackageInfo(info.packageName, 0).firstInstallTime
                    }
                }.getOrDefault(0L)
                val apkSize = runCatching {
                    info.sourceDir?.let { File(it).length() } ?: 0L
                }.getOrDefault(0L)
                AppInfo(
                    packageName = info.packageName,
                    label = label,
                    isSystemApp = isSystem,
                    isFrozen = isFrozen,
                    firstInstallTime = installTime,
                    apkSizeBytes = apkSize
                )
            }
            .sortedWith(
                compareByDescending<AppInfo> { it.isFrozen }
                    .thenBy(String.CASE_INSENSITIVE_ORDER) { it.label }
            )
            .toList()
    }

    fun isAppFrozen(context: Context, packageName: String): Boolean {
        val pm = context.packageManager
        return try {
            val flags = PackageManager.MATCH_DISABLED_COMPONENTS or PackageManager.MATCH_UNINSTALLED_PACKAGES
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getApplicationInfo(packageName, PackageManager.ApplicationInfoFlags.of(flags.toLong()))
            } else {
                @Suppress("DEPRECATION")
                pm.getApplicationInfo(packageName, flags)
            }
            isApplicationFrozen(context, pm, info)
        } catch (_: Exception) {
            isHiddenByDeviceOwner(context, packageName)
        }
    }

    fun getAppLabel(context: Context, packageName: String): String {
        val pm = context.packageManager
        return try {
            val flags = PackageManager.MATCH_DISABLED_COMPONENTS or PackageManager.MATCH_UNINSTALLED_PACKAGES
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getApplicationInfo(packageName, PackageManager.ApplicationInfoFlags.of(flags.toLong()))
            } else {
                @Suppress("DEPRECATION")
                pm.getApplicationInfo(packageName, flags)
            }
            pm.getApplicationLabel(info).toString()
        } catch (_: Exception) {
            packageName
        }
    }

    fun getAppIcon(context: Context, packageName: String): Drawable? {
        val pm = context.packageManager
        return try {
            pm.getApplicationIcon(packageName)
        } catch (_: Exception) {
            null
        }
    }

    private fun isApplicationFrozen(
        context: Context,
        pm: PackageManager,
        info: ApplicationInfo
    ): Boolean {
        if (!info.enabled) return true
        val state = runCatching { pm.getApplicationEnabledSetting(info.packageName) }
            .getOrDefault(PackageManager.COMPONENT_ENABLED_STATE_DEFAULT)
        if (state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED ||
            state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER ||
            state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_UNTIL_USED
        ) {
            return true
        }
        return isHiddenByDeviceOwner(context, info.packageName)
    }

    private fun isHiddenByDeviceOwner(context: Context, packageName: String): Boolean {
        return try {
            val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
            if (dpm != null && dpm.isDeviceOwnerApp(context.packageName)) {
                val admin = ComponentName(context, FreezerDeviceAdminReceiver::class.java)
                dpm.isApplicationHidden(admin, packageName)
            } else {
                false
            }
        } catch (_: Exception) {
            false
        }
    }
}
