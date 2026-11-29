package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.GppBad
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.SitePermissionEntity
import com.example.data.SitePreferenceEntity
import com.example.gecko.ActiveWebPrompt
import com.example.gecko.TabSecuritySnapshot
import com.example.gecko.ZenPromptController
import org.mozilla.geckoview.GeckoSession

data class ZenBackupLaunchers(
    val onExportPasswordsCsv: () -> Unit = {},
    val onExportProfileBackup: () -> Unit = {},
    val onImportProfileBackup: () -> Unit = {},
    val onToggleReadAloud: () -> Unit = {}
)

val LocalZenBackupLaunchers = androidx.compose.runtime.staticCompositionLocalOf { ZenBackupLaunchers() }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ZenActiveWebPromptHost() {
    val activePrompt by ZenPromptController.currentPrompt.collectAsStateWithLifecycle()
    val prompt = activePrompt ?: return

    when (prompt) {
        is ActiveWebPrompt.Alert -> {
            AlertDialog(
                onDismissRequest = {
                    runCatching { prompt.result.complete(prompt.prompt.dismiss()) }
                    ZenPromptController.dismissCurrentAndAdvance()
                },
                containerColor = Color(0xFF16161C),
                title = {
                    Text(
                        text = prompt.title,
                        color = Color(0xFFF4F4F6),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                text = {
                    Text(
                        text = prompt.message.ifBlank { "Notification from ${prompt.domain}" },
                        color = Color(0xFFD4D4D8)
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            runCatching { prompt.result.complete(prompt.prompt.dismiss()) }
                            ZenPromptController.dismissCurrentAndAdvance()
                        },
                        modifier = Modifier.testTag("web_prompt_alert_ok")
                    ) {
                        Text("OK")
                    }
                }
            )
        }

        is ActiveWebPrompt.Confirm -> {
            AlertDialog(
                onDismissRequest = {
                    runCatching {
                        prompt.result.complete(
                            prompt.prompt.confirm(GeckoSession.PromptDelegate.ButtonPrompt.Type.NEGATIVE)
                        )
                    }
                    ZenPromptController.dismissCurrentAndAdvance()
                },
                containerColor = Color(0xFF16161C),
                title = { Text(prompt.title, color = Color(0xFFF4F4F6)) },
                text = { Text(prompt.message, color = Color(0xFFD4D4D8)) },
                confirmButton = {
                    Button(
                        onClick = {
                            runCatching {
                                prompt.result.complete(
                                    prompt.prompt.confirm(GeckoSession.PromptDelegate.ButtonPrompt.Type.POSITIVE)
                                )
                            }
                            ZenPromptController.dismissCurrentAndAdvance()
                        },
                        modifier = Modifier.testTag("web_prompt_confirm_ok")
                    ) {
                        Text("OK")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            runCatching {
                                prompt.result.complete(
                                    prompt.prompt.confirm(GeckoSession.PromptDelegate.ButtonPrompt.Type.NEGATIVE)
                                )
                            }
                            ZenPromptController.dismissCurrentAndAdvance()
                        },
                        modifier = Modifier.testTag("web_prompt_confirm_cancel")
                    ) {
                        Text("Cancel", color = Color(0xFFA1A1AA))
                    }
                }
            )
        }

        is ActiveWebPrompt.TextInput -> {
            var inputValue by remember(prompt.id) { mutableStateOf(prompt.defaultValue) }
            AlertDialog(
                onDismissRequest = {
                    runCatching { prompt.result.complete(prompt.prompt.dismiss()) }
                    ZenPromptController.dismissCurrentAndAdvance()
                },
                containerColor = Color(0xFF16161C),
                title = { Text(prompt.title, color = Color(0xFFF4F4F6)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (prompt.message.isNotBlank()) {
                            Text(prompt.message, color = Color(0xFFD4D4D8))
                        }
                        OutlinedTextField(
                            value = inputValue,
                            onValueChange = { inputValue = it },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("web_prompt_text_field")
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            runCatching { prompt.result.complete(prompt.prompt.confirm(inputValue)) }
                            ZenPromptController.dismissCurrentAndAdvance()
                        },
                        modifier = Modifier.testTag("web_prompt_text_ok")
                    ) {
                        Text("Submit")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            runCatching { prompt.result.complete(prompt.prompt.dismiss()) }
                            ZenPromptController.dismissCurrentAndAdvance()
                        }
                    ) {
                        Text("Cancel", color = Color(0xFFA1A1AA))
                    }
                }
            )
        }

        is ActiveWebPrompt.Auth -> {
            var username by remember(prompt.id) { mutableStateOf(prompt.defaultUsername) }
            var password by remember(prompt.id) { mutableStateOf(prompt.defaultPassword) }
            var passwordVisible by remember(prompt.id) { mutableStateOf(false) }

            AlertDialog(
                onDismissRequest = {
                    runCatching { prompt.result.complete(prompt.prompt.dismiss()) }
                    ZenPromptController.dismissCurrentAndAdvance()
                },
                containerColor = Color(0xFF16161C),
                title = { Text(prompt.title, color = Color(0xFFF4F4F6)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(prompt.message, color = Color(0xFFD4D4D8), style = MaterialTheme.typography.bodySmall)
                        if (!prompt.onlyPassword) {
                            OutlinedTextField(
                                value = username,
                                onValueChange = { username = it },
                                label = { Text("Username") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("web_prompt_auth_username")
                            )
                        }
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password") },
                            singleLine = true,
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (passwordVisible) "Hide password" else "Show password"
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("web_prompt_auth_password")
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val response = if (prompt.onlyPassword) {
                                prompt.prompt.confirm(password)
                            } else {
                                prompt.prompt.confirm(username, password)
                            }
                            runCatching { prompt.result.complete(response) }
                            ZenPromptController.dismissCurrentAndAdvance()
                        },
                        modifier = Modifier.testTag("web_prompt_auth_submit")
                    ) {
                        Text("Sign In")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            runCatching { prompt.result.complete(prompt.prompt.dismiss()) }
                            ZenPromptController.dismissCurrentAndAdvance()
                        }
                    ) {
                        Text("Cancel", color = Color(0xFFA1A1AA))
                    }
                }
            )
        }

        is ActiveWebPrompt.Choice -> {
            val isMultiple = prompt.mode == GeckoSession.PromptDelegate.ChoicePrompt.Type.MULTIPLE
            val flatChoices = remember(prompt.id) { flattenChoiceTree(prompt.choices) }
            val selectedIds = remember(prompt.id) {
                mutableStateListOf<String>().apply {
                    flatChoices.filter { it.choice.selected && !it.isHeader }.forEach { add(it.key) }
                }
            }

            AlertDialog(
                onDismissRequest = {
                    runCatching { prompt.result.complete(prompt.prompt.dismiss()) }
                    ZenPromptController.dismissCurrentAndAdvance()
                },
                containerColor = Color(0xFF16161C),
                title = {
                    Text(
                        text = prompt.title,
                        color = Color(0xFFF4F4F6),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                text = {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 340.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(flatChoices, key = { it.key }) { item ->
                            when {
                                item.choice.separator -> {
                                    HorizontalDivider(color = Color.White.copy(alpha = 0.14f), modifier = Modifier.padding(vertical = 4.dp))
                                }
                                item.isHeader -> {
                                    Text(
                                        text = item.choice.label ?: "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp, start = 4.dp)
                                    )
                                }
                                else -> {
                                    val isSelected = selectedIds.contains(item.key)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable(enabled = !item.choice.disabled) {
                                                if (isMultiple) {
                                                    if (isSelected) selectedIds.remove(item.key) else selectedIds.add(item.key)
                                                } else {
                                                    runCatching {
                                                        prompt.result.complete(prompt.prompt.confirm(item.choice))
                                                    }
                                                    ZenPromptController.dismissCurrentAndAdvance()
                                                }
                                            }
                                            .padding(horizontal = 8.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (isMultiple) {
                                            Checkbox(
                                                checked = isSelected,
                                                enabled = !item.choice.disabled,
                                                onCheckedChange = { checked ->
                                                    if (checked) selectedIds.add(item.key) else selectedIds.remove(item.key)
                                                }
                                            )
                                        } else {
                                            RadioButton(
                                                selected = isSelected,
                                                enabled = !item.choice.disabled,
                                                onClick = {
                                                    runCatching {
                                                        prompt.result.complete(prompt.prompt.confirm(item.choice))
                                                    }
                                                    ZenPromptController.dismissCurrentAndAdvance()
                                                }
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = item.choice.label ?: "",
                                            color = if (item.choice.disabled) Color(0xFF71717A) else Color(0xFFF4F4F6),
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    if (isMultiple) {
                        Button(
                            onClick = {
                                val chosen = flatChoices
                                    .filter { !it.isHeader && selectedIds.contains(it.key) }
                                    .map { it.choice }
                                    .toTypedArray()
                                runCatching { prompt.result.complete(prompt.prompt.confirm(chosen)) }
                                ZenPromptController.dismissCurrentAndAdvance()
                            },
                            modifier = Modifier.testTag("web_prompt_choice_confirm")
                        ) {
                            Text("Done")
                        }
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            runCatching { prompt.result.complete(prompt.prompt.dismiss()) }
                            ZenPromptController.dismissCurrentAndAdvance()
                        }
                    ) {
                        Text("Cancel", color = Color(0xFFA1A1AA))
                    }
                }
            )
        }

        is ActiveWebPrompt.DateTime -> {
            var dtValue by remember(prompt.id) { mutableStateOf(prompt.defaultValue) }
            val formatHint = when (prompt.type) {
                GeckoSession.PromptDelegate.DateTimePrompt.Type.DATE -> "YYYY-MM-DD"
                GeckoSession.PromptDelegate.DateTimePrompt.Type.MONTH -> "YYYY-MM"
                GeckoSession.PromptDelegate.DateTimePrompt.Type.WEEK -> "YYYY-Www"
                GeckoSession.PromptDelegate.DateTimePrompt.Type.TIME -> "HH:MM"
                else -> "YYYY-MM-DDTHH:MM"
            }
            AlertDialog(
                onDismissRequest = {
                    runCatching { prompt.result.complete(prompt.prompt.dismiss()) }
                    ZenPromptController.dismissCurrentAndAdvance()
                },
                containerColor = Color(0xFF16161C),
                title = { Text(prompt.title, color = Color(0xFFF4F4F6)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Format: $formatHint",
                            color = Color(0xFFA1A1AA),
                            style = MaterialTheme.typography.labelMedium
                        )
                        if (prompt.minValue.isNotBlank() || prompt.maxValue.isNotBlank()) {
                            Text(
                                text = "Range: ${prompt.minValue.ifBlank { "any" }} – ${prompt.maxValue.ifBlank { "any" }}",
                                color = Color(0xFF71717A),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        OutlinedTextField(
                            value = dtValue,
                            onValueChange = { dtValue = it },
                            placeholder = { Text(formatHint) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("web_prompt_datetime_input")
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            runCatching { prompt.result.complete(prompt.prompt.confirm(dtValue.trim())) }
                            ZenPromptController.dismissCurrentAndAdvance()
                        }
                    ) {
                        Text("Set")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            runCatching { prompt.result.complete(prompt.prompt.dismiss()) }
                            ZenPromptController.dismissCurrentAndAdvance()
                        }
                    ) {
                        Text("Cancel", color = Color(0xFFA1A1AA))
                    }
                }
            )
        }

        is ActiveWebPrompt.ColorPicker -> {
            var selectedHex by remember(prompt.id) { mutableStateOf(prompt.defaultHex) }
            val palette = remember(prompt.id) {
                (prompt.predefinedHexes + listOf(
                    "#EF4444", "#F97316", "#EAB308", "#22C55E", "#06B6D4",
                    "#3B82F6", "#6366F1", "#A855F7", "#EC4899", "#F4F4F6", "#71717A", "#18181B"
                )).distinct()
            }
            AlertDialog(
                onDismissRequest = {
                    runCatching { prompt.result.complete(prompt.prompt.dismiss()) }
                    ZenPromptController.dismissCurrentAndAdvance()
                },
                containerColor = Color(0xFF16161C),
                title = { Text(prompt.title, color = Color(0xFFF4F4F6)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            palette.forEach { hex ->
                                val parsedColor = parseSafeHexColor(hex)
                                val isChosen = selectedHex.equals(hex, ignoreCase = true)
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(parsedColor)
                                        .border(
                                            width = if (isChosen) 3.dp else 1.dp,
                                            color = if (isChosen) Color.White else Color.White.copy(alpha = 0.25f),
                                            shape = CircleShape
                                        )
                                        .clickable { selectedHex = hex },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isChosen) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Selected color",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                        OutlinedTextField(
                            value = selectedHex,
                            onValueChange = { selectedHex = it },
                            label = { Text("Hex Color") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            runCatching { prompt.result.complete(prompt.prompt.confirm(selectedHex.trim())) }
                            ZenPromptController.dismissCurrentAndAdvance()
                        }
                    ) {
                        Text("Apply")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            runCatching { prompt.result.complete(prompt.prompt.dismiss()) }
                            ZenPromptController.dismissCurrentAndAdvance()
                        }
                    ) {
                        Text("Cancel", color = Color(0xFFA1A1AA))
                    }
                }
            )
        }

        is ActiveWebPrompt.SitePermission -> {
            var rememberChoice by remember(prompt.id) { mutableStateOf(true) }
            AlertDialog(
                onDismissRequest = {
                    prompt.onDeny(false)
                    ZenPromptController.dismissCurrentAndAdvance()
                },
                containerColor = Color(0xFF16161C),
                icon = {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                title = { Text(prompt.permissionLabel, color = Color(0xFFF4F4F6)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(prompt.reason, color = Color(0xFFD4D4D8))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { rememberChoice = !rememberChoice }
                        ) {
                            Checkbox(
                                checked = rememberChoice,
                                onCheckedChange = { rememberChoice = it }
                            )
                            Text("Remember decision for ${prompt.domain}", color = Color(0xFFA1A1AA))
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            prompt.onAllow(rememberChoice)
                            ZenPromptController.dismissCurrentAndAdvance()
                        },
                        modifier = Modifier.testTag("site_permission_allow")
                    ) {
                        Text("Allow")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            prompt.onDeny(rememberChoice)
                            ZenPromptController.dismissCurrentAndAdvance()
                        },
                        modifier = Modifier.testTag("site_permission_deny")
                    ) {
                        Text("Block", color = Color(0xFFF87171))
                    }
                }
            )
        }

        is ActiveWebPrompt.ExternalAppLaunch -> {
            var rememberDomain by remember(prompt.id) { mutableStateOf(false) }
            AlertDialog(
                onDismissRequest = {
                    prompt.onCancel()
                    ZenPromptController.dismissCurrentAndAdvance()
                },
                containerColor = Color(0xFF16161C),
                icon = {
                    Icon(
                        imageVector = Icons.Default.OpenInNew,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                title = { Text("Open in External App?", color = Color(0xFFF4F4F6)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "${prompt.domain} wants to leave Zen Browser and open a '${prompt.scheme}:' link.",
                            color = Color(0xFFD4D4D8)
                        )
                        Text(
                            text = prompt.uri.take(140),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF71717A),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { rememberDomain = !rememberDomain }
                        ) {
                            Checkbox(
                                checked = rememberDomain,
                                onCheckedChange = { rememberDomain = it }
                            )
                            Text("Always allow for ${prompt.domain}", color = Color(0xFFA1A1AA))
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            prompt.onConfirm(rememberDomain)
                            ZenPromptController.dismissCurrentAndAdvance()
                        },
                        modifier = Modifier.testTag("external_app_open_confirm")
                    ) {
                        Text("Open App")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            prompt.onCancel()
                            ZenPromptController.dismissCurrentAndAdvance()
                        },
                        modifier = Modifier.testTag("external_app_open_cancel")
                    ) {
                        Text("Stay Here", color = Color(0xFFA1A1AA))
                    }
                }
            )
        }
    }
}

private data class FlattenedChoiceItem(
    val key: String,
    val isHeader: Boolean,
    val choice: GeckoSession.PromptDelegate.ChoicePrompt.Choice
)

private fun flattenChoiceTree(
    choices: List<GeckoSession.PromptDelegate.ChoicePrompt.Choice>,
    prefix: String = ""
): List<FlattenedChoiceItem> {
    val out = mutableListOf<FlattenedChoiceItem>()
    choices.forEachIndexed { idx, c ->
        val key = "$prefix${idx}_${c.id ?: c.label ?: ""}"
        val sub = c.items?.toList().orEmpty()
        if (sub.isNotEmpty()) {
            out.add(FlattenedChoiceItem(key = "${key}_hdr", isHeader = true, choice = c))
            out.addAll(flattenChoiceTree(sub, "${key}_"))
        } else {
            out.add(FlattenedChoiceItem(key = key, isHeader = false, choice = c))
        }
    }
    return out
}

private fun parseSafeHexColor(hex: String): Color = runCatching {
    Color(android.graphics.Color.parseColor(hex.trim()))
}.getOrDefault(Color(0xFF60A5FA))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZenSiteInfoSheet(
    host: String,
    url: String,
    securitySnapshot: TabSecuritySnapshot?,
    sitePermissions: List<SitePermissionEntity>,
    sitePreference: SitePreferenceEntity?,
    effectiveZoomPercent: Int,
    effectiveForceDark: Boolean,
    onDismiss: () -> Unit,
    onSetSiteZoom: (Int?) -> Unit,
    onSetSiteForceDark: (Boolean?) -> Unit,
    onToggleSitePermission: (permissionType: String, decision: String) -> Unit,
    onResetSitePermissions: () -> Unit,
    onClearBrowsingData: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val hostPermissions = remember(sitePermissions, host) {
        sitePermissions.filter { it.domain.equals(host, ignoreCase = true) }
    }
    val isVerifiedTls = securitySnapshot?.isSecure == true || url.startsWith("https://", ignoreCase = true)
    val securityLabel = when {
        securitySnapshot?.isException == true -> "Certificate Exception Active"
        securitySnapshot?.securityMode == GeckoSession.ProgressDelegate.SecurityInformation.SECURITY_MODE_VERIFIED ->
            "Verified HTTPS Connection"
        isVerifiedTls -> "Encrypted HTTPS Connection"
        url.startsWith("zen://") -> "Internal Zen Browser Page"
        else -> "Not Encrypted (HTTP)"
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF141419),
        modifier = Modifier.testTag("zen_site_info_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isVerifiedTls) Color(0xFF10B981).copy(alpha = 0.16f) else Color(0xFFF59E0B).copy(alpha = 0.18f),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = when {
                                securitySnapshot?.isException == true -> Icons.Default.Warning
                                isVerifiedTls -> Icons.Default.VerifiedUser
                                else -> Icons.Default.GppBad
                            },
                            contentDescription = securityLabel,
                            tint = if (isVerifiedTls) Color(0xFF34D399) else Color(0xFFFBBF24)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = host.ifBlank { url },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF4F4F6),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = securityLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isVerifiedTls) Color(0xFF34D399) else Color(0xFFFBBF24)
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close Site Info", tint = Color(0xFFA1A1AA))
                }
            }

            if (securitySnapshot != null && (securitySnapshot.issuer.isNotBlank() || securitySnapshot.subject.isNotBlank())) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF1C1C23),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("TLS Certificate", style = MaterialTheme.typography.labelMedium, color = Color(0xFFA1A1AA))
                        if (securitySnapshot.subject.isNotBlank()) {
                            Text(
                                text = "Issued To: ${securitySnapshot.subject}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFE4E4E7)
                            )
                        }
                        if (securitySnapshot.issuer.isNotBlank()) {
                            Text(
                                text = "Issued By: ${securitySnapshot.issuer}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFD4D4D8)
                            )
                        }
                    }
                }
            }

            // Per-site Zoom & Force Dark Controls
            if (host.isNotBlank() && !url.startsWith("zen://")) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF1C1C23),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Site Display Overrides",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFA1A1AA)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Page Zoom", color = Color(0xFFF4F4F6), style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    text = if (sitePreference?.zoomPercent != null) "Site override: ${effectiveZoomPercent}%" else "Global default: ${effectiveZoomPercent}%",
                                    color = Color(0xFFA1A1AA),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                IconButton(
                                    onClick = { onSetSiteZoom((effectiveZoomPercent - 10).coerceIn(50, 200)) },
                                    modifier = Modifier.testTag("site_zoom_minus")
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = "Zoom out", tint = Color(0xFFF4F4F6))
                                }
                                Text(
                                    text = "${effectiveZoomPercent}%",
                                    color = Color(0xFFF4F4F6),
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier
                                        .clickable { onSetSiteZoom(null) }
                                        .padding(horizontal = 4.dp)
                                )
                                IconButton(
                                    onClick = { onSetSiteZoom((effectiveZoomPercent + 10).coerceIn(50, 200)) },
                                    modifier = Modifier.testTag("site_zoom_plus")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Zoom in", tint = Color(0xFFF4F4F6))
                                }
                            }
                        }

                        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.DarkMode, contentDescription = null, tint = Color(0xFFA5B4FC), modifier = Modifier.size(18.dp))
                                Column {
                                    Text("Force Dark Mode", color = Color(0xFFF4F4F6), style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        text = if (sitePreference?.forceDark != null) "Custom for $host" else "Following global setting",
                                        color = Color(0xFFA1A1AA),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                            Switch(
                                checked = effectiveForceDark,
                                onCheckedChange = { checked -> onSetSiteForceDark(checked) },
                                modifier = Modifier.testTag("site_force_dark_switch")
                            )
                        }
                    }
                }
            }

            // Permissions for this site
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF1C1C23),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Permissions", style = MaterialTheme.typography.labelMedium, color = Color(0xFFA1A1AA))
                        if (hostPermissions.isNotEmpty()) {
                            TextButton(onClick = onResetSitePermissions) {
                                Text("Reset All", color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                    if (hostPermissions.isEmpty()) {
                        Text(
                            text = "No custom permissions stored for $host yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF71717A)
                        )
                    } else {
                        hostPermissions.forEach { perm ->
                            val isAllow = perm.decision.equals("ALLOW", ignoreCase = true)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = ZenPromptController.permissionTypeLabel(perm.permissionType).first,
                                    color = Color(0xFFF4F4F6),
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f)
                                )
                                FilterChip(
                                    selected = isAllow,
                                    onClick = {
                                        onToggleSitePermission(
                                            perm.permissionType,
                                            if (isAllow) "DENY" else "ALLOW"
                                        )
                                    },
                                    label = { Text(if (isAllow) "Allowed" else "Blocked") }
                                )
                            }
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    onClearBrowsingData()
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("site_info_clear_data_button")
            ) {
                Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Clear Cookies & Cache Data")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
