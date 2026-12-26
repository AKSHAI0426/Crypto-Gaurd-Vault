# Simple database setup with password prompt
Write-Host "`nCryptGuard Vault - Database Setup`n" -ForegroundColor Cyan

$mysqlExe = "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
$setupSql = Join-Path $PSScriptRoot "setup-database.sql"

if (-not (Test-Path $mysqlExe)) {
    Write-Host "[ERROR] MySQL not found" -ForegroundColor Red
    exit 1
}

Write-Host "Enter MySQL root password: " -NoNewline -ForegroundColor Yellow
$password = Read-Host -AsSecureString
$BSTR = [System.Runtime.InteropServices.Marshal]::SecureStringToBSTR($password)
$plainPwd = [System.Runtime.InteropServices.Marshal]::PtrToStringAuto($BSTR)

Write-Host "`nExecuting setup..." -ForegroundColor Yellow

# Use --password flag which is more reliable
$process = Start-Process -FilePath $mysqlExe -ArgumentList "-u","root","-p$plainPwd","<","$setupSql" -NoNewWindow -Wait -PassThru

[Runtime.InteropServices.Marshal]::ZeroFreeBSTR($BSTR)
$plainPwd = $null

if ($process.ExitCode -eq 0) {
    Write-Host "[SUCCESS] Database setup completed!`n" -ForegroundColor Green
    
    # Test the connection
    Write-Host "Verifying..." -ForegroundColor Yellow
    $test = & $mysqlExe -u cryptguard_app -pcryptguard123 -e "SELECT DATABASE();" cryptguard_vault 2>&1
    if ($LASTEXITCODE -eq 0) {
        Write-Host "[SUCCESS] Application user verified!`n" -ForegroundColor Green
        Write-Host "Ready to run: mvn spring-boot:run`n" -ForegroundColor Cyan
    }
} else {
    Write-Host "[ERROR] Setup failed (exit code: $($process.ExitCode))" -ForegroundColor Red
}
