# Martabak — Aplikasi Kasir dan Pemesanan Martabak

Aplikasi desktop untuk membantu pengelolaan pesanan martabak custom, mulai dari pencatatan pesanan, pengaturan menu dan harga, hingga pemantauan status pesanan serta rekap pendapatan.

Aplikasi ini dibangun menggunakan **Java Swing** dan **MySQL**. Sistem dirancang untuk mendukung operasional usaha martabak skala kecil yang dikelola oleh satu operator melalui satu perangkat.

---

## Daftar Isi

1. [Masalah yang Disorot](#masalah-yang-disorot)
2. [Tujuan Pengembangan](#tujuan-pengembangan)
3. [Gambaran Fitur](#gambaran-fitur)
4. [Fitur yang Dibuat](#fitur-yang-dibuat)
5. [Alur Aplikasi](#alur-aplikasi)
6. [Struktur Proyek](#struktur-proyek)
7. [Teknologi dan Arsitektur](#teknologi-dan-arsitektur)
8. [Database](#database)

---

## Masalah yang Disorot

### Studi Kasus

Usaha martabak custom skala kecil memiliki proses pemesanan yang cukup beragam. Dalam satu transaksi, pelanggan dapat memesan beberapa martabak dengan jenis, base, topping, dan catatan yang berbeda. Pesanan juga dapat menggunakan metode pengambilan yang berbeda, seperti diambil langsung (*Pick Up*) atau diantar (*Delivery*).

Apabila proses tersebut masih dikelola secara manual, operator dapat menghadapi beberapa kendala berikut:

| No. | Permasalahan | Dampak |
|---:|---|---|
| 1 | Pencatatan pesanan tersebar di berbagai media, seperti chat, kertas, atau ingatan operator. | Pesanan berisiko terlewat dan sulit dipantau. |
| 2 | Detail pesanan custom cukup kompleks karena setiap martabak dapat memiliki pilihan base, topping, dan catatan yang berbeda. | Risiko kesalahan dalam mencatat atau menyiapkan pesanan. |
| 3 | Perhitungan harga dilakukan secara manual. | Perhitungan subtotal, ongkir, dan total pembayaran berisiko keliru. |
| 4 | Status pesanan tidak tercatat secara terpusat. | Operator kesulitan membedakan pesanan yang masih aktif dan yang sudah selesai. |
| 5 | Riwayat transaksi tidak tersimpan dengan rapi. | Pesanan sebelumnya sulit ditelusuri kembali. |
| 6 | Rekap pendapatan dilakukan secara manual. | Proses rekap membutuhkan waktu dan rawan kesalahan hitung. |
| 7 | Daftar menu dan harga tidak dikelola dalam satu tempat. | Perubahan menu atau harga berpotensi menimbulkan ketidakkonsistenan. |
| 8 | Informasi pembayaran disiapkan secara terpisah dari pencatatan pesanan. | Operator perlu memastikan kembali nominal yang harus dibayarkan pelanggan. |

### Solusi yang Ditawarkan

Aplikasi Martabak dikembangkan sebagai sistem pengelolaan pesanan terpusat. Operator dapat mencatat pesanan dalam satu aplikasi, mengatur konfigurasi setiap martabak, memperoleh perhitungan harga secara otomatis, memantau pesanan yang masih aktif, serta melihat riwayat dan rekap pendapatan.

Dengan demikian, proses pencatatan dan pengelolaan transaksi dapat dilakukan secara lebih terstruktur tanpa harus bergantung pada catatan manual yang tersebar.

---

## Tujuan Pengembangan

Aplikasi ini dikembangkan untuk:

- **Memusatkan pencatatan pesanan:** menyediakan satu tempat untuk menyimpan dan mengelola pesanan pelanggan.
- **Mempermudah pemesanan custom:** mendukung beberapa martabak dalam satu transaksi, dengan pilihan base, topping, dan catatan untuk setiap item.
- **Mengotomatisasi perhitungan harga:** menghitung subtotal, biaya pengiriman, dan total pembayaran berdasarkan komponen yang dipilih.
- **Mempermudah pemantauan pesanan:** menampilkan pesanan aktif dan menyediakan mekanisme untuk menyelesaikan pesanan.
- **Menyediakan riwayat transaksi:** menyimpan pesanan yang telah selesai agar dapat ditelusuri kembali berdasarkan tanggal.
- **Mempermudah pengelolaan menu:** memungkinkan operator menambah, mengubah, dan menghapus pilihan menu beserta harganya.

Selain menjadi solusi sederhana untuk kebutuhan operasional, project ini juga merupakan implementasi pembelajaran pengembangan aplikasi desktop menggunakan Java, JDBC, MySQL, serta pemisahan tanggung jawab melalui arsitektur perangkat lunak.

---

## Gambaran Fitur

| Fitur | Deskripsi |
|---|---|
| Pengelolaan Pesanan | Mencatat dan memantau pesanan pelanggan dalam satu halaman. |
| Pemesanan Martabak Custom | Mengatur jenis martabak, base, topping, dan catatan setiap item. |
| Keranjang Pesanan | Menggabungkan beberapa martabak ke dalam satu transaksi. |
| Perhitungan Otomatis | Menghitung subtotal, ongkir, dan total pembayaran. |
| Detail dan Pembayaran | Menampilkan rincian pesanan serta informasi pembayaran. |
| Manajemen Menu | Mengelola pilihan base, topping, dan harga. |
| Riwayat Pesanan | Menampilkan pesanan yang telah selesai berdasarkan tanggal. |
| Rekap Pendapatan | Menghitung total pendapatan harian dari pesanan yang selesai. |

---

## Fitur yang Dibuat

### 1. Pengelolaan Pesanan

Halaman Pesanan merupakan halaman utama yang menampilkan daftar pesanan yang masih aktif.

Informasi yang ditampilkan meliputi nomor pesanan, waktu, nama pelanggan, metode pengambilan, total harga, dan status pesanan.

Operator dapat:

- Melihat daftar pesanan yang belum selesai.
- Membuka detail pesanan dengan memilih baris pesanan.
- Menambahkan pesanan baru melalui tombol **Tambah Pesanan**.
- Memperbarui status pesanan melalui mekanisme penyelesaian yang tersedia pada aplikasi.

Pesanan yang telah diselesaikan tidak lagi ditampilkan sebagai pesanan aktif dan dapat dilihat melalui halaman Riwayat.

### 2. Pemesanan Martabak Custom

Form Tambah Pesanan digunakan untuk mencatat informasi pelanggan dan menyusun martabak yang dipesan.

**Informasi pelanggan:**

- Nama pelanggan.
- Nomor telepon.
- Metode pengambilan: Pick Up atau Delivery.
- Alamat, jika menggunakan Delivery.
- Catatan pesanan.

**Konfigurasi martabak:**

- Memilih jenis martabak, yaitu Manis atau Telor.
- Memilih satu base sesuai jenis martabak.
- Memilih satu atau lebih topping.
- Menambahkan catatan khusus untuk setiap martabak.

Setiap martabak yang telah dikonfigurasi dapat dimasukkan ke dalam keranjang. Operator dapat menambahkan beberapa martabak dengan konfigurasi berbeda dalam satu pesanan.

Keranjang menampilkan ringkasan item yang akan dipesan sebelum transaksi disimpan.

### 3. Perhitungan Harga

Aplikasi menghitung harga pesanan berdasarkan base dan topping yang dipilih.

Perhitungan dilakukan dengan rumus:

```text
Subtotal = Jumlah harga seluruh base dan topping
Ongkir   = Biaya pengiriman sesuai metode pengambilan
Total    = Subtotal + Ongkir
```

Pada konfigurasi awal, biaya pengiriman ditetapkan sebesar **Rp5.000 untuk Delivery** dan **Rp0 untuk Pick Up**.

### 4. Detail Pesanan dan Pembayaran

Halaman Detail Pesanan menampilkan informasi pelanggan, metode pengambilan, alamat jika tersedia, catatan, serta rincian martabak yang dipesan.

Informasi harga ditampilkan dalam bentuk subtotal, ongkir, dan total pembayaran.

Bagian pembayaran menyediakan informasi nominal yang perlu dibayarkan pelanggan melalui dialog pembayaran QRIS. Penyelesaian pesanan dilakukan melalui mekanisme konfirmasi yang tersedia pada aplikasi.

### 5. Manajemen Menu

Halaman Menu digunakan untuk mengelola pilihan base dan topping berdasarkan jenis martabak.

Terdapat empat kelompok menu:

- Base Manis.
- Topping Manis.
- Base Telor.
- Topping Telor.

Operator dapat menambahkan menu baru, mengubah nama dan harga, serta menghapus menu yang belum digunakan dalam transaksi.

Validasi diterapkan pada data menu, termasuk pemeriksaan nama dan harga. Penghapusan menu yang telah digunakan dalam pesanan dibatasi oleh relasi data pada database.

### 6. Riwayat Pesanan

Halaman Riwayat menampilkan pesanan yang telah diselesaikan.

Operator dapat memilih tanggal untuk melihat transaksi pada hari tertentu. Informasi yang ditampilkan mencakup waktu, nama pelanggan, ringkasan pesanan, dan total harga.

### 7. Rekap Pendapatan Harian

Total pendapatan harian dihitung berdasarkan pesanan yang telah selesai pada tanggal yang dipilih. Fitur ini membantu operator melihat ringkasan pemasukan tanpa perlu menjumlahkan transaksi secara manual.

---

## Alur Aplikasi

Alur penggunaan aplikasi secara umum dimulai dari pencatatan pesanan hingga transaksi selesai dan masuk ke riwayat.

```mermaid
flowchart TD
    A([Aplikasi Dibuka]) --> B[Halaman Pesanan]

    B --> C[Tambah Pesanan]
    C --> D[Input Data Pelanggan]
    D --> E{Metode Pengambilan}

    E -->|Pick Up| F[Ongkir Rp0]
    E -->|Delivery| G[Input Alamat dan Ongkir Rp5.000]

    F --> H[Konfigurasi Martabak]
    G --> H

    H --> I[Pilih Jenis, Base, dan Topping]
    I --> J[Tambahkan ke Keranjang]
    J --> K{Tambah Martabak Lagi?}

    K -->|Ya| H
    K -->|Tidak| L[Hitung Total Pesanan]
    L --> M[Simpan Pesanan]
    M --> B

    B --> N[Buka Detail Pesanan]
    N --> O[Proses Pembayaran]
    O --> P[Konfirmasi Penyelesaian]
    P --> Q[Pesanan Masuk Riwayat]

    B --> R[Halaman Menu]
    R --> S[Tambah, Ubah, atau Hapus Menu]

    Q --> T[Riwayat dan Rekap Pendapatan Harian]
```

**Alur operasional:**

1. Operator membuka aplikasi dan melihat daftar pesanan aktif.
2. Ketika menerima pesanan, operator membuka form Tambah Pesanan.
3. Operator mengisi informasi pelanggan dan menentukan metode pengambilan.
4. Operator mengonfigurasi setiap martabak, lalu memasukkannya ke keranjang.
5. Setelah seluruh item selesai ditambahkan, aplikasi menghitung total dan menyimpan pesanan.
6. Pesanan yang tersimpan muncul pada halaman Pesanan.
7. Setelah proses pembayaran dan penyelesaian dilakukan, pesanan masuk ke halaman Riwayat.
8. Pendapatan harian diperbarui berdasarkan transaksi yang telah selesai.

Di luar alur transaksi, operator juga dapat membuka halaman Menu untuk mengelola pilihan martabak dan harganya.

---

## Struktur Proyek

Project menggunakan struktur direktori yang memisahkan kode berdasarkan tanggung jawab masing-masing bagian.

```text
martabak/
├── database/
│   └── martabak.sql
│
├── lib/
│   └── unknown/binary/AbsoluteLayout/SNAPSHOT/
│       └── AbsoluteLayout-SNAPSHOT.jar
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/mycompany/martabak/
│   │   │       ├── Martabak.java
│   │   │       ├── app/
│   │   │       │   └── Navigator.java
│   │   │       ├── model/
│   │   │       ├── dao/
│   │   │       │   └── jdbc/
│   │   │       ├── controller/
│   │   │       └── view/
│   │   │
│   │   └── resources/
│   │
│   └── test/
│
├── db.properties.example
├── pom.xml
└── README.md
```

**Keterangan direktori:**

| Direktori / File | Fungsi |
|---|---|
| `database/` | Menyimpan file SQL untuk struktur dan data awal database. |
| `app/` | Menangani kebutuhan tingkat aplikasi, termasuk navigasi halaman. |
| `model/` | Menyimpan representasi data dan aturan domain aplikasi. |
| `dao/` | Menyediakan abstraksi akses dan pengelolaan data. |
| `dao/jdbc/` | Berisi implementasi akses database menggunakan JDBC. |
| `controller/` | Mengatur alur aplikasi dan interaksi antara View, Model, dan DAO. |
| `view/` | Menyimpan komponen antarmuka pengguna berbasis Java Swing. |
| `resources/` | Menyimpan aset pendukung aplikasi. |
| `pom.xml` | Konfigurasi Maven dan dependensi project. |
| `db.properties.example` | Contoh konfigurasi koneksi database. |

---

## Teknologi dan Arsitektur

### Teknologi

| Teknologi | Kegunaan |
|---|---|
| Java 25 | Bahasa pemrograman utama. |
| Java Swing | Pengembangan antarmuka desktop. |
| MySQL | Sistem manajemen basis data. |
| JDBC | Penghubung aplikasi Java dengan database. |
| MySQL Connector/J 8.4.0 | Driver koneksi Java ke MySQL. |
| Apache Maven | Pengelolaan dependensi dan proses build. |
| NetBeans IDE | Lingkungan pengembangan aplikasi. |

### Arsitektur MVC

Aplikasi menggunakan pendekatan **Model–View–Controller (MVC)** yang dilengkapi dengan lapisan **Data Access Object (DAO)**.

| Lapisan | Tanggung Jawab |
|---|---|
| Model | Merepresentasikan data dan aturan domain aplikasi. |
| View | Menangani tampilan antarmuka dan interaksi pengguna menggunakan Java Swing. |
| Controller | Mengatur alur aplikasi serta menghubungkan View dengan Model dan DAO. |
| DAO | Menangani operasi penyimpanan, pengambilan, perubahan, dan penghapusan data. |
| Navigator | Mengelola perpindahan halaman dan dialog dalam aplikasi. |

Pemisahan tersebut bertujuan agar pengelolaan antarmuka, logika aplikasi, dan akses database tidak bergantung pada satu bagian kode yang sama.

---

## Database

Aplikasi menggunakan database MySQL dengan nama `martabak`.

Terdapat empat tabel utama yang digunakan:

| Tabel | Fungsi |
|---|---|
| `menu_base` | Menyimpan data base martabak, kategori, dan harga. |
| `menu_topping` | Menyimpan data topping martabak, kategori, dan harga. |
| `pesanan` | Menyimpan informasi pelanggan, waktu, metode pengambilan, ongkir, total, dan status pesanan. |
| `detail_pesanan` | Menyimpan rincian item martabak, komponen yang dipilih, jumlah, harga, dan catatan. |

Relasi antartabel menggunakan Primary Key dan Foreign Key untuk menjaga keterkaitan serta integritas data.

File SQL untuk struktur database dan data awal tersedia di:

[`database/martabak.sql`](database/martabak.sql)

---
---
