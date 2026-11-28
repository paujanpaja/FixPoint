package com.fixpoint.model;

/**
 * Representasi perangkat Smartphone yang mewarisi Perangkat.
 */
public class Smartphone extends Perangkat {
    private String imei;
    private String ukuranLayar;

    public Smartphone() {
        super();
        setTipePerangkat("SMARTPHONE");
    }

    public Smartphone(int id, int pelangganId, String merek, String model,
                      String serialNumber, String imei, String ukuranLayar) {
        super(id, pelangganId, "SMARTPHONE", merek, model, serialNumber);
        this.imei = imei;
        this.ukuranLayar = ukuranLayar;
    }

    public String getImei() {
        return imei;
    }

    public void setImei(String imei) {
        this.imei = imei;
    }

    public String getUkuranLayar() {
        return ukuranLayar;
    }

    public void setUkuranLayar(String ukuranLayar) {
        this.ukuranLayar = ukuranLayar;
    }

    @Override
    public String getInfoPerangkat() {
        return String.format("Smartphone %s %s (IMEI: %s, Layar: %s)",
                getMerek(), getModel(),
                imei != null && !imei.isBlank() ? imei : "-",
                ukuranLayar != null && !ukuranLayar.isBlank() ? ukuranLayar : "-");
    }

    @Override
    public String getRingkasanSpesifikasi() {
        String i = (imei != null && !imei.isBlank()) ? "IMEI: " + imei : "IMEI: -";
        String l = (ukuranLayar != null && !ukuranLayar.isBlank()) ? "Layar: " + ukuranLayar : "Layar: -";
        return i + " | " + l;
    }

    @Override
    public double getBiayaPemeriksaanDasar() {
        return 50000.0;
    }

    @Override
    public int getGaransiStandarHari() {
        return 30;
    }

    @Override
    public boolean matchesKeyword(String keyword) {
        if (super.matchesKeyword(keyword)) {
            return true;
        }
        return imei != null && imei.toLowerCase().contains(keyword.toLowerCase());
    }
}
