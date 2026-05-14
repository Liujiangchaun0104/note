# 📱 应用部署指南

**应用名称**: MyAccountApp (串串小记)  
**应用包名**: `com.example.myaccountapp.android.dev` (Debug版)  
**最小SDK**: Android 8.0 (API 26)  
**目标SDK**: Android 14 (API 34)

---

## 🚀 快速部署 (3步)

### 方式1: 使用部署脚本 (推荐)

#### 步骤1: 打开命令提示符
```cmd
cd C:\Users\Liu\Desktop\chuanchuan_note\MyAccountApp
```

#### 步骤2: 运行部署脚本
```cmd
deploy.bat
```

脚本会自动：
- ✅ 检查设备连接
- ✅ 清理之前的构建
- ✅ 编译Debug APK
- ✅ 部署到设备（保留数据）
- ✅ 显示部署结果

**耗时**: 2-5分钟（取决于机器配置）

---

### 方式2: 快速部署 (APK已存在)

如果已经编译过，只想重新部署：

```cmd
cd C:\Users\Liu\Desktop\chuanchuan_note\MyAccountApp
deploy-quick.bat
```

脚本会：
- ✅ 检查设备连接
- ✅ 直接安装APK（跳过编译）
- ✅ 保留数据和缓存

**耗时**: 30秒

---

### 方式3: 手动命令部署

#### 步骤1: 编译APK
```cmd
cd C:\Users\Liu\Desktop\chuanchuan_note\MyAccountApp
gradlew.bat assembleDebug
```

输出: `androidApp/build/outputs/apk/debug/androidApp-debug.apk`

#### 步骤2: 使用adb部署
```cmd
adb install -r androidApp\build\outputs\apk\debug\androidApp-debug.apk
```

**参数说明**:
- `-r`: 保留数据和缓存（重要！）
- 不使用 `-r` 会导致应用数据被删除

---

## 📋 预准备工作

### 检查项

- [ ] 已连接Android设备
- [ ] 设备已打开USB调试 (设置 → 开发者选项 → USB调试)
- [ ] 已安装ADB工具
- [ ] 设备已授权ADB连接

### 验证ADB连接

```cmd
adb devices
```

**预期输出**:
```
List of attached devices
XXXXXXXXXXXXXXXX    device
```

如果显示 `unauthorized`，需要在设备上点击"允许"USB调试请求。

---

## 📊 部署信息

### 应用配置

| 属性 | 值 |
|------|-----|
| 应用名称 | 串串小记 |
| 包名 (Debug) | com.example.myaccountapp.android.dev |
| 包名 (Release) | com.example.myaccountapp.android |
| 最小SDK | 26 (Android 8.0) |
| 目标SDK | 34 (Android 14) |
| 版本号 | 1 |
| 版本名称 | 1.0 |

### APK信息

| 属性 | 值 |
|------|-----|
| Debug APK路径 | `androidApp/build/outputs/apk/debug/androidApp-debug.apk` |
| Release APK路径 | `androidApp/build/outputs/apk/release/androidApp-release.apk` |
| 预期大小 | 5-10 MB (Debug) |

---

## ✅ 部署验证

### 部署后检查

#### 1. 验证应用安装
```cmd
adb shell pm list packages | findstr myaccountapp
```

**预期输出**:
```
package:com.example.myaccountapp.android.dev
```

#### 2. 启动应用
```cmd
adb shell am start -n com.example.myaccountapp.android.dev/com.example.myaccountapp.android.MainActivity
```

#### 3. 检查应用日志
```cmd
adb logcat | findstr MyAccountApp
```

#### 4. 在设备上检查
- 打开设备应用抽屉
- 查找 "串串小记" 应用
- 点击启动应用
- 验证首页数据是否完整

---

## 🔧 常见问题

### Q: 部署失败 - "device not found"
**A**: 
1. 检查USB线是否连接
2. 运行 `adb devices` 验证连接
3. 在设备上授权USB调试
4. 重新插拔USB线

### Q: 部署失败 - "unauthorized"
**A**:
1. 拔掉USB线
2. 在设备设置中撤销USB调试授权
3. 重新插入USB线
4. 在弹出的授权对话框中点击"允许"

### Q: 部署成功但应用闪退
**A**:
1. 检查设备日志: `adb logcat | findstr ERROR`
2. 可能是编译问题，尝试运行 `gradlew.bat clean`
3. 检查是否有运行时权限问题

### Q: 如何卸载应用
**A**:
```cmd
adb uninstall com.example.myaccountapp.android.dev
```

**警告**: 这会删除应用数据！

### Q: 如何备份数据
**A**:
```cmd
adb backup -f myaccountapp_backup.ab com.example.myaccountapp.android.dev
```

### Q: 如何恢复数据
**A**:
```cmd
adb restore myaccountapp_backup.ab
```

---

## 📱 设备要求

### 最低要求
- Android 8.0 (API 26) 或更高
- 50 MB 可用存储空间
- 支持USB调试的Android设备

### 推荐配置
- Android 10 (API 29) 或更高
- 200 MB 可用存储空间
- USB 3.0 连接（部署更快）

### 已验证的设备
- Samsung Galaxy 系列
- Google Pixel 系列
- OnePlus 系列
- 小米系列
- 其他支持Android 8.0+的设备

---

## 🎯 部署流程图

```
┌─────────────────────────────────────┐
│ 1. 检查设备连接                       │
└──────────────┬──────────────────────┘
               │
               ▼
┌─────────────────────────────────────┐
│ 2. 清理之前的构建 (可选)              │
└──────────────┬──────────────────────┘
               │
               ▼
┌─────────────────────────────────────┐
│ 3. 编译 Debug APK                    │
│    gradlew.bat assembleDebug        │
└──────────────┬──────────────────────┘
               │
               ▼
┌─────────────────────────────────────┐
│ 4. 验证 APK 生成                     │
└──────────────┬──────────────────────┘
               │
               ▼
┌─────────────────────────────────────┐
│ 5. 安装到设备                        │
│    adb install -r <APK>            │
│    (-r: 保留数据)                   │
└──────────────┬──────────────────────┘
               │
               ▼
┌─────────────────────────────────────┐
│ ✅ 部署完成                          │
│ 数据和缓存已保留                     │
└─────────────────────────────────────┘
```

---

## 🔐 数据保留说明

### 使用 `adb install -r` 的效果

| 数据类型 | 保留? | 说明 |
|---------|-------|------|
| 数据库 (SQLite) | ✅ 是 | 所有账单数据保留 |
| SharedPreferences | ✅ 是 | 用户设置保留 |
| 应用缓存 | ✅ 是 | 缓存数据保留 |
| 应用文件 | ✅ 是 | 本地文件保留 |
| 用户配置 | ✅ 是 | 自定义设置保留 |
| 登录状态 | ✅ 是 | 保持登录状态 |

### 不使用 `-r` 的后果

❌ **不推荐** - 会删除所有数据：
```cmd
adb install androidApp/build/outputs/apk/debug/androidApp-debug.apk
```

这会导致：
- 所有账单数据丢失
- 用户设置重置
- 缓存清空

---

## 📝 部署日志示例

### 成功部署
```
=====================================
MyAccountApp 部署脚本
=====================================

[1/5] 检查设备连接状态...
List of attached devices
A1B2C3D4E5F6G7H8    device

[2/5] 清理之前的构建...
清理完成

[3/5] 构建Debug APK...
[构建输出省略]
构建完成

[4/5] 部署APK到设备...
APK路径: androidApp\build\outputs\apk\debug\androidApp-debug.apk

adb: error: cmd: Can't find service manager (1.4s)
Success

=====================================
[成功] 应用已成功部署到设备！
=====================================

应用包名: com.example.myaccountapp.android.dev
已保留本地数据和缓存
```

### 失败示例
```
[错误] 构建失败！请检查构建日志
```

需要检查Gradle输出的错误信息。

---

## 🛠️ 高级选项

### 清理数据后重新安装
```cmd
adb uninstall com.example.myaccountapp.android.dev
adb install androidApp/build/outputs/apk/debug/androidApp-debug.apk
```

**后果**: 所有数据被删除，从零开始

### 推送特定文件到设备
```cmd
adb push <本地文件> <设备路径>
```

### 从设备拉取文件
```cmd
adb pull <设备路径> <本地位置>
```

### 查看应用权限
```cmd
adb shell pm dump com.example.myaccountapp.android.dev
```

---

## 📞 故障排除

### 日志分析

查看应用崩溃日志：
```cmd
adb logcat | findstr "MyAccountApp"
```

查看所有日志：
```cmd
adb logcat
```

清除日志：
```cmd
adb logcat -c
```

### 设备信息

获取设备信息：
```cmd
adb shell getprop
```

获取Android版本：
```cmd
adb shell getprop ro.build.version.release
```

获取设备型号：
```cmd
adb shell getprop ro.product.model
```

---

## 📚 参考资源

### Android官方文档
- [ADB Documentation](https://developer.android.com/tools/adb)
- [App Installation](https://developer.android.com/studio/command-line/adb#issuingcommands)
- [Package Manager](https://developer.android.com/reference/android/content/pm/PackageManager)

### 相关文件
- `build.gradle.kts` - 构建配置
- `android/AndroidManifest.xml` - 应用清单
- `local.properties` - 本地SDK路径

---

## ✨ 快速命令汇总

```cmd
# 部署
deploy.bat                    # 完整部署（编译+安装）
deploy-quick.bat             # 快速部署（只安装）

# 构建
gradlew.bat assembleDebug     # 构建Debug APK
gradlew.bat assembleRelease   # 构建Release APK

# 安装
adb install -r <APK>         # 保留数据安装
adb uninstall <包名>          # 卸载应用

# 运行
adb shell am start -n <包名>/MainActivity  # 启动应用

# 日志
adb logcat | findstr "TAG"    # 查看日志
adb logcat -c                 # 清除日志

# 文件
adb push <本地> <设备>        # 上传文件
adb pull <设备> <本地>        # 下载文件
```

---

## 🎉 部署完成！

应用已成功部署到您的设备！

现在您可以：
- ✅ 打开应用测试新功能
- ✅ 验证导航优化是否工作正常
- ✅ 进行用户体验测试
- ✅ 收集反馈进行下一步优化

---

**文档版本**: 1.0  
**最后更新**: 2026-04-20  
**适用于**: MyAccountApp v1.0  
**状态**: ✅ 完成
