-- ============================================================
-- FixPoint - Device Repair Management System
-- Database Schema
-- ============================================================

DROP DATABASE IF EXISTS fixpoint_db;
CREATE DATABASE fixpoint_db CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE fixpoint_db;

-- ------------------------------------------------------------
-- 1. Tabel Pengguna (Admin & Teknisi)
-- ------------------------------------------------------------
CREATE TABLE pengguna (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'TEKNISI') NOT NULL,
    spesialisasi VARCHAR(100) DEFAULT NULL,
    no_telepon VARCHAR(20) DEFAULT NULL,
    aktif BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 2. Tabel Pelanggan
-- ------------------------------------------------------------
CREATE TABLE pelanggan (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    no_telepon VARCHAR(20) NOT NULL,
    alamat TEXT,
    email VARCHAR(100),
    tanggal_daftar DATE DEFAULT (CURRENT_DATE),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 3. Tabel Perangkat (Smartphone & Laptop - Single Table Inheritance)
-- ------------------------------------------------------------
CREATE TABLE perangkat (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pelanggan_id INT NOT NULL,
    tipe_perangkat ENUM('SMARTPHONE', 'LAPTOP') NOT NULL,
    merek VARCHAR(50) NOT NULL,
    model VARCHAR(100) NOT NULL,
    serial_number VARCHAR(100),
    -- Atribut khusus Smartphone
    imei VARCHAR(20) DEFAULT NULL,
    ukuran_layar VARCHAR(20) DEFAULT NULL,
    -- Atribut khusus Laptop
    processor VARCHAR(100) DEFAULT NULL,
    ram_size VARCHAR(20) DEFAULT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (pelanggan_id) REFERENCES pelanggan(id) ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 4. Tabel Sparepart
-- ------------------------------------------------------------
CREATE TABLE sparepart (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    kategori VARCHAR(50),
    harga_satuan DECIMAL(12,2) NOT NULL,
    stok INT NOT NULL DEFAULT 0,
    stok_minimum INT DEFAULT 5,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 5. Tabel Servis
-- ------------------------------------------------------------
CREATE TABLE servis (
    id INT AUTO_INCREMENT PRIMARY KEY,
    kode_servis VARCHAR(20) UNIQUE NOT NULL,
    pelanggan_id INT NOT NULL,
    perangkat_id INT NOT NULL,
    teknisi_id INT NOT NULL,
    keluhan TEXT NOT NULL,
    status ENUM(
        'MENUNGGU_PEMERIKSAAN',
        'SEDANG_DIPERIKSA',
        'MENUNGGU_PERSETUJUAN',
        'SEDANG_DIPERBAIKI',
        'SELESAI',
        'DIAMBIL_PELANGGAN',
        'DIBATALKAN'
    ) NOT NULL DEFAULT 'MENUNGGU_PEMERIKSAAN',
    catatan_tambahan TEXT,
    tanggal_masuk TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    tanggal_selesai TIMESTAMP NULL DEFAULT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (pelanggan_id) REFERENCES pelanggan(id) ON UPDATE CASCADE,
    FOREIGN KEY (perangkat_id) REFERENCES perangkat(id) ON UPDATE CASCADE,
    FOREIGN KEY (teknisi_id) REFERENCES pengguna(id) ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 6. Tabel Diagnosis
-- ------------------------------------------------------------
CREATE TABLE diagnosis (
    id INT AUTO_INCREMENT PRIMARY KEY,
    servis_id INT NOT NULL UNIQUE,
    deskripsi TEXT NOT NULL,
    tingkat_kerusakan ENUM('RINGAN', 'SEDANG', 'BERAT') NOT NULL,
    tanggal_diagnosis TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (servis_id) REFERENCES servis(id) ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 7. Tabel Estimasi Biaya
-- ------------------------------------------------------------
CREATE TABLE estimasi_biaya (
    id INT AUTO_INCREMENT PRIMARY KEY,
    servis_id INT NOT NULL UNIQUE,
    biaya_jasa DECIMAL(12,2) NOT NULL DEFAULT 0,
    biaya_sparepart DECIMAL(12,2) NOT NULL DEFAULT 0,
    total_biaya DECIMAL(12,2) NOT NULL DEFAULT 0,
    status_persetujuan ENUM('MENUNGGU', 'DISETUJUI', 'DITOLAK') DEFAULT 'MENUNGGU',
    catatan TEXT,
    tanggal_estimasi TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    tanggal_keputusan TIMESTAMP NULL DEFAULT NULL,
    FOREIGN KEY (servis_id) REFERENCES servis(id) ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 8. Tabel Penggunaan Sparepart
-- ------------------------------------------------------------
CREATE TABLE penggunaan_sparepart (
    id INT AUTO_INCREMENT PRIMARY KEY,
    servis_id INT NOT NULL,
    sparepart_id INT NOT NULL,
    jumlah INT NOT NULL,
    harga_satuan DECIMAL(12,2) NOT NULL,
    subtotal DECIMAL(12,2) NOT NULL,
    tanggal_pakai TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (servis_id) REFERENCES servis(id) ON UPDATE CASCADE ON DELETE CASCADE,
    FOREIGN KEY (sparepart_id) REFERENCES sparepart(id) ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 9. Tabel Pembayaran
-- ------------------------------------------------------------
CREATE TABLE pembayaran (
    id INT AUTO_INCREMENT PRIMARY KEY,
    servis_id INT NOT NULL UNIQUE,
    metode_bayar ENUM('TUNAI', 'TRANSFER', 'QRIS') NOT NULL,
    jumlah_bayar DECIMAL(12,2) NOT NULL,
    tanggal_bayar TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status ENUM('LUNAS', 'DIBATALKAN') DEFAULT 'LUNAS',
    FOREIGN KEY (servis_id) REFERENCES servis(id) ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- DATA SEED
-- ============================================================

-- Password: admin123 (BCrypt hash)
INSERT INTO pengguna (nama, username, password_hash, role, no_telepon) VALUES
('Administrator', 'admin', '$2a$10$hhMaINDWhz3IcVgm5O5L3Op2fFcXr/MOrtgMB0r1NjymVo6MDLPx2', 'ADMIN', '081234567890');

-- Password: teknisi123 (BCrypt hash)
INSERT INTO pengguna (nama, username, password_hash, role, spesialisasi, no_telepon) VALUES
('Budi Santoso', 'budi', '$2a$10$Ni2IPbWgNekeNQnAnTkGaOufYxcUAHiKGXNJfGyUolsr84ul0pYx6', 'TEKNISI', 'Smartphone', '081345678901'),
('Rina Kartika', 'rina', '$2a$10$Ni2IPbWgNekeNQnAnTkGaOufYxcUAHiKGXNJfGyUolsr84ul0pYx6', 'TEKNISI', 'Laptop', '081456789012');

-- Data Pelanggan Contoh
INSERT INTO pelanggan (nama, no_telepon, alamat, email) VALUES
('Ahmad Fauzi', '081567890123', 'Jl. Merdeka No. 10, Tasikmalaya', 'ahmad.fauzi@email.com'),
('Siti Nurhaliza', '081678901234', 'Jl. Sudirman No. 25, Tasikmalaya', 'siti.nurhaliza@email.com'),
('Dedi Mulyadi', '081789012345', 'Jl. Asia Afrika No. 5, Tasikmalaya', 'dedi.mulyadi@email.com'),
('Lina Marlina', '081890123456', 'Jl. Pahlawan No. 15, Tasikmalaya', 'lina.marlina@email.com');

-- Data Perangkat Contoh
INSERT INTO perangkat (pelanggan_id, tipe_perangkat, merek, model, serial_number, imei, ukuran_layar) VALUES
(1, 'SMARTPHONE', 'Samsung', 'Galaxy S24 Ultra', 'SN-SAM-001', '123456789012345', '6.8 inch'),
(2, 'SMARTPHONE', 'iPhone', 'iPhone 15 Pro', 'SN-APL-001', '234567890123456', '6.1 inch');

INSERT INTO perangkat (pelanggan_id, tipe_perangkat, merek, model, serial_number, processor, ram_size) VALUES
(3, 'LAPTOP', 'ASUS', 'ROG Strix G16', 'SN-ASS-001', 'Intel Core i7-13650HX', '16 GB'),
(4, 'LAPTOP', 'Lenovo', 'ThinkPad X1 Carbon', 'SN-LNV-001', 'Intel Core i7-1365U', '16 GB');

-- Data Sparepart Contoh
INSERT INTO sparepart (nama, kategori, harga_satuan, stok, stok_minimum) VALUES
('LCD Samsung Galaxy S24 Ultra', 'LCD', 2500000.00, 5, 2),
('Baterai Samsung Galaxy S24 Ultra', 'Baterai', 350000.00, 10, 3),
('LCD iPhone 15 Pro', 'LCD', 3200000.00, 3, 2),
('Baterai iPhone 15 Pro', 'Baterai', 450000.00, 8, 3),
('Keyboard ASUS ROG', 'Keyboard', 850000.00, 4, 2),
('SSD NVMe 512GB', 'Storage', 750000.00, 6, 3),
('RAM DDR5 8GB', 'RAM', 550000.00, 10, 3),
('Charger Laptop Universal', 'Charger', 250000.00, 8, 3),
('Konektor Charging Type-C', 'Konektor', 150000.00, 15, 5),
('Thermal Paste', 'Lainnya', 50000.00, 20, 5);

SELECT 'Database fixpoint_db created successfully!' AS status;
