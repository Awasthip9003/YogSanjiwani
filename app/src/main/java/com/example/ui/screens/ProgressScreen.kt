package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AchievementBadge
import com.example.data.AppLanguage
import com.example.data.HomeTab
import com.example.data.WeightEntry
import com.example.data.WellnessAnalytics
import com.example.ui.YogaUiState
import com.example.ui.components.AppBottomNav
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.PureWhite
import com.example.ui.theme.yogColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun ProgressScreen(
    uiState: YogaUiState,
    onSelectTab: (HomeTab) -> Unit,
    onSaveBodyMetrics: (heightCm: Int, weightKg: Float, targetWeightKg: Float) -> Unit,
    onAdjustWater: (Int) -> Unit = {},
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onSelectTab(HomeTab.HOME) }
    val c = yogColors
    val lang = uiState.language
    val strings = uiState.strings
    val progress = uiState.userProgress
    var showLogWeightDialog by remember { mutableStateOf(false) }
    val streakStats = remember(progress.completedDateKeys) {
        WellnessAnalytics.computeStreakStats(progress.completedDateKeys)
    }
    val badges = remember(progress) {
        WellnessAnalytics.computeBadges(progress)
    }

    val last7Days = remember(progress.completedDateKeys, lang) {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val mrDays = listOf("रवि", "सोम", "मंगळ", "बुध", "गुरु", "शुक्र", "शनि")
        val hiDays = listOf("रवि", "सोम", "मंगल", "बुध", "गुरु", "शुक्र", "शनि")
        val enDays = listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa")
        (6 downTo 0).map { offset ->
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -offset)
            val key = fmt.format(cal.time)
            val dowIdx = (cal.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)
            val label = when (lang) {
                AppLanguage.MARATHI -> mrDays[dowIdx]
                AppLanguage.HINDI -> hiDays[dowIdx]
                AppLanguage.ENGLISH -> enDays[dowIdx]
            }
            Triple(label, key in progress.completedDateKeys, offset == 0)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    0.0f to c.sunriseTop,
                    0.22f to c.sunriseMid,
                    0.44f to c.sunriseFade,
                    0.68f to c.bg,
                    1.0f to c.deep
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(top = 14.dp, bottom = 112.dp, start = 18.dp, end = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = when (lang) {
                            AppLanguage.MARATHI -> "तुमची प्रगती व आरोग्य"
                            AppLanguage.HINDI -> "आपकी प्रगति व स्वास्थ्य"
                            AppLanguage.ENGLISH -> "Progress & Body Metrics"
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = c.inkPrimary
                    )
                    Text(
                        text = when (lang) {
                            AppLanguage.MARATHI -> "सातत्य, कॅलरीज, वजन आणि BMI चा आढावा"
                            AppLanguage.HINDI -> "नियमितता, कैलोरी, वज़न और BMI का विवरण"
                            AppLanguage.ENGLISH -> "Track consistency, calories, weight & BMI"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.inkSecondary
                    )
                }
            }

            // 2x2 Key Metrics Grid (Streak, Calories, Minutes, Sessions)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProgressStatTile(
                            icon = Icons.Rounded.LocalFireDepartment,
                            value = strings.formatDigits(progress.streakDays, lang),
                            label = strings.streakDaysLabel,
                            accent = c.peach,
                            modifier = Modifier.weight(1f)
                        )
                        ProgressStatTile(
                            icon = Icons.Rounded.LocalFireDepartment,
                            value = strings.formatCalories(progress.totalCaloriesBurned, lang),
                            label = when (lang) {
                                AppLanguage.MARATHI -> "जळालेल्या कॅलरीज"
                                AppLanguage.HINDI -> "बर्न कैलोरी"
                                AppLanguage.ENGLISH -> "Calories Burned"
                            },
                            accent = c.rose,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProgressStatTile(
                            icon = Icons.Rounded.Timer,
                            value = strings.formatDigits(progress.totalMinutesPracticed, lang),
                            label = strings.totalMinutesLabel,
                            accent = c.gold,
                            modifier = Modifier.weight(1f)
                        )
                        ProgressStatTile(
                            icon = Icons.Rounded.SelfImprovement,
                            value = strings.formatDigits(progress.totalSessions, lang),
                            label = strings.totalSessionsLabel,
                            accent = c.lavender,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Weekly Consistency Calendar
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = c.card.copy(alpha = if (c.isDark) 0.90f else 0.98f),
                    border = BorderStroke(1.dp, c.glassStroke),
                    shadowElevation = if (c.isDark) 0.dp else 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.MARATHI -> "गेल्या ७ दिवसांचे सातत्य"
                                    AppLanguage.HINDI -> "पिछले ७ दिनों की नियमितता"
                                    AppLanguage.ENGLISH -> "Last 7 Days Consistency"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = c.inkPrimary
                            )
                            Text(
                                text = "${strings.formatDigits(progress.completedPlanDays.size, lang)}/${strings.formatDigits(30, lang)}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = c.peach
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            last7Days.forEach { (dayLabel, done, isToday) ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (done) c.primary else c.cardElevated,
                                        border = BorderStroke(
                                            width = if (isToday) 2.dp else 1.dp,
                                            color = if (isToday) c.peach else c.glassStroke
                                        ),
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            if (done) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = c.onPrimary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = dayLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isToday) c.peach else c.inkSecondary,
                                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }

                        LinearProgressIndicator(
                            progress = { (progress.completedPlanDays.size / 30f).coerceIn(0f, 1f) },
                            color = c.peach,
                            trackColor = c.inkPrimary.copy(alpha = 0.12f),
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.MARATHI -> "सर्वोत्तम सातत्य: ${strings.formatDigits(streakStats.longestStreak.coerceAtLeast(progress.streakDays), lang)} दिवस"
                                    AppLanguage.HINDI -> "सर्वश्रेष्ठ निरंतरता: ${strings.formatDigits(streakStats.longestStreak.coerceAtLeast(progress.streakDays), lang)} दिन"
                                    AppLanguage.ENGLISH -> "Best Streak: ${streakStats.longestStreak.coerceAtLeast(progress.streakDays)} days"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = c.inkSecondary,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = when (lang) {
                                    AppLanguage.MARATHI -> "३० दिवसांत सक्रिय: ${strings.formatDigits(streakStats.activeDaysLast30, lang)}"
                                    AppLanguage.HINDI -> "३० दिनों में सक्रिय: ${strings.formatDigits(streakStats.activeDaysLast30, lang)}"
                                    AppLanguage.ENGLISH -> "Active (30d): ${streakStats.activeDaysLast30}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = c.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // 30-Day Journey Heatmap Grid (5 rows x 6 columns)
            item {
                ThirtyDayPlanHeatmapCard(
                    completedPlanDays = progress.completedPlanDays,
                    nextPlanDay = progress.nextPlanDay,
                    language = lang,
                    strings = strings
                )
            }

            // Achievement Badges Strip
            item {
                AchievementsCard(
                    badges = badges,
                    language = lang,
                    strings = strings
                )
            }

            // Daily Hydration / Water Intake Tracker Card
            item {
                val waterNow = progress.waterGlassesToday
                val waterGoal = progress.waterGoalGlasses.coerceAtLeast(1)
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = c.card.copy(alpha = if (c.isDark) 0.90f else 0.98f),
                    border = BorderStroke(1.dp, c.lavender.copy(alpha = 0.45f)),
                    shadowElevation = if (c.isDark) 0.dp else 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hydration_tracker_card")
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = c.lavender)
                                Column {
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.MARATHI -> "आजचे पाणी (हायड्रेशन)"
                                            AppLanguage.HINDI -> "आज का पानी (हाइड्रेशन)"
                                            AppLanguage.ENGLISH -> "Daily Water Intake"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = c.inkPrimary
                                    )
                                    Text(
                                        text = "${strings.formatDigits(waterNow, lang)} / ${strings.formatDigits(waterGoal, lang)} " +
                                            when (lang) {
                                                AppLanguage.MARATHI, AppLanguage.HINDI -> "ग्लास"
                                                AppLanguage.ENGLISH -> "glasses"
                                            },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = c.inkSecondary
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    onClick = { onAdjustWater(-1) },
                                    shape = CircleShape,
                                    color = c.cardElevated,
                                    border = BorderStroke(1.dp, c.glassStroke),
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("water_minus_btn")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.Rounded.Remove,
                                            contentDescription = when (lang) {
                                                AppLanguage.MARATHI -> "एक ग्लास कमी करा"
                                                AppLanguage.HINDI -> "एक गिलास घटाएं"
                                                AppLanguage.ENGLISH -> "Remove glass"
                                            },
                                            tint = c.inkPrimary
                                        )
                                    }
                                }
                                Surface(
                                    onClick = { onAdjustWater(1) },
                                    shape = CircleShape,
                                    color = c.lavender,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("water_plus_btn")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.Rounded.Add,
                                            contentDescription = when (lang) {
                                                AppLanguage.MARATHI -> "एक ग्लास वाढवा"
                                                AppLanguage.HINDI -> "एक गिलास जोड़ें"
                                                AppLanguage.ENGLISH -> "Add glass"
                                            },
                                            tint = if (c.isDark) ObsidianDeep else PureWhite
                                        )
                                    }
                                }
                            }
                        }

                        LinearProgressIndicator(
                            progress = { (waterNow.toFloat() / waterGoal).coerceIn(0f, 1f) },
                            color = c.lavender,
                            trackColor = c.inkPrimary.copy(alpha = 0.12f),
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                        )
                    }
                }
            }

            // Weight & BMI Tracker Card
            item {
                val bmi = progress.bmiValue
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = c.card.copy(alpha = if (c.isDark) 0.90f else 0.98f),
                    border = BorderStroke(1.dp, c.glassStroke),
                    shadowElevation = if (c.isDark) 0.dp else 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("weight_bmi_card")
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.MonitorWeight, contentDescription = null, tint = c.peach)
                                Text(
                                    text = when (lang) {
                                        AppLanguage.MARATHI -> "वजन व BMI ट्रॅकर"
                                        AppLanguage.HINDI -> "वज़न व BMI ट्रैकर"
                                        AppLanguage.ENGLISH -> "Weight & BMI Tracker"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = c.inkPrimary
                                )
                            }

                            Surface(
                                onClick = { showLogWeightDialog = true },
                                shape = RoundedCornerShape(50),
                                color = if (c.isDark) PureWhite else c.primary,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("log_weight_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        tint = if (c.isDark) ObsidianDeep else PureWhite,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.MARATHI -> "नोंदवा"
                                            AppLanguage.HINDI -> "दर्ज करें"
                                            AppLanguage.ENGLISH -> "Log"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (c.isDark) ObsidianDeep else PureWhite
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = if (progress.weightKg > 0f) {
                                        "${"%.1f".format(Locale.US, progress.weightKg)} kg"
                                    } else "--",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = c.inkPrimary
                                )
                                Text(
                                    text = when (lang) {
                                        AppLanguage.MARATHI -> "सध्याचे वजन"
                                        AppLanguage.HINDI -> "वर्तमान वज़न"
                                        AppLanguage.ENGLISH -> "Current"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.inkSecondary
                                )
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = if (bmi != null) "${"%.1f".format(Locale.US, bmi)}" else "--",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = c.gold
                                )
                                Text(
                                    text = "BMI • ${progress.bmiLabel(lang)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.inkAccentSoft
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (progress.targetWeightKg > 0f) {
                                        "${"%.1f".format(Locale.US, progress.targetWeightKg)} kg"
                                    } else "--",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = c.rose
                                )
                                Text(
                                    text = when (lang) {
                                        AppLanguage.MARATHI -> "ध्येय वजन"
                                        AppLanguage.HINDI -> "लक्ष्य वज़न"
                                        AppLanguage.ENGLISH -> "Goal"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.inkSecondary
                                )
                            }
                        }

                        if (bmi != null) {
                            BmiSpectrumBar(
                                bmi = bmi,
                                markerColor = c.gold,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (progress.weightHistory.isNotEmpty()) {
                            val minWeight = progress.weightHistory.minOf { it.weightKg }
                            val maxWeight = progress.weightHistory.maxOf { it.weightKg }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                val minLabel = when (lang) {
                                    AppLanguage.MARATHI -> "किमान"
                                    AppLanguage.HINDI -> "न्यूनतम"
                                    AppLanguage.ENGLISH -> "Min"
                                }
                                val maxLabel = when (lang) {
                                    AppLanguage.MARATHI -> "कमाल"
                                    AppLanguage.HINDI -> "अधिकतम"
                                    AppLanguage.ENGLISH -> "Max"
                                }
                                Text(
                                    text = "$minLabel: ${"%.1f".format(Locale.US, minWeight)} kg",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.inkSecondary
                                )
                                Text(
                                    text = "$maxLabel: ${"%.1f".format(Locale.US, maxWeight)} kg",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.inkSecondary
                                )
                            }
                            WeightTrendChart(
                                entries = progress.weightHistory,
                                targetWeightKg = progress.targetWeightKg,
                                lineColor = c.peach,
                                goalLineColor = c.rose.copy(alpha = 0.72f),
                                fillTop = c.peach.copy(alpha = 0.34f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(118.dp)
                            )
                        } else {
                            Text(
                                text = when (lang) {
                                    AppLanguage.MARATHI -> "वजन बदलाचा आलेख पाहण्यासाठी आजचे वजन व उंची नोंदवा."
                                    AppLanguage.HINDI -> "वज़न ग्राफ़ देखने के लिए आज का वज़न व लंबाई दर्ज करें।"
                                    AppLanguage.ENGLISH -> "Log your weight and height to track your BMI and trend chart."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = c.inkSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Active Health Safety Conditions Card
            item {
                Surface(
                    onClick = onOpenProfile,
                    shape = RoundedCornerShape(22.dp),
                    color = c.card.copy(alpha = if (c.isDark) 0.88f else 0.98f),
                    border = BorderStroke(1.dp, c.glassStroke),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.HealthAndSafety,
                            contentDescription = null,
                            tint = if (progress.healthConditions.isNotEmpty()) c.peach else c.inkSecondary,
                            modifier = Modifier.size(26.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.MARATHI -> "आरोग्य सुरक्षा सेटिंग्ज"
                                    AppLanguage.HINDI -> "स्वास्थ्य सुरक्षा सेटिंग्स"
                                    AppLanguage.ENGLISH -> "Health Safety Filters"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = c.inkPrimary
                            )
                            Text(
                                text = if (progress.healthConditions.isEmpty()) {
                                    when (lang) {
                                        AppLanguage.MARATHI -> "कोणताही फिल्टर निवडलेला नाही (प्रोफाइलमध्ये बदला)"
                                        AppLanguage.HINDI -> "कोई फ़िल्टर नहीं चुना गया"
                                        AppLanguage.ENGLISH -> "None active • tap to customize in Profile"
                                    }
                                } else {
                                    progress.healthConditions.joinToString(", ") { it.title(lang) }
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = c.inkSecondary
                            )
                        }
                    }
                }
            }
        }

        AppBottomNav(
            activeTab = HomeTab.PROGRESS,
            language = lang,
            onSelectTab = onSelectTab,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 16.dp)
        )
    }

    if (showLogWeightDialog) {
        LogBodyMetricsDialog(
            initialHeight = progress.heightCm,
            initialWeight = progress.weightKg,
            initialTarget = progress.targetWeightKg,
            language = lang,
            onDismiss = { showLogWeightDialog = false },
            onSave = { h, w, t ->
                onSaveBodyMetrics(h, w, t)
                showLogWeightDialog = false
            }
        )
    }
}

@Composable
private fun ProgressStatTile(
    icon: ImageVector,
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val c = yogColors
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = c.card.copy(alpha = if (c.isDark) 0.90f else 0.98f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.40f)),
        shadowElevation = if (c.isDark) 0.dp else 4.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = c.inkPrimary,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = c.inkSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ThirtyDayPlanHeatmapCard(
    completedPlanDays: Set<Int>,
    nextPlanDay: Int,
    language: AppLanguage,
    strings: com.example.data.UiStrings
) {
    val c = yogColors
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = c.card.copy(alpha = if (c.isDark) 0.90f else 0.98f),
        border = BorderStroke(1.dp, c.glassStroke),
        shadowElevation = if (c.isDark) 0.dp else 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("thirty_day_heatmap_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when (language) {
                        AppLanguage.MARATHI -> "३० दिवसांचा प्रगती नकाशा"
                        AppLanguage.HINDI -> "३० दिनों का प्रगति नक्शा"
                        AppLanguage.ENGLISH -> "30-Day Journey Map"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = c.inkPrimary
                )
                Text(
                    text = "${strings.formatDigits((completedPlanDays.size * 100) / 30, language)}%",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = c.primary
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                (0 until 5).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        (1..6).forEach { col ->
                            val dayNum = row * 6 + col
                            val done = dayNum in completedPlanDays
                            val isNext = dayNum == nextPlanDay && !done
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = when {
                                    done -> c.primary
                                    isNext -> c.peach.copy(alpha = 0.22f)
                                    else -> c.cardElevated
                                },
                                border = BorderStroke(
                                    width = if (isNext) 1.5.dp else 1.dp,
                                    color = when {
                                        done -> c.primary
                                        isNext -> c.peach
                                        else -> c.glassStroke
                                    }
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = strings.formatDigits(dayNum, language),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (done || isNext) FontWeight.Bold else FontWeight.Medium,
                                        color = when {
                                            done -> c.onPrimary
                                            isNext -> c.peach
                                            else -> c.inkSecondary
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AchievementsCard(
    badges: List<AchievementBadge>,
    language: AppLanguage,
    strings: com.example.data.UiStrings
) {
    val c = yogColors
    val unlockedCount = badges.count { it.unlocked }
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = c.card.copy(alpha = if (c.isDark) 0.90f else 0.98f),
        border = BorderStroke(1.dp, c.glassStroke),
        shadowElevation = if (c.isDark) 0.dp else 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("achievements_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = c.gold)
                    Text(
                        text = when (language) {
                            AppLanguage.MARATHI -> "मिळवलेली पदके व टप्पे"
                            AppLanguage.HINDI -> "उपलब्धियां व पदक"
                            AppLanguage.ENGLISH -> "Achievements & Badges"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = c.inkPrimary
                    )
                }
                Text(
                    text = "${strings.formatDigits(unlockedCount, language)}/${strings.formatDigits(badges.size, language)}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = c.gold
                )
            }

            badges.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { badge ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (badge.unlocked) {
                                c.gold.copy(alpha = if (c.isDark) 0.16f else 0.12f)
                            } else {
                                c.cardElevated
                            },
                            border = BorderStroke(
                                1.dp,
                                if (badge.unlocked) c.gold.copy(alpha = 0.65f) else c.glassStroke
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (badge.unlocked) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = if (badge.unlocked) c.gold else c.inkSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = badge.title.get(language),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (badge.unlocked) c.inkPrimary else c.inkSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = badge.subtitle.get(language),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.inkSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                LinearProgressIndicator(
                                    progress = { badge.progressFraction },
                                    color = if (badge.unlocked) c.gold else c.primary.copy(alpha = 0.55f),
                                    trackColor = c.inkPrimary.copy(alpha = 0.10f),
                                    strokeCap = StrokeCap.Round,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(50))
                                )
                            }
                        }
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun BmiSpectrumBar(
    bmi: Float,
    markerColor: Color,
    modifier: Modifier = Modifier
) {
    val fraction = WellnessAnalytics.bmiSpectrumFraction(bmi)
    Box(modifier = modifier.height(14.dp), contentAlignment = Alignment.CenterStart) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50))
        ) {
            Box(modifier = Modifier.weight(0.175f).height(8.dp).background(Color(0xFF5D9CEC))) // <18.5
            Box(modifier = Modifier.weight(0.325f).height(8.dp).background(Color(0xFF3E9E75))) // 18.5..25
            Box(modifier = Modifier.weight(0.25f).height(8.dp).background(Color(0xFFE5A93C)))  // 25..30
            Box(modifier = Modifier.weight(0.25f).height(8.dp).background(Color(0xFFD96459)))  // >30
        }
        Canvas(modifier = Modifier.fillMaxSize()) {
            val x = (size.width * fraction).coerceIn(7f, size.width - 7f)
            drawCircle(color = Color.White, radius = 8.dp.toPx(), center = Offset(x, size.height / 2f))
            drawCircle(color = markerColor, radius = 5.dp.toPx(), center = Offset(x, size.height / 2f))
        }
    }
}

@Composable
private fun WeightTrendChart(
    entries: List<WeightEntry>,
    targetWeightKg: Float,
    lineColor: Color,
    goalLineColor: Color,
    fillTop: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (entries.isEmpty()) return@Canvas
        val hasGoal = targetWeightKg in 25f..250f
        val allValues = if (hasGoal) entries.map { it.weightKg } + targetWeightKg else entries.map { it.weightKg }
        val minW = (allValues.minOrNull() ?: 60f) - 1f
        val maxW = ((allValues.maxOrNull() ?: 70f) + 1f).coerceAtLeast(minW + 2f)
        val span = maxW - minW
        val stepX = if (entries.size > 1) size.width / (entries.size - 1) else 0f

        if (hasGoal) {
            val goalRatio = ((targetWeightKg - minW) / span).coerceIn(0f, 1f)
            val goalY = size.height - (goalRatio * (size.height - 20f)) - 10f
            drawLine(
                color = goalLineColor,
                start = Offset(0f, goalY),
                end = Offset(size.width, goalY),
                strokeWidth = 3f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
            )
        }

        val points = entries.mapIndexed { idx, entry ->
            val x = if (entries.size == 1) size.width / 2f else idx * stepX
            val ratio = ((entry.weightKg - minW) / span).coerceIn(0f, 1f)
            val y = size.height - (ratio * (size.height - 20f)) - 10f
            Offset(x, y)
        }

        if (points.size > 1) {
            val fillPath = Path().apply {
                moveTo(points.first().x, size.height)
                points.forEach { lineTo(it.x, it.y) }
                lineTo(points.last().x, size.height)
                close()
            }
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(colors = listOf(fillTop, Color.Transparent))
            )

            val strokePath = Path().apply {
                moveTo(points.first().x, points.first().y)
                points.drop(1).forEach { lineTo(it.x, it.y) }
            }
            drawPath(
                path = strokePath,
                color = lineColor,
                style = Stroke(width = 6f, cap = StrokeCap.Round)
            )
        }

        points.forEach { p ->
            drawCircle(color = lineColor, radius = 9f, center = p)
            drawCircle(color = Color.White, radius = 4f, center = p)
        }
    }
}

@Composable
private fun LogBodyMetricsDialog(
    initialHeight: Int,
    initialWeight: Float,
    initialTarget: Float,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (heightCm: Int, weightKg: Float, targetWeightKg: Float) -> Unit
) {
    var heightText by remember { mutableStateOf(if (initialHeight > 0) initialHeight.toString() else "165") }
    var weightText by remember { mutableStateOf(if (initialWeight > 0f) "%.1f".format(Locale.US, initialWeight) else "65") }
    var targetText by remember { mutableStateOf(if (initialTarget > 0f) "%.1f".format(Locale.US, initialTarget) else "60") }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = when (language) {
                    AppLanguage.MARATHI -> "वजन व उंची नोंदवा"
                    AppLanguage.HINDI -> "वज़न व लंबाई दर्ज करें"
                    AppLanguage.ENGLISH -> "Log Weight & Height"
                }
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(5) },
                    label = {
                        Text(
                            when (language) {
                                AppLanguage.MARATHI -> "सध्याचे वजन (kg)"
                                AppLanguage.HINDI -> "वर्तमान वज़न (kg)"
                                AppLanguage.ENGLISH -> "Current Weight (kg)"
                            }
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.testTag("dialog_weight_input")
                )
                OutlinedTextField(
                    value = heightText,
                    onValueChange = { heightText = it.filter { ch -> ch.isDigit() }.take(3) },
                    label = {
                        Text(
                            when (language) {
                                AppLanguage.MARATHI -> "उंची (cm)"
                                AppLanguage.HINDI -> "लंबाई (cm)"
                                AppLanguage.ENGLISH -> "Height (cm)"
                            }
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.testTag("dialog_height_input")
                )
                OutlinedTextField(
                    value = targetText,
                    onValueChange = {
                        targetText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(5)
                        validationError = null
                    },
                    label = {
                        Text(
                            when (language) {
                                AppLanguage.MARATHI -> "ध्येय वजन (kg)"
                                AppLanguage.HINDI -> "लक्ष्य वज़न (kg)"
                                AppLanguage.ENGLISH -> "Target Weight (kg)"
                            }
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.testTag("dialog_target_input")
                )
                if (validationError != null) {
                    Text(
                        text = validationError.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val h = heightText.toIntOrNull()
                    val w = weightText.toFloatOrNull()
                    val t = targetText.toFloatOrNull() ?: 0f
                    if (h == null || h !in 100..230 || w == null || w !in 25f..250f) {
                        validationError = when (language) {
                            AppLanguage.MARATHI -> "कृपया योग्य वजन (25–250 kg) आणि उंची (100–230 cm) नोंदवा."
                            AppLanguage.HINDI -> "कृपया सही वज़न (25–250 kg) व लंबाई (100–230 cm) दर्ज करें।"
                            AppLanguage.ENGLISH -> "Please enter valid weight (25–250 kg) and height (100–230 cm)."
                        }
                    } else {
                        onSave(h, w, t.coerceIn(0f, 250f))
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = yogColors.primary),
                modifier = Modifier.testTag("dialog_save_metrics_btn")
            ) {
                Text(
                    when (language) {
                        AppLanguage.MARATHI -> "जतन करा"
                        AppLanguage.HINDI -> "सहेजें"
                        AppLanguage.ENGLISH -> "Save"
                    }
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    when (language) {
                        AppLanguage.MARATHI -> "रद्द"
                        AppLanguage.HINDI -> "रद्द"
                        AppLanguage.ENGLISH -> "Cancel"
                    }
                )
            }
        }
    )
}
