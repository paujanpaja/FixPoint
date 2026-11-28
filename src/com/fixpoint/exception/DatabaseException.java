package com.fixpoint.exception;

/**
 * Exception yang dilempar ketika terjadi kesalahan pada operasi database.
 */
public class DatabaseException extends RuntimeException {
    public DatabaseException(String message) {
        super(message);
    }

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
