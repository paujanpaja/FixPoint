package com.fixpoint.util;

import com.fixpoint.exception.ValidationException;
import java.util.regex.Pattern;

/**
 * Utilitas validasi input pengguna sebelum diproses ke database.
 */
public final class ValidationUtil {
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[0-9+\\-\\s]{8,20}$");

    private ValidationUtil() {
    }

    public static String requireNonEmpty(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " wajib diisi.");
        }
        return value.trim();
    }

    public static void validatePhone(String phone, String fieldName) {
        String cleaned = requireNonEmpty(phone, fieldName);
        if (!PHONE_PATTERN.matcher(cleaned).matches()) {
            throw new ValidationException(fieldName + " harus berupa nomor telepon yang valid (8-20 digit).");
        }
    }

    public static void validateOptionalEmail(String email) {
        if (email != null && !email.trim().isEmpty()) {
            if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
                throw new ValidationException("Format email tidak valid.");
            }
        }
    }

    public static double parsePositiveDouble(String text, String fieldName, boolean allowZero) {
        String cleaned = requireNonEmpty(text, fieldName).replace(".", "").replace(",", ".");
        try {
            double val = Double.parseDouble(cleaned);
            if (allowZero ? val < 0 : val <= 0) {
                throw new ValidationException(fieldName + (allowZero ? " tidak boleh negatif." : " harus lebih dari 0."));
            }
            return val;
        } catch (NumberFormatException e) {
            throw new ValidationException(fieldName + " harus berupa angka yang valid.");
        }
    }

    public static int parsePositiveInt(String text, String fieldName, boolean allowZero) {
        String cleaned = requireNonEmpty(text, fieldName);
        try {
            int val = Integer.parseInt(cleaned);
            if (allowZero ? val < 0 : val <= 0) {
                throw new ValidationException(fieldName + (allowZero ? " tidak boleh negatif." : " harus lebih dari 0."));
            }
            return val;
        } catch (NumberFormatException e) {
            throw new ValidationException(fieldName + " harus berupa bilangan bulat yang valid.");
        }
    }

    public static void validateFiniteAmount(double value, String fieldName, boolean allowZero) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            throw new ValidationException(fieldName + " harus berupa angka yang valid.");
        }
        if (allowZero ? value < 0 : value <= 0) {
            throw new ValidationException(fieldName + (allowZero ? " tidak boleh negatif." : " harus lebih dari 0."));
        }
    }
}
