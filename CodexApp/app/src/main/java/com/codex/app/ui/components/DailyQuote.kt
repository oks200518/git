package com.codex.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.codex.app.ui.theme.BeigePrimary
import com.codex.app.ui.theme.WarmTextSecondary

@Composable
fun DailyQuote(
    modifier: Modifier = Modifier
) {
    val quotes = listOf(
        "千里之行，始于足下。",
        "专注当下，未来自来。",
        "每一天都是新的开始。",
        "坚持比天赋更重要。",
        "不积跬步，无以至千里。",
        "今日事，今日毕。",
        "你的时间有限，不要浪费它。",
        "自律给我自由。"
    )
    val todayQuote = quotes[(System.currentTimeMillis() % quotes.size).toInt()]

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = todayQuote,
            style = MaterialTheme.typography.bodyLarge,
            color = BeigePrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "— 今日一句",
            style = MaterialTheme.typography.bodySmall,
            color = WarmTextSecondary
        )
    }
}
