package com.codex.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.codex.app.ui.navigation.CodexBottomNavigation
import com.codex.app.ui.navigation.Screen
import com.codex.app.ui.screens.HomeScreen
import com.codex.app.ui.screens.ProfileScreen
import com.codex.app.ui.screens.RankingScreen
import com.codex.app.ui.screens.TimerScreen
import com.codex.app.ui.theme.CodexTheme
import com.codex.app.viewmodel.HomeViewModel
import com.codex.app.viewmodel.ProfileViewModel
import com.codex.app.viewmodel.TimerViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as CodexApplication

        setContent {
            var isDarkTheme by remember { mutableStateOf(false) }

            CodexTheme(darkTheme = isDarkTheme) {
                CodexMainScreen(
                    app = app,
                    isDarkTheme = isDarkTheme,
                    onToggleDarkTheme = { isDarkTheme = !isDarkTheme }
                )
            }
        }
    }
}

@Composable
fun CodexMainScreen(
    app: CodexApplication,
    isDarkTheme: Boolean,
    onToggleDarkTheme: () -> Unit
) {
    var currentScreen by remember { mutableStateOf(Screen.HOME) }
    var showRanking by remember { mutableStateOf(false) }

    val homeViewModel: HomeViewModel = viewModel(
        factory = HomeViewModel.Factory(app.todoRepository, app.focusRepository)
    )
    val timerViewModel: TimerViewModel = viewModel(
        factory = TimerViewModel.Factory(app.focusRepository, app.userStatsRepository)
    )
    val profileViewModel: ProfileViewModel = viewModel(
        factory = ProfileViewModel.Factory(
            app.focusRepository, app.todoRepository, app.userStatsRepository
        )
    )

    if (showRanking) {
        RankingScreen(onBack = { showRanking = false })
    } else {
        Scaffold(
            bottomBar = {
                CodexBottomNavigation(
                    currentScreen = currentScreen,
                    onScreenSelected = { currentScreen = it }
                )
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                when (currentScreen) {
                    Screen.HOME -> HomeScreen(viewModel = homeViewModel)
                    Screen.TIMER -> TimerScreen(viewModel = timerViewModel)
                    Screen.PROFILE -> ProfileScreen(
                        viewModel = profileViewModel,
                        isDarkTheme = isDarkTheme,
                        onToggleDarkTheme = onToggleDarkTheme,
                        onOpenRanking = { showRanking = true }
                    )
                }
            }
        }
    }
}
