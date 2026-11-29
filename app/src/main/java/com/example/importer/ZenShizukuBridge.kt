package com.example.importer

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.IBinder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import rikka.shizuku.Shizuku
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.atomic.AtomicInteger
import kotlin.coroutines.resume

object ZenShizukuBridge {
    private const val SHIZUKU_MANAGER_PKG = "moe.shizuku.privileged.api"
    private val nextRequestCode = AtomicInteger(4001)
    private const val SERVICE_SUFFIX = "zen_browser_importer"

    fun isShizukuAppInstalled(context: Context): Boolean {
        return runCatching {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(SHIZUKU_MANAGER_PKG, 0)
            true
        }.getOrDefault(false)
    }

    fun isBinderAlive(): Boolean = runCatching { Shizuku.pingBinder() }.getOrDefault(false)

    fun hasShizukuPermission(): Boolean {
        if (!isBinderAlive()) return false
        return runCatching {
            !Shizuku.isPreV11() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        }.getOrDefault(false)
    }

    fun getStatus(context: Context): ShizukuBridgeStatus {
        if (!isBinderAlive()) {
            return if (isShizukuAppInstalled(context)) {
                ShizukuBridgeStatus.SERVICE_NOT_RUNNING
            } else {
                ShizukuBridgeStatus.NOT_INSTALLED
            }
        }
        if (!hasShizukuPermission()) {
            return ShizukuBridgeStatus.PERMISSION_REQUIRED
        }
        val uid = runCatching { Shizuku.getUid() }.getOrDefault(2000)
        return if (uid == 0) ShizukuBridgeStatus.READY_ROOT else ShizukuBridgeStatus.READY_ADB_SHELL
    }

    fun openShizukuApp(context: Context): Boolean {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(SHIZUKU_MANAGER_PKG)
        return if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launchIntent)
            true
        } else {
            runCatching {
                val fallback = Intent(
                    Intent.ACTION_VIEW,
                    android.net.Uri.parse("https://shizuku.rikka.app/guide/setup/")
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(fallback)
                true
            }.getOrDefault(false)
        }
    }

    fun requestPermission(onResult: (Boolean) -> Unit) {
        if (!isBinderAlive()) {
            onResult(false)
            return
        }
        if (hasShizukuPermission()) {
            onResult(true)
            return
        }
        val reqCode = nextRequestCode.getAndIncrement()
        val listener = object : Shizuku.OnRequestPermissionResultListener {
            override fun onRequestPermissionResult(requestCode: Int, grantResult: Int) {
                if (requestCode == reqCode) {
                    Shizuku.removeRequestPermissionResultListener(this)
                    onResult(grantResult == PackageManager.PERMISSION_GRANTED)
                }
            }
        }
        Shizuku.addRequestPermissionResultListener(listener)
        runCatching {
            Shizuku.requestPermission(reqCode)
        }.onFailure {
            Shizuku.removeRequestPermissionResultListener(listener)
            onResult(false)
        }
    }

    private fun buildArgs(context: Context): Shizuku.UserServiceArgs {
        return Shizuku.UserServiceArgs(
            ComponentName(context.packageName, ZenShizukuUserService::class.java.name)
        )
            .daemon(false)
            .processNameSuffix(SERVICE_SUFFIX)
            .debuggable(false)
            .version(1)
    }

    suspend fun <T> withUserService(
        context: Context,
        block: suspend (IZenShizukuService) -> T
    ): T? = withContext(Dispatchers.IO) {
        if (!hasShizukuPermission()) return@withContext null
        val args = buildArgs(context)
        var boundConnection: ServiceConnection? = null
        val service = withTimeoutOrNull(6000L) {
            suspendCancellableCoroutine<IZenShizukuService?> { cont ->
                val conn = object : ServiceConnection {
                    override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
                        val stub = IZenShizukuService.Stub.asInterface(binder)
                        if (cont.isActive) cont.resume(stub)
                    }

                    override fun onServiceDisconnected(name: ComponentName?) {
                        if (cont.isActive) cont.resume(null)
                    }
                }
                boundConnection = conn
                runCatching {
                    Shizuku.bindUserService(args, conn)
                }.onFailure {
                    if (cont.isActive) cont.resume(null)
                }
            }
        }
        try {
            if (service != null) block(service) else null
        } finally {
            boundConnection?.let { conn ->
                runCatching { Shizuku.unbindUserService(args, conn, true) }
            }
        }
    }

    fun copyRemoteFile(service: IZenShizukuService, remotePath: String, destFile: File): Boolean {
        return runCatching {
            val length = service.getFileLength(remotePath)
            if (length <= 0L) return false
            destFile.parentFile?.mkdirs()
            FileOutputStream(destFile).use { fos ->
                var offset = 0L
                val chunkSize = 256 * 1024
                while (offset < length) {
                    val chunk = service.readFileChunk(remotePath, offset, chunkSize)
                    if (chunk == null || chunk.isEmpty()) break
                    fos.write(chunk)
                    offset += chunk.size
                }
            }
            destFile.length() > 0L
        }.getOrDefault(false)
    }
}
