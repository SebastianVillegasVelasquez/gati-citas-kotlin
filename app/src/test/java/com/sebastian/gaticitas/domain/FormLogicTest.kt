package com.sebastian.gaticitas.domain

import com.sebastian.gaticitas.domain.model.Appointment
import com.sebastian.gaticitas.domain.model.AppointmentStatus
import com.sebastian.gaticitas.domain.model.Client
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class FormLogicTest {
    private val today = LocalDate.of(2026, 12, 21)
    private val now = today.atTime(15, 50)

    private fun appointment(
        name: String,
        hour: Int,
        minute: Int = 0,
        duration: Int = 60,
        status: AppointmentStatus = AppointmentStatus.PENDING,
        id: Long = 1,
    ) = Appointment(
        id = id,
        client = Client(id = id, name = name),
        service = "manos",
        startDateTime = today.atTime(hour, minute),
        durationMinutes = duration,
        status = status,
    )

    // --- normalizeName

    @Test
    fun `normalize removes accents case and extra spaces`() {
        assertEquals("yuliana gomez", normalizeName("  Yuliana   GÓMEZ "))
        assertEquals("munoz", normalizeName("Muñoz"))
    }

    // --- SlotSuggester

    @Test
    fun `earliest start today is the next quarter hour`() {
        assertEquals(LocalTime.of(16, 0), SlotSuggester.earliestStart(today, now))
        assertEquals(LocalTime.of(16, 0), SlotSuggester.earliestStart(today, today.atTime(16, 0)))
        assertEquals(LocalTime.of(16, 15), SlotSuggester.earliestStart(today, today.atTime(16, 1)))
    }

    @Test
    fun `earliest start on another day is nine`() {
        assertEquals(LocalTime.of(9, 0), SlotSuggester.earliestStart(today.plusDays(1), now))
    }

    @Test
    fun `empty day suggests three spaced start times`() {
        val slots = SlotSuggester.suggest(today, now, 60, emptyList())

        assertEquals(listOf(LocalTime.of(16, 0), LocalTime.of(17, 15), LocalTime.of(18, 30)), slots)
    }

    @Test
    fun `suggestions skip times too close to an existing appointment`() {
        val slots = SlotSuggester.suggest(today, now, 60, listOf(appointment("Carolina", 16)))

        assertEquals(LocalTime.of(17, 15), slots.first())
    }

    @Test
    fun `cancelled appointments do not block suggestions`() {
        val cancelled = appointment("Carolina", 16, status = AppointmentStatus.CANCELLED)

        assertEquals(LocalTime.of(16, 0), SlotSuggester.suggest(today, now, 60, listOf(cancelled)).first())
    }

    @Test
    fun `no suggestions after the last start`() {
        assertTrue(SlotSuggester.suggest(today, today.atTime(21, 0), 60, emptyList()).isEmpty())
    }

    @Test
    fun `longer duration needs more room`() {
        val slots = SlotSuggester.suggest(today, now, 120, listOf(appointment("Carolina", 18)))

        assertEquals(listOf(LocalTime.of(19, 15)), slots)
    }

    // --- resolveClient

    @Test
    fun `typed name matching an existing client reuses it and keeps its phone`() {
        val existing = Client(id = 7, name = "Yuliana Gómez", phone = "300")

        val result = resolveClient("yuliana gomez", null, listOf(existing), chosen = null)

        assertEquals(7L, result.id)
        assertEquals("300", result.phone)
    }

    @Test
    fun `unknown name creates a new client`() {
        val result = resolveClient("Ana", " 555 ", listOf(Client(id = 7, name = "Luz")), chosen = null)

        assertEquals(0L, result.id)
        assertEquals("555", result.phone)
    }

    @Test
    fun `chosen client with unchanged name keeps its id and takes the typed phone`() {
        val chosen = Client(id = 7, name = "Luz", phone = "300")

        val result = resolveClient("Luz", "", listOf(chosen), chosen)

        assertEquals(7L, result.id)
        assertNull(result.phone)
    }

    @Test
    fun `changing the name of a chosen client never renames the shared client`() {
        val chosen = Client(id = 7, name = "Luz", phone = "300")

        val result = resolveClient("Marta", null, listOf(chosen), chosen)

        assertEquals(0L, result.id)
        assertEquals("Marta", result.name)
    }

    // --- conflictNotice

    private val candidate = appointment("Nueva", 15, id = 0)

    private fun conflicts(vararg others: Appointment) = AppointmentConflictDetector.findConflicts(candidate, others.toList())

    @Test
    fun `no conflicts gives no notice`() {
        assertNull(conflictNotice(candidate, emptyList()))
    }

    @Test
    fun `single overlap names the other appointment and its times`() {
        val notice = conflictNotice(candidate, conflicts(appointment("Carolina", 14, 30)))

        assertEquals(ConflictNotice.OverlapsOne("Carolina", LocalTime.of(14, 30), LocalTime.of(15, 30)), notice)
    }

    @Test
    fun `several overlaps list every name`() {
        val notice = conflictNotice(candidate, conflicts(appointment("A", 15, id = 2), appointment("B", 15, 30, id = 3)))

        assertEquals(ConflictNotice.OverlapsMany(listOf("A", "B")), notice)
    }

    @Test
    fun `tight gap after the other appointment reports minutes and its end`() {
        val notice = conflictNotice(candidate, conflicts(appointment("Carolina", 13, 50)))

        assertEquals(ConflictNotice.TooCloseOne("Carolina", 10, true, LocalTime.of(14, 50)), notice)
    }

    @Test
    fun `tight gap before the other appointment reports its start`() {
        val notice = conflictNotice(candidate, conflicts(appointment("Carolina", 16, 10)))

        assertEquals(ConflictNotice.TooCloseOne("Carolina", 10, false, LocalTime.of(16, 10)), notice)
    }

    @Test
    fun `overlap outweighs a tight gap`() {
        val notice = conflictNotice(candidate, conflicts(appointment("Near", 16, 5, id = 2), appointment("Over", 15, 30, id = 3)))

        assertEquals(ConflictNotice.OverlapsOne("Over", LocalTime.of(15, 30), LocalTime.of(16, 30)), notice)
    }
}
