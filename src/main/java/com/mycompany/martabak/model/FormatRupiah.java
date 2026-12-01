package com.mycompany.martabak.model;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

/**
 * Utility formatting nominal Rupiah dengan pemisah ribuan titik.
 */
public final class FormatRupiah {

    private static final DecimalFormatSymbols ID_SYMBOLS;
    static {
        ID_SYMBOLS = new DecimalFormatSymbols();
        ID_SYMBOLS.setGroupingSeparator('.');
    }

    private FormatRupiah() {
    }

    /**
     * Memformat angka ke bentuk ribuan Indonesia, misalnya {@code 28000 -> "28.000"}.
     */
    public static String angka(int nominal) {
        DecimalFormat df = new DecimalFormat("#,##0", ID_SYMBOLS);
        return df.format(nominal);
    }

    /**
     * Memformat angka dengan awalan "Rp ", misalnya {@code 28000 -> "Rp 28.000"}.
     */
    public static String rp(int nominal) {
        return "Rp " + angka(nominal);
    }
}
