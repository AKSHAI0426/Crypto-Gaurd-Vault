package com.cryptguard.vault.entity;

public enum SecurityEventType {
    USER_REGISTERED,
    LOGIN_SUCCESS,
    LOGIN_FAILED,
    LOGOUT,
    TOKEN_REFRESHED,
    VAULT_ENTRY_CREATED,
    VAULT_ENTRY_UPDATED,
    VAULT_ENTRY_DELETED,
    FORBIDDEN_ACCESS
}
