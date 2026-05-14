# MyAccount App 包结构指南

## 📂 完整的包结构说明

```
com.example.myaccountapp
│
├── 📱 android/                          [Android 平台实现层]
│   ├── MainActivity.kt                  入口 Activity，Compose UI 的宿主
│   ├── MyAccountApplication.kt          应用全局初始化（数据库、Repository）
│   └── service/
│       └── NotificationService.kt       系统通知监听与自动记账
│
├── 🛠️  common/                          [通用工具和常量层] ⭐ 新增
│   ├── AppConstants.kt
│   │   ├── CategoryConstants            支出分类常量（餐饮、交通等）
│   │   ├── SourceConstants              支出来源常量（Manual、Alipay、WeChat）
│   │   ├── TimeFormatConstants          时间格式常量（日期格式字符串）
│   │   ├── UIConstants                  UI 相关常量（动画时长、Snackbar 时长）
│   │   └── MorandiColors                莫兰迪色系常量（低饱和度配色）
│   │
│   ├── FormatUtils.kt                   格式化工具类
│   │   ├── formatDateTime()             时间戳 → "yyyy-MM-dd HH:mm"
│   │   ├── formatTime()                 时间戳 → "HH:mm"
│   │   ├── formatDate()                 时间戳 → "yyyy-MM-dd"
│   │   ├── formatCurrency()             数字 → "¥XX.XX"
│   │   └── formatCurrencySimple()       数字 → "¥XX"（无小数位）
│   │
│   └── CategoryIconUtils.kt             分类图标映射
│       └── getCategoryIcon(category)    返回 Material Design 图标
│
├── 📊 data/                             [数据层 - 数据获取和管理]
│   ├── database/
│   │   ├── DriverFactory.kt             SQLite 驱动工厂（平台特定实现）
│   │   ├── AppDatabase.sq               SQLDelight SQL 定义
│   │   └── DatabaseFactory.kt           数据库创建工厂
│   │
│   ├── model/
│   │   └── Expense.kt                   支出数据模型
│   │       └── @Serializable data class Expense(...)
│   │
│   └── repository/
│       └── ExpenseRepository.kt         数据访问对象（DAO）
│           ├── insertExpense()          新增/更新支出
│           ├── deleteExpenseById()      删除支出
│           ├── getAllExpenses()         获取所有支出（Flow）
│           ├── getWeeklyTotals()        获取周支出统计
│           ├── getTotalExpenses()       获取总支出
│           └── ...
│
├── 🎨 ui/                               [UI 层 - 用户界面] ⭐ 重构
│   │
│   ├── theme/                           主题和设计系统
│   │   ├── Color.kt                     ✅ 颜色定义
│   │   │   ├── AppColors object         Material Design 3 颜色方案
│   │   │   │   ├── Primary              主色（深青蓝）
│   │   │   │   ├── Secondary            次色
│   │   │   │   ├── Surface              背景面色
│   │   │   │   ├── Error                错误色
│   │   │   │   └── ...
│   │   │   │
│   │   │   └── MorandiColorPalette      莫兰迪低饱和色系（统计图表用）
│   │   │       ├── Color1 ~ Color7      预定义的颜色
│   │   │       └── ColorList            颜色列表
│   │   │
│   │   ├── Dimension.kt                 ✅ 尺寸和间距定义
│   │   │   ├── CornerRadius             圆角半径
│   │   │   │   ├── Small = 4.dp
│   │   │   │   ├── Medium = 8.dp
│   │   │   │   └── Large = 12.dp
│   │   │   │
│   │   │   ├── Spacing                  间距（8dp 网格系统）
│   │   │   │   ├── Small = 8.dp
│   │   │   │   ├── Medium = 12.dp
│   │   │   │   └── Large = 16.dp
│   │   │   │
│   │   │   ├── FontSizes                字体大小
│   │   │   │   ├── Small = 12.sp
│   │   │   │   ├── Large = 14.sp
│   │   │   │   └── Title = 22.sp
│   │   │   │
│   │   │   ├── ComponentSizes           组件尺寸
│   │   │   │   ├── SmallIcon = 16.dp
│   │   │   │   └── AvatarSize = 48.dp
│   │   │   │
│   │   │   └── Heights                  高度定义
│   │   │       ├── TopBar = 70.dp
│   │   │       └── BottomBar = 56.dp
│   │   │
│   │   └── Theme.kt                     ✅ Compose 主题
│   │       └── @Composable MyAccountTheme()
│   │
│   └── App.kt                           ✅ 简化的主应用框架
│       ├── enum class Screen            四大页面枚举（Home、Calendar、Statistics、Settings）
│       ├── @Composable fun App()        主应用组件
│       ├── HomeScreen()                 首页（当天支出列表）
│       ├── CalendarScreen()             日历页（按日期查看支出）
│       ├── StatisticsScreen()           统计页（分类分析和趋势）
│       ├── SettingsScreen()             设置页
│       ├── TopBar()                     顶部导航栏
│       ├── BottomNavigationBar()        底部导航栏
│       ├── EditExpenseDialog()          编辑支出对话框
│       ├── EmptyStateView()             空状态视图
│       └── 辅助函数（已标记 @Deprecated，推荐使用新的工具类）
│           ├── formatTimestamp()        → FormatUtils.formatDateTime()
│           ├── formatTimeOnly()         → FormatUtils.formatTime()
│           └── getCategoryIcon()        → com.example.myaccountapp.common.getCategoryIcon()
│
└── 📦 shared/ (旧包结构，逐步迁移)
    └── ...
```

---

## 🎯 包的职责分工

### common/ - 通用工具和常量
**目的：** 集中管理应用全局使用的常量和工具函数
**原则：**
- ✅ 单一职责：每个文件只负责一种类型的常量或工具
- ✅ 无依赖：不依赖其他业务层代码
- ✅ 高复用：被多个模块使用

**常见任务：**
- 添加新的支出分类 → 修改 `AppConstants.kt` 的 `CategoryConstants`
- 新增格式化方法 → 在 `FormatUtils.kt` 中添加
- 调整间距和颜色 → 在 `ui/theme/` 中修改

### data/ - 数据层
**目的：** 处理数据的获取、存储和业务逻辑
**职责：**
- SQLite 数据库管理（database/）
- 数据模型定义（model/）
- 数据访问接口（repository/）

**特点：**
- 不涉及 UI 逻辑
- 提供 Flow/Coroutine 异步 API
- 业务逻辑集中在 Repository

### ui/ - UI 层
**目的：** 所有用户界面相关代码

#### theme/ 子包
- 集中所有 UI 相关的设计数据
- 支持主题切换
- Material Design 3 规范

#### 主应用 App.kt
- Compose 函数式 UI 定义
- 屏幕导航和状态管理
- 使用 common 层的工具和常量

### android/ - 平台特定实现
**目的：** Android 平台的绑定和初始化
**包含：**
- Activity 和 Service
- Android 系统相关的逻辑
- 保留最少的代码

---

## 🔄 代码流向

```
User Action
    ↓
UI Layer (ui/App.kt)
    ↓
State Management & Navigation
    ↓
Repository Call (data/repository/)
    ↓
Database Query (data/database/)
    ↓
SQLite (物理存储)

↑ ← (Result Flow<Data>)

UI Recompose ← Common Layer
(theme/, utils/)
```

---

## 💡 最佳实践

### ✅ 应该做的

1. **添加新功能时，按层级创建代码**
   ```
   新功能 → data 层（Model、Repository）
         → common 层（常量、工具）
         → ui 层（Composable）
   ```

2. **所有常量都放在 AppConstants.kt**
   ```kotlin
   // ✅ 好的做法
   object PaymentConstants {
       const val PAYMENT_METHOD_ALIPAY = "Alipay"
       const val PAYMENT_METHOD_WECHAT = "WeChat"
   }
   ```

3. **所有格式化逻辑都放在 FormatUtils.kt**
   ```kotlin
   // ✅ 好的做法
   val formatted = FormatUtils.formatCurrency(100.50)
   ```

4. **UI 尺寸和颜色使用 theme 中的定义**
   ```kotlin
   // ✅ 好的做法
   Box(modifier = Modifier.padding(Spacing.Medium))
   Text(text = "Hello", color = AppColors.Primary)
   ```

### ❌ 应该避免的

1. **魔法数字和硬编码字符串**
   ```kotlin
   // ❌ 坏的做法
   Column(modifier = Modifier.padding(16.dp))
   val source = "Alipay"

   // ✅ 好的做法
   Column(modifier = Modifier.padding(Spacing.Large))
   val source = SourceConstants.SOURCE_ALIPAY
   ```

2. **重复的格式化逻辑**
   ```kotlin
   // ❌ 坏的做法
   Text(text = String.format("%.2f", amount))  // 第一处
   Text(text = String.format("%.2f", amount))  // 第二处

   // ✅ 好的做法
   Text(text = FormatUtils.formatCurrency(amount))
   ```

3. **在 UI 中进行复杂的业务逻辑**
   ```kotlin
   // ❌ 坏的做法
   if (category == "餐饮") { ... }

   // ✅ 好的做法
   if (category == CategoryConstants.CATEGORY_DINING) { ... }
   ```

4. **在 common 层添加 UI 依赖**
   ```kotlin
   // ❌ 坏的做法
   import androidx.compose.ui.graphics.Color

   // ✅ 好的做法
   // FormatUtils 中没有任何 Compose 导入
   ```

---

## 📚 新开发者快速上手

### 第 1 步：理解核心数据流
1. 打开 `data/model/Expense.kt` - 了解数据结构
2. 打开 `data/repository/ExpenseRepository.kt` - 了解如何获取数据
3. 打开 `ui/App.kt` - 了解如何展示数据

### 第 2 步：了解设计系统
1. 打开 `ui/theme/Color.kt` - 了解可用的颜色
2. 打开 `ui/theme/Dimension.kt` - 了解间距和尺寸
3. 修改一个颜色，看看整体应用如何变化

### 第 3 步：尝试添加新功能
1. 在 `common/AppConstants.kt` 中添加新常量
2. 在 `ui/App.kt` 中使用这个常量
3. 编译并测试

### 第 4 步：学习最佳实践
1. 阅读 REFACTOR_SUMMARY.md - 了解重构的背景
2. 查看代码注释（Javadoc）
3. 遵循已有的代码风格

---

## 🔗 相关文档

- [REFACTOR_SUMMARY.md](./REFACTOR_SUMMARY.md) - 详细的重构总结
- 《阿里巴巴 Java 开发手册》
- [Android 官方架构指南](https://developer.android.com/jetpack/guide)
- [Jetpack Compose 官方文档](https://developer.android.com/jetpack/compose)

---

**文档版本：** 1.0
**最后更新：** 2026 年 4 月 18 日
