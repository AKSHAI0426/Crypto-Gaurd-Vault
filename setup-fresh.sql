-- Fresh database setup
DROP USER IF EXISTS 'cryptguard_app'@'localhost';
CREATE DATABASE IF NOT EXISTS cryptguard_vault CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'cryptguard_app'@'localhost' IDENTIFIED BY 'cryptguard123';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, DROP, INDEX, ALTER, REFERENCES ON cryptguard_vault.* TO 'cryptguard_app'@'localhost';
FLUSH PRIVILEGES;
USE cryptguard_vault;
SELECT 'Setup completed!' AS Status, DATABASE() AS CurrentDatabase;
