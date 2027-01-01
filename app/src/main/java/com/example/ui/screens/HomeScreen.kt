package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.AppLanguage
import com.example.data.HomeTab
import com.example.data.RoutineCategory
import com.example.data.UiStrings
import com.example.data.YogaRoutine
import com.example.data.YogaRoutinesRepository
import com.example.data.YogaStep
import com.example.ui.YogaUiState
import com.example.ui.components.AnimatedAsanaStepCard
import com.example.ui.components.MiniLoopingYogaPreview
import com.example.ui.components.YogaPosePreviewRepository
import com.example.ui.components.AppBottomNav
import com.example.ui.components.AsanaPoseType
import com.example.ui.theme.yogColors
import java.io.File
import kotlin.math.roundToInt

/**
 * Home dashboard (Marathi-first) with the requested natural/soothing UI:
 * warm sand background, sage/terracotta accents, off-white cards, clear Devanagari.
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

    val primaryDaily = remember { YogaRoutinesRepository.findRoutineById("daily_20") }
    val recommended = remember {
        val wanted = listOf("tadasana", "vrikshasana", "bhujangasana", "vajrasana")
        val fromDaily = primaryDaily.steps.filter { it.id in wanted }
        val ordered = wanted.mapNotNull { id -> fromDaily.firstOrNull { it.id == id } }
        (ordered + primaryDaily.steps).distinctBy { it.id }.take(4)
    }
    val todayMinutes = progress.totalMinutesPracticed.coerceAtLeast(0)
    val goalMinutes = 60
    val goalProgress = (todayMinutes.toFloat() / goalMinutes.toFloat()).coerceIn(0f, 1f)
    val goalPercent = (goalProgress * 100).roundToInt()

    Scaffold(
        containerColor = c.bg,
        bottomBar = {
            AppBottomNav(activeTab = HomeTab.HOME, language = lang, onSelectTab = onSelectTab)
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(c.bg),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                DashboardTopBar(
                    greeting = dashboardGreeting(lang),
                    streakLabel = streakLabel(progress.streakDays, lang),
                    avatarPath = progress.userAvatarPath,
                    onProfileClick = onOpenProfile
                )
            }

            item {
                HeroSessionCard(
                    title = "आजचा विशेष सराव: सूर्यनमस्कार आणि प्राणायाम",
                    subtitle = "१५ मिनिटे • सर्व स्तरांसाठी",
                    cta = "सुरू करा",
                    onStart = {
                        onSelectRoutine(primaryDaily.id)
                        onStartRoutine(primaryDaily.id)
                    }
                )
            }

            item {
                ProgressSummaryRow(
                    totalMinutes = todayMinutes,
                    completedAsanas = progress.totalSessions.coerceAtLeast(0),
                    goalProgress = goalProgress,
                    goalPercentLabel = "$goalPercent%",
                    language = lang
                )
            }

            item { SectionTitle(allYogaTypesTitle(lang)) }

            val allRoutines = remember { YogaRoutinesRepository.allRoutines }
            items(allRoutines, key = { it.id }) { routine ->
                DashboardRoutineCard(
                    routine = routine,
                    language = lang,
                    onOpen = {
                        onSelectRoutine(routine.id)
                        onOpenPlans()
                    },
                    onStart = {
                        onSelectRoutine(routine.id)
                        onStartRoutine(routine.id)
                    }
                )
            }

            item { SectionTitle("शिफारस केलेली आसने") }

            items(recommended, key = { it.id }) { step ->
                val poseType = when (step.id) {
                    "tadasana" -> AsanaPoseType.TADASANA
                    "vrikshasana" -> AsanaPoseType.VRIKSHASANA
                    "bhujangasana" -> AsanaPoseType.BHUJANGASANA
                    else -> null
                }
                if (poseType != null) {
                    AnimatedAsanaStepCard(
                        poseType = poseType,
                        language = lang,
                        onClick = {
                            onSelectRoutine(primaryDaily.id)
                            onStartRoutine(primaryDaily.id)
                        }
                    )
                } else {
                    AsanaItemCard(
                        step = step,
                        language = lang,
                        onClick = {
                            onSelectRoutine(primaryDaily.id)
                            onStartRoutine(primaryDaily.id)
                        },
                        onAudioGuideClick = {
                            onSelectRoutine(primaryDaily.id)
                            onStartRoutine(primaryDaily.id)
                        }
                    )
                }
            }

            item {
                Text(
                    text = strings.medicalNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.inkSecondary,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                )
            }
        }
    }
}

private fun dashboardGreeting(language: AppLanguage): String = when (language) {
    AppLanguage.MARATHI -> "सुप्रभात, चला आजचा सराव सुरू करूया"
    AppLanguage.HINDI -> "सुप्रभात, चलिए आज का अभ्यास शुरू करें"
    AppLanguage.ENGLISH -> "Good morning, let's begin today's practice"
}

private fun streakLabel(days: Int, language: AppLanguage): String {
    val safe = days.coerceAtLeast(0)
    val num = if (language == AppLanguage.ENGLISH) safe.toString() else safe.toMarathiDigits()
    return when (language) {
        AppLanguage.MARATHI -> "🔥 $num दिवस"
        AppLanguage.HINDI -> "🔥 $num दिन"
        AppLanguage.ENGLISH -> "🔥 $num days"
    }
}

private fun Int.toMarathiDigits(): String {
    val map = charArrayOf('०','१','२','३','४','५','६','७','८','९')
    return toString().map { ch -> if (ch.isDigit()) map[ch.digitToInt()] else ch }.joinToString("")
}

private fun formatNum(value: Int, language: AppLanguage): String =
    if (language == AppLanguage.ENGLISH) value.toString() else value.toMarathiDigits()

private fun allYogaTypesTitle(language: AppLanguage): String = when (language) {
    AppLanguage.MARATHI -> "सर्व योग प्रकार"
    AppLanguage.HINDI -> "सभी योग प्रकार"
    AppLanguage.ENGLISH -> "All Yoga Types"
}

@Composable
private fun DashboardTopBar(
    greeting: String,
    streakLabel: String,
    avatarPath: String,
    onProfileClick: () -> Unit
) {
    val c = yogColors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(42.dp).clip(CircleShape).background(c.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Spa, contentDescription = null, tint = c.primary, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.padding(end = 8.dp)) {
                Text("नमस्कार 🙏", style = MaterialTheme.typography.labelLarge, color = c.inkSecondary, maxLines = 1)
                Text(greeting, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = c.inkPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(shape = RoundedCornerShape(50), color = Color(0xFFFBEBD8), border = BorderStroke(1.dp, Color(0xFFF2D9B8))) {
                Text(streakLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = Color(0xFF9A4E1A), modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
            }
            Surface(onClick = onProfileClick, shape = CircleShape, color = c.primary.copy(alpha = 0.12f), modifier = Modifier.size(44.dp)) {
                val file = avatarPath.takeIf { it.isNotBlank() }?.let { File(it) }
                if (file?.exists() == true) {
                    AsyncImage(model = file, contentDescription = "प्रोफाइल", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                } else {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(Icons.Rounded.Person, contentDescription = "प्रोफाइल", tint = c.primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroSessionCard(title: String, subtitle: String, cta: String, onStart: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onStart,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2E5A44)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(Color(0xFF2E5A44), Color(0xFF4A7C59))))
                .padding(20.dp)
        ) {
            Icon(Icons.Rounded.Spa, contentDescription = null, tint = Color.White.copy(alpha = 0.10f), modifier = Modifier.size(170.dp).align(Alignment.CenterEnd))
            Canvas(modifier = Modifier.size(120.dp).align(Alignment.TopEnd)) {
                drawCircle(color = Color.White.copy(alpha = 0.06f), radius = size.minDimension / 2f)
            }
            Column(modifier = Modifier.fillMaxWidth().padding(end = 72.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(shape = RoundedCornerShape(50), color = Color.White.copy(alpha = 0.14f)) {
                    Text("आजचा सराव", style = MaterialTheme.typography.labelMedium, color = Color(0xFFF3F8F5), modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                }
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 3, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFE6EFEA))
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onStart,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97736), contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(cta, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ProgressSummaryRow(totalMinutes: Int, completedAsanas: Int, goalProgress: Float, goalPercentLabel: String, language: AppLanguage) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ProgressInfoCard(label = "एकूण वेळ", value = "${formatNum(totalMinutes, language)} मि.", modifier = Modifier.weight(1f))
        ProgressInfoCard(label = "पूर्ण आसने", value = formatNum(completedAsanas, language), modifier = Modifier.weight(1f))
        DailyGoalCard(label = "आजचे ध्येय", progress = goalProgress, percentLabel = goalPercentLabel, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun ProgressInfoCard(label: String, value: String, modifier: Modifier = Modifier) {
    val c = yogColors
    Card(modifier = modifier, shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = c.card), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), border = BorderStroke(1.dp, c.outlineVariant)) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = c.inkSecondary, maxLines = 2)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = c.inkPrimary)
        }
    }
}

@Composable
private fun DailyGoalCard(label: String, progress: Float, percentLabel: String, modifier: Modifier = Modifier) {
    val c = yogColors
    Card(modifier = modifier, shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = c.card), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), border = BorderStroke(1.dp, c.outlineVariant)) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = c.inkSecondary, maxLines = 2)
            Box(modifier = Modifier.size(52.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(progress = { progress.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxSize(), color = c.primary, trackColor = c.primary.copy(alpha = 0.15f), strokeWidth = 5.dp, strokeCap = StrokeCap.Round)
                Text(percentLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = c.inkPrimary)
            }
        }
    }
}

private data class YogaCategoryUi(val title: String, val icon: ImageVector, val tint: Color, val category: RoutineCategory)

@Composable
private fun YogaCategoryGrid(onCategorySelected: (RoutineCategory) -> Unit) {
    val categories = listOf(
        YogaCategoryUi("सकाळचा योग", Icons.Rounded.WbSunny, Color(0xFFE8F3EE), RoutineCategory.DAILY_COMPLETE),
        YogaCategoryUi("प्राणायाम व श्वसन", Icons.Rounded.Air, Color(0xFFE6F0F5), RoutineCategory.DIABETES_BP),
        YogaCategoryUi("ताणतणाव मुक्ती", Icons.Rounded.Spa, Color(0xFFFAEDE6), RoutineCategory.BACK_PAIN),
        YogaCategoryUi("ध्यान आणि शांती", Icons.Rounded.SelfImprovement, Color(0xFFF0EDF7), RoutineCategory.SENIOR_CHAIR)
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        categories.chunked(2).forEach { rowItems ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                rowItems.forEach { item -> CategoryCard(item = item, onClick = { onCategorySelected(item.category) }, modifier = Modifier.weight(1f)) }
                if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun CategoryCard(item: YogaCategoryUi, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = yogColors
    Card(onClick = onClick, modifier = modifier, shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = item.tint), elevation = CardDefaults.cardElevation(defaultElevation = 0.dp), border = BorderStroke(1.dp, Color(0x11000000))) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = 0.75f)), contentAlignment = Alignment.Center) {
                Icon(item.icon, contentDescription = null, tint = c.primary, modifier = Modifier.size(22.dp))
            }
            Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = c.inkPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun DashboardRoutineCard(
    routine: YogaRoutine,
    language: AppLanguage,
    onOpen: () -> Unit,
    onStart: () -> Unit
) {
    val c = yogColors
    val categoryLabel = when (routine.category) {
        RoutineCategory.DAILY_COMPLETE -> if (language == AppLanguage.ENGLISH) "Complete Daily Yoga" else if (language == AppLanguage.HINDI) "दैनिक संपूर्ण योग" else "संपूर्ण योग"
        RoutineCategory.WEIGHT_LOSS -> if (language == AppLanguage.ENGLISH) "Weight Loss Yoga" else if (language == AppLanguage.HINDI) "वजन घटाने का योग" else "वजन कमी योग"
        RoutineCategory.BACK_PAIN -> if (language == AppLanguage.ENGLISH) "Back Care" else if (language == AppLanguage.HINDI) "पीठ देखभाल" else "पाठदुखी निवारण"
        RoutineCategory.DIABETES_BP -> if (language == AppLanguage.ENGLISH) "Diabetes & BP" else if (language == AppLanguage.HINDI) "मधुमेह व बीपी" else "मधुमेह व रक्तदाब"
        RoutineCategory.SENIOR_CHAIR -> if (language == AppLanguage.ENGLISH) "Chair Yoga" else if (language == AppLanguage.HINDI) "कुर्सी योग" else "चेयर योग"
    }
    val minutes = (routine.totalDurationSeconds / 60).coerceAtLeast(1)

    Card(
        onClick = onOpen,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = c.card),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, c.outlineVariant)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Surface(shape = RoundedCornerShape(50), color = c.primary.copy(alpha = 0.10f)) {
                        Text(
                            text = categoryLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = c.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Text(
                        text = routine.displayTitle(language),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = c.inkPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = routine.displayDescription(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = c.inkSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButtonNoLabel(onClick = onStart)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${formatNum(minutes, language)} ${if (language == AppLanguage.ENGLISH) "min" else "मिनिटे"}",
                    style = MaterialTheme.typography.labelMedium,
                    color = c.inkSecondary
                )
                Text("•", color = c.inkSecondary)
                Text(
                    text = "${formatNum(routine.steps.size, language)} ${if (language == AppLanguage.ENGLISH) "steps" else "पायऱ्या"}",
                    style = MaterialTheme.typography.labelMedium,
                    color = c.inkSecondary
                )
            }
        }
    }
}

@Composable
private fun IconButtonNoLabel(onClick: () -> Unit) {
    val c = yogColors
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = c.peach,
        modifier = Modifier.size(44.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White)
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    val c = yogColors
    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = c.inkPrimary, modifier = Modifier.padding(top = 2.dp))
}

@Composable
private fun AsanaItemCard(step: YogaStep, language: AppLanguage, onClick: () -> Unit, onAudioGuideClick: () -> Unit) {
    val c = yogColors
    val sanskrit = when (step.id) {
        "tadasana" -> "Tāḍāsana"
        "vrikshasana" -> "Vṛkṣāsana"
        "bhujangasana" -> "Bhujaṅgāsana"
        "vajrasana" -> "Vajrāsana"
        else -> step.displaySubtitle(language)
    }
    val previewRoutine = YogaPosePreviewRepository.forId(step.id)
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = c.card), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), border = BorderStroke(1.dp, c.outlineVariant)) {
        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(58.dp).clip(RoundedCornerShape(18.dp)).background(c.primary.copy(alpha = 0.10f)), contentAlignment = Alignment.Center) {
                if (previewRoutine != null) {
                    MiniLoopingYogaPreview(routine = previewRoutine, modifier = Modifier.fillMaxSize().padding(4.dp))
                } else {
                    Icon(Icons.Rounded.SelfImprovement, contentDescription = null, tint = c.primary, modifier = Modifier.size(28.dp))
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(step.displayTitle(language), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = c.inkPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(sanskrit, style = MaterialTheme.typography.bodySmall, color = c.inkSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(modifier = Modifier.height(2.dp))
                Surface(shape = RoundedCornerShape(50), color = c.cardElevated) {
                    Text("${formatNum((step.durationSeconds / 60).coerceAtLeast(1), language)} मिनिटे", style = MaterialTheme.typography.labelSmall, color = c.primary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(onClick = onAudioGuideClick, shape = CircleShape, color = c.peach.copy(alpha = 0.12f), modifier = Modifier.size(44.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.VolumeUp, contentDescription = "ऑडिओ मार्गदर्शन", tint = c.peach, modifier = Modifier.size(22.dp))
                }
            }
        }
    }
}
