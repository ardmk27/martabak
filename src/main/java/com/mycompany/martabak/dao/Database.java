package com.mycompany.martabak.dao;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Penyedia koneksi database MySQL yang membaca konfigurasi opsional dari {@code db.properties}.
 * Jika file tidak ditemukan, memakai konfigurasi default {@code localhost:3306/martabak} dengan user {@code root}.
 */
public final class Database {

    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/martabak";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";

    private static final String CONFIG_FILE = "db.properties";

    private static String url;
    private static String user;
    private static String password;

    static {
        muatKonfigurasi();
    }

    private Database() {
    }

    private static void muatKonfigurasi() {
        Properties props = new Properties();
        Path localConfig = Path.of(CONFIG_FILE);
        if (Files.isRegularFile(localConfig)) {
            try (InputStream in = Files.newInputStream(localConfig)) {
                props.load(in);
            } catch (IOException ignored) {
                // Gunakan fallback default jika gagal membaca file lokal
            }
        } else {
            try (InputStream in = Database.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
                if (in != null) {
                    props.load(in);
                }
            } catch (IOException ignored) {
                // Gunakan fallback default jika gagal membaca resource classpath
            }
        }

        url = props.getProperty("db.url", DEFAULT_URL).trim();
        user = props.getProperty("db.user", DEFAULT_USER).trim();
        password = props.getProperty("db.password", DEFAULT_PASSWORD);
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
