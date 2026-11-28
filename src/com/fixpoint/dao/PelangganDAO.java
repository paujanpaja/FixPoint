package com.fixpoint.dao;

import com.fixpoint.config.DatabaseConnection;
import com.fixpoint.exception.DatabaseException;
import com.fixpoint.model.Pelanggan;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk mengelola data Pelanggan.
 */
public class PelangganDAO {

    public List<Pelanggan> findAll() {
        String sql = "SELECT id, nama, no_telepon, alamat, email, tanggal_daftar FROM pelanggan ORDER BY id DESC";
        List<Pelanggan> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat data pelanggan: " + e.getMessage(), e);
        }
    }

    public Pelanggan findById(int id) {
        String sql = "SELECT id, nama, no_telepon, alamat, email, tanggal_daftar FROM pelanggan WHERE id = ?";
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
            throw new DatabaseException("Gagal mengambil data pelanggan: " + e.getMessage(), e);
        }
    }

    public int insert(Pelanggan pelanggan) {
        String sql = "INSERT INTO pelanggan (nama, no_telepon, alamat, email) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, pelanggan.getNama());
            ps.setString(2, pelanggan.getNoTelepon());
            ps.setString(3, pelanggan.getAlamat());
            ps.setString(4, pelanggan.getEmail());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    pelanggan.setId(id);
                    return id;
                }
            }
            return 0;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menyimpan pelanggan: " + e.getMessage(), e);
        }
    }

    public void update(Pelanggan pelanggan) {
        String sql = "UPDATE pelanggan SET nama = ?, no_telepon = ?, alamat = ?, email = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pelanggan.getNama());
            ps.setString(2, pelanggan.getNoTelepon());
            ps.setString(3, pelanggan.getAlamat());
            ps.setString(4, pelanggan.getEmail());
            ps.setInt(5, pelanggan.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memperbarui pelanggan: " + e.getMessage(), e);
        }
    }

    public boolean hasActiveDependencies(int pelangganId) {
        String sql = "SELECT (SELECT COUNT(*) FROM perangkat WHERE pelanggan_id = ?) + "
                + "(SELECT COUNT(*) FROM servis WHERE pelanggan_id = ?) AS total";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pelangganId);
            ps.setInt(2, pelangganId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt("total") > 0;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memeriksa relasi pelanggan: " + e.getMessage(), e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM pelanggan WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menghapus pelanggan: " + e.getMessage(), e);
        }
    }

    public int countAll() {
        String sql = "SELECT COUNT(*) FROM pelanggan";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menghitung pelanggan: " + e.getMessage(), e);
        }
    }

    private Pelanggan mapRow(ResultSet rs) throws SQLException {
        return new Pelanggan(
                rs.getInt("id"),
                rs.getString("nama"),
                rs.getString("no_telepon"),
                rs.getString("alamat"),
                rs.getString("email"),
                rs.getDate("tanggal_daftar")
        );
    }
}
