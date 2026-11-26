@echo off
chcp 65001 >nul
"D:\Learn\MySQL\MySQL Server 8.0\bin\mysql.exe" -uroot -p123456 --default-character-set=utf8mb4 < "%~dp0sql\schema.sql"
echo 数据库 2024012265 已重置为演示数据
pause
