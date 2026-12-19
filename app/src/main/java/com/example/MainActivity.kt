package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.firebase.configureAppCheck
import com.example.model.NaadThemePalette
import com.example.ui.NaadAppShell
import com.example.ui.NaadViewModel
import com.example.ui.theme.NaadTheme

class MainActivity : ComponentActivity() {

    private val naadViewModel: NaadViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Mandatory: Initialize Firebase App Check with intent BEFORE UI / ViewModel Firebase usage
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            val appState by naadViewModel.appState.collectAsStateWithLifecycle()
            val palette = appState.prefs.themePalette
            val isDarkCanvas = palette == NaadThemePalette.ROYAL_PURPLE_GOLD ||
                palette == NaadThemePalette.ARCHIVAL_SINDOOR
            LaunchedEffect(isDarkCanvas) {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.isAppearanceLightStatusBars = !isDarkCanvas
                controller.isAppearanceLightNavigationBars = true
            }
            NaadTheme(palette = appState.prefs.themePalette) {
                NaadAppShell(viewModel = naadViewModel)
            }
        }
    }
}
