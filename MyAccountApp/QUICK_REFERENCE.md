# MyAccount App 代码规范快速参考

## 🚀 常见任务速查表

### 任务 1️⃣：添加新的支出分类

**位置：** `common/AppConstants.kt`

```kotlin
object CategoryConstants {
    const val CATEGORY_DINING = "餐饮"
    const val CATEGORY_TRANSPORT = "交通"
    const val CATEGORY_SHOPPING = "购物"        // ← 新增分类
    const val CATEGORY_ENTERTAINMENT = "娱乐"
    const val CATEGORY_OTHER = "其他"

    val ALL_CATEGORIES = listOf(
        CATEGORY_DINING,
        CATEGORY_TRANSPORT,
        CATEGORY_SHOPPING,                        // ← 加到列表中
        CATEGORY_ENTERTAINMENT,
        CATEGORY_OTHER
    )
}
```

**然后：** 在 `common/CategoryIconUtils.kt` 中添加图标映射（可选）

---

### 任务 2️⃣：添加新的时间格式化方法

**位置：** `common/FormatUtils.kt`

```kotlin
object FormatUtils {
    // ... 现有方法

    /**
     * 格式化时间戳为周几格式 (星期一、星期二等)
     *
     * @param timestamp 时间戳（毫秒）
     * @return 周几字符串
     */
    fun formatDayOfWeek(timestamp: Long): String {
        val dateFormatter = SimpleDateFormat("EEEE", Locale.getDefault())
        return dateFormatter.format(Date(timestamp))
    }
}
```

**然后：** 在需要的地方使用

```kotlin
Text(text = FormatUtils.formatDayOfWeek(expense.timestamp))
```

---

### 任务 3️⃣：修改应用的主色调

**位置：** `ui/theme/Color.kt`

```kotlin
object AppColors {
    // 修改这一行
    val Primary = Color(0xFF004D5B)    // 从深青蓝改为新颜色

    // ↓ 改为
    val Primary = Color(0xFFFF5722)    // 深橙色（示例）
}
```

**效果：** 应用中所有使用 `AppColors.Primary` 的地方都会更新

---

### 任务 4️⃣：修改界面间距

**位置：** `ui/theme/Dimension.kt`

```kotlin
object Spacing {
    val ExtraSmall = 4.dp
    val Small = 8.dp           // ← 修改这个
    val Medium = 12.dp
}

// ↓ 改为
val Small = 6.dp  // 从 8dp 改为 6dp
```

**然后：** 在代码中使用

```kotlin
Row(modifier = Modifier.padding(Spacing.Small))  // 自动使用新的间距
```

---

### 任务 5️⃣：添加新的 UI 常量（如动画时长）

**位置：** `common/AppConstants.kt`

```kotlin
object UIConstants {
    const val NAVIGATION_SNACKBAR_DURATION_SHORT = 3000L
    const val ANIMATION_DURATION_MS = 250
    const val ANIMATION_DURATION_SHORT_MS = 120

    // ← 新增
    const val LOADING_DIALOG_DELAY_MS = 500L
    const val TRANSITION_ANIMATION_MS = 300
}
```

**使用：**

```kotlin
LaunchedEffect(Unit) {
    delay(UIConstants.LOADING_DIALOG_DELAY_MS)
    // ... 显示加载对话框
}
```

---

## 📋 命名规范快速指南

### 常量命名
```kotlin
// ✅ 好的做法
const val CATEGORY_DINING = "餐饮"
const val MAX_RETRY_COUNT = 3
const val DEFAULT_TIMEOUT_MS = 5000L

// ❌ 避免这样做
const val dining = "餐饮"
const val maxRetry = 3
const val timeout = 5000
```

### 函数命名
```kotlin
// ✅ 好的做法 - 动词开头
fun formatCurrency(amount: Double): String
fun calculateTotal(expenses: List<Expense>): Double
fun isValidEmail(email: String): Boolean

// ❌ 避免这样做
fun currency(amount: Double): String
fun total(expenses: List<Expense>): Double
fun emailValid(email: String): Boolean
```

### 变量命名
```kotlin
// ✅ 好的做法
val selectedCategory: String
val expenseList: List<Expense>
var isLoading: Boolean

// ❌ 避免这样做
val s: String
val list: List<Expense>
var loading: Boolean
```

### 对象命名
```kotlin
// ✅ 好的做法
object AppConstants
object FormatUtils
object CategoryConstants

// ❌ 避免这样做
object Constants
object Utils
object Config
```

---

## 🎨 颜色系统快速参考

### Material Design 3 颜色

```kotlin
// 导入颜色
import com.example.myaccountapp.ui.theme.AppColors

// 主色（用于强调和CTA）
AppColors.Primary           // 深青蓝 (#004D5B)
AppColors.PrimaryContainer  // 浅青蓝 (#006778)

// 次色（用于次要强调）
AppColors.Secondary         // 深蓝 (#0053CF)
AppColors.SecondaryContainer // 浅蓝 (#004BA4)

// 背景和表面
AppColors.Background        // 浅灰白 (#F8F9FA)
AppColors.Surface           // 白色 (#FFFFFF)

// 错误和警告
AppColors.Error             // 红色 (#BA1A1A)
AppColors.ErrorContainer    // 浅红 (#FFDAد6)

// 文本颜色
AppColors.OnSurface         // 深灰色 (#191C1D)
AppColors.OnSurfaceVariant  // 中灰色 (#6F797C)
```

### 莫兰迪色系（统计图表）

```kotlin
// 导入颜色
import com.example.myaccountapp.ui.theme.MorandiColorPalette

// 低饱和度柔和配色 - 适合图表展示
MorandiColorPalette.Color1  // 暖灰驼色
MorandiColorPalette.Color2  // 柔和青灰
MorandiColorPalette.Color3  // 柔和棕
MorandiColorPalette.ColorList  // 所有颜色的列表
```

---

## 📐 间距系统快速参考

```kotlin
import com.example.myaccountapp.ui.theme.Spacing
import com.example.myaccountapp.ui.theme.CornerRadius

// 水平/垂直间距
Spacing.ExtraSmall  // 4.dp   - 紧凑
Spacing.Small       // 8.dp   - 标准
Spacing.Medium      // 12.dp  - 宽松
Spacing.Large       // 16.dp  - 很宽松
Spacing.ExtraLarge  // 24.dp  - 极其宽松
Spacing.Huge        // 32.dp  - 页面级间距

// 圆角
CornerRadius.Small      // 4.dp   - 轻微
CornerRadius.Medium     // 8.dp   - 标准
CornerRadius.Large      // 12.dp  - 明显
CornerRadius.ExtraLarge // 20.dp  - 按钮级别
```

### 使用示例

```kotlin
// ✅ 使用间距系统
Column(
    modifier = Modifier.padding(Spacing.Medium)  // 12.dp
) {
    Text("Title")
    Spacer(modifier = Modifier.height(Spacing.Small))  // 8.dp
    Text("Description")
}

// ✅ 使用圆角
Card(
    shape = RoundedCornerShape(CornerRadius.Large),  // 12.dp
    modifier = Modifier.padding(Spacing.Medium)
)
```

---

## 🔧 工具函数速查表

### 时间格式化

```kotlin
import com.example.myaccountapp.common.FormatUtils

// 完整日期时间 (yyyy-MM-dd HH:mm)
FormatUtils.formatDateTime(System.currentTimeMillis())
// 输出：2026-04-18 14:30

// 仅时间 (HH:mm)
FormatUtils.formatTime(System.currentTimeMillis())
// 输出：14:30

// 仅日期 (yyyy-MM-dd)
FormatUtils.formatDate(System.currentTimeMillis())
// 输出：2026-04-18
```

### 金额格式化

```kotlin
import com.example.myaccountapp.common.FormatUtils

// 完整金额 (¥XX.XX)
FormatUtils.formatCurrency(123.45)
// 输出：¥123.45

// 简化金额 (¥XX，无小数位)
FormatUtils.formatCurrencySimple(123.45)
// 输出：¥123
```

### 分类图标

```kotlin
import com.example.myaccountapp.common.getCategoryIcon

val icon = getCategoryIcon("餐饮")        // 返回 Restaurant 图标
val icon = getCategoryIcon("交通")        // 返回 DirectionsCar 图标
val icon = getCategoryIcon("娱乐")        // 返回 Movie 图标
val icon = getCategoryIcon("其他")        // 返回 MoreHoriz 图标
```

---

## ✅ 编码检查清单

在提交代码前检查以下项目：

- [ ] 所有常量都在 `AppConstants.kt` 中定义？
- [ ] 重复的逻辑都提取到 `FormatUtils.kt` 中？
- [ ] 是否使用了硬编码字符串或数字？
- [ ] 颜色值都来自 `ui/theme/Color.kt`？
- [ ] 间距值都来自 `ui/theme/Dimension.kt`？
- [ ] 是否有未使用的导入？
- [ ] 代码注释清晰准确？
- [ ] 是否遵循了命名规范？
- [ ] 是否有编译警告？

---

## 🆘 故障排查

### 问题：找不到类或函数

**解决方案：**
1. 检查导入语句
2. 确认类名拼写正确
3. 检查类是否在公开包中

### 问题：颜色或间距不一致

**解决方案：**
1. 打开 `ui/theme/` 中对应的文件
2. 确认使用的是系统定义的值，而非硬编码值
3. 修改一处，自动应用到全局

### 问题：不知道该在哪个文件中添加代码

**快速决策树：**
```
是否是常量？
├─ 是 → AppConstants.kt
└─ 否 → 是否是格式化/计算函数？
        ├─ 是 → FormatUtils.kt
        └─ 否 → 是否是 UI 相关？
                ├─ 是 → ui/App.kt (或在 theme/ 中如果是设计令牌)
                └─ 否 → data 层或其他层
```

---

## 📚 推荐阅读

1. **REFACTOR_SUMMARY.md** - 了解重构背景和好处
2. **PACKAGE_STRUCTURE_GUIDE.md** - 深入理解包结构
3. **代码注释（Javadoc）** - 学习如何使用各个类和方法
4. **《阿里巴巴 Java 开发手册》** - 企业级开发规范

---

**快速参考版本：** 1.0
**最后更新：** 2026 年 4 月 18 日
**问题反馈：** 请提交到项目的 issue 区
