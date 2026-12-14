package com.tasktimer.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tasktimer.app
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private var notificationsAllowed by mutableStateOf(true)
    private var exactAlarmsAllowed by mutableStateOf(true)

    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { refreshPermissionState() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        // Safety net: re-arms alarms if the app was force-stopped (which wipes them).
        app.appScope.launch { app.repository.rescheduleAll() }

        setContent {
            TaskTimerTheme {
                val vm: TaskViewModel = viewModel()
                val tasks by vm.tasks.collectAsStateWithLifecycle()
                MainScreen(
                    tasks = tasks,
                    notificationsAllowed = notificationsAllowed,
                    exactAlarmsAllowed = exactAlarmsAllowed,
                    onAddClick = { startActivity(Intent(this, QuickAddActivity::class.java)) },
                    onDone = vm::markDone,
                    onSnooze = vm::snooze,
                    onDelete = vm::delete,
                    onClearDone = vm::clearDone,
                    onFixNotifications = ::openNotificationSettings,
                    onFixExactAlarms = ::openExactAlarmSettings,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshPermissionState()
    }

    private fun refreshPermissionState() {
        notificationsAllowed = NotificationManagerCompat.from(this).areNotificationsEnabled()
        exactAlarmsAllowed = app.repository.scheduler.canScheduleExact()
    }

    private fun openNotificationSettings() {
        startActivity(
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, packageName),
        )
    }

    private fun openExactAlarmSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            startActivity(
                Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:$packageName")),
            )
        }
    }
}
