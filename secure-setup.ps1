# CryptGuard Vault - Secure Database Setup
# This script prompts securely for MySQL root password

$ErrorActionPreference = "Stop"

Write-Host "`n==================================================" -ForegroundColor Cyan
Write-Host "    CryptGuard Vault - Secure Database Setup" -ForegroundColor Cyan
Write-Host "==================================================`n" -ForegroundColor Cyan

$mysqlExe = "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"

if (-not (Test-Path $mysqlExe)) {
    Write-Host "[ERROR] MySQL not found at: $mysqlExe" -ForegroundColor Red
    Write-Host "Please update the script with your MySQL installation path." -ForegroundColor Yellow
    exit 1
}

# Prompt for MySQL root password securely
Write-Host "Please enter your MySQL root password:" -ForegroundColor Yellow
$securePassword = Read-Host -AsSecureString

# Convert SecureString to plain text for command execution
$BSTR = [System.Runtime.InteropServices.Marshal]::SecureStringToBSTR($securePassword)
$plainPassword = [System.Runtime.InteropServices.Marshal]::PtrToStringAuto($BSTR)

Write-Host "`nTesting MySQL connection..." -ForegroundColor Yellow

# Test connection first (suppress warnings to stderr)
$testResult = & $mysqlExe -u root "-p$plainPassword" -e "SELECT 'Connection successful' AS Status;" 2>&1 | Where-Object { $_ -notmatch "Warning.*password.*command line" }

$connectionSuccess = $LASTEXITCODE -eq 0

if (-not $connectionSuccess) {
    Write-Host "`n[ERROR] MySQL connection failed!" -ForegroundColor Red
    Write-Host "Error: $testResult" -ForegroundColor Red
    Write-Host "Please verify your MySQL root password and try again." -ForegroundColor Yellow
    # Clear sensitive data
    [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($BSTR)
    $plainPassword = $null
    exit 1
}

Write-Host "[SUCCESS] MySQL connection verified!" -ForegroundColor Green

Write-Host "`nCreating database and user..." -ForegroundColor Yellow

# Execute setup SQL (suppress password warnings)
$sql = @"
CREATE DATABASE IF NOT EXISTS cryptguard_vault CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'cryptguard_app'@'localhost' IDENTIFIED BY 'cryptguard123';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, DROP, INDEX, ALTER, REFERENCES ON cryptguard_vault.* TO 'cryptguard_app'@'localhost';
FLUSH PRIVILEGES;
"@

$setupResult = & $mysqlExe -u root "-p$plainPassword" -e $sql 2>&1 | Where-Object { $_ -notmatch "Warning.*password.*command line" }
$setupSuccess = $LASTEXITCODE -eq 0

if ($setupSuccess) {
    Write-Host "[SUCCESS] Database and user created!" -ForegroundColor Green
    
    # Verify the setup (suppress password warnings)
    Write-Host "`nVerifying setup..." -ForegroundColor Yellow
    $verifyResult = & $mysqlExe -u cryptguard_app -pcryptguard123 -e "USE cryptguard_vault; SELECT DATABASE() AS CurrentDatabase;" 2>&1 | Where-Object { $_ -notmatch "Warning.*password.*command line" }
    $verifySuccess = $LASTEXITCODE -eq 0
    
    if ($verifySuccess) {
        Write-Host "[SUCCESS] Database setup completed successfully!" -ForegroundColor Green
        Write-Host "`nConfiguration:" -ForegroundColor Cyan
        Write-Host "  Database: cryptguard_vault" -ForegroundColor White
        Write-Host "  User: cryptguard_app" -ForegroundColor White
        Write-Host "  Status: Ready" -ForegroundColor Green
        Write-Host "`nYou can now run: mvn spring-boot:run`n" -ForegroundColor Green
    } else {
        Write-Host "[WARNING] Database created but verification failed" -ForegroundColor Yellow
        Write-Host $verifyResult -ForegroundColor Yellow
    }
} else {
    Write-Host "`n[ERROR] Database setup failed!" -ForegroundColor Red
    Write-Host $setupResult -ForegroundColor Red
}

# Clear sensitive data from memory
[Runtime.InteropServices.Marshal]::ZeroFreeBSTR($BSTR)
$plainPassword = $null
$securePassword = $null

Write-Host "`n==================================================" -ForegroundColor Cyan
