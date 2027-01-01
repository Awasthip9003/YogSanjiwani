package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.AppLanguage
import com.example.data.PoseVisualSteps
import com.example.data.UiStrings
import com.example.data.VoiceSupportStatus
import com.example.data.WellnessPlanGenerator
import com.example.data.YogaRoutinesRepository
import com.example.data.YogaStep
import kotlin.math.roundToInt
import com.example.ui.YogaUiState
import com.example.ui.components.ActiveVoiceEqualizer
import com.example.ui.components.AutoLoopYogaGifContainer
import com.example.ui.components.HumanInstructorCoachCard
import com.example.ui.components.MandalaBackdrop
import com.example.ui.components.NaturalHumanInstructorStage
import com.example.ui.components.SuryaSpriteGifAnimator
import com.example.ui.components.UniversalYogaAnimatedPlayer
import com.example.ui.components.UniversalYogaRepository
import com.example.R
import com.example.data.YogaAnimationType
import com.example.ui.components.StepCountdownStrip
import com.example.ui.components.StepProgressBar
import com.example.ui.components.poseDrawableRes
import com.example.ui.components.poseHuman3DDrawableRes
import com.example.ui.components.rememberGifImageLoader
import com.example.ui.theme.GlassFill
import com.example.ui.theme.GlassStroke
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.PeachGlow
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SageGlow
import com.example.ui.theme.SageMistTop
import com.example.ui.theme.SageMutedText
import com.example.ui.theme.LavenderAccent
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SageSoft
import com.example.ui.theme.TurmericAccent
import com.example.ui.theme.yogColors
import java.io.File

/**
 * Dark Forest Sage Video-Player Screen inspired by the right phone in the reference UI:
 * - Atmospheric dark sage radial stage with looping GIF & mandala watermark
 * - Floating frosted `<` Back and `(i)` Developer Info buttons
 * - Sleek glassmorphic scrubber pill (`1x` / `0.85x` speed pill | Slider | Audio toggle)
 * - Dark drawer below with horizontal category tabs + vertical rounded pose carousel cards
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen(
    uiState: YogaUiState,
    onBackHome: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNextStep: () -> Unit,
    onPreviousStep: () -> Unit,
    onJumpToStep: (Int) -> Unit,
    onJumpToRoutineStep: (String, Int) -> Unit,
    onSeekElapsed: (Int) -> Unit,
    onToggleSpeed: () -> Unit,
    onRepeatVoice: () -> Unit,
    onSpeakCue: (String) -> Unit,
    onToggleVoice: () -> Unit,
    onToggleBreathCue: () -> Unit,
    onToggleMusic: () -> Unit,
    onPlayBell: () -> Unit,
    onExtendStep: () -> Unit,
    onExcludeCurrentPose: () -> Unit,
    onOpenSwapPose: () -> Unit,
    onDismissSwapPose: () -> Unit,
    onSwapCurrentPose: (YogaStep) -> Unit,
    onSkipRest: () -> Unit,
    onToggleQueueLoop: () -> Unit = {},
    onOpenTaskQueue: () -> Unit = {},
    onOpenPracticeBuilder: () -> Unit,
    onPickCustomGif: (String, Uri) -> Unit,
    onResetCustomGif: (String) -> Unit,
    onOpenDeveloperInfo: () -> Unit,
    onClearBannerMessage: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showPhotoReference by remember { mutableStateOf(false) }
    var showPoseInfoSheet by remember { mutableStateOf(false) }

    BackHandler {
        when {
            showPhotoReference -> showPhotoReference = false
            showPoseInfoSheet -> showPoseInfoSheet = false
            else -> onBackHome()
        }
    }

    val context = LocalContext.current
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }
    val lang = uiState.language
    val strings = uiState.strings
    val step = uiState.currentStep
    val routine = uiState.activeRoutine
    val isLastStep = uiState.currentStepIndex == routine.steps.lastIndex
    val customGifPath = uiState.userProgress.customGifPaths[step.id]
    val gifImageLoader = rememberGifImageLoader()

    // Keep screen awake while a yoga session is actively playing
    DisposableEffect(view, uiState.isPlaying) {
        val previous = view.keepScreenOn
        view.keepScreenOn = uiState.isPlaying
        onDispose { view.keepScreenOn = previous }
    }

    // Subtle haptic pulse on pose transition so users can practice without staring at the screen
    LaunchedEffect(step.id) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabLabels = remember(lang) {
        when (lang) {
            AppLanguage.MARATHI -> listOf("सुरू असलेले", "६ योगासने", "पाठदुखी", "खुर्ची योग")
            AppLanguage.HINDI -> listOf("चालू अभ्यास", "६ योगासन", "कमर दर्द", "कुर्सी योग")
            AppLanguage.ENGLISH -> listOf("Active", "6 Asanas", "Back Care", "Chair Yoga")
        }
    }

    val selectedTabRoutine = remember(selectedTabIndex, routine) {
        when (selectedTabIndex) {
            1 -> YogaRoutinesRepository.allRoutines.getOrNull(0) ?: routine
            2 -> YogaRoutinesRepository.allRoutines.getOrNull(1) ?: routine
            3 -> YogaRoutinesRepository.allRoutines.getOrNull(2) ?: routine
            else -> routine
        }
    }
    val carouselSteps: List<Pair<Int, YogaStep>> = remember(selectedTabRoutine) {
        selectedTabRoutine.steps.mapIndexed { i, s -> i to s }
    }

    val gifPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPickCustomGif(step.id, uri)
    }

    LaunchedEffect(uiState.statusBannerMessage) {
        val message = uiState.statusBannerMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            onClearBannerMessage()
        }
    }

    val elapsedSeconds = (step.durationSeconds - uiState.remainingSecondsInStep)
        .coerceIn(0, step.durationSeconds)
    val speedLabel = if (uiState.playbackSpeed < 0.95f) "0.85x" else "1x"

    // Single unified live-animated stage (with optional 1-tap studio reference photo dialog)
    val visualSubSteps = remember(step.animationType) {
        PoseVisualSteps.forAnimationType(step.animationType)
    }

    val breathingPhase = uiState.currentBreathingPhase
    val demoStepState = PoseVisualSteps.demoStateFor(step, elapsedSeconds)
    val activeSubStepIndex = if (step.hasBreathingGuide) {
        breathingPhase.phaseIndex.coerceIn(0, 2)
    } else {
        demoStepState.subStepIndex
    }
    val subStepProgress = if (step.hasBreathingGuide) {
        val phaseLen = if (breathingPhase.phaseIndex == 1) 2f else 4f
        ((phaseLen - breathingPhase.secondsRemainingInPhase + 1f) / phaseLen).coerceIn(0f, 1f)
    } else {
        demoStepState.subStepProgress
    }

    val activeSubStepCaption = "${strings.stepWord} ${strings.formatDigits(activeSubStepIndex + 1, lang)}: ${visualSubSteps[activeSubStepIndex].label.get(lang)}"
    val videoTimestampLabel = "${strings.formatDuration(elapsedSeconds, lang)} / ${strings.formatDuration(step.durationSeconds, lang)}"

    // Toggle between photorealistic live Acharya Ananya and the dedicated auto-looping GIF container.
    // Whenever a custom GIF is uploaded for a pose, GIF mode automatically activates!
    var showGifStage by remember { mutableStateOf(false) }
    val isGifActive = showGifStage || (customGifPath != null && File(customGifPath).exists())
    val liveTabLabel = when (lang) {
        AppLanguage.MARATHI, AppLanguage.HINDI -> "अनन्या"
        AppLanguage.ENGLISH -> "Ananya"
    }
    val gifTabLabel = when (lang) {
        AppLanguage.MARATHI, AppLanguage.HINDI -> "GIF लूप"
        AppLanguage.ENGLISH -> "GIF Loop"
    }
    val photoRefLabel = when (lang) {
        AppLanguage.MARATHI -> "पायऱ्या"
        AppLanguage.HINDI -> "स्टेप्स"
        AppLanguage.ENGLISH -> "Steps"
    }

    val badgeBg by animateColorAsState(
        targetValue = when (breathingPhase.phaseIndex) {
            0 -> SaffronPrimary.copy(alpha = 0.92f)   // Inhale: calm eucalyptus sage
            1 -> TurmericAccent.copy(alpha = 0.92f)   // Hold: warm brass gold
            else -> PeachGlow.copy(alpha = 0.92f)     // Exhale: terracotta clay
        },
        animationSpec = tween(500),
        label = "floating_breath_color"
    )

    val c = yogColors
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = c.deep,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    brush = Brush.verticalGradient(
                        0.0f to c.sunriseTop,
                        0.22f to c.sunriseMid,
                        0.40f to c.sunriseFade,
                        0.60f to c.bg,
                        1.0f to c.deep
                    )
                )
                .verticalScroll(rememberScrollState())
                .widthIn(max = 700.dp)
        ) {
            // 1. Atmospheric Sage Visual Stage (unobstructed 3-step illustrated sequence by default!)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Minimal Frosted Top Controls: < Back | Pose Title | (i) Dev Info
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        onClick = onBackHome,
                        shape = CircleShape,
                        color = c.glassFill,
                        border = BorderStroke(1.dp, c.glassStroke),
                        shadowElevation = if (c.isDark) 0.dp else 4.dp,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("player_back_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = strings.backHomeBtn,
                                tint = c.inkPrimary
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                    ) {
                        Text(
                            text = step.displayTitle(lang),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = c.inkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val liveKcal = uiState.sessionCaloriesBurned.roundToInt()
                        Text(
                            text = "${strings.stepWord} ${strings.formatDigits(uiState.currentStepIndex + 1, lang)}/${strings.formatDigits(routine.steps.size, lang)} • ${strings.formatDuration(uiState.remainingSecondsInStep, lang)} • ${strings.formatCalories(liveKcal, lang)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = c.inkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("player_timer_text")
                        )
                        if (uiState.isAutoQueueActive && uiState.activeQueueIds.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = c.peach.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, c.peach.copy(alpha = 0.55f)),
                                modifier = Modifier.testTag("player_queue_badge")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.MARATHI, AppLanguage.HINDI ->
                                                "टास्क ${strings.formatDigits(uiState.activeQueueIndex + 1, lang)}/${strings.formatDigits(uiState.activeQueueIds.size, lang)}"
                                            AppLanguage.ENGLISH ->
                                                "Task ${uiState.activeQueueIndex + 1}/${uiState.activeQueueIds.size}"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = c.peach
                                    )
                                    if (uiState.userProgress.autoQueueLoopEnabled) {
                                        Icon(
                                            imageVector = Icons.Rounded.Loop,
                                            contentDescription = "Auto-loop active",
                                            tint = c.lavender,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Surface(
                        onClick = onOpenDeveloperInfo,
                        shape = CircleShape,
                        color = c.glassFill,
                        border = BorderStroke(1.dp, c.glassStroke),
                        shadowElevation = if (c.isDark) 0.dp else 4.dp,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("player_dev_info_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = strings.devInfoTitle,
                                tint = c.inkPrimary
                            )
                        }
                    }
                }

                // Overall Routine Progress Bar across all poses
                val totalRoutineSteps = routine.steps.size.coerceAtLeast(1)
                val stepFraction = (elapsedSeconds.toFloat() / step.durationSeconds.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                val overallProgress = ((uiState.currentStepIndex + stepFraction) / totalRoutineSteps.toFloat()).coerceIn(0f, 1f)
                LinearProgressIndicator(
                    progress = { overallProgress },
                    color = c.primary,
                    trackColor = c.inkPrimary.copy(alpha = 0.12f),
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(50))
                        .testTag("player_overall_progress_bar")
                )

                // Clean header above the single unified animated stage: Live Badge + Optional Photo Ref + Breathing Badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Clean 2-pill Video/GIF Container switcher: Ananya Live | GIF Auto-Loop
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = c.card.copy(alpha = if (c.isDark) 0.85f else 0.96f),
                            border = BorderStroke(1.dp, c.glassStroke),
                            shadowElevation = if (c.isDark) 0.dp else 3.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 3.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    onClick = { showGifStage = false },
                                    shape = RoundedCornerShape(50),
                                    color = if (!isGifActive) c.primary else Color.Transparent,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .height(32.dp)
                                        .testTag("stage_tab_ananya")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        modifier = Modifier.padding(horizontal = 10.dp)
                                    ) {
                                        if (!isGifActive) {
                                            ActiveVoiceEqualizer(
                                                active = uiState.isPlaying,
                                                color = if (c.isDark) ObsidianDeep else PureWhite
                                            )
                                        }
                                        Text(
                                            text = liveTabLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (!isGifActive) (if (c.isDark) ObsidianDeep else PureWhite) else c.inkSecondary
                                        )
                                    }
                                }
                                Surface(
                                    onClick = { showGifStage = true },
                                    shape = RoundedCornerShape(50),
                                    color = if (isGifActive) c.primary else Color.Transparent,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .height(32.dp)
                                        .testTag("stage_tab_gif")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 10.dp)
                                    ) {
                                        Text(
                                            text = gifTabLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isGifActive) (if (c.isDark) ObsidianDeep else PureWhite) else c.inkSecondary
                                        )
                                    }
                                }
                            }
                        }

                        Surface(
                            onClick = { showPhotoReference = true },
                            shape = RoundedCornerShape(50),
                            color = c.card.copy(alpha = if (c.isDark) 0.85f else 0.96f),
                            border = BorderStroke(1.dp, c.glassStroke),
                            shadowElevation = if (c.isDark) 0.dp else 2.dp,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("player_photo_ref_btn")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PhotoLibrary,
                                    contentDescription = photoRefLabel,
                                    tint = c.inkSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = photoRefLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = c.inkSecondary
                                )
                            }
                        }
                    }

                    // Floating Breathing Phase Badge (high-contrast text on gold Hold pill)
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = badgeBg,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                        modifier = Modifier.testTag("floating_breathing_badge")
                    ) {
                        Text(
                            text = breathingPhase.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (breathingPhase.phaseIndex == 1) ObsidianDeep else PureWhite,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }

                // Centered Video / GIF Container — Auto-Looping GIF or Live Acharya Ananya!
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(296.dp)
                        .clip(RoundedCornerShape(26.dp))
                ) {
                    val universalRoutineId = when {
                        step.animationType == YogaAnimationType.SURYA_NAMASKAR -> "surya"
                        step.id.contains("tadasana") -> "tadasana"
                        step.id.contains("vrikshasana") || step.id.contains("vriksha") -> "vrikshasana"
                        step.id.contains("anulom") -> "anulom_vilom"
                        step.id.contains("vajrasana") -> "vajrasana"
                        step.id.contains("padmasana") -> "padmasana"
                        step.id.contains("trikonasana") || step.id.contains("trikona") -> "trikonasana"
                        step.id.contains("bhujangasana") || step.id.contains("bhujanga") -> "bhujangasana"
                        else -> null
                    }
                    val hasUniversal = universalRoutineId != null && UniversalYogaRepository.byId(universalRoutineId) != null

                    if (step.animationType == YogaAnimationType.SURYA_NAMASKAR && customGifPath == null) {
                        SuryaSpriteGifAnimator(
                            spriteSheetResId = R.drawable.surya_12_steps,
                            isPlaying = uiState.isPlaying,
                            showChrome = false,
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("player_surya_sprite_anim")
                        )
                    } else if (hasUniversal && customGifPath == null) {
                        UniversalYogaAnimatedPlayer(
                            routineId = universalRoutineId!!,
                            language = lang,
                            autoPlay = uiState.isPlaying,
                            showControls = false,
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("player_universal_yoga_anim")
                        )
                    } else if (isGifActive) {
                        AutoLoopYogaGifContainer(
                            animationType = step.animationType,
                            customGifPath = customGifPath,
                            gifImageLoader = gifImageLoader,
                            contentDescription = step.displayTitle(lang),
                            isPlaying = uiState.isPlaying,
                            showBadge = true,
                            compactBadge = false,
                            contentScale = ContentScale.Fit,
                            language = lang,
                            onTogglePlayPause = onTogglePlayPause,
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("player_gif_video_container")
                        )
                    } else {
                        NaturalHumanInstructorStage(
                            animationType = step.animationType,
                            isPlaying = uiState.isPlaying,
                            language = lang,
                            activeSubStepIndex = activeSubStepIndex,
                            subStepProgress = subStepProgress,
                            activeCaption = activeSubStepCaption,
                            timestampLabel = videoTimestampLabel,
                            breathingPhase = breathingPhase,
                            playbackSpeed = uiState.playbackSpeed,
                            hasBreathingGuide = step.hasBreathingGuide,
                            onTogglePlayPause = onTogglePlayPause,
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("natural_human_instructor_stage")
                        )
                    }

                    // Restore default button if user uploaded a custom GIF
                    androidx.compose.animation.AnimatedVisibility(
                        visible = customGifPath != null,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                    ) {
                        FilledTonalButton(
                            onClick = { onResetCustomGif(step.id) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.resetGifBtn, style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    // Calm 10-second rest transition countdown overlay between poses
                    androidx.compose.animation.AnimatedVisibility(
                        visible = uiState.restSecondsRemaining > 0,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        val nextUpTitle = if (uiState.isQueueTransitionRest && uiState.nextQueueRoutineTitle.isNotBlank()) {
                            uiState.nextQueueRoutineTitle
                        } else {
                            routine.steps
                                .getOrNull(uiState.currentStepIndex + 1)
                                ?.displayTitle(lang)
                                .orEmpty()
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(ObsidianDeep.copy(alpha = 0.88f))
                                .testTag("player_rest_overlay"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(18.dp)
                            ) {
                                Text(
                                    text = if (uiState.isQueueTransitionRest) {
                                        when (lang) {
                                            AppLanguage.MARATHI -> "पुढील टास्क सुरू होत आहे"
                                            AppLanguage.HINDI -> "अगला टास्क शुरू हो रहा है"
                                            AppLanguage.ENGLISH -> "Next Task Starting"
                                        }
                                    } else {
                                        when (lang) {
                                            AppLanguage.MARATHI -> "पुढील आसनासाठी विश्रांती"
                                            AppLanguage.HINDI -> "अगले आसन के लिए विश्राम"
                                            AppLanguage.ENGLISH -> "Rest & Breathe"
                                        }
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PeachGlow,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = c.primary.copy(alpha = 0.25f),
                                    border = BorderStroke(2.5.dp, PeachGlow),
                                    modifier = Modifier.size(84.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = strings.formatDigits(uiState.restSecondsRemaining, lang),
                                            style = MaterialTheme.typography.displaySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = PureWhite
                                        )
                                    }
                                }
                                if (nextUpTitle.isNotBlank()) {
                                    Text(
                                        text = if (uiState.isQueueTransitionRest) {
                                            when (lang) {
                                                AppLanguage.MARATHI -> "पुढील टास्क: $nextUpTitle"
                                                AppLanguage.HINDI -> "अगला टास्क: $nextUpTitle"
                                                AppLanguage.ENGLISH -> "Up Next Task: $nextUpTitle"
                                            }
                                        } else {
                                            when (lang) {
                                                AppLanguage.MARATHI -> "पुढील: $nextUpTitle"
                                                AppLanguage.HINDI -> "अगला: $nextUpTitle"
                                                AppLanguage.ENGLISH -> "Up Next: $nextUpTitle"
                                            }
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PureWhite,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                }
                                Surface(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSkipRest()
                                    },
                                    shape = RoundedCornerShape(50),
                                    color = PureWhite,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("player_skip_rest_btn")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 20.dp)
                                    ) {
                                        Text(
                                            text = when (lang) {
                                                AppLanguage.MARATHI -> "आताच सुरू करा"
                                                AppLanguage.HINDI -> "अभी शुरू करें"
                                                AppLanguage.ENGLISH -> "Start Now"
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = ObsidianDeep
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Interactive 3-Step Breakdown Strip synced with the 3 illustrated panels (1 -> 2 -> 3)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    visualSubSteps.forEachIndexed { idx, subStep ->
                        val isActive = idx == activeSubStepIndex
                        val isCompleted = !step.hasBreathingGuide && idx < activeSubStepIndex
                        val stepAccent = when (idx) {
                            0 -> SaffronPrimary
                            1 -> TurmericAccent
                            else -> PeachGlow
                        }
                        val cardBg by animateColorAsState(
                            targetValue = when {
                                isActive -> if (c.isDark) SageGlow.copy(alpha = 0.90f) else c.primary
                                isCompleted -> if (c.isDark) c.card.copy(alpha = 0.92f) else c.cardElevated
                                else -> c.card
                            },
                            animationSpec = tween(280),
                            label = "substep_card_bg"
                        )
                        Surface(
                            onClick = {
                                if (!step.hasBreathingGuide) {
                                    val cycleStart = demoStepState.cycleIndex * 3 * demoStepState.subStepDurationSeconds
                                    val targetElapsed = (cycleStart + idx * demoStepState.subStepDurationSeconds)
                                        .coerceAtMost((step.durationSeconds - 2).coerceAtLeast(0))
                                    onSeekElapsed(targetElapsed)
                                }
                                onSpeakCue(subStep.voiceCue.get(lang))
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = cardBg,
                            border = BorderStroke(
                                width = if (isActive) 1.5.dp else 1.dp,
                                color = if (isActive) stepAccent else c.glassStroke
                            ),
                            shadowElevation = if (!c.isDark && isActive) 4.dp else 0.dp,
                            modifier = Modifier
                                .weight(1f)
                                .height(60.dp)
                                .testTag("pose_substep_card_${idx + 1}")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isActive) PureWhite else if (isCompleted) c.lavender else c.inkPrimary.copy(alpha = 0.14f),
                                        modifier = Modifier.size(22.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            if (isCompleted) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = if (c.isDark) ObsidianDeep else PureWhite,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                            } else {
                                                Text(
                                                    text = strings.formatDigits(subStep.stepNumber, lang),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isActive) (if (c.isDark) ObsidianDeep else c.primary) else c.inkPrimary
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = subStep.label.get(lang),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isActive) PureWhite else c.inkSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                StepProgressBar(
                                    progress = when {
                                        isCompleted -> 1f
                                        isActive -> subStepProgress
                                        else -> 0f
                                    },
                                    activeColor = if (isActive) (if (c.isDark) SaffronPrimary else PureWhite) else c.lavender,
                                    trackColor = if (isActive) PureWhite.copy(alpha = 0.25f) else c.inkPrimary.copy(alpha = 0.12f),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                // Dedicated Human Yoga Instructor Coaching Card (Portrait + Live Voice Pulse + Marathi Cue)
                HumanInstructorCoachCard(
                    language = lang,
                    cueText = uiState.liveVoiceCueText ?: step.displayVoice(lang),
                    isPlaying = uiState.userProgress.voiceEnabled &&
                        (uiState.isPlaying || uiState.voiceStatus == VoiceSupportStatus.AI_SPEAKING),
                    onRepeatCue = onRepeatVoice,
                    modifier = Modifier.testTag("live_subtitle_bar")
                )

                // Prominent Countdown Timer directly below the centered Video/GIF stage & instruction
                StepCountdownStrip(
                    remainingLabel = strings.formatDuration(uiState.remainingSecondsInStep, lang),
                    totalLabel = strings.formatDuration(step.durationSeconds, lang),
                    stepTitle = step.displayTitle(lang),
                    progressFraction = (elapsedSeconds.toFloat() / step.durationSeconds.coerceAtLeast(1).toFloat()),
                    language = lang
                )

                // Sleek Glassmorphic Scrubber Pill (exact reference signature: [1x] ───●─── [🔊])
                Surface(
                    shape = RoundedCornerShape(50),
                    color = c.glassFill,
                    border = BorderStroke(1.dp, c.glassStroke),
                    shadowElevation = if (c.isDark) 0.dp else 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            onClick = onToggleSpeed,
                            shape = RoundedCornerShape(50),
                            color = if (c.isDark) PureWhite else c.primary,
                            modifier = Modifier
                                .height(36.dp)
                                .widthIn(min = 48.dp)
                                .testTag("player_speed_toggle")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 10.dp)
                            ) {
                                Text(
                                    text = speedLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (c.isDark) ObsidianDeep else PureWhite
                                )
                            }
                        }

                        Slider(
                            value = elapsedSeconds.toFloat(),
                            onValueChange = { onSeekElapsed(it.toInt()) },
                            valueRange = 0f..step.durationSeconds.coerceAtLeast(1).toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = if (c.isDark) PureWhite else c.primary,
                                activeTrackColor = if (c.isDark) PureWhite else c.primary,
                                inactiveTrackColor = c.inkPrimary.copy(alpha = 0.20f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("player_seek_slider")
                        )

                        IconButton(
                            onClick = onToggleVoice,
                            modifier = Modifier.testTag("player_voice_toggle")
                        ) {
                            Icon(
                                imageVector = if (uiState.userProgress.voiceEnabled) {
                                    Icons.AutoMirrored.Rounded.VolumeUp
                                } else {
                                    Icons.AutoMirrored.Rounded.VolumeOff
                                },
                                contentDescription = strings.selectVoice,
                                tint = c.inkPrimary
                            )
                        }
                    }
                }
            }

            // 2. Elevated Rounded Player Drawer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                    .background(c.surface)
                    .navigationBarsPadding()
                    .padding(top = 16.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = onPreviousStep,
                        enabled = uiState.currentStepIndex > 0,
                        shape = CircleShape,
                        color = c.cardElevated,
                        border = BorderStroke(1.dp, c.glassStroke),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("player_previous_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.SkipPrevious,
                                contentDescription = strings.prevBtn,
                                tint = if (uiState.currentStepIndex > 0) c.inkPrimary else c.inkSecondary.copy(alpha = 0.4f)
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onTogglePlayPause()
                        },
                        shape = RoundedCornerShape(50),
                        color = if (c.isDark) PureWhite else c.primary,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("player_pause_resume_button")
                    ) {
                        val playInk = if (c.isDark) ObsidianDeep else PureWhite
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (uiState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = playInk,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (uiState.isPlaying) strings.pauseBtn else strings.playBtn,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = playInk
                            )
                        }
                    }

                    Surface(
                        onClick = onNextStep,
                        shape = RoundedCornerShape(50),
                        color = if (c.isDark) SageGlow else c.rose,
                        border = BorderStroke(1.dp, c.glassStroke),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("player_next_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (isLastStep) strings.finishBtn else strings.nextBtn,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite
                            )
                            if (!isLastStep) {
                                Icon(
                                    imageVector = Icons.Rounded.SkipNext,
                                    contentDescription = null,
                                    tint = PureWhite,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                // Utility Chips Row: Breath Cue (Pranayama) | Replay Voice | Music | Bell | Change GIF | Voice Status
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (uiState.isAutoQueueActive) {
                        item {
                            PlayerGlassChip(
                                icon = Icons.Rounded.Loop,
                                label = when (lang) {
                                    AppLanguage.MARATHI -> if (uiState.userProgress.autoQueueLoopEnabled) "लूप सुरू" else "लूप बंद"
                                    AppLanguage.HINDI -> if (uiState.userProgress.autoQueueLoopEnabled) "लूप चालू" else "लूप बंद"
                                    AppLanguage.ENGLISH -> if (uiState.userProgress.autoQueueLoopEnabled) "Loop ON" else "Loop OFF"
                                },
                                highlighted = uiState.userProgress.autoQueueLoopEnabled,
                                onClick = onToggleQueueLoop,
                                testTag = "player_queue_loop_chip"
                            )
                        }
                        item {
                            PlayerGlassChip(
                                icon = Icons.AutoMirrored.Rounded.PlaylistPlay,
                                label = when (lang) {
                                    AppLanguage.MARATHI -> "टास्क क्रम"
                                    AppLanguage.HINDI -> "टास्क क्रम"
                                    AppLanguage.ENGLISH -> "Queue"
                                },
                                highlighted = false,
                                onClick = onOpenTaskQueue,
                                testTag = "player_queue_edit_chip"
                            )
                        }
                    }
                    if (step.hasBreathingGuide) {
                        item {
                            val breathCueLabel = when (lang) {
                                AppLanguage.MARATHI -> "श्वास साऊंड"
                                AppLanguage.HINDI -> "सांस साउंड"
                                AppLanguage.ENGLISH -> "Breath Cue"
                            }
                            PlayerGlassChip(
                                icon = Icons.Rounded.Air,
                                label = breathCueLabel,
                                highlighted = uiState.breathCueEnabled,
                                onClick = onToggleBreathCue,
                                testTag = "player_breath_cue_toggle"
                            )
                        }
                    }
                    item {
                        PlayerGlassChip(
                            icon = Icons.Rounded.Add,
                            label = when (lang) {
                                AppLanguage.MARATHI -> "+३० से."
                                AppLanguage.HINDI -> "+३० से."
                                AppLanguage.ENGLISH -> "+30s"
                            },
                            highlighted = false,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onExtendStep()
                            },
                            testTag = "player_extend_30s_button"
                        )
                    }
                    item {
                        PlayerGlassChip(
                            icon = Icons.Rounded.Tune,
                            label = when (lang) {
                                AppLanguage.MARATHI -> "सराव बदला"
                                AppLanguage.HINDI -> "बदलें"
                                AppLanguage.ENGLISH -> "Customize"
                            },
                            highlighted = false,
                            onClick = onOpenPracticeBuilder,
                            testTag = "player_customize_button"
                        )
                    }
                    item {
                        PlayerGlassChip(
                            icon = Icons.Rounded.SwapHoriz,
                            label = when (lang) {
                                AppLanguage.MARATHI -> "आसन बदला"
                                AppLanguage.HINDI -> "आसन बदलें"
                                AppLanguage.ENGLISH -> "Swap Pose"
                            },
                            highlighted = false,
                            onClick = onOpenSwapPose,
                            testTag = "player_swap_pose_button"
                        )
                    }
                    item {
                        PlayerGlassChip(
                            icon = Icons.Rounded.Block,
                            label = when (lang) {
                                AppLanguage.MARATHI -> "वगळा"
                                AppLanguage.HINDI -> "हटाएं"
                                AppLanguage.ENGLISH -> "Exclude"
                            },
                            highlighted = false,
                            onClick = onExcludeCurrentPose,
                            testTag = "player_exclude_pose_button"
                        )
                    }
                    item {
                        PlayerGlassChip(
                            icon = Icons.Rounded.RecordVoiceOver,
                            label = strings.replayVoiceBtn,
                            highlighted = false,
                            onClick = onRepeatVoice,
                            testTag = "player_repeat_voice_button"
                        )
                    }
                    item {
                        PlayerGlassChip(
                            icon = if (uiState.userProgress.musicEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                            label = strings.musicBtn,
                            highlighted = uiState.userProgress.musicEnabled,
                            onClick = onToggleMusic,
                            testTag = "player_music_toggle"
                        )
                    }
                    item {
                        PlayerGlassChip(
                            icon = Icons.Rounded.Info,
                            label = when (lang) {
                                AppLanguage.MARATHI -> "फायदे व टीप"
                                AppLanguage.HINDI -> "लाभ व टिप्स"
                                AppLanguage.ENGLISH -> "Pose Tips"
                            },
                            highlighted = false,
                            onClick = { showPoseInfoSheet = true },
                            testTag = "player_pose_info_button"
                        )
                    }
                    item {
                        PlayerGlassChip(
                            icon = Icons.Rounded.NotificationsActive,
                            label = when (lang) {
                                AppLanguage.MARATHI, AppLanguage.HINDI -> "घंटी"
                                AppLanguage.ENGLISH -> "Bell"
                            },
                            highlighted = false,
                            onClick = onPlayBell,
                            testTag = "player_bell_button"
                        )
                    }
                    item {
                        PlayerGlassChip(
                            icon = Icons.Rounded.Image,
                            label = strings.uploadGifBtn,
                            highlighted = false,
                            onClick = {
                                gifPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            testTag = "player_upload_gif_button"
                        )
                    }
                    item {
                        VoiceStatusGlassBadge(
                            voiceStatus = uiState.voiceStatus,
                            strings = strings
                        )
                    }
                }

                // Horizontal Category Tabs with crisp white active underline (matching reference right screen!)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    itemsIndexed(tabLabels) { idx, label ->
                        val active = idx == selectedTabIndex
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedTabIndex = idx }
                                .padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) c.inkPrimary else c.inkSecondary
                            )
                            Box(
                                modifier = Modifier
                                    .width(if (active) 36.dp else 0.dp)
                                    .height(2.5.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(if (active) c.primary else Color.Transparent)
                            )
                        }
                    }
                }

                // Horizontal Carousel of Vertical Rounded Pose Cards (matching reference "Morning Routine" / "Pasture Routine")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(carouselSteps) { _, (stepIdx, pose) ->
                        val isCurrent = selectedTabIndex == 0 && stepIdx == uiState.currentStepIndex
                        val isDone = selectedTabIndex == 0 && stepIdx < uiState.currentStepIndex
                        PoseCarouselVerticalCard(
                            step = pose,
                            customGifPath = uiState.userProgress.customGifPaths[pose.id],
                            gifImageLoader = gifImageLoader,
                            strings = strings,
                            language = lang,
                            isCurrent = isCurrent,
                            isDone = isDone,
                            onClick = {
                                if (selectedTabIndex == 0) {
                                    onJumpToStep(stepIdx)
                                } else {
                                    onJumpToRoutineStep(selectedTabRoutine.id, stepIdx)
                                }
                            },
                            testTag = "playlist_item_${stepIdx + 1}"
                        )
                    }
                }
            }
        }
    }

    if (uiState.showPoseSwapSheet) {
        val alternatives = remember(step.id, uiState.userProgress.healthConditions) {
            WellnessPlanGenerator.findSwapAlternatives(
                currentStep = step,
                conditions = uiState.userProgress.healthConditions
            )
        }
        PoseSwapBottomSheet(
            currentStep = step,
            alternatives = alternatives,
            language = lang,
            onSwap = onSwapCurrentPose,
            onDismiss = onDismissSwapPose
        )
    }

    if (showPoseInfoSheet) {
        PoseInfoBottomSheet(
            step = step,
            language = lang,
            strings = strings,
            activeConditionsCount = uiState.userProgress.healthConditions.size,
            onDismiss = { showPoseInfoSheet = false }
        )
    }

    if (showPhotoReference) {
        val refResId = poseDrawableRes(step.animationType)
        val isPreview = LocalInspectionMode.current
        AlertDialog(
            onDismissRequest = { showPhotoReference = false },
            containerColor = yogColors.card,
            titleContentColor = yogColors.inkPrimary,
            textContentColor = yogColors.inkSecondary,
            title = {
                Text(
                    text = step.displayTitle(lang),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(yogColors.cardElevated)
                    ) {
                        if (isPreview) {
                            Image(
                                painter = painterResource(refResId),
                                contentDescription = step.displayTitle(lang),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            AsyncImage(
                                model = refResId,
                                contentDescription = step.displayTitle(lang),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                    Text(
                        text = step.displaySubtitle(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = yogColors.inkSecondary
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showPhotoReference = false },
                    modifier = Modifier.testTag("photo_ref_close_btn")
                ) {
                    Text(
                        text = when (lang) {
                            AppLanguage.MARATHI -> "बंद करा"
                            AppLanguage.HINDI -> "बंद करें"
                            AppLanguage.ENGLISH -> "Close"
                        },
                        fontWeight = FontWeight.Bold,
                        color = yogColors.primary
                    )
                }
            }
        )
    }
}

@Composable
private fun PlayerGlassChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    highlighted: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val c = yogColors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (highlighted) c.primary.copy(alpha = if (c.isDark) 0.34f else 0.16f) else c.cardElevated,
        border = BorderStroke(1.dp, if (highlighted) c.primary else c.glassStroke),
        modifier = Modifier
            .height(48.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (highlighted) c.primary else c.inkAccentSoft,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = c.inkPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun VoiceStatusGlassBadge(
    voiceStatus: VoiceSupportStatus,
    strings: UiStrings
) {
    val c = yogColors
    val label = when (voiceStatus) {
        VoiceSupportStatus.AI_READY,
        VoiceSupportStatus.MARATHI_READY -> strings.voiceAiReady
        VoiceSupportStatus.AI_PREPARING -> strings.voiceAiPreparing
        VoiceSupportStatus.AI_SPEAKING -> strings.voiceAiSpeaking
        else -> strings.voiceAiFallback
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = c.cardElevated,
        border = BorderStroke(1.dp, c.glassStroke),
        modifier = Modifier.height(48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.GraphicEq,
                contentDescription = null,
                tint = c.peach,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = c.inkAccentSoft,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PoseCarouselVerticalCard(
    step: YogaStep,
    customGifPath: String?,
    gifImageLoader: coil.ImageLoader,
    strings: UiStrings,
    language: AppLanguage,
    isCurrent: Boolean,
    isDone: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val c = yogColors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(
            width = if (isCurrent) 2.5.dp else 1.dp,
            color = if (isCurrent) (if (c.isDark) PureWhite else c.primary) else c.glassStroke
        ),
        shadowElevation = if (isCurrent) 8.dp else 2.dp,
        modifier = Modifier
            .width(164.dp)
            .height(210.dp)
            .testTag(testTag)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AutoLoopYogaGifContainer(
                animationType = step.animationType,
                customGifPath = customGifPath,
                gifImageLoader = gifImageLoader,
                contentDescription = step.displayTitle(language),
                isPlaying = true,
                showBadge = !isDone,
                compactBadge = true,
                contentScale = ContentScale.Crop,
                language = language,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.10f),
                                Color.Transparent,
                                ObsidianDeep.copy(alpha = 0.88f)
                            )
                        )
                    )
            )

            // Top-left frosted white duration pill ("३ मि.")
            Surface(
                shape = RoundedCornerShape(50),
                color = PureWhite.copy(alpha = 0.90f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = strings.formatMinutes(step.durationSeconds, language),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = ObsidianDeep,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                )
            }

            if (isDone) {
                Surface(
                    shape = CircleShape,
                    color = SageGlow,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .size(26.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Bottom Title + Subtitle + circular white Play button
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = step.displayTitle(language),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = step.displaySubtitle(language),
                        style = MaterialTheme.typography.labelSmall,
                        color = SageSoft.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    shape = CircleShape,
                    color = PureWhite,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isCurrent) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = step.displayTitle(language),
                            tint = ObsidianDeep,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PoseSwapBottomSheet(
    currentStep: YogaStep,
    alternatives: List<YogaStep>,
    language: AppLanguage,
    onSwap: (YogaStep) -> Unit,
    onDismiss: () -> Unit
) {
    val c = yogColors
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = c.surface,
        contentColor = c.inkPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = when (language) {
                    AppLanguage.MARATHI -> "सुरक्षित पर्यायी आसन निवडा"
                    AppLanguage.HINDI -> "सुरक्षित विकल्प आसन चुनें"
                    AppLanguage.ENGLISH -> "Swap for a Safe Pose"
                },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = c.inkPrimary
            )
            Text(
                text = when (language) {
                    AppLanguage.MARATHI -> "सध्याचे आसन: ${currentStep.displayTitle(language)}"
                    AppLanguage.HINDI -> "वर्तमान आसन: ${currentStep.displayTitle(language)}"
                    AppLanguage.ENGLISH -> "Replacing: ${currentStep.displayTitle(language)}"
                },
                style = MaterialTheme.typography.bodySmall,
                color = c.inkSecondary
            )

            alternatives.forEach { option ->
                Surface(
                    onClick = { onSwap(option) },
                    shape = RoundedCornerShape(18.dp),
                    color = c.card,
                    border = BorderStroke(1.dp, c.glassStroke),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("swap_pose_option_${option.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val isPreviewOpt = androidx.compose.ui.platform.LocalInspectionMode.current
                        AsyncImage(
                            model = poseDrawableRes(option.animationType),
                            contentDescription = option.displayTitle(language),
                            placeholder = if (isPreviewOpt) painterResource(id = poseDrawableRes(option.animationType)) else null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = option.displayTitle(language),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = c.inkPrimary
                            )
                            Text(
                                text = option.displaySubtitle(language),
                                style = MaterialTheme.typography.labelSmall,
                                color = c.inkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = null,
                            tint = c.peach
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PoseInfoBottomSheet(
    step: YogaStep,
    language: AppLanguage,
    strings: UiStrings,
    activeConditionsCount: Int,
    onDismiss: () -> Unit
) {
    val c = yogColors
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = c.surface,
        contentColor = c.inkPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val isPreviewInfo = androidx.compose.ui.platform.LocalInspectionMode.current
                AsyncImage(
                    model = poseDrawableRes(step.animationType),
                    contentDescription = step.displayTitle(language),
                    placeholder = if (isPreviewInfo) painterResource(id = poseDrawableRes(step.animationType)) else null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = step.displayTitle(language),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = c.inkPrimary
                    )
                    Text(
                        text = "${step.displaySubtitle(language)} • ${strings.formatDuration(step.durationSeconds, language)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = c.peach
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = c.card,
                border = BorderStroke(1.dp, c.glassStroke),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = when (language) {
                            AppLanguage.MARATHI -> "कसे करावे (सूचना)"
                            AppLanguage.HINDI -> "कैसे करें (निर्देश)"
                            AppLanguage.ENGLISH -> "Guided Instructions"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = c.gold
                    )
                    Text(
                        text = step.displayVoice(language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.inkPrimary
                    )
                }
            }

            if (step.tips.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = c.card,
                    border = BorderStroke(1.dp, c.glassStroke),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = when (language) {
                                AppLanguage.MARATHI -> "महत्त्वाच्या टिप्स व काळजी"
                                AppLanguage.HINDI -> "महत्वपूर्ण टिप्स व सावधानी"
                                AppLanguage.ENGLISH -> "Form Tips & Safety"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = c.peach
                        )
                        step.tips.forEach { tip ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = c.peach,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(16.dp)
                                )
                                Text(
                                    text = tip,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.inkSecondary
                                )
                            }
                        }
                    }
                }
            }

            if (activeConditionsCount > 0) {
                Text(
                    text = when (language) {
                        AppLanguage.MARATHI -> "🛡️ तुमचा आरोग्य सुरक्षा फिल्टर सुरू आहे. अस्वस्थ वाटल्यास तात्काळ थांबा किंवा 'आसन बदला' वापरा."
                        AppLanguage.HINDI -> "🛡️ आपका स्वास्थ्य सुरक्षा फ़िल्टर सक्रिय है। असहज होने पर तुरंत रुकें या 'आसन बदलें' चुनें।"
                        AppLanguage.ENGLISH -> "🛡️ Your Health Safety Filter is active. Stop immediately if uncomfortable or tap Swap Pose."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = c.inkAccentSoft
                )
            }
        }
    }
}
