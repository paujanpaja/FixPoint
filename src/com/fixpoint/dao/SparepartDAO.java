package com.fixpoint.dao;

import com.fixpoint.config.DatabaseConnection;
import com.fixpoint.exception.DatabaseException;
import com.fixpoint.model.Sparepart;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk mengelola stok dan data Sparepart.
 */
public class SparepartDAO {

    public List<Sparepart> findAll() {
        String sql = "SELECT id, nama, kategori, harga_satuan, stok, stok_minimum FROM sparepart ORDER BY nama ASC";
        List<Sparepart> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat data sparepart: " + e.getMessage(), e);
        }
    }

    public List<Sparepart> findAvailable() {
        String sql = "SELECT id, nama, kategori, harga_satuan, stok, stok_minimum FROM sparepart WHERE stok > 0 ORDER BY nama ASC";
        List<Sparepart> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat sparepart tersedia: " + e.getMessage(), e);
        }
    }

    public Sparepart findById(int id) {
        String sql = "SELECT id, nama, kategori, harga_satuan, stok, stok_minimum FROM sparepart WHERE id = ?";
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
            throw new DatabaseException("Gagal mengambil data sparepart: " + e.getMessage(), e);
        }
    }

    public int insert(Sparepart sparepart) {
        String sql = "INSERT INTO sparepart (nama, kategori, harga_satuan, stok, stok_minimum) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, sparepart.getNama());
            ps.setString(2, sparepart.getKategori());
            ps.setDouble(3, sparepart.getHargaSatuan());
            ps.setInt(4, sparepart.getStok());
            ps.setInt(5, sparepart.getStokMinimum());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    sparepart.setId(id);
                    return id;
                }
            }
            return 0;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menambahkan sparepart: " + e.getMessage(), e);
        }
    }

    public void update(Sparepart sparepart) {
        String sql = "UPDATE sparepart SET nama = ?, kategori = ?, harga_satuan = ?, stok = ?, stok_minimum = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sparepart.getNama());
            ps.setString(2, sparepart.getKategori());
            ps.setDouble(3, sparepart.getHargaSatuan());
            ps.setInt(4, sparepart.getStok());
            ps.setInt(5, sparepart.getStokMinimum());
            ps.setInt(6, sparepart.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memperbarui sparepart: " + e.getMessage(), e);
        }
    }

    public boolean isUsedInServis(int sparepartId) {
        String sql = "SELECT COUNT(*) FROM penggunaan_sparepart WHERE sparepart_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sparepartId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memeriksa penggunaan sparepart: " + e.getMessage(), e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM sparepart WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menghapus sparepart: " + e.getMessage(), e);
        }
    }

    public int countLowStock() {
        String sql = "SELECT COUNT(*) FROM sparepart WHERE stok <= stok_minimum";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menghitung stok menipis: " + e.getMessage(), e);
        }
    }

    private Sparepart mapRow(ResultSet rs) throws SQLException {
        return new Sparepart(
                rs.getInt("id"),
                rs.getString("nama"),
                rs.getString("kategori"),
                rs.getDouble("harga_satuan"),
                rs.getInt("stok"),
                rs.getInt("stok_minimum")
        );
    }
}
