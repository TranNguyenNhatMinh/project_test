package com.vibe.exception;

public class AuthException extends RuntimeException {

    public enum Code {
        INVALID_CREDENTIALS, ACCOUNT_DISABLED, EMAIL_TAKEN, USERNAME_TAKEN, WEAK_PASSWORD
    }

    private final Code code;

    public AuthException(Code code, String message) {
        super(message);
        this.code = code;
    }

    public Code getCode() { return code; }
}
