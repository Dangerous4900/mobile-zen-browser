package com.example.importer

import java.io.File
import java.io.RandomAccessFile
import java.util.concurrent.TimeUnit
import kotlin.system.exitProcess

/**
 * Privileged Shizuku UserService running inside Shizuku's process (Root UID 0 or ADB Shell UID 2000).
 * Reads browser profile files and streams chunks over Binder so Zen Browser can import
 * passwords, bookmarks, open tabs, and history cleanly.
 */
class ZenShizukuUserService : IZenShizukuService.Stub() {

    override fun destroy() {
        exitProcess(0)
    }

    override fun getUid(): Int = android.os.Process.myUid()

    override fun probeBrowserPaths(packageName: String, family: String): String {
        val candidates = linkedSetOf<String>()
        val roots = listOf(
            "/data/user/0/$packageName",
            "/data/data/$packageName",
            "/sdcard/Android/data/$packageName",
            "/storage/emulated/0/Android/data/$packageName",
            "/sdcard/Download/ZenImport/$packageName",
            "/storage/emulated/0/Download/ZenImport/$packageName"
        )

        val relPaths = when (family.uppercase()) {
            "GECKO" -> listOf(
                "files/mozilla",
                "files/places.sqlite",
                "files/logins.json",
                "files/logins.csv",
                "files/bookmarks.html",
                "files",
                "databases",
                "app_fenix"
            )
            "CHROMIUM" -> listOf(
                "app_chrome/Default/Bookmarks",
                "app_chrome/Default/History",
                "app_chrome/Default/Login Data",
                "app_chrome/Default/Login Data For Account",
                "app_chrome/Default/Current Tabs",
                "app_chrome/Default/Current Session",
                "app_chrome/Default/Last Tabs",
                "app_chrome/Default/Last Session",
                "app_chrome/Default/Sessions",
                "app_tabs/0",
                "app_tabs",
                "app_sbrowser/Default/Bookmarks",
                "app_sbrowser/Default/History",
                "app_sbrowser/Default/Login Data",
                "app_sbrowser/Default/Current Tabs",
                "app_opera/Bookmarks",
                "app_opera/History",
                "app_opera/Login Data",
                "app_opera/Current Tabs",
                "app_webview/Default",
                "databases"
            )
            else -> listOf(
                "app_chrome/Default/Bookmarks",
                "app_chrome/Default/History",
                "app_chrome/Default/Login Data",
                "app_chrome/Default/Current Tabs",
                "app_tabs/0",
                "databases",
                "files"
            )
        }

        for (root in roots) {
            for (rel in relPaths) {
                val f = File(root, rel)
                if (f.exists()) {
                    if (f.isDirectory) {
                        collectInterestingFiles(f, 0, candidates)
                    } else if (f.canRead()) {
                        candidates.add(f.absolutePath)
                    }
                }
            }
            val rootFile = File(root)
            if (rootFile.exists() && rootFile.isDirectory) {
                collectInterestingFiles(rootFile, 0, candidates)
            }
        }

        return candidates.joinToString("\n")
    }

    private fun collectInterestingFiles(dir: File, depth: Int, out: MutableSet<String>) {
        if (depth > 3 || out.size >= 64) return
        val children = dir.listFiles() ?: return
        for (child in children) {
            if (out.size >= 64) break
            val name = child.name.lowercase()
            if (child.isDirectory) {
                if (depth < 3 && (name.contains("default") || name.contains("mozilla") || name.contains("session") ||
                        name == "files" || name == "databases" || name == "app_chrome" || name == "app_sbrowser" ||
                        name == "app_opera" || name == "app_tabs" || name == "0")
                ) {
                    collectInterestingFiles(child, depth + 1, out)
                }
            } else if (child.canRead() && child.length() in 1L..(32L * 1024L * 1024L)) {
                val isTarget = name == "bookmarks" ||
                    name == "history" ||
                    name == "login data" ||
                    name == "login data for account" ||
                    name == "places.sqlite" ||
                    name == "logins.json" ||
                    name.endsWith(".csv") ||
                    name.endsWith(".html") ||
                    name.contains("current tabs") ||
                    name.contains("last tabs") ||
                    name.contains("current session") ||
                    name.contains("session_storage") ||
                    name.startsWith("tabs_") ||
                    name.startsWith("tab") ||
                    name.contains("tabs") && (name.endsWith(".db") || name.endsWith(".json")) ||
                    name.contains("history") && name.endsWith(".db") ||
                    name.contains("bookmark") && (name.endsWith(".db") || name.endsWith(".json") || name.endsWith(".html"))
                if (isTarget) {
                    out.add(child.absolutePath)
                }
            }
        }
    }

    override fun listDirectoryFiles(dirPath: String): String {
        val dir = File(dirPath)
        if (!dir.exists() || !dir.isDirectory) return ""
        return dir.listFiles()
            ?.filter { it.isFile && it.canRead() }
            ?.joinToString("\n") { it.absolutePath }
            .orEmpty()
    }

    override fun getFileLength(path: String): Long {
        val f = File(path)
        return if (f.exists() && f.isFile && f.canRead()) f.length() else -1L
    }

    override fun readFileChunk(path: String, offset: Long, maxLength: Int): ByteArray {
        val f = File(path)
        if (!f.exists() || !f.isFile || !f.canRead()) return ByteArray(0)
        val total = f.length()
        if (offset < 0L || offset >= total) return ByteArray(0)
        val toRead = minOf(maxLength.toLong(), total - offset).toInt().coerceAtLeast(0)
        if (toRead == 0) return ByteArray(0)
        val buffer = ByteArray(toRead)
        RandomAccessFile(f, "r").use { raf ->
            raf.seek(offset)
            raf.readFully(buffer)
        }
        return buffer
    }

    override fun runShellCommand(command: String): String {
        return try {
            val proc = ProcessBuilder("sh", "-c", command)
                .redirectErrorStream(true)
                .start()
            val finished = proc.waitFor(8, TimeUnit.SECONDS)
            val output = proc.inputStream.bufferedReader().use { it.readText() }
            if (!finished) {
                proc.destroyForcibly()
                "$output\n[Timed out]"
            } else {
                output
            }
        } catch (t: Throwable) {
            "ERR: ${t.message}"
        }
    }
}
