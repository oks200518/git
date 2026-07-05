package com.codex.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.codex.app.ui.components.PomodoroTimer
import com.codex.app.ui.components.formatElapsedTime
import com.codex.app.ui.theme.WarmTextSecondary
import com.codex.app.viewmodel.TimerViewModel

@Composable
fun TimerScreen(
    viewModel: TimerViewModel,
    modifier: Modifier = Modifier
) {
    val todayFocusSeconds by viewModel.todayFocusSeconds.collectAsState()
    val allSessions by viewModel.allSessions.collectAsState()
    val timerState by viewModel.timerState.collectAsState()
    val displaySeconds by viewModel.displaySeconds.collectAsState()

    var taskName by remember { mutableStateOf("") }
    val streakDays = allSessions.map { it.date }.distinct().size

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(32.dp))

            PomodoroTimer(
                taskName = taskName,
                timerState = timerState,
                displaySeconds = displaySeconds,
                onTaskNameChange = { taskName = it },
                onStart = { viewModel.start() },
                onPause = { viewModel.pause() },
                onStop = { viewModel.stop(taskName) }
            )

            Spacer(Modifier.height(40.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(formatElapsedTime(todayFocusSeconds), style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Thin, color = MaterialTheme.colorScheme.primary)
                        Text("今日专注", style = MaterialTheme.typography.bodySmall, color = WarmTextSecondary)
                    }
                    Box(Modifier.width(1.dp).height(48.dp).background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$streakDays", style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Thin, color = MaterialTheme.colorScheme.secondary)
                        Text("累计天数", style = MaterialTheme.typography.bodySmall, color = WarmTextSecondary)
                    }
                }
            }

            Spacer(Modifier.height(80.dp))
        }
    }
}
