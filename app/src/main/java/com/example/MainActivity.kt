package com.example

import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.configureAppCheck
import com.example.data.AppLanguage
import com.example.ui.AppScreen
import com.example.ui.YogaViewModel
import com.example.ui.components.DeveloperInfoDialog
import com.example.ui.components.MeditationMusicSheet
import com.example.ui.components.PracticeBuilderSheet
import com.example.ui.components.TaskQueueSheet
import com.example.data.HomeTab
import com.example.ui.screens.CompletionScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PlansScreen
import com.example.ui.screens.PlayerScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SplashScreen
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.theme.YogSanjeevaniTheme
import com.example.ui.theme.resolveIsDarkTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Configure Firebase App Check with launch intent before any UI or ViewModel operations
        configureAppCheck(this, intent)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContent {
            val viewModel: YogaViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val isDark = resolveIsDarkTheme(uiState.userProgress.themeMode)
            val lifecycleOwner = LocalLifecycleOwner.current
            val context = LocalContext.current
            var backExitArmed by remember { mutableLongStateOf(0L) }
            val isExitArmed = backExitArmed > 0L

            LaunchedEffect(backExitArmed) {
                if (backExitArmed > 0L) {
                    kotlinx.coroutines.delay(2200L)
                    backExitArmed = 0L
                }
            }

            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_STOP) {
                        viewModel.pauseSessionIfActive()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            LaunchedEffect(isDark) {
                val style = if (isDark) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            // Global Back navigation guard: sheets -> Home -> double-back confirmation to exit
            val shouldInterceptBack = uiState.showDeveloperInfo ||
                uiState.showPracticeBuilder ||
                uiState.showMusicSheet ||
                uiState.showTaskQueueSheet ||
                uiState.showPoseSwapSheet ||
                uiState.currentScreen != AppScreen.HOME ||
                !isExitArmed

            BackHandler(enabled = shouldInterceptBack) {
                when {
                    uiState.showDeveloperInfo -> viewModel.dismissDeveloperInfo()
                    uiState.showTaskQueueSheet -> viewModel.dismissTaskQueueSheet()
                    uiState.showMusicSheet -> viewModel.dismissMusicSheet()
                    uiState.showPracticeBuilder -> viewModel.dismissPracticeBuilder()
                    uiState.showPoseSwapSheet -> viewModel.dismissPoseSwapSheet()
                    uiState.currentScreen == AppScreen.PLAYER ||
                        uiState.currentScreen == AppScreen.COMPLETED -> viewModel.returnHome()
                    uiState.currentScreen == AppScreen.PLANS ||
                        uiState.currentScreen == AppScreen.PROGRESS -> viewModel.selectHomeTab(HomeTab.HOME)
                    uiState.currentScreen == AppScreen.PROFILE -> viewModel.closeProfile()
                    uiState.currentScreen == AppScreen.SPLASH -> Unit
                    uiState.currentScreen == AppScreen.ONBOARDING ||
                        uiState.currentScreen == AppScreen.HOME -> {
                        backExitArmed = System.currentTimeMillis()
                        val msg = when (uiState.language) {
                            AppLanguage.MARATHI -> "बाहेर पडण्यासाठी पुन्हा मागे दाबा"
                            AppLanguage.HINDI -> "बाहर निकलने के लिए फिर से बैक दबाएं"
                            AppLanguage.ENGLISH -> "Press back again to exit"
                        }
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                }
            }

            YogSanjeevaniTheme(darkTheme = isDark) {

                // Calm push transition: incoming screen fades/rises in with
                // FastOutSlowIn while the outgoing one fades faster. No size
                // animation (clip=false) so differently-sized screens do not
                // squash/stretch during the transition.
                AnimatedContent(
                    targetState = uiState.currentScreen,
                    transitionSpec = {
                        (fadeIn(animationSpec = tween(340, easing = FastOutSlowInEasing)) +
                            slideInVertically(
                                animationSpec = tween(340, easing = FastOutSlowInEasing)
                            ) { it / 14 }) togetherWith
                            (fadeOut(animationSpec = tween(200, easing = FastOutSlowInEasing)) +
                                slideOutVertically(
                                    animationSpec = tween(200, easing = FastOutSlowInEasing)
                                ) { -it / 20 }) using SizeTransform(clip = false)
                    },
                    label = "screen_transition"
                ) { screen ->
                    when (screen) {
                        AppScreen.SPLASH -> {
                            SplashScreen(
                                strings = uiState.strings,
                                onFinished = viewModel::onSplashFinished
                            )
                        }
                        AppScreen.ONBOARDING -> {
                            OnboardingScreen(
                                initialName = uiState.userProgress.userName,
                                initialAge = uiState.userProgress.userAge,
                                initialGoal = uiState.userProgress.userGoal,
                                initialHealthConditions = uiState.userProgress.healthConditions,
                                initialLanguage = uiState.language,
                                onLanguageSelected = viewModel::setLanguageImmediate,
                                onComplete = viewModel::completeOnboarding
                            )
                        }
                        AppScreen.PROFILE -> {
                            ProfileScreen(
                                uiState = uiState,
                                onSave = { name, lang, gender, remEnabled, remHour, remMin, age, goal, conditions ->
                                    viewModel.saveProfile(
                                        userName = name,
                                        language = lang,
                                        voiceGender = gender,
                                        reminderEnabled = remEnabled,
                                        reminderHour = remHour,
                                        reminderMinute = remMin,
                                        userAge = age,
                                        userGoal = goal,
                                        healthConditions = conditions
                                    )
                                },
                                onBack = viewModel::closeProfile,
                                onSelectTab = viewModel::selectHomeTab,
                                onUploadAvatar = viewModel::saveUserAvatar,
                                onRemoveAvatar = viewModel::removeUserAvatar,
                                onLanguageSelected = viewModel::setLanguageImmediate,
                                onVoiceGenderSelected = viewModel::setVoiceGenderImmediate,
                                onPreviewVoice = viewModel::previewVoice,
                                onInstallOfflineVoices = viewModel::openInstallOfflineVoiceData,
                                onRetrySherpaInstall = viewModel::retrySherpaVoiceInstall,
                                onSwitchTtsEngine = viewModel::switchTtsEngine,
                                onThemeModeSelected = viewModel::setThemeMode,
                                onTestReminder = viewModel::testReminder,
                                onClearBanner = viewModel::clearProfileBannerMessage
                            )
                        }
                        AppScreen.HOME -> {
                            HomeScreen(
                                uiState = uiState,
                                onSelectRoutine = viewModel::selectRoutine,
                                onStartRoutine = viewModel::startRoutine,
                                onStartPersonalizedCourse = viewModel::startPersonalizedCourse,
                                onStartQuickBreath = viewModel::startQuickCalmBreath,
                                onStartAutoQueue = { viewModel.startAutoQueue() },
                                onOpenTaskQueue = viewModel::openTaskQueueSheet,
                                onSelectTab = viewModel::selectHomeTab,
                                onOpenPlans = { viewModel.selectHomeTab(HomeTab.PLANS) },
                                onNextSubhashit = viewModel::nextSubhashit,
                                onToggleVoice = viewModel::toggleVoiceEnabled,
                                onToggleBell = viewModel::toggleBellEnabled,
                                onToggleMusic = viewModel::openMusicSheet,
                                onToggleTheme = { viewModel.toggleLightDarkTheme(isDark) },
                                onOpenProfile = viewModel::openProfile,
                                onOpenDeveloperInfo = viewModel::openDeveloperInfo
                            )
                        }
                        AppScreen.PLANS -> {
                            PlansScreen(
                                uiState = uiState,
                                onSelectTab = viewModel::selectHomeTab,
                                onStartPlanDay = viewModel::startPlanDay,
                                onTogglePlanDay = viewModel::togglePlanDay,
                                onStartRoutine = viewModel::startRoutine,
                                onOpenPracticeBuilder = viewModel::openPracticeBuilder,
                                onStartCustomPractice = { viewModel.startCustomPractice() },
                                onStartAutoQueue = { viewModel.startAutoQueue() },
                                onOpenTaskQueue = viewModel::openTaskQueueSheet,
                                onEditHealthProfile = viewModel::openProfile
                            )
                        }
                        AppScreen.PROGRESS -> {
                            ProgressScreen(
                                uiState = uiState,
                                onSelectTab = viewModel::selectHomeTab,
                                onSaveBodyMetrics = viewModel::saveBodyMetrics,
                                onAdjustWater = viewModel::adjustWaterIntake,
                                onOpenProfile = viewModel::openProfile
                            )
                        }
                        AppScreen.PLAYER -> {
                            PlayerScreen(
                                uiState = uiState,
                                onBackHome = viewModel::returnHome,
                                onTogglePlayPause = viewModel::togglePlayPause,
                                onNextStep = viewModel::goToNextStep,
                                onPreviousStep = viewModel::goToPreviousStep,
                                onJumpToStep = viewModel::jumpToStep,
                                onJumpToRoutineStep = viewModel::jumpToRoutineStep,
                                onSeekElapsed = viewModel::seekToElapsedSeconds,
                                onToggleSpeed = viewModel::togglePlaybackSpeed,
                                onRepeatVoice = viewModel::repeatCurrentVoice,
                                onSpeakCue = viewModel::speakCustomCue,
                                onToggleVoice = viewModel::toggleVoiceEnabled,
                                onToggleBreathCue = viewModel::toggleBreathCueSound,
                                onToggleMusic = viewModel::openMusicSheet,
                                onPlayBell = viewModel::playGentleBell,
                                onExtendStep = { viewModel.extendCurrentStep(30) },
                                onExcludeCurrentPose = viewModel::excludeAndSkipCurrentStep,
                                onOpenSwapPose = viewModel::openPoseSwapSheet,
                                onDismissSwapPose = viewModel::dismissPoseSwapSheet,
                                onSwapCurrentPose = viewModel::swapCurrentPose,
                                onSkipRest = viewModel::skipRestCountdown,
                                onToggleQueueLoop = viewModel::toggleAutoQueueLoopInPlayer,
                                onOpenTaskQueue = viewModel::openTaskQueueSheet,
                                onOpenPracticeBuilder = viewModel::openPracticeBuilder,
                                onPickCustomGif = viewModel::saveCustomGif,
                                onResetCustomGif = viewModel::resetCustomGif,
                                onOpenDeveloperInfo = viewModel::openDeveloperInfo,
                                onClearBannerMessage = viewModel::clearBannerMessage
                            )
                        }
                        AppScreen.COMPLETED -> {
                            CompletionScreen(
                                uiState = uiState,
                                onBackHome = viewModel::returnHome,
                                onPracticeAgain = {
                                    viewModel.startRoutine(uiState.activeRoutine.id)
                                }
                            )
                        }
                    }
                }

                if (uiState.showDeveloperInfo) {
                    DeveloperInfoDialog(
                        strings = uiState.strings,
                        onDismiss = viewModel::dismissDeveloperInfo
                    )
                }

                if (uiState.showPracticeBuilder) {
                    PracticeBuilderSheet(
                        config = uiState.practiceConfig,
                        language = uiState.language,
                        strings = uiState.strings,
                        onConfigChange = viewModel::updatePracticeConfig,
                        onStartPractice = viewModel::startCustomPractice,
                        onDismiss = viewModel::dismissPracticeBuilder
                    )
                }

                if (uiState.showMusicSheet) {
                    MeditationMusicSheet(
                        musicEnabled = uiState.userProgress.musicEnabled,
                        selectedTrack = uiState.userProgress.musicTrack,
                        volume = uiState.userProgress.musicVolume,
                        language = uiState.language,
                        strings = uiState.strings,
                        onToggleMusic = viewModel::setMusicEnabled,
                        onSelectTrack = viewModel::selectMusicTrack,
                        onVolumeChange = viewModel::setMusicVolume,
                        onDismiss = viewModel::dismissMusicSheet
                    )
                }

                if (uiState.showTaskQueueSheet) {
                    TaskQueueSheet(
                        queueIds = uiState.userProgress.autoQueueRoutineIds,
                        loopEnabled = uiState.userProgress.autoQueueLoopEnabled,
                        restSeconds = uiState.userProgress.autoQueueRestSeconds,
                        language = uiState.language,
                        strings = uiState.strings,
                        onAddRoutine = viewModel::addRoutineToQueue,
                        onRemoveIndex = viewModel::removeRoutineFromQueue,
                        onMoveUp = viewModel::moveQueueItemUp,
                        onMoveDown = viewModel::moveQueueItemDown,
                        onApplyPreset = viewModel::applyQueuePreset,
                        onToggleLoop = viewModel::setAutoQueueLoop,
                        onSelectRestSeconds = viewModel::setAutoQueueRestSeconds,
                        onStartQueue = { viewModel.startAutoQueue() },
                        onDismiss = viewModel::dismissTaskQueueSheet
                    )
                }
            }
        }
    }
}
