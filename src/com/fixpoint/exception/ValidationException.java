package com.fixpoint.exception;

/**
 * Exception yang dilempar ketika validasi input gagal.
 */
public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}
