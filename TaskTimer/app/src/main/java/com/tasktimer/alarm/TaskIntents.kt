package com.tasktimer.alarm

import android.content.BroadcastReceiver
import android.net.Uri
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

object TaskIntents {
    const val EXTRA_TASK_ID = "com.tasktimer.extra.TASK_ID"

    /** A unique data Uri per task keeps each task's PendingIntents separate. */
    fun taskUri(taskId: Long): Uri = Uri.parse("tasktimer://task/$taskId")
}

/** Run suspend work from a receiver without Android killing it halfway. */
fun BroadcastReceiver.runAsync(block: suspend () -> Unit) {
    val pending = goAsync()
    CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
        try {
            block()
        } finally {
            pending.finish()
        }
    }
}
