package com.fixpoint.model;

import java.sql.Timestamp;

/**
 * Model data Diagnosis kerusakan perangkat (komposisi dari Servis).
 */
public class Diagnosis {
    private int id;
    private int servisId;
    private String deskripsi;
    private String tingkatKerusakan; // RINGAN, SEDANG, BERAT
    private Timestamp tanggalDiagnosis;

    public Diagnosis() {
    }

    public Diagnosis(int id, int servisId, String deskripsi, String tingkatKerusakan, Timestamp tanggalDiagnosis) {
        this.id = id;
        this.servisId = servisId;
        this.deskripsi = deskripsi;
        this.tingkatKerusakan = tingkatKerusakan;
        this.tanggalDiagnosis = tanggalDiagnosis;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getServisId() {
        return servisId;
    }

    public void setServisId(int servisId) {
        this.servisId = servisId;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public String getTingkatKerusakan() {
        return tingkatKerusakan;
    }

    public void setTingkatKerusakan(String tingkatKerusakan) {
        this.tingkatKerusakan = tingkatKerusakan;
    }

    public Timestamp getTanggalDiagnosis() {
        return tanggalDiagnosis;
    }

    public void setTanggalDiagnosis(Timestamp tanggalDiagnosis) {
        this.tanggalDiagnosis = tanggalDiagnosis;
    }
}
