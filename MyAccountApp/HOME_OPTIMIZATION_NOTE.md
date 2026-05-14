# 首页支出明细卡片优化

## 优化内容
修改了首页支出明细卡片的显示逻辑，确保显示**当天的支出明细**，而不是**最近有数据的一天**。

## 修改前的问题
原有的逻辑是：
```kotlin
// 取有数据的最近一天
val grouped = sortedExpenses
    .groupBy { exp -> /* 按日期分组 */ }
    .entries
    .sortedByDescending { it.key }  // 按日期降序排列
    .take(1)  // 只保留第一组（最近的有数据的一天）
```

这意味着如果：
- 今天（4月19日）没有支出
- 昨天（4月18日）有支出
- 首页会显示**昨天**的支出明细

## 优化后的方案

### 1. 获取当天支出的新逻辑
```kotlin
// 只显示当天的支出（不是最近有数据的一天）
val todayExpenses = sortedExpenses.filter { exp ->
    val expDate = Instant.fromEpochMilliseconds(exp.timestamp).toLocalDateTime(TimeZone.currentSystemDefault()).date
    expDate == currentDate  // ← 与当天日期完全相同
}.sortedByDescending { it.timestamp }

// 按日期分组，仅包含当天的数据
val grouped = if (todayExpenses.isNotEmpty()) {
    listOf(currentDate to todayExpenses)
} else {
    emptyList()  // ← 当天无数据时返回空列表
}
```

### 2. 显示暂无支出提示
在 `LazyColumn` 中添加了条件判断：
```kotlin
LazyColumn(modifier = Modifier.fillMaxSize()) {
    if (grouped.isEmpty()) {
        // 当天没有支出时显示提示
        item {
            EmptyStateView(
                title = "暂无支出",
                message = "当天没有记录任何支出",
                modifier = Modifier.padding(vertical = 32.dp)
            )
        }
    } else {
        // 有支出时正常显示
        grouped.forEach { (date, itemsInGroup) ->
            // 显示支出列表
        }
    }
}
```

## 修改效果

| 场景 | 修改前 | 修改后 |
|------|--------|--------|
| 当天有支出 | 显示当天支出 | 显示当天支出 ✓ |
| 当天无支出，昨天有支出 | 显示昨天支出 ❌ | 显示"暂无支出" ✓ |
| 整月无支出 | 显示空卡片 | 显示"暂无支出"提示 ✓ |

## 相关类
- **HomeScreen**: [shared/src/commonMain/kotlin/com/example/myaccountapp/shared/App.kt](App.kt#L323)
- **EmptyStateView**: [shared/src/commonMain/kotlin/com/example/myaccountapp/shared/App.kt](App.kt#L1774)

## 验证方式
1. 在设备上删除今天的所有支出
2. 确认首页显示"暂无支出"提示
3. 添加新的支出记录
4. 确认首页立即显示该支出（无需刷新）

## 相关日历界面
日历界面（CalendarScreen）的相同逻辑已经在使用 `EmptyStateView` 处理"暂无支出"的情况。
