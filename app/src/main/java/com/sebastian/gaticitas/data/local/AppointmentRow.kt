package com.sebastian.gaticitas.data.local

data class AppointmentRow(
    val id: Long,
    val clientId: Long,
    val clientName: String,
    val clientPhone: String?,
    val service: String,
    val startEpochSeconds: Long,
    val durationMinutes: Int,
    val status: String,
)
