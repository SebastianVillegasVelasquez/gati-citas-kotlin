package com.sebastian.gaticitas.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sebastian.gaticitas.reminders.ReminderPreferences
import com.sebastian.gaticitas.ui.agenda.AgendaRoute
import com.sebastian.gaticitas.ui.agenda.AgendaViewModel
import com.sebastian.gaticitas.ui.detail.AppointmentDetailRoute
import com.sebastian.gaticitas.ui.detail.AppointmentDetailViewModel
import com.sebastian.gaticitas.ui.form.AppointmentFormRoute
import com.sebastian.gaticitas.ui.form.AppointmentFormViewModel
import com.sebastian.gaticitas.ui.search.SearchRoute
import com.sebastian.gaticitas.ui.search.SearchViewModel
import com.sebastian.gaticitas.ui.settings.BatteryHelpScreen
import com.sebastian.gaticitas.ui.settings.PermissionIntroScreen
import com.sebastian.gaticitas.ui.settings.SettingsRoute
import com.sebastian.gaticitas.ui.settings.SettingsViewModel
import com.sebastian.gaticitas.ui.settings.TestResultScreen
import com.sebastian.gaticitas.ui.settings.needsNotificationPermission
import java.time.LocalDate

sealed interface Screen {
    data object Agenda : Screen

    data class Detail(
        val appointmentId: Long,
    ) : Screen

    data object Search : Screen

    data object Settings : Screen

    data object BatteryHelp : Screen

    data object TestResult : Screen

    /** [appointmentId] 0 creates. [instance] is 0 for the shared new-appointment draft, unique per edit session. */
    data class Form(
        val appointmentId: Long,
        val date: LocalDate,
        val instance: Long,
    ) : Screen
}

private const val DETAIL_PREFIX = "detail:"
private const val FORM_PREFIX = "form:"
private const val SCREEN_FADE_MILLIS = 250

private val ScreenSaver =
    Saver<Screen, String>(
        save = {
            when (it) {
                Screen.Agenda -> "agenda"
                Screen.Search -> "search"
                Screen.Settings -> "settings"
                Screen.BatteryHelp -> "battery"
                Screen.TestResult -> "test"
                is Screen.Detail -> "$DETAIL_PREFIX${it.appointmentId}"
                is Screen.Form -> "$FORM_PREFIX${it.appointmentId}:${it.date}:${it.instance}"
            }
        },
        restore = {
            when {
                it == "search" -> {
                    Screen.Search
                }

                it == "settings" -> {
                    Screen.Settings
                }

                it == "battery" -> {
                    Screen.BatteryHelp
                }

                it == "test" -> {
                    Screen.TestResult
                }

                it.startsWith(DETAIL_PREFIX) -> {
                    Screen.Detail(it.removePrefix(DETAIL_PREFIX).toLong())
                }

                it.startsWith(FORM_PREFIX) -> {
                    val (id, date, instance) = it.removePrefix(FORM_PREFIX).split(":")
                    Screen.Form(id.toLong(), LocalDate.parse(date), instance.toLong())
                }

                else -> {
                    Screen.Agenda
                }
            }
        },
    )

private fun backTarget(screen: Screen): Screen =
    when {
        screen is Screen.Form && screen.appointmentId != 0L -> Screen.Detail(screen.appointmentId)
        screen == Screen.BatteryHelp || screen == Screen.TestResult -> Screen.Settings
        else -> Screen.Agenda
    }

/** Minimal navigation: no library is needed for a handful of screens. The current screen survives rotation. */
@Composable
fun AppRoot(agendaViewModel: AgendaViewModel) {
    var screen by rememberSaveable(stateSaver = ScreenSaver) { mutableStateOf<Screen>(Screen.Agenda) }
    BackHandler(enabled = screen != Screen.Agenda) { screen = backTarget(screen) }

    val context = LocalContext.current
    val preferences = remember { ReminderPreferences(context) }
    var showPermissionIntro by rememberSaveable {
        mutableStateOf(!preferences.permissionIntroSeen && needsNotificationPermission(context))
    }
    if (showPermissionIntro) {
        PermissionIntroScreen(
            onDone = {
                preferences.permissionIntroSeen = true
                showPermissionIntro = false
            },
        )
        return
    }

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
                    onNewAppointment = { screen = Screen.Form(0L, it, 0L) },
                    onSearch = { screen = Screen.Search },
                    onSettings = { screen = Screen.Settings },
                )
            }

            Screen.Search -> {
                SearchRoute(
                    viewModel = viewModel(key = "search", factory = SearchViewModel.Factory),
                    onBack = { screen = Screen.Agenda },
                    onOpenAppointment = { screen = Screen.Detail(it) },
                )
            }

            Screen.Settings -> {
                SettingsRoute(
                    viewModel = viewModel(key = "settings", factory = SettingsViewModel.Factory),
                    onBack = { screen = Screen.Agenda },
                    onBatteryHelp = { screen = Screen.BatteryHelp },
                    onTestSent = { screen = Screen.TestResult },
                )
            }

            Screen.BatteryHelp -> {
                BatteryHelpScreen(onBack = { screen = Screen.Settings })
            }

            Screen.TestResult -> {
                TestResultScreen(
                    onHeard = { screen = Screen.Settings },
                    onNotHeard = { screen = Screen.BatteryHelp },
                    onBack = { screen = Screen.Settings },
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
                    onEdit = { screen = Screen.Form(it, LocalDate.now(), System.nanoTime()) },
                    onFinished = { action ->
                        action?.let(agendaViewModel::announce)
                        screen = Screen.Agenda
                    },
                )
            }

            is Screen.Form -> {
                AppointmentFormRoute(
                    viewModel =
                        viewModel(
                            key = "form-${current.appointmentId}-${current.instance}",
                            factory = AppointmentFormViewModel.factory(current.appointmentId, current.date),
                        ),
                    initialDate = current.date,
                    onBack = { screen = backTarget(current) },
                    onSaved = { date ->
                        agendaViewModel.selectDate(date)
                        agendaViewModel.announce(UndoAction(UndoKind.SAVED, null))
                        screen = Screen.Agenda
                    },
                )
            }
        }
    }
}
