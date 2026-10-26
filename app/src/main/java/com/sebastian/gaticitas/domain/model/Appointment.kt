package com.sebastian.gaticitas.domain.model

import java.time.LocalDateTime

data class Appointment(
    val id: Long,
    val name: String,
    val price: Double? = null,
    val startDateTime: LocalDateTime,
    val durationMinutes: Int? = 0,
    val appointmentStatus: AppointmentStatus = AppointmentStatus.PENDING,
    val client: Client,
    val isNotified: Boolean = false
) {
    val endDateTime: LocalDateTime
        get() = startDateTime.plusMinutes(durationMinutes?.toLong() ?: 0)
}
