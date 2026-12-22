package com.sebastian.gaticitas.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.sebastian.gaticitas.R
import com.sebastian.gaticitas.domain.model.AppointmentStatus
import com.sebastian.gaticitas.ui.theme.Dimen
import com.sebastian.gaticitas.ui.theme.LocalStatusColors

/** Informative only, not tappable: icon, word and color together so color is never the only cue. */
@Composable
fun StatusChip(
    status: AppointmentStatus,
    modifier: Modifier = Modifier,
) {
    val colors = LocalStatusColors.current
    val (pair, icon, label) =
        when (status) {
            AppointmentStatus.PENDING -> Triple(colors.pending, R.drawable.ic_status_pending, R.string.status_pending)
            AppointmentStatus.CONFIRMED -> Triple(colors.confirmed, R.drawable.ic_status_confirmed, R.string.status_confirmed)
            AppointmentStatus.COMPLETED -> Triple(colors.completed, R.drawable.ic_status_completed, R.string.status_completed)
            AppointmentStatus.CANCELLED -> Triple(colors.cancelled, R.drawable.ic_status_cancelled, R.string.status_cancelled)
        }
    Row(
        modifier =
            modifier
                .heightIn(min = Dimen.statusChip)
                .background(pair.container, CircleShape)
                .padding(horizontal = Dimen.space3),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimen.space1),
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = pair.content,
            modifier = Modifier.size(Dimen.icon),
        )
        Text(
            text = stringResource(label),
            style = MaterialTheme.typography.labelMedium,
            color = pair.content,
        )
    }
}
