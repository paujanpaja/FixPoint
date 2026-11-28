package com.fixpoint.dao;

import com.fixpoint.config.DatabaseConnection;
import com.fixpoint.exception.DatabaseException;
import com.fixpoint.model.Diagnosis;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * DAO untuk mengelola data Diagnosis kerusakan perangkat.
 */
public class DiagnosisDAO {

    public Diagnosis findByServisId(int servisId) {
        String sql = "SELECT id, servis_id, deskripsi, tingkat_kerusakan, tanggal_diagnosis FROM diagnosis WHERE servis_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, servisId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Diagnosis(
                            rs.getInt("id"),
                            rs.getInt("servis_id"),
                            rs.getString("deskripsi"),
                            rs.getString("tingkat_kerusakan"),
                            rs.getTimestamp("tanggal_diagnosis")
                    );
                }
            }
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat data diagnosis: " + e.getMessage(), e);
        }
    }

    public void saveOrUpdate(Diagnosis diagnosis) {
        String checkSql = "SELECT id FROM diagnosis WHERE servis_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
            checkPs.setInt(1, diagnosis.getServisId());
            boolean exists;
            try (ResultSet rs = checkPs.executeQuery()) {
                exists = rs.next();
            }

            if (exists) {
                String updateSql = "UPDATE diagnosis SET deskripsi = ?, tingkat_kerusakan = ?, tanggal_diagnosis = CURRENT_TIMESTAMP WHERE servis_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                    ps.setString(1, diagnosis.getDeskripsi());
                    ps.setString(2, diagnosis.getTingkatKerusakan());
                    ps.setInt(3, diagnosis.getServisId());
                    ps.executeUpdate();
                }
            } else {
                String insertSql = "INSERT INTO diagnosis (servis_id, deskripsi, tingkat_kerusakan) VALUES (?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                    ps.setInt(1, diagnosis.getServisId());
                    ps.setString(2, diagnosis.getDeskripsi());
                    ps.setString(3, diagnosis.getTingkatKerusakan());
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menyimpan diagnosis: " + e.getMessage(), e);
        }
    }
}
