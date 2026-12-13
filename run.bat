@echo off
cd /d "%~dp0"
if not exist "out\production\skillswap" mkdir "out\production\skillswap"
javac -encoding UTF-8 -sourcepath "src" -cp "lib\mysql-connector-j-8.3.0.jar" -d "out\production\skillswap" "src\com\skillswap\ui\LoginForm.java"
if errorlevel 1 (
    echo Build failed. Check the compiler errors above.
    pause
    exit /b 1
)
set "CP=out\production\skillswap;lib\mysql-connector-j-8.3.0.jar"
java -cp "%CP%" com.skillswap.ui.LoginForm
