package com.mycompany.martabak.controller;

import com.mycompany.martabak.dao.DaoException;
import com.mycompany.martabak.dao.MenuDao;
import com.mycompany.martabak.model.JenisMenu;
import com.mycompany.martabak.model.Kategori;
import com.mycompany.martabak.model.MenuItem;
import com.mycompany.martabak.view.MenuView;
import java.util.List;

/**
 * Mengatur tampilan daftar menu: muat per tabel, edit inline, tambah, dan hapus.
 */
public class MenuController {

    @FunctionalInterface
    public interface TambahMenuLauncher {
        void bukaTambahMenu(JenisMenu jenis, Kategori kategori, Runnable onSaved);
    }

    private final MenuView view;
    private final MenuDao menuDao;
    private final TambahMenuLauncher tambahLauncher;

    public MenuController(MenuView view, MenuDao menuDao, TambahMenuLauncher tambahLauncher) {
        this.view = view;
        this.menuDao = menuDao;
        this.tambahLauncher = tambahLauncher;

        this.view.setOnTambahMenu(this::tambahMenu);
        this.view.setOnEditMenu(this::editMenu);
        this.view.setOnHapusMenu(this::hapusMenu);
    }

    public void refresh() {
        for (JenisMenu jenis : JenisMenu.values()) {
            for (Kategori kategori : Kategori.values()) {
                refreshTabel(jenis, kategori);
            }
        }
    }

    public void refreshTabel(JenisMenu jenis, Kategori kategori) {
        try {
            List<MenuItem> items = menuDao.findByJenisAndKategori(jenis, kategori);
            view.tampilkanTabel(jenis, kategori, items);
        } catch (DaoException e) {
            view.tampilkanError(e.getMessage());
        }
    }

    private void tambahMenu(JenisMenu jenis, Kategori kategori) {
        if (tambahLauncher != null) {
            tambahLauncher.bukaTambahMenu(jenis, kategori, () -> refreshTabel(jenis, kategori));
        }
    }

    public void editMenu(JenisMenu jenis, Kategori kategori, int id, String namaRaw, String hargaRaw) {
        try {
            String nama = MenuItem.validasiNama(namaRaw);
            int harga = MenuItem.parseHarga(hargaRaw);

            if (menuDao.existsNama(jenis, kategori, nama, id)) {
                view.tampilkanError("Menu \"" + nama + "\" sudah ada di kategori " + kategori.getLabel() + ".");
                refreshTabel(jenis, kategori);
                return;
            }
            menuDao.update(jenis, id, nama, harga);
        } catch (IllegalArgumentException | DaoException e) {
            view.tampilkanError(e.getMessage());
            refreshTabel(jenis, kategori);
        }
    }

    public void hapusMenu(JenisMenu jenis, Kategori kategori, int id, String nama) {
        if (!view.konfirmasiHapus(nama)) {
            return;
        }
        try {
            menuDao.delete(jenis, id);
            refreshTabel(jenis, kategori);
        } catch (DaoException e) {
            view.tampilkanError(e.getMessage());
            refreshTabel(jenis, kategori);
        }
    }
}
