package com.hayalos.launcher

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** One navigation surface for the existing editors; their preferences and controls are retained. */
@Composable
internal fun PersonalizationCenter(ui: UiCtx, apps: List<TvApp>, initialRoute: String, onBack: () -> Unit) {
    val sections = listOf(
        "theme_install" to "Temalar",
        "studio" to "Widget ve yerleşim",
        "icons" to "Simgeler",
        "wallpaper" to "Duvar kâğıdı",
        "ambient_gallery" to "Galeri ve uyku"
    )
    var selected by rememberSaveable(initialRoute) { mutableStateOf(initialRoute) }
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            sections.forEach { (route, title) ->
                FilterChip(
                    selected = selected == route,
                    onClick = { selected = route },
                    modifier = Modifier.hayTvFocusOutline(),
                    label = { Text(title) }
                )
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when (selected) {
                "studio" -> StudioHome(ui, onBack)
                "icons" -> IconStudioPage(ui, apps, onBack)
                "wallpaper" -> WallpaperCenterPage(ui, onBack)
                "ambient_gallery" -> AmbientGallerySettingsPage(ui, onBack)
                else -> ThemeInstallPage(ui, onBack)
            }
        }
    }
}
