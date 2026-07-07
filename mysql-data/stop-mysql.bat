@echo off
chcp 65001 >nul
echo ========================================
echo   停止 MySQL 数据库（推荐系统）
echo ========================================

"C:\Program Files\MySQL\MySQL Server 8.4\bin\mysqladmin.exe" -u root -p123456 -h 127.0.0.1 -P 3306 shutdown >nul 2>&1

if %errorlevel% equ 0 (
    echo MySQL 已停止。
) else (
    echo MySQL 可能未在运行，或已停止。
)
pause
