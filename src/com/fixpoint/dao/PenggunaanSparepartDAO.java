package com.fixpoint.dao;

import com.fixpoint.config.DatabaseConnection;
import com.fixpoint.exception.DatabaseException;
import com.fixpoint.exception.InsufficientStockException;
import com.fixpoint.model.PenggunaanSparepart;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk mencatat penggunaan sparepart dan memperbarui stok secara atomik.
 */
public class PenggunaanSparepartDAO {

    public List<PenggunaanSparepart> findByServisId(int servisId) {
        String sql = "SELECT ps.id, ps.servis_id, ps.sparepart_id, sp.nama AS nama_sparepart, "
                + "ps.jumlah, ps.harga_satuan, ps.subtotal, ps.tanggal_pakai "
                + "FROM penggunaan_sparepart ps "
                + "JOIN sparepart sp ON ps.sparepart_id = sp.id "
                + "WHERE ps.servis_id = ? ORDER BY ps.tanggal_pakai ASC";
        List<PenggunaanSparepart> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, servisId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PenggunaanSparepart item = new PenggunaanSparepart();
                    item.setId(rs.getInt("id"));
                    item.setServisId(rs.getInt("servis_id"));
                    item.setSparepartId(rs.getInt("sparepart_id"));
                    item.setNamaSparepart(rs.getString("nama_sparepart"));
                    item.setJumlah(rs.getInt("jumlah"));
                    item.setHargaSatuan(rs.getDouble("harga_satuan"));
                    item.setSubtotal(rs.getDouble("subtotal"));
                    item.setTanggalPakai(rs.getTimestamp("tanggal_pakai"));
                    list.add(item);
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat penggunaan sparepart: " + e.getMessage(), e);
        }
    }

    /**
     * Mencatat pemakaian sparepart sekaligus mengurangi stok dalam satu transaksi SQL.
     */
    public void catatPemakaianDanKurangiStok(int servisId, int sparepartId, int jumlah) {
        String lockSql = "SELECT nama, harga_satuan, stok FROM sparepart WHERE id = ? FOR UPDATE";
        String insertSql = "INSERT INTO penggunaan_sparepart (servis_id, sparepart_id, jumlah, harga_satuan, subtotal) "
                + "VALUES (?, ?, ?, ?, ?)";
        String updateStokSql = "UPDATE sparepart SET stok = stok - ? WHERE id = ?";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            String namaPart;
            double hargaSatuan;
            int stokSaatIni;
            try (PreparedStatement lockPs = conn.prepareStatement(lockSql)) {
                lockPs.setInt(1, sparepartId);
                try (ResultSet rs = lockPs.executeQuery()) {
                    if (!rs.next()) {
                        throw new DatabaseException("Sparepart tidak ditemukan.");
                    }
                    namaPart = rs.getString("nama");
                    hargaSatuan = rs.getDouble("harga_satuan");
                    stokSaatIni = rs.getInt("stok");
                }
            }

            if (stokSaatIni < jumlah) {
                throw new InsufficientStockException(
                        "Stok '" + namaPart + "' tidak mencukupi. Tersedia: " + stokSaatIni + ", diminta: " + jumlah);
            }

            double subtotal = hargaSatuan * jumlah;
            try (PreparedStatement insPs = conn.prepareStatement(insertSql)) {
                insPs.setInt(1, servisId);
                insPs.setInt(2, sparepartId);
                insPs.setInt(3, jumlah);
                insPs.setDouble(4, hargaSatuan);
                insPs.setDouble(5, subtotal);
                insPs.executeUpdate();
            }

            try (PreparedStatement updPs = conn.prepareStatement(updateStokSql)) {
                updPs.setInt(1, jumlah);
                updPs.setInt(2, sparepartId);
                updPs.executeUpdate();
            }

            conn.commit();
        } catch (InsufficientStockException | DatabaseException ex) {
            rollbackQuietly(conn);
            throw ex;
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw new DatabaseException("Gagal mencatat penggunaan sparepart: " + e.getMessage(), e);
        } finally {
            closeQuietly(conn);
        }
    }

    public void kembalikanStokDanHapusPemakaian(int servisId) {
        List<PenggunaanSparepart> terpakai = findByServisId(servisId);
        if (terpakai.isEmpty()) return;

        String restoreStokSql = "UPDATE sparepart SET stok = stok + ? WHERE id = ?";
        String deleteSql = "DELETE FROM penggunaan_sparepart WHERE servis_id = ?";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);
            try (PreparedStatement upd = conn.prepareStatement(restoreStokSql)) {
                for (PenggunaanSparepart item : terpakai) {
                    upd.setInt(1, item.getJumlah());
                    upd.setInt(2, item.getSparepartId());
                    upd.addBatch();
                }
                upd.executeBatch();
            }
            try (PreparedStatement del = conn.prepareStatement(deleteSql)) {
                del.setInt(1, servisId);
                del.executeUpdate();
            }
            conn.commit();
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw new DatabaseException("Gagal mengembalikan stok sparepart: " + e.getMessage(), e);
        } finally {
            closeQuietly(conn);
        }
    }

    private void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
        }
    }

    private void closeQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (SQLException ignored) {
            }
        }
    }
}
