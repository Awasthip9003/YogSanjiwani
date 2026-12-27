package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AirlineSeatReclineExtra
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.HealthCondition
import com.example.data.PracticeSequenceGenerator
import com.example.data.UiStrings
import com.example.data.WellnessPlanGenerator
import com.example.data.YogaGoal
import com.example.ui.theme.LavenderAccent
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.PeachGlow
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.TurmericAccent
import com.example.ui.theme.yogColors

/**
 * First-launch personalized onboarding screen asking for the user's Name, Age,
 * and Yoga Goal (e.g. Weight Loss, Back Pain, Stress Relief, Daily Fitness, Senior Care).
 * Live-generates a tailored age-safe yoga course preview and lets the user launch right away.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    initialName: String,
    initialAge: Int,
    initialGoal: YogaGoal,
    initialHealthConditions: Set<HealthCondition>,
    initialLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    onComplete: (name: String, age: Int, goal: YogaGoal, language: AppLanguage, conditions: Set<HealthCondition>) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = yogColors
    var selectedLang by remember(initialLanguage) { mutableStateOf(initialLanguage) }
    var nameInput by remember(initialName) { mutableStateOf(initialName) }
    var ageText by remember(initialAge) { mutableStateOf(if (initialAge > 0) initialAge.toString() else "30") }
    var selectedGoal by remember(initialGoal) { mutableStateOf(initialGoal) }
    var selectedConditions by remember(initialHealthConditions) { mutableStateOf(initialHealthConditions) }

    val parsedAge = ageText.filter { it.isDigit() }.toIntOrNull()?.coerceIn(10, 100) ?: 30
    val strings = UiStrings.forLanguage(selectedLang)

    val previewCourse = remember(nameInput, parsedAge, selectedGoal, selectedConditions, selectedLang) {
        val raw = PracticeSequenceGenerator.buildPersonalizedCourse(
            userName = nameInput.trim(),
            age = parsedAge,
            goal = selectedGoal,
            language = selectedLang
        )
        WellnessPlanGenerator.filterRoutineForSafety(raw, selectedConditions, selectedLang).first
    }

    val agePresets = listOf(20, 30, 40, 50, 60)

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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .widthIn(max = 620.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Language Quick Pills at Top
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppLanguage.entries.forEach { lang ->
                    val selected = lang == selectedLang
                    Surface(
                        onClick = {
                            selectedLang = lang
                            onLanguageSelected(lang)
                        },
                        shape = RoundedCornerShape(50),
                        color = if (selected) (if (c.isDark) PureWhite else c.primary) else c.glassFill,
                        border = BorderStroke(
                            1.dp,
                            if (selected) (if (c.isDark) PureWhite else c.primary) else c.glassStroke
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("onboarding_lang_${lang.code}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = lang.displayName,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) (if (c.isDark) ObsidianDeep else PureWhite) else c.inkPrimary
                            )
                        }
                    }
                }
            }

            // 2. Warm Welcome Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = c.primary.copy(alpha = 0.20f),
                        border = BorderStroke(1.dp, c.primary.copy(alpha = 0.55f)),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = c.peach,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Text(
                        text = when (selectedLang) {
                            AppLanguage.MARATHI -> "योगसंजीवनी मध्ये स्वागत आहे!"
                            AppLanguage.HINDI -> "योगसंजीवनी में आपका स्वागत है!"
                            AppLanguage.ENGLISH -> "Welcome to YogSanjeevani!"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = c.peach,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = when (selectedLang) {
                        AppLanguage.MARATHI -> "तुमच्यासाठी खास योग कोर्स तयार करूया"
                        AppLanguage.HINDI -> "आपके लिए खास योग कोर्स बनाएं"
                        AppLanguage.ENGLISH -> "Let's build your personal yoga plan"
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = c.inkPrimary
                )

                Text(
                    text = when (selectedLang) {
                        AppLanguage.MARATHI -> "फक्त नाव, वय आणि ध्येय सांगा — आम्ही लगेच योग्य कोर्स तयार करून देऊ."
                        AppLanguage.HINDI -> "बस नाम, आयु और लक्ष्य बताएं — हम तुरंत सही कोर्स तैयार कर देंगे।"
                        AppLanguage.ENGLISH -> "Tell us your name, age, and goal for an age-safe routine tailored to you."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.inkSecondary
                )
            }

            // 3. Name & Age Input Card
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = c.card.copy(alpha = if (c.isDark) 0.90f else 0.98f),
                border = BorderStroke(1.dp, c.glassStroke),
                shadowElevation = if (c.isDark) 0.dp else 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Name field
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it.take(36) },
                        label = {
                            Text(
                                text = when (selectedLang) {
                                    AppLanguage.MARATHI -> "तुमचे नाव"
                                    AppLanguage.HINDI -> "आपका नाम"
                                    AppLanguage.ENGLISH -> "Your Name"
                                },
                                color = c.inkAccentSoft
                            )
                        },
                        placeholder = {
                            Text(
                                text = when (selectedLang) {
                                    AppLanguage.MARATHI -> "उदा. राजेश, प्रिया"
                                    AppLanguage.HINDI -> "जैसे: राजेश, प्रिया"
                                    AppLanguage.ENGLISH -> "e.g. Rajesh, Priya"
                                },
                                color = c.inkSecondary
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        leadingIcon = {
                            Icon(Icons.Rounded.Person, contentDescription = null, tint = c.peach)
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = c.primary,
                            unfocusedBorderColor = c.outline,
                            focusedTextColor = c.inkPrimary,
                            unfocusedTextColor = c.inkPrimary,
                            cursorColor = c.primary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_name_input")
                    )

                    // Age field
                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { raw ->
                            ageText = raw.filter { it.isDigit() }.take(3)
                        },
                        label = {
                            Text(
                                text = when (selectedLang) {
                                    AppLanguage.MARATHI -> "तुमचे वय (वर्षे)"
                                    AppLanguage.HINDI -> "आपकी आयु (वर्ष)"
                                    AppLanguage.ENGLISH -> "Your Age (years)"
                                },
                                color = c.inkAccentSoft
                            )
                        },
                        placeholder = { Text("30", color = c.inkSecondary) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(18.dp),
                        leadingIcon = {
                            Icon(Icons.Rounded.Cake, contentDescription = null, tint = c.gold)
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = c.primary,
                            unfocusedBorderColor = c.outline,
                            focusedTextColor = c.inkPrimary,
                            unfocusedTextColor = c.inkPrimary,
                            cursorColor = c.primary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_age_input")
                    )

                    // Quick Age Presets
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        agePresets.forEach { preset ->
                            val isSelected = parsedAge == preset
                            val label = if (preset == 60) {
                                "${strings.formatDigits(preset, selectedLang)}+"
                            } else {
                                strings.formatDigits(preset, selectedLang)
                            }
                            Surface(
                                onClick = { ageText = preset.toString() },
                                shape = RoundedCornerShape(50),
                                color = if (isSelected) c.primary else c.cardElevated,
                                border = BorderStroke(1.dp, if (isSelected) c.primary else c.glassStroke),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("onboarding_age_preset_$preset")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) c.onPrimary else c.inkPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Yoga Goal Cards ("तुम्ही कोणत्या कारणासाठी योगा करता?")
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = when (selectedLang) {
                        AppLanguage.MARATHI -> "तुम्ही कोणत्या कारणासाठी योगा करता?"
                        AppLanguage.HINDI -> "आप किस कारण से योग करना चाहते हैं?"
                        AppLanguage.ENGLISH -> "Why do you want to practice yoga?"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = c.inkPrimary,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                YogaGoal.entries.forEach { goal ->
                    val selected = goal == selectedGoal
                    val accent = onboardingGoalColor(goal)
                    val icon = onboardingGoalIcon(goal)
                    Surface(
                        onClick = { selectedGoal = goal },
                        shape = RoundedCornerShape(22.dp),
                        color = if (selected) accent.copy(alpha = if (c.isDark) 0.24f else 0.14f) else c.card.copy(alpha = if (c.isDark) 0.86f else 0.98f),
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) accent else c.glassStroke
                        ),
                        shadowElevation = if (c.isDark) 0.dp else (if (selected) 6.dp else 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_goal_${goal.code}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = accent.copy(alpha = if (selected) 0.90f else 0.18f),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (selected) ObsidianDeep else accent,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = goal.title(selectedLang),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = c.inkPrimary
                                )
                                Text(
                                    text = goal.description(selectedLang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.inkSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 4b. Optional Health Safety Filter Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = c.card.copy(alpha = if (c.isDark) 0.88f else 0.98f),
                border = BorderStroke(1.dp, c.glassStroke),
                shadowElevation = if (c.isDark) 0.dp else 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.HealthAndSafety, contentDescription = null, tint = c.peach)
                        Text(
                            text = when (selectedLang) {
                                AppLanguage.MARATHI -> "आरोग्य काळजी / सुरक्षा (ऐच्छिक)"
                                AppLanguage.HINDI -> "स्वास्थ्य सुरक्षा फ़िल्टर (वैकल्पिक)"
                                AppLanguage.ENGLISH -> "Health Safety Filters (Optional)"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = c.inkPrimary
                        )
                    }
                    Text(
                        text = when (selectedLang) {
                            AppLanguage.MARATHI -> "कोणताही त्रास निवडल्यास आम्ही असुरक्षित आसने आपोआप वगळून सुरक्षित पर्याय ठेवू."
                            AppLanguage.HINDI -> "चयन करने पर असुरक्षित आसनों की जगह सुरक्षित विकल्प रखे जाएंगे।"
                            AppLanguage.ENGLISH -> "Selected conditions auto-swap unsuitable poses for safer options."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = c.inkSecondary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HealthCondition.entries.forEach { cond ->
                            val selected = cond in selectedConditions
                            Surface(
                                onClick = {
                                    selectedConditions = if (selected) {
                                        selectedConditions - cond
                                    } else {
                                        selectedConditions + cond
                                    }
                                },
                                shape = RoundedCornerShape(50),
                                color = if (selected) c.rose else c.cardElevated,
                                border = BorderStroke(1.dp, if (selected) c.rose else c.glassStroke),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("onboarding_health_${cond.code}")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp)
                                ) {
                                    Text(
                                        text = cond.title(selectedLang),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) PureWhite else c.inkPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. Live Personalized Course Preview Card
            Surface(
                shape = RoundedCornerShape(26.dp),
                border = BorderStroke(1.5.dp, c.peach.copy(alpha = 0.65f)),
                shadowElevation = 8.dp,
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_course_preview")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.linearGradient(
                                colors = if (c.isDark) {
                                    listOf(
                                        c.primary.copy(alpha = 0.34f),
                                        c.rose.copy(alpha = 0.24f),
                                        c.card
                                    )
                                } else {
                                    listOf(
                                        c.sunriseTop,
                                        c.card,
                                        c.cardElevated
                                    )
                                }
                            )
                        )
                        .padding(18.dp)
                ) {
                    AnimatedContent(
                        targetState = previewCourse,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "course_preview"
                    ) { course ->
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = c.gold,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = when (selectedLang) {
                                        AppLanguage.MARATHI -> "तुमच्यासाठी तयार झालेला कोर्स"
                                        AppLanguage.HINDI -> "आपके लिए तैयार कोर्स"
                                        AppLanguage.ENGLISH -> "Your Personalized Plan"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = c.peach
                                )
                            }

                            Text(
                                text = course.displayTitle(selectedLang),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = c.inkPrimary
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Timer,
                                    contentDescription = null,
                                    tint = c.inkAccentSoft,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = course.displayAudience(selectedLang),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = c.inkAccentSoft
                                )
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                course.steps.take(5).forEach { step ->
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (c.isDark) PureWhite.copy(alpha = 0.12f) else c.primary.copy(alpha = 0.12f),
                                        border = BorderStroke(1.dp, c.glassStroke)
                                    ) {
                                        Text(
                                            text = step.displayTitle(selectedLang),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = c.inkPrimary,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 6. Primary CTA: Create Course & Enter App
            Button(
                onClick = {
                    onComplete(
                        nameInput.trim(),
                        parsedAge,
                        selectedGoal,
                        selectedLang,
                        selectedConditions
                    )
                },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (c.isDark) PureWhite else c.primary,
                    contentColor = if (c.isDark) ObsidianDeep else PureWhite
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .testTag("onboarding_create_course_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when (selectedLang) {
                        AppLanguage.MARATHI -> "माझा कोर्स तयार करून सुरू करा"
                        AppLanguage.HINDI -> "मेरा कोर्स बनाकर शुरू करें"
                        AppLanguage.ENGLISH -> "Create My Plan & Start"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

internal fun onboardingGoalColor(goal: YogaGoal): Color = when (goal) {
    YogaGoal.WEIGHT_LOSS -> PeachGlow
    YogaGoal.BACK_PAIN -> RoseAccent
    YogaGoal.STRESS_RELIEF -> LavenderAccent
    YogaGoal.DAILY_FITNESS -> TurmericAccent
    YogaGoal.SENIOR_CARE -> PeachGlow
}

internal fun onboardingGoalIcon(goal: YogaGoal): ImageVector = when (goal) {
    YogaGoal.WEIGHT_LOSS -> Icons.Rounded.LocalFireDepartment
    YogaGoal.BACK_PAIN -> Icons.Rounded.AccessibilityNew
    YogaGoal.STRESS_RELIEF -> Icons.Rounded.SelfImprovement
    YogaGoal.DAILY_FITNESS -> Icons.Rounded.FitnessCenter
    YogaGoal.SENIOR_CARE -> Icons.Rounded.AirlineSeatReclineExtra
}
