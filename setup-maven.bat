@echo off
REM ============================================
REM Setup Maven Wrapper for AI Blood Bank
REM ============================================

echo Setting up Maven Wrapper...

REM Check Java
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Java not found! Install Java 21+ first.
    pause
    exit /b 1
)

echo [OK] Java found.

REM Try to download Maven if not present
where mvn >nul 2>&1
if %errorlevel% == 0 (
    echo [OK] Maven already installed!
    echo Generating Maven Wrapper...
    mvn wrapper:wrapper -Dmaven=3.9.6
    echo Done! You can now use: mvnw.cmd spring-boot:run
) else (
    echo Maven not found. Using Windsurf Maven installation...
    echo Maven can be accessed via the Windsurf extension.
    echo Please run run.bat to start the application.
)

pause
