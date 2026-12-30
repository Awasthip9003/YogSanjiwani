package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GifBox
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.request.ImageRequest
import com.example.data.AppLanguage
import com.example.data.YogaAnimationType
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.yogColors
import java.io.File

/**
 * Clean, centered Video/GIF Container that auto-plays the yoga instructor's looping GIF.
 * Uses any custom AI-generated GIF uploaded by the user (Runway/Kling/Luma/Veo), or falls
 * back automatically to our bundled looping pose GIFs in res/raw/.
 */
@Composable
fun AutoLoopYogaGifContainer(
    animationType: YogaAnimationType,
    customGifPath: String?,
    gifImageLoader: ImageLoader,
    contentDescription: String,
    modifier: Modifier = Modifier,
    isPlaying: Boolean = true,
    showBadge: Boolean = true,
    compactBadge: Boolean = false,
    contentScale: ContentScale = ContentScale.Fit,
    language: AppLanguage = AppLanguage.MARATHI,
    onTogglePlayPause: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val c = yogColors
    val isPreview = LocalInspectionMode.current

    val hasCustomGif = remember(customGifPath) {
        !customGifPath.isNullOrBlank() && File(customGifPath).exists()
    }
    val rawGifRes = remember(animationType) { poseGifRawRes(animationType) }
    val previewRes = remember(animationType) { poseDrawableRes(animationType) }

    val imageRequest = remember(context, customGifPath, hasCustomGif, rawGifRes) {
        val data: Any = if (hasCustomGif) File(customGifPath!!) else rawGifRes
        ImageRequest.Builder(context)
            .data(data)
            .crossfade(true)
            .setParameter(GifDecoder.REPEAT_COUNT_KEY, -1)
            .build()
    }

    val containerBg = if (c.isDark) Color(0xFF1A2220) else Color(0xFFF7F2E8)
    val breathTransition = rememberInfiniteTransition(label = "gif_breath_pulse")
    val breathScale = if (isPlaying && !compactBadge) {
        breathTransition.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.028f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "gif_scale"
        ).value
    } else {
        1.0f
    }

    Box(
        modifier = modifier
            .background(containerBg)
            .let { base ->
                if (onTogglePlayPause != null) {
                    base.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.Button
                    ) { onTogglePlayPause() }
                } else {
                    base
                }
            },
        contentAlignment = Alignment.Center
    ) {
        if (isPreview || (!isPlaying && !compactBadge)) {
            // Freeze on crisp static studio frame when session is paused
            Image(
                painter = painterResource(previewRes),
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            AsyncImage(
                model = imageRequest,
                imageLoader = gifImageLoader,
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = breathScale
                        scaleY = breathScale
                    }
            )
        }

        if (showBadge) {
            val badgeLabel = if (compactBadge) {
                "GIF"
            } else {
                when (language) {
                    AppLanguage.MARATHI -> if (hasCustomGif) "तुमचा GIF • लूप" else "GIF • ऑटो लूप"
                    AppLanguage.HINDI -> if (hasCustomGif) "आपका GIF • लूप" else "GIF • ऑटो लूप"
                    AppLanguage.ENGLISH -> if (hasCustomGif) "Custom GIF • Loop" else "GIF • Auto Loop"
                }
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = ObsidianDeep.copy(alpha = 0.68f),
                border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.25f)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(if (compactBadge) 8.dp else 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.padding(
                        horizontal = if (compactBadge) 7.dp else 10.dp,
                        vertical = if (compactBadge) 2.dp else 5.dp
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GifBox,
                        contentDescription = null,
                        tint = SaffronPrimary,
                        modifier = Modifier.size(if (compactBadge) 12.dp else 15.dp)
                    )
                    Text(
                        text = badgeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite,
                        maxLines = 1
                    )
                }
            }
        }

        if (!isPlaying && onTogglePlayPause != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianDeep.copy(alpha = 0.28f))
            )
            Surface(
                shape = CircleShape,
                color = ObsidianDeep.copy(alpha = 0.68f),
                border = BorderStroke(1.5.dp, PureWhite.copy(alpha = 0.88f)),
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(58.dp)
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
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }
    }
}

/**
 * Clean Countdown Timer bar displayed prominently right underneath the centered GIF/Instructor stage.
 */
@Composable
fun StepCountdownStrip(
    remainingLabel: String,
    totalLabel: String,
    stepTitle: String,
    progressFraction: Float,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val c = yogColors
    val timerHeading = when (language) {
        AppLanguage.MARATHI -> "काउंटडाउन टायमर"
        AppLanguage.HINDI -> "काउंटडाउन टाइमर"
        AppLanguage.ENGLISH -> "Countdown Timer"
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = c.card,
        border = BorderStroke(1.dp, c.primary.copy(alpha = if (c.isDark) 0.35f else 0.22f)),
        shadowElevation = if (c.isDark) 0.dp else 3.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("step_countdown_strip")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = c.primary.copy(alpha = if (c.isDark) 0.22f else 0.12f),
                        modifier = Modifier.size(28.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = timerHeading,
                                tint = c.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = timerHeading,
                            style = MaterialTheme.typography.labelSmall,
                            color = c.inkSecondary,
                            maxLines = 1
                        )
                        Text(
                            text = stepTitle,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = c.inkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = remainingLabel,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = c.primary,
                        modifier = Modifier.testTag("step_countdown_value")
                    )
                    Text(
                        text = "/ $totalLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.inkSecondary,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { progressFraction.coerceIn(0f, 1f) },
                color = c.primary,
                trackColor = c.inkPrimary.copy(alpha = 0.10f),
                strokeCap = StrokeCap.Round,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
            )
        }
    }
}
