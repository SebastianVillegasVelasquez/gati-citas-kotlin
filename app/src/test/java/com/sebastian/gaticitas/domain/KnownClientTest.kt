package com.sebastian.gaticitas.domain

import com.sebastian.gaticitas.domain.model.Appointment
import com.sebastian.gaticitas.domain.model.AppointmentStatus
import com.sebastian.gaticitas.domain.model.Client
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDateTime

class KnownClientTest {
    private val start = LocalDateTime.of(2026, 12, 1, 10, 0)
    private val ana = Client(id = 1, name = "Ana")
    private val luz = Client(id = 2, name = "Luz")

    private fun visit(
        client: Client,
        day: Long,
        service: String,
        status: AppointmentStatus = AppointmentStatus.PENDING,
    ) = Appointment(client = client, service = service, startDateTime = start.plusDays(day), status = status)

    @Test
    fun `remembers the latest visit that was not cancelled`() {
        val known =
            knownClients(
                listOf(
                    visit(ana, 0, "manos"),
                    visit(ana, 5, "pies"),
                    visit(ana, 9, "press on", AppointmentStatus.CANCELLED),
                ),
            )

        assertEquals("pies", known.single().lastVisit?.service)
    }

    @Test
    fun `most recently booked clients come first`() {
        val known = knownClients(listOf(visit(ana, 0, "manos"), visit(luz, 3, "pies")))

        assertEquals(listOf("Luz", "Ana"), known.map { it.client.name })
    }

    @Test
    fun `a client with only cancelled visits is still known`() {
        val known = knownClients(listOf(visit(ana, 0, "manos", AppointmentStatus.CANCELLED)))

        assertNull(known.single().lastVisit)
    }
}
