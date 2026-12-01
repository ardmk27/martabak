package com.mycompany.martabak;

import com.mycompany.martabak.app.Navigator;
import com.mycompany.martabak.controller.BayarController;
import com.mycompany.martabak.controller.DetailPesananController;
import com.mycompany.martabak.controller.MenuController;
import com.mycompany.martabak.controller.PesananController;
import com.mycompany.martabak.controller.RiwayatController;
import com.mycompany.martabak.controller.TambahMenuController;
import com.mycompany.martabak.controller.TambahPesananController;
import com.mycompany.martabak.dao.DaoException;
import com.mycompany.martabak.dao.MenuDao;
import com.mycompany.martabak.dao.PesananDao;
import com.mycompany.martabak.dao.RiwayatDao;
import com.mycompany.martabak.model.FormatRupiah;
import com.mycompany.martabak.model.ItemPesanan;
import com.mycompany.martabak.model.JenisMenu;
import com.mycompany.martabak.model.Kategori;
import com.mycompany.martabak.model.MenuItem;
import com.mycompany.martabak.model.Pengambilan;
import com.mycompany.martabak.model.Pesanan;
import com.mycompany.martabak.model.RiwayatBaris;
import com.mycompany.martabak.view.BayarView;
import com.mycompany.martabak.view.DetailPesananView;
import com.mycompany.martabak.view.MenuView;
import com.mycompany.martabak.view.PesananView;
import com.mycompany.martabak.view.RiwayatView;
import com.mycompany.martabak.view.TambahMenuView;
import com.mycompany.martabak.view.TambahPesananView;
import java.lang.reflect.Field;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JRadioButton;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * Runner pengujian otomatis tanpa ketergantungan JUnit eksternal.
 * Menguji logika model murni serta seluruh controller dengan DAO in-memory.
 */
public class MartabakTestRunner {

    private static int passed = 0;

    public static void main(String[] args) {
        try {
            testModelHargaDanNama();
            testModelItemDanPesanan();
            testFormatRupiah();
            testTambahPesananControllerDanToppingDinamis();
            testMenuDanTambahMenuController();
            testPesananDetailDanKonfirmasiBayar();
            testRiwayatController();
            testNavigatorWiring();
            System.out.println("SEMUA PENGUJIAN LULUS (" + passed + " skenario).");
            System.exit(0);
        } catch (Throwable t) {
            t.printStackTrace();
            System.exit(1);
        }
    }

    private static void testModelHargaDanNama() {
        assertEquals(22000, MenuItem.parseHarga("22000"), "parseHarga polos");
        assertEquals(22000, MenuItem.parseHarga("22.000"), "parseHarga pemisah titik");
        assertEquals(22000, MenuItem.parseHarga("Rp 22.000"), "parseHarga dengan Rp");
        assertEquals(22000, MenuItem.parseHarga("22 000"), "parseHarga dengan spasi");

        assertThrows(IllegalArgumentException.class, () -> MenuItem.parseHarga("0"), "harga 0 ditolak");
        assertThrows(IllegalArgumentException.class, () -> MenuItem.parseHarga("-1000"), "harga negatif ditolak");
        assertThrows(IllegalArgumentException.class, () -> MenuItem.parseHarga("22.5"), "desimal aneh ditolak");
        assertThrows(IllegalArgumentException.class, () -> MenuItem.parseHarga("abc"), "teks ditolak");

        assertEquals("Pandan", MenuItem.validasiNama("  Pandan  "), "validasiNama trim");
        assertThrows(IllegalArgumentException.class, () -> MenuItem.validasiNama("   "), "nama kosong ditolak");
        passed++;
    }

    private static void testModelItemDanPesanan() {
        MenuItem base = new MenuItem(1, JenisMenu.BASE, Kategori.MANIS, "Original", 20000);
        List<MenuItem> sevenToppings = new ArrayList<>();
        for (int i = 1; i <= 7; i++) {
            sevenToppings.add(new MenuItem(i, JenisMenu.TOPPING, Kategori.MANIS, "T" + i, 1000 * i));
        }
        ItemPesanan item = new ItemPesanan(1, Kategori.MANIS, base, sevenToppings, "setengah keju");
        assertEquals(20000 + 28000, item.getHarga(), "hitung harga item 7 topping");
        assertEquals("T1, T2, T3, T4, T5, T6, T7", item.getRingkasanTopping(), "ringkasan 7 topping");

        Pesanan p = new Pesanan();
        p.setNamaPelanggan("Budi");
        p.setPengambilan(Pengambilan.DELIVERY);
        assertEquals(0, p.hitungOngkir(), "ongkir 0 saat keranjang kosong");

        p.addItem(item);
        assertEquals(48000, p.hitungSubtotal(), "subtotal 1 item");
        assertEquals(5000, p.hitungOngkir(), "ongkir delivery 5000");
        assertEquals(53000, p.hitungTotal(), "total delivery");

        assertThrows(IllegalArgumentException.class, p::validasiUntukSimpan, "delivery tanpa alamat ditolak");
        p.setAlamat("Jl. Merdeka 1");
        p.setNoTelepon("12345");
        assertThrows(IllegalArgumentException.class, p::validasiUntukSimpan, "telepon < 8 digit ditolak");
        p.setNoTelepon("0812abc");
        assertThrows(IllegalArgumentException.class, p::validasiUntukSimpan, "telepon non-digit ditolak");
        p.setNoTelepon("081234567890");
        p.validasiUntukSimpan();

        p.setNoTelepon("");
        p.validasiUntukSimpan();
        assertTrue(p.getNoTelepon() == null, "telepon kosong disimpan null");

        p.setPengambilan(Pengambilan.PICK_UP);
        assertEquals(0, p.hitungOngkir(), "ongkir pick up 0");
        assertEquals(48000, p.hitungTotal(), "total pick up");
        passed++;
    }

    private static void testFormatRupiah() {
        assertEquals("28.000", FormatRupiah.angka(28000), "format angka 28.000");
        assertEquals("Rp 450.000", FormatRupiah.rp(450000), "format Rp 450.000");
        passed++;
    }

    private static void testTambahPesananControllerDanToppingDinamis() throws Exception {
        InMemoryMenuDao menuDao = new InMemoryMenuDao();
        InMemoryPesananDao pesananDao = new InMemoryPesananDao();
        List<String> errors = new ArrayList<>();
        AtomicBoolean saved = new AtomicBoolean(false);

        TambahPesananView view = new TambahPesananView(null, false) {
            @Override
            public void tampilkanError(String pesan) {
                errors.add(pesan);
            }
        };

        TambahPesananController controller = new TambahPesananController(view, menuDao, pesananDao, () -> saved.set(true));

        // Pastikan 7+ topping manis termuat dinamis (B1)
        @SuppressWarnings("unchecked")
        List<JCheckBox> cbs = (List<JCheckBox>) getField(view, "checkBoxToppings");
        assertEquals(8, cbs.size(), "8 topping manis termuat dinamis tanpa batas 6");

        for (JCheckBox cb : cbs) {
            cb.setSelected(true);
        }
        controller.tambahItem();

        JTable tblKeranjang = (JTable) getField(view, "tblKeranjang");
        assertEquals(1, tblKeranjang.getRowCount(), "1 item masuk keranjang");

        ((JTextField) getField(view, "txtNama")).setText("Siti");
        ((JTextField) getField(view, "txtTelepon")).setText("08123456789");
        ((JRadioButton) getField(view, "rbDelivery")).doClick();
        ((JTextArea) getField(view, "txtAlamat")).setText("Jl. Mawar No. 10");

        controller.simpanPesanan();
        assertTrue(errors.isEmpty(), "tidak ada error validasi: " + errors);
        assertTrue(saved.get(), "callback simpan terpanggil");
        assertEquals(1, pesananDao.findAktif().size(), "pesanan aktif bertambah 1");
        Pesanan tersimpan = pesananDao.findDetailById(1);
        assertEquals(8, tersimpan.getItems().get(0).getToppings().size(), "8 topping tersimpan ke DAO");
        passed++;
    }

    private static void testMenuDanTambahMenuController() throws Exception {
        InMemoryMenuDao menuDao = new InMemoryMenuDao();
        List<String> errors = new ArrayList<>();
        AtomicBoolean confirmDelete = new AtomicBoolean(true);

        MenuView menuView = new MenuView() {
            @Override
            public void tampilkanError(String pesan) {
                errors.add(pesan);
            }

            @Override
            public boolean konfirmasiHapus(String nama) {
                return confirmDelete.get();
            }
        };
        MenuController menuCtrl = new MenuController(menuView, menuDao, (jenis, kat, onSaved) -> {
            TambahMenuView tmv = new TambahMenuView(null, false) {
                @Override
                public void tampilkanError(String pesan) {
                    errors.add(pesan);
                }
            };
            TambahMenuController tmc = new TambahMenuController(tmv, menuDao, jenis, kat, onSaved);
            try {
                ((JTextField) getField(tmv, "txtNama")).setText("4 Telor Bebek");
                ((JTextField) getField(tmv, "txtHarga")).setText("22.000");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            tmc.simpan();
        });
        menuCtrl.refresh();

        JTable tblBaseTelor = (JTable) getField(menuView, "tblBaseTelor");
        int awalBaseTelor = tblBaseTelor.getRowCount();
        assertEquals(1, awalBaseTelor, "awal 1 base telor");

        // Uji edit inline dengan format 22.000
        menuCtrl.editMenu(JenisMenu.BASE, Kategori.TELOR, 10, "2 Telor Ayam Spesial", "15.000");
        assertTrue(errors.isEmpty(), "edit inline valid tanpa error");
        assertEquals(15000, menuDao.findByJenisAndKategori(JenisMenu.BASE, Kategori.TELOR).get(0).getHarga(), "harga terupdate");

        // Uji duplikat nama ditolak
        menuCtrl.editMenu(JenisMenu.BASE, Kategori.MANIS, 2, "Original", "21000");
        assertEquals(1, errors.size(), "edit nama duplikat ditolak");

        // Uji tambah base telor masuk ke BASE + TELOR (bukan topping manis seperti bug lama)
        TambahMenuView tmv = new TambahMenuView(null, false);
        TambahMenuController tmc = new TambahMenuController(tmv, menuDao, JenisMenu.BASE, Kategori.TELOR,
                () -> menuCtrl.refreshTabel(JenisMenu.BASE, Kategori.TELOR));
        ((JTextField) getField(tmv, "txtNama")).setText("4 Telor Bebek");
        ((JTextField) getField(tmv, "txtHarga")).setText("22.000");
        tmc.simpan();
        assertEquals(2, tblBaseTelor.getRowCount(), "base telor bertambah jadi 2");

        // Uji hapus menu yang sedang dipakai -> DaoException 1451
        menuDao.protectedIds.add(10);
        menuCtrl.hapusMenu(JenisMenu.BASE, Kategori.TELOR, 10, "2 Telor Ayam Spesial");
        assertTrue(errors.get(errors.size() - 1).contains("sudah dipakai di pesanan"), "pesan FK 1451 ramah user");
        passed++;
    }

    private static void testPesananDetailDanKonfirmasiBayar() throws Exception {
        InMemoryPesananDao pesananDao = new InMemoryPesananDao();
        Pesanan p = new Pesanan();
        p.setNamaPelanggan("Andi");
        p.setPengambilan(Pengambilan.PICK_UP);
        p.addItem(new ItemPesanan(1, Kategori.MANIS, new MenuItem(1, JenisMenu.BASE, Kategori.MANIS, "Original", 20000), List.of(), null));
        int id = pesananDao.insert(p);

        AtomicBoolean konfirmasiSelesai = new AtomicBoolean(false);
        PesananView pesananView = new PesananView() {
            @Override
            public boolean konfirmasi(String pesan, String judul) {
                return konfirmasiSelesai.get();
            }

            @Override
            public void tampilkanError(String pesan) {
                throw new AssertionError("Tidak boleh error: " + pesan);
            }
        };
        PesananController pesananCtrl = new PesananController(pesananView, pesananDao, null, null);
        pesananCtrl.refresh();

        JTable tbl = (JTable) getField(pesananView, "tblPesanan");
        assertEquals(1, tbl.getRowCount(), "1 pesanan aktif");

        // B7: Batal konfirmasi tidak memindahkan pesanan
        pesananCtrl.ubahStatusPesanan(id, 0);
        assertEquals(1, pesananDao.findAktif().size(), "pesanan tetap aktif jika batal konfirmasi");

        // B8: Detail -> Bayar -> Konfirmasi Pembayaran
        AtomicBoolean detailTertutupDanRefresh = new AtomicBoolean(false);
        DetailPesananView detailView = new DetailPesananView(null, false);
        DetailPesananController detailCtrl = new DetailPesananController(
                detailView,
                pesananDao,
                id,
                (owner, pid, total, onSukses) -> {
                    BayarView bayarView = new BayarView(owner, false) {
                        @Override
                        public boolean konfirmasiPembayaran(int nominal) {
                            return true;
                        }

                        @Override
                        public void tampilkanPesan(String pesan) {
                        }
                    };
                    BayarController bayarCtrl = new BayarController(bayarView, pesananDao, pid, total, onSukses);
                    try {
                        JTextField txtTotal = (JTextField) getField(bayarView, "txtTotal");
                        assertEquals("20.000", txtTotal.getText(), "nominal dialog bayar terformat");
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                    bayarCtrl.konfirmasiPembayaran();
                },
                () -> {
                    detailTertutupDanRefresh.set(true);
                    pesananCtrl.refresh();
                }
        );
        assertTrue(detailCtrl.muat(), "detail berhasil dimuat");
        ((javax.swing.JButton) getField(detailView, "btnBayar")).doClick();

        assertTrue(detailTertutupDanRefresh.get(), "callback pembayaran sukses terpanggil");
        assertEquals(0, pesananDao.findAktif().size(), "pesanan aktif kosong setelah dibayar");
        assertEquals(0, tbl.getRowCount(), "tabel pesanan aktif kosong setelah refresh");
        assertTrue(!pesananDao.tandaiSelesai(id), "mencegah proses ganda status = 1");
        passed++;
    }

    private static void testRiwayatController() throws Exception {
        List<String> errors = new ArrayList<>();
        RiwayatDao riwayatDao = tanggal -> List.of(
                new RiwayatBaris(1, "14:46", "akmal", "1 Manis", 28000),
                new RiwayatBaris(2, "15:00", "deardo", "2 Manis", 45000)
        );
        RiwayatView view = new RiwayatView() {
            @Override
            public void tampilkanError(String pesan) {
                errors.add(pesan);
            }
        };
        RiwayatController ctrl = new RiwayatController(view, riwayatDao);
        view.setTanggalTeks("25/11/2026");
        ctrl.refresh();

        JTextField txtTotal = (JTextField) getField(view, "txtTotalPendapatan");
        assertEquals("73.000", txtTotal.getText(), "total pendapatan harian terformat");

        view.setTanggalTeks("tanggal-salah");
        ctrl.refresh();
        assertEquals(1, errors.size(), "format tanggal salah ditolak");
        passed++;
    }

    private static void testNavigatorWiring() {
        InMemoryMenuDao menuDao = new InMemoryMenuDao();
        InMemoryPesananDao pesananDao = new InMemoryPesananDao();
        RiwayatDao riwayatDao = tanggal -> List.of();
        Navigator nav = new Navigator(menuDao, pesananDao, riwayatDao);
        nav.tampilkan(Navigator.Layar.PESANAN);
        nav.tampilkan(Navigator.Layar.MENU);
        nav.tampilkan(Navigator.Layar.RIWAYAT);
        assertTrue(nav.getMainFrame().getJMenuBar().getMenuCount() == 3, "menu bar punya 3 menu");
        nav.getMainFrame().dispose();
        passed++;
    }

    private static Object getField(Object target, String name) throws Exception {
        Class<?> cls = target.getClass();
        while (cls != null) {
            try {
                Field f = cls.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(target);
            } catch (NoSuchFieldException ignored) {
                cls = cls.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static void assertEquals(int expected, int actual, String msg) {
        if (expected != actual) {
            throw new AssertionError(msg + " - expected: " + expected + ", actual: " + actual);
        }
    }

    private static void assertEquals(String expected, String actual, String msg) {
        if (!expected.equals(actual)) {
            throw new AssertionError(msg + " - expected: \"" + expected + "\", actual: \"" + actual + "\"");
        }
    }

    private static void assertTrue(boolean cond, String msg) {
        if (!cond) {
            throw new AssertionError(msg);
        }
    }

    private static void assertThrows(Class<? extends Throwable> exType, Runnable action, String msg) {
        try {
            action.run();
        } catch (Throwable t) {
            if (exType.isInstance(t)) {
                return;
            }
            throw new AssertionError(msg + " - wrong exception: " + t);
        }
        throw new AssertionError(msg + " - expected " + exType.getSimpleName() + " but none thrown");
    }

    private static class InMemoryMenuDao implements MenuDao {
        private final List<MenuItem> data = new ArrayList<>();
        private final List<Integer> protectedIds = new ArrayList<>();
        private int nextId = 20;

        InMemoryMenuDao() {
            data.add(new MenuItem(1, JenisMenu.BASE, Kategori.MANIS, "Original", 20000));
            data.add(new MenuItem(2, JenisMenu.BASE, Kategori.MANIS, "Black", 21000));
            data.add(new MenuItem(10, JenisMenu.BASE, Kategori.TELOR, "2 Telor Ayam", 10000));
            for (int i = 1; i <= 8; i++) {
                data.add(new MenuItem(100 + i, JenisMenu.TOPPING, Kategori.MANIS, "Topping " + i, 2000));
            }
            data.add(new MenuItem(201, JenisMenu.TOPPING, Kategori.TELOR, "Daging Ayam", 7000));
        }

        @Override
        public List<MenuItem> findByJenisAndKategori(JenisMenu jenis, Kategori kategori) {
            List<MenuItem> res = new ArrayList<>();
            for (MenuItem m : data) {
                if (m.getJenis() == jenis && m.getKategori() == kategori) {
                    res.add(m);
                }
            }
            return res;
        }

        @Override
        public boolean existsNama(JenisMenu jenis, Kategori kategori, String nama, Integer excludeId) {
            for (MenuItem m : data) {
                if (m.getJenis() == jenis && m.getKategori() == kategori
                        && m.getNama().equalsIgnoreCase(nama.trim())
                        && (excludeId == null || m.getId() != excludeId)) {
                    return true;
                }
            }
            return false;
        }

        @Override
        public void insert(JenisMenu jenis, Kategori kategori, String nama, int harga) {
            data.add(new MenuItem(nextId++, jenis, kategori, nama, harga));
        }

        @Override
        public void update(JenisMenu jenis, int id, String nama, int harga) {
            for (MenuItem m : data) {
                if (m.getJenis() == jenis && m.getId() == id) {
                    m.setNama(nama);
                    m.setHarga(harga);
                    return;
                }
            }
        }

        @Override
        public void delete(JenisMenu jenis, int id) {
            if (protectedIds.contains(id)) {
                throw new DaoException("Item ini tidak bisa dihapus karena sudah dipakai di pesanan.",
                        new SQLException("FK", "23000", 1451));
            }
            data.removeIf(m -> m.getJenis() == jenis && m.getId() == id);
        }
    }

    private static class InMemoryPesananDao implements PesananDao {
        private final Map<Integer, Pesanan> store = new LinkedHashMap<>();
        private int nextId = 1;

        @Override
        public List<Pesanan> findAktif() {
            List<Pesanan> res = new ArrayList<>();
            for (Pesanan p : store.values()) {
                if (!p.isSelesai()) {
                    res.add(p);
                }
            }
            return res;
        }

        @Override
        public Pesanan findDetailById(int idPesanan) {
            return store.get(idPesanan);
        }

        @Override
        public int insert(Pesanan pesanan) {
            pesanan.validasiUntukSimpan();
            int id = nextId++;
            pesanan.setIdPesanan(id);
            pesanan.setWaktu("01/12/2026 21:30");
            pesanan.setOngkirTersimpan(pesanan.hitungOngkir());
            pesanan.setTotalTersimpan(pesanan.hitungTotal());
            store.put(id, pesanan);
            return id;
        }

        @Override
        public boolean tandaiSelesai(int idPesanan) {
            Pesanan p = store.get(idPesanan);
            if (p != null && !p.isSelesai()) {
                p.setSelesai(true);
                return true;
            }
            return false;
        }
    }
}
