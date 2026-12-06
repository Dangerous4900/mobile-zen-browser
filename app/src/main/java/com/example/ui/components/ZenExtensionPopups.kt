package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.FirefoxExtensionEntity
import com.example.extensions.ZenUnpackedExtensionStore
import com.example.gecko.ZenGeckoManager
import com.example.privacy.ZenPrivacyEngine
import com.example.ui.ZenBrowserUiState

/**
 * Extensions Menu Popup:
 * Recreates the exact Zen Browser side panel extension popover (Image 1):
 * - Top Action Row: Bookmark, Screenshot, Reader mode, Share
 * - "Extensions" header
 * - 4-column compact grid of extension tiles with badges (uBlock with badge 14, Badger with badge 5, etc.)
 * - "+" tile to add more extensions
 * - "Settings" section: Tracking Protection Enabled
 * - Bottom Bar: "Secure" lock pill, Clean/Broom button, "..." menu
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ZenExtensionsMenuPopup(
    uiState: ZenBrowserUiState,
    activeTabDomain: String,
    onDismiss: () -> Unit,
    onSelectExtension: (FirefoxExtensionEntity) -> Unit,
    onToggleExtension: (FirefoxExtensionEntity) -> Unit,
    onOpenManageExtensions: () -> Unit,
    onSavePageOffline: () -> Unit = {}
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val nativeActionStates by ZenGeckoManager.nativeActionStates.collectAsStateWithLifecycle()
    val installedExtensions = remember(uiState.firefoxExtensions) {
        val list = uiState.firefoxExtensions.filter { it.isInstalled }.toMutableList()
        // Ensure uBlock Origin is first in the grid
        val ublockIdx = list.indexOfFirst { it.id == "ff_ublock_origin" }
        if (ublockIdx > 0) {
            val ublock = list.removeAt(ublockIdx)
            list.add(0, ublock)
        }
        list
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x75000000))
                .clickable { onDismiss() }
                .padding(horizontal = 14.dp, vertical = 32.dp),
            contentAlignment = if (uiState.sidebarConfig.position == com.example.data.SidebarPosition.RIGHT) {
                Alignment.CenterEnd
            } else {
                Alignment.CenterStart
            }
        ) {
            Surface(
                modifier = Modifier
                    .width(300.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .shadow(30.dp, RoundedCornerShape(16.dp))
                    .testTag("zen_extensions_menu_popup"),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF1E1E22),
                border = BorderStroke(1.dp, Color(0xFF2E2E36))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 480.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Top quick actions bar (Bookmark, Save Offline, Screenshot, Reader, Share)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF26262D))
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { onDismiss() },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.BookmarkBorder,
                                contentDescription = "Bookmark",
                                tint = Color(0xFFD4D4D8),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                onSavePageOffline()
                                onDismiss()
                            },
                            modifier = Modifier.size(36.dp).testTag("save_page_offline_quick_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudOff,
                                contentDescription = "Save Page Offline",
                                tint = Color(0xFF818CF8),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = { onDismiss() },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Screenshot",
                                tint = Color(0xFFD4D4D8),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = { onDismiss() },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = "Reader View",
                                tint = Color(0xFFD4D4D8),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = { onDismiss() },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share",
                                tint = Color(0xFFD4D4D8),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Section Title: "Extensions"
                    Text(
                        text = "Extensions",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF4F4F6),
                        fontSize = 14.sp
                    )

                    // 4-Column Compact Icon Grid (Zen Browser desktop style with FlowRow for full scrollability)
                    androidx.compose.foundation.layout.FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        maxItemsInEachRow = 4
                    ) {
                        installedExtensions.forEach { ext ->
                            val nativeUi = remember(ext.id, ext.amoSlug, ext.name, nativeActionStates) {
                                lookupNativeActionUi(ext, nativeActionStates)
                            }
                            val unpackedBmp = remember(ext.id, ext.amoSlug, ext.name) {
                                if (nativeUi?.iconBitmap == null) {
                                    ZenUnpackedExtensionStore.loadIconBitmap(context, ext.id, ext.amoSlug, ext.name)
                                } else null
                            }
                            val liveBadgeText = when {
                                !nativeUi?.badgeText.isNullOrBlank() -> nativeUi?.badgeText
                                ext.id == "ff_ublock_origin" && uiState.recentBlockedEvents.isNotEmpty() -> {
                                    val c = uiState.recentBlockedEvents.size
                                    if (c > 99) "99+" else c.toString()
                                }
                                else -> null
                            }
                            val liveBadgeBg = nativeUi?.badgeBackgroundColor?.let { Color(it) }
                                ?: if (ext.id == "ff_ublock_origin") Color(0xFF4B5563) else Color(0xFFF97316)

                            ExtensionGridTile(
                                extension = ext,
                                iconBitmap = nativeUi?.iconBitmap ?: unpackedBmp,
                                badgeText = liveBadgeText,
                                badgeBgColor = liveBadgeBg,
                                onClick = {
                                    onSelectExtension(ext)
                                }
                            )
                        }

                        // "+" button to add/install extensions
                        Surface(
                            onClick = {
                                onDismiss()
                                onOpenManageExtensions()
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF282830),
                            border = BorderStroke(1.dp, Color(0xFF383842)),
                            modifier = Modifier
                                .size(54.dp)
                                .testTag("add_extension_tile")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Add Extension",
                                    tint = Color(0xFFD4D4D8),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // Section: "Settings"
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Settings",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFF4F4F6),
                            fontSize = 14.sp
                        )

                        // Tracking Protection row
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF25252C),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tracking_protection_row")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFFBFDBFE),
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Shield,
                                            contentDescription = null,
                                            tint = Color(0xFF1E293B),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                Column {
                                    Text(
                                        text = "Tracking Protection",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFFF4F4F6),
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = "Enabled",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFA1A1AA),
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }

                    // Bottom Status Bar (Lock "Secure", Broom, "...")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // "Secure" chip with lock icon
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF282830),
                            border = BorderStroke(1.dp, Color(0xFF383842))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = Color(0xFFF4F4F6),
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Secure",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFFF4F4F6),
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Broom / Clean Cache Icon
                            IconButton(
                                onClick = { onDismiss() },
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF282830))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Brush,
                                    contentDescription = "Clean Cache",
                                    tint = Color(0xFFD4D4D8),
                                    modifier = Modifier.size(15.dp)
                                )
                            }

                            // "..." More Menu (Opens full extension settings)
                            IconButton(
                                onClick = {
                                    onDismiss()
                                    onOpenManageExtensions()
                                },
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF282830))
                                    .testTag("extensions_more_options_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreHoriz,
                                    contentDescription = "Manage Extensions",
                                    tint = Color(0xFFD4D4D8),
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

private fun lookupNativeActionUi(
    extension: FirefoxExtensionEntity,
    nativeStates: Map<String, ZenGeckoManager.NativeExtensionActionUi>
): ZenGeckoManager.NativeExtensionActionUi? {
    val candidates = listOf(extension.amoSlug, extension.id, extension.name)
        .filter { it.isNotBlank() }
    for (candidate in candidates) {
        nativeStates[candidate]?.let { return it }
        ZenGeckoManager.getNativeActionUi(candidate)?.let { return it }
    }
    return null
}

/**
 * 4x4 Grid Tile for an extension displaying real native/unpacked icons & badges.
 */
@Composable
private fun ExtensionGridTile(
    extension: FirefoxExtensionEntity,
    iconBitmap: android.graphics.Bitmap? = null,
    badgeText: String? = null,
    badgeBgColor: Color = Color(0xFFF97316),
    onClick: () -> Unit
) {
    val icon = resolveExtensionIcon(extension.id)
    val iconColor = resolveExtensionColor(extension.id, extension.isEnabled)

    Box(
        modifier = Modifier
            .size(54.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF282830))
            .clickable { onClick() }
            .testTag("extension_tile_${extension.id}"),
        contentAlignment = Alignment.Center
    ) {
        if (iconBitmap != null) {
            Image(
                bitmap = iconBitmap.asImageBitmap(),
                contentDescription = extension.name,
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(6.dp))
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = extension.name,
                tint = iconColor,
                modifier = Modifier.size(24.dp)
            )
        }

        if (!badgeText.isNullOrBlank() && extension.isEnabled) {
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = badgeBgColor,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-4).dp, y = 4.dp)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 9.sp,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                )
            }
        }
    }
}

/**
 * Laptop-Style Floating Options Window:
 * Automatically opens real native GeckoView WebExtension popups (from `.xpi` add-ons) or
 * interactive unpacked HTML popups (from `.crx`/`.zip`/folder extensions), falling back to
 * live Zen controls when no HTML popup bundle is attached.
 */
@Composable
fun ZenExtensionFloatingPopup(
    extension: FirefoxExtensionEntity,
    activeTabDomain: String,
    onDismiss: () -> Unit,
    onBackToMenu: () -> Unit,
    onToggleEnabled: () -> Unit,
    onLaunchUblockElementPicker: () -> Unit,
    onRunScript: (String) -> Unit,
    onReloadTab: () -> Unit,
    onOpenExtensionSettings: () -> Unit,
    uiState: ZenBrowserUiState? = null,
    onOpenUrlInTab: (String) -> Unit = {}
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val lookupKey = remember(extension.id, extension.amoSlug, extension.name) {
        extension.amoSlug.ifBlank { extension.name.ifBlank { extension.id } }
    }
    val hasNativePopup = remember(lookupKey, extension.isEnabled) {
        extension.isEnabled && ZenGeckoManager.hasNativePopupOrOptions(lookupKey)
    }
    val unpackedPopupFile = remember(extension.id, extension.amoSlug, extension.name, extension.isEnabled) {
        if (extension.isEnabled) {
            ZenUnpackedExtensionStore.resolvePopupFile(context, extension.id, extension.amoSlug, extension.name)
        } else null
    }
    val unpackedOptionsFile = remember(extension.id, extension.amoSlug, extension.name, extension.isEnabled) {
        if (extension.isEnabled) {
            ZenUnpackedExtensionStore.resolveOptionsFile(context, extension.id, extension.amoSlug, extension.name)
        } else null
    }

    var nativePopupSession by remember { mutableStateOf<org.mozilla.geckoview.GeckoSession?>(null) }
    var activeUnpackedHtmlFile by remember(extension.id) { mutableStateOf(unpackedPopupFile) }
    var nativeAutoLaunchAttempted by remember(extension.id) { mutableStateOf(false) }

    // Automatically open native GeckoView extension popup when the extension is backed by a real native XPI
    androidx.compose.runtime.LaunchedEffect(extension.id, hasNativePopup) {
        if (hasNativePopup && !nativeAutoLaunchAttempted) {
            nativeAutoLaunchAttempted = true
            ZenGeckoManager.openNativeExtensionPopup(lookupKey) { sess ->
                if (sess != null) {
                    nativePopupSession = sess
                }
            }
        }
    }

    androidx.compose.runtime.DisposableEffect(nativePopupSession) {
        val currentSession = nativePopupSession
        if (currentSession != null) {
            ZenGeckoManager.registerPopupCloseCallback(currentSession) {
                nativePopupSession = null
                onDismiss()
            }
        }
        onDispose {
            if (currentSession != null) {
                ZenGeckoManager.unregisterPopupCloseCallback(currentSession)
                runCatching {
                    if (currentSession.isOpen) {
                        currentSession.close()
                    }
                }
            }
        }
    }

    if (nativePopupSession != null) {
        val session = nativePopupSession!!
        Dialog(
            onDismissRequest = {
                nativePopupSession = null
                onDismiss()
            },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x99000000))
                    .clickable {
                        nativePopupSession = null
                        onDismiss()
                    }
                    .padding(horizontal = 16.dp, vertical = 28.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier
                        .widthIn(min = 300.dp, max = 420.dp)
                        .fillMaxWidth(0.94f)
                        .heightIn(min = 320.dp, max = 560.dp)
                        .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                        .shadow(28.dp, RoundedCornerShape(20.dp))
                        .testTag("native_gecko_extension_popup_dialog"),
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFF161820),
                    border = BorderStroke(1.dp, Color(0xFF2E3240))
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF1E222D))
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    nativePopupSession = null
                                    onBackToMenu()
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color(0xFFD4D4D8),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = extension.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF4F4F6),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center
                            )
                            IconButton(
                                onClick = {
                                    nativePopupSession = null
                                    onDismiss()
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close Native Popup",
                                    tint = Color(0xFFD4D4D8),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        androidx.compose.ui.viewinterop.AndroidView(
                            factory = { ctx ->
                                org.mozilla.geckoview.GeckoView(ctx).apply {
                                    setSession(session)
                                }
                            },
                            update = { gv ->
                                if (gv.session !== session) {
                                    runCatching {
                                        if (gv.session != null) gv.releaseSession()
                                    }
                                    gv.setSession(session)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }
                }
            }
        }
        return
    }

    val htmlFileToRender = activeUnpackedHtmlFile
    if (htmlFileToRender != null && htmlFileToRender.exists()) {
        val baseDir = remember(extension.id, extension.amoSlug, extension.name) {
            listOf(extension.id, extension.amoSlug, extension.name)
                .filter { it.isNotBlank() }
                .map { ZenUnpackedExtensionStore.extensionDir(context, it) }
                .firstOrNull { it.exists() }
                ?: htmlFileToRender.parentFile
                ?: context.filesDir
        }
        val meta = remember(extension.id, extension.amoSlug, extension.name) {
            ZenUnpackedExtensionStore.readMeta(context, extension.id, extension.amoSlug, extension.name)
        }
        val standaloneHtml = remember(htmlFileToRender.absolutePath, meta) {
            ZenUnpackedExtensionStore.buildStandalonePopupHtml(
                baseDir = baseDir,
                htmlFile = htmlFileToRender,
                shimScript = ZenPrivacyEngine.buildDesktopWebExtensionShimScript(),
                localeMessages = meta?.localeMessages ?: emptyMap()
            )
        }
        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x99000000))
                    .clickable { onDismiss() }
                    .padding(horizontal = 16.dp, vertical = 28.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier
                        .widthIn(min = 300.dp, max = 420.dp)
                        .fillMaxWidth(0.94f)
                        .heightIn(min = 320.dp, max = 560.dp)
                        .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                        .shadow(28.dp, RoundedCornerShape(20.dp))
                        .testTag("unpacked_extension_html_popup_dialog"),
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFF161820),
                    border = BorderStroke(1.dp, Color(0xFF2E3240))
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF1E222D))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = onBackToMenu, modifier = Modifier.size(32.dp)) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color(0xFFD4D4D8),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = extension.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF4F4F6),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center
                            )
                            if (unpackedOptionsFile != null && activeUnpackedHtmlFile?.absolutePath != unpackedOptionsFile.absolutePath) {
                                IconButton(
                                    onClick = { activeUnpackedHtmlFile = unpackedOptionsFile },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Settings,
                                        contentDescription = "Extension Options",
                                        tint = Color(0xFFD4D4D8),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    onDismiss()
                                    onOpenExtensionSettings()
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreHoriz,
                                    contentDescription = "Manage Extension",
                                    tint = Color(0xFFD4D4D8),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close",
                                    tint = Color(0xFFD4D4D8),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        androidx.compose.ui.viewinterop.AndroidView(
                            factory = { ctx ->
                                android.webkit.WebView(ctx).apply {
                                    settings.javaScriptEnabled = true
                                    settings.domStorageEnabled = true
                                    settings.allowFileAccess = true
                                    settings.useWideViewPort = true
                                    settings.loadWithOverviewMode = true
                                    webViewClient = object : android.webkit.WebViewClient() {
                                        override fun shouldOverrideUrlLoading(
                                            view: android.webkit.WebView?,
                                            request: android.webkit.WebResourceRequest?
                                        ): Boolean {
                                            val url = request?.url?.toString().orEmpty()
                                            if (url.startsWith("http://") || url.startsWith("https://")) {
                                                onOpenUrlInTab(url)
                                                onDismiss()
                                                return true
                                            }
                                            return false
                                        }
                                    }
                                    loadDataWithBaseURL(
                                        android.net.Uri.fromFile(htmlFileToRender.parentFile ?: baseDir).toString() + "/",
                                        standaloneHtml,
                                        "text/html",
                                        "UTF-8",
                                        null
                                    )
                                }
                            },
                            update = { wv ->
                                val tagPath = htmlFileToRender.absolutePath
                                if (wv.tag != tagPath) {
                                    wv.tag = tagPath
                                    wv.loadDataWithBaseURL(
                                        android.net.Uri.fromFile(htmlFileToRender.parentFile ?: baseDir).toString() + "/",
                                        standaloneHtml,
                                        "text/html",
                                        "UTF-8",
                                        null
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }
                }
            }
        }
        return
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x8A000000))
                .clickable { onDismiss() }
                .padding(horizontal = 14.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            when (extension.id) {
                "ff_ublock_origin" -> {
                    AuthenticUblockOriginDialogContent(
                        activeDomain = activeTabDomain,
                        isEnabled = extension.isEnabled,
                        uiState = uiState,
                        onTogglePower = onToggleEnabled,
                        onLaunchElementPicker = onLaunchUblockElementPicker,
                        onRunScript = onRunScript,
                        onReloadTab = onReloadTab,
                        onOpenSettings = onOpenExtensionSettings,
                        onClose = onDismiss,
                        onBackToMenu = onBackToMenu
                    )
                }
                "ff_dark_reader" -> {
                    AuthenticDarkReaderDialogContent(
                        activeDomain = activeTabDomain,
                        isEnabled = extension.isEnabled,
                        onTogglePower = onToggleEnabled,
                        onRunScript = onRunScript,
                        onReloadTab = onReloadTab,
                        onOpenSettings = onOpenExtensionSettings,
                        onClose = onDismiss,
                        onBackToMenu = onBackToMenu
                    )
                }
                "ff_privacy_badger" -> {
                    AuthenticPrivacyBadgerDialogContent(
                        activeDomain = activeTabDomain,
                        isEnabled = extension.isEnabled,
                        uiState = uiState,
                        onTogglePower = onToggleEnabled,
                        onReloadTab = onReloadTab,
                        onOpenSettings = onOpenExtensionSettings,
                        onClose = onDismiss,
                        onBackToMenu = onBackToMenu
                    )
                }
                "ff_sponsorblock" -> {
                    AuthenticSponsorBlockDialogContent(
                        activeDomain = activeTabDomain,
                        isEnabled = extension.isEnabled,
                        onTogglePower = onToggleEnabled,
                        onReloadTab = onReloadTab,
                        onOpenSettings = onOpenExtensionSettings,
                        onClose = onDismiss,
                        onBackToMenu = onBackToMenu
                    )
                }
                "ff_bitwarden" -> {
                    AuthenticBitwardenDialogContent(
                        activeDomain = activeTabDomain,
                        isEnabled = extension.isEnabled,
                        uiState = uiState,
                        onTogglePower = onToggleEnabled,
                        onClose = onDismiss,
                        onBackToMenu = onBackToMenu
                    )
                }
                "ff_violentmonkey" -> {
                    AuthenticViolentmonkeyDialogContent(
                        activeDomain = activeTabDomain,
                        isEnabled = extension.isEnabled,
                        uiState = uiState,
                        onTogglePower = onToggleEnabled,
                        onReloadTab = onReloadTab,
                        onOpenSettings = onOpenExtensionSettings,
                        onClose = onDismiss,
                        onBackToMenu = onBackToMenu
                    )
                }
                "ff_return_dislike" -> {
                    AuthenticReturnDislikeDialogContent(
                        activeDomain = activeTabDomain,
                        isEnabled = extension.isEnabled,
                        onTogglePower = onToggleEnabled,
                        onReloadTab = onReloadTab,
                        onClose = onDismiss,
                        onBackToMenu = onBackToMenu
                    )
                }
                else -> {
                    AuthenticGeneralExtensionDialogContent(
                        extension = extension,
                        activeDomain = activeTabDomain,
                        onTogglePower = onToggleEnabled,
                        onRunScript = onRunScript,
                        onReloadTab = onReloadTab,
                        onOpenNativePopup = {
                            ZenGeckoManager.openNativeExtensionPopup(lookupKey) { sess ->
                                if (sess != null) {
                                    nativePopupSession = sess
                                } else {
                                    onDismiss()
                                }
                            }
                        },
                        onOpenNativeOptions = {
                            if (ZenGeckoManager.openNativeExtensionOptions(lookupKey)) {
                                onDismiss()
                            } else if (unpackedOptionsFile != null) {
                                activeUnpackedHtmlFile = unpackedOptionsFile
                            } else {
                                onOpenExtensionSettings()
                            }
                        },
                        onOpenSettings = onOpenExtensionSettings,
                        onClose = onDismiss,
                        onBackToMenu = onBackToMenu
                    )
                }
            }
        }
    }
}

/**
 * Exact replica of the uBlock Origin popup from Image 2:
 * - Domain title bar: "www.ecosia.org"
 * - Giant blue circular power button
 * - 5 toolbar icons: Element picker, Zapper, Cosmetic filtering, Remote fonts, Disable JS
 * - Blocked statistics text:
 *     "Blocked on this page: 14 (13%)"
 *     "Domains connected: 5 out of 8"
 *     "Blocked since install: 2,031 (5%)"
 * - Bottom tool icons: Zap, Pipette, Chat, Rules, Gear
 * - "More ⌄" and "Less ⌃"
 */
@Composable
private fun AuthenticUblockOriginDialogContent(
    activeDomain: String,
    isEnabled: Boolean,
    uiState: ZenBrowserUiState?,
    onTogglePower: () -> Unit,
    onLaunchElementPicker: () -> Unit,
    onRunScript: (String) -> Unit,
    onReloadTab: () -> Unit,
    onOpenSettings: () -> Unit,
    onClose: () -> Unit,
    onBackToMenu: () -> Unit
) {
    val cleanDomain = activeDomain.takeIf { it.isNotBlank() && it != "New Tab" } ?: "Zen Home"
    val recentBlocked = uiState?.recentBlockedEvents.orEmpty()
    val blockedOnPage = if (isEnabled) recentBlocked.size else 0
    val blockedHostsCount = remember(recentBlocked) {
        recentBlocked.map { it.domain.trim() }.filter { it.isNotBlank() }.distinct().size
    }
    val blockedTotal = uiState?.privacyConfig?.totalTrackersBlocked ?: blockedOnPage

    var cosmeticFilterActive by remember { mutableStateOf(true) }
    var remoteFontsBlocked by remember { mutableStateOf(false) }
    var jsDisabled by remember { mutableStateOf(false) }
    var showMoreSection by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .widthIn(min = 300.dp, max = 380.dp)
            .fillMaxWidth(0.92f)
            .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            .shadow(32.dp, RoundedCornerShape(24.dp))
            .testTag("authentic_ublock_origin_popup"),
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF161820),
        border = BorderStroke(1.dp, Color(0xFF2C3242))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Bar: "uBlock Origin" and Close (X) button
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF1E222D)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "uBlock Origin",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF4F4F6),
                        fontSize = 15.sp
                    )

                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color(0xFFD4D4D8),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Domain subtitle bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF1B1E28)
            ) {
                Text(
                    text = cleanDomain,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF93C5FD),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Giant Circular Glowing Power Button (exact look from Screen 2)
            Box(
                modifier = Modifier
                    .size(86.dp)
                    .clip(CircleShape)
                    .background(if (isEnabled) Color(0xFF1E3A8A) else Color(0xFF242730))
                    .clickable { onTogglePower() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PowerSettingsNew,
                    contentDescription = if (isEnabled) "uBlock ON" else "uBlock OFF",
                    tint = if (isEnabled) Color(0xFF60A5FA) else Color(0xFF6B7280),
                    modifier = Modifier.size(56.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 4 Quick Action Tools with icons and descriptive labels (Screen 2)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF1B1E28)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Top
                ) {
                    // 1. Large media elements
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { cosmeticFilterActive = !cosmeticFilterActive }
                            .padding(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Layers,
                            contentDescription = "Large media elements",
                            tint = if (cosmeticFilterActive) Color(0xFFD4D4D8) else Color(0xFF6B7280),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Large media\nelements",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFA1A1AA),
                            fontSize = 9.sp,
                            textAlign = TextAlign.Center
                        )
                    }

                    // 2. Cosmetic filtering
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { cosmeticFilterActive = !cosmeticFilterActive }
                            .padding(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VisibilityOff,
                            contentDescription = "Cosmetic filtering",
                            tint = if (cosmeticFilterActive) Color(0xFFD4D4D8) else Color(0xFF6B7280),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Cosmetic\nfiltering",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFA1A1AA),
                            fontSize = 9.sp,
                            textAlign = TextAlign.Center
                        )
                    }

                    // 3. Remote fonts
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { remoteFontsBlocked = !remoteFontsBlocked }
                            .padding(4.dp)
                    ) {
                        Text(
                            text = "Aa",
                            fontWeight = FontWeight.Bold,
                            color = if (remoteFontsBlocked) Color(0xFFEF4444) else Color(0xFFD4D4D8),
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Remote\nfonts",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFA1A1AA),
                            fontSize = 9.sp,
                            textAlign = TextAlign.Center
                        )
                    }

                    // 4. JavaScript toggle
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { jsDisabled = !jsDisabled }
                            .padding(4.dp)
                    ) {
                        Text(
                            text = "</>²⁹",
                            fontWeight = FontWeight.Bold,
                            color = if (jsDisabled) Color(0xFFEF4444) else Color(0xFFD4D4D8),
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "JavaScript",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFA1A1AA),
                            fontSize = 9.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2-Column Live Statistics Table
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Blocked on this page",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFA1A1AA),
                        fontSize = 12.sp
                    )
                    Text(
                        text = "$blockedOnPage",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFF4F4F6),
                        fontSize = 13.sp
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Trackers isolated",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFA1A1AA),
                        fontSize = 12.sp
                    )
                    Text(
                        text = "$blockedHostsCount domains",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFF4F4F6),
                        fontSize = 13.sp
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Blocked since install",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFA1A1AA),
                        fontSize = 12.sp
                    )
                    Text(
                        text = blockedTotal.toString(),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFF4F4F6),
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 4 Bottom Action Tools (Zapper, Picker, Report, Dashboard) with 2-line labels (Screen 2)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF1B1E28)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Top
                ) {
                    // Zap
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable {
                                onRunScript(
                                    """
                                    (function() {
                                        var z = document.createElement('div');
                                        z.style = 'position:fixed;top:12px;left:50%;transform:translateX(-50%);background:#EF4444;color:white;padding:6px 14px;border-radius:16px;font-size:12px;z-index:9999999;';
                                        z.textContent = '⚡ uBlock Zapper: Click any element to remove';
                                        document.body.appendChild(z);
                                        var zapClick = function(e) {
                                            e.preventDefault(); e.stopPropagation();
                                            e.target.remove(); z.remove();
                                            document.removeEventListener('click', zapClick, true);
                                        };
                                        document.addEventListener('click', zapClick, true);
                                    })();
                                    """.trimIndent()
                                )
                            }
                            .padding(2.dp)
                    ) {
                        Icon(imageVector = Icons.Default.FlashOn, contentDescription = null, tint = Color(0xFFD4D4D8), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.height(3.dp))
                        Text("Enter element\nzapper mode", style = MaterialTheme.typography.labelSmall, color = Color(0xFFA1A1AA), fontSize = 8.sp, textAlign = TextAlign.Center)
                    }

                    // Pipette
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { onLaunchElementPicker() }
                            .padding(2.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Tune, contentDescription = null, tint = Color(0xFFD4D4D8), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.height(3.dp))
                        Text("Enter element\npicker mode", style = MaterialTheme.typography.labelSmall, color = Color(0xFFA1A1AA), fontSize = 8.sp, textAlign = TextAlign.Center)
                    }

                    // Report
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { onReloadTab() }
                            .padding(2.dp)
                    ) {
                        Icon(imageVector = Icons.Default.ChatBubbleOutline, contentDescription = null, tint = Color(0xFFD4D4D8), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.height(3.dp))
                        Text("Report an issue\non this website", style = MaterialTheme.typography.labelSmall, color = Color(0xFFA1A1AA), fontSize = 8.sp, textAlign = TextAlign.Center)
                    }

                    // Dashboard
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable {
                                onClose()
                                onOpenSettings()
                            }
                            .padding(2.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Settings, contentDescription = null, tint = Color(0xFFD4D4D8), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.height(3.dp))
                        Text("Open the\ndashboard", style = MaterialTheme.typography.labelSmall, color = Color(0xFFA1A1AA), fontSize = 8.sp, textAlign = TextAlign.Center)
                    }
                }
            }

            // Accordion Toggle: "More ⌄ / Less ⌃"
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF141720)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.clickable { showMoreSection = !showMoreSection },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "More",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFA1A1AA),
                            fontSize = 11.sp
                        )
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = Color(0xFFA1A1AA),
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.clickable { showMoreSection = false },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowUp,
                            contentDescription = null,
                            tint = Color(0xFFA1A1AA),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Less",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFA1A1AA),
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // Expanded Live Filter Logger Section
            AnimatedVisibility(visible = showMoreSection) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF141720))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (recentBlocked.isEmpty()) {
                        Text(
                            text = "No blocked tracker requests on this page yet.",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF9CA3AF),
                            fontSize = 11.sp
                        )
                    } else {
                        recentBlocked.take(5).forEach { ev ->
                            val label = ev.domain.ifBlank { ev.category }.take(42)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(width = 4.dp, height = 12.dp).background(Color(0xFFEF4444)))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFD4D4D8),
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Content Shield: ", style = MaterialTheme.typography.labelSmall, color = Color(0xFFA1A1AA), fontSize = 11.sp)
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(if (isEnabled) "active" else "paused", style = MaterialTheme.typography.labelSmall, color = Color(0xFF10B981), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Bottom Status Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = if (isEnabled) Color(0xFF15803D) else Color(0xFF3F3F46)
            ) {
                Text(
                    text = if (isEnabled) "Ad & Tracker Blocking Active ($blockedOnPage blocked here)" else "Protection paused for this site",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )
            }
        }
    }
}

/**
 * Dark Reader Options Popup:
 */
@Composable
private fun AuthenticDarkReaderDialogContent(
    activeDomain: String,
    isEnabled: Boolean,
    onTogglePower: () -> Unit,
    onRunScript: (String) -> Unit,
    onReloadTab: () -> Unit,
    onOpenSettings: () -> Unit,
    onClose: () -> Unit,
    onBackToMenu: () -> Unit
) {
    var brightness by remember { mutableFloatStateOf(100f) }
    var contrast by remember { mutableFloatStateOf(90f) }
    var sepia by remember { mutableFloatStateOf(10f) }

    Surface(
        modifier = Modifier
            .widthIn(min = 300.dp, max = 380.dp)
            .fillMaxWidth(0.92f)
            .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            .shadow(28.dp, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF1C1C22),
        border = BorderStroke(1.dp, Color(0xFF2E2E38))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackToMenu, modifier = Modifier.size(24.dp)) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFFA1A1AA), modifier = Modifier.size(16.dp))
                }
                Text("Dark Reader", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFFF4F4F6))
                IconButton(onClick = onClose, modifier = Modifier.size(24.dp)) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color(0xFFA1A1AA), modifier = Modifier.size(16.dp))
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF262630))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(activeDomain.ifBlank { "all websites" }, style = MaterialTheme.typography.bodySmall, color = Color(0xFFE4E4E7))
                Switch(
                    checked = isEnabled,
                    onCheckedChange = { onTogglePower() },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFFF59E0B))
                )
            }

            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Brightness", style = MaterialTheme.typography.labelSmall, color = Color(0xFFA1A1AA))
                    Text("${brightness.toInt()}%", style = MaterialTheme.typography.labelSmall, color = Color.White)
                }
                Slider(value = brightness, onValueChange = { brightness = it }, valueRange = 50f..150f, colors = SliderDefaults.colors(thumbColor = Color(0xFFF59E0B), activeTrackColor = Color(0xFFF59E0B)))
            }

            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Contrast", style = MaterialTheme.typography.labelSmall, color = Color(0xFFA1A1AA))
                    Text("${contrast.toInt()}%", style = MaterialTheme.typography.labelSmall, color = Color.White)
                }
                Slider(value = contrast, onValueChange = { contrast = it }, valueRange = 50f..150f, colors = SliderDefaults.colors(thumbColor = Color(0xFFF59E0B), activeTrackColor = Color(0xFFF59E0B)))
            }

            Button(
                onClick = {
                    onRunScript(
                        """
                        (function() {
                            var style = document.getElementById('dark-reader-style');
                            if (!style) {
                                style = document.createElement('style');
                                style.id = 'dark-reader-style';
                                document.head.appendChild(style);
                            }
                            style.textContent = 'html { filter: invert(90%) hue-rotate(180deg) brightness(${brightness / 100f}) contrast(${contrast / 100f}) !important; background-color: #121216 !important; } img, video { filter: invert(100%) hue-rotate(180deg) !important; }';
                        })();
                        """.trimIndent()
                    )
                },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706), contentColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Apply to Page")
            }
        }
    }
}

/**
 * Authentic Privacy Badger Dialog:
 */
@Composable
private fun AuthenticPrivacyBadgerDialogContent(
    activeDomain: String,
    isEnabled: Boolean,
    uiState: ZenBrowserUiState?,
    onTogglePower: () -> Unit,
    onReloadTab: () -> Unit,
    onOpenSettings: () -> Unit,
    onClose: () -> Unit,
    onBackToMenu: () -> Unit
) {
    val recentHosts = remember(uiState?.recentBlockedEvents) {
        uiState?.recentBlockedEvents.orEmpty()
            .mapNotNull { it.domain.trim().takeIf { d -> d.isNotBlank() } }
            .distinct()
            .take(4)
    }
    var trackerStates by remember(recentHosts) {
        mutableStateOf(recentHosts.associateWith { "block" })
    }

    Surface(
        modifier = Modifier
            .widthIn(min = 300.dp, max = 380.dp)
            .fillMaxWidth(0.92f)
            .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            .shadow(28.dp, RoundedCornerShape(24.dp))
            .testTag("privacy_badger_popup"),
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF1E1E24),
        border = BorderStroke(1.dp, Color(0xFF32323D))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackToMenu, modifier = Modifier.size(24.dp)) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFFA1A1AA), modifier = Modifier.size(16.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(imageVector = Icons.Default.Security, contentDescription = null, tint = Color(0xFFF97316), modifier = Modifier.size(16.dp))
                    Text("Privacy Badger", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFFF4F4F6))
                }
                IconButton(onClick = onClose, modifier = Modifier.size(24.dp)) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color(0xFFA1A1AA), modifier = Modifier.size(16.dp))
                }
            }

            // Power switch for active domain
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFF262630),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (activeDomain.isNotBlank() && activeDomain != "New Tab") activeDomain else "This Website",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFF4F4F6)
                        )
                        Text(
                            text = if (isEnabled) "Protection active" else "Disabled on this site",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isEnabled) Color(0xFF10B981) else Color(0xFF71717A)
                        )
                    }
                    Switch(
                        checked = isEnabled,
                        onCheckedChange = { onTogglePower() },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFFF97316))
                    )
                }
            }

            Text("Detected Trackers on Page", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = Color(0xFFD4D4D8))

            // Live Trackers list
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (recentHosts.isEmpty()) {
                    Text(
                        text = "No third-party trackers detected on this page.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF9CA3AF),
                        fontSize = 11.sp
                    )
                } else {
                    recentHosts.forEach { host ->
                        TrackerSliderRow(
                            domain = host,
                            currentState = trackerStates[host] ?: "block",
                            onStateChange = { newState ->
                                trackerStates = trackerStates.toMutableMap().apply { put(host, newState) }
                            }
                        )
                    }
                }
            }

            Text(
                text = "${recentHosts.size} tracker domain(s) detected on this site · ${uiState?.privacyConfig?.totalTrackersBlocked ?: 0} blocked total",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFA1A1AA),
                fontSize = 11.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onReloadTab,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, Color(0xFF3F3F46)),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Reload Tab", color = Color(0xFFE4E4E7), fontSize = 12.sp)
                }
                Button(
                    onClick = {
                        onClose()
                        onOpenSettings()
                    },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF282834)),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Settings", color = Color(0xFFE4E4E7), fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun TrackerSliderRow(
    domain: String,
    currentState: String,
    onStateChange: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFF24242E),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(domain, style = MaterialTheme.typography.bodySmall, color = Color(0xFFE4E4E7), fontSize = 11.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Surface(
                    onClick = { onStateChange("block") },
                    shape = RoundedCornerShape(4.dp),
                    color = if (currentState == "block") Color(0xFFEF4444) else Color(0xFF2C2C38),
                    modifier = Modifier.size(20.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("🚫", fontSize = 10.sp)
                    }
                }
                Surface(
                    onClick = { onStateChange("cookie") },
                    shape = RoundedCornerShape(4.dp),
                    color = if (currentState == "cookie") Color(0xFFF59E0B) else Color(0xFF2C2C38),
                    modifier = Modifier.size(20.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("🍪", fontSize = 10.sp)
                    }
                }
                Surface(
                    onClick = { onStateChange("allow") },
                    shape = RoundedCornerShape(4.dp),
                    color = if (currentState == "allow") Color(0xFF10B981) else Color(0xFF2C2C38),
                    modifier = Modifier.size(20.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("✓", fontSize = 10.sp, color = Color.White)
                    }
                }
            }
        }
    }
}

/**
 * Authentic SponsorBlock Dialog:
 */
@Composable
private fun AuthenticSponsorBlockDialogContent(
    activeDomain: String,
    isEnabled: Boolean,
    onTogglePower: () -> Unit,
    onReloadTab: () -> Unit,
    onOpenSettings: () -> Unit,
    onClose: () -> Unit,
    onBackToMenu: () -> Unit
) {
    var skipSponsors by remember { mutableStateOf(true) }
    var skipIntros by remember { mutableStateOf(true) }
    var skipEndcards by remember { mutableStateOf(true) }

    Surface(
        modifier = Modifier
            .widthIn(min = 300.dp, max = 380.dp)
            .fillMaxWidth(0.92f)
            .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            .shadow(28.dp, RoundedCornerShape(24.dp))
            .testTag("sponsorblock_popup"),
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF1C2220),
        border = BorderStroke(1.dp, Color(0xFF2B3A34))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackToMenu, modifier = Modifier.size(24.dp)) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFFA1A1AA), modifier = Modifier.size(16.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(imageVector = Icons.Default.FlashOn, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(17.dp))
                    Text("SponsorBlock", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFFF4F4F6))
                }
                IconButton(onClick = onClose, modifier = Modifier.size(24.dp)) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color(0xFFA1A1AA), modifier = Modifier.size(16.dp))
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFF23312B),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Auto-Skip Segments", style = MaterialTheme.typography.bodyMedium, color = Color(0xFFF4F4F6))
                    Switch(
                        checked = isEnabled,
                        onCheckedChange = { onTogglePower() },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF10B981))
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Sponsor segments", style = MaterialTheme.typography.bodySmall, color = Color(0xFFD4D4D8))
                    Switch(checked = skipSponsors, onCheckedChange = { skipSponsors = it }, modifier = Modifier.size(36.dp, 24.dp))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Intros & Intermissions", style = MaterialTheme.typography.bodySmall, color = Color(0xFFD4D4D8))
                    Switch(checked = skipIntros, onCheckedChange = { skipIntros = it }, modifier = Modifier.size(36.dp, 24.dp))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Endcards & Credits", style = MaterialTheme.typography.bodySmall, color = Color(0xFFD4D4D8))
                    Switch(checked = skipEndcards, onCheckedChange = { skipEndcards = it }, modifier = Modifier.size(36.dp, 24.dp))
                }
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFF192520),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isEnabled) "Active on ${activeDomain.ifBlank { "YouTube" }}" else "SponsorBlock paused",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF34D399)
                    )
                }
            }

            Button(
                onClick = { onClose() },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981), contentColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Submit Segment at Current Time", fontSize = 12.sp)
            }
        }
    }
}

/**
 * Authentic Bitwarden Password Manager Dialog:
 */
@Composable
private fun AuthenticBitwardenDialogContent(
    activeDomain: String,
    isEnabled: Boolean,
    uiState: ZenBrowserUiState?,
    onTogglePower: () -> Unit,
    onClose: () -> Unit,
    onBackToMenu: () -> Unit
) {
    val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current
    var copiedText by remember { mutableStateOf<String?>(null) }
    var passwordLength by remember { mutableFloatStateOf(16f) }
    val generatedPassword = remember(passwordLength) {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789!@#$%&*+?"
        (1..passwordLength.toInt()).map { chars.random() }.joinToString("")
    }
    val matchingPasswords = remember(uiState?.savedPasswords, activeDomain) {
        val clean = activeDomain.lowercase().removePrefix("www.")
        uiState?.savedPasswords.orEmpty().filter {
            clean.isNotBlank() && it.domain.lowercase().contains(clean)
        }
    }

    Surface(
        modifier = Modifier
            .widthIn(min = 300.dp, max = 380.dp)
            .fillMaxWidth(0.92f)
            .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            .shadow(28.dp, RoundedCornerShape(24.dp))
            .testTag("bitwarden_popup"),
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF171B26),
        border = BorderStroke(1.dp, Color(0xFF283248))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackToMenu, modifier = Modifier.size(24.dp)) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFFA1A1AA), modifier = Modifier.size(16.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = Color(0xFF3B82F6), modifier = Modifier.size(16.dp))
                    Text("Bitwarden", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFFF4F4F6))
                }
                IconButton(onClick = onClose, modifier = Modifier.size(24.dp)) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color(0xFFA1A1AA), modifier = Modifier.size(16.dp))
                }
            }

            Text("Matching Logins (${if (activeDomain.isNotBlank() && activeDomain != "New Tab") activeDomain else "Web"})", style = MaterialTheme.typography.labelSmall, color = Color(0xFFA1A1AA))

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFF202738),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (matchingPasswords.isEmpty()) {
                        Text(
                            text = "No saved logins for this domain yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF94A3B8)
                        )
                    } else {
                        matchingPasswords.take(3).forEach { entry ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(entry.username.ifBlank { entry.domain }, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = Color(0xFFF4F4F6))
                                    Text("••••••••••••", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
                                }
                                Button(
                                    onClick = { onClose() },
                                    shape = RoundedCornerShape(6.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB), contentColor = Color.White),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text("Autofill", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }

            Text("Password Generator", style = MaterialTheme.typography.labelSmall, color = Color(0xFFA1A1AA))

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFF202738),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = generatedPassword,
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF60A5FA),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                clipboard.setText(androidx.compose.ui.text.AnnotatedString(generatedPassword))
                                copiedText = "Copied!"
                            },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy Password", tint = Color(0xFF94A3B8), modifier = Modifier.size(15.dp))
                        }
                    }
                    Slider(
                        value = passwordLength,
                        onValueChange = { passwordLength = it },
                        valueRange = 8f..32f,
                        colors = SliderDefaults.colors(thumbColor = Color(0xFF3B82F6), activeTrackColor = Color(0xFF2563EB))
                    )
                    Text("Length: ${passwordLength.toInt()} characters", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
                }
            }

            if (copiedText != null) {
                Text(copiedText ?: "", style = MaterialTheme.typography.labelSmall, color = Color(0xFF10B981), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

/**
 * Authentic Violentmonkey / Tampermonkey Userscripts Dialog:
 */
@Composable
private fun AuthenticViolentmonkeyDialogContent(
    activeDomain: String,
    isEnabled: Boolean,
    uiState: ZenBrowserUiState?,
    onTogglePower: () -> Unit,
    onReloadTab: () -> Unit,
    onOpenSettings: () -> Unit,
    onClose: () -> Unit,
    onBackToMenu: () -> Unit
) {
    val installedUserscripts = remember(uiState?.firefoxExtensions) {
        uiState?.firefoxExtensions.orEmpty().filter {
            it.isInstalled && (it.category.equals("Userscripts", true) || it.id.startsWith("us_"))
        }
    }

    Surface(
        modifier = Modifier
            .widthIn(min = 300.dp, max = 380.dp)
            .fillMaxWidth(0.92f)
            .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            .shadow(28.dp, RoundedCornerShape(24.dp))
            .testTag("violentmonkey_popup"),
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF172024),
        border = BorderStroke(1.dp, Color(0xFF23363E))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackToMenu, modifier = Modifier.size(24.dp)) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFFA1A1AA), modifier = Modifier.size(16.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(imageVector = Icons.Default.Tune, contentDescription = null, tint = Color(0xFF06B6D4), modifier = Modifier.size(16.dp))
                    Text("Userscripts Engine", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFFF4F4F6))
                }
                IconButton(onClick = onClose, modifier = Modifier.size(24.dp)) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color(0xFFA1A1AA), modifier = Modifier.size(16.dp))
                }
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFF1F2E35),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Greasemonkey GM_* Engine", style = MaterialTheme.typography.bodySmall, color = Color(0xFFF4F4F6))
                    Switch(checked = isEnabled, onCheckedChange = { onTogglePower() }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF06B6D4)))
                }
            }

            Text("Installed Userscripts (${installedUserscripts.size})", style = MaterialTheme.typography.labelSmall, color = Color(0xFFA1A1AA))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (installedUserscripts.isEmpty()) {
                    Text(
                        text = "No custom .user.js scripts installed yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF9CA3AF),
                        fontSize = 11.sp
                    )
                } else {
                    installedUserscripts.take(4).forEach { scriptExt ->
                        Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFF22323A), modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = scriptExt.name,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFE4E4E7),
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = if (scriptExt.isEnabled) "Active" else "Off",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (scriptExt.isEnabled) Color(0xFF34D399) else Color(0xFF71717A),
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    onClose()
                    onOpenSettings()
                },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0891B2), contentColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("+ Install New Userscript (.user.js)", fontSize = 11.sp)
            }
        }
    }
}

/**
 * Authentic Return YouTube Dislike Dialog:
 */
@Composable
private fun AuthenticReturnDislikeDialogContent(
    activeDomain: String,
    isEnabled: Boolean,
    onTogglePower: () -> Unit,
    onReloadTab: () -> Unit,
    onClose: () -> Unit,
    onBackToMenu: () -> Unit
) {
    Surface(
        modifier = Modifier
            .widthIn(min = 300.dp, max = 380.dp)
            .fillMaxWidth(0.92f)
            .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            .shadow(28.dp, RoundedCornerShape(24.dp))
            .testTag("return_dislike_popup"),
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF241C1E),
        border = BorderStroke(1.dp, Color(0xFF3D2A2E))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackToMenu, modifier = Modifier.size(24.dp)) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFFA1A1AA), modifier = Modifier.size(16.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(imageVector = Icons.Default.ThumbDown, contentDescription = null, tint = Color(0xFFF43F5E), modifier = Modifier.size(16.dp))
                    Text("Return Dislike", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFFF4F4F6))
                }
                IconButton(onClick = onClose, modifier = Modifier.size(24.dp)) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color(0xFFA1A1AA), modifier = Modifier.size(16.dp))
                }
            }

            Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFF332326), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Restore Dislike Counts", style = MaterialTheme.typography.bodySmall, color = Color(0xFFF4F4F6))
                    Switch(checked = isEnabled, onCheckedChange = { onTogglePower() }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFFF43F5E)))
                }
            }

            Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFF2A1C20), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("YouTube Dislike Injection", style = MaterialTheme.typography.labelSmall, color = Color(0xFFA1A1AA))
                    Text(
                        text = if (isEnabled) "Active on ${activeDomain.ifBlank { "youtube.com" }}" else "Disabled",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF4F4F6)
                    )
                    Text("Queries live public dislike counts on watch pages", style = MaterialTheme.typography.labelSmall, color = Color(0xFF9CA3AF))
                }
            }

            OutlinedButton(
                onClick = onReloadTab,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, Color(0xFF4B5563)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Refresh Video Metrics", color = Color(0xFFE4E4E7), fontSize = 12.sp)
            }
        }
    }
}

/**
 * General Mobile Firefox Extension Options & Native Popup Dialog:
 */
@Composable
private fun AuthenticGeneralExtensionDialogContent(
    extension: FirefoxExtensionEntity,
    activeDomain: String,
    onTogglePower: () -> Unit,
    onRunScript: (String) -> Unit,
    onReloadTab: () -> Unit,
    onOpenNativePopup: () -> Unit,
    onOpenNativeOptions: () -> Unit,
    onOpenSettings: () -> Unit,
    onClose: () -> Unit,
    onBackToMenu: () -> Unit
) {
    val lookupKey = remember(extension.id, extension.amoSlug, extension.name) {
        extension.amoSlug.ifBlank { extension.name.ifBlank { extension.id } }
    }
    val hasNativePopup = remember(lookupKey) {
        com.example.gecko.ZenGeckoManager.hasNativePopupOrOptions(lookupKey)
    }
    val hasNativeOptions = remember(lookupKey) {
        !com.example.gecko.ZenGeckoManager.getNativeOptionsUrl(lookupKey).isNullOrBlank()
    }

    Surface(
        modifier = Modifier
            .widthIn(min = 300.dp, max = 380.dp)
            .fillMaxWidth(0.92f)
            .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            .shadow(28.dp, RoundedCornerShape(24.dp))
            .testTag("general_extension_popup"),
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF1C1C22),
        border = BorderStroke(1.dp, Color(0xFF2E2E38))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackToMenu, modifier = Modifier.size(32.dp)) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFFA1A1AA), modifier = Modifier.size(16.dp))
                }
                Text(
                    extension.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF4F4F6),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
                IconButton(onClick = onClose, modifier = Modifier.size(32.dp)) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color(0xFFA1A1AA), modifier = Modifier.size(16.dp))
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF262630))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Active on this site", style = MaterialTheme.typography.bodySmall, color = Color(0xFFE4E4E7))
                Switch(
                    checked = extension.isEnabled,
                    onCheckedChange = { onTogglePower() },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF3B82F6))
                )
            }

            Text(extension.description, style = MaterialTheme.typography.bodySmall, color = Color(0xFFA1A1AA), maxLines = 3)

            Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFF24242E), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Permissions: ${extension.permissions}", style = MaterialTheme.typography.labelSmall, color = Color(0xFF9CA3AF), fontSize = 10.sp)
                    Text("Match: ${extension.matchPatterns}", style = MaterialTheme.typography.labelSmall, color = Color(0xFF9CA3AF), fontSize = 10.sp)
                }
            }

            if (hasNativePopup && extension.isEnabled) {
                Button(
                    onClick = onOpenNativePopup,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF09090C)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_native_extension_popup_btn")
                ) {
                    Text("Open Extension Popup", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            if (hasNativeOptions && extension.isEnabled) {
                OutlinedButton(
                    onClick = onOpenNativeOptions,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, Color(0xFF3F3F46)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_native_extension_options_btn")
                ) {
                    Text("Extension Options Page", color = Color(0xFFE4E4E7), fontSize = 12.sp)
                }
            }

            if (extension.jsPayload.isNotBlank()) {
                Button(
                    onClick = { onRunScript(extension.jsPayload) },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB), contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Execute Extension Script", fontSize = 12.sp)
                }
            }

            OutlinedButton(
                onClick = onReloadTab,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, Color(0xFF3F3F46)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Reload Webpage", color = Color(0xFFE4E4E7), fontSize = 12.sp)
            }
        }
    }
}

private fun resolveExtensionIcon(extensionId: String): ImageVector {
    return when (extensionId) {
        "ff_ublock_origin" -> Icons.Default.Shield
        "ff_dark_reader" -> Icons.Default.DarkMode
        "ff_video_bg_play" -> Icons.Default.Videocam
        "ff_privacy_badger" -> Icons.Default.Security
        "ff_sponsorblock" -> Icons.Default.FlashOn
        "ff_zen_translator" -> Icons.Default.Language
        "ff_bitwarden" -> Icons.Default.Lock
        "ff_violentmonkey" -> Icons.Default.Tune
        "ff_return_dislike" -> Icons.Default.ThumbDown
        "ff_clearurls" -> Icons.Default.DeleteSweep
        "ff_enhancer_youtube" -> Icons.Default.PlayArrow
        "ff_consent_o_matic" -> Icons.Default.Check
        else -> Icons.Default.Extension
    }
}

private fun resolveExtensionColor(extensionId: String, isEnabled: Boolean): Color {
    if (!isEnabled) return Color(0xFF71717A)
    return when (extensionId) {
        "ff_ublock_origin" -> Color(0xFFEF4444) // Iconic uBlock red shield
        "ff_dark_reader" -> Color(0xFFFBBF24) // Amber Yellow
        "ff_video_bg_play" -> Color(0xFF60A5FA) // Sky Blue
        "ff_privacy_badger" -> Color(0xFFF97316) // Orange badger
        "ff_sponsorblock" -> Color(0xFF10B981) // Emerald Green
        "ff_zen_translator" -> Color(0xFF38BDF8) // Cyan
        "ff_bitwarden" -> Color(0xFF3B82F6) // Blue
        "ff_violentmonkey" -> Color(0xFF06B6D4) // Cyan
        "ff_return_dislike" -> Color(0xFFF43F5E) // Rose Red
        "ff_clearurls" -> Color(0xFF10B981) // Green
        "ff_enhancer_youtube" -> Color(0xFFA855F7) // Purple
        "ff_consent_o_matic" -> Color(0xFF34D399) // Mint Green
        else -> Color(0xFFF4F4F6)
    }
}

