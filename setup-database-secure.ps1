# =====================================================================
# CryptGuard Vault - Secure Database Setup Script
# This script uses MySQL's native password prompt (no password in args)
# =====================================================================

$ErrorActionPreference = "Stop"

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "  CryptGuard Vault - Database Setup" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

# Paths
$mysqlExe = "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$setupSql = Join-Path $projectRoot "setup-database.sql"

# Verify MySQL exists
if (-not (Test-Path $mysqlExe)) {
    Write-Host "[ERROR] MySQL not found at: $mysqlExe" -ForegroundColor Red
    Write-Host "Please update this script with your MySQL installation path." -ForegroundColor Yellow
    exit 1
}

# Verify SQL file exists
if (-not (Test-Path $setupSql)) {
    Write-Host "[ERROR] setup-database.sql not found at: $setupSql" -ForegroundColor Red
    exit 1
}

Write-Host "This script will create:" -ForegroundColor Yellow
Write-Host "  - Database: cryptguard_vault" -ForegroundColor White
Write-Host "  - User: cryptguard_app@localhost" -ForegroundColor White
Write-Host "  - Password: cryptguard123`n" -ForegroundColor White

Write-Host "You will be prompted for your MySQL root password by the MySQL CLI." -ForegroundColor Yellow
Write-Host "The password will NOT be visible and will NOT be stored.`n" -ForegroundColor Yellow

# Use MySQL's native -p flag (prompts for password securely)
Write-Host "Executing setup (enter your MySQL root password when prompted)..." -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

# Call MySQL with -p (no password) - it will prompt interactively
$process = Start-Process -FilePath $mysqlExe `
    -ArgumentList "-u", "root", "-p" `
    -RedirectStandardInput $setupSql `
    -NoNewWindow `
    -Wait `
    -PassThru

Write-Host "`n========================================" -ForegroundColor Cyan

if ($process.ExitCode -eq 0) {
    Write-Host "[SUCCESS] Database setup completed!`n" -ForegroundColor Green
    
    # Verify the application user can connect
    Write-Host "Verifying application user (cryptguard_app)..." -ForegroundColor Yellow
    
    # Test without exposing password in process list - use MySQL prompt
    $testSql = "SELECT USER() AS CurrentUser, DATABASE() AS CurrentDB;"
    $testProcess = Start-Process -FilePath $mysqlExe `
        -ArgumentList "-u", "cryptguard_app", "-p", "-D", "cryptguard_vault", "-e", $testSql `
        -NoNewWindow `
        -Wait `
        -PassThru
    
    if ($testProcess.ExitCode -eq 0) {
        Write-Host "[SUCCESS] Application user verified!`n" -ForegroundColor Green
        Write-Host "Configuration Summary:" -ForegroundColor Cyan
        Write-Host "  Database: cryptguard_vault" -ForegroundColor White
        Write-Host "  User: cryptguard_app" -ForegroundColor White
        Write-Host "  Status: READY`n" -ForegroundColor Green
        
        Write-Host "Next step: Run the application" -ForegroundColor Cyan
        Write-Host "  mvn spring-boot:run`n" -ForegroundColor White
    } else {
        Write-Host "[WARNING] Database created but user verification failed" -ForegroundColor Yellow
        Write-Host "You may need to run the setup again.`n" -ForegroundColor Yellow
    }
} else {
    Write-Host "[ERROR] Database setup failed (exit code: $($process.ExitCode))" -ForegroundColor Red
    Write-Host "Please check:" -ForegroundColor Yellow
    Write-Host "  1. MySQL root password is correct" -ForegroundColor White
    Write-Host "  2. MySQL service is running" -ForegroundColor White
    Write-Host "  3. You have permission to create databases and users`n" -ForegroundColor White
    exit 1
}

Write-Host "========================================`n" -ForegroundColor Cyan
