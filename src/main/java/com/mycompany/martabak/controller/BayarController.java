package com.mycompany.martabak.controller;

import com.mycompany.martabak.dao.DaoException;
import com.mycompany.martabak.dao.PesananDao;
import com.mycompany.martabak.view.BayarView;

/**
 * Mengatur alur konfirmasi pembayaran pada dialog QRIS.
 */
public class BayarController {

    private final BayarView view;
    private final PesananDao pesananDao;
    private final int idPesanan;
    private final int total;
    private final Runnable onSuksesBayar;

    public BayarController(BayarView view, PesananDao pesananDao, int idPesanan, int total, Runnable onSuksesBayar) {
        this.view = view;
        this.pesananDao = pesananDao;
        this.idPesanan = idPesanan;
        this.total = total;
        this.onSuksesBayar = onSuksesBayar;

        this.view.setTotalNominal(total);
        this.view.setOnKonfirmasi(this::konfirmasiPembayaran);
    }

    /**
     * Memproses klik tombol Konfirmasi Pembayaran. Dapat dipanggil langsung dari pengujian unit.
     */
    public void konfirmasiPembayaran() {
        if (!view.konfirmasiPembayaran(total)) {
            return;
        }
        try {
            boolean berhasil = pesananDao.tandaiSelesai(idPesanan);
            if (!berhasil) {
                view.tampilkanError("Pesanan sudah dibayar atau tidak ditemukan.");
                return;
            }
            view.tampilkanPesan("Pembayaran berhasil dikonfirmasi.");
            view.dispose();
            if (onSuksesBayar != null) {
                onSuksesBayar.run();
            }
        } catch (DaoException e) {
            view.tampilkanError(e.getMessage());
        }
    }
}
