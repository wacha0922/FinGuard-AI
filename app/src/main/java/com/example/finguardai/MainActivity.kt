package com.example.finguardai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.finguardai.ui.components.BottomNavBar
import com.example.finguardai.ui.navigation.NavGraph
import com.example.finguardai.ui.theme.FinGuardAITheme
import com.example.finguardai.ui.viewmodel.HistoryViewModel
import com.example.finguardai.ui.viewmodel.SettingsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settingsViewModel: SettingsViewModel = viewModel()
            val historyViewModel: HistoryViewModel = viewModel()
            val isDarkMode by settingsViewModel.isDarkMode.collectAsState()

            FinGuardAITheme(darkTheme = isDarkMode) {
                val navController = rememberNavController()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        BottomNavBar(navController = navController)
                    }
                ) { innerPadding ->
                    NavGraph(
                        navController = navController,
                        settingsViewModel = settingsViewModel,
                        historyViewModel = historyViewModel,
                        onDarkModeChanged = { /* Theme recomposes via isDarkMode state */ },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        }
    }
}