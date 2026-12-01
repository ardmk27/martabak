package com.mycompany.martabak.dao;

import com.mycompany.martabak.model.RiwayatBaris;
import java.time.LocalDate;
import java.util.List;

/**
 * Kontrak akses data untuk riwayat pesanan yang telah selesai per tanggal.
 */
public interface RiwayatDao {

    List<RiwayatBaris> findByTanggal(LocalDate tanggal);
}
