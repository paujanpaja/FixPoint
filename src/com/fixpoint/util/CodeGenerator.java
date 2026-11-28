package com.fixpoint.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Utilitas pembangkit kode servis unik.
 */
public final class CodeGenerator {
    private static final DateTimeFormatter DATE_PART = DateTimeFormatter.ofPattern("yyyyMMdd");

    private CodeGenerator() {
    }

    /**
     * Menghasilkan kode servis unik dengan format SRV-YYYYMMDD-XXXX.
     */
    public static String generateKodeServis(int sequenceHint) {
        String date = LocalDate.now().format(DATE_PART);
        int suffix = sequenceHint > 0 ? sequenceHint : ThreadLocalRandom.current().nextInt(1000, 9999);
        return String.format("SRV-%s-%04d", date, suffix % 10000);
    }
}
