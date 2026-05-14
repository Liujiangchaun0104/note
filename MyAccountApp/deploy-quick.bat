@echo off
REM 快速部署脚本 - 只安装APK到设备（跳过构建，假设已构建）
REM 适用于多次部署同一版本

setlocal enabledelayedexpansion

echo =====================================
echo MyAccountApp 快速部署脚本
echo =====================================
echo.

set APK_PATH=androidApp\build\outputs\apk\debug\androidApp-debug.apk

REM 检查APK是否存在
if not exist "%APK_PATH%" (
    echo [错误] APK文件不存在: %APK_PATH%
    echo.
    echo 请先运行 deploy.bat 构建应用
    echo 或运行: gradlew.bat assembleDebug
    pause
    exit /b 1
)

echo [1/2] 检查设备连接状态...
adb devices
echo.

echo [2/2] 部署APK到设备...
echo APK路径: %APK_PATH%
echo.

REM 使用adb安装（-r 保留数据和缓存）
adb install -r "%APK_PATH%"

if errorlevel 1 (
    echo.
    echo [错误] 部署失败！
    echo 可能的原因：
    echo - 设备未连接
    echo - 设备没有授予ADB权限
    echo - 设备存储空间不足
    pause
    exit /b 1
)

echo.
echo =====================================
echo [成功] 应用已成功部署到设备！
echo =====================================
echo.
echo 应用包名: com.example.myaccountapp.android.dev
echo 已保留本地数据和缓存
echo.
pause
