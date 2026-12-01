package com.mycompany.martabak.model;

/**
 * Kategori martabak sesuai kolom enum {@code kategori} di database.
 */
public enum Kategori {
    MANIS("manis", "Manis"),
    TELOR("telor", "Telor");

    private final String dbValue;
    private final String label;

    Kategori(String dbValue, String label) {
        this.dbValue = dbValue;
        this.label = label;
    }

    public String getDbValue() {
        return dbValue;
    }

    public String getLabel() {
        return label;
    }

    /**
     * Mengubah nilai kolom database ({@code "manis"}/{@code "telor"}) menjadi enum {@link Kategori}.
     */
    public static Kategori fromDbValue(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Kategori tidak boleh null.");
        }
        String normalized = value.trim().toLowerCase();
        for (Kategori k : values()) {
            if (k.dbValue.equals(normalized)) {
                return k;
            }
        }
        throw new IllegalArgumentException("Kategori tidak dikenal: " + value);
    }
}
