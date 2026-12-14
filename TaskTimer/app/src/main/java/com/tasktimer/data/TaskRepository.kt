package com.tasktimer.data

import android.content.Context
import com.tasktimer.alarm.AlarmScheduler
import com.tasktimer.alarm.Notifications
import com.tasktimer.widget.TaskWidget
import kotlinx.coroutines.flow.Flow

/**
 * The one place that changes tasks. Every change keeps three things in step:
 * the Room row, the AlarmManager alarm, and the home-screen widget.
 */
class TaskRepository(
    private val context: Context,
    private val dao: TaskDao,
    val scheduler: AlarmScheduler,
) {
    val tasks: Flow<List<Task>> = dao.observeAll()
    val openTasks: Flow<List<Task>> = dao.observeOpen()

    suspend fun getOpenTasks(): List<Task> = dao.getOpen()

    suspend fun addTask(title: String, minutes: Int): Task {
        val now = System.currentTimeMillis()
        val due = now + minutes * MINUTE
        val draft = Task(title = title.trim(), createdAt = now, dueAt = due, nextAlarmAt = due)
        val id = dao.insert(draft)
        scheduler.schedule(id, due)
        refreshWidget()
        return draft.copy(id = id)
    }

    suspend fun markDone(id: Long) {
        val task = dao.getById(id) ?: return
        scheduler.cancel(id)
        Notifications.cancel(context, id)
        if (!task.isDone) {
            dao.update(task.copy(isDone = true, doneAt = System.currentTimeMillis(), nextAlarmAt = null))
        }
        refreshWidget()
    }

    /** Push the next alarm out and start a fresh nag cycle after it. */
    suspend fun snooze(id: Long, minutes: Int = SNOOZE_MINUTES) {
        val task = dao.getById(id) ?: return
        if (task.isDone) return
        val next = System.currentTimeMillis() + minutes * MINUTE
        dao.update(task.copy(nextAlarmAt = next, remindersSent = 0))
        scheduler.schedule(id, next)
        Notifications.cancel(context, id)
        refreshWidget()
    }

    suspend fun delete(id: Long) {
        scheduler.cancel(id)
        Notifications.cancel(context, id)
        dao.deleteById(id)
        refreshWidget()
    }

    suspend fun clearDone() {
        dao.deleteDone()
        refreshWidget()
    }

    /**
     * Called by AlarmReceiver. Shows the notification, then books the next
     * repeat: first alert + up to [MAX_REPEATS] repeats, [REPEAT_MINUTES] apart.
     */
    suspend fun onAlarmFired(id: Long) {
        val task = dao.getById(id) ?: return
        if (task.isDone) return

        val sent = task.remindersSent + 1
        val now = System.currentTimeMillis()
        val next = if (sent <= MAX_REPEATS) now + REPEAT_MINUTES * MINUTE else null

        val updated = task.copy(remindersSent = sent, nextAlarmAt = next)
        dao.update(updated)
        if (next != null) scheduler.schedule(id, next)

        Notifications.showReminder(context, updated, reminderNumber = sent, totalReminders = MAX_REPEATS + 1)
        refreshWidget()
    }

    /** After reboot, app update, permission change, or app start: re-arm every pending alarm. */
    suspend fun rescheduleAll() {
        val now = System.currentTimeMillis()
        dao.getOpen().forEach { task ->
            val at = task.nextAlarmAt ?: return@forEach
            // An alarm that should have fired while the phone was off goes off shortly.
            scheduler.schedule(task.id, maxOf(at, now + 5_000))
        }
        refreshWidget()
    }

    private suspend fun refreshWidget() {
        runCatching { TaskWidget.refreshAll(context) }
    }

    companion object {
        const val MINUTE = 60_000L
        const val MAX_REPEATS = 3
        const val REPEAT_MINUTES = 5
        const val SNOOZE_MINUTES = 15
    }
}
