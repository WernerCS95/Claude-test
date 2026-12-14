package com.tasktimer.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.tasktimer.data.Task
import com.tasktimer.repository
import com.tasktimer.ui.MainActivity
import com.tasktimer.ui.QuickAddActivity
import com.tasktimer.util.formatClock

private val Bg = Color(0xFF0F2326)
private val RowBg = Color(0xFF173236)
private val Aqua = Color(0xFF4DD0E1)
private val Amber = Color(0xFFFFB300)
private val Late = Color(0xFFFF6B6B)
private val TextMain = Color(0xFFE8F6F7)
private val TextMuted = Color(0xFF8FB3B7)
private val OnAmber = Color(0xFF2A1C00)

private val LastRefreshKey = longPreferencesKey("last_refresh")

class TaskWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repo = context.repository
        val initial = repo.getOpenTasks()

        provideContent {
            val tasks by repo.openTasks.collectAsState(initial)
            // Reading this key means refreshAll() forces a redraw, so "late" is re-checked.
            val refreshedAt = currentState<Preferences>()[LastRefreshKey] ?: 0L
            val now = maxOf(refreshedAt, System.currentTimeMillis())
            WidgetContent(context, tasks, now)
        }
    }

    companion object {
        suspend fun refreshAll(context: Context) {
            val manager = GlanceAppWidgetManager(context)
            val widget = TaskWidget()
            manager.getGlanceIds(TaskWidget::class.java).forEach { glanceId ->
                updateAppWidgetState(context, glanceId) { prefs ->
                    prefs[LastRefreshKey] = System.currentTimeMillis()
                }
                widget.update(context, glanceId)
            }
        }
    }
}

@Composable
private fun WidgetContent(context: Context, tasks: List<Task>, now: Long) {
    val lateCount = tasks.count { it.isLate(now) }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(Bg)
            .cornerRadius(20.dp)
            .padding(12.dp),
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = GlanceModifier
                    .defaultWeight()
                    .clickable(actionStartActivity<MainActivity>()),
            ) {
                Text(
                    text = "Task Timer",
                    style = TextStyle(color = ColorProvider(Aqua), fontSize = 16.sp, fontWeight = FontWeight.Bold),
                )
                Text(
                    text = "${tasks.size} open · $lateCount late",
                    style = TextStyle(
                        color = ColorProvider(if (lateCount > 0) Late else TextMuted),
                        fontSize = 12.sp,
                        fontWeight = if (lateCount > 0) FontWeight.Bold else FontWeight.Normal,
                    ),
                )
            }
            Box(
                modifier = GlanceModifier
                    .size(44.dp)
                    .cornerRadius(22.dp)
                    .background(Amber)
                    .clickable(actionStartActivity<QuickAddActivity>()),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "+",
                    style = TextStyle(color = ColorProvider(OnAmber), fontSize = 26.sp, fontWeight = FontWeight.Bold),
                )
            }
        }

        Spacer(GlanceModifier.height(8.dp))

        if (tasks.isEmpty()) {
            Text(
                text = "All clear. Tap + when the boss gives you a job.",
                style = TextStyle(color = ColorProvider(TextMuted), fontSize = 13.sp),
            )
        } else {
            LazyColumn(modifier = GlanceModifier.fillMaxSize()) {
                items(tasks, itemId = { it.id }) { task ->
                    WidgetTaskRow(context, task, now)
                }
            }
        }
    }
}

@Composable
private fun WidgetTaskRow(context: Context, task: Task, now: Long) {
    val late = task.isLate(now)
    val status = if (late) {
        "LATE · ${(now - task.dueAt) / 60_000}m over"
    } else {
        "due ${formatClock(context, task.dueAt)}"
    }

    Column(modifier = GlanceModifier.fillMaxWidth().padding(bottom = 6.dp)) {
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(RowBg)
                .cornerRadius(12.dp)
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = GlanceModifier
                    .width(4.dp)
                    .height(34.dp)
                    .cornerRadius(2.dp)
                    .background(if (late) Late else Aqua),
            ) {}
            Spacer(GlanceModifier.width(8.dp))
            Column(
                modifier = GlanceModifier
                    .defaultWeight()
                    .clickable(actionStartActivity<MainActivity>()),
            ) {
                Text(
                    text = task.title,
                    maxLines = 1,
                    style = TextStyle(
                        color = ColorProvider(if (late) Late else TextMain),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                Text(
                    text = status,
                    maxLines = 1,
                    style = TextStyle(color = ColorProvider(if (late) Late else TextMuted), fontSize = 12.sp),
                )
            }
            Box(
                modifier = GlanceModifier
                    .size(34.dp)
                    .cornerRadius(17.dp)
                    .background(Bg)
                    .clickable(
                        actionRunCallback<MarkDoneAction>(
                            actionParametersOf(MarkDoneAction.TaskIdKey to task.id),
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "✓",
                    style = TextStyle(color = ColorProvider(Aqua), fontSize = 18.sp, fontWeight = FontWeight.Bold),
                )
            }
        }
    }
}

/** The ✓ on each widget row. */
class MarkDoneAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val id = parameters[TaskIdKey] ?: return
        context.repository.markDone(id)
    }

    companion object {
        val TaskIdKey = ActionParameters.Key<Long>("taskId")
    }
}
