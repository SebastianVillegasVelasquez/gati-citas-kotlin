package com.sebastian.gaticitas.domain

import com.sebastian.gaticitas.domain.model.Appointment
import com.sebastian.gaticitas.domain.model.AppointmentStatus
import com.sebastian.gaticitas.domain.model.Client
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class FreeSlotTest {
    private val date = LocalDate.of(2026, 12, 23)
    private val dayBefore = date.minusDays(1).atTime(12, 0)

    private fun appointment(
        hour: Int,
        minute: Int = 0,
        duration: Int = 60,
        status: AppointmentStatus = AppointmentStatus.PENDING,
    ) = Appointment(
        client = Client(name = "Ana"),
        service = "manos",
        startDateTime = date.atTime(hour, minute),
        durationMinutes = duration,
        status = status,
    )

    private fun slot(
        start: String,
        end: String,
    ) = FreeSlot(LocalTime.parse(start), LocalTime.parse(end))

    @Test
    fun `empty day is one slot`() {
        assertEquals(listOf(slot("08:00", "20:00")), freeSlots(date, dayBefore, emptyList()))
    }

    @Test
    fun `leaves the minimum gap around an appointment`() {
        assertEquals(
            listOf(slot("08:00", "09:45"), slot("11:15", "20:00")),
            freeSlots(date, dayBefore, listOf(appointment(10))),
        )
    }

    @Test
    fun `gaps shorter than half an hour are not offered`() {
        // Free between 11:15 and 11:30 once the gaps are taken off.
        assertEquals(
            listOf(slot("08:00", "09:45"), slot("12:45", "20:00")),
            freeSlots(date, dayBefore, listOf(appointment(11, 45, 45), appointment(10))),
        )
    }

    @Test
    fun `cancelled appointments leave the time free`() {
        assertEquals(
            listOf(slot("08:00", "20:00")),
            freeSlots(date, dayBefore, listOf(appointment(10, status = AppointmentStatus.CANCELLED))),
        )
    }

    @Test
    fun `today starts at the next quarter hour`() {
        assertEquals(listOf(slot("14:15", "20:00")), freeSlots(date, date.atTime(14, 5), emptyList()))
    }

    @Test
    fun `appointments outside the working day do not stretch it`() {
        assertEquals(listOf(slot("08:00", "20:00")), freeSlots(date, dayBefore, listOf(appointment(21))))
    }

    @Test
    fun `past days and finished days have none`() {
        assertEquals(emptyList<FreeSlot>(), freeSlots(date, date.plusDays(1).atTime(9, 0), emptyList()))
        assertEquals(emptyList<FreeSlot>(), freeSlots(date, date.atTime(21, 0), emptyList()))
    }
}
