@echo off
REM 部署脚本 - 编译并使用adb部署到连接的设备
REM 使用 adb install -r 命令升级安装（保留数据）

setlocal enabledelayedexpansion

echo =====================================
echo MyAccountApp 部署脚本
echo =====================================
echo.

REM 1. 检查设备是否连接
echo [1/5] 检查设备连接状态...
adb devices
echo.

REM 2. 清理之前的构建
echo [2/5] 清理之前的构建...
call gradlew.bat clean --no-daemon > nul 2>&1
echo 清理完成
echo.

REM 3. 构建APK
echo [3/5] 构建Debug APK (这可能需要2-5分钟)...
call gradlew.bat assembleDebug --no-daemon
if errorlevel 1 (
    echo.
    echo [错误] 构建失败！请检查构建日志
    pause
    exit /b 1
)
echo 构建完成
echo.

REM 4. 获取APK路径
set APK_PATH=androidApp\build\outputs\apk\debug\androidApp-debug.apk

REM 检查APK是否存在
if not exist "%APK_PATH%" (
    echo [错误] APK文件不存在: %APK_PATH%
    echo 构建可能失败，请检查上面的日志
    pause
    exit /b 1
)

echo [4/5] 部署APK到设备...
echo APK路径: %APK_PATH%
echo.

REM 5. 使用adb安装（-r 保留数据和缓存）
adb install -r "%APK_PATH%"
if errorlevel 1 (
    echo.
    echo [错误] 部署失败！请检查设备连接状态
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
