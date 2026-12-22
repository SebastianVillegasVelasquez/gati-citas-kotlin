package com.sebastian.gaticitas.ui.settings

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sebastian.gaticitas.R
import com.sebastian.gaticitas.ui.components.TimePickerDialogFor
import com.sebastian.gaticitas.ui.format.formatTime
import com.sebastian.gaticitas.ui.theme.Dimen
import java.time.LocalTime

@Composable
fun SettingsRoute(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
    onBatteryHelp: () -> Unit,
    onTestSent: () -> Unit,
) {
    val summaryTime by viewModel.summaryTime.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var notificationsOn by remember { mutableStateOf(true) }
    // Checked on every resume: she can change it in the phone settings and come back.
    LifecycleResumeEffect(Unit) {
        notificationsOn = NotificationManagerCompat.from(context).areNotificationsEnabled()
        onPauseOrDispose {}
    }
    val enableNotifications = rememberEnableNotifications()

    SettingsScreen(
        summaryTime = summaryTime,
        notificationsOn = notificationsOn,
        onBack = onBack,
        onEnableNotifications = enableNotifications,
        onSummaryTime = viewModel::setSummaryTime,
        onTest = {
            // A test that cannot be shown would look like a broken phone, so ask first.
            if (notificationsOn) {
                viewModel.sendTest()
                onTestSent()
            } else {
                enableNotifications()
            }
        },
        onBatteryHelp = onBatteryHelp,
    )
}

@Composable
fun SettingsScreen(
    summaryTime: LocalTime,
    notificationsOn: Boolean,
    onBack: () -> Unit,
    onEnableNotifications: () -> Unit,
    onSummaryTime: (LocalTime) -> Unit,
    onTest: () -> Unit,
    onBatteryHelp: () -> Unit,
) {
    var showTimePicker by remember { mutableStateOf(false) }

    SettingsPage(title = stringResource(R.string.settings_title), onBack = onBack) {
        if (!notificationsOn) NotificationsOffCard(onEnableNotifications)
        SettingsRow(
            icon = R.drawable.ic_status_pending,
            title = stringResource(R.string.channel_summary),
            body =
                stringResource(
                    if (summaryTime.hour % 12 == 1) R.string.settings_summary_at_one else R.string.settings_summary_at,
                    formatTime(summaryTime),
                ),
            onClick = { showTimePicker = true },
        )
        SettingsRow(
            icon = R.drawable.ic_bell,
            title = stringResource(R.string.settings_test_title),
            body = stringResource(R.string.settings_test_body),
            onClick = onTest,
        )
        SettingsRow(
            icon = R.drawable.ic_battery,
            title = stringResource(R.string.settings_battery_title),
            body = stringResource(R.string.settings_battery_body),
            onClick = onBatteryHelp,
        )
    }

    if (showTimePicker) {
        TimePickerDialogFor(
            time = summaryTime,
            onPick = {
                onSummaryTime(it)
                showTimePicker = false
            },
            onDismiss = { showTimePicker = false },
        )
    }
}

@Composable
private fun NotificationsOffCard(onEnable: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Column(
            modifier = Modifier.padding(Dimen.space4),
            verticalArrangement = Arrangement.spacedBy(Dimen.space3),
        ) {
            Text(text = stringResource(R.string.settings_off_title), style = MaterialTheme.typography.titleMedium)
            Text(text = stringResource(R.string.settings_off_body), style = MaterialTheme.typography.bodyMedium)
            Button(onClick = onEnable, modifier = Modifier.heightIn(min = Dimen.touchPrimary)) {
                Text(text = stringResource(R.string.settings_off_action), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun SettingsRow(
    @DrawableRes icon: Int,
    title: String,
    body: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = Dimen.cardMin),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Row(
            modifier = Modifier.padding(Dimen.space4),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimen.space3),
        ) {
            Icon(painter = painterResource(icon), contentDescription = null, modifier = Modifier.size(Dimen.icon))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Dimen.space1)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(painter = painterResource(R.drawable.ic_next), contentDescription = null, modifier = Modifier.size(Dimen.icon))
        }
    }
}
