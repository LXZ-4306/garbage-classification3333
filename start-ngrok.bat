@echo off
chcp 65001 >nul 2>&1
REM 使用 ngrok 进行内网穿透

echo ========================================
echo  Ngrok Tunnel Starter
echo ========================================
echo.

REM 检查 ngrok 是否存在
if not exist "ngrok.exe" (
    echo [ERROR] ngrok.exe not found in current directory
    echo.
    echo Please download ngrok from: https://ngrok.com/download
    echo And place ngrok.exe in this directory:
    echo   %CD%
    echo.
    pause
    exit /b 1
)

REM 检查本地应用是否运行
echo [INFO] Checking if local application is running...
netstat -ano | findstr ":8081" >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo [WARN] Port 8081 is not in use
    echo [INFO] Please start the Spring Boot application first!
    echo.
    echo You can:
    echo   1. Run start-local.bat to start the application
    echo   2. Or run: mvn spring-boot:run
    echo   3. Or start from IDE
    echo.
    set /p continue="Continue anyway? (y/n): "
    if /i not "%continue%"=="y" (
        exit /b 1
    )
)

echo.
echo [INFO] Starting ngrok tunnel...
echo [INFO] Local application should be running at: http://localhost:8081
echo [INFO] Public URL will be shown below:
echo.
echo ========================================
echo.

REM 启动 ngrok
ngrok.exe http 8081

pause

