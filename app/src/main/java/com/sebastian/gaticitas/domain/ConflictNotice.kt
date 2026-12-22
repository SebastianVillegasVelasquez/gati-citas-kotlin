package com.sebastian.gaticitas.domain

import com.sebastian.gaticitas.domain.model.Appointment
import java.time.Duration
import java.time.LocalTime

/** What the form tells the user about clashes. Text lives in the UI; this only carries the data. */
sealed interface ConflictNotice {
    data class OverlapsOne(
        val clientName: String,
        val start: LocalTime,
        val end: LocalTime,
    ) : ConflictNotice

    data class OverlapsMany(
        val clientNames: List<String>,
    ) : ConflictNotice

    data class TooCloseOne(
        val clientName: String,
        val gapMinutes: Long,
        val otherIsBefore: Boolean,
        val edge: LocalTime,
    ) : ConflictNotice

    data class TooCloseMany(
        val clientNames: List<String>,
    ) : ConflictNotice
}

/** Overlaps outweigh tight gaps: if any appointment overlaps, only overlaps are reported. */
fun conflictNotice(
    candidate: Appointment,
    conflicts: List<AppointmentConflict>,
): ConflictNotice? {
    if (conflicts.isEmpty()) return null
    val overlaps = conflicts.filter { it.type == ConflictType.OVERLAP }.sortedBy { it.other.startDateTime }
    if (overlaps.isNotEmpty()) {
        val first = overlaps.first().other
        return if (overlaps.size == 1) {
            ConflictNotice.OverlapsOne(
                first.client.name,
                first.startDateTime.toLocalTime(),
                first.endDateTime.toLocalTime(),
            )
        } else {
            ConflictNotice.OverlapsMany(overlaps.map { it.other.client.name })
        }
    }

    val tight = conflicts.sortedBy { it.other.startDateTime }
    if (tight.size > 1) return ConflictNotice.TooCloseMany(tight.map { it.other.client.name })

    val other = tight.single().other
    val otherIsBefore = other.startDateTime <= candidate.startDateTime
    val gap =
        if (otherIsBefore) {
            Duration.between(other.endDateTime, candidate.startDateTime)
        } else {
            Duration.between(candidate.endDateTime, other.startDateTime)
        }
    return ConflictNotice.TooCloseOne(
        clientName = other.client.name,
        gapMinutes = gap.toMinutes(),
        otherIsBefore = otherIsBefore,
        edge = if (otherIsBefore) other.endDateTime.toLocalTime() else other.startDateTime.toLocalTime(),
    )
}
