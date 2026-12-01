package com.mycompany.martabak.model;

/**
 * Jenis item menu: Base ({@code menu_base}) atau Topping ({@code menu_topping}).
 */
public enum JenisMenu {
    BASE("Base"),
    TOPPING("Topping");

    private final String label;

    JenisMenu(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
