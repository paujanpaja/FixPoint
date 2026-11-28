package com.fixpoint.exception;

/**
 * Exception yang dilempar ketika proses autentikasi atau otorisasi gagal.
 */
public class AuthenticationException extends RuntimeException {
    public AuthenticationException(String message) {
        super(message);
    }
}
