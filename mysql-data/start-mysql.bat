@echo off
chcp 65001 >nul
echo ========================================
echo   启动 MySQL 数据库（推荐系统）
echo ========================================

:: 检查是否已经在运行
"C:\Program Files\MySQL\MySQL Server 8.4\bin\mysqladmin.exe" -u root -p123456 -h 127.0.0.1 -P 3306 ping >nul 2>&1
if %errorlevel% equ 0 (
    echo MySQL 已在运行中，无需重复启动。
    pause
    exit /b
)

echo 正在启动 MySQL...
start "MySQL-Recommend" /MIN "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysqld.exe" --defaults-file="%~dp0my.ini"

:: 等待启动
timeout /t 3 /nobreak >nul

:: 验证启动
"C:\Program Files\MySQL\MySQL Server 8.4\bin\mysqladmin.exe" -u root -p123456 -h 127.0.0.1 -P 3306 ping >nul 2>&1
if %errorlevel% equ 0 (
    echo MySQL 启动成功！端口: 3306，数据库: recommend_db
) else (
    echo MySQL 启动失败，请检查日志。
)
pause
