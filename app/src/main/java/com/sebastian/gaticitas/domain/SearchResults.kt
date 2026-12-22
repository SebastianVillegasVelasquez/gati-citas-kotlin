package com.sebastian.gaticitas.domain

import com.sebastian.gaticitas.domain.model.Appointment
import java.time.LocalDateTime

data class SearchResults(
    val upcoming: List<Appointment>,
    val previous: List<Appointment>,
) {
    val isEmpty: Boolean get() = upcoming.isEmpty() && previous.isEmpty()
}

private const val UPCOMING_LIMIT_WITHOUT_QUERY = 20

/**
 * Upcoming first (soonest to latest), then previous ones (most recent to oldest).
 * With no text typed, only the next active appointments are listed instead of an empty screen.
 */
fun buildSearchResults(
    matches: List<Appointment>,
    now: LocalDateTime,
    hasQuery: Boolean,
): SearchResults {
    val (upcoming, previous) = matches.partition { it.endDateTime >= now }
    if (!hasQuery) {
        return SearchResults(
            upcoming = upcoming.filter { it.isActive }.sortedBy { it.startDateTime }.take(UPCOMING_LIMIT_WITHOUT_QUERY),
            previous = emptyList(),
        )
    }
    return SearchResults(
        upcoming = upcoming.sortedBy { it.startDateTime },
        previous = previous.sortedByDescending { it.startDateTime },
    )
}
