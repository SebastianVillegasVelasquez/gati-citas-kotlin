package com.sebastian.gaticitas.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.sebastian.gaticitas.R
import com.sebastian.gaticitas.domain.FreeSlot
import com.sebastian.gaticitas.ui.format.formatTimeRange
import com.sebastian.gaticitas.ui.theme.Dimen

/** Closed by default so the appointments stay first on screen. */
@Composable
fun FreeSlotsSection(slots: List<FreeSlot>) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(Dimen.space2)) {
        OutlinedButton(
            onClick = { expanded = !expanded },
            modifier = Modifier.fillMaxWidth().heightIn(min = Dimen.touchPrimary),
        ) {
            Text(
                text = stringResource(if (expanded) R.string.free_slots_hide else R.string.free_slots_show),
                style = MaterialTheme.typography.labelLarge,
            )
        }
        if (expanded) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Column(modifier = Modifier.padding(Dimen.space4), verticalArrangement = Arrangement.spacedBy(Dimen.space2)) {
                    if (slots.isEmpty()) {
                        Text(text = stringResource(R.string.free_slots_none), style = MaterialTheme.typography.bodyLarge)
                    }
                    slots.forEach {
                        Text(text = formatTimeRange(it.start, it.end), style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}
