package com.sebastian.gaticitas.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.sebastian.gaticitas.GatiCitasApp
import com.sebastian.gaticitas.domain.SearchResults
import com.sebastian.gaticitas.domain.buildSearchResults
import com.sebastian.gaticitas.repository.AppointmentRepository
import com.sebastian.gaticitas.ui.minuteTicker
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime

data class SearchUiState(
    val query: String,
    val today: LocalDate,
    val results: SearchResults,
)

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModel(
    repository: AppointmentRepository,
    clock: Clock = Clock.systemDefaultZone(),
) : ViewModel() {
    private val _query = MutableStateFlow("")

    /** Exposed separately so the text field never waits for a search to finish. */
    val query: StateFlow<String> = _query

    private val matches =
        _query.flatMapLatest { text ->
            val source = if (text.isBlank()) repository.getAppointments() else repository.getAppointmentsByClientName(text)
            source.map { list -> text to list }
        }

    val uiState: StateFlow<SearchUiState> =
        combine(matches, minuteTicker(clock)) { (text, list), now ->
            SearchUiState(text, now.toLocalDate(), buildSearchResults(list, now, hasQuery = text.isNotBlank()))
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = SearchUiState("", LocalDateTime.now(clock).toLocalDate(), SearchResults(emptyList(), emptyList())),
        )

    fun onQueryChange(text: String) {
        _query.value = text
    }

    companion object {
        private const val STOP_TIMEOUT_MILLIS = 5_000L

        val Factory: ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    val app = this[APPLICATION_KEY] as GatiCitasApp
                    SearchViewModel(app.appointmentRepository)
                }
            }
    }
}
