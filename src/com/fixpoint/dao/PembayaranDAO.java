package com.fixpoint.dao;

import com.fixpoint.config.DatabaseConnection;
import com.fixpoint.exception.DatabaseException;
import com.fixpoint.model.Pembayaran;
import com.fixpoint.model.StatusServis;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk mengelola transaksi Pembayaran servis.
 */
public class PembayaranDAO {

    public List<Pembayaran> findAll() {
        String sql = "SELECT pb.id, pb.servis_id, s.kode_servis, pl.nama AS nama_pelanggan, "
                + "pb.metode_bayar, pb.jumlah_bayar, pb.tanggal_bayar, pb.status "
                + "FROM pembayaran pb "
                + "JOIN servis s ON pb.servis_id = s.id "
                + "JOIN pelanggan pl ON s.pelanggan_id = pl.id "
                + "ORDER BY pb.tanggal_bayar DESC";
        List<Pembayaran> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat riwayat pembayaran: " + e.getMessage(), e);
        }
    }

    public Pembayaran findByServisId(int servisId) {
        String sql = "SELECT pb.id, pb.servis_id, s.kode_servis, pl.nama AS nama_pelanggan, "
                + "pb.metode_bayar, pb.jumlah_bayar, pb.tanggal_bayar, pb.status "
                + "FROM pembayaran pb "
                + "JOIN servis s ON pb.servis_id = s.id "
                + "JOIN pelanggan pl ON s.pelanggan_id = pl.id "
                + "WHERE pb.servis_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, servisId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mengambil pembayaran servis: " + e.getMessage(), e);
        }
    }

    public double sumTotalPendapatan() {
        String sql = "SELECT COALESCE(SUM(jumlah_bayar), 0) FROM pembayaran WHERE status = 'LUNAS'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getDouble(1) : 0.0;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menghitung total pendapatan: " + e.getMessage(), e);
        }
    }

    /**
     * Mencatat pembayaran dan mengubah status servis menjadi DIAMBIL_PELANGGAN secara atomik.
     */
    public int prosesPembayaran(Pembayaran pembayaran) {
        String insertSql = "INSERT INTO pembayaran (servis_id, metode_bayar, jumlah_bayar, status) VALUES (?, ?, ?, 'LUNAS')";
        String updateServisSql = "UPDATE servis SET status = ? WHERE id = ?";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            int newId = 0;
            try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, pembayaran.getServisId());
                ps.setString(2, pembayaran.getMetodeBayar());
                ps.setDouble(3, pembayaran.getJumlahBayar());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        newId = keys.getInt(1);
                        pembayaran.setId(newId);
                    }
                }
            }

            try (PreparedStatement upd = conn.prepareStatement(updateServisSql)) {
                upd.setString(1, StatusServis.DIAMBIL_PELANGGAN.name());
                upd.setInt(2, pembayaran.getServisId());
                upd.executeUpdate();
            }

            conn.commit();
            return newId;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }
            throw new DatabaseException("Gagal memproses pembayaran: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    private Pembayaran mapRow(ResultSet rs) throws SQLException {
        Pembayaran p = new Pembayaran();
        p.setId(rs.getInt("id"));
        p.setServisId(rs.getInt("servis_id"));
        p.setKodeServis(rs.getString("kode_servis"));
        p.setNamaPelanggan(rs.getString("nama_pelanggan"));
        p.setMetodeBayar(rs.getString("metode_bayar"));
        p.setJumlahBayar(rs.getDouble("jumlah_bayar"));
        p.setTanggalBayar(rs.getTimestamp("tanggal_bayar"));
        p.setStatus(rs.getString("status"));
        return p;
    }
}
