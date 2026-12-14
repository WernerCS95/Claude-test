package com.tasktimer.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tasktimer.data.Task
import com.tasktimer.util.formatClock
import com.tasktimer.util.formatDuration
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    tasks: List<Task>,
    notificationsAllowed: Boolean,
    exactAlarmsAllowed: Boolean,
    onAddClick: () -> Unit,
    onDone: (Long) -> Unit,
    onSnooze: (Long) -> Unit,
    onDelete: (Long) -> Unit,
    onClearDone: () -> Unit,
    onFixNotifications: () -> Unit,
    onFixExactAlarms: () -> Unit,
) {
    // Ticks every second so countdowns move and tasks turn red the moment they're late.
    val now by produceState(System.currentTimeMillis()) {
        while (true) {
            delay(1_000)
            value = System.currentTimeMillis()
        }
    }

    val open = tasks.filter { !it.isDone }.sortedBy { it.dueAt }
    val done = tasks.filter { it.isDone }.sortedByDescending { it.doneAt ?: 0L }
    val lateCount = open.count { it.isLate(now) }
    val colors = MaterialTheme.colorScheme

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Task Timer", fontWeight = FontWeight.Bold)
                        Text(
                            "${open.size} open · $lateCount late",
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.primary,
                    titleContentColor = colors.onPrimary,
                ),
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddClick,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Add task", fontWeight = FontWeight.Bold) },
                containerColor = colors.secondary,
                contentColor = colors.onSecondary,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding() + 12.dp,
                bottom = padding.calculateBottomPadding() + 96.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (!notificationsAllowed) {
                item {
                    WarningBanner("Notifications are off. You won't hear any reminders.", "Turn on", onFixNotifications)
                }
            }
            if (!exactAlarmsAllowed) {
                item {
                    WarningBanner("Exact alarms are off. Reminders may come late.", "Fix", onFixExactAlarms)
                }
            }

            item { SectionHeader("Open (${open.size})") }

            if (open.isEmpty()) {
                item { EmptyState() }
            }
            items(open, key = { it.id }) { task ->
                OpenTaskCard(task, now, onDone, onSnooze, onDelete)
            }

            if (done.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SectionHeader("Done (${done.size})", Modifier.weight(1f))
                        TextButton(onClick = onClearDone) { Text("Clear done") }
                    }
                }
                items(done, key = { it.id }) { task ->
                    DoneTaskRow(task, onDelete)
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
    )
}

@Composable
private fun EmptyState() {
    Text(
        text = "Nothing open.\nTap Add task when the boss gives you a job.",
        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun WarningBanner(message: String, action: String, onAction: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.Warning, contentDescription = null)
            Spacer(Modifier.width(10.dp))
            Text(message, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            TextButton(onClick = onAction) { Text(action, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
private fun OpenTaskCard(
    task: Task,
    now: Long,
    onDone: (Long) -> Unit,
    onSnooze: (Long) -> Unit,
    onDelete: (Long) -> Unit,
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    val late = task.isLate(now)
    var menuOpen by remember { mutableStateOf(false) }

    val status = buildString {
        if (late) {
            append("LATE · ${formatDuration(now - task.dueAt)} over · was due ${formatClock(context, task.dueAt)}")
        } else {
            append("${formatDuration(task.dueAt - now)} left · due ${formatClock(context, task.dueAt)}")
        }
        val next = task.nextAlarmAt
        if (next != null && next > task.dueAt) append(" · next nag ${formatClock(context, next)}")
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (late) colors.errorContainer else colors.surfaceContainerHigh,
        ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(
                checked = false,
                onCheckedChange = { onDone(task.id) },
                colors = CheckboxDefaults.colors(
                    uncheckedColor = if (late) colors.error else colors.primary,
                ),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (late) colors.error else colors.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = status,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = if (late) FontWeight.Bold else FontWeight.Normal,
                    color = if (late) colors.error else colors.onSurfaceVariant,
                )
                if (!late) {
                    val total = (task.dueAt - task.createdAt).coerceAtLeast(1L)
                    val fraction = ((now - task.createdAt).toFloat() / total).coerceIn(0f, 1f)
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { fraction },
                        modifier = Modifier.fillMaxWidth().height(4.dp),
                        color = colors.secondary,
                        trackColor = colors.secondary.copy(alpha = 0.2f),
                    )
                }
            }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "More")
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("Snooze 15 min") },
                        onClick = { menuOpen = false; onSnooze(task.id) },
                    )
                    DropdownMenuItem(
                        text = { Text("Delete") },
                        onClick = { menuOpen = false; onDelete(task.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun DoneTaskRow(task: Task, onDelete: (Long) -> Unit) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(0.5f)
            .padding(start = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Check, contentDescription = null, tint = colors.primary)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = task.title,
                style = MaterialTheme.typography.bodyLarge,
                textDecoration = TextDecoration.LineThrough,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            task.doneAt?.let {
                Text(
                    text = "Done ${formatClock(context, it)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }
        IconButton(onClick = { onDelete(task.id) }) {
            Icon(Icons.Filled.Delete, contentDescription = "Delete")
        }
    }
}
