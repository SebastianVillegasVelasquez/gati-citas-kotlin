package com.sebastian.gaticitas.reminders

import com.sebastian.gaticitas.domain.model.Appointment
import com.sebastian.gaticitas.domain.model.Client
import com.sebastian.gaticitas.ui.format.formatTime
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime
import java.time.LocalTime

class ReminderTextTest {
    private val start = LocalDateTime.of(2026, 12, 22, 14, 30)

    private fun appointments(count: Int) =
        (1..count).map {
            Appointment(
                id = it.toLong(),
                client = Client(name = "Carolina"),
                service = "Press On",
                startDateTime = start,
            )
        }

    @Test
    fun `summary line has time, client and service`() {
        val time = formatTime(LocalTime.of(14, 30))

        assertEquals(listOf("$time, Carolina, press on"), summaryLines(appointments(1)).lines)
    }

    @Test
    fun `summary shows five appointments and counts the rest`() {
        val result = summaryLines(appointments(8))

        assertEquals(5, result.lines.size)
        assertEquals(3, result.hiddenCount)
    }

    @Test
    fun `summary with few appointments hides none`() {
        assertEquals(0, summaryLines(appointments(5)).hiddenCount)
    }

    @Test
    fun `minutes left rounds up so a few seconds of delay do not change the text`() {
        assertEquals(60, minutesLeft(start.minusMinutes(60), start))
        assertEquals(30, minutesLeft(start.minusMinutes(30).plusSeconds(2), start))
        assertEquals(12, minutesLeft(start.minusMinutes(12), start))
    }
}
