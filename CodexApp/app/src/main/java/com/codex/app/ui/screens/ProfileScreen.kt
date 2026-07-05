package com.codex.app.ui.screens

import android.graphics.*
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.codex.app.ui.components.formatElapsedTime
import com.codex.app.ui.theme.BeigePrimary
import com.codex.app.ui.theme.WarmTextSecondary
import com.codex.app.viewmodel.ProfileViewModel
import kotlinx.coroutines.*
import java.io.File
import java.io.FileOutputStream

private const val AVATAR_MAX_EDGE = 1024

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    isDarkTheme: Boolean,
    onToggleDarkTheme: () -> Unit,
    onOpenRanking: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalFocusSeconds by viewModel.totalFocusSeconds.collectAsState()
    val totalCompletedTodos by viewModel.totalCompletedTodos.collectAsState()
    val totalActiveDays by viewModel.totalActiveDays.collectAsState()

    var userId by remember { mutableStateOf("静刻用户") }
    var showEditId by remember { mutableStateOf(false) }
    var avatarBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var avatarLoading by remember { mutableStateOf(false) }
    var showAvatarSheet by remember { mutableStateOf(false) }
    var showViewAvatar by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // 启动时从文件加载头像
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            val file = File(context.filesDir, "avatar.jpg")
            if (file.exists()) {
                val loaded = BitmapFactory.decodeFile(file.absolutePath)
                withContext(Dispatchers.Main) {
                    avatarBitmap = loaded
                }
            }
        }
    }

    // 相册选择器
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        avatarLoading = true
        scope.launch(Dispatchers.IO) {
            try {
                val input = context.contentResolver.openInputStream(uri) ?: return@launch
                val bitmap = BitmapFactory.decodeStream(input)
                input.close()
                if (bitmap == null) return@launch

                // 居中裁正方形
                val w = bitmap.width
                val h = bitmap.height
                val edge = minOf(w, h)
                val x = (w - edge) / 2
                val y = (h - edge) / 2
                val cropped = Bitmap.createBitmap(bitmap, x, y, edge, edge)

                // 仅在超出 1024 时缩小，保留原画清晰度
                val final = if (edge > AVATAR_MAX_EDGE) {
                    val s = Bitmap.createScaledBitmap(cropped, AVATAR_MAX_EDGE, AVATAR_MAX_EDGE, true)
                    if (cropped !== s && cropped !== bitmap) cropped.recycle()
                    s
                } else cropped

                if (bitmap !== final) bitmap.recycle()

                // 高质量保存
                val file = File(context.filesDir, "avatar.jpg")
                FileOutputStream(file).use { out ->
                    final.compress(Bitmap.CompressFormat.JPEG, 95, out)
                }

                withContext(Dispatchers.Main) {
                    avatarBitmap = final
                    avatarLoading = false
                }
            } catch (e: Exception) {
                android.util.Log.e("AVATAR", "处理头像失败", e)
                withContext(Dispatchers.Main) {
                    avatarLoading = false
                }
            }
        }
    }

    // ── 主页面 + 预览
    Box(modifier = modifier) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background
        ) { padding ->
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(24.dp))

                // 圆形头像框
                Box(
                    Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, BeigePrimary.copy(alpha = 0.25f), CircleShape)
                        .clickable { showAvatarSheet = true },
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        avatarLoading -> {
                            CircularProgressIndicator(
                                modifier = Modifier.size(32.dp),
                                strokeWidth = 2.dp,
                                color = BeigePrimary
                            )
                        }
                        avatarBitmap != null -> {
                            androidx.compose.foundation.Image(
                                bitmap = avatarBitmap!!.asImageBitmap(),
                                contentDescription = "个人头像",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                        else -> {
                            Icon(
                                Icons.Rounded.CameraAlt,
                                "上传头像",
                                Modifier.size(32.dp),
                                tint = BeigePrimary.copy(alpha = 0.4f)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // 用户ID
                if (showEditId) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        OutlinedTextField(
                            value = userId,
                            onValueChange = { userId = it },
                            singleLine = true,
                            modifier = Modifier.width(160.dp),
                            textStyle = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.width(6.dp))
                        IconButton(onClick = { showEditId = false }, Modifier.size(28.dp)) {
                            Icon(Icons.Rounded.Check, "确认", tint = BeigePrimary, modifier = Modifier.size(18.dp))
                        }
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(userId, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Normal)
                        Spacer(Modifier.width(4.dp))
                        IconButton(onClick = { showEditId = true }, Modifier.size(28.dp)) {
                            Icon(Icons.Rounded.Edit, "编辑ID", Modifier.size(15.dp), tint = WarmTextSecondary)
                        }
                    }
                }

                Spacer(Modifier.height(32.dp))

                // 数据统计卡片
                Card(
                    Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatItem(formatElapsedTime(totalFocusSeconds.toInt()), "累计专注")
                        StatItem("$totalCompletedTodos", "完成待办")
                        StatItem("$totalActiveDays", "活跃天数")
                    }
                }

                Spacer(Modifier.height(16.dp))

                // 功能菜单卡片
                Card(
                    Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column {
                        MenuRow(Icons.Rounded.Leaderboard, "排行榜", onClick = onOpenRanking)
                        MenuDivider()
                        MenuRow(
                            Icons.Rounded.DarkMode,
                            "深色模式",
                            onClick = onToggleDarkTheme,
                            trailing = {
                                Switch(
                                    checked = isDarkTheme,
                                    onCheckedChange = { onToggleDarkTheme() },
                                    Modifier.scale(0.7f),
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = BeigePrimary,
                                        checkedTrackColor = BeigePrimary.copy(alpha = 0.25f),
                                        uncheckedThumbColor = WarmTextSecondary,
                                        uncheckedTrackColor = WarmTextSecondary.copy(alpha = 0.15f)
                                    )
                                )
                            }
                        )
                    }
                }

                Spacer(Modifier.height(80.dp))
            }
        }

        // ── 头像大图预览（原画，点击关闭）
        if (showViewAvatar && avatarBitmap != null) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .clickable { showViewAvatar = false },
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.foundation.Image(
                    bitmap = avatarBitmap!!.asImageBitmap(),
                    contentDescription = "头像大图",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    } // Box 结束

    // ── 头像操作弹窗（自定义风格，匹配整体设计）
    if (showAvatarSheet) {
        Dialog(
            onDismissRequest = { showAvatarSheet = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 36.dp),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier.padding(top = 24.dp, bottom = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // 标题
                    Text(
                        text = "头像",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(20.dp))

                    // 当前头像预览
                    Box(
                        Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(BeigePrimary.copy(alpha = 0.08f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (avatarBitmap != null) {
                            androidx.compose.foundation.Image(
                                bitmap = avatarBitmap!!.asImageBitmap(),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(
                                Icons.Rounded.CameraAlt,
                                null,
                                Modifier.size(30.dp),
                                tint = BeigePrimary.copy(alpha = 0.35f)
                            )
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    // 操作按钮区
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp)
                    ) {
                        // 更换头像 —— 主操作
                        Surface(
                            onClick = {
                                showAvatarSheet = false
                                imagePicker.launch("image/*")
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = BeigePrimary.copy(alpha = 0.1f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    Icons.Outlined.PhotoLibrary,
                                    null,
                                    tint = BeigePrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    "更换头像",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                    color = BeigePrimary
                                )
                            }
                        }

                        // 查看头像 —— 仅已有头像时显示
                        if (avatarBitmap != null) {
                            Spacer(Modifier.height(10.dp))
                            Surface(
                                onClick = {
                                    showAvatarSheet = false
                                    showViewAvatar = true
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 18.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        Icons.Outlined.Visibility,
                                        null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        "查看头像",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        // 取消
                        TextButton(
                            onClick = { showAvatarSheet = false },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "取消",
                                style = MaterialTheme.typography.bodyMedium,
                                color = WarmTextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    trailing: @Composable (() -> Unit)? = null
) {
    Surface(onClick = onClick, color = MaterialTheme.colorScheme.surface) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = BeigePrimary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Text(
                label,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )
            if (trailing != null) trailing() else Icon(
                Icons.Rounded.ChevronRight,
                null,
                tint = WarmTextSecondary.copy(alpha = 0.5f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun MenuDivider() = HorizontalDivider(
    Modifier.padding(horizontal = 16.dp),
    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
)

@Composable
private fun StatItem(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Light,
            color = BeigePrimary
        )
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = WarmTextSecondary
        )
    }
}
