package com.example.mad.notifications

import android.Manifest
import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/** Всё, что касается уведомления: канал, сборка, показ. */
object NotificationHelper {

    const val CHANNEL_ID = "course_events"
    const val NOTIFICATION_ID = 1

    /** Заголовок задан условием задания (по нему уведомление ищет тест). */
    const val TITLE = "Title"

    /**
     * Канал обязателен с Android 8.0 (API 26). Compat-версия на старых API ничего не делает,
     * повторное создание канала с тем же id безопасно.
     */
    fun createChannel(context: Context) {
        val channel = NotificationChannelCompat.Builder(CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_DEFAULT)
            .setName(context.getString(R.string.channel_name))
            .setDescription(context.getString(R.string.channel_description))
            .build()
        NotificationManagerCompat.from(context).createNotificationChannel(channel)
    }

    /**
     * С Android 13 (API 33) показ уведомлений требует runtime-разрешения POST_NOTIFICATIONS.
     * Кроме того, пользователь мог отключить уведомления приложения в настройках.
     */
    fun canPostNotifications(context: Context): Boolean {
        val permissionGranted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        return permissionGranted && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun buildNotification(context: Context): Notification {
        // Явный Intent на экран FinishActivity. PendingIntent позволяет системе (шторке)
        // выполнить его позже от имени нашего приложения.
        val openFinish = Intent(context, FinishActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            openFinish,
            // IMMUTABLE обязателен с Android 12 (API 31): чужой код не может подменить Intent.
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(TITLE)
            .setContentText(context.getString(R.string.notification_text))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT) // для Android 7.1 и ниже (без каналов)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true) // уведомление исчезает после нажатия
            .build()
    }

    /** Показывает уведомление. Возвращает false, если показать его сейчас нельзя. */
    fun show(context: Context): Boolean {
        if (!canPostNotifications(context)) return false
        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, buildNotification(context))
        } catch (e: SecurityException) {
            // Разрешение могли отозвать между проверкой и вызовом.
            return false
        }
        return true
    }
}
