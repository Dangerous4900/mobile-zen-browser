package com.example.downloads

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import java.util.concurrent.ConcurrentHashMap

/**
 * Foreground service (dataSync) keeping downloads alive even when the user closes/swipes away
 * the app Activity. Tapping the foreground notification opens MainActivity directly into the
 * fullscreen expanded Box Downloads section.
 */
class ZenDownloadService : Service() {

    private var wakeLock: PowerManager.WakeLock? = null
    private val handler = Handler(Looper.getMainLooper())

    private val renewWakeLockRunnable = object : Runnable {
        override fun run() {
            if (hasRunningDownloads()) {
                runCatching { wakeLock?.acquire(WAKE_LOCK_MS) }
                handler.postDelayed(this, WAKE_LOCK_RENEW_MS)
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        instance = this
        ensureChannel()
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "ZenBrowser:BackgroundDownload").apply {
            setReferenceCounted(false)
        }
        promoteForeground(buildSummaryNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                activeEntries.clear()
                releaseWakeLock()
                ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_SYNC -> {
                if (activeEntries.isEmpty()) {
                    releaseWakeLock()
                    ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
                    stopSelf()
                    return START_NOT_STICKY
                }
                refreshNotificationAndWakeLock()
            }
            else -> {
                if (activeEntries.isEmpty()) {
                    releaseWakeLock()
                    ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
                    stopSelf()
                    return START_NOT_STICKY
                }
                refreshNotificationAndWakeLock()
            }
        }
        return START_STICKY
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        // Keep downloads running smoothly even if the user closes/swipes away the app from Recents.
        if (activeEntries.isNotEmpty()) {
            refreshNotificationAndWakeLock()
        } else {
            releaseWakeLock()
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    private fun refreshNotificationAndWakeLock() {
        if (hasRunningDownloads()) {
            runCatching {
                wakeLock?.acquire(WAKE_LOCK_MS)
            }
            handler.removeCallbacks(renewWakeLockRunnable)
            handler.postDelayed(renewWakeLockRunnable, WAKE_LOCK_RENEW_MS)
        } else {
            handler.removeCallbacks(renewWakeLockRunnable)
            releaseWakeLock()
        }
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIF_ID, buildSummaryNotification())
    }

    private fun promoteForeground(notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceCompat.startForeground(
                this,
                NOTIF_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            startForeground(NOTIF_ID, notification)
        }
    }

    private fun buildSummaryNotification(): Notification {
        val entries = activeEntries.values.toList()
        // When there is a single active/paused download, render that exact download's rich notification
        // (with Pause/Resume & Cancel actions + progress) right inside the foreground notification ID
        // so Android only ever displays ONE notification for the download.
        if (entries.size == 1) {
            val single = entries.first()
            ZenDownloader.cancelNotification(this, single.id)
            return ZenDownloader.buildProgressNotification(
                context = this,
                id = single.id,
                fileName = single.fileName,
                done = single.done,
                total = single.total,
                speed = single.speed,
                isPaused = single.isPaused
            )
        }
        val running = entries.filter { !it.isPaused }
        val title = when {
            running.size > 1 -> "Downloading ${running.size} files in background"
            entries.isNotEmpty() -> "${entries.size} downloads paused"
            else -> "Preparing download"
        }
        val subtitle = when {
            running.size > 1 -> {
                val totalSpeed = running.sumOf { it.speed }
                if (totalSpeed > 0) "${ZenDownloader.formatBytes(totalSpeed)}/s • Tap to view Downloads"
                else "Tap to open Downloads"
            }
            else -> "Tap to view Downloads"
        }
        val indeterminate = running.isNotEmpty()

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(
                if (running.isEmpty() && entries.isNotEmpty()) android.R.drawable.ic_media_pause
                else android.R.drawable.stat_sys_download
            )
            .setContentTitle(title)
            .setContentText(subtitle)
            .setOnlyAlertOnce(true)
            .setOngoing(true)
            .setShowWhen(false)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setProgress(0, 0, indeterminate)
            .setContentIntent(ZenDownloader.createOpenDownloadsBoxPendingIntent(this, NOTIF_ID))
            .build()
    }

    private fun ensureChannel() {
        ZenDownloader.ensureChannel(this)
    }

    private fun releaseWakeLock() {
        runCatching {
            if (wakeLock?.isHeld == true) {
                wakeLock?.release()
            }
        }
    }

    override fun onDestroy() {
        instance = null
        handler.removeCallbacks(renewWakeLockRunnable)
        releaseWakeLock()
        super.onDestroy()
    }

    data class DownloadTrackEntry(
        val id: String,
        val fileName: String,
        val done: Long,
        val total: Long,
        val speed: Long,
        val isPaused: Boolean
    )

    companion object {
        const val ACTION_SYNC = "com.example.downloads.SERVICE_SYNC"
        const val ACTION_STOP = "com.example.downloads.SERVICE_STOP"
        private const val CHANNEL_ID = ZenDownloader.CHANNEL_ID
        const val NOTIF_ID = 4301
        private const val WAKE_LOCK_MS = 15 * 60 * 1000L
        private const val WAKE_LOCK_RENEW_MS = 5 * 60 * 1000L

        @Volatile
        private var instance: ZenDownloadService? = null

        private val activeEntries = ConcurrentHashMap<String, DownloadTrackEntry>()
        private val lastUiNotifyMs = ConcurrentHashMap<String, Long>()

        private fun hasRunningDownloads(): Boolean = activeEntries.values.any { !it.isPaused }

        fun activeDownloadCount(): Int = activeEntries.size

        fun hasAnyEntries(): Boolean = activeEntries.isNotEmpty()

        fun isRunning(): Boolean = instance != null

        fun sync(
            context: Context,
            id: String,
            fileName: String,
            done: Long,
            total: Long,
            speed: Long,
            isPaused: Boolean,
            force: Boolean = false
        ) {
            val app = context.applicationContext
            activeEntries[id] = DownloadTrackEntry(
                id = id,
                fileName = fileName.ifBlank { "Download" },
                done = done,
                total = total,
                speed = speed,
                isPaused = isPaused
            )
            val now = System.currentTimeMillis()
            val prev = lastUiNotifyMs[id] ?: 0L
            if (!force && instance != null && (now - prev) < 450L) {
                return
            }
            lastUiNotifyMs[id] = now

            val running = instance
            if (running != null) {
                running.handler.post {
                    running.refreshNotificationAndWakeLock()
                }
                return
            }
            val i = Intent(app, ZenDownloadService::class.java).setAction(ACTION_SYNC)
            runCatching {
                ContextCompat.startForegroundService(app, i)
            }
        }

        fun remove(context: Context, id: String) {
            val app = context.applicationContext
            activeEntries.remove(id)
            lastUiNotifyMs.remove(id)
            val running = instance
            if (activeEntries.isEmpty()) {
                if (running != null) {
                    running.handler.post {
                        if (activeEntries.isEmpty()) {
                            running.releaseWakeLock()
                            ServiceCompat.stopForeground(running, ServiceCompat.STOP_FOREGROUND_REMOVE)
                            running.stopSelf()
                        } else {
                            running.refreshNotificationAndWakeLock()
                        }
                    }
                } else {
                    runCatching {
                        androidx.core.app.NotificationManagerCompat.from(app).cancel(NOTIF_ID)
                    }
                    runCatching {
                        app.stopService(Intent(app, ZenDownloadService::class.java))
                    }
                }
            } else if (running != null) {
                running.handler.post {
                    running.refreshNotificationAndWakeLock()
                }
            }
        }

        fun stopAll(context: Context) {
            activeEntries.clear()
            lastUiNotifyMs.clear()
            val app = context.applicationContext
            runCatching {
                app.stopService(Intent(app, ZenDownloadService::class.java))
            }
        }
    }
}
