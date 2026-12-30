package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.HomeTab
import com.example.data.PlanDayItem
import com.example.data.RoutineCategory
import com.example.data.WellnessPlanGenerator
import com.example.data.YogaRoutinesRepository
import com.example.ui.YogaUiState
import com.example.ui.components.AppBottomNav
import com.example.ui.components.DownDogBuilderHomeCard
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.PureWhite
import com.example.ui.theme.yogColors

@Composable
fun PlansScreen(
    uiState: YogaUiState,
    onSelectTab: (HomeTab) -> Unit,
    onStartPlanDay: (Int) -> Unit,
    onTogglePlanDay: (Int) -> Unit,
    onStartRoutine: (String) -> Unit,
    onOpenPracticeBuilder: () -> Unit,
    onStartCustomPractice: () -> Unit,
    onStartAutoQueue: () -> Unit = {},
    onOpenTaskQueue: () -> Unit = {},
    onEditHealthProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onSelectTab(HomeTab.HOME) }
    val c = yogColors
    val lang = uiState.language
    val strings = uiState.strings
    val progress = uiState.userProgress
    val goal = progress.userGoal
    val planDays = remember(goal, progress.userAge) {
        WellnessPlanGenerator.build30DayPlan(goal, progress.userAge)
    }
    val completedCount = progress.completedPlanDays.size.coerceIn(0, 30)
    val nextDay = progress.nextPlanDay
    val nextDayItem = planDays.firstOrNull { it.dayNumber == nextDay } ?: planDays.first()
    val groupedWeeks = remember(planDays) { planDays.groupBy { it.weekNumber } }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<RoutineCategory?>(null) }
    val filteredRoutines = remember(searchQuery, selectedCategory, lang) {
        val q = searchQuery.trim().lowercase()
        YogaRoutinesRepository.allRoutines.filter { r ->
            val matchesCat = selectedCategory == null || r.category == selectedCategory
            val matchesQuery = q.isBlank() ||
                r.displayTitle(lang).lowercase().contains(q) ||
                r.displayAudience(lang).lowercase().contains(q) ||
                r.displayDescription(lang).lowercase().contains(q)
            matchesCat && matchesQuery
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
            // 1. Header
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = when (lang) {
                            AppLanguage.MARATHI -> "तुमचा ३०-दिवसीय योग कोर्स"
                            AppLanguage.HINDI -> "आपका ३०-दिवसीय योग कोर्स"
                            AppLanguage.ENGLISH -> "Your 30-Day Yoga Plan"
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = c.inkPrimary
                    )
                    Text(
                        text = "${goal.title(lang)} • ${strings.formatDigits(completedCount, lang)}/${strings.formatDigits(30, lang)} " +
                            when (lang) {
                                AppLanguage.MARATHI -> "दिवस पूर्ण"
                                AppLanguage.HINDI -> "दिन पूर्ण"
                                AppLanguage.ENGLISH -> "days done"
                            },
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.inkSecondary
                    )
                }
            }

            // 2. 30-Day Progress Hero Card + Next Day CTA
            item {
                val accent = onboardingGoalColor(goal)
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = c.card.copy(alpha = if (c.isDark) 0.90f else 0.98f),
                    border = BorderStroke(1.5.dp, accent.copy(alpha = 0.6f)),
                    shadowElevation = if (c.isDark) 0.dp else 6.dp,
                    modifier = Modifier.fillMaxWidth()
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
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = c.gold, modifier = Modifier.size(20.dp))
                                Text(
                                    text = when (lang) {
                                        AppLanguage.MARATHI -> "पुढील टप्पा: दिवस ${strings.formatDigits(nextDay, lang)}"
                                        AppLanguage.HINDI -> "अगला दिन: दिन ${strings.formatDigits(nextDay, lang)}"
                                        AppLanguage.ENGLISH -> "Up Next: Day $nextDay"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = c.inkPrimary
                                )
                            }
                            Text(
                                text = "${strings.formatDigits(nextDayItem.durationMinutes, lang)} " +
                                    when (lang) {
                                        AppLanguage.MARATHI, AppLanguage.HINDI -> "मि."
                                        AppLanguage.ENGLISH -> "min"
                                    },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = accent
                            )
                        }

                        LinearProgressIndicator(
                            progress = { (completedCount / 30f).coerceIn(0f, 1f) },
                            color = accent,
                            trackColor = c.inkPrimary.copy(alpha = 0.12f),
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(50))
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = nextDayItem.title.get(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = c.inkSecondary,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                onClick = { onStartPlanDay(nextDay) },
                                shape = RoundedCornerShape(50),
                                color = if (c.isDark) PureWhite else c.primary,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("plans_start_next_day_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 18.dp),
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
                                        text = when (lang) {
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

            // 3. Health Safety Filter Banner
            item {
                Surface(
                    onClick = onEditHealthProfile,
                    shape = RoundedCornerShape(20.dp),
                    color = c.card.copy(alpha = if (c.isDark) 0.84f else 0.96f),
                    border = BorderStroke(1.dp, c.glassStroke),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("plans_safety_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.HealthAndSafety,
                            contentDescription = null,
                            tint = if (progress.healthConditions.isNotEmpty()) c.peach else c.inkSecondary,
                            modifier = Modifier.size(24.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (progress.healthConditions.isNotEmpty()) {
                                    when (lang) {
                                        AppLanguage.MARATHI -> "आरोग्य सुरक्षा फिल्टर सुरू आहे"
                                        AppLanguage.HINDI -> "स्वास्थ्य सुरक्षा फ़िल्टर सक्रिय है"
                                        AppLanguage.ENGLISH -> "Health Safety Filter Active"
                                    }
                                } else {
                                    when (lang) {
                                        AppLanguage.MARATHI -> "गुडघे, पाठ किंवा BP साठी फिल्टर लावा"
                                        AppLanguage.HINDI -> "घुटनों, कमर या BP हेतु फ़िल्टर जोड़ें"
                                        AppLanguage.ENGLISH -> "Add Knee, Back, or BP Safety Filters"
                                    }
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = c.inkPrimary
                            )
                            Text(
                                text = if (progress.healthConditions.isNotEmpty()) {
                                    progress.healthConditions.joinToString(", ") { it.title(lang) }
                                } else {
                                    when (lang) {
                                        AppLanguage.MARATHI -> "असुरक्षित आसने आपोआप वगळण्यासाठी टॅप करा"
                                        AppLanguage.HINDI -> "सुरक्षित अभ्यास चुनने के लिए टैप करें"
                                        AppLanguage.ENGLISH -> "Tap to auto-swap unsuitable poses"
                                    }
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = c.inkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // 4. Down Dog-style Custom Practice Builder Card
            item {
                DownDogBuilderHomeCard(
                    config = uiState.practiceConfig,
                    language = lang,
                    strings = strings,
                    onOpenBuilder = onOpenPracticeBuilder,
                    onStartCustom = onStartCustomPractice
                )
            }

            // 5. 4-Week 30-Day Checklist
            groupedWeeks.forEach { (weekNum, days) ->
                item(key = "week_header_$weekNum") {
                    Text(
                        text = when (lang) {
                            AppLanguage.MARATHI -> "आठवडा ${strings.formatDigits(weekNum, lang)}"
                            AppLanguage.HINDI -> "सप्ताह ${strings.formatDigits(weekNum, lang)}"
                            AppLanguage.ENGLISH -> "Week $weekNum"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = c.inkAccentSoft,
                        modifier = Modifier.padding(top = 6.dp, start = 4.dp)
                    )
                }

                items(days, key = { "plan_day_${it.dayNumber}" }) { dayItem ->
                    val isDone = dayItem.dayNumber in progress.completedPlanDays
                    val isNext = dayItem.dayNumber == nextDay && !isDone
                    PlanDayChecklistRow(
                        item = dayItem,
                        isCompleted = isDone,
                        isNextUp = isNext,
                        language = lang,
                        onStartDay = { onStartPlanDay(dayItem.dayNumber) },
                        onToggleCheck = { onTogglePlanDay(dayItem.dayNumber) }
                    )
                }
            }

            // 5b. Continuous Sequential Task Queue Shortcut Banner
            item {
                val queueRoutines = progress.autoQueueRoutineIds.map { YogaRoutinesRepository.findRoutineById(it) }
                val queueTotalMin = (queueRoutines.sumOf { it.totalDurationSeconds } / 60).coerceAtLeast(1)
                Surface(
                    onClick = onOpenTaskQueue,
                    shape = RoundedCornerShape(22.dp),
                    color = c.card.copy(alpha = if (c.isDark) 0.90f else 0.98f),
                    border = BorderStroke(1.2.dp, c.peach.copy(alpha = 0.6f)),
                    shadowElevation = if (c.isDark) 0.dp else 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("plans_task_queue_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(start = 14.dp, end = 10.dp, top = 12.dp, bottom = 12.dp),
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
                                    imageVector = Icons.AutoMirrored.Rounded.PlaylistPlay,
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
                                        AppLanguage.MARATHI -> "सलग टास्क क्रम बनवा"
                                        AppLanguage.HINDI -> "लगातार टास्क श्रृंखला बनाएं"
                                        AppLanguage.ENGLISH -> "Build Continuous Task Queue"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = c.inkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (progress.autoQueueLoopEnabled) {
                                    Icon(
                                        imageVector = Icons.Rounded.Loop,
                                        contentDescription = strings.loopWord,
                                        tint = c.lavender,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Text(
                                text = "${strings.formatDigits(queueRoutines.size, lang)} " +
                                    when (lang) {
                                        AppLanguage.MARATHI -> "टास्क • एकूण ${strings.formatDigits(queueTotalMin, lang)} मि. • एकापाठोपाठ सुरू राहते"
                                        AppLanguage.HINDI -> "टास्क • कुल ${strings.formatDigits(queueTotalMin, lang)} मि. • एक के बाद एक चलता है"
                                        AppLanguage.ENGLISH -> "tasks • $queueTotalMin min • plays one after another"
                                    },
                                style = MaterialTheme.typography.labelSmall,
                                color = c.inkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = onOpenTaskQueue,
                            modifier = Modifier.testTag("plans_task_queue_edit_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = when (lang) {
                                    AppLanguage.MARATHI -> "क्रम बदला"
                                    AppLanguage.HINDI -> "क्रम बदलें"
                                    AppLanguage.ENGLISH -> "Edit queue"
                                },
                                tint = c.inkSecondary
                            )
                        }
                        Surface(
                            onClick = onStartAutoQueue,
                            shape = CircleShape,
                            color = c.peach,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("plans_task_queue_start_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = when (lang) {
                                        AppLanguage.MARATHI -> "क्रम सुरू करा"
                                        AppLanguage.HINDI -> "क्रम शुरू करें"
                                        AppLanguage.ENGLISH -> "Start queue"
                                    },
                                    tint = if (c.isDark) ObsidianDeep else PureWhite,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 6. All Standalone Routines (with search & category chips)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = when (lang) {
                            AppLanguage.MARATHI -> "इतर विशेष योग पॅकेजेस"
                            AppLanguage.HINDI -> "अन्य विशेष योग पैकेज"
                            AppLanguage.ENGLISH -> "All Standalone Routines"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = c.inkPrimary,
                        modifier = Modifier.padding(top = 8.dp, start = 4.dp)
                    )

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it.take(40) },
                        singleLine = true,
                        placeholder = {
                            Text(
                                text = when (lang) {
                                    AppLanguage.MARATHI -> "योग पॅकेज शोधा (उदा. वजन, कंबर)..."
                                    AppLanguage.HINDI -> "योग पैकेज खोजें (जैसे वज़न, कमर)..."
                                    AppLanguage.ENGLISH -> "Search routines (e.g. weight, back)..."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = c.inkSecondary
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = null, tint = c.peach)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = when (lang) {
                                            AppLanguage.MARATHI -> "साफ करा"
                                            AppLanguage.HINDI -> "साफ करें"
                                            AppLanguage.ENGLISH -> "Clear search"
                                        },
                                        tint = c.inkSecondary
                                    )
                                }
                            }
                        },
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = c.primary,
                            unfocusedBorderColor = c.glassStroke,
                            focusedTextColor = c.inkPrimary,
                            unfocusedTextColor = c.inkPrimary,
                            cursorColor = c.primary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("plans_search_input")
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val chips: List<Pair<RoutineCategory?, String>> = listOf(
                            null to when (lang) {
                                AppLanguage.MARATHI -> "सर्व"
                                AppLanguage.HINDI -> "सभी"
                                AppLanguage.ENGLISH -> "All"
                            },
                            RoutineCategory.WEIGHT_LOSS to when (lang) {
                                AppLanguage.MARATHI -> "वजन कमी"
                                AppLanguage.HINDI -> "वज़न घटाना"
                                AppLanguage.ENGLISH -> "Weight Loss"
                            },
                            RoutineCategory.BACK_PAIN to when (lang) {
                                AppLanguage.MARATHI -> "कंबरदुखी"
                                AppLanguage.HINDI -> "कमर दर्द"
                                AppLanguage.ENGLISH -> "Back Care"
                            },
                            RoutineCategory.DIABETES_BP to when (lang) {
                                AppLanguage.MARATHI -> "BP / मधुमेह"
                                AppLanguage.HINDI -> "BP / मधुमेह"
                                AppLanguage.ENGLISH -> "BP / Diabetes"
                            },
                            RoutineCategory.SENIOR_CHAIR to when (lang) {
                                AppLanguage.MARATHI -> "ज्येष्ठ योग"
                                AppLanguage.HINDI -> "वरिष्ठ योग"
                                AppLanguage.ENGLISH -> "Senior"
                            }
                        )
                        items(chips) { (category, label) ->
                            val selected = selectedCategory == category
                            Surface(
                                onClick = { selectedCategory = category },
                                shape = RoundedCornerShape(50),
                                color = if (selected) (if (c.isDark) PureWhite else c.primary) else c.card,
                                border = BorderStroke(1.dp, if (selected) c.primary else c.glassStroke),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("plans_filter_${category?.name ?: "ALL"}")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp)
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) (if (c.isDark) ObsidianDeep else PureWhite) else c.inkPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (filteredRoutines.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = c.card.copy(alpha = if (c.isDark) 0.78f else 0.94f),
                        border = BorderStroke(1.dp, c.glassStroke),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.MARATHI -> "या शोधासाठी कोणतेही पॅकेज सापडले नाही."
                                    AppLanguage.HINDI -> "इस खोज के लिए कोई पैकेज नहीं मिला।"
                                    AppLanguage.ENGLISH -> "No routines matched your search."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = c.inkSecondary,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                onClick = {
                                    searchQuery = ""
                                    selectedCategory = null
                                },
                                shape = RoundedCornerShape(50),
                                color = c.primary.copy(alpha = 0.16f),
                                modifier = Modifier.testTag("plans_reset_filter_btn")
                            ) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.MARATHI -> "सर्व पहा"
                                        AppLanguage.HINDI -> "सभी देखें"
                                        AppLanguage.ENGLISH -> "Show All"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = c.primary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            items(filteredRoutines, key = { "standalone_${it.id}" }) { routine ->
                val estCal = remember(routine.id, progress.weightKg) {
                    WellnessPlanGenerator.estimateCalories(routine, progress.weightKg)
                }
                Surface(
                    onClick = { onStartRoutine(routine.id) },
                    shape = RoundedCornerShape(20.dp),
                    color = c.card.copy(alpha = if (c.isDark) 0.88f else 0.98f),
                    border = BorderStroke(1.dp, c.glassStroke),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("plans_routine_${routine.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = c.primary.copy(alpha = 0.16f),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.SelfImprovement,
                                    contentDescription = null,
                                    tint = c.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = routine.displayTitle(lang),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = c.inkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${routine.displayAudience(lang)} • ~${strings.formatCalories(estCal, lang)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = c.inkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = routine.displayTitle(lang),
                            tint = c.peach,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }

        AppBottomNav(
            activeTab = HomeTab.PLANS,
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
private fun PlanDayChecklistRow(
    item: PlanDayItem,
    isCompleted: Boolean,
    isNextUp: Boolean,
    language: AppLanguage,
    onStartDay: () -> Unit,
    onToggleCheck: () -> Unit
) {
    val c = yogColors
    val strings = com.example.data.UiStrings.forLanguage(language)
    val borderColor = when {
        isNextUp -> c.primary
        isCompleted -> c.peach.copy(alpha = 0.55f)
        else -> c.glassStroke
    }
    Surface(
        onClick = onStartDay,
        shape = RoundedCornerShape(18.dp),
        color = when {
            isNextUp -> c.primary.copy(alpha = if (c.isDark) 0.22f else 0.12f)
            isCompleted -> c.card.copy(alpha = if (c.isDark) 0.72f else 0.90f)
            else -> c.card.copy(alpha = if (c.isDark) 0.88f else 0.98f)
        },
        border = BorderStroke(if (isNextUp) 1.5.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("plan_day_row_${item.dayNumber}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onToggleCheck,
                modifier = Modifier.testTag("plan_day_check_${item.dayNumber}")
            ) {
                Icon(
                    imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = when (language) {
                        AppLanguage.MARATHI -> "दिवस ${strings.formatDigits(item.dayNumber, language)} पूर्ण चिन्हांकित करा"
                        AppLanguage.HINDI -> "दिन ${strings.formatDigits(item.dayNumber, language)} पूर्ण चिह्नित करें"
                        AppLanguage.ENGLISH -> "Mark day ${item.dayNumber} complete"
                    },
                    tint = if (isCompleted) c.peach else c.inkSecondary
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = when (language) {
                            AppLanguage.MARATHI -> "दिवस ${strings.formatDigits(item.dayNumber, language)}"
                            AppLanguage.HINDI -> "दिन ${strings.formatDigits(item.dayNumber, language)}"
                            AppLanguage.ENGLISH -> "Day ${item.dayNumber}"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = c.inkPrimary
                    )
                    if (item.isRestDay) {
                        Icon(
                            imageVector = Icons.Rounded.Spa,
                            contentDescription = null,
                            tint = c.lavender,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    text = "${item.title.get(language)} • ${strings.formatDigits(item.durationMinutes, language)} " +
                        when (language) {
                            AppLanguage.MARATHI, AppLanguage.HINDI -> "मि."
                            AppLanguage.ENGLISH -> "min"
                        },
                    style = MaterialTheme.typography.labelSmall,
                    color = c.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                shape = CircleShape,
                color = if (isNextUp) (if (c.isDark) PureWhite else c.primary) else Color.Transparent,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = if (isNextUp) (if (c.isDark) ObsidianDeep else PureWhite) else c.peach,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
