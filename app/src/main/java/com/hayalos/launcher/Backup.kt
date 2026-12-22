package com.hayalos.launcher

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

/**
 * Kullanıcı ayarlarının taşınabilir yedeği.
 * PIN, ebeveyn PIN'i, belirteçler (token), OAuth/API anahtarları ve diğer hassas
 * veriler hem dışa aktarma hem geri yükleme sırasında filtrelenir.
 * Geri yükleme yarıda kalır veya başarısız olursa önceki ayarlar geri alınır.
 */
object HayalBackup {
    private const val FORMAT = 1
    private const val HAYBOOK_PREFS = "haybook_library_v1"

    private val protectedExactKeys = setOf(
        "pin_hash",
        "pin_salt",
        "pin_failed_attempts",
        "pin_lock_until",
        "pin_max_attempts",
        "pin_lock_seconds",
        "parental_pin_hash",
        "parental_pin_salt",
        "tmdb_read_token",
        "device_secret",
        "pairing_key",
        "pairing_token",
        "auth_token",
        "refresh_token",
        "access_token",
        "session_token",
        "client_secret",
        "api_key",
        "apikey",
        "private_key",
        "access_key",
        "password",
        "passwd",
        "passphrase",
        "credential",
        "bearer"
    )

    private val sensitiveSubstrings = listOf(
        "secret",
        "token",
        "password",
        "passwd",
        "passphrase",
        "oauth",
        "api_key",
        "apikey",
        "credential",
        "private_key",
        "client_secret",
        "access_key",
        "pairing_key",
        "bearer"
    )

    internal val appearancePreferenceFiles = listOf(
        "hayalos_unified_home",
        "hayalos_top_nav_buttons",
        "hayalos_top_menu_buttons",
        "hayalos_top_icon_appearance",
        "hayalos_theme_element_appearance",
        "hayalos_top_menu_frame",
        "hayalos_shelf_title_appearance",
        "hayalos_shelf_category_labels",
        "hayalos_weather_appearance",
        "hayalos_clock_appearance",
        "hayalos_card_previews",
        "hayalos_continue_shelf",
        "hayalos_iptv_display",
        "hayalos_profile",
        "hayalos_app_center_layout",
        "hayalos_backup_options",
        "hayal_section_switches",
        "hayal_media_detail_lists",
        "hayalos_side_dock",
        "hayalos_news_ticker",
        "hayalos_remote_focus",
        "hayalos_notifications",
        "hayalos_settings_ui",
        "hayalos_network_privacy",
        "hayalos_control_room_profile",
        "hayal_physical_keys",
        "haybook_appearance",
        "haytv_player",
        "haytv_multiview"
    )

    internal fun isSensitiveKey(rawKey: String): Boolean {
        val key = rawKey.lowercase(Locale.US)
        if (key in protectedExactKeys) return true
        if (key.startsWith("pin_") || key.endsWith("_pin") || key.contains("_pin_")) return true
        if (key == "pin") return true
        return sensitiveSubstrings.any { key.contains(it) }
    }

    private fun <T> filterSafe(values: Map<String, T>): Map<String, T> =
        values.filterKeys { !isSensitiveKey(it) }

    private fun snapshotPrefs(prefs: android.content.SharedPreferences): Map<String, Any> {
        val copy = mutableMapOf<String, Any>()
        prefs.all.forEach { (key, value) ->
            when (value) {
                is Set<*> -> copy[key] = value.filterIsInstance<String>().toSet()
                is Any -> copy[key] = value
            }
        }
        return copy
    }

    private fun restoreSnapshot(prefs: android.content.SharedPreferences, snapshot: Map<String, Any>) {
        val editor = prefs.edit().clear()
        applyValues(editor, snapshot)
        editor.commit()
    }

    internal fun keysToRemoveForRestore(
        existingKeys: Set<String>,
        skipKeys: Set<String> = emptySet()
    ): List<String> = existingKeys.filterNot { isSensitiveKey(it) || it in skipKeys }

    private fun replaceNonSensitive(
        prefs: android.content.SharedPreferences,
        incoming: Map<String, Any>,
        skipKeys: Set<String> = emptySet()
    ): Boolean {
        val editor = prefs.edit()
        keysToRemoveForRestore(prefs.all.keys, skipKeys).forEach { editor.remove(it) }
        applyValues(editor, filterSafe(incoming).filterKeys { it !in skipKeys })
        return editor.commit()
    }

    private fun extractHayBookSync(context: Context): Map<String, Any> {
        val raw = context.getSharedPreferences(HAYBOOK_PREFS, Context.MODE_PRIVATE).all
        return raw.filterKeys { key ->
            key != "books" && !isSensitiveKey(key)
        }.mapNotNull { (key, value) ->
            when (value) {
                is Set<*> -> key to value.filterIsInstance<String>().toSet()
                is Any -> key to value
                else -> null
            }
        }.toMap()
    }

    private fun mergeHayBookSync(
        current: Map<String, Any>,
        incoming: Map<String, Any>
    ): Map<String, Any> {
        val safeIncoming = filterSafe(incoming).filterKeys { it != "books" }
        val result = current.toMutableMap()
        val prefixes = listOf(
            "page_", "offset_", "audio_", "opens_", "opened_", "updated_",
            "marks_", "notes_", "age_", "language_", "genre_"
        )
        val bookIds = (current.keys + safeIncoming.keys).mapNotNull { key ->
            prefixes.firstOrNull { key.startsWith(it) }?.let { key.removePrefix(it) }
        }.toSet()

        fun bookTimestamp(map: Map<String, Any>, id: String): Long = maxOf(
            (map["updated_$id"] as? Number)?.toLong() ?: 0L,
            (map["opened_$id"] as? Number)?.toLong() ?: 0L
        )

        bookIds.forEach { id ->
            val localAt = bookTimestamp(current, id)
            val backupAt = bookTimestamp(safeIncoming, id)
            val useBackup = backupAt >= localAt
            prefixes.forEach { prefix ->
                val fullKey = "$prefix$id"
                val backupValue = safeIncoming[fullKey]
                if (useBackup && backupValue != null) {
                    result[fullKey] = backupValue
                } else if (!result.containsKey(fullKey) && backupValue != null) {
                    result[fullKey] = backupValue
                }
            }
        }

        val currentFavs = (current["favorites"] as? Set<*>)?.filterIsInstance<String>()?.toSet().orEmpty()
        val incomingFavs = (safeIncoming["favorites"] as? Set<*>)?.filterIsInstance<String>()?.toSet().orEmpty()
        if (currentFavs.isNotEmpty() || incomingFavs.isNotEmpty()) {
            result["favorites"] = currentFavs + incomingFavs
        }

        val incomingLast = safeIncoming["last"] as? String
        if (!incomingLast.isNullOrBlank()) {
            val currentLast = current["last"] as? String
            val currentLastAt = if (!currentLast.isNullOrBlank()) bookTimestamp(current, currentLast) else 0L
            val incomingLastAt = bookTimestamp(safeIncoming, incomingLast)
            if (currentLast.isNullOrBlank() || incomingLastAt >= currentLastAt) {
                result["last"] = incomingLast
            }
        }

        return result
    }

    fun create(
        context: Context,
        includeWidgets: Boolean = true,
        includePrayer: Boolean = true,
        includeFeedSources: Boolean = true,
        includeUpdates: Boolean = true,
        includeDockAppearance: Boolean = true,
        includeIcons: Boolean = true,
        includeContinueMedia: Boolean = true,
        includeContentUpdates: Boolean = true
    ): String {
        val root = JSONObject()
            .put("application", "com.hayalos.launcher")
            .put("format", FORMAT)
            .put("createdAt", System.currentTimeMillis())
        val main = context.getSharedPreferences("hayalos_v2", Context.MODE_PRIVATE)
        val advanced = context.getSharedPreferences("hayalos_advanced", Context.MODE_PRIVATE)
        val widgets = context.getSharedPreferences("hayalos_widget_layout", Context.MODE_PRIVATE)
        val prayer = context.getSharedPreferences("hayalos_prayer", Context.MODE_PRIVATE)
        val feeds = context.getSharedPreferences("hayalos_feed_sources", Context.MODE_PRIVATE)
        val updates = context.getSharedPreferences("hayalos_update", Context.MODE_PRIVATE)
        val dockAppearance = context.getSharedPreferences("hayalos_dock_appearance", Context.MODE_PRIVATE)
        val icons = context.getSharedPreferences("hayalos_icons", Context.MODE_PRIVATE)
        val continueMedia = context.getSharedPreferences("hayalos_continue", Context.MODE_PRIVATE)
        val contentUpdates = context.getSharedPreferences("hayalos_content_updates", Context.MODE_PRIVATE)
        root.put("launcher", encode(filterSafe(main.all)))
        root.put("advanced", encode(filterSafe(advanced.all)))
        if (includeWidgets) root.put("widgets", encode(filterSafe(widgets.all)))
        if (includePrayer) root.put("prayer", encode(filterSafe(prayer.all)))
        if (includeFeedSources) root.put("feedSources", encode(filterSafe(feeds.all)))
        if (includeUpdates) root.put("updates", encode(filterSafe(updates.all)))
        if (includeDockAppearance) root.put("dockAppearance", encode(filterSafe(dockAppearance.all)))
        if (includeDockAppearance) {
            val appearance = JSONObject()
            appearancePreferenceFiles.forEach { name ->
                val values = filterSafe(context.getSharedPreferences(name, Context.MODE_PRIVATE).all)
                if (values.isNotEmpty()) appearance.put(name, encode(values))
            }
            root.put("appearance", appearance)
        }
        if (includeIcons) root.put("icons", encode(filterSafe(icons.all)))
        if (includeContinueMedia) root.put("continueMedia", encode(filterSafe(continueMedia.all)))
        if (includeContentUpdates) {
            root.put("contentUpdates", encode(filterSafe(contentUpdates.all).filterKeys { it != "last_check" }))
        }
        val haybookData = extractHayBookSync(context)
        if (haybookData.isNotEmpty()) {
            root.put("haybookSync", encode(haybookData))
        }
        val dataStoreValues = runBlocking(Dispatchers.IO) {
            HayalSettingsRepository(context).configValues().first()
        }
        root.put("dataStore", encode(filterSafe(dataStoreValues)))
        return root.toString(2)
    }

    fun restore(context: Context, source: String): Boolean {
        val touchedPrefs = mutableListOf<Pair<android.content.SharedPreferences, Map<String, Any>>>()
        var dataStoreSnapshot: Map<String, Any>? = null
        var mutatedPrefs = false
        var mutatedDataStore = false
        return runCatching {
            // Yedek dosyası bozuk veya beklenmedik büyüklükteyse hiçbir ayara dokunma.
            require(source.isNotBlank() && source.length <= 5 * 1024 * 1024) {
                "Yedek dosyası boş veya 5 MB sınırını aşıyor."
            }
            val root = JSONObject(source)
            require(root.optString("application") == "com.hayalos.launcher") { "Bu dosya HayalOS yedeği değil." }
            require(root.optInt("format", -1) == FORMAT) { "Yedek biçimi desteklenmiyor." }
            require(root.has("launcher") && root.has("advanced")) { "Yedek dosyasında zorunlu ayarlar eksik." }
            val launcher = filterSafe(decode(root.getJSONObject("launcher")))
            val advanced = filterSafe(decode(root.getJSONObject("advanced")))
            require(launcher.isNotEmpty()) { "Yedek dosyasında ana launcher ayarı bulunamadı." }
            val widgets = root.optJSONObject("widgets")?.let(::decode)?.let(::filterSafe).orEmpty()
            val prayer = root.optJSONObject("prayer")?.let(::decode)?.let(::filterSafe).orEmpty()
            val feeds = root.optJSONObject("feedSources")?.let(::decode)?.let(::filterSafe).orEmpty()
            val updates = root.optJSONObject("updates")?.let(::decode)?.let(::filterSafe).orEmpty()
            val dockAppearance = root.optJSONObject("dockAppearance")?.let(::decode)?.let(::filterSafe).orEmpty()
            val appearance = root.optJSONObject("appearance")
            val icons = root.optJSONObject("icons")?.let(::decode)?.let(::filterSafe).orEmpty()
            val continueMedia = root.optJSONObject("continueMedia")?.let(::decode)?.let(::filterSafe).orEmpty()
            val contentUpdates = root.optJSONObject("contentUpdates")?.let(::decode)?.let(::filterSafe).orEmpty()
            val haybookSync = root.optJSONObject("haybookSync")?.let(::decode)?.let(::filterSafe)
            val dataStore = root.optJSONObject("dataStore")?.let(::decode)?.let(::filterSafe).orEmpty()

            val mainPrefs = context.getSharedPreferences("hayalos_v2", Context.MODE_PRIVATE)
            val advancedPrefs = context.getSharedPreferences("hayalos_advanced", Context.MODE_PRIVATE)
            val widgetPrefs = context.getSharedPreferences("hayalos_widget_layout", Context.MODE_PRIVATE)
            val prayerPrefs = context.getSharedPreferences("hayalos_prayer", Context.MODE_PRIVATE)
            val feedPrefs = context.getSharedPreferences("hayalos_feed_sources", Context.MODE_PRIVATE)
            val updatePrefs = context.getSharedPreferences("hayalos_update", Context.MODE_PRIVATE)
            val dockAppearancePrefs = context.getSharedPreferences("hayalos_dock_appearance", Context.MODE_PRIVATE)
            val iconPrefs = context.getSharedPreferences("hayalos_icons", Context.MODE_PRIVATE)
            val continuePrefs = context.getSharedPreferences("hayalos_continue", Context.MODE_PRIVATE)
            val contentUpdatePrefs = context.getSharedPreferences("hayalos_content_updates", Context.MODE_PRIVATE)
            val haybookPrefs = context.getSharedPreferences(HAYBOOK_PREFS, Context.MODE_PRIVATE)

            val appearanceTargets = appearancePreferenceFiles.mapNotNull { name ->
                val values = appearance?.optJSONObject(name)?.let(::decode)?.let(::filterSafe) ?: return@mapNotNull null
                val prefs = context.getSharedPreferences(name, Context.MODE_PRIVATE)
                prefs to values
            }

            // Snapshot every preference file and DataStore before writing anything so partial failures roll back cleanly.
            val allPrefsToSnapshot = buildList {
                add(mainPrefs)
                add(advancedPrefs)
                if (root.has("widgets")) add(widgetPrefs)
                if (root.has("prayer")) add(prayerPrefs)
                if (root.has("feedSources")) add(feedPrefs)
                if (root.has("updates")) add(updatePrefs)
                if (root.has("dockAppearance")) add(dockAppearancePrefs)
                if (root.has("icons")) add(iconPrefs)
                if (root.has("continueMedia")) add(continuePrefs)
                if (root.has("contentUpdates")) add(contentUpdatePrefs)
                if (haybookSync != null) add(haybookPrefs)
                appearanceTargets.forEach { (prefs, _) -> add(prefs) }
            }
            allPrefsToSnapshot.forEach { prefs ->
                touchedPrefs.add(prefs to snapshotPrefs(prefs))
            }
            val repository = HayalSettingsRepository(context)
            dataStoreSnapshot = runBlocking(Dispatchers.IO) { repository.configValues().first() }

            mutatedPrefs = true
            val commits = mutableListOf(
                replaceNonSensitive(mainPrefs, launcher),
                replaceNonSensitive(advancedPrefs, advanced)
            )
            if (root.has("widgets")) {
                commits.add(replaceNonSensitive(widgetPrefs, widgets))
            }
            if (root.has("prayer")) {
                commits.add(replaceNonSensitive(prayerPrefs, prayer))
            }
            if (root.has("feedSources")) {
                commits.add(replaceNonSensitive(feedPrefs, feeds))
            }
            if (root.has("updates")) {
                commits.add(replaceNonSensitive(updatePrefs, updates))
            }
            if (root.has("dockAppearance")) {
                commits.add(replaceNonSensitive(dockAppearancePrefs, dockAppearance))
            }
            appearanceTargets.forEach { (prefs, values) ->
                commits.add(replaceNonSensitive(prefs, values))
            }
            if (root.has("icons")) {
                commits.add(replaceNonSensitive(iconPrefs, icons))
            }
            if (root.has("continueMedia")) {
                commits.add(replaceNonSensitive(continuePrefs, continueMedia))
            }
            if (root.has("contentUpdates")) {
                // Local downloaded catalog files are not part of this JSON; force a fresh check on the restored device.
                commits.add(replaceNonSensitive(contentUpdatePrefs, contentUpdates.filterKeys { it != "last_check" }))
                contentUpdatePrefs.edit().remove("last_check").commit()
            }
            if (haybookSync != null) {
                val currentHayBook = snapshotPrefs(haybookPrefs)
                val mergedHayBook = mergeHayBookSync(currentHayBook, haybookSync)
                commits.add(replaceNonSensitive(haybookPrefs, mergedHayBook, skipKeys = setOf("books")))
            }
            require(commits.all { it }) { "Ayarlar kaydedilirken bir bölüm yazılamadı." }

            runBlocking(Dispatchers.IO) {
                mutatedDataStore = true
                repository.restoreConfigValues(filterSafe(launcher + advanced + dataStore))
                syncLibrary(context, launcher)
            }
            true
        }.getOrElse {
            if (mutatedPrefs) {
                touchedPrefs.forEach { (prefs, snapshot) ->
                    runCatching { restoreSnapshot(prefs, snapshot) }
                }
            }
            val savedDs = dataStoreSnapshot
            if (mutatedDataStore && savedDs != null) {
                runCatching {
                    runBlocking(Dispatchers.IO) {
                        HayalSettingsRepository(context).restoreConfigValues(savedDs)
                    }
                }
            }
            false
        }
    }

    suspend fun syncLibrary(context: Context, values: Map<String, Any>) {
        val hasLibraryData = values.keys.any { key ->
            key in setOf("fav", "hidden", "dock", "app_widgets") ||
                key.startsWith("cnt.") || key.startsWith("last.") || key.startsWith("name.")
        }
        if (!hasLibraryData) return
        val favorites = (values["fav"] as? Set<*>)?.filterIsInstance<String>()?.toSet().orEmpty()
        val hidden = (values["hidden"] as? Set<*>)?.filterIsInstance<String>()?.toSet().orEmpty()
        val dock = (values["dock"] as? String).orEmpty().split(",").filter { it.isNotBlank() }
        val counts = values.filterKeys { it.startsWith("cnt.") }
        val last = values.filterKeys { it.startsWith("last.") }
        val names = values.filterKeys { it.startsWith("name.") }
        val packages = (favorites + hidden + dock +
            counts.keys.map { it.removePrefix("cnt.") } +
            last.keys.map { it.removePrefix("last.") } +
            names.keys.map { it.removePrefix("name.") }).toSet()
        val rows = packages.map { pkg ->
            AppUsageEntity(
                packageName = pkg,
                launchCount = counts["cnt.$pkg"] as? Int ?: 0,
                lastLaunched = last["last.$pkg"] as? Long ?: 0L,
                customName = names["name.$pkg"] as? String ?: "",
                favorite = pkg in favorites,
                hidden = pkg in hidden,
                dockPosition = dock.indexOf(pkg)
            )
        }
        val dao = HayalDatabase.get(context).appUsage()
        dao.clear()
        if (rows.isNotEmpty()) dao.upsertAll(rows)
    }

    private fun encode(values: Map<String, *>): JSONObject {
        val out = JSONObject()
        values.forEach { (key, value) ->
            when (value) {
                is String -> out.put(key, JSONObject().put("type", "string").put("value", value))
                is Boolean -> out.put(key, JSONObject().put("type", "boolean").put("value", value))
                is Int -> out.put(key, JSONObject().put("type", "int").put("value", value))
                is Long -> out.put(key, JSONObject().put("type", "long").put("value", value))
                is Float -> out.put(key, JSONObject().put("type", "float").put("value", value.toDouble()))
                is Set<*> -> out.put(key, JSONObject().put("type", "strings").put("value", JSONArray(value.filterIsInstance<String>())))
            }
        }
        return out
    }

    private fun decode(source: JSONObject): Map<String, Any> {
        val out = mutableMapOf<String, Any>()
        val keys = source.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val item = source.getJSONObject(key)
            when (item.getString("type")) {
                "string" -> out[key] = item.getString("value")
                "boolean" -> out[key] = item.getBoolean("value")
                "int" -> out[key] = item.getInt("value")
                "long" -> out[key] = item.getLong("value")
                "float" -> out[key] = item.getDouble("value").toFloat()
                "strings" -> {
                    val array = item.getJSONArray("value")
                    out[key] = (0 until array.length()).map { array.getString(it) }.toSet()
                }
            }
        }
        return out
    }

    private fun applyValues(editor: android.content.SharedPreferences.Editor, values: Map<String, Any>) {
        values.forEach { (key, value) ->
            when (value) {
                is String -> editor.putString(key, value)
                is Boolean -> editor.putBoolean(key, value)
                is Int -> editor.putInt(key, value)
                is Long -> editor.putLong(key, value)
                is Float -> editor.putFloat(key, value)
                is Set<*> -> editor.putStringSet(key, value.filterIsInstance<String>().toSet())
            }
        }
    }
}
