@echo off
REM CryptGuard Vault - Database Setup Batch Script
echo ============================================
echo CryptGuard Vault - Database Setup
echo ============================================
echo.
echo This will create the database and user for CryptGuard Vault.
echo You will be prompted for your MySQL root password.
echo.
pause

set MYSQL_BIN="C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
set SETUP_SQL="%~dp0setup-database.sql"

if not exist %MYSQL_BIN% (
    echo ERROR: MySQL not found at %MYSQL_BIN%
    echo Please update this script with your MySQL installation path.
    pause
    exit /b 1
)

if not exist %SETUP_SQL% (
    echo ERROR: setup-database.sql not found
    pause
    exit /b 1
)

echo Running database setup...
echo.
%MYSQL_BIN% -u root -p < %SETUP_SQL%

if %ERRORLEVEL% EQU 0 (
    echo.
    echo [SUCCESS] Database setup completed!
    echo.
    echo Database: cryptguard_vault
    echo User: cryptguard_app  
    echo Password: cryptguard123
    echo.
    echo You can now run: mvn spring-boot:run
) else (
    echo.
    echo [ERROR] Database setup failed!
    echo Please check your MySQL root password and try again.
)
echo.
pause
