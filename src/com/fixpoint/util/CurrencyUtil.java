package com.fixpoint.util;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Utilitas pemformatan mata uang Rupiah (IDR).
 */
public final class CurrencyUtil {
    private static final Locale ID_LOCALE = Locale.forLanguageTag("id-ID");

    private CurrencyUtil() {
    }

    public static String formatRupiah(double amount) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(ID_LOCALE);
        nf.setMaximumFractionDigits(0);
        return nf.format(amount);
    }
}
