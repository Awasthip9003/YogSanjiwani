package com.example.data

/**
 * Down Dog-style customizable practice configuration allowing every practitioner
 * to tailor duration, difficulty, pace, body focus, voice density, and excluded poses.
 */
enum class YogaLevel(val label: LocalizedText) {
    BEGINNER(LocalizedText("नवीन", "नया", "Beginner")),
    INTERMEDIATE(LocalizedText("मध्यम", "मध्यम", "Intermediate")),
    ADVANCED(LocalizedText("प्रगत", "उन्नत", "Advanced"))
}

enum class YogaPace(val speed: Float, val label: LocalizedText) {
    GENTLE(0.85f, LocalizedText("सौम्य", "धीमी", "Gentle")),
    NORMAL(1.0f, LocalizedText("सामान्य", "सामान्य", "Normal")),
    BRISK(1.15f, LocalizedText("वेगवान", "तेज़", "Brisk"))
}

enum class YogaBoostFocus(val label: LocalizedText) {
    FULL_BODY(LocalizedText("संपूर्ण शरीर", "पूरा शरीर", "Full Body")),
    WEIGHT_LOSS(LocalizedText("वजन कमी करा", "वज़न घटाएं", "Weight Loss")),
    RAMDEV_DAILY(LocalizedText("रामदेव दैनिक", "रामदेव दैनिक", "Ramdev Daily")),
    BACK_RELIEF(LocalizedText("पाठ व कंबर", "कमर राहत", "Back Relief")),
    DIGESTION_SUGAR(LocalizedText("पचन व मधुमेह", "पाचन व शुगर", "Digestion")),
    STRESS_BREATH(LocalizedText("ताणमुक्ती व श्वास", "तनाव मुक्ति", "Calm & Breath")),
    CHAIR_SENIOR(LocalizedText("खुर्ची योग", "कुर्सी योग", "Chair Yoga"))
}

enum class InstructionLevel(val label: LocalizedText) {
    FULL(LocalizedText("सविस्तर आवाज", "पूर्ण मार्गदर्शन", "Full Voice")),
    MINIMAL(LocalizedText("कमी सूचना", "कम सूचनाएं", "Minimal")),
    SILENT_CHIMES(LocalizedText("फक्त साऊंड/बेल", "सिर्फ साउंड/बेल", "Chimes Only"))
}

data class PracticeBuilderConfig(
    val durationMinutes: Int = 20,
    val level: YogaLevel = YogaLevel.BEGINNER,
    val pace: YogaPace = YogaPace.NORMAL,
    val boost: YogaBoostFocus = YogaBoostFocus.FULL_BODY,
    val instructionLevel: InstructionLevel = InstructionLevel.FULL,
    val excludedStepIds: Set<String> = emptySet()
) {
    companion object {
        val durationOptions = listOf(5, 10, 15, 20, 30)
    }
}

object PracticeSequenceGenerator {

    fun buildCustomRoutine(
        config: PracticeBuilderConfig,
        language: AppLanguage
    ): YogaRoutine {
        val dailySteps = YogaRoutinesRepository.findRoutineById("daily_20").steps
        val backSteps = YogaRoutinesRepository.findRoutineById("back_pain_10").steps
        val chairSteps = YogaRoutinesRepository.findRoutineById("senior_chair_10").steps
        val ramdevPranayamaSteps = YogaRoutinesRepository.findRoutineById("ramdev_pranayama_15").steps
        val ramdevSukshmaSteps = YogaRoutinesRepository.findRoutineById("ramdev_sukshma_10").steps

        val weightLossSteps = YogaRoutinesRepository.findRoutineById("weight_loss_15").steps

        val tadasana = dailySteps.first { it.id == "asana_1_tadasana" }
        val bhujangasana = dailySteps.first { it.id == "asana_2_bhujangasana" }
        val vajrasana = dailySteps.first { it.id == "asana_3_vajrasana" }
        val mandukasana = dailySteps.first { it.id == "asana_4_mandukasana" }
        val pranayama = dailySteps.first { it.id == "asana_5_anulom_vilom" }
        val shavasana = dailySteps.first { it.id == "asana_6_shavasana" }

        val rawSequence: List<YogaStep> = when (config.boost) {
            YogaBoostFocus.FULL_BODY -> listOf(
                tadasana, bhujangasana, vajrasana, mandukasana, pranayama, shavasana
            )
            YogaBoostFocus.WEIGHT_LOSS -> weightLossSteps
            YogaBoostFocus.RAMDEV_DAILY -> listOf(
                ramdevSukshmaSteps.first(),
                ramdevPranayamaSteps[0], // Bhastrika
                ramdevPranayamaSteps[1], // Kapalbhati
                ramdevPranayamaSteps[2], // Anulom-Vilom
                ramdevPranayamaSteps[3], // Bhramari
                ramdevPranayamaSteps[4]  // Udgeeth Meditation
            )
            YogaBoostFocus.BACK_RELIEF -> listOf(
                backSteps.first(), bhujangasana, tadasana, vajrasana, backSteps.last()
            )
            YogaBoostFocus.DIGESTION_SUGAR -> listOf(
                tadasana, vajrasana, mandukasana, bhujangasana, pranayama, shavasana
            )
            YogaBoostFocus.STRESS_BREATH -> listOf(
                vajrasana, tadasana, pranayama, shavasana
            )
            YogaBoostFocus.CHAIR_SENIOR -> chairSteps
        }

        // Apply Down Dog pose exclusions while always keeping at least 2 poses safely
        val filtered = rawSequence.filterNot { it.id in config.excludedStepIds }
        val finalBaseSteps = if (filtered.size >= 2) filtered else rawSequence

        // Scale pose durations cleanly to match exact target durationMinutes
        val totalSeconds = (config.durationMinutes.coerceIn(5, 30)) * 60
        val baseWeights = finalBaseSteps.map { step ->
            when {
                config.boost == YogaBoostFocus.STRESS_BREATH && step.hasBreathingGuide -> 2.0f
                config.boost == YogaBoostFocus.STRESS_BREATH && step.animationType == YogaAnimationType.SHAVASANA -> 1.5f
                config.boost == YogaBoostFocus.BACK_RELIEF && step.animationType == YogaAnimationType.ASANA_FLOW -> 1.7f
                config.boost == YogaBoostFocus.DIGESTION_SUGAR && step.animationType == YogaAnimationType.MANDUKASANA -> 1.6f
                step.hasBreathingGuide -> 1.45f
                step.animationType == YogaAnimationType.SHAVASANA -> 0.9f
                else -> 1.0f
            }
        }
        val weightSum = baseWeights.sum().coerceAtLeast(1f)
        var allocated = 0
        val scaledSteps = finalBaseSteps.mapIndexed { idx, step ->
            val seconds = if (idx == finalBaseSteps.lastIndex) {
                (totalSeconds - allocated).coerceAtLeast(45)
            } else {
                val raw = (totalSeconds * (baseWeights[idx] / weightSum)).toInt()
                // Snap cleanly to 15-second intervals
                (((raw + 7) / 15) * 15).coerceAtLeast(45)
            }
            allocated += seconds
            val levelTag = config.level.label.get(language)
            step.copy(
                stepNumber = idx + 1,
                durationSeconds = seconds,
                subtitle = "${step.displaySubtitle(language)} • $levelTag",
                localizedSubtitle = LocalizedText(
                    mr = "${step.displaySubtitle(AppLanguage.MARATHI)} • ${config.level.label.mr}",
                    hi = "${step.displaySubtitle(AppLanguage.HINDI)} • ${config.level.label.hi}",
                    en = "${step.displaySubtitle(AppLanguage.ENGLISH)} • ${config.level.label.en}"
                )
            )
        }

        val actualTotal = scaledSteps.sumOf { it.durationSeconds }
        val boostNameMr = config.boost.label.mr
        val boostNameHi = config.boost.label.hi
        val boostNameEn = config.boost.label.en

        return YogaRoutine(
            id = "custom_downdog_${config.boost.name.lowercase()}_${config.durationMinutes}",
            category = when (config.boost) {
                YogaBoostFocus.WEIGHT_LOSS -> RoutineCategory.WEIGHT_LOSS
                YogaBoostFocus.BACK_RELIEF -> RoutineCategory.BACK_PAIN
                YogaBoostFocus.DIGESTION_SUGAR -> RoutineCategory.DIABETES_BP
                YogaBoostFocus.CHAIR_SENIOR -> RoutineCategory.SENIOR_CHAIR
                else -> RoutineCategory.DAILY_COMPLETE
            },
            title = "$boostNameMr (${config.durationMinutes} मि.)",
            shortTitle = boostNameMr,
            audienceTag = "${config.level.label.mr} • ${config.pace.label.mr}",
            description = "${config.instructionLevel.label.mr} • ${scaledSteps.size} आसने",
            totalDurationSeconds = actualTotal,
            steps = scaledSteps,
            isPrimaryDaily = false,
            localizedTitle = LocalizedText(
                mr = "$boostNameMr (${UiStrings.forLanguage(AppLanguage.MARATHI).formatDigits(config.durationMinutes, AppLanguage.MARATHI)} मि.)",
                hi = "$boostNameHi (${UiStrings.forLanguage(AppLanguage.HINDI).formatDigits(config.durationMinutes, AppLanguage.HINDI)} मि.)",
                en = "$boostNameEn (${config.durationMinutes} Min)"
            ),
            localizedShortTitle = config.boost.label,
            localizedAudience = LocalizedText(
                mr = "${config.level.label.mr} • ${config.pace.label.mr}",
                hi = "${config.level.label.hi} • ${config.pace.label.hi}",
                en = "${config.level.label.en} • ${config.pace.label.en}"
            ),
            localizedDescription = LocalizedText(
                mr = "${config.instructionLevel.label.mr} • ${UiStrings.forLanguage(AppLanguage.MARATHI).formatDigits(scaledSteps.size, AppLanguage.MARATHI)} आसने",
                hi = "${config.instructionLevel.label.hi} • ${UiStrings.forLanguage(AppLanguage.HINDI).formatDigits(scaledSteps.size, AppLanguage.HINDI)} आसन",
                en = "${config.instructionLevel.label.en} • ${scaledSteps.size} poses"
            )
        )
    }

    /**
     * Generates a smart age-safe and goal-specific PracticeBuilderConfig from onboarding input.
     */
    fun recommendConfigForUser(age: Int, goal: YogaGoal): PracticeBuilderConfig {
        val safeAge = age.coerceIn(10, 100)
        val isSenior = safeAge >= 55 || goal == YogaGoal.SENIOR_CARE
        val isMiddleAge = safeAge in 40..54

        val boost = when {
            goal == YogaGoal.SENIOR_CARE -> YogaBoostFocus.CHAIR_SENIOR
            goal == YogaGoal.WEIGHT_LOSS && safeAge >= 60 -> YogaBoostFocus.RAMDEV_DAILY
            goal == YogaGoal.WEIGHT_LOSS -> YogaBoostFocus.WEIGHT_LOSS
            goal == YogaGoal.BACK_PAIN -> YogaBoostFocus.BACK_RELIEF
            goal == YogaGoal.STRESS_RELIEF -> YogaBoostFocus.STRESS_BREATH
            else -> YogaBoostFocus.FULL_BODY
        }
        val duration = when {
            isSenior -> 10
            goal == YogaGoal.WEIGHT_LOSS && safeAge < 40 -> 20
            goal == YogaGoal.WEIGHT_LOSS -> 15
            goal == YogaGoal.BACK_PAIN -> 10
            goal == YogaGoal.STRESS_RELIEF -> 15
            isMiddleAge -> 15
            else -> 20
        }
        val pace = when {
            isSenior -> YogaPace.GENTLE
            goal == YogaGoal.WEIGHT_LOSS && safeAge < 38 -> YogaPace.BRISK
            goal == YogaGoal.STRESS_RELIEF -> YogaPace.GENTLE
            else -> YogaPace.NORMAL
        }
        val level = when {
            isSenior -> YogaLevel.BEGINNER
            goal == YogaGoal.WEIGHT_LOSS && safeAge < 40 -> YogaLevel.INTERMEDIATE
            else -> YogaLevel.BEGINNER
        }

        return PracticeBuilderConfig(
            durationMinutes = duration,
            level = level,
            pace = pace,
            boost = boost,
            instructionLevel = InstructionLevel.FULL
        )
    }

    /**
     * Builds a named, personalized course tailored to the user's name, age, and primary yoga goal.
     */
    fun buildPersonalizedCourse(
        userName: String,
        age: Int,
        goal: YogaGoal,
        language: AppLanguage
    ): YogaRoutine {
        val config = recommendConfigForUser(age, goal)
        val base = buildCustomRoutine(config, language)
        val cleanName = userName.trim()
        val ageBadgeMr = if (age > 0) "वय ${UiStrings.forLanguage(AppLanguage.MARATHI).formatDigits(age, AppLanguage.MARATHI)}" else ""
        val ageBadgeHi = if (age > 0) "आयु ${UiStrings.forLanguage(AppLanguage.HINDI).formatDigits(age, AppLanguage.HINDI)}" else ""
        val ageBadgeEn = if (age > 0) "Age $age" else ""
        val prefixMr = if (cleanName.isNotBlank()) "$cleanName यांचा " else "तुमचा "
        val prefixHi = if (cleanName.isNotBlank()) "$cleanName का " else "आपका "
        val prefixEn = if (cleanName.isNotBlank()) "$cleanName's " else "Your "
        return base.copy(
            id = "personal_course_${goal.code}",
            title = "$prefixMr${goal.titleMr} कोर्स",
            localizedTitle = LocalizedText(
                mr = "$prefixMr${goal.titleMr} कोर्स",
                hi = "$prefixHi${goal.titleHi} कोर्स",
                en = "$prefixEn${goal.titleEn} Plan"
            ),
            localizedAudience = LocalizedText(
                mr = listOf(ageBadgeMr, config.pace.label.mr, "${UiStrings.forLanguage(AppLanguage.MARATHI).formatDigits(config.durationMinutes, AppLanguage.MARATHI)} मि.").filter { it.isNotBlank() }.joinToString(" • "),
                hi = listOf(ageBadgeHi, config.pace.label.hi, "${UiStrings.forLanguage(AppLanguage.HINDI).formatDigits(config.durationMinutes, AppLanguage.HINDI)} मि.").filter { it.isNotBlank() }.joinToString(" • "),
                en = listOf(ageBadgeEn, config.pace.label.en, "${config.durationMinutes} Min").filter { it.isNotBlank() }.joinToString(" • ")
            )
        )
    }
}
