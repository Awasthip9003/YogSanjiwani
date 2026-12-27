package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.data.YogaAnimationType
import com.example.ui.BreathingPhase
import com.example.ui.theme.LavenderAccent
import com.example.ui.theme.PeachGlow
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.TurmericAccent
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Pose-specific serene GPU Canvas energy & breathing guidance layer.
 * Respects play/pause state and playbackSpeed (0.85x vs 1.0x) so motion feels deeply natural
 * and visually reinforces the exact physical action of each asana.
 */
@Composable
fun PoseEnergyOverlay(
    animationType: YogaAnimationType,
    breathingPhase: BreathingPhase,
    isPlaying: Boolean,
    playbackSpeed: Float = 1.0f,
    modifier: Modifier = Modifier
) {
    val speedScale = if (playbackSpeed < 0.95f) 1.25f else 1.0f
    val infinite = rememberInfiniteTransition(label = "pose_energy_loop")

    val flowPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = (3600 * speedScale).toInt(),
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "energy_flow_phase"
    )

    val pulsePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = (2600 * speedScale).toInt(),
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "energy_pulse_phase"
    )

    val activeOpacity by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0.18f,
        animationSpec = tween(420),
        label = "energy_opacity"
    )

    val breathScale by animateFloatAsState(
        targetValue = if (isPlaying) breathingPhase.targetScale else 0.72f,
        animationSpec = tween(
            durationMillis = if (breathingPhase.phaseIndex == 1) 600 else (3400 * speedScale).toInt(),
            easing = FastOutSlowInEasing
        ),
        label = "energy_breath_scale"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val minDim = size.minDimension

        when (animationType) {
            YogaAnimationType.TADASANA,
            YogaAnimationType.SURYA_NAMASKAR -> {
                // Upward rising rose-gold prana motes & soft lift chevrons
                val mint = RoseAccent
                val gold = TurmericAccent
                for (i in 0..5) {
                    val t = (flowPhase + i * 0.17f) % 1f
                    val x = w * (0.18f + (i % 3) * 0.32f) + sin(t * 2f * PI).toFloat() * 14f
                    val y = h * (0.90f - t * 0.78f)
                    val a = sin(t * PI).toFloat() * 0.55f * activeOpacity
                    drawCircle(
                        color = (if (i % 2 == 0) mint else gold).copy(alpha = a),
                        radius = 5f + (i % 2) * 3f,
                        center = Offset(x, y)
                    )
                }
                // Delicate upward stretch chevron guides on left & right margins
                val chevronY = h * (0.72f - flowPhase * 0.34f)
                val chevronA = sin(flowPhase * PI).toFloat() * 0.52f * activeOpacity
                for (sideX in listOf(w * 0.10f, w * 0.90f)) {
                    val path = Path().apply {
                        moveTo(sideX - 14f, chevronY + 12f)
                        lineTo(sideX, chevronY)
                        lineTo(sideX + 14f, chevronY + 12f)
                    }
                    drawPath(
                        path = path,
                        color = mint.copy(alpha = chevronA),
                        style = Stroke(width = 4f, cap = StrokeCap.Round)
                    )
                }
            }

            YogaAnimationType.ASANA_FLOW,
            YogaAnimationType.BACK_RELIEF -> {
                // Warm rising golden sunrise arc echoing chest lift & spinal arch
                val arcRadius = minDim * (0.34f + pulsePhase * 0.12f)
                drawArc(
                    brush = Brush.sweepGradient(
                        listOf(
                            Color.Transparent,
                            TurmericAccent.copy(alpha = 0.38f * activeOpacity),
                            SaffronPrimary.copy(alpha = 0.45f * activeOpacity),
                            Color.Transparent
                        )
                    ),
                    startAngle = 195f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(cx - arcRadius, cy * 1.18f - arcRadius),
                    size = Size(arcRadius * 2f, arcRadius * 2f),
                    style = Stroke(width = 5f, cap = StrokeCap.Round)
                )
                // Gentle floating warmth glow behind shoulder arch
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            TurmericAccent.copy(alpha = 0.22f * activeOpacity * (0.7f + 0.3f * pulsePhase)),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy * 0.85f),
                        radius = minDim * 0.46f
                    ),
                    radius = minDim * 0.46f,
                    center = Offset(cx, cy * 0.85f)
                )
            }

            YogaAnimationType.VAJRASANA,
            YogaAnimationType.CHAIR_YOGA -> {
                // Calm grounded concentric stability rings radiating serenely
                for (ring in 0..2) {
                    val t = (flowPhase + ring * 0.33f) % 1f
                    val r = minDim * (0.18f + t * 0.38f)
                    val a = (1f - t) * 0.32f * activeOpacity
                    drawCircle(
                        color = LavenderAccent.copy(alpha = a),
                        radius = r,
                        center = Offset(cx, cy * 1.05f),
                        style = Stroke(width = 3.5f)
                    )
                }
            }

            YogaAnimationType.MANDUKASANA -> {
                // Soft rhythmic inward-outward breath ring reflecting belly press & forward hinge
                val rx = minDim * (0.28f * breathScale + 0.08f)
                val ry = minDim * (0.19f * breathScale + 0.06f)
                drawOval(
                    color = PeachGlow.copy(alpha = 0.38f * activeOpacity),
                    topLeft = Offset(cx - rx, cy * 1.10f - ry),
                    size = Size(rx * 2f, ry * 2f),
                    style = Stroke(width = 4.5f)
                )
            }

            YogaAnimationType.PRANAYAMA -> {
                // Synchronized Left/Right nostril airflow visualizer!
                val phase = breathingPhase.phaseIndex
                val haloColor = when (phase) {
                    0 -> LavenderAccent
                    1 -> TurmericAccent
                    else -> RoseAccent
                }
                // Expanding / Holding / Contracting breath halo
                val haloR = minDim * 0.42f * breathScale
                drawCircle(
                    color = haloColor.copy(alpha = 0.36f * activeOpacity),
                    radius = haloR,
                    center = Offset(cx, h * 0.44f),
                    style = Stroke(width = 5.5f)
                )
                drawCircle(
                    color = haloColor.copy(alpha = 0.16f * activeOpacity),
                    radius = (haloR * 1.14f).coerceAtMost(minDim * 0.50f),
                    center = Offset(cx, h * 0.44f),
                    style = Stroke(width = 2.5f)
                )

                // Airflow particles on Left side (Inhale) or Right side (Exhale)
                if (phase == 0 || phase == 2) {
                    val isLeftIn = phase == 0
                    for (i in 0..3) {
                        val t = (flowPhase + i * 0.25f) % 1f
                        val startX = if (isLeftIn) cx - minDim * 0.42f else cx + minDim * 0.08f
                        val endX = if (isLeftIn) cx - minDim * 0.08f else cx + minDim * 0.42f
                        val px = startX + (endX - startX) * t
                        val py = h * 0.38f + sin(t * PI * 2f).toFloat() * 14f
                        val pa = sin(t * PI).toFloat() * 0.72f * activeOpacity
                        drawCircle(
                            color = haloColor.copy(alpha = pa),
                            radius = 6f,
                            center = Offset(px, py)
                        )
                    }
                }
            }

            YogaAnimationType.SHAVASANA -> {
                // Slow hypnotic restorative waves gently drifting across the bottom edge
                for (waveIdx in 0..1) {
                    val path = Path()
                    val baseY = h * (0.78f + waveIdx * 0.09f)
                    val amp = 10f + waveIdx * 5f
                    val shift = (flowPhase * 2f * PI).toFloat() + waveIdx * 1.8f
                    var x = 0f
                    path.moveTo(0f, baseY)
                    while (x <= w) {
                        val y = baseY + sin((x / w) * 3f * PI + shift).toFloat() * amp
                        path.lineTo(x, y)
                        x += 12f
                    }
                    drawPath(
                        path = path,
                        color = (if (waveIdx == 0) LavenderAccent else TurmericAccent)
                            .copy(alpha = (0.34f - waveIdx * 0.10f) * activeOpacity),
                        style = Stroke(width = 3.5f, cap = StrokeCap.Round)
                    )
                }
            }

            YogaAnimationType.WARMUP -> {
                // Soft orbital warmth glow encouraging calm shoulder rolls
                val orbitR = minDim * 0.35f
                for (i in 0..1) {
                    val angle = (flowPhase * 2f * PI + i * PI).toFloat()
                    val px = cx + cos(angle) * orbitR
                    val py = cy + sin(angle) * orbitR * 0.6f
                    drawCircle(
                        color = PeachGlow.copy(alpha = 0.42f * activeOpacity),
                        radius = 6.5f,
                        center = Offset(px, py)
                    )
                }
            }

            YogaAnimationType.KAPALBHATI -> {
                // Rhythmic gentle saffron-gold belly pulse representing soft active exhale
                val pulseR = minDim * (0.14f + (sin(flowPhase * 2f * PI).toFloat() * 0.5f + 0.5f) * 0.14f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            SaffronPrimary.copy(alpha = 0.34f * activeOpacity),
                            TurmericAccent.copy(alpha = 0.14f * activeOpacity),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy * 1.12f),
                        radius = pulseR * 1.6f
                    ),
                    radius = pulseR * 1.6f,
                    center = Offset(cx, cy * 1.12f)
                )
                drawCircle(
                    color = PeachGlow.copy(alpha = 0.45f * activeOpacity),
                    radius = pulseR,
                    center = Offset(cx, cy * 1.12f),
                    style = Stroke(width = 4f)
                )
            }

            YogaAnimationType.BHRAMARI -> {
                // Soothing humming-bee concentric sound waves radiating from the crown & temples
                for (ring in 0..2) {
                    val t = (flowPhase + ring * 0.33f) % 1f
                    val r = minDim * (0.12f + t * 0.42f)
                    val a = (1f - t) * 0.42f * activeOpacity
                    val ringColor = if (ring % 2 == 0) LavenderAccent else TurmericAccent
                    drawCircle(
                        color = ringColor.copy(alpha = a),
                        radius = r,
                        center = Offset(cx, h * 0.34f),
                        style = Stroke(width = 3.5f)
                    )
                }
            }

            YogaAnimationType.SUKSHMA_VYAYAM -> {
                // Playful dual orbital sparks evoking gentle joint loosening rotations
                val orbitR = minDim * 0.34f
                for (i in 0..3) {
                    val angle = (flowPhase * 2f * PI + i * (PI / 2f)).toFloat()
                    val px = cx + cos(angle) * orbitR
                    val py = cy + sin(angle) * orbitR * 0.68f
                    val c = when (i % 3) {
                        0 -> PeachGlow
                        1 -> RoseAccent
                        else -> TurmericAccent
                    }
                    drawCircle(
                        color = c.copy(alpha = 0.48f * activeOpacity),
                        radius = 6f,
                        center = Offset(px, py)
                    )
                }
            }
        }
    }
}

/**
 * Compact 3-bar gently animated voice waveform indicator confirming live audio-visual guidance.
 */
@Composable
fun ActiveVoiceEqualizer(
    active: Boolean,
    color: Color = SaffronPrimary,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "voice_eq")
    val bar1 by infinite.animateFloat(
        initialValue = 0.30f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "eq1"
    )
    val bar2 by infinite.animateFloat(
        initialValue = 0.85f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(520, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "eq2"
    )
    val bar3 by infinite.animateFloat(
        initialValue = 0.40f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(380, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "eq3"
    )

    Row(
        modifier = modifier
            .width(16.dp)
            .height(14.dp),
        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf(bar1, bar2, bar3).forEach { fraction ->
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight(if (active) fraction else 0.25f)
                    .clip(CircleShape)
                    .background(if (active) color else color.copy(alpha = 0.45f))
            )
        }
    }
}

/**
 * Smooth animated horizontal progress bar used inside active step cards and poster panels.
 */
@Composable
fun StepProgressBar(
    progress: Float,
    activeColor: Color,
    trackColor: Color = Color.White.copy(alpha = 0.16f),
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(260),
        label = "step_progress_fill"
    )
    Box(
        modifier = modifier
            .height(4.dp)
            .clip(CircleShape)
            .background(trackColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(animatedProgress)
                .clip(CircleShape)
                .background(activeColor)
        )
    }
}
