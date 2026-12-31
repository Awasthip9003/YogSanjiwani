package com.example

import com.example.audio.SpeechLeveler
import com.example.audio.SpeechTextNormalizer
import com.example.audio.VoiceEngineRouter
import com.example.data.AppLanguage
import com.example.data.HealthCondition
import com.example.data.PracticeBuilderConfig
import com.example.data.PracticeSequenceGenerator
import com.example.data.RoutineCategory
import com.example.data.UiStrings
import com.example.data.UserProgress
import com.example.data.WellnessAnalytics
import com.example.data.WellnessPlanGenerator
import com.example.data.YogaAnimationType
import com.example.data.YogaBoostFocus
import com.example.data.YogaGoal
import com.example.data.YogaLevel
import com.example.data.YogaRoutinesRepository
import com.example.util.MarathiUtils
import com.example.util.MarathiUtils.toMarathiDigits
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class YogaLogicUnitTest {

    @Test
    fun marathiDigitsAndDurationFormatting() {
        assertEquals("०", MarathiUtils.toMarathiDigits(0))
        assertEquals("२०२६", "2026".toMarathiDigits())
        assertEquals("०३:०५", MarathiUtils.formatDurationMarathi(185))
        assertEquals("००:००", MarathiUtils.formatDurationMarathi(-10))
        assertEquals("१ मिनिटे", MarathiUtils.formatMinutesMarathi(30))
        assertEquals("२० मिनिटे", MarathiUtils.formatMinutesMarathi(1200))
    }

    @Test
    fun timeOfDayGreetingsAllLanguages() {
        assertTrue(MarathiUtils.shortGreetingForHour(7, AppLanguage.MARATHI, "राजेश").contains("सुप्रभात"))
        assertTrue(MarathiUtils.shortGreetingForHour(14, AppLanguage.MARATHI, "राजेश").contains("नमस्कार"))
        assertTrue(MarathiUtils.shortGreetingForHour(19, AppLanguage.MARATHI, "राजेश").contains("शुभ संध्या"))

        assertTrue(MarathiUtils.shortGreetingForHour(7, AppLanguage.HINDI, "प्रिया").contains("सुप्रभात"))
        assertTrue(MarathiUtils.shortGreetingForHour(14, AppLanguage.HINDI, "प्रिया").contains("नमस्ते"))
        assertTrue(MarathiUtils.shortGreetingForHour(19, AppLanguage.HINDI, "प्रिया").contains("शुभ संध्या"))

        assertEquals("Good morning, Priya!", MarathiUtils.shortGreetingForHour(8, AppLanguage.ENGLISH, "Priya"))
        assertEquals("Good afternoon!", MarathiUtils.shortGreetingForHour(14, AppLanguage.ENGLISH, ""))
        assertEquals("Good evening, Rajesh!", MarathiUtils.shortGreetingForHour(20, AppLanguage.ENGLISH, "Rajesh"))
    }

    @Test
    fun localizedStringsConsistency() {
        assertEquals("YogSanjeevani", UiStrings.English.appName)
        assertEquals("योगसंजीवनी", UiStrings.Marathi.appName)
        assertEquals("योगसंजीवनी", UiStrings.Hindi.appName)

        assertEquals("120 kcal", UiStrings.English.formatCalories(120, AppLanguage.ENGLISH))
        assertEquals("१२० कॅल.", UiStrings.Marathi.formatCalories(120, AppLanguage.MARATHI))
        assertEquals("१२० कैलोरी", UiStrings.Hindi.formatCalories(120, AppLanguage.HINDI))

        assertEquals("Loop", UiStrings.English.loopWord)
        assertEquals("लूप", UiStrings.Marathi.loopWord)
        assertEquals("लूप", UiStrings.Hindi.loopWord)
    }

    @Test
    fun repositoryIntegrityChecks() {
        val routines = YogaRoutinesRepository.allRoutines
        assertTrue("Expected at least 5 routines", routines.size >= 5)

        val routineIds = routines.map { it.id }
        assertEquals("Routine IDs must be unique", routineIds.size, routineIds.toSet().size)

        routines.forEach { routine ->
            assertTrue("Routine ${routine.id} must have steps", routine.steps.isNotEmpty())
            routine.steps.forEach { step ->
                assertTrue("Step ${step.id} must have positive duration", step.durationSeconds > 0)
                AppLanguage.entries.forEach { lang ->
                    assertTrue("Title blank for ${step.id} ($lang)", step.displayTitle(lang).isNotBlank())
                    assertTrue("Voice blank for ${step.id} ($lang)", step.displayVoice(lang).isNotBlank())
                }
            }
        }
    }

    @Test
    fun customPracticeWeightLossUsesWeightLossCategoryAndLocalizedLevel() {
        val config = PracticeBuilderConfig(
            durationMinutes = 15,
            level = YogaLevel.INTERMEDIATE,
            boost = YogaBoostFocus.WEIGHT_LOSS
        )
        val routine = PracticeSequenceGenerator.buildCustomRoutine(config, AppLanguage.ENGLISH)
        assertEquals(RoutineCategory.WEIGHT_LOSS, routine.category)
        assertEquals(900, routine.totalDurationSeconds)
        assertTrue(routine.steps.first().displaySubtitle(AppLanguage.ENGLISH).contains("Intermediate"))
        assertTrue(routine.steps.first().displaySubtitle(AppLanguage.MARATHI).contains("मध्यम"))
        assertTrue(routine.steps.first().displaySubtitle(AppLanguage.HINDI).contains("मध्यम"))
    }

    @Test
    fun customPracticeKeepsMinimumPosesWhenMostExcluded() {
        val allDailyIds = YogaRoutinesRepository.findRoutineById("daily_20").steps.map { it.id }.toSet()
        val config = PracticeBuilderConfig(
            durationMinutes = 10,
            boost = YogaBoostFocus.FULL_BODY,
            excludedStepIds = allDailyIds
        )
        val routine = PracticeSequenceGenerator.buildCustomRoutine(config, AppLanguage.ENGLISH)
        assertTrue("Should fall back to full sequence safely", routine.steps.size >= 2)
        assertEquals(600, routine.totalDurationSeconds)
    }

    @Test
    fun safetyFilterSubstitutesRiskyPoses() {
        val daily = YogaRoutinesRepository.findRoutineById("daily_20")

        val (kneeSafe, kneeReplaced) = WellnessPlanGenerator.filterRoutineForSafety(
            daily,
            setOf(HealthCondition.KNEE_PAIN),
            AppLanguage.ENGLISH
        )
        assertTrue("Expected kneeling poses replaced", kneeReplaced >= 2)
        assertTrue(kneeSafe.steps.none { it.animationType == YogaAnimationType.VAJRASANA })
        assertTrue(kneeSafe.steps.none { it.animationType == YogaAnimationType.MANDUKASANA })

        val weightLoss = YogaRoutinesRepository.findRoutineById("weight_loss_15")
        val (bpSafe, _) = WellnessPlanGenerator.filterRoutineForSafety(
            weightLoss,
            setOf(HealthCondition.HIGH_BP),
            AppLanguage.ENGLISH
        )
        assertTrue(bpSafe.steps.none { it.animationType == YogaAnimationType.KAPALBHATI })
        assertTrue(bpSafe.steps.none { it.animationType == YogaAnimationType.SURYA_NAMASKAR })
    }

    @Test
    fun thirtyDayPlanStructureAndCalories() {
        val plan = WellnessPlanGenerator.build30DayPlan(YogaGoal.WEIGHT_LOSS, age = 30)
        assertEquals(30, plan.size)
        assertTrue(plan.first { it.dayNumber == 7 }.isRestDay)
        assertFalse(plan.first { it.dayNumber == 1 }.isRestDay)

        val wlRoutine = YogaRoutinesRepository.findRoutineById("weight_loss_15")
        val seniorRoutine = YogaRoutinesRepository.findRoutineById("senior_chair_10")
        val wlCal = WellnessPlanGenerator.estimateCalories(wlRoutine, weightKg = 70f, durationSeconds = 900)
        val seniorCal = WellnessPlanGenerator.estimateCalories(seniorRoutine, weightKg = 70f, durationSeconds = 900)
        assertTrue("Weight loss MET should exceed chair yoga MET", wlCal > seniorCal)
    }

    @Test
    fun userProgressBmiAndNextPlanDay() {
        val empty = UserProgress()
        assertNull(empty.bmiValue)
        assertEquals(1, empty.nextPlanDay)

        val healthy = UserProgress(
            heightCm = 170,
            weightKg = 65f,
            completedPlanDays = setOf(1, 2, 3)
        )
        assertNotNull(healthy.bmiValue)
        assertEquals(22.49f, healthy.bmiValue!!, 0.05f)
        assertEquals("Healthy", healthy.bmiLabel(AppLanguage.ENGLISH))
        assertEquals(4, healthy.nextPlanDay)
    }

    @Test
    fun wellnessAnalyticsStreaksAndBadges() {
        val stats = WellnessAnalytics.computeStreakStats(
            completedDateKeys = setOf(
                "2026-12-20",
                "2026-12-21",
                "2026-12-22",
                "2026-12-23",
                "2026-12-28",
                "2026-12-29",
                "2026-12-30"
            ),
            referenceDateKey = "2026-12-30"
        )
        assertEquals(3, stats.currentStreak)
        assertEquals(4, stats.longestStreak)
        assertEquals(7, stats.activeDaysLast30)

        val progress = UserProgress(
            totalSessions = 5,
            streakDays = 3,
            totalMinutesPracticed = 110,
            totalCaloriesBurned = 300,
            completedPlanDays = (1..7).toSet()
        )
        val badges = WellnessAnalytics.computeBadges(progress)
        assertTrue(badges.first { it.id == "first_step" }.unlocked)
        assertTrue(badges.first { it.id == "streak_3" }.unlocked)
        assertFalse(badges.first { it.id == "streak_7" }.unlocked)
        assertTrue(badges.first { it.id == "minutes_100" }.unlocked)
        assertTrue(badges.first { it.id == "calories_250" }.unlocked)
        assertTrue(badges.first { it.id == "week_1_plan" }.unlocked)
        assertFalse(badges.first { it.id == "master_30" }.unlocked)

        assertEquals(0.5f, WellnessAnalytics.bmiSpectrumFraction(25f), 0.001f)
        assertNotNull(WellnessAnalytics.milestoneHighlight(progress, AppLanguage.ENGLISH))
    }

    @Test
    fun speechTextNormalizerCleansMarathiHindiAndEnglish() {
        val mr = SpeechTextNormalizer.normalizeForSpeech(
            raw = "ॐ हळुवार +३० से. सराव • ५ मि. १००%",
            language = AppLanguage.MARATHI,
            smoothMarathiRetroflex = true
        )
        assertTrue(mr.contains("ओम"))
        assertTrue(mr.contains("हलुवार"))
        assertTrue(mr.contains("अधिक 30 सेकंद"))
        assertTrue(mr.contains("5 मिनिटे"))
        assertTrue(mr.contains("100 टक्के"))

        val en = SpeechTextNormalizer.normalizeForSpeech(
            raw = "Hold for 30 sec. Burns 120 kcal!",
            language = AppLanguage.ENGLISH
        )
        assertTrue(en.contains("30 seconds"))
        assertTrue(en.contains("120 calories"))

        val longText = "Inhale slowly and lift both arms up, keep your spine tall and shoulders relaxed, hold the breath gently for two counts, and exhale smoothly down to your sides while relaxing your neck."
        val chunks = SpeechTextNormalizer.splitIntoSentences(longText, maxChunkLength = 90)
        assertTrue("Expected long sentence split into multiple chunks", chunks.size >= 2)
        assertTrue(chunks.all { it.endsWith(".") })
    }

    @Test
    fun voiceRouterUsesNeuralOfflineOnlyForDevanagariLanguages() {
        // Sherpa packs are hi_IN: English must never be routed to them.
        assertTrue(VoiceEngineRouter.useNeuralOfflineTts(AppLanguage.MARATHI))
        assertTrue(VoiceEngineRouter.useNeuralOfflineTts(AppLanguage.HINDI))
        assertFalse(VoiceEngineRouter.useNeuralOfflineTts(AppLanguage.ENGLISH))
    }

    @Test
    fun sentenceSplitterHardSplitsLongClauseWithoutCommas() {
        val longClause = (1..40).joinToString(" ") { "breath$it" }
        val chunks = SpeechTextNormalizer.splitIntoSentences(longClause, maxChunkLength = 50)
        assertTrue("Expected several chunks, got ${chunks.size}", chunks.size >= 4)
        // +1 allows for the sentence-ending "." appended to a full chunk.
        assertTrue(
            "oversized chunk leaked: ${chunks.map { it.length }}",
            chunks.all { it.length <= 51 }
        )
    }

    @Test
    fun speechLevelerSmoothsGainAndRespectsCeiling() {
        // Silence keeps previous gain instead of jumping to maximum.
        val silence = FloatArray(100) { 0f }
        assertEquals(1.2f, SpeechLeveler.computeGain(silence, previousGain = 1.2f), 0.0001f)

        // Steady loud sentence: desired gain is low, but smoothing limits the
        // per-sentence step down to 0.75x of previous gain (no pumping).
        val loud = FloatArray(100) { 0.5f }
        assertEquals(0.75f, SpeechLeveler.computeGain(loud, previousGain = 1.0f), 0.0001f)

        // Quiet sentence: gain rises by at most 1.33x per sentence.
        val quiet = FloatArray(100) { 0.05f }
        assertEquals(1.33f, SpeechLeveler.computeGain(quiet, previousGain = 1.0f), 0.001f)

        // Limiter: below the knee signal passes untouched, above is capped.
        assertEquals(0.5f, SpeechLeveler.limitSample(0.5f), 0.0001f)
        val limited = SpeechLeveler.limitSample(2.0f)
        assertTrue("peak must be capped below 1.0, was $limited", limited in 0.89f..0.999f)
        assertEquals(-limited, SpeechLeveler.limitSample(-2.0f), 0.0001f)
    }
}
