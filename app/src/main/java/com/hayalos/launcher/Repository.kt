package com.hayalos.launcher

import android.content.Context
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.emptyPreferences
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.net.HttpURLConnection
import java.net.URL

private val Context.hayalDataStore by preferencesDataStore(
    name = "hayalos_settings",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
    produceMigrations = { context ->
        fun migration(name: String, excluded: Set<String> = emptySet()) =
            SharedPreferencesMigration(
                context,
                name,
                context.getSharedPreferences(name, Context.MODE_PRIVATE).all.keys - excluded
            )
        val mainPrefs = context.getSharedPreferences("hayalos_v2", Context.MODE_PRIVATE)
        val storeKeys = mainPrefs.all.keys.filter { key ->
            key in setOf("fav", "hidden", "dock", "app_widgets", LIBRARY_STATE_INITIALIZED) ||
                key.startsWith("cnt.") || key.startsWith("last.") || key.startsWith("name.")
        }.toSet()
        listOf(
            migration("hayalos_v2", storeKeys),
            migration("hayalos_advanced", setOf("pin_hash", "pin_salt", "wallpaper_uri")),
            migration("hayalos_widget_layout", emptySet())
        )
    }
)

enum class DockOrientation { HORIZONTAL, VERTICAL }

class HayalSettingsRepository(private val context: Context) {
    private fun orientationKey(themeId: String) = stringPreferencesKey("dock_orientation_$themeId")
    private val legacyOrientationKey = stringPreferencesKey("dock_orientation")
    private val perThemeKey = booleanPreferencesKey("theme_independent_layouts")
    fun dockOrientation(themeId: String): Flow<DockOrientation> = context.hayalDataStore.data.map {
        runCatching {
            val layout=PremiumHomeLayout.forWindow(themeId,960f,540f)
            val fallback=if(layout.defaultVerticalDock) "VERTICAL"
                else if(layout!=PremiumHomeLayout.CLASSIC) "HORIZONTAL"
                else it[legacyOrientationKey] ?: "HORIZONTAL"
            DockOrientation.valueOf(it[orientationKey(themeId)] ?: fallback)
        }.getOrDefault(DockOrientation.HORIZONTAL)
    }
    val independentLayouts: Flow<Boolean> = context.hayalDataStore.data.map { it[perThemeKey] ?: true }
    suspend fun setDockOrientation(themeId: String, value: DockOrientation) {
        context.hayalDataStore.edit { it[orientationKey(themeId)] = value.name }
    }
    suspend fun setIndependentLayouts(value: Boolean) {
        context.hayalDataStore.edit { it[perThemeKey] = value }
    }

    fun configValues(): Flow<Map<String, Any>> = context.hayalDataStore.data.map { prefs ->
        prefs.asMap().entries.associate { it.key.name to it.value }
    }

    suspend fun setConfigValue(key: String, value: Any, scopedKey: String? = null) {
        context.hayalDataStore.edit { prefs ->
            putConfigValue(prefs, key, value)
            if (scopedKey != null) putConfigValue(prefs, scopedKey, value)
        }
    }

    /** Save stable ID and downgrade-compatible ordinal in the same transaction. */
    suspend fun setThemeSelection(id: String, legacyOrdinal: Int) {
        context.hayalDataStore.edit { prefs ->
            prefs[stringPreferencesKey(ThemeSelectionPolicy.KEY)] = id
            prefs[intPreferencesKey("theme")] = legacyOrdinal
            prefs[booleanPreferencesKey("signatureSkinCatalogV1")] = true
        }
    }

    suspend fun removeConfigValues(keys: Set<String>) {
        context.hayalDataStore.edit { prefs ->
            prefs.asMap().keys.filter { it.name in keys }.forEach { prefs.remove(it) }
        }
    }

    suspend fun setWidgetLayout(themeId: String, order: String, sizes: Map<String, Int>) {
        context.hayalDataStore.edit { prefs ->
            prefs[stringPreferencesKey("widget_order_$themeId")] = order
            sizes.forEach { (key, size) -> prefs[intPreferencesKey("widget_size_${themeId}_$key")] = size.coerceIn(1, 2) }
        }
    }

    private fun putConfigValue(prefs: androidx.datastore.preferences.core.MutablePreferences, key: String, value: Any) {
        when (value) {
            is Boolean -> prefs[booleanPreferencesKey(key)] = value
            is Int -> prefs[intPreferencesKey(key)] = value
            is Long -> prefs[longPreferencesKey(key)] = value
            is Float -> prefs[floatPreferencesKey(key)] = value
            is String -> prefs[stringPreferencesKey(key)] = value
            is Set<*> -> prefs[stringSetPreferencesKey(key)] = value.filterIsInstance<String>().toSet()
        }
    }

    suspend fun restoreConfigValues(values: Map<String, Any>) {
        context.hayalDataStore.edit { prefs ->
            val existing = prefs.asMap().keys.filter { key ->
                key.name in setOf(
                    "palette", "bg", "sort",
                    "anim", "boot", "clock24", "showDate", "showStats", "favFirst", "theme", "signatureSkinCatalogV1",
                    "city", "glass", "focusGrow", "bigText", "note", "brand_name", "brand_mark",
                    "brand_tagline", "lite", "feedRefreshMinutes", "profile", "boot_sound",
                    "sound_profile", "dock_rows", "remote_profile", "child_allowed",
                    "dock_orientation", "theme_independent_layouts"
                ) || key.name.startsWith("module.") || key.name.startsWith("w") || key.name.startsWith("theme.") ||
                    key.name.startsWith("module.") || key.name.startsWith("remote_") || key.name.startsWith("dock_rows.") ||
                    key.name.startsWith("dock_orientation_") || key.name.startsWith("order.") ||
                    key.name.startsWith("visible.") || key.name.startsWith("size.") ||
                    key.name.startsWith("width.") || key.name.startsWith("height.") ||
                    key.name.startsWith("accent.") || key.name.startsWith("shape.") ||
                    key.name.startsWith("surfaceAlpha.") || key.name.startsWith("surfaceEnabled.")
            }
            existing.forEach { prefs.remove(it) }
            values.forEach { (key, value) -> putConfigValue(prefs, key, value) }
        }
    }

    suspend fun resetConfig() {
        context.hayalDataStore.edit { prefs ->
            val remove = prefs.asMap().keys.filter { key ->
                key.name in setOf(
                    "palette", "bg", "sort", "anim", "boot", "clock24", "showDate", "showStats",
                    "favFirst", "theme", "signatureSkinCatalogV1", "city", "glass", "focusGrow", "bigText", "note",
                    "brand_name", "brand_mark", "brand_tagline", "lite", "feedRefreshMinutes",
                    "dock_orientation", "theme_independent_layouts"
                ) || key.name.startsWith("module.") || key.name.startsWith("w") || key.name.startsWith("theme.") ||
                    key.name.startsWith("dock_orientation_")
            }
            remove.forEach { prefs.remove(it) }
        }
    }
}


@Entity(tableName = "app_usage")
data class AppUsageEntity(
    @PrimaryKey val packageName: String,
    val launchCount: Int = 0,
    val lastLaunched: Long = 0L,
    val customName: String = "",
    val favorite: Boolean = false,
    val hidden: Boolean = false,
    val dockPosition: Int = -1
)

@Dao
interface AppUsageDao {
    @Query("SELECT * FROM app_usage")
    suspend fun all(): List<AppUsageEntity>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<AppUsageEntity>)
    @Query("DELETE FROM app_usage")
    suspend fun clear()
    @Transaction
    suspend fun replaceAll(items: List<AppUsageEntity>) {
        clear()
        if (items.isNotEmpty()) upsertAll(items)
    }
}

@Entity(tableName = "feed_cache")
data class FeedCacheEntity(
    @PrimaryKey val cacheKey: String,
    val title: String,
    val subtitle: String,
    val payload: String,
    val fetchedAt: Long
)

@Dao
interface FeedCacheDao {
    @Query("SELECT * FROM feed_cache WHERE cacheKey = :key LIMIT 1")
    suspend fun get(key: String): FeedCacheEntity?
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun put(item: FeedCacheEntity)
    @Query("DELETE FROM feed_cache WHERE fetchedAt < :before")
    suspend fun prune(before: Long)
}

@Database(entities = [FeedCacheEntity::class, AppUsageEntity::class], version = 1, exportSchema = false)
abstract class HayalDatabase : RoomDatabase() {
    abstract fun feedCache(): FeedCacheDao
    abstract fun appUsage(): AppUsageDao
    companion object {
        @Volatile private var instance: HayalDatabase? = null
        fun get(context: Context): HayalDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, HayalDatabase::class.java, "hayalos.db")
                .fallbackToDestructiveMigration()
                .build().also { instance = it }
        }
    }
}
