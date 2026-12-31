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

