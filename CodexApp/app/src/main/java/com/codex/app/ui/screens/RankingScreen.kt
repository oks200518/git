package com.codex.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.codex.app.ui.components.formatElapsedTime
import com.codex.app.ui.theme.AccentAmber
import com.codex.app.ui.theme.BeigePrimary
import com.codex.app.ui.theme.WarmTextSecondary

data class RankEntry(
    val rank: Int,
    val userId: String,
    val focusSeconds: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RankingScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    // 空列表 — 等后端接入后从服务器获取真实数据
    val rankingData = remember { emptyList<RankEntry>() }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("今日排行", fontWeight = FontWeight.Normal) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        if (rankingData.isEmpty()) {
            // 空状态
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = WarmTextSecondary.copy(alpha = 0.4f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "暂无排行数据",
                        style = MaterialTheme.typography.titleLarge,
                        color = WarmTextSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "专注数据将在这里展示排名\n后端服务接入后自动更新",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmTextSecondary.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 20.dp),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                item {
                    Text(
                        text = "按每日专注时间排名",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmTextSecondary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }

                itemsIndexed(rankingData) { _, entry ->
                    RankItem(entry)
                }
            }
        }
    }
}

@Composable
private fun RankItem(entry: RankEntry) {
    val rankColor = when (entry.rank) {
        1 -> AccentAmber
        2 -> BeigePrimary
        3 -> BeigePrimary.copy(alpha = 0.7f)
        else -> MaterialTheme.colorScheme.onSurface
    }

    Surface(color = MaterialTheme.colorScheme.surface) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = String.format("%02d", entry.rank),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = if (entry.rank <= 3) FontWeight.Bold else FontWeight.Normal,
                color = rankColor,
                modifier = Modifier.width(36.dp)
            )

            if (entry.rank <= 3) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = rankColor,
                    modifier = Modifier.size(20.dp).padding(end = 8.dp)
                )
            } else {
                Spacer(modifier = Modifier.width(28.dp))
            }

            Text(
                text = entry.userId,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = formatElapsedTime(entry.focusSeconds),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Light,
                color = BeigePrimary
            )
        }
    }

    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)
    )
}
