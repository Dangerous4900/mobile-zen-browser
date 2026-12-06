package com.example.ui.components

import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R

@DrawableRes
fun searchEngineIconRes(engineId: String): Int? {
    return when (engineId.trim().lowercase()) {
        "google" -> R.drawable.ic_search_engine_google
        "duckduckgo" -> R.drawable.ic_search_engine_duckduckgo
        "perplexity" -> R.drawable.ic_search_engine_perplexity
        "brave" -> R.drawable.ic_search_engine_brave
        "bing" -> R.drawable.ic_search_engine_bing
        "startpage" -> R.drawable.ic_search_engine_startpage
        "ecosia" -> R.drawable.ic_search_engine_ecosia
        "qwant" -> R.drawable.ic_search_engine_qwant
        "wikipedia" -> R.drawable.ic_search_engine_wikipedia
        else -> null
    }
}

internal fun extractSearchEngineFaviconUrl(urlTemplate: String?): String? {
    val raw = urlTemplate?.trim()?.takeIf { it.isNotBlank() } ?: return null
    val normalized = raw.replace("%s", "query")
    val host = runCatching { Uri.parse(normalized).host }.getOrNull()
        ?.trim()
        ?.takeIf { it.isNotBlank() }
        ?: return null
    return "https://www.google.com/s2/favicons?domain=${Uri.encode(host)}&sz=128"
}

internal fun normalizeTabHost(url: String): String? {
    val raw = url.trim()
    if (raw.isBlank()) return null
    val lower = raw.lowercase()
    if (lower.startsWith("zen://") ||
        lower.startsWith("about:") ||
        lower.startsWith("javascript:") ||
        lower.startsWith("data:") ||
        lower.startsWith("file:")
    ) {
        return null
    }
    val withScheme = if (raw.contains("://")) raw else "https://$raw"
    val host = runCatching { Uri.parse(withScheme).host }.getOrNull()
        ?.trim()
        ?.lowercase()
        ?.takeIf { it.isNotBlank() && (it.contains('.') || it == "localhost") }
        ?: return null
    return host
}

@DrawableRes
fun knownSiteIconRes(host: String): Int? {
    val normalized = host.trim().lowercase()
    return when {
        normalized == "google.com" || normalized == "www.google.com" -> R.drawable.ic_search_engine_google
        normalized == "duckduckgo.com" || normalized.endsWith(".duckduckgo.com") -> R.drawable.ic_search_engine_duckduckgo
        normalized == "perplexity.ai" || normalized == "www.perplexity.ai" -> R.drawable.ic_search_engine_perplexity
        normalized == "bing.com" || normalized == "www.bing.com" -> R.drawable.ic_search_engine_bing
        normalized == "brave.com" || normalized == "www.brave.com" || normalized == "search.brave.com" -> R.drawable.ic_search_engine_brave
        normalized == "startpage.com" || normalized == "www.startpage.com" -> R.drawable.ic_search_engine_startpage
        normalized == "ecosia.org" || normalized == "www.ecosia.org" -> R.drawable.ic_search_engine_ecosia
        normalized == "qwant.com" || normalized == "www.qwant.com" -> R.drawable.ic_search_engine_qwant
        normalized == "wikipedia.org" || normalized.endsWith(".wikipedia.org") -> R.drawable.ic_search_engine_wikipedia
        else -> null
    }
}

internal fun resolveTabFaviconUrl(url: String): String? {
    val host = normalizeTabHost(url) ?: return null
    return "https://www.google.com/s2/favicons?domain=${Uri.encode(host)}&sz=128"
}

@Composable
fun SearchEngineIcon(
    engineId: String,
    engineLabel: String,
    customSearchUrlTemplate: String? = null,
    size: Dp = 24.dp,
    modifier: Modifier = Modifier
) {
    val builtInRes = searchEngineIconRes(engineId)
    val customFaviconUrl = remember(engineId, customSearchUrlTemplate) {
        if (builtInRes == null) extractSearchEngineFaviconUrl(customSearchUrlTemplate) else null
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
    ) {
        Image(
            painter = painterResource(id = builtInRes ?: R.drawable.ic_search_engine_custom),
            contentDescription = "$engineLabel icon",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        if (customFaviconUrl != null) {
            AsyncImage(
                model = customFaviconUrl,
                contentDescription = "$engineLabel icon",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun ZenTabFaviconIcon(
    url: String,
    contentDescription: String?,
    isPrivate: Boolean = false,
    size: Dp = 18.dp,
    tint: Color = Color(0xFFD4D4D8),
    shape: Shape = RoundedCornerShape(4.dp),
    usePrivateGlassWhenPrivate: Boolean = true,
    showLightBackingWhenLoaded: Boolean = true,
    modifier: Modifier = Modifier
) {
    if (isPrivate && usePrivateGlassWhenPrivate) {
        ShadeGlassIcon(
            tint = Color(0xFFF4F4F6),
            size = (size * 0.85f).coerceAtLeast(12.dp),
            modifier = modifier
        )
        return
    }

    val trimmed = url.trim()
    when {
        trimmed.isBlank() || trimmed == "zen://home" || trimmed.startsWith("zen://newtab") -> {
            Icon(
                imageVector = Icons.Default.Language,
                contentDescription = contentDescription,
                tint = tint,
                modifier = modifier.size(size)
            )
        }
        trimmed.startsWith("zen://search") -> {
            Box(
                contentAlignment = Alignment.Center,
                modifier = modifier
                    .size(size)
                    .clip(CircleShape)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_search_engine_google),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        trimmed.startsWith("zen://offline") ||
            trimmed.startsWith("zen://404") ||
            trimmed.startsWith("zen://error") -> {
            Icon(
                imageVector = Icons.Default.CloudOff,
                contentDescription = contentDescription,
                tint = tint,
                modifier = modifier.size(size)
            )
        }
        else -> {
            val host = remember(trimmed) { normalizeTabHost(trimmed) }
            val builtInRes = remember(host) { host?.let { knownSiteIconRes(it) } }
            if (builtInRes != null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = modifier
                        .size(size)
                        .clip(CircleShape)
                ) {
                    Image(
                        painter = painterResource(id = builtInRes),
                        contentDescription = contentDescription,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } else {
                val faviconUrl = remember(trimmed) { resolveTabFaviconUrl(trimmed) }
                var isLoaded by remember(faviconUrl) { mutableStateOf(false) }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = modifier
                        .size(size)
                        .clip(shape)
                        .then(
                            if (isLoaded && showLightBackingWhenLoaded) {
                                Modifier.background(Color.White.copy(alpha = 0.90f))
                            } else {
                                Modifier
                            }
                        )
                ) {
                    if (!isLoaded) {
                        Icon(
                            imageVector = Icons.Default.Public,
                            contentDescription = contentDescription,
                            tint = tint.copy(alpha = 0.88f),
                            modifier = Modifier.size(size * 0.88f)
                        )
                    }
                    if (faviconUrl != null) {
                        AsyncImage(
                            model = faviconUrl,
                            contentDescription = contentDescription,
                            contentScale = ContentScale.Crop,
                            onSuccess = { isLoaded = true },
                            onError = { isLoaded = false },
                            modifier = Modifier
                                .fillMaxSize()
                                .then(
                                    if (isLoaded && showLightBackingWhenLoaded) {
                                        Modifier.padding(1.5.dp)
                                    } else {
                                        Modifier
                                    }
                                )
                        )
                    }
                }
            }
        }
    }
}
