@file:OptIn(
    androidx.compose.material.ExperimentalMaterialApi::class,
    androidx.compose.foundation.ExperimentalFoundationApi::class
)

package com.example.myaccountapp.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.Canvas
import androidx.compose.material.AlertDialog
import androidx.compose.material.Checkbox
import androidx.compose.material.IconButton
import androidx.compose.material.ModalBottomSheetLayout
import androidx.compose.material.rememberModalBottomSheetState
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.material.SwipeToDismiss
import androidx.compose.material.DismissState
import androidx.compose.material.DismissValue
import androidx.compose.material.DismissDirection
import androidx.compose.material.rememberDismissState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.FabPosition
import androidx.compose.material.Card
import androidx.compose.material.Surface
import androidx.compose.material.BottomNavigation
import androidx.compose.material.BottomNavigationItem
import androidx.compose.material.Button
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.RadioButton
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.MaterialTheme
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.ButtonDefaults
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material.TextFieldDefaults
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.material.rememberScaffoldState
import androidx.compose.material.SnackbarResult
import androidx.compose.material.SnackbarDuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.draw.scale
import co.yml.charts.common.model.PlotType
import co.yml.charts.ui.piechart.charts.PieChart
import co.yml.charts.ui.piechart.models.PieChartConfig
import co.yml.charts.ui.piechart.models.PieChartData
import co.yml.charts.ui.barchart.models.BarData
import co.yml.charts.ui.barchart.models.BarPlotData
import co.yml.charts.ui.barchart.models.GroupBar
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import java.text.NumberFormat
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.DatePeriod
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.aspectRatio

// 新增：导入整理后的常量和工具类
import com.example.myaccountapp.common.CategoryConstants
import com.example.myaccountapp.common.FormatUtils
import com.example.myaccountapp.common.getCategoryIcon
import com.example.myaccountapp.ui.theme.MyAccountTheme
import com.example.myaccountapp.ui.theme.MorandiColorPalette
import com.example.myaccountapp.ui.theme.NavigationTokens
import com.example.myaccountapp.ui.theme.NavigationConfig
import com.example.myaccountapp.ui.theme.getScreenConfig
import java.util.Locale
import java.text.SimpleDateFormat

enum class Screen {
    Home, CheckIn, Calendar, Statistics, Settings, EditProfile, EditContact
}

// 导出结果数据类
data class ExportResult(
    val success: Boolean,
    val fileName: String = "",
    val message: String = "",
    val filePath: String = ""
)

// 使用整理后的常量替代之前的本地定义
val categories = CategoryConstants.ALL_CATEGORIES

// 使用整理后的莫兰迪色系
val chartColors = MorandiColorPalette.ColorList

@Composable
fun App(expenseRepository: ExpenseRepository, userProfileRepository: UserProfileRepository, checkInTaskRepository: CheckInTaskRepository) {
    MyAccountTheme {
        var currentScreen by remember { mutableStateOf(Screen.Home) }
        var expenseToEdit by remember { mutableStateOf<Expense?>(null) }
        var showEditDialog by remember { mutableStateOf(false) }
        var showAddDialog by remember { mutableStateOf(false) }
        var categoryFilter by remember { mutableStateOf<String?>(null) }
        var userProfile by remember { mutableStateOf(UserProfile()) }
        val coroutineScope = rememberCoroutineScope()
        val scaffoldState = rememberScaffoldState()
        var prevCategoryFilter by remember { mutableStateOf<String?>(null) }
        var hasImported by remember { mutableStateOf(false) }

        // 初始化时从数据库加载用户资料
        LaunchedEffect(Unit) {
            try {
                userProfile = userProfileRepository.getUserProfile()
                
                // 自动导入功能已禁用 - 测试数据已删除，用户可通过设置手动导入
                println("[DEBUG_AUTO_IMPORT] 应用启动完成，自动导入已禁用。用户可通过设置页面手动导入数据。")
            } catch (e: Exception) {
                println("[DEBUG_AUTO_IMPORT] 加载用户资料异常: ${e.localizedMessage}")
                e.printStackTrace()
            }
        }

        // 应用分类筛选并支持撤销
        fun applyCategoryFilter(cat: String) {
            prevCategoryFilter = categoryFilter
            categoryFilter = cat
            coroutineScope.launch {
                val result = scaffoldState.snackbarHostState.showSnackbar(
                    message = "已应用筛选：$cat",
                    actionLabel = "撤销",
                    duration = SnackbarDuration.Short
                )
                if (result == SnackbarResult.ActionPerformed) {
                    categoryFilter = prevCategoryFilter
                    prevCategoryFilter = null
                }
            }
        }

        // 清除筛选并支持撤销
        fun clearCategoryFilter() {
            prevCategoryFilter = categoryFilter
            categoryFilter = null
            coroutineScope.launch {
                val result = scaffoldState.snackbarHostState.showSnackbar(
                    message = "已清除筛选",
                    actionLabel = "撤销",
                    duration = SnackbarDuration.Short
                )
                if (result == SnackbarResult.ActionPerformed) {
                    categoryFilter = prevCategoryFilter
                    prevCategoryFilter = null
                }
            }
        }

        Scaffold(
            scaffoldState = scaffoldState,
            topBar = { TopBar(expenseRepository, currentScreen) },
            bottomBar = { BottomNavigationBar(currentScreen) { screen -> currentScreen = screen } },
            backgroundColor = MaterialTheme.colors.background,
            floatingActionButton = {
                // 只在首页显示添加支出的 FAB
                if (currentScreen == Screen.Home) {
                    FloatingActionButton(
                        onClick = { showAddDialog = true },
                        backgroundColor = NavigationTokens.FloatingButton.BackgroundColor,
                        contentColor = NavigationTokens.FloatingButton.ContentColor,
                        modifier = Modifier
                            .size(NavigationTokens.FloatingButton.Size)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Add Expense",
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            },
            floatingActionButtonPosition = FabPosition.End
        ) { paddingValues ->
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues).background(MaterialTheme.colors.background)) {
                when (currentScreen) {
                    Screen.Home -> HomeScreen(
                        expenseRepository,
                        categoryFilter = categoryFilter,
                        scaffoldState = scaffoldState,
                        onEditExpense = { expense ->
                            expenseToEdit = expense
                            showEditDialog = true
                        }
                    )
                    Screen.CheckIn -> CheckInScreen(checkInTaskRepository)
                    Screen.Calendar -> CalendarScreen(
                        expenseRepository,
                        scaffoldState = scaffoldState,
                        onEditExpense = { expense ->
                            expenseToEdit = expense
                            showEditDialog = true
                        }
                    )
                    Screen.Statistics -> StatisticsScreen(expenseRepository) { category ->
                        applyCategoryFilter(category)
                        currentScreen = Screen.Home
                    }
                    Screen.Settings -> SettingsScreen(
                        userProfile = userProfile,
                        expenseRepository = expenseRepository,
                        scaffoldState = scaffoldState,
                        onEditProfileClick = {
                            currentScreen = Screen.EditProfile
                        },
                        onEditContactClick = {
                            currentScreen = Screen.EditContact
                        }
                    )
                    Screen.EditProfile -> EditProfileScreen(
                        userProfile = userProfile,
                        onProfileUpdate = { newProfile ->
                            userProfile = newProfile
                            // 保存到数据库
                            coroutineScope.launch {
                                try {
                                    userProfileRepository.saveUserProfile(newProfile)
                                } catch (e: Exception) {
                                    println("[DEBUG_MYACC] Failed to save user profile: ${e.localizedMessage}")
                                }
                            }
                            currentScreen = Screen.Settings
                        },
                        onBack = {
                            currentScreen = Screen.Settings
                        }
                    )
                    Screen.EditContact -> EditContactScreen(
                        userProfile = userProfile,
                        onContactUpdate = { newProfile ->
                            userProfile = newProfile
                            // 保存到数据库
                            coroutineScope.launch {
                                try {
                                    userProfileRepository.saveUserProfile(newProfile)
                                } catch (e: Exception) {
                                    println("[DEBUG_MYACC] Failed to save user profile: ${e.localizedMessage}")
                                }
                            }
                            currentScreen = Screen.Settings
                        },
                        onBack = {
                            currentScreen = Screen.Settings
                        }
                    )
                }

                // Edit dialog
                if (showEditDialog && expenseToEdit != null) {
                    EditExpenseDialog(
                        expense = expenseToEdit!!,
                        onDismiss = {
                            showEditDialog = false
                            expenseToEdit = null
                        },
                        onSave = { updatedExpense ->
                            coroutineScope.launch {
                                expenseRepository.insertExpense(updatedExpense)
                            }
                            showEditDialog = false
                            expenseToEdit = null
                        }
                    )
                }

                // Add dialog (reuse EditExpenseDialog with blank expense)
                if (showAddDialog) {
                    val blankExpense = Expense(
                        id = Clock.System.now().toEpochMilliseconds().toString(),
                        amount = 0.0,
                        timestamp = Clock.System.now().toEpochMilliseconds(),
                        source = "Manual",
                        category = "其他",
                        note = ""
                    )
                    EditExpenseDialog(
                        expense = blankExpense,
                        onDismiss = { showAddDialog = false },
                        onSave = { newExpense ->
                            coroutineScope.launch { expenseRepository.insertExpense(newExpense) }
                            showAddDialog = false
                        }
                    )
                }
            }
        }
    }




}

@Composable
fun TopBar(expenseRepository: ExpenseRepository, currentScreen: Screen) {
    // CheckIn 屏幕有自己的顶部栏，所以这里不显示
    if (currentScreen == Screen.CheckIn) {
        return
    }

    // 根据屏幕类型获取配置
    val screenName = currentScreen.name
    val screenConfig = getScreenConfig(screenName)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(NavigationTokens.TopBar.BackgroundColor)
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // 屏幕图标背景
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            color = screenConfig.backgroundColor,
                            shape = RoundedCornerShape(8.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = screenConfig.icon,
                        contentDescription = "Page icon",
                        tint = screenConfig.primaryColor,
                        modifier = Modifier.size(NavigationTokens.TopBar.IconSize)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                // 屏幕标题
                Text(
                    text = screenConfig.title,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colors.onSurface
                )
            }

            // 搜索图标
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = "搜索",
                tint = NavigationTokens.TopBar.SearchIconTint,
                modifier = Modifier.size(24.dp)
            )
        }

        // 首页显示当日支出统计
        if (currentScreen == Screen.Home) {
            val totalExpenses by expenseRepository.getTotalExpenses().collectAsState(initial = 0.0)
            Text(
                text = "总支出: ¥${String.format("%.2f", totalExpenses)}",
                fontSize = 12.sp,
                color = MaterialTheme.colors.onSurface.copy(alpha = 0.6f),
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}

@Composable
fun HomeScreen(
    expenseRepository: ExpenseRepository,
    categoryFilter: String? = null,
    scaffoldState: androidx.compose.material.ScaffoldState,
    onEditExpense: (Expense) -> Unit
) {
    var showDeleteConfirm by remember { mutableStateOf<Expense?>(null) }
    val coroutineScope = rememberCoroutineScope()
    // map to keep per-item DismissState so we can reset/animate it after delete/undo
    val dismissStateMap = remember { mutableMapOf<String, DismissState>() }

    var selectionMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(setOf<String>()) }
    var showBatchCategoryDialog by remember { mutableStateOf(false) }
    var batchSelectedCategory by remember { mutableStateOf<String?>(null) }
    val sheetState = rememberModalBottomSheetState(initialValue = ModalBottomSheetValue.Hidden)

    LaunchedEffect(showBatchCategoryDialog) {
        if (showBatchCategoryDialog) {
            coroutineScope.launch { sheetState.show() }
        } else {
            coroutineScope.launch { sheetState.hide() }
        }
    }

    val expenses by expenseRepository.getAllExpenses().collectAsState(initial = emptyList())

    // 仅保留本月的数据，并按时间降序排列
    val currentDate = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
    val monthExpenses = expenses.filter { exp ->
        val expDate = Instant.fromEpochMilliseconds(exp.timestamp).toLocalDateTime(TimeZone.currentSystemDefault()).date
        expDate.year == currentDate.year && expDate.month == currentDate.month
    }

    val filteredExpenses = if (categoryFilter != null) monthExpenses.filter { it.category == categoryFilter } else monthExpenses
    val sortedExpenses = filteredExpenses.sortedByDescending { it.timestamp }

    // 只显示当天的支出（不是最近有数据的一天）
    val todayExpenses = sortedExpenses.filter { exp ->
        val expDate = Instant.fromEpochMilliseconds(exp.timestamp).toLocalDateTime(TimeZone.currentSystemDefault()).date
        expDate == currentDate
    }.sortedByDescending { it.timestamp }

    // 按日期分组，仅包含当天的数据
    val grouped = if (todayExpenses.isNotEmpty()) {
        listOf(currentDate to todayExpenses)
    } else {
        emptyList()
    }

    ModalBottomSheetLayout(
        sheetState = sheetState,
        sheetContent = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colors.surface, shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                        Box(modifier = Modifier
                            .width(36.dp)
                            .height(4.dp)
                            .background(MaterialTheme.colors.onSurface.copy(alpha = 0.12f), shape = RoundedCornerShape(2.dp))
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "批量修改分类", fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 12.dp))
                    categories.forEach { cat ->
                        Row(modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                batchSelectedCategory = cat
                            }
                            .padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            val selected = (batchSelectedCategory == cat)
                            Text(text = cat, color = if (selected) MaterialTheme.colors.primary else MaterialTheme.colors.onSurface)
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Button(onClick = {
                            // cancel
                            coroutineScope.launch { sheetState.hide() }
                            showBatchCategoryDialog = false
                        }) { Text("取消") }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(onClick = {
                            // apply selected category to selectedIds
                            val cat = batchSelectedCategory
                            if (cat != null) {
                                coroutineScope.launch {
                                    val toUpdate = expenses.filter { selectedIds.contains(it.id) }
                                    println("[DEBUG_MYACC] apply batch category=${'$'}cat to ids=${'$'}{toUpdate.map { it.id }}")
                                    toUpdate.forEach {
                                        expenseRepository.insertExpense(it.copy(category = cat))
                                        println("[DEBUG_MYACC] batch category updated id=${'$'}{it.id} -> ${'$'}cat")
                                    }
                                    sheetState.hide()
                                    showBatchCategoryDialog = false
                                    selectionMode = false
                                    selectedIds = emptySet()
                                }
                            }
                        }) { Text("应用") }
                    }
                }
            }
        }
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Selection action row (批量操作)
        if (selectionMode) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = {
                        selectionMode = false
                        selectedIds = emptySet()
                    }) {
                        Icon(imageVector = Icons.Filled.Close, contentDescription = "取消选择", tint = MaterialTheme.colors.onSurface)
                    }
                    Text(text = "已选择 ${selectedIds.size} 项", color = MaterialTheme.colors.onSurface)
                }

                Row {
                    IconButton(onClick = {
                        // 批量删除
                        val toDelete = expenses.filter { selectedIds.contains(it.id) }
                        if (toDelete.isNotEmpty()) {
                            println("[DEBUG_MYACC] batch delete requested ids=${'$'}{toDelete.map { it.id }}")
                            coroutineScope.launch {
                                                toDelete.forEach {
                                                    println("[DEBUG_MYACC] batch deleting id=${'$'}{it.id}")
                                                    expenseRepository.deleteExpenseById(it.id)
                                                }
                                                // reset any dismiss states for deleted items to avoid stuck UI
                                                toDelete.forEach {
                                                    try {
                                                        dismissStateMap[it.id]?.let { ds ->
                                                            ds.animateTo(DismissValue.Default)
                                                            println("[DEBUG_MYACC] reset dismissState for id=${'$'}{it.id}")
                                                        }
                                                    } catch (e: Throwable) {
                                                        println("[DEBUG_MYACC] failed reset dismissState id=${'$'}{it.id} e=${'$'}{e.localizedMessage}")
                                                    }
                                                }
                                                println("[DEBUG_MYACC] batch delete done count=${'$'}{toDelete.size}")
                                val res = scaffoldState.snackbarHostState.showSnackbar("已删除 ${toDelete.size} 项", actionLabel = "撤销", duration = SnackbarDuration.Short)
                                if (res == SnackbarResult.ActionPerformed) {
                                    println("[DEBUG_MYACC] batch undo requested ids=${'$'}{toDelete.map { it.id }}")
                                    toDelete.forEach {
                                        expenseRepository.insertExpense(it)
                                        println("[DEBUG_MYACC] batch undo inserted id=${'$'}{it.id}")
                                    }
                                }
                            }
                        }
                        selectionMode = false
                        selectedIds = emptySet()
                    }) {
                        Icon(imageVector = Icons.Filled.Delete, contentDescription = "批量删除", tint = MaterialTheme.colors.primary)
                    }

                    IconButton(onClick = {
                        // 打开批量分类对话
                        batchSelectedCategory = categories.firstOrNull()
                        showBatchCategoryDialog = true
                    }) {
                        Icon(imageVector = Icons.Filled.Edit, contentDescription = "批量分类", tint = MaterialTheme.colors.primary)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Top summary card
        var selectedWeekDay by remember { mutableStateOf<Int?>(null) }
        Card(
            shape = RoundedCornerShape(20.dp),
            backgroundColor = Color(0xFFE3F2FD),
            elevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "本周支出", style = MaterialTheme.typography.subtitle1, color = MaterialTheme.colors.onSurface)
                val weeklyTotals by expenseRepository.getWeeklyTotals().collectAsState(initial = emptyList())
                val weekTotal = weeklyTotals.sumOf { it.second }
                Text(text = "¥${String.format("%.2f", weekTotal)}", style = MaterialTheme.typography.h5, color = MaterialTheme.colors.primary)

                // 默认选中当天（今天的日期）
                LaunchedEffect(weeklyTotals) {
                    if (weeklyTotals.isNotEmpty() && selectedWeekDay == null) {
                        // 获取当前日期
                        val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
                        // 在weeklyTotals中查找当前日期，找到则选中，否则选中最后一天
                        val todayIndex = weeklyTotals.indexOfFirst { it.first == today }
                        selectedWeekDay = if (todayIndex >= 0) todayIndex else weeklyTotals.size - 1
                    }
                }

                // 柱状图表
                if (weeklyTotals.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    val maxAmount = weeklyTotals.maxOfOrNull { it.second } ?: 1.0
                    val baseHeight = 40.dp
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(baseHeight + 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        weeklyTotals.forEachIndexed { index, (_, amount) ->
                            val barHeightRatio = if (maxAmount > 0) amount / maxAmount else 0.0
                            val isSelected = selectedWeekDay == index
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(baseHeight * barHeightRatio.toFloat())
                                    .background(
                                        when {
                                            isSelected -> MaterialTheme.colors.primary
                                            selectedWeekDay != null -> MaterialTheme.colors.primary.copy(alpha = 0.1f)
                                            index == weeklyTotals.size - 1 -> MaterialTheme.colors.primary
                                            else -> MaterialTheme.colors.primary.copy(alpha = 0.3f)
                                        },
                                        shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                                    )
                                    .clickable { selectedWeekDay = if (isSelected) null else index }
                            )
                        }
                    }

                    // 显示选中天的支出
                    if (selectedWeekDay != null && selectedWeekDay!! < weeklyTotals.size) {
                        Spacer(modifier = Modifier.height(12.dp))
                        val (selectedDate, selectedAmount) = weeklyTotals[selectedWeekDay!!]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colors.primary.copy(alpha = 0.08f), shape = RoundedCornerShape(8.dp))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = selectedDate.toString(), style = MaterialTheme.typography.caption, color = MaterialTheme.colors.onSurface.copy(alpha = 0.6f))
                                Text(text = "当天支出", fontWeight = FontWeight.Medium, color = MaterialTheme.colors.onSurface)
                            }
                            Text(text = "¥${String.format("%.2f", selectedAmount)}", fontWeight = FontWeight.Bold, color = MaterialTheme.colors.primary, style = MaterialTheme.typography.h6)
                        }
                    }
                }
            }
        }

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            item {
                Text(
                    text = currentDate.toString(),
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colors.onSurface
                )
            }

            // 今日账单卡片
            item {
                val todayTotal = todayExpenses.sumOf { it.amount }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    backgroundColor = Color.White,
                    elevation = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                        .border(1.dp, Color(0xFFF0F0F0), RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "今日账单",
                            style = MaterialTheme.typography.subtitle1,
                            color = MaterialTheme.colors.onSurface
                        )
                        Text(
                            text = "¥${String.format("%.2f", todayTotal)}",
                            style = MaterialTheme.typography.h5,
                            color = MaterialTheme.colors.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (grouped.isEmpty()) {
                item {
                    EmptyStateView(
                        title = "暂无支出",
                        message = "当天没有记录任何支出",
                        modifier = Modifier.padding(vertical = 32.dp)
                    )
                }
            } else {
                grouped.forEach { (_, itemsInGroup) ->
                    items(itemsInGroup, key = { it.id }) { expense ->
                    val isSelected = selectedIds.contains(expense.id)

                    val dismissState = rememberDismissState(
                        confirmStateChange = { newValue ->
                            when (newValue) {
                                DismissValue.DismissedToEnd -> {
                                    println("[DEBUG_MYACC] swipe-to-edit requested id=${'$'}{expense.id}")
                                    onEditExpense(expense)
                                    false
                                }
                                DismissValue.DismissedToStart -> {
                                    println("[DEBUG_MYACC] swipe-to-delete requested id=${'$'}{expense.id}")
                                    showDeleteConfirm = expense
                                    false
                                }
                                else -> true
                            }
                        }
                    )
                    // keep reference so we can reset it from outside this item's scope
                    dismissStateMap[expense.id] = dismissState

                    SwipeToDismiss(
                        state = dismissState,
                        directions = setOf(DismissDirection.StartToEnd, DismissDirection.EndToStart),
                        background = {
                            Row(modifier = Modifier.fillMaxSize().padding(vertical = 6.dp)) {
                                Box(modifier = Modifier.weight(1f).fillMaxHeight().background(Color.Transparent), contentAlignment = Alignment.CenterStart) {
                                    Icon(imageVector = Icons.Filled.Edit, contentDescription = "编辑", tint = Color.White, modifier = Modifier.padding(start = 16.dp))
                                }
                                Box(modifier = Modifier.weight(1f).fillMaxHeight().background(Color.Transparent), contentAlignment = Alignment.CenterEnd) {
                                    Icon(imageVector = Icons.Filled.Delete, contentDescription = "删除", tint = Color.White, modifier = Modifier.padding(end = 16.dp))
                                }
                            }
                        },
                        dismissContent = {
                            Card(
                                shape = RoundedCornerShape(10.dp),
                                backgroundColor = Color.Transparent,
                                elevation = 0.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                                    .border(1.dp, MaterialTheme.colors.primary.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .padding(12.dp)
                                        .combinedClickable(onClick = {
                                            if (selectionMode) {
                                                selectedIds = if (isSelected) selectedIds - expense.id else selectedIds + expense.id
                                            } else {
                                                // 普通点击打开编辑
                                                // 使用外部回调编辑
                                                onEditExpense(expense)
                                            }
                                        }, onLongClick = {
                                            // 进入选择模式并选择当前项
                                            selectionMode = true
                                            selectedIds = selectedIds + expense.id
                                        }),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (selectionMode) {
                                        Checkbox(checked = isSelected, onCheckedChange = { checked ->
                                            selectedIds = if (checked) selectedIds + expense.id else selectedIds - expense.id
                                        })
                                        Spacer(modifier = Modifier.width(8.dp))
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .background(MaterialTheme.colors.primary.copy(alpha = 0.12f), shape = androidx.compose.foundation.shape.CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = getCategoryIcon(expense.category),
                                            contentDescription = expense.category,
                                            modifier = Modifier.size(28.dp),
                                            tint = MaterialTheme.colors.primary
                                        )
                                    }

                                    Spacer(modifier = Modifier.weight(1f))

                                    Column(
                                        horizontalAlignment = Alignment.End,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text(text = "¥${String.format("%.2f", expense.amount)}", fontWeight = FontWeight.Bold, color = MaterialTheme.colors.onSurface)
                                        Text(text = formatTimeOnly(expense.timestamp), style = MaterialTheme.typography.caption, color = MaterialTheme.colors.onSurface.copy(alpha = 0.6f))
                                    }
                                }
                            }
                        }
                    )
                }
            }
            }
        }
    }

    // Delete confirmation dialog
    if (showDeleteConfirm != null) {
        AlertDialog(
            title = { Text("删除支出") },
            text = { Text("确定要删除这条记录吗?") },
            dismissButton = {
                Button(onClick = { showDeleteConfirm = null }) {
                    Text("取消")
                }
            },
            confirmButton = {
                Button(onClick = {
                    val toDelete = showDeleteConfirm!!
                    coroutineScope.launch {
                        println("[DEBUG_MYACC] confirm delete requested id=${'$'}{toDelete.id}")
                        expenseRepository.deleteExpenseById(toDelete.id)
                        try {
                            dismissStateMap[toDelete.id]?.let { ds ->
                                ds.animateTo(DismissValue.Default)
                                println("[DEBUG_MYACC] reset dismissState for id=${'$'}{toDelete.id}")
                            }
                        } catch (e: Throwable) {
                            println("[DEBUG_MYACC] failed reset dismissState id=${'$'}{toDelete.id} e=${'$'}{e.localizedMessage}")
                        }
                        println("[DEBUG_MYACC] confirm delete done id=${'$'}{toDelete.id}")
                        val res = scaffoldState.snackbarHostState.showSnackbar("已删除：${'$'}{toDelete.source}", actionLabel = "撤销", duration = SnackbarDuration.Short)
                        if (res == SnackbarResult.ActionPerformed) {
                            println("[DEBUG_MYACC] undo requested for id=${'$'}{toDelete.id}")
                            expenseRepository.insertExpense(toDelete)
                            println("[DEBUG_MYACC] undo inserted id=${'$'}{toDelete.id}")
                        }
                    }
                    showDeleteConfirm = null
                }) {
                    Text("删除")
                }
            },
            onDismissRequest = { showDeleteConfirm = null }
        )
    }
    }
}

@Composable
fun ExpenseCard(
    expense: Expense,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        backgroundColor = Color.Transparent,
        elevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .border(1.dp, MaterialTheme.colors.primary.copy(alpha = 0.2f), MaterialTheme.shapes.medium)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = expense.source,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colors.onSurface
                )
                Text(
                    text = expense.category,
                    fontSize = 11.sp,
                    color = MaterialTheme.colors.onSurface.copy(alpha = 0.7f),
                    modifier = Modifier.padding(top = 4.dp)
                )
                if (expense.note.isNotEmpty()) {
                    Text(
                        text = expense.note,
                        fontSize = 11.sp,
                        color = MaterialTheme.colors.onSurface.copy(alpha = 0.7f),
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "¥${String.format("%.2f", expense.amount)}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colors.onSurface
                )
                Text(
                    text = formatTimestamp(expense.timestamp),
                    fontSize = 11.sp,
                    color = MaterialTheme.colors.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = "编辑",
                    modifier = Modifier
                        .size(24.dp)
                        .clickable { onEdit() },
                    tint = MaterialTheme.colors.primary
                )
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "删除",
                    modifier = Modifier
                        .size(24.dp)
                        .clickable { onDelete() },
                    tint = MaterialTheme.colors.error
                )
            }
        }
    }
}

@Composable
fun EditExpenseDialog(
    expense: Expense,
    onDismiss: () -> Unit,
    onSave: (Expense) -> Unit
) {
    var amountText by remember { mutableStateOf(String.format("%.2f", expense.amount)) }
    var selectedCategory by remember { mutableStateOf(expense.category) }
    var selectedSource by remember { mutableStateOf(expense.source) }
    var noteText by remember { mutableStateOf(expense.note) }
    var showDatePicker by remember { mutableStateOf(false) }

    // 获取当前日期或expense的日期
    val dateFormatter = remember { SimpleDateFormat("yyyy年MM月dd日", Locale.getDefault()) }
    val currentDate = remember { java.util.Date(expense.timestamp) }
    var selectedDate by remember { mutableStateOf(currentDate) }

    val categories = listOf("餐饮", "交通", "购物", "娱乐", "其他")
    val sources = listOf("Manual", "Alipay", "WeChat")

    AlertDialog(
        title = {
            Text(
                "添加支出",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF004D5B)
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 金额输入
                Column {
                    Text(
                        "金额",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray
                    )
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        leadingIcon = { Text("¥", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
                        placeholder = { Text("0.00") },
                        shape = RoundedCornerShape(8.dp)
                    )
                }

                // 分类选择
                Column {
                    Text(
                        "分类",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.chunked(2).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                rowItems.forEach { category ->
                                    Button(
                                        onClick = { selectedCategory = category },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp),
                                        colors = androidx.compose.material.ButtonDefaults.buttonColors(
                                            backgroundColor = if (selectedCategory == category)
                                                Color(0xFF004D5B)
                                            else
                                                Color(0xFFF5F5F5)
                                        ),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            category,
                                            fontSize = 12.sp,
                                            color = if (selectedCategory == category)
                                                Color.White
                                            else
                                                Color.Gray
                                        )
                                    }
                                }
                                if (rowItems.size == 1) {
                                    Box(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                // 支付源选择
                Column {
                    Text(
                        "支付方式",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray
                    )
                    sources.forEach { source ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                                .background(
                                    color = if (selectedSource == source)
                                        Color(0xFF004D5B).copy(alpha = 0.1f)
                                    else
                                        Color(0xFFF5F5F5),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { selectedSource = source }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RadioButton(
                                selected = selectedSource == source,
                                onClick = { selectedSource = source }
                            )
                            Text(
                                source,
                                fontSize = 13.sp,
                                color = Color.Black
                            )
                        }
                    }
                }

                // 日期选择
                Column {
                    Text(
                        "日期",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                            .background(
                                color = Color(0xFFF5F5F5),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { showDatePicker = true }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            dateFormatter.format(selectedDate),
                            fontSize = 14.sp,
                            color = Color.Black,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "编辑",
                            fontSize = 12.sp,
                            color = Color(0xFF004D5B),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // 备注
                Column {
                    Text(
                        "备注",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray
                    )
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        placeholder = { Text("输入备注信息...") },
                        shape = RoundedCornerShape(8.dp),
                        maxLines = 3
                    )
                }
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("取消", color = Color.Gray)
            }
        },
        confirmButton = {
            Button(onClick = {
                val amount = amountText.toDoubleOrNull() ?: expense.amount
                onSave(expense.copy(
                    amount = amount,
                    category = selectedCategory,
                    source = selectedSource,
                    note = noteText,
                    timestamp = selectedDate.time
                ))
            }) {
                Text("保存")
            }
        },
        onDismissRequest = onDismiss
    )

    // 日期选择对话框
    if (showDatePicker) {
        DatePickerDialog(
            currentDate = selectedDate,
            onDismiss = { showDatePicker = false },
            onDateSelected = { newDate ->
                selectedDate = newDate
                showDatePicker = false
            }
        )
    }
}

@Composable
fun DatePickerDialog(
    currentDate: java.util.Date,
    onDismiss: () -> Unit,
    onDateSelected: (java.util.Date) -> Unit
) {
    val calendar = remember { java.util.Calendar.getInstance().apply { time = currentDate } }
    var year by remember { mutableStateOf(calendar.get(java.util.Calendar.YEAR)) }
    var month by remember { mutableStateOf(calendar.get(java.util.Calendar.MONTH)) }
    var day by remember { mutableStateOf(calendar.get(java.util.Calendar.DAY_OF_MONTH)) }

    fun getDaysInMonth(y: Int, m: Int): Int {
        return when (m) {
            0, 2, 4, 6, 7, 9, 11 -> 31
            3, 5, 8, 10 -> 30
            1 -> if ((y % 4 == 0 && y % 100 != 0) || (y % 400 == 0)) 29 else 28
            else -> 31
        }
    }

    AlertDialog(
        title = {
            Text(
                "选择日期",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF004D5B)
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(8.dp)
            ) {
                // 年份选择
                DatePickerRow(
                    label = "年份",
                    value = year,
                    onMinus = { if (year > 1900) year-- },
                    onPlus = { if (year < 2100) year++ }
                )

                // 月份选择
                DatePickerRow(
                    label = "月份",
                    value = month + 1,
                    onMinus = {
                        if (month > 0) {
                            month--
                        } else {
                            month = 11
                            if (year > 1900) year--
                        }
                    },
                    onPlus = {
                        if (month < 11) {
                            month++
                        } else {
                            month = 0
                            if (year < 2100) year++
                        }
                    }
                )

                // 日期选择
                DatePickerRow(
                    label = "日期",
                    value = day,
                    onMinus = {
                        if (day > 1) {
                            day--
                        } else {
                            val prevMonth = if (month > 0) month - 1 else 11
                            val prevYear = if (month > 0) year else year - 1
                            day = getDaysInMonth(prevYear, prevMonth)
                            month = prevMonth
                            if (month == 11) year = prevYear
                        }
                    },
                    onPlus = {
                        val daysInCurrentMonth = getDaysInMonth(year, month)
                        if (day < daysInCurrentMonth) {
                            day++
                        } else {
                            day = 1
                            if (month < 11) {
                                month++
                            } else {
                                month = 0
                                if (year < 2100) year++
                            }
                        }
                    }
                )
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("取消")
            }
        },
        confirmButton = {
            Button(onClick = {
                val newCalendar = java.util.Calendar.getInstance().apply {
                    set(year, month, day)
                }
                onDateSelected(newCalendar.time)
            }) {
                Text("确定")
            }
        },
        onDismissRequest = onDismiss
    )
}

@Composable
fun DatePickerRow(
    label: String,
    value: Int,
    onMinus: () -> Unit,
    onPlus: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF5F5F5), RoundedCornerShape(8.dp))
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        Text(
            label,
            modifier = Modifier.width(40.dp),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Gray
        )

        Button(
            onClick = onMinus,
            modifier = Modifier
                .size(36.dp),
            colors = androidx.compose.material.ButtonDefaults.buttonColors(
                backgroundColor = Color(0xFF004D5B)
            ),
            shape = RoundedCornerShape(6.dp),
            contentPadding = PaddingValues(0.dp)
        ) {
            Text("−", fontSize = 16.sp, color = Color.White, fontWeight = FontWeight.Bold)
        }

        Text(
            value.toString().padStart(2, '0'),
            modifier = Modifier.width(50.dp),
            textAlign = TextAlign.Center,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF004D5B)
        )

        Button(
            onClick = onPlus,
            modifier = Modifier
                .size(36.dp),
            colors = androidx.compose.material.ButtonDefaults.buttonColors(
                backgroundColor = Color(0xFF004D5B)
            ),
            shape = RoundedCornerShape(6.dp),
            contentPadding = PaddingValues(0.dp)
        ) {
            Text("+", fontSize = 16.sp, color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun StatisticsScreen(expenseRepository: ExpenseRepository, onShowDetails: (String) -> Unit) {
    var selectedTimeFilter by remember { mutableStateOf("week") }
    val allExpenses by expenseRepository.getAllExpenses().collectAsState(initial = emptyList())
    val weeklyTotals by expenseRepository.getWeeklyTotals().collectAsState(initial = emptyList())
    val monthlyTotals by expenseRepository.getMonthlyTotals().collectAsState(initial = emptyList())
    val yearlyTotals by expenseRepository.getYearlyTotals().collectAsState(initial = emptyList())
    val previousWeekTotal by expenseRepository.getPreviousWeekTotal().collectAsState(initial = 0.0)

    val filteredExpenses = remember(allExpenses, selectedTimeFilter) {
        val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
        when (selectedTimeFilter) {
            "week" -> {
                val startOfWeek = today.minus(today.dayOfWeek.ordinal, DateTimeUnit.DAY)
                allExpenses.filter {
                    val expenseDate = Instant.fromEpochMilliseconds(it.timestamp).toLocalDateTime(TimeZone.currentSystemDefault()).date
                    expenseDate >= startOfWeek && expenseDate <= today
                }
            }
            "month" -> {
                allExpenses.filter {
                    val expenseDate = Instant.fromEpochMilliseconds(it.timestamp).toLocalDateTime(TimeZone.currentSystemDefault()).date
                    expenseDate.month == today.month && expenseDate.year == today.year
                }
            }
            "year" -> {
                allExpenses.filter {
                    val expenseDate = Instant.fromEpochMilliseconds(it.timestamp).toLocalDateTime(TimeZone.currentSystemDefault()).date
                    expenseDate.year == today.year
                }
            }
            else -> allExpenses
        }
    }

    val totalForPeriod = remember(filteredExpenses) { filteredExpenses.sumOf { it.amount } }
    val categoryTotalsForPeriod = remember(filteredExpenses) {
        filteredExpenses
            .groupBy { it.category }
            .map { (category, expenses) -> category to expenses.sumOf { it.amount } }
            .sortedByDescending { it.second }
            .take(3)
    }

    // 计算周支出对比
    val thisWeekTotal = remember(weeklyTotals) { weeklyTotals.sumOf { it.second } }
    val weekComparisonPercentage = remember(thisWeekTotal, previousWeekTotal) {
        if (previousWeekTotal > 0.0) {
            ((thisWeekTotal / previousWeekTotal * 100.0) - 100).toInt()
        } else {
            0
        }
    }

    // 计算月支出对比
    val monthComparisonPercentage = remember(filteredExpenses, allExpenses, selectedTimeFilter) {
        if (selectedTimeFilter == "month") {
            val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
            val thisMonthTotal = filteredExpenses.sumOf { it.amount }

            // 获取前一个月的支出
            val firstDayOfThisMonth = LocalDate(today.year, today.month, 1)
            val lastDayOfPreviousMonth = firstDayOfThisMonth.minus(1, DateTimeUnit.DAY)
            val firstDayOfPreviousMonth = LocalDate(lastDayOfPreviousMonth.year, lastDayOfPreviousMonth.month, 1)

            val previousMonthTotal = allExpenses.filter {
                val expenseDate = Instant.fromEpochMilliseconds(it.timestamp).toLocalDateTime(TimeZone.currentSystemDefault()).date
                expenseDate >= firstDayOfPreviousMonth && expenseDate <= lastDayOfPreviousMonth
            }.sumOf { it.amount }

            if (previousMonthTotal > 0.0) {
                ((thisMonthTotal / previousMonthTotal * 100.0) - 100).toInt()
            } else {
                0
            }
        } else {
            0
        }
    }

    // 计算年支出对比（与去年同期对比）
    val yearComparisonPercentage = remember(filteredExpenses, allExpenses, selectedTimeFilter) {
        if (selectedTimeFilter == "year") {
            val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
            val currentYear = today.year
            val thisYearTotal = filteredExpenses.sumOf { it.amount }

            // 获取去年的支出
            val previousYearTotal = allExpenses.filter {
                val expenseDate = Instant.fromEpochMilliseconds(it.timestamp).toLocalDateTime(TimeZone.currentSystemDefault()).date
                expenseDate.year == currentYear - 1
            }.sumOf { it.amount }

            if (previousYearTotal > 0.0) {
                ((thisYearTotal / previousYearTotal * 100.0) - 100).toInt()
            } else {
                // 如果去年没有数据，显示增长100%
                100
            }
        } else {
            0
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // 顶部标题和过滤器
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(16.dp)
        ) {
            Text(
                text = "统计分析",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // 分段控制 - 现代化按钮组
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF5F5F5), shape = RoundedCornerShape(24.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("week" to "本周", "month" to "本月", "year" to "本年").forEach { (value, label) ->
                    Button(
                        onClick = { selectedTimeFilter = value },
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        colors = androidx.compose.material.ButtonDefaults.buttonColors(
                            backgroundColor = if (selectedTimeFilter == value) Color.White else Color(0xFFF5F5F5),
                            contentColor = if (selectedTimeFilter == value) Color(0xFF004D5B) else Color(0xFF666666)
                        ),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // 主容器 - 上下布局
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            // 分类饼图和支出趋势
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 分类环形图 - 简洁设计
                    if (categoryTotalsForPeriod.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White, shape = RoundedCornerShape(16.dp))
                                .padding(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // 环形图区域 - 简化设计
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(280.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    // PieChart环形图
                                    val pieChartData = PieChartData(
                                        slices = categoryTotalsForPeriod.mapIndexed { index, (_, amount) ->
                                            PieChartData.Slice(
                                                label = "",
                                                value = amount.toFloat(),
                                                color = chartColors[index % chartColors.size]
                                            )
                                        },
                                        plotType = PlotType.Pie
                                    )

                                    PieChart(
                                        modifier = Modifier.size(200.dp),
                                        pieChartData = pieChartData,
                                        pieChartConfig = PieChartConfig(
                                            backgroundColor = Color.Transparent,
                                            isAnimationEnable = true,
                                            strokeWidth = 40f,
                                            isSumVisible = false
                                        )
                                    )

                                    // 中心显示 - 内圆
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .background(Color.White, shape = CircleShape)
                                            .size(120.dp),
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = when (selectedTimeFilter) {
                                                "week" -> "本周总支出"
                                                "month" -> "本月总支出"
                                                "year" -> "本年总支出"
                                                else -> "总支出"
                                            },
                                            fontSize = 11.sp,
                                            color = Color(0xFF999999),
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = "¥${String.format("%.2f", totalForPeriod)}",
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFF1a1a1a),
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
                                    }
                                }

                                // 分类详情 - 下方图例
                                Spacer(modifier = Modifier.height(12.dp))
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp)
                                ) {
                                    for (i in categoryTotalsForPeriod.indices step 2) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(bottom = 10.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            // 第一列
                                            if (i < categoryTotalsForPeriod.size) {
                                                val (category, amount) = categoryTotalsForPeriod[i]
                                                val pct = if (totalForPeriod > 0.0) amount / totalForPeriod * 100.0 else 0.0

                                                Row(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .background(
                                                            color = Color(0xFFFAFAFA),
                                                            shape = RoundedCornerShape(8.dp)
                                                        )
                                                        .padding(10.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.Start
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(8.dp)
                                                            .background(
                                                                color = chartColors[i % chartColors.size],
                                                                shape = CircleShape
                                                            )
                                                    )
                                                    Column(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .padding(start = 8.dp)
                                                    ) {
                                                        Text(
                                                            text = category,
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = Color(0xFF333333)
                                                        )
                                                        Text(
                                                            text = "¥${String.format("%.2f", amount)}",
                                                            fontSize = 11.sp,
                                                            color = chartColors[i % chartColors.size],
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                            }

                                            // 第二列
                                            if (i + 1 < categoryTotalsForPeriod.size) {
                                                val (category, amount) = categoryTotalsForPeriod[i + 1]
                                                val pct = if (totalForPeriod > 0.0) amount / totalForPeriod * 100.0 else 0.0

                                                Row(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .background(
                                                            color = Color(0xFFFAFAFA),
                                                            shape = RoundedCornerShape(8.dp)
                                                        )
                                                        .padding(10.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.Start
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(8.dp)
                                                            .background(
                                                                color = chartColors[(i + 1) % chartColors.size],
                                                                shape = CircleShape
                                                            )
                                                    )
                                                    Column(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .padding(start = 8.dp)
                                                    ) {
                                                        Text(
                                                            text = category,
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = Color(0xFF333333)
                                                        )
                                                        Text(
                                                            text = "¥${String.format("%.2f", amount)}",
                                                            fontSize = 11.sp,
                                                            color = chartColors[(i + 1) % chartColors.size],
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                            } else {
                                                Box(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .background(Color.White, shape = RoundedCornerShape(12.dp))
                                .border(1.dp, Color(0xFFE0E0E0), shape = RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "暂无数据",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    // 支出趋势
                    val hasData = when (selectedTimeFilter) {
                        "month" -> monthlyTotals.isNotEmpty()
                        "year" -> yearlyTotals.isNotEmpty()
                        else -> weeklyTotals.isNotEmpty()
                    }
                    if (hasData) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White, shape = RoundedCornerShape(12.dp))
                                .border(1.dp, Color(0xFFE0E0E0), shape = RoundedCornerShape(12.dp))
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column {
                                    Text(
                                        text = "支出趋势",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black
                                    )
                                    Text(
                                        text = when (selectedTimeFilter) {
                                            "month" -> "最近6个月支出"
                                            "year" -> "全年每月支出"
                                            else -> "本周每日支出"
                                        },
                                        fontSize = 11.sp,
                                        color = Color.Gray,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                                // 显示百分比
                                Column(
                                    horizontalAlignment = Alignment.End
                                ) {
                                    val comparisonValue = when (selectedTimeFilter) {
                                        "month" -> monthComparisonPercentage
                                        "year" -> yearComparisonPercentage
                                        else -> weekComparisonPercentage
                                    }
                                    Text(
                                        text = if (comparisonValue > 0) "+${comparisonValue}%" else "${comparisonValue}%",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (comparisonValue > 0) Color(0xFFD84D42) else Color(0xFF004D5B)
                                    )
                                    Text(
                                        text = when (selectedTimeFilter) {
                                            "month" -> "与上月相比"
                                            "year" -> "与去年相比"
                                            else -> "与上周相比"
                                        },
                                        fontSize = 10.sp,
                                        color = Color.Gray,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                            }

                            // 柱状图 - 根据时间段显示不同的数据
                            if (selectedTimeFilter == "year") {
                                // 年度支出柱状图（12个月）
                                val maxAmount = yearlyTotals.maxOfOrNull { it.second }?.takeIf { it > 0.0 } ?: 1.0

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(160.dp)
                                        .padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    yearlyTotals.forEach { (monthLabel, amount) ->
                                        val barHeightRatio = if (maxAmount > 0) (amount / maxAmount).toFloat() else 0f
                                        val baseHeight = 120

                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(baseHeight.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Bottom
                                        ) {
                                            // 柱子上方显示金额
                                            if (amount > 0.0) {
                                                Text(
                                                    text = String.format("%.0f", amount),
                                                    fontSize = 6.sp,
                                                    color = Color.Gray,
                                                    modifier = Modifier.padding(bottom = 2.dp)
                                                )
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .fillMaxHeight(barHeightRatio)
                                                    .background(
                                                        Color(0xFF004D5B),
                                                        shape = RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp)
                                                    )
                                            )
                                        }
                                    }
                                }

                                // 月份标签
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    yearlyTotals.forEach { (monthLabel, _) ->
                                        Box(
                                            modifier = Modifier.weight(1f),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = monthLabel,
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Normal,
                                                color = Color.Gray
                                            )
                                        }
                                    }
                                }
                            } else if (selectedTimeFilter == "month") {
                                // 月度支出柱状图
                                val maxAmount = monthlyTotals.maxOfOrNull { it.second }?.takeIf { it > 0.0 } ?: 1.0

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(160.dp)
                                        .padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    monthlyTotals.forEach { (monthLabel, amount) ->
                                        val barHeightRatio = if (maxAmount > 0) (amount / maxAmount).toFloat() else 0f
                                        val baseHeight = 120

                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(baseHeight.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Bottom
                                        ) {
                                            // 柱子上方显示金额
                                            if (amount > 0.0) {
                                                Text(
                                                    text = String.format("%.0f", amount),
                                                    fontSize = 7.sp,
                                                    color = Color.Gray,
                                                    modifier = Modifier.padding(bottom = 4.dp)
                                                )
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .fillMaxHeight(barHeightRatio)
                                                    .background(
                                                        Color(0xFF004D5B),
                                                        shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                                                    )
                                            )
                                        }
                                    }
                                }

                                // 月份标签
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    monthlyTotals.forEach { (monthLabel, _) ->
                                        Box(
                                            modifier = Modifier.weight(1f),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = monthLabel.substring(5),  // 只显示 MM
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Normal,
                                                color = Color.Gray
                                            )
                                        }
                                    }
                                }
                            } else {
                                // 周支出柱状图
                                val maxAmount = weeklyTotals.maxOfOrNull { it.second }?.takeIf { it > 0.0 } ?: 1.0
                                val dayLabels = listOf("一", "二", "三", "四", "五", "六", "日")

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(160.dp)
                                        .padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    weeklyTotals.forEachIndexed { index, (_, amount) ->
                                        val barHeightRatio = if (maxAmount > 0) (amount / maxAmount).toFloat() else 0f
                                        val baseHeight = 120

                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(baseHeight.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Bottom
                                        ) {
                                            // 柱子上方显示金额
                                            if (amount > 0.0) {
                                                Text(
                                                    text = String.format("%.0f", amount),
                                                    fontSize = 8.sp,
                                                    color = Color.Gray,
                                                    modifier = Modifier.padding(bottom = 4.dp)
                                                )
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .fillMaxHeight(barHeightRatio)
                                                    .background(
                                                        Color(0xFF004D5B),
                                                        shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                                                    )
                                            )
                                        }
                                    }
                                }

                                // 日期标签
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    dayLabels.forEachIndexed { index, label ->
                                        Box(
                                            modifier = Modifier.weight(1f),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = label,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Normal,
                                                color = Color.Gray
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .weight(0.55f)
                                .height(280.dp)
                                .background(Color.White, shape = RoundedCornerShape(12.dp))
                                .border(1.dp, Color(0xFFE0E0E0), shape = RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "暂无数据",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }

            // 分类详情列表
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }

            item {
                if (categoryTotalsForPeriod.isNotEmpty()) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "主要分类",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        categoryTotalsForPeriod.forEachIndexed { index, (category, amount) ->
                            val pct = if (totalForPeriod > 0.0) (amount / totalForPeriod * 100) else 0.0

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                                    .clickable { onShowDetails(category) },
                                shape = RoundedCornerShape(12.dp),
                                backgroundColor = Color.White,
                                elevation = 0.dp
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .background(
                                                    chartColors[index % chartColors.size].copy(alpha = 0.15f),
                                                    shape = RoundedCornerShape(8.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = when (category.lowercase()) {
                                                    "餐饮" -> "🍽️"
                                                    "交通" -> "🚗"
                                                    "娱乐" -> "🎮"
                                                    "购物" -> "🛍️"
                                                    "其他" -> "📦"
                                                    else -> "💰"
                                                },
                                                fontSize = 20.sp
                                            )
                                        }
                                        Column(
                                            modifier = Modifier
                                                .padding(start = 12.dp)
                                                .weight(1f)
                                        ) {
                                            Text(
                                                text = category,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color.Black
                                            )
                                            Text(
                                                text = "${String.format("%.0f", pct)}% of total",
                                                fontSize = 11.sp,
                                                color = Color.Gray
                                            )
                                        }
                                    }
                                    Text(
                                        text = "¥${String.format("%.0f", amount)}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// 空状态组件
@Composable
fun EmptyStateView(
    title: String,
    message: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 占位图标
        Box(
            modifier = Modifier
                .size(80.dp)
                .background(Color(0xFFF5F5F5), shape = RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "📊",
                fontSize = 40.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.Black,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = message,
            fontSize = 13.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun CalendarScreen(
    expenseRepository: ExpenseRepository,
    scaffoldState: androidx.compose.material.ScaffoldState,
    onEditExpense: (Expense) -> Unit
) {
    var currentMonth by remember { mutableStateOf<LocalDate?>(null) }
    val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date

    LaunchedEffect(Unit) {
        if (currentMonth == null) {
            currentMonth = today
        }
    }

    var selectedDate by remember { mutableStateOf(today) }
    var showDeleteConfirm by remember { mutableStateOf<Expense?>(null) }
    val coroutineScope = rememberCoroutineScope()
    val dismissStateMap = remember { mutableMapOf<String, DismissState>() }

    val expenses by expenseRepository.getAllExpenses().collectAsState(initial = emptyList())

    // 构建当月日历数据
    fun getDaysInCalendar(date: LocalDate): List<LocalDate?> {
        val firstDayOfMonth = LocalDate(date.year, date.monthNumber, 1)
        // dayOfWeek 返回 DayOfWeek，value 返回 1-7（Monday-Sunday）
        val firstDayOfWeek = firstDayOfMonth.dayOfWeek.value

        // 获取该月最后一天的日期
        val nextMonth = firstDayOfMonth.plus(DatePeriod(months = 1))
        val lastDayOfMonth = nextMonth.minus(DatePeriod(days = 1)).dayOfMonth

        val result = mutableListOf<LocalDate?>()
        // 填充前置空白天
        repeat(firstDayOfWeek - 1) {
            result.add(null)
        }
        // 填充该月所有天
        for (day in 1..lastDayOfMonth) {
            result.add(LocalDate(firstDayOfMonth.year, firstDayOfMonth.monthNumber, day))
        }
        return result
    }

    fun getExpensesForDate(date: LocalDate): List<Expense> {
        return expenses.filter { exp ->
            val expDate = Instant.fromEpochMilliseconds(exp.timestamp).toLocalDateTime(TimeZone.currentSystemDefault()).date
            expDate == date
        }.sortedByDescending { it.timestamp }
    }

    fun getTotalForDate(date: LocalDate): Double {
        return getExpensesForDate(date).sumOf { it.amount }
    }

    val monthDisplay = currentMonth ?: today

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colors.background)) {
        // 月份导航
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                currentMonth = monthDisplay.minus(DatePeriod(months = 1))
            }) {
                Icon(imageVector = Icons.Filled.ChevronLeft, contentDescription = "上一月")
            }

            Text(
                text = "${monthDisplay.year}年${monthDisplay.monthNumber}月",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colors.onSurface
            )

            IconButton(onClick = {
                currentMonth = monthDisplay.plus(DatePeriod(months = 1))
            }) {
                Icon(imageVector = Icons.Filled.ChevronRight, contentDescription = "下一月")
            }
        }

        // 日历网格
        LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            // 周次头
            item {
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                    listOf("一", "二", "三", "四", "五", "六", "日").forEach { day ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = day,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colors.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }

            // 日期网格
            val calendarDays = getDaysInCalendar(monthDisplay)
            val weeks = calendarDays.chunked(7)

            items(weeks.size) { weekIndex ->
                val week = weeks[weekIndex]
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                    repeat(7) { dayIndex ->
                        val date = if (dayIndex < week.size) week[dayIndex] else null
                        if (date != null) {
                            val isSelected = date == selectedDate
                            val dayTotal = getTotalForDate(date)
                            val isToday = date == today

                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(0.75f)
                                    .padding(2.dp)
                                    .clickable { selectedDate = date }
                                    .border(
                                        1.dp,
                                        when {
                                            isSelected -> MaterialTheme.colors.primary
                                            isToday -> MaterialTheme.colors.primary.copy(alpha = 0.3f)
                                            else -> MaterialTheme.colors.primary.copy(alpha = 0.1f)
                                        },
                                        RoundedCornerShape(8.dp)
                                    ),
                                backgroundColor = when {
                                    isSelected -> MaterialTheme.colors.primary.copy(alpha = 0.12f)
                                    isToday -> MaterialTheme.colors.primary.copy(alpha = 0.06f)
                                    else -> Color.Transparent
                                },
                                shape = RoundedCornerShape(8.dp),
                                elevation = 0.dp
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = date.dayOfMonth.toString(),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colors.onSurface
                                    )
                                    // 对于今天及之前的日期，显示金额或0.0
                                    if (date <= today) {
                                        val displayText = if (dayTotal > 9999.99) {
                                            "¥${dayTotal.toLong()}"
                                        } else {
                                            "¥${String.format("%.2f", dayTotal)}"
                                        }
                                        Text(
                                            text = displayText,
                                            fontSize = 8.sp,
                                            color = MaterialTheme.colors.primary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Clip
                                        )
                                    }
                                }
                            }
                        } else {
                            Box(modifier = Modifier.weight(1f).aspectRatio(1f))
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }

            // 选中日期的支出列表
            item {
                Text(
                    text = "${selectedDate.year}-${selectedDate.monthNumber}-${selectedDate.dayOfMonth}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colors.onSurface,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            val selectedDayExpenses = getExpensesForDate(selectedDate)
            val selectedDayTotal = selectedDayExpenses.sumOf { it.amount }

            // 对于历史日期及今天，始终显示当天支出卡片
            if (selectedDate <= today) {
                item {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        backgroundColor = Color.Transparent,
                        elevation = 0.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .border(1.dp, MaterialTheme.colors.primary.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "当天支出", style = MaterialTheme.typography.subtitle1, color = MaterialTheme.colors.onSurface)
                                Text(text = "¥${String.format("%.2f", selectedDayTotal)}", style = MaterialTheme.typography.h5, color = MaterialTheme.colors.primary)
                            }
                        }
                    }
                }

                items(selectedDayExpenses, key = { it.id }) { expense ->
                    val dismissState = rememberDismissState(
                        confirmStateChange = { newValue ->
                            when (newValue) {
                                DismissValue.DismissedToEnd -> {
                                    onEditExpense(expense)
                                    false
                                }
                                DismissValue.DismissedToStart -> {
                                    showDeleteConfirm = expense
                                    false
                                }
                                else -> true
                            }
                        }
                    )
                    dismissStateMap[expense.id] = dismissState

                    SwipeToDismiss(
                        state = dismissState,
                        directions = setOf(DismissDirection.StartToEnd, DismissDirection.EndToStart),
                        background = {
                            Row(modifier = Modifier.fillMaxSize().padding(vertical = 6.dp)) {
                                Box(modifier = Modifier.weight(1f).fillMaxHeight().background(Color.Transparent), contentAlignment = Alignment.CenterStart) {
                                    Icon(imageVector = Icons.Filled.Edit, contentDescription = "编辑", tint = Color.White, modifier = Modifier.padding(start = 16.dp))
                                }
                                Box(modifier = Modifier.weight(1f).fillMaxHeight().background(Color.Transparent), contentAlignment = Alignment.CenterEnd) {
                                    Icon(imageVector = Icons.Filled.Delete, contentDescription = "删除", tint = Color.White, modifier = Modifier.padding(end = 16.dp))
                                }
                            }
                        },
                        dismissContent = {
                            Card(
                                shape = RoundedCornerShape(10.dp),
                                backgroundColor = Color.Transparent,
                                elevation = 0.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                                    .border(1.dp, MaterialTheme.colors.primary.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .padding(12.dp)
                                        .clickable { onEditExpense(expense) },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .background(MaterialTheme.colors.primary.copy(alpha = 0.12f), shape = androidx.compose.foundation.shape.CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = getCategoryIcon(expense.category),
                                            contentDescription = expense.category,
                                            modifier = Modifier.size(28.dp),
                                            tint = MaterialTheme.colors.primary
                                        )
                                    }

                                    Spacer(modifier = Modifier.weight(1f))

                                    Column(
                                        horizontalAlignment = Alignment.End,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text(text = "¥${String.format("%.2f", expense.amount)}", fontWeight = FontWeight.Bold, color = MaterialTheme.colors.onSurface)
                                        Text(text = formatTimeOnly(expense.timestamp), style = MaterialTheme.typography.caption, color = MaterialTheme.colors.onSurface.copy(alpha = 0.6f))
                                    }
                                }
                            }
                        }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(32.dp))
                }
            } else {
                // 对于未来的日期，显示提示
                item {
                    EmptyStateView(
                        title = "未来日期",
                        message = "该日期还未到来",
                        modifier = Modifier.padding(vertical = 32.dp)
                    )
                }
            }
        }
    }

    // Delete confirmation dialog
    if (showDeleteConfirm != null) {
        AlertDialog(
            title = { Text("删除支出") },
            text = { Text("确定要删除这条记录吗?") },
            dismissButton = {
                Button(onClick = { showDeleteConfirm = null }) {
                    Text("取消")
                }
            },
            confirmButton = {
                Button(onClick = {
                    val toDelete = showDeleteConfirm!!
                    coroutineScope.launch {
                        expenseRepository.deleteExpenseById(toDelete.id)
                        try {
                            dismissStateMap[toDelete.id]?.let { ds ->
                                ds.animateTo(DismissValue.Default)
                            }
                        } catch (e: Throwable) {
                            println("[DEBUG_MYACC] failed reset dismissState id=${'$'}{toDelete.id} e=${'$'}{e.localizedMessage}")
                        }
                        val res = scaffoldState.snackbarHostState.showSnackbar("已删除：${'$'}{toDelete.source}", actionLabel = "撤销", duration = SnackbarDuration.Short)
                        if (res == SnackbarResult.ActionPerformed) {
                            expenseRepository.insertExpense(toDelete)
                        }
                    }
                    showDeleteConfirm = null
                }) {
                    Text("删除")
                }
            },
            onDismissRequest = { showDeleteConfirm = null }
        )
    }
}

@Composable
fun SettingsScreen(
    userProfile: UserProfile = UserProfile(),
    expenseRepository: ExpenseRepository? = null,
    scaffoldState: androidx.compose.material.ScaffoldState? = null,
    onEditProfileClick: () -> Unit = {},
    onEditContactClick: () -> Unit = {}
) {
    var showExportDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var selectedImportFile: String? by remember { mutableStateOf(null) }
    var importStep by remember { mutableStateOf(0) } // 0=选择文件，1=选择格式
    var availableFiles by remember { mutableStateOf<List<String>>(emptyList()) }
    var scanDebugLog by remember { mutableStateOf("") } // 调试日志
    var manualFilePath by remember { mutableStateOf("") } // 手动输入路径
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FA))
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = userProfile.name,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF004d5b)
                )
                Text(
                    text = userProfile.email,
                    fontSize = 14.sp,
                    color = Color(0xFF3f484b),
                    modifier = Modifier.padding(top = 8.dp)
                )
                Box(
                    modifier = Modifier
                        .padding(top = 16.dp)
                        .background(Color(0xFF2c6cf0), RoundedCornerShape(20.dp))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Premium Member",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Account & Profile Section
        SettingsSectionTitle("账户和资料")
        SettingsItem(
            icon = Icons.Default.Person,
            iconBackgroundColor = Color(0xFFDEECF4),
            iconColor = Color(0xFF1E88E5),
            title = "编辑资料",
            subtitle = "${userProfile.age}岁 • ${userProfile.birthDate}",
            onClick = { onEditProfileClick() }
        )
        SettingsItem(
            icon = Icons.Default.Phone,
            iconBackgroundColor = Color(0xFFF3E5F5),
            iconColor = Color(0xFF7B1FA2),
            title = "联系方式",
            subtitle = "${userProfile.phone}",
            onClick = { onEditContactClick() }
        )
        SettingsItem(
            icon = Icons.Default.Verified,
            iconBackgroundColor = Color(0xFFFFF8E1),
            iconColor = Color(0xFFF57F17),
            title = "账户状态",
            subtitle = "高级会员 • 已验证 ✓"
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Display & Preferences Section
        SettingsSectionTitle("显示和偏好")
        SettingsItem(
            icon = Icons.Default.DarkMode,
            iconBackgroundColor = Color(0xFFE3F2FD),
            iconColor = Color(0xFF3F51B5),
            title = "主题",
            subtitle = "浅色 • 深色 • 自动"
        )
        SettingsItem(
            icon = Icons.Default.Translate,
            iconBackgroundColor = Color(0xFFE0F2F1),
            iconColor = Color(0xFF00897B),
            title = "语言",
            subtitle = "English • 中文 • Español"
        )
        SettingsItem(
            icon = Icons.Default.AttachMoney,
            iconBackgroundColor = Color(0xFFFCE4EC),
            iconColor = Color(0xFFC2185B),
            title = "货币和格式",
            subtitle = "USD • 小数点: 2位"
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Data & Synchronization Section
        SettingsSectionTitle("数据和同步")
        SettingsItem(
            icon = Icons.Default.CloudSync,
            iconBackgroundColor = Color(0xFFE0F7FA),
            iconColor = Color(0xFF0097A7),
            title = "云端同步",
            subtitle = "自动同步已启用 • 最后: 2分钟前"
        )
        SettingsItem(
            icon = Icons.Default.Download,
            iconBackgroundColor = Color(0xFFFFE0B2),
            iconColor = Color(0xFFE65100),
            title = "导出数据",
            subtitle = "CSV • JSON • PDF格式",
            onClick = { showExportDialog = true }
        )
        SettingsItem(
            icon = Icons.Default.Backup,
            iconBackgroundColor = Color(0xFFE0F2F1),
            iconColor = Color(0xFF00695C),
            title = "数据恢复",
            subtitle = "从备份文件恢复数据",
            onClick = {
                showImportDialog = true
                importStep = 0
                selectedImportFile = null
                // 扫描可用的导出文件
                coroutineScope.launch {
                    val (filesFound, debugInfo) = getAvailableExportFilesWithDebug()
                    availableFiles = filesFound
                    scanDebugLog = debugInfo
                }
            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Privacy & Security Section
        SettingsSectionTitle("隐私和安全")
        SettingsItem(
            icon = Icons.Default.Lock,
            iconBackgroundColor = Color(0xFFFFEBEE),
            iconColor = Color(0xFFC62828),
            title = "密码和安全",
            subtitle = "更改密码 • 双因素认证"
        )
        SettingsItem(
            icon = Icons.Default.Fingerprint,
            iconBackgroundColor = Color(0xFFFCE4EC),
            iconColor = Color(0xFFAD1457),
            title = "生物识别认证",
            subtitle = "指纹 • 人脸识别已启用"
        )
        SettingsItem(
            icon = Icons.Default.NotificationsActive,
            iconBackgroundColor = Color(0xFFEDE7F6),
            iconColor = Color(0xFF512DA8),
            title = "通知规则",
            subtitle = "智能提醒 • 自动同步已启用"
        )
        SettingsItem(
            icon = Icons.Default.Info,
            iconBackgroundColor = Color(0xFFF5F5F5),
            iconColor = Color(0xFF424242),
            title = "隐私政策",
            subtitle = "数据使用 • Cookie偏好设置"
        )

        Spacer(modifier = Modifier.height(20.dp))

        // About & Support Section
        SettingsSectionTitle("关于和支持")
        SettingsItem(
            icon = Icons.Default.Help,
            iconBackgroundColor = Color(0xFFF3E5F5),
            iconColor = Color(0xFF7B1FA2),
            title = "帮助和支持",
            subtitle = "常见问题 • 联系支持 • 在线客服"
        )
        SettingsItem(
            icon = Icons.Default.Info,
            iconBackgroundColor = Color(0xFFE8F5E9),
            iconColor = Color(0xFF33691E),
            title = "应用信息",
            subtitle = "版本 4.2.0-Gold • Build 2024.04"
        )
        SettingsItem(
            icon = Icons.Default.SystemUpdate,
            iconBackgroundColor = Color(0xFFFFF9C4),
            iconColor = Color(0xFFF57F17),
            title = "检查更新",
            subtitle = "您正在使用最新版本"
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Account Actions Section
        SettingsSectionTitle("账户操作")
        Button(
            onClick = { /* Handle sign out */ },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(
                backgroundColor = Color.White,
                contentColor = Color(0xFFBA1A1A)
            ),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Color(0xFFBA1A1A))
        ) {
            Text(
                text = "退出登录",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }

        Button(
            onClick = { /* Handle delete account */ },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(
                backgroundColor = Color(0xFFFFEBEE),
                contentColor = Color(0xFFBA1A1A)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "删除账户",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(80.dp))
    }

    // Export Dialog
    if (showExportDialog) {
        AlertDialog(
            title = { Text("导出数据", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("选择导出格式:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)

                    // CSV Option
                    ExportFormatButton(
                        icon = "📊",
                        format = "CSV",
                        description = "与Excel兼容"
                    ) {
                        if (expenseRepository != null) {
                            coroutineScope.launch {
                                val result = exportDataAsCSV(expenseRepository)
                                scaffoldState?.snackbarHostState?.showSnackbar(
                                    message = if (result.success) {
                                        "✅ CSV导出成功\n路径: ${result.filePath}"
                                    } else {
                                        "❌ 导出失败: ${result.message}"
                                    },
                                    duration = SnackbarDuration.Long
                                )
                            }
                        } else {
                            coroutineScope.launch {
                                scaffoldState?.snackbarHostState?.showSnackbar(
                                    message = "数据访问失败",
                                    duration = SnackbarDuration.Short
                                )
                            }
                        }
                        showExportDialog = false
                    }

                    // JSON Option
                    ExportFormatButton(
                        icon = "{ }",
                        format = "JSON",
                        description = "结构化数据格式"
                    ) {
                        if (expenseRepository != null) {
                            coroutineScope.launch {
                                val result = exportDataAsJSON(expenseRepository)
                                scaffoldState?.snackbarHostState?.showSnackbar(
                                    message = if (result.success) {
                                        "✅ JSON导出成功\n路径: ${result.filePath}"
                                    } else {
                                        "❌ 导出失败: ${result.message}"
                                    },
                                    duration = SnackbarDuration.Long
                                )
                            }
                        } else {
                            coroutineScope.launch {
                                scaffoldState?.snackbarHostState?.showSnackbar(
                                    message = "数据访问失败",
                                    duration = SnackbarDuration.Short
                                )
                            }
                        }
                        showExportDialog = false
                    }

                    // PDF Option
                    ExportFormatButton(
                        icon = "📄",
                        format = "PDF",
                        description = "专业报告格式"
                    ) {
                        if (expenseRepository != null) {
                            coroutineScope.launch {
                                val result = exportDataAsPDF(expenseRepository)
                                scaffoldState?.snackbarHostState?.showSnackbar(
                                    message = if (result.success) {
                                        "✅ 报告导出成功\n路径: ${result.filePath}"
                                    } else {
                                        "❌ 导出失败: ${result.message}"
                                    },
                                    duration = SnackbarDuration.Long
                                )
                            }
                        } else {
                            coroutineScope.launch {
                                scaffoldState?.snackbarHostState?.showSnackbar(
                                    message = "数据访问失败",
                                    duration = SnackbarDuration.Short
                                )
                            }
                        }
                        showExportDialog = false
                    }
                }
            },
            dismissButton = {
                Button(onClick = { showExportDialog = false }) {
                    Text("取消")
                }
            },
            confirmButton = {},
            onDismissRequest = { showExportDialog = false }
        )
    }

    // 数据导入对话框
    if (showImportDialog) {
        AlertDialog(
            title = { Text("数据恢复", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (importStep == 0) {
                        // 步骤1: 选择文件
                        Text("选择要导入的文件:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)

                        if (availableFiles.isEmpty()) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    "未找到导出文件 (共检查: ${availableFiles.size}个文件)\n\n正在扫描的目录:\n• /sdcard/Android/data/com.example.myaccountapp.android.dev/files/\n• /sdcard/Android/data/com.example.myaccountapp/files/\n• /sdcard/Download\n• /sdcard/Documents\n\n提示: CSV文件应该在这些目录中",
                                    fontSize = 11.sp,
                                    color = Color.Gray,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                if (scanDebugLog.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        "━━━ 调试信息 ━━━",
                                        fontSize = 9.sp,
                                        color = Color(0xFF999999),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Text(
                                        scanDebugLog,
                                        fontSize = 8.sp,
                                        color = Color(0xFF666666),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color(0xFFF5F5F5), RoundedCornerShape(2.dp))
                                            .padding(6.dp),
                                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                                    )
                                }
                            }
                        } else {
                            LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                                items(availableFiles.size) { index ->
                                    val filePath = availableFiles[index]
                                    val fileName = java.io.File(filePath).name
                                    val isSelected = selectedImportFile == filePath

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                selectedImportFile = filePath
                                                importStep = 1
                                            }
                                            .padding(8.dp)
                                            .background(
                                                if (isSelected) Color(0xFFE3F2FD) else Color.Transparent,
                                                shape = RoundedCornerShape(4.dp)
                                            )
                                            .padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            fileName,
                                            fontSize = 13.sp,
                                            modifier = Modifier.weight(1f)
                                        )
                                        val fileSize = (java.io.File(filePath).length() / 1024).toString() + " KB"
                                        Text(
                                            fileSize,
                                            fontSize = 10.sp,
                                            color = Color.Gray
                                        )
                                    }
                                }
                            }
                        }

                        // 添加手动输入文件路径的选项
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("或手动输入文件路径:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)

                        var tempPath by remember { mutableStateOf(manualFilePath) }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color(0xFFCCCCCC), RoundedCornerShape(4.dp))
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            androidx.compose.material.TextField(
                                value = tempPath,
                                onValueChange = { tempPath = it },
                                placeholder = { Text("/sdcard/Documents/MyAccountApp_Export_*.csv", fontSize = 9.sp, color = Color.Gray) },
                                modifier = Modifier.weight(1f),
                                textStyle = androidx.compose.material.LocalTextStyle.current.copy(fontSize = 9.sp)
                            )
                            Button(
                                onClick = {
                                    val file = java.io.File(tempPath)
                                    if (file.exists() && file.isFile && file.canRead()) {
                                        selectedImportFile = tempPath
                                        manualFilePath = tempPath
                                        importStep = 1
                                    } else {
                                        manualFilePath = "❌ 文件不存在或无读权限"
                                        tempPath = manualFilePath
                                    }
                                },
                                modifier = Modifier.padding(start = 8.dp),
                                contentPadding = PaddingValues(4.dp)
                            ) {
                                Text("打开", fontSize = 9.sp)
                            }
                        }
                    } else if (importStep == 1) {
                        // 步骤2: 选择导入格式
                        val selectedFile = selectedImportFile
                        if (selectedFile != null) {
                            val fileName = java.io.File(selectedFile).name
                            val fileExt = java.io.File(selectedFile).extension.lowercase()

                            Text("文件: $fileName", fontSize = 11.sp, color = Color.Gray)
                            Text("选择导入格式:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray, modifier = Modifier.padding(top = 8.dp))

                            // CSV Import Option
                            ExportFormatButton(
                                icon = "📊",
                                format = "CSV",
                                description = "作为CSV格式导入"
                            ) {
                                if (expenseRepository != null) {
                                    coroutineScope.launch {
                                        val result = importDataFromCSV(expenseRepository, selectedFile)
                                        scaffoldState?.snackbarHostState?.showSnackbar(
                                            message = if (result.success) {
                                                result.message
                                            } else {
                                                "导入失败: ${result.message}"
                                            },
                                            duration = SnackbarDuration.Short
                                        )
                                    }
                                } else {
                                    coroutineScope.launch {
                                        scaffoldState?.snackbarHostState?.showSnackbar(
                                            message = "数据访问失败",
                                            duration = SnackbarDuration.Short
                                        )
                                    }
                                }
                                showImportDialog = false
                            }

                            // JSON Import Option
                            ExportFormatButton(
                                icon = "{ }",
                                format = "JSON",
                                description = "作为JSON格式导入"
                            ) {
                                if (expenseRepository != null) {
                                    coroutineScope.launch {
                                        val result = importDataFromJSON(expenseRepository, selectedFile)
                                        scaffoldState?.snackbarHostState?.showSnackbar(
                                            message = if (result.success) {
                                                result.message
                                            } else {
                                                "导入失败: ${result.message}"
                                            },
                                            duration = SnackbarDuration.Short
                                        )
                                    }
                                } else {
                                    coroutineScope.launch {
                                        scaffoldState?.snackbarHostState?.showSnackbar(
                                            message = "数据访问失败",
                                            duration = SnackbarDuration.Short
                                        )
                                    }
                                }
                                showImportDialog = false
                            }

                            // Text/Report Import Option
                            ExportFormatButton(
                                icon = "📄",
                                format = "报告",
                                description = "作为报告格式导入"
                            ) {
                                if (expenseRepository != null) {
                                    coroutineScope.launch {
                                        val result = importDataFromText(expenseRepository, selectedFile)
                                        scaffoldState?.snackbarHostState?.showSnackbar(
                                            message = if (result.success) {
                                                result.message
                                            } else {
                                                "导入失败: ${result.message}"
                                            },
                                            duration = SnackbarDuration.Short
                                        )
                                    }
                                } else {
                                    coroutineScope.launch {
                                        scaffoldState?.snackbarHostState?.showSnackbar(
                                            message = "数据访问失败",
                                            duration = SnackbarDuration.Short
                                        )
                                    }
                                }
                                showImportDialog = false
                            }
                        }
                    }
                }
            },
            dismissButton = {
                Button(onClick = {
                    if (importStep == 1) {
                        importStep = 0
                        selectedImportFile = null
                    } else {
                        showImportDialog = false
                    }
                }) {
                    Text(if (importStep == 1) "返回" else "取消")
                }
            },
            confirmButton = {},
            onDismissRequest = { showImportDialog = false }
        )
    }
}

// 扫描可用文件 (带调试信息)
fun getAvailableExportFilesWithDebug(): Pair<List<String>, String> {
    val files = mutableListOf<String>()
    val debugLog = mutableListOf<String>()

    debugLog.add("========== 文件扫描开始 ==========")
    debugLog.add("")
    debugLog.add("📁 使用与导出相同的目录列表")
    debugLog.add("")

    // 使用与导出相同的目录列表
    val dirsToScan = getExportDirectoriesList()

    debugLog.add("将扫描 ${dirsToScan.size} 个目录:")
    dirsToScan.forEach { debugLog.add("  • $it") }
    debugLog.add("")

    // 扫描每个目录
    dirsToScan.forEach { targetDir ->
        try {
            val dir = java.io.File(targetDir)

            debugLog.add("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
            debugLog.add("扫描: $targetDir")

            if (!dir.exists()) {
                debugLog.add("❌ 目录不存在")
                return@forEach
            }

            if (!dir.isDirectory) {
                debugLog.add("❌ 不是目录")
                return@forEach
            }

            // 直接尝试列出文件，不依赖 canRead()（在 Android 上不可靠）
            val fileArray = dir.listFiles()
            if (fileArray == null) {
                debugLog.add("❌ 无法列出文件 (权限不足或其他错误)")
                return@forEach
            }

            debugLog.add("✓ 找到 ${fileArray.size} 个项目")

            // 筛选出导出文件
            var foundCount = 0
            fileArray.forEachIndexed { idx, file ->
                try {
                    if (file.isFile) {
                        val ext = file.extension.lowercase()
                        val size = file.length()
                        val canRead = file.canRead()
                        val lastMod = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(java.util.Date(file.lastModified()))

                        // 记录所有支持的文件格式
                        if (ext in listOf("csv", "json", "txt", "pdf", "bak")) {
                            debugLog.add("  [文件 #${idx}] ${file.name}")
                            debugLog.add("     格式: .$ext | 大小: ${size / 1024} KB | 修改: $lastMod")
                            debugLog.add("     路径: ${file.absolutePath}")
                            
                            // 接受所有支持的文件格式（不检查 canRead，它在 Android 上不可靠）
                            debugLog.add("     ✅ 已加入列表")
                            files.add(file.absolutePath)
                            foundCount++
                        }
                    }
                } catch (e: Exception) {
                    debugLog.add("  ❌ 处理文件时出错: ${e.message}")
                }
            }

            if (foundCount == 0) {
                debugLog.add("(未找到支持的导出文件)")
            }

        } catch (e: Exception) {
            debugLog.add("❌ 扫描异常: ${e.message}")
        }
    }

    debugLog.add("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
    debugLog.add("")
    debugLog.add("========== 扫描完成 ==========")
    debugLog.add("✅ 共找到 ${files.size} 个可导入文件")

    if (files.isEmpty()) {
        debugLog.add("")
        debugLog.add("💡 如果没有找到文件:")
        debugLog.add("  • 确保先进行了数据导出")
        debugLog.add("  • 导出文件会保存在应用私有目录")
        debugLog.add("  • 刷新后重试")
    }

    return Pair(files.sortedByDescending { java.io.File(it).lastModified() }, debugLog.joinToString("\n"))
}

// 获取导出目录中的可用文件
fun getAvailableExportFiles(): List<String> {
    val files = mutableListOf<String>()

    // 使用与导出相同的目录列表
    val dirsToScan = getExportDirectoriesList()

    for (dirPath in dirsToScan) {
        try {
            val dir = java.io.File(dirPath)
            println("[DEBUG] Scanning directory: $dirPath - exists=${dir.exists()} isDir=${dir.isDirectory}")

            if (dir.exists() && dir.isDirectory) {
                val fileList = dir.listFiles()
                println("[DEBUG] Found ${fileList?.size ?: 0} files in $dirPath")

                fileList?.forEach { file ->
                    val ext = file.extension.lowercase()
                    println("[DEBUG] File: ${file.name} - ext=$ext - isFile=${file.isFile}")

                    if (file.isFile && (ext in listOf("csv", "json", "txt", "pdf", "bak"))) {
                        files.add(file.absolutePath)
                        println("[DEBUG] ✅ Added file: ${file.absolutePath}")
                    }
                }
            } else {
                println("[DEBUG] ⚠️ Directory not accessible: $dirPath")
            }
        } catch (e: Exception) {
            println("[DEBUG] ❌ Error scanning directory $dirPath: ${e.localizedMessage}")
            e.printStackTrace()
        }
    }

    println("[DEBUG] Total files found: ${files.size}")
    return files.sortedByDescending { java.io.File(it).lastModified() }
}

@Composable
fun EditProfileScreen(
    userProfile: UserProfile,
    onProfileUpdate: (UserProfile) -> Unit,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf(userProfile.name) }
    var age by remember { mutableStateOf(userProfile.age.toString()) }
    var birthDate by remember { mutableStateOf(userProfile.birthDate) }
    var bio by remember { mutableStateOf(userProfile.bio) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FA))
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF004d5b))
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Default.ChevronLeft,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Text(
                    text = "编辑个人资料",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(48.dp))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 姓名
            EditProfileField(
                label = "姓名",
                value = name,
                onValueChange = { name = it },
                icon = Icons.Default.Person
            )

            // 年龄
            EditProfileField(
                label = "年龄",
                value = age,
                onValueChange = { if (it.isEmpty() || it.all { c -> c.isDigit() }) age = it },
                icon = Icons.Default.Edit,
                keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
            )

            // 生日
            EditProfileField(
                label = "生日（YYYY-MM-DD）",
                value = birthDate,
                onValueChange = { birthDate = it },
                icon = Icons.Default.DateRange
            )

            // 个人简介
            EditProfileField(
                label = "个人简介",
                value = bio,
                onValueChange = { bio = it },
                icon = Icons.Default.Edit,
                singleLine = false,
                maxLines = 4
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 保存按钮
            Button(
                onClick = {
                    val updatedProfile = UserProfile(
                        name = name,
                        email = userProfile.email,
                        age = age.toIntOrNull() ?: 0,
                        birthDate = birthDate,
                        phone = userProfile.phone,
                        company = userProfile.company,
                        position = userProfile.position,
                        bio = bio
                    )
                    onProfileUpdate(updatedProfile)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = Color(0xFF004d5b),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "保存修改",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(80.dp))
    }
    }
}

@Composable
fun EditContactScreen(
    userProfile: UserProfile,
    onContactUpdate: (UserProfile) -> Unit,
    onBack: () -> Unit
) {
    var phone by remember { mutableStateOf(userProfile.phone) }
    var company by remember { mutableStateOf(userProfile.company) }
    var position by remember { mutableStateOf(userProfile.position) }
    var email by remember { mutableStateOf(userProfile.email) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FA))
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF004d5b))
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Default.ChevronLeft,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Text(
                    text = "编辑联系方式",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(48.dp))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 邮箱
            EditProfileField(
                label = "邮箱",
                value = email,
                onValueChange = { email = it },
                icon = Icons.Default.Email
            )

            // 电话
            EditProfileField(
                label = "电话",
                value = phone,
                onValueChange = { phone = it },
                icon = Icons.Default.Phone
            )

            // 公司
            EditProfileField(
                label = "公司",
                value = company,
                onValueChange = { company = it },
                icon = Icons.Default.Edit
            )

            // 职位
            EditProfileField(
                label = "职位",
                value = position,
                onValueChange = { position = it },
                icon = Icons.Default.Edit
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 保存按钮
            Button(
                onClick = {
                    val updatedProfile = userProfile.copy(
                        phone = phone,
                        company = company,
                        position = position,
                        email = email
                    )
                    onContactUpdate(updatedProfile)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = Color(0xFF004d5b),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "保存修改",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
private fun EditProfileField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    maxLines: Int = 1
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF191c1d)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(12.dp)),
            leadingIcon = {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color(0xFF004d5b),
                    modifier = Modifier.size(20.dp)
                )
            },
            singleLine = singleLine,
            maxLines = maxLines,
            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp),
            colors = TextFieldDefaults.outlinedTextFieldColors(
                focusedBorderColor = Color(0xFF004d5b),
                unfocusedBorderColor = Color(0xFFBEC8CB),
                textColor = Color(0xFF191c1d),
                placeholderColor = Color(0xFF3f484b)
            )
        )
    }
}

@Composable
private fun SettingsSectionTitle(title: String) {
    Text(
        text = title,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF3f484b),
        modifier = Modifier
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .alpha(0.6f),
        letterSpacing = 0.2.sp
    )
}

@Composable
fun ExportFormatButton(
    icon: String,
    format: String,
    description: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        colors = ButtonDefaults.buttonColors(
            backgroundColor = Color(0xFFF5F5F5),
            contentColor = Color(0xFF191c1d)
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = icon,
                fontSize = 20.sp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = format,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF191c1d)
                )
                Text(
                    text = description,
                    fontSize = 11.sp,
                    color = Color(0xFF3f484b)
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = format,
                tint = Color(0xFF6f797c)
            )
        }
    }
}

suspend fun exportDataAsCSV(expenseRepository: ExpenseRepository): ExportResult {
    return try {
        println("[DEBUG] CSV Export: Starting...")

        // 创建CSV内容
        val csvBuilder = StringBuilder()
        csvBuilder.append("交易ID,日期,分类,说明,金额,支付方式\n")

        // 获取所有支出数据
        val expenses = try {
            expenseRepository.getAllExpenses().first()
        } catch (e: Exception) {
            println("[DEBUG] Failed to get expenses: ${e.localizedMessage}")
            return ExportResult(false, message = "获取数据失败: ${e.localizedMessage}")
        }

        if (expenses.isEmpty()) {
            println("[DEBUG] CSV Export: No data to export")
            return ExportResult(false, message = "没有导出数据")
        }

        // 生成CSV行
        expenses.forEach { expense ->
            val dateFormat = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault())
            val formattedDate = dateFormat.format(java.util.Date(expense.timestamp))

            // 转义CSV中的特殊字符
            val note = expense.note.replace("\"", "\"\"")
            val category = expense.category.replace("\"", "\"\"")

            csvBuilder.append("\"${expense.id}\",")
            csvBuilder.append("\"$formattedDate\",")
            csvBuilder.append("\"$category\",")
            csvBuilder.append("\"$note\",")
            csvBuilder.append("${expense.amount},")
            csvBuilder.append("\"${expense.source}\"\n")
        }

        // 创建导出文件（使用系统临时目录）
        val timeStamp = java.text.SimpleDateFormat("yyyyMMdd_HHmmss", java.util.Locale.getDefault())
            .format(java.util.Date())
        val fileName = "MyAccountApp_Export_$timeStamp.csv"

        // 在Android中保存到下载目录
        val result = saveExportFile(fileName, csvBuilder.toString())

        if (result.success) {
            println("[DEBUG] CSV Export: Complete - $fileName (${csvBuilder.length} bytes)")
            ExportResult(true, fileName, "CSV导出成功", result.filePath)
        } else {
            ExportResult(false, fileName, result.message)
        }
    } catch (e: Exception) {
        println("[DEBUG] CSV Export Error: ${e.localizedMessage}")
        e.printStackTrace()
        ExportResult(false, message = "导出异常: ${e.localizedMessage}")
    }
}

suspend fun exportDataAsJSON(expenseRepository: ExpenseRepository): ExportResult {
    return try {
        println("[DEBUG] JSON Export: Starting...")

        val jsonBuilder = StringBuilder()
        jsonBuilder.append("{\n")
        jsonBuilder.append("  \"exportDate\": \"${Clock.System.now()}\",\n")
        jsonBuilder.append("  \"exportFormat\": \"MyAccountApp V1.0\",\n")

        // 获取所有支出数据
        val expenses = try {
            expenseRepository.getAllExpenses().first()
        } catch (e: Exception) {
            println("[DEBUG] Failed to get expenses: ${e.localizedMessage}")
            return ExportResult(false, message = "获取数据失败: ${e.localizedMessage}")
        }

        jsonBuilder.append("  \"totalRecords\": ${expenses.size},\n")
        jsonBuilder.append("  \"totalAmount\": ${expenses.sumOf { it.amount }},\n")

        // 按分类统计
        val categoryStats = expenses.groupBy { it.category }
            .map { (cat, exps) ->
                "\"$cat\": ${exps.sumOf { it.amount }}"
            }
            .joinToString(",\n    ")

        jsonBuilder.append("  \"categoryTotals\": {\n")
        jsonBuilder.append("    $categoryStats\n")
        jsonBuilder.append("  },\n")

        jsonBuilder.append("  \"expenses\": [\n")

        expenses.forEachIndexed { index, expense ->
            val dateFormat = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault())
            val formattedDate = dateFormat.format(java.util.Date(expense.timestamp))

            jsonBuilder.append("    {\n")
            jsonBuilder.append("      \"id\": \"${expense.id}\",\n")
            jsonBuilder.append("      \"date\": \"$formattedDate\",\n")
            jsonBuilder.append("      \"timestamp\": ${expense.timestamp},\n")
            jsonBuilder.append("      \"category\": \"${expense.category}\",\n")
            jsonBuilder.append("      \"amount\": ${expense.amount},\n")
            jsonBuilder.append("      \"source\": \"${expense.source}\",\n")
            jsonBuilder.append("      \"note\": \"${expense.note}\"\n")
            jsonBuilder.append("    }")
            if (index < expenses.size - 1) {
                jsonBuilder.append(",")
            }
            jsonBuilder.append("\n")
        }

        jsonBuilder.append("  ]\n")
        jsonBuilder.append("}\n")

        // 创建导出文件
        val timeStamp = java.text.SimpleDateFormat("yyyyMMdd_HHmmss", java.util.Locale.getDefault())
            .format(java.util.Date())
        val fileName = "MyAccountApp_Export_$timeStamp.json"

        val result = saveExportFile(fileName, jsonBuilder.toString())

        if (result.success) {
            println("[DEBUG] JSON Export: Complete - $fileName (${jsonBuilder.length} bytes)")
            ExportResult(true, fileName, "JSON导出成功", result.filePath)
        } else {
            ExportResult(false, fileName, result.message)
        }
    } catch (e: Exception) {
        println("[DEBUG] JSON Export Error: ${e.localizedMessage}")
        e.printStackTrace()
        ExportResult(false, message = "导出异常: ${e.localizedMessage}")
    }
}

suspend fun exportDataAsPDF(expenseRepository: ExpenseRepository): ExportResult {
    return try {
        println("[DEBUG] PDF Export: Starting...")

        // 获取所有支出数据
        val expenses = try {
            expenseRepository.getAllExpenses().first()
        } catch (e: Exception) {
            println("[DEBUG] Failed to get expenses: ${e.localizedMessage}")
            return ExportResult(false, message = "获取数据失败: ${e.localizedMessage}")
        }

        if (expenses.isEmpty()) {
            println("[DEBUG] PDF Export: No data to export")
            return ExportResult(false, message = "没有导出数据")
        }

        val totalAmount = expenses.sumOf { it.amount }
        val categoryTotals = expenses.groupBy { it.category }
            .map { (cat, exps) -> cat to exps.sumOf { it.amount } }
            .sortedByDescending { it.second }

        // 生成纯文本格式的报告（可以视为简化的PDF报告）
        val reportBuilder = StringBuilder()
        reportBuilder.append("════════════════════════════════════════════════════════════\n")
        reportBuilder.append("                   支出数据导出报告\n")
        reportBuilder.append("════════════════════════════════════════════════════════════\n\n")

        val dateFormat = java.text.SimpleDateFormat("yyyy年MM月dd日 HH:mm:ss", java.util.Locale.getDefault())
        reportBuilder.append("导出时间: ${dateFormat.format(java.util.Date())}\n")
        reportBuilder.append("应用版本: MyAccountApp V4.2.0-Gold\n\n")

        reportBuilder.append("─── 数据摘要 ───────────────────────────────────────────────\n")
        reportBuilder.append("总记录数: ${expenses.size}\n")
        reportBuilder.append("总金额: ¥${String.format("%.2f", totalAmount)}\n")
        reportBuilder.append("统计周期: ${expenses.minOfOrNull { it.timestamp }?.let {
            dateFormat.format(java.util.Date(it))
        } ?: "N/A"} ~ ${dateFormat.format(java.util.Date())}\n\n")

        reportBuilder.append("─── 分类统计 ───────────────────────────────────────────────\n")
        categoryTotals.forEach { (category, amount) ->
            val percentage = (amount / totalAmount * 100).toInt()
            val progressBar = "█".repeat(percentage / 5) + "░".repeat(20 - percentage / 5)
            reportBuilder.append("$category: ¥${String.format("%.2f", amount)} ($percentage%) [$progressBar]\n")
        }

        reportBuilder.append("\n─── 详细交易列表 ───────────────────────────────────────────\n")
        reportBuilder.append(String.format("%-12s %-10s %-8s %-10s %-12s\n", "日期", "分类", "金额", "方式", "说明"))
        reportBuilder.append("─".repeat(70) + "\n")

        expenses.sortedByDescending { it.timestamp }.forEach { expense ->
            val date = java.text.SimpleDateFormat("MM-dd HH:mm", java.util.Locale.getDefault())
                .format(java.util.Date(expense.timestamp))
            val note = if (expense.note.length > 12) expense.note.substring(0, 12) + ".." else expense.note
            reportBuilder.append(String.format("%-12s %-10s ¥%-8.2f %-10s %-12s\n",
                date, expense.category, expense.amount, expense.source, note))
        }

        reportBuilder.append("\n════════════════════════════════════════════════════════════\n")
        reportBuilder.append("生成工具: MyAccountApp\n")
        reportBuilder.append("版权所有 © 2026\n")

        // 创建导出文件
        val timeStamp = java.text.SimpleDateFormat("yyyyMMdd_HHmmss", java.util.Locale.getDefault())
            .format(java.util.Date())
        val fileName = "MyAccountApp_Report_$timeStamp.txt"

        val result = saveExportFile(fileName, reportBuilder.toString())

        if (result.success) {
            println("[DEBUG] PDF Export: Complete - $fileName (${reportBuilder.length} bytes)")
            ExportResult(true, fileName, "报告导出成功", result.filePath)
        } else {
            ExportResult(false, fileName, result.message)
        }
    } catch (e: Exception) {
        println("[DEBUG] PDF Export Error: ${e.localizedMessage}")
        e.printStackTrace()
        ExportResult(false, message = "导出异常: ${e.localizedMessage}")
    }
}

// 辅助函数：保存导出文件
fun saveExportFile(fileName: String, content: String): ExportResult {
    return try {
        println("[DEBUG] saveExportFile: Starting to save $fileName")

        // 应用只能在私有目录中可靠地保存和读取文件（Android 11+限制）
        var exportDir: java.io.File? = null
        var lastError: Exception? = null

        // 使用平台特定的目录列表
        val dirsToTry = getExportDirectoriesList()

        println("[DEBUG] Trying ${dirsToTry.size} directories...")

        // 尝试每个目录
        for (targetPath in dirsToTry) {
            try {
                val dir = java.io.File(targetPath)
                println("[DEBUG] Trying: $targetPath (exists=${dir.exists()}, isDir=${dir.isDirectory}, canWrite=${dir.canWrite()})")

                if (!dir.exists()) {
                    try {
                        dir.mkdirs()
                        println("[DEBUG] Created directory: $targetPath")
                    } catch (e: Exception) {
                        println("[DEBUG] Failed to create: $targetPath - ${e.message}")
                        continue
                    }
                }

                if (dir.isDirectory) {
                    // 不再依赖 canWrite() 检查，直接尝试写入
                    val file = java.io.File(dir, fileName)
                    try {
                        file.writeText(content, Charsets.UTF_8)
                        exportDir = dir
                        println("[DEBUG] ✅ Successfully saved to: ${file.absolutePath}")
                        break
                    } catch (e: Exception) {
                        println("[DEBUG] Failed to write to $targetPath: ${e.message}")
                        lastError = e
                    }
                }
            } catch (e: Exception) {
                println("[DEBUG] Exception with $targetPath: ${e.message}")
                lastError = e
            }
        }

        if (exportDir == null) {
            return ExportResult(
                false,
                fileName,
                "无法保存文件到任何位置。最后错误: ${lastError?.message ?: "未知"}"
            )
        }

        // 尝试创建文件
        val file = java.io.File(exportDir, fileName)
        println("[DEBUG] File successfully saved to: ${file.absolutePath} (${content.length} bytes)")

        ExportResult(true, fileName, "文件已保存到: ${exportDir.absolutePath}", file.absolutePath)
    } catch (e: Exception) {
        println("[DEBUG] Failed to save file: ${e.localizedMessage}")
        e.printStackTrace()
        ExportResult(false, fileName, "保存失败: ${e.localizedMessage}")
    }
}

// ========== 数据导入函数 ==========

// 从CSV文件导入数据
suspend fun importDataFromCSV(expenseRepository: ExpenseRepository, filePath: String): ExportResult {
    return try {
        println("[DEBUG] CSV Import: Starting from $filePath")

        val file = java.io.File(filePath)
        if (!file.exists()) {
            return ExportResult(false, message = "文件不存在: $filePath")
        }

        val content = file.readText(Charsets.UTF_8)

        if (content.isEmpty()) {
            return ExportResult(false, message = "CSV文件为空")
        }

        var importCount = 0
        var errorCount = 0

        // 跳过标题行，逐行解析
        val lines = content.split("\n")
        lines.drop(1).forEach { line ->
            if (line.isNotBlank()) {
                try {
                    // 解析CSV行：交易ID,日期,分类,说明,金额,支付方式
                    val parts = parseCsvLine(line)
                    if (parts.size >= 6) {
                        val timestamp = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault())
                            .parse(parts[1])?.time ?: System.currentTimeMillis()

                        val expense = Expense(
                            id = parts[0].trim(),
                            timestamp = timestamp,
                            category = parts[2].trim(),
                            note = parts[3].trim(),
                            amount = parts[4].trim().toDoubleOrNull() ?: 0.0,
                            source = parts[5].trim()
                        )

                        expenseRepository.insertExpense(expense)
                        importCount++
                    }
                } catch (e: Exception) {
                    errorCount++
                    println("[DEBUG] CSV parse error: ${e.localizedMessage}")
                }
            }
        }

        println("[DEBUG] CSV Import: Complete - Imported: $importCount, Errors: $errorCount")
        val successMsg = "导入成功: " + importCount + "条记录"
        ExportResult(true, message = successMsg)
    } catch (e: Exception) {
        println("[DEBUG] CSV Import Error: ${e.localizedMessage}")
        e.printStackTrace()
        ExportResult(false, message = "导入失败: ${e.localizedMessage}")
    }
}

// 从JSON文件导入数据
suspend fun importDataFromJSON(expenseRepository: ExpenseRepository, filePath: String): ExportResult {
    return try {
        println("[DEBUG] JSON Import: Starting from $filePath")

        val file = java.io.File(filePath)
        if (!file.exists()) {
            return ExportResult(false, message = "文件不存在: $filePath")
        }

        val content = file.readText(Charsets.UTF_8)

        if (content.isEmpty()) {
            return ExportResult(false, message = "JSON文件为空")
        }

        var importCount = 0
        var errorCount = 0

        try {
            val jsonObject = org.json.JSONObject(content)
            val expensesArray = jsonObject.getJSONArray("expenses")

            for (i in 0 until expensesArray.length()) {
                try {
                    val expenseObj = expensesArray.getJSONObject(i)

                    val timestamp = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault())
                        .parse(expenseObj.getString("date"))?.time ?: System.currentTimeMillis()

                    val expense = Expense(
                        id = expenseObj.getString("id"),
                        timestamp = timestamp,
                        category = expenseObj.getString("category"),
                        note = expenseObj.getString("note"),
                        amount = expenseObj.getDouble("amount"),
                        source = expenseObj.getString("source")
                    )

                    expenseRepository.insertExpense(expense)
                    importCount++
                } catch (e: Exception) {
                    errorCount++
                    println("[DEBUG] JSON parse error: ${e.localizedMessage}")
                }
            }
        } catch (e: Exception) {
            return ExportResult(false, message = "JSON格式错误: ${e.localizedMessage}")
        }

        println("[DEBUG] JSON Import: Complete - Imported: $importCount, Errors: $errorCount")
        val successMsg = "导入成功: " + importCount + "条记录"
        ExportResult(true, message = successMsg)
    } catch (e: Exception) {
        println("[DEBUG] JSON Import Error: ${e.localizedMessage}")
        e.printStackTrace()
        ExportResult(false, message = "导入失败: ${e.localizedMessage}")
    }
}

// 从文本报告文件导入数据
suspend fun importDataFromText(expenseRepository: ExpenseRepository, filePath: String): ExportResult {
    return try {
        println("[DEBUG] Text Report Import: Starting from $filePath")

        val file = java.io.File(filePath)
        if (!file.exists()) {
            return ExportResult(false, message = "文件不存在: $filePath")
        }

        val content = file.readText(Charsets.UTF_8)

        if (content.isEmpty()) {
            return ExportResult(false, message = "报告文件为空")
        }

        var importCount = 0

        // 查找"详细交易列表"部分
        val detailsStartIndex = content.indexOf("详细交易列表")
        if (detailsStartIndex < 0) {
            return ExportResult(false, message = "报告格式错误，未找到交易列表")
        }

        val lines = content.substring(detailsStartIndex).split("\n")

        // 跳过标题和分隔线，从第3行开始解析数据
        lines.drop(3).forEach { line ->
            if (line.isNotBlank() && line.contains("─").not()) {
                try {
                    // 解析报告行：MM-dd HH:mm 分类 ¥金额 支付方式 说明
                    val parts = line.trim().split(Regex("\\s+"))
                    if (parts.size >= 5) {
                        // 合并日期时间
                        val dateStr = parts[0]
                        val timeStr = parts[1]
                        val dateTime = "2026-${dateStr} $timeStr"

                        val timestamp = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault())
                            .parse(dateTime)?.time ?: System.currentTimeMillis()

                        val amount = parts[3].replace("¥", "").toDoubleOrNull() ?: 0.0

                        val expense = Expense(
                            id = java.util.UUID.randomUUID().toString(),
                            timestamp = timestamp,
                            category = parts[2],
                            note = parts.drop(5).joinToString(" "),
                            amount = amount,
                            source = parts[4]
                        )

                        expenseRepository.insertExpense(expense)
                        importCount++
                    }
                } catch (e: Exception) {
                    println("[DEBUG] Text parse error: ${e.localizedMessage}")
                }
            }
        }

        println("[DEBUG] Text Report Import: Complete - Imported: $importCount")
        val successMsg = "导入成功: " + importCount + "条记录"
        ExportResult(true, message = successMsg)
    } catch (e: Exception) {
        println("[DEBUG] Text Import Error: ${e.localizedMessage}")
        e.printStackTrace()
        ExportResult(false, message = "导入失败: ${e.localizedMessage}")
    }
}

// CSV行解析辅助函数
private fun parseCsvLine(line: String): List<String> {
    val result = mutableListOf<String>()
    var current = StringBuilder()
    var inQuotes = false
    var i = 0

    while (i < line.length) {
        val c = line[i]

        when {
            c == '"' -> {
                inQuotes = !inQuotes
                i++
            }
            c == ',' && !inQuotes -> {
                result.add(current.toString().replace("\"", ""))
                current = StringBuilder()
                i++
            }
            else -> {
                current.append(c)
                i++
            }
        }
    }

    result.add(current.toString().replace("\"", ""))
    return result
}

@Composable
private fun SettingsItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconBackgroundColor: Color,
    iconColor: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .background(
                color = Color(0xFFF3F4F5),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            color = iconBackgroundColor,
                            shape = RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconColor,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF191c1d)
                    )
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = Color(0xFF3f484b)
                    )
                }
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "More",
                tint = Color(0xFF6f797c),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun BottomNavigationBar(currentScreen: Screen, onScreenChange: (Screen) -> Unit) {
    BottomNavigation(
        backgroundColor = NavigationTokens.BottomNav.BackgroundColor,
        contentColor = NavigationTokens.BottomNav.ContentColor,
        elevation = 8.dp
    ) {
        // 动态生成所有底部导航项
        val bottomNavItems = NavigationConfig.getBottomNavItems()

        bottomNavItems.forEach { screenConfig ->
            val screen = when (screenConfig.screen) {
                "Home" -> Screen.Home
                "CheckIn" -> Screen.CheckIn
                "Calendar" -> Screen.Calendar
                "Statistics" -> Screen.Statistics
                "Settings" -> Screen.Settings
                else -> Screen.Home
            }

            BottomNavigationItem(
                selected = currentScreen == screen,
                onClick = { onScreenChange(screen) },
                icon = {
                    Icon(
                        imageVector = screenConfig.icon,
                        contentDescription = screenConfig.title,
                        tint = if (currentScreen == screen) {
                            NavigationTokens.BottomNav.SelectedColor
                        } else {
                            NavigationTokens.BottomNav.UnselectedColor
                        },
                        modifier = Modifier.size(NavigationTokens.BottomNav.IconSize)
                    )
                },
                label = {
                    Text(
                        text = when (screen) {
                            Screen.Home -> "首页"
                            Screen.CheckIn -> "打卡"
                            Screen.Calendar -> "日历"
                            Screen.Statistics -> "统计"
                            Screen.Settings -> "设置"
                            else -> ""
                        },
                        fontSize = NavigationTokens.BottomNav.TextSize,
                        color = if (currentScreen == screen) {
                            NavigationTokens.BottomNav.SelectedColor
                        } else {
                            NavigationTokens.BottomNav.UnselectedColor
                        }
                    )
                },
                selectedContentColor = NavigationTokens.BottomNav.SelectedColor,
                unselectedContentColor = NavigationTokens.BottomNav.UnselectedColor
            )
        }
    }
}

// 注意：以下函数已移至 com.example.myaccountapp.common.FormatUtils
// formatTimestamp() -> FormatUtils.formatDateTime()
// formatTimeOnly() -> FormatUtils.formatTime()
// getCategoryIcon() -> com.example.myaccountapp.common.getCategoryIcon()

/**
 * @deprecated 使用 FormatUtils.formatDateTime() 替代
 */
fun formatTimestamp(timestamp: Long): String {
    return FormatUtils.formatDateTime(timestamp)
}

/**
 * @deprecated 使用 FormatUtils.formatTime() 替代
 */
fun formatTimeOnly(timestamp: Long): String {
    return FormatUtils.formatTime(timestamp)
}

/**
 * @deprecated 使用 com.example.myaccountapp.common.getCategoryIcon() 替代
 */
fun getCategoryIcon(category: String): androidx.compose.ui.graphics.vector.ImageVector {
    return com.example.myaccountapp.common.getCategoryIcon(category)
}
