package com.example.gecko

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.mozilla.geckoview.AllowOrDeny
import org.mozilla.geckoview.GeckoResult
import org.mozilla.geckoview.GeckoSession

sealed class ActiveWebPrompt {
    abstract val id: String
    abstract val domain: String

    data class Alert(
        override val id: String,
        override val domain: String,
        val title: String,
        val message: String,
        val prompt: GeckoSession.PromptDelegate.AlertPrompt,
        val result: GeckoResult<GeckoSession.PromptDelegate.PromptResponse>
    ) : ActiveWebPrompt()

    data class Confirm(
        override val id: String,
        override val domain: String,
        val title: String,
        val message: String,
        val prompt: GeckoSession.PromptDelegate.ButtonPrompt,
        val result: GeckoResult<GeckoSession.PromptDelegate.PromptResponse>
    ) : ActiveWebPrompt()

    data class TextInput(
        override val id: String,
        override val domain: String,
        val title: String,
        val message: String,
        val defaultValue: String,
        val prompt: GeckoSession.PromptDelegate.TextPrompt,
        val result: GeckoResult<GeckoSession.PromptDelegate.PromptResponse>
    ) : ActiveWebPrompt()

    data class Auth(
        override val id: String,
        override val domain: String,
        val title: String,
        val message: String,
        val defaultUsername: String,
        val defaultPassword: String,
        val onlyPassword: Boolean,
        val prompt: GeckoSession.PromptDelegate.AuthPrompt,
        val result: GeckoResult<GeckoSession.PromptDelegate.PromptResponse>
    ) : ActiveWebPrompt()

    data class Choice(
        override val id: String,
        override val domain: String,
        val title: String,
        val message: String,
        val mode: Int,
        val choices: List<GeckoSession.PromptDelegate.ChoicePrompt.Choice>,
        val prompt: GeckoSession.PromptDelegate.ChoicePrompt,
        val result: GeckoResult<GeckoSession.PromptDelegate.PromptResponse>
    ) : ActiveWebPrompt()

    data class DateTime(
        override val id: String,
        override val domain: String,
        val title: String,
        val type: Int,
        val defaultValue: String,
        val minValue: String,
        val maxValue: String,
        val prompt: GeckoSession.PromptDelegate.DateTimePrompt,
        val result: GeckoResult<GeckoSession.PromptDelegate.PromptResponse>
    ) : ActiveWebPrompt()

    data class ColorPicker(
        override val id: String,
        override val domain: String,
        val title: String,
        val defaultHex: String,
        val predefinedHexes: List<String>,
        val prompt: GeckoSession.PromptDelegate.ColorPrompt,
        val result: GeckoResult<GeckoSession.PromptDelegate.PromptResponse>
    ) : ActiveWebPrompt()

    data class SitePermission(
        override val id: String,
        override val domain: String,
        val permissionKey: String,
        val permissionLabel: String,
        val reason: String,
        val onAllow: (remember: Boolean) -> Unit,
        val onDeny: (remember: Boolean) -> Unit
    ) : ActiveWebPrompt()

    data class ExternalAppLaunch(
        override val id: String,
        override val domain: String,
        val uri: String,
        val scheme: String,
        val onConfirm: (rememberForDomain: Boolean) -> Unit,
        val onCancel: () -> Unit
    ) : ActiveWebPrompt()
}

data class TabSecuritySnapshot(
    val host: String = "",
    val origin: String = "",
    val isSecure: Boolean = false,
    val isException: Boolean = false,
    val securityMode: Int = GeckoSession.ProgressDelegate.SecurityInformation.SECURITY_MODE_UNKNOWN,
    val issuer: String = "",
    val subject: String = ""
)

object ZenPromptController {
    private val queue = ArrayDeque<ActiveWebPrompt>()
    private val _currentPrompt = MutableStateFlow<ActiveWebPrompt?>(null)
    val currentPrompt: StateFlow<ActiveWebPrompt?> = _currentPrompt.asStateFlow()

    @Volatile
    var androidPermissionRequester: ((permissions: Array<String>, onResult: (Boolean) -> Unit) -> Unit)? = null

    @Volatile
    var externalUriLauncher: ((uri: String) -> Boolean)? = null

    @Volatile
    var permissionDecisionLookup: ((domain: String, permissionType: String) -> String?)? = null

    @Volatile
    var permissionDecisionSaver: ((domain: String, permissionType: String, decision: String) -> Unit)? = null

    @Volatile
    var externalAppPreferenceLookup: ((domain: String) -> Boolean?)? = null

    @Volatile
    var externalAppPreferenceSaver: ((domain: String, allow: Boolean) -> Unit)? = null

    private fun enqueue(prompt: ActiveWebPrompt) {
        synchronized(queue) {
            if (_currentPrompt.value == null) {
                _currentPrompt.value = prompt
            } else {
                queue.addLast(prompt)
            }
        }
    }

    fun dismissCurrentAndAdvance() {
        synchronized(queue) {
            _currentPrompt.value = if (queue.isNotEmpty()) queue.removeFirst() else null
        }
    }

    fun showAlert(domain: String, prompt: GeckoSession.PromptDelegate.AlertPrompt): GeckoResult<GeckoSession.PromptDelegate.PromptResponse> {
        val result = GeckoResult<GeckoSession.PromptDelegate.PromptResponse>()
        enqueue(
            ActiveWebPrompt.Alert(
                id = java.util.UUID.randomUUID().toString(),
                domain = domain,
                title = prompt.title ?: domain.ifBlank { "Page Message" },
                message = prompt.message ?: "",
                prompt = prompt,
                result = result
            )
        )
        return result
    }

    fun showButtonConfirm(domain: String, prompt: GeckoSession.PromptDelegate.ButtonPrompt): GeckoResult<GeckoSession.PromptDelegate.PromptResponse> {
        val result = GeckoResult<GeckoSession.PromptDelegate.PromptResponse>()
        enqueue(
            ActiveWebPrompt.Confirm(
                id = java.util.UUID.randomUUID().toString(),
                domain = domain,
                title = prompt.title ?: domain.ifBlank { "Confirm Action" },
                message = prompt.message ?: "",
                prompt = prompt,
                result = result
            )
        )
        return result
    }

    fun showTextPrompt(domain: String, prompt: GeckoSession.PromptDelegate.TextPrompt): GeckoResult<GeckoSession.PromptDelegate.PromptResponse> {
        val result = GeckoResult<GeckoSession.PromptDelegate.PromptResponse>()
        enqueue(
            ActiveWebPrompt.TextInput(
                id = java.util.UUID.randomUUID().toString(),
                domain = domain,
                title = prompt.title ?: domain.ifBlank { "Input Required" },
                message = prompt.message ?: "",
                defaultValue = prompt.defaultValue ?: "",
                prompt = prompt,
                result = result
            )
        )
        return result
    }

    fun showAuthPrompt(domain: String, prompt: GeckoSession.PromptDelegate.AuthPrompt): GeckoResult<GeckoSession.PromptDelegate.PromptResponse> {
        val result = GeckoResult<GeckoSession.PromptDelegate.PromptResponse>()
        val opts = prompt.authOptions
        val onlyPass = opts != null &&
            (opts.flags and GeckoSession.PromptDelegate.AuthPrompt.AuthOptions.Flags.ONLY_PASSWORD) != 0
        enqueue(
            ActiveWebPrompt.Auth(
                id = java.util.UUID.randomUUID().toString(),
                domain = domain,
                title = prompt.title ?: "Authentication Required",
                message = prompt.message ?: "Sign in to $domain",
                defaultUsername = opts?.username ?: "",
                defaultPassword = opts?.password ?: "",
                onlyPassword = onlyPass,
                prompt = prompt,
                result = result
            )
        )
        return result
    }

    fun showChoicePrompt(domain: String, prompt: GeckoSession.PromptDelegate.ChoicePrompt): GeckoResult<GeckoSession.PromptDelegate.PromptResponse> {
        val result = GeckoResult<GeckoSession.PromptDelegate.PromptResponse>()
        enqueue(
            ActiveWebPrompt.Choice(
                id = java.util.UUID.randomUUID().toString(),
                domain = domain,
                title = prompt.title ?: "Choose an option",
                message = prompt.message ?: "",
                mode = prompt.type,
                choices = prompt.choices?.toList().orEmpty(),
                prompt = prompt,
                result = result
            )
        )
        return result
    }

    fun showDateTimePrompt(domain: String, prompt: GeckoSession.PromptDelegate.DateTimePrompt): GeckoResult<GeckoSession.PromptDelegate.PromptResponse> {
        val result = GeckoResult<GeckoSession.PromptDelegate.PromptResponse>()
        enqueue(
            ActiveWebPrompt.DateTime(
                id = java.util.UUID.randomUUID().toString(),
                domain = domain,
                title = prompt.title ?: "Select Date & Time",
                type = prompt.type,
                defaultValue = prompt.defaultValue ?: "",
                minValue = prompt.minValue ?: "",
                maxValue = prompt.maxValue ?: "",
                prompt = prompt,
                result = result
            )
        )
        return result
    }

    fun showColorPrompt(domain: String, prompt: GeckoSession.PromptDelegate.ColorPrompt): GeckoResult<GeckoSession.PromptDelegate.PromptResponse> {
        val result = GeckoResult<GeckoSession.PromptDelegate.PromptResponse>()
        enqueue(
            ActiveWebPrompt.ColorPicker(
                id = java.util.UUID.randomUUID().toString(),
                domain = domain,
                title = prompt.title ?: "Pick a Color",
                defaultHex = prompt.defaultValue ?: "#60A5FA",
                predefinedHexes = prompt.predefinedValues?.toList().orEmpty(),
                prompt = prompt,
                result = result
            )
        )
        return result
    }

    fun permissionTypeKey(permissionInt: Int): String = when (permissionInt) {
        GeckoSession.PermissionDelegate.PERMISSION_GEOLOCATION -> "GEOLOCATION"
        GeckoSession.PermissionDelegate.PERMISSION_DESKTOP_NOTIFICATION -> "NOTIFICATIONS"
        GeckoSession.PermissionDelegate.PERMISSION_PERSISTENT_STORAGE -> "PERSISTENT_STORAGE"
        GeckoSession.PermissionDelegate.PERMISSION_XR -> "XR"
        GeckoSession.PermissionDelegate.PERMISSION_AUTOPLAY_AUDIBLE,
        GeckoSession.PermissionDelegate.PERMISSION_AUTOPLAY_INAUDIBLE -> "AUTOPLAY"
        GeckoSession.PermissionDelegate.PERMISSION_MEDIA_KEY_SYSTEM_ACCESS -> "DRM"
        GeckoSession.PermissionDelegate.PERMISSION_STORAGE_ACCESS -> "STORAGE_ACCESS"
        else -> "SITE_PERM_$permissionInt"
    }

    fun permissionTypeLabel(permissionKey: String): Pair<String, String> = when (permissionKey) {
        "GEOLOCATION" -> "Location Access" to "wants to know your location."
        "NOTIFICATIONS" -> "Notifications" to "wants to show site notifications."
        "CAMERA" -> "Camera Access" to "wants to use your camera."
        "MICROPHONE" -> "Microphone Access" to "wants to use your microphone."
        "CAMERA_MICROPHONE" -> "Camera & Microphone" to "wants to use your camera and microphone."
        "DRM" -> "Protected Media (DRM)" to "wants to play protected audio or video content."
        "PERSISTENT_STORAGE" -> "Persistent Site Storage" to "wants to store data persistently on your device."
        "XR" -> "XR / VR Devices" to "wants to access spatial/VR sensors."
        else -> "Site Permission" to "is requesting an additional browser permission."
    }

    fun handleContentPermissionRequest(
        perm: GeckoSession.PermissionDelegate.ContentPermission
    ): GeckoResult<Int> {
        val key = permissionTypeKey(perm.permission)
        // Automatically permit silent autoplay or tracking-safe internal requests cleanly unless user blocked
        val domain = runCatching { android.net.Uri.parse(perm.uri).host?.lowercase().orEmpty() }
            .getOrDefault("")
            .ifBlank { perm.uri.lowercase() }

        if (key == "AUTOPLAY") {
            return GeckoResult.fromValue(GeckoSession.PermissionDelegate.ContentPermission.VALUE_ALLOW)
        }
        if (key == "DRM") {
            val saved = permissionDecisionLookup?.invoke(domain, key)
            if (saved == "DENY") return GeckoResult.fromValue(GeckoSession.PermissionDelegate.ContentPermission.VALUE_DENY)
            if (saved == "ALLOW") return GeckoResult.fromValue(GeckoSession.PermissionDelegate.ContentPermission.VALUE_ALLOW)
        } else {
            val saved = permissionDecisionLookup?.invoke(domain, key)
            if (saved == "ALLOW") return GeckoResult.fromValue(GeckoSession.PermissionDelegate.ContentPermission.VALUE_ALLOW)
            if (saved == "DENY") return GeckoResult.fromValue(GeckoSession.PermissionDelegate.ContentPermission.VALUE_DENY)
        }

        val result = GeckoResult<Int>()
        val (label, reason) = permissionTypeLabel(key)
        enqueue(
            ActiveWebPrompt.SitePermission(
                id = java.util.UUID.randomUUID().toString(),
                domain = domain,
                permissionKey = key,
                permissionLabel = label,
                reason = "$domain $reason",
                onAllow = { remember ->
                    if (remember) permissionDecisionSaver?.invoke(domain, key, "ALLOW")
                    result.complete(GeckoSession.PermissionDelegate.ContentPermission.VALUE_ALLOW)
                },
                onDeny = { remember ->
                    if (remember) permissionDecisionSaver?.invoke(domain, key, "DENY")
                    result.complete(GeckoSession.PermissionDelegate.ContentPermission.VALUE_DENY)
                }
            )
        )
        return result
    }

    fun handleMediaPermissionRequest(
        uri: String,
        video: Array<out GeckoSession.PermissionDelegate.MediaSource>?,
        audio: Array<out GeckoSession.PermissionDelegate.MediaSource>?,
        callback: GeckoSession.PermissionDelegate.MediaCallback
    ) {
        val domain = runCatching { android.net.Uri.parse(uri).host?.lowercase().orEmpty() }
            .getOrDefault("")
            .ifBlank { uri.lowercase() }
        val hasVideo = !video.isNullOrEmpty()
        val hasAudio = !audio.isNullOrEmpty()
        val key = when {
            hasVideo && hasAudio -> "CAMERA_MICROPHONE"
            hasVideo -> "CAMERA"
            else -> "MICROPHONE"
        }
        val selectedVideo = video?.firstOrNull()
        val selectedAudio = audio?.firstOrNull()

        val saved = permissionDecisionLookup?.invoke(domain, key)
        if (saved == "DENY") {
            callback.reject()
            return
        }
        if (saved == "ALLOW") {
            callback.grant(selectedVideo, selectedAudio)
            return
        }

        val (label, reason) = permissionTypeLabel(key)
        enqueue(
            ActiveWebPrompt.SitePermission(
                id = java.util.UUID.randomUUID().toString(),
                domain = domain,
                permissionKey = key,
                permissionLabel = label,
                reason = "$domain $reason",
                onAllow = { remember ->
                    if (remember) permissionDecisionSaver?.invoke(domain, key, "ALLOW")
                    callback.grant(selectedVideo, selectedAudio)
                },
                onDeny = { remember ->
                    if (remember) permissionDecisionSaver?.invoke(domain, key, "DENY")
                    callback.reject()
                }
            )
        )
    }

    fun promptExternalAppLaunch(uri: String, sourceHost: String) {
        val domain = sourceHost.trim().lowercase().ifBlank {
            runCatching { android.net.Uri.parse(uri).host?.lowercase().orEmpty() }.getOrDefault("app")
        }
        val scheme = runCatching { android.net.Uri.parse(uri).scheme?.lowercase().orEmpty() }.getOrDefault("app")
        val saved = externalAppPreferenceLookup?.invoke(domain)
        if (saved == true) {
            externalUriLauncher?.invoke(uri)
            return
        }
        if (saved == false) {
            return
        }
        enqueue(
            ActiveWebPrompt.ExternalAppLaunch(
                id = java.util.UUID.randomUUID().toString(),
                domain = domain,
                uri = uri,
                scheme = scheme,
                onConfirm = { remember ->
                    if (remember) externalAppPreferenceSaver?.invoke(domain, true)
                    externalUriLauncher?.invoke(uri)
                },
                onCancel = {
                    // Keep browsing in Zen
                }
            )
        )
    }
}
