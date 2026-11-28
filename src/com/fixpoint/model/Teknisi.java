package com.fixpoint.model;

/**
 * Representasi aktor Teknisi yang mewarisi Pengguna.
 */
public class Teknisi extends Pengguna {
    private String spesialisasi;

    public Teknisi() {
        super();
        setRole("TEKNISI");
    }

    public Teknisi(int id, String nama, String username, String passwordHash,
                   String spesialisasi, String noTelepon, boolean aktif) {
        super(id, nama, username, passwordHash, "TEKNISI", noTelepon, aktif);
        this.spesialisasi = spesialisasi;
    }

    public String getSpesialisasi() {
        return spesialisasi;
    }

    public void setSpesialisasi(String spesialisasi) {
        this.spesialisasi = spesialisasi;
    }

    @Override
    public String getLabelAkses() {
        String spec = (spesialisasi != null && !spesialisasi.isBlank()) ? spesialisasi : "Umum";
        return "Teknisi (" + spec + ")";
    }

    @Override
    public boolean matchesKeyword(String keyword) {
        if (super.matchesKeyword(keyword)) {
            return true;
        }
        return spesialisasi != null && spesialisasi.toLowerCase().contains(keyword.toLowerCase());
    }

    @Override
    public String toString() {
        if (spesialisasi != null && !spesialisasi.isBlank()) {
            return getNama() + " [" + spesialisasi + "]";
        }
        return getNama();
    }
}
