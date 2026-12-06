package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.example.data.SidebarColorMode
import com.example.data.SidebarConfig
import com.example.downloads.ZenDownloader
import com.example.ui.DownloadPillState
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/** Records the screen coordinate (px) of whichever download button the user just pressed. */
val LocalRecordDownloadOrigin = staticCompositionLocalOf<(Offset) -> Unit> { {} }

/**
 * Remembers a Modifier that tracks the center of a clickable element in screen coordinates and
 * returns a callback that emits that coordinate to [LocalRecordDownloadOrigin] right before download start.
 */
@Composable
fun rememberDownloadOriginTracker(): Pair<Modifier, () -> Unit> {
    val recorder = LocalRecordDownloadOrigin.current
    var screenCenter by remember { mutableStateOf<Offset?>(null) }
    val trackingModifier = Modifier.onGloballyPositioned { coords ->
        if (coords.isAttached) {
            runCatching {
                val center = Offset(coords.size.width / 2f, coords.size.height / 2f)
                screenCenter = coords.localToScreen(center)
            }
        }
    }
    val emitOrigin: () -> Unit = {
        screenCenter?.let { recorder(it) }
    }
    return trackingModifier to emitOrigin
}

@Composable
fun ZenDownloadPopupOverlay(
    pillState: DownloadPillState?,
    sidebarConfig: SidebarConfig,
    viewportGraphicsLayer: GraphicsLayer? = null,
    viewportWindowOffset: Offset = Offset.Zero,
    backdropImageBitmap: ImageBitmap? = null,
    softwareBlurredBackdrop: ImageBitmap? = null,
    onOpenDetails: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (pillState == null) return

    val context = LocalContext.current
    val density = LocalDensity.current
    val statusTopPx = WindowInsets.statusBars.getTop(density).toFloat()
    val windowView = LocalView.current.rootView
    var overlayScreenOffset by remember { mutableStateOf(Offset.Zero) }

    val dotFlight = remember(pillState.triggerKey) { Animatable(0f) }
    val pillExpand = remember(pillState.triggerKey) { Animatable(0f) }
    var swipeDismissOffsetY by remember(pillState.triggerKey) { mutableFloatStateOf(0f) }

    LaunchedEffect(pillState.triggerKey) {
        dotFlight.snapTo(0f)
        pillExpand.snapTo(0f)
        dotFlight.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 440, easing = FastOutSlowInEasing)
        )
        pillExpand.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.76f,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    LaunchedEffect(pillState.triggerKey, pillState.status) {
        if (pillState.status == "completed") {
            delay(5500L)
            onDismiss()
        }
    }

    val baseSurfaceColor = if (sidebarConfig.sidebarColorMode == SidebarColorMode.CUSTOM) {
        Color(sidebarConfig.sidebarCustomColorHex)
    } else {
        Color(0xFF0A0A0E)
    }
    val isLiquidGlass = sidebarConfig.liquidGlassEnabled
    val blurFraction = sidebarConfig.glassBlurIntensity.coerceIn(0f, 1f)
    val opacityFraction = sidebarConfig.sidebarOpacity.coerceIn(0.05f, 1f)
    val panelAlpha = if (isLiquidGlass) {
        (opacityFraction * 0.82f).coerceIn(0.05f, 0.96f)
    } else {
        opacityFraction
    }
    val effectiveTintAlpha = if (blurFraction > 0.01f) {
        (panelAlpha * 0.42f).coerceIn(0.12f, 0.65f)
    } else {
        panelAlpha
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                if (coords.isAttached) {
                    runCatching {
                        overlayScreenOffset = coords.localToScreen(Offset.Zero)
                    }
                }
            }
    ) {
        val containerW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val containerH = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        val targetCenter = Offset(
            x = containerW * 0.5f,
            y = statusTopPx + with(density) { 42.dp.toPx() }
        )

        val resolvedStart = remember(
            pillState.triggerKey,
            pillState.originScreenX,
            pillState.originScreenY,
            containerW,
            containerH,
            overlayScreenOffset
        ) {
            val sx = pillState.originScreenX
            val sy = pillState.originScreenY
            val padX = with(density) { 20.dp.toPx() }
            val padTop = statusTopPx + with(density) { 48.dp.toPx() }
            val padBot = with(density) { 24.dp.toPx() }
            if (sx != null && sy != null) {
                Offset(
                    x = (sx - overlayScreenOffset.x).coerceIn(padX, (containerW - padX).coerceAtLeast(padX)),
                    y = (sy - overlayScreenOffset.y).coerceIn(padTop, (containerH - padBot).coerceAtLeast(padTop))
                )
            } else {
                Offset(x = containerW * 0.5f, y = containerH * 0.78f)
            }
        }

        // Phase 1: White dot with solid black outline flying upward to the top center
        val flightT = dotFlight.value
        val expandT = pillExpand.value
        if (expandT < 0.25f) {
            val controlPt = Offset(
                x = (resolvedStart.x + targetCenter.x) * 0.5f,
                y = minOf(resolvedStart.y, targetCenter.y) - with(density) { 54.dp.toPx() }
            )
            val oneMinusT = 1f - flightT
            val dotX = oneMinusT * oneMinusT * resolvedStart.x +
                2f * oneMinusT * flightT * controlPt.x +
                flightT * flightT * targetCenter.x
            val dotY = oneMinusT * oneMinusT * resolvedStart.y +
                2f * oneMinusT * flightT * controlPt.y +
                flightT * flightT * targetCenter.y
            val dotAlpha = (1f - (expandT / 0.25f)).coerceIn(0f, 1f)

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("download_flight_dot")
            ) {
                val baseRadius = lerp(8.5.dp.toPx(), 10.5.dp.toPx(), flightT)
                val outlineWidth = 2.6.dp.toPx()
                // Subtle drop shadow
                drawCircle(
                    color = Color.Black.copy(alpha = 0.28f * dotAlpha),
                    radius = baseRadius + outlineWidth + 2.dp.toPx(),
                    center = Offset(dotX, dotY + 2.dp.toPx())
                )
                // White dot body
                drawCircle(
                    color = Color.White.copy(alpha = dotAlpha),
                    radius = baseRadius,
                    center = Offset(dotX, dotY)
                )
                // Solid black outline
                drawCircle(
                    color = Color.Black.copy(alpha = dotAlpha),
                    radius = baseRadius,
                    center = Offset(dotX, dotY),
                    style = Stroke(width = outlineWidth)
                )
            }
        }

        // Phase 2: Expanded Transparent Frosted Top-Center Download Popup Bar
        if (expandT > 0.01f) {
            val pillShape = RoundedCornerShape(22.dp)
            var pillWindowOffset by remember { mutableStateOf(Offset.Zero) }
            val maxBarWidthDp = 440.dp
            val widthFraction = lerp(0.08f, 0.94f, expandT).coerceIn(0.08f, 0.94f)
            val contentAlpha = ((expandT - 0.35f) / 0.65f).coerceIn(0f, 1f)
            val dismissThresholdPx = with(density) { 48.dp.toPx() }

            val sizeText = remember(pillState.downloadedBytes, pillState.totalBytes, pillState.status) {
                when {
                    pillState.status == "completed" && pillState.totalBytes > 0L ->
                        ZenDownloader.formatBytes(pillState.totalBytes)
                    pillState.status == "completed" && pillState.downloadedBytes > 0L ->
                        ZenDownloader.formatBytes(pillState.downloadedBytes)
                    pillState.totalBytes > 0L && pillState.downloadedBytes > 0L ->
                        "${ZenDownloader.formatBytes(pillState.downloadedBytes)} / ${ZenDownloader.formatBytes(pillState.totalBytes)}"
                    pillState.totalBytes > 0L ->
                        ZenDownloader.formatBytes(pillState.totalBytes)
                    pillState.downloadedBytes > 0L ->
                        ZenDownloader.formatBytes(pillState.downloadedBytes)
                    else -> "Preparing..."
                }
            }

            val speedText = remember(pillState.speedBytesPerSec, pillState.status) {
                when (pillState.status) {
                    "completed" -> "Completed • Tap to open"
                    "paused" -> "Paused"
                    else -> if (pillState.speedBytesPerSec > 0L) {
                        "${ZenDownloader.formatBytes(pillState.speedBytesPerSec)}/s"
                    } else {
                        "Connecting..."
                    }
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(top = 10.dp)
                    .widthIn(max = maxBarWidthDp)
                    .fillMaxWidth(widthFraction)
                    .graphicsLayer {
                        alpha = expandT.coerceIn(0f, 1f) *
                            (1f - (-swipeDismissOffsetY / (dismissThresholdPx * 1.6f))).coerceIn(0.2f, 1f)
                        translationY = swipeDismissOffsetY.coerceAtMost(0f)
                        scaleY = lerp(0.55f, 1f, expandT)
                    }
                    .pointerInput(pillState.triggerKey) {
                        detectVerticalDragGestures(
                            onDragEnd = {
                                if (swipeDismissOffsetY <= -dismissThresholdPx) {
                                    onDismiss()
                                } else {
                                    swipeDismissOffsetY = 0f
                                }
                            },
                            onDragCancel = { swipeDismissOffsetY = 0f },
                            onVerticalDrag = { change, dragAmount ->
                                change.consume()
                                swipeDismissOffsetY = (swipeDismissOffsetY + dragAmount).coerceAtMost(12f)
                            }
                        )
                    }
                    .testTag("zen_download_popup_bar")
            ) {
                Surface(
                    shape = pillShape,
                    color = Color.Transparent,
                    border = BorderStroke(
                        1.dp,
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.28f),
                                Color.White.copy(alpha = 0.14f),
                                Color.White.copy(alpha = 0.24f)
                            )
                        )
                    ),
                    shadowElevation = 14.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(pillShape)
                    ) {
                        // Layer 1: Same Blurred Backdrop Layer as Side Panel
                        if (blurFraction > 0.01f) {
                            val blurPx = with(density) { (blurFraction * 36f).dp.toPx() }.coerceAtLeast(1f)
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .onGloballyPositioned { coords ->
                                        if (coords.isAttached) {
                                            pillWindowOffset = coords.localToWindow(Offset.Zero)
                                        }
                                    }
                                    .clipToBounds()
                                    .graphicsLayer {
                                        clip = true
                                        renderEffect = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S &&
                                            softwareBlurredBackdrop == null
                                        ) {
                                            android.graphics.RenderEffect.createBlurEffect(
                                                blurPx,
                                                blurPx,
                                                android.graphics.Shader.TileMode.CLAMP
                                            ).asComposeRenderEffect()
                                        } else {
                                            null
                                        }
                                    }
                                    .drawWithContent {
                                        val activeBmp = softwareBlurredBackdrop ?: backdropImageBitmap
                                        if (activeBmp != null && windowView.width > 0 && windowView.height > 0) {
                                            translate(left = -pillWindowOffset.x, top = -pillWindowOffset.y) {
                                                drawImage(
                                                    image = activeBmp,
                                                    dstSize = IntSize(windowView.width, windowView.height),
                                                    filterQuality = FilterQuality.Low
                                                )
                                            }
                                        } else if (viewportGraphicsLayer != null) {
                                            translate(
                                                left = viewportWindowOffset.x - pillWindowOffset.x,
                                                top = viewportWindowOffset.y - pillWindowOffset.y
                                            ) {
                                                drawLayer(viewportGraphicsLayer)
                                            }
                                        }
                                    }
                            )
                        }

                        // Layer 2: Same Frosted / Liquid Glass Tint Layer as Side Panel
                        if (isLiquidGlass) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                Color.White.copy(alpha = (0.10f + opacityFraction * 0.08f).coerceIn(0.05f, 0.24f)),
                                                baseSurfaceColor.copy(alpha = effectiveTintAlpha),
                                                baseSurfaceColor.copy(alpha = (effectiveTintAlpha + 0.08f).coerceAtMost(0.94f)),
                                                Color.White.copy(alpha = (0.05f + opacityFraction * 0.06f).coerceIn(0.03f, 0.16f))
                                            ),
                                            start = Offset(0f, 0f),
                                            end = Offset(600f, 180f)
                                        )
                                    )
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(baseSurfaceColor.copy(alpha = effectiveTintAlpha))
                            )
                        }

                        // Layer 3: Download Bar Content (Details button on left end, Name/Size/Speed in center, Dismiss on right)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer { alpha = contentAlpha }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 8.dp, end = 6.dp, top = 7.dp, bottom = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Left end: "Details" button -> opens Side Panel + Box + Downloads section
                                Surface(
                                    onClick = onOpenDetails,
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.White.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .height(36.dp)
                                        .testTag("download_popup_details_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (pillState.status == "completed") {
                                                Icons.Default.CheckCircle
                                            } else {
                                                Icons.Default.Download
                                            },
                                            contentDescription = null,
                                            tint = if (pillState.status == "completed") Color(0xFF4ADE80) else Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Details",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White
                                        )
                                    }
                                }

                                // Middle: Name, Size, Speed (tap when completed to open file with app options)
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .then(
                                            if (pillState.status == "completed") {
                                                Modifier.clickable {
                                                    ZenDownloader.openDownloadedFileWithOptions(
                                                        context = context,
                                                        fileName = pillState.fileName,
                                                        rawMimeType = pillState.mimeType,
                                                        localUri = pillState.localUri
                                                    )
                                                    onDismiss()
                                                }
                                            } else {
                                                Modifier
                                            }
                                        ),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = pillState.fileName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.testTag("download_popup_file_name")
                                    )
                                    Text(
                                        text = "$sizeText  •  $speedText",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.82f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontSize = 11.sp,
                                        modifier = Modifier.testTag("download_popup_size_speed")
                                    )
                                }

                                // Right end: Close button
                                IconButton(
                                    onClick = onDismiss,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .testTag("download_popup_dismiss_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Dismiss download popup",
                                        tint = Color.White.copy(alpha = 0.78f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            // Thin live progress bar along bottom edge
                            if (pillState.status != "completed") {
                                if (pillState.totalBytes > 0L) {
                                    val frac = (pillState.downloadedBytes.toFloat() / pillState.totalBytes.toFloat())
                                        .coerceIn(0f, 1f)
                                    LinearProgressIndicator(
                                        progress = { frac },
                                        color = Color.White.copy(alpha = 0.88f),
                                        trackColor = Color.White.copy(alpha = 0.14f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(2.dp)
                                    )
                                } else {
                                    LinearProgressIndicator(
                                        color = Color.White.copy(alpha = 0.88f),
                                        trackColor = Color.White.copy(alpha = 0.14f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(2.dp)
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.height(1.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
