package com.mycompany.martabak.model;

/**
 * Representasi satu item menu (base atau topping) beserta validasi nama dan harga.
 */
public class MenuItem {

    private int id;
    private JenisMenu jenis;
    private Kategori kategori;
    private String nama;
    private int harga;

    public MenuItem() {
    }

    public MenuItem(int id, JenisMenu jenis, Kategori kategori, String nama, int harga) {
        this.id = id;
        this.jenis = jenis;
        this.kategori = kategori;
        this.nama = nama;
        this.harga = harga;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public JenisMenu getJenis() {
        return jenis;
    }

    public void setJenis(JenisMenu jenis) {
        this.jenis = jenis;
    }

    public Kategori getKategori() {
        return kategori;
    }

    public void setKategori(Kategori kategori) {
        this.kategori = kategori;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public int getHarga() {
        return harga;
    }

    public void setHarga(int harga) {
        this.harga = harga;
    }

    /**
     * Mengubah teks harga menjadi bilangan bulat positif.
     * Menerima format polos ({@code 22000}), pemisah titik ({@code 22.000}),
     * atau awalan {@code Rp} beserta spasi ({@code Rp 22.000}, {@code 22 000}).
     */
    public static int parseHarga(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("Harga wajib diisi.");
        }
        String bersih = raw.trim();
        if (bersih.toLowerCase().startsWith("rp")) {
            bersih = bersih.substring(2).trim();
        }
        bersih = bersih.replace(" ", "");
        if (bersih.isEmpty()) {
            throw new IllegalArgumentException("Harga wajib diisi.");
        }

        // Tolak desimal tidak wajar seperti "22.5" sambil menerima pemisah ribuan "22.000"
        if (bersih.contains(".")) {
            if (!bersih.matches("\\d{1,3}(\\.\\d{3})+")) {
                throw new IllegalArgumentException("Format harga tidak valid. Contoh: 22000 atau 22.000");
            }
            bersih = bersih.replace(".", "");
        } else if (!bersih.matches("\\d+")) {
            throw new IllegalArgumentException("Harga harus berupa angka bulat positif, contoh: 22000");
        }

        try {
            int nilai = Integer.parseInt(bersih);
            if (nilai <= 0) {
                throw new IllegalArgumentException("Harga harus lebih dari 0.");
            }
            return nilai;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Nominal harga terlalu besar.");
        }
    }

    /**
     * Validasi nama menu sebelum disimpan ke database.
     */
    public static String validasiNama(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama menu wajib diisi.");
        }
        String trimmed = raw.trim();
        if (trimmed.length() > 50) {
            throw new IllegalArgumentException("Nama menu maksimal 50 karakter.");
        }
        return trimmed;
    }

    @Override
    public String toString() {
        return nama + " (" + FormatRupiah.rp(harga) + ")";
    }
}
