package com.mycompany.martabak.controller;

import com.mycompany.martabak.dao.DaoException;
import com.mycompany.martabak.dao.MenuDao;
import com.mycompany.martabak.dao.PesananDao;
import com.mycompany.martabak.model.ItemPesanan;
import com.mycompany.martabak.model.JenisMenu;
import com.mycompany.martabak.model.Kategori;
import com.mycompany.martabak.model.MenuItem;
import com.mycompany.martabak.model.Pengambilan;
import com.mycompany.martabak.model.Pesanan;
import com.mycompany.martabak.view.TambahPesananView;
import java.util.List;

/**
 * Mengatur penyusunan item martabak, keranjang, validasi, dan penyimpanan transaksi pesanan baru.
 */
public class TambahPesananController {

    private final TambahPesananView view;
    private final MenuDao menuDao;
    private final PesananDao pesananDao;
    private final Runnable onSaved;
    private final Pesanan pesanan = new Pesanan();

    public TambahPesananController(TambahPesananView view, MenuDao menuDao, PesananDao pesananDao, Runnable onSaved) {
        this.view = view;
        this.menuDao = menuDao;
        this.pesananDao = pesananDao;
        this.onSaved = onSaved;

        this.view.setOnPengambilanBerubah(this::ubahPengambilan);
        this.view.setOnKategoriBerubah(this::muatMenuKategori);
        this.view.setOnKomposisiItemBerubah(this::perbaruiSubtotalItem);
        this.view.setOnTambahItem(this::tambahItem);
        this.view.setOnHapusItem(this::hapusItem);
        this.view.setOnSimpanPesanan(this::simpanPesanan);

        muatMenuKategori();
        perbaruiRingkasan();
    }

    private void ubahPengambilan() {
        Pengambilan pengambilan = view.getPengambilanTerpilih();
        pesanan.setPengambilan(pengambilan);
        view.setDeliveryMode(pengambilan == Pengambilan.DELIVERY);
        perbaruiRingkasan();
    }

    private void muatMenuKategori() {
        Kategori kategori = view.getKategoriTerpilih();
        try {
            List<MenuItem> bases = menuDao.findByJenisAndKategori(JenisMenu.BASE, kategori);
            List<MenuItem> toppings = menuDao.findByJenisAndKategori(JenisMenu.TOPPING, kategori);
            view.tampilkanOpsiMenu(bases, toppings);
            perbaruiSubtotalItem();
        } catch (DaoException e) {
            view.tampilkanError(e.getMessage());
        }
    }

    private void perbaruiSubtotalItem() {
        ItemPesanan preview = new ItemPesanan(
                0,
                view.getKategoriTerpilih(),
                view.getBaseTerpilih(),
                view.getToppingTerpilih(),
                null
        );
        view.tampilkanSubtotalItem(preview.getHarga());
    }

    public void tambahItem() {
        MenuItem base = view.getBaseTerpilih();
        if (base == null) {
            view.tampilkanError("Pilih base martabak terlebih dahulu.");
            return;
        }
        ItemPesanan item = new ItemPesanan(
                0,
                view.getKategoriTerpilih(),
                base,
                view.getToppingTerpilih(),
                view.getCatatanItem()
        );
        pesanan.addItem(item);
        view.resetInputItem();
        perbaruiSubtotalItem();
        perbaruiRingkasan();
    }

    public void hapusItem(int rowIndex) {
        pesanan.removeItemAt(rowIndex);
        perbaruiRingkasan();
    }

    private void perbaruiRingkasan() {
        view.tampilkanKeranjang(
                pesanan.getItems(),
                pesanan.hitungSubtotal(),
                pesanan.hitungOngkir(),
                pesanan.hitungTotal()
        );
    }

    public void simpanPesanan() {
        pesanan.setNamaPelanggan(view.getNamaPelanggan());
        pesanan.setNoTelepon(view.getNoTelepon());
        pesanan.setPengambilan(view.getPengambilanTerpilih());
        pesanan.setAlamat(view.getAlamat());
        pesanan.setCatatan(view.getCatatanPesanan());

        try {
            pesananDao.insert(pesanan);
            view.dispose();
            if (onSaved != null) {
                onSaved.run();
            }
        } catch (IllegalArgumentException | DaoException e) {
            view.tampilkanError(e.getMessage());
        }
    }
}
