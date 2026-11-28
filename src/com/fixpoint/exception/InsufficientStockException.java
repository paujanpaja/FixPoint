package com.fixpoint.exception;

/**
 * Exception yang dilempar ketika stok sparepart tidak mencukupi.
 */
public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String message) {
        super(message);
    }
}
