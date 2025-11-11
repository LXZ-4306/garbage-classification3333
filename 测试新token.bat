@echo off
chcp 65001 >nul 2>&1
REM 测试新的 ngrok authtoken

echo ========================================
echo  Test New ngrok Authtoken
echo ========================================
echo.

if not exist "ngrok.exe" (
    echo [ERROR] ngrok.exe not found
    pause
    exit /b 1
)

echo [INFO] Current ngrok version:
.\ngrok.exe version

echo.
echo [INFO] Current configuration:
if exist "%LOCALAPPDATA%\ngrok\ngrok.yml" (
    type "%LOCALAPPDATA%\ngrok\ngrok.yml"
) else (
    echo No configuration file found
)

echo.
echo ========================================
echo  Please enter your NEW authtoken
echo ========================================
echo.
echo NOTE: Even if it starts with '34', let's try it
echo.
set /p authtoken="Enter your new authtoken: "

if "%authtoken%"=="" (
    echo [ERROR] Authtoken cannot be empty
    pause
    exit /b 1
)

echo.
echo [INFO] Your authtoken starts with: %authtoken:~0,3%
echo [INFO] Removing old configuration...
Remove-Item "%LOCALAPPDATA%\ngrok\ngrok.yml" -ErrorAction SilentlyContinue

echo.
echo [INFO] Configuring ngrok with new authtoken...
.\ngrok.exe config add-authtoken %authtoken%

if %ERRORLEVEL% EQU 0 (
    echo.
    echo [SUCCESS] Configuration successful!
    echo.
    echo [INFO] Verifying...
    .\ngrok.exe version
    echo.
    echo [INFO] Testing tunnel...
    echo       Press Ctrl+C to stop
    echo.
    .\ngrok.exe http 8081
) else (
    echo.
    echo [ERROR] Configuration failed
    echo.
    echo Possible solutions:
    echo   1. Check if the authtoken is correct
    echo   2. Try logging out and logging back into ngrok dashboard
    echo   3. Try generating a new token
    echo   4. Check your ngrok account type
    echo.
    pause
)

