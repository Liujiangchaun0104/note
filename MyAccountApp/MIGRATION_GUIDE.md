# 开发者迁移指南 - 从旧结构迁移到新结构

## 📖 概述

本指南帮助开发者将旧代码逐步迁移到新的阿里巴巴规范化结构。迁移是渐进式的，不需要一次性全部修改。

---

## 🔄 迁移的三个阶段

### 第一阶段：理解新结构（0-1天）
- ✅ 阅读 `PACKAGE_STRUCTURE_GUIDE.md`
- ✅ 浏览新增的文件：`common/`、`ui/theme/`
- ✅ 了解新的导入方式

### 第二阶段：新功能使用新结构（进行中）
- ✅ 所有新增功能都遵循新规范
- ✅ 旧代码保持不变
- ✅ 新旧共存，逐步迁移

### 第三阶段：旧代码逐步重构（可选，低优先级）
- ✅ 对旧的 Activity 和 Service 进行改进
- ✅ 分离更多的 UI 组件
- ✅ 迁移数据访问逻辑

---

## 📝 常见迁移场景

### 场景 1️⃣：我有一个硬编码的字符串常量

**旧方式：**
```kotlin
// ❌ 在 UI 代码中硬编码
if (category == "餐饮") {
    // ...
}

val source = "Alipay"
Text(text = "共${'$'}{'$'}{count}条数据")
```

**新方式（迁移步骤）：**

1. 打开 `common/AppConstants.kt`
2. 找到对应的常量
3. 更新代码：

```kotlin
// ✅ 使用常量
import com.example.myaccountapp.common.CategoryConstants
import com.example.myaccountapp.common.SourceConstants

if (category == CategoryConstants.CATEGORY_DINING) {
    // ...
}

val source = SourceConstants.SOURCE_ALIPAY
Text(text = "共${'$'}{count}条数据")  // 注意：UI 字符串仍可硬编码
```

---

### 场景 2️⃣：我需要格式化金额或时间

**旧方式：**
```kotlin
// ❌ 重复的格式化代码
fun formatAmount(amount: Double): String {
    return String.format("¥%.2f", amount)
}

fun formatTime(timestamp: Long): String {
    val dateFormatter = SimpleDateFormat("HH:mm", Locale.getDefault())
    return dateFormatter.format(Date(timestamp))
}

// 在多个地方调用
Text(text = formatAmount(expense.amount))
Text(text = formatTime(expense.timestamp))
```

**新方式（迁移步骤）：**

1. 删除本地的 `formatAmount` 函数
2. 导入 `FormatUtils`
3. 替换调用：

```kotlin
// ✅ 使用统一的工具类
import com.example.myaccountapp.common.FormatUtils

Text(text = FormatUtils.formatCurrency(expense.amount))
Text(text = FormatUtils.formatTime(expense.timestamp))
```

---

### 场景 3️⃣：我想修改应用的颜色或间距

**旧方式：**
```kotlin
// ❌ 在 UI 代码中硬编码
Box(
    modifier = Modifier
        .padding(16.dp)  // 魔法数字
        .background(Color(0xFF004D5B))  // 硬编码颜色
)
```

**新方式（迁移步骤）：**

1. 导入主题定义
2. 替换硬编码值：

```kotlin
// ✅ 使用主题系统
import com.example.myaccountapp.ui.theme.AppColors
import com.example.myaccountapp.ui.theme.Spacing

Box(
    modifier = Modifier
        .padding(Spacing.Large)  // 一致的间距
        .background(AppColors.Primary)  // 集中管理的颜色
)
```

**修改全局样式的方法：**

只需修改一处，整个应用生效：
```kotlin
// ui/theme/Dimension.kt
object Spacing {
    val Large = 18.dp  // 从 16.dp 改为 18.dp，所有使用该值的地方都会更新
}
```

---

### 场景 4️⃣：我想为新屏幕添加导航按钮

**旧方式：**
```kotlin
// ❌ 在 App.kt 中混乱地定义
when (currentScreen) {
    Screen.Home -> HomeScreen(...)
    Screen.Statistics -> StatisticsScreen(...)
    // 新增一个屏幕还要改很多地方
}
```

**新方式（迁移步骤）：**

1. 在 `App.kt` 的 `Screen` 枚举中添加新屏幕：
```kotlin
enum class Screen {
    Home, Calendar, Statistics, NewScreen, Settings  // ← 新增
}
```

2. 在 `when` 语句中添加分支：
```kotlin
when (currentScreen) {
    Screen.Home -> HomeScreen(...)
    Screen.Calendar -> CalendarScreen(...)
    Screen.Statistics -> StatisticsScreen(...)
    Screen.NewScreen -> NewScreen(...)  // ← 新增
    Screen.Settings -> SettingsScreen(...)
}
```

3. 在底部导航栏中添加按钮：
```kotlin
@Composable
fun BottomNavigationBar(currentScreen: Screen, onScreenChange: (Screen) -> Unit) {
    BottomNavigation(...) {
        // ... 现有的项目 ...

        // ← 新增这个导航项
        BottomNavigationItem(
            selected = currentScreen == Screen.NewScreen,
            onClick = { onScreenChange(Screen.NewScreen) },
            icon = { Icon(imageVector = Icons.Filled.Dashboard, contentDescription = "New") },
            label = { Text("新屏幕") }
        )
    }
}
```

---

### 场景 5️⃣：我想添加新的分类

**旧方式：**
```kotlin
// ❌ 硬编码在多个地方
val categories = listOf("餐饮", "交通", "娱乐", "其他", "新分类")  // 地方1
// ...
when (category) {
    "新分类" -> Icons.Filled.SomeIcon  // 地方2
}
// ...
if (category == "新分类") { ... }  // 地方3
```

**新方式（迁移步骤）：**

1. 打开 `common/AppConstants.kt`
2. 添加新常量：

```kotlin
object CategoryConstants {
    const val CATEGORY_DINING = "餐饮"
    const val CATEGORY_TRANSPORT = "交通"
    const val CATEGORY_SHOPPING = "购物"  // ← 新增
    const val CATEGORY_ENTERTAINMENT = "娱乐"
    const val CATEGORY_OTHER = "其他"

    val ALL_CATEGORIES = listOf(
        CATEGORY_DINING,
        CATEGORY_TRANSPORT,
        CATEGORY_SHOPPING,  // ← 加到列表
        CATEGORY_ENTERTAINMENT,
        CATEGORY_OTHER
    )
}
```

3. 打开 `common/CategoryIconUtils.kt`
4. 添加图标映射：

```kotlin
fun getCategoryIcon(category: String): ImageVector {
    return when (category) {
        CategoryConstants.CATEGORY_DINING -> Icons.Filled.Restaurant
        CategoryConstants.CATEGORY_TRANSPORT -> Icons.Filled.DirectionsCar
        CategoryConstants.CATEGORY_SHOPPING -> Icons.Filled.ShoppingBag  // ← 新增
        CategoryConstants.CATEGORY_ENTERTAINMENT -> Icons.Filled.Movie
        CategoryConstants.CATEGORY_OTHER -> Icons.Filled.MoreHoriz
        else -> Icons.Filled.MoreHoriz
    }
}
```

5. 应用会自动识别新分类！✅

---

## 🎯 迁移优先级

### 🔴 高优先级（请立即迁移）
```
□ 所有 String.format() 调用 → FormatUtils
□ 所有硬编码的常量值 → AppConstants
□ 所有硬编码的颜色 → AppColors
□ 所有硬编码的间距 → Spacing
```

### 🟡 中优先级（建议迁移）
```
□ 数据访问逻辑 → Repository 类
□ 复杂的 UI 屏幕 → 单独的 Composable 函数
□ 重复的 UI 代码 → 提取为组件
□ 时间戳格式化 → FormatUtils
```

### 🟢 低优先级（可选）
```
□ 重构旧的 Activity 为 Compose
□ 迁移到 MVVM 架构
□ 添加单元测试
□ 性能优化
```

---

## 📋 迁移清单

在迁移时，按照以下清单检查每个文件：

### 导入检查
- [ ] 是否有重复导入？
- [ ] 是否有未使用的导入？
- [ ] 是否导入了新的工具类（FormatUtils、CategoryIconUtils 等）？

### 常量检查
- [ ] 是否有硬编码的字符串？
- [ ] 是否有硬编码的数字？
- [ ] 是否使用了 `CategoryConstants` 中定义的值？
- [ ] 是否使用了 `SourceConstants` 中定义的值？

### 格式化检查
- [ ] 是否有重复的格式化逻辑？
- [ ] 金额格式化是否使用 `FormatUtils.formatCurrency()`？
- [ ] 时间格式化是否使用 `FormatUtils.formatTime()` 等？

### UI 检查
- [ ] 颜色是否来自 `AppColors`？
- [ ] 间距是否来自 `Spacing`？
- [ ] 圆角是否来自 `CornerRadius`？
- [ ] 图标是否通过 `getCategoryIcon()` 获取？

### 代码质量检查
- [ ] 代码注释清晰？
- [ ] 变量名有意义？
- [ ] 是否遵循了命名规范？
- [ ] 是否有过长的函数？

---

## 🚀 快速迁移模板

### 迁移一个旧函数的步骤

**步骤 1：识别问题**
```kotlin
// ❌ 旧代码
fun formatPrice(amount: Double): String {
    return "¥${String.format("%.2f", amount)}"
}
```

**步骤 2：检查新工具类**
```kotlin
// 在 FormatUtils 中找到对应方法
FormatUtils.formatCurrency(amount)  // 这个方法已经存在！
```

**步骤 3：替换代码**
```kotlin
// ✅ 新代码
import com.example.myaccountapp.common.FormatUtils

// 删除 formatPrice 函数
// 在调用处替换为：
Text(text = FormatUtils.formatCurrency(amount))
```

**步骤 4：测试**
```kotlin
// 编译并在设备上测试
// 确认显示效果与之前相同
```

---

## ❓ 常见问题

### Q1：我应该一次性迁移所有代码吗？
**A：** 不需要。采用渐进式迁移策略：
- 新增代码立即使用新规范
- 旧代码可以逐步重构
- 新旧代码可以并存

### Q2：如果我不知道某个常量在哪里怎么办？
**A：** 按照以下顺序查找：
1. `common/AppConstants.kt` - 检查所有定义的常量
2. `ui/theme/Color.kt` - 检查颜色相关常量
3. `ui/theme/Dimension.kt` - 检查尺寸和间距
4. 使用 IDE 的搜索功能 (Ctrl+F)

### Q3：我能继续使用旧的函数吗？
**A：** 可以，但会看到 `@Deprecated` 警告。建议逐步迁移到新的工具类。

### Q4：修改 AppConstants.kt 会影响已安装的应用吗？
**A：** 会。需要重新编译并部署 APK。

### Q5：我想添加新的工具方法，应该放在哪里？
**A：**
- 格式化/计算类 → `FormatUtils.kt`
- 枚举映射类 → 新建文件（如 `CategoryIconUtils.kt`）
- UI 常数 → `AppConstants.kt` 或 `ui/theme/`

---

## 📚 相关文档

| 文档 | 用途 |
|------|------|
| [REFACTOR_SUMMARY.md](./REFACTOR_SUMMARY.md) | 了解重构背景 |
| [PACKAGE_STRUCTURE_GUIDE.md](./PACKAGE_STRUCTURE_GUIDE.md) | 深入包结构 |
| [QUICK_REFERENCE.md](./QUICK_REFERENCE.md) | 快速查找信息 |
| 代码注释（Javadoc） | 学习具体用法 |

---

## 🎓 学习路径

### 第 1 周：学习
1. 阅读 `REFACTOR_SUMMARY.md`
2. 阅读 `PACKAGE_STRUCTURE_GUIDE.md`
3. 浏览 `common/` 和 `ui/theme/` 中的代码

### 第 2 周：练习
1. 在新的 Feature 中使用新规范
2. 尝试添加新的常量
3. 尝试添加新的工具函数

### 第 3 周：重构
1. 选择一个小的旧功能进行重构
2. 应用新规范
3. 确认测试通过

---

## 🎯 成功指标

你已经成功适应新规范，如果：
- ✅ 新代码中没有硬编码的常量
- ✅ 所有颜色都来自 `AppColors`
- ✅ 所有间距都来自 `Spacing`
- ✅ 所有格式化都使用 `FormatUtils`
- ✅ 能够快速找到需要修改的地方
- ✅ 代码审查时评论减少

---

**迁移指南版本：** 1.0
**最后更新：** 2026 年 4 月 18 日
**下一步：** 开始迁移你的第一个功能！
