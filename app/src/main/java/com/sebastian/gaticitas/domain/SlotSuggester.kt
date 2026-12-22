package com.sebastian.gaticitas.domain

import com.sebastian.gaticitas.domain.model.Appointment
import com.sebastian.gaticitas.domain.model.Client
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.temporal.ChronoUnit

/**
 * Suggests start times that fit the chosen duration and leave the minimum gap
 * to the neighbouring appointments. "Free" means the conflict detector finds nothing.
 */
object SlotSuggester {
    private const val STEP_MINUTES = 15L
    private val OTHER_DAY_START: LocalTime = LocalTime.of(9, 0)
    private val LAST_START: LocalTime = LocalTime.of(20, 0)
    private val PLACEHOLDER_CLIENT = Client(name = "-")

    /** Today: the next quarter hour. Any other day: the start of a working day. */
    fun earliestStart(
        date: LocalDate,
        now: LocalDateTime,
    ): LocalTime {
        if (date != now.toLocalDate()) return OTHER_DAY_START
        val minute = now.truncatedTo(ChronoUnit.MINUTES)
        val rounded = minute.plusMinutes((STEP_MINUTES - minute.minute % STEP_MINUTES) % STEP_MINUTES)
        return if (rounded.toLocalDate() == date) rounded.toLocalTime() else LocalTime.of(23, 45)
    }

    fun suggest(
        date: LocalDate,
        now: LocalDateTime,
        durationMinutes: Int,
        existing: List<Appointment>,
        count: Int = 3,
    ): List<LocalTime> {
        val picks = mutableListOf<LocalTime>()
        var candidate = earliestStart(date, now)
        val spacing = Duration.ofMinutes(durationMinutes.toLong()).plus(AppointmentConflictDetector.DEFAULT_MIN_GAP)
        var nextAllowed = candidate

        while (picks.size < count && candidate <= LAST_START) {
            if (candidate >= nextAllowed && isFree(date, candidate, durationMinutes, existing)) {
                picks += candidate
                nextAllowed = candidate.plus(spacing)
                if (nextAllowed < candidate) break // wrapped past midnight
            }
            val next = candidate.plusMinutes(STEP_MINUTES)
            if (next < candidate) break
            candidate = next
        }
        return picks
    }

    private fun isFree(
        date: LocalDate,
        start: LocalTime,
        durationMinutes: Int,
        existing: List<Appointment>,
    ): Boolean {
        val candidate =
            Appointment(
                client = PLACEHOLDER_CLIENT,
                service = "-",
                startDateTime = date.atTime(start),
                durationMinutes = durationMinutes,
            )
        return AppointmentConflictDetector.findConflicts(candidate, existing).isEmpty()
    }
}
