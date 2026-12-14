package com.tasktimer.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tasktimer.app
import com.tasktimer.data.Task
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application.app
    private val repo = app.repository

    val tasks: StateFlow<List<Task>> = repo.tasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // appScope, not viewModelScope: a tap on Done must finish even if the screen closes.
    fun markDone(id: Long) { app.appScope.launch { repo.markDone(id) } }
    fun snooze(id: Long) { app.appScope.launch { repo.snooze(id) } }
    fun delete(id: Long) { app.appScope.launch { repo.delete(id) } }
    fun clearDone() { app.appScope.launch { repo.clearDone() } }
}
