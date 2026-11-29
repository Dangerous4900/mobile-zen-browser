package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.PrivacyConfig
import com.example.privacy.ZenPrivacyEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Zen Browser", appName)
    }

    @Test
    fun `zen privacy engine strips tracking params and upgrades https`() {
        val config = PrivacyConfig(
            httpsEverywhere = true,
            stripTrackingParams = true
        )
        val rawUrl = "http://example.com/article?id=42&utm_source=newsletter&fbclid=xyz987"
        val result = ZenPrivacyEngine.sanitizeUrl(rawUrl, config)

        assertTrue(result.upgradedToHttps)
        assertEquals(2, result.strippedParamsCount)
        assertEquals("https://example.com/article?id=42", result.finalUrl)
    }

    @Test
    fun `zen privacy engine intercepts known tracker domains`() {
        val blocked = ZenPrivacyEngine.matchTrackerRequest("https://www.google-analytics.com/collect?v=1")
        assertNotNull(blocked)
        assertEquals("google-analytics.com", blocked?.domain)

        val allowed = ZenPrivacyEngine.matchTrackerRequest("https://en.m.wikipedia.org/wiki/Zen")
        assertNull(allowed)
    }

    @Test
    fun `sidebar config defaults new tab position to bottom`() {
        val config = com.example.data.SidebarConfig()
        assertEquals(com.example.data.NewTabPosition.BOTTOM, config.newTabPosition)
    }

    @Test
    fun `history nav entry formats title and steps back correctly`() {
        val entry = com.example.data.HistoryNavEntry(
            title = "Example Domain",
            url = "https://example.com",
            stepsBack = 2
        )
        assertEquals("Example Domain", entry.title)
        assertEquals("https://example.com", entry.url)
        assertEquals(2, entry.stepsBack)
    }

    @Test
    fun `sidebar config enables archive box and removes legacy library and download manager tools`() {
        val config = com.example.data.SidebarConfig()
        val toolIds = com.example.data.SidebarToolItem.entries.map { it.id }
        assertTrue(toolIds.contains("archive_box"))
        assertTrue(!toolIds.contains("library"))
        assertTrue(!toolIds.contains("download_manager"))
        assertTrue(config.enabledSidebarTools.contains(com.example.data.SidebarToolItem.ARCHIVE_BOX))
    }

    @Test
    fun `sidebar box tabs contain offline downloads bookmarks spaces and history`() {
        val boxTabNames = com.example.data.SidebarBoxTab.entries.map { it.name }
        assertEquals(
            listOf("OFFLINE", "DOWNLOADS", "BOOKMARKS", "SPACES", "HISTORY"),
            boxTabNames
        )
    }

    @Test
    fun `zen adblock loads extension assets and blocks ad domains and popup redirects`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        com.example.privacy.ZenAdBlockList.load(context)
        assertTrue(com.example.privacy.ZenAdBlockList.isBlockedHost("pagead2.googlesyndication.com"))
        assertTrue(com.example.privacy.ZenAdBlockList.cosmeticScript().isNotBlank())
        assertTrue(ZenPrivacyEngine.isAdOrPopupRedirect("https://example.org/out?zoneid=12345", userInitiated = false))
        assertTrue(ZenPrivacyEngine.isLikelyPopupRedirectQuery("https://track.site/go?clickid=abc"))
        assertTrue(context.assets.list("extensions/zen_adblock")?.toSet()?.containsAll(
            listOf("manifest.json", "background.js", "content.js", "page_shield.js", "cosmetic.css", "domains.txt")
        ) == true)
    }

    @Test
    fun `sidebar tool item excludes compact mode button`() {
        val toolIds = com.example.data.SidebarToolItem.entries.map { it.id }
        assertTrue(!toolIds.contains("compact_mode"))
        assertTrue(com.example.data.SidebarConfig().enabledSidebarTools.none { it.id == "compact_mode" })
    }

    @Test
    fun `zen downloader supports pause resume and cancel actions`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val blockingStream = object : java.io.InputStream() {
            @Volatile
            private var closed = false
            override fun read(): Int {
                if (closed) throw java.io.IOException("closed")
                Thread.sleep(25)
                if (closed) throw java.io.IOException("closed")
                return 0x41
            }
            override fun read(b: ByteArray, off: Int, len: Int): Int {
                if (closed) throw java.io.IOException("closed")
                Thread.sleep(25)
                if (closed) throw java.io.IOException("closed")
                b[off] = 0x41
                return 1
            }
            override fun close() {
                closed = true
            }
        }
        val states = java.util.Collections.synchronizedList(mutableListOf<String>())
        val latch = java.util.concurrent.CountDownLatch(1)
        val id = "dl_test_ctrl"
        com.example.downloads.ZenDownloader.save(
            context = context,
            fileName = "test.bin",
            mimeType = "application/octet-stream",
            input = blockingStream,
            downloadId = id,
            url = "https://example.com/test.bin",
            totalBytes = 1024L,
            onDone = { _, _ -> latch.countDown() },
            onStateChange = { state, _, _, _ -> states.add(state) }
        )

        com.example.downloads.ZenDownloader.pause(context, id)
        assertTrue(com.example.downloads.ZenDownloader.isPaused(id))
        com.example.downloads.ZenDownloader.resume(context, id)
        assertTrue(!com.example.downloads.ZenDownloader.isPaused(id))
        com.example.downloads.ZenDownloader.cancel(context, id)
        assertTrue(com.example.downloads.ZenDownloader.wasCancelled(id))
        assertTrue(latch.await(10, java.util.concurrent.TimeUnit.SECONDS))
        assertEquals(listOf("paused", "downloading", "cancelled"), states)
    }

    @Test
    fun `navigation back edge detection opens sidebar on left edge and goes back on right edge`() {
        val leftSwipeRightAction = com.example.ui.resolveNavigationBackAction(
            swipeEdge = androidx.activity.BackEventCompat.EDGE_LEFT,
            touchX = 12f,
            viewportWidthPx = 1080,
            backSwipeMode = com.example.data.BackSwipeSidebarMode.LEFT_SIDEBAR_RIGHT_BACK,
            horizontalSwipeMode = com.example.data.HorizontalSwipeNavigationMode.SWIPE_RIGHT_PANEL_LEFT_BACK,
            canGoBackInPage = true
        )
        assertEquals(com.example.ui.NavigationBackAction.OPEN_SIDEBAR, leftSwipeRightAction)

        val rightSwipeLeftAction = com.example.ui.resolveNavigationBackAction(
            swipeEdge = androidx.activity.BackEventCompat.EDGE_RIGHT,
            touchX = 1068f,
            viewportWidthPx = 1080,
            backSwipeMode = com.example.data.BackSwipeSidebarMode.LEFT_SIDEBAR_RIGHT_BACK,
            horizontalSwipeMode = com.example.data.HorizontalSwipeNavigationMode.SWIPE_RIGHT_PANEL_LEFT_BACK,
            canGoBackInPage = true
        )
        assertEquals(com.example.ui.NavigationBackAction.GO_BACK_PAGE, rightSwipeLeftAction)

        val rightSwipeAtFirstPage = com.example.ui.resolveNavigationBackAction(
            swipeEdge = androidx.activity.BackEventCompat.EDGE_RIGHT,
            touchX = 1068f,
            viewportWidthPx = 1080,
            backSwipeMode = com.example.data.BackSwipeSidebarMode.LEFT_SIDEBAR_RIGHT_BACK,
            horizontalSwipeMode = com.example.data.HorizontalSwipeNavigationMode.SWIPE_RIGHT_PANEL_LEFT_BACK,
            canGoBackInPage = false
        )
        assertEquals(com.example.ui.NavigationBackAction.NO_OP_AT_FIRST_PAGE, rightSwipeAtFirstPage)

        val fallbackTouchLeft = com.example.ui.resolveNavigationBackAction(
            swipeEdge = com.example.ui.BACK_EDGE_NONE,
            touchX = 16f,
            viewportWidthPx = 1080,
            backSwipeMode = com.example.data.BackSwipeSidebarMode.LEFT_SIDEBAR_RIGHT_BACK,
            horizontalSwipeMode = com.example.data.HorizontalSwipeNavigationMode.SWIPE_RIGHT_PANEL_LEFT_BACK,
            canGoBackInPage = true
        )
        assertEquals(com.example.ui.NavigationBackAction.OPEN_SIDEBAR, fallbackTouchLeft)

        val fallbackCancelledRight = com.example.ui.resolveNavigationBackAction(
            swipeEdge = com.example.ui.BACK_EDGE_NONE,
            touchX = null,
            viewportWidthPx = 1080,
            recentCancelledEdge = androidx.activity.BackEventCompat.EDGE_RIGHT,
            backSwipeMode = com.example.data.BackSwipeSidebarMode.LEFT_SIDEBAR_RIGHT_BACK,
            horizontalSwipeMode = com.example.data.HorizontalSwipeNavigationMode.SWIPE_RIGHT_PANEL_LEFT_BACK,
            canGoBackInPage = true
        )
        assertEquals(com.example.ui.NavigationBackAction.GO_BACK_PAGE, fallbackCancelledRight)

        val swappedModeRightEdge = com.example.ui.resolveNavigationBackAction(
            swipeEdge = androidx.activity.BackEventCompat.EDGE_RIGHT,
            touchX = 1068f,
            viewportWidthPx = 1080,
            backSwipeMode = com.example.data.BackSwipeSidebarMode.LEFT_SIDEBAR_RIGHT_BACK,
            horizontalSwipeMode = com.example.data.HorizontalSwipeNavigationMode.SWIPE_LEFT_PANEL_RIGHT_BACK,
            canGoBackInPage = true
        )
        assertEquals(com.example.ui.NavigationBackAction.OPEN_SIDEBAR, swappedModeRightEdge)
    }

    @Test
    fun `colorful gradients are included by default and pip is enabled by default`() {
        val colorfulPresets = com.example.data.StartPageGradientPreset.entries.filter { it.isColorful }
        assertTrue(colorfulPresets.size >= 8)
        assertEquals(
            com.example.data.StartPageGradientPreset.CYBERWAVE_NEON,
            com.example.data.StartPageGradientPreset.fromId("cyberwave_neon")
        )
        assertEquals(
            com.example.data.StartPageGradientPreset.PITCH_BLACK_AMOLED,
            com.example.data.StartPageGradientPreset.fromId("unknown_id")
        )
        val cfg = com.example.data.SidebarConfig()
        assertTrue(cfg.playInWindowPipEnabled)
        assertTrue(cfg.backgroundPlayEnabled)
    }

    @Test
    fun `zen scroll store normalizes urls saves restores and clears`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        com.example.gecko.ZenScrollStore.clearAll(context)

        assertNull(com.example.gecko.ZenScrollStore.normalizeUrl("zen://home"))
        assertNull(com.example.gecko.ZenScrollStore.normalizeUrl("about:blank"))
        assertEquals(
            "https://example.com/articles/1",
            com.example.gecko.ZenScrollStore.normalizeUrl("https://example.com/articles/1/#comments")
        )

        com.example.gecko.ZenScrollStore.saveScrollY(context, "https://example.com/articles/1/", 840)
        assertEquals(
            840,
            com.example.gecko.ZenScrollStore.getScrollY(context, "https://example.com/articles/1#top")
        )

        com.example.gecko.ZenScrollStore.clearAll(context)
        assertEquals(0, com.example.gecko.ZenScrollStore.getScrollY(context, "https://example.com/articles/1"))
    }

    @Test
    fun `zen extension compatibility resolves mobile firefox amo handles large xpi and rejects chrome crx`() {
        val mobileAmo = com.example.extensions.ZenExtensionCompatibility.resolveInstallTarget(
            "https://addons.mozilla.org/en-US/android/addon/ublock-origin/"
        )
        assertTrue(mobileAmo is com.example.extensions.ExtensionInstallTarget.AmoAddon)
        assertEquals("ublock-origin", (mobileAmo as com.example.extensions.ExtensionInstallTarget.AmoAddon).slug)

        val directAmoFile = com.example.extensions.ZenExtensionCompatibility.resolveInstallTarget(
            "https://addons.mozilla.org/firefox/downloads/file/4391000/ublock_origin-1.61.2.xpi"
        )
        assertTrue(directAmoFile is com.example.extensions.ExtensionInstallTarget.DirectXpiUrl)

        val cws = com.example.extensions.ZenExtensionCompatibility.resolveInstallTarget(
            "https://chromewebstore.google.com/detail/dark-reader/eimadpbcbfnmbkopoojfekhnkhdbieeh"
        )
        assertTrue(cws is com.example.extensions.ExtensionInstallTarget.Unsupported)

        val crxUrl = com.example.extensions.ZenExtensionCompatibility.resolveInstallTarget(
            "https://example.com/extension/helper.crx"
        )
        assertTrue(crxUrl is com.example.extensions.ExtensionInstallTarget.Unsupported)

        val userscript = com.example.extensions.ZenExtensionCompatibility.resolveInstallTarget(
            "https://greasyfork.org/scripts/1234-test/code/test.user.js"
        )
        assertTrue(userscript is com.example.extensions.ExtensionInstallTarget.UserscriptUrl)

        // Build synthetic Firefox .xpi ZIP with > 2,200 entries (like real uBlock Origin / Dark Reader packages)
        val zipOut = java.io.ByteArrayOutputStream()
        java.util.zip.ZipOutputStream(zipOut).use { zos ->
            zos.putNextEntry(java.util.zip.ZipEntry("manifest.json"))
            zos.write(
                """
                {
                  "manifest_version": 2,
                  "name": "__MSG_extName__",
                  "version": "1.61.2",
                  "description": "__MSG_extDesc__",
                  "browser_specific_settings": {
                    "gecko": { "id": "ublock-test@example.org" }
                  },
                  "content_scripts": [
                    {
                      "matches": ["https://*/*"],
                      "css": ["styles/site.css"],
                      "js": ["scripts/content.js"],
                      "run_at": "document_end"
                    }
                  ],
                  "background": { "scripts": ["bg.js"] }
                }
                """.trimIndent().toByteArray(Charsets.UTF_8)
            )
            zos.closeEntry()

            zos.putNextEntry(java.util.zip.ZipEntry("_locales/en/messages.json"))
            zos.write(
                """
                {
                  "extName": { "message": "uBlock Origin Mobile" },
                  "extDesc": { "message": "Efficient wide-spectrum blocker" }
                }
                """.trimIndent().toByteArray(Charsets.UTF_8)
            )
            zos.closeEntry()

            zos.putNextEntry(java.util.zip.ZipEntry("styles/site.css"))
            zos.write("body { scroll-behavior: smooth; }".toByteArray(Charsets.UTF_8))
            zos.closeEntry()

            zos.putNextEntry(java.util.zip.ZipEntry("scripts/content.js"))
            zos.write("window.__zenExtLoaded = true;".toByteArray(Charsets.UTF_8))
            zos.closeEntry()

            for (i in 1..2200) {
                zos.putNextEntry(java.util.zip.ZipEntry("assets/filters/list_$i.txt"))
                zos.write("filter".toByteArray(Charsets.UTF_8))
                zos.closeEntry()
            }
        }

        val parsed = com.example.extensions.ZenExtensionCompatibility.extractPackageMetadataAndScripts(
            fileName = "ublock-origin.xpi",
            rawBytes = zipOut.toByteArray()
        )
        assertTrue(parsed.supportsNativeGecko)
        assertEquals("uBlock Origin Mobile", parsed.entity.name)
        assertEquals("1.61.2", parsed.entity.version)
        assertEquals("document_end", parsed.entity.runAt)
        assertTrue(parsed.entity.cssPayload.contains("scroll-behavior: smooth"))
        assertTrue(parsed.entity.jsPayload.contains("__zenExtLoaded"))
        assertTrue(parsed.warnings.contains("background/service_worker"))
    }

    @Test
    fun `zen page ux built-in extension assets are packaged with native messaging`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val files = context.assets.list("extensions/zen_page_ux")?.toSet().orEmpty()
        assertTrue(files.containsAll(listOf("manifest.json", "background.js", "content.js")))
        val manifest = context.assets.open("extensions/zen_page_ux/manifest.json").bufferedReader().use { it.readText() }
        assertTrue(manifest.contains("nativeMessaging"))
        assertTrue(manifest.contains("nativeMessagingFromContent"))
        val contentJs = context.assets.open("extensions/zen_page_ux/content.js").bufferedReader().use { it.readText() }
        assertTrue(contentJs.contains("setupExtensionStoreBridge"))
        assertTrue(contentJs.contains("installAmoExtension"))
        assertTrue(contentJs.contains("withinPipTransition"))
    }

    @Test
    fun `native firefox xpi without static content scripts is accepted when background or gecko id exists`() {
        val zipOut = java.io.ByteArrayOutputStream()
        java.util.zip.ZipOutputStream(zipOut).use { zos ->
            zos.putNextEntry(java.util.zip.ZipEntry("manifest.json"))
            zos.write(
                """
                {
                  "manifest_version": 2,
                  "name": "Privacy Guardian",
                  "version": "1.6.2",
                  "description": "Blocks trackers natively in Gecko",
                  "browser_specific_settings": {
                    "gecko": { "id": "privacy-guardian@example.org" }
                  },
                  "permissions": ["webRequest", "webRequestBlocking", "<all_urls>"],
                  "background": { "scripts": ["background.js"] }
                }
                """.trimIndent().toByteArray(Charsets.UTF_8)
            )
            zos.closeEntry()
            zos.putNextEntry(java.util.zip.ZipEntry("background.js"))
            zos.write("console.log('bg');".toByteArray(Charsets.UTF_8))
            zos.closeEntry()
        }

        val parsed = com.example.extensions.ZenExtensionCompatibility.extractPackageMetadataAndScripts(
            fileName = "privacy-guardian.xpi",
            rawBytes = zipOut.toByteArray(),
            allowNativeBackgroundOnly = true
        )
        assertTrue(parsed.supportsNativeGecko)
        assertEquals("Privacy Guardian", parsed.entity.name)
        assertEquals("1.6.2", parsed.entity.version)
        assertTrue(parsed.warnings.contains("background/service_worker"))
    }

    @Test
    fun `amo slug resolves cleanly without full url`() {
        val bareSlug = com.example.extensions.ZenExtensionCompatibility.resolveInstallTarget("ublock-origin")
        assertTrue(bareSlug is com.example.extensions.ExtensionInstallTarget.AmoAddon)
        assertEquals("ublock-origin", (bareSlug as com.example.extensions.ExtensionInstallTarget.AmoAddon).slug)
    }

    @Test
    fun `default sidebar config includes extensions icon and biometric grace period rules`() {
        val defaultCfg = com.example.data.SidebarConfig()
        assertTrue(defaultCfg.enabledTopToolbarTools.contains(com.example.data.TopToolbarToolItem.EXTENSIONS))

        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = androidx.room.Room.inMemoryDatabaseBuilder(
            context,
            com.example.data.ZenDatabase::class.java
        ).allowMainThreadQueries().build()
        val repo = com.example.data.ZenRepository(db.zenDao(), context)
        val vm = com.example.ui.ZenBrowserViewModel(repo)

        try {
            vm.updateBiometricLockEnabled(true)
            vm.setAppLocked(false)

            // UNTIL_CLOSED must never re-lock during same process session
            vm.updateBiometricGracePeriod(com.example.data.BiometricGracePeriod.UNTIL_CLOSED)
            vm.onAppBackgroundedOrClosed()
            vm.evaluateBiometricLockOnForeground(isInPipNow = false)
            assertTrue(!vm.isAppLockedNow())

            // IMMEDIATE locks immediately on foreground after non-PiP background
            vm.updateBiometricGracePeriod(com.example.data.BiometricGracePeriod.IMMEDIATE)
            vm.onAppBackgroundedOrClosed()
            vm.evaluateBiometricLockOnForeground(isInPipNow = false)
            assertTrue(vm.isAppLockedNow())

            // Unlock and verify PiP does not trigger re-lock
            vm.setAppLocked(false)
            vm.setPictureInPictureMode(true)
            vm.evaluateBiometricLockOnForeground(isInPipNow = true)
            assertTrue(!vm.isAppLockedNow())
        } finally {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            db.close()
        }
    }

    @Test
    fun `pip mode closes sidebar blocks opening it and preserves auto resume unless user paused`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = androidx.room.Room.inMemoryDatabaseBuilder(
            context,
            com.example.data.ZenDatabase::class.java
        ).allowMainThreadQueries().build()
        val repo = com.example.data.ZenRepository(db.zenDao(), context)
        val vm = com.example.ui.ZenBrowserViewModel(repo)

        try {
            vm.setSidebarOpen(true)
            assertTrue(vm.isSidebarOpenNow())

            vm.updateMediaPlaybackState(
                isActive = true,
                isPlaying = true,
                title = "Live Stream",
                domain = "youtube.com",
                tabId = "tab_1"
            )
            assertTrue(vm.shouldAutoResumeMediaOnPip())

            vm.setPictureInPictureMode(true)
            assertTrue(vm.isInPictureInPictureModeNow())
            assertTrue(!vm.isSidebarOpenNow())

            // Attempts to open sidebar during PiP must be rejected
            vm.setSidebarOpen(true)
            assertTrue(!vm.isSidebarOpenNow())
            vm.toggleSidebar()
            assertTrue(!vm.isSidebarOpenNow())

            // Transient pause callback during PiP entry still permits auto-resume
            vm.updateMediaPlaybackState(
                isActive = true,
                isPlaying = false,
                title = "Live Stream",
                domain = "youtube.com",
                tabId = "tab_1"
            )
            assertTrue(vm.shouldAutoResumeMediaOnPip())

            // Intentional user pause disables auto-resume
            vm.noteUserMediaPause()
            assertTrue(!vm.shouldAutoResumeMediaOnPip())

            // Exiting PiP sets transition suppression cooldown so stray edge swipes don't open sidebar
            vm.setPictureInPictureMode(false)
            vm.setSidebarOpen(true)
            assertTrue(!vm.isSidebarOpenNow())
        } finally {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            db.close()
        }
    }

    @Test
    fun `context menu is suppressed when sidebar is open or near screen edges`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        com.example.gecko.ZenGeckoManager.init(context)

        // When sidebar is open, context menu is strictly suppressed everywhere
        com.example.gecko.ZenGeckoManager.onSidebarStateChanged(true)
        assertTrue(com.example.gecko.ZenGeckoManager.isSidebarOpen)
        assertTrue(com.example.gecko.ZenGeckoManager.isContextMenuSuppressed(540))
        assertTrue(com.example.gecko.ZenGeckoManager.isContextMenuSuppressed(50))

        // When cooldown is applied, context menu is suppressed
        com.example.gecko.ZenGeckoManager.onSidebarStateChanged(false)
        com.example.gecko.ZenGeckoManager.suppressContextMenuFor(2500L)
        assertTrue(com.example.gecko.ZenGeckoManager.isContextMenuSuppressed(540))

        // Edge touches (within edge margins) are suppressed
        assertTrue(com.example.gecko.ZenGeckoManager.isContextMenuSuppressed(20))
    }

    @Test
    fun `mobile firefox extensions normalize xpi slugs and support evalScript bridge`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        com.example.gecko.ZenGeckoManager.init(context)

        val directTarget = com.example.extensions.ZenExtensionCompatibility.resolveInstallTarget(
            "https://addons.mozilla.org/firefox/downloads/file/4391000/ublock_origin-1.61.2.xpi"
        )
        assertTrue(directTarget is com.example.extensions.ExtensionInstallTarget.DirectXpiUrl)
        assertEquals(
            "ublock-origin",
            (directTarget as com.example.extensions.ExtensionInstallTarget.DirectXpiUrl).slug
        )

        val contentJs = context.assets.open("extensions/zen_page_ux/content.js").bufferedReader().use { it.readText() }
        assertTrue(contentJs.contains("evalScript"))
        assertTrue(contentJs.contains("lastAmoInstallAt"))
        assertTrue(contentJs.contains("MutationObserver"))

        val shim = ZenPrivacyEngine.buildDesktopWebExtensionShimScript()
        assertTrue(shim.contains("Zen Mobile Firefox Add-ons"))

        assertTrue(!com.example.gecko.ZenGeckoManager.hasNativeExtension("non-existent-addon"))
        assertTrue(!com.example.gecko.ZenGeckoManager.hasNativePopupOrOptions("non-existent-addon"))
        assertNull(com.example.gecko.ZenGeckoManager.getNativeOptionsUrl("non-existent-addon"))
    }

    @Test
    fun `ai side panel toolbar option toggles cleanly and manages provider state`() {
        val defaultCfg = com.example.data.SidebarConfig()
        assertTrue(!defaultCfg.enabledSidebarTools.contains(com.example.data.SidebarToolItem.AI_SIDE_PANEL))

        val providers = com.example.data.AiSidePanelProvider.entries
        assertTrue(providers.any { it.id == "chatgpt" && it.url == "https://chatgpt.com/" })
        assertTrue(providers.any { it.id == "claude" && it.url == "https://claude.ai/" })
        assertTrue(providers.any { it.id == "gemini" && it.url == "https://gemini.google.com/" })
        assertEquals(com.example.data.AiSidePanelProvider.CHATGPT, com.example.data.AiSidePanelProvider.fromId("unknown"))

        val context = ApplicationProvider.getApplicationContext<Context>()
        val contentJs = context.assets.open("extensions/zen_page_ux/content.js").bufferedReader().use { it.readText() }
        assertTrue(contentJs.contains("checkAiSidePanel"))
        assertTrue(contentJs.contains("__zen_ai_sidepanel_fit_css"))

        val db = androidx.room.Room.inMemoryDatabaseBuilder(
            context,
            com.example.data.ZenDatabase::class.java
        ).allowMainThreadQueries().build()
        val repo = com.example.data.ZenRepository(db.zenDao(), context)
        val vm = com.example.ui.ZenBrowserViewModel(repo)

        try {
            Thread.sleep(150)
            org.robolectric.shadows.ShadowLooper.idleMainLooper()

            vm.toggleSidebarToolItem(com.example.data.SidebarToolItem.AI_SIDE_PANEL)
            Thread.sleep(220)
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            assertTrue(vm.enabledSidebarToolsNow().contains(com.example.data.SidebarToolItem.AI_SIDE_PANEL))

            vm.setSidebarBoxMode(true)
            assertTrue(vm.isSidebarBoxModeNow())

            vm.toggleAiSidePanel()
            assertTrue(vm.isAiSidePanelOpenNow())
            assertTrue(!vm.isSidebarBoxModeNow())

            vm.selectAiProvider("claude")
            assertEquals("claude", vm.activeAiProviderIdNow())
            assertTrue(vm.isAiSidePanelOpenNow())

            // Disabling the toolbar option closes active AI side panel
            vm.toggleSidebarToolItem(com.example.data.SidebarToolItem.AI_SIDE_PANEL)
            Thread.sleep(220)
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            assertTrue(!vm.enabledSidebarToolsNow().contains(com.example.data.SidebarToolItem.AI_SIDE_PANEL))
            assertTrue(!vm.isAiSidePanelOpenNow())
        } finally {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            db.close()
        }
    }

    @Test
    fun `background new tab emits switch prompt and supports switch or dismiss`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = androidx.room.Room.inMemoryDatabaseBuilder(
            context,
            com.example.data.ZenDatabase::class.java
        ).allowMainThreadQueries().build()
        val repo = com.example.data.ZenRepository(db.zenDao(), context)
        val vm = com.example.ui.ZenBrowserViewModel(repo)

        try {
            Thread.sleep(150)
            org.robolectric.shadows.ShadowLooper.idleMainLooper()

            val originalTabId = vm.activeTabIdNow()
            vm.openLinkInNewTab("https://mozilla.org/en-US/firefox/", forceSwitch = false)
            Thread.sleep(220)
            org.robolectric.shadows.ShadowLooper.idleMainLooper()

            val prompt = vm.pendingNewTabSwitchPromptNow()
            assertNotNull(prompt)
            assertEquals("https://mozilla.org/en-US/firefox/", prompt?.url)
            assertEquals(originalTabId, vm.activeTabIdNow())

            vm.switchToPromptedNewTab()
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            assertNull(vm.pendingNewTabSwitchPromptNow())
            assertEquals(prompt?.tabId, vm.activeTabIdNow())

            vm.openLinkInNewTab("https://example.org/second", forceSwitch = false)
            Thread.sleep(220)
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            assertNotNull(vm.pendingNewTabSwitchPromptNow())

            vm.dismissNewTabSwitchPrompt()
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            assertNull(vm.pendingNewTabSwitchPromptNow())
        } finally {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            db.close()
        }
    }

    @Test
    fun `password saving deduplicates domain and username and translator parses google response`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = androidx.room.Room.inMemoryDatabaseBuilder(
            context,
            com.example.data.ZenDatabase::class.java
        ).allowMainThreadQueries().build()
        val repo = com.example.data.ZenRepository(db.zenDao(), context)
        com.example.data.ZenCrypto.overrideKeyForTesting = javax.crypto.spec.SecretKeySpec(
            ByteArray(32) { idx -> (idx + 7).toByte() },
            "AES"
        )

        try {
            kotlinx.coroutines.runBlocking {
                repo.insertPassword(
                    com.example.data.PasswordEntity(
                        id = "pw_1",
                        domain = "Example.com",
                        url = "https://example.com/login",
                        username = "alice@example.com",
                        password = "firstPassword123"
                    )
                )
                repo.insertPassword(
                    com.example.data.PasswordEntity(
                        id = "pw_2",
                        domain = "example.com",
                        url = "https://example.com/signin",
                        username = "alice@example.com",
                        password = "updatedPassword456"
                    )
                )
                val stored = repo.getPasswordsForDomain("example.com")
                assertEquals(1, stored.size)
                assertEquals("alice@example.com", stored.first().username)
                assertEquals("updatedPassword456", stored.first().password)
            }

            assertEquals("Spanish", com.example.gecko.ZenPageTranslator.getLanguageDisplayName("es-MX"))
            assertEquals("Japanese", com.example.gecko.ZenPageTranslator.getLanguageDisplayName("ja"))
            val parsed = com.example.gecko.ZenPageTranslator.parseGoogleTranslateResponse(
                """[[["Hello ","Hola ",null,null,1],["world","mundo",null,null,1]],null,"es"]"""
            )
            assertEquals("Hello world", parsed)

            val contentJs = context.assets.open("extensions/zen_page_ux/content.js").bufferedReader().use { it.readText() }
            assertTrue(contentJs.contains("savePasswordCandidate"))
            assertTrue(contentJs.contains("autofillCredentials"))
            assertTrue(contentJs.contains("pageLanguageDetected"))
            assertTrue(contentJs.contains("translateBatch"))
            assertTrue(contentJs.contains("restoreOriginalPage"))
        } finally {
            com.example.data.ZenCrypto.overrideKeyForTesting = null
            db.close()
        }
    }

    @Test
    fun `continuous blur defaults true, stays forced on, persists in DataStore, and resets to true`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = androidx.room.Room.inMemoryDatabaseBuilder(
            context,
            com.example.data.ZenDatabase::class.java
        ).allowMainThreadQueries().build()
        val repo = com.example.data.ZenRepository(db.zenDao(), context)
        val vm = com.example.ui.ZenBrowserViewModel(repo)

        try {
            assertEquals(true, com.example.data.SidebarConfig().continuousBlurEnabled)
            Thread.sleep(150)
            org.robolectric.shadows.ShadowLooper.idleMainLooper()

            assertEquals(true, vm.sidebarConfigNow().continuousBlurEnabled)

            // Even if false is passed, continuous blur stays enabled
            vm.updateSidebarGlassAndColor(blurIntensity = 0.72f, continuousBlurEnabled = false)
            assertEquals(true, vm.sidebarConfigNow().continuousBlurEnabled)
            assertEquals(0.72f, vm.sidebarConfigNow().glassBlurIntensity, 0.001f)

            kotlinx.coroutines.runBlocking {
                repo.saveSidebarConfig(vm.sidebarConfigNow())
                val persisted = kotlinx.coroutines.withTimeout(2000L) {
                    repo.sidebarConfigFlow!!.first()
                }
                assertEquals(true, persisted.continuousBlurEnabled)
                assertEquals(0.72f, persisted.glassBlurIntensity, 0.001f)
            }

            vm.resetSidebarDefaults()
            assertEquals(true, vm.sidebarConfigNow().continuousBlurEnabled)

            kotlinx.coroutines.runBlocking {
                repo.saveSidebarConfig(vm.sidebarConfigNow())
                val resetPersisted = kotlinx.coroutines.withTimeout(2000L) {
                    repo.sidebarConfigFlow!!.first()
                }
                assertEquals(true, resetPersisted.continuousBlurEnabled)
            }
        } finally {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            db.close()
        }
    }

    @Test
    fun `custom download location defaults, updates, syncs prefs, parses presets, and resets`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = androidx.room.Room.inMemoryDatabaseBuilder(
            context,
            com.example.data.ZenDatabase::class.java
        ).allowMainThreadQueries().build()
        val repo = com.example.data.ZenRepository(db.zenDao(), context)
        val vm = com.example.ui.ZenBrowserViewModel(repo)

        try {
            assertEquals(null, com.example.data.SidebarConfig().customDownloadLocationUri)
            assertEquals("Default (Downloads)", com.example.data.SidebarConfig().customDownloadLocationLabel)

            Thread.sleep(150)
            org.robolectric.shadows.ShadowLooper.idleMainLooper()

            val treeUri = "content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FZenFiles"
            vm.updateDownloadLocation(treeUri, "Internal/Documents/ZenFiles")
            assertEquals(treeUri, vm.sidebarConfigNow().customDownloadLocationUri)
            assertEquals("Internal/Documents/ZenFiles", vm.sidebarConfigNow().customDownloadLocationLabel)
            assertEquals(treeUri, com.example.downloads.ZenDownloader.getCustomDownloadLocationUri(context))
            assertEquals("Internal/Documents/ZenFiles", com.example.downloads.ZenDownloader.getCustomDownloadLocationLabel(context))

            val parsedZen = com.example.downloads.ZenDownloader.parsePresetFolder("preset:Downloads/Zen Browser")
            assertEquals(android.os.Environment.DIRECTORY_DOWNLOADS to "Zen Browser", parsedZen)
            val parsedDocs = com.example.downloads.ZenDownloader.parsePresetFolder("preset:Documents")
            assertEquals(android.os.Environment.DIRECTORY_DOCUMENTS to null, parsedDocs)

            kotlinx.coroutines.runBlocking {
                repo.saveSidebarConfig(vm.sidebarConfigNow())
                val persisted = kotlinx.coroutines.withTimeout(2000L) {
                    repo.sidebarConfigFlow!!.first()
                }
                assertEquals(treeUri, persisted.customDownloadLocationUri)
                assertEquals("Internal/Documents/ZenFiles", persisted.customDownloadLocationLabel)
            }

            vm.resetSidebarDefaults()
            assertEquals(null, vm.sidebarConfigNow().customDownloadLocationUri)
            assertEquals("Default (Downloads)", vm.sidebarConfigNow().customDownloadLocationLabel)
            assertEquals(null, com.example.downloads.ZenDownloader.getCustomDownloadLocationUri(context))
            assertEquals("Default (Downloads)", com.example.downloads.ZenDownloader.getCustomDownloadLocationLabel(context))
        } finally {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            db.close()
        }
    }

    @Test
    fun `manifest declares full file access and build is non-debuggable`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val pkgInfo = context.packageManager.getPackageInfo(
            context.packageName,
            android.content.pm.PackageManager.GET_PERMISSIONS
        )
        val requested = pkgInfo.requestedPermissions?.toList().orEmpty()
        assertTrue(requested.contains(android.Manifest.permission.MANAGE_EXTERNAL_STORAGE))

        val isDebuggableFlag = (context.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0
        assertFalse("App should be configured as a normal non-debuggable app", isDebuggableFlag)
        assertFalse("BuildConfig.DEBUG should be false for non-debuggable build", BuildConfig.DEBUG)
    }

    @Test
    fun `browser detector classifies chromium, gecko, and other browsers`() {
        assertEquals(
            com.example.importer.BrowserFamily.CHROMIUM,
            com.example.importer.ZenBrowserDetector.detectFamily("com.android.chrome")
        )
        assertEquals(
            com.example.importer.BrowserFamily.CHROMIUM,
            com.example.importer.ZenBrowserDetector.detectFamily("com.brave.browser")
        )
        assertEquals(
            com.example.importer.BrowserFamily.GECKO,
            com.example.importer.ZenBrowserDetector.detectFamily("org.mozilla.firefox")
        )
        assertEquals(
            com.example.importer.BrowserFamily.GECKO,
            com.example.importer.ZenBrowserDetector.detectFamily("io.github.forkmaintainers.iceraven")
        )
        assertEquals(
            com.example.importer.BrowserFamily.OTHER,
            com.example.importer.ZenBrowserDetector.detectFamily("com.example.custombrowser")
        )
        val adbCmds = com.example.importer.ZenBrowserDataExtractor.buildAdbCommandsForBrowser("com.android.chrome")
        assertTrue(adbCmds.contains("/sdcard/Download/ZenImport/com.android.chrome"))
    }

    @Test
    fun `browser data extractor parses bookmarks json, passwords csv, firefox logins, session tabs, and binary session`() {
        val chromeBookmarks = """
            {
              "roots": {
                "bookmark_bar": {
                  "type": "folder",
                  "name": "Bookmarks Bar",
                  "children": [
                    { "type": "url", "name": "Kotlin Docs", "url": "https://kotlinlang.org/docs/home.html" },
                    {
                      "type": "folder",
                      "name": "Dev",
                      "children": [
                        { "type": "url", "name": "Android", "url": "https://developer.android.com" }
                      ]
                    }
                  ]
                }
              }
            }
        """.trimIndent()
        val parsedBookmarks = com.example.importer.ZenBrowserDataExtractor.parseChromiumBookmarksJson(chromeBookmarks)
        assertEquals(2, parsedBookmarks.size)
        assertEquals("Kotlin Docs", parsedBookmarks[0].title)
        assertEquals("https://developer.android.com", parsedBookmarks[1].url)
        assertEquals("Dev", parsedBookmarks[1].folder)

        val csv = "\uFEFFname,url,username,password,note\nGitHub,https://github.com/login,octocat,\"s3cr,et\"\"!\",personal\n"
        assertTrue(com.example.importer.ZenBrowserDataExtractor.looksLikePasswordCsv(csv))
        val parsedCsv = com.example.importer.ZenBrowserDataExtractor.parsePasswordsCsv(csv)
        assertEquals(1, parsedCsv.size)
        assertEquals("github.com", parsedCsv[0].domain)
        assertEquals("octocat", parsedCsv[0].username)
        assertEquals("s3cr,et\"!", parsedCsv[0].password)

        val firefoxLogins = """
            {"logins":[{"hostname":"https://news.ycombinator.com","username":"pg","password":"lispPassword"}]}
        """.trimIndent()
        val parsedLogins = com.example.importer.ZenBrowserDataExtractor.parseFirefoxLoginsJson(firefoxLogins)
        assertEquals(1, parsedLogins.size)
        assertEquals("news.ycombinator.com", parsedLogins[0].domain)
        assertEquals("pg", parsedLogins[0].username)
        assertEquals("lispPassword", parsedLogins[0].password)

        val fenixSession = """
            {"tabs":[{"state":{"entries":[{"url":"https://old.example.com","title":"Old"},{"url":"https://mozilla.org/en-US/","title":"Mozilla Home"}],"index":2}}]}
        """.trimIndent()
        val sessionTabs = com.example.importer.ZenBrowserDataExtractor.parseSessionJsonTabs(fenixSession, "Firefox")
        assertEquals(1, sessionTabs.size)
        assertEquals("https://mozilla.org/en-US/", sessionTabs[0].url)
        assertEquals("Mozilla Home", sessionTabs[0].title)

        val binaryPayload = "SNSS\u0000\u0001https://zen-browser.app/mods\u0000\u0002https://example.org/test".toByteArray(Charsets.ISO_8859_1)
        val binaryTabs = com.example.importer.ZenBrowserDataExtractor.extractUrlsFromBinarySession(binaryPayload, "Chrome")
        assertEquals(2, binaryTabs.size)
        assertTrue(binaryTabs.any { it.url == "https://zen-browser.app/mods" })
    }

    @Test
    fun `browser data extractor parses chromium and firefox sqlite databases and viewmodel imports all categories`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val cacheDir = java.io.File(context.cacheDir, "test_sqlite_extract").apply { mkdirs() }
        val chromeHistoryDbFile = java.io.File(cacheDir, "History")
        val chromeLoginDbFile = java.io.File(cacheDir, "Login Data")
        val firefoxPlacesDbFile = java.io.File(cacheDir, "places.sqlite")

        try {
            android.database.sqlite.SQLiteDatabase.openOrCreateDatabase(chromeHistoryDbFile, null).use { sdb ->
                sdb.execSQL("CREATE TABLE urls (id INTEGER PRIMARY KEY, url TEXT, title TEXT, last_visit_time INTEGER)")
                sdb.execSQL("INSERT INTO urls (url, title, last_visit_time) VALUES ('https://example.com/news', 'Example News', 13380000000000000)")
            }
            android.database.sqlite.SQLiteDatabase.openOrCreateDatabase(chromeLoginDbFile, null).use { sdb ->
                sdb.execSQL("CREATE TABLE logins (origin_url TEXT, username_value TEXT, password_value BLOB)")
                val stmt = sdb.compileStatement("INSERT INTO logins (origin_url, username_value, password_value) VALUES (?, ?, ?)")
                stmt.bindString(1, "https://accounts.example.org")
                stmt.bindString(2, "dev@example.org")
                stmt.bindBlob(3, "plainPass99".toByteArray(Charsets.UTF_8))
                stmt.executeInsert()
            }
            android.database.sqlite.SQLiteDatabase.openOrCreateDatabase(firefoxPlacesDbFile, null).use { sdb ->
                sdb.execSQL("CREATE TABLE moz_places (id INTEGER PRIMARY KEY, url TEXT, title TEXT, visit_count INTEGER, last_visit_date INTEGER)")
                sdb.execSQL("CREATE TABLE moz_bookmarks (id INTEGER PRIMARY KEY, type INTEGER, fk INTEGER, title TEXT)")
                sdb.execSQL("INSERT INTO moz_places (id, url, title, visit_count, last_visit_date) VALUES (1, 'https://mozilla.org/firefox', 'Firefox', 4, 1730000000000000)")
                sdb.execSQL("INSERT INTO moz_bookmarks (id, type, fk, title) VALUES (10, 1, 1, 'Firefox Bookmark')")
            }

            val passwords = linkedMapOf<String, com.example.importer.ImportedPasswordRecord>()
            val bookmarks = linkedMapOf<String, com.example.importer.ImportedBookmarkRecord>()
            val tabs = linkedMapOf<String, com.example.tabs.ImportedTab>()
            val history = linkedMapOf<String, com.example.importer.ImportedHistoryRecord>()

            com.example.importer.ZenBrowserDataExtractor.parseExtractedFile(
                file = chromeHistoryDbFile,
                originalName = "History",
                sourceName = "Chrome",
                passwords = passwords,
                bookmarks = bookmarks,
                tabs = tabs,
                history = history
            )
            com.example.importer.ZenBrowserDataExtractor.parseExtractedFile(
                file = chromeLoginDbFile,
                originalName = "Login Data",
                sourceName = "Chrome",
                passwords = passwords,
                bookmarks = bookmarks,
                tabs = tabs,
                history = history
            )
            com.example.importer.ZenBrowserDataExtractor.parseExtractedFile(
                file = firefoxPlacesDbFile,
                originalName = "places.sqlite",
                sourceName = "Firefox",
                passwords = passwords,
                bookmarks = bookmarks,
                tabs = tabs,
                history = history
            )

            assertEquals(1, passwords.size)
            assertEquals("dev@example.org", passwords.values.first().username)
            assertEquals("plainPass99", passwords.values.first().password)
            assertEquals(1, bookmarks.size)
            assertEquals("Firefox Bookmark", bookmarks.values.first().title)
            assertEquals(2, history.size)

            val db = androidx.room.Room.inMemoryDatabaseBuilder(
                context,
                com.example.data.ZenDatabase::class.java
            ).allowMainThreadQueries().build()
            val repo = com.example.data.ZenRepository(db.zenDao(), context)
            val vm = com.example.ui.ZenBrowserViewModel(repo)
            com.example.data.ZenCrypto.overrideKeyForTesting = javax.crypto.spec.SecretKeySpec(
                ByteArray(32) { idx -> (idx + 3).toByte() },
                "AES"
            )

            try {
                Thread.sleep(150)
                org.robolectric.shadows.ShadowLooper.idleMainLooper()

                val extractionResult = com.example.importer.BrowserExtractionResult(
                    browserName = "Chrome",
                    packageName = "com.android.chrome",
                    passwords = passwords.values.toList(),
                    bookmarks = bookmarks.values.toList(),
                    tabs = listOf(com.example.tabs.ImportedTab("https://developer.android.com", "Android Developers", "Chrome")),
                    history = history.values.toList(),
                    usedChannel = "Test"
                )
                vm.importBrowserData(
                    result = extractionResult,
                    includePasswords = true,
                    includeBookmarks = true,
                    includeTabs = true,
                    includeHistory = true
                )
                Thread.sleep(300)
                org.robolectric.shadows.ShadowLooper.idleMainLooper()

                kotlinx.coroutines.runBlocking {
                    val savedPasswords = kotlinx.coroutines.withTimeout(2000L) { repo.passwords.first() }
                    assertTrue(savedPasswords.any { it.username == "dev@example.org" && it.password == "plainPass99" })

                    val savedTabs = kotlinx.coroutines.withTimeout(2000L) { repo.tabs.first() }
                    assertTrue(savedTabs.any { it.isBookmarked && it.url == "https://mozilla.org/firefox" })
                    assertTrue(savedTabs.any { !it.isBookmarked && it.url == "https://developer.android.com" })

                    val savedHistory = kotlinx.coroutines.withTimeout(2000L) { repo.history.first() }
                    assertTrue(savedHistory.any { it.url == "https://example.com/news" })
                }
            } finally {
                com.example.data.ZenCrypto.overrideKeyForTesting = null
                org.robolectric.shadows.ShadowLooper.idleMainLooper()
                db.close()
            }
        } finally {
            cacheDir.deleteRecursively()
        }
    }

    @Test
    fun `root bridge detects status, builds staging script, and extracts browser data via su`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val originalExecutor = com.example.importer.ZenRootBridge.executor
        try {
            // Case 1: Not rooted
            com.example.importer.ZenRootBridge.resetSessionCacheForTesting()
            com.example.importer.ZenRootBridge.executor = object : com.example.importer.RootShellExecutor {
                override fun binaryExists(): Boolean = false
                override fun execute(script: String, useMountMaster: Boolean, timeoutSeconds: Long) =
                    com.example.importer.RootCommandResult(1, "")
            }
            assertEquals(
                com.example.importer.RootAccessStatus.NOT_AVAILABLE,
                com.example.importer.ZenRootBridge.getCachedOrQuickStatus()
            )

            // Case 2: Rooted binary present, denied
            com.example.importer.ZenRootBridge.resetSessionCacheForTesting()
            com.example.importer.ZenRootBridge.executor = object : com.example.importer.RootShellExecutor {
                override fun binaryExists(): Boolean = true
                override fun execute(script: String, useMountMaster: Boolean, timeoutSeconds: Long) =
                    com.example.importer.RootCommandResult(1, "", "Permission denied")
            }
            assertEquals(
                com.example.importer.RootAccessStatus.AVAILABLE_UNGRANTED,
                com.example.importer.ZenRootBridge.getCachedOrQuickStatus()
            )
            val deniedStatus = kotlinx.coroutines.runBlocking {
                com.example.importer.ZenRootBridge.requestRootAccess()
            }
            assertEquals(com.example.importer.RootAccessStatus.DENIED, deniedStatus)
            assertFalse(com.example.importer.ZenRootBridge.shouldAutoAttemptOnExtract())

            // Case 3: Granted UID 0 root extracts files cleanly
            com.example.importer.ZenRootBridge.resetSessionCacheForTesting()
            com.example.importer.ZenRootBridge.executor = object : com.example.importer.RootShellExecutor {
                override fun binaryExists(): Boolean = true
                override fun execute(
                    script: String,
                    useMountMaster: Boolean,
                    timeoutSeconds: Long
                ): com.example.importer.RootCommandResult {
                    if (script.trim() == "id") {
                        return com.example.importer.RootCommandResult(0, "uid=0(root) gid=0(root)")
                    }
                    val destLine = script.lineSequence().firstOrNull { it.trimStart().startsWith("DEST=") }
                    val destPath = destLine?.substringAfter("DEST='")?.substringBeforeLast("'") ?: ""
                    val destDir = java.io.File(destPath).apply { mkdirs() }
                    val bmFile = java.io.File(destDir, "1_Bookmarks")
                    bmFile.writeText(
                        """{"roots":{"bookmark_bar":{"type":"folder","name":"Bar","children":[{"type":"url","name":"Root Site","url":"https://root.example.org"}]}}}"""
                    )
                    val csvFile = java.io.File(destDir, "2_Passwords.csv")
                    csvFile.writeText("name,url,username,password\nSite,https://root.example.org,admin,rootSecret!\n")
                    return com.example.importer.RootCommandResult(
                        0,
                        "OK:${bmFile.absolutePath}|Bookmarks\nOK:${csvFile.absolutePath}|Passwords.csv\n"
                    )
                }
            }

            val stagingScript = com.example.importer.ZenRootBridge.buildStagingScript(
                packageName = "com.android.chrome",
                family = com.example.importer.BrowserFamily.CHROMIUM,
                stageDirPath = "/data/user/0/com.example/cache/stage"
            )
            assertTrue(stagingScript.contains("/data/user/0/"))
            assertTrue(stagingScript.contains("Login Data"))
            assertTrue(stagingScript.contains("places.sqlite"))
            assertTrue(stagingScript.contains("chmod 0644"))

            val app = com.example.importer.InstalledBrowserApp(
                packageName = "com.android.chrome",
                appName = "Chrome",
                versionName = "130.0",
                family = com.example.importer.BrowserFamily.CHROMIUM
            )
            val result = kotlinx.coroutines.runBlocking {
                com.example.importer.ZenBrowserDataExtractor.extractFromInstalledBrowser(
                    context = context,
                    browser = app,
                    preferRoot = true
                )
            }
            assertEquals(
                com.example.importer.RootAccessStatus.GRANTED,
                com.example.importer.ZenRootBridge.getCachedOrQuickStatus()
            )
            assertEquals("Root Access (su UID 0)", result.usedChannel)
            assertEquals(1, result.bookmarks.size)
            assertEquals("Root Site", result.bookmarks.first().title)
            assertEquals(1, result.passwords.size)
            assertEquals("admin", result.passwords.first().username)
        } finally {
            com.example.importer.ZenRootBridge.executor = originalExecutor
            com.example.importer.ZenRootBridge.resetSessionCacheForTesting()
        }
    }

    @Test
    fun `minimal side panel defaults false, toggles, persists in DataStore, and resets`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = androidx.room.Room.inMemoryDatabaseBuilder(
            context,
            com.example.data.ZenDatabase::class.java
        ).allowMainThreadQueries().build()
        val repo = com.example.data.ZenRepository(db.zenDao(), context)
        val vm = com.example.ui.ZenBrowserViewModel(repo)

        try {
            assertFalse(com.example.data.SidebarConfig().minimalSidePanel)
            Thread.sleep(150)
            org.robolectric.shadows.ShadowLooper.idleMainLooper()

            vm.updateMinimalSidePanel(true)
            assertTrue(vm.sidebarConfigNow().minimalSidePanel)

            kotlinx.coroutines.runBlocking {
                repo.saveSidebarConfig(vm.sidebarConfigNow())
                val persisted = kotlinx.coroutines.withTimeout(2000L) {
                    repo.sidebarConfigFlow!!.first()
                }
                assertTrue(persisted.minimalSidePanel)
            }

            vm.resetSidebarDefaults()
            assertFalse(vm.sidebarConfigNow().minimalSidePanel)

            kotlinx.coroutines.runBlocking {
                repo.saveSidebarConfig(vm.sidebarConfigNow())
                val resetPersisted = kotlinx.coroutines.withTimeout(2000L) {
                    repo.sidebarConfigFlow!!.first()
                }
                assertFalse(resetPersisted.minimalSidePanel)
            }
        } finally {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            db.close()
        }
    }

    @Test
    fun `pinned tab swipe close unloads instead of closing and clear tabs preserves pinned and essential tabs`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = androidx.room.Room.inMemoryDatabaseBuilder(
            context,
            com.example.data.ZenDatabase::class.java
        ).allowMainThreadQueries().build()
        val repo = com.example.data.ZenRepository(db.zenDao(), context)
        val vm = com.example.ui.ZenBrowserViewModel(repo)

        try {
            kotlinx.coroutines.runBlocking {
                val collectorJob = launch(kotlinx.coroutines.Dispatchers.Unconfined) {
                    vm.uiState.collect { }
                }
                repo.insertWorkspace(
                    com.example.data.WorkspaceEntity(
                        id = "ws_default",
                        name = "Default",
                        iconKey = "globe",
                        accentThemeId = com.example.ui.theme.ZenAccentTheme.MONO_CARBON.id,
                        sortOrder = 0
                    )
                )
                val pinnedTab = com.example.data.TabEntity(
                    id = "tab_pin_1",
                    workspaceId = "ws_default",
                    title = "Pinned Docs",
                    url = "https://kotlinlang.org",
                    isPinned = true,
                    isEssential = false,
                    isUnloaded = false
                )
                val essentialTab = com.example.data.TabEntity(
                    id = "tab_ess_1",
                    workspaceId = "ws_default",
                    title = "Essential Mail",
                    url = "https://mail.example.com",
                    isPinned = false,
                    isEssential = true,
                    isUnloaded = false
                )
                val openTab = com.example.data.TabEntity(
                    id = "tab_open_reg",
                    workspaceId = "ws_default",
                    title = "Regular Open",
                    url = "https://news.ycombinator.com",
                    isPinned = false,
                    isEssential = false,
                    isUnloaded = false
                )
                repo.insertTab(pinnedTab)
                repo.insertTab(essentialTab)
                repo.insertTab(openTab)

                // Wait for uiState to reflect all inserted tabs
                kotlinx.coroutines.withTimeout(2000L) {
                    vm.uiState.first { it.allTabs.size >= 3 }
                }

                // Configure right-swipe action to CLOSE; pinned tab must unload instead of deleting
                vm.updateGestureAndSessionConfig(
                    tabSwipeLeft = com.example.data.TabSwipeAction.UNLOAD,
                    tabSwipeRight = com.example.data.TabSwipeAction.CLOSE
                )
                vm.performTabSwipeAction(pinnedTab, isRightSwipe = true)
                val afterSwipe = kotlinx.coroutines.withTimeout(2000L) {
                    repo.tabs.first { list -> list.find { it.id == "tab_pin_1" }?.isUnloaded == true }
                }
                assertTrue(afterSwipe.any { it.id == "tab_pin_1" && it.isUnloaded })

                // closeAllTabsInWorkspace removes regular open tabs, preserves pinned and essential tabs
                vm.closeAllTabsInWorkspace()
                val afterCloseAll = kotlinx.coroutines.withTimeout(2000L) {
                    repo.tabs.first { list -> list.none { it.id == "tab_open_reg" } }
                }
                assertTrue(afterCloseAll.any { it.id == "tab_pin_1" })
                assertTrue(afterCloseAll.any { it.id == "tab_ess_1" })
                assertFalse(afterCloseAll.any { it.id == "tab_open_reg" })

                // Insert another regular open tab and test clearBrowsingDataAndUnpinnedTabs
                repo.insertTab(openTab.copy(id = "tab_open_reg2"))
                kotlinx.coroutines.withTimeout(2000L) {
                    vm.uiState.first { state -> state.allTabs.any { it.id == "tab_open_reg2" } }
                }
                var clearedCallbackCalled = false
                vm.clearBrowsingDataAndUnpinnedTabs { clearedCallbackCalled = true }
                val afterClearData = kotlinx.coroutines.withTimeout(2000L) {
                    repo.tabs.first { list -> list.none { it.id == "tab_open_reg2" } }
                }
                assertTrue(clearedCallbackCalled)
                assertTrue(afterClearData.any { it.id == "tab_pin_1" })
                assertTrue(afterClearData.any { it.id == "tab_ess_1" })

                collectorJob.cancel()
            }
        } finally {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            db.close()
        }
    }

    @Test
    fun `long press new tab one-time search engine and private search apply to single search only`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = androidx.room.Room.inMemoryDatabaseBuilder(
            context,
            com.example.data.ZenDatabase::class.java
        ).allowMainThreadQueries().build()
        val repo = com.example.data.ZenRepository(db.zenDao(), context)
        val vm = com.example.ui.ZenBrowserViewModel(repo)

        try {
            kotlinx.coroutines.runBlocking {
                val collectorJob = launch(kotlinx.coroutines.Dispatchers.Unconfined) {
                    vm.uiState.collect { }
                }
                repo.insertWorkspace(
                    com.example.data.WorkspaceEntity(
                        id = "ws_default",
                        name = "Default",
                        iconKey = "globe",
                        accentThemeId = com.example.ui.theme.ZenAccentTheme.MONO_CARBON.id,
                        sortOrder = 0
                    )
                )

                vm.onNewTabWithSearchOption(
                    searchEngineId = com.example.data.SearchEngine.BING.id,
                    isPrivateSearch = true
                )
                val preparedState = kotlinx.coroutines.withTimeout(2000L) {
                    vm.uiState.first {
                        it.oneTimeSearchEngineId == com.example.data.SearchEngine.BING.id &&
                            it.isOneTimePrivateSearch &&
                            it.focusedTab?.url == "zen://home" &&
                            it.focusedTab?.isPrivate == true
                    }
                }
                assertEquals("Bing", preparedState.activeOneTimeSearchEngineLabel)

                vm.navigateFocusedTab("kotlin coroutines")
                val searchedState = kotlinx.coroutines.withTimeout(2000L) {
                    vm.uiState.first {
                        it.focusedTab?.url?.contains("bing.com/search") == true &&
                            it.oneTimeSearchEngineId == null &&
                            !it.isOneTimePrivateSearch
                    }
                }
                assertTrue(searchedState.focusedTab!!.url.contains("q=kotlin+coroutines"))

                // Subsequent search falls back to default engine rather than Bing
                vm.createNewTab("zen://home")
                kotlinx.coroutines.withTimeout(2000L) {
                    vm.uiState.first { it.focusedTab?.url == "zen://home" && !it.focusedTab!!.isPrivate }
                }
                vm.navigateFocusedTab("compose navigation")
                val defaultSearchState = kotlinx.coroutines.withTimeout(2000L) {
                    vm.uiState.first { it.focusedTab?.url?.contains("duckduckgo.com") == true }
                }
                assertFalse(defaultSearchState.focusedTab!!.url.contains("bing.com"))

                collectorJob.cancel()
            }
        } finally {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            db.close()
        }
    }

    @Test
    fun `password manager waits for login success before prompting save and updates existing credentials`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = androidx.room.Room.inMemoryDatabaseBuilder(
            context,
            com.example.data.ZenDatabase::class.java
        ).allowMainThreadQueries().build()
        val repo = com.example.data.ZenRepository(db.zenDao(), context)
        val vm = com.example.ui.ZenBrowserViewModel(repo)
        com.example.data.ZenCrypto.overrideKeyForTesting = javax.crypto.spec.SecretKeySpec(
            ByteArray(32) { idx -> (idx + 7).toByte() },
            "AES"
        )

        try {
            kotlinx.coroutines.runBlocking {
                val collectorJob = launch(kotlinx.coroutines.Dispatchers.Unconfined) {
                    vm.uiState.collect { }
                }
                val tab = com.example.data.TabEntity(
                    id = "tab_auth",
                    workspaceId = "ws_default",
                    title = "Login",
                    url = "https://app.example.org/login"
                )
                repo.insertTab(tab)
                kotlinx.coroutines.withTimeout(2000L) {
                    vm.uiState.first { state -> state.allTabs.any { it.id == "tab_auth" } }
                }

                // Submitting login form queues pending attempt WITHOUT showing save prompt yet
                vm.onPendingLoginSubmit(
                    tabId = "tab_auth",
                    domain = "app.example.org",
                    url = "https://app.example.org/login",
                    username = "user@example.org",
                    password = "initialPassword1"
                )
                assertNull(vm.uiState.value.pendingSavePasswordPrompt)

                // Redirecting back with ?error=1 must NOT prompt save
                vm.onWebPageVisited("tab_auth", "https://app.example.org/login?error=invalid", "Login Error")
                assertNull(vm.uiState.value.pendingSavePasswordPrompt)

                // Redirecting to authenticated dashboard triggers save popup
                vm.onWebPageVisited("tab_auth", "https://app.example.org/dashboard", "Dashboard")
                val prompt = kotlinx.coroutines.withTimeout(2000L) {
                    vm.uiState.first { it.pendingSavePasswordPrompt != null }.pendingSavePasswordPrompt!!
                }
                assertEquals("app.example.org", prompt.domain)
                assertEquals("user@example.org", prompt.username)
                assertEquals("initialPassword1", prompt.password)

                // Confirm save persists encrypted credential and clears prompt
                vm.confirmSavePendingPassword()
                val saved = kotlinx.coroutines.withTimeout(2000L) {
                    repo.passwords.first { list -> list.any { it.username == "user@example.org" && it.password == "initialPassword1" } }
                }
                assertEquals(1, saved.size)
                assertNull(vm.uiState.value.pendingSavePasswordPrompt)

                // Identical credential later must NOT re-prompt
                vm.onPendingLoginSubmit(
                    tabId = "tab_auth",
                    domain = "app.example.org",
                    url = "https://app.example.org/login",
                    username = "user@example.org",
                    password = "initialPassword1"
                )
                vm.onLoginSuccessConfirmed(
                    tabId = "tab_auth",
                    domain = "app.example.org",
                    url = "https://app.example.org/dashboard",
                    username = "user@example.org",
                    password = "initialPassword1"
                )
                assertNull(vm.uiState.value.pendingSavePasswordPrompt)

                // Changed password prompts update and overwrites existing row instead of duplicating
                vm.onLoginSuccessConfirmed(
                    tabId = "tab_auth",
                    domain = "app.example.org",
                    url = "https://app.example.org/dashboard",
                    username = "user@example.org",
                    password = "rotatedPassword2"
                )
                kotlinx.coroutines.withTimeout(2000L) {
                    vm.uiState.first { it.pendingSavePasswordPrompt?.password == "rotatedPassword2" }
                }
                vm.confirmSavePendingPassword()
                val updated = kotlinx.coroutines.withTimeout(2000L) {
                    repo.passwords.first { list -> list.any { it.password == "rotatedPassword2" } }
                }
                assertEquals(1, updated.size)
                assertEquals("rotatedPassword2", updated.first().password)

                collectorJob.cancel()
            }
        } finally {
            com.example.data.ZenCrypto.overrideKeyForTesting = null
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            db.close()
        }
    }

    @Test
    fun `gecko file upload normalizes accept mime filters and stages content uris to file uris`() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        val normalizedPdfPng = com.example.gecko.ZenGeckoManager.normalizeAcceptMimeTypes(
            arrayOf(".pdf", ".png", "image/*")
        )
        assertTrue(normalizedPdfPng.contains("application/pdf"))
        assertTrue(normalizedPdfPng.contains("image/png"))
        assertTrue(normalizedPdfPng.contains("image/*"))

        val fallbackEmpty = com.example.gecko.ZenGeckoManager.normalizeAcceptMimeTypes(null)
        assertEquals(listOf("*/*"), fallbackEmpty.toList())

        val fallbackUnknownExt = com.example.gecko.ZenGeckoManager.normalizeAcceptMimeTypes(arrayOf(".custombin"))
        assertEquals(listOf("*/*"), fallbackUnknownExt.toList())

        // Stage a source file via content/file URI and verify Gecko gets a readable file:// URI with identical bytes
        val uploadSrc = java.io.File(context.cacheDir, "sample_upload.txt")
        val payloadBytes = "Zen Browser upload payload\nline2".toByteArray(Charsets.UTF_8)
        uploadSrc.writeBytes(payloadBytes)
        try {
            val fileUri = android.net.Uri.fromFile(uploadSrc)
            val stagedFileUri = com.example.gecko.ZenGeckoManager.stageContentUriToFile(context, fileUri)
            assertNotNull(stagedFileUri)
            assertEquals("file", stagedFileUri!!.scheme)
            assertTrue(java.io.File(stagedFileUri.path!!).readBytes().contentEquals(payloadBytes))

            // Also verify staging through a content:// URI backed by Robolectric ShadowContentResolver
            val providerUri = android.net.Uri.parse("content://com.example.testupload/document.pdf")
            val shadowResolver = org.robolectric.Shadows.shadowOf(context.contentResolver)
            shadowResolver.registerInputStream(providerUri, java.io.ByteArrayInputStream(payloadBytes))

            val stagedContentUri = com.example.gecko.ZenGeckoManager.stageContentUriToFile(context, providerUri)
            assertNotNull(stagedContentUri)
            assertEquals("file", stagedContentUri!!.scheme)
            val stagedFile = java.io.File(stagedContentUri.path!!)
            assertTrue(stagedFile.exists())
            assertTrue(stagedFile.absolutePath.contains("gecko_uploads"))
            assertTrue(stagedFile.readBytes().contentEquals(payloadBytes))
        } finally {
            uploadSrc.delete()
            com.example.gecko.ZenGeckoManager.cleanupStaleUploadCache(context, maxAgeMs = 0L)
        }
    }

    @Test
    fun `error pages build distinct offline ssl and generic html data urls`() {
        val offlineErr = org.mozilla.geckoview.WebRequestError(
            org.mozilla.geckoview.WebRequestError.ERROR_OFFLINE,
            org.mozilla.geckoview.WebRequestError.ERROR_CATEGORY_NETWORK
        )
        val offlineUrl = com.example.gecko.ZenErrorPages.buildErrorDataUrl(
            uri = "https://example.org/news",
            error = offlineErr
        )
        assertTrue(offlineUrl.startsWith("data:text/html;charset=utf-8,"))
        val offlineHtml = android.net.Uri.decode(offlineUrl.substringAfter(","))
        assertTrue(offlineHtml.contains("You are offline"))
        assertTrue(offlineHtml.contains("https://example.org/news"))

        val sslErr = org.mozilla.geckoview.WebRequestError(
            org.mozilla.geckoview.WebRequestError.ERROR_SECURITY_SSL,
            org.mozilla.geckoview.WebRequestError.ERROR_CATEGORY_SECURITY
        )
        val sslUrl = com.example.gecko.ZenErrorPages.buildErrorDataUrl(
            uri = "https://expired.badssl.com/",
            error = sslErr
        )
        val sslHtml = android.net.Uri.decode(sslUrl.substringAfter(","))
        assertTrue(sslHtml.contains("Your connection is not private"))
    }

    @Test
    fun `media sniffer records streams and parses hls master playlist variants`() {
        val tabId = "tab_media_test"
        com.example.mediacapture.ZenMediaSniffer.clearTab(tabId)
        com.example.mediacapture.ZenMediaSniffer.recordCandidate(
            tabId = tabId,
            url = "https://cdn.example.com/live/master.m3u8",
            mimeType = "application/vnd.apple.mpegurl",
            kind = "hls",
            label = "Master Video"
        )
        val list = com.example.mediacapture.ZenMediaSniffer.getCapturedStreamsForTab(tabId)
        assertEquals(1, list.size)
        assertEquals("https://cdn.example.com/live/master.m3u8", list.first().url)

        val masterM3u8 = """
            #EXTM3U
            #EXT-X-STREAM-INF:BANDWIDTH=2800000,RESOLUTION=1920x1080
            1080p/index.m3u8
            #EXT-X-STREAM-INF:BANDWIDTH=800000,RESOLUTION=854x480
            https://edge.example.com/480p.m3u8
        """.trimIndent()
        val variants = com.example.mediacapture.ZenMediaSniffer.parseM3u8Playlist(
            playlistText = masterM3u8,
            basePlaylistUrl = "https://cdn.example.com/live/master.m3u8"
        )
        assertEquals(2, variants.size)
        assertEquals("https://cdn.example.com/live/1080p/index.m3u8", variants[0].url)
        assertTrue(variants[0].resolution.contains("1920x1080"))
        assertEquals("https://edge.example.com/480p.m3u8", variants[1].url)
        com.example.mediacapture.ZenMediaSniffer.clearTab(tabId)
    }

    @Test
    fun `password generator and csv export obey length symbol and escaping rules`() {
        val strong = com.example.privacy.ZenPasswordGenerator.generate(length = 20, includeSymbols = true)
        assertEquals(20, strong.length)
        assertTrue(strong.any { it.isUpperCase() })
        assertTrue(strong.any { it.isLowerCase() })
        assertTrue(strong.any { it.isDigit() })

        val noSym = com.example.privacy.ZenPasswordGenerator.generate(length = 14, includeSymbols = false)
        assertEquals(14, noSym.length)
        assertTrue(noSym.all { it.isLetterOrDigit() })

        val csv = com.example.privacy.ZenPasswordGenerator.exportPasswordsAsCsv(
            listOf(
                com.example.data.PasswordEntity(
                    domain = "example.com",
                    url = "https://example.com/login",
                    username = "alice, \"admin\"",
                    password = "s3cr\"et!"
                )
            )
        )
        assertTrue(csv.startsWith("name,url,username,password"))
        assertTrue(csv.contains("\"alice, \"\"admin\"\"\""))
        assertTrue(csv.contains("\"s3cr\"\"et!\""))
    }

    @Test
    fun `qr bitmap generate and decode roundtrip and clean link strips tracking`() {
        val dirty = "https://shop.example.com/item?id=99&utm_source=x&fbclid=abc123&gclid=xyz"
        val clean = com.example.share.ZenQrAndPdfTools.cleanUrlForSharing(dirty)
        assertEquals("https://shop.example.com/item?id=99", clean)

        val bitmap = com.example.share.ZenQrAndPdfTools.generateQrBitmap(clean, sizePx = 280)
        assertNotNull(bitmap)
        val decoded = com.example.share.ZenQrAndPdfTools.decodeQrFromBitmap(bitmap!!)
        assertEquals(clean, decoded)
    }

    @Test
    fun `profile backup encodes and restores workspaces tabs passwords and site settings`() {
        val backup = com.example.data.ZenProfileBackup(
            workspaces = listOf(
                com.example.data.WorkspaceEntity(
                    id = "ws_work",
                    name = "Work",
                    iconKey = "work",
                    accentThemeId = "sapphire",
                    sortOrder = 0,
                    isContainerIsolated = true,
                    containerId = "zen_container_ws_work"
                )
            ),
            tabs = listOf(
                com.example.data.TabEntity(
                    id = "tab_docs",
                    workspaceId = "ws_work",
                    url = "https://kotlinlang.org",
                    title = "Kotlin Docs",
                    folderName = "Dev"
                )
            ),
            passwords = listOf(
                com.example.data.PasswordEntity(
                    domain = "kotlinlang.org",
                    url = "https://kotlinlang.org",
                    username = "dev@zen.app",
                    password = "pw!"
                )
            ),
            sitePermissions = listOf(
                com.example.data.SitePermissionEntity(
                    id = "kotlinlang.org::MEDIA_VIDEO",
                    domain = "kotlinlang.org",
                    permissionType = "MEDIA_VIDEO",
                    decision = "ALLOW"
                )
            ),
            sitePreferences = listOf(
                com.example.data.SitePreferenceEntity(
                    domain = "kotlinlang.org",
                    zoomPercent = 120,
                    forceDark = true
                )
            ),
            readingTheme = "sepia",
            readingFontSizeSp = 22,
            readingFont = "mono",
            forceDarkWebpages = true,
            pageZoomPercent = 110,
            autoUnloadMinutes = 30
        )
        val json = com.example.data.ZenProfileBackupManager.encodeToJson(backup)
        val parsed = com.example.data.ZenProfileBackupManager.decodeFromJson(json)
        assertNotNull(parsed)
        assertEquals("ws_work", parsed!!.workspaces.single().id)
        assertTrue(parsed.workspaces.single().isContainerIsolated)
        assertEquals("Dev", parsed.tabs.single().folderName)
        assertEquals("dev@zen.app", parsed.passwords.single().username)
        assertEquals(120, parsed.sitePreferences.single().zoomPercent)
        assertEquals("sepia", parsed.readingTheme)
        assertEquals(30, parsed.autoUnloadMinutes)
    }

    @Test
    fun `privacy engine builds reader force dark and page zoom css`() {
        val readerCss = ZenPrivacyEngine.buildReaderModeCss(
            theme = com.example.data.ReadingTheme.SEPIA,
            font = com.example.data.ReadingFont.MONO,
            fontSizeSp = 22
        )
        assertTrue(readerCss.contains("#F4ECD8"))
        assertTrue(readerCss.contains("22px"))
        assertTrue(readerCss.contains("monospace"))

        val darkCss = ZenPrivacyEngine.buildForceDarkCss()
        assertTrue(darkCss.contains("invert(1)"))
        assertTrue(darkCss.contains("img, video"))

        val zoomCss = ZenPrivacyEngine.buildPageZoomCss(130)
        assertTrue(zoomCss.contains("1.3"))
        assertEquals("", ZenPrivacyEngine.buildPageZoomCss(100))
    }

    @Test
    fun `workspace container isolation assigns isolated context id only when enabled`() {
        val shared = com.example.data.WorkspaceEntity(
            id = "ws_shared",
            name = "Shared",
            iconKey = "home",
            accentThemeId = "sapphire",
            sortOrder = 0,
            isContainerIsolated = false
        )
        assertEquals("zen_shared_default", shared.effectiveContainerId())

        val isolated = com.example.data.WorkspaceEntity(
            id = "ws_isolated",
            name = "Bank",
            iconKey = "work",
            accentThemeId = "emerald",
            sortOrder = 1,
            isContainerIsolated = true
        )
        assertEquals("zen_ws_ws_isolated", isolated.effectiveContainerId())

        val priv = com.example.data.WorkspaceEntity(
            id = "ws_priv",
            name = "Private",
            iconKey = "private",
            accentThemeId = "violet",
            sortOrder = 2,
            isPrivate = true,
            isContainerIsolated = true
        )
        assertNull(priv.effectiveContainerId())
    }

    @Test
    fun `prompt controller maps permission keys and queues external app prompts`() {
        while (com.example.gecko.ZenPromptController.currentPrompt.value != null) {
            com.example.gecko.ZenPromptController.dismissCurrentAndAdvance()
        }
        assertEquals(
            "GEOLOCATION",
            com.example.gecko.ZenPromptController.permissionTypeKey(
                org.mozilla.geckoview.GeckoSession.PermissionDelegate.PERMISSION_GEOLOCATION
            )
        )
        assertEquals(
            "NOTIFICATIONS",
            com.example.gecko.ZenPromptController.permissionTypeKey(
                org.mozilla.geckoview.GeckoSession.PermissionDelegate.PERMISSION_DESKTOP_NOTIFICATION
            )
        )

        var launchedUri: String? = null
        com.example.gecko.ZenPromptController.externalAppPreferenceLookup = { null }
        com.example.gecko.ZenPromptController.externalUriLauncher = { uri ->
            launchedUri = uri
            true
        }
        com.example.gecko.ZenPromptController.promptExternalAppLaunch(
            uri = "mailto:hello@example.com",
            sourceHost = "example.com"
        )
        val prompt = com.example.gecko.ZenPromptController.currentPrompt.value
            as? com.example.gecko.ActiveWebPrompt.ExternalAppLaunch
        assertNotNull(prompt)
        assertEquals("mailto", prompt!!.scheme)
        assertEquals("example.com", prompt.domain)
        prompt.onConfirm(false)
        assertEquals("mailto:hello@example.com", launchedUri)

        com.example.gecko.ZenPromptController.dismissCurrentAndAdvance()
        com.example.gecko.ZenPromptController.externalAppPreferenceLookup = null
        com.example.gecko.ZenPromptController.externalUriLauncher = null
        assertNull(com.example.gecko.ZenPromptController.currentPrompt.value)
    }
}


