package com.hayalos.launcher

import android.app.ActivityManager
import android.content.Context
import android.provider.Settings
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal enum class HayalMascotMood {
    GREET,
    HARDWARE,
    THEME,
    REMOTE,
    SHIELD,
    NOTIFY,
    MODULES,
    DOWNLOAD,
    HOME,
    CELEBRATE
}

internal fun shouldReduceSetupMotion(context: Context): Boolean {
    val animatorDisabled = runCatching {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }.getOrDefault(false)
    val lowRam = runCatching {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        am?.isLowRamDevice == true
    }.getOrDefault(false)
    return animatorDisabled || lowRam
}

/**
 * Corporate-tech, lightweight Compose Canvas assistant mascot for all 10 HayalOS setup stages.
 * Zero video/bitmap assets; respects system reduced-motion settings and low-RAM devices.
 */
@Composable
internal fun HayalSetupMascot(
    mood: HayalMascotMood,
    accent: Color,
    secondary: Color = Color(0xFFE7C58E),
    downloadProgress: Float = 0f,
    modifier: Modifier = Modifier,
    reduceMotion: Boolean = false
) {
    val ctx = LocalContext.current
    val systemReducedMotion = remember(ctx) { shouldReduceSetupMotion(ctx) }
    val reducedMotion = reduceMotion || systemReducedMotion
    val phase: Float
    val pulse: Float
    val wave: Float
    if (reducedMotion) {
        phase = 0.2f
        pulse = 1f
        wave = 0f
    } else {
        val transition = rememberInfiniteTransition(label = "hayal_mascot")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
            label = "phase"
        )
        val pu by transition.animateFloat(
            initialValue = 0.96f,
            targetValue = 1.04f,
            animationSpec = infiniteRepeatable(tween(2200), RepeatMode.Reverse),
            label = "pulse"
        )
        val w by transition.animateFloat(
            initialValue = -1f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Reverse),
            label = "wave"
        )
        phase = p
        pulse = pu
        wave = w
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val minDim = size.minDimension
        val cx = size.width / 2f
        val cy = size.height / 2f
        val bodyW = minDim * 0.44f
        val bodyH = minDim * 0.36f
        val hoverY = if (reducedMotion) 0f else sin(phase * 2 * PI).toFloat() * (minDim * 0.024f)
        val mascotCenter = Offset(cx, cy + hoverY)

        // Subtle halo orbit ring
        val orbitR = minDim * 0.39f
        drawCircle(
            color = secondary.copy(alpha = 0.18f),
            radius = orbitR * pulse,
            center = mascotCenter,
            style = Stroke(width = 1.4.dp.toPx())
        )
        val activeArcColor = when (mood) {
            HayalMascotMood.THEME -> Brush.sweepGradient(listOf(accent, secondary, Color(0xFF66D1FF), accent))
            HayalMascotMood.SHIELD -> Brush.sweepGradient(listOf(Color(0xFF6EE7B7), secondary, Color(0xFF6EE7B7)))
            HayalMascotMood.NOTIFY -> Brush.sweepGradient(listOf(Color(0xFFFFD166), secondary, Color(0xFFFFD166)))
            HayalMascotMood.MODULES -> Brush.sweepGradient(listOf(Color(0xFF66D1FF), accent, secondary, Color(0xFF66D1FF)))
            HayalMascotMood.CELEBRATE -> Brush.sweepGradient(listOf(secondary, accent, Color(0xFFFFD166), secondary))
            else -> Brush.sweepGradient(listOf(accent.copy(alpha = 0.15f), secondary, accent.copy(alpha = 0.15f)))
        }
        rotate(degrees = phase * 360f, pivot = mascotCenter) {
            drawCircle(
                brush = activeArcColor,
                radius = orbitR,
                center = mascotCenter,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        // Ground shadow
        drawOval(
            color = Color.Black.copy(alpha = 0.28f),
            topLeft = Offset(cx - bodyW * 0.48f, cy + minDim * 0.29f),
            size = Size(bodyW * 0.96f, minDim * 0.07f)
        )

        // Antenna / signal crest
        val antennaTop = Offset(mascotCenter.x, mascotCenter.y - bodyH * 0.72f)
        drawLine(
            color = secondary.copy(alpha = 0.85f),
            start = Offset(mascotCenter.x, mascotCenter.y - bodyH * 0.5f),
            end = antennaTop,
            strokeWidth = 2.2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(
            color = when (mood) {
                HayalMascotMood.THEME -> Color(0xFF66D1FF)
                HayalMascotMood.SHIELD -> Color(0xFF6EE7B7)
                HayalMascotMood.NOTIFY -> Color(0xFFFFD166)
                HayalMascotMood.MODULES -> Color(0xFF7DD3FC)
                HayalMascotMood.DOWNLOAD -> accent
                else -> secondary
            },
            radius = 3.5.dp.toPx() * pulse,
            center = antennaTop
        )

        // Rounded corporate-tech head shell
        val headTopLeft = Offset(mascotCenter.x - bodyW / 2f, mascotCenter.y - bodyH / 2f)
        val headCorner = CornerRadius(bodyH * 0.36f, bodyH * 0.36f)
        drawRoundRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF2E435A), Color(0xFF152333)),
                startY = headTopLeft.y,
                endY = headTopLeft.y + bodyH
            ),
            topLeft = headTopLeft,
            size = Size(bodyW, bodyH),
            cornerRadius = headCorner
        )
        drawRoundRect(
            color = secondary.copy(alpha = 0.78f),
            topLeft = headTopLeft,
            size = Size(bodyW, bodyH),
            cornerRadius = headCorner,
            style = Stroke(width = 1.6.dp.toPx())
        )

        // Inner dark visor
        val visorPad = bodyW * 0.12f
        val visorTopLeft = Offset(headTopLeft.x + visorPad, headTopLeft.y + bodyH * 0.22f)
        val visorSize = Size(bodyW - visorPad * 2f, bodyH * 0.56f)
        drawRoundRect(
            color = Color(0xFF08111B),
            topLeft = visorTopLeft,
            size = visorSize,
            cornerRadius = CornerRadius(visorSize.height * 0.38f, visorSize.height * 0.38f)
        )

        // Eyes (mood expression)
        val eyeColor = when (mood) {
            HayalMascotMood.SHIELD -> Color(0xFF7BE8A6)
            HayalMascotMood.NOTIFY -> Color(0xFFFFD87A)
            HayalMascotMood.MODULES -> Color(0xFF7DD3FC)
            HayalMascotMood.THEME -> Color.hsv((phase * 360f) % 360f, 0.55f, 0.98f)
            HayalMascotMood.CELEBRATE -> Color(0xFFFFD87A)
            else -> secondary
        }
        val eyeY = visorTopLeft.y + visorSize.height * 0.48f
        val eyeOffsetX = visorSize.width * 0.22f
        val eyeR = (visorSize.height * 0.16f).coerceAtLeast(3.dp.toPx())
        val blinking = !reducedMotion && phase in 0.93f..0.97f
        if (mood == HayalMascotMood.CELEBRATE || blinking) {
            listOf(-eyeOffsetX, eyeOffsetX).forEach { dx ->
                drawLine(
                    color = eyeColor,
                    start = Offset(mascotCenter.x + dx - eyeR, eyeY),
                    end = Offset(mascotCenter.x + dx + eyeR, eyeY),
                    strokeWidth = 2.6.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        } else {
            drawCircle(eyeColor, eyeR, Offset(mascotCenter.x - eyeOffsetX, eyeY))
            drawCircle(eyeColor, eyeR, Offset(mascotCenter.x + eyeOffsetX, eyeY))
            drawCircle(Color.White.copy(alpha = 0.85f), eyeR * 0.32f, Offset(mascotCenter.x - eyeOffsetX - eyeR * 0.25f, eyeY - eyeR * 0.25f))
            drawCircle(Color.White.copy(alpha = 0.85f), eyeR * 0.32f, Offset(mascotCenter.x + eyeOffsetX - eyeR * 0.25f, eyeY - eyeR * 0.25f))
        }

        // Mood-specific prop for each of the 10 setup chapters
        val propCenter = Offset(mascotCenter.x + bodyW * 0.64f, mascotCenter.y + bodyH * 0.16f)
        when (mood) {
            HayalMascotMood.GREET -> {
                val angle = wave * 18f
                rotate(angle, pivot = Offset(mascotCenter.x + bodyW * 0.48f, mascotCenter.y + bodyH * 0.12f)) {
                    drawLine(
                        color = secondary,
                        start = Offset(mascotCenter.x + bodyW * 0.50f, mascotCenter.y + bodyH * 0.12f),
                        end = Offset(mascotCenter.x + bodyW * 0.72f, mascotCenter.y - bodyH * 0.16f),
                        strokeWidth = 3.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawCircle(secondary, 4.dp.toPx(), Offset(mascotCenter.x + bodyW * 0.74f, mascotCenter.y - bodyH * 0.18f))
                }
            }
            HayalMascotMood.HARDWARE -> {
                // Radar scanning pulse + sweep line across head
                val scanR = minDim * (0.14f + phase * 0.14f)
                drawCircle(
                    color = accent.copy(alpha = (1f - phase) * 0.65f),
                    radius = scanR,
                    center = mascotCenter,
                    style = Stroke(width = 1.8.dp.toPx())
                )
                val sweepY = visorTopLeft.y + visorSize.height * (0.15f + (sin(phase * 2 * PI).toFloat() * 0.5f + 0.5f) * 0.7f)
                drawLine(
                    color = accent.copy(alpha = 0.75f),
                    start = Offset(visorTopLeft.x + 4.dp.toPx(), sweepY),
                    end = Offset(visorTopLeft.x + visorSize.width - 4.dp.toPx(), sweepY),
                    strokeWidth = 1.8.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            HayalMascotMood.THEME -> {
                // Color swatches + moving brush stroke
                val swatchColors = listOf(Color(0xFF38BDF8), Color(0xFFE7C58E), Color(0xFFF472B6), Color(0xFF34D399))
                swatchColors.forEachIndexed { idx, col ->
                    val a = ((phase * 360f) + idx * 90f) * PI / 180.0
                    val pt = Offset(
                        mascotCenter.x + (cos(a) * orbitR * 0.92f).toFloat(),
                        mascotCenter.y + (sin(a) * orbitR * 0.92f).toFloat()
                    )
                    drawCircle(col, 4.5.dp.toPx(), pt)
                }
                rotate(wave * 15f, pivot = propCenter) {
                    drawLine(secondary, propCenter + Offset(-6.dp.toPx(), 6.dp.toPx()), propCenter + Offset(7.dp.toPx(), -7.dp.toPx()), strokeWidth = 2.6.dp.toPx(), cap = StrokeCap.Round)
                    drawCircle(accent, 3.2.dp.toPx(), propCenter + Offset(8.dp.toPx(), -8.dp.toPx()))
                }
            }
            HayalMascotMood.REMOTE -> {
                val d = 5.5.dp.toPx()
                val activeDir = (phase * 4f).toInt() % 4
                drawRoundRect(
                    color = Color(0xFF1F3247),
                    topLeft = propCenter - Offset(d * 2.1f, d * 2.1f),
                    size = Size(d * 4.2f, d * 4.2f),
                    cornerRadius = CornerRadius(d, d)
                )
                listOf(
                    Offset(0f, -d * 1.2f),
                    Offset(d * 1.2f, 0f),
                    Offset(0f, d * 1.2f),
                    Offset(-d * 1.2f, 0f)
                ).forEachIndexed { i, off ->
                    drawCircle(
                        color = if (i == activeDir) secondary else accent.copy(alpha = 0.45f),
                        radius = if (i == activeDir) 3.2.dp.toPx() else 2.2.dp.toPx(),
                        center = propCenter + off
                    )
                }
            }
            HayalMascotMood.SHIELD -> {
                // Shield + tiny padlock center
                val sw = minDim * 0.17f
                val sh = minDim * 0.21f
                val shield = Path().apply {
                    moveTo(propCenter.x, propCenter.y - sh / 2f)
                    lineTo(propCenter.x + sw / 2f, propCenter.y - sh * 0.25f)
                    lineTo(propCenter.x + sw * 0.42f, propCenter.y + sh * 0.22f)
                    lineTo(propCenter.x, propCenter.y + sh / 2f)
                    lineTo(propCenter.x - sw * 0.42f, propCenter.y + sh * 0.22f)
                    lineTo(propCenter.x - sw / 2f, propCenter.y - sh * 0.25f)
                    close()
                }
                drawPath(shield, Color(0xFF1D4D3A))
                drawPath(shield, Color(0xFF7BE8A6), style = Stroke(width = 1.6.dp.toPx()))
                // Padlock body
                drawRoundRect(
                    color = Color(0xFF7BE8A6),
                    topLeft = Offset(propCenter.x - sw * 0.18f, propCenter.y - sh * 0.02f),
                    size = Size(sw * 0.36f, sh * 0.26f),
                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                )
                drawArc(
                    color = Color(0xFF7BE8A6),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(propCenter.x - sw * 0.12f, propCenter.y - sh * 0.20f),
                    size = Size(sw * 0.24f, sh * 0.24f),
                    style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            HayalMascotMood.NOTIFY -> {
                // Swaying notification bell
                rotate(wave * 16f, pivot = propCenter - Offset(0f, minDim * 0.09f)) {
                    val bw = minDim * 0.15f
                    val bh = minDim * 0.15f
                    val bell = Path().apply {
                        moveTo(propCenter.x, propCenter.y - bh * 0.55f)
                        cubicTo(propCenter.x + bw * 0.45f, propCenter.y - bh * 0.45f, propCenter.x + bw * 0.48f, propCenter.y + bh * 0.15f, propCenter.x + bw * 0.6f, propCenter.y + bh * 0.32f)
                        lineTo(propCenter.x - bw * 0.6f, propCenter.y + bh * 0.32f)
                        cubicTo(propCenter.x - bw * 0.48f, propCenter.y + bh * 0.15f, propCenter.x - bw * 0.45f, propCenter.y - bh * 0.45f, propCenter.x, propCenter.y - bh * 0.55f)
                        close()
                    }
                    drawPath(bell, Color(0xFFFFD166))
                    drawCircle(secondary, 2.5.dp.toPx(), Offset(propCenter.x, propCenter.y + bh * 0.42f))
                }
            }
            HayalMascotMood.MODULES -> {
                // Three modular interlocking blocks gently converging
                val gap = (1f - kotlin.math.abs(wave)) * 4.dp.toPx() + 1.5.dp.toPx()
                val bs = minDim * 0.085f
                drawRoundRect(Color(0xFF38BDF8), Offset(propCenter.x - bs - gap, propCenter.y - bs - gap), Size(bs, bs), CornerRadius(3.dp.toPx(), 3.dp.toPx()))
                drawRoundRect(secondary, Offset(propCenter.x + gap, propCenter.y - bs - gap), Size(bs, bs), CornerRadius(3.dp.toPx(), 3.dp.toPx()))
                drawRoundRect(Color(0xFF34D399), Offset(propCenter.x - bs / 2f, propCenter.y + gap), Size(bs, bs), CornerRadius(3.dp.toPx(), 3.dp.toPx()))
            }
            HayalMascotMood.DOWNLOAD -> {
                val barW = bodyW * 0.94f
                val barH = 5.5.dp.toPx()
                val barTopLeft = Offset(mascotCenter.x - barW / 2f, mascotCenter.y + bodyH * 0.62f)
                drawRoundRect(Color.White.copy(alpha = 0.18f), barTopLeft, Size(barW, barH), CornerRadius(barH, barH))
                val fillFraction = downloadProgress.coerceIn(0f, 1f)
                if (fillFraction > 0f) drawRoundRect(secondary, barTopLeft, Size(barW * fillFraction, barH), CornerRadius(barH, barH))
                // Moving data transfer arrow
                val arrowY = propCenter.y - 6.dp.toPx() + (phase * 10.dp.toPx())
                drawLine(accent, Offset(propCenter.x, arrowY - 5.dp.toPx()), Offset(propCenter.x, arrowY + 4.dp.toPx()), strokeWidth = 2.4.dp.toPx(), cap = StrokeCap.Round)
                drawLine(accent, Offset(propCenter.x - 4.dp.toPx(), arrowY), Offset(propCenter.x, arrowY + 4.dp.toPx()), strokeWidth = 2.4.dp.toPx(), cap = StrokeCap.Round)
                drawLine(accent, Offset(propCenter.x + 4.dp.toPx(), arrowY), Offset(propCenter.x, arrowY + 4.dp.toPx()), strokeWidth = 2.4.dp.toPx(), cap = StrokeCap.Round)
            }
            HayalMascotMood.HOME -> {
                // TV screen frame + home roof
                val hw = minDim * 0.17f
                val roof = Path().apply {
                    moveTo(propCenter.x, propCenter.y - hw * 0.62f)
                    lineTo(propCenter.x + hw * 0.62f, propCenter.y - hw * 0.08f)
                    lineTo(propCenter.x - hw * 0.62f, propCenter.y - hw * 0.08f)
                    close()
                }
                drawPath(roof, secondary)
                drawRoundRect(accent, Offset(propCenter.x - hw * 0.44f, propCenter.y - hw * 0.08f), Size(hw * 0.88f, hw * 0.56f), CornerRadius(2.dp.toPx(), 2.dp.toPx()))
                drawRect(Color(0xFF0B1726), Offset(propCenter.x - hw * 0.14f, propCenter.y + hw * 0.16f), Size(hw * 0.28f, hw * 0.32f))
            }
            HayalMascotMood.CELEBRATE -> {
                repeat(8) { i ->
                    val a = ((phase * 180f) + i * 45f) * PI / 180.0
                    val dist = orbitR * (0.85f + (i % 2) * 0.15f)
                    val pt = Offset(mascotCenter.x + (cos(a) * dist).toFloat(), mascotCenter.y + (sin(a) * dist).toFloat())
                    val col = when (i % 3) { 0 -> secondary; 1 -> Color(0xFF7BE8A6); else -> accent }
                    drawCircle(col, 3.dp.toPx(), pt)
                }
            }
        }
    }
}
