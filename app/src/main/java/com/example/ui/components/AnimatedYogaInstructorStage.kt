package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.PoseVisualSteps
import com.example.data.YogaAnimationType
import com.example.ui.BreathingPhase
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.PeachGlow
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.TurmericAccent
import com.example.ui.theme.yogColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin

private enum class StageViewAngle { FRONT, SIDE }

private enum class PoseExtraVisual {
    NONE,
    UPWARD_ARROWS,
    COBRA_ARCH_ARROW,
    LOWER_HIPS_ARROW,
    FORWARD_FOLD_ARROW,
    PRANAYAMA_LEFT_IN,
    PRANAYAMA_HOLD,
    PRANAYAMA_RIGHT_OUT,
    BHRAMARI_WAVES,
    KAPALBHATI_PULSE,
    SHAVASANA_WAVES,
    SHAVASANA_ROLL_ARROW,
    CHAIR_BACKREST_HINT,
    SHOULDER_ROLL_ARCS,
    WRIST_ROTATION_ARCS,
    ANKLE_SIDE_STRETCH_ARC
}

/**
 * Normalized 2D articulated skeleton for our yoga instructor.
 * Origin (0, 0) = center of the yoga mat surface; negative Y points UP.
 */
private data class PoseRig(
    val view: StageViewAngle,
    // Core torso
    val hipX: Float, val hipY: Float,
    val shoulderLX: Float, val shoulderLY: Float,
    val shoulderRX: Float, val shoulderRY: Float,
    val torsoCtrlX: Float, val torsoCtrlY: Float,
    val headX: Float, val headY: Float,
    val headTiltDeg: Float = 0f,
    // Arms (left/right in canvas coordinates for FRONT; near/far for SIDE)
    val elbowLX: Float, val elbowLY: Float,
    val wristLX: Float, val wristLY: Float,
    val elbowRX: Float, val elbowRY: Float,
    val wristRX: Float, val wristRY: Float,
    // Legs
    val kneeLX: Float, val kneeLY: Float,
    val ankleLX: Float, val ankleLY: Float,
    val footLX: Float, val footLY: Float,
    val kneeRX: Float, val kneeRY: Float,
    val ankleRX: Float, val ankleRY: Float,
    val footRX: Float, val footRY: Float,
    // Expressive properties
    val bellyExpand: Float = 0f,
    val chestLift: Float = 0f,
    val shadowWidth: Float = 0.40f,
    val shadowOffsetX: Float = 0f,
    val showChair: Float = 0f,
    val showCrossedLegs: Float = 0f,
    val palmsJoined: Float = 0f,
    val fistsAtNavel: Float = 0f,
    val showRightHandMudra: Float = 0f,
    val supineRoll: Float = 0f,
    val showTopBun: Boolean = true,
    val sideFacingRight: Boolean = true,
    val extra: PoseExtraVisual = PoseExtraVisual.NONE
)

private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t

private fun lerpRig(a: PoseRig, b: PoseRig, t: Float): PoseRig = PoseRig(
    view = b.view,
    hipX = lerp(a.hipX, b.hipX, t), hipY = lerp(a.hipY, b.hipY, t),
    shoulderLX = lerp(a.shoulderLX, b.shoulderLX, t), shoulderLY = lerp(a.shoulderLY, b.shoulderLY, t),
    shoulderRX = lerp(a.shoulderRX, b.shoulderRX, t), shoulderRY = lerp(a.shoulderRY, b.shoulderRY, t),
    torsoCtrlX = lerp(a.torsoCtrlX, b.torsoCtrlX, t), torsoCtrlY = lerp(a.torsoCtrlY, b.torsoCtrlY, t),
    headX = lerp(a.headX, b.headX, t), headY = lerp(a.headY, b.headY, t),
    headTiltDeg = lerp(a.headTiltDeg, b.headTiltDeg, t),
    elbowLX = lerp(a.elbowLX, b.elbowLX, t), elbowLY = lerp(a.elbowLY, b.elbowLY, t),
    wristLX = lerp(a.wristLX, b.wristLX, t), wristLY = lerp(a.wristLY, b.wristLY, t),
    elbowRX = lerp(a.elbowRX, b.elbowRX, t), elbowRY = lerp(a.elbowRY, b.elbowRY, t),
    wristRX = lerp(a.wristRX, b.wristRX, t), wristRY = lerp(a.wristRY, b.wristRY, t),
    kneeLX = lerp(a.kneeLX, b.kneeLX, t), kneeLY = lerp(a.kneeLY, b.kneeLY, t),
    ankleLX = lerp(a.ankleLX, b.ankleLX, t), ankleLY = lerp(a.ankleLY, b.ankleLY, t),
    footLX = lerp(a.footLX, b.footLX, t), footLY = lerp(a.footLY, b.footLY, t),
    kneeRX = lerp(a.kneeRX, b.kneeRX, t), kneeRY = lerp(a.kneeRY, b.kneeRY, t),
    ankleRX = lerp(a.ankleRX, b.ankleRX, t), ankleRY = lerp(a.ankleRY, b.ankleRY, t),
    footRX = lerp(a.footRX, b.footRX, t), footRY = lerp(a.footRY, b.footRY, t),
    bellyExpand = lerp(a.bellyExpand, b.bellyExpand, t),
    chestLift = lerp(a.chestLift, b.chestLift, t),
    shadowWidth = lerp(a.shadowWidth, b.shadowWidth, t),
    shadowOffsetX = lerp(a.shadowOffsetX, b.shadowOffsetX, t),
    showChair = lerp(a.showChair, b.showChair, t),
    showCrossedLegs = lerp(a.showCrossedLegs, b.showCrossedLegs, t),
    palmsJoined = lerp(a.palmsJoined, b.palmsJoined, t),
    fistsAtNavel = lerp(a.fistsAtNavel, b.fistsAtNavel, t),
    showRightHandMudra = lerp(a.showRightHandMudra, b.showRightHandMudra, t),
    supineRoll = lerp(a.supineRoll, b.supineRoll, t),
    showTopBun = b.showTopBun,
    sideFacingRight = b.sideFacingRight,
    extra = b.extra
)

/**
 * Generates an anatomically clear, continuously living target pose for every
 * YogaAnimationType and sub-step (0 -> 1 -> 2), matching PoseVisualSteps 1:1.
 */
private fun targetRigFor(
    type: YogaAnimationType,
    stepIndex: Int,
    phaseTime: Float,
    breathFactor: Float
): PoseRig {
    val s = stepIndex.coerceIn(0, 2)
    val wave = sin(phaseTime * 2.1f)
    val slowWave = sin(phaseTime * 1.15f)
    val briskWave = sin(phaseTime * 5.2f)
    val breathLift = (breathFactor - 0.72f) * 0.028f

    return when (type) {
        YogaAnimationType.TADASANA,
        YogaAnimationType.SURYA_NAMASKAR -> {
            // Step 0: Stand tall grounded | Step 1: Inhale raise arms overhead & join palms | Step 2: Lift onto toes & stretch tall
            val armRaise = when (s) {
                0 -> (0.06f + slowWave * 0.03f).coerceIn(0f, 1f)
                1 -> (0.58f + (sin(phaseTime * 1.45f) * 0.42f)).coerceIn(0.18f, 1f)
                else -> 1f
            }
            val heelLift = if (s == 2) (0.045f + (slowWave * 0.5f + 0.5f) * 0.04f) else 0f
            val stretch = if (s == 2) 0.025f * (slowWave * 0.5f + 0.5f) else 0f
            val shoulderY = -0.82f - heelLift - breathLift - stretch
            val hipY = -0.49f - heelLift
            val kneeY = -0.25f - heelLift * 0.75f
            val ankleY = -0.02f - heelLift * 0.9f

            // Arc arms smoothly outward -> overhead
            val armAngle = lerp(PI.toFloat() * 0.48f, -PI.toFloat() * 0.46f, armRaise)
            val elbowDist = 0.21f
            val wristDist = 0.41f
            val elbowX = 0.115f + cos(armAngle) * elbowDist
            val elbowY = shoulderY + sin(armAngle) * elbowDist
            val wristBaseX = 0.115f + cos(armAngle) * wristDist
            val wristX = lerp(wristBaseX, 0.022f, (armRaise - 0.65f).coerceAtLeast(0f) / 0.35f)
            val wristY = shoulderY + sin(armAngle) * wristDist

            PoseRig(
                view = StageViewAngle.FRONT,
                hipX = 0f, hipY = hipY,
                shoulderLX = -0.115f, shoulderLY = shoulderY,
                shoulderRX = 0.115f, shoulderRY = shoulderY,
                torsoCtrlX = 0f, torsoCtrlY = (hipY + shoulderY) * 0.5f,
                headX = 0f, headY = shoulderY - 0.135f,
                elbowLX = -elbowX, elbowLY = elbowY,
                wristLX = -wristX, wristLY = wristY,
                elbowRX = elbowX, elbowRY = elbowY,
                wristRX = wristX, wristRY = wristY,
                kneeLX = -0.068f, kneeLY = kneeY,
                ankleLX = -0.068f, ankleLY = ankleY,
                footLX = -0.095f, footLY = -0.01f - heelLift * 0.15f,
                kneeRX = 0.068f, kneeRY = kneeY,
                ankleRX = 0.068f, ankleRY = ankleY,
                footRX = 0.095f, footRY = -0.01f - heelLift * 0.15f,
                chestLift = armRaise * 0.02f,
                shadowWidth = 0.28f - heelLift * 0.8f,
                palmsJoined = if (armRaise > 0.85f) 1f else 0f,
                extra = if (s >= 1) PoseExtraVisual.UPWARD_ARROWS else PoseExtraVisual.NONE
            )
        }

        YogaAnimationType.ASANA_FLOW,
        YogaAnimationType.BACK_RELIEF -> {
            // Side profile Bhujangasana (Cobra): Step 0 flat prone -> Step 1 half chest lift -> Step 2 full graceful Cobra arch!
            val lift = when (s) {
                0 -> 0.06f + (slowWave * 0.5f + 0.5f) * 0.08f
                1 -> 0.42f + (wave * 0.5f + 0.5f) * 0.20f
                else -> 0.88f + (slowWave * 0.5f + 0.5f) * 0.12f
            }
            val shoulderX = lerp(0.18f, 0.26f, lift)
            val shoulderY = lerp(-0.075f, -0.37f, lift) - breathLift * 0.5f
            val hipX = -0.08f
            val hipY = lerp(-0.065f, -0.08f, lift)
            val ctrlX = lerp(0.05f, 0.15f, lift)
            val ctrlY = lerp(-0.07f, -0.14f, lift)
            val headX = shoulderX + lerp(0.13f, 0.05f, lift)
            val headY = shoulderY + lerp(-0.025f, -0.13f, lift)
            val handX = 0.29f
            val elbowX = lerp(0.12f, 0.23f, lift)
            val elbowY = lerp(-0.095f, -0.19f, lift)

            PoseRig(
                view = StageViewAngle.SIDE,
                hipX = hipX, hipY = hipY,
                shoulderLX = shoulderX, shoulderLY = shoulderY,
                shoulderRX = shoulderX, shoulderRY = shoulderY,
                torsoCtrlX = ctrlX, torsoCtrlY = ctrlY,
                headX = headX, headY = headY,
                headTiltDeg = lerp(12f, -24f, lift),
                elbowLX = elbowX - 0.015f, elbowLY = elbowY - 0.01f,
                wristLX = handX - 0.02f, wristLY = -0.02f,
                elbowRX = elbowX, elbowRY = elbowY,
                wristRX = handX, wristRY = -0.02f,
                kneeLX = -0.30f, kneeLY = -0.048f,
                ankleLX = -0.50f, ankleLY = -0.032f,
                footLX = -0.56f, footLY = -0.015f,
                kneeRX = -0.29f, kneeRY = -0.044f,
                ankleRX = -0.49f, ankleRY = -0.028f,
                footRX = -0.55f, footRY = -0.012f,
                shadowWidth = 0.68f,
                shadowOffsetX = -0.08f,
                extra = if (s >= 1) PoseExtraVisual.COBRA_ARCH_ARROW else PoseExtraVisual.NONE
            )
        }

        YogaAnimationType.VAJRASANA -> {
            // Side profile: Step 0 kneel tall -> Step 1 lower hips smoothly onto heels -> Step 2 serene upright seated Vajrasana
            val sit = when (s) {
                0 -> 0.05f + (slowWave * 0.5f + 0.5f) * 0.12f
                1 -> 0.35f + (sin(phaseTime * 1.4f) * 0.5f + 0.5f) * 0.60f
                else -> 1f
            }
            val hipX = lerp(0.05f, -0.10f, sit)
            val hipY = lerp(-0.32f, -0.13f, sit)
            val shoulderX = hipX + 0.02f
            val shoulderY = hipY - 0.36f - breathLift * 0.8f
            val headY = shoulderY - 0.135f
            val wristX = lerp(0.10f, 0.14f, sit)
            val wristY = lerp(hipY + 0.02f, -0.20f, sit)

            PoseRig(
                view = StageViewAngle.SIDE,
                hipX = hipX, hipY = hipY,
                shoulderLX = shoulderX, shoulderLY = shoulderY,
                shoulderRX = shoulderX, shoulderRY = shoulderY,
                torsoCtrlX = hipX - 0.01f, torsoCtrlY = (hipY + shoulderY) * 0.5f,
                headX = shoulderX + 0.01f, headY = headY,
                elbowLX = hipX + 0.02f, elbowLY = shoulderY + 0.19f,
                wristLX = wristX, wristLY = wristY,
                elbowRX = hipX + 0.03f, elbowRY = shoulderY + 0.20f,
                wristRX = wristX + 0.01f, wristRY = wristY,
                kneeLX = 0.18f, kneeLY = -0.05f,
                ankleLX = -0.11f, ankleLY = -0.04f,
                footLX = -0.19f, footLY = -0.02f,
                kneeRX = 0.19f, kneeRY = -0.045f,
                ankleRX = -0.10f, ankleRY = -0.035f,
                footRX = -0.18f, footRY = -0.018f,
                chestLift = if (s == 2) breathLift else 0f,
                shadowWidth = 0.44f,
                shadowOffsetX = 0.02f,
                extra = if (s == 1) PoseExtraVisual.LOWER_HIPS_ARROW else PoseExtraVisual.NONE
            )
        }

        YogaAnimationType.MANDUKASANA -> {
            // Side profile Vajrasana -> fists at navel -> exhale hinge forward looking ahead
            val fold = when (s) {
                0 -> 0f
                1 -> 0.08f * (slowWave * 0.5f + 0.5f)
                else -> 0.72f + (slowWave * 0.5f + 0.5f) * 0.22f
            }
            val fists = when (s) {
                0 -> 0f
                1 -> 0.65f + (slowWave * 0.5f + 0.5f) * 0.35f
                else -> 1f
            }
            val hipX = -0.12f
            val hipY = -0.13f
            val torsoAngle = lerp(0.04f, 1.06f, fold)
            val shoulderX = hipX + sin(torsoAngle) * 0.36f
            val shoulderY = hipY - cos(torsoAngle) * 0.36f - breathLift * 0.3f
            val headX = shoulderX + sin(torsoAngle * 0.85f) * 0.12f + fold * 0.035f
            val headY = shoulderY - cos(torsoAngle * 0.85f) * 0.125f - fold * 0.015f
            val navelX = hipX + sin(torsoAngle) * 0.13f + 0.045f
            val navelY = hipY - cos(torsoAngle) * 0.13f + 0.015f

            val elbowX = lerp(hipX + 0.03f, hipX + sin(torsoAngle) * 0.20f - 0.04f, fists)
            val elbowY = lerp(shoulderY + 0.20f, shoulderY + 0.14f, fists)
            val wristX = lerp(0.14f, navelX, fists)
            val wristY = lerp(-0.20f, navelY, fists)

            PoseRig(
                view = StageViewAngle.SIDE,
                hipX = hipX, hipY = hipY,
                shoulderLX = shoulderX, shoulderLY = shoulderY,
                shoulderRX = shoulderX, shoulderRY = shoulderY,
                torsoCtrlX = lerp(hipX - 0.01f, (hipX + shoulderX) * 0.5f + 0.03f, fold),
                torsoCtrlY = lerp((hipY + shoulderY) * 0.5f, (hipY + shoulderY) * 0.5f + 0.04f, fold),
                headX = headX, headY = headY,
                headTiltDeg = lerp(0f, -20f, fold),
                elbowLX = elbowX, elbowLY = elbowY,
                wristLX = wristX, wristLY = wristY,
                elbowRX = elbowX + 0.015f, elbowRY = elbowY,
                wristRX = wristX + 0.015f, wristRY = wristY,
                kneeLX = 0.18f, kneeLY = -0.05f,
                ankleLX = -0.11f, ankleLY = -0.04f,
                footLX = -0.19f, footLY = -0.02f,
                kneeRX = 0.19f, kneeRY = -0.045f,
                ankleRX = -0.10f, ankleRY = -0.035f,
                footRX = -0.18f, footRY = -0.018f,
                shadowWidth = 0.48f,
                shadowOffsetX = 0.04f,
                fistsAtNavel = fists,
                extra = if (s == 2) PoseExtraVisual.FORWARD_FOLD_ARROW else PoseExtraVisual.NONE
            )
        }

        YogaAnimationType.PRANAYAMA -> {
            // Front seated cross-legged: Vishnu Mudra right hand lifts to nose; left/right nostril flow!
            val chestExpand = when (s) {
                0 -> (sin(phaseTime * 1.4f) * 0.5f + 0.5f) * 0.03f
                1 -> 0.032f
                else -> (1f - (sin(phaseTime * 1.4f) * 0.5f + 0.5f)) * 0.028f
            }
            val headShift = if (s == 0) -0.008f else if (s == 2) 0.008f else 0f
            val mudraX = if (s == 0) 0.018f else if (s == 2) -0.018f else 0f
            PoseRig(
                view = StageViewAngle.FRONT,
                hipX = 0f, hipY = -0.06f,
                shoulderLX = -0.125f - chestExpand * 0.4f, shoulderLY = -0.43f - chestExpand,
                shoulderRX = 0.125f + chestExpand * 0.4f, shoulderRY = -0.43f - chestExpand,
                torsoCtrlX = 0f, torsoCtrlY = -0.25f,
                headX = headShift, headY = -0.57f - chestExpand * 0.5f,
                // Left hand rests gently in Chin Mudra on knee
                elbowLX = -0.19f, elbowLY = -0.24f,
                wristLX = -0.23f, wristLY = -0.10f,
                // Right hand raised smoothly to nose
                elbowRX = 0.18f, elbowRY = -0.34f,
                wristRX = 0.02f + mudraX, wristRY = -0.545f - chestExpand * 0.5f,
                kneeLX = -0.25f, kneeLY = -0.07f,
                ankleLX = -0.06f, ankleLY = -0.03f,
                footLX = 0.02f, footLY = -0.025f,
                kneeRX = 0.25f, kneeRY = -0.07f,
                ankleRX = 0.06f, ankleRY = -0.03f,
                footRX = -0.02f, footRY = -0.025f,
                bellyExpand = chestExpand * 1.4f,
                chestLift = chestExpand,
                shadowWidth = 0.50f,
                showCrossedLegs = 1f,
                showRightHandMudra = 1f,
                extra = when (s) {
                    0 -> PoseExtraVisual.PRANAYAMA_LEFT_IN
                    1 -> PoseExtraVisual.PRANAYAMA_HOLD
                    else -> PoseExtraVisual.PRANAYAMA_RIGHT_OUT
                }
            )
        }

        YogaAnimationType.BHRAMARI -> {
            // Front seated: hands rise gracefully to ears/forehead -> inhale -> golden humming waves!
            val seal = when (s) {
                0 -> 0.55f + (sin(phaseTime * 1.5f) * 0.5f + 0.5f) * 0.45f
                else -> 1f
            }
            val inhale = if (s == 1) (slowWave * 0.5f + 0.5f) * 0.032f else if (s == 2) 0.015f else 0f
            val wristX = lerp(0.22f, 0.088f, seal)
            val wristY = lerp(-0.18f, -0.575f - inhale * 0.5f, seal)
            val elbowX = lerp(0.20f, 0.255f, seal)
            val elbowY = lerp(-0.24f, -0.45f - inhale * 0.4f, seal)
            PoseRig(
                view = StageViewAngle.FRONT,
                hipX = 0f, hipY = -0.06f,
                shoulderLX = -0.125f, shoulderLY = -0.43f - inhale,
                shoulderRX = 0.125f, shoulderRY = -0.43f - inhale,
                torsoCtrlX = 0f, torsoCtrlY = -0.25f,
                headX = 0f, headY = -0.57f - inhale * 0.5f,
                elbowLX = -elbowX, elbowLY = elbowY,
                wristLX = -wristX, wristLY = wristY,
                elbowRX = elbowX, elbowRY = elbowY,
                wristRX = wristX, wristRY = wristY,
                kneeLX = -0.25f, kneeLY = -0.07f,
                ankleLX = -0.06f, ankleLY = -0.03f,
                footLX = 0.02f, footLY = -0.025f,
                kneeRX = 0.25f, kneeRY = -0.07f,
                ankleRX = 0.06f, ankleRY = -0.03f,
                footRX = -0.02f, footRY = -0.025f,
                chestLift = inhale,
                shadowWidth = 0.50f,
                showCrossedLegs = 1f,
                extra = if (s == 2) PoseExtraVisual.BHRAMARI_WAVES else PoseExtraVisual.NONE
            )
        }

        YogaAnimationType.KAPALBHATI -> {
            // Front seated: Step 0 tall spine -> Step 1 rhythmic brisk belly pump -> Step 2 calm recovery breath
            val pump = when (s) {
                0 -> slowWave * 0.008f
                1 -> briskWave * 0.045f
                else -> slowWave * 0.022f
            }
            val shoulderPulse = if (s == 1) briskWave * 0.006f else slowWave * 0.012f
            PoseRig(
                view = StageViewAngle.FRONT,
                hipX = 0f, hipY = -0.06f,
                shoulderLX = -0.125f, shoulderLY = -0.43f + shoulderPulse,
                shoulderRX = 0.125f, shoulderRY = -0.43f + shoulderPulse,
                torsoCtrlX = 0f, torsoCtrlY = -0.25f,
                headX = 0f, headY = -0.57f + shoulderPulse * 0.6f,
                elbowLX = -0.19f, elbowLY = -0.24f,
                wristLX = -0.23f, wristLY = -0.10f,
                elbowRX = 0.19f, elbowRY = -0.24f,
                wristRX = 0.23f, wristRY = -0.10f,
                kneeLX = -0.25f, kneeLY = -0.07f,
                ankleLX = -0.06f, ankleLY = -0.03f,
                footLX = 0.02f, footLY = -0.025f,
                kneeRX = 0.25f, kneeRY = -0.07f,
                ankleRX = 0.06f, ankleRY = -0.03f,
                footRX = -0.02f, footRY = -0.025f,
                bellyExpand = pump,
                shadowWidth = 0.50f,
                showCrossedLegs = 1f,
                extra = if (s == 1) PoseExtraVisual.KAPALBHATI_PULSE else PoseExtraVisual.NONE
            )
        }

        YogaAnimationType.SHAVASANA -> {
            // Side profile supine lying flat -> Step 1 deep slow belly/chest rise -> Step 2 gentle turn/rise onto right side
            val calmBreath = (sin(phaseTime * 1.1f) * 0.5f + 0.5f) * 0.032f
            val roll = if (s == 2) (slowWave * 0.5f + 0.5f) * 0.65f + 0.20f else 0f
            val shoulderY = lerp(-0.075f - calmBreath * 0.7f, -0.22f, roll)
            val shoulderX = lerp(-0.26f, -0.16f, roll)
            val headX = lerp(-0.40f, -0.22f, roll)
            val headY = lerp(-0.088f - calmBreath * 0.4f, -0.32f, roll)

            PoseRig(
                view = StageViewAngle.SIDE,
                hipX = 0.04f, hipY = -0.068f,
                shoulderLX = shoulderX, shoulderLY = shoulderY,
                shoulderRX = shoulderX, shoulderRY = shoulderY,
                torsoCtrlX = lerp(-0.11f, -0.08f, roll),
                torsoCtrlY = lerp(-0.095f - calmBreath, -0.16f, roll),
                headX = headX, headY = headY,
                headTiltDeg = lerp(-8f, 18f, roll),
                elbowLX = lerp(-0.12f, -0.04f, roll), elbowLY = lerp(-0.045f, -0.13f, roll),
                wristLX = lerp(0.03f, 0.08f, roll), wristLY = -0.028f,
                elbowRX = lerp(-0.10f, 0.0f, roll), elbowRY = lerp(-0.035f, -0.10f, roll),
                wristRX = lerp(0.07f, 0.14f, roll), wristRY = -0.022f,
                kneeLX = 0.27f, kneeLY = lerp(-0.055f, -0.12f, roll),
                ankleLX = 0.48f, ankleLY = -0.035f,
                footLX = 0.52f, footLY = -0.09f,
                kneeRX = 0.28f, kneeRY = lerp(-0.050f, -0.09f, roll),
                ankleRX = 0.49f, ankleRY = -0.030f,
                footRX = 0.54f, footRY = -0.085f,
                bellyExpand = calmBreath,
                shadowWidth = 0.82f,
                supineRoll = roll,
                sideFacingRight = false,
                extra = when (s) {
                    1 -> PoseExtraVisual.SHAVASANA_WAVES
                    2 -> PoseExtraVisual.SHAVASANA_ROLL_ARROW
                    else -> PoseExtraVisual.NONE
                }
            )
        }

        YogaAnimationType.CHAIR_YOGA -> {
            // Side profile seated on warm wooden chair: Step 0 tall -> Step 1 raise arms overhead -> Step 2 lean back softly & breathe
            val raise = if (s == 1) (sin(phaseTime * 1.45f) * 0.5f + 0.5f) * 0.90f + 0.10f else 0f
            val lean = if (s == 2) 0.11f + (slowWave * 0.5f + 0.5f) * 0.04f else 0f
            val hipX = -0.08f
            val hipY = -0.34f
            val shoulderX = hipX - lean
            val shoulderY = -0.71f - breathLift * 0.6f
            val armAngle = lerp(PI.toFloat() * 0.42f, -PI.toFloat() * 0.46f, raise)
            val elbowX = shoulderX + cos(armAngle) * 0.20f
            val elbowY = shoulderY + sin(armAngle) * 0.20f
            val wristX = if (raise > 0.05f) shoulderX + cos(armAngle) * 0.38f else 0.12f
            val wristY = if (raise > 0.05f) shoulderY + sin(armAngle) * 0.38f else -0.36f

            PoseRig(
                view = StageViewAngle.SIDE,
                hipX = hipX, hipY = hipY,
                shoulderLX = shoulderX, shoulderLY = shoulderY,
                shoulderRX = shoulderX, shoulderRY = shoulderY,
                torsoCtrlX = (hipX + shoulderX) * 0.5f - lean * 0.2f,
                torsoCtrlY = (hipY + shoulderY) * 0.5f,
                headX = shoulderX + 0.015f - lean * 0.2f, headY = shoulderY - 0.13f,
                headTiltDeg = lean * -60f,
                elbowLX = elbowX - 0.01f, elbowLY = elbowY,
                wristLX = wristX - 0.01f, wristLY = wristY,
                elbowRX = elbowX, elbowRY = elbowY,
                wristRX = wristX, wristRY = wristY,
                kneeLX = 0.20f, kneeLY = -0.33f,
                ankleLX = 0.20f, ankleLY = -0.03f,
                footLX = 0.28f, footLY = -0.02f,
                kneeRX = 0.21f, kneeRY = -0.32f,
                ankleRX = 0.21f, ankleRY = -0.025f,
                footRX = 0.29f, footRY = -0.015f,
                shadowWidth = 0.46f,
                shadowOffsetX = 0.02f,
                showChair = 1f,
                extra = when (s) {
                    1 -> PoseExtraVisual.UPWARD_ARROWS
                    2 -> PoseExtraVisual.CHAIR_BACKREST_HINT
                    else -> PoseExtraVisual.NONE
                }
            )
        }

        YogaAnimationType.WARMUP -> {
            // Front seated: Step 0 tall settle -> Step 1 rolling shoulders + soft neck tilt -> Step 2 deep open-chest inhale arms gently rising
            val rollX = if (s == 1) cos(phaseTime * 2.4f) * 0.032f else 0f
            val rollY = if (s == 1) sin(phaseTime * 2.4f) * 0.032f else 0f
            val tilt = if (s == 1) sin(phaseTime * 1.4f) * 18f else 0f
            val openArm = if (s == 2) (slowWave * 0.5f + 0.5f) * 0.85f + 0.15f else 0f
            val elbowLX = lerp(-0.19f, -0.29f, openArm) - rollX * 0.8f
            val elbowLY = lerp(-0.24f, -0.45f, openArm) + rollY
            val wristLX = lerp(-0.23f, -0.39f, openArm) - rollX
            val wristLY = lerp(-0.10f, -0.58f, openArm) + rollY * 0.6f

            PoseRig(
                view = StageViewAngle.FRONT,
                hipX = 0f, hipY = -0.06f,
                shoulderLX = -0.125f - rollX * 0.4f, shoulderLY = -0.43f + rollY - breathLift * openArm,
                shoulderRX = 0.125f + rollX * 0.4f, shoulderRY = -0.43f + rollY - breathLift * openArm,
                torsoCtrlX = 0f, torsoCtrlY = -0.25f,
                headX = tilt * 0.0012f, headY = -0.57f - breathLift * 0.5f,
                headTiltDeg = tilt,
                elbowLX = elbowLX, elbowLY = elbowLY,
                wristLX = wristLX, wristLY = wristLY,
                elbowRX = -elbowLX, elbowRY = elbowLY,
                wristRX = -wristLX, wristRY = wristLY,
                kneeLX = -0.25f, kneeLY = -0.07f,
                ankleLX = -0.06f, ankleLY = -0.03f,
                footLX = 0.02f, footLY = -0.025f,
                kneeRX = 0.25f, kneeRY = -0.07f,
                ankleRX = 0.06f, ankleRY = -0.03f,
                footRX = -0.02f, footRY = -0.025f,
                chestLift = openArm * 0.02f,
                shadowWidth = 0.50f,
                showCrossedLegs = 1f,
                extra = when (s) {
                    1 -> PoseExtraVisual.SHOULDER_ROLL_ARCS
                    2 -> PoseExtraVisual.UPWARD_ARROWS
                    else -> PoseExtraVisual.NONE
                }
            )
        }

        YogaAnimationType.SUKSHMA_VYAYAM -> {
            // Front seated: Step 0 extend arms & circle wrists -> Step 1 neck tilt & shoulder roll -> Step 2 soothing side torso stretch + ankle wave
            val wristCircleX = if (s == 0) cos(phaseTime * 3.6f) * 0.035f else 0f
            val wristCircleY = if (s == 0) sin(phaseTime * 3.6f) * 0.035f else 0f
            val sideBend = if (s == 2) sin(phaseTime * 1.4f) * 0.14f else 0f
            val shoulderRollY = if (s == 1) sin(phaseTime * 2.5f) * 0.028f else 0f
            val headTilt = if (s == 1) sin(phaseTime * 1.5f) * 20f else sideBend * 90f

            val elbowLX = when (s) {
                0 -> -0.26f
                1 -> -0.21f
                else -> -0.20f + sideBend * 1.2f
            }
            val elbowLY = when (s) {
                0 -> -0.36f
                1 -> -0.25f + shoulderRollY
                else -> -0.45f - (sideBend * 0.4f).coerceAtLeast(0f)
            }
            val wristLX = when (s) {
                0 -> -0.35f + wristCircleX
                1 -> -0.23f
                else -> -0.14f + sideBend * 2.0f
            }
            val wristLY = when (s) {
                0 -> -0.33f + wristCircleY
                1 -> -0.11f
                else -> -0.74f + kotlin.math.abs(sideBend) * 0.5f
            }
            val elbowRX = when (s) {
                0 -> 0.26f
                1 -> 0.21f
                else -> 0.22f + sideBend * 0.4f
            }
            val elbowRY = when (s) {
                0 -> -0.36f
                1 -> -0.25f + shoulderRollY
                else -> -0.24f
            }
            val wristRX = when (s) {
                0 -> 0.35f - wristCircleX
                1 -> 0.23f
                else -> 0.28f + sideBend * 0.5f
            }
            val wristRY = when (s) {
                0 -> -0.33f - wristCircleY
                1 -> -0.11f
                else -> -0.09f
            }

            PoseRig(
                view = StageViewAngle.FRONT,
                hipX = 0f, hipY = -0.06f,
                shoulderLX = -0.125f + sideBend * 0.7f, shoulderLY = -0.43f + shoulderRollY + (sideBend * 0.16f),
                shoulderRX = 0.125f + sideBend * 0.7f, shoulderRY = -0.43f + shoulderRollY - (sideBend * 0.16f),
                torsoCtrlX = sideBend * 0.35f, torsoCtrlY = -0.25f,
                headX = sideBend * 0.85f, headY = -0.57f + kotlin.math.abs(sideBend) * 0.1f,
                headTiltDeg = headTilt,
                elbowLX = elbowLX, elbowLY = elbowLY,
                wristLX = wristLX, wristLY = wristLY,
                elbowRX = elbowRX, elbowRY = elbowRY,
                wristRX = wristRX, wristRY = wristRY,
                kneeLX = -0.25f, kneeLY = -0.07f,
                ankleLX = -0.06f, ankleLY = -0.03f,
                footLX = 0.02f, footLY = -0.025f,
                kneeRX = 0.25f, kneeRY = -0.07f,
                ankleRX = 0.06f, ankleRY = -0.03f,
                footRX = -0.02f, footRY = -0.025f,
                shadowWidth = 0.50f,
                showCrossedLegs = 1f,
                extra = when (s) {
                    0 -> PoseExtraVisual.WRIST_ROTATION_ARCS
                    1 -> PoseExtraVisual.SHOULDER_ROLL_ARCS
                    else -> PoseExtraVisual.ANKLE_SIDE_STRETCH_ARC
                }
            )
        }
    }
}

/**
 * Single unified 60fps Animated Yoga Instructor Stage.
 * Smoothly demonstrates ALL steps (1 -> 2 -> 3) with articulated organic limbs,
 * breathing cues, nostril airflow, humming waves, and sunlit yoga studio ambience.
 */
@Composable
fun AnimatedYogaInstructorStage(
    animationType: YogaAnimationType,
    isPlaying: Boolean,
    language: AppLanguage,
    activeSubStepIndex: Int,
    subStepProgress: Float,
    activeCaption: String,
    timestampLabel: String,
    breathingPhase: BreathingPhase,
    playbackSpeed: Float = 1.0f,
    hasBreathingGuide: Boolean = false,
    onTogglePlayPause: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val c = yogColors
    val isDark = c.isDark
    val visualSubSteps = remember(animationType) {
        PoseVisualSteps.forAnimationType(animationType)
    }

    // Auto-demo continuously cycles Step 1 -> Step 2 -> Step 3 so the user immediately sees
    // EVERY action animated smoothly in one stage without staring at a static image!
    var autoDemoEnabled by remember(animationType) { androidx.compose.runtime.mutableStateOf(!hasBreathingGuide) }
    var animTime by remember(animationType) { mutableFloatStateOf(0f) }
    var demoElapsed by remember(animationType) { mutableFloatStateOf(0f) }
    var lastSelectedStep by remember(animationType) { mutableIntStateOf(activeSubStepIndex) }

    // If the user explicitly taps one of the sub-step cards underneath, focus on that step smoothly.
    LaunchedEffect(activeSubStepIndex) {
        if (activeSubStepIndex != lastSelectedStep) {
            lastSelectedStep = activeSubStepIndex
            if (autoDemoEnabled) {
                demoElapsed = activeSubStepIndex * 3.8f
            }
        }
    }

    val speedMul = playbackSpeed.coerceIn(0.6f, 1.5f)
    val demoStepDuration = 3.8f
    val displayStepIndex = if (autoDemoEnabled) {
        ((demoElapsed / demoStepDuration).toInt() % 3).coerceIn(0, 2)
    } else {
        activeSubStepIndex.coerceIn(0, 2)
    }
    val displayStepProgress = if (autoDemoEnabled) {
        ((demoElapsed % demoStepDuration) / demoStepDuration).coerceIn(0f, 1f)
    } else {
        subStepProgress.coerceIn(0f, 1f)
    }

    // Smooth interpolated skeleton state — limbs glide organically across pose changes!
    var currentRig by remember(animationType) {
        androidx.compose.runtime.mutableStateOf(
            targetRigFor(animationType, displayStepIndex, 0f, breathingPhase.targetScale)
        )
    }

    // Monotonic frame clock that pauses cleanly when isPlaying == false
    LaunchedEffect(animationType, isPlaying, speedMul, autoDemoEnabled, breathingPhase.targetScale) {
        var prevNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                val dt = if (prevNanos == 0L) 0.016f else ((nanos - prevNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                prevNanos = nanos
                if (isPlaying) {
                    animTime += dt * speedMul
                    if (autoDemoEnabled) {
                        demoElapsed += dt * speedMul
                    }
                }
                val liveStep = if (autoDemoEnabled) {
                    ((demoElapsed / demoStepDuration).toInt() % 3).coerceIn(0, 2)
                } else {
                    activeSubStepIndex.coerceIn(0, 2)
                }
                val target = targetRigFor(
                    type = animationType,
                    stepIndex = liveStep,
                    phaseTime = animTime,
                    breathFactor = if (isPlaying) breathingPhase.targetScale else 0.72f
                )
                val smoothing = 1f - exp(-dt * 6.5f)
                currentRig = lerpRig(currentRig, target, smoothing)
            }
        }
    }

    val liveCaption = if (autoDemoEnabled) {
        val label = visualSubSteps[displayStepIndex].label.get(language)
        val stepPrefix = when (language) {
            AppLanguage.MARATHI -> "स्टेप ${toMarathiNum(displayStepIndex + 1)}"
            AppLanguage.HINDI -> "स्टेप ${toMarathiNum(displayStepIndex + 1)}"
            AppLanguage.ENGLISH -> "Step ${displayStepIndex + 1}"
        }
        "$stepPrefix: $label"
    } else {
        activeCaption
    }

    val loopToggleLabel = when (language) {
        AppLanguage.MARATHI -> if (autoDemoEnabled) "सर्व स्टेप्स" else "लूप"
        AppLanguage.HINDI -> if (autoDemoEnabled) "सभी स्टेप्स" else "लूप"
        AppLanguage.ENGLISH -> if (autoDemoEnabled) "All 1→3" else "Loop"
    }

    val stepPillColor by animateColorAsState(
        targetValue = when (displayStepIndex) {
            0 -> SaffronPrimary
            1 -> TurmericAccent
            else -> PeachGlow
        },
        animationSpec = tween(360),
        label = "anim_step_pill_color"
    )

    // Studio Palette (adapts naturally between sunlit Alabaster Light Mode & serene Obsidian Dark Mode)
    val wallTop = if (isDark) Color(0xFF172320) else Color(0xFFF6EFE6)
    val wallBottom = if (isDark) Color(0xFF1D2C27) else Color(0xFFE4EEE8)
    val floorColor = if (isDark) Color(0xFF141C19) else Color(0xFFECE2D4)
    val windowSkyTop = if (isDark) Color(0xFF1E3731) else Color(0xFFDCEEE7)
    val windowSkyBottom = if (isDark) Color(0xFF28463E) else Color(0xFFF9EFE0)
    val windowFrameColor = if (isDark) Color(0xFF2D433C) else Color(0xFFD4C9B8)
    val sunRayColor = if (isDark) Color(0xFF67C4A3) else Color(0xFFF5D89B)
    val plantColor = if (isDark) Color(0xFF2D5549) else Color(0xFF7CA392)
    val matBody = if (isDark) Color(0xFFA85C41) else Color(0xFFC86D4B)
    val matHighlight = if (isDark) Color(0xFFD4886A) else Color(0xFFE29476)
    val matEdge = if (isDark) Color(0xFF783E29) else Color(0xFF9F5236)

    // Instructor Wardrobe Palette
    val skinMain = Color(0xFFE0AB84)
    val skinShade = Color(0xFFC58D65)
    val topMain = if (isDark) Color(0xFF43A487) else Color(0xFF1F6B5C)
    val topShade = if (isDark) Color(0xFF2C755F) else Color(0xFF154E43)
    val pantMain = if (isDark) Color(0xFF253A36) else Color(0xFF2B4C45)
    val pantShade = if (isDark) Color(0xFF192825) else Color(0xFF1D3530)
    val hairColor = Color(0xFF2A201B)
    val guideColor = if (isDark) Color(0xFF74D6B5) else Color(0xFF1F6B5C)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(26.dp))
            .background(wallBottom)
            .semantics { contentDescription = liveCaption }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button
            ) { onTogglePlayPause?.invoke() }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val matY = h * 0.80f
            val unit = min(h * 0.55f, w * 0.43f)

            // 1. Warm Plaster Studio Wall
            drawRect(
                brush = Brush.verticalGradient(
                    0f to wallTop,
                    0.78f to wallBottom,
                    1f to floorColor
                )
            )

            // 2. Arched Studio Window + Morning Sky
            val winW = w * 0.48f
            val winH = h * 0.62f
            val winLeft = cx - winW * 0.5f
            val winTop = h * 0.09f
            val archRadius = winW * 0.5f
            val windowPath = Path().apply {
                moveTo(winLeft, winTop + winH)
                lineTo(winLeft, winTop + archRadius)
                cubicTo(
                    winLeft, winTop,
                    winLeft + winW, winTop,
                    winLeft + winW, winTop + archRadius
                )
                lineTo(winLeft + winW, winTop + winH)
                close()
            }
            drawPath(
                path = windowPath,
                brush = Brush.verticalGradient(
                    0f to windowSkyTop,
                    1f to windowSkyBottom,
                    startY = winTop,
                    endY = winTop + winH
                )
            )
            // Soft sunlit orb drifting gently behind window
            val sunGlowX = cx + sin(animTime * 0.3f) * (w * 0.025f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(sunRayColor.copy(alpha = if (isDark) 0.16f else 0.42f), Color.Transparent),
                    center = Offset(sunGlowX, winTop + archRadius * 0.85f),
                    radius = winW * 0.65f
                ),
                radius = winW * 0.65f,
                center = Offset(sunGlowX, winTop + archRadius * 0.85f)
            )
            // Delicate window mullions
            drawLine(
                color = windowFrameColor.copy(alpha = 0.45f),
                start = Offset(cx, winTop + 4f),
                end = Offset(cx, winTop + winH),
                strokeWidth = 2.5f
            )
            drawLine(
                color = windowFrameColor.copy(alpha = 0.40f),
                start = Offset(winLeft + 2f, winTop + winH * 0.56f),
                end = Offset(winLeft + winW - 2f, winTop + winH * 0.56f),
                strokeWidth = 2.5f
            )
            drawPath(
                path = windowPath,
                color = windowFrameColor.copy(alpha = 0.65f),
                style = Stroke(width = 4.5f)
            )

            // 3. Soft Morning Sunbeam Slant
            val rayShift = sin(animTime * 0.4f) * 8f
            val rayPath = Path().apply {
                moveTo(winLeft + winW * 0.15f + rayShift, winTop + archRadius * 0.4f)
                lineTo(winLeft + winW * 0.72f + rayShift, winTop + archRadius * 0.4f)
                lineTo(cx + w * 0.30f, matY + h * 0.05f)
                lineTo(cx - w * 0.24f, matY + h * 0.05f)
                close()
            }
            drawPath(
                path = rayPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        sunRayColor.copy(alpha = if (isDark) 0.05f else 0.18f),
                        Color.Transparent
                    ),
                    startY = winTop,
                    endY = matY + h * 0.05f
                )
            )

            // 4. Studio Floor Line & Subtle Botanical Leaves
            drawRect(
                color = floorColor,
                topLeft = Offset(0f, matY - h * 0.05f),
                size = Size(w, h - (matY - h * 0.05f))
            )
            drawLine(
                color = windowFrameColor.copy(alpha = 0.35f),
                start = Offset(0f, matY - h * 0.05f),
                end = Offset(w, matY - h * 0.05f),
                strokeWidth = 2f
            )
            drawBotanicalLeaves(
                base = Offset(w * 0.09f, matY - h * 0.04f),
                scale = unit * 0.42f,
                sway = sin(animTime * 0.9f) * 4f,
                leafColor = plantColor.copy(alpha = if (isDark) 0.55f else 0.42f),
                potColor = matEdge.copy(alpha = 0.55f)
            )

            // 5. Terracotta Woven Yoga Mat
            val matHalfW = w * 0.37f
            val matThickness = h * 0.028f
            val matPath = Path().apply {
                moveTo(cx - matHalfW * 0.88f, matY - matThickness)
                lineTo(cx + matHalfW * 0.88f, matY - matThickness)
                lineTo(cx + matHalfW, matY + matThickness * 0.85f)
                lineTo(cx - matHalfW, matY + matThickness * 0.85f)
                close()
            }
            drawPath(
                path = matPath,
                brush = Brush.verticalGradient(
                    0f to matHighlight,
                    1f to matBody,
                    startY = matY - matThickness,
                    endY = matY + matThickness
                )
            )
            drawRoundRect(
                color = matEdge,
                topLeft = Offset(cx - matHalfW, matY + matThickness * 0.65f),
                size = Size(matHalfW * 2f, matThickness * 0.36f),
                cornerRadius = CornerRadius(6f, 6f)
            )

            // 6. Subtle Grounded Contact Shadow
            val shadowCx = cx + currentRig.shadowOffsetX * unit
            val shadowW = currentRig.shadowWidth * unit * 1.45f
            drawOval(
                color = Color.Black.copy(alpha = if (isDark) 0.35f else 0.14f),
                topLeft = Offset(shadowCx - shadowW * 0.5f, matY - matThickness * 0.25f),
                size = Size(shadowW, matThickness * 0.62f)
            )

            // 7. Helper mapper: normalized -> canvas pixels
            fun pt(x: Float, y: Float) = Offset(cx + x * unit, matY + y * unit)

            // 8. Background Wooden Chair (for Chair Yoga)
            if (currentRig.showChair > 0.05f) {
                val wood = if (isDark) Color(0xFF6B533F) else Color(0xFF9C7654)
                val woodDark = if (isDark) Color(0xFF4A392B) else Color(0xFF7B5A3E)
                val alpha = currentRig.showChair.coerceIn(0f, 1f)
                val seatY = pt(0f, -0.30f).y
                val backTop = pt(0f, -0.82f).y
                val chairBackX = pt(-0.24f, 0f).x
                val chairFrontX = pt(0.18f, 0f).x
                val stroke = Stroke(width = unit * 0.042f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                // Back legs & backrest
                drawLine(wood.copy(alpha = alpha), Offset(chairBackX, backTop), Offset(chairBackX, matY), stroke.width, StrokeCap.Round)
                // Backrest curved panel
                drawRoundRect(
                    color = woodDark.copy(alpha = alpha),
                    topLeft = Offset(chairBackX - unit * 0.025f, backTop + unit * 0.02f),
                    size = Size(unit * 0.05f, unit * 0.18f),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                // Seat & front leg
                drawLine(wood.copy(alpha = alpha), Offset(chairBackX, seatY), Offset(chairFrontX, seatY), stroke.width * 1.15f, StrokeCap.Round)
                drawLine(woodDark.copy(alpha = alpha), Offset(chairFrontX, seatY), Offset(chairFrontX, matY), stroke.width, StrokeCap.Round)
            }

            // 9. Extra Aura/Background Guides (e.g. Bhramari humming waves, Shavasana glow, Pranayama rings)
            drawExtraGuideBack(
                rig = currentRig,
                animTime = animTime,
                isPlaying = isPlaying,
                unit = unit,
                pt = ::pt,
                guideColor = guideColor,
                goldColor = TurmericAccent,
                peachColor = PeachGlow
            )

            // 10. Articulated Organic Yoga Instructor Body!
            drawInstructorFigure(
                rig = currentRig,
                unit = unit,
                pt = ::pt,
                skinMain = skinMain,
                skinShade = skinShade,
                topMain = topMain,
                topShade = topShade,
                pantMain = pantMain,
                pantShade = pantShade,
                hairColor = hairColor
            )

            // 11. Foreground Motion Arcs & Airflow Particles
            drawExtraGuideFront(
                rig = currentRig,
                animTime = animTime,
                isPlaying = isPlaying,
                unit = unit,
                pt = ::pt,
                guideColor = guideColor,
                goldColor = TurmericAccent,
                peachColor = PeachGlow
            )
        }

        // Top-left Live Animated Step Pill (e.g., ● 1/3)
        Surface(
            shape = RoundedCornerShape(50),
            color = if (isDark) ObsidianDeep.copy(alpha = 0.72f) else PureWhite.copy(alpha = 0.90f),
            border = BorderStroke(1.dp, stepPillColor.copy(alpha = 0.65f)),
            shadowElevation = if (isDark) 0.dp else 3.dp,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (isPlaying) stepPillColor else c.inkSecondary)
                )
                Text(
                    text = "${displayStepIndex + 1}/3",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = c.inkPrimary
                )
            }
        }

        // Top-right Auto-Demo Loop Toggle (Watch all 1->2->3 animated continuously OR sync to session)
        Surface(
            onClick = { autoDemoEnabled = !autoDemoEnabled },
            shape = RoundedCornerShape(50),
            color = if (autoDemoEnabled) {
                if (isDark) SaffronPrimary else c.primary
            } else {
                if (isDark) ObsidianDeep.copy(alpha = 0.72f) else PureWhite.copy(alpha = 0.90f)
            },
            border = BorderStroke(
                1.dp,
                if (autoDemoEnabled) Color.Transparent else c.glassStroke
            ),
            shadowElevation = if (isDark) 0.dp else 3.dp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
                .minimumInteractiveComponentSize()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = if (autoDemoEnabled) Icons.Rounded.Loop else Icons.Rounded.Sync,
                    contentDescription = loopToggleLabel,
                    tint = if (autoDemoEnabled) (if (isDark) ObsidianDeep else PureWhite) else c.inkPrimary,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = loopToggleLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (autoDemoEnabled) (if (isDark) ObsidianDeep else PureWhite) else c.inkPrimary
                )
            }
        }

        // Subtle Center Pause Badge when paused
        if (!isPlaying) {
            Surface(
                shape = CircleShape,
                color = ObsidianDeep.copy(alpha = 0.62f),
                border = BorderStroke(1.5.dp, PureWhite.copy(alpha = 0.85f)),
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(58.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Play",
                        tint = PureWhite,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }

        // Bottom Clean Caption Scrim + 3-Segment Live Progress Bar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.45f to Color(0x99121B18),
                        1f to Color(0xD90E1614)
                    )
                )
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = liveCaption,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = timestampLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite.copy(alpha = 0.85f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (idx in 0..2) {
                        val segProgress = when {
                            idx < displayStepIndex -> 1f
                            idx == displayStepIndex -> displayStepProgress
                            else -> 0f
                        }
                        val segColor = when (idx) {
                            0 -> SaffronPrimary
                            1 -> TurmericAccent
                            else -> PeachGlow
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(PureWhite.copy(alpha = 0.25f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .fillMaxWidth(segProgress.coerceIn(0f, 1f))
                                    .clip(CircleShape)
                                    .background(segColor)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawBotanicalLeaves(
    base: Offset,
    scale: Float,
    sway: Float,
    leafColor: Color,
    potColor: Color
) {
    // Simple serene clay pot
    val potPath = Path().apply {
        moveTo(base.x - scale * 0.22f, base.y - scale * 0.30f)
        lineTo(base.x + scale * 0.22f, base.y - scale * 0.30f)
        lineTo(base.x + scale * 0.16f, base.y)
        lineTo(base.x - scale * 0.16f, base.y)
        close()
    }
    drawPath(potPath, potColor)

    // 3 gentle arching botanical leaves
    listOf(
        Triple(-0.34f, -0.92f, -0.18f),
        Triple(0.05f, -1.16f, 0.02f),
        Triple(0.32f, -0.84f, 0.20f)
    ).forEach { (dx, dy, ctrl) ->
        val stem = Path().apply {
            moveTo(base.x, base.y - scale * 0.28f)
            quadraticTo(
                base.x + scale * ctrl + sway * 0.5f,
                base.y + scale * (dy * 0.55f),
                base.x + scale * dx + sway,
                base.y + scale * dy
            )
        }
        drawPath(stem, leafColor, style = Stroke(width = 3.5f, cap = StrokeCap.Round))
        drawOval(
            color = leafColor,
            topLeft = Offset(base.x + scale * dx + sway - scale * 0.11f, base.y + scale * dy - scale * 0.07f),
            size = Size(scale * 0.22f, scale * 0.14f)
        )
    }
}

private fun DrawScope.drawLimb(
    a: Offset,
    b: Offset,
    thickness: Float,
    color: Color
) {
    drawLine(
        color = color,
        start = a,
        end = b,
        strokeWidth = thickness,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawInstructorFigure(
    rig: PoseRig,
    unit: Float,
    pt: (Float, Float) -> Offset,
    skinMain: Color,
    skinShade: Color,
    topMain: Color,
    topShade: Color,
    pantMain: Color,
    pantShade: Color,
    hairColor: Color
) {
    val thighThick = unit * 0.115f
    val calfThick = unit * 0.088f
    val armUpperThick = unit * 0.080f
    val armForeThick = unit * 0.066f
    val headR = unit * 0.082f

    val hip = pt(rig.hipX, rig.hipY)
    val shoulderL = pt(rig.shoulderLX, rig.shoulderLY)
    val shoulderR = pt(rig.shoulderRX, rig.shoulderRY)
    val torsoCtrl = pt(rig.torsoCtrlX, rig.torsoCtrlY)
    val shoulderMid = Offset((shoulderL.x + shoulderR.x) * 0.5f, (shoulderL.y + shoulderR.y) * 0.5f)
    val head = pt(rig.headX, rig.headY)

    val elbowL = pt(rig.elbowLX, rig.elbowLY)
    val wristL = pt(rig.wristLX, rig.wristLY)
    val elbowR = pt(rig.elbowRX, rig.elbowRY)
    val wristR = pt(rig.wristRX, rig.wristRY)

    val kneeL = pt(rig.kneeLX, rig.kneeLY)
    val ankleL = pt(rig.ankleLX, rig.ankleLY)
    val footL = pt(rig.footLX, rig.footLY)
    val kneeR = pt(rig.kneeRX, rig.kneeRY)
    val ankleR = pt(rig.ankleRX, rig.ankleRY)
    val footR = pt(rig.footRX, rig.footRY)

    if (rig.view == StageViewAngle.SIDE) {
        // FAR LEG & FAR ARM (slightly darker for rich natural depth)
        drawLimb(hip, kneeL, thighThick, pantShade)
        drawLimb(kneeL, ankleL, calfThick, pantShade)
        drawLimb(ankleL, footL, unit * 0.048f, skinShade)
        drawLimb(shoulderL, elbowL, armUpperThick * 0.96f, topShade)
        drawLimb(elbowL, wristL, armForeThick * 0.95f, skinShade)
        drawCircle(skinShade, radius = unit * 0.036f, center = wristL)

        // TORSO (organic curved yoga tunic)
        val torsoWidth = unit * (0.145f + rig.bellyExpand * 1.1f)
        val torsoPath = Path().apply {
            moveTo(hip.x, hip.y)
            quadraticTo(torsoCtrl.x, torsoCtrl.y, shoulderMid.x, shoulderMid.y)
        }
        drawPath(
            path = torsoPath,
            color = topMain,
            style = Stroke(width = torsoWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        // Subtle belly highlight ellipse for Pranayama / Kapalbhati feedback
        if (rig.bellyExpand > 0.008f) {
            drawCircle(
                color = PureWhite.copy(alpha = 0.12f),
                radius = unit * (0.06f + rig.bellyExpand * 0.6f),
                center = Offset(torsoCtrl.x + unit * 0.03f, torsoCtrl.y + unit * 0.02f)
            )
        }

        // NEAR LEG
        drawLimb(hip, kneeR, thighThick, pantMain)
        drawLimb(kneeR, ankleR, calfThick, pantMain)
        drawLimb(ankleR, footR, unit * 0.050f, skinMain)

        // HEAD & NECK (rotated gently by headTiltDeg)
        drawLimb(shoulderMid, head, unit * 0.068f, skinShade)
        rotate(degrees = rig.headTiltDeg, pivot = head) {
            // Bun positioned behind head depending on facing direction
            val bunOffset = if (rig.sideFacingRight) -headR * 0.85f else headR * 0.85f
            if (rig.showTopBun) {
                drawCircle(hairColor, radius = headR * 0.56f, center = Offset(head.x + bunOffset, head.y - headR * 0.52f))
            }
            // Hair cap back
            drawCircle(hairColor, radius = headR * 1.03f, center = Offset(head.x + bunOffset * 0.25f, head.y - headR * 0.16f))
            // Face sphere
            drawCircle(skinMain, radius = headR, center = head)
            // Soft bangs / hair sweep
            val hairSide = if (rig.sideFacingRight) -1f else 1f
            drawArc(
                color = hairColor,
                startAngle = if (rig.sideFacingRight) 120f else -20f,
                sweepAngle = 155f,
                useCenter = true,
                topLeft = Offset(head.x - headR * 1.04f, head.y - headR * 1.06f),
                size = Size(headR * 2.08f, headR * 1.95f)
            )
            // Calm closed eye line
            val eyeX = head.x - hairSide * headR * 0.36f
            drawLine(
                color = hairColor.copy(alpha = 0.72f),
                start = Offset(eyeX - headR * 0.14f, head.y - headR * 0.04f),
                end = Offset(eyeX + headR * 0.14f, head.y - headR * 0.02f),
                strokeWidth = 2.5f,
                cap = StrokeCap.Round
            )
        }

        // NEAR ARM
        drawLimb(shoulderR, elbowR, armUpperThick, topMain)
        drawLimb(elbowR, wristR, armForeThick, skinMain)
        drawCircle(skinMain, radius = unit * (if (rig.fistsAtNavel > 0.5f) 0.045f else 0.036f), center = wristR)
    } else {
        // FRONT VIEW — Symmetrical, serene, clear!
        if (rig.showCrossedLegs > 0.5f) {
            // Soft Lotus / Sukhasana crossed thighs & shins
            drawLimb(hip, kneeL, thighThick * 1.05f, pantMain)
            drawLimb(hip, kneeR, thighThick * 1.05f, pantMain)
            drawLimb(kneeL, ankleR, calfThick * 1.02f, pantShade)
            drawLimb(kneeR, ankleL, calfThick * 1.02f, pantMain)
            drawCircle(skinShade, radius = unit * 0.035f, center = footL)
            drawCircle(skinMain, radius = unit * 0.035f, center = footR)
        } else {
            // Standing legs
            drawLimb(Offset(hip.x - unit * 0.068f, hip.y), kneeL, thighThick * 0.96f, pantMain)
            drawLimb(kneeL, ankleL, calfThick * 0.96f, pantMain)
            drawLimb(ankleL, footL, unit * 0.048f, skinMain)

            drawLimb(Offset(hip.x + unit * 0.068f, hip.y), kneeR, thighThick * 0.96f, pantMain)
            drawLimb(kneeR, ankleR, calfThick * 0.96f, pantMain)
            drawLimb(ankleR, footR, unit * 0.048f, skinMain)
        }

        // Torso organic rounded tunic polygon
        val waistHalfW = unit * (0.105f + rig.bellyExpand * 0.95f)
        val chestHalfW = unit * (0.132f + rig.chestLift * 0.8f)
        val tunicPath = Path().apply {
            moveTo(shoulderL.x - unit * 0.015f, shoulderL.y - unit * 0.02f)
            lineTo(shoulderR.x + unit * 0.015f, shoulderR.y - unit * 0.02f)
            quadraticTo(
                hip.x + chestHalfW * 0.85f + rig.torsoCtrlX * unit * 0.25f,
                (shoulderR.y + hip.y) * 0.5f,
                hip.x + waistHalfW,
                hip.y + unit * 0.02f
            )
            lineTo(hip.x - waistHalfW, hip.y + unit * 0.02f)
            quadraticTo(
                hip.x - chestHalfW * 0.85f + rig.torsoCtrlX * unit * 0.25f,
                (shoulderL.y + hip.y) * 0.5f,
                shoulderL.x - unit * 0.015f,
                shoulderL.y - unit * 0.02f
            )
            close()
        }
        drawPath(
            brush = Brush.verticalGradient(
                0f to topMain,
                1f to topShade,
                startY = shoulderMid.y,
                endY = hip.y
            ),
            path = tunicPath
        )

        // Subtle animated belly expansion ring for Kapalbhati / Pranayama
        if (kotlin.math.abs(rig.bellyExpand) > 0.012f) {
            drawCircle(
                color = PureWhite.copy(alpha = 0.16f),
                radius = unit * (0.06f + kotlin.math.abs(rig.bellyExpand) * 0.9f),
                center = Offset(hip.x, hip.y - unit * 0.12f)
            )
        }

        // Neck + Serenity Head
        drawLimb(shoulderMid, head, unit * 0.068f, skinShade)
        rotate(degrees = rig.headTiltDeg, pivot = head) {
            // Classic calm top bun behind crown
            if (rig.showTopBun) {
                drawCircle(hairColor, radius = headR * 0.54f, center = Offset(head.x, head.y - headR * 1.12f))
            }
            // Hair back framing ears softly
            drawCircle(hairColor, radius = headR * 1.07f, center = Offset(head.x, head.y - headR * 0.10f))
            // Face
            drawCircle(skinMain, radius = headR, center = head)
            // Soft parted hair bangs
            drawArc(
                color = hairColor,
                startAngle = 195f,
                sweepAngle = 150f,
                useCenter = true,
                topLeft = Offset(head.x - headR * 1.04f, head.y - headR * 1.05f),
                size = Size(headR * 2.08f, headR * 1.55f)
            )
            // Tiny serene bindi dot
            drawCircle(PeachGlow, radius = headR * 0.07f, center = Offset(head.x, head.y - headR * 0.16f))
            // Calm closed eyes (soft curved upward smile-arcs)
            val eyeOffset = headR * 0.34f
            val eyeY = head.y + headR * 0.04f
            for (dir in listOf(-1f, 1f)) {
                val eyePath = Path().apply {
                    moveTo(head.x + dir * (eyeOffset - headR * 0.14f), eyeY)
                    quadraticTo(
                        head.x + dir * eyeOffset,
                        eyeY + headR * 0.08f,
                        head.x + dir * (eyeOffset + headR * 0.14f),
                        eyeY
                    )
                }
                drawPath(eyePath, hairColor.copy(alpha = 0.72f), style = Stroke(width = 2.4f, cap = StrokeCap.Round))
            }
            // Gentle peaceful smile
            val smilePath = Path().apply {
                moveTo(head.x - headR * 0.16f, head.y + headR * 0.36f)
                quadraticTo(head.x, head.y + headR * 0.48f, head.x + headR * 0.16f, head.y + headR * 0.36f)
            }
            drawPath(smilePath, skinShade, style = Stroke(width = 2.2f, cap = StrokeCap.Round))
        }

        // Arms (Left & Right)
        drawLimb(shoulderL, elbowL, armUpperThick, topMain)
        drawLimb(elbowL, wristL, armForeThick, skinMain)
        drawCircle(skinMain, radius = unit * 0.036f, center = wristL)

        drawLimb(shoulderR, elbowR, armUpperThick, topMain)
        drawLimb(elbowR, wristR, armForeThick, skinMain)
        drawCircle(skinMain, radius = unit * (if (rig.showRightHandMudra > 0.5f) 0.032f else 0.036f), center = wristR)

        // Joined Namaste palms peak overhead in Tadasana!
        if (rig.palmsJoined > 0.5f) {
            val midWrist = Offset((wristL.x + wristR.x) * 0.5f, (wristL.y + wristR.y) * 0.5f)
            val palmPath = Path().apply {
                moveTo(midWrist.x - unit * 0.034f, midWrist.y + unit * 0.01f)
                lineTo(midWrist.x, midWrist.y - unit * 0.075f)
                lineTo(midWrist.x + unit * 0.034f, midWrist.y + unit * 0.01f)
                close()
            }
            drawPath(palmPath, skinMain)
        }
    }
}

private fun DrawScope.drawExtraGuideBack(
    rig: PoseRig,
    animTime: Float,
    isPlaying: Boolean,
    unit: Float,
    pt: (Float, Float) -> Offset,
    guideColor: Color,
    goldColor: Color,
    peachColor: Color
) {
    val active = if (isPlaying) 1f else 0.35f
    val head = pt(rig.headX, rig.headY)

    when (rig.extra) {
        PoseExtraVisual.PRANAYAMA_HOLD -> {
            // Serene soft golden pause aura behind head
            val pulse = 0.92f + sin(animTime * 2.5f) * 0.08f
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(goldColor.copy(alpha = 0.34f * active), Color.Transparent),
                    center = head,
                    radius = unit * 0.30f * pulse
                ),
                radius = unit * 0.30f * pulse,
                center = head
            )
            drawCircle(
                color = goldColor.copy(alpha = 0.45f * active),
                radius = unit * 0.21f * pulse,
                center = head,
                style = Stroke(width = 3f)
            )
        }
        PoseExtraVisual.BHRAMARI_WAVES -> {
            // Radiating golden humming-bee sound rings!
            for (i in 0..2) {
                val t = ((animTime * 0.65f + i * 0.33f) % 1f)
                val r = unit * (0.12f + t * 0.38f)
                val alpha = (1f - t) * 0.55f * active
                drawCircle(
                    color = (if (i % 2 == 0) goldColor else peachColor).copy(alpha = alpha),
                    radius = r,
                    center = head,
                    style = Stroke(width = 3.5f)
                )
            }
        }
        PoseExtraVisual.SHAVASANA_WAVES -> {
            // Gentle restorative breath rings lifting softly above chest
            val chest = pt(-0.12f, -0.10f)
            for (i in 0..1) {
                val t = ((animTime * 0.38f + i * 0.5f) % 1f)
                val r = unit * (0.14f + t * 0.34f)
                drawCircle(
                    color = guideColor.copy(alpha = (1f - t) * 0.36f * active),
                    radius = r,
                    center = Offset(chest.x, chest.y - t * unit * 0.20f),
                    style = Stroke(width = 3f)
                )
            }
        }
        else -> Unit
    }
}

private fun DrawScope.drawExtraGuideFront(
    rig: PoseRig,
    animTime: Float,
    isPlaying: Boolean,
    unit: Float,
    pt: (Float, Float) -> Offset,
    guideColor: Color,
    goldColor: Color,
    peachColor: Color
) {
    val active = if (isPlaying) 1f else 0.30f
    val flow = (animTime * 0.72f) % 1f
    val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), -animTime * 28f)

    when (rig.extra) {
        PoseExtraVisual.UPWARD_ARROWS -> {
            // Crisp vertical animated motion arrows showing arms & body lifting up!
            for (side in listOf(-0.32f, 0.32f)) {
                val baseY = -0.32f - flow * 0.32f
                val alpha = sin(flow * PI).toFloat() * 0.65f * active
                val start = pt(side, baseY + 0.16f)
                val end = pt(side, baseY)
                drawLine(guideColor.copy(alpha = alpha), start, end, strokeWidth = 4f, cap = StrokeCap.Round)
                drawLine(guideColor.copy(alpha = alpha), end, Offset(end.x - 10f, end.y + 12f), strokeWidth = 4f, cap = StrokeCap.Round)
                drawLine(guideColor.copy(alpha = alpha), end, Offset(end.x + 10f, end.y + 12f), strokeWidth = 4f, cap = StrokeCap.Round)
            }
        }
        PoseExtraVisual.COBRA_ARCH_ARROW -> {
            // Smooth curved spine-arch arrow lifting above back
            val arcPath = Path().apply {
                val p0 = pt(-0.02f, -0.22f)
                val p1 = pt(0.08f, -0.48f)
                val p2 = pt(0.32f, -0.56f)
                moveTo(p0.x, p0.y)
                quadraticTo(p1.x, p1.y, p2.x, p2.y)
            }
            drawPath(arcPath, goldColor.copy(alpha = 0.72f * active), style = Stroke(width = 4f, cap = StrokeCap.Round, pathEffect = dash))
            val tip = pt(0.32f, -0.56f)
            drawCircle(goldColor.copy(alpha = 0.85f * active), radius = 6f, center = tip)
        }
        PoseExtraVisual.LOWER_HIPS_ARROW -> {
            // Downward gentle arrow guiding hips onto heels
            val yShift = flow * 0.14f
            val start = pt(-0.26f, -0.34f + yShift)
            val end = pt(-0.26f, -0.18f + yShift)
            val alpha = sin(flow * PI).toFloat() * 0.72f * active
            drawLine(guideColor.copy(alpha = alpha), start, end, strokeWidth = 4f, cap = StrokeCap.Round)
            drawLine(guideColor.copy(alpha = alpha), end, Offset(end.x - 10f, end.y - 12f), strokeWidth = 4f, cap = StrokeCap.Round)
            drawLine(guideColor.copy(alpha = alpha), end, Offset(end.x + 10f, end.y - 12f), strokeWidth = 4f, cap = StrokeCap.Round)
        }
        PoseExtraVisual.FORWARD_FOLD_ARROW -> {
            // Curved forward fold arrow encouraging gentle hinge
            val arc = Path().apply {
                val p0 = pt(0.05f, -0.52f)
                val p1 = pt(0.28f, -0.46f)
                val p2 = pt(0.38f, -0.26f)
                moveTo(p0.x, p0.y)
                quadraticTo(p1.x, p1.y, p2.x, p2.y)
            }
            drawPath(arc, peachColor.copy(alpha = 0.75f * active), style = Stroke(width = 4f, cap = StrokeCap.Round, pathEffect = dash))
        }
        PoseExtraVisual.PRANAYAMA_LEFT_IN -> {
            // Cool teal airflow droplets gliding INTO the left nostril
            val head = pt(rig.headX, rig.headY)
            for (i in 0..3) {
                val t = (animTime * 0.9f + i * 0.25f) % 1f
                val x = head.x - unit * (0.40f - t * 0.34f)
                val y = head.y + unit * 0.04f + sin(t * PI * 2f).toFloat() * 8f
                val a = sin(t * PI).toFloat() * 0.85f * active
                drawCircle(guideColor.copy(alpha = a), radius = 6.5f, center = Offset(x, y))
            }
        }
        PoseExtraVisual.PRANAYAMA_RIGHT_OUT -> {
            // Warm terracotta airflow droplets flowing OUT the right nostril
            val head = pt(rig.headX, rig.headY)
            for (i in 0..3) {
                val t = (animTime * 0.9f + i * 0.25f) % 1f
                val x = head.x + unit * (0.06f + t * 0.34f)
                val y = head.y + unit * 0.04f + sin(t * PI * 2f).toFloat() * 8f
                val a = sin(t * PI).toFloat() * 0.85f * active
                drawCircle(peachColor.copy(alpha = a), radius = 6.5f, center = Offset(x, y))
            }
        }
        PoseExtraVisual.KAPALBHATI_PULSE -> {
            // Crisp gentle belly exhale puff radiating from nose/navel
            val navel = pt(0f, -0.18f)
            val t = (animTime * 1.65f) % 1f
            drawCircle(
                color = goldColor.copy(alpha = (1f - t) * 0.65f * active),
                radius = unit * (0.07f + t * 0.17f),
                center = navel,
                style = Stroke(width = 4f)
            )
            // Short brisk exhale puffs from nose
            val head = pt(0f, -0.54f)
            drawCircle(
                color = peachColor.copy(alpha = (1f - t) * 0.6f * active),
                radius = unit * (0.02f + t * 0.04f),
                center = Offset(head.x, head.y + t * unit * 0.09f)
            )
        }
        PoseExtraVisual.SHAVASANA_ROLL_ARROW -> {
            val arc = Path().apply {
                val p0 = pt(-0.34f, -0.26f)
                val p1 = pt(-0.24f, -0.44f)
                val p2 = pt(-0.08f, -0.36f)
                moveTo(p0.x, p0.y)
                quadraticTo(p1.x, p1.y, p2.x, p2.y)
            }
            drawPath(arc, guideColor.copy(alpha = 0.72f * active), style = Stroke(width = 4f, cap = StrokeCap.Round, pathEffect = dash))
        }
        PoseExtraVisual.SHOULDER_ROLL_ARCS -> {
            // Delicate circular arrows around both shoulders
            for (side in listOf(-0.18f, 0.18f)) {
                val c = pt(side, -0.43f)
                val r = unit * 0.075f
                drawArc(
                    color = goldColor.copy(alpha = 0.72f * active),
                    startAngle = animTime * 180f,
                    sweepAngle = 220f,
                    useCenter = false,
                    topLeft = Offset(c.x - r, c.y - r),
                    size = Size(r * 2f, r * 2f),
                    style = Stroke(width = 3.5f, cap = StrokeCap.Round)
                )
            }
        }
        PoseExtraVisual.WRIST_ROTATION_ARCS -> {
            // Rotating halo circles around both extended wrists
            for (wrist in listOf(pt(rig.wristLX, rig.wristLY), pt(rig.wristRX, rig.wristRY))) {
                val r = unit * 0.068f
                drawArc(
                    color = guideColor.copy(alpha = 0.75f * active),
                    startAngle = animTime * 220f,
                    sweepAngle = 240f,
                    useCenter = false,
                    topLeft = Offset(wrist.x - r, wrist.y - r),
                    size = Size(r * 2f, r * 2f),
                    style = Stroke(width = 3.5f, cap = StrokeCap.Round)
                )
            }
        }
        PoseExtraVisual.ANKLE_SIDE_STRETCH_ARC -> {
            // Sweeping side-stretch crescent above torso
            val arc = Path().apply {
                val p0 = pt(-0.22f, -0.78f)
                val p1 = pt(0f, -0.88f)
                val p2 = pt(0.22f, -0.78f)
                moveTo(p0.x, p0.y)
                quadraticTo(p1.x, p1.y, p2.x, p2.y)
            }
            drawPath(arc, goldColor.copy(alpha = 0.65f * active), style = Stroke(width = 3.5f, cap = StrokeCap.Round, pathEffect = dash))
        }
        PoseExtraVisual.CHAIR_BACKREST_HINT -> {
            // Soft calming breath ring above shoulders
            val chest = pt(-0.08f, -0.60f)
            val pulse = 0.9f + sin(animTime * 1.4f) * 0.1f
            drawCircle(
                color = guideColor.copy(alpha = 0.30f * active),
                radius = unit * 0.18f * pulse,
                center = chest,
                style = Stroke(width = 3f)
            )
        }
        else -> Unit
    }
}

private fun toMarathiNum(n: Int): String = n.toString()
    .replace('0', '०')
    .replace('1', '१')
    .replace('2', '२')
    .replace('3', '३')
    .replace('4', '४')
    .replace('5', '५')
    .replace('6', '६')
    .replace('7', '७')
    .replace('8', '८')
    .replace('9', '९')
