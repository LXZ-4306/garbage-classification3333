@echo off
REM Simple Docker startup script for garbage-classification game

echo ========================================
echo  Docker Deployment Script
echo ========================================
echo.

REM Check Docker
where docker >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Docker not found. Please install Docker Desktop first.
    pause
    exit /b 1
)

REM Check Docker Compose
where docker-compose >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Docker Compose not found. Please install Docker Desktop first.
    pause
    exit /b 1
)

REM Check docker-compose.yml
if not exist "docker-compose.yml" (
    echo ERROR: docker-compose.yml file not found
    pause
    exit /b 1
)

echo WARNING: Please make sure you have modified the database password in docker-compose.yml!
echo.
set /p answer="Have you modified the password? (y/n): "

if /i not "%answer%"=="y" (
    echo Please modify the password in docker-compose.yml first.
    pause
    exit /b 1
)

echo.
echo Building Docker images...
docker-compose build

echo.
echo Starting services...
docker-compose up -d

echo.
echo Waiting for services to start...
timeout /t 10 /nobreak >nul

echo.
echo Service status:
docker-compose ps

echo.
echo ========================================
echo Deployment completed!
echo ========================================
echo.
echo Access URL: http://localhost:8081
echo.
echo Common commands:
echo   View logs:    docker-compose logs -f
echo   Stop:         docker-compose down
echo   Restart:      docker-compose restart
echo   Status:       docker-compose ps
echo.
echo NOTE: Please initialize database data!
echo.

pause

