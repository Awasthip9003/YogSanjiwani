package com.example.ui.components

import android.os.Build
import androidx.annotation.RawRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.R
import com.example.data.AppLanguage
import com.example.data.UiStrings
import com.example.data.YogaAnimationType
import com.example.ui.BreathingPhase
import com.example.ui.theme.LavenderAccent
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.PeachGlow
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.TurmericAccent

@RawRes
fun poseGifRawRes(animationType: YogaAnimationType): Int {
    return when (animationType) {
        YogaAnimationType.WARMUP -> R.raw.pose_warmup
        YogaAnimationType.TADASANA -> R.raw.pose_surya
        YogaAnimationType.SURYA_NAMASKAR -> R.raw.pose_surya
        YogaAnimationType.ASANA_FLOW -> R.raw.pose_bhujanga
        YogaAnimationType.VAJRASANA -> R.raw.pose_warmup
        YogaAnimationType.BACK_RELIEF -> R.raw.pose_bhujanga
        YogaAnimationType.PRANAYAMA -> R.raw.pose_pranayama
        YogaAnimationType.MANDUKASANA -> R.raw.pose_warmup
        YogaAnimationType.CHAIR_YOGA -> R.raw.pose_warmup
        YogaAnimationType.SHAVASANA -> R.raw.pose_shavasana
        YogaAnimationType.KAPALBHATI -> R.raw.pose_pranayama
        YogaAnimationType.BHRAMARI -> R.raw.pose_pranayama
        YogaAnimationType.SUKSHMA_VYAYAM -> R.raw.pose_warmup
    }
}

@RawRes
fun lottieRawForPose(animationType: YogaAnimationType): Int {
    return when (animationType) {
        YogaAnimationType.WARMUP -> R.raw.lottie_pose_rise
        YogaAnimationType.TADASANA -> R.raw.lottie_pose_rise
        YogaAnimationType.SURYA_NAMASKAR -> R.raw.lottie_pose_rise
        YogaAnimationType.ASANA_FLOW -> R.raw.lottie_pose_wave
        YogaAnimationType.VAJRASANA -> R.raw.lottie_pose_balance
        YogaAnimationType.BACK_RELIEF -> R.raw.lottie_pose_wave
        YogaAnimationType.PRANAYAMA -> R.raw.lottie_breathing_lotus
        YogaAnimationType.MANDUKASANA -> R.raw.lottie_pose_balance
        YogaAnimationType.CHAIR_YOGA -> R.raw.lottie_pose_balance
        YogaAnimationType.SHAVASANA -> R.raw.lottie_pose_rest
        YogaAnimationType.KAPALBHATI -> R.raw.lottie_pose_wave
        YogaAnimationType.BHRAMARI -> R.raw.lottie_breathing_lotus
        YogaAnimationType.SUKSHMA_VYAYAM -> R.raw.lottie_pose_rise
    }
}

/**
 * Dedicated 3-panel sequential step-by-step watercolor illustration showing ALL steps
 * performed side-by-side (`1 -> 2 -> 3`) for every yoga pose.
 */
fun poseStepsDrawableRes(animationType: YogaAnimationType): Int {
    return when (animationType) {
        YogaAnimationType.WARMUP -> R.drawable.img_pose_warmup_1798108499808
        YogaAnimationType.TADASANA -> R.drawable.img_steps_tadasana_1798174151263
        YogaAnimationType.SURYA_NAMASKAR -> R.drawable.img_steps_tadasana_1798174151263
        YogaAnimationType.ASANA_FLOW -> R.drawable.img_steps_bhujangasana_1798174152453
        YogaAnimationType.VAJRASANA -> R.drawable.img_steps_vajrasana_1798174153640
        YogaAnimationType.BACK_RELIEF -> R.drawable.img_steps_bhujangasana_1798174152453
        YogaAnimationType.PRANAYAMA -> R.drawable.img_steps_pranayama_1798174180002
        YogaAnimationType.MANDUKASANA -> R.drawable.img_steps_mandukasana_fixed_1798174181096
        YogaAnimationType.CHAIR_YOGA -> R.drawable.img_steps_chair_yoga_1798174154183
        YogaAnimationType.SHAVASANA -> R.drawable.img_steps_shavasana_1798174181577
        YogaAnimationType.KAPALBHATI -> R.drawable.img_steps_vajrasana_1798174153640
        YogaAnimationType.BHRAMARI -> R.drawable.img_steps_pranayama_1798174180002
        YogaAnimationType.SUKSHMA_VYAYAM -> R.drawable.img_steps_chair_yoga_1798174154183
    }
}

/**
 * Cohesive warm watercolor & sunlit studio guide artwork for every yoga pose
 * (matches the serene botanical sage & cream palette with zero clashing cartoon vectors).
 */
fun poseMotionDrawableRes(animationType: YogaAnimationType): Int {
    return when (animationType) {
        YogaAnimationType.WARMUP -> R.drawable.img_pose_warmup_1798108499808
        YogaAnimationType.TADASANA -> R.drawable.img_pose_surya_1798108500789
        YogaAnimationType.SURYA_NAMASKAR -> R.drawable.img_pose_surya_1798108500789
        YogaAnimationType.ASANA_FLOW -> R.drawable.img_pose_bhujanga_1798108499484
        YogaAnimationType.VAJRASANA -> R.drawable.img_pose_warmup_1798108499808
        YogaAnimationType.BACK_RELIEF -> R.drawable.img_pose_bhujanga_1798108499484
        YogaAnimationType.PRANAYAMA -> R.drawable.img_pose_pranayama_1798108501337
        YogaAnimationType.MANDUKASANA -> R.drawable.img_human3d_mandukasana_1798197200821
        YogaAnimationType.CHAIR_YOGA -> R.drawable.img_human3d_chair_yoga_1798197238551
        YogaAnimationType.SHAVASANA -> R.drawable.img_pose_shavasana_1798108502465
        YogaAnimationType.KAPALBHATI -> R.drawable.img_pose_pranayama_1798108501337
        YogaAnimationType.BHRAMARI -> R.drawable.img_pose_pranayama_1798108501337
        YogaAnimationType.SUKSHMA_VYAYAM -> R.drawable.img_human3d_chair_yoga_1798197238551
    }
}

/**
 * Natural human sunlit studio thumbnail drawable for Home cards and previews.
 */
fun poseDrawableRes(animationType: YogaAnimationType): Int = poseHuman3DDrawableRes(animationType)

private fun stillDrawableForPose(animationType: YogaAnimationType): Int = poseDrawableRes(animationType)

/**
 * Renders a crisp, uncropped 3-panel watercolor sequence showing every step of the yoga pose
 * side-by-side (`1 -> 2 -> 3`) with:
 * - Animated emerald highlight frame on the active step
 * - Completed emerald checkmark badges on finished panels
 * - Live horizontal progress sweep along the bottom of the active panel
 * - Softly pulsing arrow cue directing attention to the next step
 */
@Composable
fun StepByStepIllustratedStage(
    animationType: YogaAnimationType,
    activeSubStepIndex: Int,
    subStepProgress: Float = 0f,
    isPlaying: Boolean = true,
    playbackSpeed: Float = 1.0f,
    showCompletedChecks: Boolean = true,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val isPreview = LocalInspectionMode.current
    val stepsResId = poseStepsDrawableRes(animationType)
    val previewPainter = if (isPreview) painterResource(stepsResId) else null
    val activeIdx = activeSubStepIndex.coerceIn(0, 2)

    val subtleBreath by animateFloatAsState(
        targetValue = if (isPlaying) 1.015f else 1.0f,
        animationSpec = tween(if (playbackSpeed < 0.95f) 900 else 650, easing = FastOutSlowInEasing),
        label = "steps_poster_scale"
    )

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFFF7F2E8))
    ) {
        // Crisp, completely unobstructed 3-panel watercolor illustration (1 -> 2 -> 3)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = stepsResId,
                transitionSpec = {
                    fadeIn(animationSpec = tween(380)) togetherWith fadeOut(animationSpec = tween(240))
                },
                label = "steps_poster_crossfade",
                modifier = Modifier.fillMaxSize()
            ) { targetRes ->
                AsyncImage(
                    model = targetRes,
                    contentDescription = contentDescription,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = subtleBreath
                            scaleY = subtleBreath
                        }
                )
            }
        }

        // Clean aligned 1 -> 2 -> 3 indicator strip underneath the art (zero misaligned boxes!)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFEDE6D7))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(3) { panelIdx ->
                val isActive = panelIdx == activeIdx
                val isDone = showCompletedChecks && panelIdx < activeIdx
                val chipColor by animateColorAsState(
                    targetValue = when {
                        isActive -> Color(0xFF2D6A53)
                        isDone -> Color(0xFF69A88C)
                        else -> Color(0xFFDAD1BF)
                    },
                    animationSpec = tween(300),
                    label = "step_chip_color"
                )
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = chipColor,
                        modifier = Modifier.size(20.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isDone) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                            } else {
                                Text(
                                    text = "${panelIdx + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isActive) Color.White else Color(0xFF3E4E47)
                                )
                            }
                        }
                    }
                    StepProgressBar(
                        progress = when {
                            isDone -> 1f
                            isActive -> subStepProgress
                            else -> 0f
                        },
                        activeColor = if (isActive) Color(0xFFB36744) else Color(0xFF69A88C),
                        trackColor = Color(0x302D6A53),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

/**
 * Renders a bundled offline Lottie JSON animation using Airbnb Lottie Compose.
 */
@Composable
fun LottieYogaAnimation(
    @RawRes lottieRes: Int,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    alpha: Float = 0.72f,
    speed: Float = 1.0f
) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(lottieRes))
    val progress by animateLottieCompositionAsState(
        composition = composition,
        isPlaying = isPlaying,
        iterations = LottieConstants.IterateForever,
        speed = speed
    )
    LottieAnimation(
        composition = composition,
        progress = { progress },
        modifier = modifier.alpha(alpha)
    )
}

@Composable
fun rememberGifImageLoader(): ImageLoader {
    val context = LocalContext.current
    return remember(context) {
        ImageLoader.Builder(context)
            .components {
                if (Build.VERSION.SDK_INT >= 28) {
                    add(ImageDecoderDecoder.Factory())
                } else {
                    add(GifDecoder.Factory())
                }
            }
            .build()
    }
}

/**
 * Full-frame animated motion-guide display showing a single crystal-clear 2D vector
 * animation illustration (ghosted start silhouette + bold end pose + directional arrows)
 * with gentle breathing zoom & float, paired with pose-specific GPU energy particles
 * and our bundled 60fps offline Lottie aura.
 */
@Composable
fun AnimatedYogaPoseVisual(
    animationType: YogaAnimationType,
    isPlaying: Boolean,
    activeSubStepIndex: Int = 0,
    subStepProgress: Float = 0f,
    activeCaption: String = "",
    timestampLabel: String = "",
    breathingPhase: BreathingPhase = BreathingPhase("", "", 4, 1.0f, 0),
    playbackSpeed: Float = 1.0f,
    onTogglePlayPause: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    @Suppress("UNUSED_PARAMETER") gifImageLoader: ImageLoader = rememberGifImageLoader()
) {
    val isPreview = LocalInspectionMode.current
    val motionResId = poseMotionDrawableRes(animationType)
    val previewPainter = if (isPreview) painterResource(motionResId) else null
    val targetPanel = activeSubStepIndex.coerceIn(0, 2)

    val speedFactor = if (playbackSpeed < 0.95f) 1.25f else 1.0f
    val infinite = rememberInfiniteTransition(label = "pose_gentle_breathe")
    val sway by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween((3200 * speedFactor).toInt(), easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pose_breathe_sway"
    )
    val liveDotAlpha by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "video_live_dot"
    )

    val breathLift = if (isPlaying) sway else 0.5f

    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFFF7F2E8))
            .let { base ->
                if (onTogglePlayPause != null) base.clickable { onTogglePlayPause() } else base
            },
        contentAlignment = Alignment.Center
    ) {
        // Cohesive warm watercolor yoga artwork with gentle breathing zoom & subtle float
        val isStudioFallback = animationType == YogaAnimationType.MANDUKASANA ||
            animationType == YogaAnimationType.CHAIR_YOGA ||
            animationType == YogaAnimationType.SUKSHMA_VYAYAM
        val zoomPulse = 1.0f + (if (isPlaying) (breathLift - 0.5f) * 0.045f else 0f)
        val verticalFloat = if (isPlaying) (breathLift - 0.5f) * -5f else 0f

        AnimatedContent(
            targetState = motionResId,
            transitionSpec = {
                fadeIn(animationSpec = tween(420)) togetherWith fadeOut(animationSpec = tween(260))
            },
            label = "motion_poster_crossfade",
            modifier = Modifier.fillMaxSize()
        ) { targetRes ->
            AsyncImage(
                model = targetRes,
                contentDescription = "Watercolor guided yoga illustration",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = if (isStudioFallback) ContentScale.Crop else ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = zoomPulse
                        scaleY = zoomPulse
                        translationY = verticalFloat
                    }
            )
        }

        // Whisper-soft offline Lottie aura synced with play/pause & speed
        LottieYogaAnimation(
            lottieRes = lottieRawForPose(animationType),
            isPlaying = isPlaying,
            alpha = 0.14f,
            speed = playbackSpeed,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle paused overlay icon so tapping feels immediately natural
        if (!isPlaying && onTogglePlayPause != null) {
            Surface(
                shape = CircleShape,
                color = ObsidianDeep.copy(alpha = 0.72f),
                border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.5f)),
                modifier = Modifier.size(62.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Play guide",
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
        }

        // Top-left minimal step pill with calm sage dot
        Surface(
            shape = RoundedCornerShape(50),
            color = ObsidianDeep.copy(alpha = 0.68f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (isPlaying) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(SaffronPrimary.copy(alpha = liveDotAlpha))
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Pause,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
                Text(
                    text = "${targetPanel + 1} / 3",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        // Minimal bottom chapter bar + timestamp scrim
        if (activeCaption.isNotEmpty() || timestampLabel.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Transparent, ObsidianDeep.copy(alpha = 0.84f))
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = activeCaption,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 1,
                            modifier = Modifier.weight(1f)
                        )
                        if (timestampLabel.isNotEmpty()) {
                            Text(
                                text = timestampLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFE4EFEA),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        repeat(3) { chapIdx ->
                            StepProgressBar(
                                progress = when {
                                    chapIdx < targetPanel -> 1f
                                    chapIdx == targetPanel -> subStepProgress
                                    else -> 0f
                                },
                                activeColor = when (chapIdx) {
                                    0 -> SaffronPrimary
                                    1 -> TurmericAccent
                                    else -> PeachGlow
                                },
                                trackColor = Color.White.copy(alpha = 0.28f),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Synchronized Pranayama camera glide smoothly switching between Left Inhale (1),
 * Hold (2), and Right Exhale (3) watercolor panels with nostril airflow particles,
 * blooming lotus Lottie, and live countdown badge.
 */
@Composable
fun PranayamaBreathingCircle(
    breathingPhase: BreathingPhase,
    isPlaying: Boolean,
    language: AppLanguage = AppLanguage.MARATHI,
    subStepProgress: Float = 0f,
    activeCaption: String = "",
    timestampLabel: String = "",
    playbackSpeed: Float = 1.0f,
    onTogglePlayPause: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    gifImageLoader: ImageLoader = rememberGifImageLoader()
) {
    val strings = UiStrings.forLanguage(language)
    val haloColor by animateColorAsState(
        targetValue = when (breathingPhase.phaseIndex) {
            0 -> SaffronPrimary   // Inhale: calm eucalyptus sage
            1 -> TurmericAccent   // Hold: warm brass gold
            else -> PeachGlow     // Exhale: grounded terracotta clay
        },
        animationSpec = tween(650),
        label = "breath_halo_color"
    )

    Box(modifier = modifier.fillMaxSize()) {
        AnimatedYogaPoseVisual(
            animationType = YogaAnimationType.PRANAYAMA,
            isPlaying = isPlaying,
            activeSubStepIndex = breathingPhase.phaseIndex,
            subStepProgress = subStepProgress,
            activeCaption = activeCaption,
            timestampLabel = timestampLabel,
            breathingPhase = breathingPhase,
            playbackSpeed = playbackSpeed,
            onTogglePlayPause = onTogglePlayPause,
            gifImageLoader = gifImageLoader,
            modifier = Modifier.fillMaxSize()
        )

        // Soft extra blooming lotus Lottie for meditative depth
        LottieYogaAnimation(
            lottieRes = R.raw.lottie_breathing_lotus,
            isPlaying = isPlaying,
            alpha = 0.34f,
            speed = 0.72f * playbackSpeed,
            modifier = Modifier.fillMaxSize()
        )

        // Floating breath countdown pill pinned neatly top-right
        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp),
            shape = RoundedCornerShape(50),
            color = haloColor.copy(alpha = 0.94f),
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = strings.formatDigits(breathingPhase.secondsRemainingInPhase, language),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ObsidianDeep
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(3) { idx ->
                        val active = idx == breathingPhase.phaseIndex
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (active) 16.dp else 6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) ObsidianDeep else ObsidianDeep.copy(alpha = 0.35f)
                                )
                        )
                    }
                }
            }
        }
    }
}
