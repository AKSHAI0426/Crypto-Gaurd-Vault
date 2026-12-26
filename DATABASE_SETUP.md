# CryptGuard Vault - Database Setup Guide

## Issue Identified

The application was failing to start because:
1. Environment variables in `.env` were commented out
2. Spring Boot could not resolve `${DB_URL}` and was passing it literally to the JDBC driver
3. Database and user may not exist in MySQL

## Solution

### Step 1: Create Database and User

Run the following commands in MySQL as root user:

**Option A: Using MySQL Command Line Client**
```bash
# Open MySQL Command Line Client or run:
"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p

# Then execute these SQL commands:
```

```sql
-- Create the database
CREATE DATABASE IF NOT EXISTS cryptguard_vault
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- Create the application user
CREATE USER IF NOT EXISTS 'cryptguard_app'@'localhost' IDENTIFIED BY 'cryptguard123';

-- Grant necessary privileges
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, DROP, INDEX, ALTER, REFERENCES
    ON cryptguard_vault.*
    TO 'cryptguard_app'@'localhost';

-- Apply changes
FLUSH PRIVILEGES;

-- Verify
USE cryptguard_vault;
SELECT 'Database setup completed successfully!' AS Status;
```

**Option B: Using the provided SQL script**
```powershell
# Run from PowerShell:
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p -e "source c:\Users\Akshai Kannaa\OneDrive\Desktop\Crypto Gaurd Vault\setup-database.sql"
```

### Step 2: Verify .env Configuration

The `.env` file has been updated with the following credentials:

```properties
DB_URL=jdbc:mysql://localhost:3306/cryptguard_vault?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8
DB_USERNAME=cryptguard_app
DB_PASSWORD=cryptguard123
JWT_SECRET=TYUcCszIozO8RF3vj6M4x/Qm2SF0r2X44k8OGOj6If6x0dibDJJZpB4yP9DPRGih
JWT_ISSUER=cryptguard-vault
JWT_ACCESS_EXPIRATION_MS=900000
JWT_REFRESH_EXPIRATION_MS=604800000
SESSION_TIMEOUT_MS=604800000
APP_CORS_ALLOWED_ORIGINS=http://localhost:5500,http://127.0.0.1:5500,http://localhost:3000
CRYPTO_KDF_ITERATIONS=600000
SERVER_PORT=8080
```

**Important:** If you want to use different credentials, update:
- `DB_USERNAME` - your MySQL username
- `DB_PASSWORD` - your MySQL password
- Ensure the database `cryptguard_vault` exists

### Step 3: Test the Application

After database setup, run:
```bash
mvn clean compile
mvn spring-boot:run
```

## Troubleshooting

### If you get "Access denied" error:
- Verify your MySQL credentials in `.env`
- Ensure the user `cryptguard_app` exists and has correct password
- Check that the user has proper permissions on `cryptguard_vault` database

### If you get "Database does not exist":
- Run the CREATE DATABASE command above
- Verify database name matches in `.env` (cryptguard_vault)

### If Flyway migration fails:
- Check that migrations are in: `src/main/resources/db/migration`
- Ensure migration files follow naming convention: `V1__description.sql`
- Verify SQL syntax is compatible with MySQL 8

## What Was Fixed

1. **Uncommented `.env` file**: The database connection properties were commented out
2. **Added all required environment variables**: Spring Boot can now resolve `${DB_URL}`, `${DB_USERNAME}`, and `${DB_PASSWORD}`
3. **Created database setup scripts**: For easy database and user creation
4. **Verified MySQL service**: MySQL80 service is running

## Security Note

**NEVER commit the `.env` file to version control.** It is already in `.gitignore`.
