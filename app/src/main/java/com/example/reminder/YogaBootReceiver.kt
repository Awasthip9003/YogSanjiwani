package com.example.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.PreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Reschedules the user's daily yoga reminder alarm automatically after device reboot
 * or app update so reminders never silently disappear.
 */
class YogaBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) {
            return
        }
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val repo = PreferencesRepository(appContext)
                val progress = repo.userProgressFlow.first()
                if (progress.reminderEnabled) {
                    YogaReminderScheduler.scheduleDailyReminder(
                        context = appContext,
                        hour = progress.reminderHour,
                        minute = progress.reminderMinute,
                        userName = progress.userName,
                        language = progress.selectedLanguage
                    )
                }
            } catch (_: Exception) {
                // Ignore safely during restricted boot states
            } finally {
                pendingResult.finish()
            }
        }
    }
}
