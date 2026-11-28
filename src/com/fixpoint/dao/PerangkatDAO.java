package com.fixpoint.dao;

import com.fixpoint.config.DatabaseConnection;
import com.fixpoint.exception.DatabaseException;
import com.fixpoint.model.Laptop;
import com.fixpoint.model.Perangkat;
import com.fixpoint.model.Smartphone;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk mengelola data Perangkat (Smartphone & Laptop).
 */
public class PerangkatDAO {

    public List<Perangkat> findAll() {
        String sql = "SELECT p.*, pl.nama AS nama_pelanggan FROM perangkat p "
                + "JOIN pelanggan pl ON p.pelanggan_id = pl.id ORDER BY p.id DESC";
        List<Perangkat> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat data perangkat: " + e.getMessage(), e);
        }
    }

    public List<Perangkat> findByPelangganId(int pelangganId) {
        String sql = "SELECT p.*, pl.nama AS nama_pelanggan FROM perangkat p "
                + "JOIN pelanggan pl ON p.pelanggan_id = pl.id WHERE p.pelanggan_id = ? ORDER BY p.id DESC";
        List<Perangkat> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pelangganId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat perangkat pelanggan: " + e.getMessage(), e);
        }
    }

    public Perangkat findById(int id) {
        String sql = "SELECT p.*, pl.nama AS nama_pelanggan FROM perangkat p "
                + "JOIN pelanggan pl ON p.pelanggan_id = pl.id WHERE p.id = ?";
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
            throw new DatabaseException("Gagal mengambil data perangkat: " + e.getMessage(), e);
        }
    }

    public int insert(Perangkat perangkat) {
        String sql = "INSERT INTO perangkat (pelanggan_id, tipe_perangkat, merek, model, serial_number, "
                + "imei, ukuran_layar, processor, ram_size) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindPerangkat(ps, perangkat);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    perangkat.setId(id);
                    return id;
                }
            }
            return 0;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menyimpan perangkat: " + e.getMessage(), e);
        }
    }

    public void update(Perangkat perangkat) {
        String sql = "UPDATE perangkat SET pelanggan_id = ?, tipe_perangkat = ?, merek = ?, model = ?, "
                + "serial_number = ?, imei = ?, ukuran_layar = ?, processor = ?, ram_size = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindPerangkat(ps, perangkat);
            ps.setInt(10, perangkat.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memperbarui perangkat: " + e.getMessage(), e);
        }
    }

    public boolean hasServis(int perangkatId) {
        String sql = "SELECT COUNT(*) FROM servis WHERE perangkat_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, perangkatId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memeriksa relasi servis perangkat: " + e.getMessage(), e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM perangkat WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menghapus perangkat: " + e.getMessage(), e);
        }
    }

    private void bindPerangkat(PreparedStatement ps, Perangkat perangkat) throws SQLException {
        ps.setInt(1, perangkat.getPelangganId());
        ps.setString(2, perangkat.getTipePerangkat());
        ps.setString(3, perangkat.getMerek());
        ps.setString(4, perangkat.getModel());
        ps.setString(5, perangkat.getSerialNumber());
        if (perangkat instanceof Smartphone s) {
            ps.setString(6, s.getImei());
            ps.setString(7, s.getUkuranLayar());
            ps.setString(8, null);
            ps.setString(9, null);
        } else if (perangkat instanceof Laptop l) {
            ps.setString(6, null);
            ps.setString(7, null);
            ps.setString(8, l.getProcessor());
            ps.setString(9, l.getRamSize());
        } else {
            ps.setString(6, null);
            ps.setString(7, null);
            ps.setString(8, null);
            ps.setString(9, null);
        }
    }

    private Perangkat mapRow(ResultSet rs) throws SQLException {
        String tipe = rs.getString("tipe_perangkat");
        Perangkat p;
        if ("SMARTPHONE".equalsIgnoreCase(tipe)) {
            p = new Smartphone(
                    rs.getInt("id"),
                    rs.getInt("pelanggan_id"),
                    rs.getString("merek"),
                    rs.getString("model"),
                    rs.getString("serial_number"),
                    rs.getString("imei"),
                    rs.getString("ukuran_layar")
            );
        } else {
            p = new Laptop(
                    rs.getInt("id"),
                    rs.getInt("pelanggan_id"),
                    rs.getString("merek"),
                    rs.getString("model"),
                    rs.getString("serial_number"),
                    rs.getString("processor"),
                    rs.getString("ram_size")
            );
        }
        p.setNamaPelanggan(rs.getString("nama_pelanggan"));
        return p;
    }
}
