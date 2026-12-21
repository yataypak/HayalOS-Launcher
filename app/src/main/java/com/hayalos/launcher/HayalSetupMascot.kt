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
 * Corporate-tech, lightweight Compose Canvas assistant mascot for HayalOS setup.
 * Zero video/bitmap assets; respects system reduced-motion settings and low-RAM devices.
 */
@Composable
internal fun HayalSetupMascot(
    mood: HayalMascotMood,
    accent: Color,
    secondary: Color = Color(0xFFE7C58E),
    downloadProgress: Float = 0f,
    modifier: Modifier = Modifier
) {
    val ctx = LocalContext.current
    val reducedMotion = remember(ctx) { shouldReduceSetupMotion(ctx) }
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

        // Eyes (subtle mood expression)
        val eyeColor = when (mood) {
            HayalMascotMood.SHIELD -> Color(0xFF7BE8A6)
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

        // Mood-specific floating prop beside/below the mascot
        val propCenter = Offset(mascotCenter.x + bodyW * 0.62f, mascotCenter.y + bodyH * 0.18f)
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
                val scanR = minDim * (0.14f + phase * 0.10f)
                drawCircle(
                    color = accent.copy(alpha = (1f - phase) * 0.55f),
                    radius = scanR,
                    center = mascotCenter,
                    style = Stroke(width = 1.6.dp.toPx())
                )
            }
            HayalMascotMood.THEME -> {
                val swatchColors = listOf(Color(0xFF38BDF8), Color(0xFFE7C58E), Color(0xFFF472B6), Color(0xFF34D399))
                swatchColors.forEachIndexed { idx, col ->
                    val a = ((phase * 360f) + idx * 90f) * PI / 180.0
                    val pt = Offset(
                        mascotCenter.x + (cos(a) * orbitR * 0.92f).toFloat(),
                        mascotCenter.y + (sin(a) * orbitR * 0.92f).toFloat()
                    )
                    drawCircle(col, 4.5.dp.toPx(), pt)
                }
            }
            HayalMascotMood.REMOTE -> {
                val d = 5.5.dp.toPx()
                val activeDir = (phase * 4f).toInt() % 4
                listOf(
                    Offset(0f, -d * 1.4f),
                    Offset(d * 1.4f, 0f),
                    Offset(0f, d * 1.4f),
                    Offset(-d * 1.4f, 0f)
                ).forEachIndexed { i, off ->
                    drawCircle(
                        color = if (i == activeDir) secondary else accent.copy(alpha = 0.45f),
                        radius = if (i == activeDir) 3.6.dp.toPx() else 2.6.dp.toPx(),
                        center = propCenter + off
                    )
                }
            }
            HayalMascotMood.SHIELD -> {
                val sw = minDim * 0.16f
                val sh = minDim * 0.19f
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
            }
            HayalMascotMood.DOWNLOAD -> {
                val barW = bodyW * 0.92f
                val barH = 5.dp.toPx()
                val barTopLeft = Offset(mascotCenter.x - barW / 2f, mascotCenter.y + bodyH * 0.62f)
                drawRoundRect(Color.White.copy(alpha = 0.18f), barTopLeft, Size(barW, barH), CornerRadius(barH, barH))
                val fillFraction = if (downloadProgress > 0f) downloadProgress.coerceIn(0.05f, 1f) else (0.18f + (sin(phase * 2 * PI).toFloat() + 1f) * 0.35f)
                drawRoundRect(secondary, barTopLeft, Size(barW * fillFraction, barH), CornerRadius(barH, barH))
            }
            HayalMascotMood.HOME -> {
                val hw = minDim * 0.16f
                val roof = Path().apply {
                    moveTo(propCenter.x, propCenter.y - hw * 0.6f)
                    lineTo(propCenter.x + hw * 0.62f, propCenter.y - hw * 0.05f)
                    lineTo(propCenter.x - hw * 0.62f, propCenter.y - hw * 0.05f)
                    close()
                }
                drawPath(roof, secondary)
                drawRect(accent, Offset(propCenter.x - hw * 0.42f, propCenter.y - hw * 0.05f), Size(hw * 0.84f, hw * 0.56f))
            }
            HayalMascotMood.CELEBRATE -> {
                repeat(6) { i ->
                    val a = ((phase * 180f) + i * 60f) * PI / 180.0
                    val dist = orbitR * (0.85f + (i % 2) * 0.14f)
                    val pt = Offset(mascotCenter.x + (cos(a) * dist).toFloat(), mascotCenter.y + (sin(a) * dist).toFloat())
                    drawCircle(if (i % 2 == 0) secondary else Color(0xFF7BE8A6), 3.dp.toPx(), pt)
                }
            }
        }
    }
}
