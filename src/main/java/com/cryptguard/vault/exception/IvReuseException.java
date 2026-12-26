package com.cryptguard.vault.exception;

public class IvReuseException extends RuntimeException {

    public IvReuseException(String message) {
        super(message);
    }
}
