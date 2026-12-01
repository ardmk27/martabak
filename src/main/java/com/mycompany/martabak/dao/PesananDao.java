package com.mycompany.martabak.dao;

import com.mycompany.martabak.model.Pesanan;
import java.util.List;

/**
 * Kontrak akses data untuk pesanan aktif, detail pesanan, pembuatan pesanan, dan pelunasan.
 */
public interface PesananDao {

    List<Pesanan> findAktif();

    Pesanan findDetailById(int idPesanan);

    int insert(Pesanan pesanan);

    boolean tandaiSelesai(int idPesanan);
}
