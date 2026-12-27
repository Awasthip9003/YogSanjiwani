package com.example.data

import kotlin.math.roundToInt

/**
 * Represents a single day inside the user's progressive 30-day yoga plan.
 */
data class PlanDayItem(
    val dayNumber: Int,
    val weekNumber: Int,
    val title: LocalizedText,
    val focusLabel: LocalizedText,
    val durationMinutes: Int,
    val isRestDay: Boolean
)

/**
 * Central engine for:
 * 1. Health safety filtering (knees, back injury, high BP, pregnancy)
 * 2. In-player safe pose swapping
 * 3. MET-based offline calorie estimation
 * 4. 30-day progressive goal-based plan generation
 */
object WellnessPlanGenerator {

    fun isStepSafe(step: YogaStep, conditions: Set<HealthCondition>): Boolean {
        if (conditions.isEmpty()) return true
        val type = step.animationType
        return conditions.all { condition ->
            when (condition) {
                HealthCondition.KNEE_PAIN ->
                    type != YogaAnimationType.VAJRASANA && type != YogaAnimationType.MANDUKASANA
                HealthCondition.BACK_PAIN ->
                    type != YogaAnimationType.MANDUKASANA && type != YogaAnimationType.SURYA_NAMASKAR
                HealthCondition.HIGH_BP ->
                    type != YogaAnimationType.KAPALBHATI && type != YogaAnimationType.SURYA_NAMASKAR
                HealthCondition.PREGNANCY ->
                    type != YogaAnimationType.ASANA_FLOW &&
                        type != YogaAnimationType.MANDUKASANA &&
                        type != YogaAnimationType.KAPALBHATI &&
                        type != YogaAnimationType.SURYA_NAMASKAR
            }
        }
    }

    private fun safeFallbackSteps(): List<YogaStep> {
        val chair = YogaRoutinesRepository.findRoutineById("senior_chair_10").steps
        val daily = YogaRoutinesRepository.findRoutineById("daily_20").steps
        val pranayama = daily.first { it.id == "asana_5_anulom_vilom" }
        val shavasana = daily.first { it.id == "asana_6_shavasana" }
        val chairMobility = chair.first()
        return listOf(chairMobility, pranayama, shavasana)
    }

    /**
     * Filters out poses unsuitable for the user's health conditions and smoothly substitutes
     * safe seated/breathing alternatives so the routine stays complete and gentle.
     */
    fun filterRoutineForSafety(
        routine: YogaRoutine,
        conditions: Set<HealthCondition>,
        language: AppLanguage
    ): Pair<YogaRoutine, Int> {
        if (conditions.isEmpty()) return routine to 0
        val fallbacks = safeFallbackSteps()
        var replacedCount = 0
        val usedIds = mutableSetOf<String>()

        val safeSteps = routine.steps.mapIndexed { idx, step ->
            if (isStepSafe(step, conditions)) {
                usedIds.add(step.id)
                step.copy(stepNumber = idx + 1)
            } else {
                replacedCount++
                val replacement = fallbacks.firstOrNull { it.id !in usedIds } ?: fallbacks.last()
                usedIds.add(replacement.id)
                replacement.copy(
                    stepNumber = idx + 1,
                    durationSeconds = step.durationSeconds,
                    localizedSubtitle = LocalizedText(
                        mr = "सुरक्षित पर्याय • ${replacement.displaySubtitle(AppLanguage.MARATHI)}",
                        hi = "सुरक्षित विकल्प • ${replacement.displaySubtitle(AppLanguage.HINDI)}",
                        en = "Safe swap • ${replacement.displaySubtitle(AppLanguage.ENGLISH)}"
                    )
                )
            }
        }

        if (replacedCount == 0) return routine to 0
        val safeNote = when (language) {
            AppLanguage.MARATHI -> " • आरोग्य सुरक्षित"
            AppLanguage.HINDI -> " • स्वास्थ्य सुरक्षित"
            AppLanguage.ENGLISH -> " • Safety filtered"
        }
        return routine.copy(
            steps = safeSteps,
            audienceTag = routine.audienceTag + safeNote,
            localizedAudience = LocalizedText(
                mr = routine.displayAudience(AppLanguage.MARATHI) + " • सुरक्षित",
                hi = routine.displayAudience(AppLanguage.HINDI) + " • सुरक्षित",
                en = routine.displayAudience(AppLanguage.ENGLISH) + " • Safe"
            )
        ) to replacedCount
    }

    /**
     * Returns safe alternative poses the user can swap into the active player slot.
     */
    fun findSwapAlternatives(
        currentStep: YogaStep,
        conditions: Set<HealthCondition>
    ): List<YogaStep> {
        val seenTypes = mutableSetOf(currentStep.animationType)
        val seenIds = mutableSetOf(currentStep.id)
        val candidates = mutableListOf<YogaStep>()

        YogaRoutinesRepository.allRoutines.forEach { routine ->
            routine.steps.forEach { candidate ->
                if (candidate.id !in seenIds &&
                    candidate.animationType !in seenTypes &&
                    isStepSafe(candidate, conditions)
                ) {
                    seenIds.add(candidate.id)
                    seenTypes.add(candidate.animationType)
                    candidates.add(candidate)
                }
            }
        }
        return candidates.take(8)
    }

    /**
     * Estimates calories burned offline using standard yoga MET values and user weight.
     */
    fun estimateCalories(
        routine: YogaRoutine,
        weightKg: Float,
        durationSeconds: Int = routine.totalDurationSeconds
    ): Int {
        val effectiveWeight = if (weightKg in 30f..220f) weightKg else 65f
        val met = when (routine.category) {
            RoutineCategory.WEIGHT_LOSS -> 5.8f
            RoutineCategory.DAILY_COMPLETE -> 3.8f
            RoutineCategory.BACK_PAIN -> 3.2f
            RoutineCategory.DIABETES_BP -> 3.0f
            RoutineCategory.SENIOR_CHAIR -> 2.6f
        }
        val hours = durationSeconds.coerceAtLeast(30) / 3600f
        return (met * effectiveWeight * hours).roundToInt().coerceAtLeast(1)
    }

    fun estimateStepCaloriesPerMinute(category: RoutineCategory, weightKg: Float): Float {
        val effectiveWeight = if (weightKg in 30f..220f) weightKg else 65f
        val met = when (category) {
            RoutineCategory.WEIGHT_LOSS -> 5.8f
            RoutineCategory.DAILY_COMPLETE -> 3.8f
            RoutineCategory.BACK_PAIN -> 3.2f
            RoutineCategory.DIABETES_BP -> 3.0f
            RoutineCategory.SENIOR_CHAIR -> 2.6f
        }
        return (met * effectiveWeight) / 60f
    }

    /**
     * Builds a motivating 30-day progressive plan divided into 4 weeks.
     */
    fun build30DayPlan(goal: YogaGoal, age: Int): List<PlanDayItem> {
        val baseMinutes = PracticeSequenceGenerator.recommendConfigForUser(age, goal).durationMinutes
        val isSenior = age >= 55 || goal == YogaGoal.SENIOR_CARE

        return (1..30).map { day ->
            val week = ((day - 1) / 7 + 1).coerceIn(1, 4)
            val isRestDay = day % 7 == 0
            val duration = when {
                isRestDay -> 8
                week == 1 -> (baseMinutes - 3).coerceAtLeast(8)
                week == 2 -> baseMinutes
                week == 3 -> if (isSenior) baseMinutes else (baseMinutes + 3).coerceAtMost(28)
                else -> if (isSenior) baseMinutes + 2 else (baseMinutes + 5).coerceAtMost(30)
            }
            val title = when {
                isRestDay -> LocalizedText(
                    mr = "विश्रांती व शांत श्वास",
                    hi = "विश्राम व शांत श्वास",
                    en = "Rest & Calm Breath"
                )
                week == 1 -> LocalizedText(
                    mr = "पाया व सवय (आठवडा १)",
                    hi = "नींव व आदत (सप्ताह १)",
                    en = "Foundation Flow"
                )
                week == 2 -> LocalizedText(
                    mr = "नियमित शक्ती व लवचिकता",
                    hi = "नियमित शक्ति व लचीलापन",
                    en = "Steady Strength"
                )
                week == 3 -> LocalizedText(
                    mr = "ऊर्जा व सहनशक्ती वाढ",
                    hi = "ऊर्जा व सहनशक्ति वृद्धि",
                    en = "Energy & Stamina"
                )
                else -> LocalizedText(
                    mr = "पूर्ण परिणाम व समतोल",
                    hi = "पूर्ण परिणाम व संतुलन",
                    en = "Mastery & Balance"
                )
            }
            val focus = if (isRestDay) {
                LocalizedText("प्राणायाम व विश्रांती", "प्राणायाम व विश्राम", "Recovery & Breath")
            } else {
                LocalizedText(goal.titleMr, goal.titleHi, goal.titleEn)
            }
            PlanDayItem(
                dayNumber = day,
                weekNumber = week,
                title = title,
                focusLabel = focus,
                durationMinutes = duration,
                isRestDay = isRestDay
            )
        }
    }

    /**
     * Generates a safe, duration-scaled routine for a specific day (1..30) in the plan.
     */
    fun buildRoutineForPlanDay(
        dayNumber: Int,
        userName: String,
        age: Int,
        goal: YogaGoal,
        conditions: Set<HealthCondition>,
        language: AppLanguage
    ): YogaRoutine {
        val planDay = build30DayPlan(goal, age).firstOrNull { it.dayNumber == dayNumber }
            ?: build30DayPlan(goal, age).first()

        val baseConfig = PracticeSequenceGenerator.recommendConfigForUser(age, goal)
        val dayConfig = if (planDay.isRestDay) {
            baseConfig.copy(
                boost = YogaBoostFocus.STRESS_BREATH,
                durationMinutes = planDay.durationMinutes,
                pace = YogaPace.GENTLE,
                level = YogaLevel.BEGINNER
            )
        } else {
            val nextLevel = if (dayNumber >= 15 && age < 55 && goal == YogaGoal.WEIGHT_LOSS) {
                YogaLevel.INTERMEDIATE
            } else {
                baseConfig.level
            }
            baseConfig.copy(
                durationMinutes = planDay.durationMinutes,
                level = nextLevel
            )
        }

        val raw = PracticeSequenceGenerator.buildCustomRoutine(dayConfig, language)
        val (safeRoutine, _) = filterRoutineForSafety(raw, conditions, language)
        val sMr = UiStrings.forLanguage(AppLanguage.MARATHI)
        val sHi = UiStrings.forLanguage(AppLanguage.HINDI)
        val cleanName = userName.trim()
        val namePrefixMr = if (cleanName.isNotBlank()) "$cleanName • " else ""

        return safeRoutine.copy(
            id = "plan_day_${dayNumber}_${goal.code}",
            category = if (planDay.isRestDay) RoutineCategory.DIABETES_BP else raw.category,
            title = "${namePrefixMr}दिवस ${sMr.formatDigits(dayNumber, AppLanguage.MARATHI)} • ${planDay.focusLabel.mr}",
            localizedTitle = LocalizedText(
                mr = "${namePrefixMr}दिवस ${sMr.formatDigits(dayNumber, AppLanguage.MARATHI)} • ${planDay.focusLabel.mr}",
                hi = "${namePrefixMr}दिन ${sHi.formatDigits(dayNumber, AppLanguage.HINDI)} • ${planDay.focusLabel.hi}",
                en = "${if (cleanName.isNotBlank()) "$cleanName • " else ""}Day $dayNumber • ${planDay.focusLabel.en}"
            ),
            localizedAudience = LocalizedText(
                mr = "${planDay.title.mr} • ${sMr.formatDigits(planDay.durationMinutes, AppLanguage.MARATHI)} मि.",
                hi = "${planDay.title.hi} • ${sHi.formatDigits(planDay.durationMinutes, AppLanguage.HINDI)} मि.",
                en = "${planDay.title.en} • ${planDay.durationMinutes} Min"
            )
        )
    }
}
