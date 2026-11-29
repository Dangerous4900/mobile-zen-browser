package com.example.importer

import android.graphics.drawable.Drawable
import com.example.tabs.ImportedTab

enum class BrowserFamily(val label: String) {
    CHROMIUM("Chromium"),
    GECKO("Firefox / Gecko"),
    OTHER("Browser")
}

enum class ShizukuBridgeStatus(val label: String) {
    NOT_INSTALLED("Shizuku Not Installed"),
    SERVICE_NOT_RUNNING("Shizuku Not Running"),
    PERMISSION_REQUIRED("Shizuku Permission Needed"),
    READY_ADB_SHELL("Shizuku Active (ADB Shell)"),
    READY_ROOT("Shizuku Active (Root)")
}

enum class RootAccessStatus(val label: String) {
    NOT_AVAILABLE("No Root (su) Detected"),
    AVAILABLE_UNGRANTED("Root Detected (Tap to Grant)"),
    DENIED("Root Access Denied"),
    GRANTED("Root Access Active (UID 0)")
}

data class InstalledBrowserApp(
    val packageName: String,
    val appName: String,
    val versionName: String,
    val family: BrowserFamily,
    val icon: Drawable? = null
)

data class ImportedPasswordRecord(
    val domain: String,
    val url: String,
    val username: String,
    val password: String
)

data class ImportedBookmarkRecord(
    val title: String,
    val url: String,
    val folder: String = ""
)

data class ImportedHistoryRecord(
    val title: String,
    val url: String,
    val visitedAt: Long
)

data class BrowserExtractionResult(
    val browserName: String,
    val packageName: String,
    val passwords: List<ImportedPasswordRecord> = emptyList(),
    val bookmarks: List<ImportedBookmarkRecord> = emptyList(),
    val tabs: List<ImportedTab> = emptyList(),
    val history: List<ImportedHistoryRecord> = emptyList(),
    val usedChannel: String = "Local / Export Scan",
    val diagnosticMessage: String? = null,
    val needsPrivilegedOrExportFallback: Boolean = false
) {
    val totalCount: Int
        get() = passwords.size + bookmarks.size + tabs.size + history.size
}
