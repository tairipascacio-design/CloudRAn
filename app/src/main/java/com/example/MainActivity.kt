package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.PulseTimerApp
import com.example.ui.PulseTimerViewModel
import com.example.ui.theme.PulseTimerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val timerViewModel: PulseTimerViewModel = viewModel()
            val uiState by timerViewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(uiState.darkTheme) {
                if (uiState.darkTheme) {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
                        navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
                    )
                } else {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                        navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    )
                }
            }

            PulseTimerTheme(darkTheme = uiState.darkTheme) {
                PulseTimerApp(
                    uiState = uiState,
                    onSelectDestination = timerViewModel::selectDestination,
                    onToggleTheme = timerViewModel::toggleTheme,
                    onSelectPreset = timerViewModel::selectPreset,
                    onToggleStartPause = timerViewModel::toggleStartPause,
                    onReset = timerViewModel::resetTimer,
                    onAdjustMinutes = timerViewModel::adjustMinutes,
                    onUpdateCustomMinutes = timerViewModel::updateCustomMinutes,
                    onApplyCustomDuration = timerViewModel::applyCustomDuration
                )
            }
        }
    }
}
