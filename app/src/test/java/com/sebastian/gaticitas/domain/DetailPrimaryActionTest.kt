package com.sebastian.gaticitas.domain

import com.sebastian.gaticitas.domain.model.Appointment
import com.sebastian.gaticitas.domain.model.AppointmentStatus
import com.sebastian.gaticitas.domain.model.Client
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime

class DetailPrimaryActionTest {
    private val now = LocalDateTime.of(2026, 12, 21, 12, 0)

    private fun appointment(
        start: LocalDateTime,
        status: AppointmentStatus = AppointmentStatus.PENDING,
    ) = Appointment(client = Client(name = "Ana"), service = "manos", startDateTime = start, status = status)

    @Test
    fun `more than an hour away offers edit`() {
        assertEquals(DetailPrimaryAction.EDIT, appointment(now.plusMinutes(61)).detailPrimaryAction(now))
    }

    @Test
    fun `exactly one hour away offers complete`() {
        assertEquals(DetailPrimaryAction.COMPLETE, appointment(now.plusHours(1)).detailPrimaryAction(now))
    }

    @Test
    fun `started or past appointments offer complete`() {
        assertEquals(DetailPrimaryAction.COMPLETE, appointment(now.minusHours(3)).detailPrimaryAction(now))
    }

    @Test
    fun `completed and cancelled offer reopen`() {
        assertEquals(
            DetailPrimaryAction.REOPEN,
            appointment(now, AppointmentStatus.COMPLETED).detailPrimaryAction(now),
        )
        assertEquals(
            DetailPrimaryAction.REOPEN,
            appointment(now.plusDays(2), AppointmentStatus.CANCELLED).detailPrimaryAction(now),
        )
    }

    @Test
    fun `confirmed behaves like pending`() {
        assertEquals(
            DetailPrimaryAction.EDIT,
            appointment(now.plusHours(5), AppointmentStatus.CONFIRMED).detailPrimaryAction(now),
        )
    }
}
