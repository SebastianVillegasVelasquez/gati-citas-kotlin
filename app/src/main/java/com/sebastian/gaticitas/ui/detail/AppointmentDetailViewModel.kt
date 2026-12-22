package com.sebastian.gaticitas.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.sebastian.gaticitas.GatiCitasApp
import com.sebastian.gaticitas.domain.model.Appointment
import com.sebastian.gaticitas.domain.model.AppointmentStatus
import com.sebastian.gaticitas.repository.AppointmentRepository
import com.sebastian.gaticitas.ui.UndoAction
import com.sebastian.gaticitas.ui.UndoKind
import com.sebastian.gaticitas.ui.minuteTicker
import com.sebastian.gaticitas.ui.undoKindFor
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDateTime

sealed interface DetailUiState {
    data object Loading : DetailUiState

    data object NotFound : DetailUiState

    data class Ready(
        val appointment: Appointment,
        val now: LocalDateTime,
    ) : DetailUiState
}

class AppointmentDetailViewModel(
    private val repository: AppointmentRepository,
    appointmentId: Long,
    clock: Clock = Clock.systemDefaultZone(),
) : ViewModel() {
    val uiState: StateFlow<DetailUiState> =
        combine(repository.observeAppointment(appointmentId), minuteTicker(clock)) { appointment, now ->
            if (appointment == null) DetailUiState.NotFound else DetailUiState.Ready(appointment, now)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), DetailUiState.Loading)

    /** [onSaved] receives what the agenda should offer to undo, or null when nothing is undoable. */
    fun changeStatus(
        newStatus: AppointmentStatus,
        onSaved: (UndoAction?) -> Unit = {},
    ) {
        val current = (uiState.value as? DetailUiState.Ready)?.appointment ?: return
        viewModelScope.launch {
            repository.upsertAppointment(current.copy(status = newStatus))
            onSaved(undoKindFor(newStatus)?.let { UndoAction(it, current) })
        }
    }

    fun delete(onDeleted: (UndoAction) -> Unit) {
        val current = (uiState.value as? DetailUiState.Ready)?.appointment ?: return
        viewModelScope.launch {
            repository.deleteAppointment(current)
            onDeleted(UndoAction(UndoKind.DELETED, current))
        }
    }

    companion object {
        private const val STOP_TIMEOUT_MILLIS = 5_000L

        fun factory(appointmentId: Long): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    val app = this[APPLICATION_KEY] as GatiCitasApp
                    AppointmentDetailViewModel(app.appointmentRepository, appointmentId)
                }
            }
    }
}
