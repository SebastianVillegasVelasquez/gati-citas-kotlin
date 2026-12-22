package com.sebastian.gaticitas.data

import com.sebastian.gaticitas.data.local.AppointmentEntity
import com.sebastian.gaticitas.data.local.AppointmentRow
import com.sebastian.gaticitas.data.local.ClientEntity
import com.sebastian.gaticitas.domain.model.Appointment
import com.sebastian.gaticitas.domain.model.AppointmentStatus
import com.sebastian.gaticitas.domain.model.Client
import java.time.LocalDateTime
import java.time.ZoneOffset

// Wall-clock time stored as seconds "as if UTC": no timezone conversion, so an
// appointment at 10:00 stays at 10:00 even if the phone changes timezone.
internal fun LocalDateTime.toEpochSeconds(): Long = toEpochSecond(ZoneOffset.UTC)

internal fun Long.toLocalDateTime(): LocalDateTime = LocalDateTime.ofEpochSecond(this, 0, ZoneOffset.UTC)

internal fun Client.toEntity() = ClientEntity(id = id, name = name, phone = phone)

internal fun Appointment.toEntity(clientId: Long) =
    AppointmentEntity(
        id = id,
        clientId = clientId,
        service = service,
        startEpochSeconds = startDateTime.toEpochSeconds(),
        durationMinutes = durationMinutes,
        status = status.name,
    )

internal fun AppointmentRow.toDomain() =
    Appointment(
        id = id,
        client = Client(id = clientId, name = clientName, phone = clientPhone),
        service = service,
        startDateTime = startEpochSeconds.toLocalDateTime(),
        durationMinutes = durationMinutes,
        status = AppointmentStatus.valueOf(status),
    )
