package com.codex.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Circle
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.codex.app.data.db.entities.Todo
import com.codex.app.ui.theme.AccentSage
import com.codex.app.ui.theme.WarmTextSecondary

@Composable
fun TodoItemView(
    todo: Todo,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val textColor by animateColorAsState(
        targetValue = if (todo.isCompleted) WarmTextSecondary
                      else MaterialTheme.colorScheme.onSurface,
        animationSpec = spring(),
        label = "textColor"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onToggle() }
            .padding(horizontal = 4.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (todo.isCompleted) Icons.Rounded.CheckCircle
                          else Icons.Rounded.Circle,
            contentDescription = if (todo.isCompleted) "已完成" else "未完成",
            tint = if (todo.isCompleted) AccentSage else WarmTextSecondary,
            modifier = Modifier.size(22.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = todo.title,
            style = MaterialTheme.typography.bodyLarge,
            color = textColor,
            textDecoration = if (todo.isCompleted) TextDecoration.LineThrough
                             else TextDecoration.None,
            modifier = Modifier.weight(1f)
        )

        IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
            Icon(
                imageVector = Icons.Rounded.RemoveCircleOutline,
                contentDescription = "删除",
                tint = WarmTextSecondary.copy(alpha = 0.5f),
                modifier = Modifier.size(18.dp)
            )
        }
    }

    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
    )
}
