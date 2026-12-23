package com.sebastian.gaticitas.ui.detail

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sebastian.gaticitas.R
import com.sebastian.gaticitas.domain.DetailPrimaryAction
import com.sebastian.gaticitas.domain.detailPrimaryAction
import com.sebastian.gaticitas.domain.model.Appointment
import com.sebastian.gaticitas.domain.model.AppointmentStatus
import com.sebastian.gaticitas.domain.whatsAppNumber
import com.sebastian.gaticitas.ui.UndoAction
import com.sebastian.gaticitas.ui.components.DeleteDialog
import com.sebastian.gaticitas.ui.components.SelectionChip
import com.sebastian.gaticitas.ui.components.StatusChip
import com.sebastian.gaticitas.ui.format.formatDayAndTime
import com.sebastian.gaticitas.ui.format.formatDuration
import com.sebastian.gaticitas.ui.format.formatWhenRange
import com.sebastian.gaticitas.ui.theme.Dimen
import java.util.Locale

@Composable
fun AppointmentDetailRoute(
    viewModel: AppointmentDetailViewModel,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onFinished: (UndoAction?) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    when (val current = state) {
        DetailUiState.Loading -> {
            Unit
        }

        DetailUiState.NotFound -> {
            LaunchedEffect(Unit) { onBack() }
        }

        is DetailUiState.Ready -> {
            AppointmentDetailScreen(
                state = current,
                onBack = onBack,
                onEdit = { onEdit(current.appointment.id) },
                onCall = { phone -> context.startActivity(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", phone, null))) },
                onWhatsApp = { number -> context.openWhatsApp(number) },
                onChangeStatus = { status -> viewModel.changeStatus(status, onFinished) },
                onSetPendingOrConfirmed = { status -> viewModel.changeStatus(status) },
                onDelete = { viewModel.delete(onFinished) },
            )
        }
    }
}

@Composable
fun AppointmentDetailScreen(
    state: DetailUiState.Ready,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onCall: (String) -> Unit,
    onWhatsApp: (String) -> Unit,
    onChangeStatus: (AppointmentStatus) -> Unit,
    onSetPendingOrConfirmed: (AppointmentStatus) -> Unit,
    onDelete: () -> Unit,
) {
    val appointment = state.appointment
    val today = state.now.toLocalDate()
    var confirmingDelete by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = {
            DetailActions(
                appointment = appointment,
                state = state,
                onEdit = onEdit,
                onChangeStatus = onChangeStatus,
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
            verticalArrangement = Arrangement.spacedBy(Dimen.space3),
        ) {
            DetailTopBar(onBack = onBack, onEdit = onEdit, onDelete = { confirmingDelete = true })
            Text(text = appointment.client.name, style = MaterialTheme.typography.headlineMedium)
            Text(
                text =
                    formatWhenRange(
                        appointment.startDateTime.toLocalDate(),
                        appointment.startDateTime.toLocalTime(),
                        appointment.endDateTime.toLocalTime(),
                        today,
                    ),
                style = MaterialTheme.typography.titleMedium,
            )
            InfoRow(
                icon = R.drawable.ic_nail_polish,
                title = appointment.service.replaceFirstChar { it.titlecase(Locale.forLanguageTag("es")) },
                subtitle = formatDuration(appointment.durationMinutes),
            )
            appointment.client.phone?.let { phone ->
                InfoRow(
                    icon = R.drawable.ic_phone,
                    title = phone,
                    subtitle = stringResource(R.string.detail_phone_label),
                )
                ContactButtons(phone, onCall, onWhatsApp)
            }
            Text(
                text = stringResource(R.string.detail_status_label),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(top = Dimen.space3),
            )
            StatusSection(appointment, onSetPendingOrConfirmed)
            Spacer(modifier = Modifier.size(Dimen.space4))
        }
    }

    if (confirmingDelete) {
        DeleteDialog(
            clientName = appointment.client.name,
            whenText =
                formatDayAndTime(
                    appointment.startDateTime.toLocalDate(),
                    appointment.startDateTime.toLocalTime(),
                    today,
                ).replaceFirstChar { it.lowercase(Locale.forLanguageTag("es")) },
            onConfirm = {
                confirmingDelete = false
                onDelete()
            },
            onDismiss = { confirmingDelete = false },
        )
    }
}

@Composable
private fun DetailTopBar(
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack, modifier = Modifier.size(Dimen.touchMin)) {
            Icon(painter = painterResource(R.drawable.ic_back), contentDescription = stringResource(R.string.detail_back))
        }
        Text(
            text = stringResource(R.string.detail_title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.weight(1f).padding(start = Dimen.space2),
        )
        IconButton(onClick = onEdit, modifier = Modifier.size(Dimen.touchMin)) {
            Icon(painter = painterResource(R.drawable.ic_edit), contentDescription = stringResource(R.string.detail_edit))
        }
        IconButton(onClick = onDelete, modifier = Modifier.size(Dimen.touchMin)) {
            Icon(painter = painterResource(R.drawable.ic_delete), contentDescription = stringResource(R.string.detail_delete))
        }
    }
}

@Composable
private fun InfoRow(
    icon: Int,
    title: String,
    subtitle: String,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Row(
            modifier = Modifier.padding(Dimen.space4),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimen.space3),
        ) {
            Icon(painter = painterResource(icon), contentDescription = null, modifier = Modifier.size(Dimen.icon))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

// Below the number instead of beside it, so large system fonts never squeeze the buttons.
@Composable
private fun ContactButtons(
    phone: String,
    onCall: (String) -> Unit,
    onWhatsApp: (String) -> Unit,
) {
    val modifier = Modifier.fillMaxWidth().heightIn(min = Dimen.touchPrimary)
    OutlinedButton(onClick = { onCall(phone) }, modifier = modifier) {
        Text(text = stringResource(R.string.detail_call), style = MaterialTheme.typography.labelLarge)
    }
    whatsAppNumber(phone)?.let { number ->
        OutlinedButton(onClick = { onWhatsApp(number) }, modifier = modifier) {
            Text(text = stringResource(R.string.detail_whatsapp), style = MaterialTheme.typography.labelLarge)
        }
    }
}

// wa.me opens WhatsApp, or the browser when it is not installed. No permission is needed.
private fun Context.openWhatsApp(number: String) {
    try {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$number")))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(this, R.string.detail_whatsapp_unavailable, Toast.LENGTH_LONG).show()
    }
}

@Composable
private fun StatusSection(
    appointment: Appointment,
    onChange: (AppointmentStatus) -> Unit,
) {
    if (appointment.isActive) {
        Row(horizontalArrangement = Arrangement.spacedBy(Dimen.space2)) {
            SelectionChip(
                label = stringResource(R.string.status_pending),
                selected = appointment.status == AppointmentStatus.PENDING,
                onClick = { onChange(AppointmentStatus.PENDING) },
            )
            SelectionChip(
                label = stringResource(R.string.status_confirmed),
                selected = appointment.status == AppointmentStatus.CONFIRMED,
                onClick = { onChange(AppointmentStatus.CONFIRMED) },
            )
        }
    } else {
        StatusChip(appointment.status)
    }
}

@Composable
private fun DetailActions(
    appointment: Appointment,
    state: DetailUiState.Ready,
    onEdit: () -> Unit,
    onChangeStatus: (AppointmentStatus) -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = Dimen.space4, vertical = Dimen.space3),
            verticalArrangement = Arrangement.spacedBy(Dimen.space2),
        ) {
            when (appointment.detailPrimaryAction(state.now)) {
                DetailPrimaryAction.REOPEN -> {
                    PrimaryButton(stringResource(R.string.detail_reopen), null) { onChangeStatus(AppointmentStatus.PENDING) }
                }

                DetailPrimaryAction.EDIT -> {
                    PrimaryButton(stringResource(R.string.detail_edit), R.drawable.ic_edit, onEdit)
                }

                DetailPrimaryAction.COMPLETE -> {
                    PrimaryButton(stringResource(R.string.detail_mark_completed), R.drawable.ic_status_completed) {
                        onChangeStatus(AppointmentStatus.COMPLETED)
                    }
                }
            }
            if (appointment.isActive) {
                OutlinedButton(
                    onClick = { onChangeStatus(AppointmentStatus.CANCELLED) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = Dimen.touchPrimary),
                ) {
                    Text(text = stringResource(R.string.detail_mark_cancelled), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun PrimaryButton(
    label: String,
    icon: Int?,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = Dimen.touchPrimary),
    ) {
        if (icon != null) {
            Icon(painter = painterResource(icon), contentDescription = null, modifier = Modifier.size(Dimen.icon))
            Spacer(modifier = Modifier.size(Dimen.space2))
        }
        Text(text = label, style = MaterialTheme.typography.labelLarge)
    }
}
