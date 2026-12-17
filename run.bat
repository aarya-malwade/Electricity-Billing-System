echo off
setlocal enabledelayedexpansion
cd /d %~dp0

echo.
echo ============================================================
echo  Electricity Billing System - Build and Run
echo ============================================================
echo.

if not exist "lib\mysql-connector-j-9.7.0.jar" (
    echo ERROR: lib\mysql-connector-j-9.7.0.jar NOT FOUND!
    echo Please check that the MySQL Connector JAR exists in the lib folder.
    echo.
    pause
    exit /b 1
)
echo [OK] MySQL Connector JAR found

echo Compiling source files...
del /q src\*.class 2>nul
javac -cp lib\mysql-connector-j-9.7.0.jar src\*.java
if errorlevel 1 (
    echo ERROR: Compilation failed!
    echo.
    pause
    exit /b 1
)
echo [OK] Compilation successful
echo.
echo Starting application...
echo.

java -cp lib\mysql-connector-j-9.7.0.jar;src\mysql-connector-j-9.7.0.jar;src LoginPage
pause
