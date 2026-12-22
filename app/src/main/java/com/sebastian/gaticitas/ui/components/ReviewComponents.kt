package com.sebastian.gaticitas.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.sebastian.gaticitas.R
import com.sebastian.gaticitas.domain.model.Appointment
import com.sebastian.gaticitas.ui.theme.Dimen

/** Asks what happened with an appointment that already ended. The user decides. */
@Composable
fun ReviewCard(
    appointment: Appointment,
    whenText: String,
    onDone: () -> Unit,
    onCancelled: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val contentColor = MaterialTheme.colorScheme.onSecondaryContainer
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = contentColor,
    ) {
        Column(
            modifier = Modifier.padding(Dimen.space4),
            verticalArrangement = Arrangement.spacedBy(Dimen.space3),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimen.space2),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_kitten_alert),
                    contentDescription = null,
                    modifier = Modifier.size(Dimen.icon),
                )
                Text(text = stringResource(R.string.review_question), style = MaterialTheme.typography.titleMedium)
            }
            Text(
                text = "${appointment.client.name}, ${appointment.service.lowercase()}. $whenText",
                style = MaterialTheme.typography.bodyMedium,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(Dimen.space2)) {
                Button(
                    onClick = onDone,
                    modifier = Modifier.weight(1f).heightIn(min = Dimen.touchPrimary),
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = contentColor,
                            contentColor = MaterialTheme.colorScheme.secondaryContainer,
                        ),
                ) {
                    Text(text = stringResource(R.string.review_done), style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onCancelled,
                    modifier = Modifier.weight(1f).heightIn(min = Dimen.touchPrimary),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = contentColor),
                ) {
                    Text(text = stringResource(R.string.review_cancelled), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

/** Shown instead of several review cards; opens the full list. */
@Composable
fun ReviewStrip(
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = Dimen.touchPrimary),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Dimen.space4, vertical = Dimen.space3),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimen.space2),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_kitten_alert),
                contentDescription = null,
                modifier = Modifier.size(Dimen.icon),
            )
            Text(
                text = stringResource(R.string.review_strip, count),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            Icon(
                painter = painterResource(R.drawable.ic_next),
                contentDescription = null,
                modifier = Modifier.size(Dimen.icon),
            )
        }
    }
}

/** The cat accompanies the message; at most one per screen and never beside the day's list. */
@Composable
fun CatMessage(
    @DrawableRes cat: Int,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = Dimen.space8),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimen.space3),
    ) {
        Image(
            painter = painterResource(cat),
            contentDescription = null,
            modifier = Modifier.fillMaxWidth(0.5f),
        )
        Text(text = title, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (action != null) action()
    }
}
