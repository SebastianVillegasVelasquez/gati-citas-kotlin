package com.sebastian.gaticitas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sebastian.gaticitas.ui.AppRoot
import com.sebastian.gaticitas.ui.agenda.AgendaViewModel
import com.sebastian.gaticitas.ui.theme.GatiCitasTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GatiCitasTheme {
                AppRoot(agendaViewModel = viewModel(factory = AgendaViewModel.Factory))
            }
        }
    }
}
