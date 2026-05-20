@echo off
REM ============================================
REM AI Blood Bank — Windows Run Script
REM ============================================

echo.
echo  =============================================
echo   AI Blood Bank ^& Student Management System
echo  =============================================
echo.

SET "MVN=C:\Users\HARSHAVARDHANA J M\.windsurf\extensions\oracle.oracle-java-25.0.0-universal\nbcode\java\maven\bin\mvn.cmd"

REM Check system Maven first
where mvn >nul 2>&1
if %errorlevel% == 0 (
    SET "MVN=mvn"
)

echo [*] Starting application with Maven...
echo [*] Make sure MySQL is running and bloodbank_db database exists.
echo [*] Access the app at: http://localhost:8080
echo [*] Login: admin / admin123
echo.

"%MVN%" spring-boot:run -f pom.xml
pause
