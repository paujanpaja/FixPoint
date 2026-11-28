package com.fixpoint.dao;

import com.fixpoint.config.DatabaseConnection;
import com.fixpoint.exception.DatabaseException;
import com.fixpoint.model.Laptop;
import com.fixpoint.model.Pelanggan;
import com.fixpoint.model.Perangkat;
import com.fixpoint.model.Servis;
import com.fixpoint.model.Smartphone;
import com.fixpoint.model.StatusServis;
import com.fixpoint.model.Teknisi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO untuk mengelola transaksi Servis beserta relasi Pelanggan, Perangkat, dan Teknisi.
 */
public class ServisDAO {

    private static final String BASE_SELECT =
            "SELECT s.id, s.kode_servis, s.pelanggan_id, s.perangkat_id, s.teknisi_id, "
            + "s.keluhan, s.status, s.catatan_tambahan, s.tanggal_masuk, s.tanggal_selesai, "
            + "pl.nama AS pl_nama, pl.no_telepon AS pl_telp, pl.alamat AS pl_alamat, pl.email AS pl_email, pl.tanggal_daftar AS pl_tgl, "
            + "pr.tipe_perangkat, pr.merek, pr.model, pr.serial_number, pr.imei, pr.ukuran_layar, pr.processor, pr.ram_size, "
            + "tk.nama AS tk_nama, tk.username AS tk_user, tk.spesialisasi AS tk_spec, tk.no_telepon AS tk_telp, tk.aktif AS tk_aktif "
            + "FROM servis s "
            + "JOIN pelanggan pl ON s.pelanggan_id = pl.id "
            + "JOIN perangkat pr ON s.perangkat_id = pr.id "
            + "JOIN pengguna tk ON s.teknisi_id = tk.id ";

    public List<Servis> findAll() {
        String sql = BASE_SELECT + "ORDER BY s.tanggal_masuk DESC, s.id DESC";
        return queryList(sql, null);
    }

    public List<Servis> findByTeknisiId(int teknisiId) {
        String sql = BASE_SELECT + "WHERE s.teknisi_id = ? ORDER BY s.tanggal_masuk DESC, s.id DESC";
        return queryList(sql, teknisiId);
    }

    public List<Servis> findByStatus(StatusServis status) {
        String sql = BASE_SELECT + "WHERE s.status = ? ORDER BY s.tanggal_masuk DESC, s.id DESC";
        List<Servis> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat data servis berdasarkan status: " + e.getMessage(), e);
        }
    }

    public Servis findById(int id) {
        String sql = BASE_SELECT + "WHERE s.id = ?";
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
            throw new DatabaseException("Gagal mengambil detail servis: " + e.getMessage(), e);
        }
    }

    public int countTodayServis() {
        String sql = "SELECT COUNT(*) FROM servis WHERE DATE(tanggal_masuk) = CURRENT_DATE";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menghitung servis hari ini: " + e.getMessage(), e);
        }
    }

    public boolean existsByKode(String kodeServis) {
        String sql = "SELECT COUNT(*) FROM servis WHERE kode_servis = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodeServis);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memeriksa kode servis: " + e.getMessage(), e);
        }
    }

    public int insert(Servis servis) {
        String sql = "INSERT INTO servis (kode_servis, pelanggan_id, perangkat_id, teknisi_id, keluhan, status, catatan_tambahan) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, servis.getKodeServis());
            ps.setInt(2, servis.getPelangganId());
            ps.setInt(3, servis.getPerangkatId());
            ps.setInt(4, servis.getTeknisiId());
            ps.setString(5, servis.getKeluhan());
            ps.setString(6, servis.getStatus().name());
            ps.setString(7, servis.getCatatanTambahan());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    servis.setId(id);
                    return id;
                }
            }
            return 0;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mendaftarkan servis: " + e.getMessage(), e);
        }
    }

    public void updateStatus(int servisId, StatusServis status, Timestamp tanggalSelesai) {
        String sql = tanggalSelesai != null
                ? "UPDATE servis SET status = ?, tanggal_selesai = ? WHERE id = ?"
                : "UPDATE servis SET status = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            if (tanggalSelesai != null) {
                ps.setTimestamp(2, tanggalSelesai);
                ps.setInt(3, servisId);
            } else {
                ps.setInt(2, servisId);
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memperbarui status servis: " + e.getMessage(), e);
        }
    }

    public Map<String, Integer> countByStatusSummary() {
        String sql = "SELECT status, COUNT(*) AS jumlah FROM servis GROUP BY status";
        Map<String, Integer> map = new LinkedHashMap<>();
        for (StatusServis st : StatusServis.values()) {
            map.put(st.name(), 0);
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("status"), rs.getInt("jumlah"));
            }
            return map;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat statistik status servis: " + e.getMessage(), e);
        }
    }

    private List<Servis> queryList(String sql, Integer intParam) {
        List<Servis> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (intParam != null) {
                ps.setInt(1, intParam);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat daftar servis: " + e.getMessage(), e);
        }
    }

    private Servis mapRow(ResultSet rs) throws SQLException {
        Servis s = new Servis();
        s.setId(rs.getInt("id"));
        s.setKodeServis(rs.getString("kode_servis"));
        s.setPelangganId(rs.getInt("pelanggan_id"));
        s.setPerangkatId(rs.getInt("perangkat_id"));
        s.setTeknisiId(rs.getInt("teknisi_id"));
        s.setKeluhan(rs.getString("keluhan"));
        s.setStatus(StatusServis.fromDb(rs.getString("status")));
        s.setCatatanTambahan(rs.getString("catatan_tambahan"));
        s.setTanggalMasuk(rs.getTimestamp("tanggal_masuk"));
        s.setTanggalSelesai(rs.getTimestamp("tanggal_selesai"));

        Pelanggan pl = new Pelanggan(
                rs.getInt("pelanggan_id"),
                rs.getString("pl_nama"),
                rs.getString("pl_telp"),
                rs.getString("pl_alamat"),
                rs.getString("pl_email"),
                rs.getDate("pl_tgl")
        );
        s.setPelanggan(pl);

        String tipe = rs.getString("tipe_perangkat");
        Perangkat pr;
        if ("SMARTPHONE".equalsIgnoreCase(tipe)) {
            pr = new Smartphone(
                    rs.getInt("perangkat_id"),
                    rs.getInt("pelanggan_id"),
                    rs.getString("merek"),
                    rs.getString("model"),
                    rs.getString("serial_number"),
                    rs.getString("imei"),
                    rs.getString("ukuran_layar")
            );
        } else {
            pr = new Laptop(
                    rs.getInt("perangkat_id"),
                    rs.getInt("pelanggan_id"),
                    rs.getString("merek"),
                    rs.getString("model"),
                    rs.getString("serial_number"),
                    rs.getString("processor"),
                    rs.getString("ram_size")
            );
        }
        pr.setNamaPelanggan(pl.getNama());
        s.setPerangkat(pr);

        Teknisi tk = new Teknisi(
                rs.getInt("teknisi_id"),
                rs.getString("tk_nama"),
                rs.getString("tk_user"),
                "",
                rs.getString("tk_spec"),
                rs.getString("tk_telp"),
                rs.getBoolean("tk_aktif")
        );
        s.setTeknisi(tk);
        return s;
    }
}
