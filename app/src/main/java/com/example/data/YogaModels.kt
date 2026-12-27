package com.example.data

enum class AppLanguage(val code: String, val displayName: String, val nativeShort: String, val ttsLocaleTag: String) {
    MARATHI("mr", "मराठी", "मराठी", "mr-IN"),
    HINDI("hi", "हिंदी", "हिंदी", "hi-IN"),
    ENGLISH("en", "English", "EN", "en-IN");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: MARATHI
    }
}

enum class VoiceGender(val code: String, val geminiVoiceName: String, val fallbackPitch: Float) {
    FEMALE("female", "Aoede", 1.08f),
    MALE("male", "Charon", 0.80f);

    companion object {
        fun fromCode(code: String?): VoiceGender =
            entries.firstOrNull { it.code == code } ?: FEMALE
    }
}

enum class YogaAnimationType {
    WARMUP,
    TADASANA,
    SURYA_NAMASKAR,
    ASANA_FLOW,
    VAJRASANA,
    PRANAYAMA,
    SHAVASANA,
    BACK_RELIEF,
    MANDUKASANA,
    CHAIR_YOGA,
    KAPALBHATI,
    BHRAMARI,
    SUKSHMA_VYAYAM
}

enum class RoutineCategory {
    DAILY_COMPLETE,
    WEIGHT_LOSS,
    BACK_PAIN,
    DIABETES_BP,
    SENIOR_CHAIR
}

data class LocalizedText(
    val mr: String,
    val hi: String,
    val en: String
) {
    fun get(language: AppLanguage): String = when (language) {
        AppLanguage.MARATHI -> mr
        AppLanguage.HINDI -> hi
        AppLanguage.ENGLISH -> en
    }
}

data class YogaStep(
    val id: String,
    val stepNumber: Int,
    val title: String,
    val subtitle: String,
    val durationSeconds: Int,
    val voiceInstruction: String,
    val tips: List<String>,
    val animationType: YogaAnimationType,
    val hasBreathingGuide: Boolean = false,
    val localizedTitle: LocalizedText? = null,
    val localizedSubtitle: LocalizedText? = null,
    val localizedVoice: LocalizedText? = null
) {
    fun displayTitle(lang: AppLanguage): String = localizedTitle?.get(lang) ?: title
    fun displaySubtitle(lang: AppLanguage): String = localizedSubtitle?.get(lang) ?: subtitle
    fun displayVoice(lang: AppLanguage): String = localizedVoice?.get(lang) ?: voiceInstruction
}

data class YogaRoutine(
    val id: String,
    val category: RoutineCategory,
    val title: String,
    val shortTitle: String,
    val audienceTag: String,
    val description: String,
    val totalDurationSeconds: Int,
    val steps: List<YogaStep>,
    val isPrimaryDaily: Boolean = false,
    val localizedTitle: LocalizedText? = null,
    val localizedShortTitle: LocalizedText? = null,
    val localizedAudience: LocalizedText? = null,
    val localizedDescription: LocalizedText? = null
) {
    fun displayTitle(lang: AppLanguage): String = localizedTitle?.get(lang) ?: title
    fun displayShortTitle(lang: AppLanguage): String = localizedShortTitle?.get(lang) ?: shortTitle
    fun displayAudience(lang: AppLanguage): String = localizedAudience?.get(lang) ?: audienceTag
    fun displayDescription(lang: AppLanguage): String = localizedDescription?.get(lang) ?: description
}

data class MarathiSubhashit(
    val text: String,
    val meaning: String,
    val localizedText: LocalizedText? = null,
    val localizedMeaning: LocalizedText? = null
) {
    fun displayText(lang: AppLanguage): String = localizedText?.get(lang) ?: text
    fun displayMeaning(lang: AppLanguage): String = localizedMeaning?.get(lang) ?: meaning
}

enum class VoiceSupportStatus {
    INITIALIZING,
    AI_READY,
    AI_PREPARING,
    AI_SPEAKING,
    AI_ERROR,
    MARATHI_READY,
    FALLBACK_INDIAN_READY,
    UNAVAILABLE
}

enum class MeditationMusicTrack(
    val code: String,
    val titleMr: String,
    val titleHi: String,
    val titleEn: String,
    val subtitleMr: String,
    val subtitleHi: String,
    val subtitleEn: String
) {
    OM_DRONE(
        code = "om",
        titleMr = "ॐ नाद (136 Hz)",
        titleHi = "ॐ नाद (136 Hz)",
        titleEn = "Om Resonance (136 Hz)",
        subtitleMr = "खोल ध्यान व प्राणायामासाठी ॐ ध्वनी",
        subtitleHi = "गहरे ध्यान व प्राणायाम हेतु ॐ ध्वनि",
        subtitleEn = "Deep cosmic Om drone for pranayama"
    ),
    GENTLE_RAIN(
        code = "rain",
        titleMr = "शांत पाऊस व वारा",
        titleHi = "शांत बारिश व हवा",
        titleEn = "Gentle Rain & Breeze",
        subtitleMr = "निसर्गरम्य हलक्या पावसाचा आवाज",
        subtitleHi = "मन को शांत करने वाली हल्की बारिश",
        subtitleEn = "Soothing soft rain ambient soundscape"
    ),
    SINGING_BOWLS(
        code = "bowls",
        titleMr = "तिबेटी सिंगिंग बाउल्स",
        titleHi = "तिब्बती सिंगिंग बाउल्स",
        titleEn = "Tibetan Singing Bowls",
        subtitleMr = "सकारात्मक ऊर्जा व मानसिक शांतता",
        subtitleHi = "सकारात्मक ऊर्जा व मानसिक शांति",
        subtitleEn = "Warm resonant harmonic bowl swells"
    );

    fun title(lang: AppLanguage): String = when (lang) {
        AppLanguage.MARATHI -> titleMr
        AppLanguage.HINDI -> titleHi
        AppLanguage.ENGLISH -> titleEn
    }

    fun subtitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.MARATHI -> subtitleMr
        AppLanguage.HINDI -> subtitleHi
        AppLanguage.ENGLISH -> subtitleEn
    }

    companion object {
        fun fromCode(code: String?): MeditationMusicTrack {
            return entries.firstOrNull { it.code == code } ?: OM_DRONE
        }
    }
}

enum class YogaGoal(
    val code: String,
    val titleMr: String,
    val titleHi: String,
    val titleEn: String,
    val descMr: String,
    val descHi: String,
    val descEn: String
) {
    WEIGHT_LOSS(
        code = "weight_loss",
        titleMr = "वजन कमी करा",
        titleHi = "वज़न घटाएं",
        titleEn = "Weight Loss",
        descMr = "पोटाची चरबी कमी करा व स्टॅमिना वाढवा",
        descHi = "पेट की चर्बी कम करें व ऊर्जा बढ़ाएं",
        descEn = "Burn calories & boost metabolism"
    ),
    BACK_PAIN(
        code = "back_pain",
        titleMr = "पाठ व कंबरदुखी",
        titleHi = "कमर व पीठ दर्द",
        titleEn = "Back Pain Relief",
        descMr = "मजबूत पाठीचा कणा व लवचिकता",
        descHi = "रीढ़ की मजबूती व लचीलापन",
        descEn = "Gentle spine relief & posture"
    ),
    STRESS_RELIEF(
        code = "stress_relief",
        titleMr = "ताणमुक्ती व शांत झोप",
        titleHi = "तनाव मुक्ति व गहरी नींद",
        titleEn = "Stress & Calm Sleep",
        descMr = "प्राणायाम व ध्यानाने मन शांत करा",
        descHi = "प्राणायाम व ध्यान से मन शांत करें",
        descEn = "Pranayama & deep relaxation"
    ),
    DAILY_FITNESS(
        code = "daily_fitness",
        titleMr = "दररोजचे आरोग्य",
        titleHi = "दैनिक स्वास्थ्य",
        titleEn = "Daily Fitness",
        descMr = "संपूर्ण शरीर ऊर्जा व संतुलन",
        descHi = "संपूर्ण शरीर ऊर्जा व संतुलन",
        descEn = "Balanced energy & flexibility"
    ),
    SENIOR_CARE(
        code = "senior_care",
        titleMr = "सौम्य सांधे व ज्येष्ठ योग",
        titleHi = "सरल जोड़ व वरिष्ठ योग",
        titleEn = "Gentle Senior Care",
        descMr = "खुर्ची योग व हलके सांधे व्यायाम",
        descHi = "कुर्सी योग व हल्के जोड़ व्यायाम",
        descEn = "Chair-assisted gentle mobility"
    );

    fun title(lang: AppLanguage): String = when (lang) {
        AppLanguage.MARATHI -> titleMr
        AppLanguage.HINDI -> titleHi
        AppLanguage.ENGLISH -> titleEn
    }

    fun description(lang: AppLanguage): String = when (lang) {
        AppLanguage.MARATHI -> descMr
        AppLanguage.HINDI -> descHi
        AppLanguage.ENGLISH -> descEn
    }

    companion object {
        fun fromCode(code: String?): YogaGoal =
            entries.firstOrNull { it.code == code } ?: DAILY_FITNESS
    }
}

enum class HealthCondition(
    val code: String,
    val titleMr: String,
    val titleHi: String,
    val titleEn: String,
    val noteMr: String,
    val noteHi: String,
    val noteEn: String
) {
    KNEE_PAIN(
        code = "knee_pain",
        titleMr = "गुडघेदुखी",
        titleHi = "घुटनों का दर्द",
        titleEn = "Knee Pain",
        noteMr = "वज्रासन व मंडूकासन वगळले जातील",
        noteHi = "वज्रासन व मंडूकासन हटाए जाएंगे",
        noteEn = "Skips kneeling poses"
    ),
    BACK_PAIN(
        code = "back_pain",
        titleMr = "कंबरदुखी",
        titleHi = "कमर दर्द",
        titleEn = "Back Injury",
        noteMr = "तीव्र पुढे वाकण्याची आसने वगळली जातील",
        noteHi = "गहरे झुकने वाले आसन हटाए जाएंगे",
        noteEn = "Skips intense bends"
    ),
    HIGH_BP(
        code = "high_bp",
        titleMr = "उच्च रक्तदाब (BP)",
        titleHi = "उच्च रक्तचाप (BP)",
        titleEn = "High BP",
        noteMr = "वेगवान श्वास व सूर्य नमस्कार सौम्य केले जातील",
        noteHi = "तेज़ श्वास व सूर्य नमस्कार सौम्य होंगे",
        noteEn = "Skips forceful breathwork"
    ),
    PREGNANCY(
        code = "pregnancy",
        titleMr = "गर्भधारणा",
        titleHi = "गर्भावस्था",
        titleEn = "Pregnancy",
        noteMr = "फक्त सौम्य व सुरक्षित बसून आसने",
        noteHi = "केवल सौम्य व सुरक्षित बैठे आसन",
        noteEn = "Gentle seated poses only"
    );

    fun title(lang: AppLanguage): String = when (lang) {
        AppLanguage.MARATHI -> titleMr
        AppLanguage.HINDI -> titleHi
        AppLanguage.ENGLISH -> titleEn
    }

    fun note(lang: AppLanguage): String = when (lang) {
        AppLanguage.MARATHI -> noteMr
        AppLanguage.HINDI -> noteHi
        AppLanguage.ENGLISH -> noteEn
    }

    companion object {
        fun fromCode(code: String?): HealthCondition? =
            entries.firstOrNull { it.code == code }
    }
}

data class WeightEntry(
    val dateKey: String,
    val weightKg: Float
)

enum class HomeTab {
    HOME,
    PLANS,
    PROGRESS,
    PROFILE
}

enum class AppThemeMode(val code: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromCode(code: String?): AppThemeMode {
            return entries.firstOrNull { it.code == code } ?: LIGHT
        }
    }
}

data class UserProgress(
    val streakDays: Int = 0,
    val lastCompletedDate: String = "",
    val totalSessions: Int = 0,
    val totalMinutesPracticed: Int = 0,
    val voiceEnabled: Boolean = true,
    val bellEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val musicTrack: MeditationMusicTrack = MeditationMusicTrack.OM_DRONE,
    val musicVolume: Float = 0.65f,
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,
    val customGifPaths: Map<String, String> = emptyMap(),
    val completedToday: Boolean = false,
    // User profile & personalization
    val userName: String = "",
    val userAge: Int = 0,
    val userGoal: YogaGoal = YogaGoal.DAILY_FITNESS,
    val healthConditions: Set<HealthCondition> = emptySet(),
    val userAvatarPath: String = "",
    val selectedLanguage: AppLanguage = AppLanguage.MARATHI,
    val voiceGender: VoiceGender = VoiceGender.FEMALE,
    val onboardingCompleted: Boolean = false,
    // 30-day plan & wellness tracking
    val completedPlanDays: Set<Int> = emptySet(),
    val completedDateKeys: Set<String> = emptySet(),
    val totalCaloriesBurned: Int = 0,
    val heightCm: Int = 0,
    val weightKg: Float = 0f,
    val targetWeightKg: Float = 0f,
    val weightHistory: List<WeightEntry> = emptyList(),
    val waterGlassesToday: Int = 0,
    val waterGoalGlasses: Int = 8,
    // Sequential continuous task queue (auto-plays routines one after another)
    val autoQueueRoutineIds: List<String> = AutoQueuePresets.defaultIds,
    val autoQueueLoopEnabled: Boolean = false,
    val autoQueueRestSeconds: Int = 10,
    // Daily yoga reminder alarm
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 6,
    val reminderMinute: Int = 0
) {
    val nextPlanDay: Int
        get() = (1..30).firstOrNull { it !in completedPlanDays } ?: 30

    val bmiValue: Float?
        get() = if (heightCm in 100..230 && weightKg in 25f..250f) {
            val hMeters = heightCm / 100f
            weightKg / (hMeters * hMeters)
        } else {
            null
        }

    fun bmiLabel(lang: AppLanguage): String {
        val bmi = bmiValue ?: return when (lang) {
            AppLanguage.MARATHI -> "उंची व वजन नोंदवा"
            AppLanguage.HINDI -> "लंबाई व वज़न जोड़ें"
            AppLanguage.ENGLISH -> "Log height & weight"
        }
        return when {
            bmi < 18.5f -> when (lang) {
                AppLanguage.MARATHI -> "कमी वजन"
                AppLanguage.HINDI -> "कम वज़न"
                AppLanguage.ENGLISH -> "Underweight"
            }
            bmi < 25f -> when (lang) {
                AppLanguage.MARATHI -> "निरोगी वजन"
                AppLanguage.HINDI -> "सामान्य स्वस्थ"
                AppLanguage.ENGLISH -> "Healthy"
            }
            bmi < 30f -> when (lang) {
                AppLanguage.MARATHI -> "जास्त वजन"
                AppLanguage.HINDI -> "थोड़ा बढ़ा हुआ"
                AppLanguage.ENGLISH -> "Overweight"
            }
            else -> when (lang) {
                AppLanguage.MARATHI -> "स्थूलता (काळजी घ्या)"
                AppLanguage.HINDI -> "मोटापा (ध्यान दें)"
                AppLanguage.ENGLISH -> "Obese"
            }
        }
    }
}

data class AutoQueuePreset(
    val id: String,
    val titleMr: String,
    val titleHi: String,
    val titleEn: String,
    val routineIds: List<String>
) {
    fun title(lang: AppLanguage): String = when (lang) {
        AppLanguage.MARATHI -> titleMr
        AppLanguage.HINDI -> titleHi
        AppLanguage.ENGLISH -> titleEn
    }
}

object AutoQueuePresets {
    val defaultIds: List<String> = listOf(
        "ramdev_sukshma_10",
        "daily_20",
        "ramdev_pranayama_15"
    )

    val all: List<AutoQueuePreset> = listOf(
        AutoQueuePreset(
            id = "preset_morning_full",
            titleMr = "संपूर्ण सकाळचा क्रम",
            titleHi = "संपूर्ण सुबह की श्रृंखला",
            titleEn = "Full Morning Flow",
            routineIds = listOf("ramdev_sukshma_10", "daily_20", "ramdev_pranayama_15")
        ),
        AutoQueuePreset(
            id = "preset_weight_loss",
            titleMr = "वजन कमी मालिका",
            titleHi = "वज़न घटाने की श्रृंखला",
            titleEn = "Weight Loss Circuit",
            routineIds = listOf("ramdev_sukshma_10", "weight_loss_15", "ramdev_pranayama_15")
        ),
        AutoQueuePreset(
            id = "preset_relief_calm",
            titleMr = "पाठदुखी व शांतता",
            titleHi = "कमर दर्द व शांति",
            titleEn = "Relief & Calm Flow",
            routineIds = listOf("back_pain_10", "senior_chair_10", "ramdev_pranayama_15")
        )
    )
}
