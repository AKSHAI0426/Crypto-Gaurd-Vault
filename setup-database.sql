-- =====================================================================
-- CryptGuard Vault - Database and User Setup Script
-- Run this as MySQL root user BEFORE first startup
-- =====================================================================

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
