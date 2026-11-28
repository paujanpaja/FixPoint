package com.fixpoint.model;

import com.fixpoint.util.CurrencyUtil;
import com.fixpoint.util.DateUtil;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Model utama transaksi Servis perangkat.
 * Menggabungkan Association (Pelanggan, Perangkat, Teknisi, Pembayaran)
 * dan Composition (Diagnosis, EstimasiBiaya, PenggunaanSparepart).
 */
public class Servis implements Searchable, Reportable {
    private int id;
    private String kodeServis;
    private int pelangganId;
    private int perangkatId;
    private int teknisiId;

    // Objek relasi (Association)
    private Pelanggan pelanggan;
    private Perangkat perangkat;
    private Teknisi teknisi;

    // Objek komposisi (Composition)
    private Diagnosis diagnosis;
    private EstimasiBiaya estimasiBiaya;
    private final List<PenggunaanSparepart> daftarSparepart = new ArrayList<>();
    private Pembayaran pembayaran;

    private String keluhan;
    private StatusServis status;
    private String catatanTambahan;
    private Timestamp tanggalMasuk;
    private Timestamp tanggalSelesai;

    public Servis() {
        this.status = StatusServis.MENUNGGU_PEMERIKSAAN;
    }

    public double hitungTotalSparepartTerpakai() {
        return daftarSparepart.stream()
                .mapToDouble(PenggunaanSparepart::getSubtotal)
                .sum();
    }

    public double hitungTotalTagihanAktual() {
        double jasa = estimasiBiaya != null ? estimasiBiaya.getBiayaJasa() : 0;
        double partAktual = hitungTotalSparepartTerpakai();

        // Jika perbaikan sudah selesai, tagih berdasarkan sparepart yang benar-benar terpakai
        if (status == StatusServis.SELESAI || status == StatusServis.DIAMBIL_PELANGGAN) {
            return jasa + partAktual;
        }
        // Selama belum selesai, tampilkan aktual jika sudah ada part dipakai, atau estimasi awal
        if (partAktual > 0) {
            return jasa + partAktual;
        }
        return estimasiBiaya != null ? estimasiBiaya.getTotalBiaya() : 0;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getKodeServis() {
        return kodeServis;
    }

    public void setKodeServis(String kodeServis) {
        this.kodeServis = kodeServis;
    }

    public int getPelangganId() {
        return pelangganId;
    }

    public void setPelangganId(int pelangganId) {
        this.pelangganId = pelangganId;
    }

    public int getPerangkatId() {
        return perangkatId;
    }

    public void setPerangkatId(int perangkatId) {
        this.perangkatId = perangkatId;
    }

    public int getTeknisiId() {
        return teknisiId;
    }

    public void setTeknisiId(int teknisiId) {
        this.teknisiId = teknisiId;
    }

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    public void setPelanggan(Pelanggan pelanggan) {
        this.pelanggan = pelanggan;
        if (pelanggan != null) {
            this.pelangganId = pelanggan.getId();
        }
    }

    public Perangkat getPerangkat() {
        return perangkat;
    }

    public void setPerangkat(Perangkat perangkat) {
        this.perangkat = perangkat;
        if (perangkat != null) {
            this.perangkatId = perangkat.getId();
        }
    }

    public Teknisi getTeknisi() {
        return teknisi;
    }

    public void setTeknisi(Teknisi teknisi) {
        this.teknisi = teknisi;
        if (teknisi != null) {
            this.teknisiId = teknisi.getId();
        }
    }

    public Diagnosis getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(Diagnosis diagnosis) {
        this.diagnosis = diagnosis;
    }

    public EstimasiBiaya getEstimasiBiaya() {
        return estimasiBiaya;
    }

    public void setEstimasiBiaya(EstimasiBiaya estimasiBiaya) {
        this.estimasiBiaya = estimasiBiaya;
    }

    public List<PenggunaanSparepart> getDaftarSparepart() {
        return daftarSparepart;
    }

    public void setDaftarSparepart(List<PenggunaanSparepart> items) {
        this.daftarSparepart.clear();
        if (items != null) {
            this.daftarSparepart.addAll(items);
        }
    }

    public Pembayaran getPembayaran() {
        return pembayaran;
    }

    public void setPembayaran(Pembayaran pembayaran) {
        this.pembayaran = pembayaran;
    }

    public String getKeluhan() {
        return keluhan;
    }

    public void setKeluhan(String keluhan) {
        this.keluhan = keluhan;
    }

    public StatusServis getStatus() {
        return status;
    }

    public void setStatus(StatusServis status) {
        this.status = status;
    }

    public String getCatatanTambahan() {
        return catatanTambahan;
    }

    public void setCatatanTambahan(String catatanTambahan) {
        this.catatanTambahan = catatanTambahan;
    }

    public Timestamp getTanggalMasuk() {
        return tanggalMasuk;
    }

    public void setTanggalMasuk(Timestamp tanggalMasuk) {
        this.tanggalMasuk = tanggalMasuk;
    }

    public Timestamp getTanggalSelesai() {
        return tanggalSelesai;
    }

    public void setTanggalSelesai(Timestamp tanggalSelesai) {
        this.tanggalSelesai = tanggalSelesai;
    }

    @Override
    public boolean matchesKeyword(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return true;
        }
        String k = keyword.toLowerCase();
        return (kodeServis != null && kodeServis.toLowerCase().contains(k))
                || (keluhan != null && keluhan.toLowerCase().contains(k))
                || (pelanggan != null && pelanggan.matchesKeyword(k))
                || (perangkat != null && perangkat.matchesKeyword(k))
                || (teknisi != null && teknisi.matchesKeyword(k));
    }

    @Override
    public String generateSummaryReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("Kode Servis : ").append(kodeServis).append("\n");
        sb.append("Tanggal     : ").append(DateUtil.formatTimestamp(tanggalMasuk)).append("\n");
        sb.append("Status      : ").append(status.getLabel()).append("\n");
        if (pelanggan != null) {
            sb.append("Pelanggan   : ").append(pelanggan.getNama()).append(" (").append(pelanggan.getNoTelepon()).append(")\n");
        }
        if (perangkat != null) {
            sb.append("Perangkat   : ").append(perangkat.getInfoPerangkat()).append("\n");
            sb.append("Garansi     : ").append(perangkat.getGaransiStandarHari()).append(" hari\n");
        }
        if (teknisi != null) {
            sb.append("Teknisi     : ").append(teknisi.getNama()).append("\n");
        }
        sb.append("Total Biaya : ").append(CurrencyUtil.formatRupiah(hitungTotalTagihanAktual()));
        return sb.toString();
    }
}
