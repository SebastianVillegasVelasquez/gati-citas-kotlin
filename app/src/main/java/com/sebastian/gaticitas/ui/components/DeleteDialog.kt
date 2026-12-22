package com.sebastian.gaticitas.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.window.Dialog
import com.sebastian.gaticitas.R
import com.sebastian.gaticitas.ui.theme.Dimen

/** The only dialog of the app. Repeats who and when so the wrong appointment is not deleted. */
@Composable
fun DeleteDialog(
    clientName: String,
    whenText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            Column(
                modifier = Modifier.padding(Dimen.space6),
                verticalArrangement = Arrangement.spacedBy(Dimen.space2),
            ) {
                Text(text = stringResource(R.string.delete_title), style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = stringResource(R.string.delete_body, clientName, whenText),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = Dimen.space3),
                )
                Button(
                    onClick = onConfirm,
                    modifier = Modifier.fillMaxWidth().heightIn(min = Dimen.touchPrimary),
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError,
                        ),
                ) {
                    Text(text = stringResource(R.string.delete_confirm), style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().heightIn(min = Dimen.touchPrimary),
                ) {
                    Text(text = stringResource(R.string.delete_dismiss), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
