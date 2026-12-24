package com.haytool.freezer.core

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import com.haytool.freezer.data.AppRepository
import com.haytool.freezer.data.PrefsStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit

object FreezerEngine {

    private val SAFE_PACKAGE_REGEX = Regex("^[a-zA-Z0-9._]+$")

    @Volatile
    private var cachedRoot: Boolean? = null

    fun isValidPackageName(packageName: String): Boolean {
        return packageName.isNotBlank() && SAFE_PACKAGE_REGEX.matches(packageName)
    }

    fun isRootAvailable(forceRefresh: Boolean = false): Boolean {
        if (!forceRefresh) {
            cachedRoot?.let { return it }
        }
        val available = try {
            val process = ProcessBuilder("su", "-c", "id")
                .redirectErrorStream(true)
                .start()
            val output = BufferedReader(InputStreamReader(process.inputStream)).use { it.readText() }
            val finished = process.waitFor(4, TimeUnit.SECONDS)
            if (!finished) {
                process.destroyForcibly()
                false
            } else {
                process.exitValue() == 0 && output.contains("uid=0")
            }
        } catch (_: Exception) {
            false
        }
        cachedRoot = available
        return available
    }

    suspend fun testRootDetailed(): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        try {
            val process = ProcessBuilder("su", "-c", "id")
                .redirectErrorStream(true)
                .start()
            val output = BufferedReader(InputStreamReader(process.inputStream)).use { it.readText().trim() }
            val finished = process.waitFor(5, TimeUnit.SECONDS)
            if (!finished) {
                process.destroyForcibly()
                cachedRoot = false
                Pair(false, "Timeout")
            } else {
                val ok = process.exitValue() == 0 && output.contains("uid=0")
                cachedRoot = ok
                Pair(ok, output.ifBlank { "exit=${process.exitValue()}" })
            }
        } catch (e: Exception) {
            cachedRoot = false
            Pair(false, e.message ?: "su not found")
        }
    }

    fun isShizukuRunning(): Boolean {
        return try {
            Shizuku.pingBinder()
        } catch (_: Throwable) {
            false
        }
    }

    fun isShizukuGranted(): Boolean {
        return try {
            if (!Shizuku.pingBinder()) return false
            if (Shizuku.isPreV11()) return false
            Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        } catch (_: Throwable) {
            false
        }
    }

    fun isDeviceOwner(context: Context): Boolean {
        return try {
            val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
            dpm?.isDeviceOwnerApp(context.packageName) == true
        } catch (_: Exception) {
            false
        }
    }

    fun getStatus(context: Context, forceRefreshRoot: Boolean = false): BackendStatus {
        val preferred = PrefsStore.getPreferredBackend(context)
        val root = isRootAvailable(forceRefreshRoot)
        val shizukuRunning = isShizukuRunning()
        val shizukuGranted = shizukuRunning && isShizukuGranted()
        val deviceOwner = isDeviceOwner(context)

        val resolved = when (preferred) {
            FreezeBackend.ROOT -> if (root) FreezeBackend.ROOT else null
            FreezeBackend.SHIZUKU -> if (shizukuGranted) FreezeBackend.SHIZUKU else null
            FreezeBackend.DEVICE_OWNER -> if (deviceOwner) FreezeBackend.DEVICE_OWNER else null
            FreezeBackend.AUTO -> when {
                root -> FreezeBackend.ROOT
                shizukuGranted -> FreezeBackend.SHIZUKU
                deviceOwner -> FreezeBackend.DEVICE_OWNER
                else -> null
            }
        }
        return BackendStatus(
            rootAvailable = root,
            shizukuRunning = shizukuRunning,
            shizukuGranted = shizukuGranted,
            deviceOwnerActive = deviceOwner,
            resolvedBackend = resolved
        )
    }

    suspend fun toggleApp(context: Context, packageName: String): FreezeResult =
        withContext(Dispatchers.IO) {
            val currentlyFrozen = AppRepository.isAppFrozen(context, packageName)
            setFrozen(context, packageName, freeze = !currentlyFrozen)
        }

    suspend fun setFrozen(
        context: Context,
        packageName: String,
        freeze: Boolean
    ): FreezeResult = withContext(Dispatchers.IO) {
        if (!isValidPackageName(packageName)) {
            return@withContext FreezeResult(
                success = false,
                newFrozenState = !freeze,
                errorMessage = "Invalid package name"
            )
        }
        if (packageName == context.packageName) {
            return@withContext FreezeResult(
                success = false,
                newFrozenState = false,
                errorMessage = "Cannot freeze Freezer HaYTooL itself"
            )
        }
        if (freeze && PrefsStore.isProtected(context, packageName)) {
            return@withContext FreezeResult(
                success = false,
                newFrozenState = false,
                errorMessage = "PROTECTED"
            )
        }

        val status = getStatus(context)
        val backend = status.resolvedBackend ?: return@withContext FreezeResult(
            success = false,
            newFrozenState = AppRepository.isAppFrozen(context, packageName),
            errorMessage = "NO_BACKEND"
        )

        val error: String? = when (backend) {
            FreezeBackend.ROOT -> executeRootPm(packageName, freeze)
            FreezeBackend.SHIZUKU -> executeShizukuPm(packageName, freeze)
            FreezeBackend.DEVICE_OWNER -> executeDeviceOwner(context, packageName, freeze)
            FreezeBackend.AUTO -> "NO_BACKEND"
        }

        val verifiedFrozen = AppRepository.isAppFrozen(context, packageName)
        val ok = error == null && (verifiedFrozen == freeze)
        FreezeResult(
            success = ok,
            newFrozenState = verifiedFrozen,
            backendUsed = backend,
            errorMessage = error ?: if (!ok) "State verification failed" else null
        )
    }

    private fun buildPmCommand(packageName: String, freeze: Boolean): String {
        return if (freeze) {
            "pm disable-user --user 0 $packageName"
        } else {
            "pm enable $packageName"
        }
    }

    private fun executeRootPm(packageName: String, freeze: Boolean): String? {
        return try {
            val cmd = buildPmCommand(packageName, freeze)
            val process = ProcessBuilder("su", "-c", cmd)
                .redirectErrorStream(true)
                .start()
            val output = BufferedReader(InputStreamReader(process.inputStream)).use { it.readText().trim() }
            val finished = process.waitFor(8, TimeUnit.SECONDS)
            if (!finished) {
                process.destroyForcibly()
                "Root command timed out"
            } else if (process.exitValue() == 0) {
                null
            } else {
                output.ifBlank { "su exited with code ${process.exitValue()}" }
            }
        } catch (e: Exception) {
            e.message ?: "Root execution failed"
        }
    }

    private fun executeShizukuPm(packageName: String, freeze: Boolean): String? {
        return try {
            val args = if (freeze) {
                arrayOf("pm", "disable-user", "--user", "0", packageName)
            } else {
                arrayOf("pm", "enable", packageName)
            }
            val method = Shizuku::class.java.getDeclaredMethod(
                "newProcess",
                Array<String>::class.java,
                Array<String>::class.java,
                String::class.java
            )
            method.isAccessible = true
            val process = method.invoke(null, args, null, null) as Process
            val output = BufferedReader(InputStreamReader(process.inputStream)).use { it.readText().trim() }
            val errOut = BufferedReader(InputStreamReader(process.errorStream)).use { it.readText().trim() }
            val finished = process.waitFor(8, TimeUnit.SECONDS)
            if (!finished) {
                process.destroyForcibly()
                "Shizuku command timed out"
            } else if (process.exitValue() == 0) {
                null
            } else {
                errOut.ifBlank { output }.ifBlank { "Shizuku exited with code ${process.exitValue()}" }
            }
        } catch (t: Throwable) {
            t.cause?.message ?: t.message ?: "Shizuku execution failed"
        }
    }

    private fun executeDeviceOwner(context: Context, packageName: String, freeze: Boolean): String? {
        return try {
            val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
            val admin = ComponentName(context, FreezerDeviceAdminReceiver::class.java)
            val ok = dpm.setApplicationHidden(admin, packageName, freeze)
            if (ok) null else "DevicePolicyManager rejected hidden state change"
        } catch (e: Exception) {
            e.message ?: "Device Owner execution failed"
        }
    }
}
