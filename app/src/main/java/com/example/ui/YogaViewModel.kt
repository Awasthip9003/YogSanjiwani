package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.MarathiVoiceGuide
import com.example.audio.OfflineVoiceEvent
import com.example.audio.MeditationMusicPlayer
import com.example.audio.PranayamaSoundCuePlayer
import com.example.audio.SherpaEngineState
import com.example.audio.SherpaOfflineTtsEngine
import com.example.audio.TempleBellPlayer
import com.example.audio.VoiceDiagnostics
import com.example.audio.VoiceEngineRouter
import com.example.audio.YogaAudioFocusHelper
import com.example.data.AppLanguage
import com.example.data.AppThemeMode
import com.example.data.AutoQueuePresets
import com.example.data.InstructionLevel
import com.example.data.MarathiSubhashit
import com.example.data.MeditationMusicTrack
import com.example.data.PoseVisualSteps
import com.example.data.PracticeBuilderConfig
import com.example.data.PracticeSequenceGenerator
import com.example.data.PreferencesRepository
import com.example.data.RoutineCategory
import com.example.data.UiStrings
import com.example.data.UserProgress
import com.example.data.VoiceGender
import com.example.data.HealthCondition
import com.example.data.HomeTab
import com.example.data.VoiceSupportStatus
import com.example.data.WellnessPlanGenerator
import com.example.data.YogaGoal
import com.example.data.LocalizedText
import com.example.data.YogaRoutine
import com.example.data.YogaRoutinesRepository
import com.example.data.YogaStep
import com.example.reminder.YogaReminderScheduler
import com.example.reminder.showReminderNotification
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppScreen {
    SPLASH,
    ONBOARDING,
    PROFILE,
    HOME,
    PLANS,
    PROGRESS,
    PLAYER,
    COMPLETED
}

data class BreathingPhase(
    val label: String,
    val hintSeconds: String,
    val secondsRemainingInPhase: Int,
    val targetScale: Float,
    val phaseIndex: Int // 0 = Inhale (4s), 1 = Hold (2s), 2 = Exhale (4s)
)

data class YogaUiState(
    val currentScreen: AppScreen = AppScreen.SPLASH,
    val selectedRoutineId: String = YogaRoutinesRepository.allRoutines.first().id,
    val activeRoutine: YogaRoutine = YogaRoutinesRepository.allRoutines.first(),
    val currentStepIndex: Int = 0,
    val remainingSecondsInStep: Int = YogaRoutinesRepository.allRoutines.first().steps.first().durationSeconds,
    val isPlaying: Boolean = false,
    val playbackSpeed: Float = 1.0f, // 1.0f or 0.85f
    val breathingElapsedTick: Int = 0,
    val subhashitIndex: Int = 0,
    val userProgress: UserProgress = UserProgress(),
    val progressLoaded: Boolean = false,
    val voiceStatus: VoiceSupportStatus = VoiceSupportStatus.MARATHI_READY,
    val voiceDiagnostics: VoiceDiagnostics = VoiceDiagnostics(),
    val sherpaState: SherpaEngineState = SherpaEngineState(),
    val statusBannerMessage: String? = null,
    val profileBannerMessage: String? = null,
    val showDeveloperInfo: Boolean = false,
    val lastCompletedRoutineTitle: String = "",
    val lastCompletedMinutes: Int = 20,
    val lastCompletedCalories: Int = 0,
    val lastCompletedPlanDay: Int? = null,
    val liveVoiceCueText: String? = null,
    val breathCueEnabled: Boolean = true,
    val practiceConfig: PracticeBuilderConfig = PracticeBuilderConfig(),
    val showPracticeBuilder: Boolean = false,
    val showMusicSheet: Boolean = false,
    val showPoseSwapSheet: Boolean = false,
    val activePlanDay: Int? = null,
    val restSecondsRemaining: Int = 0,
    val sessionCaloriesBurned: Float = 0f,
    val isAutoQueueActive: Boolean = false,
    val activeQueueIds: List<String> = emptyList(),
    val activeQueueIndex: Int = 0,
    val isQueueTransitionRest: Boolean = false,
    val nextQueueRoutineTitle: String = "",
    val showTaskQueueSheet: Boolean = false
) {
    val language: AppLanguage
        get() = userProgress.selectedLanguage

    val strings: UiStrings
        get() = UiStrings.forLanguage(userProgress.selectedLanguage)

    val currentStep: YogaStep
        get() = activeRoutine.steps.getOrElse(currentStepIndex) { activeRoutine.steps.first() }

    val currentSubhashit: MarathiSubhashit
        get() = YogaRoutinesRepository.subhashits[subhashitIndex % YogaRoutinesRepository.subhashits.size]

    val currentGreeting: String
        get() = strings.greeting(userProgress.userName)

    val currentBreathingPhase: BreathingPhase
        get() {
            val cycleTick = breathingElapsedTick % 10 // 4s inhale + 2s hold + 4s exhale
            val s = strings
            val lang = language
            return when (cycleTick) {
                in 0..3 -> BreathingPhase(
                    label = s.breatheIn,
                    hintSeconds = "${s.formatDigits(4, lang)} ${s.secondsWord}",
                    secondsRemainingInPhase = 4 - cycleTick,
                    targetScale = 1.0f,
                    phaseIndex = 0
                )
                in 4..5 -> BreathingPhase(
                    label = s.breatheHold,
                    hintSeconds = "${s.formatDigits(2, lang)} ${s.secondsWord}",
                    secondsRemainingInPhase = 6 - cycleTick,
                    targetScale = 1.0f,
                    phaseIndex = 1
                )
                else -> BreathingPhase(
                    label = s.breatheOut,
                    hintSeconds = "${s.formatDigits(4, lang)} ${s.secondsWord}",
                    secondsRemainingInPhase = 10 - cycleTick,
                    targetScale = 0.56f,
                    phaseIndex = 2
                )
            }
        }
}

class YogaViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val preferencesRepository = PreferencesRepository(appContext)
    private val voiceGuide = MarathiVoiceGuide(appContext)
    private val sherpaEngine = SherpaOfflineTtsEngine(appContext)
    private val bellPlayer = TempleBellPlayer()
    private val meditationMusicPlayer = MeditationMusicPlayer(appContext)
    private val pranayamaSoundCuePlayer = PranayamaSoundCuePlayer()
    private val audioFocusHelper = YogaAudioFocusHelper(
        context = appContext,
        onFocusLost = {
            viewModelScope.launch { pauseSessionIfActive() }
        },
        onDuckChanged = { shouldDuck ->
            meditationMusicPlayer.setDucked(shouldDuck || isVoiceBusy)
        }
    )

    private val _uiState = MutableStateFlow(YogaUiState())
    val uiState: StateFlow<YogaUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var isVoiceBusy: Boolean = false
    private val voiceGenerationId = AtomicLong(0L)
    private var lastVoiceStartedAtMs: Long = 0L
    private var lastVoiceFinishedAtElapsed: Int = 0
    private var lastCueKey: String = ""
    private var lastSpokenSubStepKey: String = ""
    private var cueCycleIndex: Int = 0
    private var lastBreathPhasePlayed: Int = -1
    private var hasSyncedInitialConfig: Boolean = false
    private var hasTriggeredSherpaBootstrap: Boolean = false

    init {
        viewModelScope.launch {
            sherpaEngine.state.collect { sState ->
                _uiState.update { it.copy(sherpaState = sState) }
            }
        }
        viewModelScope.launch {
            voiceGuide.diagnostics.collect { diag ->
                _uiState.update { it.copy(voiceDiagnostics = diag) }
            }
        }
        viewModelScope.launch {
            voiceGuide.status.collect { st ->
                _uiState.update { state ->
                    if (state.voiceStatus == VoiceSupportStatus.AI_SPEAKING) state else state.copy(voiceStatus = st)
                }
            }
        }
        viewModelScope.launch {
            preferencesRepository.userProgressFlow.collect { progress ->
                try {
                    meditationMusicPlayer.setTrack(progress.musicTrack)
                    meditationMusicPlayer.setVolume(progress.musicVolume)
                    voiceGuide.inspectVoiceSelection(progress.selectedLanguage, progress.voiceGender)
                    if (!hasTriggeredSherpaBootstrap) {
                        hasTriggeredSherpaBootstrap = true
                        // Hidden one-time silent install of Sherpa-ONNX Priyamvada (Female) & Rohan (Male)
                        // Delayed after launch so cold startup & Splash stay instant and crash-free.
                        // English users never need the hi_IN neural packs (~120 MB), so skip them.
                        if (VoiceEngineRouter.useNeuralOfflineTts(progress.selectedLanguage)) {
                            sherpaEngine.ensureVoiceInstalled(
                                priorityGender = progress.voiceGender,
                                preloadOther = true,
                                initialDelayMs = 6000L
                            )
                        }
                    }
                } catch (_: Throwable) {
                    // Never allow optional voice/audio initialization errors to terminate launch
                }
                _uiState.update { state ->
                    val nextConfig = if (!hasSyncedInitialConfig && progress.onboardingCompleted) {
                        hasSyncedInitialConfig = true
                        PracticeSequenceGenerator.recommendConfigForUser(progress.userAge, progress.userGoal)
                    } else {
                        state.practiceConfig
                    }
                    state.copy(
                        userProgress = progress,
                        progressLoaded = true,
                        practiceConfig = nextConfig
                    )
                }
            }
        }
        // Subtle rotating subhashit every 9 seconds while on Home screen
        viewModelScope.launch {
            while (true) {
                delay(9000)
                if (_uiState.value.currentScreen == AppScreen.HOME) {
                    _uiState.update {
                        it.copy(
                            subhashitIndex = (it.subhashitIndex + 1) % YogaRoutinesRepository.subhashits.size
                        )
                    }
                }
            }
        }
    }

    fun onSplashFinished() {
        val state = _uiState.value
        val nextScreen = if (!state.userProgress.onboardingCompleted) {
            AppScreen.ONBOARDING
        } else {
            AppScreen.HOME
        }
        _uiState.update { it.copy(currentScreen = nextScreen) }
    }

    fun selectHomeTab(tab: HomeTab) {
        when (tab) {
            HomeTab.HOME -> {
                timerJob?.cancel()
                timerJob = null
                stopAllVoice()
                pranayamaSoundCuePlayer.stop()
                meditationMusicPlayer.pause()
                _uiState.update { it.copy(currentScreen = AppScreen.HOME, isPlaying = false) }
            }
            HomeTab.PLANS -> {
                timerJob?.cancel()
                timerJob = null
                stopAllVoice()
                pranayamaSoundCuePlayer.stop()
                meditationMusicPlayer.pause()
                _uiState.update { it.copy(currentScreen = AppScreen.PLANS, isPlaying = false) }
            }
            HomeTab.PROGRESS -> {
                timerJob?.cancel()
                timerJob = null
                stopAllVoice()
                pranayamaSoundCuePlayer.stop()
                meditationMusicPlayer.pause()
                _uiState.update { it.copy(currentScreen = AppScreen.PROGRESS, isPlaying = false) }
            }
            HomeTab.PROFILE -> openProfile()
        }
    }

    fun togglePlanDay(dayNumber: Int) {
        viewModelScope.launch {
            preferencesRepository.togglePlanDay(dayNumber)
        }
    }

    fun saveBodyMetrics(heightCm: Int, weightKg: Float, targetWeightKg: Float) {
        viewModelScope.launch {
            preferencesRepository.saveBodyMetrics(heightCm, weightKg, targetWeightKg)
        }
    }

    fun adjustWaterIntake(delta: Int) {
        viewModelScope.launch {
            preferencesRepository.adjustWaterIntake(delta)
        }
    }

    fun startQuickCalmBreath() {
        val lang = _uiState.value.language
        val daily = YogaRoutinesRepository.findRoutineById("daily_20")
        val anulom = daily.steps.firstOrNull { it.id == "asana_5_anulom_vilom" } ?: daily.steps.first()
        val quickStep = anulom.copy(
            id = "quick_calm_breath_2m",
            stepNumber = 1,
            durationSeconds = 120,
            hasBreathingGuide = true
        )
        val quickRoutine = YogaRoutine(
            id = "quick_calm_breath_2m",
            category = RoutineCategory.DIABETES_BP,
            title = "२ मिनिटे शांत श्वास",
            shortTitle = "शांत श्वास",
            audienceTag = "ताणमुक्ती • २ मिनिटे",
            description = "त्वरित शांततेसाठी सौम्य अनुलोम-विलोम श्वास सराव.",
            totalDurationSeconds = 120,
            steps = listOf(quickStep),
            localizedTitle = LocalizedText(
                mr = "२ मिनिटे शांत श्वास",
                hi = "२ मिनट शांत श्वास",
                en = "2-Min Calm Breath"
            ),
            localizedShortTitle = LocalizedText(
                mr = "शांत श्वास",
                hi = "शांत श्वास",
                en = "Calm Breath"
            ),
            localizedAudience = LocalizedText(
                mr = "ताणमुक्ती • २ मिनिटे",
                hi = "तनाव मुक्ति • २ मिनट",
                en = "Stress Relief • 2 Min"
            ),
            localizedDescription = LocalizedText(
                mr = "त्वरित मनःशांतीसाठी संथ अनुलोम-विलोम श्वास.",
                hi = "तुरंत शांति के लिए धीमा अनुलोम-विलोम श्वास।",
                en = "Slow guided alternate-nostril breathing for instant calm."
            )
        )
        lastCueKey = ""
        cueCycleIndex = 0
        lastVoiceFinishedAtElapsed = 0
        lastBreathPhasePlayed = -1
        pranayamaSoundCuePlayer.stop()
        audioFocusHelper.requestFocus()
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.PLAYER,
                selectedRoutineId = quickRoutine.id,
                activeRoutine = quickRoutine,
                activePlanDay = null,
                restSecondsRemaining = 0,
                sessionCaloriesBurned = 0f,
                isAutoQueueActive = false,
                activeQueueIds = emptyList(),
                activeQueueIndex = 0,
                isQueueTransitionRest = false,
                nextQueueRoutineTitle = "",
                currentStepIndex = 0,
                remainingSecondsInStep = quickStep.durationSeconds,
                breathingElapsedTick = 0,
                isPlaying = true,
                statusBannerMessage = null,
                liveVoiceCueText = quickStep.displayVoice(lang)
            )
        }
        announceStep(quickStep, playBell = true)
        if (_uiState.value.userProgress.musicEnabled) {
            meditationMusicPlayer.start()
        }
        startTimerLoop()
    }

    fun startPlanDay(dayNumber: Int) {
        val state = _uiState.value
        val progress = state.userProgress
        val lang = state.language
        val routine = WellnessPlanGenerator.buildRoutineForPlanDay(
            dayNumber = dayNumber,
            userName = progress.userName,
            age = progress.userAge,
            goal = progress.userGoal,
            conditions = progress.healthConditions,
            language = lang
        )
        val recommendedConfig = PracticeSequenceGenerator.recommendConfigForUser(
            age = progress.userAge,
            goal = progress.userGoal
        )
        val firstStep = routine.steps.first()
        lastCueKey = ""
        cueCycleIndex = 0
        lastVoiceFinishedAtElapsed = 0
        lastBreathPhasePlayed = -1
        pranayamaSoundCuePlayer.stop()
        audioFocusHelper.requestFocus()
        _uiState.update {
            it.copy(
                practiceConfig = recommendedConfig,
                currentScreen = AppScreen.PLAYER,
                selectedRoutineId = routine.id,
                activeRoutine = routine,
                activePlanDay = dayNumber,
                restSecondsRemaining = 0,
                sessionCaloriesBurned = 0f,
                isAutoQueueActive = false,
                activeQueueIds = emptyList(),
                activeQueueIndex = 0,
                isQueueTransitionRest = false,
                nextQueueRoutineTitle = "",
                currentStepIndex = 0,
                remainingSecondsInStep = firstStep.durationSeconds,
                playbackSpeed = recommendedConfig.pace.speed,
                breathingElapsedTick = 0,
                isPlaying = true,
                statusBannerMessage = null,
                liveVoiceCueText = firstStep.displayVoice(lang)
            )
        }
        announceStep(firstStep, playBell = true)
        if (progress.musicEnabled) {
            meditationMusicPlayer.start()
        }
        startTimerLoop()
    }

    fun completeOnboarding(
        userName: String,
        age: Int,
        goal: YogaGoal,
        language: AppLanguage,
        healthConditions: Set<HealthCondition> = emptySet()
    ) {
        val safeAge = age.coerceIn(10, 100)
        val recommendedConfig = PracticeSequenceGenerator.recommendConfigForUser(safeAge, goal)
        hasSyncedInitialConfig = true
        viewModelScope.launch {
            preferencesRepository.saveOnboardingProfile(
                userName = userName,
                userAge = safeAge,
                userGoal = goal,
                language = language,
                healthConditions = healthConditions
            )
            _uiState.update {
                it.copy(
                    currentScreen = AppScreen.HOME,
                    practiceConfig = recommendedConfig,
                    statusBannerMessage = when (language) {
                        AppLanguage.MARATHI -> "तुमचा ${goal.titleMr} कोर्स तयार आहे!"
                        AppLanguage.HINDI -> "आपका ${goal.titleHi} कोर्स तैयार है!"
                        AppLanguage.ENGLISH -> "Your ${goal.titleEn} plan is ready!"
                    }
                )
            }
        }
    }

    fun startPersonalizedCourse() {
        startPlanDay(_uiState.value.userProgress.nextPlanDay)
    }

    fun openProfile() {
        timerJob?.cancel()
        timerJob = null
        stopAllVoice()
        pranayamaSoundCuePlayer.stop()
        meditationMusicPlayer.pause()
        voiceGuide.inspectVoiceSelection(
            _uiState.value.language,
            _uiState.value.userProgress.voiceGender
        )
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.PROFILE,
                isPlaying = false,
                profileBannerMessage = null
            )
        }
    }

    fun closeProfile() {
        _uiState.update { it.copy(currentScreen = AppScreen.HOME, profileBannerMessage = null) }
    }

    fun saveProfile(
        userName: String,
        language: AppLanguage,
        voiceGender: VoiceGender,
        reminderEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int,
        userAge: Int? = null,
        userGoal: YogaGoal? = null,
        healthConditions: Set<HealthCondition>? = null
    ) {
        viewModelScope.launch {
            preferencesRepository.saveProfile(
                userName = userName,
                language = language,
                voiceGender = voiceGender,
                reminderEnabled = reminderEnabled,
                reminderHour = reminderHour,
                reminderMinute = reminderMinute,
                markOnboardingDone = true,
                userAge = userAge,
                userGoal = userGoal,
                healthConditions = healthConditions
            )
            if (reminderEnabled) {
                YogaReminderScheduler.scheduleDailyReminder(
                    context = appContext,
                    hour = reminderHour,
                    minute = reminderMinute,
                    userName = userName.trim(),
                    language = language
                )
            } else {
                YogaReminderScheduler.cancelDailyReminder(appContext)
            }
            val updatedConfig = if (userAge != null || userGoal != null) {
                PracticeSequenceGenerator.recommendConfigForUser(
                    age = userAge ?: _uiState.value.userProgress.userAge,
                    goal = userGoal ?: _uiState.value.userProgress.userGoal
                )
            } else {
                _uiState.value.practiceConfig
            }
            _uiState.update {
                it.copy(
                    currentScreen = AppScreen.HOME,
                    practiceConfig = updatedConfig,
                    profileBannerMessage = null
                )
            }
        }
    }

    fun setLanguageImmediate(language: AppLanguage) {
        voiceGuide.inspectVoiceSelection(language, _uiState.value.userProgress.voiceGender)
        // Switching to Marathi/Hindi mid-session should start the neural pack
        // download without waiting for the next cold start.
        if (VoiceEngineRouter.useNeuralOfflineTts(language)) {
            sherpaEngine.ensureVoiceInstalled(
                _uiState.value.userProgress.voiceGender,
                preloadOther = true
            )
        }
        viewModelScope.launch {
            preferencesRepository.setLanguage(language)
        }
    }

    fun setVoiceGenderImmediate(gender: VoiceGender) {
        val lang = _uiState.value.language
        voiceGuide.inspectVoiceSelection(lang, gender)
        viewModelScope.launch {
            preferencesRepository.setVoiceGender(gender)
        }
        // Play immediate short preview: neural offline voice for mr/hi,
        // Android en-IN voice for English, with automatic fallback on error.
        stopAllVoice()
        val gen = voiceGenerationId.get()
        val playedBySherpa = if (VoiceEngineRouter.useNeuralOfflineTts(lang)) {
            sherpaEngine.ensureVoiceInstalled(gender, preloadOther = true)
            sherpaEngine.speakSample(lang, gender) { event ->
                handleVoiceEvent(
                    event = event,
                    generation = gen,
                    fallback = {
                        if (gen == voiceGenerationId.get()) {
                            voiceGuide.speakSample(lang, gender)
                        }
                    }
                )
            }
        } else {
            false
        }
        if (!playedBySherpa) {
            voiceGuide.speakSample(lang, gender)
        }
    }

    fun previewVoice(language: AppLanguage, voiceGender: VoiceGender) {
        voiceGuide.inspectVoiceSelection(language, voiceGender)
        stopAllVoice()
        val gen = voiceGenerationId.get()
        val playedBySherpa = if (VoiceEngineRouter.useNeuralOfflineTts(language)) {
            sherpaEngine.ensureVoiceInstalled(voiceGender, preloadOther = true)
            sherpaEngine.speakSample(language, voiceGender) { event ->
            if (event == OfflineVoiceEvent.Error) {
                viewModelScope.launch {
                    if (gen == voiceGenerationId.get()) {
                        voiceGuide.speakSample(language, voiceGender)
                    }
                }
            } else {
                handleVoiceEvent(event, generation = gen, fallback = null)
            }
            }
        } else {
            false
        }
        if (!playedBySherpa) {
            voiceGuide.speakSample(language, voiceGender) { event ->
                if (event == OfflineVoiceEvent.Error) {
                    _uiState.update {
                        it.copy(
                            profileBannerMessage = when (language) {
                                AppLanguage.MARATHI -> "आवाज सुरू करता आला नाही. खालील बटणावरून AI आवाज डाउनलोड करा."
                                AppLanguage.HINDI -> "आवाज़ शुरू नहीं हो सकी। नीचे के बटन से AI आवाज़ डाउनलोड करें।"
                                AppLanguage.ENGLISH -> "Could not play voice. Please retry downloading the offline AI voice."
                            }
                        )
                    }
                }
            }
        }
    }

    fun retrySherpaVoiceInstall(gender: VoiceGender) {
        sherpaEngine.ensureVoiceInstalled(gender, preloadOther = true)
    }

    fun switchTtsEngine(enginePackage: String) {
        voiceGuide.switchEngine(enginePackage)
        val lang = _uiState.value.language
        _uiState.update {
            it.copy(
                profileBannerMessage = when (lang) {
                    AppLanguage.MARATHI -> "व्हॉइस इंजिन बदलले आहे. 'आवाज ऐका' दाबून तपासा."
                    AppLanguage.HINDI -> "वॉइस इंजन बदला गया। 'आवाज़ सुनें' दबाकर जांचें।"
                    AppLanguage.ENGLISH -> "Voice engine updated. Tap Preview Voice to test."
                }
            )
        }
    }

    fun openInstallOfflineVoiceData() {
        val opened = voiceGuide.openInstallVoiceData(appContext)
        if (!opened) {
            voiceGuide.openTtsSettings(appContext)
        }
    }

    fun saveUserAvatar(uri: Uri) {
        viewModelScope.launch {
            val savedPath = preferencesRepository.saveUserAvatar(uri)
            val s = _uiState.value.strings
            if (savedPath == null) {
                _uiState.update {
                    it.copy(
                        profileBannerMessage = when (_uiState.value.language) {
                            AppLanguage.MARATHI -> "फोटो जतन करता आला नाही. कृपया दुसरा फोटो निवडा."
                            AppLanguage.HINDI -> "फोटो सहेजा नहीं जा सका। कृपया दूसरा फोटो चुनें।"
                            AppLanguage.ENGLISH -> "Could not save photo. Please choose another image."
                        }
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        profileBannerMessage = when (_uiState.value.language) {
                            AppLanguage.MARATHI -> "प्रोफाइल फोटो जतन झाला!"
                            AppLanguage.HINDI -> "प्रोफाइल फोटो सहेज लिया गया!"
                            AppLanguage.ENGLISH -> "Profile photo saved!"
                        }
                    )
                }
            }
        }
    }

    fun removeUserAvatar() {
        viewModelScope.launch {
            preferencesRepository.removeUserAvatar()
            _uiState.update {
                it.copy(
                    profileBannerMessage = when (_uiState.value.language) {
                        AppLanguage.MARATHI -> "प्रोफाइल फोटो काढला."
                        AppLanguage.HINDI -> "प्रोफाइल फोटो हटाया गया।"
                        AppLanguage.ENGLISH -> "Profile photo removed."
                    }
                )
            }
        }
    }

    fun testReminder(
        userName: String,
        language: AppLanguage,
        voiceGender: VoiceGender
    ) {
        val strings = UiStrings.forLanguage(language)
        val spoken = strings.reminderSpokenMessage(userName)
        bellPlayer.playBell(isCompletionBell = false)
        showReminderNotification(
            context = appContext,
            title = strings.reminderNotifTitle,
            message = spoken
        )
        speakWithConfig(
            text = spoken,
            language = language,
            voiceGender = voiceGender,
            speed = 1.0f
        )
        _uiState.update { it.copy(profileBannerMessage = spoken) }
    }

    fun clearProfileBannerMessage() {
        _uiState.update { it.copy(profileBannerMessage = null) }
    }

    fun openDeveloperInfo() {
        _uiState.update { it.copy(showDeveloperInfo = true) }
    }

    fun dismissDeveloperInfo() {
        _uiState.update { it.copy(showDeveloperInfo = false) }
    }

    fun openPracticeBuilder() {
        _uiState.update { it.copy(showPracticeBuilder = true) }
    }

    fun dismissPracticeBuilder() {
        _uiState.update { it.copy(showPracticeBuilder = false) }
    }

    fun updatePracticeConfig(config: PracticeBuilderConfig) {
        _uiState.update { it.copy(practiceConfig = config) }
    }

    fun openPoseSwapSheet() {
        _uiState.update { it.copy(showPoseSwapSheet = true) }
    }

    fun dismissPoseSwapSheet() {
        _uiState.update { it.copy(showPoseSwapSheet = false) }
    }

    fun swapCurrentPose(replacement: YogaStep) {
        val state = _uiState.value
        val updatedSteps = state.activeRoutine.steps.toMutableList()
        if (state.currentStepIndex !in updatedSteps.indices) return
        val current = updatedSteps[state.currentStepIndex]
        val swapped = replacement.copy(
            stepNumber = current.stepNumber,
            durationSeconds = current.durationSeconds
        )
        updatedSteps[state.currentStepIndex] = swapped
        lastCueKey = ""
        cueCycleIndex = 0
        lastVoiceFinishedAtElapsed = 0
        lastBreathPhasePlayed = -1
        _uiState.update {
            it.copy(
                activeRoutine = it.activeRoutine.copy(steps = updatedSteps),
                remainingSecondsInStep = swapped.durationSeconds,
                breathingElapsedTick = 0,
                showPoseSwapSheet = false,
                restSecondsRemaining = 0,
                liveVoiceCueText = swapped.displayVoice(it.language)
            )
        }
        announceStep(swapped, playBell = true)
        showTransientMessage(
            when (state.language) {
                AppLanguage.MARATHI -> "आसन बदलले: ${swapped.displayTitle(state.language)}"
                AppLanguage.HINDI -> "आसन बदला गया: ${swapped.displayTitle(state.language)}"
                AppLanguage.ENGLISH -> "Swapped to ${swapped.displayTitle(state.language)}"
            }
        )
    }

    fun skipRestCountdown() {
        val state = _uiState.value
        val isQueueRest = state.isQueueTransitionRest
        _uiState.update {
            it.copy(
                restSecondsRemaining = 0,
                isQueueTransitionRest = false,
                nextQueueRoutineTitle = ""
            )
        }
        if (isQueueRest && state.activeQueueIds.isNotEmpty()) {
            val nextIdx = (state.activeQueueIndex + 1) % state.activeQueueIds.size
            launchQueueTaskAt(nextIdx)
        } else {
            goToNextStep(fromTimerAutoComplete = false)
        }
    }

    // ---- Continuous Sequential Task Queue Controls ----

    fun openTaskQueueSheet() {
        _uiState.update { it.copy(showTaskQueueSheet = true) }
    }

    fun dismissTaskQueueSheet() {
        _uiState.update { it.copy(showTaskQueueSheet = false) }
    }

    private fun persistAutoQueue(
        ids: List<String>,
        loopEnabled: Boolean = _uiState.value.userProgress.autoQueueLoopEnabled,
        restSeconds: Int = _uiState.value.userProgress.autoQueueRestSeconds
    ) {
        val cleanIds = ids.ifEmpty { AutoQueuePresets.defaultIds }
        val safeRest = restSeconds.coerceIn(0, 60)
        _uiState.update {
            it.copy(
                userProgress = it.userProgress.copy(
                    autoQueueRoutineIds = cleanIds,
                    autoQueueLoopEnabled = loopEnabled,
                    autoQueueRestSeconds = safeRest
                )
            )
        }
        viewModelScope.launch {
            preferencesRepository.saveAutoQueue(cleanIds, loopEnabled, safeRest)
        }
    }

    fun addRoutineToQueue(routineId: String) {
        val current = _uiState.value.userProgress.autoQueueRoutineIds
        persistAutoQueue(current + routineId)
    }

    fun removeRoutineFromQueue(index: Int) {
        val current = _uiState.value.userProgress.autoQueueRoutineIds
        if (current.size <= 1 || index !in current.indices) return
        val updated = current.toMutableList().also { it.removeAt(index) }
        persistAutoQueue(updated)
    }

    fun moveQueueItemUp(index: Int) {
        val current = _uiState.value.userProgress.autoQueueRoutineIds
        if (index <= 0 || index !in current.indices) return
        val updated = current.toMutableList()
        val item = updated.removeAt(index)
        updated.add(index - 1, item)
        persistAutoQueue(updated)
    }

    fun moveQueueItemDown(index: Int) {
        val current = _uiState.value.userProgress.autoQueueRoutineIds
        if (index !in 0 until current.lastIndex) return
        val updated = current.toMutableList()
        val item = updated.removeAt(index)
        updated.add(index + 1, item)
        persistAutoQueue(updated)
    }

    fun applyQueuePreset(ids: List<String>) {
        persistAutoQueue(ids)
    }

    fun setAutoQueueLoop(enabled: Boolean) {
        persistAutoQueue(_uiState.value.userProgress.autoQueueRoutineIds, loopEnabled = enabled)
    }

    fun toggleAutoQueueLoopInPlayer() {
        val nextLoop = !_uiState.value.userProgress.autoQueueLoopEnabled
        persistAutoQueue(_uiState.value.userProgress.autoQueueRoutineIds, loopEnabled = nextLoop)
        val lang = _uiState.value.language
        showTransientMessage(
            when (lang) {
                AppLanguage.MARATHI -> if (nextLoop) "Auto-Loop सुरू: टास्क पुन्हा चालत राहतील" else "Auto-Loop बंद केले"
                AppLanguage.HINDI -> if (nextLoop) "Auto-Loop चालू: टास्क लगातार दोहराए जाएंगे" else "Auto-Loop बंद किया गया"
                AppLanguage.ENGLISH -> if (nextLoop) "Auto-Loop ON: queue repeats continuously" else "Auto-Loop OFF"
            }
        )
    }

    fun setAutoQueueRestSeconds(seconds: Int) {
        persistAutoQueue(_uiState.value.userProgress.autoQueueRoutineIds, restSeconds = seconds)
    }

    fun startAutoQueue(queueIds: List<String> = _uiState.value.userProgress.autoQueueRoutineIds) {
        val validIds = queueIds
            .filter { id -> YogaRoutinesRepository.allRoutines.any { it.id == id } }
            .ifEmpty { AutoQueuePresets.defaultIds }
        _uiState.update {
            it.copy(
                showTaskQueueSheet = false,
                isAutoQueueActive = true,
                activeQueueIds = validIds,
                activeQueueIndex = 0,
                isQueueTransitionRest = false,
                nextQueueRoutineTitle = "",
                sessionCaloriesBurned = 0f
            )
        }
        launchQueueTaskAt(0)
    }

    private fun launchQueueTaskAt(queueIndex: Int) {
        val state = _uiState.value
        val queueIds = state.activeQueueIds
        if (queueIds.isEmpty()) {
            completeRoutine()
            return
        }
        val safeIndex = queueIndex.coerceIn(0, queueIds.lastIndex)
        val lang = state.language
        val raw = YogaRoutinesRepository.findRoutineById(queueIds[safeIndex])
        val (routine, replacedCount) = WellnessPlanGenerator.filterRoutineForSafety(
            raw,
            state.userProgress.healthConditions,
            lang
        )
        val firstStep = routine.steps.first()
        lastCueKey = ""
        cueCycleIndex = 0
        lastVoiceFinishedAtElapsed = 0
        lastBreathPhasePlayed = -1
        pranayamaSoundCuePlayer.stop()
        audioFocusHelper.requestFocus()
        val taskPrefix = when (lang) {
            AppLanguage.MARATHI -> "टास्क ${safeIndex + 1}/${queueIds.size}: ${routine.displayTitle(lang)}. "
            AppLanguage.HINDI -> "टास्क ${safeIndex + 1}/${queueIds.size}: ${routine.displayTitle(lang)}। "
            AppLanguage.ENGLISH -> "Task ${safeIndex + 1} of ${queueIds.size}: ${routine.displayTitle(lang)}. "
        }
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.PLAYER,
                selectedRoutineId = routine.id,
                activeRoutine = routine,
                activePlanDay = null,
                isAutoQueueActive = true,
                activeQueueIndex = safeIndex,
                restSecondsRemaining = 0,
                isQueueTransitionRest = false,
                nextQueueRoutineTitle = "",
                currentStepIndex = 0,
                remainingSecondsInStep = firstStep.durationSeconds,
                breathingElapsedTick = 0,
                isPlaying = true,
                statusBannerMessage = if (replacedCount > 0) {
                    when (lang) {
                        AppLanguage.MARATHI -> "टास्क ${safeIndex + 1}/${queueIds.size} सुरू • $replacedCount आसन सुरक्षित पर्यायाने बदलले."
                        AppLanguage.HINDI -> "टास्क ${safeIndex + 1}/${queueIds.size} शुरू • $replacedCount आसन सुरक्षित विकल्प से बदले गए।"
                        AppLanguage.ENGLISH -> "Task ${safeIndex + 1}/${queueIds.size} started • $replacedCount pose(s) adapted for safety."
                    }
                } else {
                    when (lang) {
                        AppLanguage.MARATHI -> "टास्क ${safeIndex + 1}/${queueIds.size}: ${routine.displayTitle(lang)}"
                        AppLanguage.HINDI -> "टास्क ${safeIndex + 1}/${queueIds.size}: ${routine.displayTitle(lang)}"
                        AppLanguage.ENGLISH -> "Task ${safeIndex + 1}/${queueIds.size}: ${routine.displayTitle(lang)}"
                    }
                },
                liveVoiceCueText = firstStep.displayVoice(lang)
            )
        }
        announceStep(firstStep, playBell = true, leadPrefix = taskPrefix)
        if (_uiState.value.userProgress.musicEnabled) {
            meditationMusicPlayer.start()
        }
        startTimerLoop()
    }

    private fun handleRoutineFinished() {
        val state = _uiState.value
        val queueIds = state.activeQueueIds
        val hasNextTask = state.isAutoQueueActive &&
            queueIds.isNotEmpty() &&
            (state.activeQueueIndex + 1 < queueIds.size || state.userProgress.autoQueueLoopEnabled)

        if (!hasNextTask) {
            completeRoutine()
            return
        }

        // Persist the just-completed task's minutes and calories right away
        val finishedRoutine = state.activeRoutine
        val actualTotalSeconds = finishedRoutine.steps.sumOf { it.durationSeconds }
            .coerceAtLeast(finishedRoutine.totalDurationSeconds)
        val calories = WellnessPlanGenerator.estimateCalories(
            finishedRoutine,
            state.userProgress.weightKg,
            actualTotalSeconds
        )
        viewModelScope.launch {
            preferencesRepository.recordRoutineCompleted(
                durationSeconds = actualTotalSeconds,
                caloriesBurned = calories,
                planDayCompleted = null
            )
        }

        val nextIdx = (state.activeQueueIndex + 1) % queueIds.size
        val nextRoutine = YogaRoutinesRepository.findRoutineById(queueIds[nextIdx])
        val nextTitle = nextRoutine.displayTitle(state.language)
        val gapSeconds = state.userProgress.autoQueueRestSeconds.coerceIn(0, 60)

        if (gapSeconds > 0) {
            if (state.userProgress.bellEnabled) {
                bellPlayer.playBell(isCompletionBell = false)
            }
            val transitionCue = when (state.language) {
                AppLanguage.MARATHI -> "${finishedRoutine.displayTitle(state.language)} पूर्ण झाले! आता पुढील टास्क सुरू होईल: $nextTitle."
                AppLanguage.HINDI -> "${finishedRoutine.displayTitle(state.language)} पूर्ण हुआ! अब अगला टास्क शुरू होगा: $nextTitle।"
                AppLanguage.ENGLISH -> "${finishedRoutine.displayTitle(state.language)} complete! Next task starting soon: $nextTitle."
            }
            if (state.userProgress.voiceEnabled) {
                speakWithConfig(
                    text = transitionCue,
                    language = state.language,
                    voiceGender = state.userProgress.voiceGender,
                    speed = state.playbackSpeed
                )
            }
            _uiState.update {
                it.copy(
                    restSecondsRemaining = gapSeconds,
                    isQueueTransitionRest = true,
                    nextQueueRoutineTitle = nextTitle,
                    liveVoiceCueText = transitionCue
                )
            }
            startTimerLoop()
        } else {
            launchQueueTaskAt(nextIdx)
        }
    }

    fun startCustomPractice(config: PracticeBuilderConfig = _uiState.value.practiceConfig) {
        val lang = _uiState.value.language
        val raw = PracticeSequenceGenerator.buildCustomRoutine(config, lang)
        val (customRoutine, replacedCount) = WellnessPlanGenerator.filterRoutineForSafety(
            raw,
            _uiState.value.userProgress.healthConditions,
            lang
        )
        val firstStep = customRoutine.steps.first()
        lastCueKey = ""
        cueCycleIndex = 0
        lastVoiceFinishedAtElapsed = 0
        lastBreathPhasePlayed = -1
        pranayamaSoundCuePlayer.stop()
        audioFocusHelper.requestFocus()
        _uiState.update {
            it.copy(
                practiceConfig = config,
                showPracticeBuilder = false,
                currentScreen = AppScreen.PLAYER,
                selectedRoutineId = customRoutine.id,
                activeRoutine = customRoutine,
                activePlanDay = null,
                restSecondsRemaining = 0,
                sessionCaloriesBurned = 0f,
                isAutoQueueActive = false,
                activeQueueIds = emptyList(),
                activeQueueIndex = 0,
                isQueueTransitionRest = false,
                nextQueueRoutineTitle = "",
                currentStepIndex = 0,
                remainingSecondsInStep = firstStep.durationSeconds,
                playbackSpeed = config.pace.speed,
                breathingElapsedTick = 0,
                isPlaying = true,
                statusBannerMessage = if (replacedCount > 0) {
                    when (lang) {
                        AppLanguage.MARATHI -> "आरोग्य सुरक्षेनुसार $replacedCount आसन सुरक्षित पर्यायाने बदलले."
                        AppLanguage.HINDI -> "सुरक्षा अनुसार $replacedCount आसन बदले गए।"
                        AppLanguage.ENGLISH -> "$replacedCount pose(s) swapped for safety."
                    }
                } else null,
                liveVoiceCueText = firstStep.displayVoice(lang)
            )
        }
        announceStep(firstStep, playBell = true)
        if (_uiState.value.userProgress.musicEnabled) {
            meditationMusicPlayer.start()
        }
        startTimerLoop()
    }

    fun extendCurrentStep(extraSeconds: Int = 30) {
        val state = _uiState.value
        val step = state.currentStep
        val updatedSteps = state.activeRoutine.steps.toMutableList()
        if (state.currentStepIndex in updatedSteps.indices) {
            updatedSteps[state.currentStepIndex] = step.copy(
                durationSeconds = step.durationSeconds + extraSeconds
            )
        }
        _uiState.update {
            it.copy(
                activeRoutine = it.activeRoutine.copy(steps = updatedSteps),
                remainingSecondsInStep = it.remainingSecondsInStep + extraSeconds
            )
        }
        showTransientMessage(
            when (state.language) {
                AppLanguage.MARATHI -> "या आसनासाठी +३० सेकंद वाढवले!"
                AppLanguage.HINDI -> "इस आसन के लिए +३० सेकंड बढ़ाए गए!"
                AppLanguage.ENGLISH -> "Added +30s to current pose!"
            }
        )
    }

    fun excludeAndSkipCurrentStep() {
        val state = _uiState.value
        val excludedId = state.currentStep.id
        val nextExcluded = state.practiceConfig.excludedStepIds + excludedId
        _uiState.update {
            it.copy(practiceConfig = it.practiceConfig.copy(excludedStepIds = nextExcluded))
        }
        showTransientMessage(
            when (state.language) {
                AppLanguage.MARATHI -> "${state.currentStep.displayTitle(state.language)} पुढील सरावातून वगळले."
                AppLanguage.HINDI -> "${state.currentStep.displayTitle(state.language)} अगले अभ्यास से हटाया गया।"
                AppLanguage.ENGLISH -> "Excluded ${state.currentStep.displayTitle(state.language)} from future sessions."
            }
        )
        goToNextStep(fromTimerAutoComplete = false)
    }

    fun selectRoutine(routineId: String) {
        val routine = YogaRoutinesRepository.findRoutineById(routineId)
        _uiState.update {
            it.copy(
                selectedRoutineId = routine.id,
                activeRoutine = routine
            )
        }
    }

    fun nextSubhashit() {
        _uiState.update {
            it.copy(
                subhashitIndex = (it.subhashitIndex + 1) % YogaRoutinesRepository.subhashits.size
            )
        }
    }

    fun startRoutine(routineId: String = _uiState.value.selectedRoutineId) {
        val lang = _uiState.value.language
        val raw = YogaRoutinesRepository.findRoutineById(routineId)
        val (routine, replacedCount) = WellnessPlanGenerator.filterRoutineForSafety(
            raw,
            _uiState.value.userProgress.healthConditions,
            lang
        )
        val firstStep = routine.steps.first()
        lastCueKey = ""
        cueCycleIndex = 0
        lastVoiceFinishedAtElapsed = 0
        lastBreathPhasePlayed = -1
        pranayamaSoundCuePlayer.stop()
        audioFocusHelper.requestFocus()
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.PLAYER,
                selectedRoutineId = routine.id,
                activeRoutine = routine,
                activePlanDay = null,
                restSecondsRemaining = 0,
                sessionCaloriesBurned = 0f,
                isAutoQueueActive = false,
                activeQueueIds = emptyList(),
                activeQueueIndex = 0,
                isQueueTransitionRest = false,
                nextQueueRoutineTitle = "",
                currentStepIndex = 0,
                remainingSecondsInStep = firstStep.durationSeconds,
                breathingElapsedTick = 0,
                isPlaying = true,
                statusBannerMessage = if (replacedCount > 0) {
                    when (lang) {
                        AppLanguage.MARATHI -> "आरोग्य सुरक्षेनुसार $replacedCount आसन सुरक्षित पर्यायाने बदलले."
                        AppLanguage.HINDI -> "सुरक्षा अनुसार $replacedCount आसन बदले गए।"
                        AppLanguage.ENGLISH -> "$replacedCount pose(s) swapped for safety."
                    }
                } else null,
                liveVoiceCueText = firstStep.displayVoice(lang)
            )
        }
        announceStep(firstStep, playBell = true)
        if (_uiState.value.userProgress.musicEnabled) {
            meditationMusicPlayer.start()
        }
        startTimerLoop()
    }

    fun togglePlayPause() {
        if (_uiState.value.isPlaying) {
            pauseSession()
        } else {
            resumeSession()
        }
    }

    fun pauseSession() {
        timerJob?.cancel()
        timerJob = null
        stopAllVoice()
        pranayamaSoundCuePlayer.stop()
        meditationMusicPlayer.pause()
        audioFocusHelper.abandonFocus()
        _uiState.update { it.copy(isPlaying = false) }
    }

    fun pauseSessionIfActive() {
        val s = _uiState.value
        if (s.currentScreen == AppScreen.PLAYER && s.isPlaying) {
            pauseSession()
        } else {
            meditationMusicPlayer.pause()
            stopAllVoice()
            audioFocusHelper.abandonFocus()
        }
    }

    fun resumeSession() {
        lastBreathPhasePlayed = -1
        audioFocusHelper.requestFocus()
        _uiState.update { it.copy(isPlaying = true) }
        if (_uiState.value.userProgress.musicEnabled) {
            meditationMusicPlayer.start()
        }
        startTimerLoop()
        val resumed = _uiState.value
        if (resumed.userProgress.voiceEnabled && resumed.practiceConfig.instructionLevel != InstructionLevel.SILENT_CHIMES && !isVoiceBusy) {
            val step = resumed.currentStep
            val elapsed = (step.durationSeconds - resumed.remainingSecondsInStep).coerceAtLeast(0)
            val subSteps = PoseVisualSteps.forAnimationType(step.animationType)
            val idx = if (step.hasBreathingGuide) {
                resumed.currentBreathingPhase.phaseIndex.coerceIn(0, 2)
            } else {
                PoseVisualSteps.demoStateFor(step, elapsed).subStepIndex
            }
            speakWithConfig(
                text = subSteps[idx].voiceCue.get(resumed.language),
                language = resumed.language,
                voiceGender = resumed.userProgress.voiceGender,
                speed = resumed.playbackSpeed
            )
        }
    }

    fun togglePlaybackSpeed() {
        val nextSpeed = if (_uiState.value.playbackSpeed < 0.95f) 1.0f else 0.85f
        _uiState.update { it.copy(playbackSpeed = nextSpeed) }
        val speedMsg = if (nextSpeed < 0.95f) "0.85x" else "1.0x"
        showTransientMessage(
            when (_uiState.value.language) {
                AppLanguage.MARATHI -> "गती: $speedMsg"
                AppLanguage.HINDI -> "गति: $speedMsg"
                AppLanguage.ENGLISH -> "Speed: $speedMsg"
            }
        )
    }

    fun seekToElapsedSeconds(targetElapsedSeconds: Int) {
        val step = _uiState.value.currentStep
        val clampedElapsed = targetElapsedSeconds.coerceIn(0, step.durationSeconds)
        val remaining = (step.durationSeconds - clampedElapsed).coerceAtLeast(1)
        lastVoiceFinishedAtElapsed = (clampedElapsed - 22).coerceAtLeast(0)
        lastCueKey = ""
        val seekDemo = PoseVisualSteps.demoStateFor(step, clampedElapsed)
        lastSpokenSubStepKey = "${step.id}_c${seekDemo.cycleIndex}_s${seekDemo.subStepIndex}"
        _uiState.update {
            it.copy(
                remainingSecondsInStep = remaining,
                breathingElapsedTick = clampedElapsed
            )
        }
    }

    fun repeatCurrentVoice() {
        val state = _uiState.value
        val step = state.currentStep
        if (!state.userProgress.voiceEnabled) {
            showTransientMessage(
                when (state.language) {
                    AppLanguage.MARATHI -> "आवाज बंद आहे — प्रथम आवाज सुरू करा."
                    AppLanguage.HINDI -> "आवाज़ बंद है — पहले आवाज़ चालू करें।"
                    AppLanguage.ENGLISH -> "Voice is muted — unmute to hear guidance."
                }
            )
            return
        }
        val text = step.displayVoice(state.language)
        speakWithConfig(
            text = text,
            language = state.language,
            voiceGender = state.userProgress.voiceGender,
            speed = state.playbackSpeed
        )
        showTransientMessage(
            when (state.language) {
                AppLanguage.MARATHI -> "मार्गदर्शन पुन्हा ऐकवले जात आहे..."
                AppLanguage.HINDI -> "निर्देश फिर से सुनाए जा रहे हैं..."
                AppLanguage.ENGLISH -> "Replaying pose guidance..."
            }
        )
    }

    fun speakCustomCue(text: String) {
        val state = _uiState.value
        _uiState.update { it.copy(liveVoiceCueText = text) }
        if (state.userProgress.voiceEnabled) {
            speakWithConfig(
                text = text,
                language = state.language,
                voiceGender = state.userProgress.voiceGender,
                speed = state.playbackSpeed
            )
        }
    }

    fun playGentleBell() {
        bellPlayer.playBell(isCompletionBell = false)
    }

    fun goToNextStep(fromTimerAutoComplete: Boolean = false) {
        val state = _uiState.value
        val finishedStep = state.currentStep
        val nextIndex = state.currentStepIndex + 1
        if (nextIndex < state.activeRoutine.steps.size) {
            val nextStep = state.activeRoutine.steps[nextIndex]
            lastCueKey = ""
            lastSpokenSubStepKey = ""
            cueCycleIndex = 0
            lastVoiceFinishedAtElapsed = 0
            lastBreathPhasePlayed = -1
            pranayamaSoundCuePlayer.stop()
            _uiState.update {
                it.copy(
                    currentStepIndex = nextIndex,
                    remainingSecondsInStep = nextStep.durationSeconds,
                    breathingElapsedTick = 0,
                    restSecondsRemaining = 0,
                    isPlaying = true,
                    liveVoiceCueText = null
                )
            }
            if (fromTimerAutoComplete && state.userProgress.voiceEnabled) {
                val prefix = when (state.language) {
                    AppLanguage.MARATHI -> "खूप छान! ${finishedStep.displayTitle(state.language)} पूर्ण झाले. आता पुढील आसन सुरू करूया: ${nextStep.displayTitle(state.language)}. "
                    AppLanguage.HINDI -> "बहुत बढ़िया! ${finishedStep.displayTitle(state.language)} पूर्ण हुआ। अब अगला आसन शुरू करें: ${nextStep.displayTitle(state.language)}। "
                    AppLanguage.ENGLISH -> "Well done! ${finishedStep.displayTitle(state.language)} is complete. Now let's begin ${nextStep.displayTitle(state.language)}. "
                }
                announceStep(nextStep, playBell = true, leadPrefix = prefix)
            } else {
                announceStep(nextStep, playBell = true)
            }
            startTimerLoop()
        } else {
            handleRoutineFinished()
        }
    }

    fun goToPreviousStep() {
        val state = _uiState.value
        val prevIndex = (state.currentStepIndex - 1).coerceAtLeast(0)
        val prevStep = state.activeRoutine.steps[prevIndex]
        lastCueKey = ""
        cueCycleIndex = 0
        lastVoiceFinishedAtElapsed = 0
        lastBreathPhasePlayed = -1
        pranayamaSoundCuePlayer.stop()
        _uiState.update {
            it.copy(
                currentStepIndex = prevIndex,
                remainingSecondsInStep = prevStep.durationSeconds,
                breathingElapsedTick = 0,
                restSecondsRemaining = 0,
                isPlaying = true,
                liveVoiceCueText = prevStep.displayVoice(it.language)
            )
        }
        announceStep(prevStep, playBell = true)
        startTimerLoop()
    }

    fun jumpToStep(index: Int) {
        val state = _uiState.value
        if (index !in state.activeRoutine.steps.indices) return
        val targetStep = state.activeRoutine.steps[index]
        lastCueKey = ""
        cueCycleIndex = 0
        lastVoiceFinishedAtElapsed = 0
        lastBreathPhasePlayed = -1
        pranayamaSoundCuePlayer.stop()
        _uiState.update {
            it.copy(
                currentStepIndex = index,
                remainingSecondsInStep = targetStep.durationSeconds,
                breathingElapsedTick = 0,
                restSecondsRemaining = 0,
                isPlaying = true,
                liveVoiceCueText = targetStep.displayVoice(it.language)
            )
        }
        announceStep(targetStep, playBell = true)
        startTimerLoop()
    }

    fun jumpToRoutineStep(routineId: String, stepIndex: Int) {
        val lang = _uiState.value.language
        val raw = YogaRoutinesRepository.findRoutineById(routineId)
        val (routine, _) = WellnessPlanGenerator.filterRoutineForSafety(
            raw,
            _uiState.value.userProgress.healthConditions,
            lang
        )
        val safeIndex = stepIndex.coerceIn(0, routine.steps.lastIndex)
        val targetStep = routine.steps[safeIndex]
        lastCueKey = ""
        cueCycleIndex = 0
        lastVoiceFinishedAtElapsed = 0
        lastBreathPhasePlayed = -1
        pranayamaSoundCuePlayer.stop()
        audioFocusHelper.requestFocus()
        _uiState.update {
            it.copy(
                selectedRoutineId = routine.id,
                activeRoutine = routine,
                activePlanDay = null,
                isAutoQueueActive = false,
                activeQueueIds = emptyList(),
                activeQueueIndex = 0,
                isQueueTransitionRest = false,
                nextQueueRoutineTitle = "",
                currentStepIndex = safeIndex,
                remainingSecondsInStep = targetStep.durationSeconds,
                breathingElapsedTick = 0,
                restSecondsRemaining = 0,
                isPlaying = true,
                liveVoiceCueText = targetStep.displayVoice(lang)
            )
        }
        announceStep(targetStep, playBell = true)
        if (_uiState.value.userProgress.musicEnabled) {
            meditationMusicPlayer.start()
        }
        startTimerLoop()
    }

    fun completeRoutine() {
        timerJob?.cancel()
        timerJob = null
        val state = _uiState.value
        val routine = state.activeRoutine
        val actualTotalSeconds = routine.steps.sumOf { it.durationSeconds }.coerceAtLeast(routine.totalDurationSeconds)
        val completedMinutes = (actualTotalSeconds / 60).coerceAtLeast(1)
        val calories = WellnessPlanGenerator.estimateCalories(routine, state.userProgress.weightKg, actualTotalSeconds)
        val planDayDone = state.activePlanDay

        viewModelScope.launch {
            preferencesRepository.recordRoutineCompleted(
                durationSeconds = actualTotalSeconds,
                caloriesBurned = calories,
                planDayCompleted = planDayDone
            )
        }

        if (state.userProgress.bellEnabled) {
            bellPlayer.playBell(isCompletionBell = true)
        }
        if (state.userProgress.voiceEnabled) {
            val closing = "${state.strings.completionTitle} ${state.strings.completionSubtitle}"
            speakWithConfig(
                text = closing,
                language = state.language,
                voiceGender = state.userProgress.voiceGender,
                speed = 1.0f
            )
        }

        _uiState.update {
            it.copy(
                currentScreen = AppScreen.COMPLETED,
                isPlaying = false,
                restSecondsRemaining = 0,
                isAutoQueueActive = false,
                activeQueueIds = emptyList(),
                activeQueueIndex = 0,
                isQueueTransitionRest = false,
                nextQueueRoutineTitle = "",
                lastCompletedRoutineTitle = routine.displayTitle(state.language),
                lastCompletedMinutes = completedMinutes,
                lastCompletedCalories = calories,
                lastCompletedPlanDay = planDayDone
            )
        }
    }

    fun returnHome() {
        timerJob?.cancel()
        timerJob = null
        stopAllVoice()
        pranayamaSoundCuePlayer.stop()
        meditationMusicPlayer.stop()
        audioFocusHelper.abandonFocus()
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.HOME,
                isPlaying = false,
                activePlanDay = null,
                restSecondsRemaining = 0,
                isAutoQueueActive = false,
                activeQueueIds = emptyList(),
                activeQueueIndex = 0,
                isQueueTransitionRest = false,
                nextQueueRoutineTitle = "",
                statusBannerMessage = null
            )
        }
    }

    fun toggleBreathCueSound() {
        val nextValue = !_uiState.value.breathCueEnabled
        _uiState.update { it.copy(breathCueEnabled = nextValue) }
        val lang = _uiState.value.language
        if (nextValue) {
            pranayamaSoundCuePlayer.playCueForPhase(
                phaseIndex = 0,
                playbackSpeed = _uiState.value.playbackSpeed,
                duckForVoice = isVoiceBusy
            )
            showTransientMessage(
                when (lang) {
                    AppLanguage.MARATHI -> "श्वास घेण्या-सोडण्याचे विशेष साऊंड चालू केले."
                    AppLanguage.HINDI -> "सांस लेने-छोड़ने के विशेष साउंड चालू किए गए।"
                    AppLanguage.ENGLISH -> "Breathing sound cues enabled."
                }
            )
        } else {
            pranayamaSoundCuePlayer.stop()
            showTransientMessage(
                when (lang) {
                    AppLanguage.MARATHI -> "श्वास साऊंड इफेक्ट बंद केले."
                    AppLanguage.HINDI -> "सांस साउंड इफेक्ट बंद किए गए।"
                    AppLanguage.ENGLISH -> "Breathing sound cues muted."
                }
            )
        }
    }

    fun toggleVoiceEnabled() {
        val nextValue = !_uiState.value.userProgress.voiceEnabled
        viewModelScope.launch {
            preferencesRepository.setVoiceEnabled(nextValue)
        }
        val state = _uiState.value
        if (!nextValue) {
            stopAllVoice()
            showTransientMessage(
                when (state.language) {
                    AppLanguage.MARATHI -> "आवाज मार्गदर्शन बंद केले."
                    AppLanguage.HINDI -> "आवाज़ मार्गदर्शन बंद किया गया।"
                    AppLanguage.ENGLISH -> "Voice guidance muted."
                }
            )
        } else {
            showTransientMessage(
                when (state.language) {
                    AppLanguage.MARATHI -> "नैसर्गिक आवाज मार्गदर्शन चालू केले."
                    AppLanguage.HINDI -> "प्राकृतिक आवाज़ मार्गदर्शन चालू किया गया।"
                    AppLanguage.ENGLISH -> "Natural voice guidance enabled."
                }
            )
            if (state.currentScreen == AppScreen.PLAYER) {
                speakWithConfig(
                    text = state.currentStep.displayVoice(state.language),
                    language = state.language,
                    voiceGender = state.userProgress.voiceGender,
                    speed = state.playbackSpeed
                )
            }
        }
    }

    fun toggleBellEnabled() {
        val nextValue = !_uiState.value.userProgress.bellEnabled
        viewModelScope.launch {
            preferencesRepository.setBellEnabled(nextValue)
        }
        val lang = _uiState.value.language
        if (nextValue) {
            bellPlayer.playBell(isCompletionBell = false)
            showTransientMessage(
                when (lang) {
                    AppLanguage.MARATHI -> "घंटीचा आवाज चालू केला."
                    AppLanguage.HINDI -> "घंटी की आवाज़ चालू की गई।"
                    AppLanguage.ENGLISH -> "Temple bell enabled."
                }
            )
        } else {
            showTransientMessage(
                when (lang) {
                    AppLanguage.MARATHI -> "घंटीचा आवाज बंद केला."
                    AppLanguage.HINDI -> "घंटी की आवाज़ बंद की गई।"
                    AppLanguage.ENGLISH -> "Temple bell muted."
                }
            )
        }
    }

    fun openMusicSheet() {
        val progress = _uiState.value.userProgress
        meditationMusicPlayer.setTrack(progress.musicTrack)
        meditationMusicPlayer.setVolume(progress.musicVolume)
        _uiState.update { it.copy(showMusicSheet = true) }
    }

    fun dismissMusicSheet() {
        _uiState.update { it.copy(showMusicSheet = false) }
    }

    fun setMusicEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setMusicEnabled(enabled)
        }
        val lang = _uiState.value.language
        if (enabled) {
            val progress = _uiState.value.userProgress
            meditationMusicPlayer.setTrack(progress.musicTrack)
            meditationMusicPlayer.setVolume(progress.musicVolume)
            meditationMusicPlayer.start()
            showTransientMessage(
                when (lang) {
                    AppLanguage.MARATHI -> "ध्यान संगीत चालू केले: ${progress.musicTrack.title(lang)}"
                    AppLanguage.HINDI -> "ध्यान संगीत चालू किया गया: ${progress.musicTrack.title(lang)}"
                    AppLanguage.ENGLISH -> "Playing ${progress.musicTrack.title(lang)}"
                }
            )
        } else {
            meditationMusicPlayer.pause()
            showTransientMessage(
                when (lang) {
                    AppLanguage.MARATHI -> "ध्यान संगीत बंद केले."
                    AppLanguage.HINDI -> "ध्यान संगीत बंद किया गया।"
                    AppLanguage.ENGLISH -> "Meditation music paused."
                }
            )
        }
    }

    fun selectMusicTrack(track: MeditationMusicTrack) {
        meditationMusicPlayer.setTrack(track)
        meditationMusicPlayer.setVolume(_uiState.value.userProgress.musicVolume)
        meditationMusicPlayer.start()
        viewModelScope.launch {
            preferencesRepository.setMusicTrack(track)
            preferencesRepository.setMusicEnabled(true)
        }
        val lang = _uiState.value.language
        showTransientMessage(
            when (lang) {
                AppLanguage.MARATHI -> "आता सुरू: ${track.title(lang)}"
                AppLanguage.HINDI -> "अब चालू: ${track.title(lang)}"
                AppLanguage.ENGLISH -> "Now playing: ${track.title(lang)}"
            }
        )
    }

    fun setMusicVolume(volume: Float) {
        val clamped = volume.coerceIn(0.15f, 1.0f)
        meditationMusicPlayer.setVolume(clamped)
        _uiState.update { state ->
            state.copy(userProgress = state.userProgress.copy(musicVolume = clamped))
        }
        viewModelScope.launch {
            preferencesRepository.setMusicVolume(clamped)
        }
    }

    fun toggleMusicEnabled() {
        setMusicEnabled(!_uiState.value.userProgress.musicEnabled)
    }

    fun setThemeMode(mode: AppThemeMode) {
        _uiState.update { state ->
            state.copy(userProgress = state.userProgress.copy(themeMode = mode))
        }
        viewModelScope.launch {
            preferencesRepository.setThemeMode(mode)
        }
    }

    fun toggleLightDarkTheme(currentlyDark: Boolean) {
        val next = if (currentlyDark) AppThemeMode.LIGHT else AppThemeMode.DARK
        setThemeMode(next)
        val lang = _uiState.value.language
        showTransientMessage(
            when (next) {
                AppThemeMode.LIGHT -> when (lang) {
                    AppLanguage.MARATHI -> "लाईट मोड सुरू केला"
                    AppLanguage.HINDI -> "लाइट मोड चालू किया गया"
                    AppLanguage.ENGLISH -> "Switched to Light Mode"
                }
                else -> when (lang) {
                    AppLanguage.MARATHI -> "डार्क मोड सुरू केला"
                    AppLanguage.HINDI -> "डार्क मोड चालू किया गया"
                    AppLanguage.ENGLISH -> "Switched to Dark Mode"
                }
            }
        )
    }

    fun saveCustomGif(stepId: String, uri: Uri) {
        viewModelScope.launch {
            val saved = preferencesRepository.saveCustomGifForStep(stepId, uri)
            val lang = _uiState.value.language
            if (saved) {
                showTransientMessage(
                    when (lang) {
                        AppLanguage.MARATHI -> "नवीन अॅनिमेशन (GIF) जतन झाले!"
                        AppLanguage.HINDI -> "नया एनिमेशन (GIF) सहेजा गया!"
                        AppLanguage.ENGLISH -> "Custom GIF saved!"
                    }
                )
            } else {
                showTransientMessage(
                    when (lang) {
                        AppLanguage.MARATHI -> "फाइल जतन करता आली नाही (१५ MB मर्यादा)."
                        AppLanguage.HINDI -> "फ़ाइल सहेजी नहीं जा सकी (१५ MB सीमा)।"
                        AppLanguage.ENGLISH -> "Could not save file (15 MB limit)."
                    }
                )
            }
        }
    }

    fun resetCustomGif(stepId: String) {
        viewModelScope.launch {
            preferencesRepository.clearCustomGifForStep(stepId)
            val lang = _uiState.value.language
            showTransientMessage(
                when (lang) {
                    AppLanguage.MARATHI -> "मूळ योग अॅनिमेशन पुन्हा सुरू झाले."
                    AppLanguage.HINDI -> "मूल योग एनिमेशन फिर से चालू।"
                    AppLanguage.ENGLISH -> "Restored default yoga animation."
                }
            )
        }
    }

    fun clearBannerMessage() {
        _uiState.update { it.copy(statusBannerMessage = null) }
    }

    private fun showTransientMessage(message: String) {
        _uiState.update { it.copy(statusBannerMessage = message) }
    }

    private fun announceStep(
        step: YogaStep,
        playBell: Boolean,
        leadPrefix: String = ""
    ) {
        val state = _uiState.value
        val progress = state.userProgress
        val instructionLevel = state.practiceConfig.instructionLevel
        if (playBell && progress.bellEnabled) {
            bellPlayer.playBell(isCompletionBell = false)
        }
        lastSpokenSubStepKey = "${step.id}_c0_s0"
        val script = when (instructionLevel) {
            InstructionLevel.FULL -> leadPrefix + step.displayVoice(state.language)
            InstructionLevel.MINIMAL -> step.displayTitle(state.language)
            InstructionLevel.SILENT_CHIMES -> ""
        }
        _uiState.update {
            it.copy(liveVoiceCueText = script.ifBlank { step.displaySubtitle(state.language) })
        }
        if (progress.voiceEnabled && instructionLevel != InstructionLevel.SILENT_CHIMES && script.isNotBlank()) {
            speakWithConfig(
                text = script,
                language = state.language,
                voiceGender = progress.voiceGender,
                speed = state.playbackSpeed
            )
        }
    }

    private fun speakWithConfig(
        text: String,
        language: AppLanguage,
        voiceGender: VoiceGender,
        speed: Float
    ) {
        stopAllVoice()
        val gen = voiceGenerationId.incrementAndGet()
        isVoiceBusy = true
        lastVoiceStartedAtMs = System.currentTimeMillis()
        _uiState.update { it.copy(liveVoiceCueText = text) }

        val playedBySherpa = if (VoiceEngineRouter.useNeuralOfflineTts(language)) {
            sherpaEngine.speak(
                text = text,
                language = language,
                voiceGender = voiceGender,
                playbackSpeed = speed
            ) { event ->
            handleVoiceEvent(
                event = event,
                generation = gen,
                fallback = {
                    if (gen == voiceGenerationId.get()) {
                        voiceGuide.speak(
                            text = text,
                            language = language,
                            voiceGender = voiceGender,
                            playbackSpeed = speed
                        ) { fbEvent ->
                            handleVoiceEvent(fbEvent, generation = gen, fallback = null)
                        }
                    }
                }
            )
            }
        } else {
            false
        }

        if (!playedBySherpa) {
            // Silently trigger background install if not yet started/ready
            if (VoiceEngineRouter.useNeuralOfflineTts(language)) {
                sherpaEngine.ensureVoiceInstalled(voiceGender, preloadOther = true)
            }
            voiceGuide.speak(
                text = text,
                language = language,
                voiceGender = voiceGender,
                playbackSpeed = speed
            ) { event ->
                handleVoiceEvent(event, generation = gen, fallback = null)
            }
        }
    }

    private fun handleVoiceEvent(
        event: OfflineVoiceEvent,
        generation: Long,
        fallback: (() -> Unit)?
    ) {
        viewModelScope.launch {
            if (generation != voiceGenerationId.get()) return@launch
            when (event) {
                OfflineVoiceEvent.Speaking -> {
                    isVoiceBusy = true
                    meditationMusicPlayer.setDucked(true)
                    _uiState.update { it.copy(voiceStatus = VoiceSupportStatus.AI_SPEAKING) }
                }
                OfflineVoiceEvent.Finished -> {
                    isVoiceBusy = false
                    val s = _uiState.value
                    lastVoiceFinishedAtElapsed = (s.currentStep.durationSeconds - s.remainingSecondsInStep).coerceAtLeast(0)
                    meditationMusicPlayer.setDucked(false)
                    _uiState.update { it.copy(voiceStatus = VoiceSupportStatus.MARATHI_READY) }
                }
                OfflineVoiceEvent.Error -> {
                    if (fallback != null) {
                        fallback()
                    } else {
                        isVoiceBusy = false
                        meditationMusicPlayer.setDucked(false)
                        _uiState.update { it.copy(voiceStatus = VoiceSupportStatus.FALLBACK_INDIAN_READY) }
                    }
                }
            }
        }
    }

    private fun stopAllVoice() {
        voiceGenerationId.incrementAndGet()
        isVoiceBusy = false
        sherpaEngine.stop()
        voiceGuide.stop()
        meditationMusicPlayer.setDucked(false)
    }

    /**
     * Generates calm continuous coaching cues so the user stays guided in voice
     * throughout the entire pose until completion (never silent for long stretches).
     */
    private fun maybeSpeakContinuousCoachingCue(state: YogaUiState, elapsed: Int, remaining: Int) {
        if (!state.userProgress.voiceEnabled) return
        val level = state.practiceConfig.instructionLevel
        if (level == InstructionLevel.SILENT_CHIMES) return

        // Safety watchdog: never let a missed TTS callback leave the instructor permanently silent
        if (isVoiceBusy && lastVoiceStartedAtMs > 0L && (System.currentTimeMillis() - lastVoiceStartedAtMs) > 16_000L) {
            isVoiceBusy = false
            meditationMusicPlayer.setDucked(false)
        }
        if (isVoiceBusy) return

        val step = state.currentStep
        val duration = step.durationSeconds
        val lang = state.language
        val title = step.displayTitle(lang)

        // Priority final countdown cue (both FULL and MINIMAL modes)
        if (remaining in 7..10 && duration >= 45) {
            val endKey = "end_10_${step.id}"
            if (endKey != lastCueKey) {
                lastCueKey = endKey
                val endText = when (lang) {
                    AppLanguage.MARATHI -> "शेवटचे काही सेकंद! हळुवार श्वास सोडून $title पूर्ण करण्यासाठी तयार व्हा."
                    AppLanguage.HINDI -> "अंतिम कुछ सेकंड! धीरे से सांस छोड़कर $title पूर्ण करने के लिए तैयार हों।"
                    AppLanguage.ENGLISH -> "Final seconds! Exhale softly and prepare to complete $title."
                }
                speakWithConfig(endText, lang, state.userProgress.voiceGender, state.playbackSpeed)
                return
            }
        }

        // Respect MINIMAL mode by skipping repetitive mid-pose narration
        if (level == InstructionLevel.MINIMAL) return

        // Automatically narrate EVERY demonstrated Step 1 -> Step 2 -> Step 3 in exact sync with Ananya!
        if (!step.hasBreathingGuide && remaining > 10) {
            val demo = PoseVisualSteps.demoStateFor(step, elapsed)
            val subStepKey = "${step.id}_c${demo.cycleIndex}_s${demo.subStepIndex}"
            if (subStepKey != lastSpokenSubStepKey) {
                val subSteps = PoseVisualSteps.forAnimationType(step.animationType)
                val sub = subSteps.getOrNull(demo.subStepIndex)
                if (sub != null) {
                    lastSpokenSubStepKey = subStepKey
                    val rawCue = sub.voiceCue.get(lang)
                    val cueText = if (demo.cycleIndex >= 1 && demo.subStepIndex == 0) {
                        when (lang) {
                            AppLanguage.MARATHI -> "पुन्हा एकदा सराव करूया. $rawCue"
                            AppLanguage.HINDI -> "एक बार फिर अभ्यास करें। $rawCue"
                            AppLanguage.ENGLISH -> "Let's repeat smoothly. $rawCue"
                        }
                    } else {
                        rawCue
                    }
                    speakWithConfig(cueText, lang, state.userProgress.voiceGender, state.playbackSpeed)
                    return
                }
            }
        }

        // Ongoing calm breath coaching cues so Pranayama & silence gaps stay warmly guided
        val minGapSeconds = if (step.hasBreathingGuide) 14 else 16
        if (elapsed >= 12 && remaining > 10 && (elapsed - lastVoiceFinishedAtElapsed) >= minGapSeconds) {
            val cues = if (step.hasBreathingGuide) {
                when (lang) {
                    AppLanguage.MARATHI -> listOf(
                        "हळुवार दीर्घ श्वास आत घ्या... थोडा वेळ शांत थांबा... आणि संथपणे बाहेर सोडा.",
                        "मन शांत ठेवा. श्वासाची लय नैसर्गिक आणि संथ राहू द्या.",
                        "पुन्हा दीर्घ श्वास घ्या, छाती व पोट हलके भरू द्या आणि शांतपणे सोडा."
                    )
                    AppLanguage.HINDI -> listOf(
                        "धीरे से गहरी सांस अंदर लें... थोड़ा रुकें... और शांत मन से बाहर छोड़ें।",
                        "मन शांत रखें। सांस की गति को सहज और लयबद्ध रहने दें।",
                        "फिर से गहरी सांस लें और बिना आवाज़ के धीरे-धीरे छोड़ें।"
                    )
                    AppLanguage.ENGLISH -> listOf(
                        "Inhale slowly and deeply... pause gently... and exhale with calm ease.",
                        "Keep your shoulders relaxed and let each breath flow softly.",
                        "Notice the stillness between breaths as you continue steadily."
                    )
                }
            } else {
                when (lang) {
                    AppLanguage.MARATHI -> listOf(
                        "खूप छान! खांदे सैल ठेवा, पाठ ताठ ठेवा आणि दीर्घ श्वास सुरू ठेवा.",
                        "शांत आणि स्थिर राहा. तुम्ही $title अगदी छान करत आहात."
                    )
                    AppLanguage.HINDI -> listOf(
                        "बहुत अच्छा! कंधे ढीले रखें, रीढ़ सीधी रखें और गहरी सांस लेते रहें।",
                        "शांत और स्थिर रहें। आप $title बहुत सुंदर ढंग से कर रहे हैं।"
                    )
                    AppLanguage.ENGLISH -> listOf(
                        "Great job! Keep your shoulders relaxed, spine tall, and breathing steady.",
                        "Stay focused on your breath. You are doing $title beautifully."
                    )
                }
            }
            val text = cues[cueCycleIndex % cues.size]
            cueCycleIndex++
            lastVoiceFinishedAtElapsed = elapsed
            speakWithConfig(text, lang, state.userProgress.voiceGender, state.playbackSpeed)
        }
    }

    private fun startTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_uiState.value.isPlaying && _uiState.value.currentScreen == AppScreen.PLAYER) {
                val speed = _uiState.value.playbackSpeed.coerceIn(0.75f, 1.25f)
                delay((1000f / speed).toLong())
                val current = _uiState.value
                if (!current.isPlaying || current.currentScreen != AppScreen.PLAYER) break

                // Calm rest transition countdown between poses OR between sequential queue tasks
                if (current.restSecondsRemaining > 0) {
                    val nextRest = current.restSecondsRemaining - 1
                    if (nextRest > 0) {
                        _uiState.update { it.copy(restSecondsRemaining = nextRest) }
                    } else {
                        val isQueueRest = current.isQueueTransitionRest
                        _uiState.update {
                            it.copy(
                                restSecondsRemaining = 0,
                                isQueueTransitionRest = false,
                                nextQueueRoutineTitle = ""
                            )
                        }
                        if (isQueueRest && current.activeQueueIds.isNotEmpty()) {
                            val nextIdx = (current.activeQueueIndex + 1) % current.activeQueueIds.size
                            launchQueueTaskAt(nextIdx)
                        } else {
                            goToNextStep(fromTimerAutoComplete = true)
                        }
                        break
                    }
                    continue
                }

                val calPerSec = WellnessPlanGenerator.estimateStepCaloriesPerMinute(
                    current.activeRoutine.category,
                    current.userProgress.weightKg
                ) / 60f

                val nextRemaining = current.remainingSecondsInStep - 1
                if (nextRemaining > 0) {
                    val elapsed = (current.currentStep.durationSeconds - nextRemaining).coerceAtLeast(0)
                    _uiState.update {
                        it.copy(
                            remainingSecondsInStep = nextRemaining,
                            breathingElapsedTick = it.breathingElapsedTick + 1,
                            sessionCaloriesBurned = it.sessionCaloriesBurned + calPerSec
                        )
                    }
                    val updated = _uiState.value
                    if (updated.currentStep.hasBreathingGuide && updated.breathCueEnabled) {
                        val phaseIdx = updated.currentBreathingPhase.phaseIndex
                        if (phaseIdx != lastBreathPhasePlayed) {
                            lastBreathPhasePlayed = phaseIdx
                            pranayamaSoundCuePlayer.playCueForPhase(
                                phaseIndex = phaseIdx,
                                playbackSpeed = speed,
                                duckForVoice = isVoiceBusy
                            )
                        }
                    }
                    maybeSpeakContinuousCoachingCue(updated, elapsed, nextRemaining)
                } else {
                    val hasNext = current.currentStepIndex + 1 < current.activeRoutine.steps.size
                    if (hasNext) {
                        if (current.userProgress.bellEnabled) {
                            bellPlayer.playBell(isCompletionBell = false)
                        }
                        val nextStepTitle = current.activeRoutine.steps[current.currentStepIndex + 1].displayTitle(current.language)
                        val restText = when (current.language) {
                            AppLanguage.MARATHI -> "खूप छान! दहा सेकंद विश्रांती घ्या. पुढील आसन आहे: $nextStepTitle."
                            AppLanguage.HINDI -> "बहुत बढ़िया! दस सेकंड विश्राम करें। अगला आसन है: $nextStepTitle।"
                            AppLanguage.ENGLISH -> "Well done! Take ten seconds to rest. Next pose: $nextStepTitle."
                        }
                        _uiState.update {
                            it.copy(
                                restSecondsRemaining = 10,
                                sessionCaloriesBurned = it.sessionCaloriesBurned + calPerSec,
                                liveVoiceCueText = restText
                            )
                        }
                        if (current.userProgress.voiceEnabled) {
                            speakWithConfig(
                                text = restText,
                                language = current.language,
                                voiceGender = current.userProgress.voiceGender,
                                speed = current.playbackSpeed
                            )
                        }
                    } else {
                        handleRoutineFinished()
                        break
                    }
                }
            }
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        audioFocusHelper.abandonFocus()
        bellPlayer.release()
        pranayamaSoundCuePlayer.release()
        meditationMusicPlayer.release()
        sherpaEngine.release()
        voiceGuide.shutdown()
        super.onCleared()
    }
}
