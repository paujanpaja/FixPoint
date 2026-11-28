package com.fixpoint.dao;

import com.fixpoint.config.DatabaseConnection;
import com.fixpoint.exception.DatabaseException;
import com.fixpoint.model.Admin;
import com.fixpoint.model.Pengguna;
import com.fixpoint.model.Teknisi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk mengelola data Pengguna (Admin dan Teknisi).
 */
public class PenggunaDAO {

    public Pengguna findByUsername(String username) {
        String sql = "SELECT id, nama, username, password_hash, role, spesialisasi, no_telepon, aktif, created_at "
                + "FROM pengguna WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mencari pengguna: " + e.getMessage(), e);
        }
    }

    public Pengguna findById(int id) {
        String sql = "SELECT id, nama, username, password_hash, role, spesialisasi, no_telepon, aktif, created_at "
                + "FROM pengguna WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mengambil data pengguna: " + e.getMessage(), e);
        }
    }

    public List<Teknisi> findAllTeknisi(boolean onlyActive) {
        String sql = "SELECT id, nama, username, password_hash, role, spesialisasi, no_telepon, aktif, created_at "
                + "FROM pengguna WHERE role = 'TEKNISI'" + (onlyActive ? " AND aktif = TRUE" : "") + " ORDER BY nama ASC";
        List<Teknisi> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Pengguna p = mapRow(rs);
                if (p instanceof Teknisi t) {
                    list.add(t);
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat daftar teknisi: " + e.getMessage(), e);
        }
    }

    public boolean existsByUsername(String username, Integer excludeId) {
        String sql = "SELECT COUNT(*) FROM pengguna WHERE username = ?"
                + (excludeId != null ? " AND id <> ?" : "");
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            if (excludeId != null) {
                ps.setInt(2, excludeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memeriksa username: " + e.getMessage(), e);
        }
    }

    public int insertTeknisi(Teknisi teknisi) {
        String sql = "INSERT INTO pengguna (nama, username, password_hash, role, spesialisasi, no_telepon, aktif) "
                + "VALUES (?, ?, ?, 'TEKNISI', ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, teknisi.getNama());
            ps.setString(2, teknisi.getUsername());
            ps.setString(3, teknisi.getPasswordHash());
            ps.setString(4, teknisi.getSpesialisasi());
            ps.setString(5, teknisi.getNoTelepon());
            ps.setBoolean(6, teknisi.isAktif());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    teknisi.setId(id);
                    return id;
                }
            }
            return 0;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menambahkan teknisi: " + e.getMessage(), e);
        }
    }

    public void updateTeknisi(Teknisi teknisi, boolean updatePassword) {
        String sql = updatePassword
                ? "UPDATE pengguna SET nama = ?, username = ?, password_hash = ?, spesialisasi = ?, no_telepon = ?, aktif = ? WHERE id = ? AND role = 'TEKNISI'"
                : "UPDATE pengguna SET nama = ?, username = ?, spesialisasi = ?, no_telepon = ?, aktif = ? WHERE id = ? AND role = 'TEKNISI'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int idx = 1;
            ps.setString(idx++, teknisi.getNama());
            ps.setString(idx++, teknisi.getUsername());
            if (updatePassword) {
                ps.setString(idx++, teknisi.getPasswordHash());
            }
            ps.setString(idx++, teknisi.getSpesialisasi());
            ps.setString(idx++, teknisi.getNoTelepon());
            ps.setBoolean(idx++, teknisi.isAktif());
            ps.setInt(idx, teknisi.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memperbarui teknisi: " + e.getMessage(), e);
        }
    }

    public boolean hasAssignedServis(int teknisiId) {
        String sql = "SELECT COUNT(*) FROM servis WHERE teknisi_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, teknisiId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memeriksa relasi servis teknisi: " + e.getMessage(), e);
        }
    }

    public void deleteTeknisi(int id) {
        String sql = "DELETE FROM pengguna WHERE id = ? AND role = 'TEKNISI'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menghapus teknisi: " + e.getMessage(), e);
        }
    }

    private Pengguna mapRow(ResultSet rs) throws SQLException {
        String role = rs.getString("role");
        Pengguna p;
        if ("ADMIN".equalsIgnoreCase(role)) {
            p = new Admin(
                    rs.getInt("id"),
                    rs.getString("nama"),
                    rs.getString("username"),
                    rs.getString("password_hash"),
                    rs.getString("no_telepon"),
                    rs.getBoolean("aktif")
            );
        } else {
            p = new Teknisi(
                    rs.getInt("id"),
                    rs.getString("nama"),
                    rs.getString("username"),
                    rs.getString("password_hash"),
                    rs.getString("spesialisasi"),
                    rs.getString("no_telepon"),
                    rs.getBoolean("aktif")
            );
        }
        p.setCreatedAt(rs.getTimestamp("created_at"));
        return p;
    }
}
