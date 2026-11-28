package com.fixpoint.model;

import java.sql.Timestamp;

/**
 * Abstract class dasar untuk pengguna sistem (Admin dan Teknisi).
 * Menerapkan Abstraction dan Encapsulation.
 */
public abstract class Pengguna implements Searchable {
    private int id;
    private String nama;
    private String username;
    private String passwordHash;
    private String role;
    private String noTelepon;
    private boolean aktif;
    private Timestamp createdAt;

    protected Pengguna() {
        this.aktif = true;
    }

    protected Pengguna(int id, String nama, String username, String passwordHash,
                       String role, String noTelepon, boolean aktif) {
        this.id = id;
        this.nama = nama;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.noTelepon = noTelepon;
        this.aktif = aktif;
    }

    /**
     * Method polimorfik untuk menampilkan label hak akses sesuai peran.
     */
    public abstract String getLabelAkses();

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

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getNoTelepon() {
        return noTelepon;
    }

    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public boolean matchesKeyword(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return true;
        }
        String k = keyword.toLowerCase();
        return (nama != null && nama.toLowerCase().contains(k))
                || (username != null && username.toLowerCase().contains(k))
                || (noTelepon != null && noTelepon.toLowerCase().contains(k));
    }

    @Override
    public String toString() {
        return nama != null ? nama : username;
    }
}
