package com.mycompany.tahuwalik.dao;

import com.mycompany.tahuwalik.model.Transaksi;
import com.mycompany.tahuwalik.model.TransaksiDetail;
import com.mycompany.tahuwalik.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Akses data transaksi penjualan. Stok menu otomatis berkurang di dalam
 * transaksi database yang sama agar konsisten.
 */
public class TransaksiDAO {

    /**
     * Menyimpan transaksi beserta detailnya dan mengurangi stok menu.
     * Jika stok salah satu menu tidak cukup, seluruh transaksi dibatalkan.
     *
     * @return ID transaksi yang baru dibuat.
     */
    public int simpanTransaksi(String kasir, List<TransaksiDetail> items) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            int total = 0;
            for (TransaksiDetail item : items) {
                total += item.getSubtotal();
            }

            int transaksiId = simpanHeader(conn, kasir, total);

            try (PreparedStatement psStok = conn.prepareStatement(
                    "UPDATE menu SET stok = stok - ? WHERE id = ? AND stok >= ?");
                    PreparedStatement psDetail = conn.prepareStatement(
                            "INSERT INTO transaksi_detail "
                            + "(transaksi_id, menu_id, nama_menu, harga, qty, subtotal) "
                            + "VALUES (?, ?, ?, ?, ?, ?)")) {

                for (TransaksiDetail item : items) {
                    psStok.setInt(1, item.getQty());
                    psStok.setInt(2, item.getMenuId());
                    psStok.setInt(3, item.getQty());
                    if (psStok.executeUpdate() == 0) {
                        throw new SQLException("Stok untuk \"" + item.getNamaMenu()
                                + "\" tidak mencukupi. Transaksi dibatalkan.");
                    }

                    psDetail.setInt(1, transaksiId);
                    psDetail.setInt(2, item.getMenuId());
                    psDetail.setString(3, item.getNamaMenu());
                    psDetail.setInt(4, item.getHarga());
                    psDetail.setInt(5, item.getQty());
                    psDetail.setInt(6, item.getSubtotal());
                    psDetail.executeUpdate();
                }
            }

            conn.commit();
            return transaksiId;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                    // abaikan, error asli lebih penting
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
                try {
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    private int simpanHeader(Connection conn, String kasir, int total) throws SQLException {
        String sql = "INSERT INTO transaksi (tanggal, total, kasir) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            ps.setInt(2, total);
            ps.setString(3, kasir);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("Gagal menyimpan transaksi.");
    }

    /**
     * Mengambil daftar transaksi pada rentang tanggal tertentu (termasuk
     * tanggal awal dan akhir), lengkap dengan jumlah item terjual.
     */
    public List<Transaksi> laporan(LocalDate dari, LocalDate sampai) throws SQLException {
        List<Transaksi> daftar = new ArrayList<>();
        String sql = "SELECT t.id, t.tanggal, t.total, t.kasir, "
                + "COALESCE(SUM(d.qty), 0) AS total_item "
                + "FROM transaksi t "
                + "LEFT JOIN transaksi_detail d ON d.transaksi_id = t.id "
                + "WHERE DATE(t.tanggal) BETWEEN ? AND ? "
                + "GROUP BY t.id, t.tanggal, t.total, t.kasir "
                + "ORDER BY t.tanggal DESC, t.id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(dari));
            ps.setDate(2, java.sql.Date.valueOf(sampai));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Transaksi trx = new Transaksi();
                    trx.setId(rs.getInt("id"));
                    trx.setTanggal(rs.getTimestamp("tanggal").toLocalDateTime());
                    trx.setTotal(rs.getInt("total"));
                    trx.setKasir(rs.getString("kasir"));
                    trx.setTotalItem(rs.getInt("total_item"));
                    daftar.add(trx);
                }
            }
        }
        return daftar;
    }

    public List<TransaksiDetail> findDetail(int transaksiId) throws SQLException {
        List<TransaksiDetail> daftar = new ArrayList<>();
        String sql = "SELECT menu_id, nama_menu, harga, qty, subtotal "
                + "FROM transaksi_detail WHERE transaksi_id = ? ORDER BY id";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, transaksiId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(new TransaksiDetail(
                            rs.getInt("menu_id"),
                            rs.getString("nama_menu"),
                            rs.getInt("harga"),
                            rs.getInt("qty"),
                            rs.getInt("subtotal")));
                }
            }
        }
        return daftar;
    }
}
