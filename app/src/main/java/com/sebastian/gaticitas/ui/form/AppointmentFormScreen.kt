package com.sebastian.gaticitas.ui.form

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sebastian.gaticitas.R
import com.sebastian.gaticitas.domain.ConflictNotice
import com.sebastian.gaticitas.domain.model.Client
import com.sebastian.gaticitas.ui.components.DatePickerDialogFor
import com.sebastian.gaticitas.ui.components.SelectionChip
import com.sebastian.gaticitas.ui.format.formatShortDate
import com.sebastian.gaticitas.ui.format.formatTime
import com.sebastian.gaticitas.ui.format.formatTimeRange
import com.sebastian.gaticitas.ui.format.timeParts
import com.sebastian.gaticitas.ui.theme.Dimen
import java.time.LocalDate
import java.time.LocalTime
import java.util.Locale

@Composable
fun AppointmentFormRoute(
    viewModel: AppointmentFormViewModel,
    initialDate: LocalDate,
    onBack: () -> Unit,
    onSaved: (LocalDate) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(initialDate) { viewModel.enter(initialDate) }
    AppointmentFormScreen(state = state, viewModel = viewModel, onBack = onBack, onSaved = onSaved)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppointmentFormScreen(
    state: FormUiState,
    viewModel: AppointmentFormViewModel,
    onBack: () -> Unit,
    onSaved: (LocalDate) -> Unit,
) {
    val fields = state.fields
    val nameFocus = remember { FocusRequester() }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    val hasNotice = state.notice != null

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
        bottomBar = {
            FormBottomBar(
                notice = state.notice,
                saveLabel = stringResource(if (hasNotice) R.string.form_save_anyway else R.string.form_save),
                onSave = {
                    if (!viewModel.save(onSaved)) nameFocus.requestFocus()
                },
            )
        },
    ) { inner ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(inner)
                    .padding(horizontal = Dimen.space4),
            verticalArrangement = Arrangement.spacedBy(Dimen.space2),
        ) {
            FormTopBar(
                title = stringResource(if (state.isEditing) R.string.form_title_edit else R.string.form_title_new),
                onBack = onBack,
            )

            SectionLabel(stringResource(R.string.form_client))
            OutlinedTextField(
                value = fields.name,
                onValueChange = viewModel::onNameChange,
                modifier = Modifier.fillMaxWidth().heightIn(min = Dimen.fieldHeight).focusRequester(nameFocus),
                placeholder = { Text(stringResource(R.string.form_name_hint)) },
                singleLine = true,
                shape = MaterialTheme.shapes.small,
                isError = fields.nameError,
                supportingText = if (fields.nameError) ({ Text(stringResource(R.string.form_name_error)) }) else null,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                textStyle = MaterialTheme.typography.bodyLarge,
            )
            ClientSuggestions(state.clientSuggestions, viewModel::chooseClient)

            SectionLabel(stringResource(R.string.form_service))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Dimen.space2),
                verticalArrangement = Arrangement.spacedBy(Dimen.space2),
            ) {
                ServicePreset.entries.forEach { preset ->
                    SelectionChip(
                        label = preset.stored.replaceFirstChar { it.titlecase(Locale.forLanguageTag("es")) },
                        selected = fields.preset == preset,
                        onClick = { viewModel.selectPreset(preset) },
                    )
                }
                SelectionChip(
                    label = stringResource(R.string.form_other),
                    selected = fields.otherService,
                    onClick = viewModel::selectOtherService,
                )
            }
            if (fields.otherService) {
                OutlinedTextField(
                    value = fields.customService,
                    onValueChange = viewModel::onCustomService,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(stringResource(R.string.form_service_other_hint)) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    isError = fields.serviceError,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                )
            }
            if (fields.serviceError) {
                Text(
                    text = stringResource(R.string.form_service_error),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            SectionLabel(stringResource(R.string.form_day))
            DayChips(state, viewModel::selectDate) { showDatePicker = true }

            SectionLabel(stringResource(R.string.form_time))
            TimeStepper(state.time, onStep = viewModel::stepTime)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Dimen.space2),
                verticalArrangement = Arrangement.spacedBy(Dimen.space2),
            ) {
                state.suggestedTimes.forEach { slot ->
                    SelectionChip(
                        label = timeParts(slot).digits,
                        selected = slot == state.time,
                        onClick = { viewModel.setTime(slot) },
                    )
                }
            }
            TextButton(onClick = { showTimePicker = true }, modifier = Modifier.heightIn(min = Dimen.touchMin)) {
                Icon(
                    painter = painterResource(R.drawable.ic_status_pending),
                    contentDescription = null,
                    modifier = Modifier.size(Dimen.icon),
                )
                Text(
                    text = stringResource(R.string.form_pick_time),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(start = Dimen.space2),
                )
            }

            SectionLabel(stringResource(R.string.form_duration))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Dimen.space2),
                verticalArrangement = Arrangement.spacedBy(Dimen.space2),
            ) {
                DURATION_PRESETS.forEach { minutes ->
                    SelectionChip(
                        label = shortDuration(minutes),
                        selected = !fields.otherDuration && fields.durationMinutes == minutes,
                        onClick = { viewModel.selectDuration(minutes) },
                    )
                }
                SelectionChip(
                    label = stringResource(R.string.form_duration_other),
                    selected = fields.otherDuration,
                    onClick = viewModel::selectOtherDuration,
                )
            }
            if (fields.otherDuration) {
                OutlinedTextField(
                    value = fields.customDurationText,
                    onValueChange = viewModel::onCustomDuration,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(stringResource(R.string.form_duration_other_hint)) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
            }

            PhoneSection(fields.phoneVisible, fields.phone, viewModel::showPhone, viewModel::onPhone)
            Spacer(modifier = Modifier.size(Dimen.space4))
        }
    }

    if (showDatePicker) {
        DatePickerDialogFor(
            date = fields.date,
            confirmText = stringResource(R.string.form_date_confirm),
            onPick = {
                viewModel.selectDate(it)
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false },
        )
    }
    if (showTimePicker) {
        TimePickerDialogFor(
            time = state.time,
            onPick = {
                viewModel.setTime(it)
                showTimePicker = false
            },
            onDismiss = { showTimePicker = false },
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text = text, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = Dimen.space3))
}

@Composable
private fun FormTopBar(
    title: String,
    onBack: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack, modifier = Modifier.size(Dimen.touchMin)) {
            Icon(painter = painterResource(R.drawable.ic_back), contentDescription = stringResource(R.string.form_back))
        }
        Text(text = title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(start = Dimen.space2))
    }
}

@Composable
private fun ClientSuggestions(
    suggestions: List<Client>,
    onChoose: (Client) -> Unit,
) {
    suggestions.forEach { client ->
        Surface(
            onClick = { onChoose(client) },
            modifier = Modifier.fillMaxWidth().heightIn(min = Dimen.touchMin),
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            Text(
                text = client.name,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = Dimen.space4, vertical = Dimen.space3),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DayChips(
    state: FormUiState,
    onSelect: (LocalDate) -> Unit,
    onOther: () -> Unit,
) {
    val date = state.fields.date
    val isToday = date == state.today
    val isTomorrow = date == state.today.plusDays(1)
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(Dimen.space2),
        verticalArrangement = Arrangement.spacedBy(Dimen.space2),
    ) {
        SelectionChip(stringResource(R.string.form_today), isToday, { onSelect(state.today) })
        SelectionChip(stringResource(R.string.form_tomorrow), isTomorrow, { onSelect(state.today.plusDays(1)) })
        SelectionChip(
            label = if (isToday || isTomorrow) stringResource(R.string.form_other) else formatShortDate(date),
            selected = !isToday && !isTomorrow,
            onClick = onOther,
        )
    }
}

@Composable
private fun TimeStepper(
    time: LocalTime,
    onStep: (Long) -> Unit,
) {
    val colors =
        IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
        )
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        FilledTonalIconButton(onClick = { onStep(-STEP_MINUTES) }, modifier = Modifier.size(Dimen.touchPrimary), colors = colors) {
            Icon(painter = painterResource(R.drawable.ic_minus), contentDescription = stringResource(R.string.form_time_before))
        }
        Text(text = formatTime(time), style = MaterialTheme.typography.headlineMedium)
        FilledTonalIconButton(onClick = { onStep(STEP_MINUTES) }, modifier = Modifier.size(Dimen.touchPrimary), colors = colors) {
            Icon(painter = painterResource(R.drawable.ic_add), contentDescription = stringResource(R.string.form_time_after))
        }
    }
}

private const val STEP_MINUTES = 15L

@Composable
private fun PhoneSection(
    visible: Boolean,
    phone: String,
    onShow: () -> Unit,
    onChange: (String) -> Unit,
) {
    if (!visible) {
        TextButton(onClick = onShow, modifier = Modifier.heightIn(min = Dimen.touchMin)) {
            Icon(painter = painterResource(R.drawable.ic_phone), contentDescription = null, modifier = Modifier.size(Dimen.icon))
            Text(
                text = stringResource(R.string.form_add_phone),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(start = Dimen.space2),
            )
        }
        return
    }
    SectionLabel(stringResource(R.string.form_phone_label))
    OutlinedTextField(
        value = phone,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = MaterialTheme.shapes.small,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
    )
}

@Composable
private fun FormBottomBar(
    notice: ConflictNotice?,
    saveLabel: String,
    onSave: () -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
                    .padding(horizontal = Dimen.space4, vertical = Dimen.space3),
            verticalArrangement = Arrangement.spacedBy(Dimen.space2),
        ) {
            AnimatedVisibility(
                visible = notice != null,
                enter =
                    fadeIn(tween(200, easing = LinearOutSlowInEasing)) +
                        slideInVertically(tween(200, easing = LinearOutSlowInEasing)) { 12 },
                exit = fadeOut(tween(150, easing = FastOutLinearInEasing)),
            ) {
                // Keeps the last notice while it fades out.
                var lastNotice by remember { mutableStateOf(notice) }
                if (notice != null) lastNotice = notice
                lastNotice?.let { ConflictNoticeCard(it) }
            }
            Button(
                onClick = onSave,
                modifier = Modifier.fillMaxWidth().heightIn(min = Dimen.touchPrimary),
            ) {
                Text(text = saveLabel, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun ConflictNoticeCard(notice: ConflictNotice) {
    val (title, body) = noticeTexts(notice)
    Surface(
        modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Column(modifier = Modifier.padding(Dimen.space4), verticalArrangement = Arrangement.spacedBy(Dimen.space1)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Dimen.space2)) {
                Icon(painter = painterResource(R.drawable.ic_kitten_alert), contentDescription = null, modifier = Modifier.size(Dimen.icon))
                Text(text = title, style = MaterialTheme.typography.titleMedium)
            }
            Text(text = body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun noticeTexts(notice: ConflictNotice): Pair<String, String> =
    when (notice) {
        is ConflictNotice.OverlapsOne -> {
            stringResource(R.string.notice_overlap_one_title, firstName(notice.clientName)) to
                stringResource(R.string.notice_overlap_one_body, formatTimeRange(notice.start, notice.end))
        }

        is ConflictNotice.OverlapsMany -> {
            stringResource(R.string.notice_overlap_many_title, notice.clientNames.size) to
                stringResource(R.string.notice_names_body, notice.clientNames.joinToString(", ") { firstName(it) })
        }

        is ConflictNotice.TooCloseOne -> {
            val title =
                if (notice.gapMinutes <= 0) {
                    stringResource(R.string.notice_close_none_title)
                } else {
                    stringResource(R.string.notice_close_one_title, notice.gapMinutes.toInt())
                }
            val verb = if (notice.otherIsBefore) R.string.notice_close_ends else R.string.notice_close_starts
            title to stringResource(verb, firstName(notice.clientName), atTime(notice.edge))
        }

        is ConflictNotice.TooCloseMany -> {
            stringResource(R.string.notice_close_many_title, notice.clientNames.size) to
                stringResource(R.string.notice_names_body, notice.clientNames.joinToString(", ") { firstName(it) })
        }
    }

private fun firstName(fullName: String): String = fullName.trim().substringBefore(' ')

/** "a las 3:30 p. m." — Spanish uses "a la" only for one o'clock. */
private fun atTime(time: LocalTime): String = (if (time.hour % 12 == 1) "a la " else "a las ") + formatTime(time)

private fun shortDuration(minutes: Int): String =
    when {
        minutes < 60 -> "$minutes min"
        minutes % 60 == 0 -> "${minutes / 60} h"
        else -> "${minutes / 60} h ${minutes % 60}"
    }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerDialogFor(
    time: LocalTime,
    onPick: (LocalTime) -> Unit,
    onDismiss: () -> Unit,
) {
    val pickerState = rememberTimePickerState(initialHour = time.hour, initialMinute = time.minute, is24Hour = false)
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainer) {
            Column(modifier = Modifier.padding(Dimen.space6), verticalArrangement = Arrangement.spacedBy(Dimen.space4)) {
                TimePicker(state = pickerState)
                Row(horizontalArrangement = Arrangement.spacedBy(Dimen.space2, Alignment.End), modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.agenda_pick_date_dismiss)) }
                    TextButton(onClick = { onPick(LocalTime.of(pickerState.hour, pickerState.minute)) }) {
                        Text(stringResource(R.string.form_time_confirm))
                    }
                }
            }
        }
    }
}
