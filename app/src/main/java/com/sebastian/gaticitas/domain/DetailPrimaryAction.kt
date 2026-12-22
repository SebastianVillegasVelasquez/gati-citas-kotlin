package com.sebastian.gaticitas.domain

import com.sebastian.gaticitas.domain.model.Appointment
import java.time.Duration
import java.time.LocalDateTime

enum class DetailPrimaryAction { COMPLETE, EDIT, REOPEN }

private val EDIT_INSTEAD_OF_COMPLETE_WINDOW: Duration = Duration.ofHours(1)

/**
 * A future appointment must not be marked as done by accident: when it starts
 * more than an hour from now, editing is the main action instead.
 */
fun Appointment.detailPrimaryAction(now: LocalDateTime): DetailPrimaryAction =
    when {
        !isActive -> DetailPrimaryAction.REOPEN
        Duration.between(now, startDateTime) > EDIT_INSTEAD_OF_COMPLETE_WINDOW -> DetailPrimaryAction.EDIT
        else -> DetailPrimaryAction.COMPLETE
    }
