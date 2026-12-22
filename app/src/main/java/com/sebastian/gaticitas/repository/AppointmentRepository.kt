package com.sebastian.gaticitas.repository

import com.sebastian.gaticitas.domain.model.Appointment
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime

interface AppointmentRepository {
    fun getAppointments(): Flow<List<Appointment>>

    /** Appointments with startDateTime in [from, to): `from` inclusive, `to` exclusive. */
    fun getAppointmentsBetween(
        from: LocalDateTime,
        to: LocalDateTime,
    ): Flow<List<Appointment>>

    fun getAppointmentsByClientName(name: String): Flow<List<Appointment>>

    suspend fun getAppointmentById(id: Long): Appointment?

    /** Emits null once the appointment no longer exists. */
    fun observeAppointment(id: Long): Flow<Appointment?>

    suspend fun upsertAppointment(appointment: Appointment)

    suspend fun deleteAppointment(appointment: Appointment)
}
