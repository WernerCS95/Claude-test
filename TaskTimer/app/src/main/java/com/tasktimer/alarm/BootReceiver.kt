package com.tasktimer.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.tasktimer.repository

/** Android forgets every alarm on reboot; this re-arms them from Room. */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action in TRIGGERS) {
            runAsync { context.repository.rescheduleAll() }
        }
    }

    private companion object {
        val TRIGGERS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED",
            "android.intent.action.QUICKBOOT_POWERON",
            "com.htc.intent.action.QUICKBOOT_POWERON",
        )
    }
}
