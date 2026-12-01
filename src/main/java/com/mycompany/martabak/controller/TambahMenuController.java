package com.mycompany.martabak.controller;

import com.mycompany.martabak.dao.DaoException;
import com.mycompany.martabak.dao.MenuDao;
import com.mycompany.martabak.model.JenisMenu;
import com.mycompany.martabak.model.Kategori;
import com.mycompany.martabak.model.MenuItem;
import com.mycompany.martabak.view.TambahMenuView;

/**
 * Mengatur dialog tambah menu (hanya mode tambah).
 */
public class TambahMenuController {

    private final TambahMenuView view;
    private final MenuDao menuDao;
    private final JenisMenu jenis;
    private final Kategori kategori;
    private final Runnable onSaved;

    public TambahMenuController(TambahMenuView view, MenuDao menuDao, JenisMenu jenis, Kategori kategori, Runnable onSaved) {
        this.view = view;
        this.menuDao = menuDao;
        this.jenis = jenis;
        this.kategori = kategori;
        this.onSaved = onSaved;

        this.view.setTitle("Tambah " + jenis.getLabel() + " " + kategori.getLabel());
        this.view.setOnSimpan(this::simpan);
    }

    public void simpan() {
        try {
            String nama = MenuItem.validasiNama(view.getNamaInput());
            int harga = MenuItem.parseHarga(view.getHargaInput());

            if (menuDao.existsNama(jenis, kategori, nama, null)) {
                view.tampilkanError("Menu \"" + nama + "\" sudah ada di kategori " + kategori.getLabel() + ".");
                return;
            }
            menuDao.insert(jenis, kategori, nama, harga);
            view.dispose();
            if (onSaved != null) {
                onSaved.run();
            }
        } catch (IllegalArgumentException | DaoException e) {
            view.tampilkanError(e.getMessage());
        }
    }
}
