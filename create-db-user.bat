@echo off
REM =============================================
REM  Reset MySQL root password + Create app user
REM  Run this as Administrator if needed
REM =============================================
echo.
echo This will create a MySQL user for the Blood Bank app.
echo You must enter your CURRENT MySQL root password when prompted.
echo.

SET MYSQL="C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
SET MYSQLADMIN="C:\Program Files\MySQL\MySQL Server 8.0\bin\mysqladmin.exe"

echo Creating bloodbank app user with password 'bloodbank123'...
echo (This avoids special character issues)
echo.

%MYSQL% -u root -p -e "CREATE USER IF NOT EXISTS 'bloodbank'@'localhost' IDENTIFIED BY 'bloodbank123'; GRANT ALL PRIVILEGES ON bloodbank_db.* TO 'bloodbank'@'localhost'; CREATE DATABASE IF NOT EXISTS bloodbank_db; FLUSH PRIVILEGES; SELECT 'User created successfully!' AS Result;"

echo.
echo Done! Now update application.properties:
echo   spring.datasource.username=bloodbank
echo   spring.datasource.password=bloodbank123
echo.
pause
