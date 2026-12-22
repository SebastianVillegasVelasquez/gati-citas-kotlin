package com.sebastian.gaticitas.ui.settings

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.sebastian.gaticitas.R
import com.sebastian.gaticitas.ui.components.CatMessage

/** Explains why before Android asks: the system dialog can only be shown a couple of times. */
@Composable
fun PermissionIntroScreen(onDone: () -> Unit) {
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { onDone() }
    BackHandler(onBack = onDone)

    SettingsPage(
        actions = {
            Button(
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        onDone()
                    }
                },
                modifier = Modifier.primaryAction(),
            ) {
                Text(text = stringResource(R.string.intro_accept), style = MaterialTheme.typography.labelLarge)
            }
            TextButton(onClick = onDone, modifier = Modifier.primaryAction()) {
                Text(text = stringResource(R.string.intro_later), style = MaterialTheme.typography.labelLarge)
            }
        },
    ) {
        CatMessage(
            cat = R.drawable.cat_greeting,
            title = stringResource(R.string.intro_title),
            body = stringResource(R.string.intro_body),
        )
    }
}
