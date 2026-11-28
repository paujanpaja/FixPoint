package com.fixpoint.model;

/**
 * Abstract class dasar untuk perangkat yang diperbaiki (Smartphone dan Laptop).
 * Menerapkan Abstraction, Encapsulation, Inheritance, dan Polymorphism.
 */
public abstract class Perangkat implements Searchable {
    private int id;
    private int pelangganId;
    private String namaPelanggan;
    private String tipePerangkat;
    private String merek;
    private String model;
    private String serialNumber;

    protected Perangkat() {
    }

    protected Perangkat(int id, int pelangganId, String tipePerangkat,
                        String merek, String model, String serialNumber) {
        this.id = id;
        this.pelangganId = pelangganId;
        this.tipePerangkat = tipePerangkat;
        this.merek = merek;
        this.model = model;
        this.serialNumber = serialNumber;
    }

    /**
     * Method polimorfik: mengembalikan informasi detail perangkat sesuai jenisnya.
     */
    public abstract String getInfoPerangkat();

    /**
     * Method polimorfik: mengembalikan ringkasan spesifikasi teknis perangkat.
     */
    public abstract String getRingkasanSpesifikasi();

    /**
     * Method polimorfik: mengembalikan biaya pemeriksaan dasar berdasarkan jenis perangkat.
     */
    public abstract double getBiayaPemeriksaanDasar();

    /**
     * Method polimorfik: mengembalikan masa garansi standar (hari) berdasarkan jenis perangkat.
     */
    public abstract int getGaransiStandarHari();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getPelangganId() {
        return pelangganId;
    }

    public void setPelangganId(int pelangganId) {
        this.pelangganId = pelangganId;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public void setNamaPelanggan(String namaPelanggan) {
        this.namaPelanggan = namaPelanggan;
    }

    public String getTipePerangkat() {
        return tipePerangkat;
    }

    public void setTipePerangkat(String tipePerangkat) {
        this.tipePerangkat = tipePerangkat;
    }

    public String getMerek() {
        return merek;
    }

    public void setMerek(String merek) {
        this.merek = merek;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    @Override
    public boolean matchesKeyword(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return true;
        }
        String k = keyword.toLowerCase();
        return (merek != null && merek.toLowerCase().contains(k))
                || (model != null && model.toLowerCase().contains(k))
                || (serialNumber != null && serialNumber.toLowerCase().contains(k))
                || (tipePerangkat != null && tipePerangkat.toLowerCase().contains(k))
                || (namaPelanggan != null && namaPelanggan.toLowerCase().contains(k));
    }

    @Override
    public String toString() {
        return "[" + tipePerangkat + "] " + merek + " " + model;
    }
}
