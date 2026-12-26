package com.hayalos.launcher

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class HayPlayerStyleOption(
    val key: String,
    val title: String,
    val subtitle: String
)

private val hayPlayerStyleOptions = listOf(
    HayPlayerStyleOption(
        key = "classic",
        title = "Klasik",
        subtitle = "Tam ekran video ve alt kontrol çubuğu"
    ),
    HayPlayerStyleOption(
        key = "cinema",
        title = "Cinema Glass",
        subtitle = "Sol dikey kanal listesi • sağ EPG • Akış & Kaydet"
    ),
    HayPlayerStyleOption(
        key = "live_center",
        title = "Canlı Merkez",
        subtitle = "Alt yatay kanal şeridi • sağ canlı yayın akışı"
    ),
    HayPlayerStyleOption("atlas", "Atlas", "Sol liste • sağ içerik bilgisi"),
    HayPlayerStyleOption("prism", "Prism", "Alt kart şeridi • sağ tür menüsü"),
    HayPlayerStyleOption("signature", "Signature", "Sağ içerik mozaiği • solda bilgi"),
    HayPlayerStyleOption("content_adaptive", "İçeriğe Özel", "TV, film, dizi için otomatik panel düzeni")
)

/**
 * TV kumandası (D-pad) ve dokunma uyumlu, HayPlayer arayüz tasarımlarının
 * gerçek Compose düzen önizlemelerini sunan canlı seçici.
 */
@Composable
internal fun HayPlayerVisualStylePicker(
    activeStyle: String,
    theme: AppTheme,
    compact: Boolean,
    onSelect: (String) -> Unit
) {
    val accent = theme.hues.a
    val secondary = theme.hues.b
    val approvedTheme = HayTvApprovedPlayerPolicy.approvedLayout(theme.id)
    val normalized = HayTvApprovedPlayerPolicy.normalize(theme.id, activeStyle)
    val options = if (approvedTheme == null) hayPlayerStyleOptions else listOf(
        HayPlayerStyleOption(
            key = HayTvApprovedPlayerPolicy.THEME_AUTO,
            title = approvedTheme.title,
            subtitle = when (approvedTheme) {
                HayTvApprovedPlayerLayout.NOVA -> "Sağ kanal listesi • alt EPG"
                HayTvApprovedPlayerLayout.MOSAIC -> "Üst kategoriler • alt logo şeridi • sağ araçlar"
                HayTvApprovedPlayerLayout.IVORY -> "Sol kategoriler ve kanallar • sağ EPG • üst kontroller"
            }
        )
    ) + hayPlayerStyleOptions

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp)
            .focusGroup(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Oynatıcı arayüz önizlemesi",
                color = homeInk(theme),
                fontSize = if (compact) 11.sp else 12.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Değişiklik yayın kesilmeden uygulanır",
                color = homeMuted(theme),
                fontSize = 9.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        options.let { row ->
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).focusGroup(),
            horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 10.dp)
        ) {
            row.forEach { option ->
                val selected = normalized == option.key
                val shape = RoundedCornerShape(12.dp)
                FocusBox(
                    modifier = Modifier
                        .width(if (compact) 116.dp else 154.dp)
                        .heightIn(min = 96.dp)
                        .testTag("hayplayer_style_card_${option.key}")
                        .semantics {
                            contentDescription = "${option.title} arayüzü${if (selected) ", seçili" else ""}: ${option.subtitle}"
                        },
                    shape = shape,
                    selected = selected,
                    scaleOnFocus = false,
                    onClick = { onSelect(option.key) }
                ) { focused ->
                    val borderColor = when {
                        focused -> accent
                        selected -> accent.copy(alpha = 0.85f)
                        else -> hayalOutline(theme, false)
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(hayalSurfaceBrush(theme, selected || focused))
                            .border(if (focused || selected) 2.dp else 1.dp, borderColor, shape)
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HayPlayerLayoutMiniPreview(
                            styleKey = if (option.key == HayTvApprovedPlayerPolicy.THEME_AUTO) approvedTheme?.name.orEmpty() else option.key,
                            accent = accent,
                            secondary = secondary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (compact) 46.dp else 54.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = option.title,
                                color = homeInk(theme),
                                fontSize = if (compact) 10.sp else 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Seçili",
                                    tint = accent,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        if (!compact) {
                            Text(
                                text = option.subtitle,
                                color = homeMuted(theme),
                                fontSize = 8.sp,
                                lineHeight = 10.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun HayPlayerLayoutMiniPreview(
    styleKey: String,
    accent: Color,
    secondary: Color,
    modifier: Modifier = Modifier
) {
    val frameShape = RoundedCornerShape(7.dp)
    val videoBrush = Brush.linearGradient(
        listOf(
            Color(0xFF0B1424),
            accent.copy(alpha = 0.24f),
            secondary.copy(alpha = 0.16f),
            Color(0xFF0A101B)
        )
    )
    Box(
        modifier = modifier
            .clip(frameShape)
            .background(videoBrush)
            .border(0.75.dp, Color.White.copy(alpha = 0.16f), frameShape)
            .padding(4.dp)
    ) {
        when (styleKey) {
            "atlas", "signature", "content_adaptive" -> Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                val side: @Composable () -> Unit = {
                    Column(Modifier.weight(.31f).fillMaxHeight().background(Color.Black.copy(alpha = .55f)).padding(2.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        repeat(4) { i -> Box(Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(2.dp))
                            .background(if (i == 1) accent else Color.White.copy(alpha = .22f))) }
                    }
                }
                if (styleKey != "signature") side()
                Column(Modifier.weight(.69f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Box(Modifier.weight(1f).fillMaxWidth().border(.5.dp, Color.White.copy(alpha = .2f))) {
                        Box(Modifier.align(if (styleKey == "atlas") Alignment.TopEnd else Alignment.TopStart)
                            .padding(2.dp).width(18.dp).height(7.dp).background(Color.Black.copy(alpha = .55f)))
                    }
                    Box(Modifier.fillMaxWidth().height(4.dp).background(accent.copy(alpha = .7f)))
                }
                if (styleKey == "signature") side()
            }
            "prism" -> Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    Box(Modifier.weight(.76f).fillMaxHeight())
                    Column(Modifier.weight(.24f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        repeat(4) { i -> Box(Modifier.fillMaxWidth().weight(1f).background(if (i == 0) accent else Color.White.copy(alpha = .20f))) }
                    }
                }
                Row(Modifier.fillMaxWidth().height(8.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    repeat(5) { i -> Box(Modifier.weight(1f).fillMaxHeight().background(if (i == 1) accent else Color.White.copy(alpha = .25f))) }
                }
                Box(Modifier.fillMaxWidth().height(3.dp).background(accent.copy(alpha = .65f)))
            }
            "NOVA" -> Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Box(Modifier.weight(.70f).fillMaxHeight().clip(RoundedCornerShape(3.dp)).background(Color(0xFF162C42)))
                    Column(Modifier.weight(.30f).fillMaxHeight().background(Color(0xFF12263D)).padding(2.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        repeat(4) { idx -> Box(Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(2.dp))
                            .background(if (idx == 0) accent.copy(alpha = .8f) else Color.White.copy(alpha = .22f))) }
                    }
                }
                Row(Modifier.fillMaxWidth().height(6.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Box(Modifier.weight(1f).fillMaxHeight().background(Color.White.copy(alpha = .30f)))
                    Box(Modifier.weight(1f).fillMaxHeight().background(Color.White.copy(alpha = .18f)))
                    Box(Modifier.width(8.dp).fillMaxHeight().background(accent))
                }
            }
            "MOSAIC" -> Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(Modifier.fillMaxWidth().height(5.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    repeat(5) { idx -> Box(Modifier.weight(1f).fillMaxHeight().background(if (idx == 0) accent else Color.White.copy(alpha = .28f))) }
                }
                Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Box(Modifier.weight(.73f).fillMaxHeight().background(Color(0xFF202D47)))
                    Column(Modifier.weight(.27f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        repeat(3) { Box(Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(2.dp)).background(accent.copy(alpha = .45f))) }
                    }
                }
                Row(Modifier.fillMaxWidth().height(8.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    repeat(5) { idx -> Box(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(2.dp))
                        .background(if (idx == 1) accent else Color.White.copy(alpha = .28f))) }
                }
            }
            "IVORY" -> Column(Modifier.fillMaxSize().background(Color(0xFFF8ECDD)).padding(2.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(Modifier.fillMaxWidth().height(5.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    repeat(5) { Box(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(2.dp)).background(Color(0xFF780D2C))) }
                }
                Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    Column(Modifier.weight(.27f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        repeat(4) { idx -> Box(Modifier.weight(1f).fillMaxWidth().background(if (idx == 1) Color(0xFFAC4156) else Color(0xFFEAD1CE))) }
                    }
                    Box(Modifier.weight(.46f).fillMaxHeight().background(Color(0xFF423D35)))
                    Column(Modifier.weight(.27f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Box(Modifier.weight(1f).fillMaxWidth().background(Color(0xFFDCC49F)))
                        Box(Modifier.weight(1f).fillMaxWidth().background(Color(0xFFE8D6BA)))
                    }
                }
            }
            "cinema" -> Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                // Sol dikey kanal listesi (numara + favori göstergesi)
                Column(
                    modifier = Modifier
                        .weight(0.28f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.Black.copy(alpha = 0.56f))
                        .padding(2.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    repeat(4) { idx ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .clip(RoundedCornerShape(2.dp))
                                .background(if (idx == 0) accent.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.12f))
                                .padding(horizontal = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(Modifier.size(3.dp).clip(CircleShape).background(if (idx == 0) Color.White else Color.White.copy(alpha = 0.5f)))
                            Spacer(Modifier.width(2.dp))
                            Box(Modifier.weight(1f).height(2.dp).background(Color.White.copy(alpha = 0.72f)))
                        }
                    }
                }
                // Orta video alanı
                Box(
                    modifier = Modifier
                        .weight(0.46f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(4.dp))
                        .border(0.5.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(4.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Box(Modifier.width(12.dp).height(4.dp).clip(RoundedCornerShape(2.dp)).background(accent))
                        Box(Modifier.width(10.dp).height(4.dp).clip(RoundedCornerShape(2.dp)).background(Color.White.copy(alpha = 0.55f)))
                    }
                }
                // Sağ EPG cam paneli
                Column(
                    modifier = Modifier
                        .weight(0.26f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.Black.copy(alpha = 0.52f))
                        .padding(3.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Box(Modifier.fillMaxWidth(0.75f).height(3.dp).clip(RoundedCornerShape(1.dp)).background(accent.copy(alpha = 0.9f)))
                    Box(Modifier.fillMaxWidth().height(2.dp).background(Color.White.copy(alpha = 0.55f)))
                    Box(Modifier.fillMaxWidth(0.85f).height(2.dp).background(Color.White.copy(alpha = 0.35f)))
                    Spacer(Modifier.weight(1f))
                    Box(Modifier.fillMaxWidth().height(3.dp).clip(CircleShape).background(accent.copy(alpha = 0.65f)))
                }
            }
            "live_center" -> Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    modifier = Modifier.weight(0.70f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    // Geniş video önizleme alanı
                    Box(
                        modifier = Modifier
                            .weight(0.70f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(4.dp))
                            .border(0.5.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(4.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(3.dp)
                                .width(14.dp)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEF4444))
                        )
                    }
                    // Sağ saydam EPG akış paneli
                    Column(
                        modifier = Modifier
                            .weight(0.30f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.Black.copy(alpha = 0.48f))
                            .padding(2.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Box(Modifier.fillMaxWidth(0.7f).height(2.5.dp).background(accent.copy(alpha = 0.9f)))
                        Box(Modifier.fillMaxWidth().height(2.dp).background(Color.White.copy(alpha = 0.52f)))
                        Box(Modifier.fillMaxWidth(0.8f).height(2.dp).background(Color.White.copy(alpha = 0.32f)))
                    }
                }
                // Yatay alt kanal şeridi
                Row(
                    modifier = Modifier.weight(0.30f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    repeat(5) { idx ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(3.dp))
                                .background(if (idx == 1) accent.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.22f))
                                .border(
                                    width = if (idx == 1) 1.dp else 0.dp,
                                    color = Color.White,
                                    shape = RoundedCornerShape(3.dp)
                                )
                        )
                    }
                }
            }
            else -> Box(modifier = Modifier.fillMaxSize()) {
                // Klasik: tam ekran video + alt şeffaf kontrol çubuğu
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(14.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.Black.copy(alpha = 0.62f))
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Box(Modifier.size(6.dp).clip(CircleShape).background(accent))
                    Box(Modifier.weight(1f).height(2.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.35f))) {
                        Box(Modifier.fillMaxWidth(0.45f).fillMaxHeight().background(accent))
                    }
                    Box(Modifier.width(8.dp).height(4.dp).clip(RoundedCornerShape(1.dp)).background(Color.White.copy(alpha = 0.55f)))
                }
            }
        }
    }
}
