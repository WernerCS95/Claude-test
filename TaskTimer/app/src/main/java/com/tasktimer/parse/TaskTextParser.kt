package com.tasktimer.parse

import kotlin.math.roundToInt

/**
 * Pulls a timer out of free text, e.g.
 *   "Load nuts into bakkie 15m"     -> "Load nuts into bakkie", 15
 *   "Call Steelco in 30 min"        -> "Call Steelco", 30
 *   "Check tanker 1h30m" / "1.5h"   -> 90
 * If several times appear, the LAST one wins (that's where people type it).
 * "15mm" and "M16" are left alone.
 */
object TaskTextParser {

    data class Result(val title: String, val minutes: Int?)

    private val TIME = Regex(
        """(?:\b(?:in|for)\s+)?(?<![\d.,])\b""" +
            """(?:(\d+(?:[.,]\d+)?)\s*(?:hours?|hrs?|h)(?:\s*(\d+)\s*(?:minutes?|mins?|m))?""" +
            """|(\d+)\s*(?:minutes?|mins?|m))\b""",
        RegexOption.IGNORE_CASE,
    )

    private const val MAX_MINUTES = 7 * 24 * 60

    fun parse(input: String): Result {
        val match = TIME.findAll(input).lastOrNull()
            ?: return Result(clean(input), null)

        val hours = match.groupValues[1].replace(',', '.').toDoubleOrNull()
        val extraMinutes = match.groupValues[2].toIntOrNull() ?: 0
        val plainMinutes = match.groupValues[3].toIntOrNull()

        val minutes = when {
            hours != null -> (hours * 60).roundToInt() + extraMinutes
            plainMinutes != null -> plainMinutes
            else -> 0
        }
        if (minutes <= 0 || minutes > MAX_MINUTES) return Result(clean(input), null)

        return Result(clean(input.removeRange(match.range)), minutes)
    }

    private fun clean(text: String): String =
        text.replace(Regex("""\s+"""), " ")
            .trim()
            .trim('-', '–', ',', ':', ';', ' ')
}
