package com.fixpoint.util;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Utilitas pemformatan tanggal dan waktu.
 */
public final class DateUtil {
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private DateUtil() {
    }

    public static String formatDate(LocalDate date) {
        return date == null ? "-" : date.format(DATE_FMT);
    }

    public static String formatDateTime(LocalDateTime dt) {
        return dt == null ? "-" : dt.format(DATETIME_FMT);
    }

    public static String formatTimestamp(Timestamp ts) {
        if (ts == null) {
            return "-";
        }
        return ts.toLocalDateTime().format(DATETIME_FMT);
    }
}
