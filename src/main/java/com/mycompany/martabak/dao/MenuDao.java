package com.mycompany.martabak.dao;

import com.mycompany.martabak.model.JenisMenu;
import com.mycompany.martabak.model.Kategori;
import com.mycompany.martabak.model.MenuItem;
import java.util.List;

/**
 * Kontrak akses data untuk {@code menu_base} dan {@code menu_topping}.
 */
public interface MenuDao {

    List<MenuItem> findByJenisAndKategori(JenisMenu jenis, Kategori kategori);

    boolean existsNama(JenisMenu jenis, Kategori kategori, String nama, Integer excludeId);

    void insert(JenisMenu jenis, Kategori kategori, String nama, int harga);

    void update(JenisMenu jenis, int id, String nama, int harga);

    void delete(JenisMenu jenis, int id);
}
