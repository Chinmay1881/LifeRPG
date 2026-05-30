@echo off
setlocal EnableDelayedExpansion
cd /d "%~dp0"

set "JAR=lib\mysql-connector-j-9.7.0.jar"
if not exist "%JAR%" set "JAR=lib\mysql-connector-j.jar"
if not exist "%JAR%" (
    echo [ERROR] MySQL JDBC jar missing in lib\
    echo Put mysql-connector-j-9.7.0.jar in the lib folder.
    pause
    exit /b 1
)

if not exist "config.properties" (
    echo [ERROR] config.properties missing in %CD%
    echo Copy config.properties.example and set your MySQL password.
    pause
    exit /b 1
)

where javac >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Java JDK not found. Install JDK 17+ and add to PATH.
    pause
    exit /b 1
)

if not exist "build" mkdir build

echo.
echo === Life RPG ===
echo Folder: %CD%
echo.

echo [1/2] Compiling...
javac -encoding UTF-8 -d build -cp "%JAR%" -sourcepath src src\com\liferpg\Main.java 2>compile-errors.txt
if errorlevel 1 (
    echo [ERROR] Compile failed:
    type compile-errors.txt
    pause
    exit /b 1
)
del compile-errors.txt 2>nul

echo [2/2] Starting app...
echo If the window does not appear, check launch-errors.txt
echo.

java -cp "build;%JAR%" com.liferpg.Main 2>launch-errors.txt
set EXITCODE=!ERRORLEVEL!

if exist launch-errors.txt (
    for %%A in (launch-errors.txt) do if %%~zA gtr 0 (
        echo.
        echo [WARN] Java wrote errors:
        type launch-errors.txt
    )
)

if !EXITCODE! neq 0 (
    echo.
    echo [ERROR] App exited with code !EXITCODE!
    pause
    exit /b !EXITCODE!
)

endlocal
