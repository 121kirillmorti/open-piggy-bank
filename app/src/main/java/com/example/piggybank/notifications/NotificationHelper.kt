package com.example.piggybank.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.piggybank.MainActivity
import com.example.piggybank.R
import kotlin.math.roundToInt

object NotificationHelper {

    const val REMINDER_CHANNEL_ID = "piggy_bank_reminders"
    const val DEPOSIT_CHANNEL_ID = "piggy_bank_deposits"

    fun createChannels(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)

        val reminderChannel = NotificationChannel(
            REMINDER_CHANNEL_ID,
            "Piggy bank reminders / Напоминания о копилке",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "Periodic reminders to check or top up your piggy bank"
        }

        val depositChannel = NotificationChannel(
            DEPOSIT_CHANNEL_ID,
            "Piggy bank deposits / Пополнения копилки",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "Notifications after topping up the piggy bank"
        }

        manager.createNotificationChannel(reminderChannel)
        manager.createNotificationChannel(depositChannel)
    }

    fun showReminder(context: Context, currentAmount: Float, goalAmount: Float, language: String = "ru") {
        if (!canPostNotifications(context)) return
        val isRu = language == "ru"
        val remaining = (goalAmount - currentAmount).coerceAtLeast(0f)
        val text = if (remaining <= 0f) {
            if (isRu) "Цель достигнута! В копилке уже ${formatAmount(currentAmount)}."
            else "Goal reached! You already have ${formatAmount(currentAmount)} saved."
        } else {
            if (isRu) "Сейчас в копилке ${formatAmount(currentAmount)}. До цели осталось ${formatAmount(remaining)}."
            else "You have ${formatAmount(currentAmount)} saved. ${formatAmount(remaining)} left to reach your goal."
        }

        val title = if (isRu) "Пора проверить копилку" else "Time to check your piggy bank"

        val notification = NotificationCompat.Builder(context, REMINDER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(openAppIntent(context, requestCode = 1001))
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(1001, notification)
    }

    fun showDeposit(context: Context, deposit: Float, currentAmount: Float, goalAmount: Float, language: String = "ru") {
        if (!canPostNotifications(context)) return
        val isRu = language == "ru"
        val remaining = (goalAmount - currentAmount).coerceAtLeast(0f)
        val title = if (remaining <= 0f) {
            if (isRu) "Цель достигнута! 🎉" else "Goal reached! 🎉"
        } else {
            if (isRu) "Копилка пополнена" else "Piggy bank topped up"
        }
        val text = if (remaining <= 0f) {
            if (isRu) "Ты добавил ${formatAmount(deposit)}. В копилке ${formatAmount(currentAmount)} — цель закрыта!"
            else "You added ${formatAmount(deposit)}. You now have ${formatAmount(currentAmount)} — goal complete!"
        } else {
            if (isRu) "Ты добавил ${formatAmount(deposit)}. Сейчас в копилке ${formatAmount(currentAmount)}, до цели ${formatAmount(remaining)}."
            else "You added ${formatAmount(deposit)}. Saved: ${formatAmount(currentAmount)}, ${formatAmount(remaining)} left to goal."
        }

        val notification = NotificationCompat.Builder(context, DEPOSIT_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(openAppIntent(context, requestCode = 1002))
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(1002, notification)
    }

    private fun openAppIntent(context: Context, requestCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        return PendingIntent.getActivity(context, requestCode, intent, flags)
    }

    private fun canPostNotifications(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return false
        }
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun formatAmount(amount: Float): String {
        val rounded = (amount * 100).roundToInt() / 100f
        return if (rounded % 1f == 0f) {
            "${rounded.toInt()} ₽"
        } else {
            String.format("%.2f ₽", rounded)
        }
    }
}
