@echo off
chcp 936 >nul
REM 垃圾分类游戏 - Docker快速启动脚本（Windows GBK编码版本）

echo ========================================
echo  垃圾分类游戏 - Docker部署
echo ========================================
echo.

REM 检查Docker是否安装
where docker >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo [错误] 未安装Docker，请先安装Docker Desktop
    pause
    exit /b 1
)

REM 检查Docker Compose是否安装
where docker-compose >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo [错误] 未安装Docker Compose，请先安装Docker Desktop
    pause
    exit /b 1
)

REM 检查是否存在docker-compose.yml
if not exist "docker-compose.yml" (
    echo [错误] 未找到docker-compose.yml文件
    pause
    exit /b 1
)

REM 提示修改密码
echo.
echo [警告] 重要提示：
echo    请确保已修改 docker-compose.yml 中的数据库密码！
echo.
set /p answer="是否已修改密码？(y/n): "

if /i not "%answer%"=="y" (
    echo 请先修改 docker-compose.yml 中的密码，然后再运行此脚本
    pause
    exit /b 1
)

REM 构建并启动服务
echo.
echo [信息] 正在构建镜像...
docker-compose build

echo.
echo [信息] 正在启动服务...
docker-compose up -d

REM 等待服务启动
echo.
echo [信息] 等待服务启动...
timeout /t 10 /nobreak >nul

REM 检查服务状态
echo.
echo [信息] 服务状态：
docker-compose ps

echo.
echo ========================================
echo [成功] 部署完成！
echo ========================================
echo.
echo 访问地址: http://localhost:8081
echo.
echo 常用命令：
echo   查看日志:    docker-compose logs -f
echo   停止服务:    docker-compose down
echo   重启服务:    docker-compose restart
echo   查看状态:    docker-compose ps
echo.
echo [注意] 请记得初始化数据库数据！
echo        参考文档: 数据库使用说明.md
echo.

pause

