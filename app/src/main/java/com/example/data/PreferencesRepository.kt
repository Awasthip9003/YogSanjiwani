package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.util.MarathiUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.min

private val Context.yogDataStore: DataStore<Preferences> by preferencesDataStore(name = "yog_sanjeevani_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val STREAK_DAYS = intPreferencesKey("streak_days")
        val LAST_COMPLETED_DATE = stringPreferencesKey("last_completed_date")
        val TOTAL_SESSIONS = intPreferencesKey("total_sessions")
        val TOTAL_MINUTES = intPreferencesKey("total_minutes")
        val VOICE_ENABLED = booleanPreferencesKey("voice_enabled")
        val BELL_ENABLED = booleanPreferencesKey("bell_enabled")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val MUSIC_TRACK = stringPreferencesKey("music_track")
        val MUSIC_VOLUME = floatPreferencesKey("music_volume")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        // Profile & personalization
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_AGE = intPreferencesKey("user_age")
        val USER_GOAL = stringPreferencesKey("user_goal")
        val HEALTH_CONDITIONS = stringPreferencesKey("health_conditions")
        val USER_AVATAR_PATH = stringPreferencesKey("user_avatar_path")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val VOICE_GENDER = stringPreferencesKey("voice_gender")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        // 30-day plan & wellness tracking
        val COMPLETED_PLAN_DAYS = stringPreferencesKey("completed_plan_days")
        val COMPLETED_DATE_KEYS = stringPreferencesKey("completed_date_keys")
        val TOTAL_CALORIES = intPreferencesKey("total_calories_burned")
        val HEIGHT_CM = intPreferencesKey("height_cm")
        val WEIGHT_KG = floatPreferencesKey("weight_kg")
        val TARGET_WEIGHT_KG = floatPreferencesKey("target_weight_kg")
        val WEIGHT_HISTORY = stringPreferencesKey("weight_history")
        val WATER_GLASSES_TODAY = intPreferencesKey("water_glasses_today")
        val WATER_DATE_KEY = stringPreferencesKey("water_date_key")
        // Continuous sequential task queue
        val AUTO_QUEUE_IDS = stringPreferencesKey("auto_queue_ids")
        val AUTO_QUEUE_LOOP = booleanPreferencesKey("auto_queue_loop")
        val AUTO_QUEUE_REST_SEC = intPreferencesKey("auto_queue_rest_sec")
        // Daily reminder alarm
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")

        fun gifPathKey(stepId: String) = stringPreferencesKey("custom_gif_$stepId")
    }

    val userProgressFlow: Flow<UserProgress> = context.yogDataStore.data.map { prefs ->
        val lastDate = prefs[Keys.LAST_COMPLETED_DATE] ?: ""
        val today = MarathiUtils.todayKey()
        val yesterday = MarathiUtils.yesterdayKey()
        val rawStreak = prefs[Keys.STREAK_DAYS] ?: 0
        val effectiveStreak = if (lastDate == today || lastDate == yesterday) rawStreak else 0

        val gifMap = mutableMapOf<String, String>()
        prefs.asMap().forEach { (key, value) ->
            if (key.name.startsWith("custom_gif_") && value is String && value.isNotBlank()) {
                val file = File(value)
                if (file.exists()) {
                    gifMap[key.name.removePrefix("custom_gif_")] = value
                }
            }
        }

        val avatarRaw = prefs[Keys.USER_AVATAR_PATH] ?: ""
        val validAvatar = if (avatarRaw.isNotBlank() && File(avatarRaw).exists()) avatarRaw else ""

        val healthSet = (prefs[Keys.HEALTH_CONDITIONS] ?: "")
            .split(",")
            .mapNotNull { HealthCondition.fromCode(it.trim()) }
            .toSet()

        val completedDays = (prefs[Keys.COMPLETED_PLAN_DAYS] ?: "")
            .split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it in 1..30 }
            .toSet()

        val completedDates = (prefs[Keys.COMPLETED_DATE_KEYS] ?: "")
            .split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .toSet()

        val weightEntries = (prefs[Keys.WEIGHT_HISTORY] ?: "")
            .split("|")
            .mapNotNull { raw ->
                val parts = raw.split(":")
                if (parts.size == 2) {
                    val w = parts[1].toFloatOrNull()
                    if (w != null && w in 25f..250f) WeightEntry(parts[0], w) else null
                } else null
            }

        UserProgress(
            streakDays = effectiveStreak,
            lastCompletedDate = lastDate,
            totalSessions = prefs[Keys.TOTAL_SESSIONS] ?: 0,
            totalMinutesPracticed = prefs[Keys.TOTAL_MINUTES] ?: 0,
            voiceEnabled = prefs[Keys.VOICE_ENABLED] ?: true,
            bellEnabled = prefs[Keys.BELL_ENABLED] ?: true,
            musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
            musicTrack = MeditationMusicTrack.fromCode(prefs[Keys.MUSIC_TRACK]),
            musicVolume = (prefs[Keys.MUSIC_VOLUME] ?: 0.65f).coerceIn(0.15f, 1.0f),
            themeMode = AppThemeMode.fromCode(prefs[Keys.THEME_MODE]),
            customGifPaths = gifMap,
            completedToday = lastDate == today,
            userName = prefs[Keys.USER_NAME] ?: "",
            userAge = prefs[Keys.USER_AGE] ?: 0,
            userGoal = YogaGoal.fromCode(prefs[Keys.USER_GOAL]),
            healthConditions = healthSet,
            userAvatarPath = validAvatar,
            selectedLanguage = AppLanguage.fromCode(prefs[Keys.LANGUAGE_CODE]),
            voiceGender = VoiceGender.fromCode(prefs[Keys.VOICE_GENDER]),
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            completedPlanDays = completedDays,
            completedDateKeys = completedDates,
            totalCaloriesBurned = prefs[Keys.TOTAL_CALORIES] ?: 0,
            heightCm = prefs[Keys.HEIGHT_CM] ?: 0,
            weightKg = prefs[Keys.WEIGHT_KG] ?: 0f,
            targetWeightKg = prefs[Keys.TARGET_WEIGHT_KG] ?: 0f,
            weightHistory = weightEntries,
            waterGlassesToday = if (prefs[Keys.WATER_DATE_KEY] == today) {
                (prefs[Keys.WATER_GLASSES_TODAY] ?: 0).coerceIn(0, 20)
            } else 0,
            autoQueueRoutineIds = (prefs[Keys.AUTO_QUEUE_IDS] ?: "")
                .split(",")
                .map { it.trim() }
                .filter { it.isNotBlank() && YogaRoutinesRepository.allRoutines.any { r -> r.id == it } }
                .ifEmpty { AutoQueuePresets.defaultIds },
            autoQueueLoopEnabled = prefs[Keys.AUTO_QUEUE_LOOP] ?: false,
            autoQueueRestSeconds = (prefs[Keys.AUTO_QUEUE_REST_SEC] ?: 10).coerceIn(0, 60),
            reminderEnabled = prefs[Keys.REMINDER_ENABLED] ?: false,
            reminderHour = prefs[Keys.REMINDER_HOUR] ?: 6,
            reminderMinute = prefs[Keys.REMINDER_MINUTE] ?: 0
        )
    }

    suspend fun recordRoutineCompleted(
        durationSeconds: Int,
        caloriesBurned: Int = 0,
        planDayCompleted: Int? = null
    ) {
        val today = MarathiUtils.todayKey()
        val yesterday = MarathiUtils.yesterdayKey()
        val minutes = (durationSeconds / 60).coerceAtLeast(1)

        context.yogDataStore.edit { prefs ->
            val lastDate = prefs[Keys.LAST_COMPLETED_DATE] ?: ""
            val currentStreak = prefs[Keys.STREAK_DAYS] ?: 0
            val newStreak = when (lastDate) {
                today -> currentStreak.coerceAtLeast(1)
                yesterday -> currentStreak + 1
                else -> 1
            }
            prefs[Keys.STREAK_DAYS] = newStreak
            prefs[Keys.LAST_COMPLETED_DATE] = today
            prefs[Keys.TOTAL_SESSIONS] = (prefs[Keys.TOTAL_SESSIONS] ?: 0) + 1
            prefs[Keys.TOTAL_MINUTES] = (prefs[Keys.TOTAL_MINUTES] ?: 0) + minutes
            prefs[Keys.TOTAL_CALORIES] = (prefs[Keys.TOTAL_CALORIES] ?: 0) + caloriesBurned.coerceAtLeast(0)

            val dates = (prefs[Keys.COMPLETED_DATE_KEYS] ?: "")
                .split(",")
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .toMutableSet()
            dates.add(today)
            prefs[Keys.COMPLETED_DATE_KEYS] = dates.toList().sorted().takeLast(60).joinToString(",")

            if (planDayCompleted != null && planDayCompleted in 1..30) {
                val days = (prefs[Keys.COMPLETED_PLAN_DAYS] ?: "")
                    .split(",")
                    .mapNotNull { it.trim().toIntOrNull() }
                    .toMutableSet()
                days.add(planDayCompleted)
                prefs[Keys.COMPLETED_PLAN_DAYS] = days.sorted().joinToString(",")
            }
        }
    }

    suspend fun togglePlanDay(dayNumber: Int) {
        if (dayNumber !in 1..30) return
        context.yogDataStore.edit { prefs ->
            val days = (prefs[Keys.COMPLETED_PLAN_DAYS] ?: "")
                .split(",")
                .mapNotNull { it.trim().toIntOrNull() }
                .toMutableSet()
            if (dayNumber in days) days.remove(dayNumber) else days.add(dayNumber)
            prefs[Keys.COMPLETED_PLAN_DAYS] = days.sorted().joinToString(",")
        }
    }

    suspend fun saveBodyMetrics(
        heightCm: Int,
        weightKg: Float,
        targetWeightKg: Float
    ) {
        val today = MarathiUtils.todayKey()
        val safeWeight = weightKg.coerceIn(25f, 250f)
        val safeHeight = heightCm.coerceIn(100, 230)
        val safeTarget = targetWeightKg.coerceIn(0f, 250f)
        context.yogDataStore.edit { prefs ->
            prefs[Keys.HEIGHT_CM] = safeHeight
            prefs[Keys.WEIGHT_KG] = safeWeight
            prefs[Keys.TARGET_WEIGHT_KG] = safeTarget

            val existing = (prefs[Keys.WEIGHT_HISTORY] ?: "")
                .split("|")
                .mapNotNull { raw ->
                    val parts = raw.split(":")
                    if (parts.size == 2) {
                        val w = parts[1].toFloatOrNull()
                        if (w != null) parts[0] to w else null
                    } else null
                }
                .filterNot { it.first == today }
                .toMutableList()
            existing.add(today to safeWeight)
            prefs[Keys.WEIGHT_HISTORY] = existing
                .sortedBy { it.first }
                .takeLast(14)
                .joinToString("|") { "${it.first}:${"%.1f".format(java.util.Locale.US, it.second)}" }
        }
    }

    suspend fun adjustWaterIntake(delta: Int) {
        val today = MarathiUtils.todayKey()
        context.yogDataStore.edit { prefs ->
            val current = if (prefs[Keys.WATER_DATE_KEY] == today) {
                prefs[Keys.WATER_GLASSES_TODAY] ?: 0
            } else {
                0
            }
            prefs[Keys.WATER_DATE_KEY] = today
            prefs[Keys.WATER_GLASSES_TODAY] = (current + delta).coerceIn(0, 20)
        }
    }

    suspend fun saveAutoQueue(
        routineIds: List<String>,
        loopEnabled: Boolean,
        restSeconds: Int
    ) {
        val validIds = routineIds
            .map { it.trim() }
            .filter { id -> YogaRoutinesRepository.allRoutines.any { it.id == id } }
            .ifEmpty { AutoQueuePresets.defaultIds }
        context.yogDataStore.edit { prefs ->
            prefs[Keys.AUTO_QUEUE_IDS] = validIds.joinToString(",")
            prefs[Keys.AUTO_QUEUE_LOOP] = loopEnabled
            prefs[Keys.AUTO_QUEUE_REST_SEC] = restSeconds.coerceIn(0, 60)
        }
    }

    suspend fun saveProfile(
        userName: String,
        language: AppLanguage,
        voiceGender: VoiceGender,
        reminderEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int,
        markOnboardingDone: Boolean = true,
        userAge: Int? = null,
        userGoal: YogaGoal? = null,
        healthConditions: Set<HealthCondition>? = null
    ) {
        context.yogDataStore.edit { prefs ->
            prefs[Keys.USER_NAME] = userName.trim()
            if (userAge != null) prefs[Keys.USER_AGE] = userAge.coerceIn(0, 110)
            if (userGoal != null) prefs[Keys.USER_GOAL] = userGoal.code
            if (healthConditions != null) {
                prefs[Keys.HEALTH_CONDITIONS] = healthConditions.joinToString(",") { it.code }
            }
            prefs[Keys.LANGUAGE_CODE] = language.code
            prefs[Keys.VOICE_GENDER] = voiceGender.code
            prefs[Keys.REMINDER_ENABLED] = reminderEnabled
            prefs[Keys.REMINDER_HOUR] = reminderHour
            prefs[Keys.REMINDER_MINUTE] = reminderMinute
            if (markOnboardingDone) {
                prefs[Keys.ONBOARDING_COMPLETED] = true
            }
        }
    }

    suspend fun saveOnboardingProfile(
        userName: String,
        userAge: Int,
        userGoal: YogaGoal,
        language: AppLanguage,
        healthConditions: Set<HealthCondition> = emptySet()
    ) {
        context.yogDataStore.edit { prefs ->
            prefs[Keys.USER_NAME] = userName.trim()
            prefs[Keys.USER_AGE] = userAge.coerceIn(10, 100)
            prefs[Keys.USER_GOAL] = userGoal.code
            prefs[Keys.HEALTH_CONDITIONS] = healthConditions.joinToString(",") { it.code }
            prefs[Keys.LANGUAGE_CODE] = language.code
            prefs[Keys.ONBOARDING_COMPLETED] = true
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.yogDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE_CODE] = language.code
        }
    }

    suspend fun setVoiceGender(gender: VoiceGender) {
        context.yogDataStore.edit { prefs ->
            prefs[Keys.VOICE_GENDER] = gender.code
        }
    }

    suspend fun setVoiceEnabled(enabled: Boolean) {
        context.yogDataStore.edit { prefs ->
            prefs[Keys.VOICE_ENABLED] = enabled
        }
    }

    suspend fun setBellEnabled(enabled: Boolean) {
        context.yogDataStore.edit { prefs ->
            prefs[Keys.BELL_ENABLED] = enabled
        }
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        context.yogDataStore.edit { prefs ->
            prefs[Keys.MUSIC_ENABLED] = enabled
        }
    }

    suspend fun setMusicTrack(track: MeditationMusicTrack) {
        context.yogDataStore.edit { prefs ->
            prefs[Keys.MUSIC_TRACK] = track.code
        }
    }

    suspend fun setMusicVolume(volume: Float) {
        context.yogDataStore.edit { prefs ->
            prefs[Keys.MUSIC_VOLUME] = volume.coerceIn(0.15f, 1.0f)
        }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.yogDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.code
        }
    }

    /**
     * Resizes and compresses the user-picked profile photo to max 250x250 JPEG
     * inside internal app storage so it persists offline with zero storage permissions.
     */
    suspend fun saveUserAvatar(sourceUri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val original = context.contentResolver.openInputStream(sourceUri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: return@withContext null

            val maxDim = 250f
            val scale = min(maxDim / original.width, maxDim / original.height).coerceAtMost(1f)
            val targetW = (original.width * scale).toInt().coerceAtLeast(1)
            val targetH = (original.height * scale).toInt().coerceAtLeast(1)
            val scaled = if (targetW != original.width || targetH != original.height) {
                Bitmap.createScaledBitmap(original, targetW, targetH, true)
            } else {
                original
            }

            // Center-crop square thumbnail for crisp circular framing
            val side = min(scaled.width, scaled.height)
            val cropX = (scaled.width - side) / 2
            val cropY = (scaled.height - side) / 2
            val square = Bitmap.createBitmap(scaled, cropX, cropY, side, side)

            val dir = File(context.filesDir, "profile").apply { mkdirs() }
            val outFile = File(dir, "user_avatar_${System.currentTimeMillis()}.jpg")
            // Remove older avatar versions cleanly so Compose reloads immediately
            dir.listFiles()?.forEach { old -> if (old.name.startsWith("user_avatar_")) old.delete() }

            FileOutputStream(outFile).use { fos ->
                square.compress(Bitmap.CompressFormat.JPEG, 84, fos)
            }

            if (square !== scaled) square.recycle()
            if (scaled !== original) scaled.recycle()
            original.recycle()

            context.yogDataStore.edit { prefs ->
                prefs[Keys.USER_AVATAR_PATH] = outFile.absolutePath
            }
            outFile.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    suspend fun removeUserAvatar() = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "profile")
        dir.listFiles()?.forEach { old -> if (old.name.startsWith("user_avatar_")) old.delete() }
        context.yogDataStore.edit { prefs ->
            prefs.remove(Keys.USER_AVATAR_PATH)
        }
    }

    suspend fun saveCustomGifForStep(stepId: String, sourceUri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val safeId = stepId.replace(Regex("[^a-zA-Z0-9_]"), "_")
            val targetDir = File(context.filesDir, "custom_gifs").apply { mkdirs() }
            val targetFile = File(targetDir, "$safeId.media")
            val maxBytes = 15 * 1024 * 1024L

            val copiedBytes = context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(targetFile).use { output ->
                    val buffer = ByteArray(8192)
                    var total = 0L
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        total += read
                        if (total > maxBytes) throw IllegalStateException("File too large")
                        output.write(buffer, 0, read)
                    }
                    total
                }
            } ?: return@withContext false

            if (copiedBytes <= 0L) {
                targetFile.delete()
                return@withContext false
            }

            context.yogDataStore.edit { prefs ->
                prefs[Keys.gifPathKey(stepId)] = targetFile.absolutePath
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun clearCustomGifForStep(stepId: String) = withContext(Dispatchers.IO) {
        val safeId = stepId.replace(Regex("[^a-zA-Z0-9_]"), "_")
        val targetFile = File(File(context.filesDir, "custom_gifs"), "$safeId.media")
        if (targetFile.exists()) targetFile.delete()
        context.yogDataStore.edit { prefs ->
            prefs.remove(Keys.gifPathKey(stepId))
        }
    }
}
