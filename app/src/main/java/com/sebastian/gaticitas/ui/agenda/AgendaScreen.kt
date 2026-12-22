package com.sebastian.gaticitas.ui.agenda

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sebastian.gaticitas.R
import com.sebastian.gaticitas.domain.model.Appointment
import com.sebastian.gaticitas.domain.model.AppointmentStatus
import com.sebastian.gaticitas.ui.UndoAction
import com.sebastian.gaticitas.ui.UndoKind
import com.sebastian.gaticitas.ui.components.AppointmentCard
import com.sebastian.gaticitas.ui.components.CatMessage
import com.sebastian.gaticitas.ui.components.NextAppointmentCard
import com.sebastian.gaticitas.ui.components.ReviewCard
import com.sebastian.gaticitas.ui.components.ReviewStrip
import com.sebastian.gaticitas.ui.format.formatDayAndTime
import com.sebastian.gaticitas.ui.format.formatDayTitle
import com.sebastian.gaticitas.ui.theme.Dimen
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

private const val LARGE_FONT_SCALE = 1.5f

@Composable
fun AgendaRoute(
    viewModel: AgendaViewModel,
    onOpenAppointment: (Long) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    AgendaScreen(
        state = state,
        onPreviousDay = viewModel::previousDay,
        onNextDay = viewModel::nextDay,
        onPickDate = viewModel::selectDate,
        onNewAppointment = { }, // The create screen does not exist yet.
        onOpenAppointment = onOpenAppointment,
        onCall = { phone -> context.startActivity(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", phone, null))) },
        onMarkReviewed = viewModel::markReviewed,
        onOpenReviewList = viewModel::openReviewList,
        onCloseReviewList = viewModel::closeReviewList,
        onRetry = viewModel::retry,
        onUndo = viewModel::undoReview,
        onUndoDismissed = viewModel::dismissUndo,
    )
}

@Composable
fun AgendaScreen(
    state: AgendaUiState,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onPickDate: (LocalDate) -> Unit,
    onNewAppointment: () -> Unit,
    onOpenAppointment: (Long) -> Unit,
    onCall: (String) -> Unit,
    onMarkReviewed: (Appointment, AppointmentStatus) -> Unit,
    onOpenReviewList: () -> Unit,
    onCloseReviewList: () -> Unit,
    onRetry: () -> Unit,
    onUndo: () -> Unit,
    onUndoDismissed: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    UndoSnackbarEffect(state.undo, snackbarHostState, onUndo, onUndoDismissed)
    BackHandler(enabled = state.showingReviewList, onBack = onCloseReviewList)

    if (state.showingReviewList) {
        ReviewListScreen(state, snackbarHostState, onMarkReviewed, onCloseReviewList)
    } else {
        DayScreen(
            state = state,
            snackbarHostState = snackbarHostState,
            onPreviousDay = onPreviousDay,
            onNextDay = onNextDay,
            onPickDate = onPickDate,
            onNewAppointment = onNewAppointment,
            onOpenAppointment = onOpenAppointment,
            onCall = onCall,
            onMarkReviewed = onMarkReviewed,
            onOpenReviewList = onOpenReviewList,
            onRetry = onRetry,
        )
    }
}

@Composable
private fun UndoSnackbarEffect(
    undo: UndoAction?,
    host: SnackbarHostState,
    onUndo: () -> Unit,
    onDismissed: () -> Unit,
) {
    val completed = stringResource(R.string.undo_completed)
    val cancelled = stringResource(R.string.undo_cancelled)
    val deleted = stringResource(R.string.undo_deleted)
    val actionLabel = stringResource(R.string.undo_action)
    LaunchedEffect(undo) {
        if (undo == null) return@LaunchedEffect
        val message =
            when (undo.kind) {
                UndoKind.COMPLETED -> completed
                UndoKind.CANCELLED -> cancelled
                UndoKind.DELETED -> deleted
            }
        val result = host.showSnackbar(message, actionLabel, duration = SnackbarDuration.Long)
        if (result == SnackbarResult.ActionPerformed) onUndo() else onDismissed()
    }
}

@Composable
private fun DayScreen(
    state: AgendaUiState,
    snackbarHostState: SnackbarHostState,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onPickDate: (LocalDate) -> Unit,
    onNewAppointment: () -> Unit,
    onOpenAppointment: (Long) -> Unit,
    onCall: (String) -> Unit,
    onMarkReviewed: (Appointment, AppointmentStatus) -> Unit,
    onOpenReviewList: () -> Unit,
    onRetry: () -> Unit,
) {
    var showPicker by remember { mutableStateOf(false) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            AgendaBottomBar(
                onPreviousDay = onPreviousDay,
                onPickDate = { showPicker = true },
                onNextDay = onNextDay,
                onNewAppointment = onNewAppointment,
            )
        },
    ) { inner ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding =
                PaddingValues(
                    start = Dimen.space4,
                    end = Dimen.space4,
                    top = inner.calculateTopPadding() + Dimen.space4,
                    bottom = inner.calculateBottomPadding() + Dimen.space4,
                ),
            verticalArrangement = Arrangement.spacedBy(Dimen.space3),
        ) {
            item(key = "header") { AgendaHeader(state) }
            when (state.loadState) {
                LoadState.LOADING -> loadingItems()
                LoadState.ERROR -> item(key = "error") { ErrorMessage(onRetry) }
                LoadState.READY -> readyItems(state, onCall, onOpenAppointment, onMarkReviewed, onOpenReviewList)
            }
        }
    }

    if (showPicker) {
        DatePickerDialogFor(
            date = state.date,
            onPick = {
                onPickDate(it)
                showPicker = false
            },
            onDismiss = { showPicker = false },
        )
    }
}

@Composable
private fun AgendaHeader(state: AgendaUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimen.space1)) {
        Text(
            text = formatDayTitle(state.date, state.today),
            style = MaterialTheme.typography.headlineLarge,
        )
        val subtitle =
            when {
                state.loadState == LoadState.LOADING -> stringResource(R.string.agenda_loading)
                state.loadState == LoadState.ERROR -> null
                state.appointmentCount == 0 -> stringResource(R.string.agenda_count_none)
                state.appointmentCount == 1 -> stringResource(R.string.agenda_count_one)
                else -> stringResource(R.string.agenda_count_many, state.appointmentCount)
            }
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun LazyListScope.loadingItems() {
    items(count = 3, key = { "skeleton-$it" }) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = Dimen.cardMin)
                    .background(MaterialTheme.colorScheme.surfaceContainer, MaterialTheme.shapes.medium),
        )
    }
}

@Composable
private fun ErrorMessage(onRetry: () -> Unit) {
    CatMessage(
        cat = R.drawable.cat_tangled,
        title = stringResource(R.string.error_title),
        body = stringResource(R.string.error_body),
        action = {
            Button(onClick = onRetry, modifier = Modifier.heightIn(min = Dimen.touchPrimary)) {
                Text(text = stringResource(R.string.error_retry), style = MaterialTheme.typography.labelLarge)
            }
        },
    )
}

private fun LazyListScope.readyItems(
    state: AgendaUiState,
    onCall: (String) -> Unit,
    onOpen: (Long) -> Unit,
    onMarkReviewed: (Appointment, AppointmentStatus) -> Unit,
    onOpenReviewList: () -> Unit,
) {
    val agenda = state.agenda
    val review = if (state.isToday) state.toReview else emptyList()

    if (agenda.isEmpty && review.isEmpty()) {
        item(key = "empty") { EmptyDay(state) }
        return
    }

    if (!state.isToday) {
        appointmentList(agenda.later, onOpen)
        return
    }

    agenda.next?.let { next ->
        item(key = "next") {
            val minutes = Duration.between(state.now, next.startDateTime).toMinutes().toInt()
            NextAppointmentCard(
                appointment = next,
                minutesUntil = minutes.takeIf { it in 1..MINUTES_COUNTDOWN_LIMIT },
                onCall = onCall,
                onClick = { onOpen(next.id) },
            )
        }
    }
    when {
        review.size == 1 -> {
            item(key = "review") {
                ReviewItem(review.single(), state.today, onMarkReviewed)
            }
        }

        review.size > 1 -> {
            item(key = "review") { ReviewStrip(count = review.size, onClick = onOpenReviewList) }
        }
    }
    if (agenda.next == null && review.isEmpty() && agenda.later.isEmpty()) {
        item(key = "all-done") { AllDone() }
        return
    }
    appointmentSection(R.string.agenda_section_later, agenda.later, onOpen)
    appointmentSection(R.string.agenda_section_earlier, agenda.earlier, onOpen)
}

private const val MINUTES_COUNTDOWN_LIMIT = 60

@Composable
private fun ReviewItem(
    appointment: Appointment,
    today: LocalDate,
    onMarkReviewed: (Appointment, AppointmentStatus) -> Unit,
) {
    ReviewCard(
        appointment = appointment,
        whenText =
            formatDayAndTime(
                appointment.startDateTime.toLocalDate(),
                appointment.startDateTime.toLocalTime(),
                today,
            ),
        onDone = { onMarkReviewed(appointment, AppointmentStatus.COMPLETED) },
        onCancelled = { onMarkReviewed(appointment, AppointmentStatus.CANCELLED) },
    )
}

private fun LazyListScope.appointmentList(
    appointments: List<Appointment>,
    onOpen: (Long) -> Unit,
) {
    items(appointments, key = { "appointment-${it.id}" }) { AppointmentCard(it, onClick = { onOpen(it.id) }) }
}

private fun LazyListScope.appointmentSection(
    @StringRes title: Int,
    appointments: List<Appointment>,
    onOpen: (Long) -> Unit,
) {
    if (appointments.isEmpty()) return
    item(key = "section-$title") {
        Text(
            text = stringResource(title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = Dimen.space3),
        )
    }
    appointmentList(appointments, onOpen)
}

@Composable
private fun AllDone() {
    CatMessage(
        cat = R.drawable.cat_success,
        title = stringResource(R.string.all_done_title),
        body = stringResource(R.string.all_done_body),
    )
}

@Composable
private fun EmptyDay(state: AgendaUiState) {
    val body =
        when (state.date) {
            state.today -> R.string.empty_body_today
            state.today.plusDays(1) -> R.string.empty_body_tomorrow
            state.today.minusDays(1) -> R.string.empty_body_yesterday
            else -> R.string.empty_body_other
        }
    CatMessage(
        cat = R.drawable.cat_empty,
        title = stringResource(R.string.empty_title),
        body = stringResource(body),
    )
}

@Composable
private fun AgendaBottomBar(
    onPreviousDay: () -> Unit,
    onPickDate: () -> Unit,
    onNextDay: () -> Unit,
    onNewAppointment: () -> Unit,
) {
    val compact = LocalDensity.current.fontScale >= LARGE_FONT_SCALE
    val newLabel = stringResource(R.string.agenda_new_appointment)
    Surface(color = MaterialTheme.colorScheme.surface) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = Dimen.space4, vertical = Dimen.space2),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimen.space2),
        ) {
            BarIcon(R.drawable.ic_previous, stringResource(R.string.agenda_previous_day), onPreviousDay)
            BarIcon(R.drawable.ic_calendar, stringResource(R.string.agenda_pick_date), onPickDate)
            BarIcon(R.drawable.ic_next, stringResource(R.string.agenda_next_day), onNextDay)
            Spacer(modifier = Modifier.weight(1f))
            ExtendedFloatingActionButton(
                onClick = onNewAppointment,
                expanded = !compact,
                modifier = Modifier.heightIn(min = Dimen.touchPrimary),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp),
                icon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_add),
                        contentDescription = if (compact) newLabel else null,
                    )
                },
                text = { Text(text = newLabel, style = MaterialTheme.typography.labelLarge) },
            )
        }
    }
}

@Composable
private fun BarIcon(
    icon: Int,
    description: String,
    onClick: () -> Unit,
) {
    IconButton(onClick = onClick, modifier = Modifier.size(Dimen.touchMin)) {
        Icon(painter = painterResource(icon), contentDescription = description)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DatePickerDialogFor(
    date: LocalDate,
    onPick: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    // The picker works in UTC milliseconds; the date itself has no time zone.
    val pickerState =
        rememberDatePickerState(
            initialSelectedDateMillis = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val millis = pickerState.selectedDateMillis
                    if (millis != null) onPick(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()) else onDismiss()
                },
            ) { Text(stringResource(R.string.agenda_pick_date_confirm)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.agenda_pick_date_dismiss)) }
        },
    ) {
        DatePicker(state = pickerState)
    }
}

@Composable
private fun ReviewListScreen(
    state: AgendaUiState,
    snackbarHostState: SnackbarHostState,
    onMarkReviewed: (Appointment, AppointmentStatus) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { inner ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding =
                PaddingValues(
                    start = Dimen.space4,
                    end = Dimen.space4,
                    top = inner.calculateTopPadding() + Dimen.space2,
                    bottom = inner.calculateBottomPadding() + Dimen.space4,
                ),
            verticalArrangement = Arrangement.spacedBy(Dimen.space3),
        ) {
            item(key = "top") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimen.space2),
                ) {
                    BarIcon(R.drawable.ic_back, stringResource(R.string.review_back), onBack)
                    Text(
                        text = stringResource(R.string.review_screen_title),
                        style = MaterialTheme.typography.headlineMedium,
                    )
                }
            }
            item(key = "intro") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimen.space4),
                ) {
                    Image(
                        painter = painterResource(R.drawable.cat_help),
                        contentDescription = null,
                        modifier = Modifier.weight(0.35f),
                    )
                    Text(
                        text = stringResource(R.string.review_screen_intro),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(0.65f),
                    )
                }
            }
            items(state.toReview, key = { "review-${it.id}" }) { appointment ->
                ReviewItem(appointment, state.today, onMarkReviewed)
            }
        }
    }
}
