package com.fixpoint.config;

import com.fixpoint.exception.DatabaseException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Mengelola koneksi JDBC ke database MySQL (Laragon lokal).
 */
public final class DatabaseConnection {
    private static final String HOST = "localhost";
    private static final String PORT = "3306";
    private static final String DB_NAME = "fixpoint_db";
    private static final String URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DB_NAME
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private DatabaseConnection() {
    }

    /**
     * Membuka dan mengembalikan koneksi baru ke database MySQL.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Menguji apakah koneksi ke database dapat dilakukan.
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * Memastikan koneksi tersedia atau melempar DatabaseException dengan pesan jelas.
     */
    public static void ensureConnected() {
        try (Connection conn = getConnection()) {
            if (conn == null || conn.isClosed()) {
                throw new DatabaseException("Koneksi ke database fixpoint_db gagal dibuka.");
            }
        } catch (SQLException e) {
            throw new DatabaseException(
                    "Tidak dapat terhubung ke MySQL (fixpoint_db). Pastikan Laragon / MySQL berjalan dan database sudah diimpor.\nDetail: "
                            + e.getMessage(),
                    e);
        }
    }
}
