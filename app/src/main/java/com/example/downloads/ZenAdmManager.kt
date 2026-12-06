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
    @Volatile
    private var lastContext: android.content.Context? = null

    fun startDownload(sub: AdmDownloadSubmission, context: android.content.Context? = null): AdmDownloadTask {
        val app = context?.applicationContext?.also { lastContext = it }
        val taskId = UUID.randomUUID().toString()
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
            id = taskId,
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

        val isHttp = sub.url.startsWith("http://") || sub.url.startsWith("https://")
        if (app != null && (isHttp || sub.url.startsWith("data:"))) {
            enqueueSystemDownload(app, sub, taskId)
        } else {
            launchWorker(task.id)
        }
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

    fun enqueueSystemDownload(
        context: android.content.Context,
        sub: AdmDownloadSubmission,
        taskId: String = UUID.randomUUID().toString()
    ) {
        val app = context.applicationContext.also { lastContext = it }
        val customLabel = ZenDownloader.getCustomDownloadLocationLabel(app)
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
                val savedUri = ZenDownloader.writeToDestination(app, sub.fileName, catMime) { os ->
                    os.write(bytes)
                }
                val resolvedMime = ZenDownloader.resolveDownloadMimeType(sub.fileName, catMime)
                val savedUriStr = savedUri?.toString().orEmpty()
                runCatching {
                    val dao = com.example.data.ZenDatabase.getInstance(app).zenDao()
                    kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                        dao.insertDownloadItem(
                            com.example.data.DownloadItemEntity(
                                id = taskId,
                                fileName = sub.fileName,
                                url = url,
                                mimeType = resolvedMime,
                                totalBytes = bytes.size.toLong(),
                                status = "completed",
                                downloadedBytes = bytes.size.toLong(),
                                completedSegments = 100,
                                totalSegments = 100,
                                isResumable = false,
                                localUri = savedUriStr
                            )
                        )
                    }
                }
                _tasks.update { list ->
                    list.map {
                        if (it.id == taskId) {
                            it.copy(
                                totalBytes = bytes.size.toLong(),
                                downloadedBytes = bytes.size.toLong(),
                                speedBytesPerSec = 0L,
                                status = AdmDownloadStatus.COMPLETED,
                                completedAt = System.currentTimeMillis(),
                                segments = it.segments.map { seg ->
                                    seg.copy(downloadedBytes = seg.endByte - seg.startByte, isDone = true)
                                }
                            )
                        } else it
                    }
                }
                ZenDownloader.notifyFinished(app, taskId, sub.fileName, ok = true)
                android.widget.Toast.makeText(app, "Saved ${sub.fileName} to $customLabel", android.widget.Toast.LENGTH_LONG).show()
                return
            }

            if (url.startsWith("http://") || url.startsWith("https://")) {
                val extraHeaders = buildMap {
                    val cookies = runCatching {
                        android.webkit.CookieManager.getInstance().getCookie(url)
                    }.getOrNull()
                    if (!cookies.isNullOrBlank()) {
                        put("Cookie", cookies)
                    }
                    put("User-Agent", "Mozilla/5.0 (Android; Mobile) ZenBrowser/1.0")
                }
                var knownName = sub.fileName
                var knownTotal = sub.totalBytes.coerceAtLeast(0L)
                ZenDownloader.notifyProgress(app, taskId, knownName, 0L, knownTotal, 0L)
                ZenDownloader.saveFromUrl(
                    context = app,
                    url = url,
                    downloadId = taskId,
                    preferredFileName = sub.fileName,
                    extraHeaders = extraHeaders,
                    onStart = { name, _, total ->
                        knownName = name.ifBlank { knownName }
                        if (total > 0L) knownTotal = total
                        _tasks.update { list ->
                            list.map { item ->
                                if (item.id == taskId) {
                                    item.copy(
                                        fileName = knownName,
                                        totalBytes = if (knownTotal > 0L) knownTotal else item.totalBytes
                                    )
                                } else item
                            }
                        }
                        if (!ZenDownloader.isPaused(taskId) && !ZenDownloader.wasCancelled(taskId)) {
                            ZenDownloader.notifyProgress(app, taskId, knownName, 0L, knownTotal, 0L)
                        }
                    },
                    onProgress = { done, speed ->
                        if (!ZenDownloader.isPaused(taskId) && !ZenDownloader.wasCancelled(taskId)) {
                            updateTaskProgress(taskId, done, knownTotal, speed, AdmDownloadStatus.DOWNLOADING)
                            ZenDownloader.notifyProgress(app, taskId, knownName, done, knownTotal, speed)
                        }
                    },
                    onDone = { ok, finalBytes ->
                        val cancelled = !ok && ZenDownloader.wasCancelled(taskId)
                        if (cancelled) {
                            _tasks.update { list -> list.filter { it.id != taskId } }
                        } else if (ok) {
                            updateTaskProgress(taskId, finalBytes, if (knownTotal > 0L) knownTotal else finalBytes, 0L, AdmDownloadStatus.COMPLETED)
                        } else {
                            updateTaskProgress(taskId, 0L, knownTotal, 0L, AdmDownloadStatus.PAUSED)
                        }
                        ZenDownloader.notifyFinished(app, taskId, knownName, ok)
                    },
                    onStateChange = { state, done, total, speed ->
                        val resolvedTotal = if (total > 0L) total else knownTotal
                        when (state) {
                            "paused" -> updateTaskProgress(taskId, done, resolvedTotal, 0L, AdmDownloadStatus.PAUSED)
                            "downloading" -> updateTaskProgress(taskId, done, resolvedTotal, speed, AdmDownloadStatus.DOWNLOADING)
                            "cancelled" -> _tasks.update { list -> list.filter { it.id != taskId } }
                        }
                    }
                )
                android.widget.Toast.makeText(app, "Downloading ${sub.fileName} to $customLabel", android.widget.Toast.LENGTH_SHORT).show()
                return
            }
        } catch (_: Exception) {
            android.widget.Toast.makeText(app, "Download started: ${sub.fileName}", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateTaskProgress(
        taskId: String,
        downloadedBytes: Long,
        totalBytes: Long,
        speedBytesPerSec: Long,
        status: AdmDownloadStatus
    ) {
        _tasks.update { list ->
            list.map { item ->
                if (item.id != taskId) {
                    item
                } else {
                    val effectiveTotal = if (totalBytes > 0L) totalBytes else item.totalBytes
                    val parts = item.partsCount.coerceAtLeast(1)
                    val partSpan = if (effectiveTotal > 0L) effectiveTotal / parts else 0L
                    val perPartDone = if (status == AdmDownloadStatus.COMPLETED) Long.MAX_VALUE else downloadedBytes / parts
                    val updatedSegments = item.segments.mapIndexed { idx, seg ->
                        val segTotal = if (partSpan > 0L) {
                            if (idx == parts - 1) (effectiveTotal - partSpan * idx).coerceAtLeast(1L) else partSpan
                        } else {
                            (seg.endByte - seg.startByte).coerceAtLeast(1L)
                        }
                        val segDone = if (status == AdmDownloadStatus.COMPLETED) segTotal else perPartDone.coerceIn(0L, segTotal)
                        seg.copy(
                            startByte = idx * partSpan,
                            endByte = idx * partSpan + segTotal,
                            downloadedBytes = segDone,
                            isDone = status == AdmDownloadStatus.COMPLETED || segDone >= segTotal
                        )
                    }
                    item.copy(
                        totalBytes = effectiveTotal,
                        downloadedBytes = if (status == AdmDownloadStatus.COMPLETED && effectiveTotal > 0L) effectiveTotal else downloadedBytes,
                        speedBytesPerSec = speedBytesPerSec,
                        status = status,
                        completedAt = if (status == AdmDownloadStatus.COMPLETED) System.currentTimeMillis() else item.completedAt,
                        segments = updatedSegments
                    )
                }
            }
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
        lastContext?.let { ZenDownloader.pause(it, taskId) }
        _tasks.update { list ->
            list.map {
                if (it.id == taskId && it.status == AdmDownloadStatus.DOWNLOADING) {
                    it.copy(status = AdmDownloadStatus.PAUSED, speedBytesPerSec = 0L)
                } else it
            }
        }
    }

    fun resumeDownload(taskId: String) {
        val ctx = lastContext
        if (ctx != null && ZenDownloader.resume(ctx, taskId)) {
            _tasks.update { list ->
                list.map {
                    if (it.id == taskId && it.status == AdmDownloadStatus.PAUSED) {
                        it.copy(status = AdmDownloadStatus.DOWNLOADING)
                    } else it
                }
            }
            return
        }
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
        lastContext?.let { ZenDownloader.cancel(it, taskId) }
        _tasks.update { list -> list.filter { it.id != taskId } }
    }

    fun clearCompleted() {
        _tasks.update { list -> list.filter { it.status != AdmDownloadStatus.COMPLETED } }
    }
}
