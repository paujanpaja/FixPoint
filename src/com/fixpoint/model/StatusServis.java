package com.fixpoint.model;

/**
 * Enum status resmi alur pengerjaan servis FixPoint.
 */
public enum StatusServis {
    MENUNGGU_PEMERIKSAAN("Menunggu Pemeriksaan"),
    SEDANG_DIPERIKSA("Sedang Diperiksa"),
    MENUNGGU_PERSETUJUAN("Menunggu Persetujuan"),
    SEDANG_DIPERBAIKI("Sedang Diperbaiki"),
    SELESAI("Selesai"),
    DIAMBIL_PELANGGAN("Diambil Pelanggan"),
    DIBATALKAN("Dibatalkan");

    private final String label;

    StatusServis(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static StatusServis fromDb(String value) {
        if (value == null) {
            return MENUNGGU_PEMERIKSAAN;
        }
        return StatusServis.valueOf(value.trim().toUpperCase());
    }

    @Override
    public String toString() {
        return label;
    }
}
