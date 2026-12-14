package com.tasktimer.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val createdAt: Long,
    /** When the timer runs out. After this the task counts as late. */
    val dueAt: Long,
    /** When the next alarm will fire. Null once the nag chain is used up (or done). */
    val nextAlarmAt: Long?,
    /** Alarms fired in the current cycle: 1 = first alert, 2..4 = the 5-minute repeats. */
    val remindersSent: Int = 0,
    val isDone: Boolean = false,
    val doneAt: Long? = null,
) {
    fun isLate(now: Long): Boolean = !isDone && now >= dueAt
}
