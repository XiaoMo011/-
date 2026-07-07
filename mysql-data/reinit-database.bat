@echo off
chcp 65001 >nul
echo ========================================
echo   重新初始化推荐系统数据库
echo   警告：这将删除所有现有数据！
echo ========================================
set /p confirm="确认操作？(输入 Y 继续): "
if /i not "%confirm%"=="Y" (
    echo 操作已取消。
    pause
    exit /b
)

echo.
echo 正在重建数据库...
"C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe" -u root -p123456 -h 127.0.0.1 -P 3306 --default-character-set=utf8mb4 -e "DROP DATABASE IF EXISTS recommend_db; CREATE DATABASE recommend_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

echo 正在导入数据...
"C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe" -u root -p123456 -h 127.0.0.1 -P 3306 --default-character-set=utf8mb4 recommend_db < "%~dp0..\data\init.sql"

if %errorlevel% equ 0 (
    echo 数据库初始化完成！
) else (
    echo 初始化失败，请检查错误信息。
)
pause
