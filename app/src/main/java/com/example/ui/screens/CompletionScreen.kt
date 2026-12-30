package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.WellnessAnalytics
import com.example.ui.YogaUiState
import com.example.ui.components.LottieYogaAnimation
import com.example.ui.components.MandalaBackdrop
import com.example.ui.theme.PureWhite
import com.example.ui.theme.yogColors

@Composable
fun CompletionScreen(
    uiState: YogaUiState,
    onBackHome: () -> Unit,
    onPracticeAgain: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackHome() }

    val c = yogColors
    val context = LocalContext.current
    val lang = uiState.language
    val strings = uiState.strings
    val streak = uiState.userProgress.streakDays.coerceAtLeast(1)
    val shareText = when (lang) {
        com.example.data.AppLanguage.MARATHI ->
            "मी आज योगसंजीवनी अ‍ॅपवर ${uiState.lastCompletedRoutineTitle} (${strings.formatDigits(uiState.lastCompletedMinutes, lang)} मिनिटे, ~${strings.formatDigits(uiState.lastCompletedCalories, lang)} kcal) पूर्ण केले! सलग दिवस: ${strings.formatDigits(streak, lang)}."
        com.example.data.AppLanguage.HINDI ->
            "मैंने आज योगसंजीवनी ऐप पर ${uiState.lastCompletedRoutineTitle} (${strings.formatDigits(uiState.lastCompletedMinutes, lang)} मिनट, ~${strings.formatDigits(uiState.lastCompletedCalories, lang)} kcal) पूरा किया! लगातार दिन: ${strings.formatDigits(streak, lang)}."
        com.example.data.AppLanguage.ENGLISH ->
            "I completed ${uiState.lastCompletedRoutineTitle} (${uiState.lastCompletedMinutes} min, ~${uiState.lastCompletedCalories} kcal) on YogSanjeevani! Current streak: $streak day(s)."
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = c.deep
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    brush = Brush.verticalGradient(
                        0.0f to c.sunriseTop,
                        0.32f to c.sunriseMid,
                        0.60f to c.bg,
                        1.0f to c.deep
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            MandalaBackdrop(
                modifier = Modifier.size(340.dp),
                color = c.primary.copy(alpha = if (c.isDark) 0.14f else 0.12f)
            )
            LottieYogaAnimation(
                lottieRes = R.raw.lottie_breathing_lotus,
                isPlaying = true,
                alpha = if (c.isDark) 0.60f else 0.42f,
                speed = 0.70f,
                modifier = Modifier.size(360.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .widthIn(max = 520.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    shadowElevation = 10.dp,
                    border = BorderStroke(2.5.dp, c.primary.copy(alpha = 0.75f)),
                    modifier = Modifier.size(116.dp)
                ) {
                    val isPreview = LocalInspectionMode.current
                    AsyncImage(
                        model = R.drawable.app_logo_badge,
                        contentDescription = strings.appName,
                        placeholder = if (isPreview) painterResource(R.drawable.app_logo_badge) else null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Text(
                    text = strings.completionTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = c.inkPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = strings.completionSubtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = c.inkAccentSoft,
                    textAlign = TextAlign.Center
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = c.card.copy(alpha = if (c.isDark) 0.88f else 0.96f),
                    border = BorderStroke(1.dp, c.glassStroke),
                    shadowElevation = if (c.isDark) 0.dp else 8.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = c.peach,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = "${strings.streakLabel}: ${strings.formatDigits(uiState.userProgress.streakDays.coerceAtLeast(1), lang)} ${strings.streakDaysLabel}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = c.peach
                            )
                        }

                        if (uiState.lastCompletedRoutineTitle.isNotBlank()) {
                            Text(
                                text = uiState.lastCompletedRoutineTitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = c.inkPrimary,
                                textAlign = TextAlign.Center
                            )
                        }

                        if (uiState.lastCompletedPlanDay != null) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = c.gold.copy(alpha = 0.20f),
                                border = BorderStroke(1.dp, c.gold.copy(alpha = 0.7f))
                            ) {
                                Text(
                                    text = when (lang) {
                                        com.example.data.AppLanguage.MARATHI -> "३०-दिवस कोर्स • दिवस ${strings.formatDigits(uiState.lastCompletedPlanDay, lang)} पूर्ण!"
                                        com.example.data.AppLanguage.HINDI -> "३०-दिन कोर्स • दिन ${strings.formatDigits(uiState.lastCompletedPlanDay, lang)} पूर्ण!"
                                        com.example.data.AppLanguage.ENGLISH -> "30-Day Plan • Day ${uiState.lastCompletedPlanDay} Complete!"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = c.gold,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        }

                        val milestone = WellnessAnalytics.milestoneHighlight(uiState.userProgress, lang)
                        if (milestone != null) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = c.primary.copy(alpha = if (c.isDark) 0.24f else 0.14f),
                                border = BorderStroke(1.dp, c.primary.copy(alpha = 0.55f))
                            ) {
                                Text(
                                    text = milestone,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = c.primary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = strings.formatDigits(uiState.lastCompletedMinutes, lang),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = c.rose
                                )
                                Text(
                                    text = strings.todayMinutesLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = c.inkSecondary
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = strings.formatCalories(uiState.lastCompletedCalories, lang),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = c.peach
                                )
                                Text(
                                    text = when (lang) {
                                        com.example.data.AppLanguage.MARATHI -> "कॅलरीज"
                                        com.example.data.AppLanguage.HINDI -> "कैलोरी"
                                        com.example.data.AppLanguage.ENGLISH -> "Burned"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = c.inkSecondary
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = strings.formatDigits(uiState.userProgress.totalSessions.coerceAtLeast(1), lang),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = c.inkPrimary
                                )
                                Text(
                                    text = strings.totalSessionsLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = c.inkSecondary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Button(
                    onClick = onBackHome,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("completion_home_button"),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (c.isDark) PureWhite else c.primary,
                        contentColor = if (c.isDark) c.deep else PureWhite
                    )
                ) {
                    Icon(imageVector = Icons.Rounded.Home, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.backHomeBtn,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onPracticeAgain,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("completion_repeat_button"),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, c.outline)
                ) {
                    Icon(imageVector = Icons.Rounded.Replay, contentDescription = null, tint = c.inkPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.repeatRoutineBtn,
                        style = MaterialTheme.typography.titleSmall,
                        color = c.inkPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                OutlinedButton(
                    onClick = {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        try {
                            context.startActivity(
                                Intent.createChooser(
                                    sendIntent,
                                    when (lang) {
                                        com.example.data.AppLanguage.MARATHI -> "आजची साधना शेअर करा"
                                        com.example.data.AppLanguage.HINDI -> "आज की साधना साझा करें"
                                        com.example.data.AppLanguage.ENGLISH -> "Share your session"
                                    }
                                )
                            )
                        } catch (_: ActivityNotFoundException) {
                            // No share handler installed on device
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("completion_share_button"),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, c.peach.copy(alpha = 0.7f))
                ) {
                    Icon(imageVector = Icons.Rounded.Share, contentDescription = null, tint = c.peach)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (lang) {
                            com.example.data.AppLanguage.MARATHI -> "माझी प्रगती शेअर करा"
                            com.example.data.AppLanguage.HINDI -> "अपनी प्रगति साझा करें"
                            com.example.data.AppLanguage.ENGLISH -> "Share Progress"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = c.peach,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
