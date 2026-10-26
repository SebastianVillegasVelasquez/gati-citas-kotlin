package com.sebastian.gaticitas.repository

import com.sebastian.gaticitas.domain.model.Appointment
import java.time.LocalDateTime

interface AppointmentRepository {
    suspend fun getAppointments(): List<Appointment>
    suspend fun getAppointmentById(id: Long): Appointment?
    suspend fun getAppointmentsByDateTime(dateTime: LocalDateTime): List<Appointment>
    suspend fun getAppointmentsByClientName(name: String): List<Appointment>
    suspend fun editAppointment(appointment: Appointment)
    suspend fun saveAppointment(appointment: Appointment)
    suspend fun deleteAppointment(appointment: Appointment)
}