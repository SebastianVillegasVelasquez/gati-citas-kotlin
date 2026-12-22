package com.sebastian.gaticitas.domain.model

import java.time.LocalDateTime

data class Appointment(
    val id: Long = 0,
    val client: Client,
    val service: String,
    val startDateTime: LocalDateTime,
    val durationMinutes: Int = DEFAULT_DURATION_MINUTES,
    val status: AppointmentStatus = AppointmentStatus.PENDING,
) {
    init {
        require(durationMinutes > 0) { "durationMinutes must be positive, was $durationMinutes" }
    }

    val endDateTime: LocalDateTime
        get() = startDateTime.plusMinutes(durationMinutes.toLong())

    companion object {
        const val DEFAULT_DURATION_MINUTES = 60
    }
}
