package com.sebastian.gaticitas.domain

import com.sebastian.gaticitas.domain.model.Appointment
import com.sebastian.gaticitas.domain.model.AppointmentStatus
import com.sebastian.gaticitas.domain.model.Client
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.LocalDateTime

class AppointmentConflictDetectorTest {
    private val client = Client(id = 1, name = "Ana")
    private val day = LocalDateTime.of(2026, 12, 15, 0, 0)

    private fun appointment(
        id: Long,
        hour: Int,
        minute: Int = 0,
        duration: Int = 60,
        status: AppointmentStatus = AppointmentStatus.PENDING,
    ) = Appointment(
        id = id,
        client = client,
        service = "manos",
        startDateTime = day.withHour(hour).withMinute(minute),
        durationMinutes = duration,
        status = status,
    )

    @Test
    fun `no conflict when appointments are far apart`() {
        val candidate = appointment(id = 1, hour = 10)
        val existing = listOf(appointment(id = 2, hour = 14))

        assertTrue(AppointmentConflictDetector.findConflicts(candidate, existing).isEmpty())
    }

    @Test
    fun `reports overlap when candidate starts inside another appointment`() {
        val candidate = appointment(id = 1, hour = 10, minute = 30)
        val other = appointment(id = 2, hour = 10)

        val result = AppointmentConflictDetector.findConflicts(candidate, listOf(other))

        assertEquals(listOf(AppointmentConflict(other, ConflictType.OVERLAP)), result)
    }

    @Test
    fun `reports overlap when candidate fully contains another appointment`() {
        val candidate = appointment(id = 1, hour = 10, duration = 180)
        val other = appointment(id = 2, hour = 11, duration = 30)

        val result = AppointmentConflictDetector.findConflicts(candidate, listOf(other))

        assertEquals(ConflictType.OVERLAP, result.single().type)
    }

    @Test
    fun `back to back appointments are too close not overlapping`() {
        val candidate = appointment(id = 1, hour = 11)
        val other = appointment(id = 2, hour = 10)

        val result = AppointmentConflictDetector.findConflicts(candidate, listOf(other))

        assertEquals(ConflictType.TOO_CLOSE, result.single().type)
    }

    @Test
    fun `gap smaller than minimum is too close`() {
        val candidate = appointment(id = 1, hour = 11, minute = 10)
        val other = appointment(id = 2, hour = 10)

        val result = AppointmentConflictDetector.findConflicts(candidate, listOf(other))

        assertEquals(ConflictType.TOO_CLOSE, result.single().type)
    }

    @Test
    fun `gap equal to minimum is not a conflict`() {
        val candidate = appointment(id = 1, hour = 11, minute = 15)
        val other = appointment(id = 2, hour = 10)

        assertTrue(AppointmentConflictDetector.findConflicts(candidate, listOf(other)).isEmpty())
    }

    @Test
    fun `too close works when the other appointment comes after the candidate`() {
        val candidate = appointment(id = 1, hour = 10)
        val other = appointment(id = 2, hour = 11, minute = 5)

        val result = AppointmentConflictDetector.findConflicts(candidate, listOf(other))

        assertEquals(ConflictType.TOO_CLOSE, result.single().type)
    }

    @Test
    fun `cancelled appointments are ignored`() {
        val candidate = appointment(id = 1, hour = 10)
        val cancelled = appointment(id = 2, hour = 10, status = AppointmentStatus.CANCELLED)

        assertTrue(AppointmentConflictDetector.findConflicts(candidate, listOf(cancelled)).isEmpty())
    }

    @Test
    fun `editing an appointment does not conflict with itself`() {
        val candidate = appointment(id = 1, hour = 10)
        val storedVersion = appointment(id = 1, hour = 10, minute = 30)

        assertTrue(AppointmentConflictDetector.findConflicts(candidate, listOf(storedVersion)).isEmpty())
    }

    @Test
    fun `custom minimum gap is respected`() {
        val candidate = appointment(id = 1, hour = 11, minute = 20)
        val other = appointment(id = 2, hour = 10)

        val result =
            AppointmentConflictDetector.findConflicts(
                candidate,
                listOf(other),
                minGap = Duration.ofMinutes(30),
            )

        assertEquals(ConflictType.TOO_CLOSE, result.single().type)
    }

    @Test
    fun `endDateTime adds duration to start`() {
        assertEquals(day.withHour(11).withMinute(30), appointment(id = 1, hour = 10, duration = 90).endDateTime)
    }

    @Test
    fun `duration must be positive`() {
        assertThrows(IllegalArgumentException::class.java) { appointment(id = 1, hour = 10, duration = 0) }
    }
}
