package com.sebastian.gaticitas.ui.components

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.sebastian.gaticitas.R
import com.sebastian.gaticitas.ui.theme.Dimen

/** One option of a short group. The check mark, not only the color, tells which one is chosen. */
@Composable
fun SelectionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        modifier = modifier.heightIn(min = Dimen.touchMin),
        label = { Text(text = label, style = MaterialTheme.typography.labelLarge) },
        leadingIcon =
            if (selected) {
                {
                    Icon(
                        painter = painterResource(R.drawable.ic_status_confirmed),
                        contentDescription = null,
                        modifier = Modifier.size(Dimen.icon),
                    )
                }
            } else {
                null
            },
        shape = MaterialTheme.shapes.large,
        colors =
            FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
        border =
            FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = selected,
                borderColor = MaterialTheme.colorScheme.outline,
                selectedBorderColor = MaterialTheme.colorScheme.primary,
                borderWidth = 1.dp,
                selectedBorderWidth = 2.dp,
            ),
    )
}
