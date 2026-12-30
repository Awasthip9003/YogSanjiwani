package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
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
import kotlin.math.sin

private data class InstructorStepFrame(
    @DrawableRes val resId: Int,
    val baseScale: Float = 1.04f,
    val offsetXFraction: Float = 0f,
    val offsetYFraction: Float = 0f,
    val alignment: Alignment = Alignment.Center
)

/**
 * Returns a real photorealistic 3-step studio sequence of the exact same natural Indian
 * yoga instructor ("Acharya Ananya") filmed inside the same sunlit studio.
 */
private fun realInstructorFramesFor(type: YogaAnimationType): List<InstructorStepFrame> = when (type) {
    YogaAnimationType.TADASANA,
    YogaAnimationType.SURYA_NAMASKAR -> listOf(
        InstructorStepFrame(
            resId = R.drawable.img_instructor_tadasana_s1_1798359216032,
            baseScale = 1.02f,
            offsetYFraction = 0.01f,
            alignment = Alignment.Center
        ),
        InstructorStepFrame(
            resId = R.drawable.img_human3d_tadasana_1798197198379,
            baseScale = 1.02f,
            offsetYFraction = -0.01f,
            alignment = Alignment.Center
        ),
        InstructorStepFrame(
            resId = R.drawable.img_human3d_tadasana_1798197198379,
            baseScale = 1.12f,
            offsetYFraction = -0.04f,
            alignment = Alignment.Center
        )
    )

    YogaAnimationType.ASANA_FLOW,
    YogaAnimationType.BACK_RELIEF -> listOf(
        InstructorStepFrame(
            resId = R.drawable.img_instructor_bhujanga_s1_1798359217623,
            baseScale = 1.03f,
            offsetYFraction = 0.02f,
            alignment = Alignment.BottomCenter
        ),
        InstructorStepFrame(
            resId = R.drawable.img_instructor_bhujanga_s2_1798359217900,
            baseScale = 1.03f,
            offsetYFraction = 0.0f,
            alignment = Alignment.Center
        ),
        InstructorStepFrame(
            resId = R.drawable.img_human3d_bhujangasana_1798197200327,
            baseScale = 1.05f,
            offsetYFraction = -0.015f,
            alignment = Alignment.Center
        )
    )

    YogaAnimationType.VAJRASANA -> listOf(
        InstructorStepFrame(
            resId = R.drawable.img_instructor_warmup_1798359218296,
            baseScale = 1.03f,
            alignment = Alignment.Center
        ),
        InstructorStepFrame(
            resId = R.drawable.img_motion_vajrasana_1798190067095,
            baseScale = 1.03f,
            offsetYFraction = 0.01f,
            alignment = Alignment.Center
        ),
        InstructorStepFrame(
            resId = R.drawable.img_human3d_vajrasana_1798197200556,
            baseScale = 1.06f,
            offsetYFraction = -0.02f,
            alignment = Alignment.Center
        )
    )

    YogaAnimationType.MANDUKASANA -> listOf(
        InstructorStepFrame(
            resId = R.drawable.img_human3d_vajrasana_1798197200556,
            baseScale = 1.03f,
            alignment = Alignment.Center
        ),
        InstructorStepFrame(
            resId = R.drawable.img_motion_mandukasana_1798190069350,
            baseScale = 1.03f,
            alignment = Alignment.Center
        ),
        InstructorStepFrame(
            resId = R.drawable.img_human3d_mandukasana_1798197200821,
            baseScale = 1.06f,
            offsetXFraction = 0.02f,
            offsetYFraction = 0.01f,
            alignment = Alignment.Center
        )
    )

    YogaAnimationType.PRANAYAMA -> listOf(
        InstructorStepFrame(
            resId = R.drawable.img_pose_pranayama_1798108501337,
            baseScale = 1.03f,
            offsetXFraction = -0.01f,
            alignment = Alignment.Center
        ),
        InstructorStepFrame(
            resId = R.drawable.img_motion_pranayama_1798190068735,
            baseScale = 1.04f,
            offsetYFraction = -0.015f,
            alignment = Alignment.Center
        ),
        InstructorStepFrame(
            resId = R.drawable.img_human3d_pranayama_1798197199547,
            baseScale = 1.06f,
            offsetXFraction = 0.01f,
            alignment = Alignment.Center
        )
    )

    YogaAnimationType.BHRAMARI -> listOf(
        InstructorStepFrame(
            resId = R.drawable.img_instructor_warmup_1798359218296,
            baseScale = 1.03f,
            alignment = Alignment.Center
        ),
        InstructorStepFrame(
            resId = R.drawable.img_pose_pranayama_1798108501337,
            baseScale = 1.04f,
            alignment = Alignment.Center
        ),
        InstructorStepFrame(
            resId = R.drawable.img_human3d_bhramari_1798197238490,
            baseScale = 1.08f,
            offsetYFraction = -0.02f,
            alignment = Alignment.Center
        )
    )

    YogaAnimationType.KAPALBHATI -> listOf(
        InstructorStepFrame(
            resId = R.drawable.img_instructor_warmup_1798359218296,
            baseScale = 1.02f,
            alignment = Alignment.Center
        ),
        InstructorStepFrame(
            resId = R.drawable.img_motion_pranayama_1798190068735,
            baseScale = 1.06f,
            offsetYFraction = 0.01f,
            alignment = Alignment.Center
        ),
        InstructorStepFrame(
            resId = R.drawable.img_human3d_pranayama_1798197199547,
            baseScale = 1.05f,
            alignment = Alignment.Center
        )
    )

    YogaAnimationType.SHAVASANA -> listOf(
        InstructorStepFrame(
            resId = R.drawable.img_pose_shavasana_1798108502465,
            baseScale = 1.02f,
            alignment = Alignment.Center
        ),
        InstructorStepFrame(
            resId = R.drawable.img_motion_shavasana_1798190141385,
            baseScale = 1.04f,
            alignment = Alignment.Center
        ),
        InstructorStepFrame(
            resId = R.drawable.img_human3d_shavasana_1798197237891,
            baseScale = 1.05f,
            alignment = Alignment.Center
        )
    )

    YogaAnimationType.CHAIR_YOGA -> listOf(
        InstructorStepFrame(
            resId = R.drawable.img_motion_chair_yoga_1798190140264,
            baseScale = 1.02f,
            offsetYFraction = 0.01f,
            alignment = Alignment.Center
        ),
        InstructorStepFrame(
            resId = R.drawable.img_human3d_chair_yoga_1798197238551,
            baseScale = 1.05f,
            offsetYFraction = -0.015f,
            alignment = Alignment.Center
        ),
        InstructorStepFrame(
            resId = R.drawable.img_human3d_chair_yoga_1798197238551,
            baseScale = 1.11f,
            offsetYFraction = -0.01f,
            alignment = Alignment.Center
        )
    )

    YogaAnimationType.WARMUP,
    YogaAnimationType.SUKSHMA_VYAYAM -> listOf(
        InstructorStepFrame(
            resId = R.drawable.img_instructor_warmup_1798359218296,
            baseScale = 1.03f,
            alignment = Alignment.Center
        ),
        InstructorStepFrame(
            resId = R.drawable.img_human3d_vajrasana_1798197200556,
            baseScale = 1.05f,
            alignment = Alignment.Center
        ),
        InstructorStepFrame(
            resId = R.drawable.img_human3d_pranayama_1798197199547,
            baseScale = 1.06f,
            alignment = Alignment.Center
        )
    )
}

/**
 * Dedicated Natural Human Yoga Instructor Stage ("Acharya Ananya").
 * Uses consistent camera-locked photorealistic DSLR frames of the SAME real Indian instructor
 * smoothly cross-dissolving across Steps 1 -> 2 -> 3 with organic breathing motion,
 * golden studio light motes, and subtle real-time breath/energy overlays.
 */
@Composable
fun NaturalHumanInstructorStage(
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
    val isPreview = LocalInspectionMode.current

    val frames = remember(animationType) { realInstructorFramesFor(animationType) }
    val visualSubSteps = remember(animationType) { PoseVisualSteps.forAnimationType(animationType) }

    // Default false = 100% locked 1:1 with Acharya Ananya's live spoken Step 1 -> 2 -> 3 cycle!
    // Users can also tap the top-right pill for a faster silent preview loop.
    var fastPreviewLoop by remember(animationType) { mutableStateOf(false) }
    var animTime by remember(animationType) { mutableFloatStateOf(0f) }
    var demoElapsed by remember(animationType) { mutableFloatStateOf(0f) }
    var lastSelectedStep by remember(animationType) { mutableIntStateOf(activeSubStepIndex) }

    LaunchedEffect(activeSubStepIndex) {
        if (activeSubStepIndex != lastSelectedStep) {
            lastSelectedStep = activeSubStepIndex
            if (fastPreviewLoop) {
                demoElapsed = activeSubStepIndex * 4.2f
            }
        }
    }

    val speedMul = playbackSpeed.coerceIn(0.6f, 1.5f)
    val demoStepDuration = 4.2f

    // Frame-locked breathing clock that cleanly pauses when user taps Pause
    LaunchedEffect(animationType, isPlaying, speedMul, fastPreviewLoop) {
        var prevNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                val dt = if (prevNanos == 0L) 0.016f else ((nanos - prevNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                prevNanos = nanos
                if (isPlaying) {
                    animTime += dt * speedMul
                    if (fastPreviewLoop) {
                        demoElapsed += dt * speedMul
                    }
                }
            }
        }
    }

    val displayStepIndex = if (fastPreviewLoop) {
        ((demoElapsed / demoStepDuration).toInt() % 3).coerceIn(0, 2)
    } else {
        activeSubStepIndex.coerceIn(0, 2)
    }
    val displayStepProgress = if (fastPreviewLoop) {
        ((demoElapsed % demoStepDuration) / demoStepDuration).coerceIn(0f, 1f)
    } else {
        subStepProgress.coerceIn(0f, 1f)
    }

    val activeFrame = frames[displayStepIndex]
    val liveCaption = if (fastPreviewLoop) {
        val label = visualSubSteps[displayStepIndex].label.get(language)
        val prefix = when (language) {
            AppLanguage.MARATHI, AppLanguage.HINDI -> "स्टेप ${toDevanagariDigit(displayStepIndex + 1)}"
            AppLanguage.ENGLISH -> "Step ${displayStepIndex + 1}"
        }
        "$prefix: $label"
    } else {
        activeCaption
    }

    val instructorShortName = when (language) {
        AppLanguage.MARATHI, AppLanguage.HINDI -> "अनन्या"
        AppLanguage.ENGLISH -> "Ananya"
    }

    val loopLabel = when (language) {
        AppLanguage.MARATHI -> if (fastPreviewLoop) "फास्ट लूप" else "सिंक डेमो"
        AppLanguage.HINDI -> if (fastPreviewLoop) "फास्ट लूप" else "सिंक डेमो"
        AppLanguage.ENGLISH -> if (fastPreviewLoop) "Fast Loop" else "Voice Sync"
    }

    val stepAccent by animateColorAsState(
        targetValue = when (displayStepIndex) {
            0 -> SaffronPrimary
            1 -> TurmericAccent
            else -> PeachGlow
        },
        animationSpec = tween(420),
        label = "human_stage_accent"
    )

    // Subtle organic living camera breathing + chest rise
    val gentleBreathWave = if (isPlaying) sin(animTime * 1.15f) else 0f
    val dynamicScale = activeFrame.baseScale + gentleBreathWave * 0.018f +
        ((if (isPlaying) breathingPhase.targetScale else 0.72f) - 0.72f) * 0.025f
    val driftX = if (isPlaying) sin(animTime * 0.55f) * 10f else 0f
    val driftY = if (isPlaying) sin(animTime * 0.90f) * 6f else 0f

    val portraitPreview = if (isPreview) painterResource(R.drawable.img_instructor_portrait_1798359214262) else null

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(26.dp))
            .background(if (isDark) Color(0xFF1A2220) else Color(0xFFEDE4D7))
            .semantics { contentDescription = liveCaption }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button
            ) { onTogglePlayPause?.invoke() }
    ) {
        // 1. Silky Photorealistic Instructor Cross-Dissolve (1 -> 2 -> 3)
        AnimatedContent(
            targetState = displayStepIndex,
            transitionSpec = {
                fadeIn(animationSpec = tween(920, easing = FastOutSlowInEasing)) togetherWith
                    fadeOut(animationSpec = tween(920, easing = FastOutSlowInEasing))
            },
            label = "real_instructor_frame",
            modifier = Modifier.fillMaxSize()
        ) { frameIndex ->
            val frame = frames[frameIndex]
            val framePreview = if (isPreview) painterResource(frame.resId) else null

            AsyncImage(
                model = frame.resId,
                placeholder = framePreview,
                error = framePreview,
                contentDescription = liveCaption,
                contentScale = ContentScale.Crop,
                alignment = frame.alignment,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = dynamicScale
                        scaleY = dynamicScale
                        translationX = frame.offsetXFraction * size.width + driftX
                        translationY = frame.offsetYFraction * size.height + driftY
                    }
            )
        }

        // 2. Subtle Breathing Lotus Lottie overlay for meditative / pranayama poses
        if (hasBreathingGuide || animationType == YogaAnimationType.SHAVASANA || animationType == YogaAnimationType.BHRAMARI) {
            LottieYogaAnimation(
                lottieRes = lottieRawForPose(animationType),
                isPlaying = isPlaying,
                alpha = if (isPlaying) 0.24f else 0.10f,
                speed = 0.72f * speedMul,
                modifier = Modifier.fillMaxSize()
            )
        }

        // 2b. Subtle Warm Studio Light Motes & Breath-Synced Real-World Overlay
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val activeAlpha = if (isPlaying) 1f else 0.25f

            // Very delicate sunlit floating dust motes
            for (i in 0..5) {
                val t = ((animTime * 0.14f + i * 0.17f) % 1f)
                val mx = w * (0.14f + i * 0.14f) + sin(t * 2f * PI + i).toFloat() * 14f
                val my = h * (0.85f - t * 0.72f)
                val ma = sin(t * PI).toFloat() * 0.30f * activeAlpha
                drawCircle(
                    color = Color(0xFFFFF4D6).copy(alpha = ma),
                    radius = 3.5f + (i % 2) * 2f,
                    center = Offset(mx, my)
                )
            }

            // Pose-specific subtle invisible-action cues (breath / humming / stretch)
            when (animationType) {
                YogaAnimationType.PRANAYAMA -> {
                    val isInhale = displayStepIndex == 0
                    val isHold = displayStepIndex == 1
                    val cy = h * 0.34f
                    if (isHold) {
                        val pulse = 0.90f + sin(animTime * 2.2f) * 0.10f
                        drawCircle(
                            color = TurmericAccent.copy(alpha = 0.45f * activeAlpha),
                            radius = h * 0.16f * pulse,
                            center = Offset(cx, cy),
                            style = Stroke(width = 3.5f)
                        )
                    } else {
                        val color = if (isInhale) Color(0xFF6DD5BE) else PeachGlow
                        for (i in 0..3) {
                            val t = (animTime * 0.85f + i * 0.25f) % 1f
                            val startX = if (isInhale) cx - w * 0.26f else cx + w * 0.04f
                            val endX = if (isInhale) cx - w * 0.04f else cx + w * 0.26f
                            val px = startX + (endX - startX) * t
                            val py = cy + sin(t * PI * 2f).toFloat() * 8f
                            drawCircle(
                                color = color.copy(alpha = sin(t * PI).toFloat() * 0.80f * activeAlpha),
                                radius = 5.5f,
                                center = Offset(px, py)
                            )
                        }
                    }
                }

                YogaAnimationType.BHRAMARI -> {
                    if (displayStepIndex == 2) {
                        for (ring in 0..2) {
                            val t = (animTime * 0.6f + ring * 0.33f) % 1f
                            drawCircle(
                                color = TurmericAccent.copy(alpha = (1f - t) * 0.50f * activeAlpha),
                                radius = h * (0.10f + t * 0.28f),
                                center = Offset(cx, h * 0.30f),
                                style = Stroke(width = 3.5f)
                            )
                        }
                    }
                }

                YogaAnimationType.KAPALBHATI -> {
                    if (displayStepIndex == 1) {
                        val t = (animTime * 1.55f) % 1f
                        drawCircle(
                            color = TurmericAccent.copy(alpha = (1f - t) * 0.55f * activeAlpha),
                            radius = h * (0.06f + t * 0.14f),
                            center = Offset(cx, h * 0.58f),
                            style = Stroke(width = 4f)
                        )
                    }
                }

                YogaAnimationType.TADASANA,
                YogaAnimationType.SURYA_NAMASKAR -> {
                    if (displayStepIndex >= 1) {
                        val flow = (animTime * 0.65f) % 1f
                        val y = h * (0.64f - flow * 0.30f)
                        val a = sin(flow * PI).toFloat() * 0.62f * activeAlpha
                        for (sideX in listOf(w * 0.24f, w * 0.76f)) {
                            drawLine(PureWhite.copy(alpha = a), Offset(sideX, y + 18f), Offset(sideX, y), 3.5f, StrokeCap.Round)
                            drawLine(PureWhite.copy(alpha = a), Offset(sideX, y), Offset(sideX - 8f, y + 10f), 3.5f, StrokeCap.Round)
                            drawLine(PureWhite.copy(alpha = a), Offset(sideX, y), Offset(sideX + 8f, y + 10f), 3.5f, StrokeCap.Round)
                        }
                    }
                }

                else -> Unit
            }
        }

        // 3. Top-Left Personal Instructor Identity Pill with Real Portrait Avatar
        Surface(
            shape = RoundedCornerShape(50),
            color = if (isDark) ObsidianDeep.copy(alpha = 0.72f) else PureWhite.copy(alpha = 0.90f),
            border = BorderStroke(1.dp, stepAccent.copy(alpha = 0.70f)),
            shadowElevation = if (isDark) 0.dp else 3.dp,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier.padding(start = 4.dp, end = 10.dp, top = 4.dp, bottom = 4.dp)
            ) {
                Box(modifier = Modifier.size(24.dp)) {
                    AsyncImage(
                        model = R.drawable.img_instructor_portrait_1798359214262,
                        placeholder = portraitPreview,
                        error = portraitPreview,
                        contentDescription = instructorShortName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                    if (isPlaying) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .align(Alignment.BottomEnd)
                                .clip(CircleShape)
                                .background(PureWhite)
                                .padding(1.dp)
                                .clip(CircleShape)
                                .background(stepAccent)
                        )
                    }
                }
                val stepText = when (language) {
                    AppLanguage.MARATHI, AppLanguage.HINDI -> "${toDevanagariDigit(displayStepIndex + 1)}/३"
                    AppLanguage.ENGLISH -> "${displayStepIndex + 1}/3"
                }
                Text(
                    text = "$instructorShortName • $stepText",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = c.inkPrimary
                )
            }
        }

        // 4. Top-Right Voice-Sync / Fast Loop Toggle
        Surface(
            onClick = { fastPreviewLoop = !fastPreviewLoop },
            shape = RoundedCornerShape(50),
            color = if (!fastPreviewLoop) {
                if (isDark) SaffronPrimary else c.primary
            } else {
                if (isDark) ObsidianDeep.copy(alpha = 0.72f) else PureWhite.copy(alpha = 0.90f)
            },
            border = BorderStroke(1.dp, if (!fastPreviewLoop) Color.Transparent else c.glassStroke),
            shadowElevation = if (isDark) 0.dp else 3.dp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
                .minimumInteractiveComponentSize()
                .testTag("human_stage_loop_toggle")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = if (fastPreviewLoop) Icons.Rounded.Loop else Icons.Rounded.Sync,
                    contentDescription = loopLabel,
                    tint = if (!fastPreviewLoop) (if (isDark) ObsidianDeep else PureWhite) else c.inkPrimary,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = loopLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (!fastPreviewLoop) (if (isDark) ObsidianDeep else PureWhite) else c.inkPrimary
                )
            }
        }

        // 5. Soft Pause Dim + Center Play Overlay when Paused
        if (!isPlaying) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianDeep.copy(alpha = 0.26f))
            )
            Surface(
                shape = CircleShape,
                color = ObsidianDeep.copy(alpha = 0.68f),
                border = BorderStroke(1.5.dp, PureWhite.copy(alpha = 0.88f)),
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(62.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = when (language) {
                            AppLanguage.MARATHI -> "सुरू करा"
                            AppLanguage.HINDI -> "शुरू करें"
                            AppLanguage.ENGLISH -> "Play"
                        },
                        tint = PureWhite,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
        }

        // 6. Clean Bottom Glass Caption + 3-Segment Step Progress Bar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.45f to Color(0x99121A17),
                        1f to Color(0xDF0D1412)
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
                        color = PureWhite.copy(alpha = 0.88f)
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

/**
 * Warm personal coaching card featuring Acharya Ananya's real portrait avatar,
 * live speaking pulse, conversational instruction text, and 1-tap replay voice button.
 */
@Composable
fun HumanInstructorCoachCard(
    language: AppLanguage,
    cueText: String,
    isPlaying: Boolean,
    onRepeatCue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = yogColors
    val isPreview = LocalInspectionMode.current
    val portraitPreview = if (isPreview) painterResource(R.drawable.img_instructor_portrait_1798359214262) else null

    val coachName = when (language) {
        AppLanguage.MARATHI -> "आचार्या अनन्या • तुमची योग प्रशिक्षिका"
        AppLanguage.HINDI -> "आचार्या अनन्या • आपकी योग शिक्षिका"
        AppLanguage.ENGLISH -> "Acharya Ananya • Your Yoga Instructor"
    }
    val replayLabel = when (language) {
        AppLanguage.MARATHI -> "पुन्हा ऐका"
        AppLanguage.HINDI -> "फिर सुनें"
        AppLanguage.ENGLISH -> "Replay cue"
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = c.card,
        border = BorderStroke(1.dp, if (isPlaying) c.primary.copy(alpha = 0.42f) else c.glassStroke),
        shadowElevation = if (c.isDark) 0.dp else 3.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("human_instructor_coach_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Circular DSLR Instructor Portrait with live speaking halo
            Surface(
                shape = CircleShape,
                border = BorderStroke(
                    width = 2.dp,
                    color = if (isPlaying) c.primary else c.glassStroke
                ),
                color = c.cardElevated,
                modifier = Modifier.size(46.dp)
            ) {
                if (isPreview) {
                    Image(
                        painter = painterResource(R.drawable.img_instructor_portrait_1798359214262),
                        contentDescription = coachName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    AsyncImage(
                        model = R.drawable.img_instructor_portrait_1798359214262,
                        placeholder = portraitPreview,
                        error = portraitPreview,
                        contentDescription = coachName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = coachName,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = c.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    ActiveVoiceEqualizer(active = isPlaying, color = c.primary)
                }
                Text(
                    text = cueText,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.inkPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                onClick = onRepeatCue,
                shape = CircleShape,
                color = c.primary.copy(alpha = if (c.isDark) 0.24f else 0.12f),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("instructor_replay_cue_btn")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.RecordVoiceOver,
                        contentDescription = replayLabel,
                        tint = c.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

private fun toDevanagariDigit(n: Int): String = n.toString()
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
