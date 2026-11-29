package com.example.importer

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build

object ZenBrowserDetector {

    private val KNOWN_CHROMIUM_PACKAGES = setOf(
        "com.android.chrome",
        "com.chrome.beta",
        "com.chrome.dev",
        "com.chrome.canary",
        "com.brave.browser",
        "com.brave.browser_beta",
        "com.brave.browser_nightly",
        "com.microsoft.emmx",
        "com.microsoft.emmx.beta",
        "com.microsoft.emmx.dev",
        "com.microsoft.emmx.canary",
        "com.opera.browser",
        "com.opera.gx",
        "com.opera.mini.native",
        "com.opera.touch",
        "com.vivaldi.browser",
        "com.vivaldi.browser.snapshot",
        "com.sec.android.app.sbrowser",
        "com.sec.android.app.sbrowser.beta",
        "com.kiwibrowser.browser",
        "org.cromite.cromite",
        "org.bromite.bromite",
        "app.vanadium.browser",
        "com.duckduckgo.mobile.android",
        "mark.via.gp",
        "com.ecosia.android"
    )

    private val KNOWN_GECKO_PACKAGES = setOf(
        "org.mozilla.firefox",
        "org.mozilla.firefox_beta",
        "org.mozilla.fenix",
        "org.mozilla.focus",
        "org.mozilla.fennec_fdroid",
        "us.spotco.fennec_dos",
        "io.github.forkmaintainers.iceraven",
        "org.torproject.torbrowser",
        "net.waterfox.android",
        "org.ironfoxoss.ironfox"
    )

    private val PRIORITY_ORDER = listOf(
        "com.android.chrome",
        "org.mozilla.firefox",
        "com.brave.browser",
        "com.microsoft.emmx",
        "com.sec.android.app.sbrowser",
        "com.opera.browser",
        "com.opera.gx",
        "com.vivaldi.browser",
        "com.kiwibrowser.browser",
        "org.cromite.cromite",
        "com.duckduckgo.mobile.android",
        "org.mozilla.fenix",
        "org.mozilla.fennec_fdroid",
        "us.spotco.fennec_dos"
    )

    fun detectFamily(packageName: String): BrowserFamily {
        val pkg = packageName.lowercase()
        return when {
            pkg in KNOWN_GECKO_PACKAGES ||
                pkg.contains("firefox") || pkg.contains("fenix") || pkg.contains("fennec") ||
                pkg.contains("mull") || pkg.contains("iceraven") || pkg.contains("waterfox") -> BrowserFamily.GECKO
            pkg in KNOWN_CHROMIUM_PACKAGES ||
                pkg.contains("chrome") || pkg.contains("brave") || pkg.contains("emmx") ||
                pkg.contains("opera") || pkg.contains("vivaldi") || pkg.contains("sbrowser") ||
                pkg.contains("kiwi") || pkg.contains("cromite") || pkg.contains("bromite") -> BrowserFamily.CHROMIUM
            else -> BrowserFamily.OTHER
        }
    }

    fun getInstalledBrowsers(context: Context): List<InstalledBrowserApp> {
        val pm = context.packageManager
        val discoveredPackages = linkedSetOf<String>()

        val viewIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com")).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
        }
        val flags = PackageManager.MATCH_ALL
        val resolveList = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(viewIntent, PackageManager.ResolveInfoFlags.of(flags.toLong()))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(viewIntent, flags)
        }

        for (ri in resolveList) {
            val pkg = ri.activityInfo?.packageName ?: continue
            if (pkg == context.packageName) continue
            discoveredPackages.add(pkg)
        }

        // Also probe known browser packages explicitly in case any isn't registered for https default intent
        for (known in KNOWN_CHROMIUM_PACKAGES + KNOWN_GECKO_PACKAGES) {
            if (known == context.packageName || known in discoveredPackages) continue
            val exists = runCatching {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(known, 0)
                true
            }.getOrDefault(false)
            if (exists) discoveredPackages.add(known)
        }

        val apps = discoveredPackages.mapNotNull { pkg ->
            runCatching {
                val appInfo = pm.getApplicationInfo(pkg, 0)
                @Suppress("DEPRECATION")
                val pkgInfo = pm.getPackageInfo(pkg, 0)
                val label = pm.getApplicationLabel(appInfo).toString().ifBlank { pkg }
                val version = pkgInfo.versionName ?: ""
                val icon = runCatching { pm.getApplicationIcon(appInfo) }.getOrNull()
                InstalledBrowserApp(
                    packageName = pkg,
                    appName = label,
                    versionName = version,
                    family = detectFamily(pkg),
                    icon = icon
                )
            }.getOrNull()
        }

        return apps.sortedWith(
            compareBy<InstalledBrowserApp> {
                val idx = PRIORITY_ORDER.indexOf(it.packageName)
                if (idx >= 0) idx else Int.MAX_VALUE
            }.thenBy { it.appName.lowercase() }
        )
    }
}
