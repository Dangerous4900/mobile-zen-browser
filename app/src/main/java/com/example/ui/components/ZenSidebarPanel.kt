package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.DriveFileMove
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PictureInPicture
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Splitscreen
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.data.CustomSearchEngineEntity
import com.example.data.MediaPlaybackState
import com.example.data.OfflinePageEntity
import com.example.data.SearchEngine
import com.example.data.SidebarBoxTab
import com.example.data.SidebarColorMode
import com.example.data.SidebarPosition
import com.example.data.SidebarSectionType
import com.example.data.SidebarToolItem
import com.example.data.TabEntity
import com.example.data.TabSwipeAction
import com.example.data.TopToolbarToolItem
import com.example.data.UrlBarPosition
import com.example.data.WorkspaceEntity
import com.example.privacy.ZenPrivacyEngine
import com.example.ui.ActiveModalSheet
import com.example.ui.ZenBrowserUiState
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

fun workspaceIconForKey(key: String): ImageVector = when (key) {
    "code" -> Icons.Default.Code
    "science" -> Icons.Default.Science
    "palette" -> Icons.Default.Palette
    "grid" -> Icons.Default.GridView
    else -> Icons.Default.Spa
}

/**
 * Custom Sunglasses / Shade Glass Vector Icon for Private Tabs & Private Workspaces
 */
@Composable
fun ShadeGlassIcon(
    tint: Color = Color(0xFFF4F4F6),
    size: Dp = 15.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokeW = w * 0.1f

        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.06f, h * 0.34f),
            size = Size(w * 0.38f, h * 0.36f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.56f, h * 0.34f),
            size = Size(w * 0.38f, h * 0.36f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.04f, h * 0.36f),
            end = Offset(w * 0.96f, h * 0.36f),
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )
        val path = Path().apply {
            moveTo(w * 0.06f, h * 0.36f)
            lineTo(w * 0.20f, h * 0.18f)
            moveTo(w * 0.94f, h * 0.36f)
            lineTo(w * 0.80f, h * 0.18f)
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun ZenSidebarPanel(
    uiState: ZenBrowserUiState,
    onSelectWorkspace: (String) -> Unit,
    onSelectTab: (String) -> Unit,
    onCreateNewTab: () -> Unit,
    onNewTabSwipeGesture: (isLeftSwipe: Boolean) -> Unit,
    onTabSwipeGesture: (tab: TabEntity, isRightSwipe: Boolean) -> Unit,
    onUnloadTab: (TabEntity) -> Unit,
    onCloseTab: (String) -> Unit,
    onTogglePinTab: (TabEntity) -> Unit,
    onToggleBookmarkTab: (TabEntity) -> Unit,
    onToggleEssentialTab: (TabEntity) -> Unit,
    onDuplicateTab: (TabEntity) -> Unit = {},
    onSaveTabOffline: (TabEntity) -> Unit = {},
    onMoveTabToWorkspace: (TabEntity, String) -> Unit,
    onReorderTabs: (fromTabId: String, toIndex: Int, isPinnedSection: Boolean) -> Unit,
    onMergeTabsIntoSplitView: (primaryTabId: String, secondaryTabId: String) -> Unit,
    onConfirmSplitWithHomepage: () -> Unit,
    onCancelSplitSelection: () -> Unit,
    onNavigateUrl: (String) -> Unit,
    onGoBack: () -> Unit,
    onGoForward: () -> Unit,
    canGoBack: Boolean = uiState.canGoBack,
    canGoForward: Boolean = uiState.canGoForward,
    onGetBackHistory: () -> List<com.example.data.HistoryNavEntry> = { emptyList() },
    onNavigateHistoryOffset: (Int) -> Unit = {},
    onReload: () -> Unit,
    onGoHome: () -> Unit,
    onOpenGlance: () -> Unit = {},
    onClearSidebarSearchFocusRequest: () -> Unit,
    onOpenSheet: (ActiveModalSheet) -> Unit,
    onOpenExtensions: () -> Unit = {},
    onToggleSplitView: () -> Unit,
    onToggleReaderMode: () -> Unit,
    onToggleCompactMode: () -> Unit = {},
    onToggleDesktopMode: () -> Unit = {},
    onToggleMediaPlayPause: () -> Unit,
    onToggleMediaMute: () -> Unit = {},
    onSeekMediaBy: (Long) -> Unit = {},
    onDismissMediaBar: () -> Unit,
    onClearUnpinnedTabs: () -> Unit,
    onCloseAllWorkspaceTabs: () -> Unit = {},
    onOpenTabOverview: () -> Unit = {},
    onClearRecentHistory: (Int) -> Unit = {},
    onClearAllHistory: () -> Unit = {},
    onDeleteHistoryEntry: (String) -> Unit = {},
    onToggleBoxMode: () -> Unit = {},
    onToggleBoxFullscreen: () -> Unit = {},
    onSelectBoxTab: (SidebarBoxTab) -> Unit = {},
    onOpenInNewTab: (String) -> Unit = onNavigateUrl,
    onCreateNewTabInWorkspace: (String) -> Unit = {},
    onDeleteDownloadItem: (String) -> Unit = {},
    onPauseDownload: (String) -> Unit = {},
    onResumeDownload: (String) -> Unit = {},
    onCancelDownload: (String) -> Unit = {},
    onClearAllDownloads: () -> Unit = {},
    onOpenOfflinePage: (OfflinePageEntity) -> Unit = {},
    onDeleteOfflinePage: (String) -> Unit = {},
    onClearAllOfflinePages: () -> Unit = {},
    onSaveCurrentPageOffline: () -> Unit = {},
    onToggleAiSidePanel: () -> Unit = {},
    onSelectAiProvider: (String) -> Unit = {},
    onCloseAiSidePanel: () -> Unit = {},
    onToggleAiFullscreen: () -> Unit = {},
    onTranslatePage: () -> Unit = {},
    onOpenMediaInGlance: () -> Unit = {},
    onSetTabFolder: (TabEntity, String) -> Unit = { _, _ -> },
    onShareFocusedTab: () -> Unit = {},
    onOpenQrScanner: () -> Unit = {},
    onOpenSiteInfo: () -> Unit = {},
    viewportGraphicsLayer: androidx.compose.ui.graphics.layer.GraphicsLayer? = null,
    viewportWindowOffset: Offset = Offset.Zero,
    isPinnedSidebar: Boolean = false,
    backdropImageBitmap: ImageBitmap? = null,
    softwareBlurredBackdrop: ImageBitmap? = null,
    modifier: Modifier = Modifier
) {
    val sidebarCfg = uiState.sidebarConfig
    val enabledTools = sidebarCfg.enabledSidebarTools
    val uiScale = sidebarCfg.sidebarUiScale.coerceIn(0.75f, 1.35f)
    val baseDensity = LocalDensity.current
    val scaledSidebarDensity = remember(baseDensity, uiScale) {
        androidx.compose.ui.unit.Density(
            density = baseDensity.density * uiScale,
            fontScale = baseDensity.fontScale * uiScale
        )
    }
    val widthDp = (sidebarCfg.widthMode.widthDp * uiScale.coerceIn(0.85f, 1.18f)).dp
    var sidebarUrlQuery by remember(uiState.focusedTab?.url) {
        val initial = uiState.focusedTab?.url?.takeIf { it != "zen://home" } ?: ""
        mutableStateOf(TextFieldValue(text = initial, selection = TextRange.Zero))
    }
    var isSidebarUrlFocused by remember { mutableStateOf(false) }
    var sidebarUrlSelectAllPulse by remember { mutableStateOf(0) }
    var showEmptyAreaEditMenu by remember { mutableStateOf(false) }
    var folderDialogTargetTab by remember { mutableStateOf<TabEntity?>(null) }
    val expandedTabFolders = remember { mutableStateMapOf<String, Boolean>() }
    val sidebarSearchFocusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val density = scaledSidebarDensity
    val rowHeightPx = with(density) { 46.dp.toPx() }

    // Hold-and-drag state for vertical tabs (supports both reordering and dropping onto another tab to open Split View)
    var draggingTabId by remember { mutableStateOf<String?>(null) }
    var draggingTabStartIndex by remember { mutableStateOf(-1) }
    var draggingIsPinnedSection by remember { mutableStateOf(false) }
    var dragAccumulatedY by remember { mutableFloatStateOf(0f) }
    var hoveredMergeTargetTabId by remember { mutableStateOf<String?>(null) }
    var hoveredReorderTargetIndex by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(uiState.isSidebarOpen) {
        if (!uiState.isSidebarOpen) {
            if (isSidebarUrlFocused) {
                runCatching { focusManager.clearFocus(force = true) }
            }
            if (sidebarUrlQuery.selection != TextRange.Zero) {
                sidebarUrlQuery = sidebarUrlQuery.copy(selection = TextRange.Zero)
            }
        }
    }

    LaunchedEffect(sidebarUrlSelectAllPulse) {
        if (sidebarUrlSelectAllPulse > 0 && isSidebarUrlFocused && sidebarUrlQuery.text.isNotEmpty()) {
            delay(32L)
            if (isSidebarUrlFocused && sidebarUrlQuery.text.isNotEmpty()) {
                sidebarUrlQuery = sidebarUrlQuery.copy(
                    selection = TextRange(0, sidebarUrlQuery.text.length)
                )
            }
        }
    }

    LaunchedEffect(uiState.requestSidebarSearchFocus, uiState.isSidebarOpen) {
        if (uiState.requestSidebarSearchFocus && uiState.isSidebarOpen && sidebarCfg.urlBarPosition == UrlBarPosition.SIDEBAR_ONLY) {
            sidebarUrlQuery = TextFieldValue("")
            runCatching {
                sidebarSearchFocusRequester.requestFocus()
                keyboardController?.show()
            }
            onClearSidebarSearchFocusRequest()
        }
    }

    // Resolve Side Panel Color (Normal vs Custom Color) + Blur + Opacity + Liquid Glass
    val baseSurfaceColor = if (sidebarCfg.sidebarColorMode == SidebarColorMode.CUSTOM) {
        Color(sidebarCfg.sidebarCustomColorHex)
    } else {
        Color(0xFF0A0A0E)
    }
    val isLiquidGlass = sidebarCfg.liquidGlassEnabled
    val blurFraction = sidebarCfg.glassBlurIntensity.coerceIn(0f, 1f)
    val opacityFraction = sidebarCfg.sidebarOpacity.coerceIn(0.05f, 1f)

    // Use the configured Side Panel Opacity directly so 5% is nearly transparent and 100% is solid
    val panelAlpha = if (isLiquidGlass) {
        (opacityFraction * 0.82f).coerceIn(0.05f, 0.96f)
    } else {
        opacityFraction
    }

    val isRightSidebar = sidebarCfg.position == SidebarPosition.RIGHT
    val endBorderBrush = if (isLiquidGlass) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.38f),
                baseSurfaceColor.copy(alpha = (panelAlpha + 0.15f).coerceIn(0.2f, 0.85f)),
                Color.White.copy(alpha = 0.16f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(Color(0xFF2E2E34), Color(0xFF222226), Color(0xFF2E2E34))
        )
    }

    val currentWsIndex = remember(uiState.workspaces, uiState.activeWorkspaceId) {
        uiState.workspaces.indexOfFirst { it.id == uiState.activeWorkspaceId }.coerceAtLeast(0)
    }

    Surface(
        modifier = modifier
            .width(widthDp)
            .then(
                if (!uiState.isCompactFullscreen) {
                    Modifier.windowInsetsPadding(WindowInsets.systemBars)
                } else {
                    Modifier
                }
            )
            .then(
                if (uiState.isAiSidePanelOpen) {
                    Modifier.imePadding()
                } else {
                    Modifier
                }
            )
            .fillMaxHeight()
            .drawWithContent {
                drawContent()
                val strokeWidthPx = (if (isLiquidGlass) 1.2.dp else 1.dp).toPx()
                // Seamless Side Panel:
                // Remove top, bottom, and the edge it comes out from (flush against screen edge).
                // Leave ONLY the outline where it ends (dividing line touching the web viewport/content).
                val x = if (isRightSidebar) {
                    strokeWidthPx / 2f
                } else {
                    size.width - (strokeWidthPx / 2f)
                }
                drawLine(
                    brush = endBorderBrush,
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = strokeWidthPx
                )
            }
            .pointerInput(uiState.workspaces, currentWsIndex, uiState.isAiSidePanelOpen) {
                var accumulatedDragX = 0f
                var hasTriggeredSwipe = false
                detectHorizontalDragGestures(
                    onDragStart = { accumulatedDragX = 0f; hasTriggeredSwipe = false },
                    onDragEnd = { accumulatedDragX = 0f; hasTriggeredSwipe = false },
                    onDragCancel = { accumulatedDragX = 0f; hasTriggeredSwipe = false },
                    onHorizontalDrag = { change, dragAmount ->
                        if (uiState.isAiSidePanelOpen) return@detectHorizontalDragGestures
                        accumulatedDragX += dragAmount
                        if (!hasTriggeredSwipe && kotlin.math.abs(accumulatedDragX) > 42f) {
                            hasTriggeredSwipe = true
                            change.consume()
                            if (accumulatedDragX < -42f) {
                                // Swiped Left (<-) -> Next Workspace or New Workspace
                                if (currentWsIndex < uiState.workspaces.lastIndex) {
                                    onSelectWorkspace(uiState.workspaces[currentWsIndex + 1].id)
                                } else {
                                    onOpenSheet(ActiveModalSheet.WORKSPACE_EDITOR)
                                }
                            } else if (accumulatedDragX > 42f) {
                                // Swiped Right (->) -> Previous Workspace or New Workspace
                                if (currentWsIndex > 0) {
                                    onSelectWorkspace(uiState.workspaces[currentWsIndex - 1].id)
                                } else {
                                    onOpenSheet(ActiveModalSheet.WORKSPACE_EDITOR)
                                }
                            }
                        }
                    }
                )
            }
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
                onLongClick = { if (!uiState.isAiSidePanelOpen) showEmptyAreaEditMenu = true }
            )
            .testTag("zen_sidebar_panel"),
        shape = RectangleShape,
        color = Color.Transparent
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // 1. Live Blurred Backdrop Layer directly inside the Side Panel Surface!
            // Because this layer lives inside ZenSidebarPanel's own Surface, it never desyncs or flickers off/on
            // during slide animations, tab switches, or WebView recompositions.
            if (blurFraction > 0.01f) {
                val blurPx = with(baseDensity) { (blurFraction * 36f).dp.toPx() }.coerceAtLeast(1f)
                // Panel position in WINDOW coordinates, which is what the captured bitmap is relative to.
                var panelWindowOffset by remember { mutableStateOf(Offset.Zero) }
                val windowView = androidx.compose.ui.platform.LocalView.current.rootView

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
                                // Draw the whole window snapshot, shifted so the part behind this panel lines up.
                                // Unlike cropping a source rectangle this stays exact while the panel is sliding
                                // in/out partly off-screen (the old crop clamped and stretched the image).
                                translate(left = -panelWindowOffset.x, top = -panelWindowOffset.y) {
                                    drawImage(
                                        image = activeBmp,
                                        dstSize = androidx.compose.ui.unit.IntSize(windowView.width, windowView.height),
                                        filterQuality = FilterQuality.Low
                                    )
                                }
                            } else if (viewportGraphicsLayer != null) {
                                val dx = if (isPinnedSidebar) 0f else (viewportWindowOffset.x - panelWindowOffset.x)
                                val dy = viewportWindowOffset.y - panelWindowOffset.y
                                translate(left = dx, top = dy) {
                                    drawLayer(viewportGraphicsLayer)
                                }
                            }
                        }
                )
            }

            // 2. Side Panel Opacity Tint Layer (calibrated so blurred website is luminous and visible when blur is active)
            val effectiveTintAlpha = if (blurFraction > 0.01f) {
                (panelAlpha * 0.42f).coerceIn(0.12f, 0.65f)
            } else {
                panelAlpha
            }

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
                                end = Offset(800f, 1800f)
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

            // Long-press on empty area of Side Panel -> "Edit Side Panel" popup menu
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
            ) {
                DropdownMenu(
                    expanded = showEmptyAreaEditMenu,
                    onDismissRequest = { showEmptyAreaEditMenu = false },
                    containerColor = Color(0xFF141417)
                ) {
                    DropdownMenuItem(
                        text = { Text("Extensions") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Extension,
                                contentDescription = "Extensions",
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        onClick = {
                            showEmptyAreaEditMenu = false
                            onOpenExtensions()
                        },
                        modifier = Modifier.testTag("sidebar_extensions_menu_item")
                    )
                    DropdownMenuItem(
                        text = { Text("Tabs overview") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.GridView,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        onClick = {
                            showEmptyAreaEditMenu = false
                            onOpenTabOverview()
                        },
                        modifier = Modifier.testTag("sidebar_tab_overview_menu_item")
                    )
                    DropdownMenuItem(
                        text = { Text("Clear tabs") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        onClick = {
                            showEmptyAreaEditMenu = false
                            onCloseAllWorkspaceTabs()
                        },
                        modifier = Modifier.testTag("sidebar_clear_tabs_menu_item")
                    )
                    DropdownMenuItem(
                        text = { Text("Edit Side Panel Layout & Tools") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Side Panel",
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        onClick = {
                            showEmptyAreaEditMenu = false
                            onOpenSheet(ActiveModalSheet.SIDEBAR_LAYOUT_EDITOR)
                        },
                        modifier = Modifier.testTag("sidebar_empty_area_edit_menu_item")
                    )
                    DropdownMenuItem(
                        text = { Text("Customize Top Buttons") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "Customize Top Buttons",
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        onClick = {
                            showEmptyAreaEditMenu = false
                            onOpenSheet(ActiveModalSheet.SIDEBAR_LAYOUT_EDITOR)
                        },
                        modifier = Modifier.testTag("sidebar_customize_top_buttons_menu_item")
                    )
                    DropdownMenuItem(
                        text = { Text("Customize Essentials Space") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        onClick = {
                            showEmptyAreaEditMenu = false
                            onOpenSheet(ActiveModalSheet.ESSENTIALS_MANAGER)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Saved Passwords & Logins") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Key,
                                contentDescription = "Saved Passwords",
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        onClick = {
                            showEmptyAreaEditMenu = false
                            onOpenSheet(ActiveModalSheet.PASSWORD_MANAGER)
                        },
                        modifier = Modifier.testTag("sidebar_passwords_menu_item")
                    )
                    DropdownMenuItem(
                        text = { Text("Share, QR & Save as PDF") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        onClick = {
                            showEmptyAreaEditMenu = false
                            onShareFocusedTab()
                        },
                        modifier = Modifier.testTag("sidebar_share_pdf_menu_item")
                    )
                    DropdownMenuItem(
                        text = { Text("Scan QR Code") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        onClick = {
                            showEmptyAreaEditMenu = false
                            onOpenQrScanner()
                        },
                        modifier = Modifier.testTag("sidebar_qr_scan_menu_item")
                    )
                    DropdownMenuItem(
                        text = { Text("Site Security & Zoom") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        onClick = {
                            showEmptyAreaEditMenu = false
                            onOpenSiteInfo()
                        },
                        modifier = Modifier.testTag("sidebar_site_info_menu_item")
                    )
                    DropdownMenuItem(
                        text = { Text("Zen Settings & Customization") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        onClick = {
                            showEmptyAreaEditMenu = false
                            onOpenSheet(ActiveModalSheet.SIDEBAR_STUDIO)
                        }
                    )
                }
            }

            androidx.compose.runtime.CompositionLocalProvider(
                LocalDensity provides scaledSidebarDensity
            ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (uiState.isCompactFullscreen) {
                            Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                        } else {
                            Modifier
                        }
                    )
                    .padding(horizontal = 10.dp, vertical = 10.dp)
            ) {
                val isAiPanelActive = uiState.isAiSidePanelOpen &&
                    (sidebarCfg.minimalSidePanel || enabledTools.contains(SidebarToolItem.AI_SIDE_PANEL))
                if (uiState.isSidebarBoxMode) {
                    ZenSidebarBoxContent(
                        uiState = uiState,
                        isLiquidGlass = isLiquidGlass,
                        onExitBoxMode = onToggleBoxMode,
                        onSelectBoxTab = onSelectBoxTab,
                        onOpenSettings = { onOpenSheet(ActiveModalSheet.SIDEBAR_STUDIO) },
                        onNavigateUrl = onNavigateUrl,
                        onOpenInNewTab = onOpenInNewTab,
                        onSelectTab = onSelectTab,
                        onCloseTab = onCloseTab,
                        onSelectWorkspace = onSelectWorkspace,
                        onCreateNewTabInWorkspace = onCreateNewTabInWorkspace,
                        onManageWorkspaces = { onOpenSheet(ActiveModalSheet.WORKSPACE_EDITOR) },
                        onToggleBookmarkTab = onToggleBookmarkTab,
                        onDeleteHistoryEntry = onDeleteHistoryEntry,
                        onClearRecentHistory = onClearRecentHistory,
                        onClearAllHistory = onClearAllHistory,
                        onDeleteDownloadItem = onDeleteDownloadItem,
                        onPauseDownload = onPauseDownload,
                        onResumeDownload = onResumeDownload,
                        onCancelDownload = onCancelDownload,
                        onClearAllDownloads = onClearAllDownloads,
                        onOpenOfflinePage = onOpenOfflinePage,
                        onDeleteOfflinePage = onDeleteOfflinePage,
                        onClearAllOfflinePages = onClearAllOfflinePages,
                        onSaveCurrentPageOffline = onSaveCurrentPageOffline,
                        isFullscreenExpanded = false,
                        onToggleExpandFullscreen = onToggleBoxFullscreen,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                if (isAiPanelActive && !uiState.isAiFullscreen) {
                    ZenAiSidePanelContent(
                        activeProviderId = uiState.activeAiProviderId,
                        isLiquidGlass = isLiquidGlass,
                        onSelectProvider = onSelectAiProvider,
                        onOpenInNewTab = onOpenInNewTab,
                        onClose = onCloseAiSidePanel,
                        isFullscreenExpanded = false,
                        onToggleExpandFullscreen = onToggleAiFullscreen,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    )
                } else if (isAiPanelActive && uiState.isAiFullscreen) {
                    Spacer(modifier = Modifier.weight(1f))
                } else {
                // Backward & Forward Navigation Controls Row + Extensions button on the Side Panel (hidden in Minimal Side Panel mode)
                val showNavTools = sidebarCfg.showSidebarNavControls && enabledTools.contains(SidebarToolItem.NAV_CONTROLS)
                val showTopExtensionsTool = sidebarCfg.enabledTopToolbarTools.contains(TopToolbarToolItem.EXTENSIONS)
                val showTopEditTool = !sidebarCfg.hideEditPenIcon || sidebarCfg.enabledTopToolbarTools.contains(TopToolbarToolItem.EDIT_LAYOUT)
                if (!sidebarCfg.minimalSidePanel && (showNavTools || showTopExtensionsTool)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (showNavTools) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 4.dp)
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                sidebarCfg.enabledTopToolbarTools
                                    .filter { it != TopToolbarToolItem.EXTENSIONS && it != TopToolbarToolItem.EDIT_LAYOUT }
                                    .forEach { tool ->
                                    when (tool) {
                                        TopToolbarToolItem.BACK -> {
                                            var showBackHistoryMenu by remember { mutableStateOf(false) }
                                            var backHistoryItems by remember { mutableStateOf<List<com.example.data.HistoryNavEntry>>(emptyList()) }

                                            Box {
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier
                                                        .size(32.dp)
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .combinedClickable(
                                                            enabled = canGoBack,
                                                            onClick = onGoBack,
                                                            onLongClick = {
                                                                val items = onGetBackHistory()
                                                                if (items.isNotEmpty()) {
                                                                    backHistoryItems = items
                                                                    showBackHistoryMenu = true
                                                                }
                                                            }
                                                        )
                                                        .testTag("sidebar_nav_back_button")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                                        contentDescription = "Back (Hold for previous pages)",
                                                        tint = if (canGoBack) Color(0xFFF4F4F6) else Color(0xFF52525B),
                                                        modifier = Modifier.size(17.dp)
                                                    )
                                                }

                                                DropdownMenu(
                                                    expanded = showBackHistoryMenu,
                                                    onDismissRequest = { showBackHistoryMenu = false },
                                                    modifier = Modifier
                                                        .background(Color(0xFF18181B))
                                                        .testTag("back_history_dropdown_menu")
                                                ) {
                                                    Text(
                                                        text = "Previous Pages",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color(0xFFA1A1AA),
                                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                                    )
                                                    HorizontalDivider(color = Color(0xFF27272A))
                                                    backHistoryItems.forEach { entry ->
                                                        DropdownMenuItem(
                                                            text = {
                                                                Column(modifier = Modifier.padding(vertical = 2.dp)) {
                                                                    Text(
                                                                        text = entry.title,
                                                                        style = MaterialTheme.typography.bodyMedium,
                                                                        color = Color(0xFFF4F4F6),
                                                                        maxLines = 1,
                                                                        overflow = TextOverflow.Ellipsis
                                                                    )
                                                                    if (entry.url.isNotBlank()) {
                                                                        Text(
                                                                            text = entry.url,
                                                                            style = MaterialTheme.typography.bodySmall,
                                                                            color = Color(0xFF71717A),
                                                                            maxLines = 1,
                                                                            overflow = TextOverflow.Ellipsis
                                                                        )
                                                                    }
                                                                }
                                                            },
                                                            onClick = {
                                                                showBackHistoryMenu = false
                                                                onNavigateHistoryOffset(-entry.stepsBack)
                                                            },
                                                            modifier = Modifier.testTag("back_history_entry_${entry.stepsBack}")
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        TopToolbarToolItem.FORWARD -> {
                                            IconButton(
                                                onClick = onGoForward,
                                                enabled = canGoForward,
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .testTag("sidebar_nav_forward_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                                    contentDescription = "Forward",
                                                    tint = if (canGoForward) Color(0xFFF4F4F6) else Color(0xFF52525B),
                                                    modifier = Modifier.size(17.dp)
                                                )
                                            }
                                        }
                                        TopToolbarToolItem.RELOAD -> {
                                            IconButton(
                                                onClick = onReload,
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .testTag("sidebar_nav_reload_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Refresh,
                                                    contentDescription = "Reload",
                                                    tint = Color(0xFFD4D4D8),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        TopToolbarToolItem.HOME -> {
                                            IconButton(
                                                onClick = onGoHome,
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .testTag("sidebar_nav_home_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Home,
                                                    contentDescription = "Home Page",
                                                    tint = Color(0xFFD4D4D8),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        TopToolbarToolItem.AT_A_GLANCE -> {
                                            IconButton(
                                                onClick = onOpenGlance,
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .testTag("sidebar_nav_glance_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Visibility,
                                                    contentDescription = "At a Glance",
                                                    tint = Color(0xFF8AB4F8),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        TopToolbarToolItem.TRANSLATE -> {
                                            IconButton(
                                                onClick = onTranslatePage,
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .testTag("sidebar_nav_translate_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Translate,
                                                    contentDescription = "Translate",
                                                    tint = Color(0xFF34D399),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        TopToolbarToolItem.READER_MODE -> {
                                            IconButton(
                                                onClick = onToggleReaderMode,
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .testTag("sidebar_nav_reader_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.MenuBook,
                                                    contentDescription = "Reader Mode",
                                                    tint = if (uiState.isReaderModeEnabled) Color(0xFF8AB4F8) else Color(0xFFD4D4D8),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        TopToolbarToolItem.PRIVACY_SHIELD -> {
                                            IconButton(
                                                onClick = { onOpenSheet(ActiveModalSheet.PRIVACY_SHIELD) },
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .testTag("sidebar_nav_shield_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Shield,
                                                    contentDescription = "Privacy Shield",
                                                    tint = Color(0xFFD4D4D8),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        TopToolbarToolItem.DESKTOP_MODE -> {
                                            IconButton(
                                                onClick = onToggleDesktopMode,
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .testTag("sidebar_nav_desktop_mode_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.DesktopWindows,
                                                    contentDescription = "Desktop Site",
                                                    tint = if (uiState.isFocusedTabDesktopMode) Color(0xFF60A5FA) else Color(0xFFD4D4D8),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        else -> {}
                                    }
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            if (showTopExtensionsTool) {
                                IconButton(
                                    onClick = onOpenExtensions,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .testTag("sidebar_nav_extensions_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Extension,
                                        contentDescription = "Extensions",
                                        tint = Color(0xFFD4D4D8),
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                            if (showNavTools && showTopEditTool) {
                                IconButton(
                                    onClick = { onOpenSheet(ActiveModalSheet.SIDEBAR_LAYOUT_EDITOR) },
                                    modifier = Modifier
                                        .size(30.dp)
                                        .testTag("sidebar_edit_layout_top_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit Side Panel",
                                        tint = Color(0xFFA1A1AA),
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Single Toolbar search bar with top overhead space for the status bar & slim pill-rounded shape
                if (sidebarCfg.urlBarPosition == UrlBarPosition.SIDEBAR_ONLY &&
                    enabledTools.contains(SidebarToolItem.SEARCH_BAR)
                ) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF121216).copy(alpha = if (isLiquidGlass) 0.50f else 0.88f),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isLiquidGlass) Color.White.copy(alpha = 0.24f) else Color(0xFF27272A)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = Color(0xFFA1A1AA),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            androidx.compose.foundation.text.BasicTextField(
                                value = sidebarUrlQuery,
                                onValueChange = { sidebarUrlQuery = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodySmall.copy(
                                    color = Color(0xFFF4F4F6)
                                ),
                                cursorBrush = androidx.compose.ui.graphics.SolidColor(Color(0xFFF4F4F6)),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                                keyboardActions = KeyboardActions(
                                    onGo = {
                                        val target = sidebarUrlQuery.text
                                        sidebarUrlQuery = sidebarUrlQuery.copy(selection = TextRange.Zero)
                                        keyboardController?.hide()
                                        runCatching { focusManager.clearFocus(force = true) }
                                        onNavigateUrl(target)
                                    }
                                ),
                                decorationBox = { innerTextField ->
                                    Box(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        if (sidebarUrlQuery.text.isEmpty()) {
                                            val placeholderText = when {
                                                uiState.activeOneTimeSearchEngineLabel != null && uiState.isOneTimePrivateSearch ->
                                                    "Private search (${uiState.activeOneTimeSearchEngineLabel})..."
                                                uiState.activeOneTimeSearchEngineLabel != null ->
                                                    "Search ${uiState.activeOneTimeSearchEngineLabel}..."
                                                uiState.isOneTimePrivateSearch ->
                                                    "Private Search..."
                                                else -> "Search or enter URL..."
                                            }
                                            Text(
                                                text = placeholderText,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color(0xFF71717A),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        innerTextField()
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .focusRequester(sidebarSearchFocusRequester)
                                    .onFocusChanged { focusState ->
                                        val nowFocused = focusState.isFocused
                                        if (nowFocused && !isSidebarUrlFocused && sidebarUrlQuery.text.isNotEmpty()) {
                                            sidebarUrlQuery = sidebarUrlQuery.copy(
                                                selection = TextRange(0, sidebarUrlQuery.text.length)
                                            )
                                            sidebarUrlSelectAllPulse++
                                        } else if (!nowFocused && sidebarUrlQuery.selection != TextRange.Zero) {
                                            sidebarUrlQuery = sidebarUrlQuery.copy(
                                                selection = TextRange.Zero
                                            )
                                        }
                                        isSidebarUrlFocused = nowFocused
                                    }
                                    .testTag("sidebar_url_input")
                            )
                            if (sidebarUrlQuery.text.isNotEmpty()) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear search",
                                    tint = Color(0xFF71717A),
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clickable { sidebarUrlQuery = TextFieldValue("") }
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                } else {
                    Spacer(modifier = Modifier.height(2.dp))
                }

                // Split Screen Tab Selection Banner when Split View is triggered
                AnimatedVisibility(visible = uiState.isSelectingSplitTabs) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF18181D),
                        border = BorderStroke(1.dp, Color(0xFF71717A)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .testTag("split_selection_banner")
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Split View (${uiState.selectedSplitTabIds.size}/2 selected)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFFF4F4F6),
                                    fontWeight = FontWeight.SemiBold
                                )
                                IconButton(
                                    onClick = onCancelSplitSelection,
                                    modifier = Modifier.size(22.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Cancel Split Selection",
                                        tint = Color(0xFFA1A1AA),
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Tap a 2nd tab to open both in Split View, or split the selected tab with the Homepage.",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFA1A1AA)
                            )
                            Button(
                                onClick = onConfirmSplitWithHomepage,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFF4F4F6),
                                    contentColor = Color(0xFF000000)
                                ),
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(32.dp)
                                    .testTag("split_with_homepage_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Splitscreen,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Split Selected Tab + Homepage",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                // Scrollable Top & Middle Area: Ordered dynamically by sidebarCfg.sectionOrder
                // Supports long-pressing any empty area to show "Edit Side Panel"
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .combinedClickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                            onLongClick = { showEmptyAreaEditMenu = true }
                        ),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    sidebarCfg.sectionOrder.forEach { section ->
                        when (section) {
                            SidebarSectionType.ESSENTIALS -> {
                                if (sidebarCfg.showEssentialGrid) {
                                    item(key = "section_essentials") {
                                        EssentialTabsGridSection(
                                            essentialTabs = uiState.essentialTabs,
                                            activeTabId = uiState.focusedTab?.id,
                                            columnsPerRow = sidebarCfg.essentialColumnsCount,
                                            maxVisibleRows = sidebarCfg.essentialMaxVisibleRows,
                                            isLiquidGlass = isLiquidGlass,
                                            workspaces = uiState.workspaces,
                                            onSelectTab = onSelectTab,
                                            onOpenEssentialsManager = { onOpenSheet(ActiveModalSheet.ESSENTIALS_MANAGER) },
                                            onUnloadTab = onUnloadTab,
                                            onCloseTab = onCloseTab,
                                            onTogglePinTab = onTogglePinTab,
                                            onToggleBookmarkTab = onToggleBookmarkTab,
                                            onToggleEssentialTab = onToggleEssentialTab,
                                            onDuplicateTab = onDuplicateTab,
                                            onMoveTabToWorkspace = onMoveTabToWorkspace,
                                            onSaveTabOffline = onSaveTabOffline
                                        )
                                    }
                                }
                            }

                            SidebarSectionType.PINNED -> {
                                if (sidebarCfg.showPinnedTabs && uiState.currentWorkspacePinnedTabs.isNotEmpty()) {
                                    item(key = "section_pinned_header") {
                                        SidebarSectionDivider(label = "Pinned")
                                    }
                                    itemsIndexed(
                                        items = uiState.currentWorkspacePinnedTabs,
                                        key = { _, it -> "pin_${it.id}" }
                                    ) { index, tab ->
                                        val isBeingDragged = draggingTabId == tab.id && draggingIsPinnedSection
                                        val isHoverMergeTarget = hoveredMergeTargetTabId == tab.id
                                        val splitSelectionOrder = uiState.selectedSplitTabIds.indexOf(tab.id)

                                        SwipeableVerticalTabRow(
                                            tab = tab,
                                            isSelected = tab.id == uiState.activeTabId || tab.id == uiState.secondarySplitTabId,
                                            isSplitSecondary = tab.id == uiState.secondarySplitTabId && uiState.isSplitViewEnabled,
                                            splitSelectionBadge = if (uiState.isSelectingSplitTabs && splitSelectionOrder >= 0) splitSelectionOrder + 1 else null,
                                            isBeingDragged = isBeingDragged,
                                            dragOffsetY = if (isBeingDragged) dragAccumulatedY else 0f,
                                            isHoverMergeTarget = isHoverMergeTarget,
                                            isLiquidGlass = isLiquidGlass,
                                            showFaviconBadge = sidebarCfg.showTabFaviconBadges,
                                            swipeRightAction = sidebarCfg.tabSwipeRightAction,
                                            swipeLeftAction = sidebarCfg.tabSwipeLeftAction,
                                            workspaces = uiState.workspaces,
                                            onSelect = { onSelectTab(tab.id) },
                                            onSwipeRight = { onTabSwipeGesture(tab, true) },
                                            onSwipeLeft = { onTabSwipeGesture(tab, false) },
                                            onUnload = { onUnloadTab(tab) },
                                            onClose = { onCloseTab(tab.id) },
                                            onDuplicate = { onDuplicateTab(tab) },
                                            onTogglePin = { onTogglePinTab(tab) },
                                            onToggleBookmark = { onToggleBookmarkTab(tab) },
                                            onToggleEssential = { onToggleEssentialTab(tab) },
                                            onMoveToWorkspace = { targetWsId -> onMoveTabToWorkspace(tab, targetWsId) },
                                            onSaveOffline = { onSaveTabOffline(tab) },
                                            onStartDrag = {
                                                draggingTabId = tab.id
                                                draggingTabStartIndex = index
                                                draggingIsPinnedSection = true
                                                dragAccumulatedY = 0f
                                                hoveredMergeTargetTabId = null
                                                hoveredReorderTargetIndex = null
                                            },
                                            onDragDeltaY = { dy ->
                                                dragAccumulatedY += dy
                                                val list = uiState.currentWorkspacePinnedTabs
                                                val rawOffsetRows = dragAccumulatedY / rowHeightPx
                                                val targetIdx = (draggingTabStartIndex + rawOffsetRows.roundToInt())
                                                    .coerceIn(0, list.lastIndex)
                                                val fractionalPart = abs(rawOffsetRows - rawOffsetRows.roundToInt())
                                                if (targetIdx != draggingTabStartIndex) {
                                                    if (fractionalPart < 0.34f) {
                                                        hoveredMergeTargetTabId = list[targetIdx].id
                                                        hoveredReorderTargetIndex = null
                                                    } else {
                                                        hoveredMergeTargetTabId = null
                                                        hoveredReorderTargetIndex = targetIdx
                                                    }
                                                } else {
                                                    hoveredMergeTargetTabId = null
                                                    hoveredReorderTargetIndex = null
                                                }
                                            },
                                            onEndDrag = {
                                                val draggedId = draggingTabId
                                                val mergeTarget = hoveredMergeTargetTabId
                                                val reorderIdx = hoveredReorderTargetIndex
                                                val fallbackIdx = (draggingTabStartIndex + (dragAccumulatedY / rowHeightPx).roundToInt())
                                                    .coerceIn(0, uiState.currentWorkspacePinnedTabs.lastIndex)
                                                draggingTabId = null
                                                dragAccumulatedY = 0f
                                                hoveredMergeTargetTabId = null
                                                hoveredReorderTargetIndex = null

                                                if (draggedId != null) {
                                                    if (mergeTarget != null && mergeTarget != draggedId) {
                                                        onMergeTabsIntoSplitView(draggedId, mergeTarget)
                                                    } else if (reorderIdx != null && reorderIdx != draggingTabStartIndex) {
                                                        onReorderTabs(draggedId, reorderIdx, true)
                                                    } else if (fallbackIdx != draggingTabStartIndex) {
                                                        onReorderTabs(draggedId, fallbackIdx, true)
                                                    }
                                                }
                                            }
                                        )
                                    }
                                }
                            }

                            SidebarSectionType.OPEN_TABS -> {
                                if (enabledTools.contains(SidebarToolItem.NEW_TAB_BUTTON)) {
                                    item(key = "section_open_header") {
                                        NewTabSwipeableRow(
                                            openTabsCount = uiState.currentWorkspaceOpenTabs.size,
                                            showClearButton = enabledTools.contains(SidebarToolItem.CLEAR_TABS),
                                            isLiquidGlass = isLiquidGlass,
                                            onCreateNewTab = onCreateNewTab,
                                            onSwipeLeft = { onNewTabSwipeGesture(true) },
                                            onSwipeRight = { onNewTabSwipeGesture(false) },
                                            onClearUnpinnedTabs = onClearUnpinnedTabs
                                        )
                                    }
                                }

                                val openTabs = uiState.currentWorkspaceOpenTabs
                                val openFolderGroups = openTabs
                                    .filter { it.folderName.isNotBlank() }
                                    .groupBy { it.folderName.trim() }
                                    .toSortedMap(String.CASE_INSENSITIVE_ORDER)
                                val unfolderedOpenTabs = openTabs.filter { it.folderName.isBlank() }

                                fun makeTabDragHandlers(tab: TabEntity, indexInOpenTabs: Int) = Triple(
                                    {
                                        draggingTabId = tab.id
                                        draggingTabStartIndex = indexInOpenTabs
                                        draggingIsPinnedSection = false
                                        dragAccumulatedY = 0f
                                        hoveredMergeTargetTabId = null
                                        hoveredReorderTargetIndex = null
                                    },
                                    { dy: Float ->
                                        dragAccumulatedY += dy
                                        val list = uiState.currentWorkspaceOpenTabs
                                        val rawOffsetRows = dragAccumulatedY / rowHeightPx
                                        val targetIdx = (draggingTabStartIndex + rawOffsetRows.roundToInt())
                                            .coerceIn(0, list.lastIndex.coerceAtLeast(0))
                                        val fractionalPart = abs(rawOffsetRows - rawOffsetRows.roundToInt())
                                        if (targetIdx != draggingTabStartIndex && list.isNotEmpty()) {
                                            if (fractionalPart < 0.34f) {
                                                hoveredMergeTargetTabId = list[targetIdx].id
                                                hoveredReorderTargetIndex = null
                                            } else {
                                                hoveredMergeTargetTabId = null
                                                hoveredReorderTargetIndex = targetIdx
                                            }
                                        } else {
                                            hoveredMergeTargetTabId = null
                                            hoveredReorderTargetIndex = null
                                        }
                                    },
                                    {
                                        val draggedId = draggingTabId
                                        val mergeTarget = hoveredMergeTargetTabId
                                        val reorderIdx = hoveredReorderTargetIndex
                                        val fallbackIdx = (draggingTabStartIndex + (dragAccumulatedY / rowHeightPx).roundToInt())
                                            .coerceIn(0, uiState.currentWorkspaceOpenTabs.lastIndex.coerceAtLeast(0))
                                        draggingTabId = null
                                        dragAccumulatedY = 0f
                                        hoveredMergeTargetTabId = null
                                        hoveredReorderTargetIndex = null

                                        if (draggedId != null) {
                                            if (mergeTarget != null && mergeTarget != draggedId) {
                                                onMergeTabsIntoSplitView(draggedId, mergeTarget)
                                            } else if (reorderIdx != null && reorderIdx != draggingTabStartIndex) {
                                                onReorderTabs(draggedId, reorderIdx, false)
                                            } else if (fallbackIdx != draggingTabStartIndex) {
                                                onReorderTabs(draggedId, fallbackIdx, false)
                                            }
                                        }
                                    }
                                )

                                openFolderGroups.forEach { (folderTitle, groupTabs) ->
                                    val isExpanded = expandedTabFolders[folderTitle] ?: true
                                    item(key = "tab_folder_hdr_$folderTitle") {
                                        Surface(
                                            onClick = { expandedTabFolders[folderTitle] = !isExpanded },
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isLiquidGlass) Color.White.copy(alpha = 0.08f) else Color(0xFF1A1A20),
                                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 2.dp)
                                                .testTag("tab_folder_header_$folderTitle")
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 8.dp, vertical = 7.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = if (isExpanded) Icons.Default.FolderOpen else Icons.Default.Folder,
                                                    contentDescription = null,
                                                    tint = Color(0xFF93C5FD),
                                                    modifier = Modifier.size(15.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "$folderTitle (${groupTabs.size})",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = Color(0xFFF4F4F6),
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Icon(
                                                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                                    contentDescription = if (isExpanded) "Collapse folder" else "Expand folder",
                                                    tint = Color(0xFFA1A1AA),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                    if (isExpanded) {
                                        itemsIndexed(
                                            items = groupTabs,
                                            key = { _, it -> "open_folder_${folderTitle}_${it.id}" }
                                        ) { _, tab ->
                                            val index = openTabs.indexOfFirst { it.id == tab.id }.coerceAtLeast(0)
                                            val isBeingDragged = draggingTabId == tab.id && !draggingIsPinnedSection
                                            val isHoverMergeTarget = hoveredMergeTargetTabId == tab.id
                                            val splitSelectionOrder = uiState.selectedSplitTabIds.indexOf(tab.id)
                                            val (startDrag, deltaY, endDrag) = makeTabDragHandlers(tab, index)

                                            Box(modifier = Modifier.padding(start = 10.dp)) {
                                                SwipeableVerticalTabRow(
                                                    tab = tab,
                                                    isSelected = tab.id == uiState.activeTabId || tab.id == uiState.secondarySplitTabId,
                                                    isSplitSecondary = tab.id == uiState.secondarySplitTabId && uiState.isSplitViewEnabled,
                                                    splitSelectionBadge = if (uiState.isSelectingSplitTabs && splitSelectionOrder >= 0) splitSelectionOrder + 1 else null,
                                                    isBeingDragged = isBeingDragged,
                                                    dragOffsetY = if (isBeingDragged) dragAccumulatedY else 0f,
                                                    isHoverMergeTarget = isHoverMergeTarget,
                                                    isLiquidGlass = isLiquidGlass,
                                                    showFaviconBadge = sidebarCfg.showTabFaviconBadges,
                                                    swipeRightAction = sidebarCfg.tabSwipeRightAction,
                                                    swipeLeftAction = sidebarCfg.tabSwipeLeftAction,
                                                    workspaces = uiState.workspaces,
                                                    onSelect = { onSelectTab(tab.id) },
                                                    onSwipeRight = { onTabSwipeGesture(tab, true) },
                                                    onSwipeLeft = { onTabSwipeGesture(tab, false) },
                                                    onUnload = { onUnloadTab(tab) },
                                                    onClose = { onCloseTab(tab.id) },
                                                    onDuplicate = { onDuplicateTab(tab) },
                                                    onTogglePin = { onTogglePinTab(tab) },
                                                    onToggleBookmark = { onToggleBookmarkTab(tab) },
                                                    onToggleEssential = { onToggleEssentialTab(tab) },
                                                    onMoveToWorkspace = { targetWsId -> onMoveTabToWorkspace(tab, targetWsId) },
                                                    onSaveOffline = { onSaveTabOffline(tab) },
                                                    onSetFolder = { folderDialogTargetTab = tab },
                                                    onStartDrag = startDrag,
                                                    onDragDeltaY = deltaY,
                                                    onEndDrag = endDrag
                                                )
                                            }
                                        }
                                    }
                                }

                                itemsIndexed(
                                    items = unfolderedOpenTabs,
                                    key = { _, it -> "open_${it.id}" }
                                ) { _, tab ->
                                    val index = openTabs.indexOfFirst { it.id == tab.id }.coerceAtLeast(0)
                                    val isBeingDragged = draggingTabId == tab.id && !draggingIsPinnedSection
                                    val isHoverMergeTarget = hoveredMergeTargetTabId == tab.id
                                    val splitSelectionOrder = uiState.selectedSplitTabIds.indexOf(tab.id)
                                    val (startDrag, deltaY, endDrag) = makeTabDragHandlers(tab, index)

                                    SwipeableVerticalTabRow(
                                        tab = tab,
                                        isSelected = tab.id == uiState.activeTabId || tab.id == uiState.secondarySplitTabId,
                                        isSplitSecondary = tab.id == uiState.secondarySplitTabId && uiState.isSplitViewEnabled,
                                        splitSelectionBadge = if (uiState.isSelectingSplitTabs && splitSelectionOrder >= 0) splitSelectionOrder + 1 else null,
                                        isBeingDragged = isBeingDragged,
                                        dragOffsetY = if (isBeingDragged) dragAccumulatedY else 0f,
                                        isHoverMergeTarget = isHoverMergeTarget,
                                        isLiquidGlass = isLiquidGlass,
                                        showFaviconBadge = sidebarCfg.showTabFaviconBadges,
                                        swipeRightAction = sidebarCfg.tabSwipeRightAction,
                                        swipeLeftAction = sidebarCfg.tabSwipeLeftAction,
                                        workspaces = uiState.workspaces,
                                        onSelect = { onSelectTab(tab.id) },
                                        onSwipeRight = { onTabSwipeGesture(tab, true) },
                                        onSwipeLeft = { onTabSwipeGesture(tab, false) },
                                        onUnload = { onUnloadTab(tab) },
                                        onClose = { onCloseTab(tab.id) },
                                        onDuplicate = { onDuplicateTab(tab) },
                                        onTogglePin = { onTogglePinTab(tab) },
                                        onToggleBookmark = { onToggleBookmarkTab(tab) },
                                        onToggleEssential = { onToggleEssentialTab(tab) },
                                        onMoveToWorkspace = { targetWsId -> onMoveTabToWorkspace(tab, targetWsId) },
                                        onSaveOffline = { onSaveTabOffline(tab) },
                                        onSetFolder = { folderDialogTargetTab = tab },
                                        onStartDrag = startDrag,
                                        onDragDeltaY = deltaY,
                                        onEndDrag = endDrag
                                    )
                                }
                            }

                            SidebarSectionType.QUICK_TOOLS,
                            SidebarSectionType.WORKSPACES -> {
                                // Rendered in the bottom footer dock
                            }
                        }
                    }

                    // Dedicated empty-space target inside the scrollable list so long-pressing below tabs always opens the Edit Side Panel menu
                    item(key = "empty_space_long_press_target") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .combinedClickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = {},
                                    onLongClick = { showEmptyAreaEditMenu = true }
                                )
                                .testTag("sidebar_empty_space_area")
                        )
                    }
                }
                }

                // Bottom Area:
                // - Media Bar (when media is playing, displayed right above the Split/Shield/Compact/Extensions bottom toolbar)
                // - Bottom Toolbar (customizable tools)
                // - Workspaces Dock + optional AI button next to shrunk Space Switcher
                SidebarBottomFooterBar(
                    workspaces = uiState.workspaces,
                    activeWorkspaceId = uiState.activeWorkspaceId,
                    mediaPlaybackState = uiState.mediaPlaybackState,
                    enabledTools = enabledTools,
                    isMinimalMode = sidebarCfg.minimalSidePanel,
                    showQuickToolsSection = sidebarCfg.sectionOrder.contains(SidebarSectionType.QUICK_TOOLS),
                    showWorkspacesSection = sidebarCfg.sectionOrder.contains(SidebarSectionType.WORKSPACES),
                    isSplitView = uiState.isSplitViewEnabled || uiState.isSelectingSplitTabs,
                    isReaderMode = uiState.isReaderModeEnabled,
                    isLiquidGlass = isLiquidGlass,
                    enabledExtensionsCount = uiState.firefoxExtensions.count { it.isInstalled && it.isEnabled },
                    showAiButton = enabledTools.contains(SidebarToolItem.AI_SIDE_PANEL),
                    isAiPanelOpen = isAiPanelActive,
                    onToggleAiPanel = onToggleAiSidePanel,
                    onSelectWorkspace = onSelectWorkspace,
                    onManageWorkspaces = { onOpenSheet(ActiveModalSheet.WORKSPACE_EDITOR) },
                    onToggleSplit = onToggleSplitView,
                    onOpenPrivacy = { onOpenSheet(ActiveModalSheet.PRIVACY_SHIELD) },
                    onToggleReader = onToggleReaderMode,
                    isDesktopMode = uiState.isFocusedTabDesktopMode,
                    onToggleDesktopMode = onToggleDesktopMode,
                    onOpenExtensions = onOpenExtensions,
                    onOpenMediaCapture = { onOpenSheet(ActiveModalSheet.MEDIA_CAPTURE) },
                    onToggleBoxMode = onToggleBoxMode,
                    isBoxModeActive = uiState.isSidebarBoxMode,
                    onOpenStudio = { onOpenSheet(ActiveModalSheet.SIDEBAR_STUDIO) },
                    onToggleMediaPlayPause = onToggleMediaPlayPause,
                    onToggleMediaMute = onToggleMediaMute,
                    onSeekMediaBy = onSeekMediaBy,
                    onSelectMediaTab = {
                        if (uiState.mediaPlaybackState.tabId.isNotBlank()) {
                            onSelectTab(uiState.mediaPlaybackState.tabId)
                        }
                    },
                    onOpenMediaInGlance = onOpenMediaInGlance,
                    onDismissMediaBar = onDismissMediaBar
                )
                }
            }
            }
        }
    }

    folderDialogTargetTab?.let { targetTab ->
        val existingFolders = remember(uiState.allTabs, targetTab.workspaceId) {
            uiState.allTabs
                .filter { it.workspaceId == targetTab.workspaceId && it.folderName.isNotBlank() }
                .map { it.folderName.trim() }
                .distinct()
                .sorted()
        }
        var folderInput by remember(targetTab.id) { mutableStateOf(targetTab.folderName) }
        AlertDialog(
            onDismissRequest = { folderDialogTargetTab = null },
            containerColor = Color(0xFF16161C),
            title = { Text("Tab Folder", color = Color(0xFFF4F4F6)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = folderInput,
                        onValueChange = { folderInput = it },
                        label = { Text("Folder name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tab_folder_name_input")
                    )
                    if (existingFolders.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            existingFolders.forEach { existing ->
                                FilterChip(
                                    selected = folderInput.equals(existing, ignoreCase = true),
                                    onClick = { folderInput = existing },
                                    label = { Text(existing) }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSetTabFolder(targetTab, folderInput.trim())
                        folderDialogTargetTab = null
                    },
                    modifier = Modifier.testTag("tab_folder_save_button")
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (targetTab.folderName.isNotBlank()) {
                        TextButton(
                            onClick = {
                                onSetTabFolder(targetTab, "")
                                folderDialogTargetTab = null
                            }
                        ) {
                            Text("Remove", color = Color(0xFFF87171))
                        }
                    }
                    TextButton(onClick = { folderDialogTargetTab = null }) {
                        Text("Cancel", color = Color(0xFFA1A1AA))
                    }
                }
            }
        )
    }
}

@Composable
private fun SidebarSectionDivider(label: String) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = Color(0xFFA1A1AA),
        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun EssentialTabsGridSection(
    essentialTabs: List<TabEntity>,
    activeTabId: String?,
    columnsPerRow: Int,
    maxVisibleRows: Int,
    isLiquidGlass: Boolean,
    workspaces: List<WorkspaceEntity>,
    onSelectTab: (String) -> Unit,
    onOpenEssentialsManager: () -> Unit,
    onUnloadTab: (TabEntity) -> Unit,
    onCloseTab: (String) -> Unit,
    onTogglePinTab: (TabEntity) -> Unit,
    onToggleBookmarkTab: (TabEntity) -> Unit,
    onToggleEssentialTab: (TabEntity) -> Unit,
    onDuplicateTab: (TabEntity) -> Unit = {},
    onMoveTabToWorkspace: (TabEntity, String) -> Unit,
    onSaveTabOffline: (TabEntity) -> Unit = {}
) {
    if (essentialTabs.isEmpty()) return

    val safeColumns = columnsPerRow.coerceIn(2, 6)
    val safeMaxRows = maxVisibleRows.coerceIn(0, 4)
    val tileEntries: List<TabEntity?> = essentialTabs + null
    val rows = tileEntries.chunked(safeColumns)
    val tileHeight = 40.dp
    val rowSpacing = 6.dp
    val isScrollableCapped = safeMaxRows > 0 && rows.size > safeMaxRows
    val cappedHeight = tileHeight * safeMaxRows + rowSpacing * (safeMaxRows - 1).coerceAtLeast(0)
    val gridScrollState = rememberScrollState()
    val iconSize = if (safeColumns >= 5) 18.dp else 20.dp

    @Composable
    fun renderGridRows(modifier: Modifier = Modifier) {
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(rowSpacing)
        ) {
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (colIdx in 0 until safeColumns) {
                        val tab = rowItems.getOrNull(colIdx)
                        when {
                            tab != null -> {
                                var showContextMenu by remember { mutableStateOf(false) }
                                val isSelected = tab.id == activeTabId

                                Box(modifier = Modifier.weight(1f)) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = when {
                                            isSelected && isLiquidGlass -> Color.White.copy(alpha = 0.22f)
                                            isSelected -> Color(0xFF27272B)
                                            isLiquidGlass -> Color.White.copy(alpha = 0.08f)
                                            else -> Color(0xFF141417)
                                        },
                                        border = BorderStroke(
                                            width = 1.dp,
                                            color = when {
                                                isSelected && isLiquidGlass -> Color.White.copy(alpha = 0.55f)
                                                isSelected -> Color(0xFF52525B)
                                                isLiquidGlass -> Color.White.copy(alpha = 0.22f)
                                                else -> Color(0xFF222226)
                                            }
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(tileHeight)
                                            .clip(RoundedCornerShape(10.dp))
                                            .combinedClickable(
                                                onClick = { onSelectTab(tab.id) },
                                                onLongClick = { showContextMenu = true }
                                            )
                                            .alpha(if (tab.isUnloaded) 0.5f else 1f)
                                            .testTag("essential_tab_${tab.id}")
                                    ) {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            ZenTabFaviconIcon(
                                                url = tab.url,
                                                contentDescription = tab.title.ifBlank { tab.url },
                                                isPrivate = tab.isPrivate,
                                                size = iconSize,
                                                tint = if (isSelected) Color(0xFFF4F4F6) else Color(0xFFD4D4D8),
                                                shape = RoundedCornerShape(5.dp)
                                            )
                                        }
                                    }

                                    TabContextMenu(
                                        expanded = showContextMenu,
                                        tab = tab,
                                        workspaces = workspaces,
                                        onDismiss = { showContextMenu = false },
                                        onUnload = { onUnloadTab(tab) },
                                        onClose = { onCloseTab(tab.id) },
                                        onDuplicate = { onDuplicateTab(tab) },
                                        onToggleBookmark = { onToggleBookmarkTab(tab) },
                                        onToggleEssential = { onToggleEssentialTab(tab) },
                                        onTogglePin = { onTogglePinTab(tab) },
                                        onMoveToWorkspace = { wsId -> onMoveTabToWorkspace(tab, wsId) },
                                        onSaveOffline = { onSaveTabOffline(tab) }
                                    )
                                }
                            }
                            colIdx < rowItems.size -> {
                                Surface(
                                    onClick = onOpenEssentialsManager,
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isLiquidGlass) Color.White.copy(alpha = 0.06f) else Color(0xFF101013),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isLiquidGlass) Color.White.copy(alpha = 0.20f) else Color(0xFF222226)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(tileHeight)
                                        .testTag("add_essential_tile_button")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = "Add Essential Site",
                                            tint = Color(0xFFA1A1AA),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                            else -> {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }

    if (isScrollableCapped) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(cappedHeight)
                .testTag("essentials_scrollable_grid")
        ) {
            renderGridRows(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(gridScrollState)
                    .padding(end = 6.dp)
            )
            if (gridScrollState.maxValue > 0) {
                Canvas(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .width(2.5.dp)
                        .fillMaxHeight()
                        .padding(vertical = 2.dp)
                ) {
                    val totalH = size.height
                    val thumbH = (totalH * (safeMaxRows.toFloat() / rows.size.toFloat())).coerceAtLeast(14.dp.toPx())
                    val maxOffset = (totalH - thumbH).coerceAtLeast(0f)
                    val fraction = (gridScrollState.value.toFloat() / gridScrollState.maxValue.toFloat()).coerceIn(0f, 1f)
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.12f),
                        size = size,
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.48f),
                        topLeft = Offset(0f, maxOffset * fraction),
                        size = Size(size.width, thumbH),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }
            }
        }
    } else {
        renderGridRows(modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun NewTabSwipeableRow(
    openTabsCount: Int,
    showClearButton: Boolean,
    isLiquidGlass: Boolean,
    onCreateNewTab: () -> Unit,
    onSwipeLeft: () -> Unit,
    onSwipeRight: () -> Unit,
    onClearUnpinnedTabs: () -> Unit
) {
    var dragOffsetX by remember { mutableFloatStateOf(0f) }
    val animatedOffset by animateFloatAsState(targetValue = dragOffsetX, label = "new_tab_swipe")

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        HorizontalDivider(
            color = if (isLiquidGlass) Color.White.copy(alpha = 0.16f) else Color(0xFF222226),
            thickness = 1.dp,
            modifier = Modifier.padding(vertical = 2.dp)
        )
        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (isLiquidGlass) Color.White.copy(alpha = 0.10f) else Color(0xFF141417),
                border = BorderStroke(
                    1.dp,
                    if (isLiquidGlass) Color.White.copy(alpha = 0.25f) else Color(0xFF222226)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .offset { IntOffset(animatedOffset.roundToInt(), 0) }
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onCreateNewTab)
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                if (dragOffsetX < -75f) {
                                    onSwipeLeft()
                                } else if (dragOffsetX > 75f) {
                                    onSwipeRight()
                                }
                                dragOffsetX = 0f
                            },
                            onDragCancel = { dragOffsetX = 0f },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                dragOffsetX = (dragOffsetX + dragAmount).coerceIn(-140f, 140f)
                            }
                        )
                    }
                    .testTag("sidebar_new_tab_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "New Tab",
                            tint = Color(0xFFF4F4F6),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "New Tab",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFF4F4F6)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ShadeGlassIcon(
                            tint = Color(0xFFA1A1AA),
                            size = 13.dp
                        )
                        if (openTabsCount > 1 && showClearButton) {
                            IconButton(
                                onClick = onClearUnpinnedTabs,
                                modifier = Modifier
                                    .size(24.dp)
                                    .testTag("clear_unpinned_tabs_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteSweep,
                                    contentDescription = "Clear tabs",
                                    tint = Color(0xFFA1A1AA),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SwipeableVerticalTabRow(
    tab: TabEntity,
    isSelected: Boolean,
    isSplitSecondary: Boolean,
    splitSelectionBadge: Int?,
    isBeingDragged: Boolean,
    dragOffsetY: Float,
    isHoverMergeTarget: Boolean,
    isLiquidGlass: Boolean,
    showFaviconBadge: Boolean,
    swipeRightAction: TabSwipeAction,
    swipeLeftAction: TabSwipeAction,
    workspaces: List<WorkspaceEntity>,
    onSelect: () -> Unit,
    onSwipeRight: () -> Unit,
    onSwipeLeft: () -> Unit,
    onUnload: () -> Unit,
    onClose: () -> Unit,
    onDuplicate: () -> Unit = {},
    onTogglePin: () -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleEssential: () -> Unit,
    onMoveToWorkspace: (String) -> Unit,
    onSaveOffline: () -> Unit = {},
    onSetFolder: () -> Unit = {},
    onStartDrag: () -> Unit,
    onDragDeltaY: (Float) -> Unit,
    onEndDrag: () -> Unit
) {
    val host = ZenPrivacyEngine.extractHostDisplay(tab.url)
    var dragOffsetX by remember { mutableFloatStateOf(0f) }
    val animatedOffsetX by animateFloatAsState(targetValue = dragOffsetX, label = "tab_swipe")
    var showContextMenu by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .zIndex(if (isBeingDragged) 10f else 0f)
    ) {
        if (abs(animatedOffsetX) > 12f) {
            val isRight = animatedOffsetX > 0f
            val rawAction = if (isRight) swipeRightAction else swipeLeftAction
            val effectiveAction = if (tab.isPinned && rawAction == TabSwipeAction.CLOSE) {
                TabSwipeAction.UNLOAD
            } else {
                rawAction
            }
            val actionLabel = effectiveAction.label
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF1C1C20))
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (isRight) Arrangement.Start else Arrangement.End
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFA1A1AA)
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(8.dp),
            color = when {
                isHoverMergeTarget -> Color(0xFF27272A)
                isBeingDragged -> Color(0xFF2E2E34)
                splitSelectionBadge != null -> Color(0xFF27272B)
                isSelected && isLiquidGlass -> Color.White.copy(alpha = 0.18f)
                isSelected -> Color(0xFF222226)
                else -> Color.Transparent
            },
            border = when {
                isHoverMergeTarget -> BorderStroke(1.5.dp, Color(0xFFF4F4F6))
                isBeingDragged -> BorderStroke(1.dp, Color(0xFFA1A1AA))
                splitSelectionBadge != null -> BorderStroke(1.dp, Color(0xFFF4F4F6))
                isSplitSecondary -> BorderStroke(1.dp, Color(0xFF71717A))
                isSelected && isLiquidGlass -> BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
                else -> null
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .offset {
                    IntOffset(
                        x = animatedOffsetX.roundToInt(),
                        y = dragOffsetY.roundToInt()
                    )
                }
                .clip(RoundedCornerShape(8.dp))
                .combinedClickable(
                    onClick = onSelect,
                    onLongClick = { showContextMenu = true }
                )
                .pointerInput(tab.id, swipeRightAction, swipeLeftAction) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (dragOffsetX > 80f) {
                                onSwipeRight()
                            } else if (dragOffsetX < -80f) {
                                onSwipeLeft()
                            }
                            dragOffsetX = 0f
                        },
                        onDragCancel = { dragOffsetX = 0f },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            dragOffsetX = (dragOffsetX + dragAmount).coerceIn(-160f, 160f)
                        }
                    )
                }
                .alpha(if (tab.isUnloaded) 0.48f else 1f)
                .testTag("vertical_tab_${tab.id}")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showFaviconBadge) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                when {
                                    isSelected && isLiquidGlass -> Color.White.copy(alpha = 0.25f)
                                    isSelected -> Color(0xFF3F3F46)
                                    isLiquidGlass -> Color.White.copy(alpha = 0.12f)
                                    else -> Color(0xFF18181C)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (splitSelectionBadge != null) {
                            Text(
                                text = splitSelectionBadge.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFF4F4F6),
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            ZenTabFaviconIcon(
                                url = tab.url,
                                contentDescription = null,
                                isPrivate = tab.isPrivate,
                                size = 16.dp,
                                tint = Color(0xFFD4D4D8),
                                shape = RoundedCornerShape(4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                } else if (tab.isPrivate) {
                    ShadeGlassIcon(tint = Color(0xFFF4F4F6), size = 14.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                }

                Text(
                    text = if (isHoverMergeTarget) "Drop to Split with ${tab.title.ifBlank { host }}" else tab.title.ifBlank { host },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isSelected || isHoverMergeTarget) FontWeight.Medium else FontWeight.Normal,
                    color = if (isSelected || isHoverMergeTarget) Color(0xFFF4F4F6) else Color(0xFFD4D4D8),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                if (tab.isUnloaded && !isHoverMergeTarget) {
                    Text(
                        text = "zzz",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFA1A1AA),
                        modifier = Modifier.padding(end = 4.dp)
                    )
                }

                // Hold-and-drag grip handle: hold and drag vertically to reorder tabs or drop directly over another tab to open Split View
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .pointerInput(tab.id) {
                            detectDragGesturesAfterLongPress(
                                onDragStart = { onStartDrag() },
                                onDragEnd = { onEndDrag() },
                                onDragCancel = { onEndDrag() },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    onDragDeltaY(dragAmount.y)
                                }
                            )
                        }
                        .testTag("tab_drag_handle_${tab.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isHoverMergeTarget) Icons.Default.Splitscreen else Icons.Default.DragIndicator,
                        contentDescription = "Hold and drag to move tab or drop over another tab to Split View",
                        tint = if (isBeingDragged || isHoverMergeTarget) Color(0xFFF4F4F6) else Color(0xFF71717A),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }

        TabContextMenu(
            expanded = showContextMenu,
            tab = tab,
            workspaces = workspaces,
            onDismiss = { showContextMenu = false },
            onUnload = onUnload,
            onClose = onClose,
            onDuplicate = onDuplicate,
            onToggleBookmark = onToggleBookmark,
            onToggleEssential = onToggleEssential,
            onTogglePin = onTogglePin,
            onMoveToWorkspace = onMoveToWorkspace,
            onSaveOffline = onSaveOffline,
            onSetFolder = onSetFolder
        )
    }
}

@Composable
private fun TabContextMenu(
    expanded: Boolean,
    tab: TabEntity,
    workspaces: List<WorkspaceEntity>,
    onDismiss: () -> Unit,
    onUnload: () -> Unit,
    onClose: () -> Unit,
    onDuplicate: () -> Unit = {},
    onToggleBookmark: () -> Unit,
    onToggleEssential: () -> Unit,
    onTogglePin: () -> Unit,
    onMoveToWorkspace: (String) -> Unit,
    onSaveOffline: () -> Unit = {},
    onSetFolder: () -> Unit = {}
) {
    var showWorkspaceSubMenu by remember { mutableStateOf(false) }

    DropdownMenu(
        expanded = expanded,
        onDismissRequest = {
            showWorkspaceSubMenu = false
            onDismiss()
        },
        containerColor = Color(0xFF141417)
    ) {
        if (!showWorkspaceSubMenu) {
            DropdownMenuItem(
                text = { Text("Duplicate Tab") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                },
                onClick = {
                    onDuplicate()
                    onDismiss()
                }
            )
            DropdownMenuItem(
                text = { Text("Save Page for Offline") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.CloudOff,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                },
                onClick = {
                    onSaveOffline()
                    onDismiss()
                }
            )
            DropdownMenuItem(
                text = { Text("Unload Tab") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.PowerSettingsNew,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                },
                onClick = {
                    onUnload()
                    onDismiss()
                }
            )
            DropdownMenuItem(
                text = { Text(if (tab.isPinned) "Unpin Tab" else "Pin Tab") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.PushPin,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                },
                onClick = {
                    onTogglePin()
                    onDismiss()
                }
            )
            if (!tab.isEssential) {
                DropdownMenuItem(
                    text = { Text("Add to Essentials") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.StarBorder,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                    },
                    onClick = {
                        onToggleEssential()
                        onDismiss()
                    }
                )
            }
            DropdownMenuItem(
                text = { Text(if (tab.isBookmarked) "Remove Bookmark" else "Bookmark Tab") },
                leadingIcon = {
                    Icon(
                        imageVector = if (tab.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                },
                onClick = {
                    onToggleBookmark()
                    onDismiss()
                }
            )
            if (!tab.isEssential && !tab.isPinned) {
                DropdownMenuItem(
                    text = { Text(if (tab.folderName.isNotBlank()) "Folder: ${tab.folderName}" else "Move to Folder...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Folder,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                    },
                    onClick = {
                        onDismiss()
                        onSetFolder()
                    },
                    modifier = Modifier.testTag("tab_ctx_set_folder")
                )
            }
            if (workspaces.size > 1) {
                DropdownMenuItem(
                    text = { Text("Move to Workspace...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.DriveFileMove,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                    },
                    onClick = { showWorkspaceSubMenu = true }
                )
            }
            HorizontalDivider(color = Color(0xFF222226))
            if (tab.isEssential) {
                DropdownMenuItem(
                    text = { Text("Remove from Essentials") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.StarBorder,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                    },
                    onClick = {
                        onToggleEssential()
                        onDismiss()
                    },
                    modifier = Modifier.testTag("tab_ctx_remove_essential")
                )
            } else {
                DropdownMenuItem(
                    text = { Text("Close Tab") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                    },
                    onClick = {
                        onClose()
                        onDismiss()
                    },
                    modifier = Modifier.testTag("tab_ctx_close_tab")
                )
            }
        } else {
            workspaces.filter { it.id != tab.workspaceId }.forEach { ws ->
                DropdownMenuItem(
                    text = { Text("Move to ${ws.name}") },
                    leadingIcon = {
                        if (ws.isPrivate) {
                            ShadeGlassIcon(tint = Color(0xFFF4F4F6), size = 16.dp)
                        } else {
                            Icon(
                                imageVector = workspaceIconForKey(ws.iconKey),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    },
                    onClick = {
                        onMoveToWorkspace(ws.id)
                        showWorkspaceSubMenu = false
                        onDismiss()
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SidebarBottomFooterBar(
    workspaces: List<WorkspaceEntity>,
    activeWorkspaceId: String,
    mediaPlaybackState: MediaPlaybackState,
    enabledTools: List<SidebarToolItem>,
    isMinimalMode: Boolean = false,
    showQuickToolsSection: Boolean,
    showWorkspacesSection: Boolean,
    isSplitView: Boolean,
    isReaderMode: Boolean,
    isLiquidGlass: Boolean,
    enabledExtensionsCount: Int,
    showAiButton: Boolean = false,
    isAiPanelOpen: Boolean = false,
    onToggleAiPanel: () -> Unit = {},
    onSelectWorkspace: (String) -> Unit,
    onManageWorkspaces: () -> Unit,
    onToggleSplit: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onToggleReader: () -> Unit,
    isDesktopMode: Boolean = false,
    onToggleDesktopMode: () -> Unit = {},
    onOpenExtensions: () -> Unit,
    onOpenMediaCapture: () -> Unit = {},
    onToggleBoxMode: () -> Unit = {},
    isBoxModeActive: Boolean = false,
    onOpenStudio: () -> Unit,
    onToggleMediaPlayPause: () -> Unit,
    onToggleMediaMute: () -> Unit = {},
    onSeekMediaBy: (Long) -> Unit = {},
    onSelectMediaTab: () -> Unit,
    onOpenMediaInGlance: () -> Unit = {},
    onDismissMediaBar: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    var showExtendedMediaOptions by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Media Bar shown right above the Split/Shield/Compact bottom toolbar whenever media is active
        AnimatedVisibility(
            visible = mediaPlaybackState.isActive && enabledTools.contains(SidebarToolItem.MEDIA_BAR)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isLiquidGlass) Color.White.copy(alpha = 0.16f) else Color(0xFF18181C),
                border = BorderStroke(
                    1.dp,
                    if (isLiquidGlass) Color.White.copy(alpha = 0.32f) else Color(0xFF2E2E36)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp)
                    .combinedClickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                        onLongClick = {}
                    )
                    .pointerInput(mediaPlaybackState.isActive, mediaPlaybackState.tabId) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val startPos = down.position
                            val holdThresholdMs = 1500L
                            val startedAt = System.currentTimeMillis()
                            var triggered = false
                            while (true) {
                                val remaining = holdThresholdMs - (System.currentTimeMillis() - startedAt)
                                if (remaining <= 0L) {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    showExtendedMediaOptions = true
                                    triggered = true
                                    break
                                }
                                val event = withTimeoutOrNull(remaining) {
                                    awaitPointerEvent(PointerEventPass.Initial)
                                }
                                if (event == null) {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    showExtendedMediaOptions = true
                                    triggered = true
                                    break
                                }
                                val change = event.changes.firstOrNull { it.id == down.id }
                                    ?: event.changes.firstOrNull()
                                if (change == null || !change.pressed) {
                                    break
                                }
                                if ((change.position - startPos).getDistance() > viewConfiguration.touchSlop) {
                                    break
                                }
                            }
                            if (triggered) {
                                while (true) {
                                    val ev = awaitPointerEvent(PointerEventPass.Initial)
                                    ev.changes.forEach { it.consume() }
                                    if (ev.changes.none { it.pressed }) break
                                }
                            }
                        }
                    }
                    .testTag("sidebar_media_playback_bar")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 6.dp)
                    ) {
                        Surface(
                            onClick = onToggleMediaMute,
                            shape = CircleShape,
                            color = if (mediaPlaybackState.isMuted) Color(0xFF3B1D1D) else Color(0xFF27272A),
                            modifier = Modifier
                                .size(28.dp)
                                .testTag("sidebar_media_mute_button")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Icon(
                                    imageVector = if (mediaPlaybackState.isMuted) Icons.Default.MusicOff else Icons.Default.MusicNote,
                                    contentDescription = if (mediaPlaybackState.isMuted) "Unmute media" else "Mute media",
                                    tint = if (mediaPlaybackState.isMuted) Color(0xFFEF4444) else Color(0xFFF4F4F6),
                                    modifier = Modifier.size(15.dp)
                                )
                                if (mediaPlaybackState.isMuted) {
                                    Canvas(modifier = Modifier.size(15.dp)) {
                                        drawLine(
                                            color = Color(0xFFEF4444),
                                            start = androidx.compose.ui.geometry.Offset(x = size.width * 0.18f, y = size.height * 0.18f),
                                            end = androidx.compose.ui.geometry.Offset(x = size.width * 0.82f, y = size.height * 0.82f),
                                            strokeWidth = 2.2f,
                                            cap = androidx.compose.ui.graphics.StrokeCap.Round
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onSelectMediaTab)
                                .padding(vertical = 2.dp)
                        ) {
                            Text(
                                text = mediaPlaybackState.title.ifBlank { "Playing Media" },
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFF4F4F6),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (mediaPlaybackState.domain.isNotBlank()) {
                                Text(
                                    text = mediaPlaybackState.domain,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFA1A1AA),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (mediaPlaybackState.isPlaying) Color(0xFF2563EB) else Color.White.copy(alpha = 0.16f)
                        ) {
                            IconButton(
                                onClick = onToggleMediaPlayPause,
                                modifier = Modifier
                                    .size(28.dp)
                                    .testTag("sidebar_media_play_pause_button")
                            ) {
                                Icon(
                                    imageVector = if (mediaPlaybackState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = if (mediaPlaybackState.isPlaying) "Pause" else "Play",
                                    tint = Color(0xFFF4F4F6),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.06f)
                        ) {
                            IconButton(
                                onClick = onDismissMediaBar,
                                modifier = Modifier
                                    .size(28.dp)
                                    .testTag("sidebar_media_close_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Stop Media Bar",
                                    tint = Color(0xFFA1A1AA),
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showExtendedMediaOptions && mediaPlaybackState.isActive) {
            AlertDialog(
                onDismissRequest = { showExtendedMediaOptions = false },
                containerColor = Color(0xFF16161B),
                titleContentColor = Color(0xFFF4F4F6),
                textContentColor = Color(0xFFD4D4D8),
                modifier = Modifier.testTag("media_extended_options_sheet"),
                title = {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = mediaPlaybackState.title.ifBlank { "Now Playing" },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (mediaPlaybackState.domain.isNotBlank()) {
                            Text(
                                text = mediaPlaybackState.domain,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFA1A1AA),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        // Primary transport controls row: -10s, Play/Pause, +10s
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { onSeekMediaBy(-10_000L) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("media_ext_seek_back_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FastRewind,
                                    contentDescription = "Back 10 seconds",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("10s", maxLines = 1)
                            }
                            Button(
                                onClick = onToggleMediaPlayPause,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("media_ext_play_pause_btn")
                            ) {
                                Icon(
                                    imageVector = if (mediaPlaybackState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = if (mediaPlaybackState.isPlaying) "Pause" else "Play",
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            OutlinedButton(
                                onClick = { onSeekMediaBy(10_000L) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("media_ext_seek_forward_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FastForward,
                                    contentDescription = "Forward 10 seconds",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("10s", maxLines = 1)
                            }
                        }

                        HorizontalDivider(color = Color(0xFF27272A))

                        Surface(
                            onClick = onToggleMediaMute,
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF202026),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("media_ext_mute_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = if (mediaPlaybackState.isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                                    contentDescription = if (mediaPlaybackState.isMuted) "Unmute Audio" else "Mute Audio",
                                    tint = if (mediaPlaybackState.isMuted) Color(0xFFEF4444) else Color(0xFFF4F4F6)
                                )
                                Text(
                                    text = if (mediaPlaybackState.isMuted) "Unmute Audio" else "Mute Audio",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFF4F4F6)
                                )
                            }
                        }

                        Surface(
                            onClick = {
                                showExtendedMediaOptions = false
                                onSelectMediaTab()
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF202026),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("media_ext_jump_tab_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.OpenInNew,
                                    contentDescription = "Jump to Playing Tab",
                                    tint = Color(0xFF60A5FA)
                                )
                                Text(
                                    text = "Jump to Playing Tab",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFF4F4F6)
                                )
                            }
                        }

                        Surface(
                            onClick = {
                                showExtendedMediaOptions = false
                                onOpenMediaInGlance()
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF202026),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("media_ext_at_a_glance_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Visibility,
                                    contentDescription = "Open At a Glance",
                                    tint = Color(0xFF8AB4F8)
                                )
                                Text(
                                    text = "Open At a Glance",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFF4F4F6)
                                )
                            }
                        }

                        Surface(
                            onClick = {
                                showExtendedMediaOptions = false
                                onOpenMediaCapture()
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF202026),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("media_ext_capture_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Download,
                                    contentDescription = "Media Capture & Download",
                                    tint = Color(0xFF34D399)
                                )
                                Text(
                                    text = "Media Capture / Download",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFF4F4F6)
                                )
                            }
                        }

                        Surface(
                            onClick = {
                                showExtendedMediaOptions = false
                                onDismissMediaBar()
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF2C181A),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("media_ext_stop_dismiss_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Stop,
                                    contentDescription = "Stop and Dismiss Media",
                                    tint = Color(0xFFEF4444)
                                )
                                Text(
                                    text = "Stop & Dismiss",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFFCA5A5)
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = { showExtendedMediaOptions = false },
                        modifier = Modifier.testTag("media_ext_close_btn")
                    ) {
                        Text("Done")
                    }
                }
            )
        }

        HorizontalDivider(
            color = if (isLiquidGlass) Color.White.copy(alpha = 0.16f) else Color(0xFF222226),
            thickness = 1.dp
        )

        // Workspaces / Spaces Switcher placed directly above the Bottom Toolbar.
        // In Minimal Side Panel mode: render ONLY Box (left) + Space Switcher (middle) + AI (right),
        // and leave top and bottom toolbars completely empty.
        if (isMinimalMode || showWorkspacesSection) {
            val shrinkSwitcher = isMinimalMode || showAiButton
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isMinimalMode) {
                    Surface(
                        onClick = onToggleBoxMode,
                        shape = RoundedCornerShape(8.dp),
                        color = when {
                            isBoxModeActive && isLiquidGlass -> Color.White.copy(alpha = 0.26f)
                            isBoxModeActive -> Color(0xFF27272D)
                            isLiquidGlass -> Color.White.copy(alpha = 0.08f)
                            else -> Color(0xFF101013)
                        },
                        border = BorderStroke(
                            1.dp,
                            when {
                                isBoxModeActive -> Color(0xFFE4E4E7)
                                isLiquidGlass -> Color.White.copy(alpha = 0.22f)
                                else -> Color(0xFF222226)
                            }
                        ),
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("quick_tool_archive_box")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Inventory2,
                                contentDescription = "Box (Offline, Downloads, Bookmarks, Spaces, History)",
                                tint = if (isBoxModeActive) Color.White else Color(0xFFD4D4D8),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isLiquidGlass) Color.White.copy(alpha = 0.08f) else Color(0xFF101013))
                        .border(
                            1.dp,
                            if (isLiquidGlass) Color.White.copy(alpha = 0.22f) else Color(0xFF222226),
                            RoundedCornerShape(8.dp)
                        )
                        .padding(if (shrinkSwitcher) 3.dp else 4.dp)
                        .testTag("sidebar_workspaces_switcher"),
                    horizontalArrangement = Arrangement.spacedBy(if (shrinkSwitcher) 2.dp else 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    workspaces.forEach { ws ->
                        val isSelected = ws.id == activeWorkspaceId
                        Surface(
                            onClick = { onSelectWorkspace(ws.id) },
                            shape = RoundedCornerShape(6.dp),
                            color = when {
                                isSelected && isLiquidGlass -> Color.White.copy(alpha = 0.22f)
                                isSelected -> Color(0xFF27272B)
                                else -> Color.Transparent
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(if (shrinkSwitcher) 28.dp else 30.dp)
                                .testTag("sidebar_ws_chip_${ws.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = if (shrinkSwitcher) 4.dp else 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                if (ws.isPrivate) {
                                    ShadeGlassIcon(
                                        tint = if (isSelected) Color(0xFFF4F4F6) else Color(0xFFA1A1AA),
                                        size = if (shrinkSwitcher) 13.dp else 14.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = workspaceIconForKey(ws.iconKey),
                                        contentDescription = ws.name,
                                        tint = if (isSelected) Color(0xFFF4F4F6) else Color(0xFFA1A1AA),
                                        modifier = Modifier.size(if (shrinkSwitcher) 13.dp else 14.dp)
                                    )
                                }
                                if (workspaces.size <= 2 && !isMinimalMode) {
                                    Spacer(modifier = Modifier.width(if (shrinkSwitcher) 4.dp else 6.dp))
                                    Text(
                                        text = ws.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) Color(0xFFF4F4F6) else Color(0xFFA1A1AA),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                    Surface(
                        onClick = onManageWorkspaces,
                        shape = RoundedCornerShape(6.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .size(if (shrinkSwitcher) 26.dp else 30.dp)
                            .testTag("manage_workspaces_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Manage Workspaces",
                                tint = Color(0xFFD4D4D8),
                                modifier = Modifier.size(if (shrinkSwitcher) 14.dp else 15.dp)
                            )
                        }
                    }
                }

                if (isMinimalMode || showAiButton) {
                    Surface(
                        onClick = onToggleAiPanel,
                        shape = RoundedCornerShape(8.dp),
                        color = when {
                            isAiPanelOpen && isLiquidGlass -> Color.White.copy(alpha = 0.26f)
                            isAiPanelOpen -> Color(0xFF27272D)
                            isLiquidGlass -> Color.White.copy(alpha = 0.08f)
                            else -> Color(0xFF101013)
                        },
                        border = BorderStroke(
                            1.dp,
                            when {
                                isAiPanelOpen -> Color(0xFFE4E4E7)
                                isLiquidGlass -> Color.White.copy(alpha = 0.22f)
                                else -> Color(0xFF222226)
                            }
                        ),
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("sidebar_ai_panel_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "AI Chat Side Panel",
                                tint = if (isAiPanelOpen) Color.White else Color(0xFFD4D4D8),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // Bottom Toolbar Row positioned at the very bottom of the Side Panel (hidden in Minimal Side Panel mode)
        if (!isMinimalMode && showQuickToolsSection) {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val visibleQuickToolCount = enabledTools.count {
                    it == SidebarToolItem.SPLIT_VIEW ||
                        it == SidebarToolItem.PRIVACY_SHIELD ||
                        it == SidebarToolItem.READER_MODE ||
                        it == SidebarToolItem.FIREFOX_EXTENSIONS ||
                        it == SidebarToolItem.MEDIA_CAPTURE ||
                        it == SidebarToolItem.ARCHIVE_BOX ||
                        it == SidebarToolItem.DESKTOP_MODE ||
                        it == SidebarToolItem.SETTINGS_BUTTON ||
                        (it == SidebarToolItem.AI_SIDE_PANEL && !showWorkspacesSection)
                }.coerceAtLeast(1)
                val needsScroll = (visibleQuickToolCount * 38).dp > maxWidth
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .widthIn(min = maxWidth)
                        .testTag("sidebar_bottom_toolbar_row"),
                    horizontalArrangement = if (needsScroll) Arrangement.spacedBy(4.dp) else Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    enabledTools.forEach { tool ->
                        when (tool) {
                            SidebarToolItem.SPLIT_VIEW -> {
                                ToolbarIconToggle(
                                    icon = Icons.Default.Splitscreen,
                                    label = "Split View",
                                    active = isSplitView,
                                    onClick = onToggleSplit,
                                    testTag = "quick_tool_split_view"
                                )
                            }
                            SidebarToolItem.PRIVACY_SHIELD -> {
                                ToolbarIconToggle(
                                    icon = Icons.Default.Shield,
                                    label = "Shield",
                                    active = false,
                                    onClick = onOpenPrivacy,
                                    testTag = "sidebar_shield_button"
                                )
                            }
                            SidebarToolItem.READER_MODE -> {
                                ToolbarIconToggle(
                                    icon = Icons.Default.MenuBook,
                                    label = "Reader",
                                    active = isReaderMode,
                                    onClick = onToggleReader,
                                    testTag = "quick_tool_reader_mode"
                                )
                            }
                            SidebarToolItem.FIREFOX_EXTENSIONS -> {
                                ToolbarIconToggle(
                                    icon = Icons.Default.Extension,
                                    label = "Firefox Extensions",
                                    active = enabledExtensionsCount > 0,
                                    onClick = onOpenExtensions,
                                    testTag = "quick_tool_firefox_extensions"
                                )
                            }
                            SidebarToolItem.MEDIA_CAPTURE -> {
                                ToolbarIconToggle(
                                    icon = Icons.Default.Videocam,
                                    label = "Media Capture",
                                    active = false,
                                    onClick = onOpenMediaCapture,
                                    testTag = "quick_tool_media_capture"
                                )
                            }
                            SidebarToolItem.ARCHIVE_BOX -> {
                                ToolbarIconToggle(
                                    icon = Icons.Default.Inventory2,
                                    label = "Box (Offline, Downloads, Bookmarks, Spaces, History)",
                                    active = isBoxModeActive,
                                    onClick = onToggleBoxMode,
                                    testTag = "quick_tool_archive_box"
                                )
                            }
                            SidebarToolItem.DESKTOP_MODE -> {
                                ToolbarIconToggle(
                                    icon = Icons.Default.DesktopWindows,
                                    label = "Desktop",
                                    active = isDesktopMode,
                                    onClick = onToggleDesktopMode,
                                    testTag = "quick_tool_desktop_mode"
                                )
                            }
                            SidebarToolItem.SETTINGS_BUTTON -> {
                                ToolbarIconToggle(
                                    icon = Icons.Default.Tune,
                                    label = "Settings",
                                    active = false,
                                    onClick = onOpenStudio,
                                    testTag = "quick_tool_sidebar_studio"
                                )
                            }
                            SidebarToolItem.AI_SIDE_PANEL -> {
                                if (!showWorkspacesSection) {
                                    ToolbarIconToggle(
                                        icon = Icons.Default.AutoAwesome,
                                        label = "AI Chat Side Panel",
                                        active = isAiPanelOpen,
                                        onClick = onToggleAiPanel,
                                        testTag = "sidebar_ai_panel_button"
                                    )
                                }
                            }
                            else -> {}
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolbarIconToggle(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(6.dp),
        color = if (active) Color(0xFF27272B) else Color.Transparent,
        modifier = Modifier
            .size(34.dp)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}
