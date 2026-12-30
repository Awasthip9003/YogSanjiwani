package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class AchievementBadge(
    val id: String,
    val title: LocalizedText,
    val subtitle: LocalizedText,
    val unlocked: Boolean,
    val progressFraction: Float
)

data class StreakStats(
    val currentStreak: Int,
    val longestStreak: Int,
    val activeDaysLast30: Int
)

/**
 * Pure, unit-testable wellness analytics & achievement milestones engine.
 */
object WellnessAnalytics {

    fun computeBadges(progress: UserProgress): List<AchievementBadge> {
        val sessions = progress.totalSessions
        val streak = progress.streakDays
        val minutes = progress.totalMinutesPracticed
        val calories = progress.totalCaloriesBurned
        val planDays = progress.completedPlanDays.size

        return listOf(
            AchievementBadge(
                id = "first_step",
                title = LocalizedText("प्रथम साधना", "प्रथम साधना", "First Session"),
                subtitle = LocalizedText("१ सराव पूर्ण", "१ अभ्यास पूर्ण", "Complete 1 session"),
                unlocked = sessions >= 1,
                progressFraction = (sessions / 1f).coerceIn(0f, 1f)
            ),
            AchievementBadge(
                id = "streak_3",
                title = LocalizedText("३-दिवस सातत्य", "३-दिन निरंतरता", "3-Day Streak"),
                subtitle = LocalizedText("सलग ३ दिवस योग", "लगातार ३ दिन योग", "Practice 3 days in a row"),
                unlocked = streak >= 3,
                progressFraction = (streak / 3f).coerceIn(0f, 1f)
            ),
            AchievementBadge(
                id = "streak_7",
                title = LocalizedText("साप्ताहिक योगी", "साप्ताहिक योगी", "7-Day Streak"),
                subtitle = LocalizedText("सलग ७ दिवस योग", "लगातार ७ दिन योग", "Practice 7 days in a row"),
                unlocked = streak >= 7,
                progressFraction = (streak / 7f).coerceIn(0f, 1f)
            ),
            AchievementBadge(
                id = "minutes_100",
                title = LocalizedText("१०० मिनिटे क्लब", "१०० मिनट क्लब", "100 Min Club"),
                subtitle = LocalizedText("एकूण १०० मिनिटे", "कुल १०० मिनट", "Log 100 practice minutes"),
                unlocked = minutes >= 100,
                progressFraction = (minutes / 100f).coerceIn(0f, 1f)
            ),
            AchievementBadge(
                id = "calories_250",
                title = LocalizedText("ऊर्जा साधक", "ऊर्जा साधक", "250 kcal Burn"),
                subtitle = LocalizedText("२५० कॅलरीज पूर्ण", "२५० कैलोरी पूर्ण", "Burn 250 total kcal"),
                unlocked = calories >= 250,
                progressFraction = (calories / 250f).coerceIn(0f, 1f)
            ),
            AchievementBadge(
                id = "week_1_plan",
                title = LocalizedText("आठवडा १ पूर्ण", "सप्ताह १ पूर्ण", "Week 1 Hero"),
                subtitle = LocalizedText("कोर्सचे ७ दिवस", "कोर्स के ७ दिन", "Complete 7 plan days"),
                unlocked = planDays >= 7,
                progressFraction = (planDays / 7f).coerceIn(0f, 1f)
            ),
            AchievementBadge(
                id = "master_30",
                title = LocalizedText("३०-दिवस योगवीर", "३०-दिन योगवीर", "30-Day Yogi"),
                subtitle = LocalizedText("पूर्ण ३० दिवसांचा कोर्स", "पूरा ३०-दिन कोर्स", "Finish all 30 plan days"),
                unlocked = planDays >= 30,
                progressFraction = (planDays / 30f).coerceIn(0f, 1f)
            )
        )
    }

    /**
     * Maps BMI into a normalized 0f..1f position across a 15..35 spectrum for visual bars.
     */
    fun bmiSpectrumFraction(bmi: Float): Float {
        return ((bmi - 15f) / 20f).coerceIn(0f, 1f)
    }

    /**
     * Computes longest consecutive streak and active count in the last 30 days
     * from ISO date strings ("yyyy-MM-dd").
     */
    fun computeStreakStats(
        completedDateKeys: Set<String>,
        referenceDateKey: String? = null
    ): StreakStats {
        if (completedDateKeys.isEmpty()) {
            return StreakStats(currentStreak = 0, longestStreak = 0, activeDaysLast30 = 0)
        }
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val parsedDays = completedDateKeys.mapNotNull { key ->
            try {
                val date = fmt.parse(key) ?: return@mapNotNull null
                val cal = Calendar.getInstance().apply {
                    time = date
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                (cal.timeInMillis / MILLIS_PER_DAY)
            } catch (_: Exception) {
                null
            }
        }.distinct().sorted()

        if (parsedDays.isEmpty()) {
            return StreakStats(currentStreak = 0, longestStreak = 0, activeDaysLast30 = 0)
        }

        var longest = 1
        var run = 1
        for (i in 1 until parsedDays.size) {
            if (parsedDays[i] - parsedDays[i - 1] == 1L) {
                run++
                if (run > longest) longest = run
            } else {
                run = 1
            }
        }

        val refDay = try {
            val baseDate = if (referenceDateKey != null) fmt.parse(referenceDateKey) else null
            val cal = Calendar.getInstance().apply {
                if (baseDate != null) time = baseDate
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            cal.timeInMillis / MILLIS_PER_DAY
        } catch (_: Exception) {
            parsedDays.last()
        }

        val daySet = parsedDays.toSet()
        val startDay = when {
            refDay in daySet -> refDay
            (refDay - 1L) in daySet -> refDay - 1L
            else -> Long.MIN_VALUE
        }

        var current = 0
        if (startDay != Long.MIN_VALUE) {
            var cursor = startDay
            while (cursor in daySet) {
                current++
                cursor--
            }
        }

        val activeLast30 = parsedDays.count { it in (refDay - 29L)..refDay }
        return StreakStats(
            currentStreak = current,
            longestStreak = longest,
            activeDaysLast30 = activeLast30
        )
    }

    /**
     * Returns a calm contextual encouragement message for the completion screen.
     */
    fun milestoneHighlight(progress: UserProgress, language: AppLanguage): String? {
        val nextStreak = progress.streakDays.coerceAtLeast(1)
        val unlockedNow = when {
            progress.completedPlanDays.size >= 30 -> LocalizedText(
                "अभिनंदन! ३० दिवसांचा संपूर्ण योग कोर्स पूर्ण!",
                "बधाई हो! ३०-दिवसीय संपूर्ण योग कोर्स पूर्ण!",
                "Milestone unlocked: 30-Day Yoga Plan Complete!"
            )
            nextStreak == 7 -> LocalizedText(
                "अप्रतिम! सलग ७ दिवसांचे सातत्य पूर्ण!",
                "शानदार! लगातार ७ दिनों का अभ्यास पूर्ण!",
                "Milestone unlocked: 7-Day Streak!"
            )
            nextStreak == 3 -> LocalizedText(
                "खूप छान! सलग ३ दिवसांची सवय लागली!",
                "बहुत अच्छा! लगातार ३ दिनों की आदत बनी!",
                "Milestone unlocked: 3-Day Streak!"
            )
            progress.totalSessions <= 1 -> LocalizedText(
                "पहिल्या योगाभ्यासासाठी मनःपूर्वक अभिनंदन!",
                "पहले योगाभ्यास के लिए हार्दिक बधाई!",
                "Milestone unlocked: First Session Complete!"
            )
            else -> null
        }
        return unlockedNow?.get(language)
    }

    private const val MILLIS_PER_DAY = 24L * 60L * 60L * 1000L
}
