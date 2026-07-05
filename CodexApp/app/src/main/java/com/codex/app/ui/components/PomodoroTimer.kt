package com.codex.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.codex.app.ui.theme.AccentAmber
import com.codex.app.ui.theme.BeigePrimary
import com.codex.app.ui.theme.WarmTextSecondary

enum class TimerState { IDLE, RUNNING, PAUSED, FINISHED }

@Composable
fun PomodoroTimer(
    taskName: String,
    timerState: TimerState,
    displaySeconds: Int,
    onTaskNameChange: (String) -> Unit,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isEditingTask by remember { mutableStateOf(true) }
    val focusManager = LocalFocusManager.current

    val animatedAlpha by animateFloatAsState(
        if (timerState == TimerState.RUNNING) 1f else 0.5f, tween(800), label = "a"
    )

    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        if (isEditingTask) {
            OutlinedTextField(
                value = taskName, onValueChange = onTaskNameChange,
                placeholder = { Text("请输入任务", color = WarmTextSecondary) },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                singleLine = true,
                textStyle = MaterialTheme.typography.titleMedium.copy(textAlign = TextAlign.Center),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { isEditingTask = false; focusManager.clearFocus() }),
                trailingIcon = {
                    if (taskName.isNotBlank()) {
                        IconButton(onClick = { isEditingTask = false; focusManager.clearFocus() }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Rounded.Check, "确认", tint = BeigePrimary, modifier = Modifier.size(20.dp))
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BeigePrimary, unfocusedBorderColor = Color.Transparent)
            )
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                Text(taskName.ifBlank { "未命名任务" }, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.width(4.dp))
                IconButton(onClick = { isEditingTask = true }, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Rounded.Check, "编辑", tint = WarmTextSecondary, modifier = Modifier.size(14.dp))
                }
            }
        }

        Spacer(Modifier.height(40.dp))

        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(240.dp)) {
            Canvas(Modifier.fillMaxSize()) {
                drawArc(
                    color = if (timerState == TimerState.RUNNING) BeigePrimary.copy(alpha = 0.3f) else BeigePrimary.copy(alpha = 0.15f),
                    startAngle = -90f, sweepAngle = 360f, useCenter = false,
                    style = Stroke(2.dp.toPx(), cap = StrokeCap.Round), size = Size(size.width, size.height)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(formatElapsedTime(displaySeconds), fontSize = 48.sp, fontWeight = FontWeight.Thin, color = MaterialTheme.colorScheme.onSurface, letterSpacing = 2.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                    when (timerState) {
                        TimerState.IDLE -> "准备开始"
                        TimerState.RUNNING -> "专注中..."
                        TimerState.PAUSED -> "已暂停"
                        TimerState.FINISHED -> "完成"
                    }, style = MaterialTheme.typography.bodyMedium, color = WarmTextSecondary
                )
            }
        }

        Spacer(Modifier.height(36.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onStop, enabled = timerState != TimerState.IDLE) {
                Icon(Icons.Rounded.Stop, "结束", Modifier.size(20.dp), tint = WarmTextSecondary)
            }
            IconButton(
                onClick = {
                    when (timerState) {
                        TimerState.IDLE, TimerState.FINISHED -> onStart()
                        TimerState.RUNNING -> onPause()
                        TimerState.PAUSED -> onStart()
                    }
                },
                modifier = Modifier.size(64.dp)
            ) {
                Icon(
                    if (timerState == TimerState.RUNNING) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    if (timerState == TimerState.RUNNING) "暂停" else "开始",
                    Modifier.size(40.dp),
                    tint = if (timerState == TimerState.RUNNING) AccentAmber else BeigePrimary
                )
            }
            Spacer(Modifier.size(48.dp))
        }
    }
}

fun formatElapsedTime(totalSeconds: Int): String {
    val h = totalSeconds / 3600; val m = (totalSeconds % 3600) / 60; val s = totalSeconds % 60
    return if (h > 0) String.format("%d:%02d:%02d", h, m, s) else String.format("%02d:%02d", m, s)
}

fun formatTime(totalSeconds: Int): String = formatElapsedTime(totalSeconds)
