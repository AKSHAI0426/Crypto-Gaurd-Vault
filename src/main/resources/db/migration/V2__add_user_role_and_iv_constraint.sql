-- =====================================================================
-- CryptGuard Vault - V2 RBAC Role & IV Uniqueness Constraint
-- =====================================================================

ALTER TABLE users
    ADD COLUMN role VARCHAR(30) NOT NULL DEFAULT 'ROLE_USER' AFTER password_hash,
    ADD CONSTRAINT chk_users_role CHECK (role IN ('ROLE_USER', 'ROLE_ADMIN'));

-- Enforce at the database layer that a user cannot reuse the same AES-GCM IV
-- across multiple vault records encrypted with the same master key.
ALTER TABLE vault_entries
    ADD CONSTRAINT uk_vault_entries_user_iv UNIQUE (user_id, encryption_iv);
