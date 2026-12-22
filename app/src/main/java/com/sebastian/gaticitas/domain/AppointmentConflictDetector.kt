package com.sebastian.gaticitas.domain

import com.sebastian.gaticitas.domain.model.Appointment
import com.sebastian.gaticitas.domain.model.AppointmentStatus
import java.time.Duration

enum class ConflictType { OVERLAP, TOO_CLOSE }

data class AppointmentConflict(
    val other: Appointment,
    val type: ConflictType,
)

object AppointmentConflictDetector {
    val DEFAULT_MIN_GAP: Duration = Duration.ofMinutes(15)

    /** Warnings only: callers must never block saving because of the result. */
    fun findConflicts(
        candidate: Appointment,
        existing: List<Appointment>,
        minGap: Duration = DEFAULT_MIN_GAP,
    ): List<AppointmentConflict> =
        existing
            .filter { it.id != candidate.id && it.status != AppointmentStatus.CANCELLED }
            .mapNotNull { other -> classify(candidate, other, minGap)?.let { AppointmentConflict(other, it) } }

    private fun classify(
        a: Appointment,
        b: Appointment,
        minGap: Duration,
    ): ConflictType? {
        val overlaps = a.startDateTime < b.endDateTime && b.startDateTime < a.endDateTime
        if (overlaps) return ConflictType.OVERLAP

        val gap =
            if (a.endDateTime <= b.startDateTime) {
                Duration.between(a.endDateTime, b.startDateTime)
            } else {
                Duration.between(b.endDateTime, a.startDateTime)
            }
        return if (gap < minGap) ConflictType.TOO_CLOSE else null
    }
}
