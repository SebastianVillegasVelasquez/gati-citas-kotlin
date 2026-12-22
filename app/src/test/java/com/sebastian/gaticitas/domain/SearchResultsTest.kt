package com.sebastian.gaticitas.domain

import com.sebastian.gaticitas.domain.model.Appointment
import com.sebastian.gaticitas.domain.model.AppointmentStatus
import com.sebastian.gaticitas.domain.model.Client
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class SearchResultsTest {
    private val now = LocalDateTime.of(2026, 12, 21, 12, 0)

    private fun appointment(
        id: Long,
        start: LocalDateTime,
        status: AppointmentStatus = AppointmentStatus.PENDING,
    ) = Appointment(id = id, client = Client(id = id, name = "Client $id"), service = "manos", startDateTime = start, status = status)

    private fun ids(list: List<Appointment>) = list.map { it.id }

    @Test
    fun `upcoming are soonest first and previous are most recent first`() {
        val results =
            buildSearchResults(
                listOf(
                    appointment(1, now.minusDays(10)),
                    appointment(2, now.plusDays(3)),
                    appointment(3, now.minusDays(1)),
                    appointment(4, now.plusHours(2)),
                ),
                now,
                hasQuery = true,
            )

        assertEquals(listOf(4L, 2L), ids(results.upcoming))
        assertEquals(listOf(3L, 1L), ids(results.previous))
    }

    @Test
    fun `an appointment still in progress counts as upcoming`() {
        val results = buildSearchResults(listOf(appointment(1, now.minusMinutes(30))), now, hasQuery = true)

        assertEquals(listOf(1L), ids(results.upcoming))
    }

    @Test
    fun `cancelled upcoming appointments are still found when searching`() {
        val results = buildSearchResults(listOf(appointment(1, now.plusDays(1), AppointmentStatus.CANCELLED)), now, hasQuery = true)

        assertEquals(listOf(1L), ids(results.upcoming))
    }

    @Test
    fun `without a query only the next active appointments are listed`() {
        val results =
            buildSearchResults(
                listOf(
                    appointment(1, now.minusDays(2)),
                    appointment(2, now.plusDays(1), AppointmentStatus.CANCELLED),
                    appointment(3, now.plusDays(2)),
                ),
                now,
                hasQuery = false,
            )

        assertEquals(listOf(3L), ids(results.upcoming))
        assertTrue(results.previous.isEmpty())
    }

    @Test
    fun `without a query the list is capped`() {
        val many = (1L..40L).map { appointment(it, now.plusDays(it)) }

        assertEquals(20, buildSearchResults(many, now, hasQuery = false).upcoming.size)
    }

    @Test
    fun `nothing matching gives empty results`() {
        assertTrue(buildSearchResults(emptyList(), now, hasQuery = true).isEmpty)
    }
}
