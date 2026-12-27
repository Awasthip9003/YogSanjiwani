package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppLanguage
import com.example.data.HomeTab
import com.example.data.UiStrings
import com.example.data.WellnessPlanGenerator
import com.example.data.YogaGoal
import com.example.data.YogaRoutine
import com.example.data.YogaRoutinesRepository
import com.example.ui.YogaUiState
import com.example.ui.components.AppBottomNav
import com.example.ui.components.AutoLoopYogaGifContainer
import com.example.ui.components.poseDrawableRes
import com.example.ui.components.rememberGifImageLoader
import com.example.ui.theme.GlassFill
import com.example.ui.theme.GlassFillDark
import com.example.ui.theme.GlassStroke
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import com.example.ui.theme.LavenderAccent
import com.example.ui.theme.LavenderDeep
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.PeachDeep
import com.example.ui.theme.PeachGlow
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.RoseDeep
import com.example.ui.theme.SageDeep
import com.example.ui.theme.SageGlow
import com.example.ui.theme.SageSoft
import com.example.ui.theme.TurmericAccent
import com.example.ui.theme.TurmericWarm
import com.example.ui.theme.yogColors
import java.io.File

/**
 * Misty Sage & Obsidian Home Dashboard inspired by the reference wellness UI:
 * - Atmospheric eucalyptus top gradient transitioning seamlessly into obsidian
 * - Circular frosted header controls (Dev Info / Bell / User Avatar)
 * - Glowing featured Daily 20-Min hero card with frosted play pill
 * - Peach-tinted Recommended For You horizontal cards
 * - Floating glassmorphic bottom navigation pill
 */
@Composable
fun HomeScreen(
    uiState: YogaUiState,
    onSelectRoutine: (String) -> Unit,
    onStartRoutine: (String) -> Unit,
    onStartPersonalizedCourse: () -> Unit,
    onStartQuickBreath: () -> Unit = {},
    onStartAutoQueue: () -> Unit = {},
    onOpenTaskQueue: () -> Unit = {},
    onSelectTab: (HomeTab) -> Unit,
    onOpenPlans: () -> Unit,
    onNextSubhashit: () -> Unit,
    onToggleVoice: () -> Unit,
    onToggleBell: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenDeveloperInfo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = yogColors
    val lang = uiState.language
    val strings = uiState.strings
    val progress = uiState.userProgress
    val gifImageLoader = rememberGifImageLoader()
    val primaryDaily = YogaRoutinesRepository.allRoutines.first()
    val secondaryRoutines = YogaRoutinesRepository.allRoutines.drop(1)
    val selectedRoutine = YogaRoutinesRepository.findRoutineById(uiState.selectedRoutineId)
    val nextDay = progress.nextPlanDay
    val personalizedCourse = remember(
        progress.userName,
        progress.userAge,
        progress.userGoal,
        progress.healthConditions,
        nextDay,
        lang
    ) {
        WellnessPlanGenerator.buildRoutineForPlanDay(
            dayNumber = nextDay,
            userName = progress.userName,
            age = progress.userAge,
            goal = progress.userGoal,
            conditions = progress.healthConditions,
            language = lang
        )
    }
    val estCalories = remember(personalizedCourse, progress.weightKg) {
        WellnessPlanGenerator.estimateCalories(personalizedCourse, progress.weightKg)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    0.0f to c.sunriseTop,
                    0.20f to c.sunriseMid,
                    0.42f to c.sunriseFade,
                    0.66f to c.bg,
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
            contentPadding = PaddingValues(top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Minimal Frosted Header Bar (Dev Info | Theme Toggle | Bell | Profile Avatar)
            item {
                HomeTopBar(
                    strings = strings,
                    userAvatarPath = uiState.userProgress.userAvatarPath,
                    bellEnabled = uiState.userProgress.bellEnabled,
                    isDark = c.isDark,
                    onOpenDeveloperInfo = onOpenDeveloperInfo,
                    onToggleTheme = onToggleTheme,
                    onToggleBell = onToggleBell,
                    onOpenProfile = onOpenProfile,
                    modifier = Modifier.padding(horizontal = 18.dp)
                )
            }

            // 2. Expressive Greeting Prompt
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val shortGreeting = when (lang) {
                        AppLanguage.MARATHI -> if (uiState.userProgress.userName.isNotBlank()) "सुप्रभात, ${uiState.userProgress.userName}!" else "सुप्रभात!"
                        AppLanguage.HINDI -> if (uiState.userProgress.userName.isNotBlank()) "सुप्रभात, ${uiState.userProgress.userName}!" else "सुप्रभात!"
                        AppLanguage.ENGLISH -> if (uiState.userProgress.userName.isNotBlank()) "Hello ${uiState.userProgress.userName}!" else "Hello!"
                    }
                    Text(
                        text = shortGreeting,
                        style = MaterialTheme.typography.titleMedium,
                        color = c.inkSecondary,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "— ${strings.dailyTitle}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = c.inkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // 2a. Meet Your Dedicated Human Instructor (Acharya Ananya)
            item {
                val isPreview = LocalInspectionMode.current
                val portraitPreview = if (isPreview) painterResource(R.drawable.img_instructor_portrait_1798359214262) else null
                val teacherTitle = when (lang) {
                    AppLanguage.MARATHI -> "आचार्या अनन्या • तुमची योग प्रशिक्षिका"
                    AppLanguage.HINDI -> "आचार्या अनन्या • आपकी योग शिक्षिका"
                    AppLanguage.ENGLISH -> "Acharya Ananya • Your Instructor"
                }
                val teacherSubtitle = when (lang) {
                    AppLanguage.MARATHI -> "आज आपण शांत श्वासासह हळुवार सराव करूया."
                    AppLanguage.HINDI -> "आज हम शांत सांस के साथ सहज अभ्यास करेंगे।"
                    AppLanguage.ENGLISH -> "Let's practice calmly together with steady breath."
                }
                Surface(
                    onClick = onStartPersonalizedCourse,
                    shape = RoundedCornerShape(20.dp),
                    color = c.card,
                    border = BorderStroke(1.dp, c.primary.copy(alpha = if (c.isDark) 0.35f else 0.22f)),
                    shadowElevation = if (c.isDark) 0.dp else 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .testTag("home_human_instructor_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(c.cardElevated)
                        ) {
                            if (isPreview) {
                                Image(
                                    painter = painterResource(R.drawable.img_instructor_portrait_1798359214262),
                                    contentDescription = teacherTitle,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                AsyncImage(
                                    model = R.drawable.img_instructor_portrait_1798359214262,
                                    placeholder = portraitPreview,
                                    error = portraitPreview,
                                    contentDescription = teacherTitle,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = teacherTitle,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = c.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = teacherSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = c.inkSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = c.primary,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = when (lang) {
                                        AppLanguage.MARATHI -> "सुरू करा"
                                        AppLanguage.HINDI -> "शुरू करें"
                                        AppLanguage.ENGLISH -> "Start"
                                    },
                                    tint = if (c.isDark) ObsidianDeep else PureWhite,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 2b. Personalized 30-Day Plan Card (Compact, focused, 1-tap Start!)
            item {
                PersonalizedCourseHomeCard(
                    course = personalizedCourse,
                    goal = progress.userGoal,
                    dayNumber = nextDay,
                    estimatedCalories = estCalories,
                    safetyActive = progress.healthConditions.isNotEmpty(),
                    language = lang,
                    onStart = onStartPersonalizedCourse,
                    onEditGoal = onOpenPlans,
                    modifier = Modifier.padding(horizontal = 18.dp)
                )
            }

            // 3. Compact Stats + Calories Strip (Streak / kcal / Minutes + Music/Voice toggles)
            item {
                CompactStreakGlassStrip(
                    strings = strings,
                    language = lang,
                    streakDays = progress.streakDays,
                    totalSessions = progress.totalCaloriesBurned,
                    totalMinutes = progress.totalMinutesPracticed,
                    middleLabel = "kcal",
                    voiceEnabled = progress.voiceEnabled,
                    musicEnabled = progress.musicEnabled,
                    onToggleVoice = onToggleVoice,
                    onToggleMusic = onToggleMusic,
                    modifier = Modifier.padding(horizontal = 18.dp)
                )
            }

            // 3b. Quick 2-Min Calm Breathing Shortcut (Instant Stress Relief)
            item {
                Surface(
                    onClick = onStartQuickBreath,
                    shape = RoundedCornerShape(20.dp),
                    color = c.card.copy(alpha = if (c.isDark) 0.88f else 0.98f),
                    border = BorderStroke(1.dp, c.lavender.copy(alpha = 0.55f)),
                    shadowElevation = if (c.isDark) 0.dp else 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .testTag("home_quick_breath_card")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = c.lavender.copy(alpha = 0.22f),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = c.lavender,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.MARATHI -> "त्वरित २-मिनिटे शांत श्वास"
                                    AppLanguage.HINDI -> "त्वरित २-मिनट शांत श्वास"
                                    AppLanguage.ENGLISH -> "Quick 2-Min Calm Breath"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = c.inkPrimary
                            )
                            Text(
                                text = when (lang) {
                                    AppLanguage.MARATHI -> "ताण कमी करण्यासाठी त्वरित अनुलोम-विलोम"
                                    AppLanguage.HINDI -> "तनाव घटाने हेतु तुरंत अनुलोम-विलोम"
                                    AppLanguage.ENGLISH -> "Guided alternate-nostril breathing reset"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = c.inkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = c.lavender,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "Start quick breathing",
                                    tint = if (c.isDark) ObsidianDeep else PureWhite,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 3c. Continuous Sequential Task Queue Card (1-Tap Start + Edit)
            item {
                val queueRoutines = progress.autoQueueRoutineIds.map { YogaRoutinesRepository.findRoutineById(it) }
                val queueTotalMin = (queueRoutines.sumOf { it.totalDurationSeconds } / 60).coerceAtLeast(1)
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = c.card.copy(alpha = if (c.isDark) 0.88f else 0.98f),
                    border = BorderStroke(1.2.dp, c.peach.copy(alpha = 0.55f)),
                    shadowElevation = if (c.isDark) 0.dp else 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .testTag("home_task_queue_card")
                ) {
                    Row(
                        modifier = Modifier
                            .clickable(onClick = onOpenTaskQueue)
                            .padding(start = 14.dp, end = 10.dp, top = 12.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = c.peach.copy(alpha = 0.22f),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.PlaylistPlay,
                                    contentDescription = null,
                                    tint = c.peach,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.MARATHI -> "सलग टास्क क्रम"
                                        AppLanguage.HINDI -> "लगातार टास्क श्रृंखला"
                                        AppLanguage.ENGLISH -> "Continuous Task Queue"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = c.inkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (progress.autoQueueLoopEnabled) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = c.lavender.copy(alpha = 0.22f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Loop,
                                                contentDescription = "Auto-loop on",
                                                tint = c.lavender,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = "Loop",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = c.lavender
                                            )
                                        }
                                    }
                                }
                            }
                            Text(
                                text = "${strings.formatDigits(queueRoutines.size, lang)} " +
                                    when (lang) {
                                        AppLanguage.MARATHI -> "टास्क एकापाठोपाठ • ${strings.formatDigits(queueTotalMin, lang)} मि."
                                        AppLanguage.HINDI -> "टास्क एक के बाद एक • ${strings.formatDigits(queueTotalMin, lang)} मि."
                                        AppLanguage.ENGLISH -> "tasks in sequence • $queueTotalMin min"
                                    },
                                style = MaterialTheme.typography.labelSmall,
                                color = c.inkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = onOpenTaskQueue,
                            modifier = Modifier.testTag("home_task_queue_edit_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit task queue",
                                tint = c.inkSecondary
                            )
                        }
                        Surface(
                            onClick = onStartAutoQueue,
                            shape = CircleShape,
                            color = c.peach,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("home_task_queue_start_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "Start task queue",
                                    tint = if (c.isDark) ObsidianDeep else PureWhite,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 4. Featured Luminous Daily Hero Card
            item {
                HeroFeaturedYogaCard(
                    routine = primaryDaily,
                    strings = strings,
                    language = lang,
                    streakDays = progress.streakDays,
                    completedToday = progress.completedToday,
                    onStart = { onStartRoutine(primaryDaily.id) },
                    modifier = Modifier.padding(horizontal = 18.dp)
                )
            }

            // 5. "Recommended For You" Peach-Glow Horizontal Cards
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.routinesHeader,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = c.inkPrimary
                        )
                        Text(
                            text = strings.formatMinutes(primaryDaily.totalDurationSeconds, lang),
                            style = MaterialTheme.typography.labelMedium,
                            color = c.inkSecondary
                        )
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        val carouselRoutines =
                            secondaryRoutines.sortedByDescending {
                                when {
                                    it.id == "weight_loss_15" -> 2
                                    it.id.startsWith("ramdev_") -> 1
                                    else -> 0
                                }
                            } + primaryDaily
                        itemsIndexed(carouselRoutines) { index, routine ->
                            RecommendedGlowCard(
                                routine = routine,
                                customGifPath = progress.customGifPaths[routine.steps.first().id],
                                gifImageLoader = gifImageLoader,
                                strings = strings,
                                language = lang,
                                cardVariant = index % 4,
                                isSelected = routine.id == selectedRoutine.id,
                                onSelect = { onSelectRoutine(routine.id) },
                                onStart = { onStartRoutine(routine.id) }
                            )
                        }
                    }
                }
            }

            // 6. Rotating Subhashit / Daily Wellness Quote (Dark Glass)
            item {
                DarkGlassSubhashitCard(
                    strings = strings,
                    text = uiState.currentSubhashit.displayText(lang),
                    meaning = uiState.currentSubhashit.displayMeaning(lang),
                    onNext = onNextSubhashit,
                    modifier = Modifier.padding(horizontal = 18.dp)
                )
            }

            item {
                Text(
                    text = strings.medicalNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.inkSecondary.copy(alpha = 0.78f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 4.dp)
                )
            }
        }

        // Shared 4-Tab Floating Glassmorphic Navigation Pill: Home | Plans | Progress | Profile
        AppBottomNav(
            activeTab = HomeTab.HOME,
            language = lang,
            onSelectTab = onSelectTab,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 16.dp)
        )
    }
}

@Composable
private fun HomeTopBar(
    strings: UiStrings,
    userAvatarPath: String,
    bellEnabled: Boolean,
    isDark: Boolean,
    onOpenDeveloperInfo: () -> Unit,
    onToggleTheme: () -> Unit,
    onToggleBell: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = yogColors
    val hasAvatar = userAvatarPath.isNotBlank() && File(userAvatarPath).exists()

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            onClick = onOpenDeveloperInfo,
            shape = CircleShape,
            color = c.glassFill,
            border = BorderStroke(1.dp, c.glassStroke),
            shadowElevation = if (isDark) 0.dp else 4.dp,
            modifier = Modifier
                .size(48.dp)
                .testTag("home_dev_info_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Menu,
                    contentDescription = strings.devInfoTitle,
                    tint = c.inkPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // One-tap Light / Dark theme toggle
            Surface(
                onClick = onToggleTheme,
                shape = CircleShape,
                color = c.glassFill,
                border = BorderStroke(1.dp, c.glassStroke),
                shadowElevation = if (isDark) 0.dp else 4.dp,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("home_theme_toggle")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = if (isDark) "Light mode" else "Dark mode",
                        tint = if (isDark) TurmericAccent else c.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Surface(
                onClick = onToggleBell,
                shape = CircleShape,
                color = if (bellEnabled) c.glassFill else c.inkPrimary.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, c.glassStroke),
                shadowElevation = if (isDark) 0.dp else 4.dp,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("home_bell_toggle")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (bellEnabled) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                        contentDescription = strings.reminderTitle,
                        tint = if (bellEnabled) c.inkPrimary else c.inkSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Surface(
                onClick = onOpenProfile,
                shape = CircleShape,
                color = if (isDark) SageDeep else c.primary,
                border = BorderStroke(2.dp, if (isDark) PureWhite.copy(alpha = 0.90f) else PureWhite),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("home_profile_button")
            ) {
                if (hasAvatar) {
                    AsyncImage(
                        model = File(userAvatarPath),
                        contentDescription = strings.profileTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = strings.profileTitle,
                            tint = PureWhite,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PersonalizedCourseHomeCard(
    course: YogaRoutine,
    goal: YogaGoal,
    dayNumber: Int,
    estimatedCalories: Int,
    safetyActive: Boolean,
    language: AppLanguage,
    onStart: () -> Unit,
    onEditGoal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = yogColors
    val strings = UiStrings.forLanguage(language)
    val accent = onboardingGoalColor(goal)
    val goalIcon = onboardingGoalIcon(goal)
    Surface(
        onClick = onStart,
        shape = RoundedCornerShape(26.dp),
        border = BorderStroke(1.5.dp, accent.copy(alpha = if (c.isDark) 0.65f else 0.55f)),
        shadowElevation = if (c.isDark) 4.dp else 8.dp,
        color = Color.Transparent,
        modifier = modifier
            .fillMaxWidth()
            .testTag("personalized_course_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = if (c.isDark) {
                            listOf(
                                accent.copy(alpha = 0.28f),
                                c.card.copy(alpha = 0.94f),
                                c.deep
                            )
                        } else {
                            listOf(
                                accent.copy(alpha = 0.16f),
                                c.card,
                                c.cardElevated
                            )
                        }
                    )
                )
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = accent.copy(alpha = 0.22f),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = goalIcon,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = c.gold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = when (language) {
                                        AppLanguage.MARATHI -> "दिवस ${strings.formatDigits(dayNumber, language)} / ३०"
                                        AppLanguage.HINDI -> "दिन ${strings.formatDigits(dayNumber, language)} / ३०"
                                        AppLanguage.ENGLISH -> "Day $dayNumber / 30"
                                    } + if (safetyActive) " • 🛡️" else "",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = accent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = course.displayTitle(language),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = c.inkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = onEditGoal,
                        modifier = Modifier.testTag("personalized_course_edit_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = when (language) {
                                AppLanguage.MARATHI -> "३०-दिवस कोर्स पहा"
                                AppLanguage.HINDI -> "३०-दिन कोर्स देखें"
                                AppLanguage.ENGLISH -> "View 30-day plan"
                            },
                            tint = c.inkAccentSoft,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Text(
                    text = "${course.displayAudience(language)} • ~${strings.formatDigits(estimatedCalories, language)} kcal",
                    style = MaterialTheme.typography.labelMedium,
                    color = c.inkSecondary,
                    fontWeight = FontWeight.SemiBold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    FlowRow(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        course.steps.take(3).forEach { step ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (c.isDark) PureWhite.copy(alpha = 0.10f) else c.primary.copy(alpha = 0.10f),
                                border = BorderStroke(1.dp, c.glassStroke)
                            ) {
                                Text(
                                    text = step.displayTitle(language),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.inkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        onClick = onStart,
                        shape = RoundedCornerShape(50),
                        color = if (c.isDark) PureWhite else c.primary,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("personalized_course_start_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = if (c.isDark) ObsidianDeep else PureWhite,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = when (language) {
                                    AppLanguage.MARATHI -> "सुरू करा"
                                    AppLanguage.HINDI -> "शुरू करें"
                                    AppLanguage.ENGLISH -> "Start"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (c.isDark) ObsidianDeep else PureWhite
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroFeaturedYogaCard(
    routine: YogaRoutine,
    strings: UiStrings,
    language: AppLanguage,
    streakDays: Int,
    completedToday: Boolean,
    onStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onStart,
        shape = RoundedCornerShape(30.dp),
        color = SageGlow,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.30f)),
        shadowElevation = 10.dp,
        modifier = modifier
            .fillMaxWidth()
            .height(290.dp)
            .testTag("start_daily_20_button")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            val isPreview = androidx.compose.ui.platform.LocalInspectionMode.current
            // Serene yoga artwork matched to botanical sage atmosphere
            coil.compose.AsyncImage(
                model = R.drawable.img_pose_pranayama_1798108501337,
                contentDescription = routine.displayTitle(language),
                placeholder = if (isPreview) painterResource(id = R.drawable.img_pose_pranayama_1798108501337) else null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Calm forest-slate vignette so bottom title and top pills stay crisp and legible
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                ObsidianDeep.copy(alpha = 0.25f),
                                Color.Transparent,
                                ObsidianDeep.copy(alpha = 0.80f)
                            )
                        )
                    )
            )

            // Top-left frosted white duration pill ("२० मिनिटे")
            Surface(
                shape = RoundedCornerShape(50),
                color = PureWhite.copy(alpha = 0.90f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = strings.formatMinutes(routine.totalDurationSeconds, language),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = ObsidianDeep,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            // Top-right frosted streak / bookmark badge
            Surface(
                shape = RoundedCornerShape(50),
                color = GlassFill,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.40f)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (completedToday) Icons.Rounded.CheckCircle else Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = if (completedToday) PureWhite else PeachGlow,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = strings.formatDigits(streakDays, language),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )
                }
            }

            // Bottom frosted forest-glass bar with crisp white title + circular white Play button
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = ObsidianDeep.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.30f)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = routine.displayTitle(language),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${strings.formatDigits(routine.steps.size, language)} ${strings.stepWord} • ${routine.displayAudience(language)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SageSoft,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Surface(
                        shape = CircleShape,
                        color = PureWhite,
                        shadowElevation = 4.dp,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = strings.startDailyCta,
                                tint = ObsidianDeep,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactStreakGlassStrip(
    strings: UiStrings,
    language: AppLanguage,
    streakDays: Int,
    totalSessions: Int,
    totalMinutes: Int,
    middleLabel: String = strings.totalSessionsLabel,
    voiceEnabled: Boolean,
    musicEnabled: Boolean,
    onToggleVoice: () -> Unit,
    onToggleMusic: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = yogColors
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = c.card.copy(alpha = if (c.isDark) 0.88f else 0.98f),
        border = BorderStroke(1.dp, c.glassStroke),
        shadowElevation = if (c.isDark) 0.dp else 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("streak_summary_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            MiniStat(
                value = strings.formatDigits(streakDays, language),
                label = strings.streakDaysLabel,
                tint = c.peach
            )
            MiniStat(
                value = strings.formatDigits(totalSessions, language),
                label = middleLabel,
                tint = c.rose
            )
            MiniStat(
                value = strings.formatDigits(totalMinutes, language),
                label = strings.totalMinutesLabel,
                tint = c.inkPrimary
            )

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Surface(
                    onClick = onToggleMusic,
                    shape = CircleShape,
                    color = if (musicEnabled) c.primary.copy(alpha = 0.16f) else Color.Transparent,
                    border = BorderStroke(1.dp, if (musicEnabled) c.primary.copy(alpha = 0.5f) else c.glassStroke),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("home_music_toggle")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (musicEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                            contentDescription = strings.musicBtn,
                            tint = if (musicEnabled) c.primary else c.inkSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Surface(
                    onClick = onToggleVoice,
                    shape = CircleShape,
                    color = if (voiceEnabled) c.peach.copy(alpha = 0.16f) else Color.Transparent,
                    border = BorderStroke(1.dp, if (voiceEnabled) c.peach.copy(alpha = 0.5f) else c.glassStroke),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("home_voice_toggle")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (voiceEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                            contentDescription = strings.selectVoice,
                            tint = if (voiceEnabled) c.peach else c.inkSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStat(value: String, label: String, tint: Color) {
    val c = yogColors
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = tint
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = c.inkSecondary,
            maxLines = 1
        )
    }
}

@Composable
private fun RecommendedGlowCard(
    routine: YogaRoutine,
    customGifPath: String?,
    gifImageLoader: coil.ImageLoader,
    strings: UiStrings,
    language: AppLanguage,
    cardVariant: Int,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onStart: () -> Unit
) {
    val firstStep = routine.steps.first()
    // Rich 4-tone mixed glow: Peach-Saffron | Lotus-Rose | Honey-Gold | Soft Lavender
    val glowTop = when (cardVariant) {
        0 -> PeachGlow
        1 -> RoseAccent
        2 -> TurmericAccent
        else -> LavenderAccent
    }
    val glowBottom = when (cardVariant) {
        0 -> PeachDeep
        1 -> RoseDeep
        2 -> TurmericWarm
        else -> LavenderDeep
    }

    Surface(
        onClick = {
            onSelect()
            onStart()
        },
        shape = RoundedCornerShape(26.dp),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) glowTop.copy(alpha = 0.85f) else GlassStroke
        ),
        shadowElevation = 6.dp,
        modifier = Modifier
            .width(204.dp)
            .height(232.dp)
            .testTag("routine_card_${routine.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AutoLoopYogaGifContainer(
                animationType = firstStep.animationType,
                customGifPath = customGifPath,
                gifImageLoader = gifImageLoader,
                contentDescription = routine.displayTitle(language),
                isPlaying = true,
                showBadge = true,
                compactBadge = true,
                contentScale = ContentScale.Crop,
                language = language,
                modifier = Modifier.fillMaxSize()
            )
            // Soft botanical tint fading smoothly into calm forest scrim
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                glowTop.copy(alpha = 0.24f),
                                glowBottom.copy(alpha = 0.10f),
                                ObsidianDeep.copy(alpha = 0.86f)
                            )
                        )
                    )
            )

            // Top-left frosted white duration pill
            Surface(
                shape = RoundedCornerShape(50),
                color = PureWhite.copy(alpha = 0.90f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            ) {
                Text(
                    text = strings.formatMinutes(routine.totalDurationSeconds, language),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = ObsidianDeep,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            // Bottom title + circular white play button
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = routine.displayShortTitle(language),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${strings.formatDigits(routine.steps.size, language)} ${strings.stepWord}",
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite.copy(alpha = 0.82f)
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    shape = CircleShape,
                    color = PureWhite,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = routine.displayTitle(language),
                            tint = ObsidianDeep,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DarkGlassSubhashitCard(
    strings: UiStrings,
    text: String,
    meaning: String,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = yogColors
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = c.card.copy(alpha = if (c.isDark) 0.90f else 0.98f),
        border = BorderStroke(1.dp, c.glassStroke),
        shadowElevation = if (c.isDark) 0.dp else 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("subhashit_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                    Icon(
                        imageVector = Icons.Rounded.WbSunny,
                        contentDescription = null,
                        tint = c.gold,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = strings.subhashitTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = c.peach,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                IconButton(
                    onClick = onNext,
                    modifier = Modifier.testTag("next_subhashit_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = strings.subhashitTitle,
                        tint = c.inkAccentSoft
                    )
                }
            }

            AnimatedContent(
                targetState = Pair(text, meaning),
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "subhashit_fade"
            ) { (quote, desc) ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "“$quote”",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = c.inkPrimary
                    )
                    Text(
                        text = desc,
                        style = MaterialTheme.typography.bodySmall,
                        color = c.inkSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectedStepsGlassPreview(
    routine: YogaRoutine,
    strings: UiStrings,
    language: AppLanguage,
    onStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = yogColors
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = c.card.copy(alpha = if (c.isDark) 0.88f else 0.98f),
        border = BorderStroke(1.dp, c.glassStroke),
        shadowElevation = if (c.isDark) 0.dp else 6.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.previewStepsTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = c.inkAccentSoft
                )
                Icon(
                    imageVector = Icons.Rounded.Bookmark,
                    contentDescription = null,
                    tint = c.peach,
                    modifier = Modifier.size(18.dp)
                )
            }

            routine.steps.forEach { step ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (c.isDark) Color.White.copy(alpha = 0.06f) else c.cardElevated)
                        .clickable { onStart() }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (c.isDark) SageGlow.copy(alpha = 0.45f) else c.primary.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, if (c.isDark) GlassStroke else c.primary.copy(alpha = 0.3f)),
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = strings.formatDigits(step.stepNumber, language),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (c.isDark) PureWhite else c.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = step.displayTitle(language),
                            style = MaterialTheme.typography.titleSmall,
                            color = c.inkPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = step.displaySubtitle(language),
                            style = MaterialTheme.typography.labelSmall,
                            color = c.inkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = strings.formatMinutes(step.durationSeconds, language),
                        style = MaterialTheme.typography.labelSmall,
                        color = c.peach,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

/**
 * Floating translucent glassmorphic bottom navigation pill matching the reference center screen.
 */
@Composable
private fun FloatingGlassBottomNav(
    strings: UiStrings,
    musicEnabled: Boolean,
    onHomeClick: () -> Unit,
    onExploreClick: () -> Unit,
    onMusicToggle: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = yogColors
    Surface(
        shape = RoundedCornerShape(50),
        color = c.glassFillBar,
        border = BorderStroke(1.dp, c.glassStroke),
        shadowElevation = 12.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavGlassIcon(
                icon = Icons.Rounded.Home,
                contentDescription = strings.appName,
                active = true,
                onClick = onHomeClick,
                testTag = "bottom_nav_home"
            )
            NavGlassIcon(
                icon = Icons.Rounded.Explore,
                contentDescription = strings.startDailyCta,
                active = false,
                onClick = onExploreClick,
                testTag = "bottom_nav_play"
            )
            NavGlassIcon(
                icon = if (musicEnabled) Icons.Rounded.MusicNote else Icons.Rounded.Tune,
                contentDescription = strings.musicBtn,
                active = false,
                onClick = onMusicToggle,
                testTag = "bottom_nav_music"
            )
            NavGlassIcon(
                icon = Icons.Rounded.Person,
                contentDescription = strings.profileTitle,
                active = false,
                onClick = onProfileClick,
                testTag = "bottom_nav_profile"
            )
        }
    }
}

@Composable
private fun NavGlassIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    active: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val c = yogColors
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (active) (if (c.isDark) PureWhite else c.primary) else Color.Transparent,
        modifier = Modifier
            .size(48.dp)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (active) (if (c.isDark) ObsidianDeep else PureWhite) else c.inkPrimary.copy(alpha = 0.80f),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
