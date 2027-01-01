package com.example.ui.screens

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Face3
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import com.example.audio.SherpaVoicePack
import com.example.audio.SherpaVoiceStatus
import com.example.data.AppLanguage
import com.example.data.AppThemeMode
import com.example.data.HealthCondition
import com.example.data.HomeTab
import com.example.data.UiStrings
import com.example.data.VoiceGender
import com.example.data.YogaGoal
import com.example.ui.YogaUiState
import com.example.ui.components.AppBottomNav
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.PureWhite
import com.example.ui.theme.yogColors
import java.io.File
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    uiState: YogaUiState,
    onSave: (
        userName: String,
        language: AppLanguage,
        voiceGender: VoiceGender,
        reminderEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int,
        userAge: Int,
        userGoal: YogaGoal,
        healthConditions: Set<HealthCondition>
    ) -> Unit,
    onBack: () -> Unit,
    onSelectTab: (HomeTab) -> Unit = {},
    onUploadAvatar: (Uri) -> Unit,
    onRemoveAvatar: () -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit,
    onVoiceGenderSelected: (VoiceGender) -> Unit,
    onPreviewVoice: (AppLanguage, VoiceGender) -> Unit = { _, _ -> },
    onInstallOfflineVoices: () -> Unit = {},
    onRetrySherpaInstall: (VoiceGender) -> Unit = {},
    onSwitchTtsEngine: (String) -> Unit = {},
    onThemeModeSelected: (AppThemeMode) -> Unit,
    onTestReminder: (userName: String, language: AppLanguage, voiceGender: VoiceGender) -> Unit,
    onClearBanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = yogColors
    val isFirstVisit = !uiState.userProgress.onboardingCompleted
    BackHandler { onBack() }

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var nameInput by remember(uiState.userProgress.userName) { mutableStateOf(uiState.userProgress.userName) }
    var ageText by remember(uiState.userProgress.userAge) {
        mutableStateOf(if (uiState.userProgress.userAge > 0) uiState.userProgress.userAge.toString() else "30")
    }
    var selectedGoal by remember(uiState.userProgress.userGoal) { mutableStateOf(uiState.userProgress.userGoal) }
    var selectedConditions by remember(uiState.userProgress.healthConditions) {
        mutableStateOf(uiState.userProgress.healthConditions)
    }
    var selectedLang by remember(uiState.userProgress.selectedLanguage) { mutableStateOf(uiState.userProgress.selectedLanguage) }
    var selectedGender by remember(uiState.userProgress.voiceGender) { mutableStateOf(uiState.userProgress.voiceGender) }
    var reminderEnabled by remember(uiState.userProgress.reminderEnabled) { mutableStateOf(uiState.userProgress.reminderEnabled) }
    var reminderHour by remember(uiState.userProgress.reminderHour) { mutableIntStateOf(uiState.userProgress.reminderHour) }
    var reminderMinute by remember(uiState.userProgress.reminderMinute) { mutableIntStateOf(uiState.userProgress.reminderMinute) }

    val parsedAge = ageText.filter { it.isDigit() }.toIntOrNull()?.coerceIn(10, 100) ?: 30

    val strings = UiStrings.forLanguage(selectedLang)

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) onUploadAvatar(uri) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted -> if (granted) reminderEnabled = true }

    LaunchedEffect(uiState.profileBannerMessage) {
        val msg = uiState.profileBannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            onClearBanner()
        }
    }

    val avatarPath = uiState.userProgress.userAvatarPath
    val hasAvatar = avatarPath.isNotBlank() && File(avatarPath).exists()

    val formattedTime = remember(reminderHour, reminderMinute) {
        val amPm = if (reminderHour < 12) "AM" else "PM"
        val h12 = when {
            reminderHour == 0 -> 12
            reminderHour > 12 -> reminderHour - 12
            else -> reminderHour
        }
        String.format(Locale.US, "%02d:%02d %s", h12, reminderMinute, amPm)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = c.deep,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    brush = Brush.verticalGradient(
                        0.0f to c.sunriseTop,
                        0.22f to c.sunriseMid,
                        0.40f to c.sunriseFade,
                        0.62f to c.bg,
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!isFirstVisit) {
                        Surface(
                            onClick = onBack,
                            shape = CircleShape,
                            color = c.glassFill,
                            border = BorderStroke(1.dp, c.glassStroke),
                            shadowElevation = if (c.isDark) 0.dp else 4.dp,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("profile_back_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = strings.backHomeBtn,
                                    tint = c.inkPrimary
                                )
                            }
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.profileTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = c.inkPrimary
                        )
                        Text(
                            text = strings.profileSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.inkSecondary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = c.card.copy(alpha = if (c.isDark) 0.88f else 0.98f),
                    border = BorderStroke(1.dp, c.glassStroke),
                    shadowElevation = if (c.isDark) 0.dp else 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            border = BorderStroke(3.dp, c.primary),
                            shadowElevation = 6.dp,
                            color = c.primary.copy(alpha = 0.22f),
                            modifier = Modifier
                                .size(98.dp)
                                .clip(CircleShape)
                                .clickable {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                                .testTag("profile_avatar_frame")
                        ) {
                            if (hasAvatar) {
                                AsyncImage(
                                    model = File(avatarPath),
                                    contentDescription = strings.uploadPhoto,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Person,
                                        contentDescription = strings.profileTitle,
                                        tint = c.primary,
                                        modifier = Modifier.size(48.dp)
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("profile_upload_photo_btn"),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, c.primary.copy(alpha = 0.65f))
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PhotoCamera,
                                    contentDescription = null,
                                    tint = c.inkPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.uploadPhoto, color = c.inkPrimary, fontWeight = FontWeight.SemiBold)
                            }

                            if (hasAvatar) {
                                OutlinedButton(
                                    onClick = onRemoveAvatar,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("profile_remove_photo_btn"),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, c.outline)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = null,
                                        tint = c.inkSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(strings.removePhoto, color = c.inkSecondary)
                                }
                            }
                        }

                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it.take(36) },
                            label = { Text(strings.nameLabel, color = c.inkAccentSoft) },
                            placeholder = { Text(strings.namePlaceholder, color = c.inkSecondary) },
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = c.peach
                                )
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
                                .testTag("profile_name_input")
                        )
                    }
                }

                // Age & Yoga Goal Card (Updates Personalized Course)
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = c.card.copy(alpha = if (c.isDark) 0.88f else 0.98f),
                    border = BorderStroke(1.dp, c.glassStroke),
                    shadowElevation = if (c.isDark) 0.dp else 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Flag, contentDescription = null, tint = c.peach)
                            Text(
                                text = when (selectedLang) {
                                    AppLanguage.MARATHI -> "तुमचे वय व योगाचे कारण"
                                    AppLanguage.HINDI -> "आपकी आयु व योग का लक्ष्य"
                                    AppLanguage.ENGLISH -> "Age & Yoga Goal"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = c.inkPrimary
                            )
                        }

                        OutlinedTextField(
                            value = ageText,
                            onValueChange = { raw -> ageText = raw.filter { it.isDigit() }.take(3) },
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
                                .testTag("profile_age_input")
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            YogaGoal.entries.forEach { goal ->
                                val selected = goal == selectedGoal
                                val accent = onboardingGoalColor(goal)
                                Surface(
                                    onClick = { selectedGoal = goal },
                                    shape = RoundedCornerShape(50),
                                    color = if (selected) accent else c.cardElevated,
                                    border = BorderStroke(1.dp, if (selected) accent else c.glassStroke),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("profile_goal_${goal.code}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = onboardingGoalIcon(goal),
                                            contentDescription = null,
                                            tint = if (selected) ObsidianDeep else accent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = goal.title(selectedLang),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) ObsidianDeep else c.inkPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Health Safety Filter Card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = c.card.copy(alpha = if (c.isDark) 0.88f else 0.98f),
                    border = BorderStroke(1.dp, c.glassStroke),
                    shadowElevation = if (c.isDark) 0.dp else 6.dp,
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
                                    AppLanguage.MARATHI -> "आरोग्य सुरक्षा फिल्टर"
                                    AppLanguage.HINDI -> "स्वास्थ्य सुरक्षा फ़िल्टर"
                                    AppLanguage.ENGLISH -> "Health Safety Filters"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = c.inkPrimary
                            )
                        }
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
                                        .testTag("profile_health_${cond.code}")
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

                // Appearance (Theme Mode: System / Light / Dark) Card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = c.card.copy(alpha = if (c.isDark) 0.88f else 0.98f),
                    border = BorderStroke(1.dp, c.glassStroke),
                    shadowElevation = if (c.isDark) 0.dp else 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val themeTitle = when (selectedLang) {
                            AppLanguage.MARATHI -> "अ‍ॅप थीम (Dark / Light)"
                            AppLanguage.HINDI -> "ऐप थीम (Dark / Light)"
                            AppLanguage.ENGLISH -> "Appearance"
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (c.isDark) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                                contentDescription = null,
                                tint = c.gold
                            )
                            Text(
                                text = themeTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = c.inkPrimary
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val options = listOf(
                                Triple(
                                    AppThemeMode.SYSTEM,
                                    Icons.Rounded.BrightnessAuto,
                                    when (selectedLang) {
                                        AppLanguage.MARATHI -> "सिस्टम"
                                        AppLanguage.HINDI -> "सिस्टम"
                                        AppLanguage.ENGLISH -> "Auto"
                                    }
                                ),
                                Triple(
                                    AppThemeMode.LIGHT,
                                    Icons.Rounded.LightMode,
                                    when (selectedLang) {
                                        AppLanguage.MARATHI -> "लाईट"
                                        AppLanguage.HINDI -> "लाइट"
                                        AppLanguage.ENGLISH -> "Light"
                                    }
                                ),
                                Triple(
                                    AppThemeMode.DARK,
                                    Icons.Rounded.DarkMode,
                                    when (selectedLang) {
                                        AppLanguage.MARATHI -> "डार्क"
                                        AppLanguage.HINDI -> "डार्क"
                                        AppLanguage.ENGLISH -> "Dark"
                                    }
                                )
                            )
                            options.forEach { (mode, icon, label) ->
                                val selected = uiState.userProgress.themeMode == mode
                                Surface(
                                    onClick = { onThemeModeSelected(mode) },
                                    shape = RoundedCornerShape(50),
                                    color = if (selected) c.primary else c.cardElevated,
                                    border = BorderStroke(1.dp, if (selected) c.primary else c.glassStroke),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .testTag("theme_mode_${mode.code}")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = if (selected) c.onPrimary else c.inkPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) c.onPrimary else c.inkPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Language Selection Card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = c.card.copy(alpha = if (c.isDark) 0.88f else 0.98f),
                    border = BorderStroke(1.dp, c.glassStroke),
                    shadowElevation = if (c.isDark) 0.dp else 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Translate, contentDescription = null, tint = c.peach)
                            Text(
                                text = strings.selectLanguage,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = c.inkPrimary
                            )
                        }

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
                                    color = if (selected) (if (c.isDark) PureWhite else c.primary) else c.cardElevated,
                                    border = BorderStroke(1.dp, if (selected) (if (c.isDark) PureWhite else c.primary) else c.glassStroke),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .testTag("lang_card_${lang.code}")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = lang.displayName,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) (if (c.isDark) ObsidianDeep else PureWhite) else c.inkPrimary,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Voice Gender Card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = c.card.copy(alpha = if (c.isDark) 0.88f else 0.98f),
                    border = BorderStroke(1.dp, c.glassStroke),
                    shadowElevation = if (c.isDark) 0.dp else 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val diag = uiState.voiceDiagnostics
                    val sherpa = uiState.sherpaState
                    val selectedPack = SherpaVoicePack.forGender(selectedGender)
                    val selectedSherpaStatus = sherpa.statusFor(selectedGender)
                    val sherpaActiveReady = sherpa.isReady(selectedGender)
                    Column(
                        modifier = Modifier.padding(16.dp),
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
                                Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = c.peach)
                                Text(
                                    text = strings.selectVoice,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = c.inkPrimary
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = c.primary.copy(alpha = if (c.isDark) 0.24f else 0.12f),
                                border = BorderStroke(1.dp, c.primary.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = if (sherpaActiveReady) {
                                        "Sherpa AI Offline"
                                    } else {
                                        diag.engineLabel.ifBlank { "Offline AI" }.take(20)
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = c.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            VoiceGlassCard(
                                title = strings.voiceFemale,
                                subtitle = if (sherpa.isReady(VoiceGender.FEMALE)) {
                                    SherpaVoicePack.FEMALE_PRIYAMVADA.displayName(selectedLang)
                                } else {
                                    strings.voiceFemaleDesc
                                },
                                icon = Icons.Rounded.Face3,
                                selected = selectedGender == VoiceGender.FEMALE,
                                onClick = {
                                    selectedGender = VoiceGender.FEMALE
                                    onVoiceGenderSelected(VoiceGender.FEMALE)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("voice_gender_female")
                            )
                            VoiceGlassCard(
                                title = strings.voiceMale,
                                subtitle = if (sherpa.isReady(VoiceGender.MALE)) {
                                    SherpaVoicePack.MALE_ROHAN.displayName(selectedLang)
                                } else {
                                    strings.voiceMaleDesc
                                },
                                icon = Icons.Rounded.Face,
                                selected = selectedGender == VoiceGender.MALE,
                                onClick = {
                                    selectedGender = VoiceGender.MALE
                                    onVoiceGenderSelected(VoiceGender.MALE)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("voice_gender_male")
                            )
                        }

                        // Sherpa-ONNX Hidden Offline Neural Voice Status Strip
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = c.cardElevated,
                            border = BorderStroke(
                                1.dp,
                                if (sherpaActiveReady) c.primary.copy(alpha = 0.55f) else c.glassStroke
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                when {
                                    sherpaActiveReady -> {
                                        Text(
                                            text = when (selectedLang) {
                                                AppLanguage.MARATHI -> "ऑफलाईन AI आवाज तयार: ${selectedPack.displayName(selectedLang)}"
                                                AppLanguage.HINDI -> "ऑफ़लाइन AI आवाज़ तैयार: ${selectedPack.displayName(selectedLang)}"
                                                AppLanguage.ENGLISH -> "Offline AI voice ready: ${selectedPack.displayName(selectedLang)}"
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = c.primary
                                        )
                                        Text(
                                            text = when (selectedLang) {
                                                AppLanguage.MARATHI -> "API किंवा इंटरनेटशिवाय अ‍ॅपमध्येच नैसर्गिक आवाज सुरू आहे."
                                                AppLanguage.HINDI -> "बिना API या इंटरनेट के ऐप में प्राकृतिक आवाज़ सक्रिय है।"
                                                AppLanguage.ENGLISH -> "Natural neural speech running fully offline inside the app."
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = c.inkSecondary
                                        )
                                    }
                                    selectedSherpaStatus == SherpaVoiceStatus.DOWNLOADING ||
                                        selectedSherpaStatus == SherpaVoiceStatus.EXTRACTING -> {
                                        val pct = sherpa.downloadProgressPercent.coerceIn(0, 100)
                                        Text(
                                            text = if (selectedSherpaStatus == SherpaVoiceStatus.EXTRACTING) {
                                                when (selectedLang) {
                                                    AppLanguage.MARATHI -> "AI आवाज अ‍ॅपमध्ये सेट होत आहे..."
                                                    AppLanguage.HINDI -> "AI आवाज़ ऐप में सेट हो रही है..."
                                                    AppLanguage.ENGLISH -> "Setting up offline AI voice..."
                                                }
                                            } else {
                                                when (selectedLang) {
                                                    AppLanguage.MARATHI -> "${selectedPack.displayName(selectedLang)} एकदाच डाउनलोड होत आहे ($pct%)..."
                                                    AppLanguage.HINDI -> "${selectedPack.displayName(selectedLang)} एक बार डाउनलोड हो रहा है ($pct%)..."
                                                    AppLanguage.ENGLISH -> "Downloading ${selectedPack.displayName(selectedLang)} ($pct%)..."
                                                }
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = c.inkPrimary
                                        )
                                        if (selectedSherpaStatus == SherpaVoiceStatus.DOWNLOADING && pct > 0) {
                                            LinearProgressIndicator(
                                                progress = { pct / 100f },
                                                color = c.primary,
                                                trackColor = c.glassStroke,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(50))
                                            )
                                        } else {
                                            LinearProgressIndicator(
                                                color = c.primary,
                                                trackColor = c.glassStroke,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(50))
                                            )
                                        }
                                    }
                                    selectedSherpaStatus == SherpaVoiceStatus.ERROR -> {
                                        Text(
                                            text = when (selectedLang) {
                                                AppLanguage.MARATHI -> "AI आवाज डाउनलोड करण्यासाठी इंटरनेट तपासा (सध्या बॅकअप आवाज सुरू)."
                                                AppLanguage.HINDI -> "AI आवाज़ डाउनलोड करने हेतु इंटरनेट जांचें (अभी बैकअप आवाज़ चालू)।"
                                                AppLanguage.ENGLISH -> "Connect to internet once to finish AI voice setup."
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = c.rose
                                        )
                                    }
                                    else -> {
                                        Text(
                                            text = when (selectedLang) {
                                                AppLanguage.MARATHI -> "अ‍ॅपमधील ${selectedPack.displayName(selectedLang)} आवाज आपोआप तयार होत आहे..."
                                                AppLanguage.HINDI -> "ऐप में ${selectedPack.displayName(selectedLang)} आवाज़ स्वतः तैयार हो रही है..."
                                                AppLanguage.ENGLISH -> "Preparing embedded ${selectedPack.displayName(selectedLang)} voice..."
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = c.inkSecondary
                                        )
                                    }
                                }
                            }
                        }

                        // Show actual selected system voice (helps diagnose device TTS mismatch)
                        if (!sherpaActiveReady && diag.activeVoiceName.isNotBlank()) {
                            Text(
                                text = when (selectedLang) {
                                    AppLanguage.MARATHI -> "सक्रिय आवाज: ${diag.activeVoiceName.takeLast(28)} (${diag.activeVoiceGenderCode})"
                                    AppLanguage.HINDI -> "सक्रिय आवाज़: ${diag.activeVoiceName.takeLast(28)} (${diag.activeVoiceGenderCode})"
                                    AppLanguage.ENGLISH -> "Active voice: ${diag.activeVoiceName.takeLast(36)} (${diag.activeVoiceGenderCode})"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = c.inkSecondary
                            )
                        }

                        // 1-tap Preview Voice + Retry/Install button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onPreviewVoice(selectedLang, selectedGender) },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = c.primary,
                                    contentColor = c.onPrimary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("voice_preview_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.GraphicEq,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = when (selectedLang) {
                                        AppLanguage.MARATHI -> "आवाज ऐका"
                                        AppLanguage.HINDI -> "आवाज़ सुनें"
                                        AppLanguage.ENGLISH -> "Preview"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (!sherpaActiveReady) {
                                OutlinedButton(
                                    onClick = { onRetrySherpaInstall(selectedGender) },
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, c.peach.copy(alpha = 0.8f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("voice_download_pack_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Download,
                                        contentDescription = null,
                                        tint = c.peach,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = when (selectedLang) {
                                            AppLanguage.MARATHI -> "AI आवाज लोड करा"
                                            AppLanguage.HINDI -> "AI आवाज़ लोड करें"
                                            AppLanguage.ENGLISH -> "Load AI Voice"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = c.peach
                                    )
                                }
                            } else {
                                OutlinedButton(
                                    onClick = onInstallOfflineVoices,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, c.glassStroke),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("voice_download_pack_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Download,
                                        contentDescription = null,
                                        tint = c.inkSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = when (selectedLang) {
                                            AppLanguage.MARATHI -> "इतर आवाज"
                                            AppLanguage.HINDI -> "अन्य आवाज़"
                                            AppLanguage.ENGLISH -> "More Voices"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = c.inkSecondary
                                    )
                                }
                            }
                        }

                        // Engine switcher when user has multiple offline TTS engines (e.g. Google, Samsung, Sherpa-ONNX / VoxSherpa)
                        if (diag.availableEngines.size > 1) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = when (selectedLang) {
                                        AppLanguage.MARATHI -> "TTS व्हॉइस इंजिन निवडा (Google किंवा इतर AI इंजिन):"
                                        AppLanguage.HINDI -> "TTS वॉइस इंजन चुनें (Google या अन्य AI इंजन):"
                                        AppLanguage.ENGLISH -> "Select installed TTS engine:"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.inkSecondary
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    diag.availableEngines.forEach { engineOpt ->
                                        val isActive = engineOpt.packageName == diag.enginePackage
                                        Surface(
                                            onClick = { onSwitchTtsEngine(engineOpt.packageName) },
                                            shape = RoundedCornerShape(50),
                                            color = if (isActive) c.primary.copy(alpha = 0.22f) else c.cardElevated,
                                            border = BorderStroke(
                                                1.dp,
                                                if (isActive) c.primary else c.glassStroke
                                            ),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("tts_engine_${engineOpt.packageName}")
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier.padding(horizontal = 14.dp)
                                            ) {
                                                Text(
                                                    text = engineOpt.label.take(26),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isActive) c.primary else c.inkPrimary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Daily Yoga Reminder Card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = c.card.copy(alpha = if (c.isDark) 0.88f else 0.98f),
                    border = BorderStroke(1.dp, c.glassStroke),
                    shadowElevation = if (c.isDark) 0.dp else 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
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
                                Icon(Icons.Rounded.Alarm, contentDescription = null, tint = c.peach)
                                Text(
                                    text = strings.reminderTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = c.inkPrimary
                                )
                            }
                            Switch(
                                checked = reminderEnabled,
                                onCheckedChange = { enable ->
                                    if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        val granted = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.POST_NOTIFICATIONS
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (!granted) {
                                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            return@Switch
                                        }
                                    }
                                    reminderEnabled = enable
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = c.onPrimary,
                                    checkedTrackColor = c.primary,
                                    uncheckedThumbColor = c.inkSecondary,
                                    uncheckedTrackColor = c.cardElevated
                                ),
                                modifier = Modifier.testTag("reminder_enable_switch")
                            )
                        }

                        Surface(
                            onClick = {
                                TimePickerDialog(
                                    context,
                                    { _, h, m ->
                                        reminderHour = h
                                        reminderMinute = m
                                    },
                                    reminderHour,
                                    reminderMinute,
                                    false
                                ).show()
                            },
                            shape = RoundedCornerShape(18.dp),
                            color = c.cardElevated,
                            border = BorderStroke(1.dp, c.glassStroke),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("reminder_time_picker_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(strings.reminderTimeLabel, style = MaterialTheme.typography.labelLarge, color = c.inkAccentSoft)
                                Text(formattedTime, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = c.inkPrimary)
                            }
                        }

                        OutlinedButton(
                            onClick = { onTestReminder(nameInput.trim(), selectedLang, selectedGender) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("reminder_test_btn"),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, c.peach)
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = c.peach, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.reminderTestBtn, color = c.peach, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                // Primary Save & Continue Pill CTA
                Button(
                    onClick = {
                        onSave(
                            nameInput.trim(),
                            selectedLang,
                            selectedGender,
                            reminderEnabled,
                            reminderHour,
                            reminderMinute,
                            parsedAge,
                            selectedGoal,
                            selectedConditions
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("profile_save_continue_btn"),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (c.isDark) PureWhite else c.primary,
                        contentColor = if (c.isDark) ObsidianDeep else PureWhite
                    )
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.saveContinueBtn,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(84.dp))
            }

            if (!isFirstVisit) {
                AppBottomNav(
                    activeTab = HomeTab.PROFILE,
                    language = selectedLang,
                    onSelectTab = onSelectTab,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun VoiceGlassCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = yogColors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (selected) c.primary.copy(alpha = if (c.isDark) 0.30f else 0.14f) else c.cardElevated,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) c.primary else c.glassStroke
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) c.primary else c.inkSecondary,
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = c.inkPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = c.inkSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}
