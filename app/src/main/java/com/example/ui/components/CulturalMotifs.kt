package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.TulsiGreen
import com.example.ui.theme.TurmericAccent
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Subtle rotating lotus mandala motif evoking peaceful Maharashtrian mornings.
 */
@Composable
fun MandalaBackdrop(
    modifier: Modifier = Modifier,
    color: Color = SaffronPrimary.copy(alpha = 0.08f)
) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val maxRadius = size.minDimension / 2f
        val strokeThin = Stroke(width = 1.6f)

        drawCircle(color = color, radius = maxRadius * 0.96f, center = center, style = strokeThin)
        drawCircle(color = color, radius = maxRadius * 0.78f, center = center, style = strokeThin)
        drawCircle(color = color, radius = maxRadius * 0.56f, center = center, style = strokeThin)

        val petals = 12
        for (i in 0 until petals) {
            val angle = i * (360f / petals)
            rotate(degrees = angle, pivot = center) {
                val petalPath = Path().apply {
                    moveTo(center.x, center.y - maxRadius * 0.56f)
                    quadraticTo(
                        center.x + maxRadius * 0.14f,
                        center.y - maxRadius * 0.78f,
                        center.x,
                        center.y - maxRadius * 0.95f
                    )
                    quadraticTo(
                        center.x - maxRadius * 0.14f,
                        center.y - maxRadius * 0.78f,
                        center.x,
                        center.y - maxRadius * 0.56f
                    )
                    close()
                }
                drawPath(path = petalPath, color = color, style = strokeThin)
            }
        }
    }
}

/**
 * Warm brass diya (निरांजन / दिवा) motif with a softly breathing flame.
 */
@Composable
fun WarmDiyaIcon(
    modifier: Modifier = Modifier,
    primaryColor: Color = SaffronPrimary,
    accentColor: Color = TurmericAccent
) {
    val infiniteTransition = rememberInfiniteTransition(label = "diya_flame")
    val flicker by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flame_flicker"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f

        // Soft ambient glow halo behind flame
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accentColor.copy(alpha = 0.45f), Color.Transparent),
                center = Offset(cx, h * 0.34f),
                radius = w * 0.44f * flicker
            ),
            radius = w * 0.44f * flicker,
            center = Offset(cx, h * 0.34f)
        )

        // Outer saffron flame
        val outerFlame = Path().apply {
            moveTo(cx, h * (0.10f / flicker.coerceAtLeast(0.95f)))
            quadraticTo(cx + w * 0.19f, h * 0.36f, cx, h * 0.54f)
            quadraticTo(cx - w * 0.19f, h * 0.36f, cx, h * (0.10f / flicker.coerceAtLeast(0.95f)))
            close()
        }
        drawPath(
            path = outerFlame,
            brush = Brush.verticalGradient(
                colors = listOf(accentColor, primaryColor),
                startY = h * 0.1f,
                endY = h * 0.55f
            )
        )

        // Inner warm core
        val innerFlame = Path().apply {
            moveTo(cx, h * 0.28f)
            quadraticTo(cx + w * 0.08f, h * 0.42f, cx, h * 0.51f)
            quadraticTo(cx - w * 0.08f, h * 0.42f, cx, h * 0.28f)
            close()
        }
        drawPath(path = innerFlame, color = Color(0xFFFFF8D6))

        // Brass lamp bowl
        val bowl = Path().apply {
            moveTo(cx - w * 0.36f, h * 0.58f)
            lineTo(cx + w * 0.36f, h * 0.58f)
            quadraticTo(cx + w * 0.28f, h * 0.84f, cx, h * 0.86f)
            quadraticTo(cx - w * 0.28f, h * 0.84f, cx - w * 0.36f, h * 0.58f)
            close()
        }
        drawPath(path = bowl, color = primaryColor)

        // Rim highlight
        drawOval(
            color = accentColor,
            topLeft = Offset(cx - w * 0.36f, h * 0.54f),
            size = Size(w * 0.72f, h * 0.09f)
        )

        // Base stand
        drawRoundRect(
            color = TulsiGreen.copy(alpha = 0.28f),
            topLeft = Offset(cx - w * 0.20f, h * 0.86f),
            size = Size(w * 0.40f, h * 0.06f)
        )
    }
}

/**
 * Simple serene lotus petal divider icon for headers and completion card.
 */
@Composable
fun LotusMotif(
    modifier: Modifier = Modifier,
    petalColor: Color = SaffronPrimary,
    accentColor: Color = TurmericAccent,
    leafColor: Color = TulsiGreen
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val baseY = h * 0.78f

        // Side tulsi leaves
        val leftLeaf = Path().apply {
            moveTo(cx - w * 0.08f, baseY)
            quadraticTo(cx - w * 0.36f, h * 0.80f, cx - w * 0.46f, h * 0.62f)
            quadraticTo(cx - w * 0.22f, h * 0.64f, cx - w * 0.08f, baseY)
            close()
        }
        drawPath(leftLeaf, leafColor.copy(alpha = 0.82f))

        val rightLeaf = Path().apply {
            moveTo(cx + w * 0.08f, baseY)
            quadraticTo(cx + w * 0.36f, h * 0.80f, cx + w * 0.46f, h * 0.62f)
            quadraticTo(cx + w * 0.22f, h * 0.64f, cx + w * 0.08f, baseY)
            close()
        }
        drawPath(rightLeaf, leafColor.copy(alpha = 0.82f))

        // Lotus petals fan
        val angles = listOf(-46f, -24f, 0f, 24f, 46f)
        angles.forEachIndexed { idx, deg ->
            val len = if (idx == 2) h * 0.60f else if (idx == 1 || idx == 3) h * 0.50f else h * 0.40f
            val widthFactor = if (idx == 2) 0.16f else 0.13f
            rotate(degrees = deg, pivot = Offset(cx, baseY)) {
                val p = Path().apply {
                    moveTo(cx, baseY)
                    quadraticTo(cx + w * widthFactor, baseY - len * 0.55f, cx, baseY - len)
                    quadraticTo(cx - w * widthFactor, baseY - len * 0.55f, cx, baseY)
                    close()
                }
                drawPath(
                    path = p,
                    color = if (idx == 2) petalColor else accentColor.copy(alpha = 0.90f)
                )
            }
        }

        // Warm dot center
        drawCircle(
            color = Color(0xFFFFF8D6),
            radius = w * 0.045f,
            center = Offset(cx, baseY - h * 0.06f)
        )
    }
}

/**
 * Tiny rangoli dot arc used as decorative card accents.
 */
@Composable
fun RangoliDotsAccent(
    modifier: Modifier = Modifier,
    color: Color = TurmericAccent
) {
    Canvas(modifier = modifier) {
        val count = 7
        val cx = size.width / 2f
        val cy = size.height / 2f
        val rx = size.width * 0.44f
        val ry = size.height * 0.34f
        for (i in 0 until count) {
            val angle = (-150.0 + i * (120.0 / (count - 1))) * PI / 180.0
            val x = cx + (cos(angle) * rx).toFloat()
            val y = cy + (sin(angle) * ry).toFloat()
            val r = if (i == count / 2) 5f else 3.2f
            drawCircle(color = color.copy(alpha = 0.7f), radius = r, center = Offset(x, y))
        }
    }
}
