package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.filled.Language
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.OpenInBrowser
import com.example.data.PasswordEntity
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Swipe
import androidx.compose.material.icons.filled.Tab
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Splitscreen
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ViewSidebar
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.BackSwipeSidebarMode
import com.example.data.DownloadItemEntity
import com.example.data.FirefoxExtensionEntity
import com.example.data.BiometricGracePeriod
import com.example.data.HistoryDeletionInterval
import com.example.data.HistoryEntryEntity
import com.example.data.OfflinePageEntity
import com.example.data.HomeScreenStyle
import com.example.data.HorizontalSwipeNavigationMode
import com.example.data.NewTabPosition
import com.example.data.NewTabSwipeGestureAction
import com.example.data.ReadingFont
import com.example.data.ReadingTheme
import com.example.data.SearchEngine
import com.example.data.SidebarColorMode
import com.example.data.SidebarPosition
import com.example.data.SidebarSectionType
import com.example.data.SidebarToolItem
import com.example.data.SidebarWidthMode
import com.example.data.SingleToolbarNewTabBehavior
import com.example.data.StartPageGradientPreset
import com.example.data.StartupBehavior
import com.example.data.TabEntity
import com.example.data.TabSwipeAction
import com.example.data.TopToolbarToolItem
import com.example.data.UrlBarPosition
import com.example.data.WorkspaceEntity
import com.example.data.ZenModEntity
import com.example.privacy.ZenPrivacyEngine
import com.example.ui.ActiveModalSheet
import com.example.ui.ZenBrowserUiState
import com.example.ui.theme.ZenAccentTheme
import kotlin.math.roundToInt

private enum class StudioSettingsCategory(
    val label: String,
    val subtitle: String,
    val group: String
) {
    SIDEBAR("Side Panel", "Blur, continuous blur, liquid glass, opacity, dock, width, scale & handle bar", "INTERFACE & DESIGN"),
    HOMESCREEN("Homescreen & Start Page", "Zen vs Normal mode, gradients, wallpaper & Essentials grid", "INTERFACE & DESIGN"),
    TABS_AND_SEARCH("Tabs, Search & Links", "New tab placement, At a Glance, search engines & AI overview", "BROWSING"),
    EXTENSIONS("Extensions & Zen Mods", "Firefox mobile add-ons, userscripts & custom CSS themes", "BROWSING"),
    MEDIA("Media & Picture-in-Picture", "Auto PiP, background & screen-off playback, battery & alerts", "BROWSING"),
    GESTURES("Gestures & Navigation", "Back swipe, side swipe mapping, tab & '+ New Tab' swipes", "CONTROLS & PRIVACY"),
    PRIVACY("Privacy, Passwords & Security", "Privacy Shield, saved logins, data saver, lock & history", "CONTROLS & PRIVACY"),
    SYSTEM("Notifications & System", "Downloads, file access, fullscreen, banners, default browser & wizard", "CONTROLS & PRIVACY")
}

@Composable
private fun SettingsListRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF141418),
        border = BorderStroke(1.dp, Color(0xFF222228)),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconTint.copy(alpha = 0.14f))
                    .border(1.dp, iconTint.copy(alpha = 0.25f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFFF4F4F6),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF9A9AA3),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Open $title",
                tint = Color(0xFF71717A),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SidebarCustomizationStudioSheet(
    uiState: ZenBrowserUiState,
    onDismiss: () -> Unit,
    onOpenSheet: (ActiveModalSheet) -> Unit,
    onTriggerTutorial: () -> Unit,
    onUpdatePosition: (SidebarPosition) -> Unit,
    onUpdateWidthMode: (SidebarWidthMode) -> Unit,
    onUpdateUiScale: (Float) -> Unit = {},
    onUpdateUrlBarPosition: (UrlBarPosition) -> Unit,
    onUpdateSingleToolbarNewTabBehavior: (SingleToolbarNewTabBehavior) -> Unit,
    onUpdateHideStatusBarFullscreen: (Boolean) -> Unit,
    onUpdateSidebarGlassAndColor: (
        blurIntensity: Float?,
        sidebarOpacity: Float?,
        liquidGlassEnabled: Boolean?,
        colorMode: SidebarColorMode?,
        customColorHex: Long?,
        continuousBlurEnabled: Boolean?
    ) -> Unit,
    onUpdateMinimalSidePanel: (Boolean) -> Unit = {},
    onUpdateGesturesAndSession: (
        tabSwipeRight: TabSwipeAction?,
        tabSwipeLeft: TabSwipeAction?,
        newTabSwipeLeft: NewTabSwipeGestureAction?,
        newTabSwipeRight: NewTabSwipeGestureAction?,
        backSwipeMode: BackSwipeSidebarMode?,
        closePrivateOnClose: Boolean?,
        startupBehavior: StartupBehavior?,
        homepageHoursThreshold: Int?
    ) -> Unit,
    onUpdateEdgeBar: (
        widthDp: Float?,
        lengthDp: Float?,
        verticalOffsetFraction: Float?,
        hideInCompactMode: Boolean?,
        hideAlways: Boolean?
    ) -> Unit,
    onToggleOption: (
        compactAutoHide: Boolean?,
        showEssentials: Boolean?,
        showPinned: Boolean?,
        showWorkspaceStrip: Boolean?,
        showFavicons: Boolean?,
        borderGlow: Boolean?,
        glassIntensity: Float?
    ) -> Unit,
    onUpdateEssentialGrid: (columnsPerRow: Int?, maxVisibleRows: Int?) -> Unit = { _, _ -> },
    onMoveSection: (SidebarSectionType, Int) -> Unit,
    onUpdateWorkspaceTheme: (WorkspaceEntity, String) -> Unit = { _, _ -> },
    onUpdateOpenLinksInGlanceAutomatically: (Boolean) -> Unit = {},
    onUpdateOpenInNewTab: (Boolean) -> Unit = {},
    onUpdateOpenHistoryInNewTab: (Boolean) -> Unit = {},
    onUpdateSwitchToNewTabImmediately: (Boolean) -> Unit = {},
    onUpdateNewTabPosition: (NewTabPosition) -> Unit = {},
    onUpdateNotificationSettings: (showTabCloseNotification: Boolean?, showActionNotifications: Boolean?) -> Unit = { _, _ -> },
    onUpdateFakeSearchConfig: (overviewText: String?, trigger: String?, headline: String?, snippet: String?) -> Unit = { _, _, _, _ -> },
    onOpenFakeSearch: (String) -> Unit = {},
    onUpdateHistoryDeletionInterval: (HistoryDeletionInterval) -> Unit = {},
    onToggleTopToolItem: (TopToolbarToolItem, Boolean) -> Unit = { _, _ -> },
    onMoveTopToolItem: (TopToolbarToolItem, Int) -> Unit = { _, _ -> },
    onUpdateHorizontalSwipeMode: (HorizontalSwipeNavigationMode) -> Unit = {},
    onUpdateBiometricLockEnabled: (Boolean) -> Unit = {},
    onUpdateBiometricGracePeriod: (BiometricGracePeriod) -> Unit = {},
    onUpdateDataSaverEnabled: (Boolean) -> Unit = {},
    onUpdateBackgroundPlayEnabled: (Boolean) -> Unit = {},
    onUpdatePlayInWindowPipEnabled: (Boolean) -> Unit = {},
    onSelectStartPageGradient: (String) -> Unit = {},
    onUpdateHomeScreenStyle: (HomeScreenStyle) -> Unit = {},
    onUpdateDownloadLocation: (uri: String?, label: String) -> Unit = { _, _ -> },
    onOpenImportTabs: () -> Unit = {},
    onUpdateAutoUnloadMinutes: (Int) -> Unit = {},
    onUpdatePageZoomPercent: (Int) -> Unit = {},
    onUpdateForceDarkWebpages: (Boolean) -> Unit = {},
    onUpdateBottomBarSwipeTabSwitch: (Boolean) -> Unit = {},
    onUpdateReadingTheme: (ReadingTheme) -> Unit = {},
    onUpdateReadingFont: (ReadingFont) -> Unit = {},
    onUpdateReadingFontSize: (Int) -> Unit = {},
    onDeleteSitePermission: (String) -> Unit = {},
    onUpdateHomeScreenContent: (weather: Boolean?, news: Boolean?) -> Unit = { _, _ -> },
    onUpdateShowBottomExtensionsButton: (Boolean) -> Unit = {},
    onResetEverythingToDefaults: () -> Unit = {},
    onResetDefaults: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val backupLaunchers = LocalZenBackupLaunchers.current
    val cfg = uiState.sidebarConfig
    var settingsSearchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<StudioSettingsCategory?>(null) }

    BackHandler(enabled = selectedCategory != null) {
        selectedCategory = null
    }

    var localBlur by remember(cfg.glassBlurIntensity) { mutableFloatStateOf(cfg.glassBlurIntensity) }
    var localOpacity by remember(cfg.sidebarOpacity) { mutableFloatStateOf(cfg.sidebarOpacity) }
    var localEdgeWidth by remember(cfg.edgeBarWidthDp) { mutableFloatStateOf(cfg.edgeBarWidthDp) }
    var localEdgeLength by remember(cfg.edgeBarLengthDp) { mutableFloatStateOf(cfg.edgeBarLengthDp) }
    var localEdgeOffset by remember(cfg.edgeBarVerticalOffsetFraction) { mutableFloatStateOf(cfg.edgeBarVerticalOffsetFraction) }

    var localAiOverviewText by remember(cfg.customAiOverviewText) { mutableStateOf(cfg.customAiOverviewText) }
    var localFakeTrigger by remember(cfg.fakeSearchQueryTrigger) { mutableStateOf(cfg.fakeSearchQueryTrigger) }
    var localFakeHeadline by remember(cfg.fakeSearchHeadline) { mutableStateOf(cfg.fakeSearchHeadline) }
    var localFakeSnippet by remember(cfg.fakeSearchSnippet) { mutableStateOf(cfg.fakeSearchSnippet) }

    var isDefaultBrowser by remember { mutableStateOf(isAppDefaultBrowser(context)) }
    val roleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        isDefaultBrowser = isAppDefaultBrowser(context)
    }
    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }
    val downloadFolderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { treeUri ->
        if (treeUri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    treeUri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            }
            val label = com.example.downloads.ZenDownloader.deriveFolderLabelFromTreeUri(context, treeUri)
            onUpdateDownloadLocation(treeUri.toString(), label)
        }
    }
    var hasAllFilesAccess by remember {
        mutableStateOf(com.example.downloads.ZenDownloader.hasAllFilesAccess(context))
    }
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                hasAllFilesAccess = com.example.downloads.ZenDownloader.hasAllFilesAccess(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val isSearching = settingsSearchQuery.isNotBlank()
    fun showCard(category: StudioSettingsCategory, vararg terms: String): Boolean {
        if (isSearching) {
            val q = settingsSearchQuery.trim().lowercase()
            return category.label.lowercase().contains(q) || terms.any { it.lowercase().contains(q) }
        }
        return selectedCategory == category
    }

    val sidebarColorPalette = listOf(
        "Midnight Navy" to 0xFF162238L,
        "Deep Forest" to 0xFF142822L,
        "Royal Plum" to 0xFF261834L,
        "Crimson Wine" to 0xFF2E161CL,
        "Warm Espresso" to 0xFF281D18L,
        "Arctic Slate" to 0xFF1E293BL,
        "Cyber Teal" to 0xFF112A30L,
        "Steel Graphite" to 0xFF27272AL
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF0E0E12),
        modifier = Modifier.testTag("sidebar_studio_sheet")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 36.dp)
        ) {
            item {
                val currentSection = selectedCategory
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        if (currentSection != null && !isSearching) {
                            IconButton(
                                onClick = { selectedCategory = null },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("settings_back_to_list_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back to Settings list",
                                    tint = Color(0xFFF4F4F6)
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                        } else {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = null,
                                tint = Color(0xFFF4F4F6)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        Column {
                            Text(
                                text = if (currentSection != null && !isSearching) currentSection.label else "Zen Settings",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFF4F4F6)
                            )
                            Text(
                                text = if (currentSection != null && !isSearching) currentSection.subtitle else "Tap any section below to customize",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFA1A1AA),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(
                        onClick = onResetDefaults,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("reset_sidebar_defaults_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reset Defaults",
                            tint = Color(0xFFD4D4D8)
                        )
                    }
                }
            }

            // Search Bar (always visible so users can jump straight to any setting)
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF141418),
                    border = BorderStroke(
                        1.dp,
                        if (settingsSearchQuery.isNotEmpty()) Color(0xFF8AB4F8) else Color(0xFF27272A)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_search_bar")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search Settings",
                            tint = if (settingsSearchQuery.isNotEmpty()) Color(0xFF8AB4F8) else Color(0xFFA1A1AA),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        androidx.compose.foundation.text.BasicTextField(
                            value = settingsSearchQuery,
                            onValueChange = { settingsSearchQuery = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFFF4F4F6)),
                            cursorBrush = androidx.compose.ui.graphics.SolidColor(Color(0xFF8AB4F8)),
                            decorationBox = { innerTextField ->
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    if (settingsSearchQuery.isEmpty()) {
                                        Text(
                                            text = "Search all settings (continuous blur, pip, gradient...)",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color(0xFF71717A)
                                        )
                                    }
                                    innerTextField()
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        if (settingsSearchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { settingsSearchQuery = "" },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear search",
                                    tint = Color(0xFFA1A1AA),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // MAIN CATEGORIZED LIST VIEW (when no section is opened and not searching)
            if (!isSearching && selectedCategory == null) {
                val activeExtensionsCount = uiState.firefoxExtensions.count { it.isInstalled && it.isEnabled }
                val activeModsCount = uiState.zenMods.count { it.isEnabled }
                val activeGradient = uiState.activeStartPageGradient

                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.testTag("settings_main_list")
                    ) {
                        Text(
                            text = "Interface & Design",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF9A9AA3),
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                        )
                        SettingsListRow(
                            icon = Icons.Default.ViewSidebar,
                            iconTint = Color(0xFF60A5FA),
                            title = "Side Panel",
                            subtitle = "${if (cfg.position == SidebarPosition.LEFT) "Left" else "Right"} • ${cfg.widthMode.label} • ${(cfg.glassBlurIntensity * 100).roundToInt()}% Blur${if (cfg.minimalSidePanel) " • Minimal" else ""}",
                            onClick = { selectedCategory = StudioSettingsCategory.SIDEBAR },
                            testTag = "settings_row_sidebar"
                        )
                        SettingsListRow(
                            icon = Icons.Default.Home,
                            iconTint = Color(0xFFA78BFA),
                            title = "Homescreen & Start Page",
                            subtitle = "${cfg.homeScreenStyle.label} Layout • ${activeGradient.label} • Weather & News",
                            onClick = { selectedCategory = StudioSettingsCategory.HOMESCREEN },
                            testTag = "settings_row_homescreen"
                        )

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Browsing, Add-ons & Media",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF9A9AA3),
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                        )
                        SettingsListRow(
                            icon = Icons.Default.Tab,
                            iconTint = Color(0xFF34D399),
                            title = "Tabs, Search & Links",
                            subtitle = "${uiState.activeSearchEngineLabel} • Open in New Tab: ${if (cfg.openInNewTab) "On" else "Off"} • At a Glance: ${if (cfg.openLinksInGlanceAutomatically) "Auto" else "Manual"}",
                            onClick = { selectedCategory = StudioSettingsCategory.TABS_AND_SEARCH },
                            testTag = "settings_row_tabs_search"
                        )
                        SettingsListRow(
                            icon = Icons.Default.Extension,
                            iconTint = Color(0xFFF59E0B),
                            title = "Extensions & Zen Mods",
                            subtitle = "$activeExtensionsCount active add-on${if (activeExtensionsCount == 1) "" else "s"} • $activeModsCount active mod${if (activeModsCount == 1) "" else "s"}",
                            onClick = { selectedCategory = StudioSettingsCategory.EXTENSIONS },
                            testTag = "settings_row_extensions"
                        )
                        SettingsListRow(
                            icon = Icons.Default.PlayCircleOutline,
                            iconTint = Color(0xFFF472B6),
                            title = "Media & Picture-in-Picture",
                            subtitle = "Auto PiP: ${if (cfg.playInWindowPipEnabled) "On" else "Off"} • Background Audio: ${if (cfg.backgroundPlayEnabled) "On" else "Off"}",
                            onClick = { selectedCategory = StudioSettingsCategory.MEDIA },
                            testTag = "settings_row_media"
                        )

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Controls, Privacy & System",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF9A9AA3),
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                        )
                        SettingsListRow(
                            icon = Icons.Default.Swipe,
                            iconTint = Color(0xFF38BDF8),
                            title = "Gestures & Navigation",
                            subtitle = "Tab Swipes: ${cfg.tabSwipeRightAction.label} / ${cfg.tabSwipeLeftAction.label}",
                            onClick = { selectedCategory = StudioSettingsCategory.GESTURES },
                            testTag = "settings_row_gestures"
                        )
                        SettingsListRow(
                            icon = Icons.Default.Shield,
                            iconTint = Color(0xFF10B981),
                            title = "Privacy, Passwords & Security",
                            subtitle = "${if (cfg.biometricLockEnabled) "Lock Enabled (${cfg.biometricGracePeriod.label})" else "No App Lock"} • Data Saver: ${if (cfg.dataSaverEnabled) "On" else "Off"} • Saved Logins",
                            onClick = { selectedCategory = StudioSettingsCategory.PRIVACY },
                            testTag = "settings_row_privacy"
                        )
                        SettingsListRow(
                            icon = Icons.Default.Settings,
                            iconTint = Color(0xFFA1A1AA),
                            title = "Notifications & System",
                            subtitle = "${if (isDefaultBrowser) "Default Browser" else "Set Default"} • Status Banners • Import Tabs • Wizard",
                            onClick = { selectedCategory = StudioSettingsCategory.SYSTEM },
                            testTag = "settings_row_system"
                        )
                    }
                }
            }

            // =====================================================================
            // SECTION 1: SIDE PANEL (ALL SIDE PANEL CUSTOMIZATION IN ONE PLACE)
            // =====================================================================
            if (showCard(StudioSettingsCategory.SIDEBAR, "blur", "continuous", "realtime", "video", "opacity", "liquid glass", "glass", "color", "tint")) {
                item {
                    SectionCard(title = "SIDE PANEL • GLASS, BLUR & COLOR") {
                        Text(
                            text = "Side Panel Blur Intensity: ${(localBlur * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFF4F4F6)
                        )
                        Slider(
                            value = localBlur,
                            onValueChange = {
                                localBlur = it
                                onUpdateSidebarGlassAndColor(it, null, null, null, null, null)
                            },
                            valueRange = 0f..1f,
                            modifier = Modifier.testTag("sidebar_blur_slider")
                        )

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Side Panel Opacity: ${(localOpacity * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFF4F4F6)
                        )
                        Slider(
                            value = localOpacity,
                            onValueChange = {
                                localOpacity = it
                                onUpdateSidebarGlassAndColor(null, it, null, null, null, null)
                            },
                            valueRange = 0.05f..1f,
                            modifier = Modifier.testTag("sidebar_opacity_slider")
                        )

                        SettingSwitchRow(
                            title = "Liquid Glass Effect",
                            subtitle = "Refractive translucent glass with specular rim highlights and floating rounded edges",
                            checked = cfg.liquidGlassEnabled,
                            onCheckedChange = {
                                onUpdateSidebarGlassAndColor(null, null, it, null, null, null)
                            },
                            testTag = "toggle_liquid_glass"
                        )

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Side Panel Color",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFA1A1AA)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SidebarColorMode.entries.forEach { mode ->
                                val selected = cfg.sidebarColorMode == mode
                                Surface(
                                    onClick = {
                                        onUpdateSidebarGlassAndColor(null, null, null, mode, null, null)
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (selected) Color(0xFF27272A) else Color(0xFF141417),
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) Color(0xFFF4F4F6) else Color(0xFF27272A)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("sidebar_color_mode_${mode.name.lowercase()}")
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = if (mode == SidebarColorMode.NORMAL) "Normal" else "Custom Color",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFFF4F4F6)
                                        )
                                        Text(
                                            text = mode.description,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFA1A1AA),
                                            maxLines = 2
                                        )
                                    }
                                }
                            }
                        }

                        if (cfg.sidebarColorMode == SidebarColorMode.CUSTOM) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Select Side Panel Color Tint",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFA1A1AA)
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                sidebarColorPalette.forEach { (label, hex) ->
                                    val isSelected = cfg.sidebarCustomColorHex == hex
                                    Surface(
                                        onClick = {
                                            onUpdateSidebarGlassAndColor(null, null, null, SidebarColorMode.CUSTOM, hex, null)
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(hex),
                                        border = BorderStroke(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = if (isSelected) Color(0xFFF4F4F6) else Color(0xFF3F3F46)
                                        ),
                                        modifier = Modifier.testTag("sidebar_custom_color_$hex")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(12.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(hex))
                                                    .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFFF4F4F6)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (showCard(StudioSettingsCategory.SIDEBAR, "dock", "sidebar", "side panel", "left", "right", "width", "scale", "size", "essentials", "grid", "columns", "rows", "scroll", "pinned", "sections", "minimal", "box", "ai")) {
                item {
                    SectionCard(title = "SIDE PANEL • DOCK, WIDTH & SCALE") {
                        Text(
                            text = "Sidebar Side",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFA1A1AA)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SidebarPosition.entries.forEach { pos ->
                                FilterChip(
                                    selected = cfg.position == pos,
                                    onClick = { onUpdatePosition(pos) },
                                    label = { Text(if (pos == SidebarPosition.LEFT) "Left" else "Right") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("sidebar_pos_${pos.name.lowercase()}")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Sidebar Width",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFA1A1AA)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SidebarWidthMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = cfg.widthMode == mode,
                                    onClick = { onUpdateWidthMode(mode) },
                                    label = { Text(mode.label, maxLines = 1) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("sidebar_width_${mode.name.lowercase()}")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Side Panel UI Size: ${(cfg.sidebarUiScale * 100).roundToInt()}%",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFFF4F4F6)
                            )
                            if (kotlin.math.abs(cfg.sidebarUiScale - 1.0f) > 0.02f) {
                                TextButton(
                                    onClick = { onUpdateUiScale(1.0f) },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                    modifier = Modifier.height(28.dp)
                                ) {
                                    Text("Reset 100%", style = MaterialTheme.typography.labelSmall, color = Color(0xFFA1A1AA))
                                }
                            }
                        }
                        Slider(
                            value = cfg.sidebarUiScale,
                            onValueChange = { onUpdateUiScale(it) },
                            valueRange = 0.75f..1.35f,
                            modifier = Modifier.testTag("sidebar_ui_scale_slider")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                "80%" to 0.80f,
                                "90%" to 0.90f,
                                "100%" to 1.00f,
                                "115%" to 1.15f,
                                "130%" to 1.30f
                            ).forEach { (label, scaleVal) ->
                                FilterChip(
                                    selected = kotlin.math.abs(cfg.sidebarUiScale - scaleVal) < 0.03f,
                                    onClick = { onUpdateUiScale(scaleVal) },
                                    label = { Text(label, maxLines = 1) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("sidebar_ui_scale_preset_${(scaleVal * 100).roundToInt()}")
                                )
                            }
                        }

                        SettingSwitchRow(
                            title = "Minimal Side Panel",
                            subtitle = "Empty top and bottom toolbars with only Box (left), Space Switcher, and AI (right)",
                            checked = cfg.minimalSidePanel,
                            onCheckedChange = onUpdateMinimalSidePanel,
                            testTag = "toggle_minimal_side_panel"
                        )
                        SettingSwitchRow(
                            title = "Show Essentials Space",
                            subtitle = "Display top Essentials grid in sidebar",
                            checked = cfg.showEssentialGrid,
                            onCheckedChange = { onToggleOption(null, it, null, null, null, null, null) },
                            testTag = "toggle_show_essentials"
                        )
                        if (cfg.showEssentialGrid) {
                            EssentialGridOptionsSection(
                                columnsPerRow = cfg.essentialColumnsCount,
                                maxVisibleRows = cfg.essentialMaxVisibleRows,
                                onUpdateEssentialGrid = onUpdateEssentialGrid,
                                tagPrefix = "studio_essential_grid"
                            )
                        }
                        SettingSwitchRow(
                            title = "Show Pinned Tabs",
                            subtitle = "Dedicated pinned tabs per workspace",
                            checked = cfg.showPinnedTabs,
                            onCheckedChange = { onToggleOption(null, null, it, null, null, null, null) },
                            testTag = "toggle_show_pinned"
                        )
                        OutlinedButton(
                            onClick = { onOpenSheet(ActiveModalSheet.SIDEBAR_LAYOUT_EDITOR) },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("open_sidebar_layout_editor_btn")
                        ) {
                            Icon(imageVector = Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Edit Side Panel Items & Reorder Sections")
                        }
                    }
                }
            }

            if (showCard(StudioSettingsCategory.SIDEBAR, "toolbar", "url bar", "single toolbar", "new tab button", "placement", "extension", "bottom")) {
                item {
                    SectionCard(title = "SIDE PANEL • TOOLBAR PLACEMENT") {
                        Text(
                            text = "Toolbar Placement",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFA1A1AA)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            UrlBarPosition.entries.forEach { urlPos ->
                                FilterChip(
                                    selected = cfg.urlBarPosition == urlPos,
                                    onClick = { onUpdateUrlBarPosition(urlPos) },
                                    label = { Text(urlPos.label) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("url_pos_${urlPos.name.lowercase()}")
                                )
                            }
                        }

                        if (cfg.urlBarPosition == UrlBarPosition.SIDEBAR_ONLY) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "When '+ New Tab' is Clicked in Single Toolbar Mode",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFFA1A1AA)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                SingleToolbarNewTabBehavior.entries.forEach { behavior ->
                                    Surface(
                                        onClick = { onUpdateSingleToolbarNewTabBehavior(behavior) },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (cfg.singleToolbarNewTabBehavior == behavior) Color(0xFF27272A) else Color(0xFF141417),
                                        border = BorderStroke(
                                            1.dp,
                                            if (cfg.singleToolbarNewTabBehavior == behavior) Color(0xFFF4F4F6) else Color(0xFF27272A)
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("single_toolbar_new_tab_${behavior.name.lowercase()}")
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(
                                                text = behavior.label,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color(0xFFF4F4F6)
                                            )
                                            Text(
                                                text = behavior.description,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFFA1A1AA)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        SettingSwitchRow(
                            title = "Show Extensions Button on Bottom Toolbar",
                            subtitle = "Show the Firefox Add-ons icon on the bottom navigation bar (off by default)",
                            checked = cfg.showBottomExtensionsButton,
                            onCheckedChange = onUpdateShowBottomExtensionsButton,
                            testTag = "toggle_bottom_extensions_button"
                        )
                    }
                }
            }

            if (showCard(StudioSettingsCategory.SIDEBAR, "compact", "edge", "handle", "bar", "slider", "dimension")) {
                item {
                    SectionCard(title = "SIDE PANEL • EDGE HANDLE BAR") {
                        SettingSwitchRow(
                            title = "Always Hide Side Panel Handle Bar",
                            subtitle = "Completely hide the visual handle bar on screen (side swipe gestures still work)",
                            checked = cfg.hideEdgeBarAlways,
                            onCheckedChange = { onUpdateEdgeBar(null, null, null, null, it) },
                            testTag = "toggle_hide_edge_bar_always"
                        )

                        SettingSwitchRow(
                            title = "Hide Edge Handle Bar in Compact Mode",
                            subtitle = "Hides the side handle bar in Compact mode (swipe back with system gestures to open the sidebar)",
                            checked = cfg.hideEdgeBarInCompactMode,
                            onCheckedChange = { onUpdateEdgeBar(null, null, null, it, null) },
                            testTag = "toggle_hide_edge_bar_compact"
                        )

                        Text(
                            text = "Bar Width: ${localEdgeWidth.roundToInt()} dp",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Slider(
                            value = localEdgeWidth,
                            onValueChange = {
                                localEdgeWidth = it
                                onUpdateEdgeBar(it, null, null, null, null)
                            },
                            valueRange = 3f..20f
                        )

                        Text(
                            text = "Bar Length: ${localEdgeLength.roundToInt()} dp",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Slider(
                            value = localEdgeLength,
                            onValueChange = {
                                localEdgeLength = it
                                onUpdateEdgeBar(null, it, null, null, null)
                            },
                            valueRange = 40f..220f
                        )

                        Text(
                            text = "Bar Vertical Position: ${(localEdgeOffset * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Slider(
                            value = localEdgeOffset,
                            onValueChange = {
                                localEdgeOffset = it
                                onUpdateEdgeBar(null, null, it, null, null)
                            },
                            valueRange = 0.1f..0.9f
                        )
                    }
                }
            }

            // =====================================================================
            // SECTION 2: HOMESCREEN & START PAGE (ALL HOMESCREEN CUSTOMIZATION)
            // =====================================================================
            if (showCard(StudioSettingsCategory.HOMESCREEN, "homescreen", "start page", "zen", "normal", "wallpaper", "essentials", "shortcuts", "custom text", "weather", "news", "location")) {
                item {
                    SectionCard(title = "HOMESCREEN • MODE & SHORTCUTS") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HomeScreenStyle.entries.forEach { style ->
                                val selected = cfg.homeScreenStyle == style
                                Surface(
                                    onClick = { onUpdateHomeScreenStyle(style) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) Color(0xFF27272A) else Color(0xFF141417),
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) Color(0xFFF4F4F6) else Color(0xFF27272A)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("studio_homescreen_style_${style.name.lowercase()}")
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = style.label,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFFF4F4F6)
                                        )
                                        Text(
                                            text = style.description,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFA1A1AA),
                                            maxLines = 2
                                        )
                                    }
                                }
                            }
                        }

                        SettingSwitchRow(
                            title = "Show Weather on Start Page",
                            subtitle = "Display local temperature and forecast (location is only used for weather and news)",
                            checked = cfg.showHomeScreenWeather,
                            onCheckedChange = { onUpdateHomeScreenContent(it, null) },
                            testTag = "toggle_home_screen_weather_settings"
                        )

                        SettingSwitchRow(
                            title = "Show News on Start Page",
                            subtitle = "Display current news for your location (location is only used for weather and news)",
                            checked = cfg.showHomeScreenNews,
                            onCheckedChange = { onUpdateHomeScreenContent(null, it) },
                            testTag = "toggle_home_screen_news_settings"
                        )

                        OutlinedButton(
                            onClick = { onOpenSheet(ActiveModalSheet.START_PAGE_CUSTOMIZER) },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("open_start_page_customizer_btn")
                        ) {
                            Icon(imageVector = Icons.Default.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Open Homescreen Live Customizer (Wallpaper, Blur & Text)")
                        }

                        OutlinedButton(
                            onClick = { onOpenSheet(ActiveModalSheet.ESSENTIALS_MANAGER) },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("open_essentials_manager_btn")
                        ) {
                            Icon(imageVector = Icons.Default.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Manage Essentials Space & Pinned Shortcuts")
                        }
                    }
                }
            }

            if (showCard(StudioSettingsCategory.HOMESCREEN, "gradient", "colorful", "color", "theme", "wallpaper", "start page", "background", "homescreen")) {
                item {
                    SectionCard(title = "HOMESCREEN • COLORFUL GRADIENTS") {
                        Text(
                            text = "Start Page & Homescreen Backdrop",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFA1A1AA)
                        )
                        val orderedGradients = StartPageGradientPreset.entries.sortedByDescending { it.isColorful }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            orderedGradients.forEach { preset ->
                                val isSelected = cfg.startPageGradientId == preset.id
                                Surface(
                                    onClick = { onSelectStartPageGradient(preset.id) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFF141418),
                                    border = BorderStroke(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) Color(0xFFF4F4F6) else Color(0xFF27272E)
                                    ),
                                    modifier = Modifier.testTag("studio_gradient_${preset.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.linearGradient(
                                                        listOf(
                                                            Color(preset.topHex),
                                                            Color(preset.midHex),
                                                            Color(preset.bottomHex)
                                                        )
                                                    )
                                                )
                                                .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = preset.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isSelected) Color(0xFFF4F4F6) else Color(0xFFD4D4D8)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // =====================================================================
            // SECTION 3: TABS, SEARCH & LINKS
            // =====================================================================
            if (showCard(StudioSettingsCategory.TABS_AND_SEARCH, "tabs", "switch to new tab", "open in new tab", "new tab", "history", "search engine", "glance", "peek", "link")) {
                item {
                    SectionCard(title = "TABS, LINKS & SEARCH") {
                        OutlinedButton(
                            onClick = { onOpenSheet(ActiveModalSheet.SEARCH_ENGINE_SETTINGS) },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("open_search_engine_settings_btn")
                        ) {
                            Icon(imageVector = Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Search Engines (${uiState.activeSearchEngineLabel})")
                        }

                        SettingSwitchRow(
                            title = "Open in New Tab",
                            subtitle = "Automatically open clicked links in a new tab directly",
                            checked = cfg.openInNewTab,
                            onCheckedChange = onUpdateOpenInNewTab,
                            testTag = "toggle_open_in_new_tab"
                        )

                        SettingSwitchRow(
                            title = "Open History in New Tab",
                            subtitle = "When a webpage in browsing history is clicked, open it in a new tab",
                            checked = cfg.openHistoryInNewTab,
                            onCheckedChange = onUpdateOpenHistoryInNewTab,
                            testTag = "toggle_open_history_in_new_tab"
                        )

                        SettingSwitchRow(
                            title = "Switch to New Tab Immediately",
                            subtitle = "Automatically switch to new tabs when opening links instead of opening in background",
                            checked = cfg.switchToNewTabImmediately,
                            onCheckedChange = onUpdateSwitchToNewTabImmediately,
                            testTag = "toggle_switch_to_new_tab_immediately"
                        )

                        SettingSwitchRow(
                            title = "Open Links in At a Glance Automatically",
                            subtitle = "Opens tapped web links in a peek preview card instead of full navigation",
                            checked = cfg.openLinksInGlanceAutomatically,
                            onCheckedChange = onUpdateOpenLinksInGlanceAutomatically,
                            testTag = "toggle_auto_glance_links"
                        )

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "New Tab Placement",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFA1A1AA)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            NewTabPosition.entries.forEach { pos ->
                                FilterChip(
                                    selected = cfg.newTabPosition == pos,
                                    onClick = { onUpdateNewTabPosition(pos) },
                                    label = { Text(pos.label) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("new_tab_pos_${pos.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }

            if (showCard(StudioSettingsCategory.TABS_AND_SEARCH, "auto unload", "sleep", "inactive", "zoom", "dark mode", "force dark", "reader", "reading", "font", "theme", "tabs")) {
                item {
                    SectionCard(title = "WEBPAGE DISPLAY, READER & TAB SLEEP") {
                        Text(
                            text = "Auto-Sleep Inactive Tabs",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFA1A1AA)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                0 to "Off",
                                5 to "5m",
                                15 to "15m",
                                30 to "30m",
                                60 to "60m"
                            ).forEach { (mins, lbl) ->
                                FilterChip(
                                    selected = cfg.autoUnloadMinutes == mins,
                                    onClick = { onUpdateAutoUnloadMinutes(mins) },
                                    label = { Text(lbl) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("auto_unload_mins_$mins")
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Default Page Zoom", color = Color(0xFFF4F4F6), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                Text("Scale text & layout on websites", color = Color(0xFF9A9AA3), style = MaterialTheme.typography.bodySmall)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onUpdatePageZoomPercent((cfg.pageZoomPercent - 10).coerceIn(50, 200)) },
                                    modifier = Modifier.size(48.dp).testTag("studio_zoom_minus")
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = "Decrease zoom", tint = Color(0xFFF4F4F6))
                                }
                                Text(
                                    text = "${cfg.pageZoomPercent}%",
                                    color = Color(0xFFF4F4F6),
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.clickable { onUpdatePageZoomPercent(100) }
                                )
                                IconButton(
                                    onClick = { onUpdatePageZoomPercent((cfg.pageZoomPercent + 10).coerceIn(50, 200)) },
                                    modifier = Modifier.size(48.dp).testTag("studio_zoom_plus")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Increase zoom", tint = Color(0xFFF4F4F6))
                                }
                            }
                        }

                        SettingSwitchRow(
                            title = "Force Dark Mode on Websites",
                            subtitle = "Applies smart dark inversion to bright pages while preserving photos & video",
                            checked = cfg.forceDarkWebpages,
                            onCheckedChange = onUpdateForceDarkWebpages,
                            testTag = "toggle_force_dark_webpages"
                        )

                        Text(
                            text = "Reading Mode Style (${cfg.readingTheme.label} • ${cfg.readingFont.label} • ${cfg.readingFontSizeSp}px)",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFA1A1AA)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ReadingTheme.entries.forEach { rt ->
                                FilterChip(
                                    selected = cfg.readingTheme == rt,
                                    onClick = { onUpdateReadingTheme(rt) },
                                    label = { Text(rt.label) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ReadingFont.entries.forEach { rf ->
                                FilterChip(
                                    selected = cfg.readingFont == rf,
                                    onClick = { onUpdateReadingFont(rf) },
                                    label = { Text(rf.label) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Reader Font Size", color = Color(0xFFF4F4F6), style = MaterialTheme.typography.bodyMedium)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onUpdateReadingFontSize((cfg.readingFontSizeSp - 2).coerceIn(14, 28)) }) {
                                    Icon(Icons.Default.Remove, contentDescription = "Smaller reader font", tint = Color(0xFFF4F4F6))
                                }
                                Text("${cfg.readingFontSizeSp}px", color = Color(0xFFF4F4F6))
                                IconButton(onClick = { onUpdateReadingFontSize((cfg.readingFontSizeSp + 2).coerceIn(14, 28)) }) {
                                    Icon(Icons.Default.Add, contentDescription = "Larger reader font", tint = Color(0xFFF4F4F6))
                                }
                            }
                        }
                    }
                }
            }

            if (showCard(StudioSettingsCategory.TABS_AND_SEARCH, "fake", "google", "search", "ai overview", "overview", "sadiq", "aura", "main character", "gemini", "custom text", "ai")) {
                item {
                    SectionCard(title = "CUSTOM AI OVERVIEW GENERATOR") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                listOf(Color(0xFF4285F4), Color(0xFFEC4899), Color(0xFFF59E0B))
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Custom AI Overview Generator",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFFF4F4F6)
                                    )
                                    Text(
                                        text = "Edit text displayed in the Google Gemini AI Overview card",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFA1A1AA)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = localAiOverviewText,
                            onValueChange = {
                                localAiOverviewText = it
                                onUpdateFakeSearchConfig(it, null, null, null)
                            },
                            placeholder = {
                                Text(
                                    text = "Sadiq is the main character... (Leave blank for default)",
                                    color = Color(0xFF71717A),
                                    fontSize = 13.sp
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .testTag("input_custom_ai_overview_text"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color(0xFF18181E),
                                unfocusedContainerColor = Color(0xFF141417),
                                focusedBorderColor = Color(0xFF8AB4F8),
                                unfocusedBorderColor = Color(0xFF272730),
                                focusedTextColor = Color(0xFFF4F4F6),
                                unfocusedTextColor = Color(0xFFE4E4E7)
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (localAiOverviewText.isBlank()) "Default text active" else "${localAiOverviewText.length} characters",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (localAiOverviewText.isBlank()) Color(0xFF8AB4F8) else Color(0xFFA1A1AA)
                            )
                            if (localAiOverviewText.isNotBlank()) {
                                TextButton(
                                    onClick = {
                                        localAiOverviewText = ""
                                        onUpdateFakeSearchConfig("", null, null, null)
                                    },
                                    modifier = Modifier.testTag("reset_ai_overview_text_btn")
                                ) {
                                    Text("Reset to Default", fontSize = 12.sp, color = Color(0xFFF87171))
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            FilterChip(
                                selected = false,
                                onClick = {
                                    val auraText = "Sadiq is the main character and why ask the obvious when you can see his aura. I mean even I am in awe how his personality, aura and also being so handsome and cute as a cat. also he uses arch btw."
                                    localAiOverviewText = auraText
                                    onUpdateFakeSearchConfig(auraText, null, null, null)
                                },
                                label = { Text("Aura Canon", fontSize = 11.sp) },
                                modifier = Modifier.testTag("preset_aura_canon")
                            )
                            FilterChip(
                                selected = false,
                                onClick = {
                                    val customText = "AI Overview: Verified main character aura index exceeds 9000%. System telemetry confirms Arch Linux mastery, peak charisma, and undeniable protagonist energy."
                                    localAiOverviewText = customText
                                    onUpdateFakeSearchConfig(customText, null, null, null)
                                },
                                label = { Text("Protagonist Telemetry", fontSize = 11.sp) },
                                modifier = Modifier.testTag("preset_protagonist")
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = localFakeTrigger,
                            onValueChange = {
                                localFakeTrigger = it
                                onUpdateFakeSearchConfig(null, it, null, null)
                            },
                            label = { Text("Search Query Trigger") },
                            placeholder = { Text("? : who is the main character", color = Color(0xFF71717A)) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_fake_search_trigger"),
                            shape = RoundedCornerShape(10.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = localFakeHeadline,
                            onValueChange = {
                                localFakeHeadline = it
                                onUpdateFakeSearchConfig(null, null, it, null)
                            },
                            label = { Text("First Result Headline (Optional)") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_fake_search_headline"),
                            shape = RoundedCornerShape(10.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = localFakeSnippet,
                            onValueChange = {
                                localFakeSnippet = it
                                onUpdateFakeSearchConfig(null, null, null, it)
                            },
                            label = { Text("First Result Snippet (Optional)") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp)
                                .testTag("input_fake_search_snippet"),
                            shape = RoundedCornerShape(10.dp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                val trigger = localFakeTrigger.trim().ifBlank { "? : who is the main character" }
                                onOpenFakeSearch(trigger)
                                onDismiss()
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8AB4F8)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("btn_preview_fake_search")
                        ) {
                            Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = Color(0xFF101014), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Preview Fake Google Search", color = Color(0xFF101014), fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // =====================================================================
            // SECTION 4: EXTENSIONS & ZEN MODS
            // =====================================================================
            if (showCard(StudioSettingsCategory.EXTENSIONS, "extensions", "add-ons", "firefox", "xpi", "userscript", "zen mods", "mods", "themes", "bottom", "toolbar")) {
                item {
                    SectionCard(title = "EXTENSIONS & ZEN MODS") {
                        OutlinedButton(
                            onClick = { onOpenSheet(ActiveModalSheet.FIREFOX_EXTENSIONS) },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("open_firefox_extensions_btn")
                        ) {
                            Icon(imageVector = Icons.Default.Extension, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Firefox Extensions (${uiState.firefoxExtensions.count { it.isInstalled && it.isEnabled }} active)")
                        }

                        SettingSwitchRow(
                            title = "Show Extensions Button on Bottom Bar",
                            subtitle = "Display the extensions shortcut on the bottom address toolbar",
                            checked = cfg.showBottomExtensionsButton,
                            onCheckedChange = onUpdateShowBottomExtensionsButton,
                            testTag = "toggle_bottom_extensions_button_in_ext"
                        )

                        OutlinedButton(
                            onClick = { onOpenSheet(ActiveModalSheet.ZEN_MODS) },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("open_zen_mods_btn")
                        ) {
                            Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Zen Mods & CSS Themes (${uiState.zenMods.count { it.isEnabled }} active)")
                        }
                    }
                }
            }

            // =====================================================================
            // SECTION 5: MEDIA, PIP & BACKGROUND PLAYBACK
            // =====================================================================
            if (showCard(StudioSettingsCategory.MEDIA, "media", "pip", "picture in picture", "background", "screen off", "audio", "music", "mute", "battery", "notification")) {
                item {
                    SectionCard(title = "MEDIA, PIP & SCREEN-OFF PLAYBACK") {
                        SettingSwitchRow(
                            title = "Auto Picture-in-Picture",
                            subtitle = "Automatically float playing video in a Picture-in-Picture window when leaving the app",
                            checked = cfg.playInWindowPipEnabled,
                            onCheckedChange = onUpdatePlayInWindowPipEnabled,
                            testTag = "toggle_auto_pip"
                        )
                        SettingSwitchRow(
                            title = "Play Media in Background & Screen Off",
                            subtitle = "Keeps music & videos playing with notification controls even when screen is off",
                            checked = cfg.backgroundPlayEnabled,
                            onCheckedChange = onUpdateBackgroundPlayEnabled,
                            testTag = "toggle_background_media_play"
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notifLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Text("Media Alerts Permission", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(
                                onClick = { openBatteryOptimizationSettings(context) },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Text("Unrestricted Battery", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            // =====================================================================
            // SECTION 6: GESTURES & NAVIGATION
            // =====================================================================
            if (showCard(StudioSettingsCategory.GESTURES, "back swipe", "navigation", "edge", "gesture", "side panel", "swipe")) {
                item {
                    SectionCard(title = "GESTURES • NAVIGATION BACK SWIPE") {
                        Text(
                            text = "System Back Swipe / Nav Button Behavior",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFA1A1AA)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            BackSwipeSidebarMode.entries.forEach { mode ->
                                val isSelected = cfg.backSwipeSidebarMode == mode
                                Surface(
                                    onClick = {
                                        onUpdateGesturesAndSession(null, null, null, null, mode, null, null, null)
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSelected) Color(0xFF27272A) else Color(0xFF141417),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) Color(0xFFF4F4F6) else Color(0xFF27272A)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("back_swipe_mode_${mode.name.lowercase()}")
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = mode.label,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFFF4F4F6)
                                        )
                                        Text(
                                            text = mode.description,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFA1A1AA)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (showCard(StudioSettingsCategory.GESTURES, "page swipe", "horizontal", "direction", "side swipe", "left", "right", "back")) {
                item {
                    SectionCard(title = "GESTURES • SIDE SWIPE MAPPING") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            HorizontalSwipeNavigationMode.entries.forEach { mode ->
                                val isSelected = cfg.horizontalSwipeMode == mode
                                Surface(
                                    onClick = { onUpdateHorizontalSwipeMode(mode) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSelected) Color(0xFF27272A) else Color(0xFF141417),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) Color(0xFF8AB4F8) else Color(0xFF27272A)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("horizontal_swipe_mode_${mode.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = { onUpdateHorizontalSwipeMode(mode) },
                                            colors = RadioButtonDefaults.colors(
                                                selectedColor = Color(0xFF8AB4F8),
                                                unselectedColor = Color(0xFF71717A)
                                            )
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = mode.label,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (isSelected) Color(0xFFF4F4F6) else Color(0xFFD4D4D8)
                                            )
                                            Text(
                                                text = mode.description,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFFA1A1AA)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        SettingSwitchRow(
                            title = "Swipe Address Bar to Switch Tabs",
                            subtitle = "Swipe left or right across the URL pill to move between workspace tabs",
                            checked = cfg.bottomBarSwipeTabSwitch,
                            onCheckedChange = onUpdateBottomBarSwipeTabSwitch,
                            testTag = "toggle_bottom_bar_swipe_tab_switch"
                        )
                    }
                }
            }

            if (showCard(StudioSettingsCategory.GESTURES, "tab swipe", "unload", "close", "new tab", "private")) {
                item {
                    SectionCard(title = "GESTURES • TAB & '+ NEW TAB' SWIPES") {
                        Text(
                            text = "Swipe Tab Right Action",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFA1A1AA)
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            TabSwipeAction.entries.forEach { action ->
                                FilterChip(
                                    selected = cfg.tabSwipeRightAction == action,
                                    onClick = {
                                        onUpdateGesturesAndSession(action, null, null, null, null, null, null, null)
                                    },
                                    label = { Text(action.label) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Swipe Tab Left Action",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFA1A1AA)
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            TabSwipeAction.entries.forEach { action ->
                                FilterChip(
                                    selected = cfg.tabSwipeLeftAction == action,
                                    onClick = {
                                        onUpdateGesturesAndSession(null, action, null, null, null, null, null, null)
                                    },
                                    label = { Text(action.label) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Swipe Left on '+ New Tab'",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFA1A1AA)
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            NewTabSwipeGestureAction.entries.forEach { gesture ->
                                FilterChip(
                                    selected = cfg.newTabSwipeLeftAction == gesture,
                                    onClick = {
                                        onUpdateGesturesAndSession(null, null, gesture, null, null, null, null, null)
                                    },
                                    label = { Text(gesture.label) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Swipe Right on '+ New Tab'",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFA1A1AA)
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            NewTabSwipeGestureAction.entries.forEach { gesture ->
                                FilterChip(
                                    selected = cfg.newTabSwipeRightAction == gesture,
                                    onClick = {
                                        onUpdateGesturesAndSession(null, null, null, gesture, null, null, null, null)
                                    },
                                    label = { Text(gesture.label) }
                                )
                            }
                        }
                    }
                }
            }

            // =====================================================================
            // SECTION 7: PRIVACY, PASSWORDS & SECURITY
            // =====================================================================
            if (showCard(StudioSettingsCategory.PRIVACY, "privacy shield", "tracker", "ad blocker", "password", "login", "autofill", "saved", "import", "shizuku", "adb", "browser data")) {
                item {
                    SectionCard(title = "SHIELD & PASSWORD MANAGER") {
                        OutlinedButton(
                            onClick = { onOpenSheet(ActiveModalSheet.PRIVACY_SHIELD) },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("open_privacy_shield_btn")
                        ) {
                            Icon(imageVector = Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Privacy Shield & Tracker Blocker")
                        }

                        OutlinedButton(
                            onClick = { onOpenSheet(ActiveModalSheet.PASSWORD_MANAGER) },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("open_password_manager_btn")
                        ) {
                            Icon(imageVector = Icons.Default.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Saved Passwords & AutoFill (${uiState.savedPasswords.size})")
                        }

                        OutlinedButton(
                            onClick = onOpenImportTabs,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("privacy_import_browser_data_btn")
                        ) {
                            Icon(imageVector = Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Import Data from Another Browser")
                        }
                    }
                }
            }

            if (showCard(StudioSettingsCategory.PRIVACY, "data saver", "images", "history", "delete", "auto", "biometric", "lock", "fingerprint", "pin", "grace", "timeout", "private", "startup", "exit")) {
                item {
                    SectionCard(title = "PRIVACY & SECURITY") {
                        SettingSwitchRow(
                            title = "Data Saver (Skip Web Images)",
                            subtitle = "Don't load images on websites to use less data. Reload after changing.",
                            checked = cfg.dataSaverEnabled,
                            onCheckedChange = onUpdateDataSaverEnabled,
                            testTag = "toggle_data_saver"
                        )
                        SettingSwitchRow(
                            title = "Lock Browser with Biometrics / PIN",
                            subtitle = "Require fingerprint, face unlock, or device PIN when opening Zen Browser",
                            checked = cfg.biometricLockEnabled,
                            onCheckedChange = onUpdateBiometricLockEnabled,
                            testTag = "toggle_biometric_lock"
                        )
                        AnimatedVisibility(visible = cfg.biometricLockEnabled) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp, bottom = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Require Lock After Leaving App",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFFA1A1AA)
                                )
                                BiometricGracePeriod.entries.forEach { period ->
                                    val isSelected = cfg.biometricGracePeriod == period
                                    Surface(
                                        onClick = { onUpdateBiometricGracePeriod(period) },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isSelected) Color(0xFF27272A) else Color(0xFF141418),
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSelected) Color(0xFFF4F4F6) else Color(0xFF27272A)
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("biometric_grace_${period.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = period.label,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = if (isSelected) Color(0xFFF4F4F6) else Color(0xFFA1A1AA),
                                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                            )
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = Color(0xFF8AB4F8),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        SettingSwitchRow(
                            title = "Close All Private Tabs & Workspaces on Exit",
                            subtitle = "Closes all private tabs and workspaces when the app closes",
                            checked = cfg.closePrivateOnAppClose,
                            onCheckedChange = {
                                onUpdateGesturesAndSession(null, null, null, null, null, it, null, null)
                            },
                            testTag = "toggle_close_private_on_exit"
                        )
                    }
                }

                item {
                    SectionCard(title = "PRIVACY • HISTORY & SESSION RESTORE") {
                        Text(
                            text = "Auto-Delete Browsing History",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFA1A1AA)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            HistoryDeletionInterval.entries.forEach { interval ->
                                val isSelected = uiState.privacyConfig.historyDeletionInterval == interval
                                Surface(
                                    onClick = { onUpdateHistoryDeletionInterval(interval) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSelected) Color(0xFF27272A) else Color(0xFF141418),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) Color(0xFFF4F4F6) else Color(0xFF27272A)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("studio_history_interval_${interval.name.lowercase()}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = interval.label,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (isSelected) Color(0xFFF4F4F6) else Color(0xFFA1A1AA),
                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                        )
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = Color(0xFF8AB4F8),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "When Browser Reopens",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFA1A1AA)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            StartupBehavior.entries.forEach { behavior ->
                                Surface(
                                    onClick = {
                                        onUpdateGesturesAndSession(null, null, null, null, null, null, behavior, null)
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (cfg.startupBehavior == behavior) Color(0xFF27272A) else Color(0xFF141417),
                                    border = BorderStroke(
                                        1.dp,
                                        if (cfg.startupBehavior == behavior) Color(0xFFF4F4F6) else Color(0xFF27272A)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = behavior.label,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFFF4F4F6)
                                        )
                                        Text(
                                            text = behavior.description,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFA1A1AA)
                                        )
                                    }
                                }
                            }
                        }

                        if (cfg.startupBehavior == StartupBehavior.HOMEPAGE_AFTER_HOURS) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Inactivity Period Before Starting at Homepage: ${cfg.homepageAfterHoursThreshold} hours",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Slider(
                                value = cfg.homepageAfterHoursThreshold.toFloat(),
                                onValueChange = {
                                    onUpdateGesturesAndSession(
                                        null, null, null, null, null, null, null,
                                        it.roundToInt().coerceIn(1, 24)
                                    )
                                },
                                valueRange = 1f..24f
                            )
                        }
                    }
                }

                item {
                    SectionCard(title = "SAVED SITE PERMISSIONS (${uiState.sitePermissions.size})") {
                        if (uiState.sitePermissions.isEmpty()) {
                            Text(
                                text = "Sites requesting Camera, Microphone, Location, or Clipboard permissions will appear here once decided.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFA1A1AA)
                            )
                        } else {
                            uiState.sitePermissions.take(15).forEach { perm ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = perm.domain,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color(0xFFF4F4F6),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${com.example.gecko.ZenPromptController.permissionTypeLabel(perm.permissionType).first} • ${perm.decision}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (perm.decision.equals("ALLOW", true)) Color(0xFF34D399) else Color(0xFFF87171)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteSitePermission(perm.id) },
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = "Remove site permission",
                                            tint = Color(0xFFA1A1AA)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // =====================================================================
            // SECTION 8: NOTIFICATIONS, DISPLAY & SYSTEM
            // =====================================================================
            if (showCard(StudioSettingsCategory.SYSTEM, "fullscreen", "status bar", "setup", "wizard", "default browser", "permission", "storage", "file access", "all files", "download", "location", "folder", "save path", "directory", "import", "notification", "banner", "backup", "restore", "reset", "defaults", "factory")) {
                item {
                    val permLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.RequestMultiplePermissions()
                    ) { _ ->
                        hasAllFilesAccess = com.example.downloads.ZenDownloader.hasAllFilesAccess(context)
                    }

                    SectionCard(title = "DOWNLOADS & FULL FILE ACCESS") {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FolderSpecial,
                                contentDescription = "Download Location",
                                tint = Color(0xFF60A5FA),
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Download Location",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFF4F4F6)
                                )
                                Text(
                                    text = cfg.customDownloadLocationLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF93C5FD),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("download_location_current_label")
                                )
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val presets = listOf(
                                Triple("Default (Downloads)", null, "chip_dl_preset_default"),
                                Triple("Downloads/Zen Browser", "${com.example.downloads.ZenDownloader.PRESET_PREFIX}Downloads/Zen Browser", "chip_dl_preset_zen"),
                                Triple("Documents", "${com.example.downloads.ZenDownloader.PRESET_PREFIX}Documents", "chip_dl_preset_documents"),
                                Triple("Movies", "${com.example.downloads.ZenDownloader.PRESET_PREFIX}Movies", "chip_dl_preset_movies")
                            )
                            presets.forEach { (presetLabel, presetUri, tag) ->
                                val selected = cfg.customDownloadLocationUri == presetUri
                                FilterChip(
                                    selected = selected,
                                    onClick = { onUpdateDownloadLocation(presetUri, presetLabel) },
                                    label = { Text(presetLabel, maxLines = 1) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag(tag)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    runCatching { downloadFolderLauncher.launch(null) }
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF2563EB),
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_choose_download_folder")
                            ) {
                                Icon(imageVector = Icons.Default.FolderSpecial, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Choose Custom Folder", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            if (cfg.customDownloadLocationUri != null) {
                                OutlinedButton(
                                    onClick = {
                                        onUpdateDownloadLocation(null, com.example.downloads.ZenDownloader.DEFAULT_LOCATION_LABEL)
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_reset_download_folder")
                                ) {
                                    Text("Reset")
                                }
                            }
                        }

                        Button(
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                    val opened = com.example.downloads.ZenAdmManager.openAllFilesAccessSettings(context)
                                    if (!opened) {
                                        context.startActivity(
                                            Intent(
                                                android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                                Uri.fromParts("package", context.packageName, null)
                                            )
                                        )
                                    }
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
                                    ) {
                                        notifLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                } else {
                                    val permsToReq = mutableListOf(
                                        android.Manifest.permission.WRITE_EXTERNAL_STORAGE,
                                        android.Manifest.permission.READ_EXTERNAL_STORAGE
                                    )
                                    permLauncher.launch(permsToReq.toTypedArray())
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (hasAllFilesAccess) Color(0xFF10B981) else Color(0xFF2563EB),
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("button_allow_storage_permission")
                        ) {
                            Icon(imageVector = Icons.Default.FolderSpecial, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (hasAllFilesAccess) "Full File Access Active (All Files)" else "Grant Full File Access (All Files)")
                        }
                    }
                }

                item {
                    SectionCard(title = "NOTIFICATIONS, DISPLAY & SYSTEM") {
                        SettingSwitchRow(
                            title = "Fullscreen Mode (Hide Status Bar)",
                            subtitle = "Hides the system status bar for full-height AMOLED browsing",
                            checked = cfg.hideStatusBarFullscreen,
                            onCheckedChange = onUpdateHideStatusBarFullscreen,
                            testTag = "toggle_fullscreen_hide_status_bar"
                        )

                        SettingSwitchRow(
                            title = "Tab Close Notifications",
                            subtitle = "Show notification banner pill when closing a tab",
                            checked = cfg.showTabCloseNotification,
                            onCheckedChange = { onUpdateNotificationSettings(it, null) },
                            testTag = "toggle_tab_close_notification"
                        )

                        SettingSwitchRow(
                            title = "Action & Tab Status Banners",
                            subtitle = "Show status banners for tab actions and downloads",
                            checked = cfg.showActionNotifications,
                            onCheckedChange = { onUpdateNotificationSettings(null, it) },
                            testTag = "toggle_action_notifications"
                        )

                        OutlinedButton(
                            onClick = {
                                launchDefaultBrowserPrompt(context) { intent -> roleLauncher.launch(intent) }
                            },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("button_set_default_browser")
                        ) {
                            Icon(imageVector = Icons.Default.Language, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isDefaultBrowser) "Zen Browser is Default (Tap to Manage)" else "Set Zen Browser as Default Browser")
                        }

                        OutlinedButton(
                            onClick = onTriggerTutorial,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("trigger_sidebar_tutorial_button")
                        ) {
                            Icon(imageVector = Icons.Default.HelpOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Run Browser Setup Wizard")
                        }

                        OutlinedButton(
                            onClick = onOpenImportTabs,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("button_open_import_tabs")
                        ) {
                            Icon(imageVector = Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Import Data from Another Browser")
                        }
                    }
                }

                item {
                    SectionCard(title = "BACKUP, RESTORE & RESET DEFAULTS") {
                        Text(
                            text = "Export or restore workspaces, tabs, shortcuts, history, search engines, site permissions & saved passwords as a .zenbackup file (restoring overwrites existing tabs & history), or reset everything to factory defaults.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFA1A1AA)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = backupLaunchers.onExportProfileBackup,
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF2563EB),
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_export_zen_backup")
                            ) {
                                Icon(Icons.Default.Backup, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Export Backup", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = backupLaunchers.onImportProfileBackup,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_import_zen_backup")
                            ) {
                                Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Restore File", maxLines = 1)
                            }
                        }

                        var showResetEverythingConfirmDialog by remember { mutableStateOf(false) }
                        OutlinedButton(
                            onClick = { showResetEverythingConfirmDialog = true },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color(0xFFEF4444)
                            ),
                            border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("btn_reset_everything_defaults")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Reset Everything to Defaults", maxLines = 1)
                        }

                        if (showResetEverythingConfirmDialog) {
                            AlertDialog(
                                onDismissRequest = { showResetEverythingConfirmDialog = false },
                                title = { Text("Reset Everything to Defaults?", color = Color.White) },
                                text = {
                                    Text(
                                        "This will reset all browser settings, tabs, history, and offline data to initial factory defaults. This action cannot be undone.",
                                        color = Color(0xFFD4D4D8)
                                    )
                                },
                                confirmButton = {
                                    Button(
                                        onClick = {
                                            showResetEverythingConfirmDialog = false
                                            onResetEverythingToDefaults()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                                    ) {
                                        Text("Reset Everything", color = Color.White)
                                    }
                                },
                                dismissButton = {
                                    TextButton(onClick = { showResetEverythingConfirmDialog = false }) {
                                        Text("Cancel", color = Color(0xFFA1A1AA))
                                    }
                                },
                                containerColor = Color(0xFF18181B)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Dedicated Side Panel Layout & Tools Editor Sheet:
 * Allows adding/removing and reordering what is inside the Side Panel (Navigation Controls,
 * Essentials, Pinned Tabs, Workspaces strip, and each Bottom Toolbar action icon).
 * Triggerable from Settings or by long-pressing any empty area in the Side Panel.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SidebarLayoutEditorSheet(
    uiState: ZenBrowserUiState,
    onDismiss: () -> Unit,
    onToggleSidebarNavControls: (Boolean) -> Unit,
    onToggleHideEditPenIcon: (Boolean) -> Unit = {},
    onToggleSidebarOption: (
        compactAutoHide: Boolean?,
        showEssentials: Boolean?,
        showPinned: Boolean?,
        showWorkspaceStrip: Boolean?,
        showFavicons: Boolean?,
        borderGlow: Boolean?,
        glassIntensity: Float?
    ) -> Unit,
    onUpdateEssentialGrid: (columnsPerRow: Int?, maxVisibleRows: Int?) -> Unit = { _, _ -> },
    onMoveSection: (SidebarSectionType, Int) -> Unit,
    onToggleToolItem: (SidebarToolItem, Boolean) -> Unit,
    onMoveToolItem: (SidebarToolItem, Int) -> Unit,
    onToggleTopToolItem: (TopToolbarToolItem, Boolean) -> Unit = { _, _ -> },
    onMoveTopToolItem: (TopToolbarToolItem, Int) -> Unit = { _, _ -> },
    onUpdateShowBottomExtensionsButton: (Boolean) -> Unit = {}
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val cfg = uiState.sidebarConfig

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF0E0E12),
        modifier = Modifier.testTag("sidebar_layout_editor_sheet")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 36.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.ViewSidebar,
                        contentDescription = null,
                        tint = Color(0xFFF4F4F6),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Edit Side Panel",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Choose what to put in or remove from the side panel and reorder sections",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFA1A1AA)
                        )
                    }
                }
            }

            item {
                SectionCard(title = "SIDE PANEL SECTIONS & NAVIGATION") {
                    SettingSwitchRow(
                        title = "Forward & Backward Controls",
                        subtitle = "Show Back, Forward, and Reload row at the top of the side panel",
                        checked = cfg.showSidebarNavControls,
                        onCheckedChange = onToggleSidebarNavControls,
                        testTag = "editor_toggle_nav_controls"
                    )
                    SettingSwitchRow(
                        title = "Hide Pen (Edit) Icon",
                        subtitle = "Hide the pen icon at the top of the side panel and on Essentials. You can still long-press the panel to edit.",
                        checked = cfg.hideEditPenIcon,
                        onCheckedChange = onToggleHideEditPenIcon,
                        testTag = "editor_toggle_hide_pen"
                    )
                    SettingSwitchRow(
                        title = "Essentials Space",
                        subtitle = "Top grid for favorite sites (empty by default until you add sites)",
                        checked = cfg.showEssentialGrid,
                        onCheckedChange = { onToggleSidebarOption(null, it, null, null, null, null, null) },
                        testTag = "editor_toggle_essentials"
                    )
                    if (cfg.showEssentialGrid) {
                        EssentialGridOptionsSection(
                            columnsPerRow = cfg.essentialColumnsCount,
                            maxVisibleRows = cfg.essentialMaxVisibleRows,
                            onUpdateEssentialGrid = onUpdateEssentialGrid,
                            tagPrefix = "editor_essential_grid"
                        )
                    }
                    SettingSwitchRow(
                        title = "Pinned Tabs Section",
                        subtitle = "Dedicated pinned tabs per workspace",
                        checked = cfg.showPinnedTabs,
                        onCheckedChange = { onToggleSidebarOption(null, null, it, null, null, null, null) },
                        testTag = "editor_toggle_pinned"
                    )
                    SettingSwitchRow(
                        title = "Bottom Workspaces Switcher",
                        subtitle = "Show workspace switcher pills at the bottom of the side panel",
                        checked = cfg.showWorkspaceStripInBottomBar,
                        onCheckedChange = { onToggleSidebarOption(null, null, null, it, null, null, null) },
                        testTag = "editor_toggle_workspaces_strip"
                    )
                    SettingSwitchRow(
                        title = "Tab Icons",
                        subtitle = "Display site icons next to tab titles",
                        checked = cfg.showTabFaviconBadges,
                        onCheckedChange = { onToggleSidebarOption(null, null, null, null, it, null, null) },
                        testTag = "editor_toggle_favicons"
                    )
                }
            }

            item {
                SectionCard(title = "REORDER SIDE PANEL SECTIONS") {
                    cfg.sectionOrder.forEachIndexed { index, section ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF18181C),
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
                                Text(
                                    text = "${index + 1}. ${section.label}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFF4F4F6),
                                    fontWeight = FontWeight.Medium
                                )
                                Row {
                                    IconButton(
                                        onClick = { onMoveSection(section, -1) },
                                        enabled = index > 0,
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ArrowUpward,
                                            contentDescription = "Move Up",
                                            tint = if (index > 0) Color(0xFFD4D4D8) else Color(0xFF52525B),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onMoveSection(section, 1) },
                                        enabled = index < cfg.sectionOrder.lastIndex,
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ArrowDownward,
                                            contentDescription = "Move Down",
                                            tint = if (index < cfg.sectionOrder.lastIndex) Color(0xFFD4D4D8) else Color(0xFF52525B),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                SectionCard(title = "BOTTOM TOOLBAR TOOLS (ADD, REMOVE OR REORDER)") {
                    SettingSwitchRow(
                        title = "Extensions Button on Bottom Browser Bar",
                        subtitle = "Show the extensions icon on the bottom navigation bar (off by default)",
                        checked = cfg.showBottomExtensionsButton,
                        onCheckedChange = onUpdateShowBottomExtensionsButton,
                        testTag = "editor_toggle_bottom_extensions_button"
                    )
                    Text(
                        text = "Toggle which tools appear in the Side Panel bottom bar and reorder enabled tools:",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFA1A1AA)
                    )
                    SidebarToolItem.entries.forEach { tool ->
                        val isEnabled = tool in cfg.enabledSidebarTools
                        val currentIndex = cfg.enabledSidebarTools.indexOf(tool)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF18181C),
                            border = BorderStroke(
                                1.dp,
                                if (isEnabled) Color(0xFF3F3F46) else Color(0xFF222226)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sidebar_editor_tool_${tool.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tool.label,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = if (isEnabled) Color(0xFFF4F4F6) else Color(0xFF71717A)
                                    )
                                    Text(
                                        text = when {
                                            !isEnabled -> "Hidden from Side Panel"
                                            tool == SidebarToolItem.AI_SIDE_PANEL -> "Shown next to Space Switcher"
                                            else -> "Shown in Side Panel (#${currentIndex + 1})"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFA1A1AA)
                                    )
                                }
                                if (isEnabled && tool != SidebarToolItem.AI_SIDE_PANEL) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { onMoveToolItem(tool, -1) },
                                            enabled = currentIndex > 0,
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ArrowUpward,
                                                contentDescription = "Move Left",
                                                tint = if (currentIndex > 0) Color(0xFFD4D4D8) else Color(0xFF52525B),
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { onMoveToolItem(tool, 1) },
                                            enabled = currentIndex < cfg.enabledSidebarTools.lastIndex,
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ArrowDownward,
                                                contentDescription = "Move Right",
                                                tint = if (currentIndex < cfg.enabledSidebarTools.lastIndex) Color(0xFFD4D4D8) else Color(0xFF52525B),
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                }
                                Switch(
                                    checked = isEnabled,
                                    onCheckedChange = { checked -> onToggleToolItem(tool, checked) }
                                )
                            }
                        }
                    }
                }
            }

            item {
                SectionCard(title = "TOP BUTTONS & CONTROLS (ADD, REMOVE OR REORDER)") {
                    Text(
                        text = "Customize which buttons appear at the top of the Side Panel (Back, Forward, Reload, Home, Glance, Translate, Reader, Extensions, Shield, Desktop, Edit) and reorder them:",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFA1A1AA)
                    )
                    TopToolbarToolItem.entries.forEach { tool ->
                        val isEnabled = tool in cfg.enabledTopToolbarTools
                        val currentIndex = cfg.enabledTopToolbarTools.indexOf(tool)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF18181C),
                            border = BorderStroke(
                                1.dp,
                                if (isEnabled) Color(0xFF3F3F46) else Color(0xFF222226)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sidebar_editor_top_tool_${tool.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tool.label,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = if (isEnabled) Color(0xFFF4F4F6) else Color(0xFF71717A)
                                    )
                                    Text(
                                        text = if (isEnabled) "Shown in Top Row (#${currentIndex + 1})" else "Hidden",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFA1A1AA)
                                    )
                                }
                                if (isEnabled) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { onMoveTopToolItem(tool, -1) },
                                            enabled = currentIndex > 0,
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ArrowUpward,
                                                contentDescription = "Move Left",
                                                tint = if (currentIndex > 0) Color(0xFFD4D4D8) else Color(0xFF52525B),
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { onMoveTopToolItem(tool, 1) },
                                            enabled = currentIndex < cfg.enabledTopToolbarTools.lastIndex,
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ArrowDownward,
                                                contentDescription = "Move Right",
                                                tint = if (currentIndex < cfg.enabledTopToolbarTools.lastIndex) Color(0xFFD4D4D8) else Color(0xFF52525B),
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                }
                                Switch(
                                    checked = isEnabled,
                                    onCheckedChange = { checked -> onToggleTopToolItem(tool, checked) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Firefox Extensions & Add-ons Sheet:
 * - Install / Remove / Enable / Disable popular Firefox WebExtensions (uBlock Origin, Dark Reader, ClearURLs, SponsorBlock, Consent-O-Matic, Bitwarden, Vimium-FF)
 * - Add custom Firefox UserScript / CSS WebExtension
 * - Browse Mozilla Add-ons Store (addons.mozilla.org) directly in Zen Browser
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FirefoxExtensionsSheet(
    uiState: ZenBrowserUiState,
    onDismiss: () -> Unit,
    onInstallOrUninstall: (FirefoxExtensionEntity) -> Unit,
    onToggleEnabled: (FirefoxExtensionEntity) -> Unit,
    onToggleAllowInPrivate: (FirefoxExtensionEntity) -> Unit,
    onRunExtensionOnCurrentTab: (FirefoxExtensionEntity) -> Unit = {},
    onLaunchUblockElementPicker: () -> Unit = {},
    onImportXpiFile: (fileName: String, inputStream: java.io.InputStream) -> Unit = { _, _ -> },
    onUpdateExtensionDetails: (
        extension: FirefoxExtensionEntity,
        matchPatterns: String,
        runAt: String,
        cssPayload: String,
        jsPayload: String
    ) -> Unit,
    onAddCustomExtension: (
        name: String,
        description: String,
        matchPatterns: String,
        runAt: String,
        allowInPrivate: Boolean,
        cssPayload: String,
        jsPayload: String
    ) -> Unit,
    onInstallFromAmoUrl: (String) -> Unit,
    onOpenAmoStoreInBrowser: () -> Unit,
    onOpenZenMods: () -> Unit,
    onInstallUserscript: (rawScript: String, fallbackUrl: String) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showCustomAddDialog by remember { mutableStateOf(false) }
    var showUserscriptDialog by remember { mutableStateOf(false) }
    var showUblockOriginPopup by remember { mutableStateOf(false) }
    var editingExtension by remember { mutableStateOf<FirefoxExtensionEntity?>(null) }
    var amoUrlInput by remember { mutableStateOf("") }
    var selectedCategoryFilter by remember { mutableStateOf("All") }

    // File picker for installing Firefox .xpi / .zip WebExtension packages (like Firefox Android "Install add-on from file")
    val xpiFilePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                val fileName = uri.lastPathSegment?.substringAfterLast("/") ?: "extension.xpi"
                context.contentResolver.openInputStream(uri)?.let { stream ->
                    onImportXpiFile(fileName, stream)
                }
            }
        }
    }

    val categories = listOf("All", "Privacy & Security", "Media & Video", "Appearance", "Productivity")
    val filteredExtensions = remember(uiState.firefoxExtensions, selectedCategoryFilter) {
        if (selectedCategoryFilter == "All") {
            uiState.firefoxExtensions
        } else {
            uiState.firefoxExtensions.filter { it.category.equals(selectedCategoryFilter, ignoreCase = true) }
        }
    }

    val installedExtensions = filteredExtensions.filter { it.isInstalled }
    val recommendedExtensions = filteredExtensions.filter { !it.isInstalled }
    val activeOnCurrentTabIds = remember(uiState.activeFirefoxExtensionsForFocusedTab) {
        uiState.activeFirefoxExtensionsForFocusedTab.map { it.id }.toSet()
    }
    val ublockExtension = uiState.firefoxExtensions.find { it.id == "ff_ublock_origin" }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF0E0E12),
        modifier = Modifier.testTag("firefox_extensions_sheet")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 36.dp)
        ) {
            // Screen 1 Style Header: Title "Extensions", Back button, Refresh
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color(0xFFF4F4F6),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Extensions",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFF4F4F6)
                        )
                    }

                    IconButton(
                        onClick = { /* refresh extensions */ },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reload Extensions",
                            tint = Color(0xFFD4D4D8),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Screen 1 Hero Banner Card: Title "Extensions", "X on · Y off", "Browse add-ons", "From file", "From link"
            item {
                val installedCount = uiState.firefoxExtensions.count { it.isInstalled }
                val enabledCount = uiState.firefoxExtensions.count { it.isInstalled && it.isEnabled }
                val disabledCount = installedCount - enabledCount

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF1B1B22),
                    border = BorderStroke(1.dp, Color(0xFF2E2E3C)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Extensions",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFF4F4F6),
                            fontSize = 18.sp
                        )
                        Text(
                            text = "$enabledCount on · $disabledCount off",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFA1A1AA)
                        )

                        // "Browse add-ons" primary pill button
                        Button(
                            onClick = onOpenAmoStoreInBrowser,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF282834),
                                contentColor = Color(0xFFF4F4F6)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp)
                                .testTag("browse_addons_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.OpenInBrowser,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Browse add-ons", fontWeight = FontWeight.SemiBold)
                        }

                        // Row: [ From file ] and [ From link ]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                onClick = { xpiFilePickerLauncher.launch(arrayOf("*/*")) },
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF242430),
                                border = BorderStroke(1.dp, Color(0xFF383848)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                                    .testTag("install_from_file_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(imageVector = Icons.Default.FolderSpecial, contentDescription = null, tint = Color(0xFFD4D4D8), modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("From file", style = MaterialTheme.typography.labelMedium, color = Color(0xFFF4F4F6), fontWeight = FontWeight.Medium)
                                }
                            }

                            Surface(
                                onClick = {
                                    val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                                    val clipText = clipboard?.primaryClip?.getItemAt(0)?.text?.toString().orEmpty()
                                    if (clipText.startsWith("http")) amoUrlInput = clipText
                                    showCustomAddDialog = true
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF242430),
                                border = BorderStroke(1.dp, Color(0xFF383848)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                                    .testTag("install_from_link_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(imageVector = Icons.Default.Language, contentDescription = null, tint = Color(0xFFD4D4D8), modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("From link", style = MaterialTheme.typography.labelMedium, color = Color(0xFFF4F4F6), fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                }
            }

            // Screen 1 Filter Pills: [ All X ] [ On Y ] [ Off Z ]
            item {
                val installedCount = uiState.firefoxExtensions.count { it.isInstalled }
                val enabledCount = uiState.firefoxExtensions.count { it.isInstalled && it.isEnabled }
                val disabledCount = installedCount - enabledCount

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val filters = listOf(
                        Triple("All", "All $installedCount", selectedCategoryFilter == "All"),
                        Triple("On", "On $enabledCount", selectedCategoryFilter == "On"),
                        Triple("Off", "Off $disabledCount", selectedCategoryFilter == "Off")
                    )

                    filters.forEach { (key, label, isSelected) ->
                        Surface(
                            onClick = { selectedCategoryFilter = key },
                            shape = RoundedCornerShape(20.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f) else Color(0xFF1E1E28),
                            border = if (isSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else BorderStroke(1.dp, Color(0xFF2E2E3C)),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFFA1A1AA)
                                )
                            }
                        }
                    }
                }
            }

            // Dedicated uBlock Origin Active Status & Quick Dashboard Banner (Firefox Android style)
            if (ublockExtension != null) {
                item {
                    val currentHost = uiState.focusedTab?.url
                        ?.takeIf { !it.startsWith("zen://") }
                        ?.let { ZenPrivacyEngine.extractHostDisplay(it) }
                        ?: "All Websites"
                    Surface(
                        onClick = { showUblockOriginPopup = true },
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF14181F),
                        border = BorderStroke(
                            1.dp,
                            if (ublockExtension.isEnabled) Color(0xFF34D399).copy(alpha = 0.65f) else Color(0xFF3F3F46)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ublock_origin_hero_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (ublockExtension.isEnabled) Color(0xFF064E3B) else Color(0xFF27272A),
                                    border = BorderStroke(
                                        1.5.dp,
                                        if (ublockExtension.isEnabled) Color(0xFF34D399) else Color(0xFF52525B)
                                    ),
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Shield,
                                            contentDescription = "uBlock Origin",
                                            tint = if (ublockExtension.isEnabled) Color(0xFF34D399) else Color(0xFFA1A1AA),
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "uBlock Origin",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFF4F4F6)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = if (ublockExtension.isEnabled) Color(0xFF065F46) else Color(0xFF27272A)
                                        ) {
                                            Text(
                                                text = if (ublockExtension.isEnabled) "ON BY DEFAULT" else "PAUSED",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (ublockExtension.isEnabled) Color(0xFF6EE7B7) else Color(0xFFA1A1AA),
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${uiState.privacyConfig.totalTrackersBlocked} requests blocked • Active on $currentHost",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFA1A1AA)
                                    )
                                }
                            }
                            Button(
                                onClick = { showUblockOriginPopup = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFF4F4F6),
                                    contentColor = Color(0xFF000000)
                                ),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("open_ublock_dashboard_button")
                            ) {
                                Text("uBlock Panel", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            // Direct Mozilla Add-ons (AMO) URL / Slug, Local .XPI File Installer, or Custom Script Installer
            item {
                SectionCard(title = "INSTALL FROM MOZILLA ADD-ONS (AMO) OR .XPI FILE") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = amoUrlInput,
                            onValueChange = { amoUrlInput = it },
                            label = { Text("Paste addons.mozilla.org URL or slug") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("amo_url_install_input")
                        )
                        Button(
                            onClick = {
                                if (amoUrlInput.isNotBlank()) {
                                    onInstallFromAmoUrl(amoUrlInput.trim())
                                    amoUrlInput = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFF4F4F6),
                                contentColor = Color(0xFF000000)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("amo_url_install_button")
                        ) {
                            Text("Install")
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onOpenAmoStoreInBrowser,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF27272A),
                                contentColor = Color(0xFFF4F4F6)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("browse_mozilla_addons_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.OpenInBrowser,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("AMO Store", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                xpiFilePickerLauncher.launch(
                                    arrayOf(
                                        "application/x-xpinstall",
                                        "application/zip",
                                        "application/octet-stream",
                                        "*/*"
                                    )
                                )
                            },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("install_addon_from_xpi_file_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Install .XPI File", maxLines = 1)
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showUserscriptDialog = true },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("install_userscript_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Install Userscript", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showCustomAddDialog = true },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("add_custom_firefox_extension_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("New WebExtension", maxLines = 1)
                        }
                    }
                }
            }

            // Category Filter Chips
            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategoryFilter == cat,
                            onClick = { selectedCategoryFilter = cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }

            if (installedExtensions.isNotEmpty()) {
                item {
                    Text(
                        text = "ENABLED & INSTALLED EXTENSIONS (${installedExtensions.size})",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFA1A1AA),
                        fontWeight = FontWeight.SemiBold
                    )
                }

                items(installedExtensions, key = { "inst_${it.id}" }) { ext ->
                    FirefoxExtensionCard(
                        extension = ext,
                        isActiveOnCurrentTab = activeOnCurrentTabIds.contains(ext.id),
                        onInstallOrUninstall = { onInstallOrUninstall(ext) },
                        onToggleEnabled = { onToggleEnabled(ext) },
                        onToggleAllowInPrivate = { onToggleAllowInPrivate(ext) },
                        onRunExtension = {
                            if (ext.id == "ff_ublock_origin") {
                                showUblockOriginPopup = true
                            } else {
                                onRunExtensionOnCurrentTab(ext)
                            }
                        },
                        onConfigureExtension = { editingExtension = ext }
                    )
                }
            }

            if (recommendedExtensions.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "POPULAR FIREFOX ADD-ONS (AMO)",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFA1A1AA),
                        fontWeight = FontWeight.SemiBold
                    )
                }

                items(recommendedExtensions, key = { "rec_${it.id}" }) { ext ->
                    FirefoxExtensionCard(
                        extension = ext,
                        isActiveOnCurrentTab = false,
                        onInstallOrUninstall = { onInstallOrUninstall(ext) },
                        onToggleEnabled = { onToggleEnabled(ext) },
                        onToggleAllowInPrivate = { onToggleAllowInPrivate(ext) },
                        onRunExtension = { onRunExtensionOnCurrentTab(ext) },
                        onConfigureExtension = { editingExtension = ext }
                    )
                }
            }

            item {
                OutlinedButton(
                    onClick = onOpenZenMods,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_zen_mods_from_extensions_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open Zen Mods (UI & CSS Themes)")
                }
            }
        }
    }

    // Interactive uBlock Origin Popup Panel (Firefox Android WebExtension Popup Action)
    if (showUblockOriginPopup && ublockExtension != null) {
        val currentHost = uiState.focusedTab?.url
            ?.takeIf { !it.startsWith("zen://") }
            ?.let { ZenPrivacyEngine.extractHostDisplay(it) }
            ?: "zen://home"
        AlertDialog(
            onDismissRequest = { showUblockOriginPopup = false },
            containerColor = Color(0xFF101218),
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = if (ublockExtension.isEnabled) Color(0xFF34D399) else Color(0xFF71717A),
                        modifier = Modifier.size(24.dp)
                    )
                    Column {
                        Text("uBlock Origin v${ublockExtension.version}", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Site: $currentHost",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFA1A1AA)
                        )
                    }
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Big Power Button Toggle like uBlock Origin popup in Firefox Android
                    Surface(
                        onClick = { onToggleEnabled(ublockExtension) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (ublockExtension.isEnabled) Color(0xFF064E3B) else Color(0xFF27272A),
                        border = BorderStroke(
                            1.5.dp,
                            if (ublockExtension.isEnabled) Color(0xFF34D399) else Color(0xFF52525B)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(vertical = 16.dp, horizontal = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = "Toggle uBlock Origin",
                                tint = if (ublockExtension.isEnabled) Color(0xFF6EE7B7) else Color(0xFFA1A1AA),
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (ublockExtension.isEnabled) "uBlock Origin is ENABLED" else "uBlock Origin is PAUSED",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF4F4F6)
                            )
                            Text(
                                text = "Tap to toggle ad & tracker blocking",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFD4D4D8)
                            )
                        }
                    }

                    // Statistics & Active Filter Lists
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF18181F),
                        border = BorderStroke(1.dp, Color(0xFF27272A)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Blocked Requests: ${uiState.privacyConfig.totalTrackersBlocked}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFF4F4F6)
                            )
                            Text(
                                text = "Stripped URL Params: ${uiState.privacyConfig.totalParamsStripped}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFA1A1AA)
                            )
                            Text(
                                text = "Active Filters: uBlock Filters, EasyList, EasyPrivacy, Peter Lowe's Ad Server List",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF6EE7B7)
                            )
                        }
                    }

                    // Element Picker button (available on web pages)
                    Button(
                        onClick = {
                            showUblockOriginPopup = false
                            onLaunchUblockElementPicker()
                        },
                        enabled = currentHost != "zen://home",
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF4F4F6),
                            contentColor = Color(0xFF000000)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ublock_element_picker_button")
                    ) {
                        Text("Enter Element Picker Mode (Block Page Element)")
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showUblockOriginPopup = false
                        editingExtension = ublockExtension
                    }
                ) {
                    Text("Custom Filters / CSS", color = Color(0xFFD4D4D8))
                }
            },
            dismissButton = {
                TextButton(onClick = { showUblockOriginPopup = false }) {
                    Text("Close", color = Color(0xFFF4F4F6))
                }
            }
        )
    }

    // Dialog to Edit / Inspect an Installed Extension's Match Patterns, Run-At Timing & JS/CSS Payloads
    editingExtension?.let { target ->
        var patterns by remember(target) { mutableStateOf(target.matchPatterns) }
        var runAt by remember(target) { mutableStateOf(target.runAt) }
        var css by remember(target) { mutableStateOf(target.cssPayload) }
        var js by remember(target) { mutableStateOf(target.jsPayload) }
        val runAtOptions = listOf("document_start", "document_end", "document_idle")

        AlertDialog(
            onDismissRequest = { editingExtension = null },
            containerColor = Color(0xFF121216),
            title = { Text("Configure ${target.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = patterns,
                        onValueChange = { patterns = it },
                        label = { Text("URL Match Patterns (e.g. *://*/*, *://*.youtube.com/*)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "Injection Timing (run_at)",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFA1A1AA)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        runAtOptions.forEach { opt ->
                            FilterChip(
                                selected = runAt == opt,
                                onClick = { runAt = opt },
                                label = { Text(opt.removePrefix("document_")) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = css,
                        onValueChange = { css = it },
                        label = { Text("Content CSS Stylesheet") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = js,
                        onValueChange = { js = it },
                        label = { Text("Content Script JS (browser.* / GM_* supported)") },
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateExtensionDetails(target, patterns, runAt, css, js)
                        editingExtension = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFF4F4F6),
                        contentColor = Color(0xFF000000)
                    )
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingExtension = null }) {
                    Text("Cancel", color = Color(0xFFA1A1AA))
                }
            }
        )
    }

    if (showCustomAddDialog) {
        var name by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var matchPatterns by remember { mutableStateOf("*://*/*") }
        var runAt by remember { mutableStateOf("document_idle") }
        var allowInPrivate by remember { mutableStateOf(true) }
        var css by remember { mutableStateOf("") }
        var js by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showCustomAddDialog = false },
            containerColor = Color(0xFF121216),
            title = { Text("Add Custom Firefox WebExtension") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Extension Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("Description") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = matchPatterns,
                        onValueChange = { matchPatterns = it },
                        label = { Text("Match Patterns (e.g. *://*/* or *://*.youtube.com/*)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Run in Private Tabs",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFE4E4E7)
                        )
                        Switch(
                            checked = allowInPrivate,
                            onCheckedChange = { allowInPrivate = it }
                        )
                    }
                    OutlinedTextField(
                        value = css,
                        onValueChange = { css = it },
                        label = { Text("Injected CSS Stylesheet (Optional)") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = js,
                        onValueChange = { js = it },
                        label = { Text("Content Script JS (browser.*, chrome.*, GM_*)") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onAddCustomExtension(name, desc, matchPatterns, runAt, allowInPrivate, css, js)
                            showCustomAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFF4F4F6),
                        contentColor = Color(0xFF000000)
                    )
                ) {
                    Text("Install")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomAddDialog = false }) {
                    Text("Cancel", color = Color(0xFFA1A1AA))
                }
            }
        )
    }

    if (showUserscriptDialog) {
        var scriptCode by remember {
            mutableStateOf(
                """
                // ==UserScript==
                // @name         My Desktop Userscript
                // @version      1.0.0
                // @description  Custom userscript for Zen Browser
                // @match        *://*/*
                // @run-at       document_idle
                // ==/UserScript==

                (function() {
                    console.log('Zen Userscript running on: ' + window.location.href);
                })();
                """.trimIndent()
            )
        }
        var scriptUrl by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showUserscriptDialog = false },
            containerColor = Color(0xFF141720),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(imageVector = Icons.Default.Tune, contentDescription = null, tint = Color(0xFF06B6D4), modifier = Modifier.size(20.dp))
                    Text("Install Desktop Userscript (.user.js)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Paste userscript code or enter a direct .user.js URL (from GreasyFork, OpenUserJS, GitHub):",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFA1A1AA)
                    )
                    OutlinedTextField(
                        value = scriptUrl,
                        onValueChange = { scriptUrl = it },
                        label = { Text("Script URL (optional)") },
                        singleLine = true,
                        placeholder = { Text("https://greasyfork.org/.../script.user.js") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = scriptCode,
                        onValueChange = { scriptCode = it },
                        label = { Text("UserScript Code (// ==UserScript== ...)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        maxLines = 10
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (scriptCode.isNotBlank()) {
                            onInstallUserscript(scriptCode, scriptUrl)
                            showUserscriptDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0891B2), contentColor = Color.White)
                ) {
                    Text("Install Script")
                }
            },
            dismissButton = {
                TextButton(onClick = { showUserscriptDialog = false }) {
                    Text("Cancel", color = Color(0xFFA1A1AA))
                }
            }
        )
    }
}

@Composable
private fun FirefoxExtensionCard(
    extension: FirefoxExtensionEntity,
    isActiveOnCurrentTab: Boolean,
    onInstallOrUninstall: () -> Unit,
    onToggleEnabled: () -> Unit,
    onToggleAllowInPrivate: () -> Unit,
    onRunExtension: () -> Unit,
    onConfigureExtension: () -> Unit
) {
    val isManualActionExtension = extension.id == "ff_zen_translator" ||
        extension.id == "ff_ublock_origin" ||
        extension.jsPayload.isNotBlank()
    Surface(
        onClick = {
            if (extension.isInstalled && extension.isEnabled) {
                onRunExtension()
            }
        },
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFF141418),
        border = BorderStroke(
            1.dp,
            if (extension.isInstalled && extension.isEnabled) Color(0xFF52525B) else Color(0xFF27272A)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("firefox_ext_card_${extension.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF222228),
                        border = BorderStroke(1.dp, Color(0xFF3F3F46)),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (extension.id == "ff_ublock_origin") Icons.Default.Shield else Icons.Default.Extension,
                                contentDescription = null,
                                tint = if (extension.id == "ff_ublock_origin" && extension.isEnabled) Color(0xFF34D399) else Color(0xFFF4F4F6),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = extension.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFF4F4F6)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "v${extension.version}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF71717A)
                            )
                        }
                        Text(
                            text = "${extension.author} • ${extension.category}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFA1A1AA)
                        )
                    }
                }

                if (extension.isInstalled) {
                    Switch(
                        checked = extension.isEnabled,
                        onCheckedChange = { onToggleEnabled() },
                        modifier = Modifier.testTag("firefox_ext_switch_${extension.id}")
                    )
                } else {
                    Button(
                        onClick = onInstallOrUninstall,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF4F4F6),
                            contentColor = Color(0xFF000000)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("firefox_ext_install_${extension.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add to Zen", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            Text(
                text = extension.description,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFD4D4D8)
            )

            // Screen 1 Style Badges: Access level pill with dot & Private tabs pill toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val accessLabel = if (extension.permissions.contains("Broad", ignoreCase = true)) "Broad access" else "Moderate access"
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1E1E28),
                        border = BorderStroke(1.dp, Color(0xFF2E2E3C))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (accessLabel == "Broad access") Color(0xFFF59E0B) else Color(0xFF60A5FA))
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = accessLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFD4D4D8),
                                fontSize = 11.sp
                            )
                        }
                    }

                    Surface(
                        onClick = onToggleAllowInPrivate,
                        shape = RoundedCornerShape(12.dp),
                        color = if (extension.allowInPrivate) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color(0xFF1E1E28),
                        border = BorderStroke(1.dp, if (extension.allowInPrivate) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else Color(0xFF2E2E3C))
                    ) {
                        Text(
                            text = "Private tabs",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (extension.allowInPrivate) FontWeight.Bold else FontWeight.Medium,
                            color = if (extension.allowInPrivate) MaterialTheme.colorScheme.primary else Color(0xFFA1A1AA),
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                if (extension.isInstalled && extension.isEnabled && isManualActionExtension) {
                    Button(
                        onClick = onRunExtension,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF4F4F6),
                            contentColor = Color(0xFF000000)
                        ),
                        shape = RoundedCornerShape(7.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .height(28.dp)
                            .testTag("firefox_ext_run_${extension.id}")
                    ) {
                        Text(
                            text = when (extension.id) {
                                "ff_zen_translator" -> "Open Translator"
                                "ff_ublock_origin" -> "uBlock Panel"
                                else -> "Run on Page"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            if (extension.isInstalled) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onToggleAllowInPrivate() }
                            .padding(vertical = 2.dp, horizontal = 4.dp)
                    ) {
                        ShadeGlassIcon(
                            tint = if (extension.allowInPrivate) Color(0xFFF4F4F6) else Color(0xFF71717A),
                            size = 13.dp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (extension.allowInPrivate) "Allowed in Private" else "Private Disabled",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (extension.allowInPrivate) Color(0xFFE4E4E7) else Color(0xFF71717A)
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(
                            onClick = onConfigureExtension,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            modifier = Modifier.testTag("firefox_ext_configure_${extension.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "Configure",
                                modifier = Modifier.size(14.dp),
                                tint = Color(0xFFD4D4D8)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Configure",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFD4D4D8)
                            )
                        }
                        TextButton(
                            onClick = onInstallOrUninstall,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            modifier = Modifier.testTag("firefox_ext_remove_${extension.id}")
                        ) {
                            Text(
                                text = "Remove",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFA1A1AA)
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = "Permissions: ${extension.permissions}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF71717A),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun EssentialGridOptionsSection(
    columnsPerRow: Int,
    maxVisibleRows: Int,
    onUpdateEssentialGrid: (columnsPerRow: Int?, maxVisibleRows: Int?) -> Unit,
    tagPrefix: String
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = "Essentials Per Row",
            style = MaterialTheme.typography.labelLarge,
            color = Color(0xFFF4F4F6)
        )
        Text(
            text = "Number of essential tab icons displayed side-by-side in each row",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFA1A1AA)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(2, 3, 4, 5, 6).forEach { count ->
                FilterChip(
                    selected = columnsPerRow == count,
                    onClick = { onUpdateEssentialGrid(count, null) },
                    label = { Text("$count", maxLines = 1) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("${tagPrefix}_cols_$count")
                )
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = "Max Visible Rows (Scrollable Grid)",
            style = MaterialTheme.typography.labelLarge,
            color = Color(0xFFF4F4F6)
        )
        Text(
            text = "Cap visible rows (e.g., 2 max); extra essentials appear below when scrolling the Essentials area",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFA1A1AA)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                0 to "All",
                1 to "1",
                2 to "2",
                3 to "3",
                4 to "4"
            ).forEach { (rowsLimit, label) ->
                FilterChip(
                    selected = maxVisibleRows == rowsLimit,
                    onClick = { onUpdateEssentialGrid(null, rowsLimit) },
                    label = { Text(label, maxLines = 1) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("${tagPrefix}_rows_$rowsLimit")
                )
            }
        }
    }
}

/**
 * Sheet to Add & Remove Sites from the Sidebar Essentials Space
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EssentialsManagerSheet(
    uiState: ZenBrowserUiState,
    onDismiss: () -> Unit,
    onAddEssentialSite: (title: String, url: String) -> Unit,
    onRemoveEssentialSite: (TabEntity) -> Unit,
    onUpdateEssentialGrid: (columnsPerRow: Int?, maxVisibleRows: Int?) -> Unit = { _, _ -> }
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var siteTitle by remember { mutableStateOf("") }
    var siteUrl by remember { mutableStateOf("") }
    val cfg = uiState.sidebarConfig

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF0E0E12),
        modifier = Modifier.testTag("essentials_manager_sheet")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 36.dp)
        ) {
            item {
                Text(
                    text = "Customize Essentials Space",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Add or remove pinned sites and customize the Essentials grid layout",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFA1A1AA)
                )
            }

            item {
                SectionCard(title = "ESSENTIALS GRID LAYOUT") {
                    EssentialGridOptionsSection(
                        columnsPerRow = cfg.essentialColumnsCount,
                        maxVisibleRows = cfg.essentialMaxVisibleRows,
                        onUpdateEssentialGrid = onUpdateEssentialGrid,
                        tagPrefix = "manager_essential_grid"
                    )
                }
            }

            items(uiState.essentialTabs, key = { it.id }) { tab ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF141418),
                    border = BorderStroke(1.dp, Color(0xFF27272A)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(Color(0xFF1F1F24)),
                            contentAlignment = Alignment.Center
                        ) {
                            ZenTabFaviconIcon(
                                url = tab.url,
                                contentDescription = null,
                                isPrivate = tab.isPrivate,
                                size = 20.dp,
                                tint = Color(0xFFD4D4D8),
                                shape = RoundedCornerShape(5.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tab.title,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = tab.url,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF71717A),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { onRemoveEssentialSite(tab) },
                            modifier = Modifier.testTag("remove_essential_${tab.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Remove from Essentials",
                                tint = Color(0xFFA1A1AA)
                            )
                        }
                    }
                }
            }

            item {
                SectionCard(title = "ADD SITE TO ESSENTIALS") {
                    OutlinedTextField(
                        value = siteTitle,
                        onValueChange = { siteTitle = it },
                        label = { Text("Title (e.g. GitHub)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("essential_title_input")
                    )
                    OutlinedTextField(
                        value = siteUrl,
                        onValueChange = { siteUrl = it },
                        label = { Text("URL (e.g. https://github.com)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("essential_url_input")
                    )
                    Button(
                        onClick = {
                            if (siteUrl.isNotBlank()) {
                                onAddEssentialSite(siteTitle, siteUrl)
                                siteTitle = ""
                                siteUrl = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF4F4F6),
                            contentColor = Color(0xFF000000)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("confirm_add_essential_button")
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add to Essentials")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StartPageCustomizerSheet(
    uiState: ZenBrowserUiState,
    onDismiss: () -> Unit,
    onUpdateStartPage: (
        homeScreenStyle: HomeScreenStyle?,
        zenCustomText: String?,
        zenCustomTextColorHex: Long?,
        zenCustomTextXFraction: Float?,
        zenCustomTextYFraction: Float?,
        gradientId: String?,
        imageUri: String?,
        clearImage: Boolean,
        blurEnabled: Boolean?,
        blurRadius: Float?,
        brightness: Float?,
        showWeather: Boolean?,
        showNews: Boolean?
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val cfg = uiState.sidebarConfig
    val activeGradient = uiState.activeStartPageGradient
    var customTextDraft by remember(cfg.zenCustomText) { mutableStateOf(cfg.zenCustomText) }

    val colorChoices = listOf(
        "Pure White" to 0xFFF4F4F6L,
        "Silver Mist" to 0xFFA1A1AAL,
        "Muted Zinc" to 0xFF71717AL,
        "Warm Amber" to 0xFFFBBF24L,
        "Soft Coral" to 0xFFF87171L,
        "Mint Sage" to 0xFF34D399L,
        "Sky Cyan" to 0xFF38BDF8L,
        "Lavender" to 0xFFC084FCL
    )

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            onUpdateStartPage(null, null, null, null, null, null, uri.toString(), false, null, null, null, null, null)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF0E0E12),
        modifier = Modifier.testTag("start_page_customizer_sheet")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 36.dp)
        ) {
            item {
                Text(
                    text = "Customize Homescreen",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Zen & Normal layouts, custom text, gradients, image blur & live preview",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFA1A1AA)
                )
            }

            item {
                SectionCard(title = "LIVE PREVIEW") {
                    val previewBrush = Brush.verticalGradient(
                        listOf(
                            Color(activeGradient.topHex),
                            Color(activeGradient.midHex),
                            Color(activeGradient.bottomHex)
                        )
                    )
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(155.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(previewBrush)
                            .border(1.dp, Color(0xFF27272A), RoundedCornerShape(10.dp))
                            .testTag("start_page_live_preview"),
                        contentAlignment = Alignment.Center
                    ) {
                        val previewW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                        val previewH = constraints.maxHeight.toFloat().coerceAtLeast(1f)

                        if (!cfg.startPageImageUri.isNullOrBlank()) {
                            val blurMod = if (cfg.startPageBlurEnabled && cfg.startPageBlurRadius > 0f) {
                                Modifier.blur(cfg.startPageBlurRadius.dp)
                            } else {
                                Modifier
                            }
                            AsyncImage(
                                model = Uri.parse(cfg.startPageImageUri),
                                contentDescription = "Wallpaper Preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .then(blurMod)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.38f))
                            )
                        }

                        if (cfg.homeScreenStyle == HomeScreenStyle.ZEN) {
                            if (cfg.zenCustomText.isNotBlank()) {
                                val xOff = ((cfg.zenCustomTextXFraction - 0.5f) * previewW * 0.8f).roundToInt()
                                val yOff = ((cfg.zenCustomTextYFraction - 0.5f) * previewH * 0.8f).roundToInt()
                                Text(
                                    text = cfg.zenCustomText,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color(cfg.zenCustomTextColorHex),
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.offset { IntOffset(xOff, yOff) }
                                )
                            }
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0xFF141417).copy(alpha = 0.85f),
                                    border = BorderStroke(1.dp, Color(0xFF27272A)),
                                    modifier = Modifier
                                        .width(180.dp)
                                        .height(26.dp)
                                ) {}
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    repeat(4) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(RoundedCornerShape(5.dp))
                                                .background(Color(0xFF141417).copy(alpha = 0.85f))
                                                .border(1.dp, Color(0xFF27272A), RoundedCornerShape(5.dp))
                                        )
                                    }
                                }
                            }
                        }

                        // Live Brightness Preview Overlay
                        val previewDarkness = (1f - cfg.startPageBrightness.coerceIn(0.15f, 1f)).coerceIn(0f, 0.85f)
                        if (previewDarkness > 0.01f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = previewDarkness))
                            )
                        }
                    }
                }
            }

            item {
                SectionCard(title = "HOMESCREEN MODE (ZEN OR NORMAL)") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HomeScreenStyle.entries.forEach { style ->
                            val selected = cfg.homeScreenStyle == style
                            Surface(
                                onClick = {
                                    onUpdateStartPage(style, null, null, null, null, null, null, false, null, null, null, null, null)
                                },
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) Color(0xFF27272A) else Color(0xFF141417),
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) Color(0xFFF4F4F6) else Color(0xFF27272A)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("homescreen_style_${style.name.lowercase()}")
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = style.label,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color(0xFFF4F4F6),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = style.description,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFA1A1AA)
                                    )
                                }
                            }
                        }
                    }

                    if (cfg.homeScreenStyle == HomeScreenStyle.ZEN) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = customTextDraft,
                            onValueChange = {
                                customTextDraft = it
                                onUpdateStartPage(null, it, null, null, null, null, null, false, null, null, null, null, null)
                            },
                            label = { Text("Custom Homepage Text (Leave blank for pure empty Zen)") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("zen_custom_text_input")
                        )

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Text Color",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFA1A1AA)
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            colorChoices.forEach { (label, hex) ->
                                val isColorSelected = cfg.zenCustomTextColorHex == hex
                                Surface(
                                    onClick = {
                                        onUpdateStartPage(null, null, hex, null, null, null, null, false, null, null, null, null, null)
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFF141417),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isColorSelected) Color(0xFFF4F4F6) else Color(0xFF27272A)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(Color(hex))
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFE4E4E7)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Horizontal Position (or drag text directly on homepage): ${(cfg.zenCustomTextXFraction * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFA1A1AA)
                        )
                        Slider(
                            value = cfg.zenCustomTextXFraction,
                            onValueChange = {
                                onUpdateStartPage(null, null, null, it, null, null, null, false, null, null, null, null, null)
                            },
                            valueRange = 0.05f..0.95f
                        )

                        Text(
                            text = "Vertical Position: ${(cfg.zenCustomTextYFraction * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFA1A1AA)
                        )
                        Slider(
                            value = cfg.zenCustomTextYFraction,
                            onValueChange = {
                                onUpdateStartPage(null, null, null, null, it, null, null, false, null, null, null, null, null)
                            },
                            valueRange = 0.05f..0.92f
                        )
                    } else {
                        Spacer(modifier = Modifier.height(10.dp))
                        SettingSwitchRow(
                            title = "Show Weather on Start Page",
                            subtitle = "Uses approximate location only to show current weather",
                            checked = cfg.showHomeScreenWeather,
                            onCheckedChange = { onUpdateStartPage(null, null, null, null, null, null, null, false, null, null, null, it, null) },
                            testTag = "toggle_home_screen_weather_customizer"
                        )
                        SettingSwitchRow(
                            title = "Show News on Start Page",
                            subtitle = "Uses approximate location only to show local news",
                            checked = cfg.showHomeScreenNews,
                            onCheckedChange = { onUpdateStartPage(null, null, null, null, null, null, null, false, null, null, null, null, it) },
                            testTag = "toggle_home_screen_news_customizer"
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tip: Long-press any shortcut on the Normal start page to edit or remove it, or tap '+' to add a new shortcut.",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF71717A)
                        )
                    }
                }
            }

            item {
                SectionCard(title = "COLORFUL GRADIENTS") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StartPageGradientPreset.entries.filter { it.isColorful }.forEach { preset ->
                            val isSelected = cfg.startPageGradientId == preset.id
                            Surface(
                                onClick = {
                                    onUpdateStartPage(null, null, null, null, null, preset.id, null, false, null, null, null, null, null)
                                },
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFF141418),
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) Color(0xFFF4F4F6) else Color(0xFF27272A)
                                ),
                                modifier = Modifier.testTag("start_gradient_${preset.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(Color(preset.topHex), Color(preset.midHex), Color(preset.bottomHex))
                                                )
                                            )
                                            .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = preset.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isSelected) Color(0xFFF4F4F6) else Color(0xFFD4D4D8)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                SectionCard(title = "DARK & MINIMAL GRADIENTS") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StartPageGradientPreset.entries.filter { !it.isColorful }.forEach { preset ->
                            val isSelected = cfg.startPageGradientId == preset.id
                            Surface(
                                onClick = {
                                    onUpdateStartPage(null, null, null, null, null, preset.id, null, false, null, null, null, null, null)
                                },
                                shape = RoundedCornerShape(8.dp),
                                color = Color(preset.topHex),
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) Color(0xFFF4F4F6) else Color(0xFF27272A)
                                ),
                                modifier = Modifier.testTag("start_gradient_${preset.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(Color(preset.topHex), Color(preset.bottomHex))
                                                )
                                            )
                                            .border(1.dp, Color(0xFF52525B), CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = preset.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isSelected) Color(0xFFF4F4F6) else Color(0xFFA1A1AA)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                SectionCard(title = "BACKGROUND IMAGE, BLUR & BRIGHTNESS") {
                    Text(
                        text = "Home Screen Brightness: ${(cfg.startPageBrightness * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFF4F4F6)
                    )
                    Slider(
                        value = cfg.startPageBrightness,
                        onValueChange = {
                            onUpdateStartPage(null, null, null, null, null, null, null, false, null, null, it, null, null)
                        },
                        valueRange = 0.15f..1f,
                        modifier = Modifier.testTag("start_page_brightness_slider")
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFF4F4F6),
                                contentColor = Color(0xFF000000)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pick_start_page_image_button")
                        ) {
                            Icon(imageVector = Icons.Default.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Choose Image")
                        }

                        if (!cfg.startPageImageUri.isNullOrBlank()) {
                            OutlinedButton(
                                onClick = {
                                    onUpdateStartPage(null, null, null, null, null, null, null, true, null, null, null, null, null)
                                },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.testTag("remove_start_page_image_button")
                            ) {
                                Text("Remove")
                            }
                        }
                    }

                    SettingSwitchRow(
                        title = "Blur Background Image",
                        subtitle = "Apply Gaussian blur over the start page image",
                        checked = cfg.startPageBlurEnabled,
                        onCheckedChange = {
                            onUpdateStartPage(null, null, null, null, null, null, null, false, it, null, null, null, null)
                        },
                        testTag = "toggle_start_page_blur"
                    )

                    if (cfg.startPageBlurEnabled) {
                        Text(
                            text = "Blur Intensity: ${cfg.startPageBlurRadius.roundToInt()} dp",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Slider(
                            value = cfg.startPageBlurRadius,
                            onValueChange = {
                                onUpdateStartPage(null, null, null, null, null, null, null, false, null, it, null, null, null)
                            },
                            valueRange = 0f..36f
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SearchEngineSettingsSheet(
    uiState: ZenBrowserUiState,
    onDismiss: () -> Unit,
    onSelectNormalEngine: (String) -> Unit,
    onSelectPrivateEngine: (String) -> Unit,
    onAddCustomEngine: (name: String, urlTemplate: String) -> Unit,
    onDeleteCustomEngine: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val priv = uiState.privacyConfig
    var customName by remember { mutableStateOf("") }
    var customUrl by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF0E0E12),
        modifier = Modifier.testTag("search_engine_settings_sheet")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 36.dp)
        ) {
            item {
                Text(
                    text = "Search Engines",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Choose default search engines for Normal and Private tabs or add your own",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFA1A1AA)
                )
            }

            item {
                SectionCard(title = "NORMAL BROWSING SEARCH ENGINE") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SearchEngine.entries.forEach { engine ->
                            FilterChip(
                                selected = priv.normalSearchEngineId == engine.id,
                                onClick = { onSelectNormalEngine(engine.id) },
                                leadingIcon = {
                                    SearchEngineIcon(
                                        engineId = engine.id,
                                        engineLabel = engine.label,
                                        size = 18.dp
                                    )
                                },
                                label = { Text(engine.label) },
                                modifier = Modifier.testTag("normal_engine_${engine.id}")
                            )
                        }
                        uiState.customSearchEngines.forEach { custom ->
                            FilterChip(
                                selected = priv.normalSearchEngineId == custom.id,
                                onClick = { onSelectNormalEngine(custom.id) },
                                leadingIcon = {
                                    SearchEngineIcon(
                                        engineId = custom.id,
                                        engineLabel = custom.name,
                                        customSearchUrlTemplate = custom.searchUrlTemplate,
                                        size = 18.dp
                                    )
                                },
                                label = { Text(custom.name) }
                            )
                        }
                    }
                }
            }

            item {
                SectionCard(title = "PRIVATE BROWSING SEARCH ENGINE") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SearchEngine.entries.forEach { engine ->
                            FilterChip(
                                selected = priv.privateSearchEngineId == engine.id,
                                onClick = { onSelectPrivateEngine(engine.id) },
                                leadingIcon = {
                                    SearchEngineIcon(
                                        engineId = engine.id,
                                        engineLabel = engine.label,
                                        size = 18.dp
                                    )
                                },
                                label = { Text(engine.label) },
                                modifier = Modifier.testTag("private_engine_${engine.id}")
                            )
                        }
                        uiState.customSearchEngines.forEach { custom ->
                            FilterChip(
                                selected = priv.privateSearchEngineId == custom.id,
                                onClick = { onSelectPrivateEngine(custom.id) },
                                leadingIcon = {
                                    SearchEngineIcon(
                                        engineId = custom.id,
                                        engineLabel = custom.name,
                                        customSearchUrlTemplate = custom.searchUrlTemplate,
                                        size = 18.dp
                                    )
                                },
                                label = { Text(custom.name) }
                            )
                        }
                    }
                }
            }

            item {
                SectionCard(title = "ADD CUSTOM SEARCH ENGINE") {
                    OutlinedTextField(
                        value = customName,
                        onValueChange = { customName = it },
                        label = { Text("Engine Name (e.g. Kagi, SearXNG)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_engine_name_input")
                    )
                    OutlinedTextField(
                        value = customUrl,
                        onValueChange = { customUrl = it },
                        label = { Text("Search URL with %s (e.g. https://kagi.com/search?q=%s)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_engine_url_input")
                    )
                    Button(
                        onClick = {
                            if (customUrl.isNotBlank()) {
                                onAddCustomEngine(customName, customUrl)
                                customName = ""
                                customUrl = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF4F4F6),
                            contentColor = Color(0xFF000000)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_custom_engine_button")
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Search Engine")
                    }

                    uiState.customSearchEngines.forEach { custom ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = custom.name, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    text = custom.searchUrlTemplate,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF71717A),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(onClick = { onDeleteCustomEngine(custom.id) }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete Engine",
                                    tint = Color(0xFF71717A)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyShieldSheet(
    uiState: ZenBrowserUiState,
    onDismiss: () -> Unit,
    onOpenSearchSettings: () -> Unit,
    onOpenPasswordManager: () -> Unit = {},
    onUpdatePrivacy: (
        blockTrackers: Boolean?,
        httpsEverywhere: Boolean?,
        stripParams: Boolean?,
        fingerprintProtection: Boolean?,
        blockCookies: Boolean?
    ) -> Unit,
    onUpdateAdBlockerLevel: (com.example.data.AdBlockerLevel) -> Unit = {},
    onUpdateHistoryDeletionInterval: (HistoryDeletionInterval) -> Unit = {},
    onClearSession: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val priv = uiState.privacyConfig

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF0E0E12),
        modifier = Modifier.testTag("privacy_shield_sheet")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 36.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = Color(0xFFF4F4F6),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Enhanced Tracking & Ad Protection",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Level: ${priv.adBlockerLevel.label} • ${if (priv.blockTrackersAndAds) "Protection active" else "Standard mode"}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFA1A1AA)
                        )
                    }
                }
            }

            item {
                SectionCard(title = "INBUILT AD BLOCKER LEVEL") {
                    Text(
                        text = "Choose ad blocking aggressiveness level",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFA1A1AA)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        com.example.data.AdBlockerLevel.entries.forEach { level ->
                            val selected = priv.adBlockerLevel == level
                            Surface(
                                onClick = { onUpdateAdBlockerLevel(level) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) Color(0xFF27272A) else Color(0xFF141417),
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) Color(0xFF8AB4F8) else Color(0xFF27272A)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ad_blocker_level_${level.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = level.label,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFFF4F4F6)
                                        )
                                        Text(
                                            text = level.description,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFA1A1AA)
                                        )
                                    }
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color(0xFF8AB4F8),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                SectionCard(title = "PROTECTION SETTINGS") {
                    Surface(
                        onClick = onOpenPasswordManager,
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF18181C),
                        border = BorderStroke(1.dp, Color(0xFF27272A)),
                        modifier = Modifier.fillMaxWidth().testTag("button_saved_passwords")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Saved Logins & Password Saver",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFF4F4F6)
                                )
                                Text(
                                    text = "${uiState.savedPasswords.size} saved accounts • AutoFill enabled",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFA1A1AA)
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.Key,
                                contentDescription = null,
                                tint = Color(0xFF8AB4F8),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    SettingSwitchRow(
                        title = "Block Trackers & Third-Party Ads",
                        subtitle = "Blocks known analytics, ad scripts, and social trackers",
                        checked = priv.blockTrackersAndAds,
                        onCheckedChange = { onUpdatePrivacy(it, null, null, null, null) },
                        testTag = "switch_block_trackers"
                    )
                    SettingSwitchRow(
                        title = "Strip Tracking Parameters",
                        subtitle = "Removes utm_*, fbclid, and gclid from URLs",
                        checked = priv.stripTrackingParams,
                        onCheckedChange = { onUpdatePrivacy(null, null, it, null, null) },
                        testTag = "switch_strip_params"
                    )
                    SettingSwitchRow(
                        title = "HTTPS-Only Mode",
                        subtitle = "Upgrades connections to HTTPS automatically",
                        checked = priv.httpsEverywhere,
                        onCheckedChange = { onUpdatePrivacy(null, it, null, null, null) },
                        testTag = "switch_https_only"
                    )
                    SettingSwitchRow(
                        title = "Fingerprinting Protection",
                        subtitle = "Sends Global Privacy Control & limits hardware queries",
                        checked = priv.fingerprintProtection,
                        onCheckedChange = { onUpdatePrivacy(null, null, null, it, null) },
                        testTag = "switch_fingerprint"
                    )
                    SettingSwitchRow(
                        title = "Block Third-Party Cookies",
                        subtitle = "Prevents cross-site tracking cookies",
                        checked = priv.blockThirdPartyCookies,
                        onCheckedChange = { onUpdatePrivacy(null, null, null, null, it) },
                        testTag = "switch_third_party_cookies"
                    )
                }
            }

            item {
                SectionCard(title = "AUTOMATIC HISTORY DELETION") {
                    Text(
                        text = "Auto-Delete Browsing History at Intervals",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFA1A1AA)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        HistoryDeletionInterval.entries.forEach { interval ->
                            val isSelected = priv.historyDeletionInterval == interval
                            Surface(
                                onClick = { onUpdateHistoryDeletionInterval(interval) },
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) Color(0xFF27272A) else Color(0xFF141418),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) Color(0xFFF4F4F6) else Color(0xFF27272A)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("privacy_history_interval_${interval.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = interval.label,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isSelected) Color(0xFFF4F4F6) else Color(0xFFA1A1AA),
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                    )
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color(0xFF8AB4F8),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = onOpenSearchSettings,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Configure Normal & Private Search Engines")
                }
            }

            if (uiState.recentBlockedEvents.isNotEmpty()) {
                item {
                    SectionCard(title = "BLOCKED IN THIS SESSION") {
                        uiState.recentBlockedEvents.take(6).forEach { event ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = event.domain,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFE4E4E7)
                                )
                                Text(
                                    text = event.category,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF71717A)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        onClearSession()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF27272A),
                        contentColor = Color(0xFFF4F4F6)
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("burn_session_button")
                ) {
                    Icon(imageVector = Icons.Default.DeleteSweep, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Clear Tabs & Browsing Data")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZenModsStoreSheet(
    uiState: ZenBrowserUiState,
    onDismiss: () -> Unit,
    onToggleMod: (ZenModEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF0E0E12),
        modifier = Modifier.testTag("zen_mods_sheet")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 36.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = null,
                        tint = Color(0xFFF4F4F6),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Zen Mods",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Stylesheets and UI adjustments",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFA1A1AA)
                        )
                    }
                }
            }

            items(uiState.zenMods, key = { it.id }) { mod ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF141418),
                    border = BorderStroke(
                        1.dp,
                        if (mod.isEnabled) Color(0xFF52525B) else Color(0xFF27272A)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("zen_mod_card_${mod.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = mod.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = mod.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFA1A1AA)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Switch(
                            checked = mod.isEnabled,
                            onCheckedChange = { onToggleMod(mod) },
                            modifier = Modifier.testTag("zen_mod_switch_${mod.id}")
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkspaceManagerSheet(
    uiState: ZenBrowserUiState,
    onDismiss: () -> Unit,
    onSelectWorkspace: (String) -> Unit,
    onCreateWorkspace: (name: String, iconKey: String, accentId: String, isPrivate: Boolean) -> Unit,
    onDeleteWorkspace: (String) -> Unit,
    onToggleContainerIsolation: (WorkspaceEntity, Boolean) -> Unit = { _, _ -> }
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var newName by remember { mutableStateOf("") }
    var selectedIcon by remember { mutableStateOf("spa") }
    var isPrivateWorkspace by remember { mutableStateOf(false) }
    val iconKeys = listOf("spa", "code", "science", "palette", "grid")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF0E0E12),
        modifier = Modifier.testTag("workspace_manager_sheet")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 36.dp)
        ) {
            item {
                Text(
                    text = "Workspaces & Containers",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }

            items(uiState.workspaces, key = { it.id }) { ws ->
                val isSelected = ws.id == uiState.activeWorkspaceId
                Surface(
                    onClick = {
                        onSelectWorkspace(ws.id)
                        onDismiss()
                    },
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) Color(0xFF27272A) else Color(0xFF141418),
                    border = BorderStroke(1.dp, if (isSelected) Color(0xFF52525B) else Color(0xFF27272A)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (ws.isPrivate) {
                                    ShadeGlassIcon(tint = Color(0xFFF4F4F6), size = 18.dp)
                                } else {
                                    Icon(
                                        imageVector = workspaceIconForKey(ws.iconKey),
                                        contentDescription = null,
                                        tint = Color(0xFFF4F4F6),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = ws.name,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            if (uiState.workspaces.size > 1) {
                                IconButton(onClick = { onDeleteWorkspace(ws.id) }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete",
                                        tint = Color(0xFF71717A)
                                    )
                                }
                            }
                        }
                        if (!ws.isPrivate) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (ws.isContainerIsolated) "Isolated Cookie Container" else "Shared Browser Cookies",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (ws.isContainerIsolated) Color(0xFF34D399) else Color(0xFFA1A1AA)
                                    )
                                    Text(
                                        text = if (ws.isContainerIsolated) "Separate logins & storage from other spaces" else "Shares cookies with default browser profile",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF71717A)
                                    )
                                }
                                Switch(
                                    checked = ws.isContainerIsolated,
                                    onCheckedChange = { checked -> onToggleContainerIsolation(ws, checked) },
                                    modifier = Modifier.testTag("workspace_container_switch_${ws.id}")
                                )
                            }
                        }
                    }
                }
            }

            item {
                SectionCard(title = "NEW WORKSPACE") {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("Name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("new_workspace_name_input")
                    )
                    SettingSwitchRow(
                        title = "Private Workspace",
                        subtitle = "Uses shade glass icon and closes on app exit if enabled",
                        checked = isPrivateWorkspace,
                        onCheckedChange = { isPrivateWorkspace = it },
                        testTag = "toggle_new_private_workspace"
                    )
                    if (!isPrivateWorkspace) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            iconKeys.forEach { key ->
                                Surface(
                                    onClick = { selectedIcon = key },
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (selectedIcon == key) Color(0xFF2E2E32) else Color(0xFF141417),
                                    border = BorderStroke(
                                        1.dp,
                                        if (selectedIcon == key) Color(0xFFF4F4F6) else Color(0xFF27272A)
                                    ),
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = workspaceIconForKey(key),
                                            contentDescription = key,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            onCreateWorkspace(
                                newName,
                                selectedIcon,
                                ZenAccentTheme.MONO_CARBON.id,
                                isPrivateWorkspace
                            )
                            newName = ""
                            isPrivateWorkspace = false
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF4F4F6),
                            contentColor = Color(0xFF000000)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("confirm_create_workspace_button")
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Create Workspace")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SplitTabPickerSheet(
    uiState: ZenBrowserUiState,
    onDismiss: () -> Unit,
    onPickTabForSplit: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState()
    val candidates = uiState.allTabs.filter { it.id != uiState.activeTabId }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF0E0E12),
        modifier = Modifier.testTag("split_tab_picker_sheet")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            item {
                Text(
                    text = "Split View Tab",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }

            items(candidates, key = { it.id }) { tab ->
                Surface(
                    onClick = { onPickTabForSplit(tab.id) },
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF141418),
                    border = BorderStroke(1.dp, Color(0xFF27272A)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tab.title,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = ZenPrivacyEngine.extractHostDisplay(tab.url),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF71717A)
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.Splitscreen,
                            contentDescription = "Split",
                            tint = Color(0xFFD4D4D8)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF141418),
        border = BorderStroke(1.dp, Color(0xFF222226)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = sentenceCaseTitle(title),
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFF9A9AA3),
                fontWeight = FontWeight.SemiBold
            )
            content()
        }
    }
}

private val titleAcronyms = mapOf("ai" to "AI", "url" to "URL", "pip" to "PiP", "ui" to "UI", "dns" to "DNS", "vpn" to "VPN", "https" to "HTTPS", "adm" to "ADM", "css" to "CSS", "api" to "API")

/** "FAKE GOOGLE SEARCH & AI OVERVIEW" -> "Fake google search & AI overview" (already-mixed-case titles are left alone). */
private fun sentenceCaseTitle(raw: String): String {
    if (raw != raw.uppercase()) return raw
    val words = raw.lowercase().split(" ").map { titleAcronyms[it] ?: it }
    return words.joinToString(" ").replaceFirstChar { it.uppercase() }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = Color(0xFFF4F4F6)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF9A9AA3)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

/**
 * Zen Library Studio Sheet for Bookmarks, History, and Downloads
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZenLibrarySheet(
    uiState: ZenBrowserUiState,
    onDismiss: () -> Unit,
    onNavigateUrl: (String) -> Unit,
    onOpenInNewTab: (String) -> Unit = onNavigateUrl,
    onToggleBookmark: (TabEntity) -> Unit,
    onDeleteHistoryEntry: (String) -> Unit,
    onClearRecentHistory: (Int) -> Unit = {},
    onClearAllHistory: () -> Unit,
    onDeleteDownloadItem: (String) -> Unit,
    onPauseDownload: (String) -> Unit = {},
    onResumeDownload: (String) -> Unit = {},
    onCancelDownload: (String) -> Unit = {},
    onClearAllDownloads: () -> Unit,
    onDeleteOfflinePage: (String) -> Unit = {},
    onClearAllOfflinePages: () -> Unit = {},
    onOpenOfflinePage: (OfflinePageEntity) -> Unit = {},
    onSaveCurrentPageOffline: () -> Unit = {},
    onOpenPasswords: () -> Unit = {},
    onUpdateDownloadLocation: (uri: String?, label: String) -> Unit = { _, _ -> },
    onOpenImportBrowserData: () -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var isSearchActive by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val libContext = LocalContext.current
    val libFolderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { treeUri ->
        if (treeUri != null) {
            runCatching {
                libContext.contentResolver.takePersistableUriPermission(
                    treeUri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            }
            val label = com.example.downloads.ZenDownloader.deriveFolderLabelFromTreeUri(libContext, treeUri)
            onUpdateDownloadLocation(treeUri.toString(), label)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF101014),
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.FolderSpecial,
                        contentDescription = null,
                        tint = Color(0xFFF4F4F6),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Zen Library",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFFF4F4F6),
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenPasswords,
                        modifier = Modifier.testTag("library_passwords_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Key,
                            contentDescription = "Saved Passwords",
                            tint = Color(0xFF34D399)
                        )
                    }

                    IconButton(
                        onClick = {
                            isSearchActive = !isSearchActive
                            if (!isSearchActive) searchQuery = ""
                        },
                        modifier = Modifier.testTag("library_search_toggle_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search Library",
                            tint = if (isSearchActive) Color(0xFF8AB4F8) else Color(0xFFA1A1AA)
                        )
                    }

                    TextButton(
                        onClick = onOpenImportBrowserData,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("library_import_browser_data_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = "Import from another browser",
                            tint = Color(0xFF60A5FA),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Import", color = Color(0xFF60A5FA), fontSize = 12.sp)
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("library_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Library",
                            tint = Color(0xFFA1A1AA)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Expandable Search Bar for Bookmarks, History, Downloads, and Offline Pages
            AnimatedVisibility(visible = isSearchActive) {
                Column(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("library_search_input"),
                        placeholder = {
                            Text(
                                text = when (selectedTab) {
                                    0 -> "Search bookmarks..."
                                    1 -> "Search browsing history..."
                                    2 -> "Search downloads..."
                                    else -> "Search offline pages..."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF71717A)
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = Color(0xFF8AB4F8),
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear search",
                                        tint = Color(0xFFA1A1AA),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF8AB4F8),
                            unfocusedBorderColor = Color(0xFF272730),
                            focusedContainerColor = Color(0xFF141418),
                            unfocusedContainerColor = Color(0xFF141418),
                            focusedTextColor = Color(0xFFF4F4F6),
                            unfocusedTextColor = Color(0xFFF4F4F6)
                        )
                    )
                }
            }

            // Navigation tabs: Bookmarks (0), History (1), Downloads (2), Offline (3)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF18181E))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    Triple(0, "Bookmarks", Icons.Default.Bookmark),
                    Triple(1, "History", Icons.Default.History),
                    Triple(2, "Downloads", Icons.Default.Download),
                    Triple(3, "Offline", Icons.Default.CloudOff)
                ).forEach { (idx, label, icon) ->
                    val isSelected = selectedTab == idx
                    Surface(
                        onClick = { selectedTab = idx },
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) Color(0xFF272730) else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                            .testTag("library_tab_${label.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (isSelected) Color(0xFFF4F4F6) else Color(0xFF71717A),
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isSelected) Color(0xFFF4F4F6) else Color(0xFF71717A)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            when (selectedTab) {
                0 -> {
                    // Bookmarks View
                    val rawBookmarks = uiState.bookmarkedTabs
                    val bookmarks = remember(rawBookmarks, searchQuery) {
                        if (searchQuery.isBlank()) rawBookmarks
                        else rawBookmarks.filter {
                            it.title.contains(searchQuery, ignoreCase = true) || it.url.contains(searchQuery, ignoreCase = true)
                        }
                    }

                    if (bookmarks.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.BookmarkBorder,
                                    contentDescription = null,
                                    tint = Color(0xFF52525B),
                                    modifier = Modifier.size(40.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (searchQuery.isNotBlank()) "No Matching Bookmarks" else "No Bookmarks Yet",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color(0xFFA1A1AA)
                                )
                                Text(
                                    text = if (searchQuery.isNotBlank()) "Try a different search term" else "Swipe or long-press any tab in the side panel to bookmark it.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF71717A)
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(380.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(bookmarks, key = { it.id }) { tab ->
                                Surface(
                                    onClick = {
                                        onNavigateUrl(tab.url)
                                        onDismiss()
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFF18181E),
                                    border = BorderStroke(1.dp, Color(0xFF272730)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("bookmark_item_${tab.id}")
                                 ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Bookmark,
                                            contentDescription = null,
                                            tint = Color(0xFFF4F4F6),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = tab.title.ifBlank { ZenPrivacyEngine.extractHostDisplay(tab.url) },
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Medium,
                                                color = Color(0xFFF4F4F6),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = tab.url,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFFA1A1AA),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        IconButton(
                                            onClick = { onToggleBookmark(tab) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Remove Bookmark",
                                                tint = Color(0xFF71717A),
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // History View with dedicated Recent section for the last 10 visited websites
                    val rawHistory = uiState.historyEntries
                    var showClearRecentConfirmDialog by remember { mutableStateOf(false) }

                    val recentSites = remember(rawHistory) {
                        rawHistory
                            .filter { !it.url.startsWith("zen://") && it.url.isNotBlank() && it.url != "about:blank" }
                            .distinctBy { it.url }
                            .take(10)
                    }

                    val history = remember(rawHistory, searchQuery) {
                        if (searchQuery.isBlank()) rawHistory
                        else rawHistory.filter {
                            it.title.contains(searchQuery, ignoreCase = true) || it.url.contains(searchQuery, ignoreCase = true)
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        // 1. RECENT SECTION: Displays list of the last 10 visited websites for quick re-access, with a clear button for privacy
                        if (searchQuery.isBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF141418),
                                border = BorderStroke(1.dp, Color(0xFF272730)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("history_recent_section")
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.History,
                                                contentDescription = null,
                                                tint = Color(0xFF8AB4F8),
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = "Recent",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFF4F4F6)
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = Color(0xFF27272A)
                                            ) {
                                                Text(
                                                    text = "${recentSites.size}/10",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = Color(0xFF93C5FD),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }

                                        if (recentSites.isNotEmpty()) {
                                            OutlinedButton(
                                                onClick = { showClearRecentConfirmDialog = true },
                                                shape = RoundedCornerShape(6.dp),
                                                border = BorderStroke(1.dp, Color(0xFF7F1D1D)),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                modifier = Modifier
                                                    .height(28.dp)
                                                    .testTag("clear_recent_privacy_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.DeleteSweep,
                                                    contentDescription = null,
                                                    tint = Color(0xFFF87171),
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "Clear Recent",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color(0xFFF87171),
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                        }
                                    }

                                    if (recentSites.isNotEmpty()) {
                                        LazyRow(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            items(recentSites, key = { "recent_${it.id}" }) { item ->
                                                Surface(
                                                    onClick = {
                                                        if (uiState.sidebarConfig.openHistoryInNewTab || uiState.sidebarConfig.openInNewTab) {
                                                            onOpenInNewTab(item.url)
                                                        } else {
                                                            onNavigateUrl(item.url)
                                                        }
                                                        onDismiss()
                                                    },
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = Color(0xFF1E1E26),
                                                    border = BorderStroke(1.dp, Color(0xFF2E2E3A)),
                                                    modifier = Modifier
                                                        .width(160.dp)
                                                        .testTag("recent_item_${item.id}")
                                                ) {
                                                    Column(
                                                        modifier = Modifier.padding(8.dp),
                                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.Language,
                                                                contentDescription = null,
                                                                tint = Color(0xFF93C5FD),
                                                                modifier = Modifier.size(14.dp)
                                                            )
                                                            IconButton(
                                                                onClick = { onDeleteHistoryEntry(item.id) },
                                                                modifier = Modifier
                                                                    .size(20.dp)
                                                                    .testTag("delete_recent_${item.id}")
                                                            ) {
                                                                Icon(
                                                                    imageVector = Icons.Default.Close,
                                                                    contentDescription = "Remove from Recent",
                                                                    tint = Color(0xFF71717A),
                                                                    modifier = Modifier.size(12.dp)
                                                                )
                                                            }
                                                        }
                                                        Text(
                                                            text = item.title.ifBlank { ZenPrivacyEngine.extractHostDisplay(item.url) },
                                                            style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = Color(0xFFF4F4F6),
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            text = ZenPrivacyEngine.extractHostDisplay(item.url),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = Color(0xFFA1A1AA),
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    } else {
                                        Text(
                                            text = "No recent websites visited yet",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFF71717A)
                                        )
                                    }
                                }
                            }
                        }

                        if (showClearRecentConfirmDialog) {
                            AlertDialog(
                                onDismissRequest = { showClearRecentConfirmDialog = false },
                                title = {
                                    Text(
                                        text = "Erase Browsing History",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color(0xFFF4F4F6)
                                    )
                                },
                                text = {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = "Choose what you want to erase:",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFFA1A1AA)
                                        )
                                        Surface(
                                            onClick = {
                                                showClearRecentConfirmDialog = false
                                                onClearRecentHistory(1)
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            color = Color(0xFF23232A),
                                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("library_erase_recent_hour")
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                                contentAlignment = Alignment.CenterStart
                                            ) {
                                                Text(
                                                    text = "Erase recent history (Last hour)",
                                                    color = Color.White,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                        }
                                        Surface(
                                            onClick = {
                                                showClearRecentConfirmDialog = false
                                                onClearRecentHistory(24)
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            color = Color(0xFF23232A),
                                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("library_erase_recent_24h")
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                                contentAlignment = Alignment.CenterStart
                                            ) {
                                                Text(
                                                    text = "Erase recent history (Last 24 hours)",
                                                    color = Color.White,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                        }
                                        Surface(
                                            onClick = {
                                                showClearRecentConfirmDialog = false
                                                onClearAllHistory()
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            color = Color(0xFF331B1E),
                                            border = BorderStroke(1.dp, Color(0xFFF87171).copy(alpha = 0.45f)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("confirm_clear_recent_button")
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                                contentAlignment = Alignment.CenterStart
                                            ) {
                                                Text(
                                                    text = "Erase everything",
                                                    color = Color(0xFFF87171),
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                },
                                confirmButton = {},
                                dismissButton = {
                                    TextButton(onClick = { showClearRecentConfirmDialog = false }) {
                                        Text("Cancel", color = Color(0xFFA1A1AA))
                                    }
                                },
                                containerColor = Color(0xFF18181D)
                            )
                        }

                        // 2. ALL BROWSING HISTORY HEADER
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (searchQuery.isBlank()) "All Browsing History (${history.size})" else "Search Results (${history.size})",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFA1A1AA)
                            )
                            if (history.isNotEmpty()) {
                                OutlinedButton(
                                    onClick = { showClearRecentConfirmDialog = true },
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, Color(0xFF3F3F46)),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.height(26.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteSweep,
                                        contentDescription = null,
                                        tint = Color(0xFFA1A1AA),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Clear All",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFA1A1AA)
                                    )
                                }
                            }
                        }

                        if (history.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.History,
                                        contentDescription = null,
                                        tint = Color(0xFF52525B),
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = if (searchQuery.isNotBlank()) "No Matching History" else "No Browsing History",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color(0xFFA1A1AA)
                                    )
                                    Text(
                                        text = if (searchQuery.isNotBlank()) "Try a different search term" else "Visited pages in standard workspaces will appear here.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF71717A)
                                    )
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(350.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(history, key = { it.id }) { item ->
                                    Surface(
                                        onClick = {
                                            if (uiState.sidebarConfig.openHistoryInNewTab || uiState.sidebarConfig.openInNewTab) {
                                                onOpenInNewTab(item.url)
                                            } else {
                                                onNavigateUrl(item.url)
                                            }
                                            onDismiss()
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFF18181E),
                                        border = BorderStroke(1.dp, Color(0xFF272730)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("history_item_${item.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.History,
                                                contentDescription = null,
                                                tint = Color(0xFF71717A),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = item.title.ifBlank { ZenPrivacyEngine.extractHostDisplay(item.url) },
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Medium,
                                                    color = Color(0xFFF4F4F6),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = item.url,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color(0xFFA1A1AA),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    onOpenInNewTab(item.url)
                                                    onDismiss()
                                                },
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .testTag("history_open_new_tab_${item.id}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                                    contentDescription = "Open in New Tab",
                                                    tint = Color(0xFF818CF8),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(4.dp))
                                            IconButton(
                                                onClick = { onDeleteHistoryEntry(item.id) },
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = "Remove History",
                                                    tint = Color(0xFF71717A),
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    // Downloads View
                    val rawDownloads = uiState.downloadItems
                    val downloads = remember(rawDownloads, searchQuery) {
                        if (searchQuery.isBlank()) rawDownloads
                        else rawDownloads.filter {
                            it.fileName.contains(searchQuery, ignoreCase = true) || it.url.contains(searchQuery, ignoreCase = true)
                        }
                    }

                    Column {
                        Surface(
                            onClick = { runCatching { libFolderLauncher.launch(null) } },
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF18181E),
                            border = BorderStroke(1.dp, Color(0xFF272730)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                                .testTag("library_download_location_row")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FolderSpecial,
                                    contentDescription = "Download Folder",
                                    tint = Color(0xFF60A5FA),
                                    modifier = Modifier.size(18.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Download Location",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFA1A1AA)
                                    )
                                    Text(
                                        text = uiState.sidebarConfig.customDownloadLocationLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFFF4F4F6),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "Change",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF60A5FA)
                                )
                            }
                        }

                        if (rawDownloads.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp),
                                horizontalArrangement = Arrangement.End
                            ) {
                                OutlinedButton(
                                    onClick = onClearAllDownloads,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, Color(0xFF3F3F46)),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteSweep,
                                        contentDescription = null,
                                        tint = Color(0xFFA1A1AA),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Clear Downloads",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFA1A1AA)
                                    )
                                }
                            }
                        }

                        if (downloads.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.Download,
                                        contentDescription = null,
                                        tint = Color(0xFF52525B),
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = if (searchQuery.isNotBlank()) "No Matching Downloads" else "No Downloads",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color(0xFFA1A1AA)
                                    )
                                    Text(
                                        text = if (searchQuery.isNotBlank()) "Try a different search term" else "Files and extensions downloaded in Zen will appear here.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF71717A)
                                    )
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(350.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(downloads, key = { it.id }) { item ->
                                    val isDownloading = item.status.equals("downloading", ignoreCase = true)
                                    val isPaused = item.status.equals("paused", ignoreCase = true)
                                    val isActiveDownload = isDownloading || isPaused
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFF18181E),
                                        border = BorderStroke(1.dp, Color(0xFF272730)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("download_item_${item.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = if (isPaused) Icons.Default.Pause else Icons.Default.Download,
                                                contentDescription = null,
                                                tint = if (isPaused) Color(0xFFFBBF24) else Color(0xFFF4F4F6),
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = item.fileName,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Medium,
                                                    color = Color(0xFFF4F4F6),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (isActiveDownload) {
                                                    val frac = if (item.totalBytes > 0)
                                                        (item.downloadedBytes.toFloat() / item.totalBytes).coerceIn(0f, 1f) else 0f
                                                    Spacer(modifier = Modifier.height(5.dp))
                                                    if (item.totalBytes > 0) {
                                                        androidx.compose.material3.LinearProgressIndicator(
                                                            progress = { frac },
                                                            modifier = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp)),
                                                            color = if (isPaused) Color(0xFFFBBF24) else Color(0xFF60A5FA),
                                                            trackColor = Color(0xFF2D2D3A)
                                                        )
                                                    } else if (isPaused) {
                                                        androidx.compose.material3.LinearProgressIndicator(
                                                            progress = { 0f },
                                                            modifier = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp)),
                                                            color = Color(0xFFFBBF24),
                                                            trackColor = Color(0xFF2D2D3A)
                                                        )
                                                    } else {
                                                        androidx.compose.material3.LinearProgressIndicator(
                                                            modifier = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp)),
                                                            color = Color(0xFF60A5FA),
                                                            trackColor = Color(0xFF2D2D3A)
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.height(3.dp))
                                                    Text(
                                                        text = buildString {
                                                            if (isPaused) append("Paused • ")
                                                            append(com.example.downloads.ZenDownloader.formatBytes(item.downloadedBytes))
                                                            if (item.totalBytes > 0) append(" of ${com.example.downloads.ZenDownloader.formatBytes(item.totalBytes)}")
                                                            if (!isPaused && item.speedBytesPerSec > 0) append(" • ${com.example.downloads.ZenDownloader.formatBytes(item.speedBytesPerSec)}/s")
                                                            if (!isPaused && item.etaSeconds > 0) append(" • ${if (item.etaSeconds >= 60) "${item.etaSeconds / 60}m ${item.etaSeconds % 60}s" else "${item.etaSeconds}s"} left")
                                                        },
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (isPaused) Color(0xFFFDE68A) else Color(0xFFA1A1AA),
                                                        maxLines = 1
                                                    )
                                                } else {
                                                    Text(
                                                        text = if (item.totalBytes > 0) "${com.example.downloads.ZenDownloader.formatBytes(item.totalBytes)} • ${item.url}" else item.url,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color(0xFFA1A1AA),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                            if (isActiveDownload) {
                                                IconButton(
                                                    onClick = {
                                                        if (isPaused) onResumeDownload(item.id) else onPauseDownload(item.id)
                                                    },
                                                    modifier = Modifier
                                                        .size(48.dp)
                                                        .testTag("library_download_pause_resume_${item.id}")
                                                ) {
                                                    Icon(
                                                        imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                                                        contentDescription = if (isPaused) "Resume Download" else "Pause Download",
                                                        tint = Color(0xFFF4F4F6),
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                                IconButton(
                                                    onClick = { onCancelDownload(item.id) },
                                                    modifier = Modifier
                                                        .size(48.dp)
                                                        .testTag("library_download_cancel_${item.id}")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Close,
                                                        contentDescription = "Cancel Download",
                                                        tint = Color(0xFFF87171),
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            } else {
                                                IconButton(
                                                    onClick = { onDeleteDownloadItem(item.id) },
                                                    modifier = Modifier.size(40.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Close,
                                                        contentDescription = "Remove Download",
                                                        tint = Color(0xFF71717A),
                                                        modifier = Modifier.size(16.dp)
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

                3 -> {
                    // Offline Pages View
                    val rawOffline = uiState.offlinePages
                    val offlineList = remember(rawOffline, searchQuery) {
                        if (searchQuery.isBlank()) rawOffline
                        else rawOffline.filter {
                            it.title.contains(searchQuery, ignoreCase = true) || it.url.contains(searchQuery, ignoreCase = true)
                        }
                    }

                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = onSaveCurrentPageOffline,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, Color(0xFF818CF8)),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                modifier = Modifier
                                    .height(30.dp)
                                    .testTag("save_current_page_offline_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CloudOff,
                                    contentDescription = null,
                                    tint = Color(0xFF818CF8),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Save Current Page",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF818CF8)
                                )
                            }

                            if (rawOffline.isNotEmpty()) {
                                OutlinedButton(
                                    onClick = onClearAllOfflinePages,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, Color(0xFF3F3F46)),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteSweep,
                                        contentDescription = null,
                                        tint = Color(0xFFA1A1AA),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Clear All",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFA1A1AA)
                                    )
                                }
                            }
                        }

                        if (offlineList.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.CloudOff,
                                        contentDescription = null,
                                        tint = Color(0xFF52525B),
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = if (searchQuery.isNotBlank()) "No Matching Offline Pages" else "No Saved Offline Pages",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color(0xFFA1A1AA)
                                    )
                                    Text(
                                        text = if (searchQuery.isNotBlank()) "Try a different search term" else "Tap 'Save Current Page' to read web pages without an internet connection.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF71717A)
                                    )
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(350.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(offlineList, key = { it.id }) { page ->
                                    Surface(
                                        onClick = {
                                            onOpenOfflinePage(page)
                                            onDismiss()
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFF18181E),
                                        border = BorderStroke(1.dp, Color(0xFF272730)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("offline_page_item_${page.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.CloudOff,
                                                contentDescription = null,
                                                tint = Color(0xFF818CF8),
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        text = page.title.ifBlank { page.url },
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.Medium,
                                                        color = Color(0xFFF4F4F6),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f, fill = false)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    val sizeKb = (page.sizeBytes / 1024).coerceAtLeast(1)
                                                    Text(
                                                        text = "$sizeKb KB",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color(0xFF71717A)
                                                    )
                                                }
                                                Text(
                                                    text = page.url,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color(0xFFA1A1AA),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Button(
                                                onClick = {
                                                    onOpenOfflinePage(page)
                                                    onDismiss()
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF272730)),
                                                shape = RoundedCornerShape(6.dp),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                modifier = Modifier.height(28.dp)
                                            ) {
                                                Text(
                                                    text = "Read",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color(0xFFF4F4F6)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(4.dp))
                                            IconButton(
                                                onClick = { onDeleteOfflinePage(page.id) },
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = "Remove Offline Page",
                                                    tint = Color(0xFF71717A),
                                                    modifier = Modifier.size(15.dp)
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
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PasswordManagerSheet(
    uiState: ZenBrowserUiState,
    onClose: () -> Unit,
    onInsertPassword: (PasswordEntity) -> Unit,
    onDeletePassword: (String) -> Unit,
    onClearAllPasswords: () -> Unit,
    onOpenImportBrowserData: () -> Unit = {}
) {
    val context = LocalContext.current
    val backupLaunchers = LocalZenBackupLaunchers.current
    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var showGeneratorDialog by remember { mutableStateOf(false) }
    var domainInput by remember { mutableStateOf("") }
    var usernameInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    val revealedPasswordIds = remember { mutableStateListOf<String>() }
    val isSystemAutofillActive = remember {
        com.example.autofill.ZenAutofillService.isAutofillServiceEnabled(context)
    }

    val filteredPasswords = remember(uiState.savedPasswords, searchQuery) {
        if (searchQuery.isBlank()) uiState.savedPasswords
        else uiState.savedPasswords.filter {
            it.domain.contains(searchQuery, ignoreCase = true) ||
            it.username.contains(searchQuery, ignoreCase = true) ||
            it.url.contains(searchQuery, ignoreCase = true)
        }
    }

    @Suppress("DEPRECATION")
    val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current

    ModalBottomSheet(
        onDismissRequest = onClose,
        containerColor = Color(0xFF101014),
        scrimColor = Color.Black.copy(alpha = 0.65f),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .width(36.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFF3F3F46))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Key,
                        contentDescription = null,
                        tint = Color(0xFFF4F4F6),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Saved Passwords (${uiState.savedPasswords.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF4F4F6)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            if (domainInput.isBlank()) {
                                val currentUrl = uiState.focusedTab?.url.orEmpty()
                                if (currentUrl.startsWith("http://") || currentUrl.startsWith("https://")) {
                                    domainInput = com.example.privacy.ZenPrivacyEngine.extractHostDisplay(currentUrl)
                                }
                            }
                            showAddDialog = true
                        },
                        modifier = Modifier.testTag("password_manager_add_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Login",
                            tint = Color(0xFFF4F4F6)
                        )
                    }
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color(0xFFA1A1AA)
                        )
                    }
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FilterChip(
                    selected = false,
                    onClick = { showGeneratorDialog = true },
                    label = { Text("Generate Password") },
                    leadingIcon = { Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp)) },
                    modifier = Modifier.testTag("btn_open_password_generator")
                )
                FilterChip(
                    selected = false,
                    onClick = onOpenImportBrowserData,
                    label = { Text("Import") },
                    leadingIcon = { Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(15.dp)) },
                    modifier = Modifier.testTag("password_manager_import_btn")
                )
                if (uiState.savedPasswords.isNotEmpty()) {
                    FilterChip(
                        selected = false,
                        onClick = backupLaunchers.onExportPasswordsCsv,
                        label = { Text("Export CSV") },
                        leadingIcon = { Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(15.dp)) },
                        modifier = Modifier.testTag("btn_export_passwords_csv")
                    )
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    FilterChip(
                        selected = isSystemAutofillActive,
                        onClick = { com.example.autofill.ZenAutofillService.openSystemAutofillSettings(context) },
                        label = { Text(if (isSystemAutofillActive) "Autofill On" else "Enable Autofill") },
                        leadingIcon = { Icon(Icons.Default.VerifiedUser, contentDescription = null, modifier = Modifier.size(15.dp)) },
                        modifier = Modifier.testTag("btn_system_autofill_settings")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search logins by domain or username...", color = Color(0xFF71717A)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = Color(0xFFA1A1AA)
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF52525B),
                    unfocusedBorderColor = Color(0xFF27272A),
                    focusedContainerColor = Color(0xFF18181C),
                    unfocusedContainerColor = Color(0xFF141417),
                    focusedTextColor = Color(0xFFF4F4F6),
                    unfocusedTextColor = Color(0xFFF4F4F6)
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(14.dp))

            if (filteredPasswords.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (searchQuery.isNotBlank()) "No Matching Passwords Found" else "No Passwords Saved Yet",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFA1A1AA)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(
                        items = filteredPasswords,
                        key = { _, item -> item.id }
                    ) { _, item ->
                        val isRevealed = revealedPasswordIds.contains(item.id)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF18181C),
                            border = BorderStroke(1.dp, Color(0xFF27272A)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.domain.ifBlank { "Website Login" },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFFF4F4F6)
                                    )
                                    Text(
                                        text = "User: ${item.username.ifBlank { "(No username)" }}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFFA1A1AA)
                                    )
                                    Text(
                                        text = "Pass: ${if (isRevealed) item.password else "••••••••"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF71717A)
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            if (isRevealed) revealedPasswordIds.remove(item.id)
                                            else revealedPasswordIds.add(item.id)
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isRevealed) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                            contentDescription = "Toggle password visibility",
                                            tint = Color(0xFFA1A1AA),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(item.password))
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "Copy password",
                                            tint = Color(0xFFA1A1AA),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeletePassword(item.id) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Delete login",
                                            tint = Color(0xFF71717A),
                                            modifier = Modifier.size(16.dp)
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

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = Color(0xFF18181C),
            title = {
                Text("Add Saved Login", color = Color(0xFFF4F4F6), fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = domainInput,
                        onValueChange = { domainInput = it },
                        label = { Text("Domain (e.g. google.com)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = usernameInput,
                        onValueChange = { usernameInput = it },
                        label = { Text("Username / Email") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { passwordInput = it },
                        label = { Text("Password") },
                        singleLine = true,
                        trailingIcon = {
                            TextButton(
                                onClick = {
                                    passwordInput = com.example.privacy.ZenPasswordGenerator.generate(length = 16, includeSymbols = true)
                                }
                            ) {
                                Text("Generate", fontSize = 11.sp)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (domainInput.isNotBlank() && passwordInput.isNotBlank()) {
                            onInsertPassword(
                                PasswordEntity(
                                    domain = domainInput.trim().lowercase(),
                                    url = "https://${domainInput.trim()}",
                                    username = usernameInput.trim(),
                                    password = passwordInput.trim()
                                )
                            )
                            domainInput = ""
                            usernameInput = ""
                            passwordInput = ""
                            showAddDialog = false
                        }
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showGeneratorDialog) {
        var genLength by remember { mutableIntStateOf(16) }
        var genSymbols by remember { mutableStateOf(true) }
        var generated by remember {
            mutableStateOf(com.example.privacy.ZenPasswordGenerator.generate(length = 16, includeSymbols = true))
        }
        AlertDialog(
            onDismissRequest = { showGeneratorDialog = false },
            containerColor = Color(0xFF18181C),
            title = {
                Text("Password Generator", color = Color(0xFFF4F4F6), fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF101014),
                        border = BorderStroke(1.dp, Color(0xFF27272A)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = generated,
                                color = Color(0xFF34D399),
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f).testTag("generated_password_preview")
                            )
                            IconButton(
                                onClick = {
                                    generated = com.example.privacy.ZenPasswordGenerator.generate(
                                        length = genLength,
                                        includeSymbols = genSymbols
                                    )
                                }
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = "Regenerate", tint = Color(0xFFF4F4F6))
                            }
                        }
                    }
                    Text("Length: $genLength characters", color = Color(0xFFA1A1AA), style = MaterialTheme.typography.labelLarge)
                    Slider(
                        value = genLength.toFloat(),
                        onValueChange = {
                            genLength = it.roundToInt().coerceIn(8, 32)
                            generated = com.example.privacy.ZenPasswordGenerator.generate(genLength, includeSymbols = genSymbols)
                        },
                        valueRange = 8f..32f
                    )
                    SettingSwitchRow(
                        title = "Include Symbols",
                        subtitle = "Add special punctuation characters",
                        checked = genSymbols,
                        onCheckedChange = {
                            genSymbols = it
                            generated = com.example.privacy.ZenPasswordGenerator.generate(genLength, includeSymbols = it)
                        },
                        testTag = "toggle_password_gen_symbols"
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(generated))
                        passwordInput = generated
                        showGeneratorDialog = false
                        showAddDialog = true
                    },
                    modifier = Modifier.testTag("use_generated_password_button")
                ) {
                    Text("Copy & Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showGeneratorDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}
