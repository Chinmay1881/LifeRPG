@echo off
cd /d "%~dp0"
set MYSQL="C:\Program Files\MySQL\MySQL Server 9.7\bin\mysql.exe"
if not exist %MYSQL% set MYSQL=mysql

echo Creating life_rpg database and tables...
%MYSQL% -u root -psandalwood390 < sql\schema.sql
if errorlevel 1 (
    echo Schema import failed. Is MySQL running?
    exit /b 1
)
echo Done. Database life_rpg is ready.
