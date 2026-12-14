package com.tasktimer.parse

import org.junit.Assert.assertEquals
import org.junit.Test

class TaskTextParserTest {

    private fun check(input: String, title: String, minutes: Int?) {
        val r = TaskTextParser.parse(input)
        assertEquals("title for '$input'", title, r.title)
        assertEquals("minutes for '$input'", minutes, r.minutes)
    }

    @Test fun minutesShort() = check("Load nuts into bakkie 15m", "Load nuts into bakkie", 15)
    @Test fun minutesWord() = check("Call supplier in 30 min", "Call supplier", 30)
    @Test fun minutesPlural() = check("Order M16 bolts 5mins", "Order M16 bolts", 5)
    @Test fun hoursAndMinutes() = check("Check tanker 1h30m", "Check tanker", 90)
    @Test fun hoursSpaced() = check("Check tanker 1h 30 min", "Check tanker", 90)
    @Test fun decimalHours() = check("Weld order 1.5h", "Weld order", 90)
    @Test fun hoursWord() = check("Move pallets for 2 hours", "Move pallets", 120)
    @Test fun timeAtStart() = check("10m - sweep stores", "sweep stores", 10)
    @Test fun lastTimeWins() = check("Count 3 m of chain 20m", "Count 3 m of chain", 20)
    @Test fun millimetresIgnored() = check("Fetch 15mm plate", "Fetch 15mm plate", null)
    @Test fun decimalMetresIgnored() = check("Fetch 1.5m pipe", "Fetch 1.5m pipe", null)
    @Test fun noTime() = check("Get grease", "Get grease", null)
    @Test fun zeroIgnored() = check("Thing 0m", "Thing 0m", null)
}
