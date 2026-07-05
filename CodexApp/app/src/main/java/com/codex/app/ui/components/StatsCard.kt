package com.codex.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.codex.app.ui.theme.AccentAmber
import com.codex.app.ui.theme.AccentSage
import com.codex.app.ui.theme.BeigePrimary
import com.codex.app.ui.theme.WarmTextSecondary

data class StatsData(
    val completedCount: Int = 0,
    val activeCount: Int = 0,
    val focusMinutes: Int = 0
)

@Composable
fun StatsRow(
    stats: StatsData,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        StatItem(
            icon = Icons.Rounded.CheckCircle,
            value = "${stats.completedCount}",
            label = "已完成",
            color = AccentSage,
            modifier = Modifier.weight(1f)
        )
        StatItem(
            icon = Icons.Rounded.RadioButtonUnchecked,
            value = "${stats.activeCount}",
            label = "未完成",
            color = AccentAmber,
            modifier = Modifier.weight(1f)
        )
        StatItem(
            icon = Icons.Rounded.Timer,
            value = formatMinutes(stats.focusMinutes),
            label = "专注",
            color = BeigePrimary,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StatItem(
    icon: ImageVector,
    value: String,
    label: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = WarmTextSecondary
        )
    }
}

internal fun formatMinutes(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    return if (minutes >= 60) {
        "${minutes / 60}h${minutes % 60}m"
    } else {
        "${minutes}m"
    }
}
