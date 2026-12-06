package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.example.gecko.ZenErrorPages
import com.example.privacy.ZenPrivacyEngine
import com.example.ui.components.MinesweeperStatus
import com.example.ui.components.MinesweeperToolMode
import com.example.ui.components.ZenDotMatrixArtwork
import com.example.ui.components.ZenMinesweeperEngine
import com.example.ui.components.ZenPixelErrorPage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "w411dp-h915dp")
class ZenPixelErrorPageTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `dot matrix playlist starts 404 left to right blinks once and cycles moving kaomojis hearts and octopus`() {
        val playlist = ZenDotMatrixArtwork.DEFAULT_PLAYLIST
        assertTrue(playlist.size >= 30)

        // Every frame grid must be strictly 5x5
        for (frame in playlist) {
            listOf(frame.left, frame.center, frame.right).forEach { grid ->
                assertEquals(5, grid.size)
                grid.forEach { row -> assertEquals(5, row.length) }
            }
        }

        // Verify left-to-right 4 -> 4 0 -> 4 0 4 -> single blink (off -> on)
        val step1 = playlist.first { it.label == "404_step_1" }
        assertEquals(ZenDotMatrixArtwork.DIGIT_4, step1.left)
        assertEquals(ZenDotMatrixArtwork.BLANK, step1.center)
        assertEquals(ZenDotMatrixArtwork.BLANK, step1.right)

        val step2 = playlist.first { it.label == "404_step_2" }
        assertEquals(ZenDotMatrixArtwork.DIGIT_4, step2.left)
        assertEquals(ZenDotMatrixArtwork.DIGIT_0, step2.center)
        assertEquals(ZenDotMatrixArtwork.BLANK, step2.right)

        val complete = playlist.first { it.label == "404_complete" }
        assertEquals(ZenDotMatrixArtwork.DIGIT_4, complete.left)
        assertEquals(ZenDotMatrixArtwork.DIGIT_0, complete.center)
        assertEquals(ZenDotMatrixArtwork.DIGIT_4, complete.right)

        val blinkOff = playlist.first { it.label == "404_blink_off" }
        assertEquals(ZenDotMatrixArtwork.BLANK, blinkOff.left)
        assertEquals(ZenDotMatrixArtwork.BLANK, blinkOff.center)
        assertEquals(ZenDotMatrixArtwork.BLANK, blinkOff.right)

        val blinkOn = playlist.first { it.label == "404_blink_on" }
        assertEquals(ZenDotMatrixArtwork.DIGIT_4, blinkOn.left)
        assertEquals(ZenDotMatrixArtwork.DIGIT_0, blinkOn.center)
        assertEquals(ZenDotMatrixArtwork.DIGIT_4, blinkOn.right)

        // Verify requested kaomoji groups & icon animations have multiple distinct moving frames
        val groups = listOf(
            "kaomoji_gtlt_",
            "kaomoji_dot_",
            "kaomoji_xd_",
            "kaomoji_dash_",
            "kaomoji_dip_",
            "kaomoji_star_",
            "kaomoji_caret_",
            "icon_heart_",
            "icon_octopus_"
        )
        for (prefix in groups) {
            val frames = playlist.filter { it.label.startsWith(prefix) }
            assertTrue("Expected at least 2 animation frames for $prefix", frames.size >= 2)
            assertNotEquals("Expected motion between first two frames of $prefix", frames[0], frames[1])
        }
    }

    @Test
    fun `minesweeper engine guarantees safe first click flag toggling win and detonation`() {
        var state = ZenMinesweeperEngine.createInitialState(rows = 6, cols = 6, mineCount = 5)
        assertEquals(MinesweeperStatus.READY, state.status)
        assertEquals(5, state.remainingMines)

        state = ZenMinesweeperEngine.onCellTap(state, row = 2, col = 2, seed = 42L)
        assertTrue(state.minesPlaced)
        assertTrue(state.status == MinesweeperStatus.READY || state.status == MinesweeperStatus.PLAYING)
        assertTrue(state.cellAt(2, 2)?.isRevealed == true)
        assertEquals(5, state.cells.count { it.isMine })
        for (dr in -1..1) {
            for (dc in -1..1) {
                assertFalse(state.cellAt(2 + dr, 2 + dc)?.isMine == true)
            }
        }

        val hiddenTile = state.cells.first { !it.isRevealed }
        state = ZenMinesweeperEngine.setToolMode(state, MinesweeperToolMode.FLAG)
        state = ZenMinesweeperEngine.onCellTap(state, hiddenTile.row, hiddenTile.col)
        assertTrue(state.cellAt(hiddenTile.row, hiddenTile.col)?.isFlagged == true)
        assertEquals(4, state.remainingMines)

        state = ZenMinesweeperEngine.setToolMode(state, MinesweeperToolMode.BOMB)
        state = ZenMinesweeperEngine.onCellTap(state, hiddenTile.row, hiddenTile.col)
        assertFalse(state.cellAt(hiddenTile.row, hiddenTile.col)?.isRevealed == true)

        state = ZenMinesweeperEngine.toggleFlag(state, hiddenTile.row, hiddenTile.col)
        assertEquals(5, state.remainingMines)

        var wonState = state
        for (cell in wonState.cells.filter { !it.isMine && !it.isRevealed }) {
            if (wonState.status == MinesweeperStatus.WON) break
            wonState = ZenMinesweeperEngine.revealCell(wonState, cell.row, cell.col)
        }
        assertEquals(MinesweeperStatus.WON, wonState.status)
        assertTrue(wonState.cells.filter { it.isMine }.all { it.isFlagged })

        val firstMine = state.cells.first { it.isMine }
        val lostState = ZenMinesweeperEngine.revealCell(state, firstMine.row, firstMine.col)
        assertEquals(MinesweeperStatus.LOST, lostState.status)
        assertTrue(lostState.cellAt(firstMine.row, firstMine.col)?.isDetonated == true)
        assertTrue(lostState.cells.filter { it.isMine }.all { it.isRevealed })
    }

    @Test
    fun `error surface marker and zen 404 host label resolve cleanly`() {
        val offlineErr = org.mozilla.geckoview.WebRequestError(
            org.mozilla.geckoview.WebRequestError.ERROR_OFFLINE,
            org.mozilla.geckoview.WebRequestError.ERROR_CATEGORY_NETWORK
        )
        val url = ZenErrorPages.buildErrorDataUrl("https://offline.example.test", offlineErr)
        assertTrue(ZenErrorPages.isErrorSurfaceUrl(url))
        assertFalse(ZenErrorPages.isErrorSurfaceUrl("https://offline.example.test"))
        assertEquals("404 — No Internet", ZenPrivacyEngine.extractHostDisplay("zen://404"))
    }

    @Test
    fun `clicking 3-grid 404 matrix opens minesweeper with hud controls and flag bomb modes`() {
        var retryClicks = 0
        var homeClicks = 0

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            ZenPixelErrorPage(
                failedUrl = "https://unreachable.example.org/page",
                canGoBack = false,
                onRetry = { retryClicks++ },
                onGoHome = { homeClicks++ }
            )
        }
        composeRule.mainClock.advanceTimeBy(800L)

        // Initial 404 state: 3 LED grids visible, noise canvas present, minesweeper hidden
        composeRule.onNodeWithTag("zen_pixel_404_page").assertIsDisplayed()
        composeRule.onNodeWithTag("pixel_noise_canvas").assertExists()
        composeRule.onNodeWithTag("error_page_matrix_trigger").assertIsDisplayed()
        composeRule.onNodeWithTag("matrix_grid_left", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("matrix_grid_center", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("matrix_grid_right", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("NO INTERNET CONNECTION").assertIsDisplayed()
        composeRule.onNodeWithTag("minesweeper_grid_container").assertDoesNotExist()
        composeRule.onNodeWithTag("minesweeper_flag_button").assertDoesNotExist()
        composeRule.onNodeWithTag("minesweeper_bomb_button").assertDoesNotExist()

        // Tap Try Again before opening Minesweeper
        composeRule.onNodeWithTag("error_page_try_again_button").performClick()
        assertEquals(1, retryClicks)

        // Tap the 3-grid 404 matrix to open Minesweeper
        composeRule.onNodeWithTag("error_page_matrix_trigger").performClick()
        composeRule.mainClock.advanceTimeBy(1500L)

        composeRule.onNodeWithTag("minesweeper_hud_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("minesweeper_grid_container").assertIsDisplayed()
        composeRule.onNodeWithTag("minesweeper_board").assertIsDisplayed()
        composeRule.onNodeWithTag("minesweeper_flag_button").assertIsDisplayed()
        composeRule.onNodeWithTag("minesweeper_bomb_button").assertIsDisplayed()
        composeRule.onNodeWithTag("minesweeper_mine_counter").assertIsDisplayed()

        val matrixBounds = composeRule.onNodeWithTag("error_page_matrix_trigger").getBoundsInRoot()
        val hudBounds = composeRule.onNodeWithTag("minesweeper_hud_bar").getBoundsInRoot()
        val gridBounds = composeRule.onNodeWithTag("minesweeper_grid_container").getBoundsInRoot()
        assertTrue(matrixBounds.bottom <= hudBounds.top + 8.dp)
        assertTrue(hudBounds.bottom <= gridBounds.top + 8.dp)

        // Flag white tile (0, 0) using Flag mode -> mine counter drops from 10 to 09
        composeRule.onNodeWithTag("minesweeper_flag_button").performClick()
        composeRule.mainClock.advanceTimeBy(100L)
        composeRule.onNodeWithTag("minesweeper_cell_0_0").performClick()
        composeRule.mainClock.advanceTimeBy(100L)
        composeRule.onNodeWithText("M:09").assertIsDisplayed()

        // Switch to Bomb mode and dig tile (3, 3)
        composeRule.onNodeWithTag("minesweeper_bomb_button").performClick()
        composeRule.mainClock.advanceTimeBy(100L)
        composeRule.onNodeWithTag("minesweeper_cell_3_3").performClick()
        composeRule.mainClock.advanceTimeBy(100L)

        // Close Minesweeper grid & click Home
        composeRule.onNodeWithTag("minesweeper_close_button").performClick()
        composeRule.mainClock.advanceTimeBy(1500L)
        composeRule.onNodeWithTag("minesweeper_grid_container").assertDoesNotExist()
        composeRule.onNodeWithTag("error_page_home_button").performClick()
        assertEquals(1, homeClicks)
    }
}
