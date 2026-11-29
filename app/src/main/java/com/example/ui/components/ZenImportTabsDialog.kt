package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Tab
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.WorkspaceEntity
import com.example.importer.BrowserExtractionResult
import com.example.importer.InstalledBrowserApp
import com.example.importer.RootAccessStatus
import com.example.importer.ShizukuBridgeStatus
import com.example.importer.ZenBrowserDataExtractor
import com.example.importer.ZenBrowserDetector
import com.example.importer.ZenRootBridge
import com.example.importer.ZenShizukuBridge
import com.example.tabs.ImportedTab
import com.example.tabs.ZenTabImporter
import kotlinx.coroutines.launch

enum class ImportMode {
    BROWSER_APP,
    FILE,
    PASTE_URLS
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ZenImportTabsDialog(
    workspaces: List<WorkspaceEntity>,
    activeWorkspaceId: String,
    onDismiss: () -> Unit,
    onImportTabs: (tabs: List<ImportedTab>, targetWorkspaceId: String, switchToFirst: Boolean) -> Unit,
    onImportBrowserData: (
        result: BrowserExtractionResult,
        includePasswords: Boolean,
        includeBookmarks: Boolean,
        includeTabs: Boolean,
        includeHistory: Boolean,
        targetWorkspaceId: String
    ) -> Unit = { res, _, _, incTabs, _, wsId ->
        if (incTabs && res.tabs.isNotEmpty()) {
            onImportTabs(res.tabs, wsId, true)
        }
    }
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var mode by remember { mutableStateOf(ImportMode.BROWSER_APP) }
    var selectedWorkspaceId by remember(activeWorkspaceId) { mutableStateOf(activeWorkspaceId) }

    // Installed Browser Apps, Root (su) & Shizuku state
    var browserSearchQuery by remember { mutableStateOf("") }
    var installedBrowsers by remember { mutableStateOf<List<InstalledBrowserApp>>(emptyList()) }
    var selectedBrowser by remember { mutableStateOf<InstalledBrowserApp?>(null) }
    var isExtracting by remember { mutableStateOf(false) }
    var extractionResult by remember { mutableStateOf<BrowserExtractionResult?>(null) }
    var rootStatus by remember { mutableStateOf(ZenRootBridge.getCachedOrQuickStatus()) }
    var shizukuStatus by remember { mutableStateOf(ZenShizukuBridge.getStatus(context)) }
    var showAdbCommands by remember { mutableStateOf(false) }

    // Category selection toggles
    var includePasswords by remember { mutableStateOf(true) }
    var includeBookmarks by remember { mutableStateOf(true) }
    var includeTabs by remember { mutableStateOf(true) }
    var includeHistory by remember { mutableStateOf(true) }

    // Manual Export File & Paste Tabs state
    var rawPastedText by remember { mutableStateOf("") }
    val detectedPastedTabs = remember { mutableStateListOf<ImportedTab>() }
    var fileExtractionResult by remember { mutableStateOf<BrowserExtractionResult?>(null) }
    var selectedFileSummary by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                shizukuStatus = ZenShizukuBridge.getStatus(context)
                rootStatus = ZenRootBridge.getCachedOrQuickStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        installedBrowsers = ZenBrowserDetector.getInstalledBrowsers(context)
        shizukuStatus = ZenShizukuBridge.getStatus(context)
        rootStatus = ZenRootBridge.getCachedOrQuickStatus()
    }

    BackHandler(enabled = selectedBrowser != null) {
        selectedBrowser = null
        extractionResult = null
        showAdbCommands = false
    }

    fun runBrowserExtraction(app: InstalledBrowserApp, preferRoot: Boolean = false) {
        coroutineScope.launch {
            isExtracting = true
            errorMessage = null
            shizukuStatus = ZenShizukuBridge.getStatus(context)
            val res = ZenBrowserDataExtractor.extractFromInstalledBrowser(
                context = context,
                browser = app,
                preferRoot = preferRoot
            )
            rootStatus = ZenRootBridge.getCachedOrQuickStatus()
            extractionResult = res
            includePasswords = res.passwords.isNotEmpty()
            includeBookmarks = res.bookmarks.isNotEmpty()
            includeTabs = res.tabs.isNotEmpty()
            includeHistory = res.history.isNotEmpty()
            if (res.needsPrivilegedOrExportFallback) {
                showAdbCommands = true
            }
            isExtracting = false
        }
    }

    val multiFileForBrowserLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            val targetApp = selectedBrowser
            coroutineScope.launch {
                isExtracting = true
                val extracted = ZenBrowserDataExtractor.extractFromExportUris(
                    context = context,
                    uris = uris,
                    browserName = targetApp?.appName ?: "Exported Files",
                    packageName = targetApp?.packageName ?: "external.files"
                )
                if (targetApp != null) {
                    val prev = extractionResult
                    val merged = if (prev != null) {
                        BrowserExtractionResult(
                            browserName = targetApp.appName,
                            packageName = targetApp.packageName,
                            passwords = (prev.passwords + extracted.passwords).distinctBy { "${it.domain}|${it.username}" },
                            bookmarks = (prev.bookmarks + extracted.bookmarks).distinctBy { it.url.trimEnd('/') },
                            tabs = (prev.tabs + extracted.tabs).distinctBy { it.url.trimEnd('/') },
                            history = (prev.history + extracted.history).distinctBy { it.url.trimEnd('/') },
                            usedChannel = extracted.usedChannel,
                            diagnosticMessage = extracted.diagnosticMessage,
                            needsPrivilegedOrExportFallback = false
                        )
                    } else extracted
                    extractionResult = merged
                    includePasswords = merged.passwords.isNotEmpty()
                    includeBookmarks = merged.bookmarks.isNotEmpty()
                    includeTabs = merged.tabs.isNotEmpty()
                    includeHistory = merged.history.isNotEmpty()
                } else {
                    fileExtractionResult = extracted
                    selectedFileSummary = "${uris.size} file(s) loaded"
                    includePasswords = extracted.passwords.isNotEmpty()
                    includeBookmarks = extracted.bookmarks.isNotEmpty()
                    includeTabs = extracted.tabs.isNotEmpty()
                    includeHistory = extracted.history.isNotEmpty()
                    errorMessage = extracted.diagnosticMessage
                }
                isExtracting = false
            }
        }
    }

    val filteredBrowsers = remember(installedBrowsers, browserSearchQuery) {
        if (browserSearchQuery.isBlank()) installedBrowsers
        else installedBrowsers.filter {
            it.appName.contains(browserSearchQuery, ignoreCase = true) ||
                it.packageName.contains(browserSearchQuery, ignoreCase = true)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF0F0F13),
        modifier = Modifier.testTag("zen_import_tabs_dialog")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (selectedBrowser != null) {
                        IconButton(
                            onClick = {
                                selectedBrowser = null
                                extractionResult = null
                                showAdbCommands = false
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("import_browser_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to browser list",
                                tint = Color(0xFFF4F4F6)
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF2563EB).copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.FileDownload,
                                contentDescription = null,
                                tint = Color(0xFF60A5FA),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                    }
                    Column {
                        Text(
                            text = selectedBrowser?.let { "Import from ${it.appName}" } ?: "Import Browser Data",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFF4F4F6),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Passwords, bookmarks, tabs & history via Root, Shizuku, ADB or exports",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFA1A1AA)
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color(0xFFA1A1AA)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (selectedBrowser == null) {
                // Mode Selector: Installed Browser App vs Export Files vs Paste URLs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF18181D))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val modes = listOf(
                        Triple(ImportMode.BROWSER_APP, "Browser Apps", Icons.Default.Public),
                        Triple(ImportMode.FILE, "Export Files", Icons.Default.FolderOpen),
                        Triple(ImportMode.PASTE_URLS, "Paste URLs", Icons.Default.ContentPaste)
                    )
                    modes.forEach { (m, label, icon) ->
                        val active = mode == m
                        Surface(
                            onClick = { mode = m },
                            shape = RoundedCornerShape(8.dp),
                            color = if (active) Color(0xFF27272A) else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("tab_import_mode_${m.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = if (active) Color(0xFF60A5FA) else Color(0xFFA1A1AA),
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                    color = if (active) Color(0xFFF4F4F6) else Color(0xFFA1A1AA),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
            }

            when {
                selectedBrowser != null -> {
                    val browser = selectedBrowser!!
                    val browserBitmap = remember(browser.packageName) {
                        browser.icon?.toImageBitmap()
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF141419),
                        border = BorderStroke(1.dp, Color(0xFF27272A)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (browserBitmap != null) {
                                Image(
                                    bitmap = browserBitmap,
                                    contentDescription = browser.appName,
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF2563EB).copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Public,
                                        contentDescription = browser.appName,
                                        tint = Color(0xFF60A5FA)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = browser.appName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFF4F4F6)
                                )
                                Text(
                                    text = "${browser.packageName} • ${browser.family.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFA1A1AA),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                extractionResult?.let { res ->
                                    Text(
                                        text = "Source: ${res.usedChannel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF60A5FA)
                                    )
                                }
                            }
                            IconButton(
                                onClick = { runBrowserExtraction(browser) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("btn_rescan_browser")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Re-scan browser",
                                    tint = Color(0xFFA1A1AA)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (isExtracting) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF141419),
                            border = BorderStroke(1.dp, Color(0xFF27272A)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.5.dp,
                                    color = Color(0xFF60A5FA)
                                )
                                Text(
                                    text = "Extracting passwords, bookmarks, tabs & history from ${browser.appName}...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFE4E4E7)
                                )
                            }
                        }
                    } else {
                        val res = extractionResult
                        if (res != null) {
                            ExtractionCategorySelector(
                                result = res,
                                includePasswords = includePasswords,
                                includeBookmarks = includeBookmarks,
                                includeTabs = includeTabs,
                                includeHistory = includeHistory,
                                onTogglePasswords = { includePasswords = it },
                                onToggleBookmarks = { includeBookmarks = it },
                                onToggleTabs = { includeTabs = it },
                                onToggleHistory = { includeHistory = it }
                            )

                            if (!res.diagnosticMessage.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFF1F1612),
                                    border = BorderStroke(1.dp, Color(0xFF92400E)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = res.diagnosticMessage,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFFDE68A),
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Shizuku, Multi-File Export Picker, and ADB Companion Tools
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF141419),
                            border = BorderStroke(1.dp, Color(0xFF27272A)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Extraction Channels (Root / Shizuku / ADB / Exports)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFF4F4F6)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { runBrowserExtraction(browser, preferRoot = true) },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("btn_rescan_root")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Security,
                                            contentDescription = null,
                                            tint = if (rootStatus == RootAccessStatus.GRANTED) Color(0xFF34D399) else Color(0xFF60A5FA),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = when (rootStatus) {
                                                RootAccessStatus.GRANTED -> "Extract w/ Root"
                                                RootAccessStatus.AVAILABLE_UNGRANTED -> "Grant & Root Scan"
                                                RootAccessStatus.DENIED -> "Retry Root"
                                                RootAccessStatus.NOT_AVAILABLE -> "Try Root (su)"
                                            },
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            fontSize = 12.sp
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            when (shizukuStatus) {
                                                ShizukuBridgeStatus.NOT_INSTALLED,
                                                ShizukuBridgeStatus.SERVICE_NOT_RUNNING -> {
                                                    ZenShizukuBridge.openShizukuApp(context)
                                                }
                                                ShizukuBridgeStatus.PERMISSION_REQUIRED -> {
                                                    ZenShizukuBridge.requestPermission { granted ->
                                                        shizukuStatus = ZenShizukuBridge.getStatus(context)
                                                        if (granted) runBrowserExtraction(browser)
                                                    }
                                                }
                                                else -> runBrowserExtraction(browser)
                                            }
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("btn_rescan_shizuku")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Shield,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = when (shizukuStatus) {
                                                ShizukuBridgeStatus.NOT_INSTALLED -> "Get Shizuku"
                                                ShizukuBridgeStatus.SERVICE_NOT_RUNNING -> "Start Shizuku"
                                                ShizukuBridgeStatus.PERMISSION_REQUIRED -> "Auth Shizuku"
                                                else -> "Use Shizuku"
                                            },
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            fontSize = 12.sp
                                        )
                                    }
                                }

                                Button(
                                    onClick = {
                                        multiFileForBrowserLauncher.launch(
                                            arrayOf("text/csv", "text/comma-separated-values", "text/html", "application/json", "application/octet-stream", "*/*")
                                        )
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF2563EB),
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_pick_browser_export_files")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FolderOpen,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Pick Export Files (.csv, .html, .json, .sqlite)", maxLines = 1, fontSize = 12.sp)
                                }

                                OutlinedButton(
                                    onClick = { showAdbCommands = !showAdbCommands },
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_toggle_adb_commands")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Terminal,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (showAdbCommands) "Hide ADB Companion Commands" else "Show ADB Extraction Commands")
                                }

                                AnimatedVisibility(visible = showAdbCommands) {
                                    val adbCmds = remember(browser.packageName) {
                                        ZenBrowserDataExtractor.buildAdbCommandsForBrowser(browser.packageName)
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color(0xFF0A0A0D),
                                            border = BorderStroke(1.dp, Color(0xFF27272A)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = adbCmds,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontFamily = FontFamily.Monospace,
                                                    fontSize = 11.sp
                                                ),
                                                color = Color(0xFFA7F3D0),
                                                modifier = Modifier.padding(10.dp)
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = {
                                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                    cm.setPrimaryClip(ClipData.newPlainText("ADB Browser Import", adbCmds))
                                                    Toast.makeText(context, "ADB commands copied", Toast.LENGTH_SHORT).show()
                                                },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("btn_copy_adb_commands")
                                            ) {
                                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Copy ADB")
                                            }
                                            OutlinedButton(
                                                onClick = { runBrowserExtraction(browser) },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("btn_rescan_adb_folder")
                                            ) {
                                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Re-scan Stage")
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (res != null && res.totalCount > 0) {
                            Spacer(modifier = Modifier.height(14.dp))
                            WorkspaceTargetSelector(
                                workspaces = workspaces,
                                selectedWorkspaceId = selectedWorkspaceId,
                                onSelectWorkspace = { selectedWorkspaceId = it }
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            val selectedTotal =
                                (if (includePasswords) res.passwords.size else 0) +
                                    (if (includeBookmarks) res.bookmarks.size else 0) +
                                    (if (includeTabs) res.tabs.size else 0) +
                                    (if (includeHistory) res.history.size else 0)

                            Button(
                                onClick = {
                                    onImportBrowserData(
                                        res,
                                        includePasswords,
                                        includeBookmarks,
                                        includeTabs,
                                        includeHistory,
                                        selectedWorkspaceId
                                    )
                                },
                                enabled = selectedTotal > 0,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF2563EB),
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("confirm_import_browser_data_btn")
                            ) {
                                Icon(Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Import $selectedTotal Selected Items")
                            }
                        }
                    }
                }

                mode == ImportMode.BROWSER_APP -> {
                    // Direct Root (su) & Shizuku Bridge Card
                    val isShizukuReady = shizukuStatus == ShizukuBridgeStatus.READY_ROOT ||
                        shizukuStatus == ShizukuBridgeStatus.READY_ADB_SHELL
                    val isRootGranted = rootStatus == RootAccessStatus.GRANTED
                    val hasAnyPrivileged = isRootGranted || isShizukuReady

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (hasAnyPrivileged) Color(0xFF0F241B) else Color(0xFF141824),
                        border = BorderStroke(
                            1.dp,
                            if (hasAnyPrivileged) Color(0xFF10B981).copy(alpha = 0.5f) else Color(0xFF2563EB).copy(alpha = 0.45f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("shizuku_status_card")
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            // Row 1: Direct Root (su)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                    .testTag("root_status_row"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Security,
                                    contentDescription = "Root Access Status",
                                    tint = when (rootStatus) {
                                        RootAccessStatus.GRANTED -> Color(0xFF34D399)
                                        RootAccessStatus.AVAILABLE_UNGRANTED -> Color(0xFF60A5FA)
                                        else -> Color(0xFF9CA3AF)
                                    },
                                    modifier = Modifier.size(22.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = rootStatus.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFFF4F4F6)
                                    )
                                    Text(
                                        text = when (rootStatus) {
                                            RootAccessStatus.GRANTED -> "Superuser (UID 0) active — directly reads Chrome/Firefox/browser DBs."
                                            RootAccessStatus.AVAILABLE_UNGRANTED -> "`su` detected (Magisk/KernelSU) — tap Grant to transfer browser data."
                                            RootAccessStatus.DENIED -> "Root denied in Superuser manager — tap Retry or use Shizuku/ADB."
                                            RootAccessStatus.NOT_AVAILABLE -> "Not rooted on this device — use Shizuku, ADB, or Export Files."
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFA1A1AA)
                                    )
                                }
                                TextButton(
                                    onClick = {
                                        coroutineScope.launch {
                                            rootStatus = ZenRootBridge.requestRootAccess()
                                        }
                                    },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_root_action")
                                ) {
                                    Text(
                                        text = when (rootStatus) {
                                            RootAccessStatus.GRANTED -> "Active"
                                            RootAccessStatus.AVAILABLE_UNGRANTED -> "Grant"
                                            RootAccessStatus.DENIED -> "Retry"
                                            RootAccessStatus.NOT_AVAILABLE -> "Check"
                                        },
                                        color = if (isRootGranted) Color(0xFF34D399) else Color(0xFF60A5FA),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            HorizontalDivider(color = Color(0xFF27272A).copy(alpha = 0.65f))

                            // Row 2: Shizuku Bridge
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = "Shizuku Status",
                                    tint = if (isShizukuReady) Color(0xFF34D399) else Color(0xFF60A5FA),
                                    modifier = Modifier.size(22.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = shizukuStatus.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFFF4F4F6)
                                    )
                                    Text(
                                        text = when (shizukuStatus) {
                                            ShizukuBridgeStatus.READY_ROOT -> "Shizuku Root privileges active — direct browser DB extraction ready."
                                            ShizukuBridgeStatus.READY_ADB_SHELL -> "ADB Shell bridge active — probes accessible data + supports ADB/exports."
                                            ShizukuBridgeStatus.PERMISSION_REQUIRED -> "Tap Authorize to grant Shizuku permission."
                                            ShizukuBridgeStatus.SERVICE_NOT_RUNNING -> "Open Shizuku and start via Wireless Debugging / ADB."
                                            ShizukuBridgeStatus.NOT_INSTALLED -> "Optional: install Shizuku or use Root / ADB / browser exports."
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFA1A1AA)
                                    )
                                }
                                TextButton(
                                    onClick = {
                                        when (shizukuStatus) {
                                            ShizukuBridgeStatus.PERMISSION_REQUIRED -> {
                                                ZenShizukuBridge.requestPermission {
                                                    shizukuStatus = ZenShizukuBridge.getStatus(context)
                                                }
                                            }
                                            ShizukuBridgeStatus.NOT_INSTALLED,
                                            ShizukuBridgeStatus.SERVICE_NOT_RUNNING -> {
                                                ZenShizukuBridge.openShizukuApp(context)
                                            }
                                            else -> {
                                                shizukuStatus = ZenShizukuBridge.getStatus(context)
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_shizuku_action")
                                ) {
                                    Text(
                                        text = when (shizukuStatus) {
                                            ShizukuBridgeStatus.PERMISSION_REQUIRED -> "Authorize"
                                            ShizukuBridgeStatus.SERVICE_NOT_RUNNING -> "Start"
                                            ShizukuBridgeStatus.NOT_INSTALLED -> "Setup"
                                            else -> "Refresh"
                                        },
                                        color = if (isShizukuReady) Color(0xFF34D399) else Color(0xFF60A5FA),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = browserSearchQuery,
                        onValueChange = { browserSearchQuery = it },
                        placeholder = { Text("Search installed browsers...", color = Color(0xFF71717A)) },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF71717A))
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFF141419),
                            unfocusedContainerColor = Color(0xFF141419),
                            focusedTextColor = Color(0xFFF4F4F6),
                            unfocusedTextColor = Color(0xFFF4F4F6),
                            focusedBorderColor = Color(0xFF2563EB),
                            unfocusedBorderColor = Color(0xFF27272A)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("browser_app_search_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Installed Browsers (${filteredBrowsers.size})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFA1A1AA)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    if (filteredBrowsers.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF141419),
                            border = BorderStroke(1.dp, Color(0xFF27272A)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Public, contentDescription = null, tint = Color(0xFF71717A), modifier = Modifier.size(32.dp))
                                Text(
                                    text = "No other browsers detected on this device",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFE4E4E7)
                                )
                                Text(
                                    text = "Use the 'Export Files' tab to import passwords.csv, bookmarks.html, logins.json, or places.sqlite from any device.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFA1A1AA)
                                )
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            filteredBrowsers.forEach { app ->
                                val iconBitmap = remember(app.packageName) { app.icon?.toImageBitmap() }
                                Surface(
                                    onClick = {
                                        selectedBrowser = app
                                        runBrowserExtraction(app)
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0xFF141419),
                                    border = BorderStroke(1.dp, Color(0xFF27272A)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 60.dp)
                                        .testTag("browser_app_row_${app.packageName}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (iconBitmap != null) {
                                            Image(
                                                bitmap = iconBitmap,
                                                contentDescription = app.appName,
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(RoundedCornerShape(9.dp))
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(RoundedCornerShape(9.dp))
                                                    .background(Color(0xFF2563EB).copy(alpha = 0.2f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Public,
                                                    contentDescription = app.appName,
                                                    tint = Color(0xFF60A5FA)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = app.appName,
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = FontWeight.Medium,
                                                color = Color(0xFFF4F4F6),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${app.family.label} • ${app.packageName}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFF9A9AA3),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = "Extract from ${app.appName}",
                                            tint = Color(0xFF71717A)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                mode == ImportMode.FILE -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF141419),
                        border = BorderStroke(1.dp, Color(0xFF27272A)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Import Multi-Format Browser Export Files",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFF4F4F6)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Select one or multiple files: Passwords (.csv / logins.json / Login Data), Bookmarks (.html / Bookmarks), Tabs (.json / .txt), or History (SQLite / places.sqlite).",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFA1A1AA)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    multiFileForBrowserLauncher.launch(
                                        arrayOf("text/csv", "text/comma-separated-values", "text/html", "application/json", "text/plain", "*/*")
                                    )
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF2563EB),
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("choose_export_file_button")
                            ) {
                                Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(selectedFileSummary ?: "Select Browser Export Files")
                            }
                        }
                    }

                    fileExtractionResult?.let { res ->
                        Spacer(modifier = Modifier.height(12.dp))
                        ExtractionCategorySelector(
                            result = res,
                            includePasswords = includePasswords,
                            includeBookmarks = includeBookmarks,
                            includeTabs = includeTabs,
                            includeHistory = includeHistory,
                            onTogglePasswords = { includePasswords = it },
                            onToggleBookmarks = { includeBookmarks = it },
                            onToggleTabs = { includeTabs = it },
                            onToggleHistory = { includeHistory = it }
                        )
                        if (res.totalCount > 0) {
                            Spacer(modifier = Modifier.height(12.dp))
                            WorkspaceTargetSelector(
                                workspaces = workspaces,
                                selectedWorkspaceId = selectedWorkspaceId,
                                onSelectWorkspace = { selectedWorkspaceId = it }
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            val selectedTotal =
                                (if (includePasswords) res.passwords.size else 0) +
                                    (if (includeBookmarks) res.bookmarks.size else 0) +
                                    (if (includeTabs) res.tabs.size else 0) +
                                    (if (includeHistory) res.history.size else 0)
                            Button(
                                onClick = {
                                    onImportBrowserData(
                                        res,
                                        includePasswords,
                                        includeBookmarks,
                                        includeTabs,
                                        includeHistory,
                                        selectedWorkspaceId
                                    )
                                },
                                enabled = selectedTotal > 0,
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF2563EB),
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("confirm_import_files_data_button")
                            ) {
                                Text("Import $selectedTotal Selected Items")
                            }
                        }
                    }
                }

                mode == ImportMode.PASTE_URLS -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Paste URLs (one per line, or URL | Title):",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFA1A1AA)
                            )
                            OutlinedButton(
                                onClick = {
                                    val clip = clipboardManager.getText()?.text.orEmpty()
                                    if (clip.isNotBlank()) {
                                        rawPastedText = clip
                                        val parsed = ZenTabImporter.parse(clip, "Pasted")
                                        detectedPastedTabs.clear()
                                        detectedPastedTabs.addAll(parsed)
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.heightIn(min = 36.dp)
                            ) {
                                Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Paste Clipboard", fontSize = 11.sp)
                            }
                        }

                        OutlinedTextField(
                            value = rawPastedText,
                            onValueChange = { newText ->
                                rawPastedText = newText
                                val parsed = ZenTabImporter.parse(newText, "Pasted")
                                detectedPastedTabs.clear()
                                detectedPastedTabs.addAll(parsed)
                            },
                            placeholder = {
                                Text(
                                    "https://github.com | GitHub\nhttps://reddit.com/r/android\nhttps://wikipedia.org",
                                    color = Color(0xFF71717A),
                                    fontSize = 12.sp
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .testTag("import_paste_textfield"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color(0xFF141419),
                                unfocusedContainerColor = Color(0xFF141419),
                                focusedTextColor = Color(0xFFF4F4F6),
                                unfocusedTextColor = Color(0xFFF4F4F6),
                                focusedBorderColor = Color(0xFF2563EB),
                                unfocusedBorderColor = Color(0xFF27272A)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )

                        if (detectedPastedTabs.isNotEmpty()) {
                            WorkspaceTargetSelector(
                                workspaces = workspaces,
                                selectedWorkspaceId = selectedWorkspaceId,
                                onSelectWorkspace = { selectedWorkspaceId = it }
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    onImportTabs(detectedPastedTabs.toList(), selectedWorkspaceId, true)
                                    onDismiss()
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF2563EB),
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("confirm_import_tabs_button")
                            ) {
                                Icon(Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Import (${detectedPastedTabs.size}) Tabs")
                            }
                        }
                    }
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = errorMessage.orEmpty(),
                    color = Color(0xFFEF4444),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun ExtractionCategorySelector(
    result: BrowserExtractionResult,
    includePasswords: Boolean,
    includeBookmarks: Boolean,
    includeTabs: Boolean,
    includeHistory: Boolean,
    onTogglePasswords: (Boolean) -> Unit,
    onToggleBookmarks: (Boolean) -> Unit,
    onToggleTabs: (Boolean) -> Unit,
    onToggleHistory: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF141419),
        border = BorderStroke(1.dp, Color(0xFF27272A)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Extracted Data (${result.totalCount} total items)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFF4F4F6)
            )

            CategoryToggleRow(
                icon = Icons.Default.Key,
                iconTint = Color(0xFFFBBF24),
                label = "Saved Passwords",
                count = result.passwords.size,
                checked = includePasswords,
                onCheckedChange = onTogglePasswords,
                testTag = "import_category_passwords"
            )
            CategoryToggleRow(
                icon = Icons.Default.Bookmark,
                iconTint = Color(0xFF60A5FA),
                label = "Bookmarks",
                count = result.bookmarks.size,
                checked = includeBookmarks,
                onCheckedChange = onToggleBookmarks,
                testTag = "import_category_bookmarks"
            )
            CategoryToggleRow(
                icon = Icons.Default.Tab,
                iconTint = Color(0xFF34D399),
                label = "Open Tabs",
                count = result.tabs.size,
                checked = includeTabs,
                onCheckedChange = onToggleTabs,
                testTag = "import_category_tabs"
            )
            CategoryToggleRow(
                icon = Icons.Default.History,
                iconTint = Color(0xFFC084FC),
                label = "Browsing History",
                count = result.history.size,
                checked = includeHistory,
                onCheckedChange = onToggleHistory,
                testTag = "import_category_history"
            )
        }
    }
}

@Composable
private fun CategoryToggleRow(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    count: Int,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(enabled = count > 0) { onCheckedChange(!checked) }
            .padding(horizontal = 4.dp, vertical = 4.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = iconTint,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = if (count > 0) Color(0xFFF4F4F6) else Color(0xFF71717A)
            )
            Text(
                text = if (count == 0) "0 found" else "$count ready to import",
                style = MaterialTheme.typography.labelSmall,
                color = if (count > 0) Color(0xFF10B981) else Color(0xFF52525B)
            )
        }
        Checkbox(
            checked = checked && count > 0,
            enabled = count > 0,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun WorkspaceTargetSelector(
    workspaces: List<WorkspaceEntity>,
    selectedWorkspaceId: String,
    onSelectWorkspace: (String) -> Unit
) {
    if (workspaces.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "Import Tabs & Bookmarks Into Workspace",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFFA1A1AA)
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(workspaces) { ws ->
                val isSelected = ws.id == selectedWorkspaceId
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectWorkspace(ws.id) },
                    label = { Text(ws.name) },
                    leadingIcon = if (isSelected) {
                        {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    } else null,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF2563EB),
                        selectedLabelColor = Color.White,
                        containerColor = Color(0xFF1E1E24),
                        labelColor = Color(0xFFA1A1AA)
                    ),
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }
    }
}

private fun Drawable.toImageBitmap(): ImageBitmap? {
    return runCatching {
        if (this is BitmapDrawable && bitmap != null) {
            bitmap.asImageBitmap()
        } else {
            val w = intrinsicWidth.coerceAtLeast(64)
            val h = intrinsicHeight.coerceAtLeast(64)
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            setBounds(0, 0, canvas.width, canvas.height)
            draw(canvas)
            bmp.asImageBitmap()
        }
    }.getOrNull()
}
