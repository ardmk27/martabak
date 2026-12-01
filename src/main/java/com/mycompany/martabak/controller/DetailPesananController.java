package com.mycompany.martabak.controller;

import com.mycompany.martabak.dao.DaoException;
import com.mycompany.martabak.dao.PesananDao;
import com.mycompany.martabak.model.Pesanan;
import com.mycompany.martabak.view.DetailPesananView;

/**
 * Mengatur tampilan detail pesanan dan membuka dialog pembayaran.
 */
public class DetailPesananController {

    @FunctionalInterface
    public interface BayarLauncher {
        void bukaBayar(DetailPesananView owner, int idPesanan, int total, Runnable onSuksesBayar);
    }

    private final DetailPesananView view;
    private final PesananDao pesananDao;
    private final int idPesanan;
    private final BayarLauncher bayarLauncher;
    private final Runnable onPaid;
    private Pesanan pesananAktif;

    public DetailPesananController(DetailPesananView view, PesananDao pesananDao, int idPesanan,
                                   BayarLauncher bayarLauncher, Runnable onPaid) {
        this.view = view;
        this.pesananDao = pesananDao;
        this.idPesanan = idPesanan;
        this.bayarLauncher = bayarLauncher;
        this.onPaid = onPaid;

        this.view.setOnBayar(this::bukaBayar);
    }

    public boolean muat() {
        try {
            pesananAktif = pesananDao.findDetailById(idPesanan);
            if (pesananAktif == null) {
                view.tampilkanError("Pesanan #" + idPesanan + " tidak ditemukan.");
                return false;
            }
            view.tampilkanDetail(pesananAktif);
            return true;
        } catch (DaoException e) {
            view.tampilkanError(e.getMessage());
            return false;
        }
    }

    private void bukaBayar() {
        if (pesananAktif == null) {
            return;
        }
        int total = pesananAktif.getTotalTersimpan() > 0
                ? pesananAktif.getTotalTersimpan()
                : pesananAktif.hitungTotal();
        if (bayarLauncher != null) {
            bayarLauncher.bukaBayar(view, pesananAktif.getIdPesanan(), total, () -> {
                view.dispose();
                if (onPaid != null) {
                    onPaid.run();
                }
            });
        }
    }
}
