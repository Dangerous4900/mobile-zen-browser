package com.example.extensions

import com.example.data.FirefoxExtensionEntity
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.UUID
import java.util.zip.ZipInputStream

sealed class ExtensionInstallTarget {
    data class UserscriptUrl(val url: String) : ExtensionInstallTarget()
    data class AmoAddon(
        val slug: String,
        val originalUrl: String,
        val isDesktopListing: Boolean = false
    ) : ExtensionInstallTarget()
    data class DirectXpiUrl(val url: String, val slug: String) : ExtensionInstallTarget()
    data class ChromeWebStoreAddon(
        val extensionId: String,
        val slug: String,
        val originalUrl: String
    ) : ExtensionInstallTarget()
    data class DirectCrxUrl(val url: String, val slug: String) : ExtensionInstallTarget()
    data class DirectZipUrl(val url: String, val slug: String) : ExtensionInstallTarget()
    data class Unsupported(val reason: String) : ExtensionInstallTarget()
}

data class ParsedWebExtension(
    val entity: FirefoxExtensionEntity,
    val supportsNativeGecko: Boolean,
    val warnings: List<String>,
    val geckoId: String = "",
    val popupRelativePath: String? = null,
    val optionsRelativePath: String? = null,
    val iconRelativePath: String? = null,
    val localeMessages: Map<String, String> = emptyMap(),
    val unpackedFiles: Map<String, ByteArray> = emptyMap(),
    val isCrxOrChromePackage: Boolean = false
)

/**
 * Unified mobile & desktop WebExtension compatibility layer:
 * - Firefox Add-ons (AMO desktop `/firefox/addon/...`, mobile `/android/addon/...`, bare slugs, `.xpi`)
 * - Chrome Web Store & Chromium packages (`.crx` CRX2/CRX3 unwrapping, `.zip`, unpacked folder manifests)
 * - Userscripts (`.user.js` / GreasyFork / OpenUserJS / GitHub)
 * - `_locales` i18n dictionary resolution, per-rule URL filtering, icons & HTML popup extraction
 */
object ZenExtensionCompatibility {

    private val CWS_ID_REGEX = Regex("^[a-p0-9]{32}$")

    fun resolveInstallTarget(rawUrl: String): ExtensionInstallTarget {
        val trimmedInput = rawUrl.trim()
        if (trimmedInput.isNotEmpty() &&
            !trimmedInput.contains("://") &&
            !trimmedInput.contains('/') &&
            !trimmedInput.contains(' ')
        ) {
            if (CWS_ID_REGEX.matches(trimmedInput.lowercase())) {
                val cwsId = trimmedInput.lowercase()
                return ExtensionInstallTarget.ChromeWebStoreAddon(
                    extensionId = cwsId,
                    slug = cwsId,
                    originalUrl = "https://chromewebstore.google.com/detail/$cwsId"
                )
            }
            if (Regex("^[a-zA-Z0-9._-]{2,120}$").matches(trimmedInput)) {
                return ExtensionInstallTarget.AmoAddon(
                    slug = trimmedInput,
                    originalUrl = "https://addons.mozilla.org/en-US/android/addon/$trimmedInput/",
                    isDesktopListing = false
                )
            }
        }

        val parsed = runCatching { java.net.URI(trimmedInput) }.getOrNull()
            ?: return ExtensionInstallTarget.Unsupported("Extension installs require a valid HTTPS URL")
        val scheme = parsed.scheme?.lowercase()
        val host = parsed.host?.lowercase()
        if (scheme != "https" || host.isNullOrBlank()) {
            return ExtensionInstallTarget.Unsupported("Extension installs require a valid HTTPS URL")
        }

        val lower = trimmedInput.lowercase()
        if (lower.endsWith(".user.js") || lower.contains(".user.js?")) {
            return ExtensionInstallTarget.UserscriptUrl(trimmedInput)
        }

        val path = parsed.path.orEmpty()
        val lowerPath = path.lowercase()

        // Chrome Web Store URLs (desktop Chrome / Chromium / Bare Browser compatible)
        val isCwsHost = host == "chromewebstore.google.com" ||
            (host == "chrome.google.com" && lowerPath.contains("/webstore"))
        if (isCwsHost) {
            val segments = path.split('/').filter { it.isNotBlank() }
            val extId = segments.lastOrNull { CWS_ID_REGEX.matches(it.lowercase()) }?.lowercase()
                ?: parsed.query?.let { q ->
                    Regex("(?:^|&)id=([a-z0-9]{32})", RegexOption.IGNORE_CASE).find(q)?.groupValues?.get(1)?.lowercase()
                }
            if (extId.isNullOrBlank()) {
                return ExtensionInstallTarget.Unsupported("Open a specific Chrome Web Store extension page before installing")
            }
            val detailIdx = segments.indexOfFirst { it.equals("detail", ignoreCase = true) }
            val slug = if (detailIdx >= 0 && detailIdx + 1 < segments.size && !CWS_ID_REGEX.matches(segments[detailIdx + 1].lowercase())) {
                segments[detailIdx + 1]
            } else {
                extId
            }
            return ExtensionInstallTarget.ChromeWebStoreAddon(
                extensionId = extId,
                slug = slug,
                originalUrl = trimmedInput
            )
        }

        // Direct .crx links (including clients2.google.com CRX redirects & GitHub releases)
        if (lowerPath.endsWith(".crx") || lower.contains(".crx?") || host == "clients2.google.com") {
            val rawName = path.substringAfterLast('/')
                .substringBefore(".crx")
                .substringBeforeLast('-')
                .replace('_', '-')
                .lowercase()
                .trim('-')
            val slug = rawName.ifBlank { "chrome-extension" }
            return ExtensionInstallTarget.DirectCrxUrl(trimmedInput, slug)
        }

        // Direct .zip WebExtension bundle links
        if (lowerPath.endsWith(".zip") || lower.contains(".zip?")) {
            val rawName = path.substringAfterLast('/')
                .substringBefore(".zip")
                .substringBeforeLast('-')
                .replace('_', '-')
                .lowercase()
                .trim('-')
            val slug = rawName.ifBlank { "zip-extension" }
            return ExtensionInstallTarget.DirectZipUrl(trimmedInput, slug)
        }

        // Firefox Add-ons (.xpi) or AMO CDN file URL
        val isAmo = host == "addons.mozilla.org" || host.endsWith(".addons.mozilla.org")
        val isDirectXpi = lowerPath.endsWith(".xpi") ||
            lower.contains(".xpi?") ||
            (isAmo && lowerPath.contains("/downloads/file/"))
        if (isDirectXpi) {
            val rawName = path.substringAfterLast('/')
                .substringBefore(".xpi")
                .substringBeforeLast('-')
                .replace('_', '-')
                .lowercase()
                .trim('-')
            val slug = rawName.ifBlank {
                path.substringAfterLast('/').substringBefore(".xpi").ifBlank { "firefox-addon" }
            }
            return ExtensionInstallTarget.DirectXpiUrl(trimmedInput, slug)
        }
        if (isAmo) {
            val segments = path.split('/').filter { it.isNotBlank() }
            val addonIndex = segments.indexOfFirst { it.equals("addon", ignoreCase = true) }
            val slug = if (addonIndex >= 0 && addonIndex + 1 < segments.size) segments[addonIndex + 1] else ""
            if (slug.isBlank()) {
                return ExtensionInstallTarget.Unsupported("Open a specific Mozilla Add-on page before installing")
            }
            val isDesktop = segments.any { it.equals("firefox", ignoreCase = true) } &&
                segments.none { it.equals("android", ignoreCase = true) }
            return ExtensionInstallTarget.AmoAddon(
                slug = slug,
                originalUrl = trimmedInput,
                isDesktopListing = isDesktop
            )
        }

        return ExtensionInstallTarget.Unsupported(
            "Unsupported extension URL. Use Firefox Add-ons, Chrome Web Store, .xpi, .crx, .zip, or .user.js."
        )
    }

    fun buildChromeWebStoreCrxUrl(extensionId: String): String {
        val cleanId = extensionId.trim().lowercase()
        return "https://clients2.google.com/service/update2/crx?response=redirect&acceptformat=crx2,crx3&prodversion=130.0.6723.117&x=id%3D$cleanId%26uc"
    }

    /**
     * Strips CRX2 / CRX3 binary headers from a Chrome/Chromium `.crx` package and returns
     * the underlying standard WebExtension ZIP payload. Passes through plain ZIP bytes unchanged.
     */
    fun unwrapCrxToZipBytes(rawBytes: ByteArray): ByteArray {
        val isCrxMagic = rawBytes.size >= 16 &&
            rawBytes[0] == 'C'.code.toByte() &&
            rawBytes[1] == 'r'.code.toByte() &&
            rawBytes[2] == '2'.code.toByte() &&
            rawBytes[3] == '4'.code.toByte()
        if (!isCrxMagic) {
            return rawBytes
        }

        val version = ByteBuffer.wrap(rawBytes, 4, 4).order(ByteOrder.LITTLE_ENDIAN).int
        val computedOffset = when (version) {
            2 -> {
                val pubKeyLen = ByteBuffer.wrap(rawBytes, 8, 4).order(ByteOrder.LITTLE_ENDIAN).int
                val sigLen = ByteBuffer.wrap(rawBytes, 12, 4).order(ByteOrder.LITTLE_ENDIAN).int
                if (pubKeyLen >= 0 && sigLen >= 0) 16L + pubKeyLen.toLong() + sigLen.toLong() else -1L
            }
            3 -> {
                val headerSize = ByteBuffer.wrap(rawBytes, 8, 4).order(ByteOrder.LITTLE_ENDIAN).int
                if (headerSize >= 0) 12L + headerSize.toLong() else -1L
            }
            else -> -1L
        }

        fun hasZipLocalHeaderAt(offset: Int): Boolean =
            offset >= 0 && offset + 4 <= rawBytes.size &&
                rawBytes[offset] == 0x50.toByte() &&
                rawBytes[offset + 1] == 0x4B.toByte() &&
                (rawBytes[offset + 2] == 0x03.toByte() || rawBytes[offset + 2] == 0x05.toByte()) &&
                (rawBytes[offset + 3] == 0x04.toByte() || rawBytes[offset + 3] == 0x06.toByte())

        if (computedOffset in 12L until (rawBytes.size - 4).toLong() && hasZipLocalHeaderAt(computedOffset.toInt())) {
            return rawBytes.copyOfRange(computedOffset.toInt(), rawBytes.size)
        }

        // Fallback scan for ZIP magic header inside header bounds (up to 128 KB)
        val maxScan = minOf(rawBytes.size - 4, 128 * 1024)
        for (idx in 12..maxScan) {
            if (hasZipLocalHeaderAt(idx)) {
                return rawBytes.copyOfRange(idx, rawBytes.size)
            }
        }
        throw IllegalArgumentException("Invalid or corrupted .crx extension header (version=$version)")
    }

    fun loadLocaleMessages(entryMap: Map<String, String>): Map<String, String> {
        val candidateKeys = entryMap.keys
            .filter { it.startsWith("_locales/") && it.endsWith("/messages.json") }
            .sortedWith(
                compareBy<String>(
                    { !it.startsWith("_locales/en/") },
                    { !it.startsWith("_locales/en_us/") },
                    { !it.startsWith("_locales/en_gb/") },
                    { it }
                )
            )
        val result = HashMap<String, String>()
        for (localeKey in candidateKeys) {
            val raw = entryMap[localeKey] ?: continue
            runCatching {
                val obj = JSONObject(raw)
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val msg = obj.optJSONObject(k)?.optString("message").orEmpty()
                    if (msg.isNotBlank() && !result.containsKey(k.lowercase())) {
                        result[k.lowercase()] = msg
                    }
                }
            }
            if (result.isNotEmpty()) break
        }
        return result
    }

    fun resolveManifestMessage(raw: String, localeMessages: Map<String, String>): String {
        val trimmed = raw.trim()
        if (!trimmed.startsWith("__MSG_") || !trimmed.endsWith("__") || trimmed.length <= 8) {
            return trimmed
        }
        val key = trimmed.substring(6, trimmed.length - 2).lowercase()
        return localeMessages[key]?.takeIf { it.isNotBlank() } ?: trimmed
    }

    private fun resolveBestIconPath(json: JSONObject, entryKeysLower: Set<String>): String? {
        val iconObjs = listOfNotNull(
            json.optJSONObject("icons"),
            json.optJSONObject("action")?.optJSONObject("default_icon"),
            json.optJSONObject("browser_action")?.optJSONObject("default_icon"),
            json.optJSONObject("page_action")?.optJSONObject("default_icon")
        )
        val preferredSizes = listOf("128", "96", "64", "48", "32", "256", "16")
        for (iconsObj in iconObjs) {
            for (sz in preferredSizes) {
                val rawPath = iconsObj.optString(sz).trim()
                if (rawPath.isNotBlank()) {
                    val norm = rawPath.replace('\\', '/').removePrefix("./").trimStart('/').lowercase()
                    if (norm in entryKeysLower) return norm
                }
            }
            val keys = iconsObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val rawPath = iconsObj.optString(k).trim()
                val norm = rawPath.replace('\\', '/').removePrefix("./").trimStart('/').lowercase()
                if (norm.isNotBlank() && norm in entryKeysLower) return norm
            }
        }
        return null
    }

    private fun resolveHtmlAssetPath(raw: String?, entryKeysLower: Set<String>): String? {
        val clean = raw?.replace('\\', '/')?.removePrefix("./")?.trimStart('/')?.lowercase()?.takeIf { it.isNotBlank() }
            ?: return null
        return clean.takeIf { it in entryKeysLower } ?: clean
    }

    private fun buildRuleGuardedScript(
        matches: List<String>,
        excludes: List<String>,
        rawCss: String,
        rawJs: String
    ): String {
        val matchesJson = JSONArray(matches).toString()
        val excludesJson = JSONArray(excludes).toString()
        val cssLiteral = if (rawCss.isNotBlank()) JSONObject.quote(rawCss) else "null"
        return buildString {
            append("(function(){\n")
            append("  try {\n")
            append("    var __m = ").append(matchesJson).append(";\n")
            append("    var __ex = ").append(excludesJson).append(";\n")
            append("    var __href = String(window.location.href || '');\n")
            append("    var __host = String(window.location.hostname || '').toLowerCase();\n")
            append("    function __matchOne(p) {\n")
            append("      p = String(p || '').trim().toLowerCase();\n")
            append("      if (!p) return false;\n")
            append("      if (p === '<all_urls>' || p === '*://*/*' || p === '*') return /^https?:\\/\\//i.test(__href);\n")
            append("      var idx = p.indexOf('://');\n")
            append("      if (idx >= 0) {\n")
            append("        var sp = p.slice(0, idx);\n")
            append("        if (sp !== '*' && window.location.protocol.replace(':','').toLowerCase() !== sp) return false;\n")
            append("        var rest = p.slice(idx + 3);\n")
            append("        var slash = rest.indexOf('/');\n")
            append("        var ph = (slash >= 0 ? rest.slice(0, slash) : rest).split(':')[0];\n")
            append("        var pp = slash >= 0 ? rest.slice(slash) : '/*';\n")
            append("        if (ph !== '*') {\n")
            append("          if (ph.indexOf('*.') === 0) { var d = ph.slice(2); if (__host !== d && !__host.endsWith('.' + d)) return false; }\n")
            append("          else if (__host !== ph) return false;\n")
            append("        }\n")
            append("        var pathQ = (window.location.pathname || '/') + (window.location.search || '');\n")
            append("        var rx = new RegExp('^' + pp.replace(/[.+?^\${}()|[\\]\\\\]/g, '\\\\$&').replace(/\\*/g, '.*') + '$', 'i');\n")
            append("        return rx.test(pathQ);\n")
            append("      }\n")
            append("      var rx2 = new RegExp('^' + p.replace(/[.+?^\${}()|[\\]\\\\]/g, '\\\\$&').replace(/\\*/g, '.*') + '$', 'i');\n")
            append("      return rx2.test(__href);\n")
            append("    }\n")
            append("    var __ok = !__m.length || __m.some(__matchOne);\n")
            append("    if (__ok && __ex.length && __ex.some(__matchOne)) __ok = false;\n")
            append("    if (!__ok) return;\n")
            if (rawCss.isNotBlank()) {
                append("    var __css = ").append(cssLiteral).append(";\n")
                append("    if (__css) { var __st = document.createElement('style'); __st.textContent = __css; (document.head || document.documentElement || document.body).appendChild(__st); }\n")
            }
            if (rawJs.isNotBlank()) {
                append(rawJs).append('\n')
            }
            append("  } catch(__ruleErr) {}\n")
            append("})();\n")
        }
    }

    fun extractPackageMetadataAndScripts(
        fileName: String,
        rawBytes: ByteArray,
        allowNativeBackgroundOnly: Boolean = true
    ): ParsedWebExtension {
        val isCrxMagic = rawBytes.size >= 4 &&
            rawBytes[0] == 'C'.code.toByte() &&
            rawBytes[1] == 'r'.code.toByte() &&
            rawBytes[2] == '2'.code.toByte() &&
            rawBytes[3] == '4'.code.toByte()
        val isCrxPackage = fileName.lowercase().endsWith(".crx") || isCrxMagic
        val zipBytes = if (isCrxPackage) unwrapCrxToZipBytes(rawBytes) else rawBytes

        val textEntryMap = mutableMapOf<String, String>()
        val rawAssetMap = linkedMapOf<String, ByteArray>()
        var entryCount = 0
        var selectedBytes = 0L
        var totalArchiveBytes = 0L

        ZipInputStream(ByteArrayInputStream(zipBytes)).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                entryCount++
                if (entryCount > 25_000) throw IllegalArgumentException("Archive exceeds safe entry limit")
                val normalizedName = entry.name.replace('\\', '/')
                    .removePrefix("./")
                    .trimStart('/')
                val safePath = normalizedName.split('/').none { it == ".." }
                val lowerName = normalizedName.lowercase()
                val isTextAsset = lowerName == "manifest.json" ||
                    lowerName.endsWith("/messages.json") ||
                    lowerName.endsWith(".js") ||
                    lowerName.endsWith(".css") ||
                    lowerName.endsWith(".html") ||
                    lowerName.endsWith(".htm") ||
                    lowerName.endsWith(".json")
                val isIconAsset = lowerName.endsWith(".png") ||
                    lowerName.endsWith(".jpg") ||
                    lowerName.endsWith(".jpeg") ||
                    lowerName.endsWith(".webp") ||
                    lowerName.endsWith(".ico")
                val shouldRead = !entry.isDirectory && safePath && (isTextAsset || isIconAsset)
                val buffer = ByteArray(8192)
                if (shouldRead && (textEntryMap.size < 900 || lowerName == "manifest.json" || lowerName.endsWith("/messages.json"))) {
                    val output = ByteArrayOutputStream()
                    var fileBytes = 0
                    while (true) {
                        val count = zis.read(buffer)
                        if (count < 0) break
                        fileBytes += count
                        selectedBytes += count
                        totalArchiveBytes += count
                        if (fileBytes > 3 * 1024 * 1024 || selectedBytes > 24L * 1024 * 1024 || totalArchiveBytes > 80L * 1024 * 1024) {
                            throw IllegalArgumentException("Extension archive exceeds the import size limit")
                        }
                        output.write(buffer, 0, count)
                    }
                    val bytes = output.toByteArray()
                    if (isTextAsset) {
                        textEntryMap[lowerName] = bytes.toString(Charsets.UTF_8)
                    }
                    if (rawAssetMap.size < 350 && bytes.size <= 1024 * 1024) {
                        rawAssetMap[lowerName] = bytes
                    }
                } else {
                    while (true) {
                        val count = zis.read(buffer)
                        if (count < 0) break
                        totalArchiveBytes += count
                        if (totalArchiveBytes > 80L * 1024 * 1024) {
                            throw IllegalArgumentException("Extension archive exceeds the import size limit")
                        }
                    }
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }

        return buildParsedExtensionFromEntries(
            fileName = fileName,
            textEntryMap = textEntryMap,
            rawAssetMap = rawAssetMap,
            isCrxOrChromePackage = isCrxPackage,
            allowNativeBackgroundOnly = allowNativeBackgroundOnly
        )
    }

    /**
     * Parses an unpacked WebExtension directory (such as a folder loaded via Android SAF OpenDocumentTree).
     */
    fun extractUnpackedFilesAndMetadata(
        folderName: String,
        rawFiles: Map<String, ByteArray>,
        allowNativeBackgroundOnly: Boolean = true
    ): ParsedWebExtension {
        val textEntryMap = mutableMapOf<String, String>()
        val rawAssetMap = linkedMapOf<String, ByteArray>()
        var total = 0L
        for ((pathRaw, bytes) in rawFiles) {
            val lower = pathRaw.replace('\\', '/').removePrefix("./").trimStart('/').lowercase()
            if (lower.split('/').any { it == ".." }) continue
            total += bytes.size
            if (total > 24L * 1024 * 1024) break
            if (lower == "manifest.json" ||
                lower.endsWith("/messages.json") ||
                lower.endsWith(".js") ||
                lower.endsWith(".css") ||
                lower.endsWith(".html") ||
                lower.endsWith(".htm") ||
                lower.endsWith(".json")
            ) {
                textEntryMap[lower] = bytes.toString(Charsets.UTF_8)
            }
            if (rawAssetMap.size < 400 && bytes.size <= 1024 * 1024) {
                rawAssetMap[lower] = bytes
            }
        }
        return buildParsedExtensionFromEntries(
            fileName = "${folderName.ifBlank { "unpacked_extension" }}.zip",
            textEntryMap = textEntryMap,
            rawAssetMap = rawAssetMap,
            isCrxOrChromePackage = true,
            allowNativeBackgroundOnly = allowNativeBackgroundOnly
        )
    }

    private fun buildParsedExtensionFromEntries(
        fileName: String,
        textEntryMap: Map<String, String>,
        rawAssetMap: Map<String, ByteArray>,
        isCrxOrChromePackage: Boolean,
        allowNativeBackgroundOnly: Boolean
    ): ParsedWebExtension {
        val manifestRaw = textEntryMap["manifest.json"]
            ?: throw IllegalArgumentException("Extension package has no root manifest.json")
        val json = JSONObject(manifestRaw)
        val localeMessages = loadLocaleMessages(textEntryMap)

        val resolvedName = resolveManifestMessage(json.optString("name", ""), localeMessages)
        val extName = resolvedName.takeIf { it.isNotBlank() && !it.startsWith("__MSG_") }
            ?: fileName.substringBeforeLast(".").replace("-", " ").replace("_", " ").trim()
                .ifEmpty { "WebExtension" }
        val extVersion = json.optString("version", "1.0.0").ifBlank { "1.0.0" }
        val rawDescription = resolveManifestMessage(json.optString("description", ""), localeMessages)
        val defaultAuthor = if (isCrxOrChromePackage) "Desktop / Chrome Extension" else "Mozilla Add-ons"
        val extAuthor = resolveManifestMessage(json.optString("author", ""), localeMessages)
            .ifBlank { defaultAuthor }
        val manifestVersion = json.optInt("manifest_version", 2)

        val permsList = mutableListOf<String>()
        listOf("permissions", "host_permissions", "optional_permissions").forEach { key ->
            val arr = json.optJSONArray(key) ?: return@forEach
            for (i in 0 until arr.length()) {
                val p = arr.optString(i).trim()
                if (p.isNotBlank()) permsList.add(p)
            }
        }
        val extPermissions = permsList.distinct().joinToString(", ").ifBlank { "Standard web permissions" }

        val matchesSet = linkedSetOf<String>()
        val collectedCss = StringBuilder()
        val collectedJs = StringBuilder()
        var extRunAt = "document_idle"

        data class ContentRuleData(
            val matches: List<String>,
            val excludes: List<String>,
            val css: String,
            val js: String
        )
        val parsedRules = mutableListOf<ContentRuleData>()

        val contentScripts = json.optJSONArray("content_scripts")
        if (contentScripts != null) {
            for (i in 0 until contentScripts.length()) {
                val cs = contentScripts.optJSONObject(i) ?: continue
                when (cs.optString("run_at", "document_idle")) {
                    "document_start" -> extRunAt = "document_start"
                    "document_end" -> if (extRunAt != "document_start") extRunAt = "document_end"
                    else -> if (extRunAt != "document_start" && extRunAt != "document_end") extRunAt = "document_idle"
                }
                val ruleMatches = mutableListOf<String>()
                val matches = cs.optJSONArray("matches")
                if (matches != null) {
                    for (m in 0 until matches.length()) {
                        val pattern = matches.optString(m).trim()
                        if (pattern.isNotBlank()) {
                            matchesSet.add(pattern)
                            ruleMatches.add(pattern)
                        }
                    }
                }
                val ruleExcludes = mutableListOf<String>()
                val excludes = cs.optJSONArray("exclude_matches")
                if (excludes != null) {
                    for (e in 0 until excludes.length()) {
                        val pattern = excludes.optString(e).trim()
                        if (pattern.isNotBlank()) ruleExcludes.add(pattern)
                    }
                }
                val ruleCss = StringBuilder()
                val css = cs.optJSONArray("css")
                if (css != null) {
                    for (c in 0 until css.length()) {
                        val pathKey = css.optString(c).replace('\\', '/').removePrefix("./").trimStart('/').lowercase()
                        textEntryMap[pathKey]?.let { ruleCss.append(it).append('\n') }
                    }
                }
                val ruleJs = StringBuilder()
                val js = cs.optJSONArray("js")
                if (js != null) {
                    for (j in 0 until js.length()) {
                        val pathKey = js.optString(j).replace('\\', '/').removePrefix("./").trimStart('/').lowercase()
                        textEntryMap[pathKey]?.let { ruleJs.append(it).append('\n') }
                    }
                }
                parsedRules.add(
                    ContentRuleData(
                        matches = ruleMatches,
                        excludes = ruleExcludes,
                        css = ruleCss.toString().trim(),
                        js = ruleJs.toString().trim()
                    )
                )
            }
        }

        // Inject real extension locale strings cleanly when non-empty
        if (localeMessages.isNotEmpty() && parsedRules.any { it.js.isNotBlank() }) {
            val locJson = JSONObject().apply {
                localeMessages.entries.take(150).forEach { (k, v) -> put(k, v) }
            }.toString()
            collectedJs.append(
                "(function(){try{window.__zenExtLocales=Object.assign(window.__zenExtLocales||{},$locJson);}catch(e){}})();\n"
            )
        }

        val needsPerRuleRouting = parsedRules.size > 1 || parsedRules.any { it.excludes.isNotEmpty() }
        if (!needsPerRuleRouting) {
            parsedRules.forEach { rule ->
                if (rule.css.isNotBlank()) collectedCss.append(rule.css).append('\n')
                if (rule.js.isNotBlank()) collectedJs.append(rule.js).append('\n')
            }
        } else {
            parsedRules.forEach { rule ->
                if (rule.css.isNotBlank() || rule.js.isNotBlank()) {
                    collectedJs.append(
                        buildRuleGuardedScript(
                            matches = rule.matches,
                            excludes = rule.excludes,
                            rawCss = rule.css,
                            rawJs = rule.js
                        )
                    )
                }
            }
        }

        // Fallback: MV3 user_scripts or host_permissions + top-level injected script files
        if (collectedJs.isBlank() && collectedCss.isBlank()) {
            val hostPerms = json.optJSONArray("host_permissions")
            if (hostPerms != null) {
                for (h in 0 until hostPerms.length()) {
                    val p = hostPerms.optString(h).trim()
                    if (p.contains("://") || p == "<all_urls>") matchesSet.add(p)
                }
            }
            if (matchesSet.isEmpty()) matchesSet.add("*://*/*")
            textEntryMap.entries
                .filter { (k, _) ->
                    (k.endsWith(".js") || k.endsWith(".css")) &&
                        !k.contains("background") &&
                        !k.contains("service_worker") &&
                        !k.contains("popup") &&
                        !k.contains("options")
                }
                .take(8)
                .forEach { (k, v) ->
                    if (k.endsWith(".css")) collectedCss.append(v).append('\n')
                    else collectedJs.append(v).append('\n')
                }
        }

        val hasNativeWebExtLogic = json.has("background") || json.has("action") ||
            json.has("browser_action") || json.has("page_action") ||
            json.has("declarative_net_request")
        if (matchesSet.isEmpty()) matchesSet.add("*://*/*")
        if (collectedCss.isBlank() && collectedJs.isBlank() && !allowNativeBackgroundOnly && !hasNativeWebExtLogic) {
            throw IllegalArgumentException("No injectable content scripts or stylesheets were found in this package")
        }

        val warnings = mutableListOf<String>()
        if (json.has("background")) warnings.add("background/service_worker")
        if (json.has("action") || json.has("browser_action") || json.has("page_action")) warnings.add("toolbar popup")
        if (json.has("options_ui") || json.has("options_page")) warnings.add("options page")

        val geckoId = json.optJSONObject("browser_specific_settings")
            ?.optJSONObject("gecko")
            ?.optString("id")
            .orEmpty()
            .ifBlank {
                json.optJSONObject("applications")?.optJSONObject("gecko")?.optString("id").orEmpty()
            }
        val supportsNativeGecko = !isCrxOrChromePackage && (geckoId.isNotBlank() || hasNativeWebExtLogic)

        val allEntryKeysLower = rawAssetMap.keys + textEntryMap.keys
        val iconPath = resolveBestIconPath(json, allEntryKeysLower)
        val rawPopupPath = json.optJSONObject("action")?.optString("default_popup")?.takeIf { it.isNotBlank() }
            ?: json.optJSONObject("browser_action")?.optString("default_popup")?.takeIf { it.isNotBlank() }
            ?: json.optJSONObject("page_action")?.optString("default_popup")?.takeIf { it.isNotBlank() }
        val popupPath = resolveHtmlAssetPath(rawPopupPath, allEntryKeysLower)
        val rawOptionsPath = json.optJSONObject("options_ui")?.optString("page")?.takeIf { it.isNotBlank() }
            ?: json.optString("options_page").takeIf { it.isNotBlank() }
        val optionsPath = resolveHtmlAssetPath(rawOptionsPath, allEntryKeysLower)

        val formatBadge = when {
            isCrxOrChromePackage && fileName.lowercase().endsWith(".crx") -> "Desktop Chrome (.crx) MV$manifestVersion"
            isCrxOrChromePackage -> "Unpacked / ZIP Extension MV$manifestVersion"
            collectedCss.isBlank() && collectedJs.isBlank() -> "Firefox Native WebExtension (.xpi) MV$manifestVersion"
            else -> "Firefox Add-on (.xpi) MV$manifestVersion"
        }
        val modeLabel = buildString {
            append(formatBadge)
            if (warnings.isNotEmpty()) {
                append(" • Features: ${warnings.joinToString()}")
            }
        }
        val fullDescription = listOfNotNull(
            rawDescription.takeIf { it.isNotBlank() && !it.startsWith("__MSG_") },
            modeLabel
        ).joinToString("\n\n")

        val entityCategory = when {
            isCrxOrChromePackage -> "Desktop / CRX Extension"
            else -> "Firefox Add-on"
        }
        val entity = FirefoxExtensionEntity(
            id = if (isCrxOrChromePackage) {
                "ff_crx_${UUID.randomUUID().toString().take(8)}"
            } else {
                "ff_xpi_${UUID.randomUUID().toString().take(8)}"
            },
            name = extName,
            author = extAuthor,
            version = extVersion,
            description = fullDescription,
            category = entityCategory,
            permissions = extPermissions,
            isInstalled = true,
            isEnabled = true,
            allowInPrivate = false,
            runAt = extRunAt,
            matchPatterns = matchesSet.joinToString(", "),
            amoSlug = fileName.substringBeforeLast("."),
            cssPayload = collectedCss.toString().trim(),
            jsPayload = collectedJs.toString().trim()
        )

        return ParsedWebExtension(
            entity = entity,
            supportsNativeGecko = supportsNativeGecko,
            warnings = warnings,
            geckoId = geckoId,
            popupRelativePath = popupPath,
            optionsRelativePath = optionsPath,
            iconRelativePath = iconPath,
            localeMessages = localeMessages,
            unpackedFiles = rawAssetMap,
            isCrxOrChromePackage = isCrxOrChromePackage
        )
    }
}
