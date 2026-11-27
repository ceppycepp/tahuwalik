package com.mycompany.tahuwalik.dao;

import com.mycompany.tahuwalik.model.Menu;
import com.mycompany.tahuwalik.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Akses data untuk tabel menu (produk + stok).
 */
public class MenuDAO {

    public List<Menu> findAll() throws SQLException {
        List<Menu> daftar = new ArrayList<>();
        String sql = "SELECT id, nama, harga, stok FROM menu ORDER BY id";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(mapRow(rs));
            }
        }
        return daftar;
    }

    public void tambahStok(int menuId, int jumlah) throws SQLException {
        String sql = "UPDATE menu SET stok = stok + ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jumlah);
            ps.setInt(2, menuId);
            ps.executeUpdate();
        }
    }

    public void updateHarga(int menuId, int harga) throws SQLException {
        String sql = "UPDATE menu SET harga = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, harga);
            ps.setInt(2, menuId);
            ps.executeUpdate();
        }
    }

    public void tambahMenu(String nama, int harga, int stok) throws SQLException {
        String sql = "INSERT INTO menu (nama, harga, stok) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setInt(2, harga);
            ps.setInt(3, stok);
            ps.executeUpdate();
        }
    }

    private Menu mapRow(ResultSet rs) throws SQLException {
        return new Menu(
                rs.getInt("id"),
                rs.getString("nama"),
                rs.getInt("harga"),
                rs.getInt("stok"));
    }
}
