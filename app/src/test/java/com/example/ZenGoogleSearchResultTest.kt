package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.ui.components.ZenGoogleSearchResultView
import com.example.ui.components.buildFakeSearchDisplayQuery
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "w411dp-h915dp")
class ZenGoogleSearchResultTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `display query strips fake trigger prefix cleanly`() {
        assertEquals(
            "who is the main character",
            buildFakeSearchDisplayQuery("? : who is the main character")
        )
        assertEquals(
            "who is the main character",
            buildFakeSearchDisplayQuery("who is the main character")
        )
    }

    @Test
    fun `fake ai overview matches reference layout and keeps loading on section and link clicks`() {
        var navigatedAway = false
        var latestLoadingState = false
        var latestLoadingTarget: String? = null
        var resetSignal by mutableStateOf(0)

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            ZenGoogleSearchResultView(
                query = "? : who is the main character",
                onNavigateUrl = { navigatedAway = true },
                onInfiniteLoadingChanged = { loading, target ->
                    latestLoadingState = loading
                    latestLoadingTarget = target
                },
                resetLoadingSignal = resetSignal
            )
        }

        // Advance past the initial AI Overview shimmer delay
        composeRule.mainClock.advanceTimeBy(1200L)

        composeRule.onNodeWithTag("zen_google_search_results_page").assertIsDisplayed()
        composeRule.onNodeWithTag("google_search_pill").assertIsDisplayed()
        composeRule.onNodeWithText("who is the main character").assertIsDisplayed()
        composeRule.onNodeWithText("AI Overview").assertIsDisplayed()
        composeRule.onNodeWithText("Show more").assertIsDisplayed()
        composeRule.onNodeWithTag("search_tab_all").assertIsDisplayed()
        composeRule.onNodeWithTag("search_tab_images").assertIsDisplayed()
        composeRule.onAllNodesWithTag("fake_search_result_card").onFirst().assertIsDisplayed()

        // Clicking a section tab like Images enters continuous infinite loading
        composeRule.onNodeWithTag("search_tab_images").performClick()
        composeRule.mainClock.advanceTimeBy(500L)
        assertTrue(latestLoadingState)
        assertEquals("Images", latestLoadingTarget)
        composeRule.onNodeWithTag("fake_search_infinite_loader").assertIsDisplayed()
        assertFalse(navigatedAway)

        // Switching back to All returns to the AI Overview page
        composeRule.onNodeWithTag("search_tab_all").performClick()
        composeRule.mainClock.advanceTimeBy(300L)
        assertFalse(latestLoadingState)
        composeRule.onNodeWithText("Show more").assertIsDisplayed()

        // Clicking a result link enters infinite loading instead of navigating away
        composeRule.onAllNodesWithTag("fake_search_result_card").onFirst().performClick()
        composeRule.mainClock.advanceTimeBy(500L)
        assertTrue(latestLoadingState)
        assertTrue(latestLoadingTarget?.contains("wikipedia.org") == true)
        composeRule.onNodeWithTag("fake_search_infinite_loader").assertIsDisplayed()
        assertFalse(navigatedAway)

        // Reset signal (back gesture / button) returns cleanly to AI Overview
        resetSignal++
        composeRule.mainClock.advanceTimeBy(300L)
        assertFalse(latestLoadingState)
        composeRule.onNodeWithText("AI Overview").assertIsDisplayed()

        // Expanding Show more reveals bullets, source chips, and Show less
        composeRule.onNodeWithTag("ai_overview_show_more_button").performClick()
        composeRule.mainClock.advanceTimeBy(300L)
        composeRule.onNodeWithTag("ai_overview_show_less_button").assertExists()
    }
}
