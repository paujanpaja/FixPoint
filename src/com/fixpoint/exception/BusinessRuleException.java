package com.fixpoint.exception;

/**
 * Exception yang dilempar ketika aturan bisnis sistem dilanggar.
 */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
