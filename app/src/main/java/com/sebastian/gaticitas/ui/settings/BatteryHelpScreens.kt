package com.sebastian.gaticitas.ui.settings

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.sebastian.gaticitas.R
import com.sebastian.gaticitas.ui.components.CatMessage
import com.sebastian.gaticitas.ui.theme.Dimen

/** The menu names depend on the MIUI/HyperOS version: still to be checked on her phone. */
private val BATTERY_STEPS =
    listOf(
        R.string.battery_step_open to R.string.battery_step_open_body,
        R.string.battery_step_autostart to R.string.battery_step_autostart_body,
        R.string.battery_step_saver to R.string.battery_step_saver_body,
        R.string.battery_step_test to R.string.battery_step_test_body,
    )

@Composable
fun BatteryHelpScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    SettingsPage(
        title = stringResource(R.string.battery_title),
        onBack = onBack,
        actions = {
            Button(
                onClick = {
                    context.startActivity(
                        Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null),
                        ),
                    )
                },
                modifier = Modifier.primaryAction(),
            ) {
                Text(text = stringResource(R.string.battery_open_settings), style = MaterialTheme.typography.labelLarge)
            }
        },
    ) {
        Text(text = stringResource(R.string.battery_intro), style = MaterialTheme.typography.bodyLarge)
        BATTERY_STEPS.forEachIndexed { index, (title, body) -> Step(index + 1, title, body) }
    }
}

@Composable
private fun Step(
    number: Int,
    @StringRes title: Int,
    @StringRes body: Int,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Row(
            modifier = Modifier.padding(Dimen.space4),
            horizontalArrangement = Arrangement.spacedBy(Dimen.space3),
        ) {
            Text(text = "$number.", style = MaterialTheme.typography.titleMedium)
            Column(verticalArrangement = Arrangement.spacedBy(Dimen.space1)) {
                Text(text = stringResource(title), style = MaterialTheme.typography.titleMedium)
                Text(text = stringResource(body), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
fun TestResultScreen(
    onHeard: () -> Unit,
    onNotHeard: () -> Unit,
    onBack: () -> Unit,
) {
    SettingsPage(
        title = stringResource(R.string.settings_test_title),
        onBack = onBack,
        actions = {
            Button(onClick = onHeard, modifier = Modifier.primaryAction()) {
                Text(text = stringResource(R.string.test_heard), style = MaterialTheme.typography.labelLarge)
            }
            OutlinedButton(onClick = onNotHeard, modifier = Modifier.primaryAction()) {
                Text(text = stringResource(R.string.test_not_heard), style = MaterialTheme.typography.labelLarge)
            }
        },
    ) {
        CatMessage(
            cat = R.drawable.cat_help,
            title = stringResource(R.string.test_question),
            body = stringResource(R.string.test_question_body),
        )
    }
}
