package com.example.extensions

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import org.json.JSONObject
import java.io.File

data class UnpackedExtensionMeta(
    val extKey: String,
    val popupRelativePath: String? = null,
    val optionsRelativePath: String? = null,
    val iconRelativePath: String? = null,
    val localeMessages: Map<String, String> = emptyMap(),
    val isDesktopOrigin: Boolean = false
)

/**
 * Stores unpacked WebExtension assets (manifest.json, popup HTML/JS/CSS, options page,
 * _locales, and icons) in app-private storage so desktop .crx, .zip, unsigned .xpi,
 * and unpacked directory extensions can display real icons and launch interactive popups.
 */
object ZenUnpackedExtensionStore {

    private const val ROOT_DIR = "zen_extensions_unpacked"
    private const val META_FILE = ".zen_meta.json"

    fun sanitizeKey(raw: String): String =
        raw.lowercase().replace(Regex("[^a-z0-9._-]"), "_").trim('_').ifBlank { "ext" }

    fun extensionDir(context: Context, key: String): File =
        File(File(context.filesDir, ROOT_DIR), sanitizeKey(key))

    fun saveAssets(
        context: Context,
        key: String,
        files: Map<String, ByteArray>,
        meta: UnpackedExtensionMeta
    ) {
        if (files.isEmpty()) return
        val dir = extensionDir(context, key)
        runCatching {
            if (dir.exists()) dir.deleteRecursively()
            dir.mkdirs()
            val canonicalRoot = dir.canonicalFile
            var totalWritten = 0L
            for ((relRaw, bytes) in files) {
                val rel = relRaw.replace('\\', '/').trimStart('/').removePrefix("./")
                if (rel.isBlank() || rel.split('/').any { it == ".." }) continue
                totalWritten += bytes.size
                if (totalWritten > 32L * 1024 * 1024) break
                val outFile = File(dir, rel)
                if (!outFile.canonicalFile.path.startsWith(canonicalRoot.path)) continue
                outFile.parentFile?.mkdirs()
                outFile.writeBytes(bytes)
            }
            val metaJson = JSONObject()
                .put("extKey", meta.extKey)
                .put("popupRelativePath", meta.popupRelativePath ?: "")
                .put("optionsRelativePath", meta.optionsRelativePath ?: "")
                .put("iconRelativePath", meta.iconRelativePath ?: "")
                .put("isDesktopOrigin", meta.isDesktopOrigin)
            val localesObj = JSONObject()
            meta.localeMessages.entries.take(250).forEach { (k, v) ->
                localesObj.put(k, v)
            }
            metaJson.put("localeMessages", localesObj)
            File(dir, META_FILE).writeText(metaJson.toString(), Charsets.UTF_8)
        }
    }

    fun deleteAssets(context: Context, vararg keys: String) {
        keys.filter { it.isNotBlank() }.forEach { key ->
            runCatching {
                val dir = extensionDir(context, key)
                if (dir.exists()) dir.deleteRecursively()
            }
        }
    }

    fun readMeta(context: Context, vararg keys: String): UnpackedExtensionMeta? {
        for (raw in keys) {
            if (raw.isBlank()) continue
            val dir = extensionDir(context, raw)
            val metaFile = File(dir, META_FILE)
            if (!metaFile.exists()) continue
            val parsed = runCatching {
                val obj = JSONObject(metaFile.readText(Charsets.UTF_8))
                val locales = HashMap<String, String>()
                val lObj = obj.optJSONObject("localeMessages")
                if (lObj != null) {
                    val iter = lObj.keys()
                    while (iter.hasNext()) {
                        val k = iter.next()
                        locales[k] = lObj.optString(k)
                    }
                }
                UnpackedExtensionMeta(
                    extKey = obj.optString("extKey", raw),
                    popupRelativePath = obj.optString("popupRelativePath").takeIf { it.isNotBlank() },
                    optionsRelativePath = obj.optString("optionsRelativePath").takeIf { it.isNotBlank() },
                    iconRelativePath = obj.optString("iconRelativePath").takeIf { it.isNotBlank() },
                    localeMessages = locales,
                    isDesktopOrigin = obj.optBoolean("isDesktopOrigin", false)
                )
            }.getOrNull()
            if (parsed != null) return parsed
        }
        return null
    }

    fun loadIconBitmap(context: Context, vararg keys: String): Bitmap? {
        for (raw in keys) {
            if (raw.isBlank()) continue
            val dir = extensionDir(context, raw)
            if (!dir.exists()) continue
            val meta = readMeta(context, raw)
            val candidatePaths = buildList {
                meta?.iconRelativePath?.let { add(it) }
                addAll(listOf("icon128.png", "icon96.png", "icon64.png", "icon48.png", "icons/icon128.png", "icons/icon48.png", "icon.png"))
            }
            for (rel in candidatePaths) {
                val file = File(dir, rel)
                if (file.exists() && file.isFile && !rel.endsWith(".svg", ignoreCase = true)) {
                    val bmp = runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()
                    if (bmp != null) return bmp
                }
            }
        }
        return null
    }

    fun resolvePopupFile(context: Context, vararg keys: String): File? {
        for (raw in keys) {
            if (raw.isBlank()) continue
            val meta = readMeta(context, raw) ?: continue
            val rel = meta.popupRelativePath ?: continue
            val dir = extensionDir(context, raw)
            val file = File(dir, rel)
            if (file.exists() && file.isFile) return file
        }
        return null
    }

    fun resolveOptionsFile(context: Context, vararg keys: String): File? {
        for (raw in keys) {
            if (raw.isBlank()) continue
            val meta = readMeta(context, raw) ?: continue
            val rel = meta.optionsRelativePath ?: continue
            val dir = extensionDir(context, raw)
            val file = File(dir, rel)
            if (file.exists() && file.isFile) return file
        }
        return null
    }

    /**
     * Builds a self-contained HTML string with the `chrome.*` / `browser.*` WebExtension polyfill
     * and inlined same-origin stylesheet/script resources so popup/options pages render cleanly
     * inside a WebView/GeckoView popup container.
     */
    fun buildStandalonePopupHtml(
        baseDir: File,
        htmlFile: File,
        shimScript: String,
        localeMessages: Map<String, String> = emptyMap()
    ): String {
        var html = runCatching { htmlFile.readText(Charsets.UTF_8) }.getOrDefault("")
        val htmlParent = htmlFile.parentFile ?: baseDir
        val canonicalBase = runCatching { baseDir.canonicalFile.path }.getOrDefault(baseDir.absolutePath)

        fun resolveLocalResource(ref: String): File? {
            val cleanRef = ref.substringBefore('?').substringBefore('#').trim()
            if (cleanRef.isBlank() ||
                cleanRef.startsWith("http://", true) ||
                cleanRef.startsWith("https://", true) ||
                cleanRef.startsWith("data:", true)
            ) return null
            val candidate = if (cleanRef.startsWith("/")) {
                File(baseDir, cleanRef.removePrefix("/"))
            } else {
                File(htmlParent, cleanRef)
            }
            val canPath = runCatching { candidate.canonicalFile.path }.getOrNull() ?: return null
            if (!canPath.startsWith(canonicalBase)) return null
            return candidate.takeIf { it.exists() && it.isFile }
        }

        // Inline relative <link rel="stylesheet" href="...">
        html = Regex("""<link\b[^>]*href=["']([^"']+)["'][^>]*>""", RegexOption.IGNORE_CASE).replace(html) { m ->
            val tag = m.value
            if (!tag.contains("stylesheet", ignoreCase = true)) {
                tag
            } else {
                val resFile = resolveLocalResource(m.groupValues[1])
                if (resFile != null) {
                    val css = runCatching { resFile.readText(Charsets.UTF_8) }.getOrDefault("")
                    "<style>\n$css\n</style>"
                } else tag
            }
        }

        // Inline relative <script src="..."></script>
        html = Regex("""<script\b([^>]*)src=["']([^"']+)["']([^>]*)>\s*</script>""", RegexOption.IGNORE_CASE).replace(html) { m ->
            val attrs = m.groupValues[1] + " " + m.groupValues[3]
            val resFile = resolveLocalResource(m.groupValues[2])
            if (resFile != null) {
                val js = runCatching { resFile.readText(Charsets.UTF_8) }.getOrDefault("")
                val typeAttr = if (attrs.contains("module", ignoreCase = true)) " type=\"module\"" else ""
                "<script$typeAttr>\n$js\n</script>"
            } else m.value
        }

        val localeJson = JSONObject().apply {
            localeMessages.entries.take(250).forEach { (k, v) -> put(k, v) }
        }.toString()

        val injectedPrelude = """
            <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0">
            <style>
                html, body { margin: 0; padding: 8px; max-width: 100%; overflow-x: hidden; font-family: system-ui, -apple-system, sans-serif; }
            </style>
            <script>
                (function() {
                    $shimScript
                    try {
                        var __zenExtLocaleMap = $localeJson;
                        var origGetMsg = window.chrome && window.chrome.i18n ? window.chrome.i18n.getMessage : null;
                        var localize = function(key, subs) {
                            if (!key) return '';
                            var val = __zenExtLocaleMap[String(key).toLowerCase()];
                            if (val) return val;
                            return origGetMsg ? origGetMsg(key, subs) : key;
                        };
                        if (window.browser && window.browser.i18n) window.browser.i18n.getMessage = localize;
                        if (window.chrome && window.chrome.i18n) window.chrome.i18n.getMessage = localize;
                    } catch(e) {}
                })();
            </script>
        """.trimIndent()

        return when {
            html.contains("<head>", ignoreCase = true) ->
                html.replaceFirst(Regex("<head>", RegexOption.IGNORE_CASE), Regex.escapeReplacement("<head>\n$injectedPrelude"))
            else -> {
                val htmlMatch = Regex("<html[^>]*>", RegexOption.IGNORE_CASE).find(html)
                if (htmlMatch != null) {
                    html.substring(0, htmlMatch.range.last + 1) +
                        "\n<head>$injectedPrelude</head>" +
                        html.substring(htmlMatch.range.last + 1)
                } else {
                    "<!DOCTYPE html><html><head>$injectedPrelude</head><body>$html</body></html>"
                }
            }
        }
    }
}
