package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.lifecycle.ViewModelStore
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.CustomSearchEngineEntity
import com.example.data.HistoryEntryEntity
import com.example.data.HomeScreenStyle
import com.example.data.HomeShortcutEntity
import com.example.data.PasswordEntity
import com.example.data.PrivacyConfig
import com.example.data.SearchEngine
import com.example.data.SidebarConfig
import com.example.data.SidebarPosition
import com.example.data.StartPageGradientPreset
import com.example.data.TabEntity
import com.example.data.UrlBarPosition
import com.example.data.WorkspaceEntity
import com.example.data.ZenCrypto
import com.example.data.ZenDatabase
import com.example.data.ZenHomeFeedRepository
import com.example.data.ZenHomeFeedState
import com.example.data.ZenNewsItem
import com.example.data.ZenProfileBackup
import com.example.data.ZenProfileBackupManager
import com.example.data.ZenRepository
import com.example.data.ZenWeatherData
import com.example.privacy.ZenPrivacyEngine
import com.example.ui.FirefoxToolbar
import com.example.ui.ZenBrowserUiState
import com.example.ui.ZenBrowserViewModel
import com.example.ui.components.ZenHomeStartPage
import com.example.ui.components.ZenSetupWizardDialog
import com.example.ui.theme.ZenAccentTheme
import com.example.ui.theme.ZenBrowserTheme
import javax.crypto.spec.SecretKeySpec
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import java.io.File
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "w412dp-h915dp")
class ZenBrowserNewFeaturesRobolectricTest {

    private fun createTestDataStore(context: Context): Pair<DataStore<Preferences>, CoroutineScope> {
        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        val ds = PreferenceDataStoreFactory.create(
            scope = scope,
            produceFile = { File(context.filesDir, "zen_test_${UUID.randomUUID()}.preferences_pb") }
        )
        return ds to scope
    }

    @get:Rule
    val composeTestRule = createComposeRule()

    @Before
    fun setUpCoroutines() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDownCoroutines() {
        ShadowLooper.idleMainLooper()
        Dispatchers.resetMain()
    }

    @Test
    fun `bottom extension button defaults to off in bottom toolbar`() {
        val defaultConfig = SidebarConfig()
        assertFalse(defaultConfig.showBottomExtensionsButton)

        composeTestRule.setContent {
            ZenBrowserTheme {
                FirefoxToolbar(
                    uiState = ZenBrowserUiState(sidebarConfig = defaultConfig),
                    isTopBar = false,
                    onToggleSidebar = {},
                    onNavigateUrl = {},
                    onGoBack = {},
                    onGoForward = {},
                    onReload = {},
                    onGoHome = {},
                    onOpenPrivacy = {},
                    onOpenExtensions = {},
                    onToggleReader = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        assertEquals(0, composeTestRule.onAllNodesWithTag("toolbar_extensions_button").fetchSemanticsNodes().size)
    }

    @Test
    fun `bottom extension button shows in bottom toolbar when enabled`() {
        val enabledConfig = SidebarConfig(showBottomExtensionsButton = true)
        composeTestRule.setContent {
            ZenBrowserTheme {
                FirefoxToolbar(
                    uiState = ZenBrowserUiState(sidebarConfig = enabledConfig),
                    isTopBar = false,
                    onToggleSidebar = {},
                    onNavigateUrl = {},
                    onGoBack = {},
                    onGoForward = {},
                    onReload = {},
                    onGoHome = {},
                    onOpenPrivacy = {},
                    onOpenExtensions = {},
                    onToggleReader = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("toolbar_extensions_button").assertIsDisplayed()
    }

    @Test
    fun `restoreProfileBackupJson overwrites existing tabs and history with backup file contents`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, ZenDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val (testDs, dsScope) = createTestDataStore(context)
        val repo = ZenRepository(db.zenDao(), context, testDs)
        val vm = ZenBrowserViewModel(repo)
        val vmStore = ViewModelStore().apply { put("vm", vm) }

        try {
            runBlocking {
                val collector = launch(Dispatchers.Unconfined) { vm.uiState.collect { } }
                repo.seedDefaultsIfEmpty()
                repo.insertTab(
                    TabEntity(
                        id = "existing_tab_old",
                        workspaceId = "ws_default",
                        title = "Old Tab",
                        url = "https://old-site.example"
                    )
                )
                repo.insertHistoryEntry(
                    HistoryEntryEntity(
                        id = "existing_hist_old",
                        url = "https://old-history.example",
                        title = "Old History",
                        timestamp = 100L
                    )
                )
                withTimeout(5000L) {
                    vm.uiState.first { state ->
                        state.allTabs.any { it.id == "existing_tab_old" } &&
                            state.historyEntries.any { it.id == "existing_hist_old" }
                    }
                }

                val backup = ZenProfileBackup(
                    workspaces = listOf(
                        WorkspaceEntity(
                            id = "ws_restored",
                            name = "Restored Workspace",
                            iconKey = "work",
                            accentThemeId = ZenAccentTheme.MONO_CARBON.id,
                            sortOrder = 0
                        )
                    ),
                    tabs = listOf(
                        TabEntity(
                            id = "tab_restored_1",
                            workspaceId = "ws_restored",
                            title = "Restored Page",
                            url = "https://restored.example.org",
                            lastAccessed = 5000L
                        )
                    ),
                    history = listOf(
                        HistoryEntryEntity(
                            id = "hist_restored_1",
                            url = "https://restored-history.example.org",
                            title = "Restored History",
                            timestamp = 4000L
                        )
                    ),
                    autoUnloadMinutes = 15
                )
                val backupJson = ZenProfileBackupManager.encodeToJson(backup)

                val done = CompletableDeferred<Boolean>()
                vm.restoreProfileBackupJson(backupJson) { ok, _ -> done.complete(ok) }
                assertTrue(withTimeout(5000L) { done.await() })

                val afterRestore = withTimeout(5000L) {
                    vm.uiState.first { state ->
                        state.allTabs.size == 1 &&
                            state.allTabs.first().id == "tab_restored_1" &&
                            state.historyEntries.size == 1 &&
                            state.historyEntries.first().id == "hist_restored_1"
                    }
                }
                assertFalse(afterRestore.allTabs.any { it.id == "existing_tab_old" })
                assertFalse(afterRestore.historyEntries.any { it.id == "existing_hist_old" })
                assertEquals("ws_restored", afterRestore.activeWorkspaceId)
                assertEquals("tab_restored_1", afterRestore.activeTabId)
                assertEquals(15, afterRestore.sidebarConfig.autoUnloadMinutes)

                collector.cancel()
            }
        } finally {
            vmStore.clear()
            dsScope.cancel()
            ShadowLooper.idleMainLooper()
            db.close()
        }
    }

    @Test
    fun `resetEverythingToDefaults restores factory defaults for tabs history workspaces and configs`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, ZenDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        ZenCrypto.overrideKeyForTesting = SecretKeySpec(ByteArray(32) { idx -> (idx + 3).toByte() }, "AES")
        val (testDs, dsScope) = createTestDataStore(context)
        val repo = ZenRepository(db.zenDao(), context, testDs)
        val vm = ZenBrowserViewModel(repo)
        val vmStore = ViewModelStore().apply { put("vm", vm) }

        try {
            runBlocking {
                val collector = launch(Dispatchers.Unconfined) { vm.uiState.collect { } }
                repo.seedDefaultsIfEmpty()
                repo.insertWorkspace(
                    WorkspaceEntity(
                        id = "ws_custom",
                        name = "Custom",
                        iconKey = "star",
                        accentThemeId = ZenAccentTheme.MONO_CARBON.id,
                        sortOrder = 1
                    )
                )
                repo.insertTab(
                    TabEntity(
                        id = "tab_custom_99",
                        workspaceId = "ws_custom",
                        title = "Custom Tab",
                        url = "https://custom.example"
                    )
                )
                repo.insertHistoryEntry(
                    HistoryEntryEntity(
                        id = "hist_custom",
                        url = "https://custom.example",
                        title = "Custom",
                        timestamp = 1234L
                    )
                )
                repo.insertPassword(
                    PasswordEntity(
                        id = "pw_custom",
                        domain = "custom.example",
                        url = "https://custom.example/login",
                        username = "alice",
                        password = "secret"
                    )
                )
                repo.insertCustomSearchEngine(
                    CustomSearchEngineEntity(
                        id = "custom_se",
                        name = "CustomSE",
                        searchUrlTemplate = "https://custom.example/?q=%s",
                        homeDomain = "custom.example"
                    )
                )
                vm.updatePrivacyToggle(normalSearchEngineId = SearchEngine.PERPLEXITY.id)
                vm.updateShowBottomExtensionsButton(true)
                withTimeout(5000L) {
                    vm.uiState.first {
                        it.allTabs.any { t -> t.id == "tab_custom_99" } &&
                            it.savedPasswords.isNotEmpty() &&
                            it.customSearchEngines.isNotEmpty()
                    }
                }

                vm.resetEverythingToDefaults()
                val afterReset = withTimeout(5000L) {
                    vm.uiState.first { state ->
                        state.workspaces.size == 1 &&
                            state.workspaces.first().id == "ws_default" &&
                            state.allTabs.size == 1 &&
                            state.allTabs.first().id == "tab_open_1" &&
                            state.historyEntries.isEmpty() &&
                            state.savedPasswords.isEmpty() &&
                            state.customSearchEngines.isEmpty() &&
                            !state.sidebarConfig.showBottomExtensionsButton &&
                            state.privacyConfig.normalSearchEngineId == SearchEngine.DUCKDUCKGO.id
                    }
                }
                assertEquals("ws_default", afterReset.activeWorkspaceId)
                assertEquals("tab_open_1", afterReset.activeTabId)
                assertEquals(HomeScreenStyle.NORMAL, afterReset.sidebarConfig.homeScreenStyle)

                collector.cancel()
            }
        } finally {
            ZenCrypto.overrideKeyForTesting = null
            vmStore.clear()
            dsScope.cancel()
            ShadowLooper.idleMainLooper()
            db.close()
        }
    }

    @Test
    fun `setup wizard includes normal and zen homescreen selection and persists choice`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, ZenDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val (testDs, dsScope) = createTestDataStore(context)
        val repo = ZenRepository(db.zenDao(), context, testDs)
        val vm = ZenBrowserViewModel(repo)
        val vmStore = ViewModelStore().apply { put("vm", vm) }

        try {
            runBlocking {
                val collector = launch(Dispatchers.Unconfined) { vm.uiState.collect { } }
                var selectedCompletedStyle: HomeScreenStyle? = null

                composeTestRule.setContent {
                    ZenBrowserTheme {
                        ZenSetupWizardDialog(
                            uiState = ZenBrowserUiState(),
                            onDismiss = {},
                            onCompleteSetup = { _, _, _, _, _, _, homeScreenStyle ->
                                selectedCompletedStyle = homeScreenStyle
                                vm.completeSetupWizard(
                                    searchEngineId = SearchEngine.PERPLEXITY.id,
                                    sidebarPosition = SidebarPosition.LEFT,
                                    urlBarPosition = UrlBarPosition.BOTTOM,
                                    startPageGradientId = StartPageGradientPreset.CYBERWAVE_NEON.id,
                                    backgroundPlayEnabled = true,
                                    playInWindowPipEnabled = true,
                                    homeScreenStyle = homeScreenStyle
                                )
                            }
                        )
                    }
                }
                composeTestRule.waitForIdle()
                // Advance Welcome -> Search Engine -> Homescreen Style
                composeTestRule.onNodeWithTag("tutorial_next_or_done_button").performClick()
                composeTestRule.waitForIdle()
                composeTestRule.onNodeWithTag("tutorial_next_or_done_button").performClick()
                composeTestRule.waitForIdle()

                composeTestRule.onNodeWithTag("wizard_home_style_normal").performScrollTo().assertIsDisplayed()
                composeTestRule.onNodeWithTag("wizard_home_style_zen").performScrollTo().assertIsDisplayed()
                composeTestRule.onNodeWithTag("wizard_home_style_zen").performClick()
                composeTestRule.waitForIdle()

                // Advance through remaining steps (2 -> 3 -> 4 -> 5 -> 6 -> Finish Setup)
                repeat(5) {
                    composeTestRule.onNodeWithTag("tutorial_next_or_done_button").performClick()
                    composeTestRule.waitForIdle()
                }
                assertEquals(HomeScreenStyle.ZEN, selectedCompletedStyle)

                val persisted = withTimeout(5000L) {
                    vm.uiState.first {
                        it.sidebarConfig.hasCompletedTutorial &&
                            it.sidebarConfig.homeScreenStyle == HomeScreenStyle.ZEN
                    }
                }
                assertEquals(HomeScreenStyle.ZEN, persisted.sidebarConfig.homeScreenStyle)
                collector.cancel()
            }
        } finally {
            vmStore.clear()
            dsScope.cancel()
            ShadowLooper.idleMainLooper()
            db.close()
        }
    }

    @Test
    fun `quick search includes perplexity and resolves perplexity query url`() {
        assertTrue(SearchEngine.entries.contains(SearchEngine.PERPLEXITY))
        val result = ZenPrivacyEngine.resolveInputToUrl(
            rawInput = "quantum computing",
            privacyConfig = PrivacyConfig(normalSearchEngineId = SearchEngine.DUCKDUCKGO.id),
            overrideSearchEngineId = SearchEngine.PERPLEXITY.id
        )
        assertTrue(result.finalUrl.startsWith("https://www.perplexity.ai/search?q="))
        assertTrue(result.finalUrl.contains("quantum"))
    }

    @Test
    fun `auto unload sweeps stale inactive tabs while keeping active and pinned tabs loaded`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, ZenDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val (testDs, dsScope) = createTestDataStore(context)
        val repo = ZenRepository(db.zenDao(), context, testDs)
        val vm = ZenBrowserViewModel(repo)
        val vmStore = ViewModelStore().apply { put("vm", vm) }

        try {
            runBlocking {
                val collector = launch(Dispatchers.Unconfined) { vm.uiState.collect { } }
                repo.insertWorkspace(
                    WorkspaceEntity(
                        id = "ws_default",
                        name = "Default",
                        iconKey = "globe",
                        accentThemeId = ZenAccentTheme.MONO_CARBON.id,
                        sortOrder = 0
                    )
                )
                val now = System.currentTimeMillis()
                val staleTime = now - (45 * 60_000L)
                repo.insertTab(
                    TabEntity(
                        id = "tab_active",
                        workspaceId = "ws_default",
                        title = "Active",
                        url = "https://active.example",
                        lastAccessed = now
                    )
                )
                repo.insertTab(
                    TabEntity(
                        id = "tab_stale_inactive",
                        workspaceId = "ws_default",
                        title = "Stale",
                        url = "https://stale.example",
                        lastAccessed = staleTime
                    )
                )
                repo.insertTab(
                    TabEntity(
                        id = "tab_stale_pinned",
                        workspaceId = "ws_default",
                        title = "Pinned",
                        url = "https://pinned.example",
                        isPinned = true,
                        lastAccessed = staleTime
                    )
                )
                vm.selectTab("tab_active")
                vm.updateAutoUnloadMinutes(30)
                withTimeout(5000L) {
                    vm.uiState.first { state ->
                        state.activeTabId == "tab_active" &&
                            state.sidebarConfig.autoUnloadMinutes == 30 &&
                            state.allTabs.any { it.id == "tab_stale_inactive" }
                    }
                }

                vm.runAutoUnloadSweepIfNeeded()

                val afterSweep = withTimeout(5000L) {
                    vm.uiState.first { state ->
                        state.allTabs.find { it.id == "tab_stale_inactive" }?.isUnloaded == true
                    }
                }
                assertFalse(afterSweep.allTabs.first { it.id == "tab_active" }.isUnloaded)
                assertFalse(afterSweep.allTabs.first { it.id == "tab_stale_pinned" }.isUnloaded)

                collector.cancel()
            }
        } finally {
            vmStore.clear()
            dsScope.cancel()
            ShadowLooper.idleMainLooper()
            db.close()
        }
    }

    @Test
    fun `home feed repository parses open meteo weather json and google news rss xml`() {
        val weatherJson = """
            {
              "current": {
                "temperature_2m": 18.4,
                "apparent_temperature": 17.9,
                "weather_code": 2,
                "wind_speed_10m": 12.5,
                "is_day": 1
              }
            }
        """.trimIndent()
        val parsedWeather = ZenHomeFeedRepository.parseOpenMeteoJson(weatherJson, "Seattle, Washington")
        assertNotNull(parsedWeather)
        assertEquals(18.4, parsedWeather!!.temperatureCelsius, 0.01)
        assertEquals("Partly cloudy", parsedWeather.conditionLabel)
        assertEquals("Seattle, Washington", parsedWeather.locationLabel)

        val rssXml = """
            <rss version="2.0">
              <channel>
                <item>
                  <title>Local Transit Expansion Opens - City Herald</title>
                  <link>https://news.example.org/transit</link>
                  <pubDate>Sun, 06 Dec 2026 14:30:00 GMT</pubDate>
                  <source url="https://news.example.org">City Herald</source>
                </item>
              </channel>
            </rss>
        """.trimIndent()
        val parsedNews = ZenHomeFeedRepository.parseGoogleNewsRss(rssXml.byteInputStream())
        assertEquals(1, parsedNews.size)
        assertEquals("Local Transit Expansion Opens", parsedNews.first().title)
        assertEquals("City Herald", parsedNews.first().source)
        assertEquals("https://news.example.org/transit", parsedNews.first().url)
    }

    @Test
    fun `normal homescreen prompts location with disclosure stating only used for weather and news`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val app = context.applicationContext as android.app.Application
        val shadowApp = Shadows.shadowOf(app)
        shadowApp.denyPermissions(android.Manifest.permission.ACCESS_COARSE_LOCATION)

        composeTestRule.setContent {
            ZenBrowserTheme {
                ZenHomeStartPage(
                    uiState = ZenBrowserUiState(
                        homeShortcuts = listOf(
                            HomeShortcutEntity("sc_1", "Wiki", "https://wikipedia.org")
                        ),
                        sidebarConfig = SidebarConfig(
                            homeScreenStyle = HomeScreenStyle.NORMAL,
                            showHomeScreenWeather = true,
                            showHomeScreenNews = true
                        )
                    ),
                    isPrivateTab = false,
                    onNavigateUrl = {},
                    onAddHomeShortcut = { _, _ -> },
                    onUpdateHomeShortcut = { _, _, _ -> },
                    onDeleteHomeShortcut = {},
                    onUpdateCustomTextPosition = { _, _ -> },
                    onOpenStartPageCustomizer = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_location_disclosure_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_disclosure_dismiss_location").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_location_permission_card").assertIsDisplayed()
        composeTestRule
            .onNodeWithText("Location permission is only used to show current weather and local news on your homescreen.")
            .assertIsDisplayed()
    }

    @Test
    fun `normal homescreen renders weather and local news cards when permission granted`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val app = context.applicationContext as android.app.Application
        val shadowApp = Shadows.shadowOf(app)
        shadowApp.grantPermissions(android.Manifest.permission.ACCESS_COARSE_LOCATION)

        composeTestRule.setContent {
            ZenBrowserTheme {
                ZenHomeStartPage(
                    uiState = ZenBrowserUiState(
                        sidebarConfig = SidebarConfig(
                            homeScreenStyle = HomeScreenStyle.NORMAL,
                            showHomeScreenWeather = true,
                            showHomeScreenNews = true
                        ),
                        homeFeedState = ZenHomeFeedState(
                            locationPermissionGranted = true,
                            locationLabel = "Seattle, Washington",
                            weather = ZenWeatherData(
                                temperatureCelsius = 19.0,
                                conditionLabel = "Clear sky",
                                weatherCode = 0,
                                isDay = true,
                                windSpeedKmh = 10.0,
                                locationLabel = "Seattle, Washington"
                            ),
                            news = listOf(
                                ZenNewsItem(
                                    title = "Puget Sound Ferry Upgrades Announced",
                                    source = "Seattle Times",
                                    url = "https://seattletimes.example.org/ferries",
                                    publishedLabel = "06 Dec · 14:30"
                                )
                            ),
                            lastFetchedAtMs = System.currentTimeMillis()
                        )
                    ),
                    isPrivateTab = false,
                    onNavigateUrl = {},
                    onAddHomeShortcut = { _, _ -> },
                    onUpdateHomeShortcut = { _, _, _ -> },
                    onDeleteHomeShortcut = {},
                    onUpdateCustomTextPosition = { _, _ -> },
                    onOpenStartPageCustomizer = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_weather_card").assertIsDisplayed()
        composeTestRule.onNodeWithText("19°C").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_news_card").assertIsDisplayed()
        composeTestRule.onNodeWithText("Puget Sound Ferry Upgrades Announced").assertIsDisplayed()
    }
}
