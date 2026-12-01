package com.mycompany.martabak.dao.jdbc;

import com.mycompany.martabak.dao.DaoException;
import com.mycompany.martabak.dao.Database;
import com.mycompany.martabak.dao.MenuDao;
import com.mycompany.martabak.model.JenisMenu;
import com.mycompany.martabak.model.Kategori;
import com.mycompany.martabak.model.MenuItem;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementasi JDBC untuk {@link MenuDao} dengan query eksplisit per {@link JenisMenu}.
 */
public class MenuDaoJdbc implements MenuDao {

    private static final String SQL_SELECT_BASE =
            "SELECT id_base AS id, nama, harga FROM menu_base WHERE kategori = ? ORDER BY id_base";
    private static final String SQL_SELECT_TOPPING =
            "SELECT id_topping AS id, nama, harga FROM menu_topping WHERE kategori = ? ORDER BY id_topping";

    private static final String SQL_EXISTS_BASE =
            "SELECT 1 FROM menu_base WHERE kategori = ? AND LOWER(nama) = LOWER(?) AND id_base <> ? LIMIT 1";
    private static final String SQL_EXISTS_TOPPING =
            "SELECT 1 FROM menu_topping WHERE kategori = ? AND LOWER(nama) = LOWER(?) AND id_topping <> ? LIMIT 1";

    private static final String SQL_INSERT_BASE =
            "INSERT INTO menu_base (kategori, nama, harga) VALUES (?, ?, ?)";
    private static final String SQL_INSERT_TOPPING =
            "INSERT INTO menu_topping (kategori, nama, harga) VALUES (?, ?, ?)";

    private static final String SQL_UPDATE_BASE =
            "UPDATE menu_base SET nama = ?, harga = ? WHERE id_base = ?";
    private static final String SQL_UPDATE_TOPPING =
            "UPDATE menu_topping SET nama = ?, harga = ? WHERE id_topping = ?";

    private static final String SQL_DELETE_BASE =
            "DELETE FROM menu_base WHERE id_base = ?";
    private static final String SQL_DELETE_TOPPING =
            "DELETE FROM menu_topping WHERE id_topping = ?";

    @Override
    public List<MenuItem> findByJenisAndKategori(JenisMenu jenis, Kategori kategori) {
        String sql = (jenis == JenisMenu.BASE) ? SQL_SELECT_BASE : SQL_SELECT_TOPPING;
        List<MenuItem> hasil = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kategori.getDbValue());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new MenuItem(
                            rs.getInt("id"),
                            jenis,
                            kategori,
                            rs.getString("nama"),
                            rs.getInt("harga")
                    ));
                }
            }
            return hasil;
        } catch (SQLException e) {
            throw new DaoException("Gagal mengambil data menu: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existsNama(JenisMenu jenis, Kategori kategori, String nama, Integer excludeId) {
        String sql = (jenis == JenisMenu.BASE) ? SQL_EXISTS_BASE : SQL_EXISTS_TOPPING;
        int skipId = excludeId != null ? excludeId : -1;
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kategori.getDbValue());
            ps.setString(2, nama.trim());
            ps.setInt(3, skipId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DaoException("Gagal memeriksa duplikasi menu: " + e.getMessage(), e);
        }
    }

    @Override
    public void insert(JenisMenu jenis, Kategori kategori, String nama, int harga) {
        String sql = (jenis == JenisMenu.BASE) ? SQL_INSERT_BASE : SQL_INSERT_TOPPING;
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kategori.getDbValue());
            ps.setString(2, nama);
            ps.setInt(3, harga);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Gagal menambah menu: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(JenisMenu jenis, int id, String nama, int harga) {
        String sql = (jenis == JenisMenu.BASE) ? SQL_UPDATE_BASE : SQL_UPDATE_TOPPING;
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setInt(2, harga);
            ps.setInt(3, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Gagal mengubah menu: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(JenisMenu jenis, int id) {
        String sql = (jenis == JenisMenu.BASE) ? SQL_DELETE_BASE : SQL_DELETE_TOPPING;
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            DaoException wrapped = new DaoException("Gagal menghapus menu: " + e.getMessage(), e);
            if (wrapped.isForeignKeyDipakai()) {
                throw new DaoException("Item ini tidak bisa dihapus karena sudah dipakai di pesanan.", e);
            }
            throw wrapped;
        }
    }
}
