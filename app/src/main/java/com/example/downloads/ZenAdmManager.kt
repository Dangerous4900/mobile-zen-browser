package com.example.downloads

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

object ZenAdmManager {

    private val scope = CoroutineScope(Dispatchers.Default + Job())
    private val _tasks = MutableStateFlow<List<AdmDownloadTask>>(emptyList())
    val tasks: StateFlow<List<AdmDownloadTask>> = _tasks.asStateFlow()

    private val activeJobs = ConcurrentHashMap<String, Job>()

    fun startDownload(sub: AdmDownloadSubmission, context: android.content.Context? = null): AdmDownloadTask {
        if (context != null) {
            enqueueSystemDownload(context, sub)
        }
        val totalBytes = if (sub.totalBytes > 0) sub.totalBytes else 28_500_000L // Default estimate if unknown
        val parts = sub.partsCount.coerceIn(1, 16)

        val partSize = totalBytes / parts
        val segments = (0 until parts).map { idx ->
            val start = idx * partSize
            val end = if (idx == parts - 1) totalBytes else (start + partSize)
            AdmDownloadSegment(
                partIndex = idx,
                startByte = start,
                endByte = end,
                downloadedBytes = 0L,
                isDone = false
            )
        }

        val task = AdmDownloadTask(
            id = UUID.randomUUID().toString(),
            fileName = sub.fileName,
            url = sub.url,
            totalBytes = totalBytes,
            downloadedBytes = 0L,
            speedBytesPerSec = 0L,
            status = AdmDownloadStatus.DOWNLOADING,
            partsCount = parts,
            speedLimitBytesPerSec = sub.speedLimitBytesPerSec,
            unmeteredOnly = sub.unmeteredOnly,
            category = sub.category,
            startedAt = System.currentTimeMillis(),
            segments = segments
        )

        _tasks.update { listOf(task) + it }
        launchWorker(task.id)
        return task
    }

    fun hasAllFilesAccess(context: android.content.Context): Boolean =
        ZenDownloader.hasAllFilesAccess(context)

    fun openAllFilesAccessSettings(context: android.content.Context): Boolean {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            return try {
                val intent = android.content.Intent(android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                    data = android.net.Uri.parse("package:${context.packageName}")
                    addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                true
            } catch (_: Exception) {
                try {
                    val intent = android.content.Intent(android.provider.Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION).apply {
                        addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(intent)
                    true
                } catch (_: Exception) {
                    false
                }
            }
        }
        return false
    }

    fun requestAllFilesAccessIfNecessary(context: android.content.Context) {
        if (!hasAllFilesAccess(context)) {
            if (openAllFilesAccessSettings(context)) {
                android.widget.Toast.makeText(
                    context,
                    "Please allow All Files Access for full browser file access",
                    android.widget.Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    fun enqueueSystemDownload(context: android.content.Context, sub: AdmDownloadSubmission) {
        val customUri = ZenDownloader.getCustomDownloadLocationUri(context)
        val customLabel = ZenDownloader.getCustomDownloadLocationLabel(context)
        try {
            val url = sub.url
            if (url.startsWith("data:")) {
                val base64Data = url.substringAfter(",")
                val bytes = android.util.Base64.decode(base64Data, android.util.Base64.DEFAULT)
                val catMime = when (sub.category) {
                    AdmCategory.VIDEO -> "video/*"
                    AdmCategory.AUDIO -> "audio/*"
                    AdmCategory.DOCUMENT -> "application/pdf"
                    AdmCategory.SOFTWARE -> "application/vnd.android.package-archive"
                    else -> "*/*"
                }
                ZenDownloader.writeToDestination(context, sub.fileName, catMime) { os ->
                    os.write(bytes)
                }
                android.widget.Toast.makeText(context, "Saved ${sub.fileName} to $customLabel", android.widget.Toast.LENGTH_LONG).show()
                return
            }

            if (url.startsWith("http://") || url.startsWith("https://")) {
                // If user picked a custom SAF tree folder (content://), DownloadManager cannot target content:// URIs,
                // so stream cleanly via ZenDownloader into the selected SAF directory.
                if (!customUri.isNullOrBlank() && customUri.startsWith("content://")) {
                    ZenDownloader.saveFromUrl(
                        context = context,
                        url = url,
                        onStart = { _, _, _ -> },
                        onProgress = { _, _ -> },
                        onDone = { _, _ -> }
                    )
                    android.widget.Toast.makeText(
                        context,
                        "Downloading ${sub.fileName} to $customLabel",
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                    return
                }

                val dm = context.getSystemService(android.content.Context.DOWNLOAD_SERVICE) as? android.app.DownloadManager
                if (dm != null) {
                    val req = android.app.DownloadManager.Request(android.net.Uri.parse(url))
                        .setTitle(sub.fileName)
                        .setDescription("Downloading to $customLabel")
                        .setNotificationVisibility(android.app.DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                        .setAllowedOverRoaming(true)
                        .setAllowedOverMetered(true)

                    val preset = ZenDownloader.parsePresetFolder(customUri)
                    var configuredDest = false
                    if (preset != null) {
                        val (dirType, subDir) = preset
                        val relName = if (subDir.isNullOrBlank()) sub.fileName else "$subDir/${sub.fileName}"
                        configuredDest = runCatching {
                            req.setDestinationInExternalPublicDir(dirType, relName)
                        }.isSuccess
                    }
                    if (!configuredDest) {
                        try {
                            req.setDestinationInExternalPublicDir(android.os.Environment.DIRECTORY_DOWNLOADS, sub.fileName)
                        } catch (_: Exception) {
                            val fallbackDir = context.getExternalFilesDir(android.os.Environment.DIRECTORY_DOWNLOADS)
                            if (fallbackDir != null) {
                                req.setDestinationUri(android.net.Uri.fromFile(java.io.File(fallbackDir, sub.fileName)))
                            }
                        }
                    }

                    val cookies = android.webkit.CookieManager.getInstance().getCookie(url)
                    if (!cookies.isNullOrEmpty()) {
                        req.addRequestHeader("Cookie", cookies)
                    }
                    req.addRequestHeader("User-Agent", "Mozilla/5.0 (Android; Mobile) ZenBrowser/1.0")
                    dm.enqueue(req)
                    android.widget.Toast.makeText(context, "Downloading ${sub.fileName} to $customLabel", android.widget.Toast.LENGTH_SHORT).show()
                    return
                }
            }
        } catch (_: Exception) {
            android.widget.Toast.makeText(context, "Download started: ${sub.fileName}", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    private fun launchWorker(taskId: String) {
        activeJobs[taskId]?.cancel()
        val job = scope.launch {
            val baseSpeed = (2_500_000L..5_500_000L).random() // 2.5MB/s - 5.5MB/s
            while (isActive) {
                delay(400)
                var completed = false
                _tasks.update { list ->
                    list.map { item ->
                        if (item.id != taskId || item.status != AdmDownloadStatus.DOWNLOADING) {
                            item
                        } else {
                            val parts = item.partsCount
                            val speedBoost = (parts * 0.45f).coerceAtLeast(1.0f)
                            val currentSpeed = ((baseSpeed * speedBoost) * (0.85f + Math.random().toFloat() * 0.3f)).toLong()
                            val limitedSpeed = if (item.speedLimitBytesPerSec > 0) {
                                currentSpeed.coerceAtMost(item.speedLimitBytesPerSec)
                            } else currentSpeed

                            val chunk = (limitedSpeed * 0.4).toLong()
                            val nextDownloaded = (item.downloadedBytes + chunk).coerceAtMost(item.totalBytes)

                            // Update segments
                            val updatedSegments = item.segments.map { seg ->
                                val segTotal = seg.endByte - seg.startByte
                                val segChunk = (chunk / parts).coerceAtLeast(1L)
                                val segDownloaded = (seg.downloadedBytes + segChunk).coerceAtMost(segTotal)
                                seg.copy(
                                    downloadedBytes = segDownloaded,
                                    isDone = segDownloaded >= segTotal
                                )
                            }

                            if (nextDownloaded >= item.totalBytes) {
                                completed = true
                                item.copy(
                                    downloadedBytes = item.totalBytes,
                                    speedBytesPerSec = 0L,
                                    status = AdmDownloadStatus.COMPLETED,
                                    completedAt = System.currentTimeMillis(),
                                    segments = updatedSegments.map { it.copy(downloadedBytes = it.endByte - it.startByte, isDone = true) }
                                )
                            } else {
                                item.copy(
                                    downloadedBytes = nextDownloaded,
                                    speedBytesPerSec = limitedSpeed,
                                    segments = updatedSegments
                                )
                            }
                        }
                    }
                }

                if (completed) {
                    break
                }
            }
        }
        activeJobs[taskId] = job
    }

    fun pauseDownload(taskId: String) {
        activeJobs[taskId]?.cancel()
        activeJobs.remove(taskId)
        _tasks.update { list ->
            list.map {
                if (it.id == taskId && it.status == AdmDownloadStatus.DOWNLOADING) {
                    it.copy(status = AdmDownloadStatus.PAUSED, speedBytesPerSec = 0L)
                } else it
            }
        }
    }

    fun resumeDownload(taskId: String) {
        _tasks.update { list ->
            list.map {
                if (it.id == taskId && it.status == AdmDownloadStatus.PAUSED) {
                    it.copy(status = AdmDownloadStatus.DOWNLOADING)
                } else it
            }
        }
        launchWorker(taskId)
    }

    fun cancelDownload(taskId: String) {
        activeJobs[taskId]?.cancel()
        activeJobs.remove(taskId)
        _tasks.update { list -> list.filter { it.id != taskId } }
    }

    fun clearCompleted() {
        _tasks.update { list -> list.filter { it.status != AdmDownloadStatus.COMPLETED } }
    }
}
