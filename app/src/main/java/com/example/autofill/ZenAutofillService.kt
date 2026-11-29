package com.example.autofill

import android.app.assist.AssistStructure
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.CancellationSignal
import android.provider.Settings
import android.service.autofill.AutofillService
import android.service.autofill.Dataset
import android.service.autofill.FillCallback
import android.service.autofill.FillRequest
import android.service.autofill.FillResponse
import android.service.autofill.SaveCallback
import android.service.autofill.SaveInfo
import android.service.autofill.SaveRequest
import android.text.InputType
import android.view.autofill.AutofillId
import android.view.autofill.AutofillManager
import android.view.autofill.AutofillValue
import android.widget.RemoteViews
import androidx.annotation.RequiresApi
import androidx.room.Room
import com.example.R
import com.example.data.PasswordEntity
import com.example.data.ZenCrypto
import com.example.data.ZenDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@RequiresApi(Build.VERSION_CODES.O)
class ZenAutofillService : AutofillService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    data class ParsedAuthFields(
        val domain: String,
        val usernameId: AutofillId?,
        val passwordId: AutofillId?,
        val usernameValue: String = "",
        val passwordValue: String = ""
    )

    override fun onFillRequest(
        request: FillRequest,
        cancellationSignal: CancellationSignal,
        callback: FillCallback
    ) {
        val context = request.fillContexts.lastOrNull() ?: run {
            callback.onSuccess(null)
            return
        }
        val parsed = extractAuthFields(context.structure, packageName)
        if (parsed.usernameId == null && parsed.passwordId == null) {
            callback.onSuccess(null)
            return
        }

        val job = scope.launch {
            if (cancellationSignal.isCanceled) return@launch
            val db = Room.databaseBuilder(
                applicationContext,
                ZenDatabase::class.java,
                "zen_browser.db"
            ).fallbackToDestructiveMigration(true).build()
            try {
                val domain = parsed.domain.trim().lowercase()
                val matches = if (domain.isNotBlank()) {
                    db.zenDao().getPasswordsForDomain(domain).map {
                        it.copy(password = ZenCrypto.decrypt(it.password))
                    }
                } else {
                    emptyList()
                }
                val responseBuilder = FillResponse.Builder()
                matches.forEach { cred ->
                    val datasetBuilder = Dataset.Builder()
                    var hasAnyField = false
                    parsed.usernameId?.let { uid ->
                        val pres = RemoteViews(packageName, android.R.layout.simple_list_item_1).apply {
                            setTextViewText(android.R.id.text1, "${cred.username.ifBlank { domain }} · Zen")
                        }
                        datasetBuilder.setValue(uid, AutofillValue.forText(cred.username), pres)
                        hasAnyField = true
                    }
                    parsed.passwordId?.let { pid ->
                        val pres = RemoteViews(packageName, android.R.layout.simple_list_item_1).apply {
                            setTextViewText(android.R.id.text1, "•••• (${cred.username.ifBlank { domain }})")
                        }
                        datasetBuilder.setValue(pid, AutofillValue.forText(cred.password), pres)
                        hasAnyField = true
                    }
                    if (hasAnyField) {
                        responseBuilder.addDataset(datasetBuilder.build())
                    }
                }

                val requiredIds = listOfNotNull(parsed.usernameId, parsed.passwordId).toTypedArray()
                if (requiredIds.isNotEmpty() && parsed.passwordId != null) {
                    val saveType = if (parsed.usernameId != null) {
                        SaveInfo.SAVE_DATA_TYPE_USERNAME or SaveInfo.SAVE_DATA_TYPE_PASSWORD
                    } else {
                        SaveInfo.SAVE_DATA_TYPE_PASSWORD
                    }
                    responseBuilder.setSaveInfo(SaveInfo.Builder(saveType, requiredIds).build())
                }

                val built = if (matches.isNotEmpty() || parsed.passwordId != null) responseBuilder.build() else null
                callback.onSuccess(built)
            } catch (_: Throwable) {
                callback.onSuccess(null)
            } finally {
                runCatching { db.close() }
            }
        }
        cancellationSignal.setOnCancelListener { job.cancel() }
    }

    override fun onSaveRequest(request: SaveRequest, callback: SaveCallback) {
        val context = request.fillContexts.lastOrNull() ?: run {
            callback.onFailure("No structure available")
            return
        }
        val parsed = extractAuthFields(context.structure, packageName)
        if (parsed.domain.isBlank() || parsed.passwordValue.isBlank()) {
            callback.onSuccess()
            return
        }
        scope.launch {
            val db = Room.databaseBuilder(
                applicationContext,
                ZenDatabase::class.java,
                "zen_browser.db"
            ).fallbackToDestructiveMigration(true).build()
            try {
                val encrypted = ZenCrypto.encrypt(parsed.passwordValue)
                if (encrypted != null) {
                    val domain = parsed.domain.trim().lowercase()
                    val user = parsed.usernameValue.trim()
                    val existing = db.zenDao().getPasswordsForDomain(domain)
                        .firstOrNull { it.username.equals(user, ignoreCase = true) }
                    val row = existing?.copy(
                        password = encrypted,
                        updatedAt = System.currentTimeMillis()
                    ) ?: PasswordEntity(
                        domain = domain,
                        url = "https://$domain",
                        username = user,
                        password = encrypted
                    )
                    db.zenDao().insertPassword(row)
                }
                callback.onSuccess()
            } catch (e: Throwable) {
                callback.onFailure(e.message)
            } finally {
                runCatching { db.close() }
            }
        }
    }

    companion object {
        fun isAutofillServiceEnabled(context: Context): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
            val mgr = context.getSystemService(AutofillManager::class.java) ?: return false
            return runCatching { mgr.hasEnabledAutofillServices() }.getOrDefault(false)
        }

        fun openSystemAutofillSettings(context: Context): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
            val intent = Intent(Settings.ACTION_REQUEST_SET_AUTOFILL_SERVICE).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            return runCatching {
                context.startActivity(intent)
                true
            }.getOrDefault(false)
        }

        fun extractAuthFields(structure: AssistStructure, fallbackPkg: String): ParsedAuthFields {
            var detectedDomain = ""
            var usernameId: AutofillId? = null
            var passwordId: AutofillId? = null
            var usernameVal = ""
            var passwordVal = ""

            fun visitNode(node: AssistStructure.ViewNode) {
                val webDomain = node.webDomain?.trim()?.lowercase().orEmpty()
                if (webDomain.isNotBlank() && detectedDomain.isBlank()) {
                    detectedDomain = webDomain.removePrefix("www.")
                }

                val hints = node.autofillHints?.map { it.lowercase() }.orEmpty()
                val hintStr = node.hint?.lowercase().orEmpty()
                val idEntry = node.idEntry?.lowercase().orEmpty()
                val inputType = node.inputType
                val textVal = node.autofillValue?.let { if (it.isText) it.textValue?.toString().orEmpty() else "" }.orEmpty()
                val isPasswordInput = (inputType and InputType.TYPE_TEXT_VARIATION_PASSWORD) != 0 ||
                    (inputType and InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD) != 0 ||
                    (inputType and InputType.TYPE_NUMBER_VARIATION_PASSWORD) != 0 ||
                    hints.any { it.contains("password") } ||
                    hintStr.contains("password") ||
                    idEntry.contains("pass")

                val isUsernameInput = hints.any {
                    it.contains("username") || it.contains("email") || it.contains("login")
                } || hintStr.contains("email") || hintStr.contains("user") ||
                    idEntry.contains("email") || idEntry.contains("user") || idEntry.contains("login")

                if (node.autofillId != null) {
                    if (isPasswordInput && passwordId == null) {
                        passwordId = node.autofillId
                        if (textVal.isNotBlank()) passwordVal = textVal
                    } else if (isUsernameInput && !isPasswordInput && usernameId == null) {
                        usernameId = node.autofillId
                        if (textVal.isNotBlank()) usernameVal = textVal
                    }
                }

                for (i in 0 until node.childCount) {
                    visitNode(node.getChildAt(i))
                }
            }

            for (i in 0 until structure.windowNodeCount) {
                val root = structure.getWindowNodeAt(i).rootViewNode
                if (root != null) visitNode(root)
            }

            if (detectedDomain.isBlank()) {
                val componentPkg = structure.activityComponent?.packageName.orEmpty()
                if (componentPkg.isNotBlank() && componentPkg != fallbackPkg) {
                    detectedDomain = componentPkg
                }
            }
            return ParsedAuthFields(
                domain = detectedDomain,
                usernameId = usernameId,
                passwordId = passwordId,
                usernameValue = usernameVal,
                passwordValue = passwordVal
            )
        }
    }
}
