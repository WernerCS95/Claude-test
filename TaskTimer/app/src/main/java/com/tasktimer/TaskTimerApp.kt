package com.tasktimer

import android.app.Application
import android.content.Context
import com.tasktimer.alarm.AlarmScheduler
import com.tasktimer.alarm.Notifications
import com.tasktimer.data.AppDatabase
import com.tasktimer.data.TaskRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class TaskTimerApp : Application() {

    /** Outlives any screen: used for saves that must finish even if the UI closes. */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val repository: TaskRepository by lazy {
        TaskRepository(
            context = this,
            dao = AppDatabase.get(this).taskDao(),
            scheduler = AlarmScheduler(this),
        )
    }

    override fun onCreate() {
        super.onCreate()
        Notifications.createChannel(this)
    }
}

val Context.app: TaskTimerApp get() = applicationContext as TaskTimerApp
val Context.repository: TaskRepository get() = app.repository
