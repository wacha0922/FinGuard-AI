package com.example.finguardai.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.finguardai.ui.screens.HistoryScreen
import com.example.finguardai.ui.screens.HomeScreen
import com.example.finguardai.ui.screens.SettingsScreen
import com.example.finguardai.ui.viewmodel.HistoryViewModel
import com.example.finguardai.ui.viewmodel.SettingsViewModel

/**
 * Navigation graph defining the app's 3 main routes.
 */
@Composable
fun NavGraph(
    navController: NavHostController,
    settingsViewModel: SettingsViewModel,
    historyViewModel: HistoryViewModel,
    onDarkModeChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = "home",
        modifier = modifier
    ) {
        composable("home") {
            HomeScreen()
        }

        composable("history") {
            HistoryScreen(historyViewModel = historyViewModel)
        }

        composable("settings") {
            SettingsScreen(
                settingsViewModel = settingsViewModel,
                historyViewModel = historyViewModel,
                onDarkModeChanged = onDarkModeChanged
            )
        }
    }
}
