package com.mycompany.martabak.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Header pesanan beserta daftar {@link ItemPesanan}, perhitungan ongkir/total, dan validasi input.
 */
public class Pesanan {

    public static final int ONGKIR_DELIVERY = Pengambilan.DELIVERY.getOngkirDefault();

    private int idPesanan;
    private String waktu;
    private String namaPelanggan;
    private String noTelepon;
    private Pengambilan pengambilan = Pengambilan.PICK_UP;
    private String alamat;
    private String catatan;
    private boolean selesai;
    private int ongkirTersimpan;
    private int totalTersimpan;
    private final List<ItemPesanan> items = new ArrayList<>();

    public int getIdPesanan() {
        return idPesanan;
    }

    public void setIdPesanan(int idPesanan) {
        this.idPesanan = idPesanan;
    }

    public String getWaktu() {
        return waktu;
    }

    public void setWaktu(String waktu) {
        this.waktu = waktu;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public void setNamaPelanggan(String namaPelanggan) {
        this.namaPelanggan = namaPelanggan;
    }

    public String getNoTelepon() {
        return noTelepon;
    }

    public void setNoTelepon(String noTelepon) {
        this.noTelepon = (noTelepon == null || noTelepon.trim().isEmpty()) ? null : noTelepon.trim();
    }

    public Pengambilan getPengambilan() {
        return pengambilan;
    }

    public void setPengambilan(Pengambilan pengambilan) {
        this.pengambilan = pengambilan != null ? pengambilan : Pengambilan.PICK_UP;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = (alamat == null || alamat.trim().isEmpty()) ? null : alamat.trim();
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = (catatan == null || catatan.trim().isEmpty()) ? null : catatan.trim();
    }

    public boolean isSelesai() {
        return selesai;
    }

    public void setSelesai(boolean selesai) {
        this.selesai = selesai;
    }

    public int getOngkirTersimpan() {
        return ongkirTersimpan;
    }

    public void setOngkirTersimpan(int ongkirTersimpan) {
        this.ongkirTersimpan = ongkirTersimpan;
    }

    public int getTotalTersimpan() {
        return totalTersimpan;
    }

    public void setTotalTersimpan(int totalTersimpan) {
        this.totalTersimpan = totalTersimpan;
    }

    public List<ItemPesanan> getItems() {
        return Collections.unmodifiableList(items);
    }

    public void addItem(ItemPesanan item) {
        if (item != null) {
            item.setNoItem(items.size() + 1);
            items.add(item);
        }
    }

    public void removeItemAt(int index) {
        if (index >= 0 && index < items.size()) {
            items.remove(index);
            for (int i = 0; i < items.size(); i++) {
                items.get(i).setNoItem(i + 1);
            }
        }
    }

    public void clearItems() {
        items.clear();
    }

    /**
     * Menghitung subtotal seluruh item dalam keranjang pesanan.
     */
    public int hitungSubtotal() {
        int sum = 0;
        for (ItemPesanan item : items) {
            sum += item.getHarga();
        }
        return sum;
    }

    /**
     * Menghitung ongkir: 0 bila keranjang kosong atau Pick Up, {@link #ONGKIR_DELIVERY} bila Delivery.
     */
    public int hitungOngkir() {
        if (items.isEmpty()) {
            return 0;
        }
        return pengambilan == Pengambilan.DELIVERY ? ONGKIR_DELIVERY : 0;
    }

    /**
     * Menghitung total akhir (subtotal + ongkir).
     */
    public int hitungTotal() {
        return hitungSubtotal() + hitungOngkir();
    }

    /**
     * Validasi nomor telepon opsional: boleh kosong, atau 8-15 digit angka bila diisi.
     */
    public static boolean isTeleponValid(String telp) {
        if (telp == null || telp.trim().isEmpty()) {
            return true;
        }
        return telp.trim().matches("\\d{8,15}");
    }

    /**
     * Memvalidasi seluruh data pesanan sebelum disimpan; melempar {@link IllegalArgumentException} bila ada yang tidak valid.
     */
    public void validasiUntukSimpan() {
        if (namaPelanggan == null || namaPelanggan.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama pelanggan wajib diisi.");
        }
        if (namaPelanggan.trim().length() > 100) {
            throw new IllegalArgumentException("Nama pelanggan maksimal 100 karakter.");
        }
        if (!isTeleponValid(noTelepon)) {
            throw new IllegalArgumentException("Nomor telepon harus berupa 8-15 digit angka.");
        }
        if (items.isEmpty()) {
            throw new IllegalArgumentException("Tambahkan minimal satu martabak ke keranjang.");
        }
        if (pengambilan == Pengambilan.DELIVERY && (alamat == null || alamat.trim().isEmpty())) {
            throw new IllegalArgumentException("Alamat wajib diisi untuk pengambilan Delivery.");
        }
    }
}
