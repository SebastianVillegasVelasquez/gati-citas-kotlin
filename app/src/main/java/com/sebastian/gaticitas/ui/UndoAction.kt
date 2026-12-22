package com.sebastian.gaticitas.ui

import com.sebastian.gaticitas.domain.model.Appointment
import com.sebastian.gaticitas.domain.model.AppointmentStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.time.Clock
import java.time.Duration
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

enum class UndoKind { COMPLETED, CANCELLED, DELETED }

/** What the snackbar offers to revert: [original] is the appointment as it was before the change. */
data class UndoAction(
    val kind: UndoKind,
    val original: Appointment,
)

fun undoKindFor(status: AppointmentStatus): UndoKind? =
    when (status) {
        AppointmentStatus.COMPLETED -> UndoKind.COMPLETED
        AppointmentStatus.CANCELLED -> UndoKind.CANCELLED
        else -> null
    }

/** Emits at the start of every minute. Collected only while a screen observes it. */
fun minuteTicker(clock: Clock): Flow<LocalDateTime> =
    flow {
        while (true) {
            val now = LocalDateTime.now(clock)
            emit(now)
            delay(Duration.between(now, now.truncatedTo(ChronoUnit.MINUTES).plusMinutes(1)).toMillis())
        }
    }
