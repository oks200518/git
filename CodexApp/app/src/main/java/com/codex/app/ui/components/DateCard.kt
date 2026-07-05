package com.codex.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.codex.app.ui.theme.BeigePrimary
import com.codex.app.ui.theme.WarmTextSecondary
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DateCard(
    modifier: Modifier = Modifier
) {
    val calendar = Calendar.getInstance()
    val dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH)
    val dayOfWeek = SimpleDateFormat("EEEE", Locale.CHINESE).format(calendar.time)
    val yearMonth = SimpleDateFormat("yyyy / MM", Locale.getDefault()).format(calendar.time)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = yearMonth,
            style = MaterialTheme.typography.bodyLarge,
            color = WarmTextSecondary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Column {
            Text(
                text = String.format("%02d", dayOfMonth),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontWeight = FontWeight.Thin
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = dayOfWeek,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Light
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "新的一天",
            style = MaterialTheme.typography.bodyMedium,
            color = WarmTextSecondary
        )
    }
}
