package com.example.gecko

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap

object ZenPageTranslator {
    private val cache = ConcurrentHashMap<String, String>()
    private const val MAX_CACHE_SIZE = 2000
    private const val BATCH_SEP = "\n<<<ZEN_T_SEP>>>\n"

    fun getLanguageDisplayName(code: String?): String {
        return when (code?.lowercase()?.take(2)) {
            "es" -> "Spanish"
            "fr" -> "French"
            "de" -> "German"
            "it" -> "Italian"
            "pt" -> "Portuguese"
            "ja" -> "Japanese"
            "zh" -> "Chinese"
            "ko" -> "Korean"
            "ru" -> "Russian"
            "ar" -> "Arabic"
            "hi" -> "Hindi"
            "nl" -> "Dutch"
            "tr" -> "Turkish"
            "pl" -> "Polish"
            "sv" -> "Swedish"
            "uk" -> "Ukrainian"
            "vi" -> "Vietnamese"
            "th" -> "Thai"
            "id" -> "Indonesian"
            "he", "iw" -> "Hebrew"
            "el" -> "Greek"
            "cs" -> "Czech"
            "ro" -> "Romanian"
            "hu" -> "Hungarian"
            "da" -> "Danish"
            "fi" -> "Finnish"
            "no", "nb", "nn" -> "Norwegian"
            "fa" -> "Persian"
            "bn" -> "Bengali"
            else -> code?.uppercase()?.takeIf { it.isNotBlank() } ?: "another language"
        }
    }

    internal fun parseGoogleTranslateResponse(rawJson: String): String {
        val root = JSONArray(rawJson)
        val segments = root.optJSONArray(0) ?: return ""
        val sb = StringBuilder()
        for (i in 0 until segments.length()) {
            val part = segments.optJSONArray(i)?.optString(0)
            if (!part.isNullOrEmpty()) {
                sb.append(part)
            }
        }
        return sb.toString()
    }

    private fun fetchTranslation(text: String, targetLang: String): String? {
        if (text.isBlank()) return text
        val key = "$targetLang|$text"
        cache[key]?.let { return it }

        return runCatching {
            val encoded = URLEncoder.encode(text, "UTF-8")
            val endpoint = "https://translate.googleapis.com/translate_a/single?client=gtx&sl=auto&tl=$targetLang&dt=t&q=$encoded"
            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 5000
                readTimeout = 7000
                setRequestProperty("User-Agent", "Mozilla/5.0 (Android 14; Mobile; rv:130.0) Gecko/130.0 Firefox/130.0")
            }
            try {
                if (conn.responseCode !in 200..299) return null
                val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                val parsed = parseGoogleTranslateResponse(body)
                if (parsed.isNotBlank()) {
                    if (cache.size > MAX_CACHE_SIZE) cache.clear()
                    cache[key] = parsed
                }
                parsed.ifBlank { null }
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }

    suspend fun translateBatchToEnglish(
        texts: List<String>,
        targetLang: String = "en"
    ): List<String> = withContext(Dispatchers.IO) {
        if (texts.isEmpty()) return@withContext emptyList()
        val resolved = MutableList(texts.size) { idx -> texts[idx] }
        val uncachedIndices = mutableListOf<Int>()

        for (i in texts.indices) {
            val t = texts[i]
            val cached = cache["$targetLang|$t"]
            if (cached != null) {
                resolved[i] = cached
            } else if (t.isNotBlank()) {
                uncachedIndices.add(i)
            }
        }

        if (uncachedIndices.isEmpty()) return@withContext resolved

        if (uncachedIndices.size == 1) {
            val idx = uncachedIndices.first()
            fetchTranslation(texts[idx], targetLang)?.let { resolved[idx] = it }
            return@withContext resolved
        }

        val combined = uncachedIndices.joinToString(separator = BATCH_SEP) { texts[it] }
        val joinedResult = if (combined.length <= 2400) {
            fetchTranslation(combined, targetLang)
        } else {
            null
        }

        val pieces = joinedResult?.split(Regex("\\s*<<<\\s*ZEN_T_SEP\\s*>>>\\s*"))
        if (pieces != null && pieces.size == uncachedIndices.size) {
            uncachedIndices.forEachIndexed { pos, origIdx ->
                val out = pieces[pos].trim()
                if (out.isNotBlank()) {
                    resolved[origIdx] = out
                    if (cache.size <= MAX_CACHE_SIZE) {
                        cache["$targetLang|${texts[origIdx]}"] = out
                    }
                }
            }
            return@withContext resolved
        }

        // Individual fallback when separator count differs or chunk exceeds length limit
        for (origIdx in uncachedIndices) {
            fetchTranslation(texts[origIdx], targetLang)?.let { out ->
                resolved[origIdx] = out
            }
        }
        resolved
    }
}
