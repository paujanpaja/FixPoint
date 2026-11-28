package com.fixpoint.model;

/**
 * Representasi perangkat Laptop yang mewarisi Perangkat.
 */
public class Laptop extends Perangkat {
    private String processor;
    private String ramSize;

    public Laptop() {
        super();
        setTipePerangkat("LAPTOP");
    }

    public Laptop(int id, int pelangganId, String merek, String model,
                  String serialNumber, String processor, String ramSize) {
        super(id, pelangganId, "LAPTOP", merek, model, serialNumber);
        this.processor = processor;
        this.ramSize = ramSize;
    }

    public String getProcessor() {
        return processor;
    }

    public void setProcessor(String processor) {
        this.processor = processor;
    }

    public String getRamSize() {
        return ramSize;
    }

    public void setRamSize(String ramSize) {
        this.ramSize = ramSize;
    }

    @Override
    public String getInfoPerangkat() {
        return String.format("Laptop %s %s (CPU: %s, RAM: %s)",
                getMerek(), getModel(),
                processor != null && !processor.isBlank() ? processor : "-",
                ramSize != null && !ramSize.isBlank() ? ramSize : "-");
    }

    @Override
    public String getRingkasanSpesifikasi() {
        String p = (processor != null && !processor.isBlank()) ? "CPU: " + processor : "CPU: -";
        String r = (ramSize != null && !ramSize.isBlank()) ? "RAM: " + ramSize : "RAM: -";
        return p + " | " + r;
    }

    @Override
    public double getBiayaPemeriksaanDasar() {
        return 75000.0;
    }

    @Override
    public int getGaransiStandarHari() {
        return 60;
    }

    @Override
    public boolean matchesKeyword(String keyword) {
        if (super.matchesKeyword(keyword)) {
            return true;
        }
        String k = keyword.toLowerCase();
        return (processor != null && processor.toLowerCase().contains(k))
                || (ramSize != null && ramSize.toLowerCase().contains(k));
    }
}
