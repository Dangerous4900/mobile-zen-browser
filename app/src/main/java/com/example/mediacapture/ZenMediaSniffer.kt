package com.example.mediacapture

import com.example.data.DetectedMediaStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.util.concurrent.ConcurrentHashMap

object ZenMediaSniffer {

    data class CapturedMediaCandidate(
        val url: String,
        val mimeType: String,
        val kind: String, // "video", "audio", "hls", "dash"
        val label: String,
        val capturedAt: Long = System.currentTimeMillis()
    )

    private val perTabMedia = ConcurrentHashMap<String, MutableList<CapturedMediaCandidate>>()

    fun recordCandidate(
        tabId: String,
        url: String,
        mimeType: String = "",
        kind: String = "",
        label: String = ""
    ) {
        val cleanUrl = url.trim()
        if (cleanUrl.isBlank() || cleanUrl.startsWith("blob:") || cleanUrl.startsWith("data:")) return
        if (!cleanUrl.startsWith("http://") && !cleanUrl.startsWith("https://")) return

        val lower = cleanUrl.lowercase()
        val inferredKind = kind.ifBlank {
            when {
                lower.contains(".m3u8") || mimeType.contains("mpegurl", true) -> "hls"
                lower.contains(".mpd") || mimeType.contains("dash+xml", true) -> "dash"
                lower.contains(".mp3") || lower.contains(".m4a") || lower.contains(".aac") ||
                    lower.contains(".ogg") || lower.contains(".flac") || mimeType.startsWith("audio/", true) -> "audio"
                else -> "video"
            }
        }
        val resolvedMime = mimeType.ifBlank {
            when (inferredKind) {
                "hls" -> "application/vnd.apple.mpegurl"
                "dash" -> "application/dash+xml"
                "audio" -> "audio/mp4"
                else -> "video/mp4"
            }
        }

        val list = perTabMedia.getOrPut(tabId) { mutableListOf() }
        synchronized(list) {
            if (list.any { it.url == cleanUrl }) return
            list.add(
                0,
                CapturedMediaCandidate(
                    url = cleanUrl,
                    mimeType = resolvedMime,
                    kind = inferredKind,
                    label = label.ifBlank { inferLabelFromUrl(cleanUrl, inferredKind) }
                )
            )
            if (list.size > 30) {
                list.removeAt(list.lastIndex)
            }
        }
    }

    fun clearTab(tabId: String) {
        perTabMedia.remove(tabId)
    }

    fun getCapturedStreamsForTab(tabId: String): List<DetectedMediaStream> {
        val candidates = perTabMedia[tabId]?.let { synchronized(it) { it.toList() } }.orEmpty()
        return candidates.mapIndexed { idx, item ->
            DetectedMediaStream(
                id = "sniff_${item.url.hashCode()}",
                resolution = item.label,
                isBest = idx == 0,
                format = when (item.kind) {
                    "hls" -> "HLS (.m3u8)"
                    "dash" -> "DASH (.mpd)"
                    "audio" -> "AUDIO"
                    else -> item.mimeType.substringAfter('/').uppercase().ifBlank { "VIDEO" }
                },
                bitrate = if (item.kind == "hls") "Adaptive" else "Direct",
                duration = "Live / Stream",
                segmentsCount = 0,
                estimatedSize = "Stream Ready",
                url = item.url,
                mimeType = item.mimeType
            )
        }
    }

    suspend fun inspectStreamsForTab(tabId: String): List<DetectedMediaStream> = withContext(Dispatchers.IO) {
        val baseList = getCapturedStreamsForTab(tabId)
        if (baseList.isEmpty()) return@withContext emptyList()

        val expanded = mutableListOf<DetectedMediaStream>()
        val seenUrls = hashSetOf<String>()

        for (stream in baseList) {
            if (!seenUrls.add(stream.url)) continue
            if (stream.format.startsWith("HLS") && stream.url.contains(".m3u8", ignoreCase = true)) {
                val variants = fetchM3u8Variants(stream.url)
                if (variants.isNotEmpty()) {
                    variants.forEach { v ->
                        if (seenUrls.add(v.url)) expanded.add(v)
                    }
                    continue
                }
            }
            expanded.add(stream)
        }
        expanded.mapIndexed { idx, s -> s.copy(isBest = idx == 0) }
    }

    fun parseM3u8Playlist(playlistText: String, basePlaylistUrl: String): List<DetectedMediaStream> {
        if (!playlistText.contains("#EXT-X-STREAM-INF")) return emptyList()
        val lines = playlistText.lineSequence().map { it.trim() }.toList()
        val baseUri = runCatching { URI(basePlaylistUrl) }.getOrNull()
        val variants = mutableListOf<Pair<Int, DetectedMediaStream>>()

        var i = 0
        while (i < lines.size) {
            val line = lines[i]
            if (line.startsWith("#EXT-X-STREAM-INF:")) {
                val attrs = line.removePrefix("#EXT-X-STREAM-INF:")
                val bw = Regex("""BANDWIDTH=(\d+)""").find(attrs)?.groupValues?.getOrNull(1)?.toLongOrNull() ?: 0L
                val res = Regex("""RESOLUTION=(\d+x\d+)""").find(attrs)?.groupValues?.getOrNull(1)
                var nextUrl = ""
                var j = i + 1
                while (j < lines.size) {
                    val candidate = lines[j]
                    if (candidate.isNotBlank() && !candidate.startsWith("#")) {
                        nextUrl = candidate
                        break
                    }
                    j++
                }
                if (nextUrl.isNotBlank()) {
                    val resolvedUrl = runCatching {
                        baseUri?.resolve(nextUrl)?.toString() ?: nextUrl
                    }.getOrDefault(nextUrl)
                    val kbps = (bw / 1000L).toInt()
                    val height = res?.substringAfter('x')?.toIntOrNull() ?: kbps
                    variants.add(
                        height to DetectedMediaStream(
                            id = "hls_${resolvedUrl.hashCode()}",
                            resolution = res?.let { "${it.substringAfter('x')}p ($it)" } ?: if (kbps > 0) "${kbps} kbps" else "HLS Variant",
                            isBest = false,
                            format = "HLS",
                            bitrate = if (kbps > 0) String.format(java.util.Locale.US, "%.1f Mbps", kbps / 1000f) else "Adaptive",
                            duration = "Playlist",
                            segmentsCount = 0,
                            estimatedSize = "Stream",
                            url = resolvedUrl,
                            mimeType = "application/vnd.apple.mpegurl"
                        )
                    )
                }
                i = j
            }
            i++
        }
        return variants
            .sortedByDescending { it.first }
            .mapIndexed { idx, pair -> pair.second.copy(isBest = idx == 0) }
    }

    private fun fetchM3u8Variants(playlistUrl: String): List<DetectedMediaStream> = runCatching {
        val conn = (URL(playlistUrl).openConnection() as HttpURLConnection).apply {
            connectTimeout = 4_000
            readTimeout = 4_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "Mozilla/5.0 (Android) ZenBrowser")
        }
        try {
            if (conn.responseCode in 200..299) {
                val text = conn.inputStream.bufferedReader().use { it.readText().take(256_000) }
                parseM3u8Playlist(text, playlistUrl)
            } else {
                emptyList()
            }
        } finally {
            conn.disconnect()
        }
    }.getOrDefault(emptyList())

    private fun inferLabelFromUrl(url: String, kind: String): String {
        val filename = url.substringBefore('?').substringBefore('#').substringAfterLast('/')
        val resMatch = Regex("""(2160|1440|1080|720|480|360)p""").find(url)
        return when {
            resMatch != null -> "${resMatch.value} Stream"
            filename.isNotBlank() && filename.length <= 36 -> filename
            kind == "hls" -> "HLS Video Playlist"
            kind == "dash" -> "DASH Video Manifest"
            kind == "audio" -> "Audio Track"
            else -> "Captured Video"
        }
    }
}
