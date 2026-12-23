package com.hayalos.launcher

import android.content.Context

internal enum class SettingsViewMode(val label: String) {
    BASIC("Temel"),
    ADVANCED("Gelişmiş")
}

internal data class IndexedSettingRow(
    val tabId: Int,
    val tabLabel: String,
    val title: String,
    val desc: String,
    val value: String,
    val onClick: () -> Unit
)

internal object SettingsCenterStore {
    private const val PREFS = "hayalos_settings_center"
    private const val KEY_MODE = "view_mode"
    private const val KEY_FAVORITES = "favorites"
    private const val KEY_RECENTS = "recent_tabs"
    private const val MAX_RECENTS = 6

    fun viewMode(context: Context): SettingsViewMode {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_MODE, SettingsViewMode.ADVANCED.name)
        return runCatching { SettingsViewMode.valueOf(raw.orEmpty()) }.getOrDefault(SettingsViewMode.ADVANCED)
    }

    fun setViewMode(context: Context, mode: SettingsViewMode) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_MODE, mode.name).apply()
    }

    fun favoriteTabs(context: Context): Set<Int> =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getStringSet(KEY_FAVORITES, emptySet()).orEmpty()
            .mapNotNull { it.toIntOrNull() }
            .toSet()

    fun toggleFavoriteTab(context: Context, tabId: Int): Set<Int> {
        val next = favoriteTabs(context).toMutableSet()
        if (!next.add(tabId)) next.remove(tabId)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putStringSet(KEY_FAVORITES, next.map { it.toString() }.toSet()).apply()
        return next
    }

    fun recentTabs(context: Context): List<Int> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_RECENTS, "").orEmpty()
        return raw.split(',').mapNotNull { it.toIntOrNull() }.distinct().take(MAX_RECENTS)
    }

    fun recordRecentTab(context: Context, tabId: Int): List<Int> {
        val updated = (listOf(tabId) + recentTabs(context).filter { it != tabId }).take(MAX_RECENTS)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_RECENTS, updated.joinToString(",")).apply()
        return updated
    }

    fun pushRecentList(existing: List<Int>, tabId: Int, limit: Int = MAX_RECENTS): List<Int> =
        (listOf(tabId) + existing.filter { it != tabId }).take(limit)

    fun filterRows(
        rows: List<IndexedSettingRow>,
        query: String,
        mode: SettingsViewMode
    ): List<IndexedSettingRow> {
        val q = query.trim()
        val scoped = if (q.isNotEmpty() || mode == SettingsViewMode.ADVANCED) rows else rows.filter { row ->
            !isAdvancedOnlyRow(row.title)
        }
        if (q.isEmpty()) return scoped
        val normQuery = foldForSearch(q)
        return scoped.filter {
            foldForSearch(it.title).contains(normQuery) ||
                foldForSearch(it.desc).contains(normQuery) ||
                foldForSearch(it.value).contains(normQuery) ||
                foldForSearch(it.tabLabel).contains(normQuery)
        }
    }

    private fun foldForSearch(text: String): String {
        val trLocale = java.util.Locale.forLanguageTag("tr-TR")
        val lower = text.lowercase(trLocale)
        return buildString(lower.length) {
            for (ch in lower) {
                append(
                    when (ch) {
                        'ı' -> 'i'
                        'ğ' -> 'g'
                        'ş' -> 's'
                        'ü' -> 'u'
                        'ö' -> 'o'
                        'ç' -> 'c'
                        else -> ch
                    }
                )
            }
        }
    }

    fun isAdvancedOnlyRow(title: String): Boolean {
        val lower = title.lowercase()
        return listOf(
            "geliştirici",
            "çökme ve tanılama",
            "performance lab",
            "yenileme aralığı",
            "hesap eşitleme",
            "yazdırma",
            "veri kullanımı",
            "şeffaflığı",
            "yoğunluğu",
            "kenarlığı",
            "iç boşluğu",
            "köşe yuvarlaklığı",
            "tuş eşleme",
            "tuş test"
        ).any { lower.contains(it) }
    }
}

internal class SettingsUndoEntry(val label: String, val undo: () -> Unit)

internal class SettingsUndoStack(private val maxEntries: Int = 10) {
    private val entries = ArrayDeque<SettingsUndoEntry>()

    fun push(label: String, undo: () -> Unit) {
        entries.addLast(SettingsUndoEntry(label, undo))
        while (entries.size > maxEntries) entries.removeFirst()
    }

    fun popAndUndo(): String? {
        val entry = entries.removeLastOrNull() ?: return null
        entry.undo()
        return entry.label
    }

    fun peekLabel(): String? = entries.lastOrNull()?.label
    val size: Int get() = entries.size
}
