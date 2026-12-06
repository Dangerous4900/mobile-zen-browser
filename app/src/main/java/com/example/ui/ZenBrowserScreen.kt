package com.example.ui

import com.example.data.TabEntity
import androidx.activity.BackEventCompat
import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PictureInPicture
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Splitscreen
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Tab
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.ViewSidebar
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.BackSwipeSidebarMode
import com.example.data.HorizontalSwipeNavigationMode
import com.example.data.SidebarPosition
import com.example.data.TopToolbarToolItem
import com.example.data.UrlBarPosition
import com.example.privacy.ZenPrivacyEngine
import com.example.ui.components.EssentialsManagerSheet
import com.example.ui.components.FirefoxExtensionsSheet
import com.example.ui.components.LocalZenBackupLaunchers
import com.example.ui.components.PasswordManagerSheet
import com.example.ui.components.PrivacyShieldSheet
import com.example.ui.components.SearchEngineIcon
import com.example.ui.components.SearchEngineSettingsSheet
import com.example.ui.components.ShadeGlassIcon
import com.example.ui.components.SidebarCustomizationStudioSheet
import com.example.ui.components.ZenActiveWebPromptHost
import com.example.ui.components.ZenExtensionFloatingPopup
import com.example.ui.components.ZenExtensionsMenuPopup
import com.example.ui.components.ZenQrScannerDialog
import com.example.ui.components.ZenReaderToolbar
import com.example.ui.components.ZenShareAndExportSheet
import com.example.ui.components.ZenSiteInfoSheet
import com.example.ui.components.SidebarLayoutEditorSheet
import com.example.ui.components.SplitTabPickerSheet
import com.example.ui.components.StartPageCustomizerSheet
import com.example.ui.components.WorkspaceManagerSheet
import com.example.ui.components.ZenGlanceOverlay
import com.example.ui.components.ZenLibrarySheet
import com.example.ui.components.ZenMediaCaptureSheet
import com.example.ui.components.ZenAdvanceDownloadManagerSheet
import com.example.ui.components.ZenModsStoreSheet
import com.example.ui.components.ZenSidebarPanel
import com.example.ui.components.ZenWebPaneView
import com.example.ui.components.ZenWebViewController
import com.example.ui.components.ZenBiometricLockScreen
import com.example.ui.components.ZenImportTabsDialog
import com.example.data.PasswordEntity
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlin.coroutines.resume

internal fun isComposeOnlyTab(tab: TabEntity?): Boolean {
    if (tab == null || tab.isUnloaded) return true
    val u = tab.url
    return u.isBlank() ||
        u == "zen://home" ||
        u.startsWith("zen://search") ||
        u.startsWith("zen://offline") ||
        u.startsWith("zen://404") ||
        u.startsWith("zen://error")
}

private fun captureWindowBitmap(
    view: android.view.View,
    onCaptured: (android.graphics.Bitmap) -> Unit
) {
    var ctx = view.context
    while (ctx is android.content.ContextWrapper) {
        if (ctx is android.app.Activity) break
        ctx = ctx.baseContext
    }
    val activity = ctx as? android.app.Activity
    val decorView = activity?.window?.decorView ?: view
    val vw = decorView.width.takeIf { it > 0 } ?: view.width
    val vh = decorView.height.takeIf { it > 0 } ?: view.height
    if (vw <= 0 || vh <= 0) return
    val window = activity?.window

    if (window != null && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
        try {
            val destBmp = android.graphics.Bitmap.createBitmap(vw, vh, android.graphics.Bitmap.Config.ARGB_8888)
            val rect = android.graphics.Rect(0, 0, vw, vh)
            android.view.PixelCopy.request(
                window,
                rect,
                destBmp,
                { copyResult ->
                    if (copyResult == android.view.PixelCopy.SUCCESS) {
                        onCaptured(destBmp)
                    } else {
                        captureViaViewDraw(view, onCaptured)
                    }
                },
                android.os.Handler(android.os.Looper.getMainLooper())
            )
        } catch (_: Throwable) {
            captureViaViewDraw(view, onCaptured)
        }
    } else {
        captureViaViewDraw(view, onCaptured)
    }
}

/** Suspending capture; null if the window could not be copied within 1.5s. */
private suspend fun captureWindowBitmapOrNull(view: android.view.View): android.graphics.Bitmap? =
    kotlinx.coroutines.withTimeoutOrNull(1500L) {
        kotlinx.coroutines.suspendCancellableCoroutine<android.graphics.Bitmap> { cont ->
            captureWindowBitmap(view) { bmp -> if (cont.isActive) cont.resume(bmp) }
        }
    }

private fun collectSurfaceViews(root: android.view.View, out: MutableList<android.view.SurfaceView>) {
    if (root.visibility != android.view.View.VISIBLE) return
    if (root is android.view.SurfaceView) {
        out.add(root)
        return
    }
    if (root is android.view.ViewGroup) {
        for (i in 0 until root.childCount) collectSurfaceViews(root.getChildAt(i), out)
    }
}

private fun hasVisibleSurfaceView(root: android.view.View): Boolean {
    val surfaces = ArrayList<android.view.SurfaceView>(2)
    collectSurfaceViews(root, surfaces)
    return surfaces.any { it.width > 24 && it.height > 24 && it.isShown && it.holder.surface.isValid }
}

private suspend fun copySurfaceViewOrNull(sv: android.view.SurfaceView): android.graphics.Bitmap? =
    kotlinx.coroutines.withTimeoutOrNull(1500L) {
        kotlinx.coroutines.suspendCancellableCoroutine<android.graphics.Bitmap?> { cont ->
            val bmp = android.graphics.Bitmap.createBitmap(sv.width, sv.height, android.graphics.Bitmap.Config.ARGB_8888)
            try {
                android.view.PixelCopy.request(
                    sv,
                    bmp,
                    { result -> if (cont.isActive) cont.resume(if (result == android.view.PixelCopy.SUCCESS) bmp else null) },
                    android.os.Handler(android.os.Looper.getMainLooper())
                )
            } catch (_: Throwable) {
                if (cont.isActive) cont.resume(null)
            }
        }
    }

/**
 * Window capture that includes SurfaceViews.
 *
 * A window PixelCopy only contains the window's own buffer. GeckoView (and video players) render into a separate
 * SurfaceView, which shows up there as a transparent hole, so a blurred backdrop built from it was empty on every
 * real website (only Compose-drawn screens like the home page worked). Each visible SurfaceView is copied on its
 * own and drawn underneath the window copy, which is where SurfaceFlinger composites it on screen.
 */
private suspend fun captureWindowWithSurfacesOrNull(view: android.view.View): android.graphics.Bitmap? {
    val windowBmp = captureWindowBitmapOrNull(view) ?: return null
    if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.O) return windowBmp
    val surfaces = ArrayList<android.view.SurfaceView>().also { collectSurfaceViews(view.rootView, it) }
        .filter { it.width > 24 && it.height > 24 && it.isShown && it.holder.surface.isValid }
    if (surfaces.isEmpty()) return windowBmp

    val result = android.graphics.Bitmap.createBitmap(windowBmp.width, windowBmp.height, android.graphics.Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(result)
    // Opaque base: anything we could not copy shows as dark panel instead of a see-through hole.
    canvas.drawColor(android.graphics.Color.BLACK)
    val loc = IntArray(2)
    for (sv in surfaces) {
        val surfaceBmp = copySurfaceViewOrNull(sv) ?: continue
        sv.getLocationInWindow(loc)
        canvas.drawBitmap(surfaceBmp, loc[0].toFloat(), loc[1].toFloat(), null)
        surfaceBmp.recycle()
    }
    canvas.drawBitmap(windowBmp, 0f, 0f, null)
    windowBmp.recycle()
    return result
}

private suspend fun copySurfaceViewScaledOrNull(
    sv: android.view.SurfaceView,
    dstW: Int,
    dstH: Int
): android.graphics.Bitmap? {
    if (dstW <= 0 || dstH <= 0 || android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.N) return null
    return kotlinx.coroutines.withTimeoutOrNull(450L) {
        kotlinx.coroutines.suspendCancellableCoroutine<android.graphics.Bitmap?> { cont ->
            val bmp = android.graphics.Bitmap.createBitmap(dstW, dstH, android.graphics.Bitmap.Config.ARGB_8888)
            try {
                android.view.PixelCopy.request(
                    sv,
                    bmp,
                    { result ->
                        if (result == android.view.PixelCopy.SUCCESS) {
                            if (cont.isActive) cont.resume(bmp) else bmp.recycle()
                        } else {
                            bmp.recycle()
                            if (cont.isActive) cont.resume(null)
                        }
                    },
                    android.os.Handler(android.os.Looper.getMainLooper())
                )
            } catch (_: Throwable) {
                bmp.recycle()
                if (cont.isActive) cont.resume(null)
            }
        }
    }
}

/**
 * Captures ONLY visible full-size SurfaceViews (e.g. GeckoView webpages & playing HTML5 video)
 * at quarter resolution into a ZenBackdropSnapshot without copying Compose overlays (such as the
 * open Side Panel itself), preventing recursive smearing during Continuous Blur updates.
 */
private suspend fun captureLiveSurfaceBackdropSnapshotOrNull(
    rootView: android.view.View,
    baseSnapshot: com.example.ui.blur.ZenBackdropSnapshot?
): com.example.ui.blur.ZenBackdropSnapshot? {
    val rw = rootView.width
    val rh = rootView.height
    if (rw <= 0 || rh <= 0) return null
    val surfaces = ArrayList<android.view.SurfaceView>()
        .also { collectSurfaceViews(rootView, it) }
        .filter { it.width > 24 && it.height > 24 && it.isShown && it.holder.surface.isValid }
    if (surfaces.isEmpty()) return null

    val dstW = (rw / 4).coerceAtLeast(16)
    val dstH = (rh / 4).coerceAtLeast(16)
    val composite = android.graphics.Bitmap.createBitmap(dstW, dstH, android.graphics.Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(composite)
    val baseBmp = baseSnapshot?.bitmap?.takeIf { !it.isRecycled && it.width > 0 && it.height > 0 }
    if (baseBmp != null) {
        canvas.drawBitmap(
            baseBmp,
            null,
            android.graphics.Rect(0, 0, dstW, dstH),
            null
        )
    } else {
        canvas.drawColor(android.graphics.Color.rgb(14, 14, 18))
    }

    val loc = IntArray(2)
    var copiedAny = false
    for (sv in surfaces) {
        val svDstW = ((sv.width * dstW.toFloat()) / rw).roundToInt().coerceAtLeast(16)
        val svDstH = ((sv.height * dstH.toFloat()) / rh).roundToInt().coerceAtLeast(16)
        val surfBmp = copySurfaceViewScaledOrNull(sv, svDstW, svDstH) ?: continue
        sv.getLocationInWindow(loc)
        val dx = (loc[0] * dstW.toFloat()) / rw
        val dy = (loc[1] * dstH.toFloat()) / rh
        canvas.drawBitmap(surfBmp, dx, dy, null)
        surfBmp.recycle()
        copiedAny = true
    }
    if (!copiedAny) {
        composite.recycle()
        return null
    }
    return com.example.ui.blur.ZenBackdropSnapshot(composite, rw, rh)
}

private fun captureViaViewDraw(
    view: android.view.View,
    onCaptured: (android.graphics.Bitmap) -> Unit
) {
    var ctx = view.context
    while (ctx is android.content.ContextWrapper) {
        if (ctx is android.app.Activity) break
        ctx = ctx.baseContext
    }
    val targetView = (ctx as? android.app.Activity)?.window?.decorView ?: view
    val vw = targetView.width.takeIf { it > 0 } ?: view.width
    val vh = targetView.height.takeIf { it > 0 } ?: view.height
    if (vw <= 0 || vh <= 0) return
    runCatching {
        val destBmp = android.graphics.Bitmap.createBitmap(vw, vh, android.graphics.Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(destBmp)
        targetView.draw(canvas)
        onCaptured(destBmp)
    }
}

internal const val BACK_EDGE_NONE = -1

internal enum class NavigationBackAction {
    OPEN_SIDEBAR,
    GO_BACK_PAGE,
    NO_OP_AT_FIRST_PAGE
}

internal fun resolveNavigationBackAction(
    swipeEdge: Int,
    touchX: Float?,
    viewportWidthPx: Int,
    recentCancelledEdge: Int = BACK_EDGE_NONE,
    backSwipeMode: BackSwipeSidebarMode,
    horizontalSwipeMode: HorizontalSwipeNavigationMode,
    canGoBackInPage: Boolean
): NavigationBackAction {
    val effectiveEdge = when {
        swipeEdge == BackEventCompat.EDGE_LEFT || swipeEdge == BackEventCompat.EDGE_RIGHT -> swipeEdge
        touchX != null && viewportWidthPx > 0 && touchX <= viewportWidthPx * 0.25f -> BackEventCompat.EDGE_LEFT
        touchX != null && viewportWidthPx > 0 && touchX >= viewportWidthPx * 0.75f -> BackEventCompat.EDGE_RIGHT
        else -> recentCancelledEdge
    }

    return when (backSwipeMode) {
        BackSwipeSidebarMode.SINGLE_SWIPE_SIDEBAR -> NavigationBackAction.OPEN_SIDEBAR
        BackSwipeSidebarMode.GO_BACK_THEN_SIDEBAR -> {
            if (canGoBackInPage) NavigationBackAction.GO_BACK_PAGE
            else NavigationBackAction.OPEN_SIDEBAR
        }
        BackSwipeSidebarMode.LEFT_SIDEBAR_RIGHT_BACK -> {
            val openPanelEdge = if (horizontalSwipeMode == HorizontalSwipeNavigationMode.SWIPE_LEFT_PANEL_RIGHT_BACK) {
                BackEventCompat.EDGE_RIGHT
            } else {
                BackEventCompat.EDGE_LEFT
            }
            val goBackEdge = if (openPanelEdge == BackEventCompat.EDGE_LEFT) {
                BackEventCompat.EDGE_RIGHT
            } else {
                BackEventCompat.EDGE_LEFT
            }
            when (effectiveEdge) {
                openPanelEdge -> NavigationBackAction.OPEN_SIDEBAR
                goBackEdge -> if (canGoBackInPage) {
                    NavigationBackAction.GO_BACK_PAGE
                } else {
                    NavigationBackAction.NO_OP_AT_FIRST_PAGE
                }
                else -> if (canGoBackInPage) {
                    NavigationBackAction.GO_BACK_PAGE
                } else {
                    NavigationBackAction.OPEN_SIDEBAR
                }
            }
        }
    }
}

@Composable
fun ZenBrowserScreen(
    uiState: ZenBrowserUiState,
    viewModel: ZenBrowserViewModel,
    onEnterPip: () -> Unit = {},
    onTriggerBiometricUnlock: () -> Unit = {},
    biometricErrorMessage: String? = null
) {
    val primaryWebController = remember { ZenWebViewController() }
    val secondaryWebController = remember { ZenWebViewController() }
    val activeController = if (uiState.isSplitViewEnabled && uiState.focusedPane == FocusedPane.SECONDARY) {
        secondaryWebController
    } else {
        primaryWebController
    }

    val onToggleMediaPlayPause: () -> Unit = {
        val shouldPlay = !uiState.mediaPlaybackState.isPlaying
        if (!shouldPlay) {
            com.example.gecko.ZenGeckoManager.noteUserPauseIntent()
            viewModel.noteUserMediaPause()
        }
        val tabId = uiState.mediaPlaybackState.tabId.ifBlank { uiState.focusedTab?.id.orEmpty() }
        if (tabId.isNotBlank()) {
            com.example.gecko.ZenGeckoManager.setMediaPlaying(tabId, shouldPlay)
        }
        primaryWebController.setMediaPlaying(shouldPlay)
        secondaryWebController.setMediaPlaying(shouldPlay)
        val wv = if (tabId.isNotBlank()) com.example.ui.components.ZenWebViewManager.get(tabId) else null
        if (wv != null) {
            ZenWebViewController().apply { webView = wv }.setMediaPlaying(shouldPlay)
        }
        viewModel.updateMediaPlaybackState(
            isActive = true,
            isPlaying = shouldPlay,
            title = uiState.mediaPlaybackState.title,
            domain = uiState.mediaPlaybackState.domain,
            tabId = tabId
        )
    }

    val onToggleMediaMute: () -> Unit = {
        val mute = !uiState.mediaPlaybackState.isMuted
        viewModel.setMediaMuted(mute)
        val tabId = uiState.mediaPlaybackState.tabId.ifBlank { uiState.focusedTab?.id.orEmpty() }
        if (tabId.isNotBlank()) {
            com.example.gecko.ZenGeckoManager.setMediaMuted(tabId, mute)
        }
        primaryWebController.setMediaMuted(mute)
        secondaryWebController.setMediaMuted(mute)
        com.example.ui.components.ZenWebViewManager.getAllWebViews().values.forEach { wv ->
            ZenWebViewController().apply { webView = wv }.setMediaMuted(mute)
        }
    }

    var showTabOverview by remember { mutableStateOf(false) }
    var contextInfo by remember { mutableStateOf<com.example.gecko.ZenContextInfo?>(null) }
    val overlayContext = androidx.compose.ui.platform.LocalContext.current
    LaunchedEffect(uiState.isSidebarOpen) {
        if (uiState.isSidebarOpen) {
            contextInfo = null
            com.example.gecko.ZenGeckoManager.onSidebarStateChanged(true)
        } else {
            com.example.gecko.ZenGeckoManager.onSidebarStateChanged(false)
        }
    }

    DisposableEffect(Unit) {
        viewModel.syncNativeExtensions(overlayContext)
        com.example.gecko.ZenGeckoManager.onOpenNewTabRequested = { url ->
            viewModel.createNewTab(url, switchToTab = true)
        }
        com.example.gecko.ZenGeckoManager.downloadEvents = { viewModel.onDownloadEvent(it) }
        com.example.gecko.ZenGeckoManager.contextMenuSink = { info ->
            if (!uiState.isSidebarOpen && !viewModel.isSidebarOpenNow() && !uiState.isInPictureInPictureMode) {
                contextInfo = info
            }
        }
        onDispose {
            com.example.gecko.ZenGeckoManager.onOpenNewTabRequested = null
            com.example.gecko.ZenGeckoManager.onSyncNativeExtension = null
            com.example.gecko.ZenGeckoManager.downloadEvents = null
            com.example.gecko.ZenGeckoManager.contextMenuSink = null
        }
    }
    androidx.compose.runtime.CompositionLocalProvider(
        com.example.ui.components.LocalRecordDownloadOrigin provides viewModel::recordDownloadOriginScreenPos
    ) {
    if (showTabOverview) {
        com.example.ui.components.ZenTabOverview(
            tabs = uiState.currentWorkspacePinnedTabs + uiState.currentWorkspaceOpenTabs,
            activeTabId = uiState.activePrimaryTab?.id,
            onSelect = { viewModel.selectTab(it); showTabOverview = false },
            onCloseTab = { viewModel.closeTab(it); com.example.ui.components.ZenTabThumbnails.remove(it) },
            onDismiss = { showTabOverview = false }
        )
    }
    if (!uiState.isSidebarOpen && !uiState.isInPictureInPictureMode) {
        contextInfo?.let { info ->
            com.example.ui.components.ZenContextMenu(
                info = info,
                onOpenInNewTab = { viewModel.openLinkInNewTab(it, forceSwitch = false) },
                onOpenAtAGlance = { viewModel.openGlance(it) },
                onDownload = { com.example.gecko.ZenGeckoManager.downloadUrl(it) },
                onShare = { url ->
                    val send = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(android.content.Intent.EXTRA_TEXT, url)
                    }
                    runCatching { overlayContext.startActivity(android.content.Intent.createChooser(send, "Share").addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)) }
                },
                onCopy = { url ->
                    val cm = overlayContext.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                    cm.setPrimaryClip(android.content.ClipData.newPlainText("link", url))
                    viewModel.showBanner("Link copied")
                },
                onDismiss = { contextInfo = null }
            )
        }
    }

    val onDismissMediaBar: () -> Unit = {
        com.example.gecko.ZenGeckoManager.noteUserPauseIntent()
        viewModel.noteUserMediaPause()
        val tabId = uiState.mediaPlaybackState.tabId.ifBlank { uiState.focusedTab?.id.orEmpty() }
        if (tabId.isNotBlank()) {
            com.example.gecko.ZenGeckoManager.setMediaPlaying(tabId, false)
        }
        primaryWebController.stopAllMedia()
        secondaryWebController.stopAllMedia()
        val wv = if (tabId.isNotBlank()) com.example.ui.components.ZenWebViewManager.get(tabId) else null
        if (wv != null) {
            ZenWebViewController().apply { webView = wv }.stopAllMedia()
        }
        viewModel.dismissMediaPlaybackBar()
    }

    val withMediaController: ((ZenWebViewController) -> Unit) -> Unit = { block ->
        val tabId = uiState.mediaPlaybackState.tabId.ifBlank { uiState.focusedTab?.id.orEmpty() }
        val wv = if (tabId.isNotBlank()) com.example.ui.components.ZenWebViewManager.get(tabId) else null
        if (wv != null) {
            block(ZenWebViewController().apply { webView = wv })
        } else {
            block(primaryWebController)
            block(secondaryWebController)
        }
    }

    val onSeekMediaBy: (Long) -> Unit = { deltaMs ->
        val tabId = uiState.mediaPlaybackState.tabId.ifBlank { uiState.focusedTab?.id.orEmpty() }
        if (tabId.isNotBlank()) {
            com.example.gecko.ZenGeckoManager.seekMediaBy(tabId, deltaMs)
        }
        withMediaController { it.seekMediaBy(deltaMs) }
    }

    // System media controls use explicit state commands so Android's Play and Pause
    // buttons cannot accidentally invert each other. Pages without media are left untouched.
    DisposableEffect(primaryWebController, secondaryWebController, uiState.mediaPlaybackState.isPlaying, uiState.mediaPlaybackState.isMuted, uiState.mediaPlaybackState.tabId) {
        com.example.ZenMediaBus.onSetPlaying = { playing ->
            if (!playing) {
                com.example.gecko.ZenGeckoManager.noteUserPauseIntent()
                viewModel.noteUserMediaPause()
            }
            val media = uiState.mediaPlaybackState
            val tabId = media.tabId.ifBlank { uiState.focusedTab?.id.orEmpty() }
            if (tabId.isNotBlank()) {
                com.example.gecko.ZenGeckoManager.setMediaPlaying(tabId, playing)
            }
            val wv = if (tabId.isNotBlank()) com.example.ui.components.ZenWebViewManager.get(tabId) else null
            if (wv != null) {
                ZenWebViewController().apply { webView = wv }.setMediaPlaying(playing)
            } else {
                primaryWebController.setMediaPlaying(playing)
                secondaryWebController.setMediaPlaying(playing)
            }
            // Publish the requested state immediately; do not leave the controls stale until
            // the page's next media poll runs.
            viewModel.updateMediaPlaybackState(
                isActive = true,
                isPlaying = playing,
                title = media.title,
                domain = media.domain,
                tabId = tabId
            )
        }
        com.example.ZenMediaBus.onPlayPause = onToggleMediaPlayPause
        com.example.ZenMediaBus.onToggleMute = onToggleMediaMute
        com.example.ZenMediaBus.onStop = onDismissMediaBar
        com.example.ZenMediaBus.onSeekTo = { ms ->
            val tabId = uiState.mediaPlaybackState.tabId.ifBlank { uiState.focusedTab?.id.orEmpty() }
            if (tabId.isNotBlank()) {
                com.example.gecko.ZenGeckoManager.seekMediaTo(tabId, ms)
            }
            withMediaController { it.seekMediaTo(ms) }
        }
        com.example.ZenMediaBus.onSeekBy = { ms ->
            val tabId = uiState.mediaPlaybackState.tabId.ifBlank { uiState.focusedTab?.id.orEmpty() }
            if (tabId.isNotBlank()) {
                com.example.gecko.ZenGeckoManager.seekMediaBy(tabId, ms)
            }
            withMediaController { it.seekMediaBy(ms) }
        }
        com.example.ZenMediaBus.onRequestProgress = {
            withMediaController { controller ->
                controller.queryMediaProgress { pos, dur ->
                    com.example.ZenMediaService.progress(pos, dur)
                }
            }
        }
        onDispose {
            com.example.ZenMediaBus.onSeekTo = null
            com.example.ZenMediaBus.onSeekBy = null
            com.example.ZenMediaBus.onRequestProgress = null
            com.example.ZenMediaBus.onSetPlaying = null
            com.example.ZenMediaBus.onPlayPause = null
            com.example.ZenMediaBus.onToggleMute = null
            com.example.ZenMediaBus.onStop = null
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            val activityInPip = (overlayContext as? com.example.MainActivity)?.isInPictureInPictureMode == true
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    if (!uiState.isInPictureInPictureMode && !activityInPip) {
                        viewModel.onAppBackgroundedOrClosed()
                    }
                }
                Lifecycle.Event.ON_START -> {
                    viewModel.evaluateBiometricLockOnForeground(
                        uiState.isInPictureInPictureMode || activityInPip
                    )
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val dataSaverOn = uiState.sidebarConfig.dataSaverEnabled
    val adBlockerEnabled = uiState.privacyConfig.blockTrackersAndAds &&
        uiState.privacyConfig.adBlockerLevel != com.example.data.AdBlockerLevel.OFF
    val appContext = LocalContext.current.applicationContext
    LaunchedEffect(dataSaverOn) {
        com.example.gecko.ZenGeckoManager.setDataSaver(appContext, dataSaverOn)
        com.example.ui.components.ZenWebViewManager.getAllWebViews().values.forEach { wv ->
            wv.settings.blockNetworkImage = dataSaverOn
        }
    }
    LaunchedEffect(adBlockerEnabled) {
        com.example.gecko.ZenGeckoManager.setAdBlockEnabled(appContext, adBlockerEnabled)
    }

    var wasInPipTransition by remember { mutableStateOf(false) }
    LaunchedEffect(uiState.isInPictureInPictureMode) {
        val enteringPip = uiState.isInPictureInPictureMode
        val exitingPip = !enteringPip && wasInPipTransition
        if (enteringPip) {
            wasInPipTransition = true
        } else if (exitingPip) {
            wasInPipTransition = false
        }
        if (enteringPip || exitingPip) {
            viewModel.suppressSidebarDuringTransition(2600L)
        }
        val shouldResumeMedia = (enteringPip || exitingPip) && viewModel.shouldAutoResumeMediaOnPip()
        com.example.gecko.ZenGeckoManager.onPipModeChanged(enteringPip)
        // Make the playing video fill the small PiP window; restore the page on exit.
        val mediaTabId = uiState.mediaPlaybackState.tabId
        val wv = if (mediaTabId.isNotBlank()) com.example.ui.components.ZenWebViewManager.get(mediaTabId) else null
        if (wv != null) {
            ZenWebViewController().apply { webView = wv }.setPipVideoMode(enteringPip)
        }
        primaryWebController.setPipVideoMode(enteringPip)
        secondaryWebController.setPipVideoMode(enteringPip)

        if (shouldResumeMedia) {
            repeat(4) {
                delay(220)
                if (!viewModel.shouldAutoResumeMediaOnPip()) return@LaunchedEffect
                val id = uiState.mediaPlaybackState.tabId.ifBlank { uiState.focusedTab?.id.orEmpty() }
                if (id.isNotBlank()) {
                    com.example.gecko.ZenGeckoManager.keepBackgroundSessionsActive()
                    com.example.gecko.ZenGeckoManager.setMediaPlaying(id, true)
                }
                val target = if (id.isNotBlank()) com.example.ui.components.ZenWebViewManager.get(id) else null
                if (target != null) {
                    ZenWebViewController().apply { webView = target }.setMediaPlaying(true)
                } else {
                    primaryWebController.setMediaPlaying(true)
                    secondaryWebController.setMediaPlaying(true)
                }
            }
        }
    }

    var showExtensionsMenuPopup by remember { mutableStateOf(false) }
    var activeExtensionPopup by remember { mutableStateOf<com.example.data.FirefoxExtensionEntity?>(null) }
    var activeAdmRequest by remember { mutableStateOf<com.example.downloads.AdmDownloadSubmission?>(null) }

    val handleSaveTabOffline: (TabEntity) -> Unit = remember(primaryWebController) {
        { tab ->
            if (tab.id == uiState.focusedTab?.id) {
                primaryWebController.capturePageHtmlForOffline { html ->
                    viewModel.saveTabForOffline(tab, html)
                }
            } else {
                viewModel.saveTabForOffline(tab, "")
            }
        }
    }

    // Storage Permissions Launcher for Downloads
    val storagePermissionLauncher = rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
    ) { _ -> }

    LaunchedEffect(activeAdmRequest) {
        if (activeAdmRequest != null) {
            runCatching {
                storagePermissionLauncher.launch(
                    arrayOf(
                        android.Manifest.permission.WRITE_EXTERNAL_STORAGE,
                        android.Manifest.permission.READ_EXTERNAL_STORAGE,
                        android.Manifest.permission.POST_NOTIFICATIONS
                    )
                )
            }
        }
    }

    val currentUiState by androidx.compose.runtime.rememberUpdatedState(uiState)
    val currentActiveController by androidx.compose.runtime.rememberUpdatedState(activeController)
    val hostView = androidx.compose.ui.platform.LocalView.current
    val mainActivity = LocalContext.current as? com.example.MainActivity

    val performGoBack: () -> Boolean = {
        val state = currentUiState
        val controller = currentActiveController
        val tab = state.focusedTab
        when {
            controller.geckoSession != null && controller.canGoBackGecko -> {
                controller.goBack()
                true
            }
            controller.geckoSession == null && controller.canGoBack() -> {
                controller.goBack()
                true
            }
            tab != null && viewModel.canTabHistoryGoBack(tab.id) -> {
                viewModel.navigateBackInTabHistory(tab.id)
            }
            else -> false
        }
    }

    // Predictive Back Handler:
    // Detects which edge triggered the system navigation back swipe (left edge -> swipe right,
    // right edge -> swipe left) to open the side panel or navigate back a page respectively.
    // Disabled during Picture-in-Picture so PiP gestures/transitions never open the sidebar.
    PredictiveBackHandler(enabled = !uiState.isInPictureInPictureMode && mainActivity?.isInPictureInPictureMode != true) { progress ->
        var capturedEdge = BACK_EDGE_NONE
        var initialTouchX: Float? = null
        try {
            progress.collect { backEvent ->
                val edge = backEvent.swipeEdge
                if (capturedEdge == BACK_EDGE_NONE &&
                    (edge == BackEventCompat.EDGE_LEFT || edge == BackEventCompat.EDGE_RIGHT)
                ) {
                    capturedEdge = edge
                }
                if (initialTouchX == null) {
                    initialTouchX = backEvent.touchX
                }
            }
            val fallbackEdge = mainActivity?.consumeRecentCancelledSwipeEdge() ?: BACK_EDGE_NONE
            val state = currentUiState
            val controller = currentActiveController
            val tab = state.focusedTab
            val canGoBackInPage = (controller.geckoSession != null && controller.canGoBackGecko) ||
                (controller.geckoSession == null && controller.canGoBack()) ||
                (tab != null && viewModel.canTabHistoryGoBack(tab.id)) ||
                state.canGoBack

            when {
                contextInfo != null -> contextInfo = null
                showTabOverview -> showTabOverview = false
                activeExtensionPopup != null -> activeExtensionPopup = null
                showExtensionsMenuPopup -> showExtensionsMenuPopup = false
                state.activeSheet != ActiveModalSheet.NONE -> viewModel.closeSheet()
                state.isBoxFullscreen -> viewModel.setBoxFullscreen(false)
                state.isAiFullscreen -> viewModel.setAiFullscreen(false)
                state.isCenterTopSearchPopupVisible -> viewModel.setCenterTopSearchPopupVisible(false)
                state.isFindInPageVisible -> viewModel.toggleFindInPage(false)
                state.isSidebarOpen && state.isSidebarBoxMode -> viewModel.setSidebarBoxMode(false)
                state.isSidebarOpen && state.isAiSidePanelOpen -> viewModel.setAiSidePanelOpen(false)
                state.isSidebarOpen -> viewModel.setSidebarOpen(false)
                else -> {
                    when (
                        resolveNavigationBackAction(
                            swipeEdge = capturedEdge,
                            touchX = initialTouchX,
                            viewportWidthPx = hostView.width,
                            recentCancelledEdge = fallbackEdge,
                            backSwipeMode = state.sidebarConfig.backSwipeSidebarMode,
                            horizontalSwipeMode = state.sidebarConfig.horizontalSwipeMode,
                            canGoBackInPage = canGoBackInPage
                        )
                    ) {
                        NavigationBackAction.OPEN_SIDEBAR -> {
                            val inPipNow = state.isInPictureInPictureMode || mainActivity?.isInPictureInPictureMode == true
                            if (!inPipNow) {
                                contextInfo = null
                                com.example.gecko.ZenGeckoManager.suppressContextMenuFor(2000L)
                                viewModel.setSidebarOpen(true)
                            }
                        }
                        NavigationBackAction.GO_BACK_PAGE -> {
                            if (!performGoBack()) {
                                viewModel.showBanner("Already at first page")
                            }
                        }
                        NavigationBackAction.NO_OP_AT_FIRST_PAGE -> {
                            viewModel.showBanner("Already at first page")
                        }
                    }
                }
            }
        } catch (e: CancellationException) {
            mainActivity?.consumeRecentCancelledSwipeEdge()
            throw e
        }
    }

    LaunchedEffect(uiState.statusBannerMessage) {
        if (uiState.statusBannerMessage != null) {
            delay(2200)
            viewModel.showBanner(null)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF000000))
            .testTag("zen_browser_root")
    ) {
        val isExpandedTablet = maxWidth >= 720.dp
        val sidebarPinnedOpen = isExpandedTablet && !uiState.isCompactFullscreen
        val sidebarCfg = uiState.sidebarConfig
        val density = LocalDensity.current
        val sidebarWidthPx = with(density) { sidebarCfg.widthMode.widthDp.dp.toPx() }
        val isRightSidebar = sidebarCfg.position == SidebarPosition.RIGHT

        val localView = androidx.compose.ui.platform.LocalView.current
        val viewportGraphicsLayer = androidx.compose.ui.graphics.rememberGraphicsLayer()
        var viewportWindowOffset by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }

        val primaryTab = if (uiState.isInPictureInPictureMode) {
            uiState.allTabs.firstOrNull { it.id == uiState.mediaPlaybackState.tabId } ?: uiState.activePrimaryTab
        } else {
            uiState.activePrimaryTab
        }
        val secondaryTab = uiState.activeSecondaryTab
        val activeTabIds = remember(primaryTab?.id, secondaryTab?.id, uiState.isSplitViewEnabled) {
            setOfNotNull(primaryTab?.id, if (uiState.isSplitViewEnabled) secondaryTab?.id else null)
        }
        val isComposeOnlyViewport = isComposeOnlyTab(primaryTab) &&
            (!uiState.isSplitViewEnabled || isComposeOnlyTab(secondaryTab))
        val currentTabSnapshotKey = "${primaryTab?.id.orEmpty()}|${primaryTab?.url.orEmpty()}|${uiState.isSplitViewEnabled}|${secondaryTab?.url.orEmpty()}"

        val allCachedWebViews = com.example.ui.components.ZenWebViewManager.getAllWebViews()
        val backgroundWebViews = remember(allCachedWebViews.keys.toSet(), activeTabIds) {
            allCachedWebViews.filterKeys { !activeTabIds.contains(it) }
        }
        val openGeckoTabIds = com.example.gecko.ZenGeckoManager.getOpenSessionTabIds()
        val backgroundGeckoTabIds = remember(openGeckoTabIds, activeTabIds) {
            openGeckoTabIds.filter { !activeTabIds.contains(it) }
        }

        if (backgroundWebViews.isNotEmpty() || backgroundGeckoTabIds.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .size(1.dp)
                    .graphicsLayer { alpha = 0.001f }
            ) {
                backgroundWebViews.forEach { (bgTabId, bgWebView) ->
                    androidx.compose.runtime.key("bg_wv_$bgTabId") {
                        androidx.compose.ui.viewinterop.AndroidView(
                            factory = {
                                (bgWebView.parent as? android.view.ViewGroup)?.removeView(bgWebView)
                                bgWebView
                            },
                            update = { _ -> },
                            modifier = Modifier.size(1.dp)
                        )
                    }
                }
                backgroundGeckoTabIds.forEach { bgTabId ->
                    androidx.compose.runtime.key("bg_gv_$bgTabId") {
                        androidx.compose.ui.viewinterop.AndroidView(
                            factory = { ctx ->
                                org.mozilla.geckoview.GeckoView(ctx).apply {
                                    com.example.gecko.ZenGeckoManager.attachSessionToView(bgTabId, this)
                                }
                            },
                            update = { gv ->
                                if (!activeTabIds.contains(bgTabId)) {
                                    com.example.gecko.ZenGeckoManager.attachSessionToView(bgTabId, gv)
                                }
                            },
                            modifier = Modifier.size(1.dp)
                        )
                    }
                }
            }
        }

        // Scale the backdrop blur dynamically with the Side Panel Blur Slider (0% = 0dp, 50% default = 18dp, 100% = 36dp)
        val targetBackdropBlur = (sidebarCfg.glassBlurIntensity * 36f).dp
        val popupBlurRadius by animateDpAsState(
            targetValue = if (uiState.isCenterTopSearchPopupVisible) targetBackdropBlur else 0.dp,
            label = "center_popup_backdrop_blur"
        )
        // Use the immediate target blur radius when the Side Panel is open so the blur never drops to 0 during animations or recompositions
        val activeSidebarBlurRadius = if (sidebarCfg.glassBlurIntensity > 0.01f) targetBackdropBlur else 0.dp

        // Side panel backdrop. PixelCopy is used (not the Compose layer) so GeckoView's hardware surface is included.
        // Compose-only screens (zen://home, default homescreen, zen://search, zen://offline) on Android 12+ use
        // live GPU RenderEffect over the active viewportGraphicsLayer so blur never stalls or turns blank.
        var backdropSnapshot by remember { mutableStateOf<com.example.ui.blur.ZenBackdropSnapshot?>(null) }
        var backdropSnapshotTabKey by remember { mutableStateOf<String?>(null) }
        var softwareBlurredBackdrop by remember { mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }
        val blurEnabled = sidebarCfg.glassBlurIntensity > 0.01f
        val supportsGpuRenderEffect = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S

        LaunchedEffect(
            blurEnabled,
            sidebarPinnedOpen,
            uiState.isSidebarOpen,
            uiState.isBoxFullscreen,
            uiState.isAiFullscreen,
            uiState.isInPictureInPictureMode,
            currentTabSnapshotKey,
            isComposeOnlyViewport,
            uiState.pageLoadingProgress,
            sidebarCfg.homeScreenStyle,
            sidebarCfg.startPageGradientId,
            sidebarCfg.startPageImageUri,
            sidebarCfg.startPageBrightness,
            sidebarCfg.zenCustomText
        ) {
            if (sidebarPinnedOpen || (isComposeOnlyViewport && supportsGpuRenderEffect)) {
                backdropSnapshot = null
                backdropSnapshotTabKey = null
                return@LaunchedEffect
            }
            if (!blurEnabled || uiState.isSidebarOpen || uiState.isBoxFullscreen || uiState.isAiFullscreen || uiState.isInPictureInPictureMode) return@LaunchedEffect
            delay(
                when {
                    uiState.pageLoadingProgress in 1..99 -> 450L
                    isComposeOnlyViewport -> 80L
                    else -> 220L
                }
            )
            val full = captureWindowWithSurfacesOrNull(localView) ?: return@LaunchedEffect
            val snapshot = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                com.example.ui.blur.ZenBackdropBlur.toValidSnapshotOrNull(full).also {
                    if (it == null || full !== it.bitmap) full.recycle()
                }
            }
            if (snapshot != null) {
                backdropSnapshot = snapshot
                backdropSnapshotTabKey = currentTabSnapshotKey
            }
        }

        LaunchedEffect(backdropSnapshot, sidebarCfg.glassBlurIntensity, blurEnabled, isComposeOnlyViewport) {
            if (!blurEnabled || (isComposeOnlyViewport && supportsGpuRenderEffect)) {
                softwareBlurredBackdrop = null
                return@LaunchedEffect
            }
            val snapshot = backdropSnapshot ?: return@LaunchedEffect
            val sigmaPx = (sidebarCfg.glassBlurIntensity * 36f * density.density).coerceAtLeast(1f)
            val blurred = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                com.example.ui.blur.ZenBackdropBlur.blur(snapshot, sigmaPx)
            }
            softwareBlurredBackdrop = blurred.asImageBitmap()
        }

        val latestBlurIntensity by androidx.compose.runtime.rememberUpdatedState(sidebarCfg.glassBlurIntensity)
        val latestBackdropSnapshot by androidx.compose.runtime.rememberUpdatedState(backdropSnapshot)
        val latestBackdropTabKey by androidx.compose.runtime.rememberUpdatedState(backdropSnapshotTabKey)
        val hasActiveDownloadPill = uiState.activeDownloadPill != null
        LaunchedEffect(
            blurEnabled,
            uiState.isSidebarOpen,
            uiState.isBoxFullscreen,
            uiState.isAiFullscreen,
            hasActiveDownloadPill,
            sidebarPinnedOpen,
            uiState.isInPictureInPictureMode,
            currentTabSnapshotKey,
            isComposeOnlyViewport
        ) {
            if (!blurEnabled || uiState.isInPictureInPictureMode) {
                return@LaunchedEffect
            }
            if (isComposeOnlyViewport && supportsGpuRenderEffect && !hasVisibleSurfaceView(localView.rootView)) {
                softwareBlurredBackdrop = null
                return@LaunchedEffect
            }
            if (!uiState.isSidebarOpen && !sidebarPinnedOpen && !uiState.isBoxFullscreen && !uiState.isAiFullscreen && !hasActiveDownloadPill) {
                return@LaunchedEffect
            }
            if (softwareBlurredBackdrop != null && !isComposeOnlyViewport) {
                delay(80L)
            }
            while (currentCoroutineContext().isActive) {
                val sigmaPx = (latestBlurIntensity * 36f * density.density).coerceAtLeast(1f)
                val liveSurfaceSnap = captureLiveSurfaceBackdropSnapshotOrNull(
                    localView.rootView,
                    latestBackdropSnapshot
                )
                if (liveSurfaceSnap != null) {
                    val blurred = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                        com.example.ui.blur.ZenBackdropBlur.blur(liveSurfaceSnap, sigmaPx)
                    }
                    liveSurfaceSnap.bitmap.recycle()
                    softwareBlurredBackdrop = blurred.asImageBitmap()
                    delay(65L)
                } else if (!hasVisibleSurfaceView(localView.rootView)) {
                    if (isComposeOnlyViewport && supportsGpuRenderEffect) {
                        softwareBlurredBackdrop = null
                        return@LaunchedEffect
                    }
                    val layerBmp = runCatching {
                        viewportGraphicsLayer.toImageBitmap().asAndroidBitmap()
                    }.getOrNull()
                    val validSnap = if (layerBmp != null && layerBmp.width > 0 && layerBmp.height > 0) {
                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                            com.example.ui.blur.ZenBackdropBlur.toValidSnapshotOrNull(layerBmp).also {
                                if (it == null || it.bitmap !== layerBmp) layerBmp.recycle()
                            }
                        }
                    } else {
                        layerBmp?.recycle()
                        null
                    }
                    if (validSnap != null) {
                        val blurred = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                            com.example.ui.blur.ZenBackdropBlur.blur(validSnap, sigmaPx).also {
                                validSnap.bitmap.recycle()
                            }
                        }
                        softwareBlurredBackdrop = blurred.asImageBitmap()
                    } else if (softwareBlurredBackdrop == null || latestBackdropTabKey != currentTabSnapshotKey) {
                        val fallbackSnap = latestBackdropSnapshot?.takeIf { latestBackdropTabKey == currentTabSnapshotKey }
                        if (fallbackSnap != null) {
                            val blurred = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                                com.example.ui.blur.ZenBackdropBlur.blur(fallbackSnap, sigmaPx)
                            }
                            softwareBlurredBackdrop = blurred.asImageBitmap()
                        } else if (isComposeOnlyViewport && latestBackdropTabKey != currentTabSnapshotKey) {
                            // Never leave a closed/unloaded website's blurred snapshot stuck behind the homescreen
                            softwareBlurredBackdrop = null
                        }
                    }
                    delay(110L)
                } else {
                    if (softwareBlurredBackdrop == null) {
                        val fallbackSnap = latestBackdropSnapshot
                        if (fallbackSnap != null) {
                            val blurred = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                                com.example.ui.blur.ZenBackdropBlur.blur(fallbackSnap, sigmaPx)
                            }
                            softwareBlurredBackdrop = blurred.asImageBitmap()
                        }
                    }
                    delay(95L)
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .blur(popupBlurRadius)
        ) {
            if (sidebarPinnedOpen && sidebarCfg.position == SidebarPosition.LEFT && !uiState.isInPictureInPictureMode) {
                ZenSidebarPanel(
                    uiState = uiState,
                    onSelectWorkspace = viewModel::selectWorkspace,
                    onSelectTab = viewModel::selectTab,
                    onCreateNewTab = viewModel::onNewTabButtonClicked,
                    onNewTabSwipeGesture = viewModel::handleNewTabSwipeGesture,
                    onTabSwipeGesture = viewModel::performTabSwipeAction,
                    onUnloadTab = viewModel::unloadTab,
                    onCloseTab = viewModel::closeTab,
                    onTogglePinTab = viewModel::togglePinTab,
                    onToggleBookmarkTab = viewModel::toggleBookmarkTab,
                    onToggleEssentialTab = viewModel::toggleEssentialTab,
                    onDuplicateTab = viewModel::duplicateTab,
                    onSaveTabOffline = handleSaveTabOffline,
                    onMoveTabToWorkspace = viewModel::moveTabToWorkspace,
                    onReorderTabs = viewModel::reorderTabs,
                    onMergeTabsIntoSplitView = viewModel::openSplitViewWithTabs,
                    onConfirmSplitWithHomepage = viewModel::confirmSplitSelectionWithHomepageIfSingle,
                    onCancelSplitSelection = viewModel::cancelSplitTabSelection,
                    onGoBack = { performGoBack() },
                    onGoForward = { activeController.goForward() },
                    canGoBack = activeController.canGoBack() || uiState.canGoBack,
                    canGoForward = activeController.canGoForward() || uiState.canGoForward,
                    onGetBackHistory = {
                        val fromWeb = activeController.getBackHistory()
                        if (fromWeb.isNotEmpty()) fromWeb else {
                            val curTabId = uiState.focusedTab?.id
                            if (curTabId != null) viewModel.getTabHistoryEntries(curTabId) else emptyList()
                        }
                    },
                    onNavigateHistoryOffset = { offset ->
                        activeController.navigateToHistoryOffset(offset)
                    },
                    onReload = { activeController.reload() },
                    onGoHome = { viewModel.navigateFocusedTab("zen://home") },
                    onOpenGlance = { viewModel.openGlance(null) },
                    onNavigateUrl = viewModel::navigateFocusedTab,
                    onClearSidebarSearchFocusRequest = viewModel::clearSidebarSearchFocusRequest,
                    onOpenSheet = viewModel::openSheet,
                    onOpenExtensions = { showExtensionsMenuPopup = true },
                    onToggleSplitView = { viewModel.toggleSplitView() },
                    onToggleReaderMode = viewModel::toggleReaderMode,
                    onToggleCompactMode = viewModel::toggleCompactFullscreen,
                    onToggleDesktopMode = viewModel::toggleDesktopMode,
                    onToggleMediaPlayPause = onToggleMediaPlayPause,
                    onToggleMediaMute = onToggleMediaMute,
                    onSeekMediaBy = onSeekMediaBy,
                    onDismissMediaBar = onDismissMediaBar,
                    onCloseAllWorkspaceTabs = { viewModel.closeAllTabsInWorkspace() },
                    onOpenTabOverview = { viewModel.setSidebarOpen(false); showTabOverview = true },
                    onClearUnpinnedTabs = {
                        viewModel.clearBrowsingDataAndUnpinnedTabs {
                            primaryWebController.clearWebData()
                            secondaryWebController.clearWebData()
                        }
                    },
                    onClearRecentHistory = viewModel::clearRecentHistory,
                    onClearAllHistory = viewModel::clearAllHistory,
                    onDeleteHistoryEntry = viewModel::deleteHistoryEntry,
                    onToggleBoxMode = viewModel::toggleSidebarBoxMode,
                    onToggleBoxFullscreen = viewModel::toggleBoxFullscreen,
                    onSelectBoxTab = viewModel::selectSidebarBoxTab,
                    onOpenInNewTab = { url -> viewModel.createNewTab(initialInput = url, switchToTab = true) },
                    onCreateNewTabInWorkspace = viewModel::createNewTabInWorkspace,
                    onDeleteDownloadItem = viewModel::deleteDownloadItem,
                    onPauseDownload = viewModel::pauseDownload,
                    onResumeDownload = viewModel::resumeDownload,
                    onCancelDownload = viewModel::cancelDownload,
                    onClearAllDownloads = viewModel::clearAllDownloads,
                    onOpenOfflinePage = viewModel::openOfflinePage,
                    onDeleteOfflinePage = viewModel::deleteOfflinePage,
                    onClearAllOfflinePages = viewModel::clearAllOfflinePages,
                    onSaveCurrentPageOffline = {
                        activeController.capturePageHtmlForOffline { html ->
                            viewModel.saveCurrentPageForOffline(uiState.focusedTab?.id ?: "", html)
                        }
                    },
                    onToggleAiSidePanel = viewModel::toggleAiSidePanel,
                    onSelectAiProvider = viewModel::selectAiProvider,
                    onCloseAiSidePanel = { viewModel.setAiSidePanelOpen(false) },
                    onToggleAiFullscreen = viewModel::toggleAiFullscreen,
                    onTranslatePage = viewModel::translateFocusedTab,
                    onOpenMediaInGlance = {
                        val mediaUrl = uiState.allTabs.firstOrNull { it.id == uiState.mediaPlaybackState.tabId }?.url
                            ?: uiState.focusedTab?.url
                        viewModel.openGlance(mediaUrl)
                    },
                    onSetTabFolder = viewModel::setTabFolder,
                    onShareFocusedTab = {
                        val focused = uiState.focusedTab
                        val u = focused?.url.orEmpty()
                        if (u.isNotBlank() && u != "zen://home") {
                            viewModel.openShareSheet(u, focused?.title ?: "")
                        }
                    },
                    onOpenQrScanner = {
                        viewModel.setSidebarOpen(false)
                        viewModel.setQrScannerVisible(true)
                    },
                    onOpenSiteInfo = {
                        viewModel.setSidebarOpen(false)
                        viewModel.setSiteInfoSheetVisible(true)
                    },
                    viewportGraphicsLayer = viewportGraphicsLayer,
                    viewportWindowOffset = viewportWindowOffset,
                    isPinnedSidebar = true,
                    softwareBlurredBackdrop = softwareBlurredBackdrop
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(Color.Black)
                    .onGloballyPositioned { coords ->
                        if (coords.isAttached) {
                            viewportWindowOffset = coords.localToWindow(androidx.compose.ui.geometry.Offset.Zero)
                        }
                    }
                    .drawWithContent {
                        viewportGraphicsLayer.record {
                            this@drawWithContent.drawContent()
                        }
                        if (isComposeOnlyViewport) {
                            drawLayer(viewportGraphicsLayer)
                        } else {
                            drawContent()
                        }
                    }
            ) {
                // Top Toolbar (when configured to Top)
                if (!uiState.isInPictureInPictureMode && !uiState.isCompactFullscreen && sidebarCfg.urlBarPosition == UrlBarPosition.TOP) {
                    @Suppress("DEPRECATION")
                    val clipboardMgr = androidx.compose.ui.platform.LocalClipboardManager.current
                    FirefoxToolbar(
                        uiState = uiState,
                        isTopBar = true,
                        suggestions = uiState.searchSuggestions,
                        onFetchSuggestions = viewModel::fetchSearchSuggestions,
                        onClearSuggestions = viewModel::clearSearchSuggestions,
                        onToggleSidebar = viewModel::toggleSidebar,
                        onNavigateUrl = { url ->
                            viewModel.clearSearchSuggestions()
                            viewModel.navigateFocusedTab(url)
                        },
                        onSelectSearchOption = viewModel::setOneTimeSearchOption,
                        onSelectOpenTab = viewModel::selectTab,
                        onCopyCalculatorResult = { res ->
                            clipboardMgr.setText(androidx.compose.ui.text.AnnotatedString(res))
                            viewModel.showBanner("Copied: $res")
                        },
                        onGoBack = { performGoBack() },
                        onGoForward = { activeController.goForward() },
                        canGoBack = activeController.canGoBack() || uiState.canGoBack,
                        canGoForward = activeController.canGoForward() || uiState.canGoForward,
                        onReload = { activeController.reload() },
                        onGoHome = { viewModel.navigateFocusedTab("zen://home") },
                        onOpenPrivacy = { viewModel.openSheet(ActiveModalSheet.PRIVACY_SHIELD) },
                        onOpenSiteInfo = { viewModel.setSiteInfoSheetVisible(true) },
                        onOpenShareSheet = {
                            val focused = uiState.focusedTab
                            val u = focused?.url.orEmpty()
                            if (u.isNotBlank() && u != "zen://home") {
                                viewModel.openShareSheet(u, focused?.title ?: "")
                            }
                        },
                        onOpenQrScanner = { viewModel.setQrScannerVisible(true) },
                        onSwipeSwitchTab = { next -> viewModel.switchToAdjacentTab(next) },
                        onOpenExtensions = { showExtensionsMenuPopup = true },
                        onOpenExtensionPopup = { ext ->
                            activeExtensionPopup = ext
                            showExtensionsMenuPopup = false
                        },
                        onToggleReader = viewModel::toggleReaderMode,
                        onToggleDesktopMode = viewModel::toggleDesktopMode,
                        onOpenMediaCapture = { viewModel.openSheet(ActiveModalSheet.MEDIA_CAPTURE) },
                        onOpenAdm = { viewModel.openSheet(ActiveModalSheet.ADVANCED_DOWNLOAD_MANAGER) }
                    )
                } else if (!uiState.isInPictureInPictureMode && !uiState.isCompactFullscreen) {
                    // When not in fullscreen mode and there is no top toolbar (Single Toolbar / Sidebar Only mode, or Bottom Toolbar mode),
                    // provide minimum overhead so the webpage and UI elements are placed just below the status bar
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsTopHeight(WindowInsets.statusBars)
                    )
                }

                if (uiState.pageLoadingProgress in 1..99) {
                    LinearProgressIndicator(
                        progress = { uiState.pageLoadingProgress / 100f },
                        color = Color(0xFFE4E4E7),
                        trackColor = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                    )
                }

                AnimatedVisibility(visible = uiState.isFindInPageVisible) {
                    FindInPageBar(
                        query = uiState.findInPageQuery,
                        currentMatch = uiState.findInPageCurrent,
                        totalMatches = uiState.findInPageTotal,
                        matchCase = uiState.findInPageMatchCase,
                        onQueryChange = {
                            viewModel.updateFindInPageQuery(it)
                            activeController.findInPage(it)
                        },
                        onStepBackward = { viewModel.stepFindInPage(backward = true) },
                        onStepForward = { viewModel.stepFindInPage(backward = false) },
                        onToggleMatchCase = viewModel::toggleFindInPageMatchCase,
                        onClose = { viewModel.toggleFindInPage(false) }
                    )
                }

                // Web Viewport Area
                var viewportCoords by remember { mutableStateOf<androidx.compose.ui.layout.LayoutCoordinates?>(null) }
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .onGloballyPositioned { viewportCoords = it }
                        .pointerInput(Unit) {
                            awaitPointerEventScope {
                                while (true) {
                                    val event = awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Initial)
                                    val change = event.changes.firstOrNull()
                                    if (change != null && event.type == androidx.compose.ui.input.pointer.PointerEventType.Press) {
                                        val c = viewportCoords
                                        if (c != null && c.isAttached) {
                                            runCatching {
                                                viewModel.recordDownloadOriginScreenPos(c.localToScreen(change.position))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                ) {
                    val totalHeightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)

                    LaunchedEffect(primaryTab?.id) {
                        viewModel.noteTabSwitch()
                    }

                    if (primaryTab != null) {
                        if (!uiState.isInPictureInPictureMode && uiState.isSplitViewEnabled && secondaryTab != null) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Box(
                                    modifier = Modifier
                                        .weight(uiState.splitRatio)
                                        .fillMaxWidth()
                                        .padding(2.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .border(
                                            width = 1.5.dp,
                                            color = if (uiState.focusedPane == FocusedPane.PRIMARY) {
                                                Color(0xFFF4F4F6)
                                            } else {
                                                Color(0xFF222226)
                                            },
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                ) {
                                    androidx.compose.runtime.key(primaryTab.id) {
                                        ZenWebPaneView(
                                            tab = primaryTab,
                                            uiState = uiState,
                                            controller = primaryWebController,
                                            isFocusedPane = uiState.focusedPane == FocusedPane.PRIMARY,
                                            onFocusPane = { viewModel.setFocusedPane(FocusedPane.PRIMARY) },
                                            onNavigateUrl = viewModel::navigateFocusedTab,
                                            onReloadUnloadedTab = { viewModel.selectTab(it.id) },
                                            onPageVisited = { url, title ->
                                                viewModel.onWebPageVisited(primaryTab.id, url, title)
                                            },
                                            onProgressChanged = viewModel::updateNavigationProgress,
                                            onTrackerBlocked = viewModel::onTrackerBlocked,
                                            onMediaStateChanged = viewModel::updateMediaPlaybackState,
                                            onInstallExtensionFromAmo = viewModel::installExtensionFromAmoPage,
                                            onAddHomeShortcut = viewModel::addHomeShortcut,
                                            onUpdateHomeShortcut = viewModel::updateHomeShortcut,
                                            onDeleteHomeShortcut = viewModel::deleteHomeShortcut,
                                            onUpdateCustomTextPosition = { x, y ->
                                                viewModel.updateStartPageAppearance(
                                                    zenCustomTextXFraction = x,
                                                    zenCustomTextYFraction = y
                                                )
                                            },
                                            onOpenSheet = viewModel::openSheet,
                                            onToggleSplitView = { viewModel.toggleSplitView() },
                                            onOpenGlance = viewModel::openGlance,
                                            onOpenInNewTab = { url, forceSwitch -> viewModel.openLinkInNewTab(url, forceSwitch = forceSwitch) },
                                            onOpenInPrivateTab = { url -> viewModel.openLinkInNewTab(url, isPrivate = true) },
                                            onUpdateSwitchToNewTabImmediately = viewModel::updateSwitchToNewTabImmediately,
                                            onPopTabHistory = viewModel::popTabHistory,
                                            onPopTabForward = viewModel::popTabForward,
                                            onPopTabHistoryOffset = viewModel::popTabHistoryOffset,
                                            onGetTabHistoryEntries = viewModel::getTabHistoryEntries,
                                            onOpenSidebar = if (uiState.isInPictureInPictureMode) ({}) else ({ viewModel.setSidebarOpen(true) }),
                                            onSavePassword = viewModel::insertPassword,
                                            onPendingPasswordAttempt = viewModel::onPendingLoginSubmit,
                                            onSavePasswordCandidate = viewModel::onLoginSuccessConfirmed,
                                            onStartAdmDownloadRequest = { activeAdmRequest = it },
                                            onSecurityChanged = viewModel::onTabSecurityChanged,
                                            onArticleTextForTts = viewModel::onArticleTextForTts,
                                            onRefreshHomeFeed = viewModel::refreshHomeFeedIfPermitted,
                                            onHomeLocationPermissionResult = viewModel::onHomeLocationPermissionResult,
                                            onDismissHomeLocationPrompt = viewModel::dismissHomeLocationPromptForSession,
                                            onSelectSearchOption = viewModel::setOneTimeSearchOption
                                        )
                                    }
                                }

                                SplitViewDividerBar(
                                    primaryTitle = primaryTab.title,
                                    secondaryTitle = secondaryTab.title,
                                    focusedPane = uiState.focusedPane,
                                    onDragDelta = { deltaY ->
                                        val deltaFraction = deltaY / totalHeightPx
                                        viewModel.setSplitRatio(uiState.splitRatio + deltaFraction)
                                    },
                                    onSwapPanes = viewModel::swapSplitPanes,
                                    onPickDifferentTab = { viewModel.openSheet(ActiveModalSheet.SPLIT_TAB_PICKER) },
                                    onCloseSplit = { viewModel.toggleSplitView() }
                                )

                                Box(
                                    modifier = Modifier
                                        .weight(1f - uiState.splitRatio)
                                        .fillMaxWidth()
                                        .padding(2.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .border(
                                            width = 1.5.dp,
                                            color = if (uiState.focusedPane == FocusedPane.SECONDARY) {
                                                Color(0xFFF4F4F6)
                                            } else {
                                                Color(0xFF222226)
                                            },
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                ) {
                                    androidx.compose.runtime.key(secondaryTab.id) {
                                        ZenWebPaneView(
                                            tab = secondaryTab,
                                            uiState = uiState,
                                            controller = secondaryWebController,
                                            isFocusedPane = uiState.focusedPane == FocusedPane.SECONDARY,
                                            onFocusPane = { viewModel.setFocusedPane(FocusedPane.SECONDARY) },
                                            onNavigateUrl = viewModel::navigateFocusedTab,
                                            onReloadUnloadedTab = { viewModel.selectTab(it.id) },
                                            onPageVisited = { url, title ->
                                                viewModel.onWebPageVisited(secondaryTab.id, url, title)
                                            },
                                            onProgressChanged = viewModel::updateNavigationProgress,
                                            onTrackerBlocked = viewModel::onTrackerBlocked,
                                            onMediaStateChanged = viewModel::updateMediaPlaybackState,
                                            onInstallExtensionFromAmo = viewModel::installExtensionFromAmoPage,
                                            onAddHomeShortcut = viewModel::addHomeShortcut,
                                            onUpdateHomeShortcut = viewModel::updateHomeShortcut,
                                            onDeleteHomeShortcut = viewModel::deleteHomeShortcut,
                                            onUpdateCustomTextPosition = { x, y ->
                                                viewModel.updateStartPageAppearance(
                                                    zenCustomTextXFraction = x,
                                                    zenCustomTextYFraction = y
                                                )
                                            },
                                            onOpenSheet = viewModel::openSheet,
                                            onToggleSplitView = { viewModel.toggleSplitView() },
                                            onOpenGlance = viewModel::openGlance,
                                            onOpenInNewTab = { url, forceSwitch -> viewModel.openLinkInNewTab(url, forceSwitch = forceSwitch) },
                                            onOpenInPrivateTab = { url -> viewModel.openLinkInNewTab(url, isPrivate = true) },
                                            onUpdateSwitchToNewTabImmediately = viewModel::updateSwitchToNewTabImmediately,
                                            onPopTabHistory = viewModel::popTabHistory,
                                            onPopTabForward = viewModel::popTabForward,
                                            onPopTabHistoryOffset = viewModel::popTabHistoryOffset,
                                            onGetTabHistoryEntries = viewModel::getTabHistoryEntries,
                                            onOpenSidebar = if (uiState.isInPictureInPictureMode) ({}) else ({ viewModel.setSidebarOpen(true) }),
                                            onSavePassword = viewModel::insertPassword,
                                            onPendingPasswordAttempt = viewModel::onPendingLoginSubmit,
                                            onSavePasswordCandidate = viewModel::onLoginSuccessConfirmed,
                                            onStartAdmDownloadRequest = { activeAdmRequest = it },
                                            onSecurityChanged = viewModel::onTabSecurityChanged,
                                            onArticleTextForTts = viewModel::onArticleTextForTts,
                                            onRefreshHomeFeed = viewModel::refreshHomeFeedIfPermitted,
                                            onHomeLocationPermissionResult = viewModel::onHomeLocationPermissionResult,
                                            onDismissHomeLocationPrompt = viewModel::dismissHomeLocationPromptForSession,
                                            onSelectSearchOption = viewModel::setOneTimeSearchOption
                                        )
                                    }
                                }
                            }
                        } else {
                            androidx.compose.runtime.key(primaryTab.id) {
                                ZenWebPaneView(
                                    tab = primaryTab,
                                    uiState = uiState,
                                    controller = primaryWebController,
                                    isFocusedPane = true,
                                    onFocusPane = {},
                                    onNavigateUrl = viewModel::navigateFocusedTab,
                                    onReloadUnloadedTab = { viewModel.selectTab(it.id) },
                                    onPageVisited = { url, title ->
                                        viewModel.onWebPageVisited(primaryTab.id, url, title)
                                    },
                                    onProgressChanged = viewModel::updateNavigationProgress,
                                    onTrackerBlocked = viewModel::onTrackerBlocked,
                                    onMediaStateChanged = viewModel::updateMediaPlaybackState,
                                    onInstallExtensionFromAmo = viewModel::installExtensionFromAmoPage,
                                    onAddHomeShortcut = viewModel::addHomeShortcut,
                                    onUpdateHomeShortcut = viewModel::updateHomeShortcut,
                                    onDeleteHomeShortcut = viewModel::deleteHomeShortcut,
                                    onUpdateCustomTextPosition = { x, y ->
                                        viewModel.updateStartPageAppearance(
                                            zenCustomTextXFraction = x,
                                            zenCustomTextYFraction = y
                                        )
                                    },
                                    onOpenSheet = viewModel::openSheet,
                                    onToggleSplitView = { viewModel.toggleSplitView() },
                                    onOpenGlance = viewModel::openGlance,
                                    onOpenInNewTab = { url, forceSwitch -> viewModel.openLinkInNewTab(url, forceSwitch = forceSwitch) },
                                    onOpenInPrivateTab = { url -> viewModel.openLinkInNewTab(url, isPrivate = true) },
                                    onUpdateSwitchToNewTabImmediately = viewModel::updateSwitchToNewTabImmediately,
                                    onPopTabHistory = viewModel::popTabHistory,
                                    onPopTabForward = viewModel::popTabForward,
                                    onPopTabHistoryOffset = viewModel::popTabHistoryOffset,
                                    onGetTabHistoryEntries = viewModel::getTabHistoryEntries,
                                    onOpenSidebar = if (uiState.isInPictureInPictureMode) ({}) else ({ viewModel.setSidebarOpen(true) }),
                                    onSavePassword = viewModel::insertPassword,
                                    onPendingPasswordAttempt = viewModel::onPendingLoginSubmit,
                                    onSavePasswordCandidate = viewModel::onLoginSuccessConfirmed,
                                    onStartAdmDownloadRequest = { activeAdmRequest = it },
                                    onSecurityChanged = viewModel::onTabSecurityChanged,
                                    onArticleTextForTts = viewModel::onArticleTextForTts,
                                    onRefreshHomeFeed = viewModel::refreshHomeFeedIfPermitted,
                                    onHomeLocationPermissionResult = viewModel::onHomeLocationPermissionResult,
                                    onDismissHomeLocationPrompt = viewModel::dismissHomeLocationPromptForSession,
                                    onSelectSearchOption = viewModel::setOneTimeSearchOption
                                )
                            }
                        }
                    } else {
                        androidx.compose.runtime.DisposableEffect(Unit) {
                            primaryWebController.webView = null
                            primaryWebController.geckoSession = null
                            primaryWebController.onGoBackFallback = null
                            secondaryWebController.webView = null
                            secondaryWebController.geckoSession = null
                            secondaryWebController.onGoBackFallback = null
                            viewModel.updateNavigationProgress(100, false, false)
                            onDispose {}
                        }
                        com.example.ui.components.ZenHomeStartPage(
                            uiState = uiState,
                            isPrivateTab = uiState.activeWorkspace?.isPrivate == true,
                            onNavigateUrl = viewModel::navigateFocusedTab,
                            onAddHomeShortcut = viewModel::addHomeShortcut,
                            onUpdateHomeShortcut = viewModel::updateHomeShortcut,
                            onDeleteHomeShortcut = viewModel::deleteHomeShortcut,
                            onUpdateCustomTextPosition = { x, y ->
                                viewModel.updateStartPageAppearance(
                                    zenCustomTextXFraction = x,
                                    zenCustomTextYFraction = y
                                )
                            },
                            onOpenStartPageCustomizer = { viewModel.openSheet(ActiveModalSheet.START_PAGE_CUSTOMIZER) },
                            onOpenSidebar = if (uiState.isInPictureInPictureMode) ({}) else ({ viewModel.setSidebarOpen(true) }),
                            onRefreshHomeFeed = viewModel::refreshHomeFeedIfPermitted,
                            onHomeLocationPermissionResult = viewModel::onHomeLocationPermissionResult,
                            onDismissHomeLocationPrompt = viewModel::dismissHomeLocationPromptForSession,
                            onSelectSearchOption = viewModel::setOneTimeSearchOption,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Customizable Side Edge Bar (No Exit Compact floating button; just the adjustable bar unless hidden in Compact Mode)
                    val isRightSide = sidebarCfg.position == SidebarPosition.RIGHT
                    val showEdgeBar = !sidebarPinnedOpen && !uiState.isInPictureInPictureMode &&
                        !sidebarCfg.hideEdgeBarAlways &&
                        !(uiState.isCompactFullscreen && sidebarCfg.hideEdgeBarInCompactMode)

                    if (showEdgeBar) {
                        val barHeightDp = sidebarCfg.edgeBarLengthDp.dp
                        val barWidthDp = sidebarCfg.edgeBarWidthDp.dp
                        val maxOffsetPx = (constraints.maxHeight - with(androidx.compose.ui.platform.LocalDensity.current) { barHeightDp.toPx() })
                            .coerceAtLeast(0f)
                        val yOffsetPx = (maxOffsetPx * sidebarCfg.edgeBarVerticalOffsetFraction).roundToInt()

                        Box(
                            modifier = Modifier
                                .align(if (isRightSide) Alignment.TopEnd else Alignment.TopStart)
                                .offset { IntOffset(0, yOffsetPx) }
                                .width(32.dp)
                                .height(barHeightDp.coerceAtLeast(48.dp))
                                .clickable {
                                    contextInfo = null
                                    com.example.gecko.ZenGeckoManager.suppressContextMenuFor(2000L)
                                    viewModel.toggleSidebar()
                                }
                                .pointerInput(isRightSide) {
                                    detectHorizontalDragGestures { change, dragAmount ->
                                        change.consume()
                                        contextInfo = null
                                        com.example.gecko.ZenGeckoManager.suppressContextMenuFor(2000L)
                                        if ((!isRightSide && dragAmount > 12f) || (isRightSide && dragAmount < -12f)) {
                                            viewModel.setSidebarOpen(true)
                                        }
                                    }
                                }
                                .testTag("sidebar_edge_pill_handle"),
                            contentAlignment = if (isRightSide) Alignment.CenterEnd else Alignment.CenterStart
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(barWidthDp.coerceAtLeast(5.dp))
                                    .height(barHeightDp)
                                    .clip(
                                        RoundedCornerShape(
                                            topStart = if (isRightSide) 4.dp else 0.dp,
                                            bottomStart = if (isRightSide) 4.dp else 0.dp,
                                            topEnd = if (isRightSide) 0.dp else 4.dp,
                                            bottomEnd = if (isRightSide) 0.dp else 4.dp
                                        )
                                    )
                                    .background(Color(0xFF8E8E93).copy(alpha = 0.85f))
                            )
                        }
                    }
                }

                // Bottom Toolbar (Default)
                if (!uiState.isInPictureInPictureMode && !uiState.isCompactFullscreen && sidebarCfg.urlBarPosition == UrlBarPosition.BOTTOM) {
                    @Suppress("DEPRECATION")
                    val clipboardMgr = androidx.compose.ui.platform.LocalClipboardManager.current
                    FirefoxToolbar(
                        uiState = uiState,
                        isTopBar = false,
                        suggestions = uiState.searchSuggestions,
                        onFetchSuggestions = viewModel::fetchSearchSuggestions,
                        onClearSuggestions = viewModel::clearSearchSuggestions,
                        onToggleSidebar = viewModel::toggleSidebar,
                        onNavigateUrl = { url ->
                            viewModel.clearSearchSuggestions()
                            viewModel.navigateFocusedTab(url)
                        },
                        onSelectSearchOption = viewModel::setOneTimeSearchOption,
                        onSelectOpenTab = viewModel::selectTab,
                        onCopyCalculatorResult = { res ->
                            clipboardMgr.setText(androidx.compose.ui.text.AnnotatedString(res))
                            viewModel.showBanner("Copied: $res")
                        },
                        onGoBack = { performGoBack() },
                        onGoForward = { activeController.goForward() },
                        canGoBack = activeController.canGoBack() || uiState.canGoBack,
                        canGoForward = activeController.canGoForward() || uiState.canGoForward,
                        onReload = { activeController.reload() },
                        onGoHome = { viewModel.navigateFocusedTab("zen://home") },
                        onOpenPrivacy = { viewModel.openSheet(ActiveModalSheet.PRIVACY_SHIELD) },
                        onOpenSiteInfo = { viewModel.setSiteInfoSheetVisible(true) },
                        onOpenShareSheet = {
                            val focused = uiState.focusedTab
                            val u = focused?.url.orEmpty()
                            if (u.isNotBlank() && u != "zen://home") {
                                viewModel.openShareSheet(u, focused?.title ?: "")
                            }
                        },
                        onOpenQrScanner = { viewModel.setQrScannerVisible(true) },
                        onSwipeSwitchTab = { next -> viewModel.switchToAdjacentTab(next) },
                        onOpenExtensions = { showExtensionsMenuPopup = true },
                        onOpenExtensionPopup = { ext ->
                            activeExtensionPopup = ext
                            showExtensionsMenuPopup = false
                        },
                        onToggleReader = viewModel::toggleReaderMode,
                        onToggleDesktopMode = viewModel::toggleDesktopMode,
                        onOpenMediaCapture = { viewModel.openSheet(ActiveModalSheet.MEDIA_CAPTURE) },
                        onOpenAdm = { viewModel.openSheet(ActiveModalSheet.ADVANCED_DOWNLOAD_MANAGER) }
                    )
                }
            }

            if (sidebarPinnedOpen && sidebarCfg.position == SidebarPosition.RIGHT && !uiState.isInPictureInPictureMode) {
                ZenSidebarPanel(
                    uiState = uiState,
                    onSelectWorkspace = viewModel::selectWorkspace,
                    onSelectTab = viewModel::selectTab,
                    onCreateNewTab = viewModel::onNewTabButtonClicked,
                    onNewTabSwipeGesture = viewModel::handleNewTabSwipeGesture,
                    onTabSwipeGesture = viewModel::performTabSwipeAction,
                    onUnloadTab = viewModel::unloadTab,
                    onCloseTab = viewModel::closeTab,
                    onTogglePinTab = viewModel::togglePinTab,
                    onToggleBookmarkTab = viewModel::toggleBookmarkTab,
                    onToggleEssentialTab = viewModel::toggleEssentialTab,
                    onDuplicateTab = viewModel::duplicateTab,
                    onSaveTabOffline = handleSaveTabOffline,
                    onMoveTabToWorkspace = viewModel::moveTabToWorkspace,
                    onReorderTabs = viewModel::reorderTabs,
                    onMergeTabsIntoSplitView = viewModel::openSplitViewWithTabs,
                    onConfirmSplitWithHomepage = viewModel::confirmSplitSelectionWithHomepageIfSingle,
                    onCancelSplitSelection = viewModel::cancelSplitTabSelection,
                    onGoBack = { performGoBack() },
                    onGoForward = { activeController.goForward() },
                    canGoBack = activeController.canGoBack() || uiState.canGoBack,
                    canGoForward = activeController.canGoForward() || uiState.canGoForward,
                    onGetBackHistory = {
                        val fromWeb = activeController.getBackHistory()
                        if (fromWeb.isNotEmpty()) fromWeb else {
                            val curTabId = uiState.focusedTab?.id
                            if (curTabId != null) viewModel.getTabHistoryEntries(curTabId) else emptyList()
                        }
                    },
                    onNavigateHistoryOffset = { offset ->
                        activeController.navigateToHistoryOffset(offset)
                    },
                    onReload = { activeController.reload() },
                    onGoHome = { viewModel.navigateFocusedTab("zen://home") },
                    onOpenGlance = { viewModel.openGlance(null) },
                    onNavigateUrl = viewModel::navigateFocusedTab,
                    onClearSidebarSearchFocusRequest = viewModel::clearSidebarSearchFocusRequest,
                    onOpenSheet = viewModel::openSheet,
                    onOpenExtensions = { showExtensionsMenuPopup = true },
                    onToggleSplitView = { viewModel.toggleSplitView() },
                    onToggleReaderMode = viewModel::toggleReaderMode,
                    onToggleCompactMode = viewModel::toggleCompactFullscreen,
                    onToggleDesktopMode = viewModel::toggleDesktopMode,
                    onToggleMediaPlayPause = onToggleMediaPlayPause,
                    onToggleMediaMute = onToggleMediaMute,
                    onSeekMediaBy = onSeekMediaBy,
                    onDismissMediaBar = onDismissMediaBar,
                    onCloseAllWorkspaceTabs = { viewModel.closeAllTabsInWorkspace() },
                    onOpenTabOverview = { viewModel.setSidebarOpen(false); showTabOverview = true },
                    onClearUnpinnedTabs = {
                        viewModel.clearBrowsingDataAndUnpinnedTabs {
                            primaryWebController.clearWebData()
                            secondaryWebController.clearWebData()
                        }
                    },
                    onClearRecentHistory = viewModel::clearRecentHistory,
                    onClearAllHistory = viewModel::clearAllHistory,
                    onDeleteHistoryEntry = viewModel::deleteHistoryEntry,
                    onToggleBoxMode = viewModel::toggleSidebarBoxMode,
                    onToggleBoxFullscreen = viewModel::toggleBoxFullscreen,
                    onSelectBoxTab = viewModel::selectSidebarBoxTab,
                    onOpenInNewTab = { url -> viewModel.createNewTab(initialInput = url, switchToTab = true) },
                    onCreateNewTabInWorkspace = viewModel::createNewTabInWorkspace,
                    onDeleteDownloadItem = viewModel::deleteDownloadItem,
                    onPauseDownload = viewModel::pauseDownload,
                    onResumeDownload = viewModel::resumeDownload,
                    onCancelDownload = viewModel::cancelDownload,
                    onClearAllDownloads = viewModel::clearAllDownloads,
                    onOpenOfflinePage = viewModel::openOfflinePage,
                    onDeleteOfflinePage = viewModel::deleteOfflinePage,
                    onClearAllOfflinePages = viewModel::clearAllOfflinePages,
                    onSaveCurrentPageOffline = {
                        activeController.capturePageHtmlForOffline { html ->
                            viewModel.saveCurrentPageForOffline(uiState.focusedTab?.id ?: "", html)
                        }
                    },
                    onToggleAiSidePanel = viewModel::toggleAiSidePanel,
                    onSelectAiProvider = viewModel::selectAiProvider,
                    onCloseAiSidePanel = { viewModel.setAiSidePanelOpen(false) },
                    onToggleAiFullscreen = viewModel::toggleAiFullscreen,
                    onTranslatePage = viewModel::translateFocusedTab,
                    onOpenMediaInGlance = {
                        val mediaUrl = uiState.allTabs.firstOrNull { it.id == uiState.mediaPlaybackState.tabId }?.url
                            ?: uiState.focusedTab?.url
                        viewModel.openGlance(mediaUrl)
                    },
                    onSetTabFolder = viewModel::setTabFolder,
                    onShareFocusedTab = {
                        val focused = uiState.focusedTab
                        val u = focused?.url.orEmpty()
                        if (u.isNotBlank() && u != "zen://home") {
                            viewModel.openShareSheet(u, focused?.title ?: "")
                        }
                    },
                    onOpenQrScanner = {
                        viewModel.setSidebarOpen(false)
                        viewModel.setQrScannerVisible(true)
                    },
                    onOpenSiteInfo = {
                        viewModel.setSidebarOpen(false)
                        viewModel.setSiteInfoSheetVisible(true)
                    },
                    viewportGraphicsLayer = viewportGraphicsLayer,
                    viewportWindowOffset = viewportWindowOffset,
                    isPinnedSidebar = true,
                    softwareBlurredBackdrop = softwareBlurredBackdrop
                )
            }
        }

        // Slide-over Blurred Sidebar Drawer on Mobile:
        // When the side panel is in focus, ONLY the side panel itself is dim/tinted/blurred;
        // the area beside and below it not occupied by the side panel remains completely normal (Color.Transparent)!
        if (!sidebarPinnedOpen && !uiState.isInPictureInPictureMode) {
            AnimatedVisibility(
                visible = uiState.isSidebarOpen && !uiState.isInPictureInPictureMode,
                enter = fadeIn(spring(stiffness = Spring.StiffnessMediumLow)),
                exit = fadeOut(spring(stiffness = Spring.StiffnessMediumLow))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.45f))
                        .clickable(
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                            indication = null,
                            onClick = { viewModel.setSidebarOpen(false) }
                        )
                        .testTag("sidebar_scrim_backdrop")
                )
            }

            val isRight = sidebarCfg.position == SidebarPosition.RIGHT
            AnimatedVisibility(
                visible = uiState.isSidebarOpen && !uiState.isInPictureInPictureMode,
                enter = slideInHorizontally(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    initialOffsetX = { fullWidth -> if (isRight) fullWidth else -fullWidth }
                ),
                exit = slideOutHorizontally(
                    animationSpec = spring(stiffness = Spring.StiffnessMedium),
                    targetOffsetX = { fullWidth -> if (isRight) fullWidth else -fullWidth }
                ),
                modifier = Modifier.align(if (isRight) Alignment.CenterEnd else Alignment.CenterStart)
            ) {
                ZenSidebarPanel(
                    uiState = uiState,
                    onSelectWorkspace = viewModel::selectWorkspace,
                    onSelectTab = viewModel::selectTab,
                    onCreateNewTab = viewModel::onNewTabButtonClicked,
                    onNewTabSwipeGesture = viewModel::handleNewTabSwipeGesture,
                    onTabSwipeGesture = viewModel::performTabSwipeAction,
                    onUnloadTab = viewModel::unloadTab,
                    onCloseTab = viewModel::closeTab,
                    onTogglePinTab = viewModel::togglePinTab,
                    onToggleBookmarkTab = viewModel::toggleBookmarkTab,
                    onToggleEssentialTab = viewModel::toggleEssentialTab,
                    onDuplicateTab = viewModel::duplicateTab,
                    onSaveTabOffline = handleSaveTabOffline,
                    onMoveTabToWorkspace = viewModel::moveTabToWorkspace,
                    onReorderTabs = viewModel::reorderTabs,
                    onMergeTabsIntoSplitView = viewModel::openSplitViewWithTabs,
                    onConfirmSplitWithHomepage = viewModel::confirmSplitSelectionWithHomepageIfSingle,
                    onCancelSplitSelection = viewModel::cancelSplitTabSelection,
                    onGoBack = { performGoBack() },
                    onGoForward = { activeController.goForward() },
                    canGoBack = activeController.canGoBack() || uiState.canGoBack,
                    canGoForward = activeController.canGoForward() || uiState.canGoForward,
                    onGetBackHistory = {
                        val fromWeb = activeController.getBackHistory()
                        if (fromWeb.isNotEmpty()) fromWeb else {
                            val curTabId = uiState.focusedTab?.id
                            if (curTabId != null) viewModel.getTabHistoryEntries(curTabId) else emptyList()
                        }
                    },
                    onNavigateHistoryOffset = { offset ->
                        activeController.navigateToHistoryOffset(offset)
                    },
                    onReload = { activeController.reload() },
                    onGoHome = { viewModel.navigateFocusedTab("zen://home") },
                    onOpenGlance = { viewModel.openGlance(null) },
                    onNavigateUrl = viewModel::navigateFocusedTab,
                    onClearSidebarSearchFocusRequest = viewModel::clearSidebarSearchFocusRequest,
                    onOpenSheet = viewModel::openSheet,
                    onOpenExtensions = { showExtensionsMenuPopup = true },
                    onToggleSplitView = { viewModel.toggleSplitView() },
                    onToggleReaderMode = viewModel::toggleReaderMode,
                    onToggleCompactMode = viewModel::toggleCompactFullscreen,
                    onToggleDesktopMode = viewModel::toggleDesktopMode,
                    onToggleMediaPlayPause = onToggleMediaPlayPause,
                    onToggleMediaMute = onToggleMediaMute,
                    onSeekMediaBy = onSeekMediaBy,
                    onDismissMediaBar = onDismissMediaBar,
                    onCloseAllWorkspaceTabs = { viewModel.closeAllTabsInWorkspace() },
                    onOpenTabOverview = { viewModel.setSidebarOpen(false); showTabOverview = true },
                    onClearUnpinnedTabs = {
                        viewModel.clearBrowsingDataAndUnpinnedTabs {
                            primaryWebController.clearWebData()
                            secondaryWebController.clearWebData()
                        }
                    },
                    onClearRecentHistory = viewModel::clearRecentHistory,
                    onClearAllHistory = viewModel::clearAllHistory,
                    onDeleteHistoryEntry = viewModel::deleteHistoryEntry,
                    onToggleBoxMode = viewModel::toggleSidebarBoxMode,
                    onToggleBoxFullscreen = viewModel::toggleBoxFullscreen,
                    onSelectBoxTab = viewModel::selectSidebarBoxTab,
                    onOpenInNewTab = { url -> viewModel.createNewTab(initialInput = url, switchToTab = true) },
                    onCreateNewTabInWorkspace = viewModel::createNewTabInWorkspace,
                    onDeleteDownloadItem = viewModel::deleteDownloadItem,
                    onPauseDownload = viewModel::pauseDownload,
                    onResumeDownload = viewModel::resumeDownload,
                    onCancelDownload = viewModel::cancelDownload,
                    onClearAllDownloads = viewModel::clearAllDownloads,
                    onOpenOfflinePage = viewModel::openOfflinePage,
                    onDeleteOfflinePage = viewModel::deleteOfflinePage,
                    onClearAllOfflinePages = viewModel::clearAllOfflinePages,
                    onSaveCurrentPageOffline = {
                        activeController.capturePageHtmlForOffline { html ->
                            viewModel.saveCurrentPageForOffline(uiState.focusedTab?.id ?: "", html)
                        }
                    },
                    onToggleAiSidePanel = viewModel::toggleAiSidePanel,
                    onSelectAiProvider = viewModel::selectAiProvider,
                    onCloseAiSidePanel = { viewModel.setAiSidePanelOpen(false) },
                    onToggleAiFullscreen = viewModel::toggleAiFullscreen,
                    onTranslatePage = viewModel::translateFocusedTab,
                    onOpenMediaInGlance = {
                        val mediaUrl = uiState.allTabs.firstOrNull { it.id == uiState.mediaPlaybackState.tabId }?.url
                            ?: uiState.focusedTab?.url
                        viewModel.openGlance(mediaUrl)
                    },
                    onSetTabFolder = viewModel::setTabFolder,
                    onShareFocusedTab = {
                        val focused = uiState.focusedTab
                        val u = focused?.url.orEmpty()
                        if (u.isNotBlank() && u != "zen://home") {
                            viewModel.openShareSheet(u, focused?.title ?: "")
                        }
                    },
                    onOpenQrScanner = {
                        viewModel.setSidebarOpen(false)
                        viewModel.setQrScannerVisible(true)
                    },
                    onOpenSiteInfo = {
                        viewModel.setSidebarOpen(false)
                        viewModel.setSiteInfoSheetVisible(true)
                    },
                    viewportGraphicsLayer = viewportGraphicsLayer,
                    viewportWindowOffset = viewportWindowOffset,
                    isPinnedSidebar = false,
                    softwareBlurredBackdrop = softwareBlurredBackdrop
                )
            }
        }

        // Single Toolbar Center-Top Search Pop-Up Overlay (activates search bar + keyboard on center-top)
        AnimatedVisibility(
            visible = uiState.isCenterTopSearchPopupVisible && !uiState.isInPictureInPictureMode,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            @Suppress("DEPRECATION")
            val clipboardMgr = androidx.compose.ui.platform.LocalClipboardManager.current
            CenterTopSearchPopupOverlay(
                isPrivate = uiState.isOneTimePrivateSearch || uiState.isCurrentContextPrivate,
                isOneTimePrivateSearch = uiState.isOneTimePrivateSearch,
                activeEngineId = uiState.activeSearchEngineId,
                activeEngineLabel = uiState.activeSearchEngineLabel,
                oneTimeEngineLabel = uiState.activeOneTimeSearchEngineLabel,
                customSearchEngines = uiState.customSearchEngines,
                onSelectSearchOption = viewModel::setOneTimeSearchOption,
                suggestions = uiState.searchSuggestions,
                onFetchSuggestions = viewModel::fetchSearchSuggestions,
                onClearSuggestions = viewModel::clearSearchSuggestions,
                onNavigateUrl = { url ->
                    viewModel.clearSearchSuggestions()
                    viewModel.navigateFocusedTab(url)
                    viewModel.setCenterTopSearchPopupVisible(false)
                },
                onSelectOpenTab = { tabId ->
                    viewModel.clearSearchSuggestions()
                    viewModel.selectTab(tabId)
                    viewModel.setCenterTopSearchPopupVisible(false)
                },
                onCopyCalculatorResult = { res ->
                    clipboardMgr.setText(androidx.compose.ui.text.AnnotatedString(res))
                    viewModel.clearSearchSuggestions()
                    viewModel.setCenterTopSearchPopupVisible(false)
                    viewModel.showBanner("Copied: $res")
                },
                onOpenQrScanner = {
                    viewModel.clearSearchSuggestions()
                    viewModel.setCenterTopSearchPopupVisible(false)
                    viewModel.setQrScannerVisible(true)
                },
                onDismiss = {
                    viewModel.clearSearchSuggestions()
                    viewModel.setCenterTopSearchPopupVisible(false)
                }
            )
        }

        // Fullscreen Expanded Box View with same blur, Liquid Glass, opacity, and custom color effects
        AnimatedVisibility(
            visible = uiState.isBoxFullscreen && !uiState.isInPictureInPictureMode,
            enter = fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) + scaleIn(initialScale = 0.94f),
            exit = fadeOut(spring(stiffness = Spring.StiffnessMediumLow)) + scaleOut(targetScale = 0.94f),
            modifier = Modifier.fillMaxSize()
        ) {
            com.example.ui.components.ZenBoxFullscreenOverlay(
                uiState = uiState,
                onCloseFullscreen = { viewModel.setBoxFullscreen(false) },
                onExitBoxMode = {
                    viewModel.setBoxFullscreen(false)
                    viewModel.setSidebarBoxMode(false)
                },
                onSelectBoxTab = viewModel::selectSidebarBoxTab,
                onOpenSheet = viewModel::openSheet,
                onNavigateUrl = viewModel::navigateFocusedTab,
                onOpenInNewTab = { url -> viewModel.createNewTab(initialInput = url, switchToTab = true) },
                onSelectTab = viewModel::selectTab,
                onCloseTab = viewModel::closeTab,
                onSelectWorkspace = viewModel::selectWorkspace,
                onCreateNewTabInWorkspace = viewModel::createNewTabInWorkspace,
                onToggleBookmarkTab = viewModel::toggleBookmarkTab,
                onDeleteHistoryEntry = viewModel::deleteHistoryEntry,
                onClearRecentHistory = viewModel::clearRecentHistory,
                onClearAllHistory = viewModel::clearAllHistory,
                onDeleteDownloadItem = viewModel::deleteDownloadItem,
                onPauseDownload = viewModel::pauseDownload,
                onResumeDownload = viewModel::resumeDownload,
                onCancelDownload = viewModel::cancelDownload,
                onClearAllDownloads = viewModel::clearAllDownloads,
                onOpenOfflinePage = viewModel::openOfflinePage,
                onDeleteOfflinePage = viewModel::deleteOfflinePage,
                onClearAllOfflinePages = viewModel::clearAllOfflinePages,
                onSaveCurrentPageOffline = {
                    activeController.capturePageHtmlForOffline { html ->
                        viewModel.saveCurrentPageForOffline(uiState.focusedTab?.id ?: "", html)
                    }
                },
                viewportGraphicsLayer = viewportGraphicsLayer,
                viewportWindowOffset = viewportWindowOffset,
                softwareBlurredBackdrop = softwareBlurredBackdrop
            )
        }

        // Fullscreen Expanded AI Side Panel View with same blur, Liquid Glass, opacity, and custom color effects
        AnimatedVisibility(
            visible = uiState.isAiFullscreen && !uiState.isInPictureInPictureMode,
            enter = fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) + scaleIn(initialScale = 0.94f),
            exit = fadeOut(spring(stiffness = Spring.StiffnessMediumLow)) + scaleOut(targetScale = 0.94f),
            modifier = Modifier.fillMaxSize()
        ) {
            com.example.ui.components.ZenAiFullscreenOverlay(
                uiState = uiState,
                onCloseFullscreen = { viewModel.setAiFullscreen(false) },
                onCloseAiPanel = {
                    viewModel.setAiFullscreen(false)
                    viewModel.setAiSidePanelOpen(false)
                },
                onSelectProvider = viewModel::selectAiProvider,
                onOpenInNewTab = { url -> viewModel.createNewTab(initialInput = url, switchToTab = true) },
                viewportGraphicsLayer = viewportGraphicsLayer,
                viewportWindowOffset = viewportWindowOffset,
                softwareBlurredBackdrop = softwareBlurredBackdrop
            )
        }

        // Interactive Browser Setup Wizard (First-launch & triggerable anytime from Settings)
        if (uiState.showTutorialDialog) {
            com.example.ui.components.ZenSetupWizardDialog(
                uiState = uiState,
                onDismiss = viewModel::dismissTutorial,
                onCompleteSetup = viewModel::completeSetupWizard
            )
        }

        val showStatusBanner = uiState.statusBannerMessage != null && run {
            val msg = uiState.statusBannerMessage ?: ""
            val isTabClose = msg.contains("Tab closed", ignoreCase = true)
            if (isTabClose && !uiState.sidebarConfig.showTabCloseNotification) return@run false
            if (!uiState.sidebarConfig.showActionNotifications) return@run false
            true
        }

        // Transient Toast Status Pill
        AnimatedVisibility(
            visible = showStatusBanner,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFF141417),
                border = BorderStroke(1.dp, Color(0xFF2E2E34))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = uiState.statusBannerMessage ?: "",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFF4F4F6)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = { viewModel.showBanner(null) },
                        modifier = Modifier.size(20.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Dismiss notification",
                            tint = Color(0xFFA1A1AA),
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }

        // Bottom "Opened in new tab" Switch Banner (5s auto-dismiss, Switch button, Cut X button, Swipe-to-dismiss)
        val newTabPrompt = uiState.pendingNewTabSwitchPrompt
        val isBottomToolbarShowing = !uiState.isInPictureInPictureMode &&
            !uiState.isCompactFullscreen &&
            sidebarCfg.urlBarPosition == UrlBarPosition.BOTTOM

        AnimatedVisibility(
            visible = newTabPrompt != null && !uiState.isInPictureInPictureMode,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 }),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    bottom = if (isBottomToolbarShowing) 66.dp else 16.dp
                )
        ) {
            newTabPrompt?.let { prompt ->
                LaunchedEffect(prompt.id) {
                    delay(5000L)
                    viewModel.dismissNewTabSwitchPrompt()
                }

                var dragOffsetPx by remember(prompt.id) { androidx.compose.runtime.mutableFloatStateOf(0f) }
                val animatedDragOffsetPx by animateFloatAsState(
                    targetValue = dragOffsetPx,
                    animationSpec = spring(stiffness = Spring.StiffnessMedium),
                    label = "newTabBannerSwipe"
                )
                val dismissThresholdPx = with(LocalDensity.current) { 80.dp.toPx() }
                val swipeAlpha = (1f - (kotlin.math.abs(animatedDragOffsetPx) / (dismissThresholdPx * 1.4f)))
                    .coerceIn(0.15f, 1f)

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF141418).copy(alpha = 0.96f),
                    border = BorderStroke(1.dp, Color(0xFF3F3F46)),
                    shadowElevation = 14.dp,
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth()
                        .offset { IntOffset(animatedDragOffsetPx.roundToInt(), 0) }
                        .graphicsLayer { alpha = swipeAlpha }
                        .pointerInput(prompt.id) {
                            detectHorizontalDragGestures(
                                onDragEnd = {
                                    if (kotlin.math.abs(dragOffsetPx) >= dismissThresholdPx) {
                                        viewModel.dismissNewTabSwitchPrompt()
                                    } else {
                                        dragOffsetPx = 0f
                                    }
                                },
                                onDragCancel = {
                                    dragOffsetPx = 0f
                                },
                                onHorizontalDrag = { change, dragAmount ->
                                    change.consume()
                                    dragOffsetPx += dragAmount
                                }
                            )
                        }
                        .testTag("new_tab_switch_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Opened in new tab",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFF4F4F6),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = prompt.title.ifBlank { prompt.url },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFA1A1AA),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        androidx.compose.material3.TextButton(
                            onClick = viewModel::switchToPromptedNewTab,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("new_tab_switch_action_button")
                        ) {
                            Text(
                                text = "Switch",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF60A5FA)
                            )
                        }
                        IconButton(
                            onClick = viewModel::dismissNewTabSwitchPrompt,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("new_tab_switch_dismiss_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Dismiss new tab banner",
                                tint = Color(0xFFA1A1AA),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Global Save/Update Login Info Popup (shown only after login is confirmed successful)
        val savePasswordPrompt = uiState.pendingSavePasswordPrompt
        AnimatedVisibility(
            visible = savePasswordPrompt != null && !uiState.isInPictureInPictureMode,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 }),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    bottom = if (isBottomToolbarShowing) 66.dp else 16.dp
                )
        ) {
            savePasswordPrompt?.let { prompt ->
                var revealPassword by remember(prompt.domain, prompt.username) { mutableStateOf(false) }
                val isUpdatingExisting = remember(uiState.savedPasswords, prompt.domain, prompt.username) {
                    val pd = prompt.domain.trim().lowercase()
                    uiState.savedPasswords.any { saved ->
                        val sd = saved.domain.trim().lowercase()
                        (sd == pd || pd.endsWith(".$sd") || sd.endsWith(".$pd")) &&
                            saved.username.equals(prompt.username.trim(), ignoreCase = true)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF141418).copy(alpha = 0.97f),
                    border = BorderStroke(1.dp, Color(0xFF3F3F46)),
                    shadowElevation = 16.dp,
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth()
                        .testTag("zen_save_password_banner")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF1E293B),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Key,
                                        contentDescription = "Save Login",
                                        tint = Color(0xFF60A5FA),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isUpdatingExisting) "Update saved password?" else "Save login info?",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFF4F4F6)
                                )
                                Text(
                                    text = prompt.domain,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFA1A1AA),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = viewModel::dismissSavePendingPassword,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("save_password_close_icon")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Dismiss save password prompt",
                                    tint = Color(0xFFA1A1AA),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF1C1C22),
                            border = BorderStroke(1.dp, Color(0xFF27272A)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    if (prompt.username.isNotBlank()) {
                                        Text(
                                            text = prompt.username,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color(0xFFF4F4F6),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = if (revealPassword) prompt.password else "•".repeat(prompt.password.length.coerceIn(6, 14)),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFA1A1AA),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = { revealPassword = !revealPassword },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = if (revealPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (revealPassword) "Hide password" else "Show password",
                                        tint = Color(0xFFA1A1AA),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            androidx.compose.material3.TextButton(
                                onClick = viewModel::dismissSavePendingPassword,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("save_password_dismiss_button")
                            ) {
                                Text("Not Now", color = Color(0xFFA1A1AA))
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            androidx.compose.material3.Button(
                                onClick = { viewModel.confirmSavePendingPassword() },
                                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF2563EB),
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("save_password_confirm_button")
                            ) {
                                Text(if (isUpdatingExisting) "Update" else "Save", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        when (uiState.activeSheet) {
            ActiveModalSheet.SIDEBAR_STUDIO -> {
                SidebarCustomizationStudioSheet(
                    uiState = uiState,
                    onDismiss = viewModel::closeSheet,
                    onOpenSheet = viewModel::openSheet,
                    onTriggerTutorial = viewModel::triggerTutorial,
                    onUpdatePosition = viewModel::updateSidebarPosition,
                    onUpdateWidthMode = viewModel::updateSidebarWidthMode,
                    onUpdateUiScale = viewModel::updateSidebarUiScale,
                    onUpdateUrlBarPosition = viewModel::updateUrlBarPosition,
                    onUpdateSingleToolbarNewTabBehavior = viewModel::updateSingleToolbarNewTabBehavior,
                    onUpdateHideStatusBarFullscreen = viewModel::updateHideStatusBarFullscreen,
                    onUpdateSidebarGlassAndColor = viewModel::updateSidebarGlassAndColor,
                    onUpdateMinimalSidePanel = viewModel::updateMinimalSidePanel,
                    onUpdateGesturesAndSession = { right, left, newLeft, newRight, backSwipe, closePrivate, startup, hours ->
                        viewModel.updateGestureAndSessionConfig(
                            tabSwipeRight = right,
                            tabSwipeLeft = left,
                            newTabSwipeLeft = newLeft,
                            newTabSwipeRight = newRight,
                            closePrivateOnClose = closePrivate,
                            startupBehavior = startup,
                            homepageHoursThreshold = hours,
                            backSwipeSidebarMode = backSwipe
                        )
                    },
                    onUpdateEdgeBar = viewModel::updateEdgeBarSettings,
                    onToggleOption = viewModel::toggleSidebarOption,
                    onUpdateEssentialGrid = viewModel::updateEssentialGridConfig,
                    onMoveSection = viewModel::moveSidebarSection,
                    onUpdateOpenLinksInGlanceAutomatically = viewModel::toggleOpenLinksInGlanceAutomatically,
                    onUpdateOpenInNewTab = viewModel::updateOpenInNewTab,
                    onUpdateOpenHistoryInNewTab = viewModel::updateOpenHistoryInNewTab,
                    onUpdateSwitchToNewTabImmediately = viewModel::updateSwitchToNewTabImmediately,
                    onUpdateNewTabPosition = viewModel::updateNewTabPosition,
                    onUpdateNotificationSettings = viewModel::updateNotificationSettings,
                    onUpdateFakeSearchConfig = { aiText, trigger, headline, snippet ->
                        viewModel.updateFakeSearchConfig(
                            customAiOverviewText = aiText,
                            fakeSearchQueryTrigger = trigger,
                            fakeSearchHeadline = headline,
                            fakeSearchSnippet = snippet
                        )
                    },
                    onOpenFakeSearch = { query ->
                        viewModel.createNewTab(initialInput = "zen://search?q=${android.net.Uri.encode(query)}", switchToTab = true)
                    },
                    onUpdateHistoryDeletionInterval = viewModel::updateHistoryDeletionInterval,
                    onUpdateHorizontalSwipeMode = viewModel::updateHorizontalSwipeMode,
                    onUpdateBiometricLockEnabled = viewModel::updateBiometricLockEnabled,
                    onUpdateBiometricGracePeriod = viewModel::updateBiometricGracePeriod,
                    onUpdateDataSaverEnabled = viewModel::updateDataSaverEnabled,
                    onUpdateBackgroundPlayEnabled = viewModel::updateBackgroundPlayEnabled,
                    onUpdatePlayInWindowPipEnabled = viewModel::updatePlayInWindowPipEnabled,
                    onSelectStartPageGradient = { gradientId ->
                        viewModel.updateStartPageAppearance(gradientId = gradientId)
                    },
                    onUpdateHomeScreenStyle = { style ->
                        viewModel.updateStartPageAppearance(homeScreenStyle = style)
                    },
                    onUpdateDownloadLocation = viewModel::updateDownloadLocation,
                    onOpenImportTabs = { viewModel.setImportTabsDialogVisible(true) },
                    onUpdateAutoUnloadMinutes = viewModel::updateAutoUnloadMinutes,
                    onUpdatePageZoomPercent = viewModel::updatePageZoomPercent,
                    onUpdateForceDarkWebpages = viewModel::updateForceDarkWebpages,
                    onUpdateBottomBarSwipeTabSwitch = viewModel::updateBottomBarSwipeTabSwitch,
                    onUpdateReadingTheme = viewModel::updateReadingTheme,
                    onUpdateReadingFont = viewModel::updateReadingFont,
                    onUpdateReadingFontSize = viewModel::updateReadingFontSize,
                    onDeleteSitePermission = viewModel::deleteSitePermission,
                    onUpdateHomeScreenContent = viewModel::updateHomeScreenContent,
                    onUpdateShowBottomExtensionsButton = viewModel::updateShowBottomExtensionsButton,
                    onResetEverythingToDefaults = viewModel::resetEverythingToDefaults,
                    onResetDefaults = viewModel::resetSidebarDefaults
                )
            }

            ActiveModalSheet.SIDEBAR_LAYOUT_EDITOR -> {
                SidebarLayoutEditorSheet(
                    uiState = uiState,
                    onDismiss = viewModel::closeSheet,
                    onToggleSidebarNavControls = viewModel::updateShowSidebarNavControls,
                    onToggleHideEditPenIcon = viewModel::updateHideEditPenIcon,
                    onToggleSidebarOption = viewModel::toggleSidebarOption,
                    onUpdateEssentialGrid = viewModel::updateEssentialGridConfig,
                    onMoveSection = viewModel::moveSidebarSection,
                    onToggleToolItem = { tool, _ -> viewModel.toggleSidebarToolItem(tool) },
                    onMoveToolItem = viewModel::moveSidebarToolItem,
                    onToggleTopToolItem = { tool, _ -> viewModel.toggleTopToolbarToolItem(tool) },
                    onMoveTopToolItem = viewModel::moveTopToolbarToolItem,
                    onUpdateShowBottomExtensionsButton = viewModel::updateShowBottomExtensionsButton
                )
            }

            ActiveModalSheet.ESSENTIALS_MANAGER -> {
                EssentialsManagerSheet(
                    uiState = uiState,
                    onDismiss = viewModel::closeSheet,
                    onAddEssentialSite = viewModel::addEssentialSite,
                    onRemoveEssentialSite = viewModel::removeEssentialSite,
                    onUpdateEssentialGrid = viewModel::updateEssentialGridConfig
                )
            }

            ActiveModalSheet.START_PAGE_CUSTOMIZER -> {
                StartPageCustomizerSheet(
                    uiState = uiState,
                    onDismiss = viewModel::closeSheet,
                    onUpdateStartPage = viewModel::updateStartPageAppearance
                )
            }

            ActiveModalSheet.SEARCH_ENGINE_SETTINGS -> {
                SearchEngineSettingsSheet(
                    uiState = uiState,
                    onDismiss = viewModel::closeSheet,
                    onSelectNormalEngine = { id ->
                        viewModel.updatePrivacyToggle(normalSearchEngineId = id)
                    },
                    onSelectPrivateEngine = { id ->
                        viewModel.updatePrivacyToggle(privateSearchEngineId = id)
                    },
                    onAddCustomEngine = viewModel::addCustomSearchEngine,
                    onDeleteCustomEngine = viewModel::deleteCustomSearchEngine
                )
            }

            ActiveModalSheet.PRIVACY_SHIELD -> {
                PrivacyShieldSheet(
                    uiState = uiState,
                    onDismiss = viewModel::closeSheet,
                    onOpenSearchSettings = {
                        viewModel.openSheet(ActiveModalSheet.SEARCH_ENGINE_SETTINGS)
                    },
                    onOpenPasswordManager = {
                        viewModel.openSheet(ActiveModalSheet.PASSWORD_MANAGER)
                    },
                    onUpdatePrivacy = { blockTrackers, httpsOnly, stripParams, fingerprint, cookies ->
                        viewModel.updatePrivacyToggle(
                            blockTrackers = blockTrackers,
                            httpsEverywhere = httpsOnly,
                            stripParams = stripParams,
                            fingerprintProtection = fingerprint,
                            blockThirdPartyCookies = cookies
                        )
                    },
                    onUpdateAdBlockerLevel = { level ->
                        viewModel.updatePrivacyToggle(adBlockerLevel = level)
                    },
                    onUpdateHistoryDeletionInterval = viewModel::updateHistoryDeletionInterval,
                    onClearSession = {
                        viewModel.clearBrowsingDataAndUnpinnedTabs {
                            primaryWebController.clearWebData()
                            secondaryWebController.clearWebData()
                        }
                    }
                )
            }

            ActiveModalSheet.FIREFOX_EXTENSIONS -> {
                com.example.extensions.ZenExtensionsClintStyleScreen(
                    uiState = uiState,
                    onExit = viewModel::closeSheet,
                    onToggleExtension = viewModel::toggleFirefoxExtensionEnabled,
                    onToggleAllowInPrivate = viewModel::toggleFirefoxExtensionPrivateAllowed,
                    onTogglePinExtension = { ext -> viewModel.togglePinExtensionToToolbar(ext.id) },
                    onUninstallExtension = viewModel::installOrUninstallFirefoxExtension,
                    onOpenExtensionPopup = { ext ->
                        viewModel.closeSheet()
                        activeExtensionPopup = ext
                    },
                    onOpenAmoStore = {
                        viewModel.closeSheet()
                        viewModel.createNewTab("https://addons.mozilla.org/en-US/android/")
                    },
                    onInstallFromUrl = { url ->
                        viewModel.installExtensionFromAmoPage(url, null)
                    },
                    onImportFile = viewModel::importFirefoxXpiPackage,
                    onImportUnpackedFolder = { treeUri ->
                        viewModel.importUnpackedExtensionDirectory(appContext, treeUri)
                    },
                    onOpenChromeStore = {
                        viewModel.closeSheet()
                        viewModel.createNewTab("https://chromewebstore.google.com/")
                    },
                    onOpenStoreUrl = { storeUrl ->
                        viewModel.closeSheet()
                        viewModel.createNewTab(storeUrl)
                    },
                    onInstallRecommended = { slug, name ->
                        viewModel.installRecommendedExtension(slug, name)
                    }
                )
            }

            ActiveModalSheet.ZEN_MODS -> {
                ZenModsStoreSheet(
                    uiState = uiState,
                    onDismiss = viewModel::closeSheet,
                    onToggleMod = viewModel::toggleZenMod
                )
            }

            ActiveModalSheet.WORKSPACE_EDITOR -> {
                WorkspaceManagerSheet(
                    uiState = uiState,
                    onDismiss = viewModel::closeSheet,
                    onSelectWorkspace = viewModel::selectWorkspace,
                    onCreateWorkspace = viewModel::createWorkspace,
                    onDeleteWorkspace = viewModel::deleteWorkspace,
                    onToggleContainerIsolation = { ws, isolated ->
                        viewModel.updateWorkspaceContainerIsolation(ws, isolated)
                    }
                )
            }

            ActiveModalSheet.SPLIT_TAB_PICKER -> {
                SplitTabPickerSheet(
                    uiState = uiState,
                    onDismiss = viewModel::closeSheet,
                    onPickTabForSplit = { tabId -> viewModel.toggleSplitView(tabId) }
                )
            }

            ActiveModalSheet.LIBRARY -> {
                ZenLibrarySheet(
                    uiState = uiState,
                    onDismiss = viewModel::closeSheet,
                    onNavigateUrl = { url -> viewModel.navigateFocusedTab(url) },
                    onOpenInNewTab = { url -> viewModel.createNewTab(initialInput = url, switchToTab = true) },
                    onToggleBookmark = viewModel::toggleBookmarkTab,
                    onDeleteHistoryEntry = viewModel::deleteHistoryEntry,
                    onClearRecentHistory = viewModel::clearRecentHistory,
                    onClearAllHistory = viewModel::clearAllHistory,
                    onDeleteDownloadItem = viewModel::deleteDownloadItem,
                    onPauseDownload = viewModel::pauseDownload,
                    onResumeDownload = viewModel::resumeDownload,
                    onCancelDownload = viewModel::cancelDownload,
                    onClearAllDownloads = viewModel::clearAllDownloads,
                    onDeleteOfflinePage = viewModel::deleteOfflinePage,
                    onClearAllOfflinePages = viewModel::clearAllOfflinePages,
                    onOpenOfflinePage = viewModel::openOfflinePage,
                    onSaveCurrentPageOffline = {
                        activeController.capturePageHtmlForOffline { html ->
                            viewModel.saveCurrentPageForOffline(uiState.focusedTab?.id ?: "", html)
                        }
                    },
                    onOpenPasswords = {
                        viewModel.openSheet(ActiveModalSheet.PASSWORD_MANAGER)
                    },
                    onUpdateDownloadLocation = viewModel::updateDownloadLocation,
                    onOpenImportBrowserData = {
                        viewModel.closeSheet()
                        viewModel.setImportTabsDialogVisible(true)
                    }
                )
            }

            ActiveModalSheet.PASSWORD_MANAGER -> {
                PasswordManagerSheet(
                    uiState = uiState,
                    onClose = viewModel::closeSheet,
                    onInsertPassword = viewModel::insertPassword,
                    onDeletePassword = viewModel::deletePassword,
                    onClearAllPasswords = viewModel::clearAllPasswords,
                    onOpenImportBrowserData = {
                        viewModel.closeSheet()
                        viewModel.setImportTabsDialogVisible(true)
                    }
                )
            }

            ActiveModalSheet.MEDIA_CAPTURE -> {
                com.example.mediacapture.ZenMediaCaptureDialog(
                    tabId = uiState.focusedTab?.id ?: "",
                    onDismiss = viewModel::closeSheet,
                    onDownloadWithAdm = { url, filename, kind ->
                        viewModel.closeSheet()
                        activeAdmRequest = com.example.downloads.AdmDownloadSubmission(
                            url = url,
                            fileName = filename,
                            totalBytes = 0L,
                            partsCount = 8,
                            speedLimitBytesPerSec = 0L,
                            unmeteredOnly = false,
                            category = when (kind) {
                                com.example.mediacapture.MediaKind.AUDIO -> com.example.downloads.AdmCategory.AUDIO
                                com.example.mediacapture.MediaKind.SUBTITLE -> com.example.downloads.AdmCategory.DOCUMENT
                                else -> com.example.downloads.AdmCategory.VIDEO
                            }
                        )
                    }
                )
            }

            ActiveModalSheet.ADVANCED_DOWNLOAD_MANAGER -> {
                com.example.downloads.ZenAdmSheet(
                    onDismiss = viewModel::closeSheet
                )
            }

            ActiveModalSheet.NONE -> {}
        }

        // Advance Download Manager (ADM) Pre-Download Configuration Dialog
        activeAdmRequest?.let { req ->
            com.example.downloads.ZenAdmRequestDialog(
                url = req.url,
                initialFilename = req.fileName,
                estimatedSizeBytes = req.totalBytes,
                initialCategory = req.category,
                downloadLocationLabel = uiState.sidebarConfig.customDownloadLocationLabel,
                onChangeDownloadLocation = viewModel::updateDownloadLocation,
                onDismiss = { activeAdmRequest = null },
                onStartDownload = { submission ->
                    activeAdmRequest = null
                    viewModel.startAdmDownload(submission, appContext)
                }
            )
        }

        // At a Glance Full Peek Card Overlay
        uiState.activeGlanceUrl?.let { glanceUrl ->
            ZenGlanceOverlay(
                glanceUrl = glanceUrl,
                onClose = viewModel::closeGlance,
                onPromoteToTab = { url ->
                    viewModel.closeGlance()
                    viewModel.createNewTab(url)
                },
                onOpenInSplitView = { url ->
                    viewModel.closeGlance()
                    viewModel.openSplitViewWithUrl(url)
                }
            )
        }

        // Extensions Menu Popup (listing installed extensions with logos)
        if (showExtensionsMenuPopup) {
            val activeTabUrl = uiState.focusedTab?.url ?: "zen://home"
            val activeDomain = remember(activeTabUrl) {
                ZenPrivacyEngine.extractHostDisplay(activeTabUrl)
            }
            ZenExtensionsMenuPopup(
                uiState = uiState,
                activeTabDomain = activeDomain,
                onDismiss = { showExtensionsMenuPopup = false },
                onSelectExtension = { ext ->
                    showExtensionsMenuPopup = false
                    activeExtensionPopup = ext
                },
                onToggleExtension = viewModel::toggleFirefoxExtensionEnabled,
                onOpenManageExtensions = {
                    viewModel.openSheet(ActiveModalSheet.FIREFOX_EXTENSIONS)
                },
                onSavePageOffline = {
                    activeController.capturePageHtmlForOffline { html ->
                        viewModel.saveCurrentPageForOffline(uiState.focusedTab?.id ?: "", html)
                    }
                }
            )
        }

        // Laptop-style Floating Window for selected extension options
        val currentExtPopup = activeExtensionPopup
        if (currentExtPopup != null) {
            val liveExt = uiState.firefoxExtensions.find { it.id == currentExtPopup.id } ?: currentExtPopup
            val activeTabUrl = uiState.focusedTab?.url ?: "zen://home"
            val activeDomain = remember(activeTabUrl) {
                ZenPrivacyEngine.extractHostDisplay(activeTabUrl)
            }
            ZenExtensionFloatingPopup(
                extension = liveExt,
                activeTabDomain = activeDomain,
                onDismiss = { activeExtensionPopup = null },
                onBackToMenu = {
                    activeExtensionPopup = null
                    showExtensionsMenuPopup = true
                },
                onToggleEnabled = {
                    viewModel.toggleFirefoxExtensionEnabled(liveExt)
                    activeController.reload()
                },
                onLaunchUblockElementPicker = {
                    activeExtensionPopup = null
                    activeController.launchUblockElementPicker()
                },
                onRunScript = { script ->
                    com.example.gecko.ZenGeckoManager.executeScriptOnActivePage(script)
                    activeController.webView?.evaluateJavascript(
                        "(function(){ try { $script } catch(e){} })();",
                        null
                    )
                },
                onReloadTab = {
                    activeController.reload()
                },
                onOpenExtensionSettings = {
                    activeExtensionPopup = null
                    viewModel.openSheet(ActiveModalSheet.FIREFOX_EXTENSIONS)
                },
                uiState = uiState,
                onOpenUrlInTab = { targetUrl ->
                    viewModel.createNewTab(targetUrl)
                }
            )
        }

        if (uiState.isImportTabsDialogVisible) {
            ZenImportTabsDialog(
                workspaces = uiState.workspaces,
                activeWorkspaceId = uiState.activeWorkspaceId,
                onDismiss = { viewModel.setImportTabsDialogVisible(false) },
                onImportTabs = { tabs, targetWsId, switchToFirst ->
                    viewModel.importTabs(tabs, targetWsId, switchToFirst)
                },
                onImportBrowserData = { result, incPw, incBm, incTabs, incHist, targetWsId ->
                    viewModel.importBrowserData(
                        result = result,
                        includePasswords = incPw,
                        includeBookmarks = incBm,
                        includeTabs = incTabs,
                        includeHistory = incHist,
                        targetWorkspaceId = targetWsId
                    )
                }
            )
        }

        if (uiState.isReaderModeEnabled && !uiState.isInPictureInPictureMode) {
            val backupLaunchers = LocalZenBackupLaunchers.current
            val bottomOffset = if (sidebarCfg.urlBarPosition == UrlBarPosition.BOTTOM && !uiState.isCompactFullscreen) 64.dp else 14.dp
            ZenReaderToolbar(
                readingTheme = sidebarCfg.readingTheme,
                fontSizeSp = sidebarCfg.readingFontSizeSp,
                readingFont = sidebarCfg.readingFont,
                isTtsSpeaking = uiState.ttsIsSpeaking,
                onSelectTheme = viewModel::updateReadingTheme,
                onChangeFontSize = viewModel::updateReadingFontSize,
                onSelectFont = viewModel::updateReadingFont,
                onToggleReadAloud = backupLaunchers.onToggleReadAloud,
                onCloseReader = viewModel::toggleReaderMode,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(bottom = bottomOffset, start = 12.dp, end = 12.dp)
            )
        }

        if (uiState.isSiteInfoSheetVisible) {
            val currentUrl = uiState.focusedTab?.url.orEmpty()
            val currentHost = ZenPrivacyEngine.extractHostDisplay(currentUrl)
            ZenSiteInfoSheet(
                host = currentHost,
                url = currentUrl,
                securitySnapshot = uiState.activeSecuritySnapshot,
                sitePermissions = uiState.sitePermissions,
                sitePreference = uiState.focusedSitePreference,
                effectiveZoomPercent = uiState.effectivePageZoomPercent,
                effectiveForceDark = uiState.effectiveForceDarkWebpages,
                onDismiss = { viewModel.setSiteInfoSheetVisible(false) },
                onSetSiteZoom = { zoom -> viewModel.setSiteZoomPercent(currentHost, zoom) },
                onSetSiteForceDark = { dark -> viewModel.setSiteForceDark(currentHost, dark) },
                onToggleSitePermission = { permType, decision ->
                    viewModel.saveSitePermission(currentHost, permType, decision)
                },
                onResetSitePermissions = { viewModel.clearSitePermissionsForDomain(currentHost) },
                onClearBrowsingData = {
                    viewModel.clearBrowsingDataAndUnpinnedTabs {
                        primaryWebController.clearWebData()
                        secondaryWebController.clearWebData()
                    }
                }
            )
        }

        val shareTargetUrl = uiState.shareSheetUrl
        if (shareTargetUrl != null) {
            ZenShareAndExportSheet(
                tabId = uiState.focusedTab?.id ?: "",
                url = shareTargetUrl,
                title = uiState.shareSheetTitle ?: "",
                onDismiss = viewModel::closeShareSheet,
                onShowBanner = viewModel::showBanner,
                onPdfSaved = { pdf ->
                    viewModel.triggerDownloadAnimation(
                        fileName = pdf.name,
                        downloadedBytes = pdf.length(),
                        totalBytes = pdf.length(),
                        speedBytesPerSec = 0L,
                        status = "completed"
                    )
                }
            )
        }

        if (uiState.isQrScannerVisible) {
            ZenQrScannerDialog(
                onDismiss = { viewModel.setQrScannerVisible(false) },
                onCodeScanned = { scanned ->
                    viewModel.setQrScannerVisible(false)
                    viewModel.navigateFocusedTab(scanned)
                }
            )
        }

        ZenActiveWebPromptHost()

        // Download Dot -> Transparent Frosted Top-Center Download Popup Bar
        if (!uiState.isInPictureInPictureMode) {
            com.example.ui.components.ZenDownloadPopupOverlay(
                pillState = uiState.activeDownloadPill,
                sidebarConfig = sidebarCfg,
                viewportGraphicsLayer = viewportGraphicsLayer,
                viewportWindowOffset = viewportWindowOffset,
                softwareBlurredBackdrop = softwareBlurredBackdrop,
                onOpenDetails = viewModel::openDownloadsInBox,
                onDismiss = viewModel::dismissDownloadPill
            )
        }

        if (uiState.isAppLocked) {
            ZenBiometricLockScreen(
                onTriggerUnlock = onTriggerBiometricUnlock,
                errorMessage = biometricErrorMessage
            )
        }
    }
    }
}

@Composable
private fun CenterTopSearchPopupOverlay(
    isPrivate: Boolean,
    isOneTimePrivateSearch: Boolean = false,
    activeEngineId: String = com.example.data.SearchEngine.DUCKDUCKGO.id,
    activeEngineLabel: String = com.example.data.SearchEngine.DUCKDUCKGO.label,
    oneTimeEngineLabel: String? = null,
    customSearchEngines: List<com.example.data.CustomSearchEngineEntity> = emptyList(),
    onSelectSearchOption: (searchEngineId: String?, isPrivateSearch: Boolean) -> Unit = { _, _ -> },
    suggestions: List<com.example.data.SearchSuggestionItem>,
    onFetchSuggestions: (String) -> Unit,
    onClearSuggestions: () -> Unit,
    onNavigateUrl: (String) -> Unit,
    onSelectOpenTab: (String) -> Unit = {},
    onCopyCalculatorResult: (String) -> Unit = {},
    onOpenQrScanner: () -> Unit = {},
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var showEngineMenu by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        delay(60)
        runCatching {
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .clickable(
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .testTag("center_top_search_popup_overlay")
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 8.dp, start = 16.dp, end = 16.dp)
                .widthIn(max = 520.dp)
                .fillMaxWidth()
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFF121216).copy(alpha = 0.96f),
                border = BorderStroke(
                    1.dp,
                    if (isPrivate) Color(0xFFC084FC).copy(alpha = 0.65f) else Color(0xFF3F3F46)
                ),
                shadowElevation = 14.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .testTag("center_top_search_popup_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 8.dp, end = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Search Engine Icon immediately to the LEFT of the Search icon; opens engine & private search options
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(width = 42.dp, height = 48.dp)
                                .clip(CircleShape)
                                .clickable { showEngineMenu = true }
                                .semantics {
                                    contentDescription = "Search engine $activeEngineLabel, tap to switch engine or private search"
                                }
                                .testTag("search_popup_engine_selector_button")
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF1E1E24),
                                border = BorderStroke(1.dp, Color(0xFF34343D)),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                    val activeCustomTemplate = customSearchEngines
                                        .find { it.id == activeEngineId }
                                        ?.searchUrlTemplate
                                    SearchEngineIcon(
                                        engineId = activeEngineId,
                                        engineLabel = activeEngineLabel,
                                        customSearchUrlTemplate = activeCustomTemplate,
                                        size = 24.dp
                                    )
                                }
                            }
                        }

                        DropdownMenu(
                            expanded = showEngineMenu,
                            onDismissRequest = { showEngineMenu = false },
                            containerColor = Color(0xFF141417),
                            modifier = Modifier.testTag("search_popup_engine_options_menu")
                        ) {
                            Text(
                                text = "Quick Search (One-Time)",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFA1A1AA),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                            DropdownMenuItem(
                                text = { Text("Private Search", color = Color(0xFFF4F4F6)) },
                                leadingIcon = {
                                    ShadeGlassIcon(tint = Color(0xFFC084FC), size = 18.dp)
                                },
                                trailingIcon = if (isPrivate) {
                                    {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Private Search Active",
                                            tint = Color(0xFFC084FC),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else null,
                                onClick = {
                                    showEngineMenu = false
                                    onSelectSearchOption(
                                        oneTimeEngineLabel?.let { activeEngineId },
                                        !isOneTimePrivateSearch
                                    )
                                },
                                modifier = Modifier.testTag("search_popup_option_private_search")
                            )
                            HorizontalDivider(color = Color(0xFF27272A))
                            com.example.data.SearchEngine.entries.forEach { engine ->
                                val selected = activeEngineId.equals(engine.id, ignoreCase = true)
                                DropdownMenuItem(
                                    text = { Text(engine.label, color = Color(0xFFF4F4F6)) },
                                    leadingIcon = {
                                        SearchEngineIcon(
                                            engineId = engine.id,
                                            engineLabel = engine.label,
                                            size = 22.dp
                                        )
                                    },
                                    trailingIcon = if (selected) {
                                        {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Selected",
                                                tint = Color(0xFF60A5FA),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    } else null,
                                    onClick = {
                                        showEngineMenu = false
                                        onSelectSearchOption(engine.id, isOneTimePrivateSearch)
                                    },
                                    modifier = Modifier.testTag("search_popup_option_engine_${engine.id}")
                                )
                            }
                            if (customSearchEngines.isNotEmpty()) {
                                HorizontalDivider(color = Color(0xFF27272A))
                                customSearchEngines.forEach { customEngine ->
                                    val selected = activeEngineId == customEngine.id
                                    DropdownMenuItem(
                                        text = { Text(customEngine.name, color = Color(0xFFF4F4F6)) },
                                        leadingIcon = {
                                            SearchEngineIcon(
                                                engineId = customEngine.id,
                                                engineLabel = customEngine.name,
                                                customSearchUrlTemplate = customEngine.searchUrlTemplate,
                                                size = 22.dp
                                            )
                                        },
                                        trailingIcon = if (selected) {
                                            {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = "Selected",
                                                    tint = Color(0xFF34D399),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        } else null,
                                        onClick = {
                                            showEngineMenu = false
                                            onSelectSearchOption(customEngine.id, isOneTimePrivateSearch)
                                        },
                                        modifier = Modifier.testTag("search_popup_option_engine_${customEngine.id}")
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    if (isPrivate) {
                        ShadeGlassIcon(tint = Color(0xFFC084FC), size = 16.dp)
                    } else {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = Color(0xFFD4D4D8),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    if (oneTimeEngineLabel != null) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFF27272E),
                            modifier = Modifier.padding(end = 6.dp)
                        ) {
                            Text(
                                text = oneTimeEngineLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF93C5FD),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    androidx.compose.foundation.text.BasicTextField(
                        value = query,
                        onValueChange = {
                            query = it
                            onFetchSuggestions(it)
                        },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = Color(0xFFF4F4F6)
                        ),
                        cursorBrush = androidx.compose.ui.graphics.SolidColor(Color(0xFFF4F4F6)),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                        keyboardActions = KeyboardActions(
                            onGo = {
                                if (query.isNotBlank()) {
                                    keyboardController?.hide()
                                    onNavigateUrl(query)
                                }
                            }
                        ),
                        decorationBox = { innerTextField ->
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (query.isEmpty()) {
                                    val hint = when {
                                        oneTimeEngineLabel != null && isPrivate ->
                                            "Private search ($oneTimeEngineLabel)..."
                                        oneTimeEngineLabel != null ->
                                            "Search $oneTimeEngineLabel (one-time)..."
                                        isPrivate ->
                                            "Private Search..."
                                        else -> "Search or enter address..."
                                    }
                                    Text(
                                        text = hint,
                                        style = MaterialTheme.typography.bodyMedium,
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
                            .focusRequester(focusRequester)
                            .testTag("center_top_search_input")
                    )
                    IconButton(
                        onClick = onOpenQrScanner,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("search_qr_scan_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = "Scan QR Code",
                            tint = Color(0xFFD4D4D8),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    if (query.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                query = ""
                                onClearSuggestions()
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear",
                                tint = Color(0xFFA1A1AA),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    } else {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = Color(0xFF71717A),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            if (suggestions.isNotEmpty()) {
                SearchSuggestionsDropdown(
                    suggestions = suggestions,
                    onSelectSuggestion = { target ->
                        keyboardController?.hide()
                        onNavigateUrl(target)
                    },
                    onSelectOpenTab = { tabId ->
                        keyboardController?.hide()
                        onSelectOpenTab(tabId)
                    },
                    onCopyCalculatorResult = { calc ->
                        keyboardController?.hide()
                        onCopyCalculatorResult(calc)
                    }
                )
            }
        }
    }
}

@Composable
internal fun FirefoxToolbar(
    uiState: ZenBrowserUiState,
    isTopBar: Boolean,
    suggestions: List<com.example.data.SearchSuggestionItem> = emptyList(),
    onFetchSuggestions: (String) -> Unit = {},
    onClearSuggestions: () -> Unit = {},
    onToggleSidebar: () -> Unit,
    onNavigateUrl: (String) -> Unit,
    onSelectSearchOption: (String?, Boolean) -> Unit = { _, _ -> },
    onSelectOpenTab: (String) -> Unit = {},
    onCopyCalculatorResult: (String) -> Unit = {},
    onGoBack: () -> Unit,
    onGoForward: () -> Unit,
    canGoBack: Boolean = uiState.canGoBack,
    canGoForward: Boolean = uiState.canGoForward,
    onReload: () -> Unit,
    onGoHome: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenSiteInfo: () -> Unit = {},
    onOpenShareSheet: () -> Unit = {},
    onOpenQrScanner: () -> Unit = {},
    onSwipeSwitchTab: (next: Boolean) -> Unit = {},
    onOpenExtensions: () -> Unit,
    onOpenExtensionPopup: (com.example.data.FirefoxExtensionEntity) -> Unit = {},
    onToggleReader: () -> Unit,
    onToggleDesktopMode: () -> Unit = {},
    onOpenMediaCapture: () -> Unit = {},
    onOpenAdm: () -> Unit = {}
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val addressEditFocusRequester = remember { FocusRequester() }
    val focusedUrl = uiState.focusedTab?.url ?: "zen://home"
    val isPrivate = uiState.isCurrentContextPrivate
    var isEditingUrl by remember { mutableStateOf(false) }
    var textValue by remember(focusedUrl) {
        val raw = if (focusedUrl == "zen://home") "" else focusedUrl
        mutableStateOf(TextFieldValue(text = raw, selection = TextRange.Zero))
    }
    var isAddressInputFocused by remember { mutableStateOf(false) }
    var pillDragDeltaX by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isEditingUrl) {
        if (isEditingUrl) {
            delay(50)
            runCatching {
                addressEditFocusRequester.requestFocus()
                keyboardController?.show()
            }
            delay(32)
            if (textValue.text.isNotEmpty()) {
                textValue = textValue.copy(selection = TextRange(0, textValue.text.length))
            }
        } else {
            if (textValue.selection != TextRange.Zero) {
                textValue = textValue.copy(selection = TextRange.Zero)
            }
            onClearSuggestions()
        }
    }

    val insetModifier = if (isTopBar) {
        if (!uiState.isCompactFullscreen) {
            Modifier.windowInsetsPadding(WindowInsets.statusBars)
        } else {
            Modifier
        }
    } else {
        Modifier.windowInsetsPadding(WindowInsets.navigationBars)
    }

    Column(
        modifier = insetModifier
            .fillMaxWidth()
            .background(Color(0xFF0A0A0D))
            .testTag("zen_floating_command_bar")
    ) {
        if (!isTopBar) {
            HorizontalDivider(color = Color(0xFF222226), thickness = 1.dp)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (!isEditingUrl) {
                IconButton(
                    onClick = onToggleSidebar,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("toggle_sidebar_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ViewSidebar,
                        contentDescription = "Sidebar",
                        tint = Color(0xFFD4D4D8),
                        modifier = Modifier.size(19.dp)
                    )
                }

                IconButton(
                    onClick = onGoBack,
                    enabled = canGoBack,
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("nav_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = if (canGoBack) Color(0xFFD4D4D8) else Color(0xFF52525B),
                        modifier = Modifier.size(18.dp)
                    )
                }

                IconButton(
                    onClick = onGoForward,
                    enabled = canGoForward,
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("nav_forward_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Forward",
                        tint = if (canGoForward) Color(0xFFD4D4D8) else Color(0xFF52525B),
                        modifier = Modifier.size(18.dp)
                    )
                }

                Surface(
                    onClick = {
                        val raw = if (focusedUrl == "zen://home") "" else focusedUrl
                        textValue = TextFieldValue(text = raw, selection = TextRange(0, raw.length))
                        isEditingUrl = true
                    },
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF141417),
                    border = BorderStroke(1.dp, Color(0xFF27272A)),
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .pointerInput(uiState.sidebarConfig.bottomBarSwipeTabSwitch) {
                            if (uiState.sidebarConfig.bottomBarSwipeTabSwitch) {
                                detectHorizontalDragGestures(
                                    onDragStart = { pillDragDeltaX = 0f },
                                    onDragCancel = { pillDragDeltaX = 0f },
                                    onDragEnd = {
                                        if (kotlin.math.abs(pillDragDeltaX) > 48f) {
                                            onSwipeSwitchTab(pillDragDeltaX < 0f)
                                        }
                                        pillDragDeltaX = 0f
                                    },
                                    onHorizontalDrag = { change, dragAmount ->
                                        change.consume()
                                        pillDragDeltaX += dragAmount
                                    }
                                )
                            }
                        }
                        .testTag("address_bar_pill")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onOpenPrivacy,
                            modifier = Modifier
                                .size(26.dp)
                                .testTag("address_shield_badge")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = "Tracking Protection",
                                tint = if (uiState.privacyConfig.blockTrackersAndAds) Color(0xFFD4D4D8) else Color(0xFF71717A),
                                modifier = Modifier.size(15.dp)
                            )
                        }

                        if (isPrivate) {
                            ShadeGlassIcon(tint = Color(0xFFF4F4F6), size = 14.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                        } else if (focusedUrl.startsWith("https")) {
                            IconButton(
                                onClick = onOpenSiteInfo,
                                modifier = Modifier
                                    .size(24.dp)
                                    .testTag("address_site_info_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Site Security & Permissions",
                                    tint = Color(0xFF34D399),
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(2.dp))
                        } else if (focusedUrl == "zen://home") {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = Color(0xFFA1A1AA),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        } else {
                            IconButton(
                                onClick = onOpenSiteInfo,
                                modifier = Modifier
                                    .size(24.dp)
                                    .testTag("address_site_info_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LockOpen,
                                    contentDescription = "Site Security & Permissions (Not Encrypted)",
                                    tint = Color(0xFFFBBF24),
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(2.dp))
                        }

                        Text(
                            text = if (focusedUrl == "zen://home") {
                                "Search or enter URL..."
                            } else {
                                ZenPrivacyEngine.extractHostDisplay(focusedUrl)
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (focusedUrl == "zen://home") Color(0xFF71717A) else Color(0xFFF4F4F6),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        if (focusedUrl != "zen://home") {
                            IconButton(
                                onClick = onToggleReader,
                                modifier = Modifier
                                    .size(26.dp)
                                    .testTag("cmd_reader_mode_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MenuBook,
                                    contentDescription = "Reader View",
                                    tint = if (uiState.isReaderModeEnabled) Color(0xFFF4F4F6) else Color(0xFF71717A),
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            IconButton(
                                onClick = onReload,
                                modifier = Modifier
                                    .size(26.dp)
                                    .testTag("nav_reload_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Reload",
                                    tint = Color(0xFFA1A1AA),
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        } else {
                            IconButton(
                                onClick = onOpenQrScanner,
                                modifier = Modifier
                                    .size(26.dp)
                                    .testTag("toolbar_qr_scan_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.QrCodeScanner,
                                    contentDescription = "Scan QR Code",
                                    tint = Color(0xFFA1A1AA),
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = onGoHome,
                            modifier = Modifier
                                .size(26.dp)
                                .testTag("nav_home_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Home,
                                contentDescription = "Home Page",
                                tint = Color(0xFFA1A1AA),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }

                // Render Pinned Extensions from SidebarConfig with live GeckoView/unpacked icons & badges
                val pinnedToolbarContext = LocalContext.current
                val nativeActionStates by com.example.gecko.ZenGeckoManager.nativeActionStates.collectAsStateWithLifecycle()
                val pinnedExts = uiState.sidebarConfig.pinnedExtensionIds.mapNotNull { id ->
                    uiState.firefoxExtensions.find { it.id == id && it.isInstalled }
                }

                pinnedExts.forEach { ext ->
                    val nativeUi = listOf(ext.amoSlug, ext.id, ext.name)
                        .filter { it.isNotBlank() }
                        .firstNotNullOfOrNull { key ->
                            nativeActionStates[key] ?: com.example.gecko.ZenGeckoManager.getNativeActionUi(key)
                        }
                    val unpackedBmp = remember(ext.id, ext.amoSlug, ext.name) {
                        if (nativeUi?.iconBitmap == null) {
                            com.example.extensions.ZenUnpackedExtensionStore.loadIconBitmap(
                                pinnedToolbarContext,
                                ext.id,
                                ext.amoSlug,
                                ext.name
                            )
                        } else null
                    }
                    val iconBmp = nativeUi?.iconBitmap ?: unpackedBmp
                    val badgeText = when {
                        !ext.isEnabled -> null
                        !nativeUi?.badgeText.isNullOrBlank() -> nativeUi?.badgeText
                        ext.id == "ff_ublock_origin" && uiState.recentBlockedEvents.isNotEmpty() -> {
                            val blockedCount = uiState.recentBlockedEvents.size
                            if (blockedCount > 99) "99+" else blockedCount.toString()
                        }
                        else -> null
                    }
                    val badgeColor = nativeUi?.badgeBackgroundColor?.let { Color(it) } ?: Color(0xFF800000)

                    IconButton(
                        onClick = { onOpenExtensionPopup(ext) },
                        modifier = Modifier
                            .size(34.dp)
                            .testTag(if (ext.id == "ff_ublock_origin") "toolbar_ublock_button" else "toolbar_pinned_ext_${ext.id}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (iconBmp != null) {
                                androidx.compose.foundation.Image(
                                    bitmap = iconBmp.asImageBitmap(),
                                    contentDescription = ext.name,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )
                            } else {
                                Icon(
                                    imageVector = when {
                                        ext.id == "ff_ublock_origin" -> Icons.Default.Shield
                                        ext.id.contains("dark") -> Icons.Default.Settings
                                        ext.id.contains("privacy") -> Icons.Default.Security
                                        else -> Icons.Default.Extension
                                    },
                                    contentDescription = if (ext.id == "ff_ublock_origin") {
                                        "uBlock Origin (${uiState.recentBlockedEvents.size} blocked)"
                                    } else {
                                        "${ext.name} Options"
                                    },
                                    tint = when {
                                        !ext.isEnabled -> Color(0xFF71717A)
                                        ext.id == "ff_ublock_origin" -> Color(0xFF34D399)
                                        else -> Color(0xFF60A5FA)
                                    },
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            if (!badgeText.isNullOrBlank()) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 5.dp, y = (-4).dp)
                                        .clip(CircleShape)
                                        .background(badgeColor)
                                        .padding(horizontal = 3.dp, vertical = 0.5.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = badgeText,
                                        color = Color.White,
                                        fontSize = 7.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                if (isTopBar || uiState.sidebarConfig.showBottomExtensionsButton) {
                    IconButton(
                        onClick = onOpenExtensions,
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("toolbar_extensions_button")
                    ) {
                        val ublockOn = uiState.firefoxExtensions.any { it.id == "ff_ublock_origin" && it.isInstalled && it.isEnabled }
                        Icon(
                            imageVector = Icons.Default.Extension,
                            contentDescription = "Firefox Add-ons & Extensions Menu",
                            tint = if (ublockOn) Color(0xFF34D399) else Color(0xFFD4D4D8),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Dedicated Media Capture Button with live stream count badge
                val focusedTabId = uiState.focusedTab?.id ?: ""
                val detectedMedia by com.example.mediacapture.MediaCaptureStore.observe(focusedTabId).collectAsStateWithLifecycle(emptyList())

                if (focusedUrl != "zen://home") {
                    IconButton(
                        onClick = onOpenMediaCapture,
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("toolbar_media_capture_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Videocam,
                                contentDescription = "Media Capture & Sniffer (${detectedMedia.size} streams)",
                                tint = if (detectedMedia.isNotEmpty()) Color(0xFFEF4444) else Color(0xFFD4D4D8),
                                modifier = Modifier.size(18.dp)
                            )
                            if (detectedMedia.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 4.dp, y = (-4).dp)
                                        .size(13.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFEF4444)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = detectedMedia.size.coerceAtMost(99).toString(),
                                        color = Color.White,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                if (focusedUrl != "zen://home" && focusedUrl.isNotBlank()) {
                    IconButton(
                        onClick = onOpenShareSheet,
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("toolbar_share_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share, QR & Export PDF",
                            tint = Color(0xFFD4D4D8),
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    val isDesktop = uiState.isFocusedTabDesktopMode
                    IconButton(
                        onClick = onToggleDesktopMode,
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("toolbar_desktop_mode_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DesktopWindows,
                            contentDescription = if (isDesktop) "Desktop Site: Active (Tap for Mobile)" else "Request Desktop Site",
                            tint = if (isDesktop) Color(0xFF60A5FA) else Color(0xFFD4D4D8),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            } else {
                // Slim, non-clipped pill editing bar inside the 50.dp toolbar
                val activeEngineId = uiState.activeSearchEngineId
                val activeEngineLabel = uiState.activeSearchEngineLabel
                val customSearchEngines = uiState.customSearchEngines
                val isOneTimePrivate = uiState.isOneTimePrivateSearch
                var showToolbarEngineMenu by remember { mutableStateOf(false) }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF141417),
                    border = BorderStroke(1.dp, Color(0xFF71717A)),
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 6.dp, end = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .clickable { showToolbarEngineMenu = true }
                                    .semantics {
                                        contentDescription = "Quick search engine $activeEngineLabel, tap to switch"
                                    }
                                    .testTag("toolbar_search_engine_selector_button")
                            ) {
                                val activeCustomTemplate = customSearchEngines
                                    .find { it.id == activeEngineId }
                                    ?.searchUrlTemplate
                                SearchEngineIcon(
                                    engineId = activeEngineId,
                                    engineLabel = activeEngineLabel,
                                    customSearchUrlTemplate = activeCustomTemplate,
                                    size = 18.dp
                                )
                            }

                            DropdownMenu(
                                expanded = showToolbarEngineMenu,
                                onDismissRequest = { showToolbarEngineMenu = false },
                                containerColor = Color(0xFF141417),
                                modifier = Modifier.testTag("toolbar_search_engine_options_menu")
                            ) {
                                Text(
                                    text = "Quick Search (One-Time)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFA1A1AA),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                                DropdownMenuItem(
                                    text = { Text("Private Search", color = Color(0xFFF4F4F6)) },
                                    leadingIcon = {
                                        ShadeGlassIcon(tint = Color(0xFFC084FC), size = 18.dp)
                                    },
                                    trailingIcon = if (isPrivate || isOneTimePrivate) {
                                        {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Private Search Active",
                                                tint = Color(0xFFC084FC),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    } else null,
                                    onClick = {
                                        showToolbarEngineMenu = false
                                        onSelectSearchOption(
                                            uiState.oneTimeSearchEngineId,
                                            !isOneTimePrivate
                                        )
                                    },
                                    modifier = Modifier.testTag("toolbar_search_option_private_search")
                                )
                                HorizontalDivider(color = Color(0xFF27272A))
                                com.example.data.SearchEngine.entries.forEach { engine ->
                                    val selected = activeEngineId.equals(engine.id, ignoreCase = true)
                                    DropdownMenuItem(
                                        text = { Text(engine.label, color = Color(0xFFF4F4F6)) },
                                        leadingIcon = {
                                            SearchEngineIcon(
                                                engineId = engine.id,
                                                engineLabel = engine.label,
                                                size = 20.dp
                                            )
                                        },
                                        trailingIcon = if (selected) {
                                            {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = "Selected",
                                                    tint = Color(0xFF60A5FA),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        } else null,
                                        onClick = {
                                            showToolbarEngineMenu = false
                                            onSelectSearchOption(engine.id, isOneTimePrivate)
                                        },
                                        modifier = Modifier.testTag("toolbar_search_option_engine_${engine.id}")
                                    )
                                }
                                if (customSearchEngines.isNotEmpty()) {
                                    HorizontalDivider(color = Color(0xFF27272A))
                                    customSearchEngines.forEach { customEngine ->
                                        val selected = activeEngineId == customEngine.id
                                        DropdownMenuItem(
                                            text = { Text(customEngine.name, color = Color(0xFFF4F4F6)) },
                                            leadingIcon = {
                                                SearchEngineIcon(
                                                    engineId = customEngine.id,
                                                    engineLabel = customEngine.name,
                                                    customSearchUrlTemplate = customEngine.searchUrlTemplate,
                                                    size = 20.dp
                                                )
                                            },
                                            trailingIcon = if (selected) {
                                                {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = "Selected",
                                                        tint = Color(0xFF34D399),
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            } else null,
                                            onClick = {
                                                showToolbarEngineMenu = false
                                                onSelectSearchOption(customEngine.id, isOneTimePrivate)
                                            },
                                            modifier = Modifier.testTag("toolbar_search_option_engine_${customEngine.id}")
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        androidx.compose.foundation.text.BasicTextField(
                            value = textValue,
                            onValueChange = {
                                textValue = it
                                onFetchSuggestions(it.text)
                            },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = Color(0xFFF4F4F6)
                            ),
                            cursorBrush = androidx.compose.ui.graphics.SolidColor(Color(0xFFF4F4F6)),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                            keyboardActions = KeyboardActions(
                                onGo = {
                                    if (textValue.text.isNotBlank()) {
                                        onNavigateUrl(textValue.text)
                                    }
                                    isEditingUrl = false
                                    onClearSuggestions()
                                    keyboardController?.hide()
                                    focusManager.clearFocus()
                                }
                            ),
                            decorationBox = { innerTextField ->
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    if (textValue.text.isEmpty()) {
                                        Text(
                                            text = "Search or enter URL...",
                                            style = MaterialTheme.typography.bodyMedium,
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
                                .focusRequester(addressEditFocusRequester)
                                .onFocusChanged { focusState ->
                                    val nowFocused = focusState.isFocused
                                    if (nowFocused && !isAddressInputFocused && textValue.text.isNotEmpty()) {
                                        textValue = textValue.copy(selection = TextRange(0, textValue.text.length))
                                    } else if (!nowFocused && textValue.selection != TextRange.Zero) {
                                        textValue = textValue.copy(selection = TextRange.Zero)
                                    }
                                    isAddressInputFocused = nowFocused
                                }
                                .testTag("address_bar_edit_input")
                        )
                        IconButton(
                            onClick = {
                                textValue = TextFieldValue("")
                                onClearSuggestions()
                                isEditingUrl = false
                                keyboardController?.hide()
                                focusManager.clearFocus()
                            },
                            modifier = Modifier.size(26.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Cancel",
                                tint = Color(0xFFA1A1AA),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }

        if (isEditingUrl && suggestions.isNotEmpty()) {
            SearchSuggestionsDropdown(
                suggestions = suggestions,
                onSelectSuggestion = { target ->
                    onNavigateUrl(target)
                    isEditingUrl = false
                    onClearSuggestions()
                    keyboardController?.hide()
                    focusManager.clearFocus()
                },
                onSelectOpenTab = { tabId ->
                    onSelectOpenTab(tabId)
                    isEditingUrl = false
                    onClearSuggestions()
                    keyboardController?.hide()
                    focusManager.clearFocus()
                },
                onCopyCalculatorResult = { calc ->
                    onCopyCalculatorResult(calc)
                    isEditingUrl = false
                    onClearSuggestions()
                    keyboardController?.hide()
                    focusManager.clearFocus()
                }
            )
        }

        if (isTopBar) {
            HorizontalDivider(color = Color(0xFF222226), thickness = 1.dp)
        }
    }
}

@Composable
private fun SplitViewDividerBar(
    primaryTitle: String,
    secondaryTitle: String,
    focusedPane: FocusedPane,
    onDragDelta: (Float) -> Unit,
    onSwapPanes: () -> Unit,
    onPickDifferentTab: () -> Unit,
    onCloseSplit: () -> Unit
) {
    Surface(
        color = Color(0xFF101014),
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp)
            .pointerInput(Unit) {
                detectVerticalDragGestures { change, dragAmount ->
                    change.consume()
                    onDragDelta(dragAmount)
                }
            }
            .testTag("split_view_divider_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.DragHandle,
                    contentDescription = "Drag to Resize Split View",
                    tint = Color(0xFFF4F4F6),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (focusedPane == FocusedPane.PRIMARY) {
                        "● $primaryTitle  /  $secondaryTitle  (Double-tap pane to focus)"
                    } else {
                        "$primaryTitle  /  ● $secondaryTitle  (Double-tap pane to focus)"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFD4D4D8),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onPickDifferentTab,
                    modifier = Modifier.size(26.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Splitscreen,
                        contentDescription = "Select split tabs in Side Panel",
                        tint = Color(0xFFD4D4D8),
                        modifier = Modifier.size(14.dp)
                    )
                }
                IconButton(
                    onClick = onSwapPanes,
                    modifier = Modifier
                        .size(26.dp)
                        .testTag("swap_split_panes_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.SwapVert,
                        contentDescription = "Swap panes",
                        tint = Color(0xFFD4D4D8),
                        modifier = Modifier.size(15.dp)
                    )
                }
                IconButton(
                    onClick = onCloseSplit,
                    modifier = Modifier
                        .size(26.dp)
                        .testTag("close_split_view_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Exit Split View",
                        tint = Color(0xFFA1A1AA),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FindInPageBar(
    query: String,
    currentMatch: Int,
    totalMatches: Int,
    matchCase: Boolean,
    onQueryChange: (String) -> Unit,
    onStepBackward: () -> Unit,
    onStepForward: () -> Unit,
    onToggleMatchCase: () -> Unit,
    onClose: () -> Unit
) {
    Surface(
        color = Color(0xFF101014),
        border = BorderStroke(1.dp, Color(0xFF27272A)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("find_in_page_bar")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("Find in page") },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("find_in_page_input")
            )
            if (query.isNotEmpty()) {
                Text(
                    text = if (totalMatches > 0) "$currentMatch/$totalMatches" else "0/0",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (totalMatches > 0) Color(0xFFF4F4F6) else Color(0xFFF87171),
                    modifier = Modifier
                        .padding(horizontal = 6.dp)
                        .testTag("find_in_page_counter")
                )
            }
            Surface(
                onClick = onToggleMatchCase,
                shape = RoundedCornerShape(8.dp),
                color = if (matchCase) Color(0xFF2563EB).copy(alpha = 0.25f) else Color.Transparent,
                border = BorderStroke(1.dp, if (matchCase) Color(0xFF60A5FA) else Color.Transparent),
                modifier = Modifier.testTag("find_in_page_match_case")
            ) {
                Text(
                    text = "Aa",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (matchCase) Color(0xFF93C5FD) else Color(0xFFA1A1AA),
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp)
                )
            }
            IconButton(
                onClick = onStepBackward,
                enabled = query.isNotEmpty(),
                modifier = Modifier.size(36.dp).testTag("find_in_page_prev")
            ) {
                Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Previous match", tint = Color(0xFFD4D4D8))
            }
            IconButton(
                onClick = onStepForward,
                enabled = query.isNotEmpty(),
                modifier = Modifier.size(36.dp).testTag("find_in_page_next")
            ) {
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Next match", tint = Color(0xFFD4D4D8))
            }
            IconButton(onClick = onClose, modifier = Modifier.size(36.dp).testTag("find_in_page_close")) {
                Icon(imageVector = Icons.Default.Close, contentDescription = "Close find", tint = Color(0xFFA1A1AA))
            }
        }
    }
}

@Composable
private fun SearchSuggestionsDropdown(
    suggestions: List<com.example.data.SearchSuggestionItem>,
    onSelectSuggestion: (String) -> Unit,
    onSelectOpenTab: (String) -> Unit = {},
    onCopyCalculatorResult: (String) -> Unit = {}
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF141418),
        border = BorderStroke(1.dp, Color(0xFF27272A)),
        shadowElevation = 8.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp)
            .testTag("search_suggestions_dropdown")
    ) {
        LazyColumn(
            modifier = Modifier.heightIn(max = 280.dp)
        ) {
            items(suggestions) { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            when (item.type) {
                                com.example.data.SuggestionType.OPEN_TAB -> {
                                    val tId = item.tabId
                                    if (!tId.isNullOrBlank()) onSelectOpenTab(tId)
                                    else onSelectSuggestion(item.target)
                                }
                                com.example.data.SuggestionType.CALCULATOR -> {
                                    onCopyCalculatorResult(item.target)
                                }
                                else -> onSelectSuggestion(item.target)
                            }
                        }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val icon = when (item.type) {
                        com.example.data.SuggestionType.OPEN_TAB -> Icons.Default.Tab
                        com.example.data.SuggestionType.BOOKMARK -> Icons.Default.Bookmark
                        com.example.data.SuggestionType.HISTORY -> Icons.Default.History
                        com.example.data.SuggestionType.CALCULATOR -> Icons.Default.Calculate
                        com.example.data.SuggestionType.SEARCH_QUERY -> Icons.Default.Search
                    }
                    val iconTint = when (item.type) {
                        com.example.data.SuggestionType.OPEN_TAB -> Color(0xFF34D399)
                        com.example.data.SuggestionType.BOOKMARK -> Color(0xFFF59E0B)
                        com.example.data.SuggestionType.HISTORY -> Color(0xFF60A5FA)
                        com.example.data.SuggestionType.CALCULATOR -> Color(0xFFA78BFA)
                        com.example.data.SuggestionType.SEARCH_QUERY -> Color(0xFFA1A1AA)
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = item.type.name,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFF4F4F6),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val sub = item.subtitle
                        if (!sub.isNullOrBlank()) {
                            Text(
                                text = sub,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF9CA3AF),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (item.type == com.example.data.SuggestionType.OPEN_TAB) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFF10B981).copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = "Switch",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF34D399),
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                HorizontalDivider(color = Color(0xFF222226), thickness = 0.5.dp)
            }
        }
    }
}


