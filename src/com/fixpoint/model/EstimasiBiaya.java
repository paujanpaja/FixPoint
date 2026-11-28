package com.fixpoint.model;

import com.fixpoint.util.ValidationUtil;
import java.sql.Timestamp;

/**
 * Model data Estimasi Biaya perbaikan (komposisi dari Servis).
 */
public class EstimasiBiaya {
    private int id;
    private int servisId;
    private double biayaJasa;
    private double biayaSparepart;
    private double totalBiaya;
    private String statusPersetujuan; // MENUNGGU, DISETUJUI, DITOLAK
    private String catatan;
    private Timestamp tanggalEstimasi;
    private Timestamp tanggalKeputusan;

    public EstimasiBiaya() {
        this.statusPersetujuan = "MENUNGGU";
    }

    public EstimasiBiaya(int id, int servisId, double biayaJasa, double biayaSparepart,
                         String statusPersetujuan, String catatan) {
        this.id = id;
        this.servisId = servisId;
        setBiayaJasa(biayaJasa);
        setBiayaSparepart(biayaSparepart);
        this.statusPersetujuan = statusPersetujuan;
        this.catatan = catatan;
    }

    public double hitungTotal() {
        this.totalBiaya = this.biayaJasa + this.biayaSparepart;
        return this.totalBiaya;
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

    public double getBiayaJasa() {
        return biayaJasa;
    }

    public void setBiayaJasa(double biayaJasa) {
        ValidationUtil.validateFiniteAmount(biayaJasa, "Biaya jasa", true);
        this.biayaJasa = biayaJasa;
        hitungTotal();
    }

    public double getBiayaSparepart() {
        return biayaSparepart;
    }

    public void setBiayaSparepart(double biayaSparepart) {
        ValidationUtil.validateFiniteAmount(biayaSparepart, "Biaya sparepart", true);
        this.biayaSparepart = biayaSparepart;
        hitungTotal();
    }

    public double getTotalBiaya() {
        return totalBiaya;
    }

    public void setTotalBiaya(double totalBiaya) {
        this.totalBiaya = totalBiaya;
    }

    public String getStatusPersetujuan() {
        return statusPersetujuan;
    }

    public void setStatusPersetujuan(String statusPersetujuan) {
        this.statusPersetujuan = statusPersetujuan;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    public Timestamp getTanggalEstimasi() {
        return tanggalEstimasi;
    }

    public void setTanggalEstimasi(Timestamp tanggalEstimasi) {
        this.tanggalEstimasi = tanggalEstimasi;
    }

    public Timestamp getTanggalKeputusan() {
        return tanggalKeputusan;
    }

    public void setTanggalKeputusan(Timestamp tanggalKeputusan) {
        this.tanggalKeputusan = tanggalKeputusan;
    }
}
