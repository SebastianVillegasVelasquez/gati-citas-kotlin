package com.sebastian.gaticitas

import com.sebastian.gaticitas.repository.AppointmentRepository

/** Release builds never seed data: the real agenda belongs to the user. */
@Suppress("UNUSED_PARAMETER")
suspend fun seedDemoData(repository: AppointmentRepository) = Unit
