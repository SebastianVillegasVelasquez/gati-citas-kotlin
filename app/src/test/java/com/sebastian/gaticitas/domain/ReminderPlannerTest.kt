package com.sebastian.gaticitas.domain

import com.sebastian.gaticitas.domain.model.Appointment
import com.sebastian.gaticitas.domain.model.AppointmentStatus
import com.sebastian.gaticitas.domain.model.Client
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class ReminderPlannerTest {
    private val today = LocalDate.of(2026, 12, 22)
    private val summaryTime = LocalTime.of(8, 0)

    private fun at(
        hour: Int,
        minute: Int = 0,
        date: LocalDate = today,
    ): LocalDateTime = date.atTime(hour, minute)

    private fun appointment(
        id: Long,
        start: LocalDateTime,
        status: AppointmentStatus = AppointmentStatus.PENDING,
    ) = Appointment(
        id = id,
        client = Client(id = id, name = "Client $id"),
        service = "manos",
        startDateTime = start,
        status = status,
    )

    private fun next(
        after: LocalDateTime,
        vararg appointments: Appointment,
    ) = ReminderPlanner.nextTriggerAfter(appointments.toList(), after, summaryTime)

    private fun due(
        after: LocalDateTime,
        now: LocalDateTime,
        vararg appointments: Appointment,
    ) = ReminderPlanner.due(appointments.toList(), after, now, summaryTime)

    @Test
    fun `without appointments the next alarm is the summary`() {
        assertEquals(at(8), next(at(7)))
        assertEquals(at(8, date = today.plusDays(1)), next(at(8)))
    }

    @Test
    fun `next alarm walks through one hour and half hour`() {
        val appointment = appointment(1, at(14, 30))

        assertEquals(at(13, 30), next(at(9), appointment))
        assertEquals(at(14), next(at(13, 30), appointment))
        assertEquals(at(8, date = today.plusDays(1)), next(at(14), appointment))
    }

    @Test
    fun `an early appointment rings before the summary`() {
        assertEquals(at(7), next(at(6), appointment(1, at(8))))
    }

    @Test
    fun `cancelled and completed appointments do not ring`() {
        val cancelled = appointment(1, at(14), AppointmentStatus.CANCELLED)
        val completed = appointment(2, at(15), AppointmentStatus.COMPLETED)

        assertEquals(at(8, date = today.plusDays(1)), next(at(9), cancelled, completed))
        assertTrue(due(at(9), at(14, 30), cancelled, completed).isEmpty())
    }

    @Test
    fun `an appointment created late only gets the notices that still fit`() {
        val appointment = appointment(1, at(14, 45))

        assertEquals(at(14, 15), next(at(14), appointment))
    }

    @Test
    fun `summary lists the active appointments of the day in order`() {
        val later = appointment(1, at(16))
        val earlier = appointment(2, at(10))
        val cancelled = appointment(3, at(11), AppointmentStatus.CANCELLED)
        val tomorrow = appointment(4, at(10, date = today.plusDays(1)))

        val result = due(at(7), at(8), later, earlier, cancelled, tomorrow)

        assertEquals(listOf(Reminder.DailySummary(today, listOf(earlier, later))), result)
    }

    @Test
    fun `summary goes out on a free day`() {
        assertEquals(listOf(Reminder.DailySummary(today, emptyList())), due(at(7), at(8)))
    }

    @Test
    fun `two appointments at the same time are both due`() {
        val first = appointment(1, at(14))
        val second = appointment(2, at(14))

        val result = due(at(12), at(13), first, second)

        assertEquals(
            listOf(
                Reminder.Upcoming(first, ReminderLead.ONE_HOUR),
                Reminder.Upcoming(second, ReminderLead.ONE_HOUR),
            ),
            result,
        )
    }

    @Test
    fun `a notice already handled is not repeated`() {
        assertTrue(due(at(13), at(13, 10), appointment(1, at(14))).isEmpty())
    }

    @Test
    fun `after a long gap only the closest notice is shown`() {
        val appointment = appointment(1, at(14))

        val result = due(at(12), at(13, 45), appointment)

        assertEquals(listOf(Reminder.Upcoming(appointment, ReminderLead.HALF_HOUR)), result)
    }

    @Test
    fun `a started appointment is no longer notified`() {
        assertTrue(due(at(12), at(14), appointment(1, at(14))).isEmpty())
    }

    @Test
    fun `yesterdays missed summary is dropped`() {
        val yesterday = today.minusDays(1)

        assertTrue(due(at(7, date = yesterday), at(7)).isEmpty())
    }
}
