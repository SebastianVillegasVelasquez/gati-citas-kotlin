package com.sebastian.gaticitas.ui.agenda

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.sebastian.gaticitas.GatiCitasApp
import com.sebastian.gaticitas.domain.Agenda
import com.sebastian.gaticitas.domain.AgendaBuilder
import com.sebastian.gaticitas.domain.model.Appointment
import com.sebastian.gaticitas.domain.model.AppointmentStatus
import com.sebastian.gaticitas.repository.AppointmentRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

enum class LoadState { LOADING, ERROR, READY }

data class UndoReview(
    val original: Appointment,
    val newStatus: AppointmentStatus,
)

data class AgendaUiState(
    val date: LocalDate,
    val now: LocalDateTime,
    val loadState: LoadState = LoadState.LOADING,
    val agenda: Agenda = Agenda.EMPTY,
    val appointmentCount: Int = 0,
    val toReview: List<Appointment> = emptyList(),
    val showingReviewList: Boolean = false,
    val undo: UndoReview? = null,
) {
    val today: LocalDate get() = now.toLocalDate()
    val isToday: Boolean get() = date == today
}

class AgendaViewModel(
    private val repository: AppointmentRepository,
    private val clock: Clock = Clock.systemDefaultZone(),
) : ViewModel() {
    private sealed interface Source {
        data object Loading : Source

        data object Failed : Source

        data class Data(
            val day: List<Appointment>,
            val all: List<Appointment>,
        ) : Source
    }

    private val selectedDate = MutableStateFlow(LocalDate.now(clock))
    private val retryCount = MutableStateFlow(0)
    private val reviewListRequested = MutableStateFlow(false)
    private val undo = MutableStateFlow<UndoReview?>(null)

    // Emits at the start of every minute, and only while someone observes the state.
    private val ticker: Flow<LocalDateTime> =
        flow {
            while (true) {
                val now = LocalDateTime.now(clock)
                emit(now)
                delay(Duration.between(now, now.truncatedTo(ChronoUnit.MINUTES).plusMinutes(1)).toMillis())
            }
        }

    private val source: Flow<Source> =
        combine(selectedDate, retryCount) { date, _ -> date }
            .flatMapLatest { date ->
                combine<List<Appointment>, List<Appointment>, Source>(
                    repository.getAppointmentsBetween(date.atStartOfDay(), date.plusDays(1).atStartOfDay()),
                    repository.getAppointments(),
                ) { day, all -> Source.Data(day, all) }
                    .catch { emit(Source.Failed) }
                    .onStart { emit(Source.Loading) }
            }

    val uiState: StateFlow<AgendaUiState> =
        combine(selectedDate, source, ticker, reviewListRequested, undo) { date, src, now, reviewRequested, pendingUndo ->
            buildState(date, src, now, reviewRequested, pendingUndo)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = AgendaUiState(date = selectedDate.value, now = LocalDateTime.now(clock)),
        )

    private fun buildState(
        date: LocalDate,
        src: Source,
        now: LocalDateTime,
        reviewRequested: Boolean,
        pendingUndo: UndoReview?,
    ): AgendaUiState =
        when (src) {
            Source.Loading -> {
                AgendaUiState(date, now, LoadState.LOADING, undo = pendingUndo)
            }

            Source.Failed -> {
                AgendaUiState(date, now, LoadState.ERROR, undo = pendingUndo)
            }

            is Source.Data -> {
                val toReview = src.all.filter { it.needsReview(now) }.sortedBy { it.startDateTime }
                AgendaUiState(
                    date = date,
                    now = now,
                    loadState = LoadState.READY,
                    agenda = AgendaBuilder.build(src.day, now, isToday = date == now.toLocalDate()),
                    appointmentCount = src.day.count { it.status != AppointmentStatus.CANCELLED },
                    toReview = toReview,
                    showingReviewList = reviewRequested && toReview.isNotEmpty(),
                    undo = pendingUndo,
                )
            }
        }

    fun previousDay() = selectedDate.update { it.minusDays(1) }

    fun nextDay() = selectedDate.update { it.plusDays(1) }

    fun selectDate(date: LocalDate) {
        selectedDate.value = date
    }

    fun retry() = retryCount.update { it + 1 }

    fun openReviewList() {
        reviewListRequested.value = true
    }

    fun closeReviewList() {
        reviewListRequested.value = false
    }

    fun markReviewed(
        appointment: Appointment,
        newStatus: AppointmentStatus,
    ) {
        if (uiState.value.toReview.size <= 1) reviewListRequested.value = false
        viewModelScope.launch {
            repository.upsertAppointment(appointment.copy(status = newStatus))
            undo.value = UndoReview(original = appointment, newStatus = newStatus)
        }
    }

    fun undoReview() {
        val pending = undo.value ?: return
        undo.value = null
        viewModelScope.launch { repository.upsertAppointment(pending.original) }
    }

    fun dismissUndo() {
        undo.value = null
    }

    companion object {
        private const val STOP_TIMEOUT_MILLIS = 5_000L

        val Factory: ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    val app = this[APPLICATION_KEY] as GatiCitasApp
                    AgendaViewModel(app.appointmentRepository)
                }
            }
    }
}
