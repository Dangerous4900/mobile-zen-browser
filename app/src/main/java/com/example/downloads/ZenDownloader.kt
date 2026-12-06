package com.example.downloads

import android.app.PendingIntent
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.webkit.MimeTypeMap
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.net.HttpURLConnection
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.launch

/**
 * Saves a downloaded response into either the user's chosen custom folder (SAF tree URI, preset folder,
 * or full-storage File path) or the public Downloads folder.
 */
object ZenDownloader {
    private val io = Executors.newCachedThreadPool()
    private val dbScope = kotlinx.coroutines.CoroutineScope(
        kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.IO
    )
    private val lastDbPersistMs = ConcurrentHashMap<String, Long>()

    private const val PREF_FILE = "zen_download_prefs"
    private const val KEY_LOCATION_URI = "download_location_uri"
    private const val KEY_LOCATION_LABEL = "download_location_label"
    const val DEFAULT_LOCATION_LABEL = "Default (Downloads)"
    const val PRESET_PREFIX = "preset:"

    const val ACTION_OPEN_DOWNLOADS_BOX = "com.example.ACTION_OPEN_DOWNLOADS_BOX"
    const val EXTRA_OPEN_DOWNLOADS_BOX_FULLSCREEN = "zen_open_downloads_box_fullscreen"

    fun createOpenDownloadsBoxIntent(context: Context): Intent =
        Intent(context.applicationContext, com.example.MainActivity::class.java).apply {
            action = ACTION_OPEN_DOWNLOADS_BOX
            putExtra(EXTRA_OPEN_DOWNLOADS_BOX_FULLSCREEN, true)
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
            )
        }

    fun createOpenDownloadsBoxPendingIntent(context: Context, requestCode: Int = 9401): PendingIntent =
        PendingIntent.getActivity(
            context.applicationContext,
            requestCode,
            createOpenDownloadsBoxIntent(context),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

    private val lastSavedUriById = ConcurrentHashMap<String, String>()

    fun getSavedUri(id: String): String? = lastSavedUriById[id]?.takeIf { it.isNotBlank() }

    private fun persistDownloadToDb(
        context: Context,
        id: String,
        fileName: String,
        url: String,
        mimeType: String,
        done: Long,
        total: Long,
        speed: Long,
        status: String,
        force: Boolean = false,
        localUri: String = ""
    ) {
        val now = System.currentTimeMillis()
        if (!force && status == "downloading") {
            val last = lastDbPersistMs[id] ?: 0L
            if ((now - last) < 700L) return
        }
        lastDbPersistMs[id] = now
        val app = context.applicationContext
        val resolvedTotal = if (total > 0L) total else if (status == "completed") done else 0L
        val pct = if (resolvedTotal > 0L) ((done * 100L) / resolvedTotal).toInt().coerceIn(0, 100) else 0
        val eta = if (status == "downloading" && speed > 0L && resolvedTotal > done) {
            (resolvedTotal - done) / speed
        } else 0L
        val domain = runCatching { java.net.URI(url).host.orEmpty() }.getOrDefault("")
        val resolvedLocalUri = localUri.ifBlank { lastSavedUriById[id].orEmpty() }
        val resolvedMime = resolveDownloadMimeType(fileName, mimeType)
        dbScope.launch {
            runCatching {
                val dao = com.example.data.ZenDatabase.getInstance(app).zenDao()
                if (status == "cancelled" || status == "failed") {
                    dao.deleteDownloadItem(id)
                } else {
                    dao.insertDownloadItem(
                        com.example.data.DownloadItemEntity(
                            id = id,
                            fileName = fileName.ifBlank { "Download" },
                            url = url,
                            mimeType = resolvedMime,
                            totalBytes = resolvedTotal,
                            status = status,
                            downloadedBytes = done,
                            speedBytesPerSec = if (status == "downloading") speed else 0L,
                            etaSeconds = eta,
                            totalSegments = 100,
                            completedSegments = if (status == "completed") 100 else pct,
                            isResumable = status != "completed",
                            sourceDomain = domain,
                            localUri = resolvedLocalUri
                        )
                    )
                }
            }
        }
    }

    fun setCustomDownloadLocation(context: Context, uri: String?, label: String) {
        context.applicationContext.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE).edit()
            .putString(KEY_LOCATION_URI, uri ?: "")
            .putString(KEY_LOCATION_LABEL, label.ifBlank { DEFAULT_LOCATION_LABEL })
            .apply()
    }

    fun getCustomDownloadLocationUri(context: Context): String? =
        context.applicationContext.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE)
            .getString(KEY_LOCATION_URI, null)
            ?.takeIf { it.isNotBlank() }

    fun getCustomDownloadLocationLabel(context: Context): String =
        context.applicationContext.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE)
            .getString(KEY_LOCATION_LABEL, DEFAULT_LOCATION_LABEL)
            ?.takeIf { it.isNotBlank() }
            ?: DEFAULT_LOCATION_LABEL

    fun hasAllFilesAccess(context: Context): Boolean = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        }
    }.getOrDefault(false)

    fun deriveFolderLabelFromTreeUri(context: Context, treeUri: Uri): String {
        val docId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull().orEmpty()
        if (docId.isNotBlank()) {
            val parts = docId.split(":", limit = 2)
            if (parts.size == 2) {
                val volume = if (parts[0].equals("primary", ignoreCase = true)) "Internal" else parts[0]
                val subPath = parts[1].trim('/')
                if (subPath.isNotBlank()) return "$volume/$subPath"
                return volume
            }
            return docId
        }
        return runCatching {
            val docUri = DocumentsContract.buildDocumentUriUsingTree(
                treeUri,
                DocumentsContract.getTreeDocumentId(treeUri)
            )
            context.contentResolver.query(
                docUri,
                arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        }.getOrNull()?.takeIf { it.isNotBlank() } ?: "Custom Folder"
    }

    fun parsePresetFolder(customUri: String?): Pair<String, String?>? {
        if (customUri.isNullOrBlank() || !customUri.startsWith(PRESET_PREFIX)) return null
        val spec = customUri.removePrefix(PRESET_PREFIX).trim('/')
        return when {
            spec.equals("Downloads/Zen Browser", ignoreCase = true) -> Environment.DIRECTORY_DOWNLOADS to "Zen Browser"
            spec.equals("Documents", ignoreCase = true) -> Environment.DIRECTORY_DOCUMENTS to null
            spec.equals("Movies", ignoreCase = true) -> Environment.DIRECTORY_MOVIES to null
            spec.equals("Music", ignoreCase = true) -> Environment.DIRECTORY_MUSIC to null
            spec.equals("Pictures", ignoreCase = true) -> Environment.DIRECTORY_PICTURES to null
            else -> Environment.DIRECTORY_DOWNLOADS to spec.ifBlank { null }
        }
    }

    private fun uniqueFileInDir(dir: File, fileName: String): File {
        var file = File(dir, fileName)
        var n = 1
        while (file.exists()) {
            val base = fileName.substringBeforeLast('.', fileName)
            val ext = fileName.substringAfterLast('.', "")
            file = File(dir, if (ext.isEmpty()) "$base ($n)" else "$base ($n).$ext")
            n++
        }
        return file
    }

    private fun fileToProviderUri(context: Context, file: File): Uri {
        val authority = "${context.packageName}.fileprovider"
        return runCatching {
            androidx.core.content.FileProvider.getUriForFile(context, authority, file)
        }.getOrElse { Uri.fromFile(file) }
    }

    fun writeToDestination(
        context: Context,
        fileName: String,
        mimeType: String,
        writer: (OutputStream) -> Unit
    ): Uri? {
        val app = context.applicationContext
        val effectiveMime = resolveDownloadMimeType(fileName, mimeType)
        val customUri = getCustomDownloadLocationUri(app)

        // 1) Custom SAF Tree URI (content://)
        if (!customUri.isNullOrBlank() && customUri.startsWith("content://")) {
            val safTargetUri = runCatching {
                val treeUri = Uri.parse(customUri)
                val treeDocId = DocumentsContract.getTreeDocumentId(treeUri)
                val parentDocUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, treeDocId)
                val targetUri = DocumentsContract.createDocument(
                    app.contentResolver,
                    parentDocUri,
                    effectiveMime,
                    fileName
                ) ?: throw java.io.IOException("Cannot create document in selected folder")
                try {
                    app.contentResolver.openOutputStream(targetUri)?.use { out ->
                        writer(out)
                    } ?: throw java.io.IOException("Cannot open output stream")
                    targetUri
                } catch (t: Throwable) {
                    runCatching { DocumentsContract.deleteDocument(app.contentResolver, targetUri) }
                    throw t
                }
            }.getOrNull()
            if (safTargetUri != null) return safTargetUri
        }

        // 2) Preset directory (e.g. Downloads/Zen Browser, Documents, Movies, Music, Pictures)
        val preset = parsePresetFolder(customUri)
        if (preset != null) {
            val (baseDirType, subDir) = preset
            if (hasAllFilesAccess(app) || Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                val root = Environment.getExternalStoragePublicDirectory(baseDirType)
                val dir = if (subDir.isNullOrBlank()) root else File(root, subDir)
                dir.mkdirs()
                val file = uniqueFileInDir(dir, fileName)
                try {
                    file.outputStream().use { out -> writer(out) }
                    android.media.MediaScannerConnection.scanFile(app, arrayOf(file.absolutePath), arrayOf(effectiveMime), null)
                    return fileToProviderUri(app, file)
                } catch (t: Throwable) {
                    runCatching { file.delete() }
                    throw t
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val relativePath = if (subDir.isNullOrBlank()) baseDirType else "$baseDirType/$subDir"
                val collectionUri = if (baseDirType == Environment.DIRECTORY_DOWNLOADS) {
                    MediaStore.Downloads.EXTERNAL_CONTENT_URI
                } else {
                    MediaStore.Files.getContentUri("external")
                }
                val resolver = app.contentResolver
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, effectiveMime)
                    put(MediaStore.MediaColumns.RELATIVE_PATH, relativePath)
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }
                val target = runCatching { resolver.insert(collectionUri, values) }.getOrNull()
                val outStream = target?.let { uri ->
                    runCatching { resolver.openOutputStream(uri) }.getOrNull()
                        ?: run {
                            runCatching { resolver.delete(uri, null, null) }
                            null
                        }
                }
                if (target != null && outStream != null) {
                    try {
                        outStream.use { out -> writer(out) }
                        resolver.update(target, ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) }, null, null)
                        return target
                    } catch (t: Throwable) {
                        runCatching { resolver.delete(target, null, null) }
                        throw t
                    }
                }
            }
        }

        // 3) Default public Downloads
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && !hasAllFilesAccess(app)) {
            val resolver = app.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, effectiveMime)
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val target = runCatching { resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) }.getOrNull()
            val outStream = target?.let { uri ->
                runCatching { resolver.openOutputStream(uri) }.getOrNull()
                    ?: run {
                        runCatching { resolver.delete(uri, null, null) }
                        null
                    }
            }
            if (target != null && outStream != null) {
                try {
                    outStream.use { out -> writer(out) }
                    resolver.update(target, ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }, null, null)
                    return target
                } catch (t: Throwable) {
                    runCatching { resolver.delete(target, null, null) }
                    throw t
                }
            } else {
                val primaryDir = runCatching { app.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) }.getOrNull()
                val internalDir = File(app.filesDir, "downloads")
                val targetFile = runCatching {
                    val dir = (primaryDir ?: internalDir).apply { mkdirs() }
                    uniqueFileInDir(dir, fileName).also { candidate ->
                        candidate.parentFile?.mkdirs()
                    }
                }.getOrNull()
                val streamResult = targetFile?.let { file ->
                    runCatching { file to file.outputStream() }.getOrNull()
                } ?: run {
                    internalDir.mkdirs()
                    val file = uniqueFileInDir(internalDir, fileName)
                    file to file.outputStream()
                }
                val (file, out) = streamResult
                try {
                    out.use { writer(it) }
                    return fileToProviderUri(app, file)
                } catch (t: Throwable) {
                    runCatching { file.delete() }
                    throw t
                }
            }
        } else {
            val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            dir.mkdirs()
            val file = uniqueFileInDir(dir, fileName)
            try {
                file.outputStream().use { out -> writer(out) }
                android.media.MediaScannerConnection.scanFile(app, arrayOf(file.absolutePath), arrayOf(effectiveMime), null)
                return fileToProviderUri(app, file)
            } catch (t: Throwable) {
                runCatching { file.delete() }
                throw t
            }
        }
    }

    private class ActiveDownload(
        val id: String,
        @Volatile var fileName: String,
        val url: String,
        @Volatile var mimeType: String,
        @Volatile var totalBytes: Long,
        @Volatile var currentBytes: Long = 0L,
        @Volatile var localUri: String = "",
        @Volatile var inputStream: InputStream? = null,
        @Volatile var connection: HttpURLConnection? = null,
        @Volatile var onStateChange: ((state: String, done: Long, total: Long, speed: Long) -> Unit)? = null
    ) {
        val paused = AtomicBoolean(false)
        val cancelled = AtomicBoolean(false)
        val lock = Object()
    }

    private val activeDownloads = ConcurrentHashMap<String, ActiveDownload>()
    private val cancelledIds = ConcurrentHashMap<String, Long>()

    fun isActive(id: String): Boolean = activeDownloads.containsKey(id)

    fun isPaused(id: String): Boolean = activeDownloads[id]?.paused?.get() == true

    fun wasCancelled(id: String): Boolean =
        activeDownloads[id]?.cancelled?.get() == true || cancelledIds.containsKey(id)

    fun pause(context: Context, id: String) {
        val app = context.applicationContext
        val ctrl = activeDownloads[id] ?: return
        if (ctrl.cancelled.get()) return
        ctrl.paused.set(true)
        synchronized(ctrl.lock) { ctrl.lock.notifyAll() }
        notifyProgress(app, id, ctrl.fileName, ctrl.currentBytes, ctrl.totalBytes, 0L, isPaused = true)
        ZenDownloadService.sync(
            app,
            id,
            ctrl.fileName,
            ctrl.currentBytes,
            ctrl.totalBytes,
            0L,
            isPaused = true,
            force = true
        )
        persistDownloadToDb(
            app,
            id,
            ctrl.fileName,
            ctrl.url,
            ctrl.mimeType,
            ctrl.currentBytes,
            ctrl.totalBytes,
            0L,
            "paused",
            force = true
        )
        ctrl.onStateChange?.invoke("paused", ctrl.currentBytes, ctrl.totalBytes, 0L)
    }

    fun resume(context: Context, id: String): Boolean {
        val app = context.applicationContext
        val ctrl = activeDownloads[id] ?: return false
        if (ctrl.cancelled.get()) return false
        ctrl.paused.set(false)
        synchronized(ctrl.lock) { ctrl.lock.notifyAll() }
        notifyProgress(app, id, ctrl.fileName, ctrl.currentBytes, ctrl.totalBytes, 0L, isPaused = false)
        ZenDownloadService.sync(
            app,
            id,
            ctrl.fileName,
            ctrl.currentBytes,
            ctrl.totalBytes,
            0L,
            isPaused = false,
            force = true
        )
        persistDownloadToDb(
            app,
            id,
            ctrl.fileName,
            ctrl.url,
            ctrl.mimeType,
            ctrl.currentBytes,
            ctrl.totalBytes,
            0L,
            "downloading",
            force = true
        )
        ctrl.onStateChange?.invoke("downloading", ctrl.currentBytes, ctrl.totalBytes, 0L)
        return true
    }

    fun cancel(context: Context, id: String) {
        val app = context.applicationContext
        cancelledIds[id] = System.currentTimeMillis()
        val ctrl = activeDownloads[id]
        if (ctrl != null) {
            ctrl.cancelled.set(true)
            ctrl.paused.set(false)
            synchronized(ctrl.lock) { ctrl.lock.notifyAll() }
            io.execute {
                runCatching { ctrl.inputStream?.close() }
                runCatching { ctrl.connection?.disconnect() }
            }
            ctrl.onStateChange?.invoke("cancelled", ctrl.currentBytes, ctrl.totalBytes, 0L)
        }
        lastDbPersistMs.remove(id)
        ZenDownloadService.remove(app, id)
        persistDownloadToDb(app, id, ctrl?.fileName.orEmpty(), ctrl?.url.orEmpty(), "", 0L, 0L, 0L, "cancelled", force = true)
        cancelNotification(app, id)
    }

    fun cancelNotification(context: Context, id: String) {
        runCatching {
            androidx.core.app.NotificationManagerCompat.from(context).cancel(id.hashCode())
        }
    }

    fun fileNameFor(uri: String, headers: Map<String, String>?, mimeType: String?): String {
        val cd = headers?.entries?.firstOrNull { it.key.equals("content-disposition", true) }?.value
        var name: String? = null
        if (cd != null) {
            Regex("filename\\*\\s*=\\s*[^']*''([^;]+)", RegexOption.IGNORE_CASE).find(cd)?.let {
                name = runCatching { java.net.URLDecoder.decode(it.groupValues[1].trim('"'), "UTF-8") }.getOrNull()
            }
            if (name.isNullOrBlank()) {
                Regex("filename\\s*=\\s*\"?([^\";]+)\"?", RegexOption.IGNORE_CASE).find(cd)?.let {
                    name = it.groupValues[1].trim()
                }
            }
        }
        if (name.isNullOrBlank()) {
            name = runCatching { Uri.parse(uri).lastPathSegment }.getOrNull()?.takeIf { it.isNotBlank() }
        }
        var result = (name ?: "download").replace(Regex("[\\\\/:*?\"<>|]"), "_").take(120)
        if (!result.contains('.')) {
            val ext = mimeType?.substringBefore(';')?.trim()?.let { MimeTypeMap.getSingleton().getExtensionFromMimeType(it) }
            if (!ext.isNullOrBlank()) result += ".$ext"
        }
        return result
    }

    /**
     * Copies [input] to Downloads on a background thread.
     * [onProgress] gets (downloadedBytes, bytesPerSecond) about 3x per second; [onDone] gets (savedOk, finalBytes).
     */
    fun save(
        context: Context,
        fileName: String,
        mimeType: String,
        input: InputStream,
        onProgress: (Long, Long) -> Unit = { _, _ -> },
        onDone: (Boolean, Long) -> Unit,
        downloadId: String? = null,
        url: String = "",
        totalBytes: Long = 0L,
        onStateChange: ((state: String, done: Long, total: Long, speed: Long) -> Unit)? = null
    ) {
        val id = downloadId ?: ("dl_" + java.util.UUID.randomUUID().toString().take(8))
        val app = context.applicationContext
        val ctrl = activeDownloads.getOrPut(id) {
            ActiveDownload(id, fileName, url, mimeType, totalBytes, onStateChange = onStateChange)
        }.apply {
            this.fileName = fileName
            this.mimeType = mimeType
            if (totalBytes > 0L) this.totalBytes = totalBytes
            this.inputStream = input
            if (onStateChange != null) this.onStateChange = onStateChange
        }
        ZenDownloadService.sync(app, id, fileName, 0L, ctrl.totalBytes, 0L, isPaused = false, force = true)
        persistDownloadToDb(app, id, fileName, url, mimeType, 0L, ctrl.totalBytes, 0L, "downloading", force = true)
        saveInternal(app, ctrl, input, onProgress, onDone)
    }

    private fun saveInternal(
        context: Context,
        ctrl: ActiveDownload,
        input: InputStream,
        onProgress: (Long, Long) -> Unit,
        onDone: (Boolean, Long) -> Unit
    ) {
        val app = context.applicationContext
        io.execute {
            var bytes = 0L
            val startedAt = System.currentTimeMillis()
            var lastTick = 0L
            var lastTickBytes = 0L
            fun waitIfPaused() {
                var pausedOnce = false
                while (ctrl.paused.get() && !ctrl.cancelled.get()) {
                    pausedOnce = true
                    synchronized(ctrl.lock) {
                        if (ctrl.paused.get() && !ctrl.cancelled.get()) {
                            runCatching { ctrl.lock.wait(300) }
                        }
                    }
                }
                if (pausedOnce) {
                    lastTick = System.currentTimeMillis()
                    lastTickBytes = bytes
                }
                if (ctrl.cancelled.get()) {
                    throw java.io.InterruptedIOException("Download cancelled")
                }
            }
            fun copy(src: InputStream, out: java.io.OutputStream) {
                val buf = ByteArray(64 * 1024)
                while (true) {
                    waitIfPaused()
                    val n = src.read(buf)
                    if (n < 0) break
                    waitIfPaused()
                    out.write(buf, 0, n)
                    bytes += n
                    ctrl.currentBytes = bytes
                    val now = System.currentTimeMillis()
                    if (now - lastTick >= 350 && !ctrl.paused.get() && !ctrl.cancelled.get()) {
                        val dt = (now - (if (lastTick == 0L) startedAt else lastTick)).coerceAtLeast(1)
                        val speed = (bytes - lastTickBytes) * 1000 / dt
                        lastTick = now
                        lastTickBytes = bytes
                        ZenDownloadService.sync(app, ctrl.id, ctrl.fileName, bytes, ctrl.totalBytes, speed, isPaused = false)
                        persistDownloadToDb(
                            app,
                            ctrl.id,
                            ctrl.fileName,
                            ctrl.url,
                            ctrl.mimeType,
                            bytes,
                            ctrl.totalBytes,
                            speed,
                            "downloading"
                        )
                        onProgress(bytes, speed)
                    }
                }
            }
            var savedUri: Uri? = null
            val ok = try {
                input.use { src ->
                    savedUri = writeToDestination(
                        context = app,
                        fileName = ctrl.fileName,
                        mimeType = ctrl.mimeType
                    ) { out ->
                        copy(src, out)
                    }
                }
                true
            } catch (t: Throwable) {
                android.util.Log.e("ZenDownloader", "Download saveInternal failed for ${ctrl.id}", t)
                false
            } finally {
                runCatching { ctrl.connection?.disconnect() }
                activeDownloads.remove(ctrl.id)
                lastDbPersistMs.remove(ctrl.id)
                ZenDownloadService.remove(app, ctrl.id)
            }
            val wasUserCancelled = ctrl.cancelled.get() || cancelledIds.containsKey(ctrl.id)
            if (ok && savedUri != null) {
                val uriStr = savedUri.toString()
                ctrl.localUri = uriStr
                lastSavedUriById[ctrl.id] = uriStr
            }
            if (ok) {
                cancelledIds.remove(ctrl.id)
            }
            val finalStatus = when {
                ok -> "completed"
                wasUserCancelled -> "cancelled"
                else -> "failed"
            }
            persistDownloadToDb(
                app,
                ctrl.id,
                ctrl.fileName,
                ctrl.url,
                ctrl.mimeType,
                bytes,
                if (ok) bytes else ctrl.totalBytes,
                0L,
                finalStatus,
                force = true,
                localUri = ctrl.localUri
            )
            onDone(ok, bytes)
        }
    }

    /** Plain HTTP(S) download of [url] (used for "Download image" or resuming URL downloads). Result goes through [save]. */
    fun saveFromUrl(
        context: Context,
        url: String,
        onStart: (fileName: String, mimeType: String, totalBytes: Long) -> Unit,
        onProgress: (Long, Long) -> Unit,
        onDone: (Boolean, Long) -> Unit,
        downloadId: String? = null,
        onStateChange: ((state: String, done: Long, total: Long, speed: Long) -> Unit)? = null,
        preferredFileName: String? = null,
        extraHeaders: Map<String, String> = emptyMap()
    ) {
        val id = downloadId ?: ("dl_" + java.util.UUID.randomUUID().toString().take(8))
        val app = context.applicationContext
        cancelledIds.remove(id)
        val initialName = preferredFileName?.takeIf { it.isNotBlank() } ?: fileNameFor(url, null, null)
        val ctrl = ActiveDownload(
            id = id,
            fileName = initialName,
            url = url,
            mimeType = "",
            totalBytes = 0L,
            onStateChange = onStateChange
        )
        activeDownloads[id] = ctrl
        ZenDownloadService.sync(app, id, initialName, 0L, 0L, 0L, isPaused = false, force = true)
        persistDownloadToDb(app, id, initialName, url, "", 0L, 0L, 0L, "downloading", force = true)
        io.execute {
            try {
                if (ctrl.cancelled.get()) throw java.io.InterruptedIOException("Download cancelled")
                val conn = (java.net.URL(url).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 15000
                    readTimeout = 30000
                    setRequestProperty("User-Agent", extraHeaders["User-Agent"] ?: "Mozilla/5.0 (Android) ZenBrowser")
                    extraHeaders.forEach { (k, v) ->
                        if (!k.equals("User-Agent", ignoreCase = true) && v.isNotBlank()) {
                            setRequestProperty(k, v)
                        }
                    }
                    instanceFollowRedirects = true
                }
                ctrl.connection = conn
                if (conn.responseCode !in 200..299) throw java.io.IOException("HTTP ${conn.responseCode}")
                val mime = (conn.contentType ?: "").substringBefore(';').trim()
                val headers = HashMap<String, String>()
                conn.headerFields.forEach { (k, v) -> if (k != null) headers[k] = v.firstOrNull().orEmpty() }
                val name = preferredFileName?.takeIf { it.isNotBlank() } ?: fileNameFor(url, headers, mime)
                val total = conn.contentLengthLong
                ctrl.fileName = name
                ctrl.mimeType = mime
                ctrl.totalBytes = total
                ctrl.inputStream = conn.inputStream
                ZenDownloadService.sync(app, id, name, 0L, total, 0L, isPaused = false, force = true)
                persistDownloadToDb(app, id, name, url, mime, 0L, total, 0L, "downloading", force = true)
                onStart(name, mime, total)
                saveInternal(app, ctrl, conn.inputStream, onProgress, onDone)
            } catch (_: Throwable) {
                activeDownloads.remove(id)
                lastDbPersistMs.remove(id)
                ZenDownloadService.remove(app, id)
                val finalStatus = if (ctrl.cancelled.get()) "cancelled" else "failed"
                persistDownloadToDb(app, id, ctrl.fileName, url, ctrl.mimeType, 0L, 0L, 0L, finalStatus, force = true)
                onDone(false, 0L)
            }
        }
    }

    // ---- Notification with a progress bar, Pause/Resume & Cancel actions ----
    internal const val CHANNEL_ID = "zen_downloads"

    internal fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
            if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                nm.createNotificationChannel(
                    android.app.NotificationChannel(CHANNEL_ID, "Downloads", android.app.NotificationManager.IMPORTANCE_LOW).apply {
                        setShowBadge(false)
                    }
                )
            }
        }
    }

    internal fun buildProgressNotification(
        context: Context,
        id: String,
        fileName: String,
        done: Long,
        total: Long,
        speed: Long,
        isPaused: Boolean = false
    ): android.app.Notification {
        ensureChannel(context)
        val toggleAction = if (isPaused) {
            ZenDownloadActionReceiver.ACTION_RESUME
        } else {
            ZenDownloadActionReceiver.ACTION_PAUSE
        }
        val toggleIntent = Intent(context, ZenDownloadActionReceiver::class.java).apply {
            action = toggleAction
            putExtra(ZenDownloadActionReceiver.EXTRA_DOWNLOAD_ID, id)
        }
        val togglePending = PendingIntent.getBroadcast(
            context,
            (id + "_toggle").hashCode(),
            toggleIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val cancelIntent = Intent(context, ZenDownloadActionReceiver::class.java).apply {
            action = ZenDownloadActionReceiver.ACTION_CANCEL
            putExtra(ZenDownloadActionReceiver.EXTRA_DOWNLOAD_ID, id)
        }
        val cancelPending = PendingIntent.getBroadcast(
            context,
            (id + "_cancel").hashCode(),
            cancelIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val progressText = buildString {
            if (isPaused) append("Paused • ")
            if (total > 0) append("${(done * 100 / total).coerceIn(0, 100)}% • ")
            append(formatBytes(done))
            if (total > 0) append(" / ${formatBytes(total)}")
            if (!isPaused && speed > 0) append(" • ${formatBytes(speed)}/s")
        }

        val openIntent = createOpenDownloadsBoxPendingIntent(context, ("progress_$id").hashCode())
        return androidx.core.app.NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(
                if (isPaused) android.R.drawable.ic_media_pause
                else android.R.drawable.stat_sys_download
            )
            .setContentTitle(fileName.ifBlank { "Download" })
            .setOnlyAlertOnce(true)
            .setOngoing(!isPaused)
            .setShowWhen(false)
            .setContentText(progressText)
            .setContentIntent(openIntent)
            .setProgress(
                if (total > 0) 100 else 0,
                if (total > 0) ((done * 100 / total).toInt()).coerceIn(0, 100) else 0,
                total <= 0 && !isPaused
            )
            .addAction(
                if (isPaused) android.R.drawable.ic_media_play else android.R.drawable.ic_media_pause,
                if (isPaused) "Resume" else "Pause",
                togglePending
            )
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                "Cancel",
                cancelPending
            )
            .build()
    }

    fun notifyProgress(
        context: Context,
        id: String,
        fileName: String,
        done: Long,
        total: Long,
        speed: Long,
        isPaused: Boolean = false
    ) {
        if (wasCancelled(id)) return
        runCatching {
            val app = context.applicationContext
            ZenDownloadService.sync(
                context = app,
                id = id,
                fileName = fileName,
                done = done,
                total = total,
                speed = speed,
                isPaused = isPaused,
                force = isPaused
            )
            if (ZenDownloadService.activeDownloadCount() <= 1) {
                // Single active download uses only ZenDownloadService.NOTIF_ID so two notifications never appear.
                cancelNotification(app, id)
                if (!ZenDownloadService.isRunning()) {
                    val notif = buildProgressNotification(app, id, fileName, done, total, speed, isPaused)
                    androidx.core.app.NotificationManagerCompat.from(app).notify(ZenDownloadService.NOTIF_ID, notif)
                }
            } else {
                val notif = buildProgressNotification(app, id, fileName, done, total, speed, isPaused)
                androidx.core.app.NotificationManagerCompat.from(app).notify(id.hashCode(), notif)
            }
        }
    }

    fun notifyFinished(context: Context, id: String, fileName: String, ok: Boolean) {
        val app = context.applicationContext
        ZenDownloadService.remove(app, id)
        if (!ok && wasCancelled(id)) {
            cancelNotification(app, id)
            cancelledIds.remove(id)
            return
        }
        cancelledIds.remove(id)
        runCatching {
            ensureChannel(app)
            if (!ZenDownloadService.hasAnyEntries()) {
                androidx.core.app.NotificationManagerCompat.from(app).cancel(ZenDownloadService.NOTIF_ID)
            }
            val open = createOpenDownloadsBoxPendingIntent(app, ("done_$id").hashCode())
            val b = androidx.core.app.NotificationCompat.Builder(app, CHANNEL_ID)
                .setSmallIcon(if (ok) android.R.drawable.stat_sys_download_done else android.R.drawable.stat_notify_error)
                .setContentTitle(fileName)
                .setContentText(if (ok) "Download complete" else "Download failed")
                .setAutoCancel(true)
                .setOngoing(false)
                .setContentIntent(open)
            androidx.core.app.NotificationManagerCompat.from(app).notify(id.hashCode(), b.build())
        }
    }

    private val EXTENSION_MIME_MAP = mapOf(
        "jpg" to "image/jpeg",
        "jpeg" to "image/jpeg",
        "png" to "image/png",
        "gif" to "image/gif",
        "webp" to "image/webp",
        "heic" to "image/heic",
        "heif" to "image/heif",
        "avif" to "image/avif",
        "svg" to "image/svg+xml",
        "bmp" to "image/bmp",
        "ico" to "image/x-icon",
        "mp4" to "video/mp4",
        "m4v" to "video/mp4",
        "webm" to "video/webm",
        "mkv" to "video/x-matroska",
        "mov" to "video/quicktime",
        "avi" to "video/x-msvideo",
        "3gp" to "video/3gpp",
        "ts" to "video/mp2t",
        "mp3" to "audio/mpeg",
        "m4a" to "audio/mp4",
        "aac" to "audio/aac",
        "wav" to "audio/wav",
        "ogg" to "audio/ogg",
        "opus" to "audio/opus",
        "flac" to "audio/flac",
        "pdf" to "application/pdf",
        "txt" to "text/plain",
        "log" to "text/plain",
        "csv" to "text/csv",
        "json" to "application/json",
        "xml" to "application/xml",
        "html" to "text/html",
        "htm" to "text/html",
        "md" to "text/markdown",
        "rtf" to "application/rtf",
        "epub" to "application/epub+zip",
        "zip" to "application/zip",
        "rar" to "application/vnd.rar",
        "7z" to "application/x-7z-compressed",
        "tar" to "application/x-tar",
        "gz" to "application/gzip",
        "doc" to "application/msword",
        "docx" to "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "xls" to "application/vnd.ms-excel",
        "xlsx" to "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
        "ppt" to "application/vnd.ms-powerpoint",
        "pptx" to "application/vnd.openxmlformats-officedocument.presentationml.presentation",
        "apk" to "application/vnd.android.package-archive"
    )

    fun resolveDownloadMimeType(fileName: String, rawMimeType: String? = null): String {
        val cleanedRaw = rawMimeType
            ?.substringBefore(';')
            ?.trim()
            ?.lowercase()
            .orEmpty()
        val ext = fileName.substringAfterLast('.', "").trim().lowercase()
        val extMime = if (ext.isNotEmpty()) {
            EXTENSION_MIME_MAP[ext]
                ?: runCatching { MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) }.getOrNull()
        } else {
            null
        }
        val isGenericRaw = cleanedRaw.isBlank() ||
            cleanedRaw == "*/*" ||
            cleanedRaw == "application/octet-stream" ||
            cleanedRaw == "binary/octet-stream" ||
            cleanedRaw == "application/force-download" ||
            cleanedRaw == "application/binary"
        return when {
            !isGenericRaw -> cleanedRaw
            !extMime.isNullOrBlank() -> extMime
            else -> "*/*"
        }
    }

    fun resolveDownloadFileUri(
        context: Context,
        fileName: String,
        localUri: String = ""
    ): Uri? {
        val app = context.applicationContext
        if (localUri.isNotBlank()) {
            val parsed = runCatching { Uri.parse(localUri) }.getOrNull()
            if (parsed != null) {
                if (parsed.scheme == "file") {
                    val f = parsed.path?.let { File(it) }
                    if (f != null && f.exists()) {
                        return fileToProviderUri(app, f)
                    }
                } else {
                    val readable = runCatching {
                        app.contentResolver.openAssetFileDescriptor(parsed, "r")?.use { true } ?: false
                    }.getOrDefault(false)
                    if (readable) return parsed
                }
            }
        }

        if (fileName.isNotBlank() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val mediaUri = runCatching {
                val projection = arrayOf(MediaStore.Downloads._ID)
                val selection = "${MediaStore.Downloads.DISPLAY_NAME} = ?"
                val args = arrayOf(fileName)
                app.contentResolver.query(
                    MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                    projection,
                    selection,
                    args,
                    "${MediaStore.Downloads.DATE_MODIFIED} DESC"
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idCol = cursor.getLong(0)
                        android.content.ContentUris.withAppendedId(MediaStore.Downloads.EXTERNAL_CONTENT_URI, idCol)
                    } else null
                }
            }.getOrNull()
            if (mediaUri != null) return mediaUri
        }

        if (fileName.isNotBlank()) {
            val candidates = listOfNotNull(
                runCatching { File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName) }.getOrNull(),
                runCatching { File(File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "Zen Browser"), fileName) }.getOrNull(),
                runCatching { app.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)?.let { File(it, fileName) } }.getOrNull(),
                File(File(app.filesDir, "downloads"), fileName)
            )
            candidates.firstOrNull { it.exists() && it.isFile }?.let { file ->
                return fileToProviderUri(app, file)
            }
        }

        return null
    }

    fun buildOpenWithChooserIntent(
        context: Context,
        fileName: String,
        rawMimeType: String?,
        fileUri: Uri
    ): Intent {
        val resolvedMime = resolveDownloadMimeType(fileName, rawMimeType)
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(fileUri, resolvedMime)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val pm = context.packageManager
        val matchingForMime = runCatching {
            pm.queryIntentActivities(viewIntent, android.content.pm.PackageManager.MATCH_DEFAULT_ONLY)
        }.getOrDefault(emptyList())

        val targetIntent = if (matchingForMime.isEmpty() && resolvedMime != "*/*") {
            val wildcardIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(fileUri, "*/*")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val matchingWildcard = runCatching {
                pm.queryIntentActivities(wildcardIntent, android.content.pm.PackageManager.MATCH_DEFAULT_ONLY)
            }.getOrDefault(emptyList())
            if (matchingWildcard.isNotEmpty()) wildcardIntent else viewIntent
        } else {
            viewIntent
        }

        val chooserTitle = "Open ${fileName.ifBlank { "file" }} with"
        return Intent.createChooser(targetIntent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    fun openDownloadedFileWithOptions(
        context: Context,
        fileName: String,
        rawMimeType: String?,
        localUri: String = ""
    ): Boolean {
        val app = context.applicationContext
        val fileUri = resolveDownloadFileUri(app, fileName, localUri)
        if (fileUri != null) {
            val chooserIntent = buildOpenWithChooserIntent(app, fileName, rawMimeType, fileUri)
            val launched = runCatching {
                context.startActivity(chooserIntent)
                true
            }.getOrDefault(false)
            if (launched) return true
        }
        val openedDownloads = runCatching {
            context.startActivity(
                Intent(android.app.DownloadManager.ACTION_VIEW_DOWNLOADS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
            true
        }.getOrDefault(false)
        if (!openedDownloads) {
            android.widget.Toast.makeText(
                app,
                "No app available to open $fileName",
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }
        return false
    }

    fun formatBytes(b: Long): String = when {
        b >= 1L shl 30 -> String.format("%.2f GB", b / (1024.0 * 1024 * 1024))
        b >= 1L shl 20 -> String.format("%.1f MB", b / (1024.0 * 1024))
        b >= 1L shl 10 -> String.format("%.0f KB", b / 1024.0)
        else -> "$b B"
    }
}
