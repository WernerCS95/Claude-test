package com.tasktimer.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.tasktimer.repository

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_FIRE) return
        val taskId = intent.getLongExtra(TaskIntents.EXTRA_TASK_ID, -1L)
        if (taskId < 0) return
        runAsync { context.repository.onAlarmFired(taskId) }
    }

    companion object {
        const val ACTION_FIRE = "com.tasktimer.action.ALARM_FIRE"
    }
}
