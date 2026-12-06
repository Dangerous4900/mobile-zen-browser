package com.example.privacy

import android.net.Uri
import com.example.data.BlockedTrackerEvent
import com.example.data.CustomSearchEngineEntity
import com.example.data.PrivacyConfig
import com.example.data.ReadingFont
import com.example.data.ReadingTheme
import com.example.data.SearchEngine

object ZenPrivacyEngine {

    val READER_MODE_CSS: String = buildReaderModeCss()

    fun buildReaderModeCss(
        theme: ReadingTheme = ReadingTheme.DARK,
        fontSizeSp: Int = 19,
        font: ReadingFont = ReadingFont.SERIF
    ): String {
        val clampedSize = fontSizeSp.coerceIn(14, 28)
        return """
            header, nav, footer, aside, .sidebar, .ads, .ad-banner, .social-share, .comments, [role="banner"], [role="navigation"] { display: none !important; }
            html {
                background-color: ${theme.bgHex} !important;
            }
            body {
                max-width: 680px !important;
                margin: 0 auto !important;
                padding: 28px 20px 96px 20px !important;
                background-color: ${theme.bgHex} !important;
                color: ${theme.textHex} !important;
                font-family: ${font.cssFamily} !important;
                font-size: ${clampedSize}px !important;
                line-height: 1.78 !important;
            }
            p, li, blockquote, article, section, main {
                color: ${theme.textHex} !important;
                font-family: ${font.cssFamily} !important;
                font-size: ${clampedSize}px !important;
                line-height: 1.78 !important;
            }
            h1, h2, h3, h4 {
                color: ${theme.headingHex} !important;
                font-family: ${font.cssFamily} !important;
                line-height: 1.32 !important;
            }
            a { color: ${theme.linkHex} !important; text-decoration: underline !important; }
            img, video { max-width: 100% !important; height: auto !important; border-radius: 8px !important; }
        """.trimIndent()
    }

    fun buildForceDarkCss(): String = """
        html {
            filter: invert(0.92) hue-rotate(180deg) !important;
            background: #111114 !important;
        }
        img, video, picture, svg, canvas, iframe, [style*="background-image"] {
            filter: invert(1) hue-rotate(180deg) !important;
        }
    """.trimIndent()

    fun buildPageZoomCss(zoomPercent: Int): String {
        val clamped = zoomPercent.coerceIn(50, 200)
        if (clamped == 100) return ""
        val factor = String.format(java.util.Locale.US, "%.2f", clamped / 100f)
        return "html, body { zoom: $factor !important; }"
    }

    private val TRACKER_DOMAINS = setOf(
        "doubleclick.net",
        "google-analytics.com",
        "googletagmanager.com",
        "googlesyndication.com",
        "googleadservices.com",
        "adservice.google.com",
        "adservice.google.",
        "pagead2.googlesyndication.com",
        "tpc.googlesyndication.com",
        "ade.googlesyndication.com",
        "ads.youtube.com",
        "youtube.com/api/stats/ads",
        "youtube.com/pagead/",
        "youtube.com/ptracking",
        "s0.2mdn.net",
        "2mdn.net",
        "ima3vpaid",
        "imasdk.googleapis.com",
        "connect.facebook.net",
        "facebook.com/tr",
        "pixel.facebook.com",
        "an.facebook.com",
        "analytics.tiktok.com",
        "ads.tiktok.com",
        "ads-twitter.com",
        "static.ads-twitter.com",
        "ads-api.twitter.com",
        "amazon-adsystem.com",
        "aax.amazon-adsystem.com",
        "c.amazon-adsystem.com",
        "scorecardresearch.com",
        "quantserve.com",
        "outbrain.com",
        "widgets.outbrain.com",
        "taboola.com",
        "trc.taboola.com",
        "cdn.taboola.com",
        "criteo.com",
        "criteo.net",
        "adnxs.com",
        "ib.adnxs.com",
        "rubiconproject.com",
        "fastlane.rubiconproject.com",
        "pubmatic.com",
        "ads.pubmatic.com",
        "openx.net",
        "casalemedia.com",
        "indexww.com",
        "smartadserver.com",
        "advertising.com",
        "adform.net",
        "serving-sys.com",
        "moatads.com",
        "adsafeprotected.com",
        "doubleverify.com",
        "teads.tv",
        "sharethrough.com",
        "triplelift.com",
        "33across.com",
        "sovrn.com",
        "lijit.com",
        "bidswitch.net",
        "RichAudience.com".lowercase(),
        "medianet.com",
        "media.net",
        "contextual.media.net",
        "revcontent.com",
        "mgid.com",
        "adblade.com",
        "propellerads.com",
        "popads.net",
        "popcash.net",
        "onclickads.net",
        "exoclick.com",
        "Syndication.exoclick.com".lowercase(),
        "juicyads.com",
        "trafficjunky.net",
        "adroll.com",
        "zemanta.com",
        " nativo.com".trim(),
        "yieldmo.com",
        "gumgum.com",
        "kargo.com",
        "undertone.com",
        "adcolony.com",
        "unityads.unity3d.com",
        "applovin.com",
        "vungle.com",
        "chartboost.com",
        "inmobi.com",
        "smaato.net",
        "mopub.com",
        "ironsrc.com",
        "hotjar.com",
        "mouseflow.com",
        "fullstory.com",
        "mixpanel.com",
        "segment.io",
        "segment.com",
        "amplitude.com",
        "newrelic.com",
        "nr-data.net",
        "clarity.ms",
        "bat.bing.com",
        "ads.linkedin.com",
        "px.ads.linkedin.com",
        "ct.pinterest.com",
        "ads.pinterest.com",
        "sc-static.net/scevent",
        "tr.snapchat.com",
        "ads.yahoo.com",
        "gemini.yahoo.com",
        "yandex.ru/metrika",
        "mc.yandex.ru",
        "an.yandex.ru",
        "braze.com",
        "appsflyer.com",
        "adjust.com",
        "branch.io",
        "cleverpush.com",
        "onesignal.com"
    )

    private val AD_URL_PATTERNS = listOf(
        "/pagead/",
        "/ads/ga-audiences",
        "/adview?",
        "/adserver",
        "/adiframe",
        "/adscript",
        "/ads.js",
        "/ad.js",
        "/adsbygoogle",
        "/show_ads.js",
        "/gpt.js",
        "/pubads_impl",
        "/prebid",
        "/api/stats/ads",
        "&ad_type=",
        "?ad_type=",
        "&adformat=",
        "/get_midroll_",
        "/adservice",
        "/adsystem",
        "partner.googleadservices.com",
        "securepubads.g.doubleclick.net",
        "googleads.g.doubleclick.net",
        "safeframe.googlesyndication.com"
    )

    private val TRACKING_QUERY_PARAMS = setOf(
        "utm_source",
        "utm_medium",
        "utm_campaign",
        "utm_term",
        "utm_content",
        "utm_id",
        "fbclid",
        "gclid",
        "dclid",
        "msclkid",
        "twclid",
        "igshid",
        "mc_cid",
        "mc_eid",
        "_ga",
        "_gl",
        "yclid",
        "vero_id",
        "oly_enc_id",
        "oly_anon_id",
        "rb_clickid",
        "s_kwcid"
    )

    data class SanitizedUrlResult(
        val finalUrl: String,
        val strippedParamsCount: Int,
        val upgradedToHttps: Boolean
    )

    fun resolveSearchEngineLabel(
        engineId: String,
        customEngines: List<CustomSearchEngineEntity>
    ): String {
        SearchEngine.entries.find { it.id.equals(engineId, ignoreCase = true) || it.name.equals(engineId, ignoreCase = true) }
            ?.let { return it.label }
        customEngines.find { it.id == engineId }?.let { return it.name }
        return SearchEngine.DUCKDUCKGO.label
    }

    private fun resolveSearchTemplate(
        engineId: String,
        customEngines: List<CustomSearchEngineEntity>
    ): String {
        SearchEngine.entries.find { it.id.equals(engineId, ignoreCase = true) || it.name.equals(engineId, ignoreCase = true) }
            ?.let { return it.searchUrlTemplate }
        customEngines.find { it.id == engineId }?.let { return it.searchUrlTemplate }
        return SearchEngine.DUCKDUCKGO.searchUrlTemplate
    }

    fun resolveInputToUrl(
        rawInput: String,
        privacyConfig: PrivacyConfig,
        isPrivateContext: Boolean = false,
        customEngines: List<CustomSearchEngineEntity> = emptyList(),
        fakeSearchTrigger: String = "? : who is the main character",
        overrideSearchEngineId: String? = null
    ): SanitizedUrlResult {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty() || trimmed.equals("zen://home", ignoreCase = true)) {
            return SanitizedUrlResult("zen://home", 0, false)
        }
        if (trimmed.startsWith("zen://", ignoreCase = true)) {
            return SanitizedUrlResult(trimmed.lowercase(), 0, false)
        }

        // Fake Google Search Trigger Check (Custom trigger or default "? : who is the main character")
        val cleanTrigger = fakeSearchTrigger.trim()
        val matchesCustomTrigger = cleanTrigger.isNotBlank() && trimmed.equals(cleanTrigger, ignoreCase = true)
        val isMainCharacterSearch = matchesCustomTrigger ||
            (trimmed.startsWith("?") && trimmed.contains("main character", ignoreCase = true))
        if (isMainCharacterSearch) {
            return SanitizedUrlResult("zen://search?q=" + Uri.encode(trimmed), 0, false)
        }

        val isLikelyUrl = !trimmed.contains(" ") && (
            trimmed.startsWith("http://", ignoreCase = true) ||
                trimmed.startsWith("https://", ignoreCase = true) ||
                trimmed.contains(".")
            )

        val candidateUrl = if (isLikelyUrl) {
            if (trimmed.startsWith("http://", ignoreCase = true) ||
                trimmed.startsWith("https://", ignoreCase = true)
            ) {
                trimmed
            } else {
                "https://$trimmed"
            }
        } else {
            val encoded = Uri.encode(trimmed)
            val activeEngineId = overrideSearchEngineId?.takeIf { it.isNotBlank() } ?: if (isPrivateContext) {
                privacyConfig.privateSearchEngineId
            } else {
                privacyConfig.normalSearchEngineId
            }
            val template = resolveSearchTemplate(activeEngineId, customEngines)
            if (template.contains("%s")) {
                template.replace("%s", encoded)
            } else {
                "$template$encoded"
            }
        }

        return sanitizeUrl(candidateUrl, privacyConfig)
    }

    fun sanitizeUrl(
        url: String,
        privacyConfig: PrivacyConfig
    ): SanitizedUrlResult {
        if (url.startsWith("zen://")) {
            return SanitizedUrlResult(url, 0, false)
        }

        var workingUrl = url
        var upgradedHttps = false

        if (privacyConfig.httpsEverywhere && workingUrl.startsWith("http://", ignoreCase = true)) {
            val host = runCatching { Uri.parse(workingUrl).host ?: "" }.getOrDefault("")
            if (host != "localhost" && !host.startsWith("127.") && !host.startsWith("192.168.")) {
                workingUrl = "https://" + workingUrl.substring(7)
                upgradedHttps = true
            }
        }

        if (!privacyConfig.stripTrackingParams) {
            return SanitizedUrlResult(workingUrl, 0, upgradedHttps)
        }

        return try {
            val uri = Uri.parse(workingUrl)
            val queryNames = uri.queryParameterNames
            if (queryNames.isEmpty()) {
                SanitizedUrlResult(workingUrl, 0, upgradedHttps)
            } else {
                var strippedCount = 0
                val builder = uri.buildUpon().clearQuery()
                for (name in queryNames) {
                    if (TRACKING_QUERY_PARAMS.contains(name.lowercase())) {
                        strippedCount++
                    } else {
                        for (value in uri.getQueryParameters(name)) {
                            builder.appendQueryParameter(name, value)
                        }
                    }
                }
                SanitizedUrlResult(builder.build().toString(), strippedCount, upgradedHttps)
            }
        } catch (_: Exception) {
            SanitizedUrlResult(workingUrl, 0, upgradedHttps)
        }
    }

    fun matchTrackerRequest(requestUrl: String): BlockedTrackerEvent? {
        // Fast path: ~46k-domain EasyList/EasyPrivacy/uBO list (hash lookup, no substring scans)
        val reqHost = try { Uri.parse(requestUrl).host } catch (_: Exception) { null }
        if (ZenAdBlockList.isBlockedHost(reqHost)) {
            return BlockedTrackerEvent(domain = reqHost ?: "ad-server", category = "Ad Network")
        }
        val lower = requestUrl.lowercase()
        for (tracker in TRACKER_DOMAINS) {
            val cleanTracker = tracker.trim()
            if (lower.contains(cleanTracker)) {
                val category = when {
                    cleanTracker.contains("ads") || cleanTracker.contains("doubleclick") ||
                        cleanTracker.contains("syndication") || cleanTracker.contains("criteo") ||
                        cleanTracker.contains("taboola") || cleanTracker.contains("outbrain") ||
                        cleanTracker.contains("adnxs") || cleanTracker.contains("rubicon") ||
                        cleanTracker.contains("pubmatic") || cleanTracker.contains("openx") ||
                        cleanTracker.contains("popads") || cleanTracker.contains("exoclick") ||
                        cleanTracker.contains("pagead") -> "Ad Network"
                    cleanTracker.contains("facebook") || cleanTracker.contains("tiktok") ||
                        cleanTracker.contains("twitter") || cleanTracker.contains("linkedin") ||
                        cleanTracker.contains("pinterest") || cleanTracker.contains("snapchat") -> "Social Pixel"
                    cleanTracker.contains("hotjar") || cleanTracker.contains("fullstory") ||
                        cleanTracker.contains("clarity") || cleanTracker.contains("mouseflow") -> "Session Replay"
                    else -> "Analytics Tracker"
                }
                return BlockedTrackerEvent(domain = cleanTracker, category = category)
            }
        }
        for (pattern in AD_URL_PATTERNS) {
            if (lower.contains(pattern)) {
                val host = extractHostDisplay(requestUrl).ifBlank { "ad-server" }
                return BlockedTrackerEvent(domain = host, category = "Ad Network")
            }
        }
        return null
    }

    fun isAdOrTrackerUrl(requestUrl: String): Boolean {
        if (matchTrackerRequest(requestUrl) != null) return true
        val lower = requestUrl.lowercase()
        return lower.contains("doubleclick") ||
            lower.contains("googlesyndication") ||
            lower.contains("googleadservices") ||
            lower.contains("adservice.google") ||
            lower.contains("/pagead/") ||
            lower.contains("adnxs") ||
            lower.contains("rubiconproject") ||
            lower.contains("criteo") ||
            lower.contains("taboola") ||
            lower.contains("outbrain") ||
            lower.contains("pubmatic") ||
            lower.contains("openx.net") ||
            lower.contains("smartadserver") ||
            lower.contains("advertising.com") ||
            lower.contains("adform.net") ||
            lower.contains("serving-sys") ||
            lower.contains("moatads") ||
            lower.contains("doubleverify") ||
            lower.contains("scorecardresearch") ||
            lower.contains("quantserve") ||
            lower.contains("popads") ||
            lower.contains("popcash") ||
            lower.contains("propellerads") ||
            lower.contains("exoclick") ||
            lower.contains("juicyads") ||
            lower.contains("trafficjunky") ||
            lower.contains("amazon-adsystem") ||
            lower.contains("adcolony") ||
            lower.contains("applovin") ||
            lower.contains("vungle") ||
            lower.contains("chartboost") ||
            lower.contains("inmobi") ||
            lower.contains("unityads") ||
            lower.contains("ironsource") ||
            lower.contains("adservice") ||
            lower.contains("adsystem") ||
            lower.contains("/show_ads.js") ||
            lower.contains("/adsbygoogle") ||
            lower.contains("/gpt.js") ||
            lower.contains("&adformat=") ||
            lower.contains("youtube.com/api/stats/ads") ||
            lower.contains("youtube.com/pagead")
    }

    /**
     * @param userInitiated true when the navigation came from a real tap. Keyword heuristics are only
     * applied to navigations the page started by itself (popunders / auto redirects); a user tap
     * is only blocked when it points at a known ad domain. This stops OAuth `/redirect` URLs and
     * ordinary links containing words like "stake" from being blocked.
     */
    fun isAdOrPopupRedirect(url: String, userInitiated: Boolean = false): Boolean {
        if (url.isBlank() || url == "about:blank" || url.startsWith("zen://")) return false
        val uri = try { Uri.parse(url) } catch (_: Exception) { null }
        val host = uri?.host?.lowercase() ?: ""
        if (ZenAdBlockList.isBlockedHost(host)) return true
        if (isAdOrTrackerUrl(url)) return true
        if (userInitiated) return false
        val lower = url.lowercase()
        val popupKeywords = listOf(
            "popads", "popcash", "propellerads", "propellerclick", "onclickads", "exoclick",
            "exosrv", "realsrv", "juicyads", "trafficjunky", "adsterra", "highperformanceformat",
            "ad-click", "clickad", "adclick", "redirect-ad", "adserver", "popunder", "adgate",
            "monetag", "hilltopads", "a-ads", "a360", "bet365", "1xbet", "stake.com", "casino",
            "spin2win", "sweepstakes", "betting", "ad-maven", "clck.ru", "adpushup", "adextent",
            "adcash", "admob", "leadbolt", "adblade", "bidvertiser", "revcontent", "mgid",
            "zergnet", "content.ad", "smartfeed", "taboola", "outbrain", "aniview", "connatix"
        )
        return popupKeywords.any { lower.contains(it) } || isLikelyPopupRedirectQuery(lower)
    }

    fun isLikelyPopupRedirectQuery(url: String): Boolean {
        val lower = url.lowercase()
        return lower.contains("zoneid=") ||
            lower.contains("bannerid=") ||
            lower.contains("clickid=") ||
            lower.contains("click_id=") ||
            lower.contains("popunder=") ||
            lower.contains("aff_id=") ||
            (lower.contains("subid=") && lower.contains("redirect"))
    }

    fun buildDesktopModeSpoofScript(isDesktop: Boolean): String {
        if (!isDesktop) return ""
        return """
        (function() {
            try {
                // Emulate desktop Navigator properties
                var desktopUa = 'Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36';
                try {
                    Object.defineProperty(navigator, 'userAgent', { get: function() { return desktopUa; }, configurable: true });
                    Object.defineProperty(navigator, 'appVersion', { get: function() { return '5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36'; }, configurable: true });
                    Object.defineProperty(navigator, 'platform', { get: function() { return 'Linux x86_64'; }, configurable: true });
                    Object.defineProperty(navigator, 'vendor', { get: function() { return 'Google Inc.'; }, configurable: true });
                    Object.defineProperty(navigator, 'maxTouchPoints', { get: function() { return 1; }, configurable: true });
                } catch(e) {}

                // Emulate Client Hints navigator.userAgentData (mobile: false is critical for Google, YouTube, Reddit, Twitter, etc.)
                try {
                    var uaDataObj = {
                        brands: [
                            { brand: 'Google Chrome', version: '131' },
                            { brand: 'Chromium', version: '131' },
                            { brand: 'Not_A Brand', version: '24' }
                        ],
                        mobile: false,
                        platform: 'Linux',
                        getHighEntropyValues: function() {
                            return Promise.resolve({
                                architecture: 'x86',
                                bitness: '64',
                                brands: [
                                    { brand: 'Google Chrome', version: '131' },
                                    { brand: 'Chromium', version: '131' },
                                    { brand: 'Not_A Brand', version: '24' }
                                ],
                                mobile: false,
                                model: '',
                                platform: 'Linux',
                                platformVersion: '6.5.0',
                                uaFullVersion: '131.0.6778.85'
                            });
                        },
                        toJSON: function() {
                            return {
                                brands: this.brands,
                                mobile: false,
                                platform: 'Linux'
                            };
                        }
                    };
                    Object.defineProperty(navigator, 'userAgentData', {
                        get: function() { return uaDataObj; },
                        configurable: true
                    });
                } catch(e) {}

                // Emulate desktop screen metrics (1920x1080)
                try {
                    Object.defineProperty(screen, 'width', { get: function() { return 1920; }, configurable: true });
                    Object.defineProperty(screen, 'availWidth', { get: function() { return 1920; }, configurable: true });
                    Object.defineProperty(screen, 'height', { get: function() { return 1080; }, configurable: true });
                    Object.defineProperty(screen, 'availHeight', { get: function() { return 1040; }, configurable: true });
                } catch(e) {}

                // Override mobile meta viewport tags so responsive sites don't shrink into mobile layout
                function applyDesktopViewport() {
                    try {
                        var metas = document.querySelectorAll('meta[name="viewport"]');
                        if (metas && metas.length > 0) {
                            for (var i = 0; i < metas.length; i++) {
                                metas[i].setAttribute('content', 'width=1280, initial-scale=0.35, minimum-scale=0.25, maximum-scale=5.0, user-scalable=yes');
                            }
                        } else if (document.head) {
                            var m = document.createElement('meta');
                            m.name = 'viewport';
                            m.content = 'width=1280, initial-scale=0.35, minimum-scale=0.25, maximum-scale=5.0, user-scalable=yes';
                            document.head.appendChild(m);
                        }
                    } catch(e) {}
                }
                if (document.readyState === 'loading') {
                    document.addEventListener('DOMContentLoaded', applyDesktopViewport);
                } else {
                    applyDesktopViewport();
                }
            } catch(e) {}
        })();
        """.trimIndent()
    }

    fun buildFingerprintProtectionScript(
        fingerprintProtection: Boolean,
        readerModeActive: Boolean,
        customCssPayload: String,
        customJsPayload: String = "",
        readingTheme: ReadingTheme = ReadingTheme.DARK,
        readingFontSizeSp: Int = 19,
        readingFont: ReadingFont = ReadingFont.SERIF,
        forceDarkWebpages: Boolean = false,
        pageZoomPercent: Int = 100
    ): String {
        val sb = StringBuilder()
        sb.append("(function() { try {")
        sb.append(
            """
            if (!window.__zenPopupInterceptorReady) {
                window.__zenPopupInterceptorReady = true;
                var dummyWin = { focus: function(){}, blur: function(){}, close: function(){}, postMessage: function(){}, closed: true };
                window.open = function(url, target, features) {
                    return dummyWin;
                };
                window.showModalDialog = function() { return null; };
                document.addEventListener('click', function(e) {
                    var el = e.target;
                    while (el && el !== document.body) {
                        if (el.tagName === 'A') {
                            var targetAttr = el.getAttribute('target');
                            var hrefAttr = (el.getAttribute('href') || '').toLowerCase();
                            var isPop = ['pop', 'ad', 'bet', 'casino', 'spin', 'click', 'redirect', 'outbrain', 'taboola', 'mgid', 'exoclick', 'juicy', 'propeller', 'traffic', 'onclick', 'monetag', 'adsterra', 'adgate'].some(function(k) { return hrefAttr.indexOf(k) !== -1; });
                            if (targetAttr === '_blank' && isPop) {
                                e.preventDefault();
                                e.stopPropagation();
                                return false;
                            }
                        }
                        el = el.parentElement;
                    }
                }, true);
            }
            """.trimIndent()
        )
        if (fingerprintProtection) {
            sb.append(
                """
                Object.defineProperty(navigator, 'globalPrivacyControl', { value: true, configurable: false });
                Object.defineProperty(navigator, 'doNotTrack', { value: '1', configurable: false });
                Object.defineProperty(navigator, 'hardwareConcurrency', { value: 4, configurable: false });
                Object.defineProperty(navigator, 'deviceMemory', { value: 8, configurable: false });
                """.trimIndent()
            )
        }

        // Firefox WebExtension (`browser.*`, `chrome.*`) & Greasemonkey (`GM_*`) Runtime Polyfill
        sb.append(
            """
            if (!window.__zenWebExtApiReady) {
                window.__zenWebExtApiReady = true;
                var zenStorageArea = {
                    get: function(keys, cb) {
                        return new Promise(function(resolve) {
                            var out = {};
                            try {
                                if (typeof keys === 'string') {
                                    var v = localStorage.getItem('__zen_ext_' + keys);
                                    if (v !== null) out[keys] = JSON.parse(v);
                                } else if (Array.isArray(keys)) {
                                    keys.forEach(function(k) {
                                        var v = localStorage.getItem('__zen_ext_' + k);
                                        if (v !== null) out[k] = JSON.parse(v);
                                    });
                                } else if (keys && typeof keys === 'object') {
                                    Object.keys(keys).forEach(function(k) {
                                        var v = localStorage.getItem('__zen_ext_' + k);
                                        out[k] = v !== null ? JSON.parse(v) : keys[k];
                                    });
                                }
                            } catch(e) {}
                            if (typeof cb === 'function') cb(out);
                            resolve(out);
                        });
                    },
                    set: function(items, cb) {
                        return new Promise(function(resolve) {
                            try {
                                if (items && typeof items === 'object') {
                                    Object.keys(items).forEach(function(k) {
                                        localStorage.setItem('__zen_ext_' + k, JSON.stringify(items[k]));
                                    });
                                }
                            } catch(e) {}
                            if (typeof cb === 'function') cb();
                            resolve();
                        });
                    },
                    remove: function(keys, cb) {
                        return new Promise(function(resolve) {
                            try {
                                var arr = Array.isArray(keys) ? keys : [keys];
                                arr.forEach(function(k) { localStorage.removeItem('__zen_ext_' + k); });
                            } catch(e) {}
                            if (typeof cb === 'function') cb();
                            resolve();
                        });
                    }
                };
                var zenBrowserPolyfill = {
                    runtime: {
                        id: 'zen-mobile-webextension@zen.browser',
                        getManifest: function() { return { name: 'Zen Firefox Extension Engine', manifest_version: 3, version: '1.0' }; },
                        getURL: function(path) { return path || ''; },
                        sendMessage: function(msg, cb) {
                            if (typeof cb === 'function') cb({ ok: true });
                            return Promise.resolve({ ok: true });
                        },
                        onMessage: { addListener: function() {}, removeListener: function() {} }
                    },
                    storage: {
                        local: zenStorageArea,
                        sync: zenStorageArea
                    },
                    tabs: {
                        query: function(q, cb) {
                            var res = [{ id: 1, active: true, url: location.href, title: document.title }];
                            if (typeof cb === 'function') cb(res);
                            return Promise.resolve(res);
                        }
                    }
                };
                if (typeof window.browser === 'undefined') { window.browser = zenBrowserPolyfill; }
                if (typeof window.chrome === 'undefined' || !window.chrome.storage) { window.chrome = zenBrowserPolyfill; }
                window.GM_addStyle = function(cssText) {
                    try {
                        var s = document.createElement('style');
                        s.textContent = cssText;
                        (document.head || document.documentElement).appendChild(s);
                        return s;
                    } catch(e) { return null; }
                };
                window.GM_setValue = function(k, v) { try { localStorage.setItem('__zen_gm_' + k, JSON.stringify(v)); } catch(e) {} };
                window.GM_getValue = function(k, defVal) {
                    try {
                        var raw = localStorage.getItem('__zen_gm_' + k);
                        return raw !== null ? JSON.parse(raw) : defVal;
                    } catch(e) { return defVal; }
                };
            }
            """.trimIndent()
        )

        val combinedCss = buildString {
            if (customCssPayload.isNotBlank()) {
                append(customCssPayload)
                append(" ")
            }
            // Universal Cosmetic Ad Removal CSS
            append(
                """
                .ad-slot, .ad-container, .ad-box, .ad-wrapper, .ad-unit, .ad-banner,
                .adsbygoogle, ins.adsbygoogle, .google-auto-placed, [data-ad], [data-ad-client],
                [data-ad-slot], [data-adunit], [data-ad-spec],
                iframe[src*="ad"], iframe[src*="doubleclick"], iframe[src*="amazon-adsystem"],
                iframe[src*="googlesyndication"],
                .outbrain_widget, .taboola-container, .trc_related_container, .mgid-widget, .revcontent-widget,
                ytm-promoted-sparkles-web-renderer, ytd-promoted-sparkles-web-renderer, ytd-display-ad-renderer,
                ytd-statement-banner-renderer, ytd-banner-promo-renderer, .video-ads, .ytp-ad-module,
                .ytp-ad-overlay-container, .ytp-ad-message-container, div[id^="google_ads_iframe"],
                div[id^="dfp-ad"] {
                    display: none !important;
                    visibility: hidden !important;
                    opacity: 0 !important;
                    pointer-events: none !important;
                    height: 0 !important;
                    max-height: 0 !important;
                    width: 0 !important;
                    min-height: 0 !important;
                    margin: 0 !important;
                    padding: 0 !important;
                }
                """.trimIndent()
            )
            if (forceDarkWebpages && !readerModeActive) {
                append(" ")
                append(buildForceDarkCss())
            }
            if (pageZoomPercent != 100) {
                append(" ")
                append(buildPageZoomCss(pageZoomPercent))
            }
            if (readerModeActive) {
                append(" ")
                append(buildReaderModeCss(readingTheme, readingFontSizeSp, readingFont))
            }
        }

        if (combinedCss.isNotBlank()) {
            val jsonCss = org.json.JSONObject.quote(combinedCss)
            sb.append(
                """
                function __zenApplyCss() {
                    var parent = document.head || document.documentElement || document.body;
                    if (!parent) return;
                    var existing = document.getElementById('zen-browser-injected-style');
                    if (!existing) {
                        var style = document.createElement('style');
                        style.id = 'zen-browser-injected-style';
                        style.textContent = $jsonCss;
                        parent.appendChild(style);
                    } else {
                        existing.textContent = $jsonCss;
                    }
                }
                __zenApplyCss();
                if (document.readyState === 'loading') {
                    document.addEventListener('DOMContentLoaded', __zenApplyCss);
                }

                // Automatic Video Ad Skipper & Popup Dismissal Script
                try {
                    function __zenSkipVideoAds() {
                        var skipButtons = document.querySelectorAll('.ytp-ad-skip-button, .ytp-ad-skip-button-modern, .ytp-skip-ad-button, .videoAdUiSkipButton, .ytp-ad-overlay-close-button');
                        skipButtons.forEach(function(btn) { if (btn && typeof btn.click === 'function') btn.click(); });
                        
                        var video = document.querySelector('video');
                        var adShowing = document.querySelector('.ad-showing, .ytp-ad-player-overlay, .ytp-ad-image-overlay');
                        if (video && adShowing) {
                            video.currentTime = (video.duration || 999) - 0.1;
                            video.playbackRate = 16.0;
                            video.muted = true;
                        }
                    }
                    __zenSkipVideoAds();
                    if (!window.__zenAdSkipInterval) {
                        window.__zenAdSkipInterval = setInterval(__zenSkipVideoAds, 300);
                    }
                } catch(e) {}
                """.trimIndent()
            )
        } else {
            sb.append(
                """
                var existing = document.getElementById('zen-browser-injected-style');
                if (existing) { existing.remove(); }
                """.trimIndent()
            )
        }

        if (customJsPayload.isNotBlank()) {
            sb.append(" try { ")
            sb.append(customJsPayload)
            sb.append(" } catch(extErr) {} ")
        }

        sb.append("} catch(e) {} })();")
        return sb.toString()
    }

    fun extractHostDisplay(url: String): String {
        if (url.startsWith("zen://search")) return "Google Search"
        if (url.startsWith("zen://404") || url.startsWith("zen://error")) return "404 — No Internet"
        if (url.startsWith("zen://")) return "New Tab"
        return try {
            val host = Uri.parse(url).host ?: return url
            host.removePrefix("www.")
        } catch (_: Exception) {
            url
        }
    }

    /**
     * Desktop WebExtensions Compatibility Runtime Shim:
     * Provides polyfills for standard Firefox/Chrome WebExtensions APIs:
     * - window.browser and window.chrome
     * - browser.runtime (id, getURL, getManifest, sendMessage, onMessage)
     * - browser.storage.local / browser.storage.sync (get, set, remove, clear)
     * - browser.tabs (query, sendMessage)
     * - browser.i18n (getMessage, getUILanguage)
     * - Userscript desktop APIs (GM_addStyle, GM_getValue, GM_setValue, GM_deleteValue, GM_listValues, unsafeWindow)
     * - AMO (addons.mozilla.org) compatibility: unlocks desktop install buttons
     */
    fun buildDesktopWebExtensionShimScript(): String {
        return """
        (function() {
            try {
                if (window.__zenDesktopWebExtensionsInitialized) return;
                window.__zenDesktopWebExtensionsInitialized = true;
                
                var storageStore = {};
                try {
                    var saved = localStorage.getItem('__zen_ext_storage');
                    if (saved) storageStore = JSON.parse(saved);
                } catch(e) {}
                
                var saveStorage = function() {
                    try {
                        localStorage.setItem('__zen_ext_storage', JSON.stringify(storageStore));
                    } catch(e) {}
                };
                
                var listeners = [];
                var storageListeners = [];
                var notifyStorageChanged = function(changes, areaName) {
                    if (!changes || Object.keys(changes).length === 0) return;
                    storageListeners.forEach(function(fn) {
                        try { fn(changes, areaName || 'local'); } catch(e) {}
                    });
                };
                var cloneValues = function(keys) {
                    var res = {};
                    if (typeof keys === 'string') {
                        if (storageStore[keys] !== undefined) res[keys] = storageStore[keys];
                    } else if (Array.isArray(keys)) {
                        keys.forEach(function(k) {
                            if (storageStore[k] !== undefined) res[k] = storageStore[k];
                        });
                    } else if (keys && typeof keys === 'object') {
                        Object.keys(keys).forEach(function(k) {
                            res[k] = storageStore[k] !== undefined ? storageStore[k] : keys[k];
                        });
                    } else {
                        res = Object.assign({}, storageStore);
                    }
                    return res;
                };
                var localArea = {
                    get: function(keys, cb) {
                        var res = cloneValues(keys);
                        if (typeof cb === 'function') setTimeout(function(){ cb(res); }, 0);
                        return Promise.resolve(res);
                    },
                    set: function(obj, cb) {
                        var changes = {};
                        if (obj && typeof obj === 'object') {
                            Object.keys(obj).forEach(function(k) {
                                changes[k] = { oldValue: storageStore[k], newValue: obj[k] };
                                storageStore[k] = obj[k];
                            });
                            saveStorage();
                            notifyStorageChanged(changes, 'local');
                        }
                        if (typeof cb === 'function') setTimeout(cb, 0);
                        return Promise.resolve();
                    },
                    remove: function(keys, cb) {
                        var arr = typeof keys === 'string' ? [keys] : (Array.isArray(keys) ? keys : []);
                        var changes = {};
                        arr.forEach(function(k) {
                            if (storageStore[k] !== undefined) {
                                changes[k] = { oldValue: storageStore[k] };
                                delete storageStore[k];
                            }
                        });
                        saveStorage();
                        notifyStorageChanged(changes, 'local');
                        if (typeof cb === 'function') setTimeout(cb, 0);
                        return Promise.resolve();
                    },
                    clear: function(cb) {
                        var changes = {};
                        Object.keys(storageStore).forEach(function(k) {
                            changes[k] = { oldValue: storageStore[k] };
                        });
                        storageStore = {};
                        saveStorage();
                        notifyStorageChanged(changes, 'local');
                        if (typeof cb === 'function') setTimeout(cb, 0);
                        return Promise.resolve();
                    }
                };
                var browserPolyfill = {
                    runtime: {
                        id: 'zen-mobile-webextensions-runtime',
                        lastError: null,
                        getURL: function(path) { return 'zen-extension://' + String(path || '').replace(/^\/+/, ''); },
                        getManifest: function() {
                            return {
                                manifest_version: 3,
                                name: 'Zen Mobile & Desktop Extensions Engine',
                                version: '2.1.0',
                                permissions: ['storage', 'tabs', 'activeTab', 'webRequest', 'webNavigation', 'cookies']
                            };
                        },
                        getPlatformInfo: function(cb) {
                            var info = { os: 'android', arch: 'arm' };
                            if (typeof cb === 'function') setTimeout(function(){ cb(info); }, 0);
                            return Promise.resolve(info);
                        },
                        getBrowserInfo: function(cb) {
                            var info = { name: 'Zen', vendor: 'Mozilla', version: '130.0', buildID: '20240829' };
                            if (typeof cb === 'function') setTimeout(function(){ cb(info); }, 0);
                            return Promise.resolve(info);
                        },
                        sendMessage: function(msg, cb) {
                            if (typeof cb === 'function') {
                                setTimeout(function() { cb({ success: true, timestamp: Date.now() }); }, 0);
                            }
                            return Promise.resolve({ success: true, timestamp: Date.now() });
                        },
                        onMessage: {
                            addListener: function(fn) { if (typeof fn === 'function' && listeners.indexOf(fn) < 0) listeners.push(fn); },
                            removeListener: function(fn) {
                                var idx = listeners.indexOf(fn);
                                if (idx >= 0) listeners.splice(idx, 1);
                            },
                            hasListener: function(fn) { return listeners.indexOf(fn) >= 0; }
                        }
                    },
                    storage: {
                        local: localArea,
                        sync: localArea,
                        session: localArea,
                        onChanged: {
                            addListener: function(fn) { if (typeof fn === 'function' && storageListeners.indexOf(fn) < 0) storageListeners.push(fn); },
                            removeListener: function(fn) {
                                var idx = storageListeners.indexOf(fn);
                                if (idx >= 0) storageListeners.splice(idx, 1);
                            },
                            hasListener: function(fn) { return storageListeners.indexOf(fn) >= 0; }
                        }
                    },
                    tabs: {
                        query: function(info, cb) {
                            var tabInfo = [{
                                id: 1,
                                active: true,
                                currentWindow: true,
                                url: window.location.href,
                                title: document.title,
                                status: 'complete'
                            }];
                            if (typeof cb === 'function') setTimeout(function(){ cb(tabInfo); }, 0);
                            return Promise.resolve(tabInfo);
                        },
                        create: function(props, cb) {
                            var u = props && props.url ? String(props.url) : '';
                            try {
                                if (u && typeof browser !== 'undefined' && browser.runtime && browser.runtime.sendNativeMessage) {
                                    browser.runtime.sendNativeMessage('zenPageUx', { type: 'openTabFromExtension', url: u }).catch(function(){});
                                } else if (u) {
                                    window.open(u, '_blank');
                                }
                            } catch(e) {}
                            var created = { id: Date.now(), url: u, active: !(props && props.active === false) };
                            if (typeof cb === 'function') setTimeout(function(){ cb(created); }, 0);
                            return Promise.resolve(created);
                        },
                        sendMessage: function(tabId, message, cb) {
                            listeners.forEach(function(l) {
                                try { l(message, { id: 'zen-tab' }, function(){}); } catch(e) {}
                            });
                            if (typeof cb === 'function') setTimeout(function(){ cb({ ok: true }); }, 0);
                            return Promise.resolve({ ok: true });
                        }
                    },
                    i18n: {
                        getMessage: function(name, subs) {
                            var dict = window.__zenExtLocales || {};
                            var val = dict[name];
                            if (val === undefined && name) {
                                val = dict[String(name).toLowerCase()];
                            }
                            var text = (val !== undefined && val !== null) ? String(val) : String(name || '');
                            if (Array.isArray(subs)) {
                                subs.forEach(function(s, idx) {
                                    text = text.split('$' + (idx + 1)).join(String(s));
                                });
                            } else if (typeof subs === 'string') {
                                text = text.split('$1').join(subs);
                            }
                            return text;
                        },
                        getUILanguage: function() { return navigator.language || 'en-US'; }
                    }
                };
                browserPolyfill.extension = browserPolyfill.runtime;
                
                if (!window.browser) window.browser = browserPolyfill;
                if (!window.chrome) window.chrome = browserPolyfill;
                
                // Mobile & Desktop Userscripts Engine: Greasemonkey / Tampermonkey / Violentmonkey APIs
                window.unsafeWindow = window;
                window.GM_info = {
                    script: { name: 'Zen Userscript', version: '1.0' },
                    scriptHandler: 'Zen Extensions Engine',
                    version: '2.1.0'
                };
                window.GM_addStyle = function(css) {
                    var s = document.createElement('style');
                    s.textContent = css;
                    (document.head || document.documentElement || document.body).appendChild(s);
                    return s;
                };
                window.GM_getValue = function(key, def) {
                    try {
                        var v = localStorage.getItem('__zen_gm_' + key);
                        return v !== null ? JSON.parse(v) : def;
                    } catch(e) { return def; }
                };
                window.GM_setValue = function(key, val) {
                    try { localStorage.setItem('__zen_gm_' + key, JSON.stringify(val)); } catch(e) {}
                };
                window.GM_deleteValue = function(key) {
                    try { localStorage.removeItem('__zen_gm_' + key); } catch(e) {}
                };
                window.GM_listValues = function() {
                    var list = [];
                    for (var i = 0; i < localStorage.length; i++) {
                        var k = localStorage.key(i);
                        if (k && k.indexOf('__zen_gm_') === 0) list.push(k.substring(9));
                    }
                    return list;
                };
                window.GM_openInTab = function(url) {
                    return browserPolyfill.tabs.create({ url: url, active: true });
                };
                window.GM_registerMenuCommand = function() { return 0; };
                window.GM_notification = function() {};
                window.GM_xmlhttpRequest = function(details) {
                    if (!details || !details.url) return;
                    fetch(details.url, {
                        method: details.method || 'GET',
                        headers: details.headers || undefined,
                        body: details.data || undefined
                    }).then(function(resp) {
                        return resp.text().then(function(txt) {
                            if (typeof details.onload === 'function') {
                                details.onload({ status: resp.status, statusText: resp.statusText, responseText: txt, finalUrl: resp.url });
                            }
                        });
                    }).catch(function(err) {
                        if (typeof details.onerror === 'function') details.onerror(err);
                    });
                };
                window.GM = {
                    getValue: function(k, d) { return Promise.resolve(window.GM_getValue(k, d)); },
                    setValue: function(k, v) { window.GM_setValue(k, v); return Promise.resolve(); },
                    deleteValue: function(k) { window.GM_deleteValue(k); return Promise.resolve(); },
                    listValues: function() { return Promise.resolve(window.GM_listValues()); },
                    openInTab: window.GM_openInTab,
                    addStyle: function(css) { return Promise.resolve(window.GM_addStyle(css)); },
                    xmlHttpRequest: window.GM_xmlhttpRequest
                };
            } catch(e) {}
        })();
        """.trimIndent()
    }
}

