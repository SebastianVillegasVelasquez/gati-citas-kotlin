package com.sebastian.gaticitas.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.sebastian.gaticitas.R
import com.sebastian.gaticitas.ui.theme.Dimen

/** Scrollable content with the actions pinned at thumb height, so large fonts never hide them. */
@Composable
fun SettingsPage(
    title: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable ColumnScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    Scaffold { inner ->
        Column(modifier = Modifier.fillMaxSize().padding(inner).padding(horizontal = Dimen.space4)) {
            if (title != null && onBack != null) {
                Row(
                    modifier = Modifier.padding(top = Dimen.space2),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimen.space2),
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.size(Dimen.touchMin)) {
                        Icon(painter = painterResource(R.drawable.ic_back), contentDescription = stringResource(R.string.detail_back))
                    }
                    Text(text = title, style = MaterialTheme.typography.titleLarge)
                }
            }
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(vertical = Dimen.space3),
                verticalArrangement = Arrangement.spacedBy(Dimen.space3),
                content = content,
            )
            Column(
                modifier = Modifier.fillMaxWidth().padding(bottom = Dimen.space3),
                verticalArrangement = Arrangement.spacedBy(Dimen.space2),
                content = actions,
            )
        }
    }
}

fun Modifier.primaryAction(): Modifier = fillMaxWidth().heightIn(min = Dimen.touchPrimary)
