package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.UiStrings
import com.example.ui.components.LottieYogaAnimation
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.yogColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Serene Sunrise Splash screen supporting both Dark Mode and Light Mode.
 */
@Composable
fun SplashScreen(
    strings: UiStrings,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = yogColors
    val progress = remember { Animatable(0f) }
    val contentAlpha = remember { Animatable(0f) }
    val artScale = remember { Animatable(0.94f) }
    var navigated by remember { mutableStateOf(false) }

    fun proceed() {
        if (!navigated) {
            navigated = true
            onFinished()
        }
    }

    LaunchedEffect(Unit) {
        launch {
            contentAlpha.animateTo(1f, animationSpec = tween(700, easing = FastOutSlowInEasing))
        }
        launch {
            artScale.animateTo(1f, animationSpec = tween(1100, easing = FastOutSlowInEasing))
        }
        progress.animateTo(1f, animationSpec = tween(2600, easing = LinearEasing))
        delay(80)
        proceed()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        c.sunriseTop,
                        c.sunriseMid,
                        c.sunriseFade,
                        c.bg,
                        c.deep
                    )
                )
            )
            .testTag("splash_screen")
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .alpha(contentAlpha.value)
        ) {
            val haloCenter = Offset(size.width * 0.5f, size.height * 0.36f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        c.sunriseTop.copy(alpha = if (c.isDark) 0.44f else 0.55f),
                        RoseAccent.copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    center = haloCenter,
                    radius = size.width * 0.72f
                ),
                center = haloCenter,
                radius = size.width * 0.72f
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(480.dp)
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .alpha(contentAlpha.value),
            contentAlignment = Alignment.Center
        ) {
            LottieYogaAnimation(
                lottieRes = R.raw.lottie_breathing_lotus,
                isPlaying = true,
                alpha = if (c.isDark) 0.72f else 0.52f,
                speed = 0.85f,
                modifier = Modifier.size(370.dp)
            )

            val isPreview = LocalInspectionMode.current
            Surface(
                shape = CircleShape,
                color = Color.Transparent,
                border = BorderStroke(1.5.dp, c.inkPrimary.copy(alpha = 0.20f)),
                shadowElevation = if (c.isDark) 0.dp else 10.dp,
                modifier = Modifier
                    .size(270.dp)
                    .scale(artScale.value)
            ) {
                AsyncImage(
                    model = R.drawable.img_pose_pranayama_1798108501337,
                    contentDescription = strings.appName,
                    placeholder = if (isPreview) painterResource(R.drawable.img_pose_pranayama_1798108501337) else null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                c.bg.copy(alpha = 0.78f),
                                c.bg
                            )
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 28.dp)
                .alpha(contentAlpha.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = c.glassFill,
                border = BorderStroke(1.dp, c.glassStroke),
                shadowElevation = if (c.isDark) 0.dp else 6.dp,
                modifier = Modifier.size(58.dp)
            ) {
                val isPreviewBadge = LocalInspectionMode.current
                AsyncImage(
                    model = R.drawable.app_logo_badge,
                    contentDescription = strings.appName,
                    placeholder = if (isPreviewBadge) painterResource(R.drawable.app_logo_badge) else null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Text(
                text = strings.appName,
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = c.inkPrimary,
                textAlign = TextAlign.Center
            )

            Text(
                text = strings.tagline,
                style = MaterialTheme.typography.bodyLarge,
                color = c.inkSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Surface(
                onClick = ::proceed,
                shape = RoundedCornerShape(50),
                color = if (c.isDark) PureWhite else c.primary,
                border = BorderStroke(1.dp, if (c.isDark) c.inkAccentSoft else c.primary),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .testTag("splash_get_started_btn")
            ) {
                val ctaInk = if (c.isDark) c.deep else PureWhite
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = strings.playBtn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ctaInk
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = if (c.isDark) c.primary else PureWhite.copy(alpha = 0.78f),
                        modifier = Modifier.size(22.dp)
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = ctaInk,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth(0.55f)
                    .height(3.dp)
                    .clip(RoundedCornerShape(50))
                    .background(c.inkPrimary.copy(alpha = 0.14f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.value.coerceIn(0f, 1f))
                        .height(3.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(c.primary, c.rose, c.lavender)
                            )
                        )
                )
            }

            Text(
                text = strings.developedBy,
                style = MaterialTheme.typography.labelMedium,
                color = c.inkSecondary.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )
        }
    }
}
