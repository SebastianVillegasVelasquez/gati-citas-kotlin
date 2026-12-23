package com.sebastian.gaticitas.domain

import com.sebastian.gaticitas.domain.model.Appointment
import com.sebastian.gaticitas.domain.model.AppointmentStatus
import com.sebastian.gaticitas.domain.model.Client

/** A client plus what was last booked for her. The last visit is null if every one was cancelled. */
data class KnownClient(
    val client: Client,
    val lastVisit: Appointment?,
)

/** Derived from the appointments, never stored. Most recently booked clients come first. */
fun knownClients(appointments: List<Appointment>): List<KnownClient> =
    appointments
        .groupBy { it.client.id }
        .values
        .map { visits ->
            KnownClient(
                client = visits.first().client,
                lastVisit =
                    visits
                        .filter { it.status != AppointmentStatus.CANCELLED }
                        .maxByOrNull { it.startDateTime },
            )
        }.sortedByDescending { it.lastVisit?.startDateTime }
