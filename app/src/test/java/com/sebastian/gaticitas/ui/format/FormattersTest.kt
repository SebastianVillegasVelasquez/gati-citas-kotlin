package com.sebastian.gaticitas.ui.format

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class FormattersTest {
    private val nbsp = 0xA0.toChar()
    private val today = LocalDate.of(2026, 12, 21)

    @Test
    fun `afternoon time uses 12 hour clock with non breaking spaces`() {
        assertEquals("2:30${nbsp}p.${nbsp}m.", formatTime(LocalTime.of(14, 30)))
    }

    @Test
    fun `midnight and noon read as 12`() {
        assertEquals("12:00${nbsp}a.${nbsp}m.", formatTime(LocalTime.of(0, 0)))
        assertEquals("12:05${nbsp}p.${nbsp}m.", formatTime(LocalTime.of(12, 5)))
    }

    @Test
    fun `time parts split digits and period`() {
        val parts = timeParts(LocalTime.of(9, 0))

        assertEquals("9:00", parts.digits)
        assertEquals("a.${nbsp}m.", parts.period)
    }

    @Test
    fun `durations read naturally`() {
        assertEquals("30 min", formatDuration(30))
        assertEquals("1 hora", formatDuration(60))
        assertEquals("2 horas", formatDuration(120))
        assertEquals("1 h 30 min", formatDuration(90))
    }

    @Test
    fun `service is capitalized next to its duration`() {
        assertEquals("Manos, 1 hora", formatServiceAndDuration("manos", 60))
    }

    @Test
    fun `day titles name today tomorrow and yesterday`() {
        assertEquals("Hoy, lunes 21", formatDayTitle(today, today))
        assertEquals("Mañana, martes 22", formatDayTitle(today.plusDays(1), today))
        assertEquals("Ayer, domingo 20", formatDayTitle(today.minusDays(1), today))
        assertEquals("Sábado 26 de diciembre", formatDayTitle(today.plusDays(5), today))
    }

    @Test
    fun `time range shares the period when both ends match`() {
        assertEquals(
            "Hoy, de 2:30 a 3:30${nbsp}p.${nbsp}m.",
            formatWhenRange(today, LocalTime.of(14, 30), LocalTime.of(15, 30), today),
        )
    }

    @Test
    fun `time range writes both periods when they differ`() {
        assertEquals(
            "Mañana, de 11:30${nbsp}a.${nbsp}m. a 12:30${nbsp}p.${nbsp}m.",
            formatWhenRange(today.plusDays(1), LocalTime.of(11, 30), LocalTime.of(12, 30), today),
        )
    }

    @Test
    fun `date badge names today and tomorrow, otherwise day and month`() {
        assertEquals(DateBadge("Hoy", "lun 21"), formatDateBadge(today, today))
        assertEquals(DateBadge("Mañana", "mar 22"), formatDateBadge(today.plusDays(1), today))
        assertEquals(DateBadge("30", "nov"), formatDateBadge(LocalDate.of(2026, 11, 30), today))
    }

    @Test
    fun `time and service reads on one line`() {
        assertEquals("2:30${nbsp}p.${nbsp}m., press on", formatTimeAndService(LocalTime.of(14, 30), "Press on"))
    }

    @Test
    fun `day and time uses la for one o clock and las otherwise`() {
        assertEquals("Hoy a las 12:00${nbsp}p.${nbsp}m.", formatDayAndTime(today, LocalTime.NOON, today))
        assertEquals("Ayer a la 1:00${nbsp}p.${nbsp}m.", formatDayAndTime(today.minusDays(1), LocalTime.of(13, 0), today))
        assertEquals("Sábado 19 a las 3:00${nbsp}p.${nbsp}m.", formatDayAndTime(today.minusDays(2), LocalTime.of(15, 0), today))
    }
}
