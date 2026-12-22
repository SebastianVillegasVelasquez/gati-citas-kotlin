package com.sebastian.gaticitas.domain

import com.sebastian.gaticitas.domain.model.Appointment
import java.time.LocalDateTime

data class Agenda(
    val next: Appointment?,
    val later: List<Appointment>,
    val earlier: List<Appointment>,
) {
    val isEmpty: Boolean get() = next == null && later.isEmpty() && earlier.isEmpty()

    companion object {
        val EMPTY = Agenda(next = null, later = emptyList(), earlier = emptyList())
    }
}

object AgendaBuilder {
    /**
     * Today: next appointment, then upcoming, then earlier ones. Appointments that
     * need review are left out because the screen shows them in their own section.
     * Any other day: a single list by time, returned in [Agenda.later].
     */
    fun build(
        dayAppointments: List<Appointment>,
        now: LocalDateTime,
        isToday: Boolean,
    ): Agenda {
        val sorted = dayAppointments.sortedBy { it.startDateTime }
        if (!isToday) return Agenda(next = null, later = sorted, earlier = emptyList())

        val visible = sorted.filterNot { it.needsReview(now) }
        val next = visible.firstOrNull { it.isActive }
        val rest = visible.filterNot { it == next }
        val (later, earlier) = rest.partition { it.startDateTime >= now || it.isActive }
        return Agenda(next = next, later = later, earlier = earlier)
    }
}
