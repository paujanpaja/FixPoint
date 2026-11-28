package com.fixpoint.model;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

/**
 * Model data Pelanggan (tidak memiliki akun login, dikelola oleh Admin).
 */
public class Pelanggan implements Searchable {
    private int id;
    private String nama;
    private String noTelepon;
    private String alamat;
    private String email;
    private Date tanggalDaftar;
    private final List<Perangkat> daftarPerangkat = new ArrayList<>();

    public Pelanggan() {
    }

    public Pelanggan(int id, String nama, String noTelepon, String alamat, String email, Date tanggalDaftar) {
        this.id = id;
        this.nama = nama;
        this.noTelepon = noTelepon;
        this.alamat = alamat;
        this.email = email;
        this.tanggalDaftar = tanggalDaftar;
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

    public String getNoTelepon() {
        return noTelepon;
    }

    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Date getTanggalDaftar() {
        return tanggalDaftar;
    }

    public void setTanggalDaftar(Date tanggalDaftar) {
        this.tanggalDaftar = tanggalDaftar;
    }

    public List<Perangkat> getDaftarPerangkat() {
        return daftarPerangkat;
    }

    public void tambahPerangkat(Perangkat perangkat) {
        if (perangkat != null) {
            this.daftarPerangkat.add(perangkat);
        }
    }

    @Override
    public boolean matchesKeyword(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return true;
        }
        String k = keyword.toLowerCase();
        return (nama != null && nama.toLowerCase().contains(k))
                || (noTelepon != null && noTelepon.toLowerCase().contains(k))
                || (email != null && email.toLowerCase().contains(k))
                || (alamat != null && alamat.toLowerCase().contains(k));
    }

    @Override
    public String toString() {
        return nama + " (" + noTelepon + ")";
    }
}
