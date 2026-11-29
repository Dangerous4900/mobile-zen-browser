package com.example.data

import org.json.JSONArray
import org.json.JSONObject

data class ZenProfileBackup(
    val version: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val workspaces: List<WorkspaceEntity> = emptyList(),
    val tabs: List<TabEntity> = emptyList(),
    val shortcuts: List<HomeShortcutEntity> = emptyList(),
    val customSearchEngines: List<CustomSearchEngineEntity> = emptyList(),
    val passwords: List<PasswordEntity> = emptyList(),
    val sitePermissions: List<SitePermissionEntity> = emptyList(),
    val sitePreferences: List<SitePreferenceEntity> = emptyList(),
    val history: List<HistoryEntryEntity> = emptyList(),
    val readingTheme: String = ReadingTheme.DARK.id,
    val readingFontSizeSp: Int = 19,
    val readingFont: String = ReadingFont.SERIF.id,
    val forceDarkWebpages: Boolean = false,
    val pageZoomPercent: Int = 100,
    val autoUnloadMinutes: Int = 0
)

object ZenProfileBackupManager {

    fun encodeToJson(backup: ZenProfileBackup): String {
        val root = JSONObject()
        root.put("format", "zen_browser_backup")
        root.put("version", backup.version)
        root.put("exportedAt", backup.exportedAt)

        root.put("workspaces", JSONArray().apply {
            backup.workspaces.forEach { ws ->
                put(JSONObject().apply {
                    put("id", ws.id)
                    put("name", ws.name)
                    put("iconKey", ws.iconKey)
                    put("accentThemeId", ws.accentThemeId)
                    put("sortOrder", ws.sortOrder)
                    put("isPrivate", ws.isPrivate)
                    put("containerId", ws.containerId)
                    put("isContainerIsolated", ws.isContainerIsolated)
                })
            }
        })

        root.put("tabs", JSONArray().apply {
            backup.tabs.filter { !it.isPrivate }.forEach { t ->
                put(JSONObject().apply {
                    put("id", t.id)
                    put("workspaceId", t.workspaceId)
                    put("title", t.title)
                    put("url", t.url)
                    put("isPinned", t.isPinned)
                    put("isEssential", t.isEssential)
                    put("isBookmarked", t.isBookmarked)
                    put("isUnloaded", t.isUnloaded)
                    put("sortOrder", t.sortOrder)
                    put("lastAccessed", t.lastAccessed)
                    put("folderName", t.folderName)
                })
            }
        })

        root.put("shortcuts", JSONArray().apply {
            backup.shortcuts.forEach { sc ->
                put(JSONObject().apply {
                    put("id", sc.id)
                    put("title", sc.title)
                    put("url", sc.url)
                    put("sortOrder", sc.sortOrder)
                })
            }
        })

        root.put("customSearchEngines", JSONArray().apply {
            backup.customSearchEngines.forEach { se ->
                put(JSONObject().apply {
                    put("id", se.id)
                    put("name", se.name)
                    put("searchUrlTemplate", se.searchUrlTemplate)
                    put("homeDomain", se.homeDomain)
                })
            }
        })

        root.put("passwords", JSONArray().apply {
            backup.passwords.forEach { pw ->
                put(JSONObject().apply {
                    put("id", pw.id)
                    put("domain", pw.domain)
                    put("url", pw.url)
                    put("username", pw.username)
                    put("password", pw.password)
                    put("createdAt", pw.createdAt)
                    put("updatedAt", pw.updatedAt)
                })
            }
        })

        root.put("sitePermissions", JSONArray().apply {
            backup.sitePermissions.forEach { sp ->
                put(JSONObject().apply {
                    put("id", sp.id)
                    put("domain", sp.domain)
                    put("permissionType", sp.permissionType)
                    put("decision", sp.decision)
                    put("updatedAt", sp.updatedAt)
                })
            }
        })

        root.put("sitePreferences", JSONArray().apply {
            backup.sitePreferences.forEach { pref ->
                put(JSONObject().apply {
                    put("domain", pref.domain)
                    if (pref.zoomPercent != null) put("zoomPercent", pref.zoomPercent)
                    if (pref.forceDark != null) put("forceDark", pref.forceDark)
                    if (pref.openExternalApp != null) put("openExternalApp", pref.openExternalApp)
                    put("updatedAt", pref.updatedAt)
                })
            }
        })

        root.put("history", JSONArray().apply {
            backup.history.take(200).forEach { h ->
                put(JSONObject().apply {
                    put("id", h.id)
                    put("url", h.url)
                    put("title", h.title)
                    put("timestamp", h.timestamp)
                })
            }
        })

        root.put("settings", JSONObject().apply {
            put("readingTheme", backup.readingTheme)
            put("readingFontSizeSp", backup.readingFontSizeSp)
            put("readingFont", backup.readingFont)
            put("forceDarkWebpages", backup.forceDarkWebpages)
            put("pageZoomPercent", backup.pageZoomPercent)
            put("autoUnloadMinutes", backup.autoUnloadMinutes)
        })

        return root.toString(2)
    }

    fun decodeFromJson(rawJson: String): ZenProfileBackup? {
        return runCatching {
            val root = JSONObject(rawJson)
            if (root.optString("format") != "zen_browser_backup") return null

            val workspaces = buildList {
                val arr = root.optJSONArray("workspaces") ?: JSONArray()
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val id = o.optString("id")
                    if (id.isBlank()) continue
                    add(
                        WorkspaceEntity(
                            id = id,
                            name = o.optString("name", "Space"),
                            iconKey = o.optString("iconKey", "spa"),
                            accentThemeId = o.optString("accentThemeId", "carbon"),
                            sortOrder = o.optInt("sortOrder", i),
                            isPrivate = o.optBoolean("isPrivate", false),
                            containerId = o.optString("containerId", ""),
                            isContainerIsolated = o.optBoolean("isContainerIsolated", true)
                        )
                    )
                }
            }

            val tabs = buildList {
                val arr = root.optJSONArray("tabs") ?: JSONArray()
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val id = o.optString("id")
                    if (id.isBlank()) continue
                    add(
                        TabEntity(
                            id = id,
                            workspaceId = o.optString("workspaceId", "ws_default"),
                            title = o.optString("title", "Tab"),
                            url = o.optString("url", "zen://home"),
                            isPinned = o.optBoolean("isPinned", false),
                            isEssential = o.optBoolean("isEssential", false),
                            isBookmarked = o.optBoolean("isBookmarked", false),
                            isUnloaded = o.optBoolean("isUnloaded", false),
                            isPrivate = false,
                            sortOrder = o.optInt("sortOrder", i),
                            lastAccessed = o.optLong("lastAccessed", System.currentTimeMillis()),
                            folderName = o.optString("folderName", "")
                        )
                    )
                }
            }

            val shortcuts = buildList {
                val arr = root.optJSONArray("shortcuts") ?: JSONArray()
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val id = o.optString("id")
                    val url = o.optString("url")
                    if (id.isBlank() || url.isBlank()) continue
                    add(
                        HomeShortcutEntity(
                            id = id,
                            title = o.optString("title", url),
                            url = url,
                            sortOrder = o.optInt("sortOrder", i)
                        )
                    )
                }
            }

            val engines = buildList {
                val arr = root.optJSONArray("customSearchEngines") ?: JSONArray()
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val id = o.optString("id")
                    val tmpl = o.optString("searchUrlTemplate")
                    if (id.isBlank() || tmpl.isBlank()) continue
                    add(
                        CustomSearchEngineEntity(
                            id = id,
                            name = o.optString("name", "Custom"),
                            searchUrlTemplate = tmpl,
                            homeDomain = o.optString("homeDomain", "")
                        )
                    )
                }
            }

            val passwords = buildList {
                val arr = root.optJSONArray("passwords") ?: JSONArray()
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val domain = o.optString("domain")
                    val pass = o.optString("password")
                    if (domain.isBlank() || pass.isBlank()) continue
                    add(
                        PasswordEntity(
                            id = o.optString("id").ifBlank { java.util.UUID.randomUUID().toString() },
                            domain = domain,
                            url = o.optString("url", "https://$domain"),
                            username = o.optString("username", ""),
                            password = pass,
                            createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                            updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                        )
                    )
                }
            }

            val sitePerms = buildList {
                val arr = root.optJSONArray("sitePermissions") ?: JSONArray()
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val domain = o.optString("domain")
                    val permType = o.optString("permissionType")
                    val decision = o.optString("decision")
                    if (domain.isBlank() || permType.isBlank() || decision.isBlank()) continue
                    add(
                        SitePermissionEntity(
                            id = o.optString("id").ifBlank { "${domain}::$permType" },
                            domain = domain,
                            permissionType = permType,
                            decision = decision,
                            updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                        )
                    )
                }
            }

            val sitePrefs = buildList {
                val arr = root.optJSONArray("sitePreferences") ?: JSONArray()
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val domain = o.optString("domain")
                    if (domain.isBlank()) continue
                    add(
                        SitePreferenceEntity(
                            domain = domain,
                            zoomPercent = if (o.has("zoomPercent")) o.optInt("zoomPercent") else null,
                            forceDark = if (o.has("forceDark")) o.optBoolean("forceDark") else null,
                            openExternalApp = if (o.has("openExternalApp")) o.optBoolean("openExternalApp") else null,
                            updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                        )
                    )
                }
            }

            val history = buildList {
                val arr = root.optJSONArray("history") ?: JSONArray()
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val url = o.optString("url")
                    if (url.isBlank()) continue
                    add(
                        HistoryEntryEntity(
                            id = o.optString("id").ifBlank { java.util.UUID.randomUUID().toString() },
                            url = url,
                            title = o.optString("title", url),
                            timestamp = o.optLong("timestamp", System.currentTimeMillis())
                        )
                    )
                }
            }

            val settings = root.optJSONObject("settings")
            ZenProfileBackup(
                version = root.optInt("version", 1),
                exportedAt = root.optLong("exportedAt", System.currentTimeMillis()),
                workspaces = workspaces,
                tabs = tabs,
                shortcuts = shortcuts,
                customSearchEngines = engines,
                passwords = passwords,
                sitePermissions = sitePerms,
                sitePreferences = sitePrefs,
                history = history,
                readingTheme = settings?.optString("readingTheme", ReadingTheme.DARK.id) ?: ReadingTheme.DARK.id,
                readingFontSizeSp = settings?.optInt("readingFontSizeSp", 19) ?: 19,
                readingFont = settings?.optString("readingFont", ReadingFont.SERIF.id) ?: ReadingFont.SERIF.id,
                forceDarkWebpages = settings?.optBoolean("forceDarkWebpages", false) ?: false,
                pageZoomPercent = settings?.optInt("pageZoomPercent", 100) ?: 100,
                autoUnloadMinutes = settings?.optInt("autoUnloadMinutes", 0) ?: 0
            )
        }.getOrNull()
    }
}
