package com.hayalos.launcher

/** Old catalogue ordinals are decode-only. New choices use stable IDs. */
internal object ThemeSelectionPolicy {
    const val KEY = "theme.selection_id"
    private val previousIds = listOf(
        "midnight",
        "skin-nature",
        "skin-love",
        "skin-islamic",
        "skin-space",
        "skin-light",
        "skin-tech",
        "skin-art",
        "skin-animals",
        "skin-history",
        "skin-gs",
        "skin-fb",
        "skin-bjk",
        "skin-ts",
        "skin-sunset",
        "skin-sea",
        "skin-polar",
        "skin-copper",
        "skin-pearl",
        "skin-mystic",
        "skin-aurora-glass",
        "skin-obsidian-cinema",
        "skin-solar-luxe",
    )
    fun resolve(stableId: String?, legacyIndex: Int, hasLegacyCatalog: Boolean, activeIds: List<String>): Int {
        val selected = stableId ?: if (hasLegacyCatalog) previousIds.getOrNull(legacyIndex) else null
        return (selected?.let { activeIds.indexOf(it) } ?: -1).coerceAtLeast(0)
    }
    fun legacyIndex(id: String): Int = previousIds.indexOf(id).coerceAtLeast(0)
}
