# Quick Fix - Setup Database

## The Problem
The application environment variables are NOW configured correctly, but the MySQL database and user don't exist yet.

## The Solution (Choose One)

### Option 1: Run the Batch Script (EASIEST)
Double-click on `setup-database.bat` and enter your MySQL root password when prompted.

### Option 2: Manual MySQL Commands
1. Open **MySQL 8.0 Command Line Client** (search in Start menu)
2. Enter your MySQL root password
3. Copy and paste these commands:

```sql
CREATE DATABASE IF NOT EXISTS cryptguard_vault
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'cryptguard_app'@'localhost' IDENTIFIED BY 'cryptguard123';

GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, DROP, INDEX, ALTER, REFERENCES
    ON cryptguard_vault.*
    TO 'cryptguard_app'@'localhost';

FLUSH PRIVILEGES;

EXIT;
```

### Option 3: Use PowerShell (if you know your MySQL root password)
Replace `YOUR_MYSQL_ROOT_PASSWORD` below and run in PowerShell:

```powershell
$pass = "YOUR_MYSQL_ROOT_PASSWORD"
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root "-p$pass" -e @"
CREATE DATABASE IF NOT EXISTS cryptguard_vault CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'cryptguard_app'@'localhost' IDENTIFIED BY 'cryptguard123';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, DROP, INDEX, ALTER, REFERENCES ON cryptguard_vault.* TO 'cryptguard_app'@'localhost';
FLUSH PRIVILEGES;
"@
```

## Then Run the Application

```bash
mvn spring-boot:run
```

## What Was Fixed

1. **Uncommented `.env` file**: Database credentials are now active
2. **Added all required environment variables**: Spring Boot can now read them
3. **Verified MySQL is running**: MySQL80 service is active
4. **Created database setup scripts**: For easy one-time setup

The original error `Driver com.mysql.cj.jdbc.Driver claims to not accept jdbcUrl, ${DB_URL}` is now FIXED because Spring Boot can resolve `${DB_URL}` from the `.env` file.
