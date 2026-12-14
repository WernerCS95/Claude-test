package com.tasktimer.util

import android.content.Context
import android.text.format.DateFormat
import java.util.Date

fun formatClock(context: Context, millis: Long): String =
    DateFormat.getTimeFormat(context).format(Date(millis))

/** 75_000 -> "1m 15s", 4_500_000 -> "1h 15m". */
fun formatDuration(ms: Long): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val h = totalSec / 3600
    val m = (totalSec % 3600) / 60
    val s = totalSec % 60
    return when {
        h > 0 -> "%dh %02dm".format(h, m)
        m > 0 -> "%dm %02ds".format(m, s)
        else -> "${s}s"
    }
}

/** 90 -> "1h 30m", 15 -> "15 min". */
fun formatMinutes(minutes: Int): String = when {
    minutes >= 60 && minutes % 60 == 0 -> "${minutes / 60}h"
    minutes >= 60 -> "${minutes / 60}h ${minutes % 60}m"
    else -> "$minutes min"
}

/** "Load nuts into bakkie" -> "load nuts into bakkie" so it reads "Did you load nuts...". */
fun promptCase(title: String): String {
    val t = title.trim().trimEnd('.', '!', '?')
    val keepCaps = t.length >= 2 && t[0].isUpperCase() && t[1].isUpperCase() // "VIN plates", "PO 1234"
    return if (keepCaps) t else t.replaceFirstChar { it.lowercase() }
}
