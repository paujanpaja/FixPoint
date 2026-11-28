package com.fixpoint.model;

import com.fixpoint.exception.InsufficientStockException;
import com.fixpoint.exception.ValidationException;

/**
 * Model data Sparepart / suku cadang perangkat.
 */
public class Sparepart implements Searchable {
    private int id;
    private String nama;
    private String kategori;
    private double hargaSatuan;
    private int stok;
    private int stokMinimum;

    public Sparepart() {
        this.stokMinimum = 5;
    }

    public Sparepart(int id, String nama, String kategori, double hargaSatuan, int stok, int stokMinimum) {
        this.id = id;
        this.nama = nama;
        this.kategori = kategori;
        this.hargaSatuan = hargaSatuan;
        this.stok = stok;
        this.stokMinimum = stokMinimum;
    }

    public boolean cekKetersediaan(int jumlah) {
        return jumlah > 0 && this.stok >= jumlah;
    }

    public void kurangiStok(int jumlah) {
        if (!cekKetersediaan(jumlah)) {
            throw new InsufficientStockException(
                    "Stok sparepart '" + nama + "' tidak mencukupi. Tersedia: " + stok + ", diminta: " + jumlah);
        }
        this.stok -= jumlah;
    }

    public void tambahStok(int jumlah) {
        if (jumlah <= 0) {
            throw new ValidationException("Jumlah penambahan stok harus lebih dari 0.");
        }
        this.stok += jumlah;
    }

    public boolean isStokMenipis() {
        return stok <= stokMinimum;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public double getHargaSatuan() {
        return hargaSatuan;
    }

    public void setHargaSatuan(double hargaSatuan) {
        if (hargaSatuan <= 0 || Double.isNaN(hargaSatuan) || Double.isInfinite(hargaSatuan)) {
            throw new ValidationException("Harga satuan harus berupa angka lebih dari 0.");
        }
        this.hargaSatuan = hargaSatuan;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        if (stok < 0) {
            throw new ValidationException("Stok tidak boleh negatif.");
        }
        this.stok = stok;
    }

    public int getStokMinimum() {
        return stokMinimum;
    }

    public void setStokMinimum(int stokMinimum) {
        if (stokMinimum < 0) {
            throw new ValidationException("Stok minimum tidak boleh negatif.");
        }
        this.stokMinimum = stokMinimum;
    }

    @Override
    public boolean matchesKeyword(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return true;
        }
        String k = keyword.toLowerCase();
        return (nama != null && nama.toLowerCase().contains(k))
                || (kategori != null && kategori.toLowerCase().contains(k));
    }

    @Override
    public String toString() {
        return nama + " (Stok: " + stok + ")";
    }
}
