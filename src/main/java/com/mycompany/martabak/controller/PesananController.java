package com.mycompany.martabak.controller;

import com.mycompany.martabak.dao.DaoException;
import com.mycompany.martabak.dao.PesananDao;
import com.mycompany.martabak.model.Pesanan;
import com.mycompany.martabak.view.PesananView;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Mengatur daftar pesanan aktif, konfirmasi selesai via checkbox, serta pembukaan detail & tambah pesanan.
 */
public class PesananController {

    private final PesananView view;
    private final PesananDao pesananDao;
    private final Consumer<Runnable> tambahPesananLauncher;
    private final BiConsumer<Integer, Runnable> detailPesananLauncher;

    public PesananController(PesananView view, PesananDao pesananDao,
                             Consumer<Runnable> tambahPesananLauncher,
                             BiConsumer<Integer, Runnable> detailPesananLauncher) {
        this.view = view;
        this.pesananDao = pesananDao;
        this.tambahPesananLauncher = tambahPesananLauncher;
        this.detailPesananLauncher = detailPesananLauncher;

        this.view.setOnTambahPesanan(this::bukaTambahPesanan);
        this.view.setOnBukaDetail(this::bukaDetailPesanan);
        this.view.setOnUbahStatus(this::ubahStatusPesanan);
    }

    public void refresh() {
        try {
            List<Pesanan> daftar = pesananDao.findAktif();
            view.tampilkanPesanan(daftar);
        } catch (DaoException e) {
            view.tampilkanError(e.getMessage());
        }
    }

    private void bukaTambahPesanan() {
        if (tambahPesananLauncher != null) {
            tambahPesananLauncher.accept(this::refresh);
        }
    }

    private void bukaDetailPesanan(int idPesanan) {
        if (detailPesananLauncher != null) {
            detailPesananLauncher.accept(idPesanan, this::refresh);
        }
    }

    public void ubahStatusPesanan(int idPesanan, int rowIndex) {
        String nama = view.getNamaPelangganBaris(rowIndex);
        boolean yakin = view.konfirmasi(
                "Tandai pesanan #" + idPesanan + " (" + nama + ") sudah selesai dan lunas?",
                "Konfirmasi Selesai");
        if (!yakin) {
            view.setStatusBaris(rowIndex, false);
            return;
        }
        try {
            pesananDao.tandaiSelesai(idPesanan);
            refresh();
        } catch (DaoException e) {
            view.setStatusBaris(rowIndex, false);
            view.tampilkanError(e.getMessage());
        }
    }
}
