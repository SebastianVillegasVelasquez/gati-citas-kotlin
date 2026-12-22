package com.sebastian.gaticitas

import com.sebastian.gaticitas.domain.model.Appointment
import com.sebastian.gaticitas.domain.model.AppointmentStatus
import com.sebastian.gaticitas.domain.model.Client
import com.sebastian.gaticitas.repository.AppointmentRepository
import kotlinx.coroutines.flow.first
import java.time.LocalDateTime

/** Debug builds only: fills an empty database so the agenda can be seen on an emulator. */
suspend fun seedDemoData(repository: AppointmentRepository) {
    if (repository.getAppointments().first().isNotEmpty()) return

    val now = LocalDateTime.now().withSecond(0).withNano(0)

    fun appointment(
        name: String,
        service: String,
        start: LocalDateTime,
        phone: String? = null,
        durationMinutes: Int = 60,
        status: AppointmentStatus = AppointmentStatus.PENDING,
    ) = Appointment(
        client = Client(name = name, phone = phone),
        service = service,
        startDateTime = start,
        durationMinutes = durationMinutes,
        status = status,
    )

    listOf(
        appointment("Carolina Restrepo", "press on", now.plusMinutes(50), phone = "3001234567", status = AppointmentStatus.CONFIRMED),
        appointment("Yuliana Gómez", "manos", now.plusHours(3)),
        appointment(
            "Gloria Patricia Arango de Villa",
            "acrílicas",
            now.plusHours(3).plusMinutes(30),
            durationMinutes = 120,
            status = AppointmentStatus.CONFIRMED,
        ),
        appointment("Luz Marina Ortiz", "manos", now.minusHours(5), status = AppointmentStatus.COMPLETED),
        appointment("Paola Ríos", "pies", now.minusHours(4), status = AppointmentStatus.CANCELLED),
        appointment("Diana Mesa", "pies", now.minusHours(2)),
        appointment("Marta Lucía Pérez", "manos", now.minusDays(1).minusHours(1)),
        appointment("Sandra Cano", "pies", now.plusDays(1)),
    ).forEach { repository.upsertAppointment(it) }
}
