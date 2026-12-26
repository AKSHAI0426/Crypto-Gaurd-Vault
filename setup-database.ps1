# =====================================================================
# CryptGuard Vault - Database Setup PowerShell Script
# =====================================================================

Write-Host "CryptGuard Vault - Database Setup" -ForegroundColor Cyan
Write-Host "====================================`n" -ForegroundColor Cyan

# MySQL paths
$mysqlExe = "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
$setupSql = Join-Path $PSScriptRoot "setup-database.sql"

if (-not (Test-Path $mysqlExe)) {
    Write-Host "ERROR: MySQL not found at $mysqlExe" -ForegroundColor Red
    Write-Host "Please update the script with your MySQL installation path." -ForegroundColor Yellow
    exit 1
}

if (-not (Test-Path $setupSql)) {
    Write-Host "ERROR: setup-database.sql not found" -ForegroundColor Red
    exit 1
}

# Prompt for MySQL root password
$password = Read-Host "Enter MySQL root password" -AsSecureString
$BSTR = [System.Runtime.InteropServices.Marshal]::SecureStringToBSTR($password)
$plainPassword = [System.Runtime.InteropServices.Marshal]::PtrToStringAuto($BSTR)

Write-Host "`nRunning database setup..." -ForegroundColor Yellow

# Execute the SQL script
$output = & $mysqlExe -u root "-p$plainPassword" -e "source $setupSql" 2>&1

if ($LASTEXITCODE -eq 0) {
    Write-Host "`n[SUCCESS] Database setup completed successfully!" -ForegroundColor Green
    Write-Host "`nDatabase: cryptguard_vault" -ForegroundColor Cyan
    Write-Host "User: cryptguard_app" -ForegroundColor Cyan
    Write-Host "Password: cryptguard123" -ForegroundColor Cyan
    Write-Host "`nYou can now run: mvn spring-boot:run" -ForegroundColor Green
} else {
    Write-Host "`n[ERROR] Database setup failed!" -ForegroundColor Red
    Write-Host $output -ForegroundColor Red
    exit 1
}

# Clear sensitive data
[Runtime.InteropServices.Marshal]::ZeroFreeBSTR($BSTR)
$plainPassword = $null
