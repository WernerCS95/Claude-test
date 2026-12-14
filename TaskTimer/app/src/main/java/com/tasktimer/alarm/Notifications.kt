package com.tasktimer.alarm

import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.tasktimer.R
import com.tasktimer.data.Task
import com.tasktimer.ui.MainActivity
import com.tasktimer.util.formatClock
import com.tasktimer.util.promptCase

object Notifications {

    /**
     * Channel settings (sound, vibration) are locked once created. If you change
     * them here, bump the id (v2, v3...) so phones pick up the new settings.
     */
    const val CHANNEL_ID = "task_alarms_v1"

    /**
     * true = the sound keeps looping until you touch the notification.
     * Good for a noisy factory floor. Set to false for one play per reminder.
     */
    private const val INSISTENT = true

    private val VIBRATION = longArrayOf(0, 600, 250, 600, 250, 600, 250, 1200)

    private const val AMBER = 0xFFFFB300.toInt()

    fun createChannel(context: Context) {
        val sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        // USAGE_ALARM plays on the alarm volume, which is normally loud.
        val audio = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.channel_name),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = context.getString(R.string.channel_description)
            setSound(sound, audio)
            enableVibration(true)
            vibrationPattern = VIBRATION
            enableLights(true)
            lightColor = AMBER
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    @SuppressLint("MissingPermission") // checked by canPost()
    fun showReminder(context: Context, task: Task, reminderNumber: Int, totalReminders: Int) {
        if (!canPost(context)) return

        val title = "Did you ${promptCase(task.title)} yet?"
        val detail = buildString {
            append("Due ${formatClock(context, task.dueAt)}")
            append(" · reminder $reminderNumber of $totalReminders")
            if (reminderNumber >= totalReminders) append(" (last one)")
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(AMBER)
            .setContentTitle(title)
            .setContentText(detail)
            .setStyle(NotificationCompat.BigTextStyle().bigText("${task.title}\n$detail"))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setVibrate(VIBRATION)
            .setWhen(task.dueAt)
            .setShowWhen(true)
            .setAutoCancel(false)
            .setContentIntent(openAppIntent(context))
            .addAction(0, "Done", actionIntent(context, task.id, NotificationActionReceiver.ACTION_DONE))
            .addAction(0, "Snooze 15 min", actionIntent(context, task.id, NotificationActionReceiver.ACTION_SNOOZE))
            .build()

        if (INSISTENT) notification.flags = notification.flags or Notification.FLAG_INSISTENT

        NotificationManagerCompat.from(context).notify(task.id.toInt(), notification)
    }

    fun cancel(context: Context, taskId: Long) {
        NotificationManagerCompat.from(context).cancel(taskId.toInt())
    }

    private fun canPost(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    private fun openAppIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        return PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun actionIntent(context: Context, taskId: Long, action: String): PendingIntent {
        val intent = Intent(context, NotificationActionReceiver::class.java).apply {
            this.action = action
            data = TaskIntents.taskUri(taskId)
            putExtra(TaskIntents.EXTRA_TASK_ID, taskId)
        }
        return PendingIntent.getBroadcast(
            context, taskId.toInt(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
