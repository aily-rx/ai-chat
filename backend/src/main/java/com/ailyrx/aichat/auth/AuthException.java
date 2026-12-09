package com.ailyrx.aichat.auth;

public class AuthException extends RuntimeException {

    private final int code;
    private final int status;

    public AuthException(int code, int status, String message) {
        super(message);
        this.code = code;
        this.status = status;
    }

    public int getCode() { return code; }
    public int getStatus() { return status; }
}
