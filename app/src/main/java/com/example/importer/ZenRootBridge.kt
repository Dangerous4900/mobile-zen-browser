package com.example.importer

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.TimeUnit

data class RootCommandResult(
    val exitCode: Int,
    val stdout: String,
    val stderr: String = ""
)

interface RootShellExecutor {
    fun binaryExists(): Boolean
    fun execute(script: String, useMountMaster: Boolean = true, timeoutSeconds: Long = 10L): RootCommandResult
}

object SystemRootShellExecutor : RootShellExecutor {
    private val KNOWN_SU_PATHS = listOf(
        "/system/bin/su",
        "/system/xbin/su",
        "/sbin/su",
        "/su/bin/su",
        "/debug_ramdisk/su",
        "/vendor/bin/su",
        "/data/adb/ksu/bin/su",
        "/data/adb/ap/bin/su",
        "/data/adb/magisk/su"
    )

    override fun binaryExists(): Boolean {
        if (KNOWN_SU_PATHS.any { path ->
                runCatching {
                    val f = File(path)
                    f.exists()
                }.getOrDefault(false)
            }
        ) {
            return true
        }
        return runCatching {
            val proc = ProcessBuilder("sh", "-c", "command -v su")
                .redirectErrorStream(true)
                .start()
            val finished = proc.waitFor(2, TimeUnit.SECONDS)
            if (!finished) {
                proc.destroyForcibly()
                false
            } else {
                proc.exitValue() == 0 && proc.inputStream.bufferedReader().readText().isNotBlank()
            }
        }.getOrDefault(false)
    }

    override fun execute(script: String, useMountMaster: Boolean, timeoutSeconds: Long): RootCommandResult {
        val suBin = KNOWN_SU_PATHS.firstOrNull { File(it).exists() } ?: "su"
        val args = if (useMountMaster) listOf(suBin, "-mm") else listOf(suBin)
        return runCatching {
            val proc = ProcessBuilder(args).start()
            proc.outputStream.bufferedWriter().use { writer ->
                writer.write(script)
                if (!script.endsWith("\n")) writer.write("\n")
                writer.write("exit\n")
                writer.flush()
            }
            val finished = proc.waitFor(timeoutSeconds, TimeUnit.SECONDS)
            if (!finished) {
                proc.destroyForcibly()
                RootCommandResult(exitCode = -1, stdout = "", stderr = "Root command timed out")
            } else {
                val out = proc.inputStream.bufferedReader().use { it.readText() }
                val err = proc.errorStream.bufferedReader().use { it.readText() }
                RootCommandResult(exitCode = proc.exitValue(), stdout = out, stderr = err)
            }
        }.getOrElse { t ->
            RootCommandResult(exitCode = -1, stdout = "", stderr = t.message.orEmpty())
        }
    }
}

/**
 * Direct `su` root bridge for copying isolated browser profile databases
 * (`/data/user/0/<pkg>/...` & `/data/data/<pkg>/...`) into a temporary staging
 * directory readable by Zen Browser. Works cleanly on Magisk, KernelSU, APatch,
 * and standard rooted ROMs without requiring Shizuku.
 */
object ZenRootBridge {

    @Volatile
    internal var executor: RootShellExecutor = SystemRootShellExecutor

    @Volatile
    private var sessionStatus: RootAccessStatus? = null

    fun resetSessionCacheForTesting() {
        sessionStatus = null
    }

    fun isSuBinaryPresent(): Boolean = executor.binaryExists()

    fun getCachedOrQuickStatus(): RootAccessStatus {
        val cached = sessionStatus
        if (cached != null) return cached
        return if (isSuBinaryPresent()) {
            RootAccessStatus.AVAILABLE_UNGRANTED
        } else {
            RootAccessStatus.NOT_AVAILABLE
        }
    }

    fun shouldAutoAttemptOnExtract(): Boolean {
        return when (getCachedOrQuickStatus()) {
            RootAccessStatus.GRANTED, RootAccessStatus.AVAILABLE_UNGRANTED -> true
            RootAccessStatus.DENIED, RootAccessStatus.NOT_AVAILABLE -> false
        }
    }

    suspend fun requestRootAccess(): RootAccessStatus = withContext(Dispatchers.IO) {
        if (!isSuBinaryPresent()) {
            sessionStatus = RootAccessStatus.NOT_AVAILABLE
            return@withContext RootAccessStatus.NOT_AVAILABLE
        }
        val firstTry = executor.execute("id", useMountMaster = true, timeoutSeconds = 8L)
        val res = if (firstTry.exitCode != 0 && !firstTry.stdout.contains("uid=0")) {
            executor.execute("id", useMountMaster = false, timeoutSeconds = 8L)
        } else {
            firstTry
        }
        val status = if (res.exitCode == 0 && res.stdout.contains("uid=0")) {
            RootAccessStatus.GRANTED
        } else {
            RootAccessStatus.DENIED
        }
        sessionStatus = status
        status
    }

    internal fun buildStagingScript(
        packageName: String,
        family: BrowserFamily,
        stageDirPath: String
    ): String {
        val safePkg = packageName.replace(Regex("[^A-Za-z0-9._]"), "")
        val escapedDest = stageDirPath.replace("'", "'\\''")
        val familyHint = family.name
        return """
            DEST='$escapedDest'
            PKG='$safePkg'
            FAM='$familyHint'
            mkdir -p "${'$'}DEST"
            idx=0
            copy_with_wal() {
              src="${'$'}1"
              [ -f "${'$'}src" ] || return
              [ -r "${'$'}src" ] || return
              sz=${'$'}(wc -c < "${'$'}src" 2>/dev/null || echo 0)
              [ "${'$'}sz" -gt 0 ] 2>/dev/null || return
              [ "${'$'}sz" -le 33554432 ] 2>/dev/null || return
              base=${'$'}(basename "${'$'}src")
              idx=${'$'}((idx + 1))
              out="${'$'}DEST/${'$'}{idx}_${'$'}{base}"
              cp -f "${'$'}src" "${'$'}out" 2>/dev/null || cat "${'$'}src" > "${'$'}out" 2>/dev/null || return
              [ -f "${'$'}{src}-wal" ] && cp -f "${'$'}{src}-wal" "${'$'}{out}-wal" 2>/dev/null
              [ -f "${'$'}{src}-shm" ] && cp -f "${'$'}{src}-shm" "${'$'}{out}-shm" 2>/dev/null
              chmod 0644 "${'$'}out" "${'$'}{out}-wal" "${'$'}{out}-shm" 2>/dev/null || true
              echo "OK:${'$'}out|${'$'}base"
            }

            for ROOT in "/data/user/0/${'$'}PKG" "/data/data/${'$'}PKG"; do
              [ -d "${'$'}ROOT" ] || continue
              for REL in \
                "app_chrome/Default/Bookmarks" \
                "app_chrome/Default/History" \
                "app_chrome/Default/Login Data" \
                "app_chrome/Default/Login Data For Account" \
                "app_chrome/Default/Current Tabs" \
                "app_chrome/Default/Last Tabs" \
                "app_chrome/Default/Current Session" \
                "app_chrome/Default/Last Session" \
                "app_sbrowser/Default/Bookmarks" \
                "app_sbrowser/Default/History" \
                "app_sbrowser/Default/Login Data" \
                "app_sbrowser/Default/Current Tabs" \
                "app_opera/Bookmarks" \
                "app_opera/History" \
                "app_opera/Login Data" \
                "app_opera/Current Tabs" \
                "files/places.sqlite" \
                "files/logins.json" \
                "files/bookmarks.html" \
                "files/logins.csv"
              do
                copy_with_wal "${'$'}ROOT/${'$'}REL"
              done

              for PAT in \
                "${'$'}ROOT/files/mozilla"/*/*.sqlite \
                "${'$'}ROOT/files/mozilla"/*/logins.json \
                "${'$'}ROOT/files/mozilla"/*/*session*.json* \
                "${'$'}ROOT/files"/*session* \
                "${'$'}ROOT/app_chrome/Default/Sessions"/* \
                "${'$'}ROOT/app_tabs/0"/* \
                "${'$'}ROOT/databases"/*.db \
                "${'$'}ROOT/databases"/*.sqlite
              do
                [ -e "${'$'}PAT" ] && copy_with_wal "${'$'}PAT"
              done
            done
            chmod 0755 "${'$'}DEST" 2>/dev/null || true
        """.trimIndent()
    }

    suspend fun extractBrowserFilesToDirectory(
        packageName: String,
        family: BrowserFamily,
        stageDir: File
    ): Pair<RootAccessStatus, List<Pair<File, String>>> = withContext(Dispatchers.IO) {
        if (!isSuBinaryPresent()) {
            sessionStatus = RootAccessStatus.NOT_AVAILABLE
            return@withContext RootAccessStatus.NOT_AVAILABLE to emptyList()
        }

        val currentStatus = requestRootAccess()
        if (currentStatus != RootAccessStatus.GRANTED) {
            return@withContext currentStatus to emptyList()
        }

        stageDir.mkdirs()
        val script = buildStagingScript(packageName, family, stageDir.absolutePath)
        val firstRun = executor.execute(script, useMountMaster = true, timeoutSeconds = 15L)
        val result = if (firstRun.exitCode != 0 && firstRun.stdout.isBlank()) {
            executor.execute(script, useMountMaster = false, timeoutSeconds = 15L)
        } else {
            firstRun
        }

        val copiedPairs = mutableListOf<Pair<File, String>>()
        result.stdout.lineSequence().forEach { line ->
            if (line.startsWith("OK:")) {
                val payload = line.removePrefix("OK:")
                val sep = payload.lastIndexOf('|')
                if (sep > 0) {
                    val localPath = payload.substring(0, sep).trim()
                    val origName = payload.substring(sep + 1).trim()
                    val f = File(localPath)
                    if (f.exists() && f.isFile && f.canRead() && f.length() > 0L) {
                        copiedPairs.add(f to origName)
                    }
                }
            }
        }

        // Fallback directory scan in case `echo OK:` was stripped by a wrapper
        if (copiedPairs.isEmpty()) {
            stageDir.listFiles()?.forEach { f ->
                if (f.isFile && f.canRead() && f.length() > 0L &&
                    !f.name.endsWith("-wal") && !f.name.endsWith("-shm")
                ) {
                    val origName = f.name.substringAfter('_', f.name)
                    copiedPairs.add(f to origName)
                }
            }
        }

        RootAccessStatus.GRANTED to copiedPairs
    }
}
