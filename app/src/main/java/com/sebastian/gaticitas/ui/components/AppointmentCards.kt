package com.sebastian.gaticitas.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.sebastian.gaticitas.R
import com.sebastian.gaticitas.domain.model.Appointment
import com.sebastian.gaticitas.domain.model.AppointmentStatus
import com.sebastian.gaticitas.ui.format.DateBadge
import com.sebastian.gaticitas.ui.format.formatServiceAndDuration
import com.sebastian.gaticitas.ui.format.formatTime
import com.sebastian.gaticitas.ui.format.formatTimeAndService
import com.sebastian.gaticitas.ui.format.timeParts
import com.sebastian.gaticitas.ui.theme.Dimen

/** A regular appointment row. [onClick] is null until the detail screen exists. */
@Composable
fun AppointmentCard(
    appointment: Appointment,
    modifier: Modifier = Modifier,
    dateBadge: DateBadge? = null,
    onClick: (() -> Unit)? = null,
) {
    val decoration = if (appointment.status == AppointmentStatus.CANCELLED) TextDecoration.LineThrough else null
    val time = timeParts(appointment.startDateTime.toLocalTime())
    val content: @Composable () -> Unit = {
        Row(
            modifier = Modifier.fillMaxWidth().padding(Dimen.space4),
            horizontalArrangement = Arrangement.spacedBy(Dimen.space4),
        ) {
            Column(modifier = Modifier.widthIn(min = Dimen.touchPrimary)) {
                Text(
                    text = dateBadge?.top ?: time.digits,
                    style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                    textDecoration = decoration,
                )
                Text(
                    text = dateBadge?.bottom ?: time.period,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Dimen.space1),
            ) {
                Text(
                    text = appointment.client.name,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = decoration,
                )
                Text(
                    text =
                        if (dateBadge != null) {
                            formatTimeAndService(appointment.startDateTime.toLocalTime(), appointment.service)
                        } else {
                            formatServiceAndDuration(appointment.service, appointment.durationMinutes)
                        },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                StatusChip(appointment.status)
            }
        }
    }
    val cardModifier = modifier.fillMaxWidth().heightIn(min = Dimen.cardMin)
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = cardModifier,
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainer,
            content = content,
        )
    } else {
        Surface(
            modifier = cardModifier,
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainer,
            content = content,
        )
    }
}

/** The one card with kitten ears: it marks the appointment that comes next. */
@Composable
fun NextAppointmentCard(
    appointment: Appointment,
    minutesUntil: Int?,
    onCall: (String) -> Unit,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val label =
        if (minutesUntil != null) {
            stringResource(R.string.next_label_in_minutes, minutesUntil)
        } else {
            stringResource(R.string.next_label)
        }
    val time = formatTime(appointment.startDateTime.toLocalTime())
    val serviceLine = formatServiceAndDuration(appointment.service, appointment.durationMinutes)
    val statusText = stringResource(statusLabel(appointment.status))
    val spoken =
        stringResource(
            R.string.next_accessibility,
            time,
            appointment.client.name,
            serviceLine,
            statusText,
        )
    val phone = appointment.client.phone

    val body: @Composable () -> Unit = {
        Box(modifier = Modifier.fillMaxWidth().padding(Dimen.space4)) {
            Column(
                modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = spoken },
                verticalArrangement = Arrangement.spacedBy(Dimen.space1),
            ) {
                Text(text = label, style = MaterialTheme.typography.labelLarge)
                Text(text = time, style = MaterialTheme.typography.displaySmall.copy(fontFeatureSettings = "tnum"))
                Text(text = appointment.client.name, style = MaterialTheme.typography.titleLarge)
                Text(text = serviceLine, style = MaterialTheme.typography.bodyMedium)
                StatusChip(appointment.status, modifier = Modifier.padding(top = Dimen.space2))
            }
            if (phone != null) {
                FilledIconButton(
                    onClick = { onCall(phone) },
                    modifier = Modifier.align(Alignment.BottomEnd).size(Dimen.touchPrimary),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_phone),
                        contentDescription = stringResource(R.string.next_call, appointment.client.name),
                    )
                }
            }
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        KittenEars(modifier = Modifier.padding(start = Dimen.space6))
        val cardModifier = Modifier.fillMaxWidth()
        if (onClick != null) {
            Surface(
                onClick = onClick,
                modifier = cardModifier,
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                content = body,
            )
        } else {
            Surface(
                modifier = cardModifier,
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                content = body,
            )
        }
    }
}

private fun statusLabel(status: AppointmentStatus): Int =
    when (status) {
        AppointmentStatus.PENDING -> R.string.status_pending
        AppointmentStatus.CONFIRMED -> R.string.status_confirmed
        AppointmentStatus.COMPLETED -> R.string.status_completed
        AppointmentStatus.CANCELLED -> R.string.status_cancelled
    }

/** Decorative, so no content description. Size comes from the design spec (104 x 32 dp). */
@Composable
private fun KittenEars(modifier: Modifier = Modifier) {
    val outer = MaterialTheme.colorScheme.primaryContainer
    val inner = MaterialTheme.colorScheme.inversePrimary
    Canvas(modifier = modifier.size(width = 104.dp, height = 32.dp)) {
        fun ear(
            color: Color,
            mirrored: Boolean,
            xs: FloatArray,
            ys: FloatArray,
        ) {
            val path = Path()
            xs.indices.forEach { i ->
                val x = if (mirrored) size.width - xs[i] * size.width else xs[i] * size.width
                val y = ys[i] * size.height
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(path, color)
        }
        listOf(false, true).forEach { mirrored ->
            ear(outer, mirrored, floatArrayOf(0f, 0.14f, 0.38f), floatArrayOf(1f, 0f, 1f))
            ear(inner, mirrored, floatArrayOf(0.10f, 0.15f, 0.27f), floatArrayOf(1f, 0.4f, 1f))
        }
    }
}
