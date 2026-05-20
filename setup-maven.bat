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
    echo Maven not found. Downloading using PowerShell...
    powershell -Command "& {
        $url = 'https://downloads.apache.org/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.zip'
        $dest = 'C:\apache-maven-3.9.6-bin.zip'
        $mvnDir = 'C:\apache-maven-3.9.6'
        Write-Host 'Downloading Maven 3.9.6...'
        Invoke-WebRequest -Uri $url -OutFile $dest
        Write-Host 'Extracting...'
        Expand-Archive -Path $dest -DestinationPath 'C:\' -Force
        Write-Host 'Adding to PATH...'
        [Environment]::SetEnvironmentVariable('PATH', $env:PATH + ';C:\apache-maven-3.9.6\bin', 'Machine')
        Write-Host 'Maven installed! Please restart this terminal and run run.bat again.'
    }"
)

pause
