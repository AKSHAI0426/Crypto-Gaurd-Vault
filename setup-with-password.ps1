# CryptGuard Vault - Interactive Database Setup
# Run this script: .\setup-with-password.ps1 -Password "your_mysql_root_password"

param(
    [Parameter(Mandatory=$true)]
    [string]$Password
)

Write-Host "`nCryptGuard Vault - Database Setup" -ForegroundColor Cyan
Write-Host "====================================`n" -ForegroundColor Cyan

$mysqlExe = "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"

if (-not (Test-Path $mysqlExe)) {
    Write-Host "[ERROR] MySQL not found at $mysqlExe" -ForegroundColor Red
    exit 1
}

Write-Host "Creating database and user..." -ForegroundColor Yellow

$sql = @"
CREATE DATABASE IF NOT EXISTS cryptguard_vault CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'cryptguard_app'@'localhost' IDENTIFIED BY 'cryptguard123';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, DROP, INDEX, ALTER, REFERENCES ON cryptguard_vault.* TO 'cryptguard_app'@'localhost';
FLUSH PRIVILEGES;
USE cryptguard_vault;
SELECT 'Database setup completed successfully!' AS Status;
"@

$result = & $mysqlExe -u root "-p$Password" -e $sql 2>&1

if ($LASTEXITCODE -eq 0) {
    Write-Host "`n[SUCCESS] Database setup completed!`n" -ForegroundColor Green
    Write-Host "Database: cryptguard_vault" -ForegroundColor Cyan
    Write-Host "User: cryptguard_app" -ForegroundColor Cyan
    Write-Host "Password: cryptguard123`n" -ForegroundColor Cyan
    Write-Host "You can now run: mvn spring-boot:run`n" -ForegroundColor Green
} else {
    Write-Host "`n[ERROR] Database setup failed!`n" -ForegroundColor Red
    Write-Host $result -ForegroundColor Red
    Write-Host "`nPlease check your MySQL root password and try again.`n" -ForegroundColor Yellow
    exit 1
}
