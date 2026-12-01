package com.mycompany.martabak.dao.jdbc;

import com.mycompany.martabak.dao.DaoException;
import com.mycompany.martabak.dao.Database;
import com.mycompany.martabak.dao.RiwayatDao;
import com.mycompany.martabak.model.RiwayatBaris;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementasi JDBC untuk {@link RiwayatDao}.
 */
public class RiwayatDaoJdbc implements RiwayatDao {

    private static final String SQL_FIND_BY_TANGGAL =
            "SELECT p.id_pesanan, DATE_FORMAT(p.waktu, '%H:%i') AS waktu, p.nama_pelanggan, p.total, "
            + "(SELECT GROUP_CONCAT(CONCAT(x.n, ' ', UPPER(LEFT(x.kategori, 1)), SUBSTRING(x.kategori, 2)) "
            + "ORDER BY x.kategori SEPARATOR ', ') "
            + "FROM (SELECT d.id_pesanan, b.kategori, COUNT(DISTINCT d.no_item) AS n "
            + "FROM detail_pesanan d JOIN menu_base b ON b.id_base = d.id_base "
            + "GROUP BY d.id_pesanan, b.kategori) x "
            + "WHERE x.id_pesanan = p.id_pesanan) AS pesanan "
            + "FROM pesanan p "
            + "WHERE p.status = 1 AND DATE(p.waktu) = ? "
            + "ORDER BY p.waktu";

    @Override
    public List<RiwayatBaris> findByTanggal(LocalDate tanggal) {
        List<RiwayatBaris> hasil = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_FIND_BY_TANGGAL)) {
            ps.setDate(1, Date.valueOf(tanggal));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new RiwayatBaris(
                            rs.getInt("id_pesanan"),
                            rs.getString("waktu"),
                            rs.getString("nama_pelanggan"),
                            rs.getString("pesanan"),
                            rs.getInt("total")
                    ));
                }
            }
            return hasil;
        } catch (SQLException e) {
            throw new DaoException("Gagal mengambil riwayat pesanan: " + e.getMessage(), e);
        }
    }
}
