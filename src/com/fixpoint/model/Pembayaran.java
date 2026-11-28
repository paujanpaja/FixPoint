package com.fixpoint.model;

import com.fixpoint.exception.ValidationException;
import com.fixpoint.util.ValidationUtil;
import java.sql.Timestamp;

/**
 * Model transaksi pembayaran servis.
 */
public class Pembayaran {
    private int id;
    private int servisId;
    private String kodeServis;
    private String namaPelanggan;
    private String metodeBayar; // TUNAI, TRANSFER, QRIS
    private double jumlahBayar;
    private Timestamp tanggalBayar;
    private String status; // LUNAS, DIBATALKAN

    public Pembayaran() {
        this.status = "LUNAS";
    }

    public Pembayaran(int servisId, String metodeBayar, double jumlahBayar) {
        if (servisId <= 0) {
            throw new IllegalArgumentException("ID servis tidak valid.");
        }
        String metode = ValidationUtil.requireNonEmpty(metodeBayar, "Metode pembayaran").toUpperCase();
        if (!metode.equals("TUNAI") && !metode.equals("TRANSFER") && !metode.equals("QRIS")) {
            throw new ValidationException("Metode pembayaran harus TUNAI, TRANSFER, atau QRIS.");
        }
        ValidationUtil.validateFiniteAmount(jumlahBayar, "Jumlah bayar", false);
        this.servisId = servisId;
        this.metodeBayar = metode;
        this.jumlahBayar = jumlahBayar;
        this.status = "LUNAS";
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

    public String getKodeServis() {
        return kodeServis;
    }

    public void setKodeServis(String kodeServis) {
        this.kodeServis = kodeServis;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public void setNamaPelanggan(String namaPelanggan) {
        this.namaPelanggan = namaPelanggan;
    }

    public String getMetodeBayar() {
        return metodeBayar;
    }

    public void setMetodeBayar(String metodeBayar) {
        this.metodeBayar = metodeBayar;
    }

    public double getJumlahBayar() {
        return jumlahBayar;
    }

    public void setJumlahBayar(double jumlahBayar) {
        this.jumlahBayar = jumlahBayar;
    }

    public Timestamp getTanggalBayar() {
        return tanggalBayar;
    }

    public void setTanggalBayar(Timestamp tanggalBayar) {
        this.tanggalBayar = tanggalBayar;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
