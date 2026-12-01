package com.mycompany.martabak.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.StringJoiner;

/**
 * Satu item martabak di dalam pesanan: base, daftar topping opsional, dan catatan item.
 */
public class ItemPesanan {

    private int noItem;
    private Kategori kategori;
    private MenuItem base;
    private final List<MenuItem> toppings = new ArrayList<>();
    private String catatan;

    public ItemPesanan() {
    }

    public ItemPesanan(int noItem, Kategori kategori, MenuItem base, List<MenuItem> toppings, String catatan) {
        this.noItem = noItem;
        this.kategori = kategori;
        this.base = base;
        if (toppings != null) {
            this.toppings.addAll(toppings);
        }
        this.catatan = (catatan == null || catatan.trim().isEmpty()) ? null : catatan.trim();
    }

    public int getNoItem() {
        return noItem;
    }

    public void setNoItem(int noItem) {
        this.noItem = noItem;
    }

    public Kategori getKategori() {
        return kategori;
    }

    public void setKategori(Kategori kategori) {
        this.kategori = kategori;
    }

    public MenuItem getBase() {
        return base;
    }

    public void setBase(MenuItem base) {
        this.base = base;
    }

    public List<MenuItem> getToppings() {
        return Collections.unmodifiableList(toppings);
    }

    public void addTopping(MenuItem topping) {
        if (topping != null) {
            toppings.add(topping);
        }
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = (catatan == null || catatan.trim().isEmpty()) ? null : catatan.trim();
    }

    /**
     * Menghitung harga total item ini (harga base ditambah seluruh topping).
     */
    public int getHarga() {
        int total = base != null ? base.getHarga() : 0;
        for (MenuItem t : toppings) {
            total += t.getHarga();
        }
        return total;
    }

    /**
     * Mengembalikan daftar nama topping dipisah koma, atau {@code "-"} bila tanpa topping.
     */
    public String getRingkasanTopping() {
        if (toppings.isEmpty()) {
            return "-";
        }
        StringJoiner joiner = new StringJoiner(", ");
        for (MenuItem t : toppings) {
            joiner.add(t.getNama());
        }
        return joiner.toString();
    }
}
