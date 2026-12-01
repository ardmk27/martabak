package com.mycompany.martabak.model;

/**
 * Satu baris ringkasan pesanan selesai untuk tampilan halaman Riwayat.
 */
public class RiwayatBaris {

    private final int idPesanan;
    private final String waktu;
    private final String namaPelanggan;
    private final String ringkasanPesanan;
    private final int total;

    public RiwayatBaris(int idPesanan, String waktu, String namaPelanggan, String ringkasanPesanan, int total) {
        this.idPesanan = idPesanan;
        this.waktu = waktu;
        this.namaPelanggan = namaPelanggan;
        this.ringkasanPesanan = (ringkasanPesanan == null || ringkasanPesanan.isEmpty()) ? "-" : ringkasanPesanan;
        this.total = total;
    }

    public int getIdPesanan() {
        return idPesanan;
    }

    public String getWaktu() {
        return waktu;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public String getRingkasanPesanan() {
        return ringkasanPesanan;
    }

    public int getTotal() {
        return total;
    }
}
