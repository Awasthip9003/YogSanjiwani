package com.example.reminder

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.AppLanguage
import com.example.data.UiStrings

const val YOGA_REMINDER_CHANNEL_ID = "yogsanjeevani_daily_reminder"
const val EXTRA_REMINDER_NAME = "extra_reminder_name"
const val EXTRA_REMINDER_LANG = "extra_reminder_lang"

class YogaReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val userName = intent.getStringExtra(EXTRA_REMINDER_NAME).orEmpty()
        val langCode = intent.getStringExtra(EXTRA_REMINDER_LANG)
        val strings = UiStrings.forLanguage(AppLanguage.fromCode(langCode))
        showReminderNotification(
            context = context,
            title = strings.reminderNotifTitle,
            message = strings.reminderSpokenMessage(userName)
        )
    }
}

fun showReminderNotification(
    context: Context,
    title: String,
    message: String
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) return
    }

    val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            YOGA_REMINDER_CHANNEL_ID,
            "योगसंजीवनी दैनिक रिमाइंडर",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "दररोजच्या योगाभ्यासासाठी सौम्य सूचना"
        }
        notificationManager.createNotificationChannel(channel)
    }

    val openIntent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val pendingIntent = PendingIntent.getActivity(
        context,
        101,
        openIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val notification = NotificationCompat.Builder(context, YOGA_REMINDER_CHANNEL_ID)
        .setSmallIcon(R.mipmap.ic_launcher)
        .setContentTitle(title)
        .setContentText(message)
        .setStyle(NotificationCompat.BigTextStyle().bigText(message))
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .setContentIntent(pendingIntent)
        .setAutoCancel(true)
        .build()

    notificationManager.notify(2001, notification)
}
