package com.sebastian.gaticitas.repository

import com.google.type.DateTime
import com.sebastian.gaticitas.domain.model.Appointment
import kotlinx.coroutines.flow.Flow

interface AppointmentRepository {
    fun getAppointments(): Flow<List<Appointment>>
    fun getAppointmentsByDateTime(dateTime: DateTime): Flow<List<Appointment>>
    fun getAppointmentsByClientName(name: String): Flow<List<Appointment>>
    suspend fun getAppointmentById(id: Long): Appointment?
    suspend fun upsertAppointment(appointment: Appointment)
    suspend fun deleteAppointment(appointment: Appointment)
}