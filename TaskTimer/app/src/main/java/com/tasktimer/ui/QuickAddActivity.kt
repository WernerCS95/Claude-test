package com.tasktimer.ui

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.tasktimer.app
import com.tasktimer.util.formatClock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Floating quick-add sheet. Opened by the widget "+" and the in-app Add task button. */
class QuickAddActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            TaskTimerTheme {
                QuickAddScreen(
                    onCancel = { finish() },
                    onAdd = { title, minutes -> addAndClose(title, minutes) },
                )
            }
        }
    }

    private fun addAndClose(title: String, minutes: Int) {
        val appContext = applicationContext
        // appScope so the save completes even though this screen closes immediately.
        app.appScope.launch {
            val task = app.repository.addTask(title, minutes)
            withContext(Dispatchers.Main) {
                Toast.makeText(
                    appContext,
                    "Reminder set for ${formatClock(appContext, task.dueAt)}",
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }
        finish()
    }
}
