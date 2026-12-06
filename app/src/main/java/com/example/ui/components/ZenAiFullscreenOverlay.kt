package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.data.SidebarColorMode
import com.example.ui.ZenBrowserUiState
import kotlin.math.abs

/**
 * Full-screen expanded AI Side Panel overlay preserving the exact same continuous live blur,
 * Liquid Glass gradients, opacity, and custom color effects as ZenSidebarPanel and ZenBoxFullscreenOverlay.
 * Closes on system back / collapse button / horizontal swipe-back gesture.
 */
@Composable
fun ZenAiFullscreenOverlay(
    uiState: ZenBrowserUiState,
    onCloseFullscreen: () -> Unit,
    onCloseAiPanel: () -> Unit,
    onSelectProvider: (String) -> Unit,
    onOpenInNewTab: (String) -> Unit,
    viewportGraphicsLayer: GraphicsLayer? = null,
    viewportWindowOffset: Offset = Offset.Zero,
    backdropImageBitmap: ImageBitmap? = null,
    softwareBlurredBackdrop: ImageBitmap? = null,
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = true) {
        onCloseFullscreen()
    }

    val sidebarCfg = uiState.sidebarConfig
    val uiScale = sidebarCfg.sidebarUiScale.coerceIn(0.75f, 1.35f)
    val baseDensity = LocalDensity.current
    val scaledSidebarDensity = remember(baseDensity, uiScale) {
        Density(
            density = baseDensity.density * uiScale,
            fontScale = baseDensity.fontScale * uiScale
        )
    }

    val baseSurfaceColor = if (sidebarCfg.sidebarColorMode == SidebarColorMode.CUSTOM) {
        Color(sidebarCfg.sidebarCustomColorHex)
    } else {
        Color(0xFF0A0A0E)
    }
    val isLiquidGlass = sidebarCfg.liquidGlassEnabled
    val blurFraction = sidebarCfg.glassBlurIntensity.coerceIn(0f, 1f)
    val opacityFraction = sidebarCfg.sidebarOpacity.coerceIn(0.05f, 1f)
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

    var dragOffsetX by remember { mutableFloatStateOf(0f) }
    val animatedDragX by animateFloatAsState(
        targetValue = dragOffsetX,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "aiFullscreenSwipeBack"
    )
    val dismissThresholdPx = with(baseDensity) { 92.dp.toPx() }
    val swipeAlpha = (1f - (abs(animatedDragX) / (dismissThresholdPx * 2.2f))).coerceIn(0.45f, 1f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                translationX = animatedDragX
                alpha = swipeAlpha
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (abs(dragOffsetX) >= dismissThresholdPx) {
                            onCloseFullscreen()
                        } else {
                            dragOffsetX = 0f
                        }
                    },
                    onDragCancel = {
                        dragOffsetX = 0f
                    },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        dragOffsetX += dragAmount
                    }
                )
            }
            .testTag("zen_ai_fullscreen_overlay")
    ) {
        // 1. Live Blurred Backdrop Layer matching ZenSidebarPanel / ZenBoxFullscreenOverlay
        if (blurFraction > 0.01f) {
            val blurPx = with(baseDensity) { (blurFraction * 36f).dp.toPx() }.coerceAtLeast(1f)
            var panelWindowOffset by remember { mutableStateOf(Offset.Zero) }
            val windowView = LocalView.current.rootView

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .onGloballyPositioned { coords ->
                        if (coords.isAttached) {
                            panelWindowOffset = coords.localToWindow(Offset.Zero)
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
                            translate(left = -panelWindowOffset.x, top = -panelWindowOffset.y) {
                                drawImage(
                                    image = activeBmp,
                                    dstSize = IntSize(windowView.width, windowView.height),
                                    filterQuality = FilterQuality.Low
                                )
                            }
                        } else if (viewportGraphicsLayer != null) {
                            translate(
                                left = viewportWindowOffset.x - panelWindowOffset.x,
                                top = viewportWindowOffset.y - panelWindowOffset.y
                            ) {
                                drawLayer(viewportGraphicsLayer)
                            }
                        }
                    }
            )
        }

        // 2. Liquid Glass / Opacity Tint Layer matching ZenSidebarPanel / ZenBoxFullscreenOverlay
        if (isLiquidGlass) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = (0.08f + opacityFraction * 0.08f).coerceIn(0.04f, 0.22f)),
                                baseSurfaceColor.copy(alpha = effectiveTintAlpha),
                                baseSurfaceColor.copy(alpha = (effectiveTintAlpha + 0.08f).coerceAtMost(0.96f)),
                                Color.White.copy(alpha = (0.04f + opacityFraction * 0.06f).coerceIn(0.02f, 0.16f))
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(1000f, 2000f)
                        )
                    )
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(baseSurfaceColor.copy(alpha = effectiveTintAlpha))
            )
        }

        // 3. Fullscreen AI Side Panel Content
        CompositionLocalProvider(LocalDensity provides scaledSidebarDensity) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ZenAiSidePanelContent(
                    activeProviderId = uiState.activeAiProviderId,
                    isLiquidGlass = isLiquidGlass,
                    onSelectProvider = onSelectProvider,
                    onOpenInNewTab = { url ->
                        onCloseFullscreen()
                        onOpenInNewTab(url)
                    },
                    onClose = {
                        onCloseFullscreen()
                        onCloseAiPanel()
                    },
                    isFullscreenExpanded = true,
                    onToggleExpandFullscreen = onCloseFullscreen,
                    modifier = Modifier
                        .widthIn(max = 880.dp)
                        .fillMaxSize()
                )
            }
        }
    }
}
