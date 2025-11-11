@echo off
chcp 65001 >nul 2>&1
REM 启动本地应用（使用IDE或JAR方式）

echo ========================================
echo  Starting Local Application
echo ========================================
echo.

REM 检查Java是否安装
where java >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Java not found. Please install Java 17+
    echo.
    echo Download from: https://www.oracle.com/java/technologies/downloads/
    pause
    exit /b 1
)

REM 检查端口是否被占用
echo [INFO] Checking if port 8081 is available...
netstat -ano | findstr ":8081" >nul 2>&1
if %ERRORLEVEL% EQU 0 (
    echo [INFO] Port 8081 is already in use
    echo [INFO] Application may already be running
    echo [INFO] Try accessing: http://localhost:8081
    echo.
    set /p continue="Continue anyway? (y/n): "
    if /i not "%continue%"=="y" (
        exit /b 1
    )
)

echo.
echo ========================================
echo  Please choose a method to start:
echo ========================================
echo.
echo [1] Start from IntelliJ IDEA (Recommended)
echo [2] Start using JAR file (if already built)
echo [3] Exit
echo.
set /p choice="Enter choice (1/2/3): "

if "%choice%"=="1" goto IDE
if "%choice%"=="2" goto JAR
if "%choice%"=="3" exit /b 0

echo [ERROR] Invalid choice
pause
exit /b 1

:IDE
echo.
echo [INFO] Method 1: Start from IntelliJ IDEA
echo.
echo Please:
echo   1. Open IntelliJ IDEA
echo   2. Open this project: %CD%
echo   3. Find GarbageClassificationApplication.java
echo   4. Right-click and select "Run 'GarbageClassificationApplication.main()'"
echo   5. Wait for application to start
echo   6. Check: http://localhost:8081
echo.
echo Press any key when application is running...
pause >nul
goto CHECK

:JAR
echo.
echo [INFO] Method 2: Start using JAR file
echo.

REM 检查JAR文件是否存在
if not exist "target\garbage-classification-0.0.1-SNAPSHOT.jar" (
    echo [ERROR] JAR file not found
    echo.
    echo You need to build the project first:
    echo   Option 1: Use IntelliJ IDEA - Build -> Build Project
    echo   Option 2: Install Maven and run: mvn clean package
    echo.
    pause
    exit /b 1
)

echo [INFO] Found JAR file
echo [INFO] Starting application...
echo [INFO] Application will be available at: http://localhost:8081
echo [INFO] Press Ctrl+C to stop
echo.
echo ========================================
echo.

java -jar target\garbage-classification-0.0.1-SNAPSHOT.jar
goto END

:CHECK
echo.
echo [INFO] Checking if application is running...
timeout /t 3 /nobreak >nul

curl -s http://localhost:8081/api/health >nul 2>&1
if %ERRORLEVEL% EQU 0 (
    echo [SUCCESS] Application is running!
    echo [INFO] Access at: http://localhost:8081
) else (
    echo [WARN] Cannot reach application at http://localhost:8081
    echo [INFO] Please make sure application is started
)

:END
echo.
pause

