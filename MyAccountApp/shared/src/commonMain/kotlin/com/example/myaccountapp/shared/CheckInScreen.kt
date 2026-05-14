package com.example.myaccountapp.shared

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.AlertDialog
import androidx.compose.material.Button
import androidx.compose.material.Card
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Text
import androidx.compose.material.TextFieldDefaults
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.FabPosition
import androidx.compose.material.Scaffold
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CheckInScreen(checkInTaskRepository: CheckInTaskRepository) {
    val checkInTasks by checkInTaskRepository.getAllCheckInTasks().collectAsState(initial = emptyList())
    val coroutineScope = rememberCoroutineScope()
    var showAddDialog by remember { mutableStateOf(false) }
    var newTaskName by remember { mutableStateOf("") }
    var completingTaskId by remember { mutableStateOf<String?>(null) }
    var showDeleteConfirm by remember { mutableStateOf<String?>(null) }

    // 在屏幕初始化时重置日常状态，确保能够连续打卡
    LaunchedEffect(Unit) {
        coroutineScope.launch {
            checkInTaskRepository.resetDailyStatus()
        }
    }

    // 分离已完成和未完成的任务
    val completedTasks = checkInTasks.filter { it.isCompletedToday }
    val incompleteTasks = checkInTasks.filter { !it.isCompletedToday }

    Scaffold(
        topBar = {
            CheckInTopBar()
        },
        backgroundColor = MaterialTheme.colors.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                backgroundColor = MaterialTheme.colors.primary,
                contentColor = Color.White,
                modifier = Modifier
                    .size(56.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Add Task",
                    modifier = Modifier.size(28.dp)
                )
            }
        },
        floatingActionButtonPosition = FabPosition.End
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colors.background)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                // 未完成任务
                items(incompleteTasks) { task ->
                    CheckInTaskCard(
                        task = task,
                        isCompleting = completingTaskId == task.id,
                        onComplete = {
                            completingTaskId = task.id
                            coroutineScope.launch {
                                checkInTaskRepository.completeCheckInTask(task.id)
                                // 延迟一下以显示动画
                                kotlinx.coroutines.delay(300)
                                completingTaskId = null
                            }
                        },
                        onDelete = {
                            showDeleteConfirm = task.id
                        }
                    )
                }

                // 已完成任务分隔符
                if (completedTasks.isNotEmpty() && incompleteTasks.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "已完成",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }

                // 已完成任务
                items(completedTasks) { task ->
                    CheckInTaskCard(
                        task = task,
                        isCompleting = false,
                        onComplete = {},
                        onDelete = {
                            showDeleteConfirm = task.id
                        }
                    )
                }

                // 空状态提示
                if (checkInTasks.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = "✨",
                                    fontSize = 48.sp,
                                    modifier = Modifier.padding(bottom = 16.dp)
                                )
                                Text(
                                    text = "还没有打卡任务",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.Gray
                                )
                                Text(
                                    text = "点击下方按钮添加第一个打卡任务吧",
                                    fontSize = 12.sp,
                                    color = Color.LightGray,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // 删除确认对话框
    if (showDeleteConfirm != null) {
        val taskToDelete = checkInTasks.find { it.id == showDeleteConfirm }
        if (taskToDelete != null) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirm = null },
                title = { Text("删除打卡任务") },
                text = { Text("确定删除 \"${taskToDelete.name}\" 吗？") },
                confirmButton = {
                    Button(
                        onClick = {
                            coroutineScope.launch {
                                checkInTaskRepository.deleteCheckInTask(showDeleteConfirm!!)
                                showDeleteConfirm = null
                            }
                        }
                    ) {
                        Text("删除")
                    }
                },
                dismissButton = {
                    Button(onClick = { showDeleteConfirm = null }) {
                        Text("取消")
                    }
                }
            )
        }
    }

    // 添加任务对话框
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("新增打卡任务") },
            text = {
                OutlinedTextField(
                    value = newTaskName,
                    onValueChange = { newTaskName = it },
                    label = { Text("任务名称") },
                    placeholder = { Text("例如：早起喝水") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = MaterialTheme.colors.primary,
                        unfocusedBorderColor = Color.Gray
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newTaskName.isNotBlank()) {
                            coroutineScope.launch {
                                val newTask = CheckInTask(
                                    id = Clock.System.now().toEpochMilliseconds().toString(),
                                    name = newTaskName,
                                    createdAt = Clock.System.now().toEpochMilliseconds(),
                                    lastCompletedAt = null,
                                    completionStreak = 0,
                                    isCompletedToday = false
                                )
                                checkInTaskRepository.insertOrUpdateCheckInTask(newTask)
                                newTaskName = ""
                                showAddDialog = false
                            }
                        }
                    },
                    enabled = newTaskName.isNotBlank()
                ) {
                    Text("添加")
                }
            },
            dismissButton = {
                Button(onClick = { showAddDialog = false }) {
                    Text("取消")
                }
            }
        )
    }
}

@Composable
fun CheckInTopBar() {
    val today = remember {
        val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        val date = now.date
        // Kotlin DayOfWeek.ordinal: 0=Monday, 6=Sunday
        // 中文列表: 0=Sunday, 1=Monday, ..., 6=Saturday
        val dayOfWeekIndex = (date.dayOfWeek.ordinal + 1) % 7
        val dayOfWeek = listOf("周日", "周一", "周二", "周三", "周四", "周五", "周六")[dayOfWeekIndex]
        val formatter = SimpleDateFormat("M月d日", Locale.SIMPLIFIED_CHINESE)
        val dateStr = formatter.format(Date(Clock.System.now().toEpochMilliseconds()))
        dateStr to dayOfWeek
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "今天",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Text(
                text = "${today.first}，${today.second}",
                fontSize = 12.sp,
                color = Color.Gray,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        // 头像图标
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(
                    color = MaterialTheme.colors.primary,
                    shape = CircleShape
                )
                .clickable {
                    // 点击进入个人统计（暂时留空）
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "👤",
                fontSize = 20.sp
            )
        }
    }
}

@Composable
fun CheckInTaskCard(
    task: CheckInTask,
    isCompleting: Boolean,
    onComplete: () -> Unit,
    onDelete: () -> Unit
) {
    val animatedCheckColor by animateColorAsState(
        targetValue = if (isCompleting) Color(0xFF4CAF50) else Color(0xFFE0E0E0),
        animationSpec = tween(300)
    )

    val animatedScale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (isCompleting) 1.1f else 1f,
        animationSpec = tween(300)
    )

    val animatedAlpha by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (task.isCompletedToday) 0.6f else 1f,
        animationSpec = tween(300)
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(animatedAlpha)
            .background(
                color = if (task.isCompletedToday) Color(0xFFF5F5F5) else Color.White,
                shape = RoundedCornerShape(12.dp)
            ),
        shape = RoundedCornerShape(12.dp),
        elevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 圆形勾选框
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = animatedCheckColor,
                        shape = CircleShape
                    )
                    .clickable(enabled = !task.isCompletedToday) { onComplete() }
                    .scale(animatedScale),
                contentAlignment = Alignment.Center
            ) {
                if (task.isCompletedToday) {
                    Text("✓", fontSize = 24.sp, color = Color.White, fontWeight = FontWeight.Bold)
                } else {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(
                                color = MaterialTheme.colors.primary,
                                shape = CircleShape
                            )
                    )
                }
            }

            // 任务名称和连胜天数
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = task.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black,
                    textDecoration = if (task.isCompletedToday) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (task.completionStreak > 0) {
                    Text(
                        text = "🔥 ${task.completionStreak}天",
                        fontSize = 12.sp,
                        color = Color(0xFFFF6B6B),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            // 删除按钮
            if (task.isCompletedToday) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Delete",
                        tint = Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
