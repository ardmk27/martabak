# Aplikasi Kasir Martabak (Java Swing MVC + MySQL)

Aplikasi desktop kasir Martabak berbasis Java Swing dengan arsitektur **Model - DAO - View - Controller (MVC)** dan koneksi MySQL.

## Struktur Paket

```text
com.mycompany.martabak
├── Martabak.java                 # Entry point aplikasi (Nimbus L&F + Navigator)
├── app/Navigator.java            # Pengelola satu JFrame utama, menu bar tunggal, dan dialog
├── model/                        # Enum, POJO, validasi domain, format Rupiah
├── dao/                          # Interface DAO, Database (db.properties), DaoException
│   └── jdbc/                     # Implementasi JDBC dengan PreparedStatement
├── controller/                   # Controller tiap layar dan dialog
└── view/                         # Form Swing (.java + .form) tanpa SQL/logika bisnis
```

## Cara Menjalankan

1. Pastikan MySQL 8.x berjalan dan impor skema/data awal dari [`database/martabak.sql`](database/martabak.sql).
2. Jika username/password/URL MySQL berbeda dari default (`jdbc:mysql://localhost:3306/martabak`, user `root`, password kosong), salin [`db.properties.example`](db.properties.example) menjadi `db.properties` di folder root project lalu sesuaikan nilainya.
3. Buka project di NetBeans, lalu jalankan **Run Project** (atau `mvn exec:java` / jalankan `com.mycompany.martabak.Martabak`).

## Menjalankan Tes Otomatis (Tanpa Database)

```powershell
mvn test-compile
java -cp "target\test-classes;target\classes" com.mycompany.martabak.MartabakTestRunner
```

## Daftar Cek Manual dengan MySQL Asli

1. **Pesanan & Navigasi (B3, B4)**: Klik tab `Menu`, `Riwayat`, `Pesanan` berulang kali — pastikan hanya ada satu jendela utama dan tidak terbuka jendela ganda.
2. **Tambah Pesanan Pick Up + 7+ Topping (B1)**: Buka `+ Tambah Pesanan`, pilih `Pick Up`, jenis `Manis`, centang lebih dari 6 topping di panel ber-scroll, cek `Subtotal Item` berubah live, klik `+ Tambah Item`, isi nama, kosongkan telepon, klik `Simpan Pesanan`.
3. **Validasi Telepon & Delivery (B10)**: Coba isi telepon huruf atau `< 8` digit (harus ditolak). Pilih `Delivery`, kosongkan alamat (harus ditolak). Isi alamat + telepon valid (8–15 digit), pastikan ongkir `5.000` terhitung dan tersimpan.
4. **Menu Scroll & Tambah Menu (B2)**: Buka layar `Menu`, cek keempat tabel memiliki scrollbar saat item banyak. Klik `+ Tambah Menu` di bawah **Base Manis**, **Topping Manis**, **Base Telor**, dan **Topping Telor** — pastikan tiap tombol masuk ke tabel dan kategori yang benar.
5. **Edit Inline Menu & Format Harga**: Edit salah satu harga di tabel menu dengan format `22.000` (harus tersimpan `22000`). Coba ubah nama menjadi sama dengan item lain di kategori sama (harus ditolak dengan pesan jelas).
6. **Hapus Menu Terpakai (FK 1451)**: Klik kanan -> `Hapus` (atau tombol `Delete`) pada menu yang sudah pernah dipesan — harus muncul pesan ramah bahwa item sudah dipakai di pesanan.
7. **Konfirmasi Status Checkbox (B7)**: Di layar `Pesanan`, centang kolom `Status`, pilih `No` — pesanan harus tetap aktif dan centang kembali kosong.
8. **Detail Read-Only & Konfirmasi Pembayaran (B8, B9)**: Dobel-klik salah satu pesanan aktif -> pastikan semua field pada `Detail Pesanan` tidak bisa diedit. Klik `Bayar` -> pastikan nominal terformat (bukan `00000`) -> klik `Konfirmasi Pembayaran` -> pilih `Yes` -> dialog `Bayar` dan `Detail` tertutup, daftar `Pesanan` refresh.
9. **Riwayat Harian**: Buka layar `Riwayat`, cek tanggal hari ini (dan tanggal `25/11/2026` dari dump awal) — pesanan yang baru dikonfirmasi bayar muncul dan `Total Pendapatan Harian` terjumlah dengan benar.

## Catatan Data Awal (`database/martabak.sql`)

Data dump asli dipertahankan tanpa diubah:
- `menu_base` id `4` (`Red Velvet`) bernilai harga `220`.
- `menu_topping` id `13` (`5 telor ayam`) berada pada kategori `manis` dengan harga `450000`.
