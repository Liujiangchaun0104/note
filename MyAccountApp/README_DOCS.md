# MyAccount App - 代码规范文档中心

👋 **欢迎来到 MyAccount App 开发团队！** 本文档汇总了应用的所有代码规范、结构指南和开发文档。

---

## 📚 文档导航

### 🎯 我应该从哪里开始？

**如果你是新开发者：**
1. 📖 先读 [5分钟快速入门](#快速入门)
2. 📚 然后读 [REFACTOR_SUMMARY.md](./REFACTOR_SUMMARY.md) 了解应用的整体规范
3. 🗺️ 最后读 [PACKAGE_STRUCTURE_GUIDE.md](./PACKAGE_STRUCTURE_GUIDE.md) 深入包结构

**如果你在重构旧代码：**
1. ⚡ 快速查阅 [QUICK_REFERENCE.md](./QUICK_REFERENCE.md)
2. 🔄 查看 [MIGRATION_GUIDE.md](./MIGRATION_GUIDE.md) 了解迁移方式
3. 💡 参考具体的迁移场景

**如果你要快速查找信息：**
1. ⚡ 使用 [QUICK_REFERENCE.md](./QUICK_REFERENCE.md) 的快速查表
2. 🔍 或使用 IDE 的搜索功能 (Ctrl+F)

---

## 📖 详细文档列表

### 1. **REFACTOR_SUMMARY.md** - 重构总结 ⭐ 必读
**内容：**
- 📋 阿里巴巴规范重构的背景和目标
- 📊 新的包结构完全展示
- ✨ 主要改进内容详解
- 📈 代码质量提升对比
- 🔄 向后兼容性说明
- 🎯 后续优化建议

**适合：** 全部开发者（了解全局）

**预计阅读时间：** 15-20 分钟

### 2. **PACKAGE_STRUCTURE_GUIDE.md** - 包结构指南
**内容：**
- 📂 完整的包结构树
- 🎯 每个包的职责分工
- 🔄 代码流向图
- 💡 最佳实践和反例
- 📚 新开发者上手指南

**适合：** 需要深入理解项目结构的开发者

**预计阅读时间：** 20-30 分钟

### 3. **QUICK_REFERENCE.md** - 快速参考 ⭐ 常用
**内容：**
- 🚀 常见任务速查表
- 📋 命名规范速查
- 🎨 颜色系统参考
- 📐 间距系统参考
- 🔧 工具函数速查
- ✅ 编码检查清单

**适合：** 日常开发中快速查找信息

**预计阅读时间：** 5-10 分钟（按需查看）

### 4. **MIGRATION_GUIDE.md** - 迁移指南
**内容：**
- 📖 迁移阶段说明
- 📝 常见迁移场景 (5+ 个详细示例)
- 🎯 迁移优先级划分
- 📋 迁移检查清单
- 🚀 快速迁移模板
- ❓ FAQ

**适合：** 重构旧代码或添加新功能

**预计阅读时间：** 15-25 分钟

---

## 🚀 快速入门

### 第 1 步：环境检查（1分钟）

```bash
# 确保你有以下工具
Android Studio     # ✅
Kotlin 1.9+        # ✅
Gradle 8.13+       # ✅
Java 11+           # ✅
```

### 第 2 步：理解应用结构（5分钟）

```
MyAccount App
├── 🎨 首页          - 显示今天的支出
├── 📅 日历          - 按日期查看支出
├── 📊 统计          - 分类分析和趋势
└── ⚙️  设置          - 应用设置
```

### 第 3 步：了解代码结构（5分钟）

```kotlin
// 📍 位置：com.example.myaccountapp

// 🛠️ 工具和常量
import com.example.myaccountapp.common.*

// 💾 数据层
import com.example.myaccountapp.data.*

// 🎨 UI 和主题
import com.example.myaccountapp.ui.*
```

### 第 4 步：运行应用（2分钟）

```bash
# 编译
./gradlew build

# 运行到设备
./gradlew installDebug
```

---

## 🎯 常见开发场景

### 场景 1：添加新的支出分类

**所需时间：** 5 分钟

```
1. 打开 common/AppConstants.kt
2. 在 CategoryConstants 中添加新常量
3. 在 ALL_CATEGORIES 列表中添加
4. （可选）在 CategoryIconUtils.kt 中添加图标映射
5. 完成！应用会自动识别新分类
```

🔗 详细步骤：[QUICK_REFERENCE.md#任务-1添加新的支出分类](./QUICK_REFERENCE.md)

### 场景 2：修改应用主色调

**所需时间：** 2 分钟

```
1. 打开 ui/theme/Color.kt
2. 修改 AppColors.Primary 的颜色值
3. 编译并重新部署
4. 完成！整个应用都会更新
```

🔗 详细步骤：[QUICK_REFERENCE.md#任务-3修改应用的主色调](./QUICK_REFERENCE.md)

### 场景 3：添加新的格式化函数

**所需时间：** 10 分钟

```
1. 打开 common/FormatUtils.kt
2. 添加新函数，带上 Javadoc 注释
3. 在需要的地方导入并使用
4. 完成！
```

🔗 详细步骤：[QUICK_REFERENCE.md#任务-2添加新的时间格式化方法](./QUICK_REFERENCE.md)

### 场景 4：迁移硬编码字符串

**所需时间：** 15 分钟

```
1. 识别硬编码的值
2. 在 AppConstants.kt 中定义常量
3. 替换代码中的硬编码值
4. 测试并验证
5. 完成！
```

🔗 详细步骤：[MIGRATION_GUIDE.md](./MIGRATION_GUIDE.md)

---

## 💡 重要概念

### 📍 包层次结构

| 层级 | 包名 | 职责 | 示例 |
|------|------|------|------|
| **工具层** | `common/` | 常量、工具函数 | `AppConstants.kt`、`FormatUtils.kt` |
| **数据层** | `data/` | 数据存储和访问 | `Repository.kt`、`Expense.kt` |
| **UI 层** | `ui/` | 用户界面 | `App.kt`、`HomeScreen.kt` |
| **平台层** | `android/` | Android 特定代码 | `MainActivity.kt` |

### 🔄 数据流向

```
用户操作
  ↓
UI Layer (Composable)
  ↓
Repository (数据访问)
  ↓
Database (SQLite)
  ↓
(结果通过 Flow 返回)
  ↓
UI Recompose
```

### 🎨 主题系统

```
AppColors          → 颜色定义
Spacing            → 间距定义
CornerRadius       → 圆角定义
FontSizes          → 字体定义
ComponentSizes     → 组件尺寸
Heights            → 高度定义
```

---

## 🛠️ 开发工具推荐

| 工具 | 用途 | 下载 |
|------|------|------|
| **Android Studio** | IDE | [官方下载](https://developer.android.com/studio) |
| **Kotlin Plugin** | Kotlin 支持 | IDE 内置 |
| **Compose Preview** | Compose 预览 | IDE 内置 |
| **Logcat** | 日志查看 | IDE 内置 |

---

## 📊 项目统计

| 指标 | 数值 | 说明 |
|------|------|------|
| **总文件数** | ~20+ | Kotlin 源文件 |
| **新增工具文件** | 6 | 遵循规范的新文件 |
| **包结构层级** | 4 层 | common / data / ui / android |
| **代码行数** | ~3000+ | UI 代码 |
| **测试覆盖** | 待定 | 计划中 |

---

## ✅ 代码审查检查清单

在提交代码前，请确保：

### 命名规范
- [ ] 常量使用全大写 (CONSTANT_NAME)
- [ ] 函数使用驼峰命名，动词开头 (formatDateTime)
- [ ] 变量使用驼峰命名，有意义 (selectedCategory)

### 代码组织
- [ ] 没有硬编码常量 (使用 AppConstants)
- [ ] 没有重复代码 (提取到 FormatUtils 或组件)
- [ ] 使用了正确的主题值 (AppColors、Spacing)

### 文档和注释
- [ ] public 方法有 Javadoc 注释
- [ ] 复杂逻辑有代码注释
- [ ] 没有拼写错误

### 质量检查
- [ ] 代码编译成功
- [ ] 没有编译警告（除了已知的）
- [ ] 在设备上测试通过
- [ ] 没有多余的导入

---

## 🐛 故障排查

### 编译错误

**问题：** `Unresolved reference: ...`

**解决方案：**
1. 检查导入语句
2. 确认类名和包名正确
3. 清理 Gradle 缓存：`./gradlew clean`
4. 重新构建：`./gradlew build`

### 运行时崩溃

**问题：** 应用闪退

**解决方案：**
1. 查看 Logcat 日志：`adb logcat`
2. 搜索 "ERROR" 或 "Exception"
3. 根据错误堆栈追踪问题

### UI 显示不正确

**问题：** 颜色、间距或文本不对

**解决方案：**
1. 确认使用的是主题中定义的值
2. 检查是否有硬编码的值覆盖了主题
3. 重新编译并部署

---

## 📞 获取帮助

| 问题类型 | 解决方案 |
|---------|--------|
| **快速查询** | 使用 [QUICK_REFERENCE.md](./QUICK_REFERENCE.md) |
| **深入理解** | 阅读 [PACKAGE_STRUCTURE_GUIDE.md](./PACKAGE_STRUCTURE_GUIDE.md) |
| **迁移问题** | 查看 [MIGRATION_GUIDE.md](./MIGRATION_GUIDE.md) |
| **代码示例** | 搜索现有代码中的相似实现 |
| **其他问题** | 提交到项目的 Issue 或联系项目负责人 |

---

## 📚 推荐阅读顺序

根据你的角色选择合适的阅读路径：

### 🆕 新开发者路径（推荐 2 小时）
```
REFACTOR_SUMMARY.md (20 min)
    ↓
PACKAGE_STRUCTURE_GUIDE.md (30 min)
    ↓
浏览代码示例 (30 min)
    ↓
QUICK_REFERENCE.md - 作为参考 (20 min)
```

### 🔄 迁移旧代码路径（推荐 1.5 小时）
```
QUICK_REFERENCE.md (10 min)
    ↓
MIGRATION_GUIDE.md (30 min)
    ↓
查看迁移示例 (20 min)
    ↓
开始迁移实践 (30 min)
```

### ⚡ 快速查询路径（按需）
```
QUICK_REFERENCE.md (随时查看)
    ↓
IDE 搜索 (快速定位)
    ↓
代码注释 (学习用法)
```

---

## 🎓 学习资源

### 官方文档
- [Kotlin 官方文档](https://kotlinlang.org/)
- [Jetpack Compose 官方文档](https://developer.android.com/jetpack/compose)
- [Android 官方开发者文档](https://developer.android.com/docs)

### 开发规范
- 《阿里巴巴 Java 开发手册》
- [Kotlin Coding Conventions](https://kotlinlang.org/docs/coding-conventions.html)
- [Material Design 3 Guidelines](https://m3.material.io/)

### 社区资源
- [Kotlin Slack](https://kotlinlang.slack.com/)
- [Android Developer Community](https://developer.android.com/community)
- [Stack Overflow - Android](https://stackoverflow.com/questions/tagged/android)

---

## 📝 文档更新日志

| 版本 | 日期 | 更新内容 |
|------|------|--------|
| 1.0 | 2026-04-18 | 初始版本发布，包含4份详细文档 |

---

## 🏆 贡献指南

发现文档有误或想要改进？

1. 📝 编辑相应的 markdown 文件
2. 💾 提交更改
3. 📢 在项目讨论中说明更改原因
4. ✅ 等待审核

---

## 📄 许可证

本项目和所有文档遵循项目原定的许可证。

---

## 📞 联系信息

- **项目负责人：** [待填]
- **技术邮箱：** [待填]
- **项目地址：** c:\Users\Liu\Desktop\chuanchuan_note\MyAccountApp

---

**文档中心版本：** 1.0
**最后更新：** 2026 年 4 月 18 日
**下一步：** 选择合适的文档开始阅读吧！👇

---

### 🔗 快速导航

| [REFACTOR_SUMMARY.md](./REFACTOR_SUMMARY.md) | [PACKAGE_STRUCTURE_GUIDE.md](./PACKAGE_STRUCTURE_GUIDE.md) | [QUICK_REFERENCE.md](./QUICK_REFERENCE.md) | [MIGRATION_GUIDE.md](./MIGRATION_GUIDE.md) |
|:-:|:-:|:-:|:-:|
| 📖 重构总结 | 🗺️ 包结构 | ⚡ 快速查询 | 🔄 迁移指南 |
| 必读，了解全局 | 深入理解结构 | 日常开发必备 | 重构代码需要 |
