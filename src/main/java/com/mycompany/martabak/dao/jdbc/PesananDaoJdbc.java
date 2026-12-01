package com.mycompany.martabak.dao.jdbc;

import com.mycompany.martabak.dao.DaoException;
import com.mycompany.martabak.dao.Database;
import com.mycompany.martabak.dao.PesananDao;
import com.mycompany.martabak.model.ItemPesanan;
import com.mycompany.martabak.model.JenisMenu;
import com.mycompany.martabak.model.Kategori;
import com.mycompany.martabak.model.MenuItem;
import com.mycompany.martabak.model.Pengambilan;
import com.mycompany.martabak.model.Pesanan;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;

/**
 * Implementasi JDBC untuk {@link PesananDao} menggunakan transaksi untuk simpan pesanan dan detail.
 */
public class PesananDaoJdbc implements PesananDao {

    private static final String SQL_FIND_AKTIF =
            "SELECT id_pesanan, DATE_FORMAT(waktu, '%d/%m/%Y %H:%i') AS waktu, "
            + "nama_pelanggan, pengambilan, ongkir, total "
            + "FROM pesanan WHERE status = 0 ORDER BY id_pesanan";

    private static final String SQL_FIND_HEADER =
            "SELECT id_pesanan, DATE_FORMAT(waktu, '%d/%m/%Y %H:%i') AS waktu, "
            + "nama_pelanggan, no_telepon, pengambilan, alamat, catatan, ongkir, total, status "
            + "FROM pesanan WHERE id_pesanan = ?";

    private static final String SQL_FIND_DETAIL_ITEMS =
            "SELECT d.no_item, d.id_base, b.kategori, b.nama AS nama_base, "
            + "d.id_topping, t.nama AS nama_topping, d.harga_satuan, d.catatan "
            + "FROM detail_pesanan d "
            + "JOIN menu_base b ON b.id_base = d.id_base "
            + "LEFT JOIN menu_topping t ON t.id_topping = d.id_topping "
            + "WHERE d.id_pesanan = ? "
            + "ORDER BY d.no_item, (d.id_topping IS NOT NULL), d.id_detail";

    private static final String SQL_INSERT_PESANAN =
            "INSERT INTO pesanan (nama_pelanggan, no_telepon, pengambilan, alamat, catatan, ongkir, total, status) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, 0)";

    private static final String SQL_INSERT_DETAIL =
            "INSERT INTO detail_pesanan (id_pesanan, no_item, id_base, id_topping, jumlah, harga_satuan, subtotal, catatan) "
            + "VALUES (?, ?, ?, ?, 1, ?, ?, ?)";

    private static final String SQL_TANDAI_SELESAI =
            "UPDATE pesanan SET status = 1 WHERE id_pesanan = ? AND status = 0";

    @Override
    public List<Pesanan> findAktif() {
        List<Pesanan> hasil = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_FIND_AKTIF);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Pesanan p = new Pesanan();
                p.setIdPesanan(rs.getInt("id_pesanan"));
                p.setWaktu(rs.getString("waktu"));
                p.setNamaPelanggan(rs.getString("nama_pelanggan"));
                p.setPengambilan(Pengambilan.fromLabel(rs.getString("pengambilan")));
                p.setOngkirTersimpan(rs.getInt("ongkir"));
                p.setTotalTersimpan(rs.getInt("total"));
                p.setSelesai(false);
                hasil.add(p);
            }
            return hasil;
        } catch (SQLException e) {
            throw new DaoException("Gagal mengambil daftar pesanan aktif: " + e.getMessage(), e);
        }
    }

    @Override
    public Pesanan findDetailById(int idPesanan) {
        try (Connection c = Database.getConnection()) {
            Pesanan p = null;
            try (PreparedStatement ps = c.prepareStatement(SQL_FIND_HEADER)) {
                ps.setInt(1, idPesanan);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        p = new Pesanan();
                        p.setIdPesanan(rs.getInt("id_pesanan"));
                        p.setWaktu(rs.getString("waktu"));
                        p.setNamaPelanggan(rs.getString("nama_pelanggan"));
                        p.setNoTelepon(rs.getString("no_telepon"));
                        p.setPengambilan(Pengambilan.fromLabel(rs.getString("pengambilan")));
                        p.setAlamat(rs.getString("alamat"));
                        p.setCatatan(rs.getString("catatan"));
                        p.setOngkirTersimpan(rs.getInt("ongkir"));
                        p.setTotalTersimpan(rs.getInt("total"));
                        p.setSelesai(rs.getInt("status") == 1);
                    }
                }
            }
            if (p == null) {
                return null;
            }

            Map<Integer, ItemPesanan> perItem = new LinkedHashMap<>();
            try (PreparedStatement ps = c.prepareStatement(SQL_FIND_DETAIL_ITEMS)) {
                ps.setInt(1, idPesanan);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        int noItem = rs.getInt("no_item");
                        Kategori kategori = Kategori.fromDbValue(rs.getString("kategori"));
                        int idBase = rs.getInt("id_base");
                        int idTopping = rs.getInt("id_topping");
                        boolean isBaseRow = rs.wasNull();
                        int hargaSatuan = rs.getInt("harga_satuan");

                        ItemPesanan item = perItem.get(noItem);
                        if (item == null) {
                            item = new ItemPesanan();
                            item.setNoItem(noItem);
                            item.setKategori(kategori);
                            perItem.put(noItem, item);
                        }

                        if (isBaseRow) {
                            item.setBase(new MenuItem(
                                    idBase,
                                    JenisMenu.BASE,
                                    kategori,
                                    rs.getString("nama_base"),
                                    hargaSatuan
                            ));
                            item.setCatatan(rs.getString("catatan"));
                        } else {
                            if (item.getBase() == null) {
                                item.setBase(new MenuItem(
                                        idBase,
                                        JenisMenu.BASE,
                                        kategori,
                                        rs.getString("nama_base"),
                                        0
                                ));
                            }
                            item.addTopping(new MenuItem(
                                    idTopping,
                                    JenisMenu.TOPPING,
                                    kategori,
                                    rs.getString("nama_topping"),
                                    hargaSatuan
                            ));
                        }
                    }
                }
            }

            for (ItemPesanan item : perItem.values()) {
                p.addItem(item);
            }
            return p;
        } catch (SQLException e) {
            throw new DaoException("Gagal mengambil detail pesanan: " + e.getMessage(), e);
        }
    }

    @Override
    public int insert(Pesanan pesanan) {
        pesanan.validasiUntukSimpan();
        int ongkir = pesanan.hitungOngkir();
        int total = pesanan.hitungTotal();

        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                int idPesanan;
                try (PreparedStatement ps = c.prepareStatement(SQL_INSERT_PESANAN, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, pesanan.getNamaPelanggan().trim());
                    setNullableString(ps, 2, pesanan.getNoTelepon());
                    ps.setString(3, pesanan.getPengambilan().getLabel());
                    setNullableString(ps, 4, pesanan.getAlamat());
                    setNullableString(ps, 5, pesanan.getCatatan());
                    ps.setInt(6, ongkir);
                    ps.setInt(7, total);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException("ID pesanan gagal dibuat.");
                        }
                        idPesanan = rs.getInt(1);
                    }
                }

                try (PreparedStatement ps = c.prepareStatement(SQL_INSERT_DETAIL)) {
                    int noItem = 1;
                    for (ItemPesanan item : pesanan.getItems()) {
                        isiDetailBatch(ps, idPesanan, noItem, item.getBase().getId(), null, item.getBase().getHarga(), item.getCatatan());
                        for (MenuItem topping : item.getToppings()) {
                            isiDetailBatch(ps, idPesanan, noItem, item.getBase().getId(), topping.getId(), topping.getHarga(), null);
                        }
                        noItem++;
                    }
                    ps.executeBatch();
                }

                c.commit();
                pesanan.setIdPesanan(idPesanan);
                pesanan.setOngkirTersimpan(ongkir);
                pesanan.setTotalTersimpan(total);
                return idPesanan;
            } catch (SQLException e) {
                try {
                    c.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
                throw e;
            }
        } catch (SQLException e) {
            throw new DaoException("Gagal menyimpan pesanan: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean tandaiSelesai(int idPesanan) {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_TANDAI_SELESAI)) {
            ps.setInt(1, idPesanan);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Gagal memperbarui status pesanan: " + e.getMessage(), e);
        }
    }

    private static void setNullableString(PreparedStatement ps, int index, String value) throws SQLException {
        if (value == null || value.trim().isEmpty()) {
            ps.setNull(index, Types.VARCHAR);
        } else {
            ps.setString(index, value.trim());
        }
    }

    private static void isiDetailBatch(PreparedStatement ps, int idPesanan, int noItem, int idBase,
                                       Integer idTopping, int harga, String catatan) throws SQLException {
        ps.setInt(1, idPesanan);
        ps.setInt(2, noItem);
        ps.setInt(3, idBase);
        if (idTopping == null) {
            ps.setNull(4, Types.INTEGER);
        } else {
            ps.setInt(4, idTopping);
        }
        ps.setInt(5, harga);
        ps.setInt(6, harga);
        setNullableString(ps, 7, catatan);
        ps.addBatch();
    }
}
