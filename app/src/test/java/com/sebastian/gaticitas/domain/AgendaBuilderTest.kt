package com.sebastian.gaticitas.domain

import com.sebastian.gaticitas.domain.model.Appointment
import com.sebastian.gaticitas.domain.model.AppointmentStatus
import com.sebastian.gaticitas.domain.model.Client
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class AgendaBuilderTest {
    private val day = LocalDateTime.of(2026, 12, 21, 0, 0)
    private val now = day.withHour(12).withMinute(30)

    private fun appointment(
        id: Long,
        hour: Int,
        minute: Int = 0,
        duration: Int = 60,
        status: AppointmentStatus = AppointmentStatus.PENDING,
    ) = Appointment(
        id = id,
        client = Client(id = id, name = "Client $id"),
        service = "manos",
        startDateTime = day.withHour(hour).withMinute(minute),
        durationMinutes = duration,
        status = status,
    )

    private fun ids(list: List<Appointment>) = list.map { it.id }

    @Test
    fun `needs review only when ended and still pending or confirmed`() {
        assertTrue(appointment(1, 10).needsReview(now))
        assertTrue(appointment(1, 10, status = AppointmentStatus.CONFIRMED).needsReview(now))
        assertFalse(appointment(1, 10, status = AppointmentStatus.COMPLETED).needsReview(now))
        assertFalse(appointment(1, 10, status = AppointmentStatus.CANCELLED).needsReview(now))
        assertFalse(appointment(1, 14).needsReview(now))
    }

    @Test
    fun `appointment ending exactly now does not need review`() {
        assertFalse(appointment(1, 11, minute = 30).needsReview(now))
    }

    @Test
    fun `next is the earliest active appointment that has not ended`() {
        val agenda = AgendaBuilder.build(listOf(appointment(2, 16), appointment(1, 14)), now, isToday = true)

        assertEquals(1L, agenda.next?.id)
        assertEquals(listOf(2L), ids(agenda.later))
    }

    @Test
    fun `appointment in progress is the next one`() {
        val agenda = AgendaBuilder.build(listOf(appointment(1, 12), appointment(2, 14)), now, isToday = true)

        assertEquals(1L, agenda.next?.id)
    }

    @Test
    fun `appointments needing review are excluded from the day lists`() {
        val agenda = AgendaBuilder.build(listOf(appointment(1, 9), appointment(2, 14)), now, isToday = true)

        assertEquals(2L, agenda.next?.id)
        assertTrue(agenda.earlier.isEmpty())
        assertTrue(agenda.later.isEmpty())
    }

    @Test
    fun `finished and cancelled appointments go to earlier`() {
        val agenda =
            AgendaBuilder.build(
                listOf(
                    appointment(1, 9, status = AppointmentStatus.COMPLETED),
                    appointment(2, 10, status = AppointmentStatus.CANCELLED),
                    appointment(3, 14),
                ),
                now,
                isToday = true,
            )

        assertEquals(listOf(1L, 2L), ids(agenda.earlier))
        assertEquals(3L, agenda.next?.id)
    }

    @Test
    fun `overlapping appointment in progress is listed as later not earlier`() {
        val agenda =
            AgendaBuilder.build(
                listOf(appointment(1, 12), appointment(2, 12, minute = 15)),
                now,
                isToday = true,
            )

        assertEquals(1L, agenda.next?.id)
        assertEquals(listOf(2L), ids(agenda.later))
        assertTrue(agenda.earlier.isEmpty())
    }

    @Test
    fun `other days are a single list sorted by time with no next`() {
        val agenda = AgendaBuilder.build(listOf(appointment(2, 16), appointment(1, 9)), now, isToday = false)

        assertNull(agenda.next)
        assertEquals(listOf(1L, 2L), ids(agenda.later))
        assertTrue(agenda.earlier.isEmpty())
    }

    @Test
    fun `empty day gives an empty agenda`() {
        assertTrue(AgendaBuilder.build(emptyList(), now, isToday = true).isEmpty)
    }
}
