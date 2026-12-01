package com.mycompany.martabak.model;

/**
 * Metode pengambilan pesanan sesuai kolom enum {@code pengambilan} di database.
 */
public enum Pengambilan {
    PICK_UP("Pick Up", 0),
    DELIVERY("Delivery", 5000);

    private final String label;
    private final int ongkirDefault;

    Pengambilan(String label, int ongkirDefault) {
        this.label = label;
        this.ongkirDefault = ongkirDefault;
    }

    public String getLabel() {
        return label;
    }

    public int getOngkirDefault() {
        return ongkirDefault;
    }

    /**
     * Mengubah label database ({@code "Pick Up"}/{@code "Delivery"}) menjadi enum {@link Pengambilan}.
     */
    public static Pengambilan fromLabel(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Pengambilan tidak boleh null.");
        }
        String normalized = value.trim();
        for (Pengambilan p : values()) {
            if (p.label.equalsIgnoreCase(normalized)) {
                return p;
            }
        }
        throw new IllegalArgumentException("Pengambilan tidak dikenal: " + value);
    }
}
