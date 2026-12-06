package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AdBlockerLevel
import com.example.data.BiometricGracePeriod
import com.example.data.BlockedTrackerEvent
import com.example.data.BackSwipeSidebarMode
import com.example.data.CustomSearchEngineEntity
import com.example.data.DownloadItemEntity
import com.example.data.FirefoxExtensionEntity
import com.example.data.HistoryDeletionInterval
import com.example.data.HistoryEntryEntity
import com.example.data.HistoryNavEntry
import com.example.data.OfflinePageEntity
import com.example.data.PasswordEntity
import com.example.data.HomeScreenStyle
import com.example.data.HomeShortcutEntity
import com.example.data.HorizontalSwipeNavigationMode
import com.example.data.MediaPlaybackState
import com.example.data.NewTabPosition
import com.example.data.NewTabSwipeGestureAction
import com.example.data.PrivacyConfig
import com.example.data.SidebarBoxTab
import com.example.data.SidebarColorMode
import com.example.data.SidebarConfig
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
import com.example.data.ZenRepository
import com.example.privacy.ZenPrivacyEngine
import com.example.ui.theme.ZenAccentTheme
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.withLock

enum class ActiveModalSheet {
    NONE,
    SIDEBAR_STUDIO,
    SIDEBAR_LAYOUT_EDITOR,
    PRIVACY_SHIELD,
    ZEN_MODS,
    FIREFOX_EXTENSIONS,
    WORKSPACE_EDITOR,
    SPLIT_TAB_PICKER,
    ESSENTIALS_MANAGER,
    START_PAGE_CUSTOMIZER,
    SEARCH_ENGINE_SETTINGS,
    LIBRARY,
    PASSWORD_MANAGER,
    MEDIA_CAPTURE,
    ADVANCED_DOWNLOAD_MANAGER
}

enum class FocusedPane {
    PRIMARY,
    SECONDARY
}

data class NewTabSwitchPrompt(
    val id: String = UUID.randomUUID().toString(),
    val tabId: String,
    val title: String,
    val url: String
)

data class PendingLoginAttempt(
    val tabId: String,
    val domain: String,
    val url: String,
    val username: String,
    val password: String,
    val submittedAtMs: Long = System.currentTimeMillis()
)

data class DownloadPillState(
    val triggerKey: Long = System.currentTimeMillis(),
    val downloadId: String = "",
    val fileName: String,
    val mimeType: String = "",
    val localUri: String = "",
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = 0L,
    val speedBytesPerSec: Long = 0L,
    val status: String = "downloading",
    val originScreenX: Float? = null,
    val originScreenY: Float? = null
)

data class ZenBrowserUiState(
    val workspaces: List<WorkspaceEntity> = emptyList(),
    val activeWorkspaceId: String = "ws_default",
    val allTabs: List<TabEntity> = emptyList(),
    val activeTabId: String = "tab_open_1",
    val secondarySplitTabId: String? = null,
    val isSplitViewEnabled: Boolean = false,
    val isSelectingSplitTabs: Boolean = false,
    val selectedSplitTabIds: List<String> = emptyList(),
    val splitRatio: Float = 0.5f,
    val focusedPane: FocusedPane = FocusedPane.PRIMARY,
    val isSidebarOpen: Boolean = false,
    val isSidebarBoxMode: Boolean = false,
    val activeSidebarBoxTab: SidebarBoxTab = SidebarBoxTab.HISTORY,
    val isAiSidePanelOpen: Boolean = false,
    val activeAiProviderId: String = com.example.data.AiSidePanelProvider.CHATGPT.id,
    val isCompactFullscreen: Boolean = false,
    val isReaderModeEnabled: Boolean = false,
    val isPrivateGlanceMode: Boolean = false,
    val activeGlanceUrl: String? = null,
    val isCenterTopSearchPopupVisible: Boolean = false,
    val requestSidebarSearchFocus: Boolean = false,
    val showTutorialDialog: Boolean = false,
    val mediaPlaybackState: MediaPlaybackState = MediaPlaybackState(),
    val detectedMediaStreams: List<com.example.data.DetectedMediaStream> = emptyList(),
    val isConvertTsEnabled: Boolean = true,
    val homeShortcuts: List<HomeShortcutEntity> = emptyList(),
    val historyEntries: List<HistoryEntryEntity> = emptyList(),
    val downloadItems: List<DownloadItemEntity> = emptyList(),
    val offlinePages: List<OfflinePageEntity> = emptyList(),
    val savedPasswords: List<PasswordEntity> = emptyList(),
    val sidebarConfig: SidebarConfig = SidebarConfig(),
    val privacyConfig: PrivacyConfig = PrivacyConfig(),
    val customSearchEngines: List<CustomSearchEngineEntity> = emptyList(),
    val zenMods: List<ZenModEntity> = emptyList(),
    val firefoxExtensions: List<FirefoxExtensionEntity> = emptyList(),
    val recentBlockedEvents: List<BlockedTrackerEvent> = emptyList(),
    val activeSheet: ActiveModalSheet = ActiveModalSheet.NONE,
    val pageLoadingProgress: Int = 100,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val findInPageQuery: String = "",
    val isFindInPageVisible: Boolean = false,
    val isInPictureInPictureMode: Boolean = false,
    val isAppLocked: Boolean = false,
    val isImportTabsDialogVisible: Boolean = false,
    val statusBannerMessage: String? = null,
    val pendingNewTabSwitchPrompt: NewTabSwitchPrompt? = null,
    val desktopModeTabIds: Set<String> = emptySet(),
    val searchSuggestions: List<com.example.data.SearchSuggestionItem> = emptyList(),
    val oneTimeSearchEngineId: String? = null,
    val isOneTimePrivateSearch: Boolean = false,
    val pendingSavePasswordPrompt: PasswordEntity? = null,
    val sitePermissions: List<com.example.data.SitePermissionEntity> = emptyList(),
    val sitePreferences: List<com.example.data.SitePreferenceEntity> = emptyList(),
    val tabSecuritySnapshots: Map<String, com.example.gecko.TabSecuritySnapshot> = emptyMap(),
    val findInPageCurrent: Int = 0,
    val findInPageTotal: Int = 0,
    val findInPageMatchCase: Boolean = false,
    val isQrScannerVisible: Boolean = false,
    val shareSheetUrl: String? = null,
    val shareSheetTitle: String? = null,
    val isSiteInfoSheetVisible: Boolean = false,
    val ttsIsSpeaking: Boolean = false,
    val ttsPendingArticle: Pair<String, String>? = null,
    val activeDownloadPill: DownloadPillState? = null,
    val isBoxFullscreen: Boolean = false,
    val isAiFullscreen: Boolean = false,
    val homeFeedState: com.example.data.ZenHomeFeedState = com.example.data.ZenHomeFeedState()
) {
    val activeSecuritySnapshot: com.example.gecko.TabSecuritySnapshot?
        get() = focusedTab?.id?.let { tabSecuritySnapshots[it] }

    val focusedSitePreference: com.example.data.SitePreferenceEntity?
        get() {
            val url = focusedTab?.url.orEmpty()
            if (url.isBlank() || url.startsWith("zen://")) return null
            val host = ZenPrivacyEngine.extractHostDisplay(url).lowercase()
            return sitePreferences.find { it.domain.equals(host, ignoreCase = true) }
        }

    val effectivePageZoomPercent: Int
        get() = focusedSitePreference?.zoomPercent ?: sidebarConfig.pageZoomPercent

    val effectiveForceDarkWebpages: Boolean
        get() = focusedSitePreference?.forceDark ?: sidebarConfig.forceDarkWebpages

    val activeOneTimeSearchEngineLabel: String?
        get() = oneTimeSearchEngineId?.let { id ->
            ZenPrivacyEngine.resolveSearchEngineLabel(id, customSearchEngines)
        }
    val isFocusedTabDesktopMode: Boolean
        get() = desktopModeTabIds.contains(focusedTab?.id)

    val activeWorkspace: WorkspaceEntity?
        get() = workspaces.find { it.id == activeWorkspaceId } ?: workspaces.firstOrNull()

    val activeAccentTheme: ZenAccentTheme
        get() = ZenAccentTheme.fromId(activeWorkspace?.accentThemeId ?: "carbon")

    val essentialTabs: List<TabEntity>
        get() = allTabs.filter { it.isEssential }.sortedBy { it.sortOrder }

    val bookmarkedTabs: List<TabEntity>
        get() = allTabs.filter { it.isBookmarked }.sortedByDescending { it.lastAccessed }

    val currentWorkspacePinnedTabs: List<TabEntity>
        get() = allTabs.filter { it.workspaceId == activeWorkspaceId && it.isPinned && !it.isEssential }
            .sortedBy { it.sortOrder }

    val currentWorkspaceOpenTabs: List<TabEntity>
        get() = allTabs.filter { it.workspaceId == activeWorkspaceId && !it.isPinned && !it.isEssential }
            .sortedBy { it.sortOrder }

    val activePrimaryTab: TabEntity?
        get() {
            if (activeTabId.isBlank()) return null
            val exact = allTabs.find { it.id == activeTabId }
            if (exact != null) return exact
            return currentWorkspaceOpenTabs.firstOrNull { !it.isUnloaded }
                ?: currentWorkspacePinnedTabs.firstOrNull { !it.isUnloaded }
                ?: essentialTabs.firstOrNull { !it.isUnloaded }
        }

    val activeSecondaryTab: TabEntity?
        get() = secondarySplitTabId?.let { id -> allTabs.find { it.id == id } }

    val focusedTab: TabEntity?
        get() = if (isSplitViewEnabled && focusedPane == FocusedPane.SECONDARY && activeSecondaryTab != null) {
            activeSecondaryTab
        } else {
            activePrimaryTab
        }

    val isCurrentContextPrivate: Boolean
        get() = (focusedTab?.isPrivate == true) ||
            (activeWorkspace?.isPrivate == true) ||
            isPrivateGlanceMode

    val activeSearchEngineId: String
        get() = oneTimeSearchEngineId ?: if (isCurrentContextPrivate || isOneTimePrivateSearch) {
            privacyConfig.privateSearchEngineId
        } else {
            privacyConfig.normalSearchEngineId
        }

    val activeSearchEngineLabel: String
        get() = ZenPrivacyEngine.resolveSearchEngineLabel(activeSearchEngineId, customSearchEngines)

    val activeStartPageGradient: StartPageGradientPreset
        get() = StartPageGradientPreset.fromId(sidebarConfig.startPageGradientId)

    val activeFirefoxExtensionsForFocusedTab: List<FirefoxExtensionEntity>
        get() {
            val url = focusedTab?.url ?: "zen://home"
            val privateCtx = isCurrentContextPrivate
            return firefoxExtensions.filter { ext ->
                ext.isInstalled &&
                    ext.isEnabled &&
                    (!privateCtx || ext.allowInPrivate) &&
                    matchesExtensionUrlPattern(url, ext.matchPatterns)
            }
        }

    fun getInjectedCssForTab(tab: TabEntity): String {
        val url = tab.url
        val isPriv = tab.isPrivate || (activeWorkspace?.isPrivate == true)
        val activeExts = firefoxExtensions.filter { ext ->
            ext.isInstalled &&
                ext.isEnabled &&
                (!isPriv || ext.allowInPrivate) &&
                matchesExtensionUrlPattern(url, ext.matchPatterns)
        }
        val host = ZenPrivacyEngine.extractHostDisplay(url).lowercase()
        val sitePref = sitePreferences.find { it.domain.equals(host, ignoreCase = true) }
        val effectiveForceDark = sitePref?.forceDark ?: sidebarConfig.forceDarkWebpages
        val effectiveZoom = sitePref?.zoomPercent ?: sidebarConfig.pageZoomPercent
        return buildList {
            zenMods.filter { it.isEnabled && it.cssPayload.isNotBlank() }
                .forEach { add(it.cssPayload) }
            activeExts.filter { it.cssPayload.isNotBlank() }
                .forEach { add(it.cssPayload) }
            if (effectiveForceDark && !isReaderModeEnabled) {
                add(ZenPrivacyEngine.buildForceDarkCss())
            }
            if (effectiveZoom != 100) {
                add(ZenPrivacyEngine.buildPageZoomCss(effectiveZoom))
            }
            if (isReaderModeEnabled) {
                add(
                    ZenPrivacyEngine.buildReaderModeCss(
                        theme = sidebarConfig.readingTheme,
                        fontSizeSp = sidebarConfig.readingFontSizeSp,
                        font = sidebarConfig.readingFont
                    )
                )
            }
        }.joinToString("\n")
    }

    fun getInjectedJsForTab(tab: TabEntity): String {
        val url = tab.url
        val isPriv = tab.isPrivate || (activeWorkspace?.isPrivate == true)
        val activeExts = firefoxExtensions.filter { ext ->
            ext.isInstalled &&
                ext.isEnabled &&
                (!isPriv || ext.allowInPrivate) &&
                matchesExtensionUrlPattern(url, ext.matchPatterns)
        }
        return activeExts
            .filter { it.jsPayload.isNotBlank() }
            .joinToString("\n") { it.jsPayload }
    }

    val activeInjectedCss: String
        get() = focusedTab?.let { getInjectedCssForTab(it) } ?: ""

    val activeInjectedJs: String
        get() = activeFirefoxExtensionsForFocusedTab
            .filter { it.jsPayload.isNotBlank() }
            .joinToString("\n") { it.jsPayload }

    fun matchesExtensionUrlPattern(url: String, patterns: String): Boolean {
        if (url.isBlank() || url == "about:blank" || url.startsWith("zen://")) return false
        val uri = runCatching { java.net.URI(url) }.getOrNull() ?: return false
        val scheme = uri.scheme?.lowercase() ?: return false
        if (scheme !in setOf("http", "https")) return false

        val candidates = patterns.split(',').map { it.trim() }.filter { it.isNotEmpty() }
        if (candidates.isEmpty()) return true
        val host = uri.host?.lowercase() ?: return false
        val fullUrl = url.lowercase()
        val pathAndQuery = (uri.rawPath.orEmpty().ifEmpty { "/" } +
            (uri.rawQuery?.let { "?$it" } ?: "")).lowercase()

        fun globMatches(value: String, glob: String): Boolean {
            val regex = buildString {
                append('^')
                glob.forEach { ch ->
                    if (ch == '*') append(".*") else append(Regex.escape(ch.toString()))
                }
                append('$')
            }
            return runCatching { Regex(regex, RegexOption.IGNORE_CASE).matches(value) }.getOrDefault(false)
        }

        return candidates.any { raw ->
            val pattern = raw.lowercase()
            if (pattern == "*" || pattern == "<all_urls>" || pattern == "*://*/*") return@any true

            // Tampermonkey/Greasemonkey @include entries are URL globs, not WebExtension match patterns.
            if (!pattern.contains("://")) {
                return@any globMatches(fullUrl, pattern)
            }

            val schemePattern = pattern.substringBefore("://")
            if (schemePattern != "*" && schemePattern != scheme) return@any false
            val afterScheme = pattern.substringAfter("://")
            val patternHost = afterScheme.substringBefore('/').substringBefore(':')
            val patternPath = afterScheme.substringAfter('/', "/*").let { "/$it" }
            val hostMatches = when {
                patternHost == "*" -> true
                patternHost.startsWith("*.") -> {
                    val domain = patternHost.removePrefix("*.")
                    host == domain || host.endsWith(".$domain")
                }
                else -> host == patternHost
            }
            hostMatches && globMatches(pathAndQuery, patternPath)
        }
    }
}

private data class TransientSessionState(
    val activeWorkspaceId: String = "ws_default",
    val activeTabId: String = "tab_open_1",
    val secondarySplitTabId: String? = null,
    val isSplitViewEnabled: Boolean = false,
    val isSelectingSplitTabs: Boolean = false,
    val selectedSplitTabIds: List<String> = emptyList(),
    val splitRatio: Float = 0.5f,
    val focusedPane: FocusedPane = FocusedPane.PRIMARY,
    val isSidebarOpen: Boolean = false,
    val isSidebarBoxMode: Boolean = false,
    val activeSidebarBoxTab: SidebarBoxTab = SidebarBoxTab.HISTORY,
    val isAiSidePanelOpen: Boolean = false,
    val activeAiProviderId: String = com.example.data.AiSidePanelProvider.CHATGPT.id,
    val isCompactFullscreen: Boolean = false,
    val isReaderModeEnabled: Boolean = false,
    val isPrivateGlanceMode: Boolean = false,
    val activeGlanceUrl: String? = null,
    val isCenterTopSearchPopupVisible: Boolean = false,
    val requestSidebarSearchFocus: Boolean = false,
    val showTutorialDialog: Boolean = false,
    val mediaPlaybackState: MediaPlaybackState = MediaPlaybackState(),
    val detectedMediaStreams: List<com.example.data.DetectedMediaStream> = emptyList(),
    val isConvertTsEnabled: Boolean = true,
    val recentBlockedEvents: List<BlockedTrackerEvent> = emptyList(),
    val activeSheet: ActiveModalSheet = ActiveModalSheet.NONE,
    val pageLoadingProgress: Int = 100,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val findInPageQuery: String = "",
    val isFindInPageVisible: Boolean = false,
    val isInPictureInPictureMode: Boolean = false,
    val isAppLocked: Boolean = false,
    val isImportTabsDialogVisible: Boolean = false,
    val statusBannerMessage: String? = null,
    val pendingNewTabSwitchPrompt: NewTabSwitchPrompt? = null,
    val desktopModeTabIds: Set<String> = emptySet(),
    val searchSuggestions: List<com.example.data.SearchSuggestionItem> = emptyList(),
    val oneTimeSearchEngineId: String? = null,
    val isOneTimePrivateSearch: Boolean = false,
    val pendingSavePasswordPrompt: PasswordEntity? = null,
    val tabSecuritySnapshots: Map<String, com.example.gecko.TabSecuritySnapshot> = emptyMap(),
    val findInPageCurrent: Int = 0,
    val findInPageTotal: Int = 0,
    val findInPageMatchCase: Boolean = false,
    val isQrScannerVisible: Boolean = false,
    val shareSheetUrl: String? = null,
    val shareSheetTitle: String? = null,
    val isSiteInfoSheetVisible: Boolean = false,
    val ttsIsSpeaking: Boolean = false,
    val ttsPendingArticle: Pair<String, String>? = null,
    val activeDownloadPill: DownloadPillState? = null,
    val isBoxFullscreen: Boolean = false,
    val isAiFullscreen: Boolean = false,
    val pendingCreatedTabs: Map<String, TabEntity> = emptyMap(),
    val homeFeedState: com.example.data.ZenHomeFeedState = com.example.data.ZenHomeFeedState()
)

class ZenBrowserViewModel(
    private val repository: ZenRepository
) : ViewModel() {

    private val sessionState = MutableStateFlow(TransientSessionState())
    private val localSidebarConfig = MutableStateFlow(SidebarConfig())
    private val localPrivacyConfig = MutableStateFlow(PrivacyConfig())

    @Volatile
    private var cachedSitePermissions: List<com.example.data.SitePermissionEntity> = emptyList()
    @Volatile
    private var cachedSitePreferences: List<com.example.data.SitePreferenceEntity> = emptyList()
    @Volatile
    private var pendingDownloadOrigin: Pair<Float, Float>? = null
    @Volatile
    private var pendingDownloadOriginAtMs: Long = 0L
    @Volatile
    private var hasSessionTabAction: Boolean = false
    @Volatile
    private var latestDbTabIds: Set<String> = emptySet()
    private val animatedDownloadIds = java.util.Collections.synchronizedSet(hashSetOf<String>())

    init {
        com.example.gecko.ZenPromptController.permissionDecisionLookup = { domain, permissionType ->
            val d = domain.trim().lowercase()
            cachedSitePermissions.firstOrNull {
                it.domain.equals(d, ignoreCase = true) && it.permissionType == permissionType
            }?.decision
        }
        com.example.gecko.ZenPromptController.permissionDecisionSaver = { domain, permissionType, decision ->
            saveSitePermission(domain, permissionType, decision)
        }
        com.example.gecko.ZenPromptController.externalAppPreferenceLookup = { domain ->
            val d = domain.trim().lowercase()
            cachedSitePreferences.firstOrNull { it.domain.equals(d, ignoreCase = true) }?.openExternalApp
        }
        com.example.gecko.ZenPromptController.externalAppPreferenceSaver = { domain, allow ->
            setSiteExternalAppPreference(domain, allow)
        }

        viewModelScope.launch {
            repository.seedDefaultsIfEmpty()
            applyStartupLifecycleRules()
            applyHistoryDeletionPolicy()
        }
        viewModelScope.launch {
            while (true) {
                delay(60_000L)
                runAutoUnloadSweepIfNeeded()
            }
        }
        repository.sidebarConfigFlow?.let { flow ->
            viewModelScope.launch {
                flow.collect { config ->
                    if (!hasPendingSidebarConfigWrite && saveSidebarConfigJob?.isActive != true) {
                        localSidebarConfig.value = config
                        repository.syncDownloadLocationToPrefs(
                            config.customDownloadLocationUri,
                            config.customDownloadLocationLabel
                        )
                    }
                }
            }
        }
        repository.privacyConfigFlow?.let { flow ->
            viewModelScope.launch {
                flow.collect { config ->
                    localPrivacyConfig.value = config
                }
            }
        }
        viewModelScope.launch {
            com.example.downloads.ZenAdmManager.tasks.collect { admTasks ->
                val pill = sessionState.value.activeDownloadPill
                if (pill != null && pill.downloadId.isNotBlank()) {
                    val match = admTasks.firstOrNull { it.id == pill.downloadId }
                    if (match != null) {
                        val mappedStatus = when (match.status) {
                            com.example.downloads.AdmDownloadStatus.COMPLETED -> "completed"
                            com.example.downloads.AdmDownloadStatus.PAUSED -> "paused"
                            else -> "downloading"
                        }
                        val savedLocalUri = com.example.downloads.ZenDownloader.getSavedUri(match.id)
                            ?: uiState.value.downloadItems.firstOrNull { it.id == match.id }?.localUri.orEmpty()
                        val resolvedMime = com.example.downloads.ZenDownloader.resolveDownloadMimeType(
                            match.fileName,
                            uiState.value.downloadItems.firstOrNull { it.id == match.id }?.mimeType
                        )
                        sessionState.update { current ->
                            val curPill = current.activeDownloadPill ?: return@update current
                            if (curPill.downloadId != match.id) return@update current
                            current.copy(
                                activeDownloadPill = curPill.copy(
                                    fileName = match.fileName,
                                    mimeType = resolvedMime,
                                    localUri = savedLocalUri.ifBlank { curPill.localUri },
                                    downloadedBytes = match.downloadedBytes,
                                    totalBytes = match.totalBytes,
                                    speedBytesPerSec = match.speedBytesPerSec,
                                    status = mappedStatus
                                )
                            )
                        }
                        repository.insertDownloadItem(
                            DownloadItemEntity(
                                id = match.id,
                                fileName = match.fileName,
                                url = match.url,
                                mimeType = resolvedMime,
                                timestamp = match.startedAt,
                                totalBytes = match.totalBytes,
                                status = mappedStatus,
                                downloadedBytes = match.downloadedBytes,
                                speedBytesPerSec = match.speedBytesPerSec,
                                etaSeconds = if (match.speedBytesPerSec > 0 && match.totalBytes > match.downloadedBytes)
                                    (match.totalBytes - match.downloadedBytes) / match.speedBytesPerSec else 0L,
                                totalSegments = match.partsCount,
                                completedSegments = match.segments.count { it.isDone },
                                isResumable = mappedStatus != "completed",
                                sourceDomain = runCatching { java.net.URI(match.url).host ?: "" }.getOrDefault(""),
                                localUri = savedLocalUri
                            )
                        )
                    }
                }
            }
        }
    }

    val uiState: StateFlow<ZenBrowserUiState> = combine(
        repository.workspaces,
        repository.tabs,
        combine(
            combine(repository.mods, repository.firefoxExtensions, repository.history) { mods, extensions, hist ->
                Triple(mods, extensions, hist)
            },
            combine(repository.downloads, repository.offlinePages, repository.passwords) { dls, offline, pass ->
                Triple(dls, offline, pass)
            }
        ) { (mods, extensions, hist), (dls, offline, pass) ->
            Sextuple(mods, extensions, hist, dls, offline, pass)
        },
        localSidebarConfig,
        combine(
            localPrivacyConfig,
            repository.customSearchEngines,
            repository.homeShortcuts,
            sessionState,
            combine(repository.sitePermissions, repository.sitePreferences) { perms, prefs ->
                Pair(perms, prefs)
            }
        ) { priv, customEngines, shortcuts, sess, siteTuple ->
            tuple5(priv, customEngines, shortcuts, sess, siteTuple)
        }
    ) { workspaces, tabs, (mods, extensions, hist, dls, offline, pass), sidebarCfg, (privacyCfg, customEngines, shortcuts, session, siteTuple) ->
        cachedSitePermissions = siteTuple.first
        cachedSitePreferences = siteTuple.second

        val resolvedWorkspaceId = if (workspaces.any { it.id == session.activeWorkspaceId }) {
            session.activeWorkspaceId
        } else {
            workspaces.firstOrNull { !it.isPrivate }?.id
                ?: workspaces.firstOrNull()?.id
                ?: "ws_default"
        }

        val dbTabIds = tabs.mapTo(HashSet(tabs.size.coerceAtLeast(1))) { it.id }
        latestDbTabIds = dbTabIds
        val effectiveTabs = if (session.pendingCreatedTabs.isEmpty()) {
            tabs
        } else {
            val extras = session.pendingCreatedTabs.values.filter { it.id !in dbTabIds }
            if (extras.isEmpty()) tabs else tabs + extras
        }

        val resolvedPrimaryTabId = when {
            session.activeTabId.isBlank() -> ""
            effectiveTabs.any { it.id == session.activeTabId } -> session.activeTabId
            else -> effectiveTabs
                .filter { !it.isUnloaded && it.workspaceId == resolvedWorkspaceId && !it.isEssential }
                .maxByOrNull { it.lastAccessed }?.id
                ?: effectiveTabs
                    .filter { !it.isUnloaded && (it.workspaceId == resolvedWorkspaceId || it.isEssential) }
                    .maxByOrNull { it.lastAccessed }?.id
                ?: ""
        }

        ZenBrowserUiState(
            workspaces = workspaces,
            activeWorkspaceId = resolvedWorkspaceId,
            allTabs = effectiveTabs,
            activeTabId = resolvedPrimaryTabId,
            secondarySplitTabId = session.secondarySplitTabId?.takeIf { id -> effectiveTabs.any { it.id == id } },
            isSplitViewEnabled = session.isSplitViewEnabled && session.secondarySplitTabId != null,
            isSelectingSplitTabs = session.isSelectingSplitTabs,
            selectedSplitTabIds = session.selectedSplitTabIds.filter { id -> effectiveTabs.any { it.id == id } },
            splitRatio = session.splitRatio,
            focusedPane = session.focusedPane,
            isSidebarOpen = session.isSidebarOpen,
            isSidebarBoxMode = session.isSidebarBoxMode,
            activeSidebarBoxTab = session.activeSidebarBoxTab,
            isAiSidePanelOpen = session.isAiSidePanelOpen,
            activeAiProviderId = session.activeAiProviderId,
            isCompactFullscreen = session.isCompactFullscreen,
            isReaderModeEnabled = session.isReaderModeEnabled,
            isPrivateGlanceMode = session.isPrivateGlanceMode,
            activeGlanceUrl = session.activeGlanceUrl,
            isCenterTopSearchPopupVisible = session.isCenterTopSearchPopupVisible,
            requestSidebarSearchFocus = session.requestSidebarSearchFocus,
            showTutorialDialog = session.showTutorialDialog,
            mediaPlaybackState = session.mediaPlaybackState,
            detectedMediaStreams = session.detectedMediaStreams,
            isConvertTsEnabled = session.isConvertTsEnabled,
            homeShortcuts = shortcuts,
            historyEntries = hist,
            downloadItems = dls,
            offlinePages = offline,
            savedPasswords = pass,
            sidebarConfig = sidebarCfg,
            privacyConfig = privacyCfg,
            customSearchEngines = customEngines,
            zenMods = mods,
            firefoxExtensions = extensions,
            recentBlockedEvents = session.recentBlockedEvents,
            activeSheet = session.activeSheet,
            pageLoadingProgress = session.pageLoadingProgress,
            canGoBack = session.canGoBack,
            canGoForward = session.canGoForward,
            findInPageQuery = session.findInPageQuery,
            isFindInPageVisible = session.isFindInPageVisible,
            isInPictureInPictureMode = session.isInPictureInPictureMode,
            isAppLocked = session.isAppLocked,
            isImportTabsDialogVisible = session.isImportTabsDialogVisible,
            statusBannerMessage = session.statusBannerMessage,
            pendingNewTabSwitchPrompt = session.pendingNewTabSwitchPrompt,
            desktopModeTabIds = session.desktopModeTabIds,
            searchSuggestions = session.searchSuggestions,
            oneTimeSearchEngineId = session.oneTimeSearchEngineId,
            isOneTimePrivateSearch = session.isOneTimePrivateSearch,
            pendingSavePasswordPrompt = session.pendingSavePasswordPrompt,
            sitePermissions = siteTuple.first,
            sitePreferences = siteTuple.second,
            tabSecuritySnapshots = session.tabSecuritySnapshots,
            findInPageCurrent = session.findInPageCurrent,
            findInPageTotal = session.findInPageTotal,
            findInPageMatchCase = session.findInPageMatchCase,
            isQrScannerVisible = session.isQrScannerVisible,
            shareSheetUrl = session.shareSheetUrl,
            shareSheetTitle = session.shareSheetTitle,
            isSiteInfoSheetVisible = session.isSiteInfoSheetVisible,
            ttsIsSpeaking = session.ttsIsSpeaking,
            ttsPendingArticle = session.ttsPendingArticle,
            activeDownloadPill = session.activeDownloadPill,
            isBoxFullscreen = session.isBoxFullscreen,
            isAiFullscreen = session.isAiFullscreen,
            homeFeedState = session.homeFeedState
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ZenBrowserUiState()
    )

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
    private fun <A, B, C, D> tuple4(a: A, b: B, c: C, d: D) = Quad(a, b, c, d)
    private data class Quint<A, B, C, D, E>(val first: A, val second: B, val third: C, val fourth: D, val fifth: E)
    private fun <A, B, C, D, E> tuple5(a: A, b: B, c: C, d: D, e: E) = Quint(a, b, c, d, e)
    private data class Sextuple<A, B, C, D, E, F>(val first: A, val second: B, val third: C, val fourth: D, val fifth: E, val sixth: F)

    private suspend fun applyStartupLifecycleRules() {
        val cfg = repository.sidebarConfigFlow?.first() ?: localSidebarConfig.value
        val now = System.currentTimeMillis()
        val elapsedMillis = now - cfg.lastSessionTimestamp
        val thresholdMillis = cfg.homepageAfterHoursThreshold * 3600_000L

        if (cfg.biometricLockEnabled) {
            sessionState.update { it.copy(isAppLocked = true) }
        }

        if (!cfg.hasCompletedTutorial) {
            sessionState.update { it.copy(showTutorialDialog = true) }
        }

        if (hasSessionTabAction) {
            return
        }

        if (cfg.closePrivateOnAppClose) {
            repository.deletePrivateTabsAndWorkspaces()
            if (hasSessionTabAction) {
                return
            }
        }

        val shouldStartAtHomepageAndUnload = when (cfg.startupBehavior) {
            StartupBehavior.UNLOAD_AND_HOMEPAGE -> true
            StartupBehavior.RESUME_WHERE_LEFT_OFF -> false
            StartupBehavior.HOMEPAGE_AFTER_HOURS -> elapsedMillis >= thresholdMillis
        }

        if (shouldStartAtHomepageAndUnload) {
            repository.unloadAllActiveTabs()
            val tabs = repository.tabs.first()
            val existingHome = tabs.firstOrNull { it.url == "zen://home" && !it.isEssential && !it.isPrivate && !it.isUnloaded }
            val defaultWsId = existingHome?.workspaceId
                ?: repository.workspaces.first().firstOrNull { !it.isPrivate }?.id
                ?: "ws_default"
            sessionState.update {
                if (hasSessionTabAction) it
                else it.copy(
                    activeWorkspaceId = defaultWsId,
                    activeTabId = existingHome?.id ?: ""
                )
            }
        } else {
            val (savedWsId, savedTabId) = repository.getLastSessionState()
            val allTabs = repository.tabs.first()
            val workspaces = repository.workspaces.first()
            val defaultWsId = workspaces.firstOrNull { !it.isPrivate }?.id
                ?: workspaces.firstOrNull()?.id
                ?: "ws_default"
            when {
                savedTabId == "" -> {
                    val targetWs = savedWsId?.takeIf { id -> workspaces.any { it.id == id && !it.isPrivate } }
                        ?: defaultWsId
                    sessionState.update {
                        if (hasSessionTabAction) it
                        else it.copy(
                            activeWorkspaceId = targetWs,
                            activeTabId = ""
                        )
                    }
                }
                !savedTabId.isNullOrBlank() -> {
                    val targetTab = allTabs.firstOrNull { it.id == savedTabId }
                    if (targetTab != null) {
                        if (targetTab.isUnloaded) {
                            repository.updateTab(
                                targetTab.copy(
                                    isUnloaded = false,
                                    lastAccessed = System.currentTimeMillis()
                                )
                            )
                        }
                        val targetWs = when {
                            !targetTab.isEssential -> targetTab.workspaceId
                            savedWsId != null && workspaces.any { it.id == savedWsId && !it.isPrivate } -> savedWsId
                            else -> defaultWsId
                        }
                        sessionState.update {
                            if (hasSessionTabAction) it
                            else it.copy(
                                activeWorkspaceId = targetWs,
                                activeTabId = targetTab.id
                            )
                        }
                    } else {
                        val fallbackWs = savedWsId?.takeIf { id -> workspaces.any { it.id == id && !it.isPrivate } }
                            ?: defaultWsId
                        val fallbackTab = allTabs
                            .filter { !it.isUnloaded && !it.isPrivate && (it.workspaceId == fallbackWs || it.isEssential) }
                            .maxByOrNull { it.lastAccessed }
                            ?: allTabs.filter { !it.isUnloaded && !it.isPrivate }.maxByOrNull { it.lastAccessed }
                        sessionState.update {
                            if (hasSessionTabAction) it
                            else it.copy(
                                activeWorkspaceId = fallbackTab?.takeIf { !it.isEssential }?.workspaceId ?: fallbackWs,
                                activeTabId = fallbackTab?.id ?: ""
                            )
                        }
                    }
                }
                else -> {
                    val initialTab = allTabs
                        .filter { !it.isUnloaded && !it.isPrivate }
                        .maxByOrNull { it.lastAccessed }
                    sessionState.update {
                        if (hasSessionTabAction) it
                        else it.copy(
                            activeWorkspaceId = initialTab?.takeIf { !it.isEssential }?.workspaceId ?: defaultWsId,
                            activeTabId = initialTab?.id ?: ""
                        )
                    }
                }
            }
        }
    }

    private fun persistActiveSessionState(workspaceId: String, tabId: String) {
        repository.saveLastSessionStateImmediate(workspaceId, tabId)
        viewModelScope.launch {
            repository.saveLastSessionState(workspaceId, tabId)
        }
    }

    private var lastBackgroundedAtMs: Long = 0L

    fun onAppBackgroundedOrClosed() {
        val cfg = localSidebarConfig.value
        val curWs = sessionState.value.activeWorkspaceId
        val curTab = sessionState.value.activeTabId
        if (!sessionState.value.isInPictureInPictureMode) {
            lastBackgroundedAtMs = System.currentTimeMillis()
        }
        repository.saveLastSessionStateImmediate(curWs, curTab)
        viewModelScope.launch {
            if (cfg.closePrivateOnAppClose) {
                repository.deletePrivateTabsAndWorkspaces()
            }
            // Do not unload tabs when exiting the app so user's active tabs remain loaded
            val updated = cfg.copy(lastSessionTimestamp = System.currentTimeMillis())
            localSidebarConfig.value = updated
            repository.saveSidebarConfig(updated)
            repository.saveLastSessionState(curWs, curTab)
        }
    }

    fun evaluateBiometricLockOnForeground(isInPipNow: Boolean) {
        val cfg = localSidebarConfig.value
        if (!cfg.biometricLockEnabled) {
            lastBackgroundedAtMs = 0L
            return
        }
        if (isInPipNow || sessionState.value.isInPictureInPictureMode) {
            return
        }
        val bgAt = lastBackgroundedAtMs
        lastBackgroundedAtMs = 0L
        if (bgAt <= 0L) return
        if (cfg.biometricGracePeriod == BiometricGracePeriod.UNTIL_CLOSED) {
            return
        }
        val elapsed = System.currentTimeMillis() - bgAt
        if (elapsed >= cfg.biometricGracePeriod.durationMs) {
            sessionState.update { it.copy(isAppLocked = true) }
        }
    }

    fun triggerTutorial() {
        sessionState.update {
            it.copy(
                showTutorialDialog = true,
                activeSheet = ActiveModalSheet.NONE
            )
        }
    }

    fun dismissTutorial() {
        sessionState.update { it.copy(showTutorialDialog = false) }
        updateSidebarConfig { it.copy(hasCompletedTutorial = true) }
    }

    fun completeSetupWizard(
        searchEngineId: String,
        sidebarPosition: SidebarPosition,
        urlBarPosition: UrlBarPosition,
        startPageGradientId: String,
        backgroundPlayEnabled: Boolean,
        playInWindowPipEnabled: Boolean,
        homeScreenStyle: HomeScreenStyle = HomeScreenStyle.NORMAL
    ) {
        updatePrivacyToggle(normalSearchEngineId = searchEngineId)
        updateSidebarConfig {
            it.copy(
                hasCompletedTutorial = true,
                position = sidebarPosition,
                urlBarPosition = urlBarPosition,
                startPageGradientId = startPageGradientId,
                backgroundPlayEnabled = backgroundPlayEnabled,
                playInWindowPipEnabled = playInWindowPipEnabled,
                homeScreenStyle = homeScreenStyle
            )
        }
        sessionState.update {
            it.copy(
                showTutorialDialog = false,
                statusBannerMessage = "Zen Browser setup complete"
            )
        }
    }

    fun toggleSidebar() {
        val current = sessionState.value
        val nextOpen = !current.isSidebarOpen
        if (nextOpen && !canOpenSidebarNow()) return
        com.example.gecko.ZenGeckoManager.onSidebarStateChanged(nextOpen)
        sessionState.update {
            it.copy(
                isSidebarOpen = nextOpen,
                isSidebarBoxMode = if (!nextOpen) false else it.isSidebarBoxMode,
                isBoxFullscreen = if (!nextOpen) false else it.isBoxFullscreen,
                isAiFullscreen = if (!nextOpen) false else it.isAiFullscreen,
                requestSidebarSearchFocus = if (!nextOpen) false else it.requestSidebarSearchFocus
            )
        }
    }

    private var suppressSidebarOpenUntil = 0L

    private fun canOpenSidebarNow(): Boolean =
        !sessionState.value.isInPictureInPictureMode &&
            System.currentTimeMillis() >= suppressSidebarOpenUntil

    fun suppressSidebarDuringTransition(durationMs: Long = 2500L) {
        suppressSidebarOpenUntil = maxOf(
            suppressSidebarOpenUntil,
            System.currentTimeMillis() + durationMs
        )
        sessionState.update {
            it.copy(
                isSidebarOpen = false,
                isSidebarBoxMode = false,
                isBoxFullscreen = false,
                isAiSidePanelOpen = false,
                isAiFullscreen = false,
                requestSidebarSearchFocus = false
            )
        }
    }

    fun onLeavingApp() {
        suppressSidebarDuringTransition(2600L)
    }

    fun setSidebarOpen(open: Boolean) {
        if (open && !canOpenSidebarNow()) return
        com.example.gecko.ZenGeckoManager.onSidebarStateChanged(open)
        sessionState.update {
            it.copy(
                isSidebarOpen = open,
                isSidebarBoxMode = if (!open) false else it.isSidebarBoxMode,
                isAiFullscreen = if (!open) false else it.isAiFullscreen,
                requestSidebarSearchFocus = if (!open) false else it.requestSidebarSearchFocus
            )
        }
    }

    internal fun isSidebarOpenNow(): Boolean = sessionState.value.isSidebarOpen

    internal fun isInPictureInPictureModeNow(): Boolean = sessionState.value.isInPictureInPictureMode

    internal fun isAppLockedNow(): Boolean = sessionState.value.isAppLocked

    internal fun isAiSidePanelOpenNow(): Boolean = sessionState.value.isAiSidePanelOpen

    internal fun activeAiProviderIdNow(): String = sessionState.value.activeAiProviderId

    internal fun activeTabIdNow(): String = sessionState.value.activeTabId

    internal fun isSidebarBoxModeNow(): Boolean = sessionState.value.isSidebarBoxMode

    internal fun enabledSidebarToolsNow(): List<SidebarToolItem> = localSidebarConfig.value.enabledSidebarTools

    internal fun sidebarConfigNow(): SidebarConfig = localSidebarConfig.value

    fun setSidebarBoxMode(enabled: Boolean) {
        sessionState.update {
            it.copy(
                isSidebarBoxMode = enabled,
                isBoxFullscreen = if (!enabled) false else it.isBoxFullscreen,
                isAiSidePanelOpen = if (enabled) false else it.isAiSidePanelOpen,
                isAiFullscreen = if (enabled) false else it.isAiFullscreen
            )
        }
    }

    fun toggleSidebarBoxMode() {
        sessionState.update {
            val next = !it.isSidebarBoxMode
            it.copy(
                isSidebarBoxMode = next,
                isBoxFullscreen = if (!next) false else it.isBoxFullscreen,
                isAiSidePanelOpen = if (next) false else it.isAiSidePanelOpen,
                isAiFullscreen = if (next) false else it.isAiFullscreen
            )
        }
    }

    fun selectSidebarBoxTab(tab: SidebarBoxTab) {
        sessionState.update {
            it.copy(
                isSidebarBoxMode = true,
                isAiSidePanelOpen = false,
                isAiFullscreen = false,
                activeSidebarBoxTab = tab
            )
        }
    }

    fun setBoxFullscreen(expanded: Boolean) {
        sessionState.update {
            it.copy(
                isBoxFullscreen = expanded,
                isSidebarBoxMode = if (expanded) true else it.isSidebarBoxMode,
                isAiSidePanelOpen = if (expanded) false else it.isAiSidePanelOpen,
                isAiFullscreen = if (expanded) false else it.isAiFullscreen
            )
        }
    }

    fun toggleBoxFullscreen() {
        sessionState.update {
            val next = !it.isBoxFullscreen
            it.copy(
                isBoxFullscreen = next,
                isSidebarBoxMode = if (next) true else it.isSidebarBoxMode,
                isAiSidePanelOpen = if (next) false else it.isAiSidePanelOpen,
                isAiFullscreen = if (next) false else it.isAiFullscreen
            )
        }
    }

    fun setAiFullscreen(expanded: Boolean) {
        sessionState.update {
            it.copy(
                isAiFullscreen = expanded,
                isAiSidePanelOpen = if (expanded) true else it.isAiSidePanelOpen,
                isSidebarBoxMode = if (expanded) false else it.isSidebarBoxMode,
                isBoxFullscreen = if (expanded) false else it.isBoxFullscreen
            )
        }
    }

    fun toggleAiFullscreen() {
        sessionState.update {
            val next = !it.isAiFullscreen
            it.copy(
                isAiFullscreen = next,
                isAiSidePanelOpen = if (next) true else it.isAiSidePanelOpen,
                isSidebarBoxMode = if (next) false else it.isSidebarBoxMode,
                isBoxFullscreen = if (next) false else it.isBoxFullscreen
            )
        }
    }

    fun recordDownloadOriginScreenPos(offset: androidx.compose.ui.geometry.Offset) {
        pendingDownloadOrigin = offset.x to offset.y
        pendingDownloadOriginAtMs = System.currentTimeMillis()
    }

    private fun consumePendingDownloadOrigin(): Pair<Float?, Float?> {
        val origin = pendingDownloadOrigin
        val age = System.currentTimeMillis() - pendingDownloadOriginAtMs
        return if (origin != null && age in 0L..3500L) {
            pendingDownloadOrigin = null
            origin.first to origin.second
        } else {
            null to null
        }
    }

    fun triggerDownloadAnimation(
        fileName: String,
        downloadId: String = UUID.randomUUID().toString(),
        downloadedBytes: Long = 0L,
        totalBytes: Long = 0L,
        speedBytesPerSec: Long = 0L,
        status: String = "downloading"
    ) {
        animatedDownloadIds.add(downloadId)
        val (ox, oy) = consumePendingDownloadOrigin()
        sessionState.update { current ->
            current.copy(
                statusBannerMessage = null,
                activeDownloadPill = DownloadPillState(
                    triggerKey = System.nanoTime(),
                    downloadId = downloadId,
                    fileName = fileName.ifBlank { "Download" },
                    downloadedBytes = downloadedBytes,
                    totalBytes = totalBytes,
                    speedBytesPerSec = speedBytesPerSec,
                    status = status,
                    originScreenX = ox,
                    originScreenY = oy
                )
            )
        }
    }

    fun dismissDownloadPill() {
        sessionState.update { it.copy(activeDownloadPill = null) }
    }

    fun openDownloadsInBox() {
        sessionState.update {
            it.copy(
                activeDownloadPill = null,
                activeSheet = ActiveModalSheet.NONE,
                isSidebarOpen = true,
                isSidebarBoxMode = true,
                isBoxFullscreen = false,
                isAiSidePanelOpen = false,
                isAiFullscreen = false,
                activeSidebarBoxTab = SidebarBoxTab.DOWNLOADS
            )
        }
    }

    fun openDownloadsBoxFullscreen() {
        suppressSidebarOpenUntil = 0L
        com.example.gecko.ZenGeckoManager.onSidebarStateChanged(true)
        sessionState.update {
            it.copy(
                activeDownloadPill = null,
                activeSheet = ActiveModalSheet.NONE,
                isCompactFullscreen = false,
                isSidebarOpen = true,
                isSidebarBoxMode = true,
                isBoxFullscreen = true,
                isAiSidePanelOpen = false,
                isAiFullscreen = false,
                activeSidebarBoxTab = SidebarBoxTab.DOWNLOADS,
                requestSidebarSearchFocus = false
            )
        }
    }

    fun startAdmDownload(
        sub: com.example.downloads.AdmDownloadSubmission,
        context: android.content.Context
    ) {
        val task = com.example.downloads.ZenAdmManager.startDownload(sub, context)
        triggerDownloadAnimation(
            fileName = task.fileName,
            downloadId = task.id,
            downloadedBytes = task.downloadedBytes,
            totalBytes = task.totalBytes,
            speedBytesPerSec = task.speedBytesPerSec,
            status = "downloading"
        )
    }

    fun toggleAiSidePanel() {
        sessionState.update {
            val next = !it.isAiSidePanelOpen
            it.copy(
                isAiSidePanelOpen = next,
                isAiFullscreen = if (!next) false else it.isAiFullscreen,
                isSidebarBoxMode = if (next) false else it.isSidebarBoxMode
            )
        }
    }

    fun setAiSidePanelOpen(open: Boolean) {
        sessionState.update {
            it.copy(
                isAiSidePanelOpen = open,
                isAiFullscreen = if (!open) false else it.isAiFullscreen,
                isSidebarBoxMode = if (open) false else it.isSidebarBoxMode
            )
        }
    }

    fun selectAiProvider(providerId: String) {
        val resolved = com.example.data.AiSidePanelProvider.fromId(providerId).id
        sessionState.update {
            it.copy(
                activeAiProviderId = resolved,
                isAiSidePanelOpen = true,
                isSidebarBoxMode = false
            )
        }
    }

    fun clearSidebarSearchFocusRequest() {
        sessionState.update { it.copy(requestSidebarSearchFocus = false) }
    }

    fun setCenterTopSearchPopupVisible(visible: Boolean) {
        sessionState.update {
            it.copy(
                isCenterTopSearchPopupVisible = visible,
                oneTimeSearchEngineId = if (!visible) null else it.oneTimeSearchEngineId,
                isOneTimePrivateSearch = if (!visible) false else it.isOneTimePrivateSearch
            )
        }
    }

    fun clearOneTimeSearchOverride() {
        sessionState.update {
            it.copy(
                oneTimeSearchEngineId = null,
                isOneTimePrivateSearch = false
            )
        }
    }

    fun setOneTimeSearchOption(
        searchEngineId: String?,
        isPrivateSearch: Boolean
    ) {
        hasSessionTabAction = true
        val state = uiState.value
        val focused = state.focusedTab
        val effectivePrivate = isPrivateSearch || (state.activeWorkspace?.isPrivate == true)
        val updatedFocused = if (focused != null && focused.url == "zen://home" && focused.isPrivate != effectivePrivate) {
            focused.copy(
                isPrivate = effectivePrivate,
                title = if (effectivePrivate) "Private Tab" else "New Tab"
            )
        } else null
        sessionState.update {
            val nextPending = if (updatedFocused != null && updatedFocused.id in it.pendingCreatedTabs) {
                it.pendingCreatedTabs + (updatedFocused.id to updatedFocused)
            } else it.pendingCreatedTabs
            it.copy(
                oneTimeSearchEngineId = searchEngineId,
                isOneTimePrivateSearch = isPrivateSearch,
                pendingCreatedTabs = nextPending
            )
        }
        if (updatedFocused != null) {
            viewModelScope.launch {
                repository.updateTab(updatedFocused)
            }
        }
    }

    fun calculateNewTabSortOrder(): Int {
        val state = uiState.value
        val openTabs = state.currentWorkspaceOpenTabs
        return if (state.sidebarConfig.newTabPosition == NewTabPosition.TOP) {
            (openTabs.minOfOrNull { it.sortOrder } ?: 0) - 1
        } else {
            (openTabs.maxOfOrNull { it.sortOrder } ?: 0) + 1
        }
    }

    fun onNewTabButtonClicked() {
        hasSessionTabAction = true
        clearOneTimeSearchOverride()
        val cfg = localSidebarConfig.value
        if (cfg.urlBarPosition == UrlBarPosition.SIDEBAR_ONLY) {
            val state = uiState.value
            val effectivePrivate = state.activeWorkspace?.isPrivate == true
            val targetSortOrder = calculateNewTabSortOrder()
            val newTab = TabEntity(
                id = "tab_${UUID.randomUUID().toString().take(8)}",
                workspaceId = state.activeWorkspaceId,
                title = if (effectivePrivate) "Private Tab" else "New Tab",
                url = "zen://home",
                isPinned = false,
                isEssential = false,
                isPrivate = effectivePrivate,
                sortOrder = targetSortOrder,
                lastAccessed = System.currentTimeMillis()
            )
            viewModelScope.launch {
                repository.insertTab(newTab)
                if (cfg.singleToolbarNewTabBehavior == SingleToolbarNewTabBehavior.CENTER_TOP_POPUP) {
                    sessionState.update {
                        it.copy(
                            activeTabId = newTab.id,
                            isSidebarOpen = false,
                            isCenterTopSearchPopupVisible = true,
                            pendingCreatedTabs = (it.pendingCreatedTabs - latestDbTabIds) + (newTab.id to newTab)
                        )
                    }
                } else {
                    sessionState.update {
                        it.copy(
                            activeTabId = newTab.id,
                            isSidebarOpen = canOpenSidebarNow(),
                            requestSidebarSearchFocus = canOpenSidebarNow(),
                            pendingCreatedTabs = (it.pendingCreatedTabs - latestDbTabIds) + (newTab.id to newTab)
                        )
                    }
                }
                repository.saveLastSessionState(state.activeWorkspaceId, newTab.id)
            }
        } else {
            createNewTab("zen://home")
        }
    }

    fun onNewTabWithSearchOption(
        searchEngineId: String? = null,
        isPrivateSearch: Boolean = false
    ) {
        hasSessionTabAction = true
        val cfg = localSidebarConfig.value
        val state = uiState.value
        val effectivePrivate = isPrivateSearch || (state.activeWorkspace?.isPrivate == true)
        val targetSortOrder = calculateNewTabSortOrder()
        val newTab = TabEntity(
            id = "tab_${UUID.randomUUID().toString().take(8)}",
            workspaceId = state.activeWorkspaceId,
            title = if (effectivePrivate) "Private Tab" else "New Tab",
            url = "zen://home",
            isPinned = false,
            isEssential = false,
            isPrivate = effectivePrivate,
            sortOrder = targetSortOrder,
            lastAccessed = System.currentTimeMillis()
        )
        val useSidebarSearch = !cfg.minimalSidePanel &&
            cfg.urlBarPosition == UrlBarPosition.SIDEBAR_ONLY &&
            cfg.singleToolbarNewTabBehavior == SingleToolbarNewTabBehavior.FOCUS_SIDEBAR_SEARCH
        viewModelScope.launch {
            repository.insertTab(newTab)
            if (useSidebarSearch) {
                sessionState.update {
                    it.copy(
                        activeTabId = newTab.id,
                        isSidebarOpen = canOpenSidebarNow(),
                        requestSidebarSearchFocus = canOpenSidebarNow(),
                        oneTimeSearchEngineId = searchEngineId,
                        isOneTimePrivateSearch = isPrivateSearch,
                        pendingCreatedTabs = (it.pendingCreatedTabs - latestDbTabIds) + (newTab.id to newTab)
                    )
                }
            } else {
                sessionState.update {
                    it.copy(
                        activeTabId = newTab.id,
                        isSidebarOpen = false,
                        isCenterTopSearchPopupVisible = true,
                        oneTimeSearchEngineId = searchEngineId,
                        isOneTimePrivateSearch = isPrivateSearch,
                        pendingCreatedTabs = (it.pendingCreatedTabs - latestDbTabIds) + (newTab.id to newTab)
                    )
                }
            }
            repository.saveLastSessionState(state.activeWorkspaceId, newTab.id)
        }
    }

    fun selectWorkspace(workspaceId: String) {
        hasSessionTabAction = true
        val currentTabs = uiState.value.allTabs
        val firstWorkspaceTab = currentTabs
            .filter { !it.isUnloaded && it.workspaceId == workspaceId && !it.isEssential }
            .maxByOrNull { it.lastAccessed }
            ?: currentTabs.firstOrNull { !it.isUnloaded && it.isEssential }

        val nextTabId = firstWorkspaceTab?.id ?: ""
        sessionState.update {
            it.copy(
                activeWorkspaceId = workspaceId,
                activeTabId = nextTabId,
                secondarySplitTabId = null,
                isSplitViewEnabled = false,
                focusedPane = FocusedPane.PRIMARY
            )
        }
        persistActiveSessionState(workspaceId, nextTabId)
    }

    fun createWorkspace(
        name: String,
        iconKey: String,
        accentThemeId: String,
        isPrivate: Boolean = false
    ) {
        val trimmed = name.trim().ifEmpty { if (isPrivate) "Private Space" else "Workspace" }
        val newId = "ws_${UUID.randomUUID().toString().take(8)}"
        val order = uiState.value.workspaces.size
        val workspace = WorkspaceEntity(
            id = newId,
            name = trimmed,
            iconKey = if (isPrivate) "private" else iconKey,
            accentThemeId = accentThemeId,
            sortOrder = order,
            isPrivate = isPrivate
        )
        val starterTab = TabEntity(
            id = "tab_${UUID.randomUUID().toString().take(8)}",
            workspaceId = newId,
            title = if (isPrivate) "Private Tab" else "New Tab",
            url = "zen://home",
            isPinned = false,
            isEssential = false,
            isPrivate = isPrivate
        )
        viewModelScope.launch {
            repository.insertWorkspace(workspace)
            repository.insertTab(starterTab)
            sessionState.update {
                it.copy(
                    activeWorkspaceId = newId,
                    activeTabId = starterTab.id,
                    activeSheet = ActiveModalSheet.NONE,
                    statusBannerMessage = if (isPrivate) "Opened Private Workspace" else null
                )
            }
        }
    }

    fun openOrSwitchToPrivateWorkspace() {
        val existingPrivateWs = uiState.value.workspaces.firstOrNull { it.isPrivate }
        if (existingPrivateWs != null) {
            selectWorkspace(existingPrivateWs.id)
            showBanner("Switched to Private Workspace")
        } else {
            createWorkspace(
                name = "Private",
                iconKey = "private",
                accentThemeId = ZenAccentTheme.MONO_OBSIDIAN.id,
                isPrivate = true
            )
        }
    }

    fun updateWorkspaceTheme(workspace: WorkspaceEntity, newAccentId: String) {
        viewModelScope.launch {
            repository.updateWorkspace(workspace.copy(accentThemeId = newAccentId))
        }
    }

    fun deleteWorkspace(workspaceId: String) {
        if (uiState.value.workspaces.size <= 1) return
        viewModelScope.launch {
            repository.deleteWorkspace(workspaceId)
        }
    }

    fun selectTab(tabId: String) {
        val state = uiState.value
        val targetTab = state.allTabs.find { it.id == tabId } ?: return

        // If user is currently in Split Screen Tab Selection Mode in the side panel:
        if (state.isSelectingSplitTabs) {
            toggleTabForSplitSelection(tabId)
            return
        }

        val nowMs = System.currentTimeMillis()
        val previousFocusedTab = state.focusedTab
        hasSessionTabAction = true
        val targetWsId = if (!targetTab.isEssential) targetTab.workspaceId else state.activeWorkspaceId
        repository.saveLastSessionStateImmediate(targetWsId, tabId)
        viewModelScope.launch {
            repository.saveLastSessionState(targetWsId, tabId)
            if (previousFocusedTab != null && previousFocusedTab.id != targetTab.id && !previousFocusedTab.isUnloaded) {
                repository.updateTab(previousFocusedTab.copy(lastAccessed = nowMs))
            }
            repository.updateTab(
                targetTab.copy(
                    isUnloaded = false,
                    lastAccessed = nowMs
                )
            )
        }

        sessionState.update { sess ->
            val updatedWorkspaceId = if (!targetTab.isEssential) targetTab.workspaceId else sess.activeWorkspaceId
            if (sess.isSplitViewEnabled && sess.focusedPane == FocusedPane.SECONDARY) {
                sess.copy(
                    secondarySplitTabId = tabId,
                    isSidebarOpen = false,
                    isSidebarBoxMode = false
                )
            } else {
                sess.copy(
                    activeWorkspaceId = updatedWorkspaceId,
                    activeTabId = tabId,
                    isSidebarOpen = false,
                    isSidebarBoxMode = false
                )
            }
        }
        noteTabSwitch()
        com.example.gecko.ZenGeckoManager.keepBackgroundSessionsActive()
    }

    fun toggleTabForSplitSelection(tabId: String) {
        val currentSelected = sessionState.value.selectedSplitTabIds.toMutableList()
        if (currentSelected.contains(tabId)) {
            currentSelected.remove(tabId)
        } else {
            if (currentSelected.size >= 2) {
                currentSelected.removeAt(0)
            }
            currentSelected.add(tabId)
        }

        if (currentSelected.size == 2) {
            // Two tabs selected -> immediately open Split View with those two tabs
            openSplitViewWithTabs(currentSelected[0], currentSelected[1])
        } else {
            sessionState.update {
                it.copy(selectedSplitTabIds = currentSelected)
            }
        }
    }

    fun confirmSplitSelectionWithHomepageIfSingle() {
        val state = uiState.value
        val selected = state.selectedSplitTabIds
        if (selected.isEmpty()) {
            val primaryId = state.activeTabId
            if (primaryId.isBlank()) {
                sessionState.update {
                    it.copy(
                        isSelectingSplitTabs = false,
                        selectedSplitTabIds = emptyList()
                    )
                }
                createNewTab("zen://home")
            } else {
                createHomepageAndOpenSplit(primaryId)
            }
        } else if (selected.size == 1) {
            createHomepageAndOpenSplit(selected[0])
        } else {
            openSplitViewWithTabs(selected[0], selected[1])
        }
    }

    fun cancelSplitTabSelection() {
        sessionState.update {
            it.copy(
                isSelectingSplitTabs = false,
                selectedSplitTabIds = emptyList()
            )
        }
    }

    private fun createHomepageAndOpenSplit(primaryTabId: String) {
        val state = uiState.value
        val maxSort = state.currentWorkspaceOpenTabs.maxOfOrNull { it.sortOrder } ?: 0
        val homeSplitTab = TabEntity(
            id = "tab_${UUID.randomUUID().toString().take(8)}",
            workspaceId = state.activeWorkspaceId,
            title = "New Tab",
            url = "zen://home",
            isPinned = false,
            isEssential = false,
            isPrivate = state.activeWorkspace?.isPrivate == true,
            sortOrder = maxSort + 1
        )
        viewModelScope.launch {
            repository.insertTab(homeSplitTab)
            sessionState.update {
                it.copy(
                    activeTabId = primaryTabId,
                    secondarySplitTabId = homeSplitTab.id,
                    isSplitViewEnabled = true,
                    isSelectingSplitTabs = false,
                    selectedSplitTabIds = emptyList(),
                    focusedPane = FocusedPane.SECONDARY,
                    activeSheet = ActiveModalSheet.NONE,
                    isSidebarOpen = false,
                    statusBannerMessage = "Split View opened with Homepage"
                )
            }
        }
    }

    fun openSplitViewWithTabs(primaryTabId: String, secondaryTabId: String) {
        if (primaryTabId == secondaryTabId) return
        val state = uiState.value
        val primaryTab = state.allTabs.find { it.id == primaryTabId }
        val secondaryTab = state.allTabs.find { it.id == secondaryTabId }

        viewModelScope.launch {
            primaryTab?.let {
                repository.updateTab(it.copy(isUnloaded = false, lastAccessed = System.currentTimeMillis()))
            }
            secondaryTab?.let {
                repository.updateTab(it.copy(isUnloaded = false, lastAccessed = System.currentTimeMillis()))
            }
        }

        sessionState.update {
            it.copy(
                activeTabId = primaryTabId,
                secondarySplitTabId = secondaryTabId,
                isSplitViewEnabled = true,
                isSelectingSplitTabs = false,
                selectedSplitTabIds = emptyList(),
                focusedPane = FocusedPane.SECONDARY,
                activeSheet = ActiveModalSheet.NONE,
                isSidebarOpen = false,
                statusBannerMessage = "Split View active • Double-tap any side to focus"
            )
        }
    }

    fun reorderTabs(fromTabId: String, toIndex: Int, isPinnedSection: Boolean) {
        val state = uiState.value
        val sectionTabs = (if (isPinnedSection) state.currentWorkspacePinnedTabs else state.currentWorkspaceOpenTabs)
            .toMutableList()
        val fromIndex = sectionTabs.indexOfFirst { it.id == fromTabId }
        if (fromIndex == -1) return
        val clampedTo = toIndex.coerceIn(0, sectionTabs.lastIndex)
        if (fromIndex == clampedTo) return

        val moved = sectionTabs.removeAt(fromIndex)
        sectionTabs.add(clampedTo, moved)

        val updatedTabs = sectionTabs.mapIndexed { idx, tab ->
            tab.copy(sortOrder = idx)
        }
        viewModelScope.launch {
            repository.updateTabs(updatedTabs)
        }
    }

    fun createNewTab(
        initialInput: String = "zen://home",
        pinToWorkspace: Boolean = false,
        isPrivate: Boolean = false,
        switchToTab: Boolean = true
    ) {
        hasSessionTabAction = true
        val state = uiState.value
        val effectivePrivate = isPrivate || (state.activeWorkspace?.isPrivate == true)
        val sanitized = ZenPrivacyEngine.resolveInputToUrl(
            rawInput = initialInput,
            privacyConfig = state.privacyConfig,
            isPrivateContext = effectivePrivate,
            customEngines = state.customSearchEngines,
            fakeSearchTrigger = state.sidebarConfig.fakeSearchQueryTrigger
        )
        val title = when {
            sanitized.finalUrl == "zen://home" -> if (effectivePrivate) "Private Tab" else "New Tab"
            else -> ZenPrivacyEngine.extractHostDisplay(sanitized.finalUrl)
        }
        val targetSortOrder = calculateNewTabSortOrder()
        val newTab = TabEntity(
            id = "tab_${UUID.randomUUID().toString().take(8)}",
            workspaceId = state.activeWorkspaceId,
            title = title,
            url = sanitized.finalUrl,
            isPinned = pinToWorkspace,
            isEssential = false,
            isPrivate = effectivePrivate,
            sortOrder = targetSortOrder,
            lastAccessed = System.currentTimeMillis()
        )
        val previousFocusedTab = state.focusedTab
        val nowMs = System.currentTimeMillis()
        viewModelScope.launch {
            if (switchToTab && previousFocusedTab != null && !previousFocusedTab.isUnloaded) {
                repository.updateTab(previousFocusedTab.copy(lastAccessed = nowMs))
            }
            repository.insertTab(newTab)
            recordSanitizationMetrics(sanitized.strippedParamsCount, sanitized.upgradedToHttps)
            if (switchToTab) {
                sessionState.update { sess ->
                    val nextPending = (sess.pendingCreatedTabs - latestDbTabIds) + (newTab.id to newTab)
                    if (sess.isSplitViewEnabled && sess.focusedPane == FocusedPane.SECONDARY) {
                        sess.copy(
                            secondarySplitTabId = newTab.id,
                            isSidebarOpen = false,
                            isSidebarBoxMode = false,
                            statusBannerMessage = if (effectivePrivate) "New Private Tab" else null,
                            pendingCreatedTabs = nextPending
                        )
                    } else {
                        sess.copy(
                            activeTabId = newTab.id,
                            isSidebarOpen = false,
                            isSidebarBoxMode = false,
                            statusBannerMessage = if (effectivePrivate) "New Private Tab" else null,
                            pendingCreatedTabs = nextPending
                        )
                    }
                }
                if (!(sessionState.value.isSplitViewEnabled && sessionState.value.focusedPane == FocusedPane.SECONDARY)) {
                    repository.saveLastSessionState(state.activeWorkspaceId, newTab.id)
                }
            } else {
                sessionState.update { sess ->
                    sess.copy(
                        pendingNewTabSwitchPrompt = NewTabSwitchPrompt(
                            tabId = newTab.id,
                            title = title,
                            url = sanitized.finalUrl
                        ),
                        pendingCreatedTabs = (sess.pendingCreatedTabs - latestDbTabIds) + (newTab.id to newTab)
                    )
                }
            }
        }
    }

    fun switchToPromptedNewTab() {
        val prompt = sessionState.value.pendingNewTabSwitchPrompt ?: return
        val state = uiState.value
        val previousFocusedTab = state.focusedTab
        val nowMs = System.currentTimeMillis()
        hasSessionTabAction = true
        if (previousFocusedTab != null && previousFocusedTab.id != prompt.tabId && !previousFocusedTab.isUnloaded) {
            viewModelScope.launch {
                repository.updateTab(previousFocusedTab.copy(lastAccessed = nowMs))
            }
        }
        sessionState.update { sess ->
            if (sess.isSplitViewEnabled && sess.focusedPane == FocusedPane.SECONDARY) {
                sess.copy(
                    secondarySplitTabId = prompt.tabId,
                    isSidebarOpen = false,
                    isSidebarBoxMode = false,
                    pendingNewTabSwitchPrompt = null
                )
            } else {
                sess.copy(
                    activeTabId = prompt.tabId,
                    isSidebarOpen = false,
                    isSidebarBoxMode = false,
                    pendingNewTabSwitchPrompt = null
                )
            }
        }
        val sessNow = sessionState.value
        if (!sessNow.isSplitViewEnabled || sessNow.focusedPane != FocusedPane.SECONDARY) {
            persistActiveSessionState(sessNow.activeWorkspaceId, prompt.tabId)
        }
    }

    fun dismissNewTabSwitchPrompt() {
        sessionState.update { it.copy(pendingNewTabSwitchPrompt = null) }
    }

    fun pendingNewTabSwitchPromptNow(): NewTabSwitchPrompt? =
        sessionState.value.pendingNewTabSwitchPrompt

    fun translateFocusedTab() {
        val tab = uiState.value.focusedTab
        if (tab == null || (!tab.url.startsWith("http://") && !tab.url.startsWith("https://"))) {
            showBanner("Open a webpage to translate")
            return
        }
        sessionState.update { it.copy(isSidebarOpen = false) }
        com.example.gecko.ZenGeckoManager.translateTabToEnglish(tab.id)
    }

    fun createNewTabInWorkspace(workspaceId: String) {
        hasSessionTabAction = true
        val state = uiState.value
        val ws = state.workspaces.find { it.id == workspaceId } ?: return
        val newTab = TabEntity(
            id = "tab_${UUID.randomUUID().toString().take(8)}",
            workspaceId = workspaceId,
            title = if (ws.isPrivate) "Private Tab" else "New Tab",
            url = "zen://home",
            isPinned = false,
            isEssential = false,
            isPrivate = ws.isPrivate,
            sortOrder = calculateNewTabSortOrder(),
            lastAccessed = System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.insertTab(newTab)
            sessionState.update { sess ->
                sess.copy(
                    activeWorkspaceId = workspaceId,
                    activeTabId = newTab.id,
                    isSidebarOpen = false,
                    isSidebarBoxMode = false,
                    pendingCreatedTabs = (sess.pendingCreatedTabs - latestDbTabIds) + (newTab.id to newTab)
                )
            }
            repository.saveLastSessionState(workspaceId, newTab.id)
        }
    }

    fun openLinkInNewTab(
        url: String,
        isPrivate: Boolean = false,
        forceSwitch: Boolean? = null
    ) {
        val shouldSwitch = forceSwitch ?: uiState.value.sidebarConfig.switchToNewTabImmediately
        createNewTab(
            initialInput = url,
            isPrivate = isPrivate,
            switchToTab = shouldSwitch
        )
    }

    fun updateSwitchToNewTabImmediately(enabled: Boolean) {
        updateSidebarConfig { it.copy(switchToNewTabImmediately = enabled) }
    }

    fun updateNewTabPosition(position: NewTabPosition) {
        updateSidebarConfig { it.copy(newTabPosition = position) }
    }

    fun duplicateTab(tab: TabEntity) {
        hasSessionTabAction = true
        val state = uiState.value
        val maxSort = (state.allTabs.maxOfOrNull { it.sortOrder } ?: 0) + 1
        val duplicatedTab = TabEntity(
            id = "tab_${UUID.randomUUID().toString().take(8)}",
            workspaceId = tab.workspaceId,
            title = tab.title,
            url = tab.url,
            isPinned = false,
            isEssential = false,
            isBookmarked = tab.isBookmarked,
            isUnloaded = false,
            isPrivate = tab.isPrivate,
            sortOrder = maxSort,
            lastAccessed = System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.insertTab(duplicatedTab)
            sessionState.update {
                it.copy(
                    activeTabId = duplicatedTab.id,
                    statusBannerMessage = "Duplicated '${tab.title.ifBlank { "Tab" }}'"
                )
            }
            repository.saveLastSessionState(duplicatedTab.workspaceId, duplicatedTab.id)
        }
    }

    fun deleteHistoryEntry(id: String) {
        viewModelScope.launch {
            repository.deleteHistoryEntry(id)
            showBanner("Removed history entry")
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearAllHistory()
            showBanner("Browsing history cleared")
        }
    }

    fun clearRecentHistory(hours: Int = 1) {
        viewModelScope.launch {
            val cutoff = System.currentTimeMillis() - (hours.coerceAtLeast(1) * 3_600_000L)
            repository.deleteHistorySince(cutoff)
            val label = if (hours <= 1) "last hour's history" else "last $hours hours' history"
            showBanner("Cleared $label")
        }
    }

    private val downloadEventMutex = kotlinx.coroutines.sync.Mutex()

    /** Live progress of a real download (list row + animated top-center popup pill). Events are applied in order. */
    fun onDownloadEvent(e: com.example.gecko.ZenDownloadEvent) {
        viewModelScope.launch {
            downloadEventMutex.withLock {
                if (e.state == "failed") {
                    repository.deleteDownloadItem(e.id)
                    sessionState.update { current ->
                        if (current.activeDownloadPill?.downloadId == e.id) {
                            current.copy(activeDownloadPill = null)
                        } else current
                    }
                    showBanner("Download failed: ${e.fileName}")
                    return@withLock
                }
                if (e.state == "cancelled") {
                    repository.deleteDownloadItem(e.id)
                    sessionState.update { current ->
                        if (current.activeDownloadPill?.downloadId == e.id) {
                            current.copy(activeDownloadPill = null)
                        } else current
                    }
                    showBanner("Download cancelled: ${e.fileName}")
                    return@withLock
                }
                val done = e.state == "completed"
                val paused = e.state == "paused"
                val pct = if (e.totalBytes > 0) ((e.downloadedBytes * 100) / e.totalBytes).toInt().coerceIn(0, 100) else 0
                val mappedStatus = when {
                    done -> "completed"
                    paused -> "paused"
                    else -> "downloading"
                }
                val resolvedMime = com.example.downloads.ZenDownloader.resolveDownloadMimeType(e.fileName, e.mimeType)
                val resolvedLocalUri = e.localUri.ifBlank {
                    com.example.downloads.ZenDownloader.getSavedUri(e.id).orEmpty()
                }
                repository.insertDownloadItem(
                    DownloadItemEntity(
                        id = e.id,
                        fileName = e.fileName,
                        url = e.url,
                        mimeType = resolvedMime,
                        totalBytes = e.totalBytes,
                        status = mappedStatus,
                        downloadedBytes = e.downloadedBytes,
                        speedBytesPerSec = if (paused || done) 0L else e.speedBytesPerSec,
                        etaSeconds = if (!done && !paused && e.speedBytesPerSec > 0 && e.totalBytes > e.downloadedBytes)
                            (e.totalBytes - e.downloadedBytes) / e.speedBytesPerSec else 0L,
                        totalSegments = 100,
                        completedSegments = if (done) 100 else pct,
                        isResumable = !done,
                        sourceDomain = runCatching { java.net.URI(e.url).host ?: "" }.getOrDefault(""),
                        localUri = resolvedLocalUri
                    )
                )

                val isFirstSeen = animatedDownloadIds.add(e.id)
                if (isFirstSeen && !paused) {
                    val (ox, oy) = consumePendingDownloadOrigin()
                    sessionState.update { current ->
                        current.copy(
                            statusBannerMessage = null,
                            activeDownloadPill = DownloadPillState(
                                triggerKey = System.nanoTime(),
                                downloadId = e.id,
                                fileName = e.fileName.ifBlank { "Download" },
                                mimeType = resolvedMime,
                                localUri = resolvedLocalUri,
                                downloadedBytes = e.downloadedBytes,
                                totalBytes = if (done && e.totalBytes <= 0L) e.downloadedBytes else e.totalBytes,
                                speedBytesPerSec = if (paused || done) 0L else e.speedBytesPerSec,
                                status = mappedStatus,
                                originScreenX = ox,
                                originScreenY = oy
                            )
                        )
                    }
                } else {
                    sessionState.update { current ->
                        val curPill = current.activeDownloadPill
                        if (curPill != null && curPill.downloadId == e.id) {
                            current.copy(
                                activeDownloadPill = curPill.copy(
                                    fileName = e.fileName.ifBlank { curPill.fileName },
                                    mimeType = resolvedMime.ifBlank { curPill.mimeType },
                                    localUri = resolvedLocalUri.ifBlank { curPill.localUri },
                                    downloadedBytes = e.downloadedBytes,
                                    totalBytes = if (e.totalBytes > 0L) e.totalBytes else if (done) e.downloadedBytes else curPill.totalBytes,
                                    speedBytesPerSec = if (paused || done) 0L else e.speedBytesPerSec,
                                    status = mappedStatus
                                )
                            )
                        } else current
                    }
                }
                if (done && sessionState.value.activeDownloadPill?.downloadId != e.id) {
                    showBanner("Downloaded ${e.fileName}")
                }
            }
        }
    }

    /** Closes every unpinned, non-essential tab of the current workspace (pinned and essential tabs are kept). */
    fun closeAllTabsInWorkspace() {
        hasSessionTabAction = true
        val state = uiState.value
        val ids = state.allTabs.filter {
            it.workspaceId == state.activeWorkspaceId && !it.isEssential && !it.isPinned
        }.map { it.id }
        if (ids.isEmpty()) return
        val idsSet = ids.toSet()
        ids.forEach {
            tabHistoryStacks.remove(it)
            tabForwardStacks.remove(it)
            pendingLoginAttempts.remove(it)
            com.example.gecko.ZenGeckoManager.removeSession(it)
            com.example.ui.components.ZenWebViewManager.remove(it)
        }
        val survivingFallback = state.allTabs
            .filter {
                it.id !in idsSet &&
                    !it.isUnloaded &&
                    (it.workspaceId == state.activeWorkspaceId || it.isEssential)
            }
            .maxByOrNull { it.lastAccessed }
        var resolvedNextWs = state.activeWorkspaceId
        var resolvedNextTab = ""
        sessionState.update { sess ->
            val nextActive = if (sess.activeTabId in idsSet || sess.activeTabId.isBlank()) {
                survivingFallback?.id ?: ""
            } else sess.activeTabId
            resolvedNextWs = sess.activeWorkspaceId
            resolvedNextTab = nextActive
            val secondaryClosed = sess.secondarySplitTabId != null && sess.secondarySplitTabId in idsSet
            val primaryClosed = sess.activeTabId in idsSet
            val nextSecondary = when {
                secondaryClosed -> null
                sess.secondarySplitTabId == nextActive -> null
                else -> sess.secondarySplitTabId
            }
            sess.copy(
                activeTabId = nextActive,
                isSplitViewEnabled = if (primaryClosed || nextSecondary == null) false else sess.isSplitViewEnabled,
                secondarySplitTabId = if (primaryClosed) null else nextSecondary,
                focusedPane = if (primaryClosed || nextSecondary == null) FocusedPane.PRIMARY else sess.focusedPane,
                desktopModeTabIds = sess.desktopModeTabIds - idsSet,
                pendingCreatedTabs = sess.pendingCreatedTabs - idsSet
            )
        }
        persistActiveSessionState(resolvedNextWs, resolvedNextTab)
        viewModelScope.launch {
            ids.forEach { repository.deleteTab(it) }
            showBanner("Closed ${ids.size} unpinned tabs")
        }
    }

    fun addDownloadItem(fileName: String, url: String, mimeType: String, totalBytes: Long) {
        viewModelScope.launch {
            repository.insertDownloadItem(
                DownloadItemEntity(
                    id = "dl_${UUID.randomUUID().toString().take(8)}",
                    fileName = fileName,
                    url = url,
                    mimeType = mimeType,
                    timestamp = System.currentTimeMillis(),
                    totalBytes = totalBytes,
                    status = "completed"
                )
            )
            showBanner("Downloaded $fileName")
        }
    }

    fun deleteDownloadItem(id: String) {
        viewModelScope.launch {
            repository.deleteDownloadItem(id)
            showBanner("Removed download item")
        }
    }

    fun clearAllDownloads() {
        viewModelScope.launch {
            repository.clearAllDownloads()
            showBanner("Downloads list cleared")
        }
    }

    private suspend fun fetchOfflineHtmlFallback(url: String, title: String): String = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (java.net.URL(url).openConnection() as java.net.HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 15_000
                setRequestProperty("User-Agent", "Mozilla/5.0 (Android) ZenBrowser")
                instanceFollowRedirects = true
            }
            if (conn.responseCode in 200..299) {
                conn.inputStream.bufferedReader(Charsets.UTF_8).use { reader ->
                    val sb = StringBuilder()
                    val buf = CharArray(8192)
                    var total = 0
                    while (total < 2_000_000) {
                        val n = reader.read(buf)
                        if (n < 0) break
                        sb.append(buf, 0, n)
                        total += n
                    }
                    sb.toString()
                }
            } else ""
        }.getOrDefault("").ifBlank {
            "<!DOCTYPE html><html><head><meta charset=\"utf-8\"><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"><title>${title}</title></head><body style=\"background:#101014;color:#f4f4f6;font-family:sans-serif;padding:24px\"><h2>${title}</h2><p style=\"color:#a1a1aa\">Saved reference for <a href=\"${url}\" style=\"color:#818cf8\">${url}</a></p></body></html>"
        }
    }

    fun saveCurrentPageForOffline(tabId: String, htmlContent: String) {
        val state = uiState.value
        val tab = state.allTabs.find { it.id == tabId } ?: state.focusedTab ?: return
        if (tab.url.isBlank() || tab.url.startsWith("zen://")) {
            showBanner("Cannot save system page for offline reading")
            return
        }
        val cleanTitle = tab.title.ifBlank { ZenPrivacyEngine.extractHostDisplay(tab.url) }
        viewModelScope.launch {
            val resolvedHtml = htmlContent.ifBlank { fetchOfflineHtmlFallback(tab.url, cleanTitle) }
            val bytes = resolvedHtml.toByteArray(Charsets.UTF_8)
            val pageId = "off_${UUID.randomUUID().toString().take(8)}"
            val page = OfflinePageEntity(
                id = pageId,
                title = cleanTitle,
                url = tab.url,
                htmlContent = resolvedHtml,
                timestamp = System.currentTimeMillis(),
                sizeBytes = bytes.size.toLong()
            )
            repository.insertOfflinePage(page)
            showBanner("Saved '$cleanTitle' for offline reading")
        }
    }

    fun saveTabForOffline(tab: TabEntity, htmlContent: String = "") {
        if (tab.url.isBlank() || tab.url.startsWith("zen://")) {
            showBanner("Cannot save system page for offline reading")
            return
        }
        val cleanTitle = tab.title.ifBlank { ZenPrivacyEngine.extractHostDisplay(tab.url) }
        viewModelScope.launch {
            val resolvedHtml = htmlContent.ifBlank { fetchOfflineHtmlFallback(tab.url, cleanTitle) }
            val bytes = resolvedHtml.toByteArray(Charsets.UTF_8)
            val pageId = "off_${UUID.randomUUID().toString().take(8)}"
            val page = OfflinePageEntity(
                id = pageId,
                title = cleanTitle,
                url = tab.url,
                htmlContent = resolvedHtml,
                timestamp = System.currentTimeMillis(),
                sizeBytes = if (bytes.isNotEmpty()) bytes.size.toLong() else tab.url.length.toLong()
            )
            repository.insertOfflinePage(page)
            showBanner("Saved '$cleanTitle' for offline reading")
        }
    }

    fun deleteOfflinePage(id: String) {
        viewModelScope.launch {
            repository.deleteOfflinePage(id)
            showBanner("Removed offline page")
        }
    }

    fun insertPassword(password: PasswordEntity) {
        viewModelScope.launch {
            repository.insertPassword(password)
            showBanner("Saved login details for ${password.domain}")
        }
    }

    fun deletePassword(id: String) {
        viewModelScope.launch {
            repository.deletePassword(id)
            showBanner("Removed password")
        }
    }

    fun clearAllPasswords() {
        viewModelScope.launch {
            repository.clearAllPasswords()
            showBanner("Cleared all saved passwords")
        }
    }

    fun clearAllOfflinePages() {
        viewModelScope.launch {
            repository.clearAllOfflinePages()
            showBanner("Cleared offline pages")
        }
    }

    fun openOfflinePage(page: OfflinePageEntity) {
        val targetUrl = "zen://offline?id=${page.id}"
        createNewTab(initialInput = targetUrl, switchToTab = true)
    }

    fun handleNewTabSwipeGesture(isLeftSwipe: Boolean) {
        val cfg = localSidebarConfig.value
        val action = if (isLeftSwipe) cfg.newTabSwipeLeftAction else cfg.newTabSwipeRightAction
        when (action) {
            NewTabSwipeGestureAction.OPEN_PRIVATE_TAB -> createNewTab(
                initialInput = "zen://home",
                isPrivate = true
            )
            NewTabSwipeGestureAction.OPEN_PRIVATE_WORKSPACE -> openOrSwitchToPrivateWorkspace()
            NewTabSwipeGestureAction.OPEN_NORMAL_TAB -> createNewTab(
                initialInput = "zen://home",
                isPrivate = false
            )
            NewTabSwipeGestureAction.NONE -> {}
        }
    }

    fun performTabSwipeAction(tab: TabEntity, isRightSwipe: Boolean) {
        val cfg = localSidebarConfig.value
        val rawAction = if (isRightSwipe) cfg.tabSwipeRightAction else cfg.tabSwipeLeftAction
        // Pinned tabs unload instead of closing when swiped
        val action = if (tab.isPinned && rawAction == TabSwipeAction.CLOSE) {
            TabSwipeAction.UNLOAD
        } else {
            rawAction
        }
        when (action) {
            TabSwipeAction.UNLOAD -> unloadTab(tab)
            TabSwipeAction.CLOSE -> closeTab(tab.id)
            TabSwipeAction.PIN -> togglePinTab(tab)
            TabSwipeAction.BOOKMARK -> toggleBookmarkTab(tab)
            TabSwipeAction.ESSENTIAL -> toggleEssentialTab(tab)
            TabSwipeAction.NONE -> {}
        }
    }

    fun unloadTab(tab: TabEntity) {
        hasSessionTabAction = true
        val state = uiState.value
        val activeWorkspaceTabs = state.allTabs.filter {
            it.id != tab.id &&
                !it.isUnloaded &&
                (it.workspaceId == state.activeWorkspaceId || it.isEssential)
        }
        val fallbackNonUnloadedTab = activeWorkspaceTabs
            .filter { !it.isEssential }
            .maxByOrNull { it.lastAccessed }
            ?: activeWorkspaceTabs.maxByOrNull { it.lastAccessed }

        val isPrimaryBeingUnloaded = state.activeTabId == tab.id || state.activePrimaryTab?.id == tab.id
        val isSecondaryBeingUnloaded = state.isSplitViewEnabled && state.secondarySplitTabId == tab.id

        if (isPrimaryBeingUnloaded || isSecondaryBeingUnloaded) {
            if (fallbackNonUnloadedTab != null) {
                var nextWsToPersist = state.activeWorkspaceId
                var nextTabToPersist = state.activeTabId
                sessionState.update { sess ->
                    val nextPending = if (tab.id in sess.pendingCreatedTabs) {
                        sess.pendingCreatedTabs + (tab.id to tab.copy(isUnloaded = true))
                    } else sess.pendingCreatedTabs
                    val nextWsId = if (!fallbackNonUnloadedTab.isEssential) {
                        fallbackNonUnloadedTab.workspaceId
                    } else {
                        sess.activeWorkspaceId
                    }
                    if (isSecondaryBeingUnloaded && !isPrimaryBeingUnloaded) {
                        nextWsToPersist = sess.activeWorkspaceId
                        nextTabToPersist = sess.activeTabId
                        val altSecondary = activeWorkspaceTabs.firstOrNull { it.id != sess.activeTabId }
                        if (altSecondary != null) {
                            sess.copy(
                                secondarySplitTabId = altSecondary.id,
                                pendingCreatedTabs = nextPending,
                                statusBannerMessage = "Tab unloaded • Switched to '${altSecondary.title}'"
                            )
                        } else {
                            sess.copy(
                                secondarySplitTabId = null,
                                isSplitViewEnabled = false,
                                focusedPane = FocusedPane.PRIMARY,
                                pendingCreatedTabs = nextPending,
                                statusBannerMessage = "Tab unloaded • Switched to '${state.activePrimaryTab?.title ?: "Active Tab"}'"
                            )
                        }
                    } else {
                        nextWsToPersist = nextWsId
                        nextTabToPersist = fallbackNonUnloadedTab.id
                        val nextSecondary = if (sess.secondarySplitTabId == fallbackNonUnloadedTab.id) {
                            null
                        } else {
                            sess.secondarySplitTabId
                        }
                        sess.copy(
                            activeWorkspaceId = nextWsId,
                            activeTabId = fallbackNonUnloadedTab.id,
                            secondarySplitTabId = nextSecondary,
                            isSplitViewEnabled = sess.isSplitViewEnabled && nextSecondary != null,
                            focusedPane = if (!sess.isSplitViewEnabled || nextSecondary == null) FocusedPane.PRIMARY else sess.focusedPane,
                            pendingCreatedTabs = nextPending,
                            statusBannerMessage = "Tab unloaded • Switched to '${fallbackNonUnloadedTab.title}'"
                        )
                    }
                }
                persistActiveSessionState(nextWsToPersist, nextTabToPersist)
            } else {
                // No other loaded tabs in workspace -> default to Home Screen without opening unloaded tabs or creating a new tab
                var nextWsToPersist = state.activeWorkspaceId
                var nextTabToPersist = state.activeTabId
                sessionState.update { sess ->
                    val nextPending = if (tab.id in sess.pendingCreatedTabs) {
                        sess.pendingCreatedTabs + (tab.id to tab.copy(isUnloaded = true))
                    } else sess.pendingCreatedTabs
                    if (isSecondaryBeingUnloaded && !isPrimaryBeingUnloaded) {
                        nextWsToPersist = sess.activeWorkspaceId
                        nextTabToPersist = sess.activeTabId
                        sess.copy(
                            secondarySplitTabId = null,
                            isSplitViewEnabled = false,
                            focusedPane = FocusedPane.PRIMARY,
                            pendingCreatedTabs = nextPending,
                            statusBannerMessage = "Tab unloaded"
                        )
                    } else {
                        nextWsToPersist = sess.activeWorkspaceId
                        nextTabToPersist = ""
                        sess.copy(
                            activeTabId = "",
                            secondarySplitTabId = null,
                            isSplitViewEnabled = false,
                            focusedPane = FocusedPane.PRIMARY,
                            pendingCreatedTabs = nextPending,
                            statusBannerMessage = "All tabs unloaded • Returned to Home Screen"
                        )
                    }
                }
                persistActiveSessionState(nextWsToPersist, nextTabToPersist)
            }
        } else {
            sessionState.update { sess ->
                if (tab.id in sess.pendingCreatedTabs) {
                    sess.copy(pendingCreatedTabs = sess.pendingCreatedTabs + (tab.id to tab.copy(isUnloaded = true)))
                } else sess
            }
            showBanner("Tab unloaded to save memory")
        }

        viewModelScope.launch {
            com.example.gecko.ZenGeckoManager.removeSession(tab.id)
            com.example.ui.components.ZenWebViewManager.remove(tab.id)
            repository.updateTab(tab.copy(isUnloaded = true))
        }
    }

    fun toggleBookmarkTab(tab: TabEntity) {
        viewModelScope.launch {
            val next = !tab.isBookmarked
            repository.updateTab(tab.copy(isBookmarked = next))
            showBanner(if (next) "Bookmarked '${tab.title}'" else "Removed bookmark")
        }
    }

    fun moveTabToWorkspace(tab: TabEntity, targetWorkspaceId: String) {
        val targetWs = uiState.value.workspaces.find { it.id == targetWorkspaceId } ?: return
        viewModelScope.launch {
            repository.updateTab(
                tab.copy(
                    workspaceId = targetWorkspaceId,
                    isEssential = false,
                    isPrivate = tab.isPrivate || targetWs.isPrivate
                )
            )
            showBanner("Moved tab to ${targetWs.name}")
        }
    }

    fun addEssentialSite(title: String, rawUrl: String) {
        val state = uiState.value
        val sanitized = ZenPrivacyEngine.resolveInputToUrl(
            rawInput = rawUrl,
            privacyConfig = state.privacyConfig,
            isPrivateContext = false,
            customEngines = state.customSearchEngines
        )
        val cleanTitle = title.trim().ifEmpty {
            ZenPrivacyEngine.extractHostDisplay(sanitized.finalUrl)
        }
        val essentialTab = TabEntity(
            id = "tab_ess_${UUID.randomUUID().toString().take(8)}",
            workspaceId = state.activeWorkspaceId,
            title = cleanTitle,
            url = sanitized.finalUrl,
            isPinned = false,
            isEssential = true,
            lastAccessed = System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.insertTab(essentialTab)
            showBanner("Added '$cleanTitle' to Essentials")
        }
    }

    fun removeEssentialSite(tab: TabEntity) {
        viewModelScope.launch {
            repository.deleteTab(tab.id)
            showBanner("Removed '${tab.title}' from Essentials")
        }
    }

    fun addHomeShortcut(title: String, rawUrl: String) {
        val cleanUrl = rawUrl.trim().let {
            if (!it.startsWith("http://") && !it.startsWith("https://")) "https://$it" else it
        }
        val cleanTitle = title.trim().ifEmpty { ZenPrivacyEngine.extractHostDisplay(cleanUrl) }
        val shortcut = HomeShortcutEntity(
            id = "sc_${UUID.randomUUID().toString().take(8)}",
            title = cleanTitle,
            url = cleanUrl,
            sortOrder = uiState.value.homeShortcuts.size
        )
        viewModelScope.launch {
            repository.insertHomeShortcut(shortcut)
        }
    }

    fun updateHomeShortcut(shortcut: HomeShortcutEntity, newTitle: String, newUrl: String) {
        val cleanUrl = newUrl.trim().let {
            if (!it.startsWith("http://") && !it.startsWith("https://")) "https://$it" else it
        }
        val cleanTitle = newTitle.trim().ifEmpty { ZenPrivacyEngine.extractHostDisplay(cleanUrl) }
        viewModelScope.launch {
            repository.updateHomeShortcut(shortcut.copy(title = cleanTitle, url = cleanUrl))
        }
    }

    fun deleteHomeShortcut(shortcutId: String) {
        viewModelScope.launch {
            repository.deleteHomeShortcut(shortcutId)
        }
    }

    private var lastMediaPlayingAt = 0L
    private var lastExplicitUserPauseAt = 0L

    fun noteTabSwitch() {
        com.example.gecko.ZenGeckoManager.noteTabSwitch()
    }

    fun noteUserMediaPause() {
        lastExplicitUserPauseAt = System.currentTimeMillis()
        com.example.gecko.ZenGeckoManager.noteUserMediaPause()
    }

    fun wasUserMediaPausedRecently(): Boolean =
        (System.currentTimeMillis() - lastExplicitUserPauseAt) < 2000L

    fun shouldAutoResumeMediaOnPip(): Boolean {
        val now = System.currentTimeMillis()
        val wasRecentlyPlaying = sessionState.value.mediaPlaybackState.isPlaying || (now - lastMediaPlayingAt < 4500L)
        val userPausedRecently = (now - lastExplicitUserPauseAt) < 2000L
        return wasRecentlyPlaying && !userPausedRecently
    }

    fun updateMediaPlaybackState(
        isActive: Boolean,
        isPlaying: Boolean,
        title: String,
        domain: String,
        tabId: String,
        artwork: android.graphics.Bitmap? = null,
        artworkUrl: String = ""
    ) {
        if (isPlaying) {
            lastMediaPlayingAt = System.currentTimeMillis()
        }
        sessionState.update { current ->
            val previous = current.mediaPlaybackState
            val effectiveTabId = tabId.ifBlank { previous.tabId }.ifBlank { current.activeTabId }

            // If another tab reports idle/no media while we have an active media session on a different tab,
            // ignore the idle report so background tabs or newly selected tabs don't kill playback state.
            if (previous.isActive && previous.tabId.isNotBlank() &&
                effectiveTabId.isNotBlank() && previous.tabId != effectiveTabId && !isPlaying
            ) {
                return@update current
            }

            // Keep the media bar/session active when paused or when DOM polling temporarily misses the element.
            val resolvedActive = when {
                isActive -> true
                isPlaying -> true
                previous.isActive && (previous.tabId == effectiveTabId || previous.tabId.isBlank()) -> true
                else -> false
            }

            // Stabilize title to avoid title jitter causing repeated notification re-draws
            val resolvedTitle = when {
                title.isNotBlank() && !title.equals("YouTube", ignoreCase = true) && !title.equals(domain, ignoreCase = true) -> title
                previous.title.isNotBlank() && !previous.title.equals("YouTube", ignoreCase = true) && !previous.title.equals(domain, ignoreCase = true) -> previous.title
                title.isNotBlank() -> title
                previous.title.isNotBlank() -> previous.title
                else -> domain.ifBlank { "Zen Browser" }
            }

            val resolvedDomain = domain.ifBlank { previous.domain }
            val resolvedArtworkUrl = artworkUrl.ifBlank { previous.artworkUrl }
            val resolvedArtwork = artwork ?: previous.artwork

            if (previous.isActive == resolvedActive &&
                previous.isPlaying == isPlaying &&
                previous.title == resolvedTitle &&
                previous.domain == resolvedDomain &&
                previous.tabId == effectiveTabId &&
                previous.artworkUrl == resolvedArtworkUrl &&
                previous.artwork === resolvedArtwork
            ) {
                return@update current
            }

            current.copy(
                mediaPlaybackState = MediaPlaybackState(
                    isActive = resolvedActive,
                    isPlaying = isPlaying,
                    isMuted = if (previous.tabId.isNotBlank() && effectiveTabId.isNotBlank() && previous.tabId != effectiveTabId) false else previous.isMuted,
                    title = resolvedTitle,
                    domain = resolvedDomain,
                    tabId = effectiveTabId,
                    artworkUrl = resolvedArtworkUrl,
                    artwork = resolvedArtwork
                )
            )
        }
    }

    fun setMediaMuted(muted: Boolean) {
        sessionState.update { it.copy(mediaPlaybackState = it.mediaPlaybackState.copy(isMuted = muted)) }
    }

    fun dismissMediaPlaybackBar() {
        sessionState.update {
            it.copy(mediaPlaybackState = MediaPlaybackState(isActive = false, isPlaying = false))
        }
    }

    fun setConvertTsEnabled(enabled: Boolean) {
        sessionState.update { it.copy(isConvertTsEnabled = enabled) }
    }

    fun detectMediaForTab(url: String) {
        val tabId = uiState.value.focusedTab?.id ?: ""
        if (url.isNotBlank() && tabId.isNotBlank()) {
            val lower = url.lowercase()
            if (lower.contains(".m3u8") || lower.contains(".mpd") || lower.endsWith(".mp4") ||
                lower.endsWith(".webm") || lower.endsWith(".mp3") || lower.endsWith(".m4a")
            ) {
                com.example.mediacapture.ZenMediaSniffer.recordCandidate(tabId, url)
            }
        }
        viewModelScope.launch {
            val inspected = if (tabId.isNotBlank()) {
                com.example.mediacapture.ZenMediaSniffer.inspectStreamsForTab(tabId)
            } else {
                emptyList()
            }
            sessionState.update { it.copy(detectedMediaStreams = inspected) }
        }
    }

    fun addDownloadFromMediaStream(stream: com.example.data.DetectedMediaStream) {
        if (stream.url.startsWith("http://", ignoreCase = true) ||
            stream.url.startsWith("https://", ignoreCase = true)
        ) {
            com.example.gecko.ZenGeckoManager.downloadUrl(stream.url)
            openSheet(ActiveModalSheet.ADVANCED_DOWNLOAD_MANAGER)
            showBanner("Started downloading ${stream.resolution}")
            return
        }
        viewModelScope.launch {
            val title = uiState.value.mediaPlaybackState.title.ifBlank { "Media_Video_Stream.mp4" }
            val domain = runCatching { java.net.URI(stream.url).host ?: "media" }.getOrDefault("media")
            val newDownload = DownloadItemEntity(
                id = UUID.randomUUID().toString(),
                fileName = if (title.endsWith(".mp4") || title.endsWith(".m3u8")) title else "$title.mp4",
                url = stream.url,
                mimeType = stream.mimeType,
                timestamp = System.currentTimeMillis(),
                totalBytes = 0L,
                status = "DOWNLOADING",
                downloadedBytes = 0L,
                speedBytesPerSec = 0L,
                etaSeconds = 0L,
                totalSegments = stream.segmentsCount,
                completedSegments = 0,
                isResumable = true,
                isWifiOnly = false,
                speedLimitKbps = 0L,
                sourceDomain = domain,
                avgSpeedMbps = 0f,
                peakSpeedMbps = 0f
            )
            repository.insertDownloadItem(newDownload)
            openSheet(ActiveModalSheet.ADVANCED_DOWNLOAD_MANAGER)
        }
    }

    fun startDownload(id: String) {
        viewModelScope.launch {
            val item = uiState.value.downloadItems.find { it.id == id } ?: return@launch
            com.example.gecko.ZenGeckoManager.resumeDownload(id, item.url)
            repository.insertDownloadItem(item.copy(status = "downloading"))
        }
    }

    fun pauseDownload(id: String) {
        com.example.gecko.ZenGeckoManager.pauseDownload(id)
        viewModelScope.launch {
            val item = uiState.value.downloadItems.find { it.id == id } ?: return@launch
            repository.insertDownloadItem(item.copy(status = "paused", speedBytesPerSec = 0L, etaSeconds = 0L))
        }
    }

    fun resumeDownload(id: String) {
        val item = uiState.value.downloadItems.find { it.id == id }
        com.example.gecko.ZenGeckoManager.resumeDownload(id, item?.url)
        viewModelScope.launch {
            if (item != null) {
                repository.insertDownloadItem(item.copy(status = "downloading"))
            }
        }
    }

    fun cancelDownload(id: String) {
        com.example.gecko.ZenGeckoManager.cancelDownload(id)
        viewModelScope.launch {
            repository.deleteDownloadItem(id)
            showBanner("Download cancelled")
        }
    }

    fun addCustomDownload(fileName: String, url: String, totalBytes: Long, totalSegments: Int) {
        viewModelScope.launch {
            val domain = runCatching { java.net.URI(url).host ?: "web" }.getOrDefault("web")
            val newDownload = DownloadItemEntity(
                id = UUID.randomUUID().toString(),
                fileName = fileName.ifBlank { "file_" + System.currentTimeMillis() },
                url = url,
                mimeType = "application/octet-stream",
                timestamp = System.currentTimeMillis(),
                totalBytes = if (totalBytes > 0) totalBytes else 525860864L,
                status = "DOWNLOADING",
                downloadedBytes = 0L,
                speedBytesPerSec = 21181235L,
                etaSeconds = 88L,
                totalSegments = if (totalSegments > 0) totalSegments else 501,
                completedSegments = 0,
                isResumable = true,
                isWifiOnly = false,
                speedLimitKbps = 0L,
                sourceDomain = domain,
                avgSpeedMbps = 4.4f,
                peakSpeedMbps = 15.3f
            )
            repository.insertDownloadItem(newDownload)
        }
    }

    fun setPictureInPictureMode(inPip: Boolean) {
        suppressSidebarOpenUntil = maxOf(
            suppressSidebarOpenUntil,
            System.currentTimeMillis() + 2600L
        )
        com.example.gecko.ZenGeckoManager.isInPipMode = inPip
        sessionState.update {
            it.copy(
                isInPictureInPictureMode = inPip,
                isSidebarOpen = false,
                isSidebarBoxMode = false,
                isBoxFullscreen = false,
                isAiFullscreen = false,
                requestSidebarSearchFocus = false
            )
        }
    }

    fun setAppLocked(locked: Boolean) {
        if (!locked) {
            lastBackgroundedAtMs = 0L
        }
        sessionState.update { it.copy(isAppLocked = locked) }
    }

    fun updateBiometricLockEnabled(enabled: Boolean) {
        updateSidebarConfig { it.copy(biometricLockEnabled = enabled) }
        if (!enabled) {
            setAppLocked(false)
        }
    }

    fun updateBiometricGracePeriod(period: BiometricGracePeriod) {
        updateSidebarConfig { it.copy(biometricGracePeriod = period) }
    }

    fun updateDataSaverEnabled(enabled: Boolean) {
        updateSidebarConfig { it.copy(dataSaverEnabled = enabled) }
    }

    fun setImportTabsDialogVisible(visible: Boolean) {
        sessionState.update { it.copy(isImportTabsDialogVisible = visible) }
    }

    fun importTabs(
        tabs: List<com.example.tabs.ImportedTab>,
        targetWorkspaceId: String? = null,
        switchToFirst: Boolean = false
    ) {
        if (tabs.isEmpty()) return
        viewModelScope.launch {
            val targetWsId = targetWorkspaceId ?: uiState.value.activeWorkspaceId
            var firstTabId: String? = null
            var currentSort = calculateNewTabSortOrder()
            for ((index, imp) in tabs.withIndex()) {
                val sanitized = ZenPrivacyEngine.resolveInputToUrl(
                    rawInput = imp.url,
                    privacyConfig = uiState.value.privacyConfig,
                    isPrivateContext = false,
                    customEngines = uiState.value.customSearchEngines,
                    fakeSearchTrigger = uiState.value.sidebarConfig.fakeSearchQueryTrigger
                )
                val tabId = "tab_${UUID.randomUUID().toString().take(8)}"
                if (index == 0) firstTabId = tabId
                val tab = TabEntity(
                    id = tabId,
                    workspaceId = targetWsId,
                    title = imp.title.ifBlank { ZenPrivacyEngine.extractHostDisplay(sanitized.finalUrl) },
                    url = sanitized.finalUrl,
                    isPinned = false,
                    isEssential = false,
                    isPrivate = false,
                    sortOrder = currentSort++,
                    lastAccessed = System.currentTimeMillis()
                )
                repository.insertTab(tab)
            }
            sessionState.update { sess ->
                if (switchToFirst && firstTabId != null) {
                    sess.copy(
                        activeTabId = firstTabId,
                        isImportTabsDialogVisible = false,
                        statusBannerMessage = "Imported ${tabs.size} tabs"
                    )
                } else {
                    sess.copy(
                        isImportTabsDialogVisible = false,
                        statusBannerMessage = "Imported ${tabs.size} tabs"
                    )
                }
            }
        }
    }

    fun importBrowserData(
        result: com.example.importer.BrowserExtractionResult,
        includePasswords: Boolean,
        includeBookmarks: Boolean,
        includeTabs: Boolean,
        includeHistory: Boolean,
        targetWorkspaceId: String? = null
    ) {
        viewModelScope.launch {
            val targetWsId = targetWorkspaceId ?: uiState.value.activeWorkspaceId
            var currentSort = calculateNewTabSortOrder()
            var pwCount = 0
            var bmCount = 0
            var tabCount = 0
            var histCount = 0
            var firstTabId: String? = null

            if (includePasswords) {
                for (pw in result.passwords) {
                    if (pw.username.isBlank() || pw.password.isBlank()) continue
                    repository.insertPassword(
                        PasswordEntity(
                            id = "pw_${UUID.randomUUID().toString().take(8)}",
                            domain = pw.domain,
                            url = pw.url,
                            username = pw.username,
                            password = pw.password
                        )
                    )
                    pwCount++
                }
            }

            if (includeBookmarks) {
                val existingBookmarkUrls = uiState.value.allTabs
                    .filter { it.isBookmarked }
                    .map { it.url.trimEnd('/').lowercase() }
                    .toHashSet()
                for (bm in result.bookmarks) {
                    val sanitized = ZenPrivacyEngine.resolveInputToUrl(
                        rawInput = bm.url,
                        privacyConfig = uiState.value.privacyConfig,
                        isPrivateContext = false,
                        customEngines = uiState.value.customSearchEngines,
                        fakeSearchTrigger = uiState.value.sidebarConfig.fakeSearchQueryTrigger
                    )
                    val norm = sanitized.finalUrl.trimEnd('/').lowercase()
                    if (!existingBookmarkUrls.add(norm)) continue
                    repository.insertTab(
                        TabEntity(
                            id = "bm_${UUID.randomUUID().toString().take(8)}",
                            workspaceId = targetWsId,
                            title = bm.title.ifBlank { ZenPrivacyEngine.extractHostDisplay(sanitized.finalUrl) },
                            url = sanitized.finalUrl,
                            isPinned = false,
                            isEssential = false,
                            isBookmarked = true,
                            isUnloaded = true,
                            isPrivate = false,
                            sortOrder = currentSort++,
                            lastAccessed = System.currentTimeMillis()
                        )
                    )
                    bmCount++
                }
            }

            if (includeTabs) {
                for ((index, imp) in result.tabs.withIndex()) {
                    val sanitized = ZenPrivacyEngine.resolveInputToUrl(
                        rawInput = imp.url,
                        privacyConfig = uiState.value.privacyConfig,
                        isPrivateContext = false,
                        customEngines = uiState.value.customSearchEngines,
                        fakeSearchTrigger = uiState.value.sidebarConfig.fakeSearchQueryTrigger
                    )
                    val tabId = "tab_${UUID.randomUUID().toString().take(8)}"
                    if (index == 0) firstTabId = tabId
                    repository.insertTab(
                        TabEntity(
                            id = tabId,
                            workspaceId = targetWsId,
                            title = imp.title.ifBlank { ZenPrivacyEngine.extractHostDisplay(sanitized.finalUrl) },
                            url = sanitized.finalUrl,
                            isPinned = false,
                            isEssential = false,
                            isBookmarked = false,
                            isUnloaded = false,
                            isPrivate = false,
                            sortOrder = currentSort++,
                            lastAccessed = System.currentTimeMillis()
                        )
                    )
                    tabCount++
                }
            }

            if (includeHistory) {
                for (entry in result.history) {
                    val sanitized = ZenPrivacyEngine.resolveInputToUrl(
                        rawInput = entry.url,
                        privacyConfig = uiState.value.privacyConfig,
                        isPrivateContext = false,
                        customEngines = uiState.value.customSearchEngines,
                        fakeSearchTrigger = uiState.value.sidebarConfig.fakeSearchQueryTrigger
                    )
                    repository.insertHistoryEntry(
                        HistoryEntryEntity(
                            id = "hist_${UUID.randomUUID().toString().take(8)}",
                            url = sanitized.finalUrl,
                            title = entry.title.ifBlank { ZenPrivacyEngine.extractHostDisplay(sanitized.finalUrl) },
                            timestamp = entry.visitedAt
                        )
                    )
                    histCount++
                }
            }

            val parts = buildList {
                if (pwCount > 0) add("$pwCount passwords")
                if (bmCount > 0) add("$bmCount bookmarks")
                if (tabCount > 0) add("$tabCount tabs")
                if (histCount > 0) add("$histCount history")
            }
            val banner = if (parts.isEmpty()) {
                "No browser data selected to import"
            } else {
                "Imported ${parts.joinToString(", ")} from ${result.browserName}"
            }

            sessionState.update { sess ->
                sess.copy(
                    activeTabId = firstTabId ?: sess.activeTabId,
                    isImportTabsDialogVisible = false,
                    statusBannerMessage = banner
                )
            }
        }
    }

    fun updateBackgroundPlayEnabled(enabled: Boolean) {
        updateSidebarConfig { it.copy(backgroundPlayEnabled = enabled) }
    }

    private val tabHistoryStacks = mutableMapOf<String, ArrayDeque<String>>()
    private val tabForwardStacks = mutableMapOf<String, ArrayDeque<String>>()

    fun pushTabHistory(tabId: String, url: String) {
        if (url.isBlank() || url == "about:blank") return
        val stack = tabHistoryStacks.getOrPut(tabId) { ArrayDeque() }
        if (stack.lastOrNull() != url) {
            stack.addLast(url)
            if (stack.size > 50) stack.removeFirst()
        }
    }

    fun popTabHistory(tabId: String, currentUrl: String? = null): String? {
        val stack = tabHistoryStacks[tabId] ?: return null
        if (currentUrl != null) {
            while (stack.isNotEmpty() && stack.last() == currentUrl) {
                stack.removeLast()
            }
        }
        if (stack.isEmpty()) return null
        val targetUrl = stack.removeLast()
        if (!currentUrl.isNullOrBlank() && currentUrl != "about:blank") {
            val fwdStack = tabForwardStacks.getOrPut(tabId) { ArrayDeque() }
            if (fwdStack.lastOrNull() != currentUrl) {
                fwdStack.addLast(currentUrl)
                if (fwdStack.size > 50) fwdStack.removeFirst()
            }
        }
        return targetUrl
    }

    fun popTabForward(tabId: String, currentUrl: String? = null): String? {
        val fwdStack = tabForwardStacks[tabId] ?: return null
        if (currentUrl != null) {
            while (fwdStack.isNotEmpty() && fwdStack.last() == currentUrl) {
                fwdStack.removeLast()
            }
        }
        if (fwdStack.isEmpty()) return null
        val targetUrl = fwdStack.removeLast()
        if (!currentUrl.isNullOrBlank() && currentUrl != "about:blank") {
            pushTabHistory(tabId, currentUrl)
        }
        return targetUrl
    }

    fun canTabHistoryGoBack(tabId: String): Boolean {
        return tabHistoryStacks[tabId]?.isNotEmpty() == true
    }

    fun canTabForwardGoForward(tabId: String): Boolean {
        return tabForwardStacks[tabId]?.isNotEmpty() == true
    }

    fun getTabHistoryEntries(tabId: String): List<HistoryNavEntry> {
        val stack = tabHistoryStacks[tabId] ?: return emptyList()
        return stack.toList().reversed().mapIndexed { index, url ->
            HistoryNavEntry(
                title = ZenPrivacyEngine.extractHostDisplay(url),
                url = url,
                stepsBack = index + 1
            )
        }
    }

    fun popTabHistoryOffset(tabId: String, offset: Int, currentUrl: String? = null): String? {
        if (offset >= 0) return null
        val steps = kotlin.math.abs(offset)
        var targetUrl: String? = null
        for (i in 0 until steps) {
            val popped = popTabHistory(tabId, if (i == 0) currentUrl else targetUrl) ?: break
            targetUrl = popped
        }
        return targetUrl
    }

    fun navigateBackInTabHistory(tabId: String): Boolean {
        val tab = uiState.value.allTabs.find { it.id == tabId } ?: return false
        val currentUrl = tab.url
        val prevUrl = popTabHistory(tabId, currentUrl) ?: return false
        val updatedTitle = if (prevUrl == "zen://home") {
            if (tab.isPrivate) "Private Tab" else "New Tab"
        } else {
            ZenPrivacyEngine.extractHostDisplay(prevUrl)
        }
        viewModelScope.launch {
            repository.updateTab(
                tab.copy(
                    url = prevUrl,
                    title = updatedTitle,
                    isUnloaded = false,
                    lastAccessed = System.currentTimeMillis()
                )
            )
        }
        return true
    }

    fun updatePlayInWindowPipEnabled(enabled: Boolean) {
        updateSidebarConfig { it.copy(playInWindowPipEnabled = enabled) }
    }

    private val pendingLoginAttempts = mutableMapOf<String, PendingLoginAttempt>()

    private fun normalizeDomainForCred(domain: String): String =
        domain.trim().lowercase().removePrefix("www.")

    private fun domainsShareSite(d1: String, d2: String): Boolean {
        val a = normalizeDomainForCred(d1)
        val b = normalizeDomainForCred(d2)
        if (a.isBlank() || b.isBlank()) return false
        if (a == b || a.endsWith(".$b") || b.endsWith(".$a")) return true
        val partsA = a.split(".")
        val partsB = b.split(".")
        if (partsA.size >= 2 && partsB.size >= 2) {
            val rootA = "${partsA[partsA.size - 2]}.${partsA.last()}"
            val rootB = "${partsB[partsB.size - 2]}.${partsB.last()}"
            return rootA == rootB
        }
        return false
    }

    private fun isCredentialAlreadySavedIdentical(domain: String, username: String, password: String): Boolean {
        return uiState.value.savedPasswords.any { saved ->
            domainsShareSite(saved.domain, domain) &&
                saved.username.equals(username.trim(), ignoreCase = true) &&
                saved.password == password
        }
    }

    private fun extractPathForLoginCompare(rawUrl: String): String {
        return runCatching {
            val u = java.net.URI(rawUrl)
            (u.rawPath ?: "/").trimEnd('/').lowercase().ifEmpty { "/" }
        }.getOrDefault("")
    }

    private fun looksLikeFailedLoginUrl(newUrl: String, attemptUrl: String): Boolean {
        val lower = newUrl.lowercase()
        if (lower.contains("error=") ||
            lower.contains("login_error") ||
            lower.contains("auth_error") ||
            lower.contains("failed=") ||
            lower.contains("invalid=") ||
            lower.contains("incorrect")
        ) {
            return true
        }
        val newPath = extractPathForLoginCompare(newUrl)
        val oldPath = extractPathForLoginCompare(attemptUrl)
        if (newPath == oldPath && (lower.contains("login") || lower.contains("signin") || lower.contains("auth"))) {
            return true
        }
        return false
    }

    fun onPendingLoginSubmit(
        tabId: String,
        domain: String,
        url: String,
        username: String,
        password: String
    ) {
        val cleanDomain = domain.trim().lowercase()
        if (cleanDomain.isBlank() || password.isBlank()) return
        if (isCredentialAlreadySavedIdentical(cleanDomain, username, password)) return
        pendingLoginAttempts[tabId] = PendingLoginAttempt(
            tabId = tabId,
            domain = cleanDomain,
            url = url,
            username = username.trim(),
            password = password
        )
    }

    fun onLoginSuccessConfirmed(
        tabId: String?,
        domain: String,
        url: String,
        username: String,
        password: String
    ) {
        if (tabId != null) {
            pendingLoginAttempts.remove(tabId)
        }
        val cleanDomain = domain.trim().lowercase()
        if (cleanDomain.isBlank() || password.isBlank()) return
        if (isCredentialAlreadySavedIdentical(cleanDomain, username, password)) return
        sessionState.update {
            it.copy(
                pendingSavePasswordPrompt = PasswordEntity(
                    domain = cleanDomain,
                    url = url,
                    username = username.trim(),
                    password = password
                )
            )
        }
    }

    fun confirmSavePendingPassword(
        usernameOverride: String? = null,
        passwordOverride: String? = null
    ) {
        val pending = sessionState.value.pendingSavePasswordPrompt ?: return
        val finalUser = (usernameOverride ?: pending.username).trim()
        val finalPass = passwordOverride ?: pending.password
        if (finalPass.isBlank()) {
            dismissSavePendingPassword()
            return
        }
        val existingMatch = uiState.value.savedPasswords.firstOrNull { saved ->
            domainsShareSite(saved.domain, pending.domain) &&
                saved.username.equals(finalUser, ignoreCase = true)
        }
        val toSave = if (existingMatch != null) {
            existingMatch.copy(
                url = pending.url.ifBlank { existingMatch.url },
                password = finalPass
            )
        } else {
            pending.copy(
                username = finalUser,
                password = finalPass
            )
        }
        sessionState.update { it.copy(pendingSavePasswordPrompt = null) }
        viewModelScope.launch {
            repository.insertPassword(toSave)
            showBanner(
                if (existingMatch != null) "Updated saved login for ${toSave.domain}"
                else "Saved login details for ${toSave.domain}"
            )
        }
    }

    fun dismissSavePendingPassword() {
        sessionState.update { it.copy(pendingSavePasswordPrompt = null) }
    }

    fun navigateFocusedTab(rawInput: String) {
        hasSessionTabAction = true
        val state = uiState.value
        val targetTab = state.focusedTab
        val isPrivate = state.isCurrentContextPrivate || state.isOneTimePrivateSearch
        val engineOverride = sessionState.value.oneTimeSearchEngineId
        val sanitized = ZenPrivacyEngine.resolveInputToUrl(
            rawInput = rawInput,
            privacyConfig = state.privacyConfig,
            isPrivateContext = isPrivate,
            customEngines = state.customSearchEngines,
            fakeSearchTrigger = state.sidebarConfig.fakeSearchQueryTrigger,
            overrideSearchEngineId = engineOverride
        )

        recordSanitizationMetrics(sanitized.strippedParamsCount, sanitized.upgradedToHttps)

        sessionState.update {
            it.copy(
                isCenterTopSearchPopupVisible = false,
                requestSidebarSearchFocus = false,
                isSidebarOpen = false,
                isSidebarBoxMode = false,
                oneTimeSearchEngineId = null,
                isOneTimePrivateSearch = false
            )
        }

        if (targetTab == null) {
            if (sanitized.finalUrl != "zen://home") {
                createNewTab(sanitized.finalUrl, isPrivate = isPrivate)
            }
            return
        }

        val previousUrl = targetTab.url
        if (previousUrl.isNotBlank() && previousUrl != "about:blank" && previousUrl != sanitized.finalUrl) {
            pushTabHistory(targetTab.id, previousUrl)
            tabForwardStacks[targetTab.id]?.clear()
        }

        val effectiveTabPrivate = targetTab.isPrivate || isPrivate
        val updatedTitle = if (sanitized.finalUrl == "zen://home") {
            if (effectiveTabPrivate) "Private Tab" else "New Tab"
        } else {
            ZenPrivacyEngine.extractHostDisplay(sanitized.finalUrl)
        }
        val updatedTab = targetTab.copy(
            url = sanitized.finalUrl,
            title = updatedTitle,
            isPrivate = effectiveTabPrivate,
            isUnloaded = false,
            lastAccessed = System.currentTimeMillis()
        )
        sessionState.update { sess ->
            if (targetTab.id in sess.pendingCreatedTabs) {
                sess.copy(pendingCreatedTabs = sess.pendingCreatedTabs + (targetTab.id to updatedTab))
            } else sess
        }

        viewModelScope.launch {
            repository.updateTab(updatedTab)
            repository.saveLastSessionState(updatedTab.workspaceId, updatedTab.id)
        }
    }

    fun onWebPageVisited(tabId: String, url: String, title: String?) {
        if (url.isBlank() || url == "about:blank") return
        val state = uiState.value
        val tab = state.allTabs.find { it.id == tabId } ?: return
        val cleanTitle = title?.takeIf { it.isNotBlank() && !it.startsWith("http") }
            ?: ZenPrivacyEngine.extractHostDisplay(url)

        // Check whether a recent pending login submission succeeded via navigation redirect
        val pendingAttempt = pendingLoginAttempts[tabId]
        if (pendingAttempt != null) {
            val ageMs = System.currentTimeMillis() - pendingAttempt.submittedAtMs
            if (ageMs > 45_000L) {
                pendingLoginAttempts.remove(tabId)
            } else if (url.startsWith("http")) {
                val newHost = runCatching { java.net.URI(url).host?.lowercase().orEmpty() }.getOrDefault("")
                if (domainsShareSite(newHost, pendingAttempt.domain) &&
                    url.trimEnd('/') != pendingAttempt.url.trimEnd('/') &&
                    !looksLikeFailedLoginUrl(url, pendingAttempt.url) &&
                    extractPathForLoginCompare(url) != extractPathForLoginCompare(pendingAttempt.url)
                ) {
                    onLoginSuccessConfirmed(
                        tabId = tabId,
                        domain = pendingAttempt.domain,
                        url = url,
                        username = pendingAttempt.username,
                        password = pendingAttempt.password
                    )
                }
            }
        }

        val tabWorkspace = state.workspaces.find { it.id == tab.workspaceId }
        val isPrivateContext = tab.isPrivate || (tabWorkspace?.isPrivate == true)

        if (tab.url != url || tab.title != cleanTitle || tab.isUnloaded) {
            val previousUrl = tab.url
            if (previousUrl.isNotBlank() && previousUrl != "about:blank" && previousUrl != url) {
                pushTabHistory(tabId, previousUrl)
            }

            viewModelScope.launch {
                repository.updateTab(
                    tab.copy(
                        url = url,
                        title = cleanTitle,
                        isUnloaded = false,
                        lastAccessed = System.currentTimeMillis()
                    )
                )

                // User Requirement: Private tab and private workspace do NOT save history!
                if (!isPrivateContext && !url.startsWith("zen://") && url != "about:blank") {
                    repository.insertHistoryEntry(
                        HistoryEntryEntity(
                            id = "hist_${UUID.randomUUID().toString().take(8)}",
                            url = url,
                            title = cleanTitle,
                            timestamp = System.currentTimeMillis()
                        )
                    )
                }
            }
        }
    }

    fun togglePinTab(tab: TabEntity) {
        viewModelScope.launch {
            val updated = tab.copy(
                isPinned = !tab.isPinned,
                isEssential = false
            )
            repository.updateTab(updated)
            showBanner(if (updated.isPinned) "Pinned tab" else "Unpinned tab")
        }
    }

    fun toggleEssentialTab(tab: TabEntity) {
        viewModelScope.launch {
            val updated = tab.copy(
                isEssential = !tab.isEssential,
                isPinned = false
            )
            repository.updateTab(updated)
            showBanner(if (updated.isEssential) "Added to Essentials" else "Removed from Essentials")
        }
    }

    fun closeTab(tabId: String) {
        hasSessionTabAction = true
        val state = uiState.value
        val remainingTabs = state.allTabs.filter { it.id != tabId }
        val remainingOpenTabsInWs = remainingTabs.filter {
            !it.isUnloaded && (it.workspaceId == state.activeWorkspaceId || it.isEssential)
        }
        val fallbackOpenTab = remainingOpenTabsInWs.filter { !it.isEssential }.maxByOrNull { it.lastAccessed }
            ?: remainingOpenTabsInWs.maxByOrNull { it.lastAccessed }

        val isPrimaryClosed = (state.activeTabId == tabId) || (state.activePrimaryTab?.id == tabId)
        val isSecondaryClosed = state.isSplitViewEnabled && state.secondarySplitTabId == tabId
        val showCloseNotification = state.sidebarConfig.showTabCloseNotification && state.sidebarConfig.showActionNotifications

        tabHistoryStacks.remove(tabId)
        tabForwardStacks.remove(tabId)
        com.example.gecko.ZenGeckoManager.removeSession(tabId)
        com.example.ui.components.ZenWebViewManager.remove(tabId)

        var nextWsToPersist = state.activeWorkspaceId
        var nextTabToPersist = state.activeTabId

        if (fallbackOpenTab != null) {
            sessionState.update { sess ->
                val nextPrimary = if (isPrimaryClosed) fallbackOpenTab.id else sess.activeTabId
                val nextSecondary = when {
                    isSecondaryClosed -> null
                    sess.secondarySplitTabId == nextPrimary -> null
                    else -> sess.secondarySplitTabId
                }
                val updatedMedia = if (sess.mediaPlaybackState.tabId == tabId) {
                    MediaPlaybackState(isActive = false)
                } else sess.mediaPlaybackState
                val nextWs = if (isPrimaryClosed && !fallbackOpenTab.isEssential) {
                    fallbackOpenTab.workspaceId
                } else {
                    sess.activeWorkspaceId
                }
                nextWsToPersist = nextWs
                nextTabToPersist = nextPrimary

                sess.copy(
                    activeWorkspaceId = nextWs,
                    activeTabId = nextPrimary,
                    secondarySplitTabId = nextSecondary,
                    isSplitViewEnabled = sess.isSplitViewEnabled && nextSecondary != null,
                    focusedPane = if (!sess.isSplitViewEnabled || nextSecondary == null) FocusedPane.PRIMARY else sess.focusedPane,
                    mediaPlaybackState = updatedMedia,
                    desktopModeTabIds = sess.desktopModeTabIds - tabId,
                    pendingCreatedTabs = sess.pendingCreatedTabs - tabId,
                    statusBannerMessage = if (showCloseNotification) "Tab closed • Switched to '${fallbackOpenTab.title}'" else null
                )
            }
        } else {
            // No other loaded tabs in workspace -> default to Home Screen without opening unloaded tabs or creating a new tab
            sessionState.update { sess ->
                val updatedMedia = if (sess.mediaPlaybackState.tabId == tabId) {
                    MediaPlaybackState(isActive = false)
                } else sess.mediaPlaybackState
                nextWsToPersist = sess.activeWorkspaceId
                nextTabToPersist = ""
                sess.copy(
                    activeTabId = "",
                    secondarySplitTabId = null,
                    isSplitViewEnabled = false,
                    focusedPane = FocusedPane.PRIMARY,
                    mediaPlaybackState = updatedMedia,
                    desktopModeTabIds = sess.desktopModeTabIds - tabId,
                    pendingCreatedTabs = sess.pendingCreatedTabs - tabId,
                    statusBannerMessage = if (showCloseNotification) "Tab closed • Returned to Home Screen" else null
                )
            }
        }

        persistActiveSessionState(nextWsToPersist, nextTabToPersist)
        viewModelScope.launch {
            repository.deleteTab(tabId)
        }
    }

    fun toggleSplitView(secondaryTabId: String? = null) {
        val state = uiState.value
        // If explicit secondaryTabId was passed (e.g. from SplitTabPickerSheet), open immediately:
        if (secondaryTabId != null) {
            openSplitViewWithTabs(state.activeTabId, secondaryTabId)
            return
        }

        // If Split View is already enabled, toggle it off:
        if (state.isSplitViewEnabled) {
            sessionState.update {
                it.copy(
                    isSplitViewEnabled = false,
                    isSelectingSplitTabs = false,
                    selectedSplitTabIds = emptyList(),
                    focusedPane = FocusedPane.PRIMARY
                )
            }
            return
        }

        // If already in split-tab selection mode inside the side panel, confirm with 1 tab + Homepage:
        if (state.isSelectingSplitTabs) {
            confirmSplitSelectionWithHomepageIfSingle()
            return
        }

        // Open the side panel in Split Tab Selection Mode with the current tab pre-selected as Tab 1
        val initialSelection = listOfNotNull(state.activePrimaryTab?.id)
        sessionState.update {
            it.copy(
                isSidebarOpen = canOpenSidebarNow(),
                isSelectingSplitTabs = true,
                selectedSplitTabIds = initialSelection,
                activeSheet = ActiveModalSheet.NONE,
                statusBannerMessage = "Select a 2nd tab to split, or tap 'Split with Homepage'"
            )
        }
    }

    fun setSplitRatio(ratio: Float) {
        sessionState.update { it.copy(splitRatio = ratio.coerceIn(0.20f, 0.80f)) }
    }

    fun setFocusedPane(pane: FocusedPane) {
        sessionState.update {
            it.copy(
                focusedPane = pane,
                statusBannerMessage = if (pane == FocusedPane.PRIMARY) "Top pane focused" else "Bottom pane focused"
            )
        }
    }

    fun swapSplitPanes() {
        sessionState.update { sess ->
            val sec = sess.secondarySplitTabId ?: return@update sess
            sess.copy(
                activeTabId = sec,
                secondarySplitTabId = sess.activeTabId
            )
        }
    }

    fun toggleReaderMode() {
        sessionState.update { it.copy(isReaderModeEnabled = !it.isReaderModeEnabled) }
    }

    fun toggleDesktopMode(tabId: String? = null) {
        val targetTabId = tabId ?: uiState.value.focusedTab?.id ?: return
        sessionState.update { current ->
            val isCurrentlyDesktop = current.desktopModeTabIds.contains(targetTabId)
            val newSet = if (isCurrentlyDesktop) {
                current.desktopModeTabIds - targetTabId
            } else {
                current.desktopModeTabIds + targetTabId
            }
            current.copy(
                desktopModeTabIds = newSet,
                statusBannerMessage = if (!isCurrentlyDesktop) "Switched to Desktop Site" else "Switched to Mobile Site"
            )
        }
    }

    fun toggleCompactFullscreen() {
        sessionState.update {
            val next = !it.isCompactFullscreen
            it.copy(
                isCompactFullscreen = next,
                isSidebarOpen = false
            )
        }
    }

    fun openSheet(sheet: ActiveModalSheet) {
        sessionState.update { it.copy(activeSheet = sheet) }
    }

    fun closeSheet() {
        sessionState.update { it.copy(activeSheet = ActiveModalSheet.NONE) }
    }

    fun updateSidebarPosition(position: SidebarPosition) {
        updateSidebarConfig { it.copy(position = position) }
    }

    fun updateSidebarWidthMode(mode: SidebarWidthMode) {
        updateSidebarConfig { it.copy(widthMode = mode) }
    }

    fun updateSidebarUiScale(scale: Float) {
        updateSidebarConfig { it.copy(sidebarUiScale = scale.coerceIn(0.75f, 1.35f)) }
    }

    fun updateUrlBarPosition(position: UrlBarPosition) {
        updateSidebarConfig { it.copy(urlBarPosition = position) }
    }

    fun updateSingleToolbarNewTabBehavior(behavior: SingleToolbarNewTabBehavior) {
        updateSidebarConfig { it.copy(singleToolbarNewTabBehavior = behavior) }
    }

    fun updateHideStatusBarFullscreen(hide: Boolean) {
        updateSidebarConfig { it.copy(hideStatusBarFullscreen = hide) }
    }

    fun updateBackSwipeSidebarMode(mode: BackSwipeSidebarMode) {
        updateSidebarConfig { it.copy(backSwipeSidebarMode = mode) }
    }

    fun updateHorizontalSwipeMode(mode: HorizontalSwipeNavigationMode) {
        updateSidebarConfig { it.copy(horizontalSwipeMode = mode) }
    }

    fun updateHideEditPenIcon(hide: Boolean) {
        updateSidebarConfig { it.copy(hideEditPenIcon = hide) }
    }

    fun updateShowSidebarNavControls(show: Boolean) {
        updateSidebarConfig { it.copy(showSidebarNavControls = show) }
    }

    fun updateOpenInNewTab(openInNewTab: Boolean) {
        updateSidebarConfig { it.copy(openInNewTab = openInNewTab) }
    }

    fun updateOpenHistoryInNewTab(openHistoryInNewTab: Boolean) {
        updateSidebarConfig { it.copy(openHistoryInNewTab = openHistoryInNewTab) }
    }

    fun updateDownloadLocation(uri: String?, label: String) {
        val cleanLabel = label.ifBlank { "Default (Downloads)" }
        repository.syncDownloadLocationToPrefs(uri, cleanLabel)
        updateSidebarConfig {
            it.copy(
                customDownloadLocationUri = uri,
                customDownloadLocationLabel = cleanLabel
            )
        }
    }

    fun updateNotificationSettings(
        showTabCloseNotification: Boolean? = null,
        showActionNotifications: Boolean? = null
    ) {
        updateSidebarConfig { cfg ->
            cfg.copy(
                showTabCloseNotification = showTabCloseNotification ?: cfg.showTabCloseNotification,
                showActionNotifications = showActionNotifications ?: cfg.showActionNotifications
            )
        }
    }

    fun updateFakeSearchConfig(
        customAiOverviewText: String? = null,
        fakeSearchQueryTrigger: String? = null,
        fakeSearchHeadline: String? = null,
        fakeSearchSnippet: String? = null
    ) {
        updateSidebarConfig { cfg ->
            cfg.copy(
                customAiOverviewText = customAiOverviewText ?: cfg.customAiOverviewText,
                fakeSearchQueryTrigger = fakeSearchQueryTrigger ?: cfg.fakeSearchQueryTrigger,
                fakeSearchHeadline = fakeSearchHeadline ?: cfg.fakeSearchHeadline,
                fakeSearchSnippet = fakeSearchSnippet ?: cfg.fakeSearchSnippet
            )
        }
    }

    fun toggleSidebarToolItem(item: SidebarToolItem) {
        var wasRemoved = false
        updateSidebarConfig { cfg ->
            val current = cfg.enabledSidebarTools.toMutableList()
            if (current.contains(item)) {
                current.remove(item)
                wasRemoved = true
            } else {
                current.add(item)
            }
            cfg.copy(enabledSidebarTools = current)
        }
        if (wasRemoved && item == SidebarToolItem.AI_SIDE_PANEL) {
            sessionState.update { it.copy(isAiSidePanelOpen = false, isAiFullscreen = false) }
        }
    }

    fun moveSidebarToolItem(item: SidebarToolItem, direction: Int) {
        updateSidebarConfig { cfg ->
            val current = cfg.enabledSidebarTools.toMutableList()
            val idx = current.indexOf(item)
            if (idx == -1) return@updateSidebarConfig cfg
            val targetIdx = (idx + direction).coerceIn(0, current.lastIndex)
            if (idx != targetIdx) {
                val removed = current.removeAt(idx)
                current.add(targetIdx, removed)
            }
            cfg.copy(enabledSidebarTools = current)
        }
    }

    fun toggleTopToolbarToolItem(item: TopToolbarToolItem) {
        updateSidebarConfig { cfg ->
            val current = cfg.enabledTopToolbarTools.toMutableList()
            if (current.contains(item)) {
                current.remove(item)
            } else {
                current.add(item)
            }
            cfg.copy(enabledTopToolbarTools = current)
        }
    }

    fun updateShowBottomExtensionsButton(enabled: Boolean) {
        updateSidebarConfig { cfg ->
            cfg.copy(showBottomExtensionsButton = enabled)
        }
    }

    fun moveTopToolbarToolItem(item: TopToolbarToolItem, direction: Int) {
        updateSidebarConfig { cfg ->
            val current = cfg.enabledTopToolbarTools.toMutableList()
            val idx = current.indexOf(item)
            if (idx == -1) return@updateSidebarConfig cfg
            val targetIdx = (idx + direction).coerceIn(0, current.lastIndex)
            if (idx != targetIdx) {
                val removed = current.removeAt(idx)
                current.add(targetIdx, removed)
            }
            cfg.copy(enabledTopToolbarTools = current)
        }
    }

    fun updateGestureAndSessionConfig(
        tabSwipeRight: TabSwipeAction? = null,
        tabSwipeLeft: TabSwipeAction? = null,
        newTabSwipeLeft: NewTabSwipeGestureAction? = null,
        newTabSwipeRight: NewTabSwipeGestureAction? = null,
        closePrivateOnClose: Boolean? = null,
        startupBehavior: StartupBehavior? = null,
        homepageHoursThreshold: Int? = null,
        backSwipeSidebarMode: BackSwipeSidebarMode? = null
    ) {
        updateSidebarConfig { cfg ->
            cfg.copy(
                tabSwipeRightAction = tabSwipeRight ?: cfg.tabSwipeRightAction,
                tabSwipeLeftAction = tabSwipeLeft ?: cfg.tabSwipeLeftAction,
                newTabSwipeLeftAction = newTabSwipeLeft ?: cfg.newTabSwipeLeftAction,
                newTabSwipeRightAction = newTabSwipeRight ?: cfg.newTabSwipeRightAction,
                closePrivateOnAppClose = closePrivateOnClose ?: cfg.closePrivateOnAppClose,
                startupBehavior = startupBehavior ?: cfg.startupBehavior,
                homepageAfterHoursThreshold = homepageHoursThreshold ?: cfg.homepageAfterHoursThreshold,
                backSwipeSidebarMode = backSwipeSidebarMode ?: cfg.backSwipeSidebarMode
            )
        }
    }

    fun updateStartPageAppearance(
        homeScreenStyle: HomeScreenStyle? = null,
        zenCustomText: String? = null,
        zenCustomTextColorHex: Long? = null,
        zenCustomTextXFraction: Float? = null,
        zenCustomTextYFraction: Float? = null,
        gradientId: String? = null,
        imageUri: String? = null,
        clearImage: Boolean = false,
        blurEnabled: Boolean? = null,
        blurRadius: Float? = null,
        brightness: Float? = null,
        showWeather: Boolean? = null,
        showNews: Boolean? = null
    ) {
        updateSidebarConfig { cfg ->
            cfg.copy(
                homeScreenStyle = homeScreenStyle ?: cfg.homeScreenStyle,
                zenCustomText = zenCustomText ?: cfg.zenCustomText,
                zenCustomTextColorHex = zenCustomTextColorHex ?: cfg.zenCustomTextColorHex,
                zenCustomTextXFraction = zenCustomTextXFraction?.coerceIn(0.05f, 0.95f) ?: cfg.zenCustomTextXFraction,
                zenCustomTextYFraction = zenCustomTextYFraction?.coerceIn(0.05f, 0.92f) ?: cfg.zenCustomTextYFraction,
                startPageGradientId = gradientId ?: cfg.startPageGradientId,
                startPageImageUri = if (clearImage) null else (imageUri ?: cfg.startPageImageUri),
                startPageBlurEnabled = blurEnabled ?: cfg.startPageBlurEnabled,
                startPageBlurRadius = blurRadius ?: cfg.startPageBlurRadius,
                startPageBrightness = brightness?.coerceIn(0.15f, 1.5f) ?: cfg.startPageBrightness,
                showHomeScreenWeather = showWeather ?: cfg.showHomeScreenWeather,
                showHomeScreenNews = showNews ?: cfg.showHomeScreenNews
            )
        }
    }

    private var homeFeedJob: Job? = null

    fun updateHomeScreenContent(showWeather: Boolean? = null, showNews: Boolean? = null) {
        updateSidebarConfig { cfg ->
            cfg.copy(
                showHomeScreenWeather = showWeather ?: cfg.showHomeScreenWeather,
                showHomeScreenNews = showNews ?: cfg.showHomeScreenNews
            )
        }
    }

    fun refreshHomeFeedIfPermitted(context: android.content.Context, force: Boolean = false) {
        val cfg = localSidebarConfig.value
        val wantWeather = cfg.showHomeScreenWeather
        val wantNews = cfg.showHomeScreenNews
        val granted = com.example.data.ZenHomeFeedRepository.hasCoarseLocationPermission(context)

        val currentFeed = sessionState.value.homeFeedState
        if (!granted || (!wantWeather && !wantNews)) {
            sessionState.update {
                it.copy(
                    homeFeedState = it.homeFeedState.copy(
                        isLoading = false,
                        locationPermissionGranted = granted
                    )
                )
            }
            return
        }

        val now = System.currentTimeMillis()
        val isCacheFresh = currentFeed.lastFetchedAtMs > 0L &&
            (now - currentFeed.lastFetchedAtMs) < 15 * 60_000L &&
            (!wantWeather || currentFeed.weather != null) &&
            (!wantNews || currentFeed.news.isNotEmpty())
        if (!force && (currentFeed.isLoading || isCacheFresh)) {
            if (currentFeed.locationPermissionGranted != granted) {
                sessionState.update {
                    it.copy(homeFeedState = it.homeFeedState.copy(locationPermissionGranted = granted))
                }
            }
            return
        }

        homeFeedJob?.cancel()
        sessionState.update {
            it.copy(
                homeFeedState = it.homeFeedState.copy(
                    isLoading = true,
                    locationPermissionGranted = true,
                    errorMessage = null
                )
            )
        }
        val appContext = context.applicationContext
        homeFeedJob = viewModelScope.launch {
            val result = com.example.data.ZenHomeFeedRepository.fetchHomeFeed(
                context = appContext,
                wantWeather = wantWeather,
                wantNews = wantNews
            )
            sessionState.update {
                it.copy(
                    homeFeedState = it.homeFeedState.copy(
                        isLoading = false,
                        weather = if (wantWeather) (result.weather ?: it.homeFeedState.weather) else null,
                        news = if (wantNews) (if (result.news.isNotEmpty()) result.news else it.homeFeedState.news) else emptyList(),
                        locationLabel = result.locationLabel ?: it.homeFeedState.locationLabel,
                        locationPermissionGranted = true,
                        lastFetchedAtMs = System.currentTimeMillis(),
                        errorMessage = result.errorMessage
                    )
                )
            }
        }
    }

    fun onHomeLocationPermissionResult(context: android.content.Context, granted: Boolean) {
        sessionState.update {
            it.copy(
                homeFeedState = it.homeFeedState.copy(
                    locationPermissionGranted = granted,
                    locationPromptDismissedInSession = if (granted) false else true
                )
            )
        }
        if (granted) {
            refreshHomeFeedIfPermitted(context, force = true)
        }
    }

    fun dismissHomeLocationPromptForSession() {
        sessionState.update {
            it.copy(
                homeFeedState = it.homeFeedState.copy(
                    locationPromptDismissedInSession = true
                )
            )
        }
    }

    fun updateEdgeBarSettings(
        widthDp: Float? = null,
        lengthDp: Float? = null,
        verticalOffsetFraction: Float? = null,
        hideInCompactMode: Boolean? = null,
        hideAlways: Boolean? = null
    ) {
        updateSidebarConfig { cfg ->
            cfg.copy(
                edgeBarWidthDp = widthDp ?: cfg.edgeBarWidthDp,
                edgeBarLengthDp = lengthDp ?: cfg.edgeBarLengthDp,
                edgeBarVerticalOffsetFraction = verticalOffsetFraction ?: cfg.edgeBarVerticalOffsetFraction,
                hideEdgeBarInCompactMode = hideInCompactMode ?: cfg.hideEdgeBarInCompactMode,
                hideEdgeBarAlways = hideAlways ?: cfg.hideEdgeBarAlways
            )
        }
    }

    fun updateMinimalSidePanel(enabled: Boolean) {
        updateSidebarConfig { it.copy(minimalSidePanel = enabled) }
    }

    fun updateSidebarGlassAndColor(
        blurIntensity: Float? = null,
        sidebarOpacity: Float? = null,
        liquidGlassEnabled: Boolean? = null,
        colorMode: SidebarColorMode? = null,
        customColorHex: Long? = null,
        continuousBlurEnabled: Boolean? = null
    ) {
        updateSidebarConfig { cfg ->
            cfg.copy(
                glassBlurIntensity = blurIntensity?.coerceIn(0f, 1f) ?: cfg.glassBlurIntensity,
                sidebarOpacity = sidebarOpacity?.coerceIn(0f, 1f) ?: cfg.sidebarOpacity,
                liquidGlassEnabled = liquidGlassEnabled ?: cfg.liquidGlassEnabled,
                continuousBlurEnabled = true,
                sidebarColorMode = colorMode ?: cfg.sidebarColorMode,
                sidebarCustomColorHex = customColorHex ?: cfg.sidebarCustomColorHex
            )
        }
    }

    fun toggleSidebarOption(
        compactAutoHide: Boolean? = null,
        showEssentials: Boolean? = null,
        showPinned: Boolean? = null,
        showWorkspaceStrip: Boolean? = null,
        showFavicons: Boolean? = null,
        borderGlow: Boolean? = null,
        glassIntensity: Float? = null
    ) {
        updateSidebarConfig { cfg ->
            cfg.copy(
                compactModeAutoHide = compactAutoHide ?: cfg.compactModeAutoHide,
                showEssentialGrid = showEssentials ?: cfg.showEssentialGrid,
                showPinnedTabs = showPinned ?: cfg.showPinnedTabs,
                showWorkspaceStripInBottomBar = showWorkspaceStrip ?: cfg.showWorkspaceStripInBottomBar,
                showTabFaviconBadges = showFavicons ?: cfg.showTabFaviconBadges,
                borderGlowEnabled = borderGlow ?: cfg.borderGlowEnabled,
                glassBlurIntensity = glassIntensity ?: cfg.glassBlurIntensity
            )
        }
    }

    fun updateEssentialGridConfig(
        columnsPerRow: Int? = null,
        maxVisibleRows: Int? = null
    ) {
        updateSidebarConfig { cfg ->
            cfg.copy(
                essentialColumnsCount = columnsPerRow?.coerceIn(2, 6) ?: cfg.essentialColumnsCount,
                essentialMaxVisibleRows = maxVisibleRows?.coerceIn(0, 4) ?: cfg.essentialMaxVisibleRows
            )
        }
    }

    fun moveSidebarSection(section: SidebarSectionType, direction: Int) {
        updateSidebarConfig { cfg ->
            val currentList = cfg.sectionOrder.toMutableList()
            val index = currentList.indexOf(section)
            if (index == -1) return@updateSidebarConfig cfg
            val targetIndex = (index + direction).coerceIn(0, currentList.lastIndex)
            if (index != targetIndex) {
                val item = currentList.removeAt(index)
                currentList.add(targetIndex, item)
            }
            cfg.copy(sectionOrder = currentList)
        }
    }

    fun resetSidebarDefaults() {
        saveSidebarConfigJob?.cancel()
        val defaultCfg = SidebarConfig(hasCompletedTutorial = true)
        localSidebarConfig.value = defaultCfg
        repository.syncDownloadLocationToPrefs(
            defaultCfg.customDownloadLocationUri,
            defaultCfg.customDownloadLocationLabel
        )
        viewModelScope.launch {
            repository.saveSidebarConfig(defaultCfg)
        }
    }

    @Volatile
    private var hasPendingSidebarConfigWrite: Boolean = false
    private var saveSidebarConfigJob: Job? = null
    private fun updateSidebarConfig(transform: (SidebarConfig) -> SidebarConfig) {
        val updated = transform(localSidebarConfig.value)
        hasPendingSidebarConfigWrite = true
        localSidebarConfig.value = updated
        saveSidebarConfigJob?.cancel()
        saveSidebarConfigJob = viewModelScope.launch {
            delay(120)
            repository.saveSidebarConfig(updated)
            hasPendingSidebarConfigWrite = false
        }
    }

    fun updatePrivacyToggle(
        blockTrackers: Boolean? = null,
        adBlockerLevel: AdBlockerLevel? = null,
        httpsEverywhere: Boolean? = null,
        stripParams: Boolean? = null,
        fingerprintProtection: Boolean? = null,
        blockThirdPartyCookies: Boolean? = null,
        normalSearchEngineId: String? = null,
        privateSearchEngineId: String? = null,
        deletionInterval: HistoryDeletionInterval? = null
    ) {
        val current = localPrivacyConfig.value
        val updated = current.copy(
            blockTrackersAndAds = blockTrackers ?: current.blockTrackersAndAds,
            adBlockerLevel = adBlockerLevel ?: current.adBlockerLevel,
            httpsEverywhere = httpsEverywhere ?: current.httpsEverywhere,
            stripTrackingParams = stripParams ?: current.stripTrackingParams,
            fingerprintProtection = fingerprintProtection ?: current.fingerprintProtection,
            blockThirdPartyCookies = blockThirdPartyCookies ?: current.blockThirdPartyCookies,
            normalSearchEngineId = normalSearchEngineId ?: current.normalSearchEngineId,
            privateSearchEngineId = privateSearchEngineId ?: current.privateSearchEngineId,
            historyDeletionInterval = deletionInterval ?: current.historyDeletionInterval
        )
        localPrivacyConfig.value = updated
        viewModelScope.launch {
            repository.savePrivacyConfig(updated)
        }
    }

    fun openGlance(url: String? = null) {
        val targetUrl = if (!url.isNullOrBlank()) {
            url
        } else {
            val focusedUrl = uiState.value.focusedTab?.url
            if (!focusedUrl.isNullOrBlank() && focusedUrl != "zen://home") {
                focusedUrl
            } else {
                "https://duckduckgo.com"
            }
        }
        sessionState.update { it.copy(activeGlanceUrl = targetUrl, isSidebarOpen = false) }
    }

    fun closeGlance() {
        sessionState.update { it.copy(activeGlanceUrl = null) }
    }

    fun toggleOpenLinksInGlanceAutomatically(enabled: Boolean) {
        updateSidebarConfig { it.copy(openLinksInGlanceAutomatically = enabled) }
    }

    fun openSplitViewWithUrl(url: String) {
        val state = uiState.value
        val effectivePrivate = state.isCurrentContextPrivate
        val maxSort = (state.allTabs.maxOfOrNull { it.sortOrder } ?: 0) + 1
        val newTab = TabEntity(
            id = "tab_${UUID.randomUUID().toString().take(8)}",
            workspaceId = state.activeWorkspaceId,
            title = ZenPrivacyEngine.extractHostDisplay(url),
            url = url,
            isPinned = false,
            isEssential = false,
            isPrivate = effectivePrivate,
            sortOrder = maxSort,
            lastAccessed = System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.insertTab(newTab)
            openSplitViewWithTabs(state.activeTabId, newTab.id)
        }
    }

    fun updateHistoryDeletionInterval(interval: HistoryDeletionInterval) {
        updatePrivacyToggle(
            blockTrackers = null,
            httpsEverywhere = null,
            stripParams = null,
            fingerprintProtection = null,
            blockThirdPartyCookies = null,
            deletionInterval = interval
        )
        applyHistoryDeletionPolicy(interval)
    }

    fun applyHistoryDeletionPolicy(overrideInterval: HistoryDeletionInterval? = null) {
        val interval = overrideInterval ?: uiState.value.privacyConfig.historyDeletionInterval
        if (interval == HistoryDeletionInterval.NEVER) return
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val cutoff = if (interval == HistoryDeletionInterval.ON_APP_CLOSE) {
                now
            } else {
                now - interval.intervalMillis
            }
            repository.pruneHistoryOlderThan(cutoff)
        }
    }

    fun addCustomSearchEngine(name: String, urlTemplate: String) {
        val cleanName = name.trim().ifEmpty { "Custom Search" }
        val cleanUrl = urlTemplate.trim().let {
            if (!it.startsWith("http://") && !it.startsWith("https://")) "https://$it" else it
        }
        val finalTemplate = if (cleanUrl.contains("%s")) cleanUrl else "$cleanUrl?q=%s"
        val domain = ZenPrivacyEngine.extractHostDisplay(finalTemplate)
        val engine = CustomSearchEngineEntity(
            id = "custom_${UUID.randomUUID().toString().take(8)}",
            name = cleanName,
            searchUrlTemplate = finalTemplate,
            homeDomain = domain
        )
        viewModelScope.launch {
            repository.insertCustomSearchEngine(engine)
            showBanner("Added search engine '$cleanName'")
        }
    }

    fun deleteCustomSearchEngine(engineId: String) {
        viewModelScope.launch {
            repository.deleteCustomSearchEngine(engineId)
        }
    }

    fun onTrackerBlocked(event: BlockedTrackerEvent) {
        val updatedPrivacy = localPrivacyConfig.value.copy(
            totalTrackersBlocked = localPrivacyConfig.value.totalTrackersBlocked + 1
        )
        localPrivacyConfig.value = updatedPrivacy
        sessionState.update { sess ->
            val updatedList = (listOf(event) + sess.recentBlockedEvents).distinctBy { it.domain }.take(18)
            sess.copy(recentBlockedEvents = updatedList)
        }
        viewModelScope.launch {
            repository.savePrivacyConfig(updatedPrivacy)
        }
    }

    private fun recordSanitizationMetrics(strippedCount: Int, httpsUpgraded: Boolean) {
        if (strippedCount == 0 && !httpsUpgraded) return
        val current = localPrivacyConfig.value
        val updated = current.copy(
            totalParamsStripped = current.totalParamsStripped + strippedCount,
            totalHttpsUpgrades = current.totalHttpsUpgrades + (if (httpsUpgraded) 1 else 0)
        )
        localPrivacyConfig.value = updated
        viewModelScope.launch {
            repository.savePrivacyConfig(updated)
        }
    }

    fun toggleZenMod(mod: ZenModEntity) {
        viewModelScope.launch {
            repository.updateMod(mod.copy(isEnabled = !mod.isEnabled))
        }
    }

    private val inFlightExtensionInstalls = java.util.Collections.synchronizedSet(mutableSetOf<String>())

    private fun pushLatestExtensionAssetsToGecko() {
        val state = uiState.value
        com.example.gecko.ZenGeckoManager.pushExtensionAssets(
            css = state.activeInjectedCss,
            js = state.activeInjectedJs
        )
    }

    fun syncNativeExtensions(context: android.content.Context) {
        com.example.gecko.ZenGeckoManager.init(context)
        com.example.gecko.ZenGeckoManager.onCloseTabRequested = { tabId ->
            closeTab(tabId)
        }
        com.example.gecko.ZenGeckoManager.onUpdateTabRequested = { tabId, url, active ->
            if (!url.isNullOrBlank()) {
                val target = uiState.value.allTabs.find { it.id == tabId }
                if (target != null) {
                    viewModelScope.launch {
                        repository.updateTab(target.copy(url = url))
                    }
                }
            }
            if (active == true) {
                selectTab(tabId)
            }
        }
        com.example.gecko.ZenGeckoManager.onSyncNativeExtension = { geckoId, extName, extSlug, extVer, enabled, allowPrivate ->
            viewModelScope.launch {
                val current = repository.firefoxExtensions.first()
                val existing = current.find { ext ->
                    ext.amoSlug.equals(extSlug, ignoreCase = true) ||
                        ext.amoSlug.equals(geckoId, ignoreCase = true) ||
                        ext.name.equals(extName, ignoreCase = true)
                }
                if (existing != null) {
                    val resolvedKey = extSlug.ifBlank { geckoId }
                    if (!existing.isInstalled) {
                        repository.updateFirefoxExtension(
                            existing.copy(
                                isInstalled = true,
                                isEnabled = enabled,
                                allowInPrivate = allowPrivate,
                                version = extVer.ifBlank { existing.version },
                                amoSlug = extSlug.ifBlank { existing.amoSlug }
                            )
                        )
                    } else {
                        if (existing.isEnabled != enabled) {
                            com.example.gecko.ZenGeckoManager.setNativeWebExtensionEnabled(resolvedKey, existing.isEnabled)
                        }
                        if (existing.allowInPrivate != allowPrivate) {
                            com.example.gecko.ZenGeckoManager.setNativeWebExtensionAllowedInPrivate(resolvedKey, existing.allowInPrivate)
                        }
                    }
                } else {
                    val sanitizedId = geckoId.take(24).replace(Regex("[^a-zA-Z0-9_]"), "_")
                    repository.insertFirefoxExtension(
                        FirefoxExtensionEntity(
                            id = "ff_gecko_$sanitizedId",
                            name = extName,
                            author = "Mozilla Add-ons",
                            version = extVer.ifBlank { "1.0.0" },
                            description = "Firefox Add-on installed in Zen",
                            category = "Firefox Add-on",
                            permissions = "Mozilla WebExtension permissions",
                            isInstalled = true,
                            isEnabled = enabled,
                            allowInPrivate = allowPrivate,
                            runAt = "document_idle",
                            matchPatterns = "*://*/*",
                            amoSlug = extSlug.ifBlank { geckoId },
                            cssPayload = "",
                            jsPayload = ""
                        )
                    )
                }
                pushLatestExtensionAssetsToGecko()
            }
        }
        viewModelScope.launch(Dispatchers.Main) {
            runCatching { com.example.gecko.ZenGeckoManager.getOrCreateRuntime(context) }
        }
    }

    private fun extensionNativeLookupKey(extension: FirefoxExtensionEntity): String =
        extension.amoSlug.ifBlank { extension.name.ifBlank { extension.id } }

    private fun deleteCachedXpiForSlug(slug: String) {
        val ctx = com.example.gecko.ZenGeckoManager.getAppContext() ?: return
        val safeName = slug.lowercase().replace(Regex("[^a-z0-9._-]"), "_")
        if (safeName.isBlank()) return
        runCatching {
            val f = java.io.File(java.io.File(ctx.filesDir, "zen_extensions"), "$safeName.xpi")
            if (f.exists()) f.delete()
        }
    }

    fun installOrUninstallFirefoxExtension(extension: FirefoxExtensionEntity) {
        viewModelScope.launch {
            val nextInstalled = !extension.isInstalled
            val lookupKey = extensionNativeLookupKey(extension)
            if (!nextInstalled) {
                com.example.gecko.ZenGeckoManager.uninstallNativeWebExtension(lookupKey)
                deleteCachedXpiForSlug(lookupKey)
                com.example.gecko.ZenGeckoManager.getAppContext()?.let { ctx ->
                    com.example.extensions.ZenUnpackedExtensionStore.deleteAssets(
                        ctx,
                        extension.id,
                        lookupKey,
                        extension.name
                    )
                }
            }
            repository.updateFirefoxExtension(
                extension.copy(
                    isInstalled = nextInstalled,
                    isEnabled = nextInstalled
                )
            )
            pushLatestExtensionAssetsToGecko()
            showBanner(
                if (nextInstalled) "Installed '${extension.name}' to Zen Browser"
                else "Removed '${extension.name}'"
            )
        }
    }

    fun toggleFirefoxExtensionEnabled(extension: FirefoxExtensionEntity) {
        if (!extension.isInstalled) return
        viewModelScope.launch {
            val nextEnabled = !extension.isEnabled
            com.example.gecko.ZenGeckoManager.setNativeWebExtensionEnabled(
                extensionNativeLookupKey(extension),
                nextEnabled
            )
            repository.updateFirefoxExtension(extension.copy(isEnabled = nextEnabled))
            pushLatestExtensionAssetsToGecko()
            showBanner(
                if (nextEnabled) "Enabled '${extension.name}'"
                else "Disabled '${extension.name}'"
            )
        }
    }

    fun toggleFirefoxExtensionPrivateAllowed(extension: FirefoxExtensionEntity) {
        viewModelScope.launch {
            val nextPrivate = !extension.allowInPrivate
            com.example.gecko.ZenGeckoManager.setNativeWebExtensionAllowedInPrivate(
                extensionNativeLookupKey(extension),
                nextPrivate
            )
            repository.updateFirefoxExtension(extension.copy(allowInPrivate = nextPrivate))
            pushLatestExtensionAssetsToGecko()
            showBanner(
                if (nextPrivate) "Allowed '${extension.name}' in Private Tabs"
                else "Restricted '${extension.name}' from Private Tabs"
            )
        }
    }

    fun updateFirefoxExtensionDetails(
        extension: FirefoxExtensionEntity,
        matchPatterns: String,
        runAt: String,
        cssPayload: String,
        jsPayload: String
    ) {
        viewModelScope.launch {
            repository.updateFirefoxExtension(
                extension.copy(
                    matchPatterns = matchPatterns.trim().ifEmpty { "*://*/*" },
                    runAt = runAt,
                    cssPayload = cssPayload.trim(),
                    jsPayload = jsPayload.trim()
                )
            )
            pushLatestExtensionAssetsToGecko()
            showBanner("Updated '${extension.name}' configuration")
        }
    }

    fun togglePinExtensionToToolbar(extensionId: String) {
        updateSidebarConfig { cfg ->
            val current = cfg.pinnedExtensionIds
            val isNowPinned = !current.contains(extensionId)
            val next = if (isNowPinned) current + extensionId else current - extensionId
            showBanner(if (isNowPinned) "Pinned extension to toolbar" else "Unpinned extension from toolbar")
            cfg.copy(pinnedExtensionIds = next)
        }
    }

    private fun extractAmoLocalizedField(raw: Any?): String {
        return when (raw) {
            is String -> raw.trim()
            is org.json.JSONObject -> {
                raw.optString("en-US").takeIf { it.isNotBlank() }
                    ?: raw.optString("en").takeIf { it.isNotBlank() }
                    ?: raw.keys().asSequence().firstOrNull()?.let { raw.optString(it) }?.trim().orEmpty()
            }
            else -> ""
        }
    }

    private suspend fun installGeckoExtensionSuspend(xpiUrl: String, slug: String): Boolean {
        val result = kotlinx.coroutines.CompletableDeferred<Boolean>()
        com.example.gecko.ZenGeckoManager.installWebExtensionFromUri(xpiUrl, slug = slug) { ok, _, _ ->
            if (!result.isCompleted) result.complete(ok)
        }
        return kotlinx.coroutines.withTimeoutOrNull(20_000L) { result.await() } ?: false
    }

    private suspend fun installGeckoExtensionFromFileSuspend(
        context: android.content.Context,
        file: java.io.File,
        slug: String
    ): Boolean {
        val result = kotlinx.coroutines.CompletableDeferred<Boolean>()
        com.example.gecko.ZenGeckoManager.installWebExtensionFromFile(context, file, slug = slug) { ok, _, _ ->
            if (!result.isCompleted) result.complete(ok)
        }
        return kotlinx.coroutines.withTimeoutOrNull(20_000L) { result.await() } ?: false
    }

    private fun selectMobileXpiUrlFromVersion(currentVersion: org.json.JSONObject?): String? {
        if (currentVersion == null) return null
        val singleFile = currentVersion.optJSONObject("file")
        val singlePlatform = singleFile?.optString("platform").orEmpty().lowercase()
        val singleUrl = singleFile?.optString("url").orEmpty()
        if (singleUrl.startsWith("https://") && (singlePlatform == "android" || singlePlatform == "all" || singlePlatform.isBlank())) {
            return singleUrl
        }
        val files = currentVersion.optJSONArray("files")
        if (files != null && files.length() > 0) {
            var androidUrl: String? = null
            var allUrl: String? = null
            var firstHttps: String? = null
            for (i in 0 until files.length()) {
                val f = files.optJSONObject(i) ?: continue
                val url = f.optString("url").trim()
                if (!url.startsWith("https://")) continue
                if (firstHttps == null) firstHttps = url
                when (f.optString("platform").trim().lowercase()) {
                    "android" -> if (androidUrl == null) androidUrl = url
                    "all" -> if (allUrl == null) allUrl = url
                }
            }
            return androidUrl ?: allUrl ?: firstHttps
        }
        return singleUrl.takeIf { it.startsWith("https://") }
    }

    private fun persistUnpackedExtensionAssets(
        entity: FirefoxExtensionEntity,
        parsed: com.example.extensions.ParsedWebExtension
    ) {
        val ctx = com.example.gecko.ZenGeckoManager.getAppContext() ?: return
        if (parsed.unpackedFiles.isEmpty()) return
        val meta = com.example.extensions.UnpackedExtensionMeta(
            extKey = entity.id,
            popupRelativePath = parsed.popupRelativePath,
            optionsRelativePath = parsed.optionsRelativePath,
            iconRelativePath = parsed.iconRelativePath,
            localeMessages = parsed.localeMessages,
            isDesktopOrigin = parsed.isCrxOrChromePackage
        )
        com.example.extensions.ZenUnpackedExtensionStore.saveAssets(
            context = ctx,
            key = entity.id,
            files = parsed.unpackedFiles,
            meta = meta
        )
    }

    fun installRecommendedExtension(amoSlug: String, displayName: String) {
        installExtensionFromAmoPage(
            url = "https://addons.mozilla.org/en-US/firefox/addon/$amoSlug/",
            pageTitle = displayName
        )
    }

    fun installExtensionFromAmoPage(url: String, pageTitle: String? = null) {
        when (val target = com.example.extensions.ZenExtensionCompatibility.resolveInstallTarget(url)) {
            is com.example.extensions.ExtensionInstallTarget.Unsupported -> {
                showBanner(target.reason)
                return
            }
            is com.example.extensions.ExtensionInstallTarget.UserscriptUrl -> {
                viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                    try {
                        val script = downloadExtensionText(target.url, 1_500_000)
                        if (!script.contains("// ==UserScript==", ignoreCase = true)) {
                            showBanner("This download is not a valid userscript")
                            return@launch
                        }
                        installUserscript(script, fallbackUrl = target.url, fallbackName = pageTitle)
                    } catch (e: Exception) {
                        showBanner("Could not download userscript: ${e.localizedMessage ?: "network error"}")
                    }
                }
                return
            }
            is com.example.extensions.ExtensionInstallTarget.ChromeWebStoreAddon,
            is com.example.extensions.ExtensionInstallTarget.DirectCrxUrl,
            is com.example.extensions.ExtensionInstallTarget.DirectZipUrl -> {
                val extKey = when (target) {
                    is com.example.extensions.ExtensionInstallTarget.ChromeWebStoreAddon -> target.extensionId
                    is com.example.extensions.ExtensionInstallTarget.DirectCrxUrl -> target.slug
                    is com.example.extensions.ExtensionInstallTarget.DirectZipUrl -> target.slug
                    else -> "chrome-extension"
                }
                val slugName = when (target) {
                    is com.example.extensions.ExtensionInstallTarget.ChromeWebStoreAddon -> target.slug
                    is com.example.extensions.ExtensionInstallTarget.DirectCrxUrl -> target.slug
                    is com.example.extensions.ExtensionInstallTarget.DirectZipUrl -> target.slug
                    else -> "chrome-extension"
                }
                val isZip = target is com.example.extensions.ExtensionInstallTarget.DirectZipUrl
                val dedupeKey = "crx_${extKey.lowercase()}"
                if (!inFlightExtensionInstalls.add(dedupeKey)) return

                viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                    try {
                        val downloadUrl = when (target) {
                            is com.example.extensions.ExtensionInstallTarget.ChromeWebStoreAddon ->
                                com.example.extensions.ZenExtensionCompatibility.buildChromeWebStoreCrxUrl(target.extensionId)
                            is com.example.extensions.ExtensionInstallTarget.DirectCrxUrl -> target.url
                            is com.example.extensions.ExtensionInstallTarget.DirectZipUrl -> target.url
                            else -> url
                        }
                        showBanner("Downloading '${pageTitle?.takeIf { it.isNotBlank() } ?: slugName}' extension package...")
                        val rawBytes = downloadExtensionBytes(downloadUrl, 35 * 1024 * 1024)
                        val fileName = if (isZip) "$slugName.zip" else "$slugName.crx"
                        val parsed = com.example.extensions.ZenExtensionCompatibility.extractPackageMetadataAndScripts(
                            fileName = fileName,
                            rawBytes = rawBytes,
                            allowNativeBackgroundOnly = true
                        )
                        val existing = uiState.value.firefoxExtensions.find { ext ->
                            ext.amoSlug.equals(extKey, ignoreCase = true) ||
                                ext.amoSlug.equals(slugName, ignoreCase = true) ||
                                ext.name.equals(parsed.entity.name, ignoreCase = true)
                        }
                        val finalEntity = parsed.entity.copy(
                            id = existing?.id ?: parsed.entity.id,
                            amoSlug = if (target is com.example.extensions.ExtensionInstallTarget.ChromeWebStoreAddon) {
                                target.extensionId
                            } else {
                                parsed.entity.amoSlug.ifBlank { slugName }
                            },
                            allowInPrivate = existing?.allowInPrivate ?: parsed.entity.allowInPrivate,
                            isInstalled = true,
                            isEnabled = true
                        )
                        persistUnpackedExtensionAssets(finalEntity, parsed)
                        if (existing != null) {
                            repository.updateFirefoxExtension(finalEntity)
                        } else {
                            repository.insertFirefoxExtension(finalEntity)
                        }
                        pushLatestExtensionAssetsToGecko()
                        showBanner("Installed desktop extension '${finalEntity.name}' v${finalEntity.version}")
                    } catch (e: Exception) {
                        showBanner("Could not install Chrome/CRX extension: ${e.localizedMessage ?: "unsupported package"}")
                    } finally {
                        inFlightExtensionInstalls.remove(dedupeKey)
                    }
                }
                return
            }
            is com.example.extensions.ExtensionInstallTarget.DirectXpiUrl,
            is com.example.extensions.ExtensionInstallTarget.AmoAddon -> {
                val slug = when (target) {
                    is com.example.extensions.ExtensionInstallTarget.AmoAddon -> target.slug
                    is com.example.extensions.ExtensionInstallTarget.DirectXpiUrl -> target.slug
                    else -> ""
                }
                val isAmo = target is com.example.extensions.ExtensionInstallTarget.AmoAddon
                val isDesktopListing = (target as? com.example.extensions.ExtensionInstallTarget.AmoAddon)?.isDesktopListing == true
                val dedupeKey = slug.ifBlank { url }.lowercase()
                if (!inFlightExtensionInstalls.add(dedupeKey)) {
                    return
                }

                viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                    try {
                        showBanner(
                            if (isDesktopListing) "Installing desktop & mobile add-on '${slug.ifBlank { "extension" }}'..."
                            else "Installing '${slug.ifBlank { "extension" }}' from Firefox Add-ons..."
                        )
                        var amoDisplayName = ""
                        var amoSummary = ""
                        var amoAuthor = ""
                        var amoVersion = ""

                        val xpiUrl = if (target is com.example.extensions.ExtensionInstallTarget.DirectXpiUrl) {
                            target.url
                        } else {
                            val encodedSlug = java.net.URLEncoder.encode(slug, "UTF-8")
                            val androidApiUrl = "https://addons.mozilla.org/api/v5/addons/addon/$encodedSlug/?app=android"
                            val genericApiUrl = "https://addons.mozilla.org/api/v5/addons/addon/$encodedSlug/"
                            val primaryUrl = if (isDesktopListing) genericApiUrl else androidApiUrl
                            val fallbackUrl = if (isDesktopListing) androidApiUrl else genericApiUrl
                            val metadataJson = runCatching {
                                org.json.JSONObject(downloadExtensionText(primaryUrl, 1_500_000))
                            }.getOrElse {
                                org.json.JSONObject(downloadExtensionText(fallbackUrl, 1_500_000))
                            }
                            amoDisplayName = extractAmoLocalizedField(metadataJson.opt("name"))
                            amoSummary = extractAmoLocalizedField(metadataJson.opt("summary"))
                            amoAuthor = metadataJson.optJSONArray("authors")?.optJSONObject(0)?.optString("name").orEmpty()
                            val currentVersion = metadataJson.optJSONObject("current_version")
                            amoVersion = currentVersion?.optString("version").orEmpty()
                            selectMobileXpiUrlFromVersion(currentVersion)
                                ?: run {
                                    val fallbackMetadata = org.json.JSONObject(downloadExtensionText(fallbackUrl, 1_500_000))
                                    val fallbackVersion = fallbackMetadata.optJSONObject("current_version")
                                    if (amoVersion.isBlank()) amoVersion = fallbackVersion?.optString("version").orEmpty()
                                    selectMobileXpiUrlFromVersion(fallbackVersion)
                                }
                                ?: throw IllegalArgumentException("Mozilla did not provide a downloadable XPI package")
                        }

                        val packageUri = java.net.URI(xpiUrl)
                        val packageHost = packageUri.host?.lowercase()
                        val packageIsMozilla = packageHost == "addons.mozilla.org" ||
                            packageHost?.endsWith(".addons.mozilla.org") == true ||
                            packageHost?.endsWith(".mozilla.org") == true ||
                            packageHost?.endsWith(".mozilla.net") == true
                        if (packageUri.scheme != "https" || packageHost.isNullOrBlank() || (isAmo && !packageIsMozilla)) {
                            throw IllegalArgumentException("The XPI download must use HTTPS and have a valid Mozilla host")
                        }

                        val cleanSlug = slug.ifBlank { "firefox-addon" }
                        var nativeInstalled = runCatching {
                            installGeckoExtensionSuspend(xpiUrl, cleanSlug)
                        }.getOrDefault(false)

                        val bytes = runCatching {
                            downloadExtensionBytes(xpiUrl, 30 * 1024 * 1024)
                        }.getOrNull()

                        if (!nativeInstalled && bytes != null) {
                            val ctx = com.example.gecko.ZenGeckoManager.getAppContext()
                            if (ctx != null) {
                                val extDir = java.io.File(ctx.filesDir, "zen_extensions").apply { mkdirs() }
                                val safeName = cleanSlug.lowercase().replace(Regex("[^a-z0-9._-]"), "_")
                                val cachedFile = java.io.File(extDir, "$safeName.xpi")
                                runCatching { cachedFile.writeBytes(bytes) }
                                if (cachedFile.exists() && cachedFile.length() > 0L) {
                                    nativeInstalled = runCatching {
                                        installGeckoExtensionFromFileSuspend(ctx, cachedFile, cleanSlug)
                                    }.getOrDefault(false)
                                }
                            }
                        }

                        val parsed = bytes?.let { raw ->
                            runCatching {
                                com.example.extensions.ZenExtensionCompatibility.extractPackageMetadataAndScripts(
                                    fileName = "$cleanSlug.xpi",
                                    rawBytes = raw,
                                    allowNativeBackgroundOnly = true
                                )
                            }.getOrNull()
                        }

                        if (parsed == null && !nativeInstalled && amoDisplayName.isBlank()) {
                            throw IllegalArgumentException("Failed to verify Firefox Add-on package")
                        }

                        val existing = uiState.value.firefoxExtensions.find { ext ->
                            slug.isNotBlank() && (
                                ext.amoSlug.equals(slug, ignoreCase = true) ||
                                    (amoDisplayName.isNotBlank() && ext.name.equals(amoDisplayName, ignoreCase = true))
                                )
                        }
                        val resolvedSlug = slug.ifBlank { parsed?.entity?.amoSlug ?: "firefox-addon" }
                        val resolvedName = amoDisplayName
                            .ifBlank { parsed?.entity?.name.orEmpty() }
                            .ifBlank { pageTitle?.takeIf { it.isNotBlank() } ?: resolvedSlug.replace("-", " ").trim() }

                        val baseEntity = parsed?.entity ?: FirefoxExtensionEntity(
                            id = "ff_amo_${UUID.randomUUID().toString().take(8)}",
                            name = resolvedName,
                            author = amoAuthor.ifBlank { "Mozilla Add-ons" },
                            version = amoVersion.ifBlank { "1.0.0" },
                            description = amoSummary.ifBlank { "Firefox Add-on installed from addons.mozilla.org" },
                            category = if (isDesktopListing) "Firefox Desktop Add-on" else "Firefox Mobile Add-on",
                            permissions = "Standard web permissions",
                            isInstalled = true,
                            isEnabled = true,
                            allowInPrivate = false,
                            runAt = "document_idle",
                            matchPatterns = "*://*/*",
                            amoSlug = resolvedSlug,
                            cssPayload = "",
                            jsPayload = ""
                        )

                        val finalEntity = baseEntity.copy(
                            id = existing?.id ?: baseEntity.id,
                            name = resolvedName,
                            author = amoAuthor.ifBlank { baseEntity.author },
                            version = amoVersion.ifBlank { baseEntity.version },
                            description = amoSummary.ifBlank { baseEntity.description },
                            amoSlug = resolvedSlug,
                            allowInPrivate = existing?.allowInPrivate ?: baseEntity.allowInPrivate,
                            isInstalled = true,
                            isEnabled = true
                        )
                        if (parsed != null) {
                            persistUnpackedExtensionAssets(finalEntity, parsed)
                        }
                        if (existing != null) {
                            repository.updateFirefoxExtension(finalEntity)
                        } else {
                            repository.insertFirefoxExtension(finalEntity)
                        }
                        if (nativeInstalled) {
                            com.example.gecko.ZenGeckoManager.setNativeWebExtensionAllowedInPrivate(
                                resolvedSlug,
                                finalEntity.allowInPrivate
                            )
                        }
                        pushLatestExtensionAssetsToGecko()
                        showBanner(
                            if (nativeInstalled) "Added '${finalEntity.name}' (Native WebExtension active)"
                            else "Installed '${finalEntity.name}' with desktop compatibility runtime"
                        )
                    } catch (e: Exception) {
                        val fallbackExisting = uiState.value.firefoxExtensions.find { ext ->
                            slug.isNotBlank() && ext.amoSlug.equals(slug, ignoreCase = true)
                        }
                        if (fallbackExisting != null) {
                            repository.updateFirefoxExtension(fallbackExisting.copy(isInstalled = true, isEnabled = true))
                            pushLatestExtensionAssetsToGecko()
                            showBanner("Enabled '${fallbackExisting.name}'")
                        } else {
                            showBanner("Could not install add-on: ${e.localizedMessage ?: "unsupported package"}")
                        }
                    } finally {
                        inFlightExtensionInstalls.remove(dedupeKey)
                    }
                }
            }
        }
    }

    private fun downloadExtensionText(url: String, maxBytes: Int): String =
        downloadExtensionBytes(url, maxBytes).toString(Charsets.UTF_8)

    private fun downloadExtensionBytes(url: String, maxBytes: Int): ByteArray {
        val connection = java.net.URL(url).openConnection() as java.net.HttpURLConnection
        connection.connectTimeout = 12_000
        connection.readTimeout = 20_000
        connection.instanceFollowRedirects = true
        try {
            connection.setRequestProperty("User-Agent", "ZenBrowser-Android ExtensionInstaller")
            connection.connect()
            val status = connection.responseCode
            if (connection.url.protocol != "https") throw java.io.IOException("Extension downloads may not redirect to HTTP")
            if (status !in 200..299) throw java.io.IOException("HTTP $status")
            val declaredLength = connection.contentLengthLong
            if (declaredLength > maxBytes) throw java.io.IOException("Download exceeds the size limit")
            connection.inputStream.use { input ->
                val output = java.io.ByteArrayOutputStream()
                val buffer = ByteArray(8192)
                var total = 0
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    total += count
                    if (total > maxBytes) throw java.io.IOException("Download exceeds the size limit")
                    output.write(buffer, 0, count)
                }
                return output.toByteArray()
            }
        } finally {
            connection.disconnect()
        }
    }

    fun addCustomFirefoxExtension(
        name: String,
        description: String,
        matchPatterns: String,
        runAt: String,
        allowInPrivate: Boolean,
        cssPayload: String,
        jsPayload: String
    ) {
        val cleanName = name.trim().ifEmpty { "Custom WebExtension" }
        val cleanDesc = description.trim().ifEmpty { "User-installed custom Firefox WebExtension script" }
        val ext = FirefoxExtensionEntity(
            id = "ff_custom_${UUID.randomUUID().toString().take(8)}",
            name = cleanName,
            author = "User Script / XPI",
            version = "1.0.0",
            description = cleanDesc,
            category = "Custom Add-on",
            permissions = "Access your data for matching sites",
            isInstalled = true,
            isEnabled = true,
            allowInPrivate = allowInPrivate,
            runAt = runAt,
            matchPatterns = matchPatterns.trim().ifEmpty { "*://*/*" },
            cssPayload = cssPayload.trim(),
            jsPayload = jsPayload.trim()
        )
        viewModelScope.launch {
            repository.insertFirefoxExtension(ext)
            showBanner("Added custom Firefox extension '$cleanName'")
        }
    }

    fun installUserscript(rawScript: String, fallbackUrl: String = "", fallbackName: String? = null) {
        viewModelScope.launch {
            var scriptName = fallbackName ?: fallbackUrl.substringAfterLast("/").substringBefore("?").ifBlank { "Desktop Userscript" }
            var scriptVersion = "1.0.0"
            var scriptDesc = "Desktop Userscript installed into Zen Browser"
            var scriptAuthor = "Userscript Author"
            var scriptRunAt = "document_idle"
            val matchPatterns = mutableListOf<String>()

            val lines = rawScript.lines()
            var insideHeader = false
            for (line in lines) {
                val trimmed = line.trim()
                if (trimmed.startsWith("// ==UserScript==", ignoreCase = true)) {
                    insideHeader = true
                    continue
                }
                if (trimmed.startsWith("// ==/UserScript==", ignoreCase = true)) {
                    insideHeader = false
                    break
                }
                if (insideHeader) {
                    when {
                        trimmed.startsWith("// @name", ignoreCase = true) -> {
                            val nameVal = trimmed.substringAfter("@name").trim()
                            if (nameVal.isNotBlank()) scriptName = nameVal
                        }
                        trimmed.startsWith("// @version", ignoreCase = true) -> {
                            val verVal = trimmed.substringAfter("@version").trim()
                            if (verVal.isNotBlank()) scriptVersion = verVal
                        }
                        trimmed.startsWith("// @description", ignoreCase = true) -> {
                            val descVal = trimmed.substringAfter("@description").trim()
                            if (descVal.isNotBlank()) scriptDesc = descVal
                        }
                        trimmed.startsWith("// @author", ignoreCase = true) -> {
                            val authVal = trimmed.substringAfter("@author").trim()
                            if (authVal.isNotBlank()) scriptAuthor = authVal
                        }
                        trimmed.startsWith("// @match", ignoreCase = true) -> {
                            val matchVal = trimmed.substringAfter("@match").trim()
                            if (matchVal.isNotBlank()) matchPatterns.add(matchVal)
                        }
                        trimmed.startsWith("// @include", ignoreCase = true) -> {
                            val incVal = trimmed.substringAfter("@include").trim()
                            if (incVal.isNotBlank()) matchPatterns.add(incVal)
                        }
                        trimmed.startsWith("// @run-at", ignoreCase = true) -> {
                            val runVal = trimmed.substringAfter("@run-at").trim()
                            if (runVal.isNotBlank()) scriptRunAt = runVal
                        }
                    }
                }
            }

            val ext = FirefoxExtensionEntity(
                id = "ff_userjs_${UUID.randomUUID().toString().take(8)}",
                name = scriptName,
                author = scriptAuthor,
                version = scriptVersion,
                description = scriptDesc,
                category = "Userscript",
                permissions = "Access your data for matching sites",
                isInstalled = true,
                isEnabled = true,
                allowInPrivate = true,
                runAt = scriptRunAt,
                matchPatterns = if (matchPatterns.isNotEmpty()) matchPatterns.joinToString(", ") else "*://*/*",
                amoSlug = fallbackUrl.substringAfterLast("/").substringBefore("?"),
                cssPayload = "",
                jsPayload = rawScript
            )
            repository.insertFirefoxExtension(ext)
            pushLatestExtensionAssetsToGecko()
            showBanner("Installed Userscript '$scriptName' v$scriptVersion")
        }
    }

    fun importFirefoxXpiPackage(fileName: String, inputStream: java.io.InputStream) {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val rawBytes = inputStream.readBytes()
                val lowerName = fileName.lowercase()
                if (lowerName.endsWith(".user.js") || lowerName.endsWith(".js")) {
                    installUserscript(rawBytes.toString(Charsets.UTF_8), fallbackName = fileName)
                    return@launch
                }
                val parsed = com.example.extensions.ZenExtensionCompatibility.extractPackageMetadataAndScripts(
                    fileName = fileName,
                    rawBytes = rawBytes,
                    allowNativeBackgroundOnly = true
                )
                var nativeInstalled = false
                val ctx = com.example.gecko.ZenGeckoManager.getAppContext()
                if (ctx != null && parsed.supportsNativeGecko) {
                    val extDir = java.io.File(ctx.filesDir, "zen_extensions").apply { mkdirs() }
                    val safeSlug = parsed.entity.amoSlug.ifBlank { parsed.entity.name }
                        .lowercase()
                        .replace(Regex("[^a-z0-9._-]"), "_")
                        .ifBlank { "imported_addon" }
                    val destFile = java.io.File(extDir, "$safeSlug.xpi")
                    runCatching { destFile.writeBytes(rawBytes) }
                    if (destFile.exists() && destFile.length() > 0L) {
                        nativeInstalled = runCatching {
                            installGeckoExtensionFromFileSuspend(ctx, destFile, parsed.entity.amoSlug)
                        }.getOrDefault(false)
                    }
                }
                persistUnpackedExtensionAssets(parsed.entity, parsed)
                repository.insertFirefoxExtension(parsed.entity)
                pushLatestExtensionAssetsToGecko()
                showBanner(
                    when {
                        nativeInstalled -> "Added '${parsed.entity.name}' (Native WebExtension)"
                        parsed.isCrxOrChromePackage -> "Installed Desktop/CRX extension '${parsed.entity.name}'"
                        else -> "Installed extension '${parsed.entity.name}'"
                    }
                )
            } catch (e: Exception) {
                showBanner("Could not import extension: ${e.localizedMessage ?: "invalid or unsupported package"}")
            } finally {
                runCatching { inputStream.close() }
            }
        }
    }

    fun importUnpackedExtensionDirectory(context: android.content.Context, treeUri: android.net.Uri) {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val resolver = context.contentResolver
                val rootDocId = android.provider.DocumentsContract.getTreeDocumentId(treeUri)
                val rootDocUri = android.provider.DocumentsContract.buildDocumentUriUsingTree(treeUri, rootDocId)
                var folderDisplayName = rootDocId.substringAfterLast('/').substringAfterLast(':')
                    .ifBlank { "unpacked_extension" }
                runCatching {
                    resolver.query(
                        rootDocUri,
                        arrayOf(android.provider.DocumentsContract.Document.COLUMN_DISPLAY_NAME),
                        null,
                        null,
                        null
                    )?.use { c ->
                        if (c.moveToFirst()) {
                            val dn = c.getString(0)
                            if (!dn.isNullOrBlank()) folderDisplayName = dn
                        }
                    }
                }

                val filesMap = linkedMapOf<String, ByteArray>()
                var totalBytes = 0L

                fun traverseDirectory(parentDocId: String, prefix: String) {
                    if (filesMap.size >= 400 || totalBytes > 24L * 1024 * 1024) return
                    val childrenUri = android.provider.DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId)
                    resolver.query(
                        childrenUri,
                        arrayOf(
                            android.provider.DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                            android.provider.DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                            android.provider.DocumentsContract.Document.COLUMN_MIME_TYPE
                        ),
                        null,
                        null,
                        null
                    )?.use { cursor ->
                        val idIdx = cursor.getColumnIndex(android.provider.DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                        val nameIdx = cursor.getColumnIndex(android.provider.DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                        val mimeIdx = cursor.getColumnIndex(android.provider.DocumentsContract.Document.COLUMN_MIME_TYPE)
                        while (cursor.moveToNext() && filesMap.size < 400 && totalBytes <= 24L * 1024 * 1024) {
                            val docId = if (idIdx >= 0) cursor.getString(idIdx) else continue
                            val name = if (nameIdx >= 0) cursor.getString(nameIdx) else continue
                            val mime = if (mimeIdx >= 0) cursor.getString(mimeIdx) else ""
                            val relPath = if (prefix.isBlank()) name else "$prefix/$name"
                            if (mime == android.provider.DocumentsContract.Document.MIME_TYPE_DIR) {
                                traverseDirectory(docId, relPath)
                            } else {
                                val fileUri = android.provider.DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                                val bytes = runCatching {
                                    resolver.openInputStream(fileUri)?.use { it.readBytes() }
                                }.getOrNull() ?: continue
                                if (bytes.size <= 2 * 1024 * 1024) {
                                    totalBytes += bytes.size
                                    filesMap[relPath] = bytes
                                }
                            }
                        }
                    }
                }

                traverseDirectory(rootDocId, "")
                val parsed = com.example.extensions.ZenExtensionCompatibility.extractUnpackedFilesAndMetadata(
                    folderName = folderDisplayName,
                    rawFiles = filesMap,
                    allowNativeBackgroundOnly = true
                )
                persistUnpackedExtensionAssets(parsed.entity, parsed)
                repository.insertFirefoxExtension(parsed.entity)
                pushLatestExtensionAssetsToGecko()
                showBanner("Loaded unpacked extension '${parsed.entity.name}' v${parsed.entity.version}")
            } catch (e: Exception) {
                showBanner("Could not load unpacked folder: ${e.localizedMessage ?: "missing manifest.json"}")
            }
        }
    }

    fun clearBrowsingDataAndUnpinnedTabs(onCleared: () -> Unit) {
        val state = uiState.value
        val clearedIds = state.allTabs.filter { !it.isPinned && !it.isEssential }.map { it.id }.toSet()
        clearedIds.forEach { id ->
            tabHistoryStacks.remove(id)
            tabForwardStacks.remove(id)
            pendingLoginAttempts.remove(id)
        }
        val survivingFallback = state.allTabs
            .filter {
                it.id !in clearedIds &&
                    !it.isUnloaded &&
                    (it.workspaceId == state.activeWorkspaceId || it.isEssential)
            }
            .maxByOrNull { it.lastAccessed }
        sessionState.update { sess ->
            val nextActive = if (sess.activeTabId in clearedIds || sess.activeTabId.isBlank()) {
                survivingFallback?.id ?: ""
            } else sess.activeTabId
            val secondaryClosed = sess.secondarySplitTabId != null && sess.secondarySplitTabId in clearedIds
            val primaryClosed = sess.activeTabId in clearedIds
            val nextSecondary = when {
                secondaryClosed -> null
                sess.secondarySplitTabId == nextActive -> null
                else -> sess.secondarySplitTabId
            }
            sess.copy(
                activeTabId = nextActive,
                isSplitViewEnabled = if (primaryClosed || nextSecondary == null) false else sess.isSplitViewEnabled,
                secondarySplitTabId = if (primaryClosed) null else nextSecondary,
                focusedPane = if (primaryClosed || nextSecondary == null) FocusedPane.PRIMARY else sess.focusedPane,
                desktopModeTabIds = sess.desktopModeTabIds - clearedIds,
                pendingCreatedTabs = sess.pendingCreatedTabs - clearedIds
            )
        }
        viewModelScope.launch {
            repository.clearUnpinnedTabs()
            onCleared()
        }
    }

    fun updateNavigationProgress(progress: Int, canBack: Boolean, canForward: Boolean) {
        val currentTab = uiState.value.focusedTab
        val tabId = currentTab?.id ?: ""
        val canGoBackEffective = canBack || (tabId.isNotBlank() && canTabHistoryGoBack(tabId))
        val canGoForwardEffective = canForward || (tabId.isNotBlank() && canTabForwardGoForward(tabId))
        sessionState.update {
            it.copy(
                pageLoadingProgress = progress,
                canGoBack = canGoBackEffective,
                canGoForward = canGoForwardEffective
            )
        }
    }

    fun toggleFindInPage(visible: Boolean) {
        val tabId = uiState.value.focusedTab?.id
        if (!visible && tabId != null) {
            com.example.gecko.ZenGeckoManager.clearFindInPage(tabId)
        }
        sessionState.update {
            it.copy(
                isFindInPageVisible = visible,
                findInPageQuery = if (!visible) "" else it.findInPageQuery,
                findInPageCurrent = if (!visible) 0 else it.findInPageCurrent,
                findInPageTotal = if (!visible) 0 else it.findInPageTotal
            )
        }
    }

    fun updateFindInPageQuery(query: String) {
        sessionState.update { it.copy(findInPageQuery = query) }
        val tabId = uiState.value.focusedTab?.id ?: return
        if (query.isBlank()) {
            com.example.gecko.ZenGeckoManager.clearFindInPage(tabId)
            sessionState.update { it.copy(findInPageCurrent = 0, findInPageTotal = 0) }
            return
        }
        com.example.gecko.ZenGeckoManager.findInPage(
            tabId = tabId,
            query = query,
            backward = false,
            matchCase = uiState.value.findInPageMatchCase
        ) { found, current, total ->
            sessionState.update {
                it.copy(
                    findInPageCurrent = if (found) current else 0,
                    findInPageTotal = if (found) total else 0
                )
            }
        }
    }

    fun stepFindInPage(backward: Boolean) {
        val state = uiState.value
        val tabId = state.focusedTab?.id ?: return
        val q = state.findInPageQuery
        if (q.isBlank()) return
        com.example.gecko.ZenGeckoManager.findInPage(
            tabId = tabId,
            query = q,
            backward = backward,
            matchCase = state.findInPageMatchCase
        ) { found, current, total ->
            sessionState.update {
                it.copy(
                    findInPageCurrent = if (found) current else 0,
                    findInPageTotal = if (found) total else 0
                )
            }
        }
    }

    fun toggleFindInPageMatchCase() {
        val next = !uiState.value.findInPageMatchCase
        sessionState.update { it.copy(findInPageMatchCase = next) }
        val q = uiState.value.findInPageQuery
        if (q.isNotBlank()) {
            updateFindInPageQuery(q)
        }
    }

    fun showBanner(message: String?) {
        val cfg = uiState.value.sidebarConfig
        val filtered = if (message != null) {
            val isTabClose = message.contains("Tab closed", ignoreCase = true)
            if (isTabClose && !cfg.showTabCloseNotification) null
            else if (!cfg.showActionNotifications) null
            else message
        } else null
        sessionState.update { it.copy(statusBannerMessage = filtered) }
    }

    fun updateReadingTheme(theme: com.example.data.ReadingTheme) {
        updateSidebarConfig { it.copy(readingTheme = theme) }
    }

    fun updateReadingFontSize(fontSizeSp: Int) {
        updateSidebarConfig { it.copy(readingFontSizeSp = fontSizeSp.coerceIn(14, 28)) }
    }

    fun updateReadingFont(font: com.example.data.ReadingFont) {
        updateSidebarConfig { it.copy(readingFont = font) }
    }

    fun updateForceDarkWebpages(enabled: Boolean) {
        updateSidebarConfig { it.copy(forceDarkWebpages = enabled) }
    }

    fun updatePageZoomPercent(percent: Int) {
        updateSidebarConfig { it.copy(pageZoomPercent = percent.coerceIn(50, 200)) }
    }

    fun updateAutoUnloadMinutes(minutes: Int) {
        updateSidebarConfig { it.copy(autoUnloadMinutes = minutes.coerceAtLeast(0)) }
    }

    fun updateBottomBarSwipeTabSwitch(enabled: Boolean) {
        updateSidebarConfig { it.copy(bottomBarSwipeTabSwitch = enabled) }
    }

    fun switchToAdjacentTab(next: Boolean) {
        val state = uiState.value
        val candidates = (state.currentWorkspacePinnedTabs + state.currentWorkspaceOpenTabs)
        if (candidates.size <= 1) return
        val currentId = state.focusedTab?.id ?: return
        val idx = candidates.indexOfFirst { it.id == currentId }
        if (idx < 0) return
        val targetIdx = if (next) (idx + 1) % candidates.size else (idx - 1 + candidates.size) % candidates.size
        selectTab(candidates[targetIdx].id)
    }

    fun setTabFolder(tab: TabEntity, folderName: String) {
        val cleanFolder = folderName.trim()
        viewModelScope.launch {
            repository.updateTab(tab.copy(folderName = cleanFolder))
            showBanner(if (cleanFolder.isBlank()) "Removed from folder" else "Moved to '$cleanFolder'")
        }
    }

    fun updateWorkspaceContainerIsolation(workspace: WorkspaceEntity, isolated: Boolean, customContainerId: String = "") {
        viewModelScope.launch {
            val nextCid = customContainerId.trim().ifBlank { workspace.containerId.ifBlank { "zen_ws_${workspace.id}" } }
            repository.updateWorkspace(
                workspace.copy(
                    isContainerIsolated = isolated,
                    containerId = nextCid
                )
            )
            // Recreate existing active sessions in this workspace so GeckoView binds the updated container context
            uiState.value.allTabs
                .filter { it.workspaceId == workspace.id }
                .forEach { com.example.gecko.ZenGeckoManager.removeSession(it.id) }
            showBanner(if (isolated) "${workspace.name} container isolated" else "${workspace.name} shares default container")
        }
    }

    fun saveSitePermission(domain: String, permissionType: String, decision: String) {
        viewModelScope.launch {
            repository.saveSitePermission(domain, permissionType, decision)
        }
    }

    fun deleteSitePermission(id: String) {
        viewModelScope.launch {
            repository.deleteSitePermission(id)
        }
    }

    fun clearSitePermissionsForDomain(domain: String) {
        viewModelScope.launch {
            repository.clearSitePermissionsForDomain(domain)
            showBanner("Reset permissions for $domain")
        }
    }

    fun setSiteZoomPercent(domain: String, zoomPercent: Int?) {
        val d = domain.trim().lowercase()
        if (d.isBlank()) return
        viewModelScope.launch {
            val existing = repository.getSitePreference(d) ?: com.example.data.SitePreferenceEntity(domain = d)
            repository.saveSitePreference(existing.copy(zoomPercent = zoomPercent?.coerceIn(50, 200)))
        }
    }

    fun setSiteForceDark(domain: String, forceDark: Boolean?) {
        val d = domain.trim().lowercase()
        if (d.isBlank()) return
        viewModelScope.launch {
            val existing = repository.getSitePreference(d) ?: com.example.data.SitePreferenceEntity(domain = d)
            repository.saveSitePreference(existing.copy(forceDark = forceDark))
        }
    }

    fun setSiteExternalAppPreference(domain: String, allow: Boolean?) {
        val d = domain.trim().lowercase()
        if (d.isBlank()) return
        viewModelScope.launch {
            val existing = repository.getSitePreference(d) ?: com.example.data.SitePreferenceEntity(domain = d)
            repository.saveSitePreference(existing.copy(openExternalApp = allow))
        }
    }

    fun onTabSecurityChanged(tabId: String, snapshot: com.example.gecko.TabSecuritySnapshot) {
        sessionState.update { current ->
            val updatedMap = current.tabSecuritySnapshots.toMutableMap().apply {
                put(tabId, snapshot)
            }
            current.copy(tabSecuritySnapshots = updatedMap)
        }
    }

    fun setSiteInfoSheetVisible(visible: Boolean) {
        sessionState.update { it.copy(isSiteInfoSheetVisible = visible) }
    }

    fun setQrScannerVisible(visible: Boolean) {
        sessionState.update { it.copy(isQrScannerVisible = visible) }
    }

    fun onQrCodeScanned(rawValue: String) {
        val value = rawValue.trim()
        sessionState.update { it.copy(isQrScannerVisible = false) }
        if (value.isBlank()) return
        navigateFocusedTab(value)
        showBanner("Opened QR link")
    }

    fun openShareSheet(url: String, title: String) {
        if (url.isBlank() || url.startsWith("zen://")) {
            showBanner("Open a webpage to share or export")
            return
        }
        sessionState.update { it.copy(shareSheetUrl = url, shareSheetTitle = title) }
    }

    fun closeShareSheet() {
        sessionState.update { it.copy(shareSheetUrl = null, shareSheetTitle = null) }
    }

    fun requestReadAloud() {
        val tabId = uiState.value.focusedTab?.id ?: return
        com.example.gecko.ZenGeckoManager.requestArticleTextForTts(tabId)
    }

    fun onArticleTextForTts(title: String, text: String) {
        if (text.isBlank()) return
        sessionState.update { it.copy(ttsPendingArticle = title to text) }
    }

    fun consumePendingTtsArticle() {
        sessionState.update { it.copy(ttsPendingArticle = null) }
    }

    fun setTtsSpeaking(speaking: Boolean) {
        sessionState.update { it.copy(ttsIsSpeaking = speaking) }
    }

    fun addGeneratedPassword(domain: String, url: String, username: String, password: String) {
        viewModelScope.launch {
            repository.insertPassword(
                PasswordEntity(
                    domain = domain.trim().lowercase(),
                    url = url.trim().ifBlank { "https://${domain.trim().lowercase()}" },
                    username = username.trim(),
                    password = password
                )
            )
            showBanner("Saved password for ${domain.trim()}")
        }
    }

    fun exportPasswordsCsv(): String =
        com.example.privacy.ZenPasswordGenerator.exportPasswordsAsCsv(uiState.value.savedPasswords)

    fun buildProfileBackupJson(): String {
        val s = uiState.value
        return com.example.data.ZenProfileBackupManager.encodeToJson(
            com.example.data.ZenProfileBackup(
                workspaces = s.workspaces,
                tabs = s.allTabs,
                shortcuts = s.homeShortcuts,
                customSearchEngines = s.customSearchEngines,
                passwords = s.savedPasswords,
                sitePermissions = s.sitePermissions,
                sitePreferences = s.sitePreferences,
                history = s.historyEntries,
                readingTheme = s.sidebarConfig.readingTheme.id,
                readingFontSizeSp = s.sidebarConfig.readingFontSizeSp,
                readingFont = s.sidebarConfig.readingFont.id,
                forceDarkWebpages = s.sidebarConfig.forceDarkWebpages,
                pageZoomPercent = s.sidebarConfig.pageZoomPercent,
                autoUnloadMinutes = s.sidebarConfig.autoUnloadMinutes
            )
        )
    }

    fun restoreProfileBackupJson(rawJson: String, onDone: (Boolean, String) -> Unit) {
        val backup = com.example.data.ZenProfileBackupManager.decodeFromJson(rawJson)
        if (backup == null) {
            onDone(false, "Invalid Zen backup JSON file")
            return
        }
        hasSessionTabAction = true
        viewModelScope.launch {
            try {
                // Close active Gecko sessions & WebViews and clear per-tab navigation stacks
                uiState.value.allTabs.forEach { tab ->
                    tabHistoryStacks.remove(tab.id)
                    tabForwardStacks.remove(tab.id)
                    pendingLoginAttempts.remove(tab.id)
                    com.example.gecko.ZenGeckoManager.removeSession(tab.id)
                    com.example.ui.components.ZenWebViewManager.remove(tab.id)
                }

                // Always overwrite existing tabs and history with the backup file's contents
                repository.clearAllTabs()
                repository.clearAllHistory()

                if (backup.workspaces.isNotEmpty()) {
                    repository.clearAllWorkspaces()
                    backup.workspaces.forEach { repository.insertWorkspace(it) }
                } else {
                    repository.ensureDefaultWorkspaceExists()
                }

                val defaultWsFallback = backup.workspaces.firstOrNull()?.id ?: "ws_default"
                var activeRestoredTabId: String
                var activeRestoredWsId: String

                if (backup.tabs.isNotEmpty()) {
                    backup.tabs.forEach { repository.insertTab(it) }
                    val primaryCandidate = backup.tabs.firstOrNull { !it.isUnloaded && !it.isEssential }
                        ?: backup.tabs.first()
                    activeRestoredTabId = primaryCandidate.id
                    activeRestoredWsId = primaryCandidate.workspaceId.ifBlank { defaultWsFallback }
                } else {
                    val fallbackTabId = "tab_${java.util.UUID.randomUUID().toString().take(8)}"
                    repository.insertTab(
                        com.example.data.TabEntity(
                            id = fallbackTabId,
                            workspaceId = defaultWsFallback,
                            title = "New Tab",
                            url = "zen://home",
                            sortOrder = 0,
                            lastAccessed = System.currentTimeMillis()
                        )
                    )
                    activeRestoredTabId = fallbackTabId
                    activeRestoredWsId = defaultWsFallback
                }

                if (backup.shortcuts.isNotEmpty()) {
                    repository.clearAllHomeShortcuts()
                    backup.shortcuts.forEach { repository.insertHomeShortcut(it) }
                }
                if (backup.customSearchEngines.isNotEmpty()) {
                    repository.clearAllCustomSearchEngines()
                    backup.customSearchEngines.forEach { repository.insertCustomSearchEngine(it) }
                }
                if (backup.passwords.isNotEmpty()) {
                    repository.clearAllPasswords()
                    backup.passwords.forEach { repository.insertPassword(it) }
                }
                if (backup.sitePermissions.isNotEmpty()) {
                    repository.clearAllSitePermissions()
                    backup.sitePermissions.forEach {
                        repository.saveSitePermission(it.domain, it.permissionType, it.decision)
                    }
                }
                if (backup.sitePreferences.isNotEmpty()) {
                    repository.clearAllSitePreferences()
                    backup.sitePreferences.forEach { repository.saveSitePreference(it) }
                }
                backup.history.forEach { repository.insertHistoryEntry(it) }

                repository.saveLastSessionStateImmediate(activeRestoredWsId, activeRestoredTabId)
                repository.saveLastSessionState(activeRestoredWsId, activeRestoredTabId)

                sessionState.update {
                    it.copy(
                        activeTabId = activeRestoredTabId,
                        activeWorkspaceId = activeRestoredWsId,
                        isSplitViewEnabled = false,
                        secondarySplitTabId = null,
                        focusedPane = FocusedPane.PRIMARY,
                        isSelectingSplitTabs = false,
                        selectedSplitTabIds = emptyList(),
                        pendingCreatedTabs = emptyMap(),
                        desktopModeTabIds = emptySet(),
                        pendingNewTabSwitchPrompt = null
                    )
                }

                updateSidebarConfig { cfg ->
                    cfg.copy(
                        readingTheme = com.example.data.ReadingTheme.fromId(backup.readingTheme),
                        readingFontSizeSp = backup.readingFontSizeSp.coerceIn(14, 28),
                        readingFont = com.example.data.ReadingFont.fromId(backup.readingFont),
                        forceDarkWebpages = backup.forceDarkWebpages,
                        pageZoomPercent = backup.pageZoomPercent.coerceIn(50, 200),
                        autoUnloadMinutes = backup.autoUnloadMinutes.coerceAtLeast(0)
                    )
                }
                val msg = "Restored and overwritten ${backup.tabs.size} tabs, ${backup.history.size} history & ${backup.workspaces.size} workspaces"
                showBanner(msg)
                onDone(true, msg)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (t: Throwable) {
                onDone(false, t.message ?: "Restore failed")
            }
        }
    }

    fun resetEverythingToDefaults() {
        hasSessionTabAction = true
        saveSidebarConfigJob?.cancel()
        hasPendingSidebarConfigWrite = false
        viewModelScope.launch {
            uiState.value.allTabs.forEach { tab ->
                tabHistoryStacks.remove(tab.id)
                tabForwardStacks.remove(tab.id)
                pendingLoginAttempts.remove(tab.id)
                com.example.gecko.ZenGeckoManager.removeSession(tab.id)
                com.example.ui.components.ZenWebViewManager.remove(tab.id)
            }
            animatedDownloadIds.clear()
            com.example.gecko.ZenScrollStore.clearAll(com.example.gecko.ZenGeckoManager.getAppContext())

            repository.resetAllDataToDefaults()

            val freshSidebarCfg = com.example.data.SidebarConfig(hasCompletedTutorial = true)
            val freshPrivacyCfg = com.example.data.PrivacyConfig()
            localSidebarConfig.value = freshSidebarCfg
            localPrivacyConfig.value = freshPrivacyCfg
            repository.saveLastSessionStateImmediate("ws_default", "tab_open_1")

            sessionState.value = TransientSessionState(
                activeTabId = "tab_open_1",
                activeWorkspaceId = "ws_default",
                statusBannerMessage = "Browser reset to factory defaults"
            )
        }
    }

    suspend fun runAutoUnloadSweepIfNeeded() {
        val state = uiState.value
        val minutes = state.sidebarConfig.autoUnloadMinutes
        if (minutes <= 0) return
        val cutoff = System.currentTimeMillis() - (minutes * 60_000L)
        val activeId = state.activeTabId
        val secondaryId = state.secondarySplitTabId
        val staleTabs = state.allTabs.filter { tab ->
            !tab.isUnloaded &&
                !tab.isPinned &&
                !tab.isEssential &&
                tab.id != activeId &&
                tab.id != secondaryId &&
                tab.url != "zen://home" &&
                tab.lastAccessed < cutoff
        }
        staleTabs.forEach { tab ->
            com.example.gecko.ZenGeckoManager.removeSession(tab.id)
            repository.updateTab(tab.copy(isUnloaded = true))
        }
    }

    private var searchSuggestionJob: Job? = null

    fun clearSearchSuggestions() {
        searchSuggestionJob?.cancel()
        sessionState.update { it.copy(searchSuggestions = emptyList()) }
    }

    fun evaluateQuickCalculator(raw: String): String? {
        val expr = raw.trim()
        if (expr.length < 3 || expr.length > 64) return null
        if (!expr.any { it == '+' || it == '-' || it == '*' || it == '/' || it == '%' }) return null
        if (!expr.all { it in '0'..'9' || it in "+-*/().% \t" }) return null
        return runCatching {
            val s = expr.replace(" ", "")
            var pos = 0
            fun peek(): Char = if (pos < s.length) s[pos] else '\u0000'
            fun parseExpr(): Double {
                var parseTermFn: (() -> Double)? = null
                fun parseFactor(): Double {
                    if (peek() == '+') { pos++; return parseFactor() }
                    if (peek() == '-') { pos++; return -parseFactor() }
                    if (peek() == '(') {
                        pos++
                        val v = parseExpr()
                        if (peek() != ')') throw IllegalArgumentException("Missing )")
                        pos++
                        return v
                    }
                    val start = pos
                    while (peek() in '0'..'9' || peek() == '.') pos++
                    if (start == pos) throw IllegalArgumentException("Unexpected char")
                    return s.substring(start, pos).toDouble()
                }
                fun parseTerm(): Double {
                    var x = parseFactor()
                    while (true) {
                        when (peek()) {
                            '*' -> { pos++; x *= parseFactor() }
                            '/' -> { pos++; val d = parseFactor(); if (d == 0.0) throw ArithmeticException("/0"); x /= d }
                            '%' -> { pos++; val d = parseFactor(); if (d == 0.0) throw ArithmeticException("%0"); x %= d }
                            else -> return x
                        }
                    }
                }
                parseTermFn = ::parseTerm
                var x = parseTermFn!!()
                while (true) {
                    when (peek()) {
                        '+' -> { pos++; x += parseTermFn!!() }
                        '-' -> { pos++; x -= parseTermFn!!() }
                        else -> return x
                    }
                }
            }
            val result = parseExpr()
            if (pos != s.length || result.isNaN() || result.isInfinite()) return null
            if (result == result.toLong().toDouble()) {
                result.toLong().toString()
            } else {
                String.format(java.util.Locale.US, "%.6f", result).trimEnd('0').trimEnd('.')
            }
        }.getOrNull()
    }

    fun fetchSearchSuggestions(rawQuery: String) {
        val query = rawQuery.trim()
        if (query.isEmpty() || query.startsWith("zen://")) {
            clearSearchSuggestions()
            return
        }

        searchSuggestionJob?.cancel()
        searchSuggestionJob = viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val state = uiState.value
            val localResults = mutableListOf<com.example.data.SearchSuggestionItem>()

            evaluateQuickCalculator(query)?.let { calcResult ->
                localResults.add(
                    com.example.data.SearchSuggestionItem(
                        title = "= $calcResult",
                        subtitle = "Calculator · $query",
                        target = calcResult,
                        type = com.example.data.SuggestionType.CALCULATOR
                    )
                )
            }

            val openTabMatches = state.allTabs
                .filter {
                    it.id != state.focusedTab?.id &&
                        it.url != "zen://home" &&
                        (it.title.contains(query, ignoreCase = true) || it.url.contains(query, ignoreCase = true))
                }
                .take(2)
                .map { tab ->
                    val wsName = state.workspaces.find { it.id == tab.workspaceId }?.name ?: "Open Tab"
                    com.example.data.SearchSuggestionItem(
                        title = tab.title.ifBlank { tab.url },
                        subtitle = "Switch to Tab · $wsName",
                        target = tab.url,
                        type = com.example.data.SuggestionType.OPEN_TAB,
                        tabId = tab.id
                    )
                }
            localResults.addAll(openTabMatches)

            val bookmarkMatches = state.allTabs
                .filter { it.isBookmarked && (it.title.contains(query, ignoreCase = true) || it.url.contains(query, ignoreCase = true)) }
                .take(3)
                .map {
                    com.example.data.SearchSuggestionItem(
                        title = it.title.ifBlank { it.url },
                        subtitle = it.url,
                        target = it.url,
                        type = com.example.data.SuggestionType.BOOKMARK
                    )
                }
            localResults.addAll(bookmarkMatches)

            val historyMatches = state.historyEntries
                .filter { it.title.contains(query, ignoreCase = true) || it.url.contains(query, ignoreCase = true) }
                .distinctBy { it.url }
                .take(3)
                .map {
                    com.example.data.SearchSuggestionItem(
                        title = it.title.ifBlank { it.url },
                        subtitle = it.url,
                        target = it.url,
                        type = com.example.data.SuggestionType.HISTORY
                    )
                }
            localResults.addAll(historyMatches)

            val queryItem = com.example.data.SearchSuggestionItem(
                title = query,
                subtitle = "Search ${state.activeSearchEngineLabel}",
                target = query,
                type = com.example.data.SuggestionType.SEARCH_QUERY
            )
            localResults.add(0, queryItem)

            sessionState.update { it.copy(searchSuggestions = localResults) }

            delay(150)

            try {
                val encoded = java.net.URLEncoder.encode(query, "UTF-8")
                val url = "https://duckduckgo.com/ac/?q=$encoded&type=list"
                val connection = java.net.URL(url).openConnection() as java.net.HttpURLConnection
                connection.connectTimeout = 1500
                connection.readTimeout = 1500
                connection.requestMethod = "GET"
                connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Android; Mobile)")

                if (connection.responseCode == 200) {
                    val responseText = connection.inputStream.bufferedReader().use { it.readText() }
                    val remoteSuggestions = mutableListOf<String>()

                    val jsonArray = org.json.JSONArray(responseText)
                    if (jsonArray.length() >= 2 && jsonArray.optJSONArray(1) != null) {
                        val items = jsonArray.getJSONArray(1)
                        for (i in 0 until items.length()) {
                            val text = items.optString(i)
                            if (text.isNotBlank() && !text.equals(query, ignoreCase = true)) {
                                remoteSuggestions.add(text)
                            }
                        }
                    } else {
                        for (i in 0 until jsonArray.length()) {
                            val obj = jsonArray.optJSONObject(i)
                            val phrase = obj?.optString("phrase") ?: jsonArray.optString(i)
                            if (phrase.isNotBlank() && !phrase.equals(query, ignoreCase = true)) {
                                remoteSuggestions.add(phrase)
                            }
                        }
                    }

                    val webQueryItems = remoteSuggestions.distinct().take(6).map {
                        com.example.data.SearchSuggestionItem(
                            title = it,
                            subtitle = null,
                            target = it,
                            type = com.example.data.SuggestionType.SEARCH_QUERY
                        )
                    }

                    val combined = (localResults + webQueryItems).distinctBy { "${it.type}_${it.title.lowercase()}" }
                    sessionState.update { it.copy(searchSuggestions = combined) }
                }
            } catch (e: Exception) {
                // Ignore network exceptions for search suggestions
            }
        }
    }

    class Factory(private val repository: ZenRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ZenBrowserViewModel(repository) as T
        }
    }
}
