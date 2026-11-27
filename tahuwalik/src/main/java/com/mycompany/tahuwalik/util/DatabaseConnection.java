package com.mycompany.tahuwalik.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Pusat konfigurasi koneksi database MySQL (XAMPP/Laragon) dan pembuatan
 * tabel yang dibutuhkan aplikasi.
 */
public final class DatabaseConnection {

    private static final String HOST = "localhost";
    private static final String PORT = "3306";
    private static final String DB_NAME = "tahuwalik";
    private static final String USER = "root";
    private static final String PASSWORD = "";
    private static final String PARAMS
            = "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta&characterEncoding=UTF-8";

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                "jdbc:mysql://" + HOST + ":" + PORT + "/" + DB_NAME + PARAMS,
                USER, PASSWORD);
    }

    /**
     * Membuat database dan tabel jika belum ada, lalu mengisi data awal.
     */
    public static void initDatabase() throws SQLException {
        // 1. Pastikan database sudah ada.
        try (Connection server = DriverManager.getConnection(
                "jdbc:mysql://" + HOST + ":" + PORT + "/" + PARAMS, USER, PASSWORD);
                Statement st = server.createStatement()) {
            st.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME
                    + " CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci");
        }

        // 2. Buat tabel-tabel yang dibutuhkan.
        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS users ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "username VARCHAR(50) NOT NULL UNIQUE, "
                    + "password VARCHAR(100) NOT NULL"
                    + ")");

            st.executeUpdate("CREATE TABLE IF NOT EXISTS menu ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "nama VARCHAR(100) NOT NULL UNIQUE, "
                    + "harga INT NOT NULL, "
                    + "stok INT NOT NULL DEFAULT 0"
                    + ")");

            st.executeUpdate("CREATE TABLE IF NOT EXISTS transaksi ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "tanggal DATETIME NOT NULL, "
                    + "total INT NOT NULL, "
                    + "kasir VARCHAR(50)"
                    + ")");

            st.executeUpdate("CREATE TABLE IF NOT EXISTS transaksi_detail ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "transaksi_id INT NOT NULL, "
                    + "menu_id INT NOT NULL, "
                    + "nama_menu VARCHAR(100) NOT NULL, "
                    + "harga INT NOT NULL, "
                    + "qty INT NOT NULL, "
                    + "subtotal INT NOT NULL, "
                    + "CONSTRAINT fk_detail_transaksi FOREIGN KEY (transaksi_id) "
                    + "REFERENCES transaksi(id) ON DELETE CASCADE, "
                    + "CONSTRAINT fk_detail_menu FOREIGN KEY (menu_id) "
                    + "REFERENCES menu(id)"
                    + ")");

            seedUser(conn);
            seedMenu(conn);
        }
    }

    private static void seedUser(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement();
                ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM users")) {
            if (rs.next() && rs.getInt(1) == 0) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO users (username, password) VALUES (?, ?)")) {
                    ps.setString(1, "admin");
                    ps.setString(2, "admin123");
                    ps.executeUpdate();
                }
            }
        }
    }

    private static void seedMenu(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement();
                ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM menu")) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        }

        String[] namaMenu = {
            "Tahu Walik",
            "Siomay",
            "Tahu Bakso",
            "Tahu Walik Mercon",
            "Combro",
            "Ayam Kipas Crispy",
            "Kaki Naga"
        };
        int[] hargaMenu = {13000, 15000, 13000, 13000, 12000, 15000, 12000};
        int stokAwal = 50;

        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO menu (nama, harga, stok) VALUES (?, ?, ?)")) {
            for (int i = 0; i < namaMenu.length; i++) {
                ps.setString(1, namaMenu[i]);
                ps.setInt(2, hargaMenu[i]);
                ps.setInt(3, stokAwal);
                ps.executeUpdate();
            }
        }
    }
}
