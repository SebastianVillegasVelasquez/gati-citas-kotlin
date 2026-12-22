package com.sebastian.gaticitas.ui.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sebastian.gaticitas.R
import com.sebastian.gaticitas.domain.model.Appointment
import com.sebastian.gaticitas.ui.components.AppointmentCard
import com.sebastian.gaticitas.ui.components.CatMessage
import com.sebastian.gaticitas.ui.format.formatDateBadge
import com.sebastian.gaticitas.ui.theme.Dimen

@Composable
fun SearchRoute(
    viewModel: SearchViewModel,
    onBack: () -> Unit,
    onOpenAppointment: (Long) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    SearchScreen(state, query, viewModel::onQueryChange, onBack, onOpenAppointment)
}

@Composable
fun SearchScreen(
    state: SearchUiState,
    query: String,
    onQueryChange: (String) -> Unit,
    onBack: () -> Unit,
    onOpenAppointment: (Long) -> Unit,
) {
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(Unit) { focus.requestFocus() }

    Scaffold { inner ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding =
                PaddingValues(
                    start = Dimen.space4,
                    end = Dimen.space4,
                    top = inner.calculateTopPadding() + Dimen.space2,
                    bottom = inner.calculateBottomPadding() + Dimen.space4,
                ),
            verticalArrangement = Arrangement.spacedBy(Dimen.space3),
        ) {
            item(key = "top") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.size(Dimen.touchMin)) {
                        Icon(painter = painterResource(R.drawable.ic_back), contentDescription = stringResource(R.string.search_back))
                    }
                    Text(
                        text = stringResource(R.string.search_title),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(start = Dimen.space2),
                    )
                }
            }
            item(key = "field") {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier.fillMaxWidth().heightIn(min = Dimen.fieldHeight).focusRequester(focus),
                    placeholder = { Text(stringResource(R.string.search_hint)) },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_search),
                            contentDescription = null,
                            modifier = Modifier.size(Dimen.icon),
                        )
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    textStyle = MaterialTheme.typography.bodyLarge,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
                )
            }
            resultItems(state, query, onOpenAppointment)
        }
    }
}

private fun LazyListScope.resultItems(
    state: SearchUiState,
    query: String,
    onOpen: (Long) -> Unit,
) {
    val results = state.results
    if (results.isEmpty) {
        item(key = "empty") {
            if (query.isBlank()) {
                CatMessage(
                    cat = R.drawable.cat_empty,
                    title = stringResource(R.string.search_empty_title),
                    body = stringResource(R.string.search_empty_body),
                )
            } else {
                CatMessage(
                    cat = R.drawable.cat_empty,
                    title = stringResource(R.string.search_no_results_title, query.trim()),
                    body = stringResource(R.string.search_no_results_body),
                )
            }
        }
        return
    }
    section(R.string.search_section_upcoming, results.upcoming, state, onOpen)
    section(R.string.search_section_previous, results.previous, state, onOpen)
}

private fun LazyListScope.section(
    title: Int,
    appointments: List<Appointment>,
    state: SearchUiState,
    onOpen: (Long) -> Unit,
) {
    if (appointments.isEmpty()) return
    item(key = "title-$title") {
        Text(
            text = stringResource(title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = Dimen.space2),
        )
    }
    items(appointments, key = { "result-${it.id}" }) { appointment ->
        AppointmentCard(
            appointment = appointment,
            dateBadge = formatDateBadge(appointment.startDateTime.toLocalDate(), state.today),
            onClick = { onOpen(appointment.id) },
        )
    }
}
