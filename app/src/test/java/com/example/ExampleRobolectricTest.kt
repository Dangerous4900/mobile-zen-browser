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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ExampleRobolectricTest {

    @Before
    fun setUpCoroutines() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDownCoroutines() {
        Dispatchers.resetMain()
    }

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
    fun `zen extension compatibility resolves mobile and desktop amo chrome store crx zip and large xpi`() {
        val mobileAmo = com.example.extensions.ZenExtensionCompatibility.resolveInstallTarget(
            "https://addons.mozilla.org/en-US/android/addon/ublock-origin/"
        )
        assertTrue(mobileAmo is com.example.extensions.ExtensionInstallTarget.AmoAddon)
        assertEquals("ublock-origin", (mobileAmo as com.example.extensions.ExtensionInstallTarget.AmoAddon).slug)
        assertTrue(!mobileAmo.isDesktopListing)

        val desktopAmo = com.example.extensions.ZenExtensionCompatibility.resolveInstallTarget(
            "https://addons.mozilla.org/en-US/firefox/addon/darkreader/"
        )
        assertTrue(desktopAmo is com.example.extensions.ExtensionInstallTarget.AmoAddon)
        assertEquals("darkreader", (desktopAmo as com.example.extensions.ExtensionInstallTarget.AmoAddon).slug)
        assertTrue(desktopAmo.isDesktopListing)

        val directAmoFile = com.example.extensions.ZenExtensionCompatibility.resolveInstallTarget(
            "https://addons.mozilla.org/firefox/downloads/file/4391000/ublock_origin-1.61.2.xpi"
        )
        assertTrue(directAmoFile is com.example.extensions.ExtensionInstallTarget.DirectXpiUrl)

        val cws = com.example.extensions.ZenExtensionCompatibility.resolveInstallTarget(
            "https://chromewebstore.google.com/detail/dark-reader/eimadpbcbfnmbkopoojfekhnkhdbieeh"
        )
        assertTrue(cws is com.example.extensions.ExtensionInstallTarget.ChromeWebStoreAddon)
        assertEquals("eimadpbcbfnmbkopoojfekhnkhdbieeh", (cws as com.example.extensions.ExtensionInstallTarget.ChromeWebStoreAddon).extensionId)

        val bareCwsId = com.example.extensions.ZenExtensionCompatibility.resolveInstallTarget(
            "eimadpbcbfnmbkopoojfekhnkhdbieeh"
        )
        assertTrue(bareCwsId is com.example.extensions.ExtensionInstallTarget.ChromeWebStoreAddon)

        val crxUrl = com.example.extensions.ZenExtensionCompatibility.resolveInstallTarget(
            "https://example.com/extension/helper.crx"
        )
        assertTrue(crxUrl is com.example.extensions.ExtensionInstallTarget.DirectCrxUrl)

        val zipUrl = com.example.extensions.ZenExtensionCompatibility.resolveInstallTarget(
            "https://example.com/extension/helper.zip"
        )
        assertTrue(zipUrl is com.example.extensions.ExtensionInstallTarget.DirectZipUrl)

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
    fun `crx2 crx3 header unwrapping and unpacked extension store extract popup html and locales`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val zipBaos = java.io.ByteArrayOutputStream()
        java.util.zip.ZipOutputStream(zipBaos).use { zos ->
            zos.putNextEntry(java.util.zip.ZipEntry("manifest.json"))
            zos.write(
                """
                {
                  "manifest_version": 3,
                  "name": "__MSG_appTitle__",
                  "version": "2.4.1",
                  "description": "Desktop CRX MV3 extension",
                  "action": { "default_popup": "popup/popup.html" },
                  "options_page": "options/options.html",
                  "icons": { "128": "icons/icon128.png" },
                  "content_scripts": [
                    {
                      "matches": ["https://*.example.com/*"],
                      "exclude_matches": ["https://private.example.com/*"],
                      "js": ["scripts/main.js"],
                      "css": ["styles/main.css"]
                    },
                    {
                      "matches": ["https://news.example.org/*"],
                      "js": ["scripts/news.js"]
                    }
                  ]
                }
                """.trimIndent().toByteArray(Charsets.UTF_8)
            )
            zos.closeEntry()

            zos.putNextEntry(java.util.zip.ZipEntry("_locales/en/messages.json"))
            zos.write("""{ "appTitle": { "message": "Desktop Helper" } }""".toByteArray(Charsets.UTF_8))
            zos.closeEntry()

            zos.putNextEntry(java.util.zip.ZipEntry("popup/popup.html"))
            zos.write("""<!DOCTYPE html><html><head><script src="popup.js"></script></head><body>Hi</body></html>""".toByteArray(Charsets.UTF_8))
            zos.closeEntry()

            zos.putNextEntry(java.util.zip.ZipEntry("popup/popup.js"))
            zos.write("""console.log('popup ready');""".toByteArray(Charsets.UTF_8))
            zos.closeEntry()

            zos.putNextEntry(java.util.zip.ZipEntry("options/options.html"))
            zos.write("""<!DOCTYPE html><html><body>Options</body></html>""".toByteArray(Charsets.UTF_8))
            zos.closeEntry()

            zos.putNextEntry(java.util.zip.ZipEntry("scripts/main.js"))
            zos.write("""window.__crxMainLoaded = true;""".toByteArray(Charsets.UTF_8))
            zos.closeEntry()

            zos.putNextEntry(java.util.zip.ZipEntry("scripts/news.js"))
            zos.write("""window.__crxNewsLoaded = true;""".toByteArray(Charsets.UTF_8))
            zos.closeEntry()

            zos.putNextEntry(java.util.zip.ZipEntry("styles/main.css"))
            zos.write("""body { color: inherit; }""".toByteArray(Charsets.UTF_8))
            zos.closeEntry()

            zos.putNextEntry(java.util.zip.ZipEntry("icons/icon128.png"))
            zos.write(byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47))
            zos.closeEntry()
        }
        val zipBytes = zipBaos.toByteArray()

        // Wrap inside CRX3 header ("Cr24" + version=3 + headerSize + headerBytes + zipBytes)
        val headerPayload = byteArrayOf(1, 2, 3, 4, 5, 6)
        val crx3Buffer = java.nio.ByteBuffer.allocate(12 + headerPayload.size + zipBytes.size)
            .order(java.nio.ByteOrder.LITTLE_ENDIAN)
        crx3Buffer.put("Cr24".toByteArray(Charsets.US_ASCII))
        crx3Buffer.putInt(3)
        crx3Buffer.putInt(headerPayload.size)
        crx3Buffer.put(headerPayload)
        crx3Buffer.put(zipBytes)

        val parsed = com.example.extensions.ZenExtensionCompatibility.extractPackageMetadataAndScripts(
            fileName = "desktop-helper.crx",
            rawBytes = crx3Buffer.array()
        )
        assertTrue(parsed.isCrxOrChromePackage)
        assertEquals("Desktop Helper", parsed.entity.name)
        assertEquals("2.4.1", parsed.entity.version)
        assertEquals("popup/popup.html", parsed.popupRelativePath)
        assertEquals("options/options.html", parsed.optionsRelativePath)
        assertEquals("icons/icon128.png", parsed.iconRelativePath)
        assertTrue(parsed.entity.jsPayload.contains("__zenExtLocales"))
        assertTrue(parsed.entity.jsPayload.contains("private.example.com"))
        assertTrue(parsed.entity.jsPayload.contains("__crxNewsLoaded"))

        val storeKey = "test_crx_store_key"
        com.example.extensions.ZenUnpackedExtensionStore.saveAssets(
            context = context,
            key = storeKey,
            files = parsed.unpackedFiles,
            meta = com.example.extensions.UnpackedExtensionMeta(
                extKey = storeKey,
                popupRelativePath = parsed.popupRelativePath,
                optionsRelativePath = parsed.optionsRelativePath,
                iconRelativePath = parsed.iconRelativePath,
                localeMessages = parsed.localeMessages,
                isDesktopOrigin = true
            )
        )
        val popupFile = com.example.extensions.ZenUnpackedExtensionStore.resolvePopupFile(context, storeKey)
        assertTrue(popupFile != null && popupFile.exists())
        val standalone = com.example.extensions.ZenUnpackedExtensionStore.buildStandalonePopupHtml(
            baseDir = com.example.extensions.ZenUnpackedExtensionStore.extensionDir(context, storeKey),
            htmlFile = popupFile!!,
            shimScript = ZenPrivacyEngine.buildDesktopWebExtensionShimScript(),
            localeMessages = parsed.localeMessages
        )
        assertTrue(standalone.contains("popup ready"))
        assertTrue(standalone.contains("chrome.i18n.getMessage"))
        com.example.extensions.ZenUnpackedExtensionStore.deleteAssets(context, storeKey)
        assertNull(com.example.extensions.ZenUnpackedExtensionStore.resolvePopupFile(context, storeKey))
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
        assertTrue(shim.contains("Zen Mobile & Desktop Extensions Engine"))
        assertTrue(shim.contains("GM_xmlhttpRequest"))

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
                val preparedState = kotlinx.coroutines.withTimeout(5000L) {
                    vm.uiState.first {
                        it.oneTimeSearchEngineId == com.example.data.SearchEngine.BING.id &&
                            it.isOneTimePrivateSearch &&
                            it.focusedTab?.url == "zen://home" &&
                            it.focusedTab?.isPrivate == true
                    }
                }
                assertEquals("Bing", preparedState.activeOneTimeSearchEngineLabel)

                vm.navigateFocusedTab("kotlin coroutines")
                val searchedState = kotlinx.coroutines.withTimeout(5000L) {
                    vm.uiState.first {
                        it.focusedTab?.url?.contains("bing.com/search") == true &&
                            it.oneTimeSearchEngineId == null &&
                            !it.isOneTimePrivateSearch
                    }
                }
                assertEquals(
                    "kotlin coroutines",
                    android.net.Uri.parse(searchedState.focusedTab!!.url).getQueryParameter("q")
                )

                // Subsequent search falls back to default engine rather than Bing
                vm.createNewTab("zen://home")
                kotlinx.coroutines.withTimeout(5000L) {
                    vm.uiState.first { it.focusedTab?.url == "zen://home" && !it.focusedTab!!.isPrivate }
                }
                vm.navigateFocusedTab("compose navigation")
                val defaultSearchState = try {
                    kotlinx.coroutines.withTimeout(5000L) {
                        vm.uiState.first { it.focusedTab?.url?.contains("duckduckgo.com") == true }
                    }
                } catch (t: kotlinx.coroutines.TimeoutCancellationException) {
                    val cur = vm.uiState.value
                    throw AssertionError(
                        "Timed out waiting for duckduckgo.com; activeTabId=${cur.activeTabId} " +
                            "focusedTab=${cur.focusedTab} normalEngine=${cur.privacyConfig.normalSearchEngineId} " +
                            "oneTime=${cur.oneTimeSearchEngineId} allTabs=${cur.allTabs.map { it.id to it.url }}",
                        t
                    )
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
                val savedState = kotlinx.coroutines.withTimeout(2000L) {
                    vm.uiState.first { state ->
                        state.savedPasswords.any { it.username == "user@example.org" && it.password == "initialPassword1" }
                    }
                }
                assertEquals(1, savedState.savedPasswords.size)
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

    @Test
    fun `download animation tracks button origin updates size and speed on events and opens box downloads on details`() {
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
                vm.recordDownloadOriginScreenPos(androidx.compose.ui.geometry.Offset(360f, 1180f))
                vm.onDownloadEvent(
                    com.example.gecko.ZenDownloadEvent(
                        id = "dl_anim_1",
                        fileName = "ubuntu-desktop.iso",
                        url = "https://example.org/ubuntu-desktop.iso",
                        mimeType = "application/octet-stream",
                        downloadedBytes = 12_500_000L,
                        totalBytes = 100_000_000L,
                        speedBytesPerSec = 4_200_000L,
                        state = "downloading"
                    )
                )

                val activePill = kotlinx.coroutines.withTimeout(2000L) {
                    vm.uiState.first { it.activeDownloadPill != null }.activeDownloadPill!!
                }
                assertEquals("dl_anim_1", activePill.downloadId)
                assertEquals("ubuntu-desktop.iso", activePill.fileName)
                assertEquals(12_500_000L, activePill.downloadedBytes)
                assertEquals(100_000_000L, activePill.totalBytes)
                assertEquals(4_200_000L, activePill.speedBytesPerSec)
                assertEquals(360f, activePill.originScreenX!!, 0.1f)
                assertEquals(1180f, activePill.originScreenY!!, 0.1f)

                vm.onDownloadEvent(
                    com.example.gecko.ZenDownloadEvent(
                        id = "dl_anim_1",
                        fileName = "ubuntu-desktop.iso",
                        url = "https://example.org/ubuntu-desktop.iso",
                        mimeType = "application/octet-stream",
                        downloadedBytes = 100_000_000L,
                        totalBytes = 100_000_000L,
                        speedBytesPerSec = 0L,
                        state = "completed"
                    )
                )
                val completedPill = kotlinx.coroutines.withTimeout(2000L) {
                    vm.uiState.first { it.activeDownloadPill?.status == "completed" }.activeDownloadPill!!
                }
                assertEquals(100_000_000L, completedPill.downloadedBytes)

                // Tapping Details opens Side Panel + Box + Downloads section and dismisses the pill
                vm.openDownloadsInBox()
                val afterDetails = kotlinx.coroutines.withTimeout(2000L) {
                    vm.uiState.first { it.isSidebarOpen && it.isSidebarBoxMode && it.activeDownloadPill == null }
                }
                assertEquals(com.example.data.SidebarBoxTab.DOWNLOADS, afterDetails.activeSidebarBoxTab)
                assertFalse(afterDetails.isBoxFullscreen)

                collectorJob.cancel()
            }
        } finally {
            db.close()
        }
    }

    @Test
    fun `box fullscreen expands selected box section and exits cleanly back to sidebar box view`() {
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
                vm.setSidebarOpen(true)
                vm.selectSidebarBoxTab(com.example.data.SidebarBoxTab.BOOKMARKS)
                vm.toggleBoxFullscreen()

                val expanded = kotlinx.coroutines.withTimeout(2000L) {
                    vm.uiState.first { it.isBoxFullscreen }
                }
                assertTrue(expanded.isSidebarBoxMode)
                assertEquals(com.example.data.SidebarBoxTab.BOOKMARKS, expanded.activeSidebarBoxTab)

                // Swipe back / collapse returns to normal Box view
                vm.setBoxFullscreen(false)
                val collapsed = kotlinx.coroutines.withTimeout(2000L) {
                    vm.uiState.first { !it.isBoxFullscreen }
                }
                assertTrue(collapsed.isSidebarBoxMode)
                assertEquals(com.example.data.SidebarBoxTab.BOOKMARKS, collapsed.activeSidebarBoxTab)

                collectorJob.cancel()
            }
        } finally {
            db.close()
        }
    }

    @Test
    fun `download notifications show only one notification and route clicks to MainActivity expanded fullscreen box downloads`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        com.example.downloads.ZenDownloadService.stopAll(context)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        nm.cancelAll()
        val shadowNm = org.robolectric.Shadows.shadowOf(nm)

        val dlId = "dl_notif_route_1"
        com.example.downloads.ZenDownloader.notifyProgress(
            context = context,
            id = dlId,
            fileName = "archive.tar.gz",
            done = 512_000L,
            total = 1_024_000L,
            speed = 256_000L,
            isPaused = false
        )
        assertEquals(1, shadowNm.allNotifications.size)
        val progressNotif = shadowNm.getNotification(com.example.downloads.ZenDownloadService.NOTIF_ID)
        assertNotNull(progressNotif)
        assertNull(shadowNm.getNotification(dlId.hashCode()))
        assertNotNull(progressNotif.contentIntent)
        val progressIntent = org.robolectric.Shadows.shadowOf(progressNotif.contentIntent).savedIntent
        assertEquals(MainActivity::class.java.name, progressIntent.component?.className)
        assertEquals(com.example.downloads.ZenDownloader.ACTION_OPEN_DOWNLOADS_BOX, progressIntent.action)
        assertTrue(progressIntent.getBooleanExtra(com.example.downloads.ZenDownloader.EXTRA_OPEN_DOWNLOADS_BOX_FULLSCREEN, false))

        com.example.downloads.ZenDownloader.notifyFinished(
            context = context,
            id = dlId,
            fileName = "archive.tar.gz",
            ok = true
        )
        assertEquals(1, shadowNm.allNotifications.size)
        assertNull(shadowNm.getNotification(com.example.downloads.ZenDownloadService.NOTIF_ID))
        val finishedNotif = shadowNm.getNotification(dlId.hashCode())
        assertNotNull(finishedNotif)
        assertNotNull(finishedNotif.contentIntent)
        val finishedIntent = org.robolectric.Shadows.shadowOf(finishedNotif.contentIntent).savedIntent
        assertEquals(MainActivity::class.java.name, finishedIntent.component?.className)
        assertEquals(com.example.downloads.ZenDownloader.ACTION_OPEN_DOWNLOADS_BOX, finishedIntent.action)
        assertTrue(finishedIntent.getBooleanExtra(com.example.downloads.ZenDownloader.EXTRA_OPEN_DOWNLOADS_BOX_FULLSCREEN, false))
    }

    @Test
    fun `openDownloadsBoxFullscreen opens expanded downloads box even after sidebar transition suppression`() {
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
                vm.suppressSidebarDuringTransition(5000L)
                vm.setSidebarOpen(false)
                vm.openDownloadsBoxFullscreen()

                val opened = kotlinx.coroutines.withTimeout(2000L) {
                    vm.uiState.first { it.isBoxFullscreen && it.isSidebarOpen && it.isSidebarBoxMode }
                }
                assertFalse(opened.isAiSidePanelOpen)
                assertEquals(com.example.data.SidebarBoxTab.DOWNLOADS, opened.activeSidebarBoxTab)
                assertNull(opened.activeDownloadPill)

                collectorJob.cancel()
            }
        } finally {
            db.close()
        }
    }

    @Test
    fun `background download service tracks active downloads and stays alive across task removal`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val svcComponent = android.content.ComponentName(context, com.example.downloads.ZenDownloadService::class.java)
        val svcInfo = context.packageManager.getServiceInfo(svcComponent, android.content.pm.PackageManager.GET_META_DATA)
        assertEquals(
            android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
            svcInfo.foregroundServiceType
        )
        assertEquals(0, svcInfo.flags and android.content.pm.ServiceInfo.FLAG_STOP_WITH_TASK)

        com.example.downloads.ZenDownloadService.stopAll(context)
        assertEquals(0, com.example.downloads.ZenDownloadService.activeDownloadCount())

        com.example.downloads.ZenDownloadService.sync(
            context = context,
            id = "bg_dl_1",
            fileName = "dataset.zip",
            done = 1024L,
            total = 4096L,
            speed = 512L,
            isPaused = false,
            force = true
        )
        assertEquals(1, com.example.downloads.ZenDownloadService.activeDownloadCount())

        com.example.downloads.ZenDownloadService.remove(context, "bg_dl_1")
        assertEquals(0, com.example.downloads.ZenDownloadService.activeDownloadCount())
    }

    @Test
    fun `new tab url bar popup search engine selector overrides one time engine and private mode`() {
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

                // Clicking + New Tab clears any prior one-time options and opens the URL popup
                vm.onNewTabButtonClicked()
                val popupOpened = kotlinx.coroutines.withTimeout(5000L) {
                    vm.uiState.first {
                        it.isCenterTopSearchPopupVisible &&
                            it.focusedTab?.url == "zen://home" &&
                            !it.isOneTimePrivateSearch
                    }
                }
                assertEquals(com.example.data.SearchEngine.DUCKDUCKGO.id, popupOpened.activeSearchEngineId)

                // Selecting Google + Private Search inside the popup updates active engine and private state
                vm.setOneTimeSearchOption(
                    searchEngineId = com.example.data.SearchEngine.GOOGLE.id,
                    isPrivateSearch = true
                )
                val engineSelected = kotlinx.coroutines.withTimeout(5000L) {
                    vm.uiState.first {
                        it.activeSearchEngineId == com.example.data.SearchEngine.GOOGLE.id &&
                            it.isOneTimePrivateSearch &&
                            it.focusedTab?.isPrivate == true
                    }
                }
                assertEquals("Google", engineSelected.activeSearchEngineLabel)

                // Executing the search uses Google in private mode and clears the one-time override
                vm.navigateFocusedTab("jetpack compose")
                val searched = kotlinx.coroutines.withTimeout(5000L) {
                    vm.uiState.first {
                        it.focusedTab?.url?.contains("google.com/search") == true &&
                            it.oneTimeSearchEngineId == null &&
                            !it.isOneTimePrivateSearch
                    }
                }
                assertTrue(searched.focusedTab!!.isPrivate)
                assertEquals(
                    "jetpack compose",
                    android.net.Uri.parse(searched.focusedTab!!.url).getQueryParameter("q")
                )

                collectorJob.cancel()
            }
        } finally {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            db.close()
        }
    }

    @Test
    fun `every built in search engine maps to its dedicated vector drawable and custom engines resolve favicon urls`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val resolvedIds = com.example.data.SearchEngine.entries.map { engine ->
            val resId = com.example.ui.components.searchEngineIconRes(engine.id)
            assertNotNull("Expected dedicated vector icon for ${engine.id}", resId)
            assertNotNull(androidx.core.content.ContextCompat.getDrawable(context, resId!!))
            resId
        }
        assertEquals(com.example.data.SearchEngine.entries.size, resolvedIds.distinct().size)

        assertNull(com.example.ui.components.searchEngineIconRes("custom_kagi"))
        assertEquals(
            "https://www.google.com/s2/favicons?domain=kagi.com&sz=128",
            com.example.ui.components.extractSearchEngineFaviconUrl("https://kagi.com/search?q=%s")
        )
    }

    @Test
    fun `closing or unloading all loaded tabs defaults to homescreen without opening unloaded or new tabs`() {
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

                val unloadedPinned = com.example.data.TabEntity(
                    id = "tab_pinned_unloaded",
                    workspaceId = "ws_default",
                    title = "Pinned Docs",
                    url = "https://kotlinlang.org",
                    isPinned = true,
                    isUnloaded = true
                )
                val unloadedHome = com.example.data.TabEntity(
                    id = "tab_unloaded_home",
                    workspaceId = "ws_default",
                    title = "Unloaded Home",
                    url = "zen://home",
                    isPinned = false,
                    isUnloaded = true
                )
                val activeTab = com.example.data.TabEntity(
                    id = "tab_active_main",
                    workspaceId = "ws_default",
                    title = "Example",
                    url = "https://example.com",
                    isPinned = false,
                    isUnloaded = false
                )
                repo.insertTab(unloadedPinned)
                repo.insertTab(unloadedHome)
                repo.insertTab(activeTab)

                vm.selectTab("tab_active_main")
                kotlinx.coroutines.withTimeout(3000L) {
                    vm.uiState.first { it.focusedTab?.id == "tab_active_main" }
                }

                // 1) Closing the only loaded tab when only unloaded tabs remain -> defaults to homescreen (focusedTab == null)
                vm.closeTab("tab_active_main")
                val afterCloseState = kotlinx.coroutines.withTimeout(3000L) {
                    vm.uiState.first { state ->
                        state.allTabs.none { it.id == "tab_active_main" } &&
                            state.activeTabId.isEmpty()
                    }
                }
                assertNull(afterCloseState.focusedTab)
                assertEquals(2, afterCloseState.allTabs.size)
                assertTrue(afterCloseState.allTabs.all { it.isUnloaded })

                // 2) Navigating from defaulted homescreen creates a new tab for that URL
                vm.navigateFocusedTab("https://developer.android.com")
                val navigatedState = kotlinx.coroutines.withTimeout(3000L) {
                    vm.uiState.first { it.focusedTab?.url == "https://developer.android.com" }
                }
                val newActiveTab = navigatedState.focusedTab!!

                // 3) Unloading the only loaded tab -> defaults to homescreen without waking unloaded tabs or inserting a New Tab
                val countBeforeUnload = navigatedState.allTabs.size
                vm.unloadTab(newActiveTab)
                val afterUnloadState = kotlinx.coroutines.withTimeout(3000L) {
                    vm.uiState.first { state ->
                        state.activeTabId.isEmpty() &&
                            state.allTabs.find { it.id == newActiveTab.id }?.isUnloaded == true
                    }
                }
                assertNull(afterUnloadState.focusedTab)
                assertEquals(countBeforeUnload, afterUnloadState.allTabs.size)
                assertTrue(afterUnloadState.allTabs.all { it.isUnloaded })

                // 4) Reloading/navigating then closing all unpinned tabs leaves unloaded pinned tab unloaded and defaults to homescreen
                vm.navigateFocusedTab("https://news.ycombinator.com")
                kotlinx.coroutines.withTimeout(3000L) {
                    vm.uiState.first { it.focusedTab?.url == "https://news.ycombinator.com" }
                }
                vm.closeAllTabsInWorkspace()
                val afterClearAllState = kotlinx.coroutines.withTimeout(3000L) {
                    vm.uiState.first { state ->
                        state.allTabs.none { !it.isPinned && !it.isEssential } &&
                            state.activeTabId.isEmpty()
                    }
                }
                assertNull(afterClearAllState.focusedTab)
                assertEquals(listOf("tab_pinned_unloaded"), afterClearAllState.allTabs.map { it.id })
                assertTrue(afterClearAllState.allTabs.first().isUnloaded)

                collectorJob.cancel()
            }
        } finally {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            db.close()
        }
    }

    @Test
    fun `essential grid config updates columns per row and max visible rows with clamping`() {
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

                // Update to 3 per row and max 2 visible rows (scrollable overflow)
                vm.updateEssentialGridConfig(columnsPerRow = 3, maxVisibleRows = 2)
                val updated = kotlinx.coroutines.withTimeout(3000L) {
                    vm.uiState.first {
                        it.sidebarConfig.essentialColumnsCount == 3 &&
                            it.sidebarConfig.essentialMaxVisibleRows == 2
                    }
                }
                assertEquals(3, updated.sidebarConfig.essentialColumnsCount)
                assertEquals(2, updated.sidebarConfig.essentialMaxVisibleRows)

                // Verify out-of-range inputs are clamped cleanly (cols 2..6, rows 0..4)
                vm.updateEssentialGridConfig(columnsPerRow = 99, maxVisibleRows = -3)
                val clampedHigh = kotlinx.coroutines.withTimeout(3000L) {
                    vm.uiState.first {
                        it.sidebarConfig.essentialColumnsCount == 6 &&
                            it.sidebarConfig.essentialMaxVisibleRows == 0
                    }
                }
                assertEquals(6, clampedHigh.sidebarConfig.essentialColumnsCount)
                assertEquals(0, clampedHigh.sidebarConfig.essentialMaxVisibleRows)

                vm.updateEssentialGridConfig(columnsPerRow = 1, maxVisibleRows = 12)
                val clampedLow = kotlinx.coroutines.withTimeout(3000L) {
                    vm.uiState.first {
                        it.sidebarConfig.essentialColumnsCount == 2 &&
                            it.sidebarConfig.essentialMaxVisibleRows == 4
                    }
                }
                assertEquals(2, clampedLow.sidebarConfig.essentialColumnsCount)
                assertEquals(4, clampedLow.sidebarConfig.essentialMaxVisibleRows)

                collectorJob.cancel()
            }
        } finally {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            db.close()
        }
    }

    @Test
    fun `tab icon resolution maps known domains and external urls to favicons instead of letters`() {
        assertNull(com.example.ui.components.normalizeTabHost("zen://home"))
        assertNull(com.example.ui.components.normalizeTabHost("zen://search?q=test"))
        assertNull(com.example.ui.components.resolveTabFaviconUrl("about:blank"))

        assertEquals("github.com", com.example.ui.components.normalizeTabHost("https://github.com/zen-browser/desktop"))
        assertEquals(
            "https://www.google.com/s2/favicons?domain=github.com&sz=128",
            com.example.ui.components.resolveTabFaviconUrl("https://github.com/zen-browser/desktop")
        )
        assertEquals(
            "https://www.google.com/s2/favicons?domain=news.ycombinator.com&sz=128",
            com.example.ui.components.resolveTabFaviconUrl("news.ycombinator.com")
        )

        assertEquals(R.drawable.ic_search_engine_duckduckgo, com.example.ui.components.knownSiteIconRes("duckduckgo.com"))
        assertEquals(R.drawable.ic_search_engine_wikipedia, com.example.ui.components.knownSiteIconRes("en.m.wikipedia.org"))
        assertEquals(R.drawable.ic_search_engine_google, com.example.ui.components.knownSiteIconRes("www.google.com"))
        assertNull(com.example.ui.components.knownSiteIconRes("mail.google.com"))
    }

    @Test
    fun `ai side panel expand button toggles fullscreen and exits cleanly with back or close`() {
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

                vm.setSidebarOpen(true)
                vm.setAiSidePanelOpen(true)
                vm.toggleAiFullscreen()

                val expanded = kotlinx.coroutines.withTimeout(10_000L) {
                    vm.uiState.first { it.isAiFullscreen && it.isAiSidePanelOpen }
                }
                assertTrue(expanded.isAiFullscreen)
                assertTrue(expanded.isAiSidePanelOpen)
                assertFalse(expanded.isBoxFullscreen)
                assertFalse(expanded.isSidebarBoxMode)

                // Collapsing fullscreen keeps the AI side panel open in the sidebar
                vm.setAiFullscreen(false)
                val collapsed = kotlinx.coroutines.withTimeout(10_000L) {
                    vm.uiState.first { !it.isAiFullscreen }
                }
                assertFalse(collapsed.isAiFullscreen)
                assertTrue(collapsed.isAiSidePanelOpen)

                // Expanding again and closing AI side panel resets fullscreen too
                vm.toggleAiFullscreen()
                kotlinx.coroutines.withTimeout(10_000L) {
                    vm.uiState.first { it.isAiFullscreen }
                }
                vm.setAiSidePanelOpen(false)
                val closed = kotlinx.coroutines.withTimeout(10_000L) {
                    vm.uiState.first { !it.isAiSidePanelOpen && !it.isAiFullscreen }
                }
                assertFalse(closed.isAiFullscreen)
                assertFalse(closed.isAiSidePanelOpen)

                collectorJob.cancel()
            }
        } finally {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            db.close()
        }
    }

    @Test
    fun `last active tab stays open when app is closed and reopened`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = androidx.room.Room.inMemoryDatabaseBuilder(
            context,
            com.example.data.ZenDatabase::class.java
        ).allowMainThreadQueries().build()
        val repo = com.example.data.ZenRepository(db.zenDao(), context)

        try {
            kotlinx.coroutines.runBlocking {
                // Seed initial workspace & two tabs (default tab_open_1 + user's last opened tab)
                repo.insertWorkspace(
                    com.example.data.WorkspaceEntity(
                        id = "ws_default",
                        name = "Default",
                        iconKey = "spa",
                        accentThemeId = com.example.ui.theme.ZenAccentTheme.MONO_CARBON.id,
                        sortOrder = 0
                    )
                )
                repo.insertTab(
                    com.example.data.TabEntity(
                        id = "tab_open_1",
                        workspaceId = "ws_default",
                        title = "New Tab",
                        url = "zen://home",
                        sortOrder = 0,
                        lastAccessed = 1000L
                    )
                )
                repo.insertTab(
                    com.example.data.TabEntity(
                        id = "tab_last_article",
                        workspaceId = "ws_default",
                        title = "Android Developers",
                        url = "https://developer.android.com",
                        sortOrder = 1,
                        lastAccessed = 2000L
                    )
                )

                val vm1 = com.example.ui.ZenBrowserViewModel(repo)
                val c1 = launch(kotlinx.coroutines.Dispatchers.Unconfined) { vm1.uiState.collect { } }
                vm1.selectTab("tab_last_article")
                kotlinx.coroutines.withTimeout(10_000L) {
                    vm1.uiState.first { it.activeTabId == "tab_last_article" }
                }
                vm1.onAppBackgroundedOrClosed()
                Thread.sleep(100)
                c1.cancel()

                // Reopen app (new ViewModel instance over same repo/storage) -> must restore tab_last_article, NOT tab_open_1
                val vm2 = com.example.ui.ZenBrowserViewModel(repo)
                val c2 = launch(kotlinx.coroutines.Dispatchers.Unconfined) { vm2.uiState.collect { } }
                val restored = kotlinx.coroutines.withTimeout(10_000L) {
                    vm2.uiState.first { it.activeTabId == "tab_last_article" }
                }
                assertEquals("tab_last_article", restored.activeTabId)
                assertEquals("https://developer.android.com", restored.focusedTab?.url)
                c2.cancel()

                // Now close all tabs so user is on homescreen, close app, and reopen -> must stay on homescreen ("")
                val vm3 = com.example.ui.ZenBrowserViewModel(repo)
                val c3 = launch(kotlinx.coroutines.Dispatchers.Unconfined) { vm3.uiState.collect { } }
                kotlinx.coroutines.withTimeout(10_000L) {
                    vm3.uiState.first { it.activeTabId == "tab_last_article" }
                }
                vm3.closeAllTabsInWorkspace()
                kotlinx.coroutines.withTimeout(10_000L) {
                    vm3.uiState.first { it.activeTabId.isEmpty() }
                }
                vm3.onAppBackgroundedOrClosed()
                Thread.sleep(100)
                c3.cancel()

                val vm4 = com.example.ui.ZenBrowserViewModel(repo)
                val c4 = launch(kotlinx.coroutines.Dispatchers.Unconfined) { vm4.uiState.collect { } }
                val reopenedEmpty = kotlinx.coroutines.withTimeout(10_000L) {
                    vm4.uiState.first { it.activeTabId.isEmpty() }
                }
                assertNull(reopenedEmpty.focusedTab)
                c4.cancel()
            }
        } finally {
            context.getSharedPreferences("zen_last_session_prefs", Context.MODE_PRIVATE)
                .edit().clear().commit()
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            db.close()
        }
    }

    @Test
    fun `finished downloads resolve file type mime and show matching app chooser options`() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // Even when server reports generic octet-stream, extension determines real MIME type
        assertEquals(
            "application/pdf",
            com.example.downloads.ZenDownloader.resolveDownloadMimeType("manual.pdf", "application/octet-stream")
        )
        assertEquals(
            "video/mp4",
            com.example.downloads.ZenDownloader.resolveDownloadMimeType("clip.mp4", "")
        )
        assertEquals(
            "image/jpeg",
            com.example.downloads.ZenDownloader.resolveDownloadMimeType("photo.jpg", "binary/octet-stream")
        )
        assertEquals(
            "application/vnd.android.package-archive",
            com.example.downloads.ZenDownloader.resolveDownloadMimeType("installer.apk", null)
        )

        // Register distinct PDF and Image viewer activities on Robolectric PackageManager
        val shadowPm = org.robolectric.Shadows.shadowOf(context.packageManager)
        val pdfActivity = android.content.ComponentName("com.example.pdfviewer", "com.example.pdfviewer.Main")
        val imageActivity = android.content.ComponentName("com.example.gallery", "com.example.gallery.View")
        shadowPm.addActivityIfNotPresent(pdfActivity)
        shadowPm.addActivityIfNotPresent(imageActivity)

        val pdfFilter = android.content.IntentFilter(android.content.Intent.ACTION_VIEW).apply {
            addCategory(android.content.Intent.CATEGORY_DEFAULT)
            addDataScheme("content")
            addDataType("application/pdf")
        }
        val imageFilter = android.content.IntentFilter(android.content.Intent.ACTION_VIEW).apply {
            addCategory(android.content.Intent.CATEGORY_DEFAULT)
            addDataScheme("content")
            addDataType("image/*")
        }
        shadowPm.addIntentFilterForActivity(pdfActivity, pdfFilter)
        shadowPm.addIntentFilterForActivity(imageActivity, imageFilter)

        val pdfUri = android.net.Uri.parse("content://${context.packageName}.fileprovider/zen_files/report.pdf")
        val pdfChooser = com.example.downloads.ZenDownloader.buildOpenWithChooserIntent(
            context = context,
            fileName = "report.pdf",
            rawMimeType = "application/octet-stream",
            fileUri = pdfUri
        )
        assertEquals(android.content.Intent.ACTION_CHOOSER, pdfChooser.action)
        val innerPdfIntent = pdfChooser.getParcelableExtra<android.content.Intent>(android.content.Intent.EXTRA_INTENT)
        assertNotNull(innerPdfIntent)
        assertEquals(android.content.Intent.ACTION_VIEW, innerPdfIntent!!.action)
        assertEquals("application/pdf", innerPdfIntent.type)
        assertEquals(pdfUri, innerPdfIntent.data)
        assertTrue((innerPdfIntent.flags and android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) != 0)
        val pdfMatches = context.packageManager.queryIntentActivities(innerPdfIntent, android.content.pm.PackageManager.MATCH_DEFAULT_ONLY)
        assertEquals(listOf("com.example.pdfviewer"), pdfMatches.map { it.activityInfo.packageName })

        val imgUri = android.net.Uri.parse("content://${context.packageName}.fileprovider/zen_files/pic.png")
        val imgChooser = com.example.downloads.ZenDownloader.buildOpenWithChooserIntent(
            context = context,
            fileName = "pic.png",
            rawMimeType = "",
            fileUri = imgUri
        )
        val innerImgIntent = imgChooser.getParcelableExtra<android.content.Intent>(android.content.Intent.EXTRA_INTENT)
        assertNotNull(innerImgIntent)
        assertEquals("image/png", innerImgIntent!!.type)
        val imgMatches = context.packageManager.queryIntentActivities(innerImgIntent, android.content.pm.PackageManager.MATCH_DEFAULT_ONLY)
        assertEquals(listOf("com.example.gallery"), imgMatches.map { it.activityInfo.packageName })
    }
}
