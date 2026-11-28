package com.fixpoint.model;

import com.fixpoint.exception.ValidationException;
import com.fixpoint.util.ValidationUtil;
import java.sql.Timestamp;

/**
 * Model detail penggunaan sparepart pada sebuah servis (komposisi dari Servis).
 */
public class PenggunaanSparepart {
    private int id;
    private int servisId;
    private int sparepartId;
    private String namaSparepart;
    private int jumlah;
    private double hargaSatuan;
    private double subtotal;
    private Timestamp tanggalPakai;

    public PenggunaanSparepart() {
    }

    public PenggunaanSparepart(int servisId, Sparepart sparepart, int jumlah) {
        if (jumlah <= 0) {
            throw new ValidationException("Jumlah sparepart harus lebih dari 0.");
        }
        if (sparepart == null) {
            throw new ValidationException("Sparepart wajib dipilih.");
        }
        this.servisId = servisId;
        this.sparepartId = sparepart.getId();
        this.namaSparepart = sparepart.getNama();
        this.jumlah = jumlah;
        this.hargaSatuan = sparepart.getHargaSatuan();
        hitungSubtotal();
    }

    public double hitungSubtotal() {
        this.subtotal = this.jumlah * this.hargaSatuan;
        return this.subtotal;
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

    public int getSparepartId() {
        return sparepartId;
    }

    public void setSparepartId(int sparepartId) {
        this.sparepartId = sparepartId;
    }

    public String getNamaSparepart() {
        return namaSparepart;
    }

    public void setNamaSparepart(String namaSparepart) {
        this.namaSparepart = namaSparepart;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        if (jumlah <= 0) {
            throw new ValidationException("Jumlah sparepart harus lebih dari 0.");
        }
        this.jumlah = jumlah;
        hitungSubtotal();
    }

    public double getHargaSatuan() {
        return hargaSatuan;
    }

    public void setHargaSatuan(double hargaSatuan) {
        ValidationUtil.validateFiniteAmount(hargaSatuan, "Harga satuan sparepart", false);
        this.hargaSatuan = hargaSatuan;
        hitungSubtotal();
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    public Timestamp getTanggalPakai() {
        return tanggalPakai;
    }

    public void setTanggalPakai(Timestamp tanggalPakai) {
        this.tanggalPakai = tanggalPakai;
    }
}
