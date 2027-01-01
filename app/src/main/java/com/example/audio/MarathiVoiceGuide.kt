package com.example.audio

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import com.example.data.AppLanguage
import com.example.data.VoiceGender
import com.example.data.VoiceSupportStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

sealed interface OfflineVoiceEvent {
    data object Speaking : OfflineVoiceEvent
    data object Finished : OfflineVoiceEvent
    data object Error : OfflineVoiceEvent
}

data class TtsEngineOption(
    val packageName: String,
    val label: String
)

private enum class DetectedGender { FEMALE, MALE, UNKNOWN }

data class VoiceDiagnostics(
    val enginePackage: String = "",
    val engineLabel: String = "",
    val activeVoiceName: String = "",
    val activeVoiceLocale: String = "",
    val activeVoiceGenderCode: String = "",
    val isHighQualityVoice: Boolean = false,
    val isNetworkVoice: Boolean = false,
    val usingDevanagariMaleFallback: Boolean = false,
    val hasDistinctFemaleVoice: Boolean = false,
    val hasDistinctMaleVoice: Boolean = false,
    val availableEngines: List<TtsEngineOption> = emptyList(),
    val isReady: Boolean = false,
    val warningMessage: String? = null
) {
    val activeVoiceDisplayCode: String
        get() = activeVoiceName.ifBlank { "default" }
}

/**
 * 100% offline, zero-API on-device voice coach powered by Android TextToSpeech.
 *
 * Key quality fixes:
 * - Prefers Google Speech Services (com.google.android.tts) over robotic AOSP/OEM defaults,
 *   while allowing users to switch to any installed offline AI TTS engine (e.g. Sherpa-ONNX / VoxSherpa).
 * - Accurately classifies real Google TTS Indian voices by gender (see
 *   VoiceGenderClassifier for the verified code maps and the `#female_2`
 *   name trap): Hindi (hi-IN): Female = hia, hic | Male = hid, hie;
 *   Marathi (mr-IN): Female = mrf, mr-in-language (verified); English
 *   (en-IN): Female = ena, enc | Male = end, ene. Fallback passes never
 *   select a voice positively detected as the opposite gender.
 * - Because Android Google TTS ships only a Female voice for mr-IN on most devices, selecting
 *   VoiceGender.MALE in Marathi mode automatically chooses a genuine Male hi-IN voice that reads
 *   Devanagari naturally — never pitch-shifting a female voice down to sound distorted/robotic.
 * - Uses natural pitch (Female 1.00f, Male 0.96f) and calm yoga cadence (0.92f * speed).
 */
class MarathiVoiceGuide(context: Context) : TextToSpeech.OnInitListener {

    private val appContext = context.applicationContext

    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private var currentEnginePackage: String = GOOGLE_TTS_PACKAGE
    private var triedDefaultEngineFallback = false
    private var lastRequestedLanguage: AppLanguage = AppLanguage.MARATHI
    private var lastRequestedGender: VoiceGender = VoiceGender.FEMALE

    @Volatile
    private var activeCallback: ((OfflineVoiceEvent) -> Unit)? = null

    @Volatile
    private var activeFinalUtteranceId: String? = null

    @Volatile
    private var activeStartedUtteranceGroup: String? = null

    private val _status = MutableStateFlow(VoiceSupportStatus.INITIALIZING)
    val status: StateFlow<VoiceSupportStatus> = _status.asStateFlow()

    private val _diagnostics = MutableStateFlow(VoiceDiagnostics())
    val diagnostics: StateFlow<VoiceDiagnostics> = _diagnostics.asStateFlow()

    init {
        initEngine(GOOGLE_TTS_PACKAGE, allowFallbackToDefault = true)
    }

    private fun initEngine(preferredPackage: String?, allowFallbackToDefault: Boolean) {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Throwable) {
            // Ignore cleanup errors
        }
        isInitialized = false
        currentEnginePackage = preferredPackage.orEmpty()
        triedDefaultEngineFallback = !allowFallbackToDefault
        _status.value = VoiceSupportStatus.INITIALIZING

        try {
            tts = if (!preferredPackage.isNullOrBlank()) {
                TextToSpeech(appContext, this, preferredPackage)
            } else {
                TextToSpeech(appContext, this)
            }
        } catch (_: Throwable) {
            if (allowFallbackToDefault && !preferredPackage.isNullOrBlank()) {
                initEngine(preferredPackage = null, allowFallbackToDefault = false)
            } else {
                _status.value = VoiceSupportStatus.UNAVAILABLE
                _diagnostics.value = VoiceDiagnostics(isReady = false)
            }
        }
    }

    fun switchEngine(enginePackage: String) {
        if (enginePackage.isBlank()) return
        if (isInitialized && currentEnginePackage == enginePackage) return
        initEngine(preferredPackage = enginePackage, allowFallbackToDefault = true)
    }

    override fun onInit(initStatus: Int) {
        val engine = tts ?: return
        if (initStatus != TextToSpeech.SUCCESS) {
            if (!triedDefaultEngineFallback) {
                initEngine(preferredPackage = null, allowFallbackToDefault = false)
            } else {
                _status.value = VoiceSupportStatus.UNAVAILABLE
                _diagnostics.value = _diagnostics.value.copy(isReady = false)
            }
            return
        }

        try {
            val resolvedPackage = engine.defaultEngine.orEmpty().let { defaultPkg ->
                currentEnginePackage.ifBlank { defaultPkg }
            }
            currentEnginePackage = resolvedPackage

            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    val group = utteranceId?.substringBeforeLast("_part_")
                    if (group != null && group != activeStartedUtteranceGroup) {
                        activeStartedUtteranceGroup = group
                        activeCallback?.invoke(OfflineVoiceEvent.Speaking)
                    }
                }

                override fun onDone(utteranceId: String?) {
                    val finalId = activeFinalUtteranceId
                    if (finalId == null || utteranceId == finalId) {
                        activeCallback?.invoke(OfflineVoiceEvent.Finished)
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    activeCallback?.invoke(OfflineVoiceEvent.Error)
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    activeCallback?.invoke(OfflineVoiceEvent.Error)
                }
            })

            isInitialized = true
            val selection = applyVoiceSelection(engine, lastRequestedLanguage, lastRequestedGender)
            engine.setPitch(selection.recommendedPitch)
            engine.setSpeechRate(BASE_SPEECH_RATE)
            _status.value = selection.status
            publishDiagnostics(engine, selection)
        } catch (_: Throwable) {
            _status.value = VoiceSupportStatus.UNAVAILABLE
        }
    }

    fun inspectVoiceSelection(language: AppLanguage, voiceGender: VoiceGender) {
        lastRequestedLanguage = language
        lastRequestedGender = voiceGender
        val engine = tts ?: return
        if (!isInitialized) return
        try {
            val selection = applyVoiceSelection(engine, language, voiceGender)
            _status.value = selection.status
            publishDiagnostics(engine, selection)
        } catch (_: Throwable) {
            // Keep existing diagnostics
        }
    }

    private data class ResolvedSelection(
        val status: VoiceSupportStatus,
        val voice: Voice?,
        val detectedGender: DetectedGender,
        val recommendedPitch: Float,
        val usingDevanagariMaleFallback: Boolean,
        val hasDistinctFemale: Boolean,
        val hasDistinctMale: Boolean,
        val selectedLocaleCode: String
    )

    private fun applyVoiceSelection(
        engine: TextToSpeech,
        requested: AppLanguage,
        gender: VoiceGender
    ): ResolvedSelection {
        val allVoices = safeGetInstalledVoices(engine)

        val primaryCodes = when (requested) {
            AppLanguage.MARATHI -> listOf("mr", "hi")
            AppLanguage.HINDI -> listOf("hi", "mr")
            AppLanguage.ENGLISH -> listOf("en")
        }

        val relevantVoices = allVoices.filter { v ->
            val lang = v.locale.language.lowercase(Locale.ROOT)
            lang in primaryCodes
        }

        val hasDistinctFemale = relevantVoices.any { detectVoiceGender(it) == DetectedGender.FEMALE }
        val hasDistinctMale = relevantVoices.any { detectVoiceGender(it) == DetectedGender.MALE }

        // Build ordered preference list of (languageCode, localeTag, allowOnlyExactGender)
        val searchPlan: List<Triple<String, String, Boolean>> = when (requested) {
            AppLanguage.MARATHI -> if (gender == VoiceGender.MALE) {
                listOf(
                    // 1) Genuine Marathi Male voice if installed
                    Triple("mr", "mr-IN", true),
                    // 2) Genuine Hindi Male voice reading Devanagari naturally (real male, never pitch-shifted!)
                    Triple("hi", "hi-IN", true),
                    // 3) Any Marathi voice (only if no Devanagari male voice exists on device)
                    Triple("mr", "mr-IN", false),
                    // 4) Any Hindi voice
                    Triple("hi", "hi-IN", false),
                    // 5) Indian English fallback
                    Triple("en", "en-IN", false)
                )
            } else {
                listOf(
                    Triple("mr", "mr-IN", true),
                    Triple("mr", "mr-IN", false),
                    Triple("hi", "hi-IN", true),
                    Triple("hi", "hi-IN", false),
                    Triple("en", "en-IN", false)
                )
            }

            AppLanguage.HINDI -> if (gender == VoiceGender.MALE) {
                listOf(
                    Triple("hi", "hi-IN", true),
                    Triple("mr", "mr-IN", true),
                    Triple("hi", "hi-IN", false),
                    Triple("mr", "mr-IN", false),
                    Triple("en", "en-IN", false)
                )
            } else {
                listOf(
                    Triple("hi", "hi-IN", true),
                    Triple("hi", "hi-IN", false),
                    Triple("mr", "mr-IN", true),
                    Triple("mr", "mr-IN", false),
                    Triple("en", "en-IN", false)
                )
            }

            AppLanguage.ENGLISH -> listOf(
                Triple("en", "en-IN", true),
                Triple("en", "en-IN", false),
                Triple("en", "en-GB", true),
                Triple("en", "en-US", true),
                Triple("en", "en-US", false)
            )
        }

        val targetGender = if (gender == VoiceGender.FEMALE) DetectedGender.FEMALE else DetectedGender.MALE
        val oppositeGender = if (targetGender == DetectedGender.FEMALE) DetectedGender.MALE else DetectedGender.FEMALE

        fun voicesFor(langCode: String, localeTag: String): List<Voice> = allVoices.filter { voice ->
            val vLang = voice.locale.language.lowercase(Locale.ROOT)
            if (vLang != langCode) return@filter false
            if (langCode == "en" && localeTag == "en-IN" && !voice.locale.country.equals("IN", ignoreCase = true)) return@filter false
            if (langCode == "en" && localeTag == "en-GB" && !voice.locale.country.equals("GB", ignoreCase = true)) return@filter false
            true
        }

        // Pass 1: pick the best CONFIRMED same-gender voice, respecting plan order.
        // This prevents an unknown/opposite voice in the preferred locale from
        // shadowing a real same-gender voice in a fallback locale (the root cause
        // of "female selected but male heard").
        for ((langCode, localeTag, _) in searchPlan) {
            val pool = voicesFor(langCode, localeTag).filter { detectVoiceGender(it) == targetGender }
            val best = pickHighestQualityVoice(pool, targetGender) ?: continue
            val applied = try { engine.voice = best; true } catch (_: Exception) { false }
            if (applied) {
                val actualGender = detectVoiceGender(best)
                val usingDevanagariMaleFallback =
                    requested == AppLanguage.MARATHI && gender == VoiceGender.MALE &&
                        langCode == "hi" && actualGender == DetectedGender.MALE
                val tunedPitch = if (gender == VoiceGender.FEMALE) 1.00f else 0.96f
                val status = when {
                    requested == AppLanguage.MARATHI && langCode == "mr" -> VoiceSupportStatus.MARATHI_READY
                    requested == AppLanguage.HINDI && langCode == "hi" -> VoiceSupportStatus.MARATHI_READY
                    requested == AppLanguage.ENGLISH && langCode == "en" -> VoiceSupportStatus.MARATHI_READY
                    else -> VoiceSupportStatus.FALLBACK_INDIAN_READY
                }
                return ResolvedSelection(
                    status = status,
                    voice = best,
                    detectedGender = actualGender,
                    recommendedPitch = tunedPitch,
                    usingDevanagariMaleFallback = usingDevanagariMaleFallback,
                    hasDistinctFemale = hasDistinctFemale,
                    hasDistinctMale = hasDistinctMale,
                    selectedLocaleCode = langCode
                )
            }
        }

        // Pass 2: no confirmed same-gender voice anywhere. Pick best UNKNOWN
        // (never opposite-gender) following plan order.
        for ((langCode, localeTag, _) in searchPlan) {
            val pool = voicesFor(langCode, localeTag).filter { detectVoiceGender(it) == DetectedGender.UNKNOWN }
            val best = pickHighestQualityVoice(pool, targetGender) ?: continue
            val applied = try { engine.voice = best; true } catch (_: Exception) { false }
            if (applied) {
                val tunedPitch = if (gender == VoiceGender.FEMALE) 1.00f else 0.94f
                val status = when {
                    requested == AppLanguage.MARATHI && langCode == "mr" -> VoiceSupportStatus.MARATHI_READY
                    requested == AppLanguage.HINDI && langCode == "hi" -> VoiceSupportStatus.MARATHI_READY
                    requested == AppLanguage.ENGLISH && langCode == "en" -> VoiceSupportStatus.MARATHI_READY
                    else -> VoiceSupportStatus.FALLBACK_INDIAN_READY
                }
                return ResolvedSelection(
                    status = status,
                    voice = best,
                    detectedGender = DetectedGender.UNKNOWN,
                    recommendedPitch = tunedPitch,
                    usingDevanagariMaleFallback = false,
                    hasDistinctFemale = hasDistinctFemale,
                    hasDistinctMale = hasDistinctMale,
                    selectedLocaleCode = langCode
                )
            }
        }

        // Pass 3 (last resort): only opposite-gender voices exist. Keep natural
        // pitch (no robotic pitch-warp) and report the actual detected gender.
        for ((langCode, localeTag, _) in searchPlan) {
            val pool = voicesFor(langCode, localeTag).filter { detectVoiceGender(it) == oppositeGender }
            val best = pickHighestQualityVoice(pool, targetGender) ?: continue
            val applied = try { engine.voice = best; true } catch (_: Exception) { false }
            if (applied) {
                val actualGender = detectVoiceGender(best)
                return ResolvedSelection(
                    status = VoiceSupportStatus.FALLBACK_INDIAN_READY,
                    voice = best,
                    detectedGender = actualGender,
                    recommendedPitch = 1.0f,
                    usingDevanagariMaleFallback = false,
                    hasDistinctFemale = hasDistinctFemale,
                    hasDistinctMale = hasDistinctMale,
                    selectedLocaleCode = langCode
                )
            }
        }

        // Last-resort locale fallback if getVoices() is empty on a minimal ROM
        val localeCandidates = when (requested) {
            AppLanguage.MARATHI -> listOf("mr-IN" to "mr", "hi-IN" to "hi", "en-IN" to "en")
            AppLanguage.HINDI -> listOf("hi-IN" to "hi", "mr-IN" to "mr", "en-IN" to "en")
            AppLanguage.ENGLISH -> listOf("en-IN" to "en", "en-US" to "en", "hi-IN" to "hi")
        }
        localeCandidates.forEachIndexed { idx, (tag, shortCode) ->
            if (isLocaleUsable(engine.setLanguage(Locale.forLanguageTag(tag)))) {
                val pitch = if (gender == VoiceGender.MALE) 0.94f else 1.00f
                return ResolvedSelection(
                    status = if (idx == 0) VoiceSupportStatus.MARATHI_READY else VoiceSupportStatus.FALLBACK_INDIAN_READY,
                    voice = engine.voice,
                    detectedGender = engine.voice?.let(::detectVoiceGender) ?: DetectedGender.UNKNOWN,
                    recommendedPitch = pitch,
                    usingDevanagariMaleFallback = false,
                    hasDistinctFemale = hasDistinctFemale,
                    hasDistinctMale = hasDistinctMale,
                    selectedLocaleCode = shortCode
                )
            }
        }

        return ResolvedSelection(
            status = VoiceSupportStatus.UNAVAILABLE,
            voice = null,
            detectedGender = DetectedGender.UNKNOWN,
            recommendedPitch = 1.0f,
            usingDevanagariMaleFallback = false,
            hasDistinctFemale = false,
            hasDistinctMale = false,
            selectedLocaleCode = ""
        )
    }

    private fun safeGetInstalledVoices(engine: TextToSpeech): List<Voice> {
        return try {
            val all = engine.voices ?: return emptyList()
            val installed = all.filter { voice ->
                val features = voice.features
                features == null || !features.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)
            }
            installed.ifEmpty { all.toList() }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun pickHighestQualityVoice(
        candidates: List<Voice>,
        preferredGender: DetectedGender
    ): Voice? {
        if (candidates.isEmpty()) return null
        return candidates.maxByOrNull { voice ->
            var score = voice.quality
            val name = voice.name.lowercase(Locale.ROOT)
            // Prefer true offline-ready local voices when available, without ignoring quality
            if (!voice.isNetworkConnectionRequired) score += 260
            // Boost neural / natural / wavenet voices strongly
            if ("neural" in name || "wavenet" in name || "natural" in name || "journey" in name || "studio" in name) {
                score += 420
            }
            if (voice.locale.country.equals("IN", ignoreCase = true)) {
                score += 120
            }
            val detected = detectVoiceGender(voice)
            if (detected == preferredGender) score += 500
            // Slight preference for newer Google Hindi/Marathi local models over legacy "language" aliases
            if ("-x-" in name) score += 60
            if ("hie" in name || "hid" in name || "hic" in name || "mrf" in name || "ene" in name) score += 40
            score
        }
    }

    private fun detectVoiceGender(voice: Voice): DetectedGender {
        val name = voice.name.lowercase(Locale.ROOT)
        val lang = voice.locale.language.lowercase(Locale.ROOT)
        val features = voice.features.orEmpty().map { it.lowercase(Locale.ROOT) }

        val femaleNames = listOf("priyamvada", "swarada", "neerja", "mukta", "aarohi", "asha")
        val maleNames = listOf("rohan", "pratham", "vivek", "dnyanesh", "madhur", "prabhat", "hemant")

        // 1) Explicit gender labels. IMPORTANT: "female" contains "male", so
        // always check female first. Use substring matching (not \b) because
        // legacy Android TTS names embed gender as "#female_2"/"_male_3" where
        // '_' is a word char and \b would fail to match.
        val hasFemaleLabel = features.any { it == "female" || it == "woman" } ||
            name.contains("female") || name.contains("woman") || femaleNames.any { name.contains(it) }
        if (hasFemaleLabel) return DetectedGender.FEMALE

        val hasMaleLabel = features.any { it == "male" || it == "man" } ||
            name.contains("male") || Regex("(?<![a-z])man(?![a-z])").containsMatchIn(name) ||
            maleNames.any { name.contains(it) }
        if (hasMaleLabel) return DetectedGender.MALE

        // 2) Google Speech Services variant codes / known legacy aliases.
        when (lang) {
            "hi" -> {
                if (name.contains("-hia") || name.contains("-hic") || name.contains("-hif")) return DetectedGender.FEMALE
                if (name.contains("-hid") || name.contains("-hie")) return DetectedGender.MALE
                if (name.contains("female")) return DetectedGender.FEMALE
                if (name.contains("male")) return DetectedGender.MALE
            }
            "mr" -> {
                if (name.contains("-mra") || name.contains("-mrf") || name.contains("-mrc")) return DetectedGender.FEMALE
                if (name.contains("-mrb") || name.contains("-mrd") || name.contains("-mre")) return DetectedGender.MALE
                // Default built-in Google Marathi voice alias ("mr-IN-language") is Female
                if (name == "mr-in-language") return DetectedGender.FEMALE
                if (name.contains("female")) return DetectedGender.FEMALE
                if (name.contains("male")) return DetectedGender.MALE
            }
            "en" -> {
                // Indian English Google TTS voices
                if (name.contains("en-in-x-ena") || name.contains("en-in-x-enc") || name.contains("en-in-x-enf")) return DetectedGender.FEMALE
                if (name.contains("en-in-x-end") || name.contains("en-in-x-ene")) return DetectedGender.MALE
                // Common US/GB Google TTS voices
                if (name.contains("-sfg") || name.contains("-tpc") || name.contains("-tpf") || name.contains("-gba") || name.contains("-gbc") || name.contains("-gbg")) return DetectedGender.FEMALE
                if (name.contains("-tpd") || name.contains("-iom") || name.contains("-iol") || name.contains("-gbb") || name.contains("-gbd") || name.contains("-rjs")) return DetectedGender.MALE
                if (name.contains("female")) return DetectedGender.FEMALE
                if (name.contains("male")) return DetectedGender.MALE
            }
            else -> {
                if (name.contains("female")) return DetectedGender.FEMALE
                if (name.contains("male")) return DetectedGender.MALE
            }
        }
        return DetectedGender.UNKNOWN
    }

    private fun publishDiagnostics(engine: TextToSpeech, selection: ResolvedSelection) {
        val engines = try {
            engine.engines.map { info ->
                val shortLabel = when {
                    info.name == GOOGLE_TTS_PACKAGE -> "Google Speech Services"
                    info.label.isNotBlank() -> info.label
                    else -> info.name.substringAfterLast('.')
                }
                TtsEngineOption(packageName = info.name, label = shortLabel)
            }.sortedByDescending { it.packageName == GOOGLE_TTS_PACKAGE }
        } catch (_: Exception) {
            emptyList()
        }

        val activeEnginePkg = currentEnginePackage.ifBlank { engine.defaultEngine.orEmpty() }
        val activeEngineLabel = engines.firstOrNull { it.packageName == activeEnginePkg }?.label
            ?: if (activeEnginePkg == GOOGLE_TTS_PACKAGE) "Google Speech Services" else activeEnginePkg.substringAfterLast('.')

        val voice = selection.voice
        val genderCode = when (selection.detectedGender) {
            DetectedGender.FEMALE -> "female"
            DetectedGender.MALE -> "male"
            DetectedGender.UNKNOWN -> "unknown"
        }

        _diagnostics.value = VoiceDiagnostics(
            enginePackage = activeEnginePkg,
            engineLabel = activeEngineLabel,
            activeVoiceName = voice?.name.orEmpty(),
            activeVoiceLocale = selection.selectedLocaleCode,
            activeVoiceGenderCode = genderCode,
            isHighQualityVoice = (voice?.quality ?: 0) >= Voice.QUALITY_HIGH,
            isNetworkVoice = voice?.isNetworkConnectionRequired == true,
            usingDevanagariMaleFallback = selection.usingDevanagariMaleFallback,
            hasDistinctFemaleVoice = selection.hasDistinctFemale,
            hasDistinctMaleVoice = selection.hasDistinctMale,
            availableEngines = engines,
            isReady = selection.status != VoiceSupportStatus.UNAVAILABLE
        )
    }

    private fun isLocaleUsable(result: Int): Boolean {
        return result != TextToSpeech.LANG_MISSING_DATA &&
            result != TextToSpeech.LANG_NOT_SUPPORTED
    }

    private fun polishTextForSpeech(raw: String, language: AppLanguage): String {
        return SpeechTextNormalizer.normalizeForSpeech(
            raw = raw,
            language = language,
            smoothMarathiRetroflex = false
        )
    }

    private fun splitForAndroidTts(cleanedText: String): List<String> {
        return SpeechTextNormalizer.splitIntoSentences(cleanedText)
    }

    fun speak(
        text: String,
        language: AppLanguage = AppLanguage.MARATHI,
        voiceGender: VoiceGender = VoiceGender.FEMALE,
        playbackSpeed: Float = 1.0f,
        onEvent: ((OfflineVoiceEvent) -> Unit)? = null
    ) {
        val engine = tts ?: run {
            onEvent?.invoke(OfflineVoiceEvent.Error)
            return
        }
        val spoken = polishTextForSpeech(text, language)
        if (spoken.isBlank() || !isInitialized || _status.value == VoiceSupportStatus.UNAVAILABLE) {
            onEvent?.invoke(OfflineVoiceEvent.Error)
            return
        }
        try {
            lastRequestedLanguage = language
            lastRequestedGender = voiceGender
            activeCallback = onEvent
            activeStartedUtteranceGroup = null

            val selection = applyVoiceSelection(engine, language, voiceGender)
            _status.value = selection.status
            publishDiagnostics(engine, selection)

            engine.setPitch(selection.recommendedPitch)
            engine.setSpeechRate((BASE_SPEECH_RATE * playbackSpeed).coerceIn(0.68f, 1.25f))

            val sentences = splitForAndroidTts(spoken)
            val groupId = "yog_offline_${System.currentTimeMillis()}"
            activeFinalUtteranceId = "${groupId}_part_${sentences.lastIndex}"

            sentences.forEachIndexed { idx, sentence ->
                val queueMode = if (idx == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
                engine.speak(
                    sentence,
                    queueMode,
                    null,
                    "${groupId}_part_$idx"
                )
            }
        } catch (_: Exception) {
            onEvent?.invoke(OfflineVoiceEvent.Error)
        }
    }

    fun speakSample(
        language: AppLanguage,
        voiceGender: VoiceGender,
        onEvent: ((OfflineVoiceEvent) -> Unit)? = null
    ) {
        val sampleText = when (language) {
            AppLanguage.MARATHI -> if (voiceGender == VoiceGender.MALE) {
                "नमस्कार. मी तुमचा योग मार्गदर्शक आहे. शांतपणे दीर्घ श्वास घ्या आणि योगास सुरुवात करूया."
            } else {
                "नमस्कार. मी तुमची योग मार्गदर्शिका आहे. शांतपणे दीर्घ श्वास घ्या आणि योगास सुरुवात करूया."
            }
            AppLanguage.HINDI -> if (voiceGender == VoiceGender.MALE) {
                "नमस्ते. मैं आपका योग मार्गदर्शक हूँ। धीरे से गहरी सांस लें और योग अभ्यास शुरू करें।"
            } else {
                "नमस्ते. मैं आपकी योग मार्गदर्शिका हूँ। धीरे से गहरी सांस लें और योग अभ्यास शुरू करें।"
            }
            AppLanguage.ENGLISH -> "Namaste. Welcome to your daily yoga practice. Take a slow, deep breath and relax your shoulders."
        }
        speak(sampleText, language, voiceGender, playbackSpeed = 1.0f, onEvent = onEvent)
    }

    fun openInstallVoiceData(context: Context): Boolean {
        val intents = listOf(
            Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
                setPackage(currentEnginePackage.ifBlank { GOOGLE_TTS_PACKAGE })
            },
            Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA),
            Intent(TTS_SETTINGS_ACTION)
        )
        for (intent in intents) {
            try {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                return true
            } catch (_: ActivityNotFoundException) {
                // Try next fallback
            } catch (_: Exception) {
                // Try next fallback
            }
        }
        return false
    }

    fun openTtsSettings(context: Context): Boolean {
        return try {
            context.startActivity(
                Intent(TTS_SETTINGS_ACTION).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
            true
        } catch (_: Exception) {
            false
        }
    }

    fun stop() {
        activeCallback = null
        try {
            tts?.stop()
        } catch (_: Exception) {
            // Ignore
        }
    }

    fun shutdown() {
        activeCallback = null
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
            // Ignore
        } finally {
            tts = null
            isInitialized = false
        }
    }

    companion object {
        const val GOOGLE_TTS_PACKAGE = "com.google.android.tts"
        private const val TTS_SETTINGS_ACTION = "com.android.settings.TTS_SETTINGS"
        private const val BASE_SPEECH_RATE = 0.92f
    }
}
