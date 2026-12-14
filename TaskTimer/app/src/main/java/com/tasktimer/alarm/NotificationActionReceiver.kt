package com.tasktimer.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.tasktimer.repository

/** Handles the Done and Snooze 15 min buttons on the reminder notification. */
class NotificationActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getLongExtra(TaskIntents.EXTRA_TASK_ID, -1L)
        if (taskId < 0) return
        when (intent.action) {
            ACTION_DONE -> runAsync { context.repository.markDone(taskId) }
            ACTION_SNOOZE -> runAsync { context.repository.snooze(taskId) }
        }
    }

    companion object {
        const val ACTION_DONE = "com.tasktimer.action.DONE"
        const val ACTION_SNOOZE = "com.tasktimer.action.SNOOZE"
    }
}
