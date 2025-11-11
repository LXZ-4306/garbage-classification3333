@echo off
chcp 65001 >nul 2>&1
REM 启动本地 Spring Boot 应用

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

REM 检查Maven是否安装（可选）
where mvn >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo [WARN] Maven not found
    echo.
    echo You can:
    echo   1. Start from IntelliJ IDEA (Recommended)
    echo      - Right-click GarbageClassificationApplication.java
    echo      - Select "Run 'GarbageClassificationApplication.main()'"
    echo   2. Use start-local-ide.bat script
    echo   3. Install Maven: https://maven.apache.org/download.cgi
    echo.
    set /p continue="Continue to try starting? (y/n): "
    if /i not "%continue%"=="y" (
        echo.
        echo [INFO] Use IntelliJ IDEA to start the application instead
        echo       Or run: .\start-local-ide.bat
        pause
        exit /b 1
    )
)

REM 检查端口是否被占用
echo [INFO] Checking if port 8081 is available...
netstat -ano | findstr ":8081" >nul 2>&1
if %ERRORLEVEL% EQU 0 (
    echo [WARN] Port 8081 is already in use
    echo [INFO] Application may already be running
    echo [INFO] Try accessing: http://localhost:8081
    echo.
    set /p continue="Continue anyway? (y/n): "
    if /i not "%continue%"=="y" (
        exit /b 1
    )
)

echo.
echo [INFO] Starting Spring Boot application...
echo [INFO] Application will be available at: http://localhost:8081
echo [INFO] Press Ctrl+C to stop the application
echo.
echo ========================================
echo.

REM 使用 Maven 启动（开发环境）
mvn spring-boot:run

REM 或者如果已经打包，可以使用：
REM java -jar target\garbage-classification-0.0.1-SNAPSHOT.jar

pause

