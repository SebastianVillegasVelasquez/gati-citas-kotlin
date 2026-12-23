package com.sebastian.gaticitas.ui.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.sebastian.gaticitas.GatiCitasApp
import com.sebastian.gaticitas.domain.AppointmentConflictDetector
import com.sebastian.gaticitas.domain.ConflictNotice
import com.sebastian.gaticitas.domain.KnownClient
import com.sebastian.gaticitas.domain.SlotSuggester
import com.sebastian.gaticitas.domain.conflictNotice
import com.sebastian.gaticitas.domain.knownClients
import com.sebastian.gaticitas.domain.model.Appointment
import com.sebastian.gaticitas.domain.model.AppointmentStatus
import com.sebastian.gaticitas.domain.model.Client
import com.sebastian.gaticitas.domain.normalizeName
import com.sebastian.gaticitas.domain.resolveClient
import com.sebastian.gaticitas.repository.AppointmentRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

private fun FormFields.withService(appointment: Appointment): FormFields {
    val preset = ServicePreset.entries.firstOrNull { it.stored == appointment.service.lowercase() }
    val standardDuration = appointment.durationMinutes in DURATION_PRESETS
    return copy(
        preset = preset,
        otherService = preset == null,
        customService = if (preset == null) appointment.service else "",
        serviceError = false,
        durationMinutes = appointment.durationMinutes,
        otherDuration = !standardDuration,
        customDurationText = if (standardDuration) "" else appointment.durationMinutes.toString(),
    )
}

/** Services with a chip. What is stored is free text, so "Otro" can hold anything. */
enum class ServicePreset(
    val stored: String,
) {
    HANDS("manos"),
    FEET("pies"),
    PRESS_ON("press on"),
    ACRYLICS("acrílicas"),
}

val DURATION_PRESETS = listOf(30, 60, 90, 120)

data class FormFields(
    val date: LocalDate,
    val name: String = "",
    val chosenClient: Client? = null,
    val preset: ServicePreset? = null,
    val otherService: Boolean = false,
    val customService: String = "",
    val time: LocalTime? = null,
    val durationMinutes: Int = 60,
    val otherDuration: Boolean = false,
    val customDurationText: String = "",
    val phone: String = "",
    val phoneVisible: Boolean = false,
    val nameError: Boolean = false,
    val serviceError: Boolean = false,
) {
    val service: String get() = if (otherService) customService.trim() else preset?.stored.orEmpty()

    val effectiveDuration: Int
        get() = if (otherDuration) customDurationText.toIntOrNull()?.coerceIn(MIN_MINUTES, MAX_MINUTES) ?: 60 else durationMinutes

    companion object {
        const val MIN_MINUTES = 5
        const val MAX_MINUTES = 600
    }
}

data class FormUiState(
    val isEditing: Boolean,
    val fields: FormFields,
    val time: LocalTime,
    val suggestedTimes: List<LocalTime>,
    val clientSuggestions: List<KnownClient>,
    val notice: ConflictNotice?,
    val today: LocalDate,
)

@OptIn(ExperimentalCoroutinesApi::class)
class AppointmentFormViewModel(
    private val repository: AppointmentRepository,
    private val appointmentId: Long,
    initialDate: LocalDate,
    private val clock: Clock = Clock.systemDefaultZone(),
) : ViewModel() {
    private var now: LocalDateTime = LocalDateTime.now(clock)
    private var original: Appointment? = null
    private val fields = MutableStateFlow(FormFields(date = initialDate))
    private val isEditing = appointmentId != NEW_ID

    private val clients =
        repository.getAppointments().map { list -> knownClients(list.filterNot { it.id == appointmentId }) }

    private val dayAppointments =
        fields
            .map { it.date }
            .distinctUntilChanged()
            .flatMapLatest { date -> repository.getAppointmentsBetween(date.atStartOfDay(), date.plusDays(1).atStartOfDay()) }
            .map { list -> list.filterNot { it.id == appointmentId } }

    val uiState: StateFlow<FormUiState> =
        combine(fields, dayAppointments, clients) { current, day, known ->
            build(current, day, known)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), build(fields.value, emptyList(), emptyList()))

    init {
        if (isEditing) {
            viewModelScope.launch { repository.getAppointmentById(appointmentId)?.let(::populate) }
        }
    }

    private fun build(
        current: FormFields,
        day: List<Appointment>,
        known: List<KnownClient>,
    ): FormUiState {
        val slots = SlotSuggester.suggest(current.date, now, current.effectiveDuration, day)
        val time = current.time ?: slots.firstOrNull() ?: SlotSuggester.earliestStart(current.date, now)
        val candidate =
            Appointment(
                id = appointmentId,
                client = Client(name = current.name.ifBlank { "-" }),
                service = "-",
                startDateTime = current.date.atTime(time),
                durationMinutes = current.effectiveDuration,
            )
        val typed = normalizeName(current.name)
        val suggestions =
            if (current.chosenClient == null && typed.length >= MIN_CHARS_FOR_SUGGESTIONS) {
                known.filter { normalizeName(it.client.name).contains(typed) }.take(MAX_SUGGESTIONS)
            } else {
                emptyList()
            }
        return FormUiState(
            isEditing = isEditing,
            fields = current,
            time = time,
            suggestedTimes = slots,
            clientSuggestions = suggestions,
            notice = conflictNotice(candidate, AppointmentConflictDetector.findConflicts(candidate, day)),
            today = now.toLocalDate(),
        )
    }

    private fun populate(appointment: Appointment) {
        original = appointment
        fields.value =
            FormFields(
                date = appointment.startDateTime.toLocalDate(),
                name = appointment.client.name,
                chosenClient = appointment.client,
                time = appointment.startDateTime.toLocalTime(),
                phone = appointment.client.phone.orEmpty(),
                phoneVisible = appointment.client.phone != null,
            ).withService(appointment)
    }

    /** A new-appointment draft survives leaving the screen, but starts on the day being viewed if still untouched. */
    fun enter(date: LocalDate) {
        now = LocalDateTime.now(clock)
        if (!isEditing) {
            fields.update { if (it.name.isBlank() && it.preset == null && !it.otherService) it.copy(date = date, time = null) else it }
        }
    }

    fun onNameChange(text: String) =
        fields.update {
            val keepChosen = it.chosenClient?.takeIf { client -> normalizeName(client.name) == normalizeName(text) }
            it.copy(name = text, chosenClient = keepChosen, nameError = false)
        }

    /** Also repeats her last service and duration, unless a service was already picked. */
    fun chooseClient(known: KnownClient) =
        fields.update {
            val client = known.client
            val filled =
                it.copy(
                    name = client.name,
                    chosenClient = client,
                    phone = client.phone ?: it.phone,
                    phoneVisible = client.phone != null || it.phoneVisible,
                    nameError = false,
                )
            val lastVisit = known.lastVisit
            if (lastVisit == null || it.preset != null || it.otherService) filled else filled.withService(lastVisit)
        }

    fun selectPreset(preset: ServicePreset) = fields.update { it.copy(preset = preset, otherService = false, serviceError = false) }

    fun selectOtherService() = fields.update { it.copy(preset = null, otherService = true, serviceError = false) }

    fun onCustomService(text: String) = fields.update { it.copy(customService = text, serviceError = false) }

    fun selectDate(date: LocalDate) = fields.update { it.copy(date = date, time = null) }

    fun setTime(time: LocalTime) = fields.update { it.copy(time = time) }

    fun stepTime(minutes: Long) {
        val current = uiState.value
        val moved =
            current.fields.date
                .atTime(current.time)
                .plusMinutes(minutes)
        if (moved.toLocalDate() == current.fields.date) setTime(moved.toLocalTime())
    }

    fun selectDuration(minutes: Int) = fields.update { it.copy(durationMinutes = minutes, otherDuration = false) }

    fun selectOtherDuration() = fields.update { it.copy(otherDuration = true) }

    fun onCustomDuration(text: String) = fields.update { it.copy(customDurationText = text.filter(Char::isDigit).take(3)) }

    fun showPhone() = fields.update { it.copy(phoneVisible = true) }

    fun onPhone(text: String) = fields.update { it.copy(phone = text) }

    /** Returns false when something is missing; the errors are then shown on the fields. The user never gets a disabled button. */
    fun save(onSaved: (LocalDate) -> Unit): Boolean {
        val current = fields.value
        val nameMissing = current.name.isBlank()
        val serviceMissing = current.service.isBlank()
        if (nameMissing || serviceMissing) {
            fields.update { it.copy(nameError = nameMissing, serviceError = serviceMissing) }
            return false
        }
        val time = uiState.value.time
        viewModelScope.launch {
            val knownClients =
                repository
                    .getAppointments()
                    .first()
                    .map { it.client }
                    .distinctBy { it.id }
            val client = resolveClient(current.name, current.phone, knownClients, current.chosenClient)
            repository.upsertAppointment(
                Appointment(
                    id = appointmentId,
                    client = client,
                    service = current.service,
                    startDateTime = current.date.atTime(time),
                    durationMinutes = current.effectiveDuration,
                    status = original?.status ?: AppointmentStatus.PENDING,
                ),
            )
            if (!isEditing) fields.value = FormFields(date = current.date)
            onSaved(current.date)
        }
        return true
    }

    companion object {
        const val NEW_ID = 0L
        private const val STOP_TIMEOUT_MILLIS = 5_000L
        private const val MIN_CHARS_FOR_SUGGESTIONS = 2
        private const val MAX_SUGGESTIONS = 3

        fun factory(
            appointmentId: Long,
            initialDate: LocalDate,
        ): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    val app = this[APPLICATION_KEY] as GatiCitasApp
                    AppointmentFormViewModel(app.appointmentRepository, appointmentId, initialDate)
                }
            }
    }
}
