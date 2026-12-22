package com.sebastian.gaticitas.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sebastian.gaticitas.ui.agenda.AgendaRoute
import com.sebastian.gaticitas.ui.agenda.AgendaViewModel
import com.sebastian.gaticitas.ui.detail.AppointmentDetailRoute
import com.sebastian.gaticitas.ui.detail.AppointmentDetailViewModel

sealed interface Screen {
    data object Agenda : Screen

    data class Detail(
        val appointmentId: Long,
    ) : Screen
}

private const val DETAIL_PREFIX = "detail:"
private const val SCREEN_FADE_MILLIS = 250

private val ScreenSaver =
    Saver<Screen, String>(
        save = {
            when (it) {
                Screen.Agenda -> "agenda"
                is Screen.Detail -> "$DETAIL_PREFIX${it.appointmentId}"
            }
        },
        restore = {
            if (it.startsWith(DETAIL_PREFIX)) {
                Screen.Detail(it.removePrefix(DETAIL_PREFIX).toLong())
            } else {
                Screen.Agenda
            }
        },
    )

/** Minimal navigation: no library is needed for a handful of screens. The current screen survives rotation. */
@Composable
fun AppRoot(agendaViewModel: AgendaViewModel) {
    var screen by rememberSaveable(stateSaver = ScreenSaver) { mutableStateOf<Screen>(Screen.Agenda) }
    BackHandler(enabled = screen != Screen.Agenda) { screen = Screen.Agenda }

    Crossfade(
        targetState = screen,
        animationSpec = tween(SCREEN_FADE_MILLIS, easing = FastOutSlowInEasing),
        label = "screen",
    ) { current ->
        when (current) {
            Screen.Agenda -> {
                AgendaRoute(
                    viewModel = agendaViewModel,
                    onOpenAppointment = { screen = Screen.Detail(it) },
                )
            }

            is Screen.Detail -> {
                AppointmentDetailRoute(
                    viewModel =
                        viewModel(
                            key = "detail-${current.appointmentId}",
                            factory = AppointmentDetailViewModel.factory(current.appointmentId),
                        ),
                    onBack = { screen = Screen.Agenda },
                    onEdit = { }, // The edit form lands in the next branch.
                    onFinished = { action ->
                        action?.let(agendaViewModel::announce)
                        screen = Screen.Agenda
                    },
                )
            }
        }
    }
}
