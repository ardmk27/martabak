package com.mycompany.martabak.controller;

import com.mycompany.martabak.dao.DaoException;
import com.mycompany.martabak.dao.RiwayatDao;
import com.mycompany.martabak.model.RiwayatBaris;
import com.mycompany.martabak.view.RiwayatView;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Mengatur tampilan riwayat pesanan selesai dan perhitungan pendapatan harian.
 */
public class RiwayatController {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final RiwayatView view;
    private final RiwayatDao riwayatDao;

    public RiwayatController(RiwayatView view, RiwayatDao riwayatDao) {
        this.view = view;
        this.riwayatDao = riwayatDao;
        this.view.setTanggalTeks(LocalDate.now().format(FMT));
        this.view.setOnCariTanggal(this::refresh);
    }

    public void refresh() {
        LocalDate tanggal;
        try {
            tanggal = LocalDate.parse(view.getTanggalTeks(), FMT);
        } catch (DateTimeParseException e) {
            view.tampilkanError("Format tanggal harus dd/MM/yyyy.");
            return;
        }

        try {
            List<RiwayatBaris> baris = riwayatDao.findByTanggal(tanggal);
            int totalPendapatan = 0;
            for (RiwayatBaris r : baris) {
                totalPendapatan += r.getTotal();
            }
            view.tampilkanRiwayat(baris, totalPendapatan);
        } catch (DaoException e) {
            view.tampilkanError(e.getMessage());
        }
    }
}
