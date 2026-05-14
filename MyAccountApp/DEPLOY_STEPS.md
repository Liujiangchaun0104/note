# 📱 部署步骤 - 手动执行指南

**日期**: 2026-04-20  
**应用**: MyAccountApp (串串小记)  
**部署方式**: ADB 部署（保留数据）

---

## ⚡ 快速部署（3步）

### 方式1: 使用脚本部署 (推荐)

#### 步骤1: 打开命令提示符（CMD）
```
按 Win+R，输入 cmd，按 Enter
```

#### 步骤2: 进入项目目录
```cmd
cd C:\Users\Liu\Desktop\chuanchuan_note\MyAccountApp
```

#### 步骤3: 运行部署脚本
```cmd
deploy.bat
```

脚本会自动：
- ✅ 检查设备连接
- ✅ 编译APK (耗时2-5分钟)
- ✅ 保留数据安装到设备

---

## 🔧 详细部署步骤（手动执行）

### 步骤1: 检查ADB连接

**打开命令提示符**，输入：
```cmd
adb devices
```

**预期输出** (✅ 正常):
```
List of attached devices
XXXXXXXXXXXXXXXX    device
```

**如果显示** (❌ 问题):
```
List of attached devices
XXXXXXXXXXXXXXXX    unauthorized
```

**解决**: 在手机上找到"允许USB调试"的确认提示，点击"允许"

---

### 步骤2: 编译APK

**进入项目目录**:
```cmd
cd C:\Users\Liu\Desktop\chuanchuan_note\MyAccountApp
```

**清理之前的构建** (可选但推荐):
```cmd
gradlew.bat clean
```

**构建Debug APK**:
```cmd
gradlew.bat assembleDebug
```

**等待编译完成** (耗时2-5分钟)

**成功标志**:
```
BUILD SUCCESSFUL
```

**生成的APK位置**:
```
androidApp\build\outputs\apk\debug\androidApp-debug.apk
```

---

### 步骤3: 部署到设备

**使用adb安装**（保留数据）:
```cmd
adb install -r androidApp\build\outputs\apk\debug\androidApp-debug.apk
```

**成功标志**:
```
Success
```

---

## ✅ 验证部署

### 检查应用是否安装
```cmd
adb shell pm list packages | findstr myaccountapp
```

**预期输出**:
```
package:com.example.myaccountapp.android.dev
```

### 在设备上查看
- 打开应用抽屉
- 找到 "串串小记" 应用
- 点击打开，验证数据完整

---

## 📋 常见问题速查

| 问题 | 解决方案 |
|------|---------|
| "device not found" | 检查USB线连接，运行 `adb devices` |
| "unauthorized" | 在手机上点击"允许USB调试" |
| "BUILD FAILED" | 检查 Java 和 Gradle 是否安装正确 |
| 编译很慢 | 正常，首次编译可能需要5-10分钟 |
| 应用闪退 | 检查日志：`adb logcat \| findstr MyAccountApp` |

---

## 🎯 一键部署命令

**如果只想复制粘贴，按顺序执行这些命令**:

```cmd
cd C:\Users\Liu\Desktop\chuanchuan_note\MyAccountApp
adb devices
gradlew.bat clean
gradlew.bat assembleDebug
adb install -r androidApp\build\outputs\apk\debug\androidApp-debug.apk
adb shell am start -n com.example.myaccountapp.android.dev/com.example.myaccountapp.android.MainActivity
```

---

## 💾 数据保留确认

### 使用命令
```cmd
adb install -r ...
```

此命令会：
- ✅ **保留** 数据库 (所有账单数据)
- ✅ **保留** 用户设置
- ✅ **保留** 缓存
- ✅ **保留** 应用文件

### 重要提示

❌ **不要** 使用以下方式（会删除数据）:

```cmd
adb uninstall com.example.myaccountapp.android.dev
adb install androidApp\build\outputs\apk\debug\androidApp-debug.apk
```

这会导致所有数据丢失！

---

## 📱 手机设置

### 启用USB调试

1. 打开手机**设置**
2. 进入**关于手机**
3. 滚动到底部，找到**版本号**
4. **连续点击7次版本号**（会弹出"开发者选项已启用"提示）
5. 返回设置
6. 找到**开发者选项**
7. 打开 **USB调试**
8. 如果看到"允许USB调试"提示，点击**允许**

---

## 📊 构建信息

| 属性 | 值 |
|------|-----|
| 应用包名 | com.example.myaccountapp.android.dev |
| 应用名称 | 串串小记 |
| 最小SDK | 26 (Android 8.0) |
| 目标SDK | 34 (Android 14) |
| 版本号 | 1 |
| 版本名称 | 1.0 |

---

## 🚀 部署完成后

### 第一次启动
1. 应用启动时会初始化数据库
2. 首页会显示之前的账单数据（已保留）
3. 所有设置保持不变

### 验证

打开应用，检查：
- ✅ 首页显示账单数据
- ✅ 所有分类正常显示
- ✅ 日历视图工作正常
- ✅ 统计功能正常显示
- ✅ 设置界面正常

---

## 📞 如需帮助

### 查看构建日志
```cmd
cd C:\Users\Liu\Desktop\chuanchuan_note\MyAccountApp
gradlew.bat assembleDebug 2>&1 | tee build-output.log
```

### 查看应用日志
```cmd
adb logcat -s MyAccountApp
```

### 清除应用数据（如有问题）
```cmd
adb shell pm clear com.example.myaccountapp.android.dev
```

❌ **警告**: 这会删除所有数据，谨慎使用！

---

## ✨ 脚本文件说明

### deploy.bat (完整部署)
```cmd
deploy.bat
```
- 清理构建
- 编译APK
- 安装到设备
- **耗时**: 2-5分钟

### deploy-quick.bat (快速部署)
```cmd
deploy-quick.bat
```
- 跳过编译
- 直接安装APK
- **耗时**: 30秒

---

## 🎉 部署成功标志

如果看到以下输出，说明部署成功：

```
=====================================
[成功] 应用已成功部署到设备！
=====================================

应用包名: com.example.myaccountapp.android.dev
已保留本地数据和缓存
```

然后打开手机应用抽屉，找到"串串小记"应用，点击打开！

---

**准备好了吗？** 👇

## 下一步行动

1. ✅ 连接Android设备到电脑
2. ✅ 启用USB调试（参考上面的步骤）
3. ✅ 打开命令提示符
4. ✅ 进入项目目录
5. ✅ 运行 `deploy.bat`
6. ✅ 等待部署完成
7. ✅ 打开应用验证

---

**部署日期**: 2026-04-20  
**应用版本**: 1.0  
**状态**: 准备就绪 ✅
