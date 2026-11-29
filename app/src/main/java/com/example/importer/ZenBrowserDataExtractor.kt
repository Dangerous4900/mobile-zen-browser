package com.example.importer

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import android.os.Environment
import com.example.privacy.ZenPrivacyEngine
import com.example.tabs.ImportedTab
import com.example.tabs.ZenTabImporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

object ZenBrowserDataExtractor {

    private const val CHROME_EPOCH_OFFSET_MS = 11644473600000L

    fun buildAdbCommandsForBrowser(packageName: String): String {
        return buildString {
            appendLine("# Stage extracted/exported browser files via ADB or Root so Zen can import them:")
            appendLine("adb shell mkdir -p /sdcard/Download/ZenImport/$packageName")
            appendLine("# Option A (Rooted phone via su / adb root):")
            appendLine("adb root")
            appendLine("adb shell cp -r /data/data/$packageName/app_chrome/Default/{Bookmarks,History,'Login Data','Current Tabs'} /sdcard/Download/ZenImport/$packageName/ 2>/dev/null")
            appendLine("adb shell cp -r /data/data/$packageName/files/mozilla/*.default*/*.{sqlite,json} /sdcard/Download/ZenImport/$packageName/ 2>/dev/null")
            appendLine("# Option B (Android Backup or Exported CSV/HTML):")
            appendLine("adb push Passwords.csv bookmarks.html /sdcard/Download/ZenImport/$packageName/")
        }.trim()
    }

    suspend fun extractFromInstalledBrowser(
        context: Context,
        browser: InstalledBrowserApp,
        preferRoot: Boolean = false
    ): BrowserExtractionResult = withContext(Dispatchers.IO) {
        val passwords = linkedMapOf<String, ImportedPasswordRecord>()
        val bookmarks = linkedMapOf<String, ImportedBookmarkRecord>()
        val tabs = linkedMapOf<String, ImportedTab>()
        val history = linkedMapOf<String, ImportedHistoryRecord>()

        val tempRoot = File(context.cacheDir, "browser_import_${System.currentTimeMillis()}").apply { mkdirs() }
        var channelUsed = "Local Export Scan"
        var diagnostic: String? = null
        var blockedBySandboxing = false
        val visitedPaths = mutableSetOf<String>()

        try {
            val shizukuStatus = ZenShizukuBridge.getStatus(context)

            // 1. Direct Root (`su`) extraction when explicitly requested or available & Shizuku isn't already UID 0
            val shouldTryRoot = preferRoot ||
                (shizukuStatus != ShizukuBridgeStatus.READY_ROOT && ZenRootBridge.shouldAutoAttemptOnExtract())
            var rootSucceededWithFiles = false

            if (shouldTryRoot) {
                val rootStageDir = File(tempRoot, "root_stage")
                val (rootStatus, rootFiles) = ZenRootBridge.extractBrowserFilesToDirectory(
                    packageName = browser.packageName,
                    family = browser.family,
                    stageDir = rootStageDir
                )
                when (rootStatus) {
                    RootAccessStatus.GRANTED -> {
                        channelUsed = "Root Access (su UID 0)"
                        rootFiles.forEach { (stagedFile, originalName) ->
                            visitedPaths.add("${browser.packageName}/$originalName")
                            parseExtractedFile(
                                file = stagedFile,
                                originalName = originalName,
                                sourceName = browser.appName,
                                passwords = passwords,
                                bookmarks = bookmarks,
                                tabs = tabs,
                                history = history
                            )
                        }
                        if (rootFiles.isNotEmpty()) {
                            rootSucceededWithFiles = true
                        } else {
                            diagnostic = "Root access granted (UID 0), but no profile files were found inside ${browser.appName}'s directory yet. Try opening ${browser.appName} or pick exported files below."
                        }
                    }
                    RootAccessStatus.DENIED -> {
                        blockedBySandboxing = true
                        diagnostic = "Superuser (su) permission was denied for ${browser.appName}. Grant root in Magisk/KernelSU, use Shizuku, or pick exported files below."
                    }
                    RootAccessStatus.NOT_AVAILABLE, RootAccessStatus.AVAILABLE_UNGRANTED -> Unit
                }
            }

            // 2. Try Shizuku privileged service if root didn't already extract everything (or Shizuku is active)
            if (!rootSucceededWithFiles &&
                (shizukuStatus == ShizukuBridgeStatus.READY_ROOT || shizukuStatus == ShizukuBridgeStatus.READY_ADB_SHELL)
            ) {
                ZenShizukuBridge.withUserService(context) { service ->
                    val uid = runCatching { service.getUid() }.getOrDefault(2000)
                    channelUsed = if (uid == 0) "Shizuku (Root UID 0)" else "Shizuku (ADB Shell UID $uid)"
                    val discovered = service.probeBrowserPaths(browser.packageName, browser.family.name)
                        .lineSequence()
                        .map { it.trim() }
                        .filter { it.isNotBlank() }
                        .toList()

                    var copiedAny = false
                    for ((idx, remotePath) in discovered.withIndex()) {
                        if (!visitedPaths.add(remotePath)) continue
                        val fileName = File(remotePath).name
                        val localCopy = File(tempRoot, "${idx}_$fileName")
                        if (ZenShizukuBridge.copyRemoteFile(service, remotePath, localCopy)) {
                            // Also pull SQLite WAL/SHM sidecars if present so uncommitted transactions parse cleanly
                            ZenShizukuBridge.copyRemoteFile(service, "$remotePath-wal", File(tempRoot, "${idx}_$fileName-wal"))
                            ZenShizukuBridge.copyRemoteFile(service, "$remotePath-shm", File(tempRoot, "${idx}_$fileName-shm"))
                            copiedAny = true
                            parseExtractedFile(
                                file = localCopy,
                                originalName = fileName,
                                sourceName = browser.appName,
                                passwords = passwords,
                                bookmarks = bookmarks,
                                tabs = tabs,
                                history = history
                            )
                        }
                    }

                    if (!copiedAny && !blockedBySandboxing) {
                        val lsCheck = runCatching {
                            service.runShellCommand("ls -d /data/user/0/${browser.packageName} /data/data/${browser.packageName} 2>&1")
                        }.getOrDefault("")
                        if (uid != 0 && (lsCheck.contains("Permission denied", ignoreCase = true) || discovered.isEmpty())) {
                            blockedBySandboxing = true
                            diagnostic = "Shizuku is running via ADB Shell (UID $uid). Grant Direct Root (su), use ADB commands below, or pick exported files from ${browser.appName}."
                        }
                    }
                }
            } else if (!rootSucceededWithFiles && diagnostic == null) {
                blockedBySandboxing = true
                diagnostic = when (shizukuStatus) {
                    ShizukuBridgeStatus.NOT_INSTALLED ->
                        "Android isolates ${browser.appName}'s private data. Grant Root (su), install Shizuku, stage files via ADB, or load exported files (.csv, .html, .json, .sqlite)."
                    ShizukuBridgeStatus.SERVICE_NOT_RUNNING ->
                        "Shizuku app is installed but not running. Grant Root (su), start Shizuku via Wireless ADB, or load exported files below."
                    ShizukuBridgeStatus.PERMISSION_REQUIRED ->
                        "Grant Root (su) or Shizuku permission to let Zen scan ${browser.appName} storage, or select exported files below."
                    else -> null
                }
            }

            // 3. Also scan accessible public/staging directories on storage
            val publicCandidates = collectAccessibleBrowserFiles(browser.packageName)
            for (file in publicCandidates) {
                if (!visitedPaths.add(file.absolutePath)) continue
                parseExtractedFile(
                    file = file,
                    originalName = file.name,
                    sourceName = browser.appName,
                    passwords = passwords,
                    bookmarks = bookmarks,
                    tabs = tabs,
                    history = history
                )
            }
        } finally {
            tempRoot.deleteRecursively()
        }

        val total = passwords.size + bookmarks.size + tabs.size + history.size
        BrowserExtractionResult(
            browserName = browser.appName,
            packageName = browser.packageName,
            passwords = passwords.values.toList(),
            bookmarks = bookmarks.values.toList(),
            tabs = tabs.values.toList(),
            history = history.values.sortedByDescending { it.visitedAt },
            usedChannel = channelUsed,
            diagnosticMessage = if (total == 0) diagnostic else null,
            needsPrivilegedOrExportFallback = total == 0 && blockedBySandboxing
        )
    }

    suspend fun extractFromExportUris(
        context: Context,
        uris: List<Uri>,
        browserName: String,
        packageName: String
    ): BrowserExtractionResult = withContext(Dispatchers.IO) {
        val passwords = linkedMapOf<String, ImportedPasswordRecord>()
        val bookmarks = linkedMapOf<String, ImportedBookmarkRecord>()
        val tabs = linkedMapOf<String, ImportedTab>()
        val history = linkedMapOf<String, ImportedHistoryRecord>()
        val tempRoot = File(context.cacheDir, "uri_import_${System.currentTimeMillis()}").apply { mkdirs() }

        try {
            uris.forEachIndexed { idx, uri ->
                val displayName = resolveDisplayName(context, uri)
                val destFile = File(tempRoot, "${idx}_$displayName")
                val copied = runCatching {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        FileOutputStream(destFile).use { output ->
                            input.copyTo(output)
                        }
                    }
                    destFile.exists() && destFile.length() > 0L
                }.getOrDefault(false)

                if (copied) {
                    parseExtractedFile(
                        file = destFile,
                        originalName = displayName,
                        sourceName = browserName,
                        passwords = passwords,
                        bookmarks = bookmarks,
                        tabs = tabs,
                        history = history
                    )
                }
            }
        } finally {
            tempRoot.deleteRecursively()
        }

        val result = BrowserExtractionResult(
            browserName = browserName,
            packageName = packageName,
            passwords = passwords.values.toList(),
            bookmarks = bookmarks.values.toList(),
            tabs = tabs.values.toList(),
            history = history.values.sortedByDescending { it.visitedAt },
            usedChannel = "Selected Export Files (${uris.size})",
            diagnosticMessage = if (passwords.isEmpty() && bookmarks.isEmpty() && tabs.isEmpty() && history.isEmpty()) {
                "No recognizable passwords, bookmarks, tabs, or history entries found in the selected files."
            } else null,
            needsPrivilegedOrExportFallback = false
        )
        result
    }

    private fun resolveDisplayName(context: Context, uri: Uri): String {
        runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val name = cursor.getString(0)
                    if (!name.isNullOrBlank()) return name
                }
            }
        }
        return uri.lastPathSegment?.substringAfterLast('/')?.ifBlank { "export_file" } ?: "export_file"
    }

    private fun collectAccessibleBrowserFiles(packageName: String): List<File> {
        val found = mutableListOf<File>()
        val extStorage = runCatching { Environment.getExternalStorageDirectory() }.getOrNull() ?: return found
        val dirsToScan = listOf(
            File(extStorage, "Download/ZenImport/$packageName"),
            File(extStorage, "Download/ZenImport"),
            File(extStorage, "Android/data/$packageName/files"),
            File(extStorage, "Download"),
            File(extStorage, "Documents")
        )
        for (dir in dirsToScan) {
            if (!dir.exists() || !dir.isDirectory) continue
            val children = dir.listFiles() ?: continue
            for (file in children) {
                if (!file.isFile || !file.canRead() || file.length() <= 0L || file.length() > 32L * 1024L * 1024L) {
                    continue
                }
                val lower = file.name.lowercase()
                val inScopedImportFolder = dir.name.equals(packageName, ignoreCase = true) ||
                    dir.name.equals("ZenImport", ignoreCase = true) ||
                    dir.absolutePath.contains(packageName)
                val looksLikeBrowserExport = lower.contains("password") ||
                    lower.contains("login") ||
                    lower.contains("bookmark") ||
                    lower == "history" ||
                    lower == "places.sqlite" ||
                    lower == "current tabs" ||
                    lower == "last tabs" ||
                    lower.contains("tabs") && (lower.endsWith(".json") || lower.endsWith(".txt") || lower.endsWith(".html"))
                if (inScopedImportFolder || looksLikeBrowserExport) {
                    found.add(file)
                }
            }
        }
        return found
    }

    fun parseExtractedFile(
        file: File,
        originalName: String,
        sourceName: String,
        passwords: MutableMap<String, ImportedPasswordRecord>,
        bookmarks: MutableMap<String, ImportedBookmarkRecord>,
        tabs: MutableMap<String, ImportedTab>,
        history: MutableMap<String, ImportedHistoryRecord>
    ) {
        val lower = originalName.lowercase()
        val isSqlite = isSqliteFile(file)

        if (isSqlite) {
            parseSqliteDatabase(file, lower, sourceName, passwords, bookmarks, tabs, history)
            return
        }

        val isBinaryTabFile = lower == "current tabs" || lower == "last tabs" ||
            lower == "current session" || lower == "last session" ||
            lower.startsWith("tabs_") ||
            (lower.startsWith("tab") && !lower.endsWith(".json") && !lower.endsWith(".txt") && !lower.endsWith(".html") && !lower.endsWith(".csv"))
        if (isBinaryTabFile) {
            val bytes = runCatching { file.readBytes() }.getOrDefault(ByteArray(0))
            extractUrlsFromBinarySession(bytes, sourceName).forEach { tab ->
                tabs.putIfAbsent(tab.url.trimEnd('/'), tab)
            }
            return
        }

        val text = runCatching { file.readText(Charsets.UTF_8) }.getOrNull() ?: return
        if (text.isBlank()) return

        when {
            lower.endsWith(".csv") || looksLikePasswordCsv(text) -> {
                parsePasswordsCsv(text).forEach { rec ->
                    passwords["${rec.domain}|${rec.username}"] = rec
                }
            }
            lower == "logins.json" || text.contains("\"logins\"") -> {
                parseFirefoxLoginsJson(text).forEach { rec ->
                    passwords["${rec.domain}|${rec.username}"] = rec
                }
            }
            lower == "bookmarks" || (text.trimStart().startsWith("{") && text.contains("\"roots\"") && text.contains("\"bookmark_bar\"")) -> {
                parseChromiumBookmarksJson(text).forEach { bm ->
                    bookmarks.putIfAbsent(bm.url.trimEnd('/'), bm)
                }
            }
            lower.contains("session") || text.contains("\"tabs\"") || text.contains("\"entries\"") -> {
                parseSessionJsonTabs(text, sourceName).forEach { tab ->
                    tabs.putIfAbsent(tab.url.trimEnd('/'), tab)
                }
                if (lower.contains("bookmark")) {
                    ZenTabImporter.parse(text, sourceName).forEach { t ->
                        bookmarks.putIfAbsent(t.url.trimEnd('/'), ImportedBookmarkRecord(t.title, t.url))
                    }
                }
            }
            lower.contains("history") && text.trimStart().startsWith("[") || text.contains("\"visitCount\"") -> {
                parseHistoryJson(text).forEach { h ->
                    history.putIfAbsent(h.url.trimEnd('/'), h)
                }
            }
            text.contains("<A ", ignoreCase = true) || lower.endsWith(".html") || lower.endsWith(".htm") -> {
                val parsed = ZenTabImporter.parse(text, sourceName)
                parsed.forEach { t ->
                    if (lower.contains("tab") && !lower.contains("bookmark")) {
                        tabs.putIfAbsent(t.url.trimEnd('/'), t)
                    } else {
                        bookmarks.putIfAbsent(t.url.trimEnd('/'), ImportedBookmarkRecord(t.title, t.url))
                    }
                }
            }
            else -> {
                val parsed = ZenTabImporter.parse(text, sourceName)
                parsed.forEach { t ->
                    tabs.putIfAbsent(t.url.trimEnd('/'), t)
                }
            }
        }
    }

    private fun isSqliteFile(file: File): Boolean {
        if (!file.exists() || file.length() < 16L) return false
        val header = ByteArray(16)
        runCatching {
            file.inputStream().use { it.read(header) }
        }.onFailure { return false }
        return String(header, Charsets.US_ASCII).startsWith("SQLite format 3")
    }

    private fun parseSqliteDatabase(
        dbFile: File,
        lowerName: String,
        sourceName: String,
        passwords: MutableMap<String, ImportedPasswordRecord>,
        bookmarks: MutableMap<String, ImportedBookmarkRecord>,
        tabs: MutableMap<String, ImportedTab>,
        history: MutableMap<String, ImportedHistoryRecord>
    ) {
        var db: SQLiteDatabase? = null
        try {
            db = SQLiteDatabase.openDatabase(dbFile.absolutePath, null, SQLiteDatabase.OPEN_READONLY)
            val tables = mutableSetOf<String>()
            db.rawQuery("SELECT name FROM sqlite_master WHERE type='table'", null).use { c ->
                while (c.moveToNext()) {
                    c.getString(0)?.lowercase()?.let { tables.add(it) }
                }
            }

            // Chromium History (`urls` table)
            if ("urls" in tables) {
                runCatching {
                    db.rawQuery(
                        "SELECT url, title, last_visit_time FROM urls WHERE url LIKE 'http%' ORDER BY last_visit_time DESC LIMIT 400",
                        null
                    ).use { c ->
                        while (c.moveToNext()) {
                            val url = c.getString(0)?.trim().orEmpty()
                            if (url.isBlank()) continue
                            val title = c.getString(1)?.trim().orEmpty()
                                .ifBlank { ZenPrivacyEngine.extractHostDisplay(url) }
                            val chromeMicros = c.getLong(2)
                            val unixMs = if (chromeMicros > 0L) {
                                ((chromeMicros / 1000L) - CHROME_EPOCH_OFFSET_MS).coerceAtLeast(0L)
                            } else System.currentTimeMillis()
                            history.putIfAbsent(url.trimEnd('/'), ImportedHistoryRecord(title, url, unixMs))
                        }
                    }
                }
            }

            // Chromium Login Data (`logins` table)
            if ("logins" in tables) {
                runCatching {
                    db.rawQuery(
                        "SELECT origin_url, username_value, password_value FROM logins",
                        null
                    ).use { c ->
                        while (c.moveToNext()) {
                            val origin = c.getString(0)?.trim().orEmpty()
                            val username = c.getString(1)?.trim().orEmpty()
                            val pwBytes = runCatching { c.getBlob(2) }.getOrNull()
                            val decodedPw = decodeReadablePasswordBytes(pwBytes)
                            if (origin.isNotBlank() && username.isNotBlank() && !decodedPw.isNullOrBlank()) {
                                val domain = ZenPrivacyEngine.extractHostDisplay(origin).ifBlank { origin }
                                passwords["$domain|$username"] = ImportedPasswordRecord(
                                    domain = domain,
                                    url = origin,
                                    username = username,
                                    password = decodedPw
                                )
                            }
                        }
                    }
                }
            }

            // Firefox `places.sqlite` (`moz_places` and `moz_bookmarks`)
            if ("moz_places" in tables) {
                runCatching {
                    db.rawQuery(
                        "SELECT url, title, last_visit_date FROM moz_places WHERE visit_count > 0 AND url LIKE 'http%' ORDER BY last_visit_date DESC LIMIT 400",
                        null
                    ).use { c ->
                        while (c.moveToNext()) {
                            val url = c.getString(0)?.trim().orEmpty()
                            if (url.isBlank()) continue
                            val title = c.getString(1)?.trim().orEmpty()
                                .ifBlank { ZenPrivacyEngine.extractHostDisplay(url) }
                            val prTimeMicros = c.getLong(2)
                            val unixMs = if (prTimeMicros > 0L) prTimeMicros / 1000L else System.currentTimeMillis()
                            history.putIfAbsent(url.trimEnd('/'), ImportedHistoryRecord(title, url, unixMs))
                        }
                    }
                }
            }

            if ("moz_bookmarks" in tables && "moz_places" in tables) {
                runCatching {
                    db.rawQuery(
                        """
                        SELECT b.title, p.url
                        FROM moz_bookmarks b
                        JOIN moz_places p ON b.fk = p.id
                        WHERE b.type = 1 AND p.url LIKE 'http%'
                        LIMIT 1000
                        """.trimIndent(),
                        null
                    ).use { c ->
                        while (c.moveToNext()) {
                            val title = c.getString(0)?.trim().orEmpty()
                            val url = c.getString(1)?.trim().orEmpty()
                            if (url.isBlank()) continue
                            bookmarks.putIfAbsent(
                                url.trimEnd('/'),
                                ImportedBookmarkRecord(
                                    title = title.ifBlank { ZenPrivacyEngine.extractHostDisplay(url) },
                                    url = url
                                )
                            )
                        }
                    }
                }
            }

            // Generic tabs/bookmarks/history tables (e.g. Via / Samsung / Fenix)
            if ("tabs" in tables) {
                readGenericUrlTable(db, "tabs") { title, url ->
                    tabs.putIfAbsent(url.trimEnd('/'), ImportedTab(url = url, title = title, source = sourceName))
                }
            }
            if ("bookmarks" in tables && "moz_bookmarks" !in tables) {
                readGenericUrlTable(db, "bookmarks") { title, url ->
                    bookmarks.putIfAbsent(url.trimEnd('/'), ImportedBookmarkRecord(title = title, url = url))
                }
            }
            if ("history" in tables && "urls" !in tables) {
                readGenericUrlTable(db, "history") { title, url ->
                    history.putIfAbsent(url.trimEnd('/'), ImportedHistoryRecord(title = title, url = url, visitedAt = System.currentTimeMillis()))
                }
            }
        } catch (_: Throwable) {
        } finally {
            runCatching { db?.close() }
        }
    }

    private fun readGenericUrlTable(
        db: SQLiteDatabase,
        tableName: String,
        onRow: (title: String, url: String) -> Unit
    ) {
        runCatching {
            db.rawQuery("SELECT * FROM $tableName LIMIT 500", null).use { c ->
                val urlCol = c.columnNames.indexOfFirst { it.equals("url", true) || it.equals("link", true) || it.equals("uri", true) }
                val titleCol = c.columnNames.indexOfFirst { it.equals("title", true) || it.equals("name", true) }
                if (urlCol < 0) return@use
                while (c.moveToNext()) {
                    val url = c.getString(urlCol)?.trim().orEmpty()
                    if (!url.startsWith("http://", true) && !url.startsWith("https://", true)) continue
                    val title = if (titleCol >= 0) c.getString(titleCol)?.trim().orEmpty() else ""
                    onRow(title.ifBlank { ZenPrivacyEngine.extractHostDisplay(url) }, url)
                }
            }
        }
    }

    private fun decodeReadablePasswordBytes(bytes: ByteArray?): String? {
        if (bytes == null || bytes.isEmpty()) return null
        val asText = String(bytes, Charsets.UTF_8)
        // Chromium DPAPI / Keystore blobs begin with v10/v11 or non-printable control chars
        if (asText.startsWith("v10") || asText.startsWith("v11")) return null
        if (asText.any { it.code < 32 && it != '\n' && it != '\r' && it != '\t' }) return null
        return asText.takeIf { it.isNotBlank() }
    }

    fun parseChromiumBookmarksJson(jsonText: String): List<ImportedBookmarkRecord> {
        val out = mutableListOf<ImportedBookmarkRecord>()
        runCatching {
            val root = JSONObject(jsonText)
            val roots = root.optJSONObject("roots") ?: return@runCatching
            val keys = roots.keys()
            while (keys.hasNext()) {
                val folderKey = keys.next()
                val node = roots.optJSONObject(folderKey) ?: continue
                walkChromiumBookmarkNode(node, folderKey, out)
            }
        }
        return out
    }

    private fun walkChromiumBookmarkNode(
        node: JSONObject,
        folderName: String,
        out: MutableList<ImportedBookmarkRecord>
    ) {
        val type = node.optString("type")
        if (type.equals("url", ignoreCase = true)) {
            val url = node.optString("url").trim()
            if (url.startsWith("http://", true) || url.startsWith("https://", true)) {
                val title = node.optString("name").trim()
                    .ifBlank { ZenPrivacyEngine.extractHostDisplay(url) }
                out.add(ImportedBookmarkRecord(title = title, url = url, folder = folderName))
            }
            return
        }
        val currentFolder = node.optString("name").ifBlank { folderName }
        val children = node.optJSONArray("children") ?: return
        for (i in 0 until children.length()) {
            val child = children.optJSONObject(i) ?: continue
            walkChromiumBookmarkNode(child, currentFolder, out)
        }
    }

    fun looksLikePasswordCsv(text: String): Boolean {
        val firstLine = text.lineSequence().firstOrNull { it.isNotBlank() }?.lowercase() ?: return false
        return firstLine.contains("username") && firstLine.contains("password") &&
            (firstLine.contains("url") || firstLine.contains("origin") || firstLine.contains("website") || firstLine.contains("hostname"))
    }

    fun parsePasswordsCsv(csvText: String): List<ImportedPasswordRecord> {
        val rows = parseCsvRows(csvText)
        if (rows.size < 2) return emptyList()
        val header = rows.first().map { it.trim().lowercase().removePrefix("\uFEFF") }

        val urlIdx = header.indexOfFirst {
            it in setOf("url", "origin", "origin_url", "hostname", "website", "login_uri", "uri", "site")
        }
        val nameIdx = header.indexOfFirst { it in setOf("name", "title", "label") }
        val userIdx = header.indexOfFirst {
            it in setOf("username", "user", "login_username", "account", "email")
        }
        val passIdx = header.indexOfFirst {
            it in setOf("password", "pass", "login_password")
        }

        if (userIdx < 0 || passIdx < 0) return emptyList()

        val out = mutableListOf<ImportedPasswordRecord>()
        for (i in 1 until rows.size) {
            val cols = rows[i]
            val user = cols.getOrNull(userIdx)?.trim().orEmpty()
            val pass = cols.getOrNull(passIdx) ?: ""
            val rawUrl = if (urlIdx >= 0) cols.getOrNull(urlIdx)?.trim().orEmpty() else ""
            val fallbackName = if (nameIdx >= 0) cols.getOrNull(nameIdx)?.trim().orEmpty() else ""
            val url = rawUrl.ifBlank { fallbackName }
            if (url.isBlank() || user.isBlank() || pass.isEmpty()) continue
            val domain = ZenPrivacyEngine.extractHostDisplay(url).ifBlank { url }
            out.add(
                ImportedPasswordRecord(
                    domain = domain,
                    url = url,
                    username = user,
                    password = pass
                )
            )
        }
        return out
    }

    private fun parseCsvRows(input: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        var currentRow = mutableListOf<String>()
        val field = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < input.length) {
            val ch = input[i]
            when {
                inQuotes -> {
                    if (ch == '"') {
                        if (i + 1 < input.length && input[i + 1] == '"') {
                            field.append('"')
                            i++
                        } else {
                            inQuotes = false
                        }
                    } else {
                        field.append(ch)
                    }
                }
                ch == '"' -> inQuotes = true
                ch == ',' -> {
                    currentRow.add(field.toString())
                    field.setLength(0)
                }
                ch == '\r' -> {
                    if (i + 1 < input.length && input[i + 1] == '\n') i++
                    currentRow.add(field.toString())
                    field.setLength(0)
                    if (currentRow.any { it.isNotEmpty() }) rows.add(currentRow)
                    currentRow = mutableListOf()
                }
                ch == '\n' -> {
                    currentRow.add(field.toString())
                    field.setLength(0)
                    if (currentRow.any { it.isNotEmpty() }) rows.add(currentRow)
                    currentRow = mutableListOf()
                }
                else -> field.append(ch)
            }
            i++
        }
        if (field.isNotEmpty() || currentRow.isNotEmpty()) {
            currentRow.add(field.toString())
            if (currentRow.any { it.isNotEmpty() }) rows.add(currentRow)
        }
        return rows
    }

    fun parseFirefoxLoginsJson(jsonText: String): List<ImportedPasswordRecord> {
        val out = mutableListOf<ImportedPasswordRecord>()
        runCatching {
            val root = JSONObject(jsonText)
            val logins = root.optJSONArray("logins") ?: return@runCatching
            for (i in 0 until logins.length()) {
                val obj = logins.optJSONObject(i) ?: continue
                val url = obj.optString("hostname").ifBlank { obj.optString("origin") }.trim()
                val username = obj.optString("username").trim()
                val password = obj.optString("password")
                if (url.isNotBlank() && username.isNotBlank() && password.isNotBlank()) {
                    val domain = ZenPrivacyEngine.extractHostDisplay(url).ifBlank { url }
                    out.add(ImportedPasswordRecord(domain, url, username, password))
                }
            }
        }
        return out
    }

    fun parseSessionJsonTabs(jsonText: String, sourceName: String): List<ImportedTab> {
        val out = mutableListOf<ImportedTab>()
        runCatching {
            val trimmed = jsonText.trim()
            if (trimmed.startsWith("[")) {
                val arr = JSONArray(trimmed)
                collectTabsFromJsonArray(arr, sourceName, out)
            } else {
                val obj = JSONObject(trimmed)
                val tabsArr = obj.optJSONArray("tabs")
                if (tabsArr != null) {
                    collectTabsFromJsonArray(tabsArr, sourceName, out)
                }
                val windowsArr = obj.optJSONArray("windows")
                if (windowsArr != null) {
                    for (w in 0 until windowsArr.length()) {
                        val winObj = windowsArr.optJSONObject(w) ?: continue
                        winObj.optJSONArray("tabs")?.let { collectTabsFromJsonArray(it, sourceName, out) }
                    }
                }
            }
        }
        return out
    }

    private fun collectTabsFromJsonArray(arr: JSONArray, sourceName: String, out: MutableList<ImportedTab>) {
        for (i in 0 until arr.length()) {
            val item = arr.optJSONObject(i) ?: continue
            var url = item.optString("url").trim()
            var title = item.optString("title").trim()
            if (url.isBlank()) {
                val stateObj = item.optJSONObject("state") ?: item
                val entries = stateObj.optJSONArray("entries")
                if (entries != null && entries.length() > 0) {
                    val idx = stateObj.optInt("index", entries.length()).coerceIn(1, entries.length()) - 1
                    val entry = entries.optJSONObject(idx) ?: entries.optJSONObject(entries.length() - 1)
                    if (entry != null) {
                        url = entry.optString("url").trim()
                        title = entry.optString("title").trim()
                    }
                }
            }
            if (url.startsWith("http://", true) || url.startsWith("https://", true)) {
                out.add(
                    ImportedTab(
                        url = url,
                        title = title.ifBlank { ZenPrivacyEngine.extractHostDisplay(url) },
                        source = sourceName
                    )
                )
            }
        }
    }

    fun parseHistoryJson(jsonText: String): List<ImportedHistoryRecord> {
        val out = mutableListOf<ImportedHistoryRecord>()
        runCatching {
            val arr = JSONArray(jsonText.trim())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val url = obj.optString("url").trim()
                if (!url.startsWith("http://", true) && !url.startsWith("https://", true)) continue
                val title = obj.optString("title").trim().ifBlank { ZenPrivacyEngine.extractHostDisplay(url) }
                val ts = obj.optLong("lastVisitTime", obj.optLong("timestamp", System.currentTimeMillis()))
                out.add(ImportedHistoryRecord(title = title, url = url, visitedAt = ts))
            }
        }
        return out
    }

    fun extractUrlsFromBinarySession(bytes: ByteArray, sourceName: String): List<ImportedTab> {
        if (bytes.isEmpty()) return emptyList()
        val ascii = String(bytes, Charsets.ISO_8859_1)
        val urlRegex = Regex("""https?://[A-Za-z0-9\-._~:/?#\[\]@!$&'()*+,;=%]{4,240}""")
        return urlRegex.findAll(ascii)
            .map { it.value.trimEnd('.', ',', ';', ')') }
            .filter { !it.contains("chrome-extension://") && !it.endsWith(".png") && !it.endsWith(".ico") }
            .distinctBy { it.trimEnd('/') }
            .take(100)
            .map { url ->
                ImportedTab(
                    url = url,
                    title = ZenPrivacyEngine.extractHostDisplay(url),
                    source = sourceName
                )
            }
            .toList()
    }
}
