package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppLanguage
import com.example.data.YogaAnimationType
import com.example.ui.BreathingPhase
import com.example.ui.theme.LavenderAccent
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.PeachGlow
import com.example.ui.theme.SageSoft
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.TurmericAccent
import kotlin.math.PI
import kotlin.math.sin

/**
 * Photorealistic natural human studio frames filmed in the same warm sunlit yoga studio.
 */
@DrawableRes
fun poseHuman3DDrawableRes(animationType: YogaAnimationType): Int {
    return when (animationType) {
        YogaAnimationType.TADASANA,
        YogaAnimationType.SURYA_NAMASKAR -> R.drawable.img_human3d_tadasana_1798197198379
        YogaAnimationType.ASANA_FLOW,
        YogaAnimationType.BACK_RELIEF -> R.drawable.img_human3d_bhujangasana_1798197200327
        YogaAnimationType.VAJRASANA,
        YogaAnimationType.KAPALBHATI,
        YogaAnimationType.WARMUP -> R.drawable.img_human3d_vajrasana_1798197200556
        YogaAnimationType.MANDUKASANA -> R.drawable.img_human3d_mandukasana_1798197200821
        YogaAnimationType.PRANAYAMA -> R.drawable.img_human3d_pranayama_1798197199547
        YogaAnimationType.BHRAMARI -> R.drawable.img_human3d_bhramari_1798197238490
        YogaAnimationType.SHAVASANA -> R.drawable.img_human3d_shavasana_1798197237891
        YogaAnimationType.CHAIR_YOGA,
        YogaAnimationType.SUKSHMA_VYAYAM -> R.drawable.img_human3d_chair_yoga_1798197238551
    }
}

/**
 * Calm cinematic Yoga Studio Stage featuring:
 * - Unobstructed photorealistic studio photography matched to the botanical sage & linen palette
 * - Smooth breathing camera dolly & gentle tilt parallax (no drag gesture conflicts with scrolling)
 * - 1-tap camera view toggle (Studio / Focus / Glide)
 * - Soft sunlit radial ambience and calm 3-segment Botanical progress bar
 */
@Composable
fun Yoga3DVideoStage(
    animationType: YogaAnimationType,
    isPlaying: Boolean,
    language: AppLanguage,
    activeSubStepIndex: Int = 0,
    subStepProgress: Float = 0f,
    activeCaption: String = "",
    timestampLabel: String = "",
    @Suppress("UNUSED_PARAMETER") breathingPhase: BreathingPhase = BreathingPhase("", "", 4, 1.0f, 0),
    playbackSpeed: Float = 1.0f,
    onTogglePlayPause: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isPreview = LocalInspectionMode.current
    val humanResId = poseHuman3DDrawableRes(animationType)
    val previewPainter = if (isPreview) painterResource(humanResId) else null

    // 0 = Studio (subtle gentle motion), 1 = Focus (gentle close zoom), 2 = Glide (cinematic slow pan)
    var cameraMode by remember { mutableIntStateOf(0) }

    val speedFactor = (1f / playbackSpeed.coerceIn(0.6f, 1.5f))
    val infinite = rememberInfiniteTransition(label = "human_studio_video")
    val breatheZoom by infinite.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.055f,
        animationSpec = infiniteRepeatable(
            animation = tween((5400 * speedFactor).toInt(), easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "studio_dolly_zoom"
    )
    val cameraPan by infinite.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween((9200 * speedFactor).toInt(), easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "studio_dolly_pan"
    )
    val sunPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "studio_sunlight"
    )
    val liveDotAlpha by infinite.animateFloat(
        initialValue = 0.5f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "studio_live_dot"
    )

    val effectiveZoom = when (cameraMode) {
        1 -> if (isPlaying) 1.14f + (breatheZoom - 1.0f) * 0.6f else 1.12f
        2 -> if (isPlaying) 1.08f + (breatheZoom - 1.0f) * 0.8f else 1.06f
        else -> if (isPlaying) 1.01f + (breatheZoom - 1.0f) * 0.7f else 1.0f
    }
    val effectivePanX = when (cameraMode) {
        2 -> if (isPlaying) cameraPan * 18f else 0f
        0 -> if (isPlaying) cameraPan * 6f else 0f
        else -> 0f
    }
    val effectiveTiltY = when (cameraMode) {
        2 -> if (isPlaying) cameraPan * 2.4f else 0f
        else -> 0f
    }

    val cameraLabel = when (cameraMode) {
        1 -> when (language) {
            AppLanguage.MARATHI -> "फोकस"
            AppLanguage.HINDI -> "ज़ूम"
            AppLanguage.ENGLISH -> "Focus"
        }
        2 -> when (language) {
            AppLanguage.MARATHI -> "ग्लाईड"
            AppLanguage.HINDI -> "ग्लाइड"
            AppLanguage.ENGLISH -> "Glide"
        }
        else -> when (language) {
            AppLanguage.MARATHI -> "स्टुडिओ"
            AppLanguage.HINDI -> "स्टूडियो"
            AppLanguage.ENGLISH -> "Studio"
        }
    }

    val cameraIcon = when (cameraMode) {
        1 -> Icons.Rounded.CenterFocusStrong
        2 -> Icons.Rounded.SlowMotionVideo
        else -> Icons.Rounded.ViewInAr
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(ObsidianDeep)
            .let { base ->
                if (onTogglePlayPause != null) base.clickable { onTogglePlayPause() } else base
            },
        contentAlignment = Alignment.Center
    ) {
        // Crystal-clear studio frame with subtle breathing dolly zoom & smooth crossfade
        AnimatedContent(
            targetState = humanResId,
            transitionSpec = {
                fadeIn(animationSpec = tween(420)) togetherWith fadeOut(animationSpec = tween(260))
            },
            label = "human_studio_crossfade",
            modifier = Modifier.fillMaxSize()
        ) { targetRes ->
            AsyncImage(
                model = targetRes,
                contentDescription = "Calm yoga studio instructor view",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        cameraDistance = 18f * density
                        scaleX = effectiveZoom
                        scaleY = effectiveZoom
                        translationX = effectivePanX
                        rotationY = effectiveTiltY
                    }
            )
        }

        // Whisper-soft warm morning sunlight wash (never obscures the instructor)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val rayAlpha = if (isPlaying) 0.09f + sin(sunPhase * 2f * PI).toFloat() * 0.03f else 0.05f
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        TurmericAccent.copy(alpha = rayAlpha),
                        Color.Transparent,
                        ObsidianDeep.copy(alpha = 0.22f)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(size.width * 0.9f, size.height)
                )
            )
        }

        // Subtle paused play overlay
        if (!isPlaying && onTogglePlayPause != null) {
            Surface(
                shape = CircleShape,
                color = ObsidianDeep.copy(alpha = 0.72f),
                border = BorderStroke(1.5.dp, SageSoft.copy(alpha = 0.65f)),
                modifier = Modifier.size(62.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Play session",
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
        }

        // Top-left serene step indicator chip
        Surface(
            shape = RoundedCornerShape(50),
            color = ObsidianDeep.copy(alpha = 0.68f),
            border = BorderStroke(1.dp, SageSoft.copy(alpha = 0.26f)),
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
                    text = "${activeSubStepIndex.coerceIn(0, 2) + 1} / 3",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        // Top-right 1-tap camera view toggle (Studio -> Focus -> Glide)
        Surface(
            onClick = { cameraMode = (cameraMode + 1) % 3 },
            shape = RoundedCornerShape(50),
            color = ObsidianDeep.copy(alpha = 0.66f),
            border = BorderStroke(1.dp, SageSoft.copy(alpha = 0.32f)),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = cameraIcon,
                    contentDescription = cameraLabel,
                    tint = SageSoft,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = cameraLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }

        // Bottom minimal caption + calm 3-segment botanical timeline
        if (activeCaption.isNotEmpty() || timestampLabel.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Transparent, ObsidianDeep.copy(alpha = 0.86f))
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
                                color = SageSoft,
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
                                    chapIdx < activeSubStepIndex -> 1f
                                    chapIdx == activeSubStepIndex -> subStepProgress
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
