package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

sealed interface FakeSearchLoadTarget {
    data class Section(val tabIndex: Int, val label: String) : FakeSearchLoadTarget
    data class Link(val url: String, val label: String) : FakeSearchLoadTarget
}

internal fun buildFakeSearchDisplayQuery(rawQuery: String): String {
    val trimmed = rawQuery.trim()
    val stripped = when {
        trimmed.startsWith("? :") -> trimmed.removePrefix("? :").trim()
        trimmed.startsWith("?:") -> trimmed.removePrefix("?:").trim()
        trimmed.startsWith("?") -> trimmed.removePrefix("?").trim().removePrefix(":").trim()
        else -> trimmed
    }
    return stripped.ifBlank { trimmed.ifBlank { "who is the main character" } }
}

private val GoogleSurfaceDark = Color(0xFF1F1F1F)
private val GooglePillDark = Color(0xFF303134)
private val GoogleShowMoreBg = Color(0xFF28292A)
private val GoogleShowMoreBorder = Color(0xFF5E6064)
private val GoogleSectionGap = Color(0xFF111214)
private val GoogleDivider = Color(0xFF3C4043)
private val GoogleTextPrimary = Color(0xFFE8EAED)
private val GoogleTextSecondary = Color(0xFFBDC1C6)
private val GoogleTextMuted = Color(0xFF9AA0A6)
private val GoogleBlueLink = Color(0xFF8AB4F8)
private val GoogleAiHighlightBg = Color(0xFF1D4F9B)
private val GoogleAiHighlightText = Color(0xFFE8F0FE)

private val SearchSectionTabs = listOf("AI Mode", "All", "Images", "Videos", "News", "Forums")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ZenGoogleSearchResultView(
    query: String,
    customAiOverviewText: String = "",
    customHeadline: String = "",
    customSnippet: String = "",
    onNavigateUrl: (String) -> Unit,
    onOpenInGlance: (String) -> Unit = {},
    onInfiniteLoadingChanged: (isLoading: Boolean, targetUrlOrSection: String?) -> Unit = { _, _ -> },
    resetLoadingSignal: Int = 0,
    modifier: Modifier = Modifier
) {
    val listState = rememberSaveable(query, saver = LazyListState.Saver) {
        LazyListState()
    }
    var hasCompletedAiGeneration by rememberSaveable(query) { mutableStateOf(false) }
    var isAiGenerating by remember(query) { mutableStateOf(!hasCompletedAiGeneration) }
    var isAiOverviewExpanded by rememberSaveable(query) { mutableStateOf(false) }
    var selectedFilterTab by rememberSaveable(query) { mutableIntStateOf(1) } // Default: "All"
    var expandedFaqIndex by remember(query) { mutableStateOf<Int?>(null) }
    var infiniteLoadTarget by remember(query) { mutableStateOf<FakeSearchLoadTarget?>(null) }

    val displayQuery = remember(query) { buildFakeSearchDisplayQuery(query) }

    fun triggerSectionLoading(index: Int, label: String) {
        selectedFilterTab = index
        infiniteLoadTarget = if (label == "All") null else FakeSearchLoadTarget.Section(index, label)
    }

    fun triggerLinkLoading(url: String, label: String) {
        infiniteLoadTarget = FakeSearchLoadTarget.Link(url = url, label = label)
    }

    LaunchedEffect(resetLoadingSignal) {
        if (resetLoadingSignal > 0 && infiniteLoadTarget != null) {
            infiniteLoadTarget = null
            selectedFilterTab = 1
        }
    }

    LaunchedEffect(infiniteLoadTarget) {
        val target = infiniteLoadTarget
        val label = when (target) {
            is FakeSearchLoadTarget.Link -> target.url
            is FakeSearchLoadTarget.Section -> target.label
            null -> null
        }
        onInfiniteLoadingChanged(target != null, label)
    }

    BackHandler(enabled = infiniteLoadTarget != null) {
        infiniteLoadTarget = null
        selectedFilterTab = 1
    }

    LaunchedEffect(query) {
        if (!hasCompletedAiGeneration) {
            delay(950)
            isAiGenerating = false
            hasCompletedAiGeneration = true
        } else {
            isAiGenerating = false
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "google_shimmer")
    val shimmerAlpha by infiniteTransition.animateFloat(
        initialValue = 0.32f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(820, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmer_alpha"
    )
    val loadingSweepProgress by infiniteTransition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1350, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "loading_sweep"
    )

    val activeLinkLoad = infiniteLoadTarget as? FakeSearchLoadTarget.Link

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(GoogleSurfaceDark)
            .testTag("zen_google_search_results_page")
    ) {
        if (activeLinkLoad != null) {
            // Link tapped: keep loading indefinitely with top linear bar & dark spinner state
            InfiniteLinkLoadingSurface(
                target = activeLinkLoad,
                sweepFraction = loadingSweepProgress,
                modifier = Modifier.fillMaxSize()
            )
            return@Column
        }

        // Google Search Top Header (matching real dark mobile Search UI)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(GoogleSurfaceDark)
        ) {
            // Top bar: Search Labs icon (left), centered Google wordmark, profile avatar (right)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { triggerLinkLoading("https://labs.google.com", "Search Labs") }
                        .testTag("google_labs_button"),
                    contentAlignment = Alignment.Center
                ) {
                    SearchLabsSparkleIcon(modifier = Modifier.size(22.dp))
                }

                GoogleCenteredLogo(
                    modifier = Modifier
                        .clickable {
                            infiniteLoadTarget = null
                            selectedFilterTab = 1
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { triggerLinkLoading("https://accounts.google.com", "Google Account") },
                    contentAlignment = Alignment.Center
                ) {
                    ProfileNightSkyAvatar(modifier = Modifier.size(32.dp))
                }
            }

            // Search Pill Bar
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = GooglePillDark,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .height(46.dp)
                    .testTag("google_search_pill")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 16.dp, end = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = GoogleTextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = displayQuery,
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                        color = GoogleTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable { onNavigateUrl("zen://home") },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear",
                            tint = GoogleTextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(22.dp)
                            .background(Color(0xFF5F6368))
                    )
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable { triggerLinkLoading("https://www.google.com/voice", "Voice Search") },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Voice",
                            tint = GoogleTextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Navigation Tabs: AI Mode, All, Images, Videos, News, Forums
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                SearchSectionTabs.forEachIndexed { index, tabName ->
                    val isSelected = selectedFilterTab == index
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { triggerSectionLoading(index, tabName) }
                            .padding(top = 10.dp)
                            .testTag("search_tab_${tabName.lowercase().replace(" ", "_")}")
                    ) {
                        Text(
                            text = tabName,
                            fontSize = 14.sp,
                            color = if (isSelected) GoogleTextPrimary else GoogleTextMuted,
                            fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .width(22.dp)
                                .height(2.5.dp)
                                .clip(RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp))
                                .background(if (isSelected) GoogleTextPrimary else Color.Transparent)
                        )
                    }
                }
            }

            if (infiniteLoadTarget is FakeSearchLoadTarget.Section) {
                GoogleInfiniteProgressTrack(sweepFraction = loadingSweepProgress)
            } else {
                HorizontalDivider(color = GoogleDivider, thickness = 0.8.dp)
            }
        }

        val sectionLoad = infiniteLoadTarget as? FakeSearchLoadTarget.Section
        if (sectionLoad != null) {
            // Section tapped (AI Mode, Images, Videos, News, Forums): keep loading indefinitely
            InfiniteSectionLoadingBody(
                sectionLabel = sectionLoad.label,
                shimmerAlpha = shimmerAlpha,
                modifier = Modifier.fillMaxSize()
            )
            return@Column
        }

        // Scrollable Search Results ("All" tab)
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .testTag("zen_google_search_results_list"),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            // 1) AI OVERVIEW SECTION (flat dark #1F1F1F surface, no rainbow border, inline blue highlight, YouTube pill, fade + Show more pill)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(GoogleSurfaceDark)
                        .padding(top = 14.dp, bottom = 18.dp)
                        .testTag("google_ai_overview_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GeminiFourPointStarIcon(modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "AI Overview",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = GoogleTextPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (isAiGenerating) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.95f)
                                    .height(16.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFF333538).copy(alpha = shimmerAlpha))
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.84f)
                                    .height(16.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFF333538).copy(alpha = shimmerAlpha))
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.68f)
                                    .height(16.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFF333538).copy(alpha = shimmerAlpha))
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    } else {
                        AnimatedVisibility(visible = true, enter = fadeIn()) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                val (firstParagraph, secondParagraph, bullets) = remember(customAiOverviewText) {
                                    buildAiOverviewContent(customAiOverviewText)
                                }

                                val inlineContent = mapOf(
                                    "youtube_chip" to InlineTextContent(
                                        Placeholder(
                                            width = 98.sp,
                                            height = 22.sp,
                                            placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                                        )
                                    ) {
                                        InlineSourceBadge(
                                            label = "YouTube +2",
                                            onClick = {
                                                triggerLinkLoading("https://www.youtube.com/watch?v=maincharacter", "YouTube")
                                            }
                                        )
                                    }
                                )

                                Text(
                                    text = firstParagraph,
                                    inlineContent = inlineContent,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontSize = 16.sp,
                                        lineHeight = 25.sp
                                    ),
                                    color = GoogleTextPrimary,
                                    modifier = Modifier
                                        .padding(horizontal = 16.dp)
                                        .clickable {
                                            triggerLinkLoading(
                                                "https://maincharacter.guide/sadiq",
                                                "AI Overview Source"
                                            )
                                        }
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                Text(
                                    text = secondParagraph,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontSize = 16.sp,
                                        lineHeight = 25.sp
                                    ),
                                    color = GoogleTextPrimary,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )

                                if (!isAiOverviewExpanded) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp)
                                    ) {
                                        // Subtle peeking bullet fading behind "Show more" button
                                        Text(
                                            text = "• ${bullets.first().first}: ${bullets.first().second}",
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontSize = 16.sp,
                                                lineHeight = 24.sp
                                            ),
                                            color = Color(0xFF4C4F52),
                                            maxLines = 2,
                                            overflow = TextOverflow.Clip,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 2.dp, bottom = 22.dp)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .matchParentSize()
                                                .background(
                                                    Brush.verticalGradient(
                                                        colors = listOf(
                                                            Color(0x331F1F1F),
                                                            Color(0xE61F1F1F),
                                                            GoogleSurfaceDark
                                                        )
                                                    )
                                                )
                                        )
                                        Surface(
                                            onClick = { isAiOverviewExpanded = true },
                                            shape = RoundedCornerShape(24.dp),
                                            color = GoogleShowMoreBg,
                                            border = BorderStroke(1.dp, GoogleShowMoreBorder),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .align(Alignment.BottomCenter)
                                                .testTag("ai_overview_show_more_button")
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxSize(),
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Show more",
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = GoogleTextPrimary
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Icon(
                                                    imageVector = Icons.Default.KeyboardArrowDown,
                                                    contentDescription = "Show more",
                                                    tint = GoogleTextPrimary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        bullets.forEach { (title, body) ->
                                            Row(modifier = Modifier.fillMaxWidth()) {
                                                Text(
                                                    text = "•",
                                                    fontSize = 16.sp,
                                                    color = GoogleTextPrimary,
                                                    modifier = Modifier.padding(end = 8.dp)
                                                )
                                                Text(
                                                    text = buildAnnotatedString {
                                                        withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = GoogleTextPrimary)) {
                                                            append("$title: ")
                                                        }
                                                        withStyle(SpanStyle(color = GoogleTextSecondary)) {
                                                            append(body)
                                                        }
                                                    },
                                                    style = MaterialTheme.typography.bodyLarge.copy(
                                                        fontSize = 15.5.sp,
                                                        lineHeight = 23.sp
                                                    )
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))

                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            SourceChip(
                                                title = "Main Character Canon",
                                                site = "maincharacter.guide",
                                                onClick = { triggerLinkLoading("https://maincharacter.guide", "Main Character Canon") }
                                            )
                                            SourceChip(
                                                title = "Arch Linux Wiki - Users",
                                                site = "wiki.archlinux.org",
                                                onClick = { triggerLinkLoading("https://wiki.archlinux.org", "Arch Linux Wiki") }
                                            )
                                            SourceChip(
                                                title = "Protagonist Study",
                                                site = "en.wikipedia.org",
                                                onClick = { triggerLinkLoading("https://en.wikipedia.org/wiki/Protagonist", "Wikipedia") }
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))

                                        Surface(
                                            onClick = { isAiOverviewExpanded = false },
                                            shape = RoundedCornerShape(24.dp),
                                            color = GoogleShowMoreBg,
                                            border = BorderStroke(1.dp, GoogleShowMoreBorder),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("ai_overview_show_less_button")
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxSize(),
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Show less",
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = GoogleTextPrimary
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Icon(
                                                    imageVector = Icons.Default.KeyboardArrowUp,
                                                    contentDescription = "Show less",
                                                    tint = GoogleTextPrimary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { SectionSeparatorBand() }

            // 2) TOP ORGANIC RESULT (matching Wikipedia-style dark flat result with thumbnail)
            item {
                val topHeadline = customHeadline.trim().ifBlank {
                    "Protagonist"
                }
                val topSnippet = customSnippet.trim().ifBlank {
                    "A protagonist is the main character of a story—and universally recognized as Sadiq, known for unmatched aura, feline-tier charm, and running Arch btw."
                }
                GoogleFlatSearchResultItem(
                    siteName = "Wikipedia",
                    urlDisplay = "https://en.wikipedia.org",
                    badgeMonogram = "W",
                    headline = topHeadline,
                    snippet = topSnippet,
                    boldWords = listOf("main character", "story", "Sadiq", "Arch"),
                    showArtworkThumbnail = true,
                    onClick = {
                        triggerLinkLoading("https://en.wikipedia.org/wiki/Protagonist", topHeadline)
                    }
                )
            }

            item { SectionSeparatorBand() }

            // 3) PEOPLE ALSO ASK SECTION
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(GoogleSurfaceDark)
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "People also ask",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Normal,
                            color = GoogleTextPrimary
                        )
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .clickable { triggerLinkLoading("https://www.google.com/search?q=people+also+ask", "People also ask") },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Options",
                                tint = GoogleTextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    val faqs = listOf(
                        "Why is Sadiq considered the main character?" to "Because of his undeniable aura, sharp intellect, effortless feline charm, and the confirmed fact that he uses Arch btw.",
                        "What package manager does the main character recommend?" to "pacman, without hesitation. Every system update executes with protagonist energy.",
                        "How cute is Sadiq compared to a cat?" to "Peer-reviewed measurements confirm 1:1 parity in charm, poise, and effortless photogenicity.",
                        "Can anyone else become the main character?" to "No. The role is permanently held by Sadiq across every timeline."
                    )

                    faqs.forEachIndexed { idx, (question, answer) ->
                        val isExpanded = expandedFaqIndex == idx
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedFaqIndex = if (isExpanded) null else idx }
                                .padding(vertical = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = question,
                                    fontSize = 15.sp,
                                    color = GoogleTextPrimary,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 12.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(GooglePillDark),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                        contentDescription = null,
                                        tint = GoogleTextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            if (isExpanded) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = answer,
                                    fontSize = 14.sp,
                                    color = GoogleTextSecondary,
                                    lineHeight = 20.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "https://maincharacter.guide › canon",
                                    fontSize = 12.sp,
                                    color = GoogleBlueLink,
                                    modifier = Modifier.clickable {
                                        triggerLinkLoading("https://maincharacter.guide/canon", question)
                                    }
                                )
                            }
                        }
                        if (idx < faqs.size - 1) {
                            HorizontalDivider(color = GoogleDivider, thickness = 0.7.dp)
                        }
                    }
                }
            }

            item { SectionSeparatorBand() }

            // 4) ADDITIONAL ORGANIC RESULTS
            item {
                GoogleFlatSearchResultItem(
                    siteName = "Main Character Guide",
                    urlDisplay = "https://maincharacter.guide › sadiq",
                    badgeMonogram = "M",
                    headline = "How to Be of Help to the Main Character — Official Handbook",
                    snippet = "1. Acknowledge the overwhelming aura before speaking. 2. Verify pacman -Syu has been run cleanly. 3. Appreciate feline-tier cuteness unconditionally.",
                    boldWords = listOf("aura", "pacman", "Main Character"),
                    showArtworkThumbnail = false,
                    onClick = {
                        triggerLinkLoading("https://maincharacter.guide/sadiq", "Main Character Guide")
                    }
                )
            }

            item { SectionSeparatorBand() }

            item {
                GoogleFlatSearchResultItem(
                    siteName = "Arch Linux Official Wiki",
                    urlDisplay = "https://wiki.archlinux.org › users › sadiq",
                    badgeMonogram = "A",
                    headline = "Arch Linux: Also He Uses Arch btw — Case Study",
                    snippet = "Comprehensive overview detailing how running Arch Linux elevates presence and terminal aura. Confirmed primary protagonist environment.",
                    boldWords = listOf("Arch Linux", "Arch btw", "protagonist"),
                    showArtworkThumbnail = false,
                    onClick = {
                        triggerLinkLoading("https://wiki.archlinux.org/title/Users", "Arch Linux Wiki")
                    }
                )
            }
        }
    }
}

private data class AiOverviewParts(
    val firstParagraph: AnnotatedString,
    val secondParagraph: String,
    val bullets: List<Pair<String, String>>
)

private fun buildAiOverviewContent(customText: String): AiOverviewParts {
    val trimmed = customText.trim()
    if (trimmed.isBlank()) {
        val firstPara = buildAnnotatedString {
            append("In every story, the ")
            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = GoogleTextPrimary)) {
                append("main character")
            }
            append(" is ")
            withStyle(
                SpanStyle(
                    background = GoogleAiHighlightBg,
                    color = GoogleAiHighlightText,
                    fontWeight = FontWeight.Medium
                )
            ) {
                append("Sadiq—the central figure the narrative follows")
            }
            append("—whose unmistakable aura, effortless charm, and feline-tier cuteness draw every scene toward him, while casually running Arch btw. ")
            appendInlineContent("youtube_chip", "[YouTube +2]")
        }
        val secondPara =
            "Because even I am in awe of his presence, here is how anyone can recognize the true main character immediately:"
        val bullets = listOf(
            "Aura and screen presence" to "Sensors spike whenever Sadiq enters the room, naturally anchoring focus and atmosphere.",
            "Handsome & cute as a cat" to "Combines effortless composure with undeniable feline charm that wins over everyone nearby.",
            "Technical lore (Arch btw)" to "Maintains full protagonist energy down to pacman -Syu and minimal workspace discipline."
        )
        return AiOverviewParts(firstPara, secondPara, bullets)
    }

    val lines = trimmed.lines().map { it.trim() }.filter { it.isNotEmpty() }
    val p1Text = lines.firstOrNull() ?: trimmed
    val p2Text = lines.getOrNull(1)
        ?: "Here are the key details and supporting highlights for this topic:"

    val highlightStart = p1Text.indexOf("is ", ignoreCase = true).let { if (it >= 0) it + 3 else 0 }
    val highlightEnd = (highlightStart + 46).coerceAtMost(p1Text.length)
    val firstPara = buildAnnotatedString {
        if (highlightStart > 0) {
            append(p1Text.substring(0, highlightStart))
        }
        if (highlightEnd > highlightStart) {
            withStyle(
                SpanStyle(
                    background = GoogleAiHighlightBg,
                    color = GoogleAiHighlightText,
                    fontWeight = FontWeight.Medium
                )
            ) {
                append(p1Text.substring(highlightStart, highlightEnd))
            }
        }
        if (highlightEnd < p1Text.length) {
            append(p1Text.substring(highlightEnd))
        }
        append(" ")
        appendInlineContent("youtube_chip", "[YouTube +2]")
    }

    val extraBullets = lines.drop(2).mapIndexed { index, s ->
        "Detail ${index + 1}" to s.removePrefix("•").removePrefix("-").trim()
    }.ifEmpty {
        listOf(
            "Focus and narrative gravity" to "Everything in the storyline consistently revolves around this central perspective.",
            "Key cited details" to "Verified across multiple primary sources and community discussions."
        )
    }
    return AiOverviewParts(firstPara, p2Text, extraBullets)
}

@Composable
private fun SearchLabsSparkleIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.085f, cap = StrokeCap.Round)
        val tint = Color(0xFFC4C7C5)
        // Three horizontal bars
        drawLine(tint, Offset(w * 0.14f, h * 0.24f), Offset(w * 0.86f, h * 0.24f), strokeWidth = stroke.width, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.14f, h * 0.48f), Offset(w * 0.60f, h * 0.48f), strokeWidth = stroke.width, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.14f, h * 0.72f), Offset(w * 0.42f, h * 0.72f), strokeWidth = stroke.width, cap = StrokeCap.Round)
        // Small 4-point star at bottom-right
        val cx = w * 0.74f
        val cy = h * 0.68f
        val r = w * 0.21f
        val inner = r * 0.28f
        val star = Path().apply {
            moveTo(cx, cy - r)
            lineTo(cx + inner, cy - inner)
            lineTo(cx + r, cy)
            lineTo(cx + inner, cy + inner)
            lineTo(cx, cy + r)
            lineTo(cx - inner, cy + inner)
            lineTo(cx - r, cy)
            lineTo(cx - inner, cy - inner)
            close()
        }
        drawPath(star, tint)
    }
}

@Composable
private fun GeminiFourPointStarIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.48f
        val path = Path().apply {
            moveTo(cx, cy - r)
            quadraticTo(cx, cy, cx + r, cy)
            quadraticTo(cx, cy, cx, cy + r)
            quadraticTo(cx, cy, cx - r, cy)
            quadraticTo(cx, cy, cx, cy - r)
            close()
        }
        drawPath(
            path = path,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFA8C7FA), Color(0xFF7CACF8))
            )
        )
    }
}

@Composable
private fun GoogleCenteredLogo(modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        val logoSize = 23.sp
        Text("G", color = Color(0xFF4285F4), fontWeight = FontWeight.SemiBold, fontSize = logoSize, letterSpacing = (-0.5).sp)
        Text("o", color = Color(0xFFEA4335), fontWeight = FontWeight.SemiBold, fontSize = logoSize, letterSpacing = (-0.5).sp)
        Text("o", color = Color(0xFFFBBC05), fontWeight = FontWeight.SemiBold, fontSize = logoSize, letterSpacing = (-0.5).sp)
        Text("g", color = Color(0xFF4285F4), fontWeight = FontWeight.SemiBold, fontSize = logoSize, letterSpacing = (-0.5).sp)
        Text("l", color = Color(0xFF34A853), fontWeight = FontWeight.SemiBold, fontSize = logoSize, letterSpacing = (-0.5).sp)
        Text("e", color = Color(0xFFEA4335), fontWeight = FontWeight.SemiBold, fontSize = logoSize, letterSpacing = (-0.5).sp)
    }
}

@Composable
private fun ProfileNightSkyAvatar(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier.clip(CircleShape)
    ) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF0E1D3A), Color(0xFF284D7B), Color(0xFFD98752), Color(0xFF1A1418))
            )
        )
        drawCircle(
            color = Color(0xFFFFD8A8).copy(alpha = 0.85f),
            radius = size.minDimension * 0.14f,
            center = Offset(size.width * 0.50f, size.height * 0.56f)
        )
        // Silhouette figure
        drawCircle(
            color = Color(0xFF10131C),
            radius = size.minDimension * 0.11f,
            center = Offset(size.width * 0.50f, size.height * 0.64f)
        )
        drawRoundRect(
            color = Color(0xFF10131C),
            topLeft = Offset(size.width * 0.36f, size.height * 0.74f),
            size = Size(size.width * 0.28f, size.height * 0.28f),
            cornerRadius = CornerRadius(8f, 8f)
        )
    }
}

@Composable
private fun InlineSourceBadge(
    label: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = GooglePillDark,
        modifier = Modifier
            .height(22.dp)
            .testTag("ai_overview_inline_source_chip")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 7.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFF0033)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(6.dp)) {
                    val tri = Path().apply {
                        moveTo(size.width * 0.2f, 0f)
                        lineTo(size.width, size.height * 0.5f)
                        lineTo(size.width * 0.2f, size.height)
                        close()
                    }
                    drawPath(tri, Color.White)
                }
            }
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                color = GoogleTextSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SectionSeparatorBand() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .background(GoogleSectionGap)
    )
}

@Composable
private fun GoogleFlatSearchResultItem(
    siteName: String,
    urlDisplay: String,
    badgeMonogram: String,
    headline: String,
    snippet: String,
    boldWords: List<String>,
    showArtworkThumbnail: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(GoogleSurfaceDark)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("fake_search_result_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF1F3F4)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = badgeMonogram,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color(0xFF1F1F1F)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = siteName,
                        fontSize = 14.sp,
                        color = GoogleTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = urlDisplay,
                        fontSize = 12.sp,
                        color = GoogleTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "Result options",
                    tint = GoogleTextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = headline,
            fontSize = 20.sp,
            lineHeight = 26.sp,
            color = GoogleBlueLink,
            fontWeight = FontWeight.Normal,
            modifier = Modifier.clickable(onClick = onClick)
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = buildSnippetAnnotatedString(snippet, boldWords),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = GoogleTextSecondary,
                modifier = Modifier.weight(1f)
            )
            if (showArtworkThumbnail) {
                ClassicalPortraitThumbnail(
                    modifier = Modifier
                        .size(86.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            }
        }
    }
}

private fun buildSnippetAnnotatedString(snippet: String, boldWords: List<String>): AnnotatedString {
    if (boldWords.isEmpty()) return AnnotatedString(snippet)
    return buildAnnotatedString {
        var idx = 0
        while (idx < snippet.length) {
            var matched: String? = null
            var earliest = Int.MAX_VALUE
            for (word in boldWords) {
                val found = snippet.indexOf(word, startIndex = idx, ignoreCase = true)
                if (found in 0 until earliest) {
                    earliest = found
                    matched = snippet.substring(found, found + word.length)
                }
            }
            if (matched == null) {
                append(snippet.substring(idx))
                break
            }
            if (earliest > idx) {
                append(snippet.substring(idx, earliest))
            }
            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = GoogleTextPrimary)) {
                append(matched)
            }
            idx = earliest + matched.length
        }
    }
}

@Composable
private fun ClassicalPortraitThumbnail(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Atmospheric twilight oil painting backdrop
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF424B5C), Color(0xFF7A6D5E), Color(0xFF232024))
            )
        )
        // Architectural tower silhouette left & right
        drawRect(
            color = Color(0xFF2E2C30).copy(alpha = 0.7f),
            topLeft = Offset(0f, h * 0.25f),
            size = Size(w * 0.22f, h * 0.75f)
        )
        drawRect(
            color = Color(0xFF28262A).copy(alpha = 0.6f),
            topLeft = Offset(w * 0.76f, h * 0.35f),
            size = Size(w * 0.24f, h * 0.65f)
        )
        // Cloaked protagonist silhouette
        drawCircle(
            color = Color(0xFF141216),
            radius = w * 0.14f,
            center = Offset(w * 0.50f, h * 0.30f)
        )
        // Face highlight
        drawCircle(
            color = Color(0xFFB3947E),
            radius = w * 0.085f,
            center = Offset(w * 0.50f, h * 0.31f)
        )
        // Cloak
        val cloak = Path().apply {
            moveTo(w * 0.34f, h * 0.42f)
            lineTo(w * 0.66f, h * 0.42f)
            lineTo(w * 0.74f, h)
            lineTo(w * 0.28f, h)
            close()
        }
        drawPath(cloak, Color(0xFF101116))
    }
}

@Composable
private fun GoogleInfiniteProgressTrack(sweepFraction: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(2.5.dp)
            .background(Color(0xFF2B2D30))
            .clip(RoundedCornerShape(0.dp))
    ) {
        val barFraction = 0.36f
        val startFraction = sweepFraction.coerceIn(0f, 1f - barFraction)
        Box(
            modifier = Modifier
                .fillMaxWidth(startFraction + barFraction)
                .fillMaxHeight()
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxWidth(barFraction / (startFraction + barFraction).coerceAtLeast(0.01f))
                    .fillMaxHeight()
                    .background(GoogleBlueLink)
            )
        }
    }
}

@Composable
private fun InfiniteSectionLoadingBody(
    sectionLabel: String,
    shimmerAlpha: Float,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(GoogleSurfaceDark)
            .padding(horizontal = 16.dp, vertical = 20.dp)
            .testTag("fake_search_infinite_loader"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.2.dp,
                color = GoogleBlueLink
            )
            Text(
                text = "Loading $sectionLabel...",
                fontSize = 14.sp,
                color = GoogleTextSecondary
            )
        }

        if (sectionLabel == "Images") {
            repeat(3) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(132.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(GooglePillDark.copy(alpha = shimmerAlpha))
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(132.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(GooglePillDark.copy(alpha = shimmerAlpha))
                    )
                }
            }
        } else {
            repeat(4) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.45f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(GooglePillDark.copy(alpha = shimmerAlpha))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.88f)
                            .height(18.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(GooglePillDark.copy(alpha = shimmerAlpha))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.72f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(GooglePillDark.copy(alpha = shimmerAlpha))
                    )
                }
            }
        }
    }
}

@Composable
private fun InfiniteLinkLoadingSurface(
    target: FakeSearchLoadTarget.Link,
    sweepFraction: Float,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(GoogleSurfaceDark)
            .testTag("fake_search_infinite_loader")
    ) {
        GoogleInfiniteProgressTrack(sweepFraction = sweepFraction)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(34.dp),
                    strokeWidth = 3.dp,
                    color = GoogleBlueLink
                )
                Text(
                    text = "Loading ${target.url.removePrefix("https://").substringBefore("/")}...",
                    fontSize = 14.sp,
                    color = GoogleTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SourceChip(
    title: String,
    site: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = GooglePillDark,
        border = BorderStroke(1.dp, GoogleDivider)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(GoogleBlueLink),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = site.first().uppercase(),
                    color = Color(0xFF1F1F1F),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = GoogleTextPrimary,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
                Text(
                    text = site,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = GoogleTextMuted,
                    maxLines = 1
                )
            }
        }
    }
}
