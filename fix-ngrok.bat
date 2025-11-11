@echo off
chcp 65001 >nul 2>&1
REM 修复 ngrok Authtoken 配置

echo ========================================
echo  Fix ngrok Authtoken Configuration
echo ========================================
echo.

REM 检查 ngrok 是否存在
if not exist "ngrok.exe" (
    echo [ERROR] ngrok.exe not found in current directory
    echo.
    echo Please download ngrok from: https://ngrok.com/download
    echo And place ngrok.exe in this directory
    pause
    exit /b 1
)

echo [INFO] Current ngrok version:
.\ngrok.exe version

echo.
echo ========================================
echo  Step 1: Get your authtoken
echo ========================================
echo.
echo Please:
echo   1. Open: https://dashboard.ngrok.com/get-started/your-authtoken
echo   2. Login to your ngrok account
echo   3. Copy your authtoken (should start with '2' and be long string)
echo.
echo NOTE: If your authtoken starts with 'cr_', it's an old format.
echo       You need to get a new one from the dashboard.
echo.
pause

echo.
echo ========================================
echo  Step 2: Enter your authtoken
echo ========================================
echo.
set /p authtoken="Enter your authtoken: "

if "%authtoken%"=="" (
    echo [ERROR] Authtoken cannot be empty
    pause
    exit /b 1
)

REM 检查格式
echo %authtoken% | findstr "^2" >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [WARNING] Authtoken should start with '2'
    echo           Your authtoken starts with: %authtoken:~0,3%
    echo.
    echo If it starts with 'cr_', it's an old format and won't work.
    echo Please get a new authtoken from the dashboard.
    echo.
    set /p continue="Continue anyway? (y/n): "
    if /i not "%continue%"=="y" (
        exit /b 1
    )
)

echo.
echo ========================================
echo  Step 3: Configuring ngrok
echo ========================================
echo.

REM 删除旧配置（可选）
echo [INFO] Removing old configuration...
Remove-Item "$env:LOCALAPPDATA\ngrok\ngrok.yml" -ErrorAction SilentlyContinue

REM 设置新的 authtoken
echo [INFO] Setting new authtoken...
.\ngrok.exe config add-authtoken %authtoken%

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [ERROR] Failed to configure authtoken
    echo.
    echo Please check:
    echo   1. Authtoken is correct
    echo   2. ngrok.exe is the latest version
    echo   3. Try manually: .\ngrok.exe config add-authtoken YOUR_TOKEN
    pause
    exit /b 1
)

echo.
echo [SUCCESS] Authtoken configured successfully!
echo.

REM 验证配置
echo ========================================
echo  Step 4: Verifying configuration
echo ========================================
echo.

echo [INFO] Checking ngrok version...
.\ngrok.exe version

echo.
echo ========================================
echo  Configuration completed!
echo ========================================
echo.
echo You can now run:
echo   .\start-ngrok.bat
echo   or
echo   .\ngrok.exe http 8081
echo.
echo ========================================
echo.
pause

