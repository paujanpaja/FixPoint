package com.fixpoint.dao;

import com.fixpoint.config.DatabaseConnection;
import com.fixpoint.exception.DatabaseException;
import com.fixpoint.model.EstimasiBiaya;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * DAO untuk mengelola data Estimasi Biaya dan keputusan persetujuan pelanggan.
 */
public class EstimasiBiayaDAO {

    public EstimasiBiaya findByServisId(int servisId) {
        String sql = "SELECT id, servis_id, biaya_jasa, biaya_sparepart, total_biaya, status_persetujuan, "
                + "catatan, tanggal_estimasi, tanggal_keputusan FROM estimasi_biaya WHERE servis_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, servisId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    EstimasiBiaya eb = new EstimasiBiaya();
                    eb.setId(rs.getInt("id"));
                    eb.setServisId(rs.getInt("servis_id"));
                    eb.setBiayaJasa(rs.getDouble("biaya_jasa"));
                    eb.setBiayaSparepart(rs.getDouble("biaya_sparepart"));
                    eb.setTotalBiaya(rs.getDouble("total_biaya"));
                    eb.setStatusPersetujuan(rs.getString("status_persetujuan"));
                    eb.setCatatan(rs.getString("catatan"));
                    eb.setTanggalEstimasi(rs.getTimestamp("tanggal_estimasi"));
                    eb.setTanggalKeputusan(rs.getTimestamp("tanggal_keputusan"));
                    return eb;
                }
            }
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat estimasi biaya: " + e.getMessage(), e);
        }
    }

    public void saveOrUpdate(EstimasiBiaya estimasi) {
        estimasi.hitungTotal();
        String checkSql = "SELECT id FROM estimasi_biaya WHERE servis_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
            checkPs.setInt(1, estimasi.getServisId());
            boolean exists;
            try (ResultSet rs = checkPs.executeQuery()) {
                exists = rs.next();
            }

            if (exists) {
                String sql = "UPDATE estimasi_biaya SET biaya_jasa = ?, biaya_sparepart = ?, total_biaya = ?, "
                        + "status_persetujuan = 'MENUNGGU', catatan = ?, tanggal_estimasi = CURRENT_TIMESTAMP, tanggal_keputusan = NULL "
                        + "WHERE servis_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setDouble(1, estimasi.getBiayaJasa());
                    ps.setDouble(2, estimasi.getBiayaSparepart());
                    ps.setDouble(3, estimasi.getTotalBiaya());
                    ps.setString(4, estimasi.getCatatan());
                    ps.setInt(5, estimasi.getServisId());
                    ps.executeUpdate();
                }
            } else {
                String sql = "INSERT INTO estimasi_biaya (servis_id, biaya_jasa, biaya_sparepart, total_biaya, status_persetujuan, catatan) "
                        + "VALUES (?, ?, ?, ?, 'MENUNGGU', ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, estimasi.getServisId());
                    ps.setDouble(2, estimasi.getBiayaJasa());
                    ps.setDouble(3, estimasi.getBiayaSparepart());
                    ps.setDouble(4, estimasi.getTotalBiaya());
                    ps.setString(5, estimasi.getCatatan());
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menyimpan estimasi biaya: " + e.getMessage(), e);
        }
    }

    public void updateKeputusan(int servisId, String statusPersetujuan, String catatan) {
        String sql = "UPDATE estimasi_biaya SET status_persetujuan = ?, catatan = COALESCE(?, catatan), "
                + "tanggal_keputusan = CURRENT_TIMESTAMP WHERE servis_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statusPersetujuan);
            ps.setString(2, catatan);
            ps.setInt(3, servisId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memperbarui keputusan estimasi: " + e.getMessage(), e);
        }
    }
}
