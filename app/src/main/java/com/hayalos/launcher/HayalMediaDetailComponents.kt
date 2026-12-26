package com.hayalos.launcher

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import java.util.Locale

internal fun detailTurkishLabel(value: String): String {
    val normalized = value.trim().lowercase(Locale.ROOT)
    return when (normalized) {
        "action" -> "Aksiyon"; "adventure" -> "Macera"; "drama" -> "Dram"; "comedy" -> "Komedi"
        "science fiction", "sci-fi", "sci fi" -> "Bilim Kurgu"; "fantasy" -> "Fantastik"; "thriller" -> "Gerilim"
        "horror" -> "Korku"; "romance" -> "Romantik"; "crime" -> "Suç"; "mystery" -> "Gizem"
        "documentary" -> "Belgesel"; "animation" -> "Animasyon"; "family" -> "Aile"; "history" -> "Tarih"
        "war" -> "Savaş"; "western" -> "Vahşi Batı"; "biography" -> "Biyografi"; "music" -> "Müzik"
        "sport", "sports" -> "Spor"; "reality" -> "Gerçek Yaşam"; "talk show" -> "Sohbet Programı"
        "prerelease" -> "Ön gösterim"; "subscription", "flatrate" -> "Abonelik"; "rent" -> "Kiralama"
        "buy" -> "Satın alma"; "free" -> "Ücretsiz"; "ads" -> "Reklamlı"
        else -> value.replace(Regex("""(?i)\bmin\b"""), "dk")
    }
}

internal fun detailSourceKey(m: MosaicMediaEntry): String =
    listOf(m.sourceId, m.sourceItemId.ifBlank { m.id }, m.packageName, m.intentUri).joinToString("|")

@Composable
internal fun DetailButton(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    primary: Boolean = false,
    focusKey: String = "",
    contentId: String = "",
    focusIndex: Int = -1,
    action: () -> Unit
) {
    val theme = LocalTheme.current
    val accent = theme.hues.a
    val shape = RoundedCornerShape(when(theme.id) {
        "skin-nova-command" -> 10.dp
        "skin-mosaic-pro" -> 16.dp
        "skin-ivory-lounge" -> 8.dp
        else -> 999.dp
    })
    val isIconOnly = label.isBlank()
    FocusBox(
        modifier = modifier
            .heightIn(min = 48.dp)
            .then(if (isIconOnly) Modifier.widthIn(min = 48.dp) else Modifier)
            .testTag(focusKey.ifBlank { "detail_action" }),
        shape = shape,
        bareSurface = true,
        scaleOnFocus = true,
        focusKey = focusKey.ifBlank { buildStableFocusKey("detail_btn", label, contentId) },
        contentId = contentId,
        focusIndex = focusIndex,
        onClick = action
    ) { focused ->
        val surfaceTint = if (theme.light) Color.Black else Color.White
        val bgColor = when {
            primary && focused -> if (theme.light) Color(0xFF0F172A) else Color.White
            primary -> accent
            selected -> accent.copy(alpha = if (focused) 0.36f else 0.22f)
            focused -> surfaceTint.copy(alpha = if (theme.light) 0.14f else 0.20f)
            else -> surfaceTint.copy(alpha = if (theme.light) 0.08f else 0.10f)
        }
        val fgColor = when {
            primary && focused -> if (theme.light) Color.White else Color(0xFF0A0D12)
            primary -> if (accent.luminance() > 0.45f) Color(0xFF0A0D12) else Color.White
            else -> homeInk(theme)
        }
        val borderColor = when {
            focused -> if (theme.light) Color(0xFF0F172A) else Color.White.copy(alpha = 0.92f)
            selected -> accent.copy(alpha = 0.85f)
            primary -> Color.Transparent
            else -> surfaceTint.copy(alpha = 0.16f)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 42.dp)
                .clip(shape)
                .background(bgColor)
                .border(if (focused) 2.dp else 1.dp, borderColor, shape)
                .padding(horizontal = if (isIconOnly) 10.dp else 12.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = label.ifBlank { null }, tint = fgColor, modifier = Modifier.size(18.dp))
            if (label.isNotBlank()) {
                Spacer(Modifier.width(7.dp))
                Text(
                    label,
                    color = fgColor,
                    fontSize = 13.sp,
                    fontWeight = if (primary) FontWeight.Bold else FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
internal fun DetailIconCircle(
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    focusKey: String = "",
    contentId: String = "",
    action: () -> Unit
) {
    val theme = LocalTheme.current
    val accent = theme.hues.a
    val iconShape = when(theme.id) {
        "skin-nova-command" -> RoundedCornerShape(8.dp)
        "skin-mosaic-pro" -> RoundedCornerShape(12.dp)
        "skin-ivory-lounge" -> RoundedCornerShape(6.dp)
        else -> CircleShape
    }
    FocusBox(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .testTag(focusKey.ifBlank { "detail_icon" }),
        shape = iconShape,
        bareSurface = true,
        scaleOnFocus = true,
        focusKey = focusKey.ifBlank { buildStableFocusKey("detail_icon", contentDescription, contentId) },
        contentId = contentId,
        onClick = action
    ) { focused ->
        val surfaceTint = if (theme.light) Color.Black else Color.White
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
                .clip(iconShape)
                .background(
                    when {
                        focused -> surfaceTint.copy(alpha = if (theme.light) 0.18f else 0.24f)
                        selected -> accent.copy(alpha = 0.26f)
                        else -> if (theme.light) Color.White.copy(alpha = 0.78f) else Color.Black.copy(alpha = 0.42f)
                    }
                )
                .border(
                    width = if (focused) 2.dp else 1.dp,
                    color = when {
                        focused -> if (theme.light) Color(0xFF0F172A) else Color.White
                        selected -> accent
                        else -> surfaceTint.copy(alpha = 0.20f)
                    },
                    shape = iconShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = contentDescription,
                tint = if (selected && !focused) accent else homeInk(theme),
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
internal fun DetailTag(label: String, gold: Boolean = false) {
    val theme = LocalTheme.current
    val goldColor = if (theme.light) Color(0xFF9A6700) else Color(0xFFFFCF5C)
    val surfaceTint = if (theme.light) Color.Black else Color.White
    val bg = if (gold) goldColor.copy(alpha = if (theme.light) 0.14f else 0.16f) else surfaceTint.copy(alpha = if (theme.light) 0.07f else 0.09f)
    val border = if (gold) goldColor.copy(alpha = 0.55f) else surfaceTint.copy(alpha = 0.14f)
    val fg = if (gold) goldColor else homeInk(theme).copy(alpha = 0.90f)
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(999.dp))
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (gold) {
            Icon(Icons.Rounded.Star, contentDescription = null, tint = goldColor, modifier = Modifier.size(12.dp))
        }
        Text(label, color = fg, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

@Composable
internal fun DetailSection(title: String, subtitle: String = "", modifier: Modifier = Modifier) {
    val theme = LocalTheme.current
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            title,
            color = homeInk(theme),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.2).sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (subtitle.isNotBlank()) {
            Text(
                subtitle,
                color = homeMuted(theme),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
internal fun DetailTrackLine(title: String, values: List<String>?, checked: Boolean) {
    val theme = LocalTheme.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            title,
            color = homeMuted(theme),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.width(72.dp)
        )
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (values.isNullOrEmpty()) {
                Text(
                    if (checked) "Akışta bildirilmedi" else "Oynatma sırasında belirlenir",
                    fontSize = 11.sp,
                    color = homeMuted(theme)
                )
            } else {
                values.distinct().forEach { DetailTag(detailTurkishLabel(it)) }
            }
        }
    }
}

@Composable
internal fun DetailActorPortraitCard(
    actor: DetailActor,
    index: Int,
    onClick: () -> Unit
) {
    val theme = LocalTheme.current
    val accent = theme.hues.a
    FocusBox(
        modifier = Modifier
            .width(104.dp)
            .height(146.dp),
        shape = RoundedCornerShape(12.dp),
        bareSurface = true,
        scaleOnFocus = true,
        focusKey = "detail_actor_$index",
        contentId = actor.name,
        focusIndex = index,
        onClick = onClick
    ) { focused ->
        val surfaceTint = if (theme.light) Color.Black else Color.White
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(12.dp))
                .background(surfaceTint.copy(alpha = if (focused) 0.14f else 0.05f))
                .border(
                    width = if (focused) 2.dp else 1.dp,
                    color = if (focused) accent else surfaceTint.copy(alpha = 0.10f),
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f)),
                contentAlignment = Alignment.Center
            ) {
                if (actor.image.isNotBlank()) {
                    AsyncImage(
                        model = actor.image,
                        contentDescription = actor.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(Icons.Rounded.Person, contentDescription = null, tint = homeMuted(theme), modifier = Modifier.size(30.dp))
                }
            }
            Text(
                actor.name,
                color = homeInk(theme),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 13.sp
            )
            if (actor.role.isNotBlank()) {
                Text(
                    actor.role,
                    color = homeMuted(theme),
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
internal fun DetailEpisodeCard(
    episode: DetailEpisode,
    index: Int,
    onClick: () -> Unit
) {
    val theme = LocalTheme.current
    val accent = theme.hues.a
    FocusBox(
        modifier = Modifier
            .width(230.dp)
            .height(178.dp),
        shape = RoundedCornerShape(12.dp),
        bareSurface = true,
        scaleOnFocus = true,
        focusKey = "detail_ep_card_${episode.season}_${episode.number}",
        contentId = "${episode.season}x${episode.number}",
        focusIndex = index,
        onClick = onClick
    ) { focused ->
        val surfaceTint = if (theme.light) Color.Black else Color.White
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(12.dp))
                .background(surfaceTint.copy(alpha = if (focused) 0.14f else 0.06f))
                .border(
                    width = if (focused) 2.dp else 1.dp,
                    color = if (focused) accent else surfaceTint.copy(alpha = 0.10f),
                    shape = RoundedCornerShape(12.dp)
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(106.dp)
                    .background(Color.Black.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center
            ) {
                if (episode.image.isNotBlank()) {
                    AsyncImage(
                        model = episode.image,
                        contentDescription = episode.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = Color.White.copy(alpha = 0.55f), modifier = Modifier.size(30.dp))
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.Black.copy(alpha = 0.72f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        "Bölüm ${episode.number}",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Column(
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    episode.title,
                    color = homeInk(theme),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (episode.description.isNotBlank()) {
                    Text(
                        episode.description,
                        color = homeMuted(theme),
                        fontSize = 10.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
internal fun DetailSimilarCard(
    item: MosaicMediaEntry,
    index: Int,
    onClick: () -> Unit
) {
    val theme = LocalTheme.current
    val accent = theme.hues.a
    FocusBox(
        modifier = Modifier
            .width(126.dp)
            .height(210.dp),
        shape = RoundedCornerShape(12.dp),
        bareSurface = true,
        scaleOnFocus = true,
        focusKey = "detail_similar_$index",
        contentId = item.id,
        focusIndex = index,
        onClick = onClick
    ) { focused ->
        val surfaceTint = if (theme.light) Color.Black else Color.White
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(12.dp))
                .background(surfaceTint.copy(alpha = if (focused) 0.14f else 0.05f))
                .border(
                    width = if (focused) 2.dp else 1.dp,
                    color = if (focused) accent else surfaceTint.copy(alpha = 0.10f),
                    shape = RoundedCornerShape(12.dp)
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(166.dp)
                    .background(Color.Black.copy(alpha = 0.45f)),
                contentAlignment = Alignment.Center
            ) {
                if (item.artwork.isNotBlank()) {
                    AsyncImage(
                        model = item.artwork,
                        contentDescription = item.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        if (item.kind == "series") Icons.Rounded.Tv else Icons.Rounded.Movie,
                        contentDescription = null,
                        tint = homeMuted(theme),
                        modifier = Modifier.size(30.dp)
                    )
                }
                if (item.rating.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(5.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.Black.copy(alpha = 0.72f))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(item.rating, color = Color(0xFFFFCF5C), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Column(Modifier.padding(horizontal = 7.dp, vertical = 5.dp)) {
                Text(
                    item.title,
                    color = homeInk(theme),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (item.releaseYear.isNotBlank()) {
                    Text(item.releaseYear, color = homeMuted(theme), fontSize = 9.sp, maxLines = 1)
                }
            }
        }
    }
}

@Composable
internal fun DetailTransportButton(
    icon: ImageVector,
    contentDescription: String,
    focusKey: String,
    tint: Color = Color.Unspecified,
    onDarkSurface: Boolean = false,
    onClick: () -> Unit
) {
    val theme = LocalTheme.current
    val accent = theme.hues.a
    val isDark = onDarkSurface || !theme.light
    val surfaceTint = if (isDark) Color.White else Color.Black
    val resolvedTint = if (tint != Color.Unspecified) tint else if (isDark) Color.White else homeInk(theme)
    FocusBox(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .testTag(focusKey),
        shape = CircleShape,
        bareSurface = true,
        scaleOnFocus = true,
        focusKey = focusKey,
        onClick = onClick
    ) { focused ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(5.dp)
                .clip(CircleShape)
                .background(if (focused) accent.copy(alpha = 0.42f) else surfaceTint.copy(alpha = if (isDark) 0.14f else 0.10f))
                .border(
                    if (focused) 2.dp else 1.dp,
                    if (focused) (if (isDark) Color.White else Color(0xFF0F172A)) else surfaceTint.copy(alpha = 0.18f),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = contentDescription, tint = resolvedTint, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
internal fun DetailGradientSurface(
    backdropUrl: String,
    height: Dp,
    modifier: Modifier = Modifier
) {
    val theme = LocalTheme.current
    val base = if (theme.light) theme.panelFill else theme.hues.b
    Box(modifier = modifier.fillMaxWidth().height(height)) {
        if (backdropUrl.isNotBlank()) {
            AsyncImage(
                model = backdropUrl,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
        Box(
            Modifier.fillMaxSize().background(
                Brush.horizontalGradient(
                    0f to base.copy(alpha = 0.92f),
                    0.50f to base.copy(alpha = 0.54f),
                    1f to base.copy(alpha = 0.20f)
                )
            )
        )
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    0f to base.copy(alpha = 0.44f),
                    0.45f to base.copy(alpha = 0.34f),
                    0.82f to base.copy(alpha = 0.88f),
                    1f to base.copy(alpha = 0.98f)
                )
            )
        )
    }
}
