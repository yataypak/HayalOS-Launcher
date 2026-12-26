package com.hayalos.launcher

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal enum class HayCastApprovedLayout(val themeId: String, val pwaStyle: String, val label: String) {
    NOVA("skin-nova-command", "nova-command", "Nova Command"),
    MOSAIC("skin-mosaic-pro", "mosaic-pro", "Mosaic Pro"),
    IVORY("skin-ivory-lounge", "ivory-lounge", "Ivory Lounge"),
    AURORA_TV("skin-aurora-tv", "mosaic-pro", "Hayal Aurora TV"),
    GOLD_VISTA("skin-gold-vista", "nova-command", "Hayal Gold Vista"),
    NATURE("skin-nature", "mosaic-pro", "Doğa"),
    ISLAMIC("skin-islamic", "nova-command", "İslami"),
    SPACE("skin-space", "orbit", "Uzay"),
    AURORA_GLASS("skin-aurora-glass", "orbit", "Aurora Glass"),
    OBSIDIAN("skin-obsidian-cinema", "3d", "Obsidian Cinema"),
    SOLAR("skin-solar-luxe", "frost", "Solar Luxe"),
    WEB_AURORA("skin-web-aurora-experience", "mosaic-pro", "Aurora Experience"),
    WEB_SIGNATURE("skin-web-signature-studio", "nova-command", "Signature Studio");

    companion object {
        fun forTheme(themeId: String) = entries.firstOrNull { it.themeId == themeId }

        /** Theme hint is public presentation metadata; pairing credentials stay unchanged. */
        fun pairingUrl(raw: String, themeId: String): String {
            val style = forTheme(themeId)?.pwaStyle ?: return raw
            if (raw.isBlank()) return raw
            val base = raw.substringBefore('#')
            val fragment = if ('#' in raw) "#" + raw.substringAfter('#') else ""
            val query = base.substringAfter('?', "").split('&').filter { it.isNotBlank() && it.substringBefore('=') != "style" }
            return base.substringBefore('?') + "?" + (query + "style=$style").joinToString("&") + fragment
        }
    }
}

private data class HayCastConceptPalette(
    val surface: Color, val key: Color, val accent: Color, val line: Color, val ink: Color,
    val muted: Color, val selectedInk: Color
)

private fun HayCastApprovedLayout.palette() = when (this) {
    HayCastApprovedLayout.NOVA -> HayCastConceptPalette(
        Color(0xFF111E2E), Color(0xFF22374E), Color(0xFFE6C47E), Color(0xFF59728D),
        Color(0xFFF7F0DC), Color(0xFFB7C7D6), Color(0xFF172335))
    HayCastApprovedLayout.MOSAIC -> HayCastConceptPalette(
        Color(0xFF142D24), Color(0xFF264638), Color(0xFF86F54C), Color(0xFF548D70),
        Color(0xFFF0FFF2), Color(0xFFC2DCCA), Color(0xFF12301D))
    HayCastApprovedLayout.AURORA_TV -> HayCastConceptPalette(
        Color(0xFF031822), Color(0xFF123541), Color(0xFF28E4F1), Color(0xFF4A8E9D),
        Color(0xFFE9F9FF), Color(0xFF94C4CD), Color(0xFF062B34))
    HayCastApprovedLayout.GOLD_VISTA -> HayCastConceptPalette(
        Color(0xFF17130E), Color(0xFF2B241A), Color(0xFFFFC95B), Color(0xFF947345),
        Color(0xFFFFF2D8), Color(0xFFD6BA91), Color(0xFF241A0C))
    HayCastApprovedLayout.IVORY -> HayCastConceptPalette(
        Color(0xFFFFF8ED), Color(0xFFF0E1CF), Color(0xFF781B35), Color(0xFFC7AC98),
        Color(0xFF3B1823), Color(0xFF70525F), Color(0xFFFFF9EF))
    else -> {
        val theme=Themes.first { it.id == themeId }
        HayCastConceptPalette(tvThemeBackground(theme.id).base, theme.panelFill, theme.hues.a, theme.border1,
            homeInk(theme), homeMuted(theme), if(theme.light) Color.White else Color(0xFF102027))
    }
}

private data class HayCastConceptAction(
    val key: String, val title: String, val description: String, val icon: ImageVector, val invoke: () -> Unit
)

@Composable
internal fun HayCastApprovedPanel(
    layout: HayCastApprovedLayout, compact: Boolean, localReady: Boolean, relayReady: Boolean,
    deviceCount: Int, onPair: () -> Unit, onMirror: () -> Unit, onPwa: () -> Unit, onDevices: () -> Unit
) {
    val p = layout.palette()
    val actions = listOf(
        HayCastConceptAction("pair", "Eşleştir", "QR ve PIN", Icons.Rounded.QrCodeScanner, onPair),
        HayCastConceptAction("mirror", "Yansıt", "Ekran aktarımı", Icons.Rounded.Cast, onMirror),
        HayCastConceptAction("pwa", "Telefon Kumandası", "PWA • HTTPS", Icons.Rounded.PhoneAndroid, onPwa),
        HayCastConceptAction("devices", "Cihazlar", "$deviceCount eşleşme", Icons.Rounded.Devices, onDevices)
    )
    val radius = when (layout) {
        HayCastApprovedLayout.NOVA -> 9.dp
        HayCastApprovedLayout.MOSAIC -> 14.dp
        HayCastApprovedLayout.IVORY -> 18.dp
        HayCastApprovedLayout.AURORA_TV -> 14.dp
        HayCastApprovedLayout.GOLD_VISTA -> 10.dp
        else -> premiumControlRadius(Themes.first { it.id == layout.themeId },12.dp)
    }
    val shape = RoundedCornerShape(radius)
    val tileShape = if (layout == HayCastApprovedLayout.IVORY) RoundedCornerShape(24.dp) else shape
    val local = if (localReady) "hazır" else "kapalı"
    val relay = if (relayReady) "bağlı" else "kapalı"
    val status = "Yerel ağ $local  •  HTTPS $relay  •  $deviceCount cihaz"

    @Composable fun statusLine() {
        Text(status, color = p.muted, fontSize = 12.sp, lineHeight = 17.sp)
    }

    @Composable fun actionRows(columns: Int, tileHeight: Dp, showDescription: Boolean) {
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            actions.chunked(columns).forEach { row ->
                Row(Modifier.fillMaxWidth().focusGroup(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    row.forEach { action ->
                        FocusBox(
                            modifier = Modifier.weight(1f).heightIn(min = tileHeight),
                            shape = tileShape, bareSurface = true, showFocusBorder = false,
                            focusKey = "haycast_concept_" + action.key, onClick = action.invoke
                        ) { focused ->
                            Column(
                                Modifier.fillMaxSize()
                                    .background(
                                        if (focused) Brush.verticalGradient(listOf(p.accent, p.accent))
                                        else Brush.verticalGradient(listOf(p.key, p.surface)), tileShape)
                                    .border(if (focused) 2.dp else 1.dp, if (focused) p.accent else p.line, tileShape)
                                    .padding(horizontal = 8.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                val color = if (focused) p.selectedInk else p.ink
                                Icon(action.icon, contentDescription = null, tint = color, modifier = Modifier.size(23.dp))
                                Text(action.title, color = color, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                if (showDescription) Text(action.description, color = if (focused) color else p.muted, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    Column(
        Modifier.fillMaxWidth().background(p.surface, shape)
            .border(1.dp, if (layout == HayCastApprovedLayout.NOVA) p.accent else p.line, shape)
            .padding(if (compact) 12.dp else 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        when (layout) {
            HayCastApprovedLayout.NOVA -> {
                Text("HAYCAST  /  NOVA COMMAND", color = p.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(if (localReady || relayReady) "Kontrol merkezi hazır" else "TV'ni telefona bağla", color = p.ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                statusLine()
                actionRows(if (compact) 2 else 4, 68.dp, true)
            }
            HayCastApprovedLayout.MOSAIC -> {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("MOSAIC PRO • HAYCAST", color = p.accent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(if (localReady || relayReady) "TV hazır" else "Bağlan", color = p.selectedInk, fontSize = 12.sp,
                        modifier = Modifier.background(p.accent, RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 6.dp))
                }
                actionRows(2, 84.dp, true)
                statusLine()
            }
            HayCastApprovedLayout.AURORA_TV, HayCastApprovedLayout.GOLD_VISTA -> {
                Text("HAYCAST • ${layout.label.uppercase(java.util.Locale.forLanguageTag("tr"))}", color = p.accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(if (localReady || relayReady) "Kontrol merkezi hazır" else "TV'ni telefona bağla", color = p.ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                statusLine()
                actionRows(if (compact || layout == HayCastApprovedLayout.AURORA_TV) 2 else 4, 74.dp, true)
            }
            HayCastApprovedLayout.IVORY -> {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Rounded.Cast, contentDescription = null, tint = p.accent, modifier = Modifier.size(32.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("HayCast", color = p.accent, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text("IVORY LOUNGE • TV kumandası", color = p.muted, fontSize = 11.sp)
                    }
                }
                statusLine()
                actionRows(if (compact) 2 else 4, 64.dp, false)
            }
            else -> {
                Text("HAYCAST • " + layout.label, color = p.accent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(if (localReady || relayReady) "Kontrol merkezi hazır" else "TV'ni telefona bağla", color = p.ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                statusLine()
                val columns = if(compact || layout in setOf(HayCastApprovedLayout.NATURE, HayCastApprovedLayout.SOLAR, HayCastApprovedLayout.WEB_AURORA)) 2 else 4
                actionRows(columns, if(columns == 2) 76.dp else 64.dp, true)
            }
        }
    }
}
