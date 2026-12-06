package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import com.example.data.FirefoxExtensionEntity
import com.example.data.SidebarConfig
import com.example.data.SidebarToolItem
import com.example.data.SidebarWidthMode
import com.example.data.TopToolbarToolItem
import com.example.data.WorkspaceEntity
import com.example.ui.ZenBrowserUiState
import com.example.ui.components.ZenExtensionsMenuPopup
import com.example.ui.components.ZenSidebarPanel
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class SidePanelExtensionsRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun sampleUiState(sidebarConfig: SidebarConfig): ZenBrowserUiState {
        val defaultWs = WorkspaceEntity(
            id = "ws_default",
            name = "Default",
            iconKey = "spa",
            accentThemeId = "mono_carbon",
            sortOrder = 0
        )
        val ublock = FirefoxExtensionEntity(
            id = "ff_ublock_origin",
            name = "uBlock Origin",
            author = "Raymond Hill",
            version = "1.58.0",
            description = "Blocker",
            category = "Privacy & Security",
            permissions = "All sites",
            isInstalled = true,
            isEnabled = true,
            amoSlug = "ublock-origin"
        )
        return ZenBrowserUiState(
            workspaces = listOf(defaultWs),
            activeWorkspaceId = defaultWs.id,
            sidebarConfig = sidebarConfig,
            isSidebarOpen = true,
            firefoxExtensions = listOf(ublock)
        )
    }

    @Test
    fun `top extensions button stays visible and opens menu in compact scaled sidebar with all top tools`() {
        val cfg = SidebarConfig(
            widthMode = SidebarWidthMode.COMPACT,
            sidebarUiScale = 1.35f,
            showSidebarNavControls = true,
            enabledTopToolbarTools = TopToolbarToolItem.entries.toList()
        )
        val uiState = sampleUiState(cfg)

        composeTestRule.setContent {
            var showExtPopup by remember { mutableStateOf(false) }
            Box(modifier = Modifier.fillMaxSize()) {
                ZenSidebarPanel(
                    uiState = uiState,
                    onSelectWorkspace = {},
                    onSelectTab = {},
                    onCreateNewTab = {},
                    onNewTabSwipeGesture = {},
                    onTabSwipeGesture = { _, _ -> },
                    onUnloadTab = {},
                    onCloseTab = {},
                    onTogglePinTab = {},
                    onToggleBookmarkTab = {},
                    onToggleEssentialTab = {},
                    onMoveTabToWorkspace = { _, _ -> },
                    onReorderTabs = { _, _, _ -> },
                    onMergeTabsIntoSplitView = { _, _ -> },
                    onConfirmSplitWithHomepage = {},
                    onCancelSplitSelection = {},
                    onNavigateUrl = {},
                    onGoBack = {},
                    onGoForward = {},
                    onReload = {},
                    onGoHome = {},
                    onClearSidebarSearchFocusRequest = {},
                    onOpenSheet = {},
                    onOpenExtensions = { showExtPopup = true },
                    onToggleSplitView = {},
                    onToggleReaderMode = {},
                    onToggleMediaPlayPause = {},
                    onDismissMediaBar = {},
                    onClearUnpinnedTabs = {}
                )
                if (showExtPopup) {
                    ZenExtensionsMenuPopup(
                        uiState = uiState,
                        activeTabDomain = "example.com",
                        onDismiss = { showExtPopup = false },
                        onSelectExtension = {},
                        onToggleExtension = {},
                        onOpenManageExtensions = {}
                    )
                }
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("sidebar_nav_extensions_button")
            .assertIsDisplayed()
            .assertWidthIsAtLeast(24.dp)
            .assertHeightIsAtLeast(24.dp)
            .performClick()

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("zen_extensions_menu_popup").assertIsDisplayed()
    }

    @Test
    fun `bottom quick tool extensions button opens menu even when all quick tools are enabled`() {
        val cfg = SidebarConfig(
            widthMode = SidebarWidthMode.COMPACT,
            enabledSidebarTools = SidebarToolItem.entries.toList()
        )
        val uiState = sampleUiState(cfg)

        composeTestRule.setContent {
            var showExtPopup by remember { mutableStateOf(false) }
            Box(modifier = Modifier.fillMaxSize()) {
                ZenSidebarPanel(
                    uiState = uiState,
                    onSelectWorkspace = {},
                    onSelectTab = {},
                    onCreateNewTab = {},
                    onNewTabSwipeGesture = {},
                    onTabSwipeGesture = { _, _ -> },
                    onUnloadTab = {},
                    onCloseTab = {},
                    onTogglePinTab = {},
                    onToggleBookmarkTab = {},
                    onToggleEssentialTab = {},
                    onMoveTabToWorkspace = { _, _ -> },
                    onReorderTabs = { _, _, _ -> },
                    onMergeTabsIntoSplitView = { _, _ -> },
                    onConfirmSplitWithHomepage = {},
                    onCancelSplitSelection = {},
                    onNavigateUrl = {},
                    onGoBack = {},
                    onGoForward = {},
                    onReload = {},
                    onGoHome = {},
                    onClearSidebarSearchFocusRequest = {},
                    onOpenSheet = {},
                    onOpenExtensions = { showExtPopup = true },
                    onToggleSplitView = {},
                    onToggleReaderMode = {},
                    onToggleMediaPlayPause = {},
                    onDismissMediaBar = {},
                    onClearUnpinnedTabs = {}
                )
                if (showExtPopup) {
                    ZenExtensionsMenuPopup(
                        uiState = uiState,
                        activeTabDomain = "example.com",
                        onDismiss = { showExtPopup = false },
                        onSelectExtension = {},
                        onToggleExtension = {},
                        onOpenManageExtensions = {}
                    )
                }
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("quick_tool_firefox_extensions")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("zen_extensions_menu_popup").assertIsDisplayed()
    }

    @Test
    fun `top extensions button remains accessible when nav controls toggle is off`() {
        val cfg = SidebarConfig(
            showSidebarNavControls = false,
            enabledTopToolbarTools = listOf(TopToolbarToolItem.BACK, TopToolbarToolItem.EXTENSIONS)
        )
        val uiState = sampleUiState(cfg)

        composeTestRule.setContent {
            var showExtPopup by remember { mutableStateOf(false) }
            ZenSidebarPanel(
                uiState = uiState,
                onSelectWorkspace = {},
                onSelectTab = {},
                onCreateNewTab = {},
                onNewTabSwipeGesture = {},
                onTabSwipeGesture = { _, _ -> },
                onUnloadTab = {},
                onCloseTab = {},
                onTogglePinTab = {},
                onToggleBookmarkTab = {},
                onToggleEssentialTab = {},
                onMoveTabToWorkspace = { _, _ -> },
                onReorderTabs = { _, _, _ -> },
                onMergeTabsIntoSplitView = { _, _ -> },
                onConfirmSplitWithHomepage = {},
                onCancelSplitSelection = {},
                onNavigateUrl = {},
                onGoBack = {},
                onGoForward = {},
                onReload = {},
                onGoHome = {},
                onClearSidebarSearchFocusRequest = {},
                onOpenSheet = {},
                onOpenExtensions = { showExtPopup = true },
                onToggleSplitView = {},
                onToggleReaderMode = {},
                onToggleMediaPlayPause = {},
                onDismissMediaBar = {},
                onClearUnpinnedTabs = {}
            )
            if (showExtPopup) {
                ZenExtensionsMenuPopup(
                    uiState = uiState,
                    activeTabDomain = "example.com",
                    onDismiss = { showExtPopup = false },
                    onSelectExtension = {},
                    onToggleExtension = {},
                    onOpenManageExtensions = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("sidebar_nav_back_button").assertDoesNotExist()
        composeTestRule.onNodeWithTag("sidebar_nav_extensions_button")
            .assertIsDisplayed()
            .performClick()

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("zen_extensions_menu_popup").assertIsDisplayed()
    }

    @Test
    fun `clicking inside extensions menu popup surface does not dismiss it`() {
        val uiState = sampleUiState(SidebarConfig())
        var dismissed = false
        var openedManager = false

        composeTestRule.setContent {
            ZenExtensionsMenuPopup(
                uiState = uiState,
                activeTabDomain = "example.com",
                onDismiss = { dismissed = true },
                onSelectExtension = {},
                onToggleExtension = {},
                onOpenManageExtensions = { openedManager = true }
            )
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("zen_extensions_menu_popup").assertIsDisplayed()

        // Tap on non-button text inside the popup surface; must NOT pass through to backdrop
        composeTestRule.onNodeWithText("Tracking Protection").performClick()
        composeTestRule.waitForIdle()
        assertTrue(!dismissed)
        composeTestRule.onNodeWithTag("zen_extensions_menu_popup").assertIsDisplayed()

        // Tap on "+" tile to open extension manager
        composeTestRule.onNodeWithTag("add_extension_tile").performClick()
        composeTestRule.waitForIdle()
        assertTrue(dismissed)
        assertTrue(openedManager)
    }
}
