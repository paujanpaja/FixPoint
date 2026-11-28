package com.fixpoint.model;

/**
 * Representasi aktor Admin yang mewarisi Pengguna.
 */
public class Admin extends Pengguna {
    public Admin() {
        super();
        setRole("ADMIN");
    }

    public Admin(int id, String nama, String username, String passwordHash,
                 String noTelepon, boolean aktif) {
        super(id, nama, username, passwordHash, "ADMIN", noTelepon, aktif);
    }

    @Override
    public String getLabelAkses() {
        return "Administrator (Akses Penuh)";
    }
}
