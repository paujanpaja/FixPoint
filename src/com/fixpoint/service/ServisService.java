package com.fixpoint.service;

import com.fixpoint.dao.DiagnosisDAO;
import com.fixpoint.dao.EstimasiBiayaDAO;
import com.fixpoint.dao.PembayaranDAO;
import com.fixpoint.dao.PenggunaanSparepartDAO;
import com.fixpoint.dao.ServisDAO;
import com.fixpoint.exception.BusinessRuleException;
import com.fixpoint.exception.ValidationException;
import com.fixpoint.model.Diagnosis;
import com.fixpoint.model.EstimasiBiaya;
import com.fixpoint.model.PenggunaanSparepart;
import com.fixpoint.model.Servis;
import com.fixpoint.model.StatusServis;
import com.fixpoint.util.CodeGenerator;
import com.fixpoint.util.ValidationUtil;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import com.fixpoint.dao.PelangganDAO;
import com.fixpoint.dao.PerangkatDAO;
import com.fixpoint.dao.PenggunaDAO;
import com.fixpoint.model.Pelanggan;
import com.fixpoint.model.Perangkat;
import com.fixpoint.model.Pengguna;
import com.fixpoint.model.Teknisi;

/**
 * Service utama yang menegakkan seluruh aturan bisnis siklus perbaikan perangkat.
 */
public class ServisService {
    private final ServisDAO servisDAO = new ServisDAO();
    private final DiagnosisDAO diagnosisDAO = new DiagnosisDAO();
    private final EstimasiBiayaDAO estimasiDAO = new EstimasiBiayaDAO();
    private final PenggunaanSparepartDAO penggunaanDAO = new PenggunaanSparepartDAO();
    private final PembayaranDAO pembayaranDAO = new PembayaranDAO();
    private final PelangganDAO pelangganDAO = new PelangganDAO();
    private final PerangkatDAO perangkatDAO = new PerangkatDAO();
    private final PenggunaDAO penggunaDAO = new PenggunaDAO();

    public List<Servis> getAll() {
        List<Servis> list = servisDAO.findAll();
        list.forEach(this::hydrateLightweight);
        return list;
    }

    public List<Servis> getByTeknisi(int teknisiId) {
        List<Servis> list = servisDAO.findByTeknisiId(teknisiId);
        list.forEach(this::hydrateLightweight);
        return list;
    }

    public List<Servis> search(String keyword, StatusServis statusFilter, Integer teknisiId) {
        List<Servis> base = teknisiId != null ? getByTeknisi(teknisiId) : getAll();
        return base.stream()
                .filter(s -> statusFilter == null || s.getStatus() == statusFilter)
                .filter(s -> s.matchesKeyword(keyword))
                .collect(Collectors.toList());
    }

    public List<Servis> getSiapBayar() {
        List<Servis> list = servisDAO.findByStatus(StatusServis.SELESAI);
        list.forEach(this::hydrateFull);
        return list;
    }

    public Servis getDetail(int servisId) {
        Servis s = servisDAO.findById(servisId);
        if (s != null) {
            hydrateFull(s);
        }
        return s;
    }

    /**
     * Pendaftaran servis baru oleh Admin.
     */
    public Servis daftarServis(int pelangganId, int perangkatId, int teknisiId, String keluhan, String catatan) {
        if (pelangganId <= 0) {
            throw new ValidationException("Pelanggan wajib dipilih.");
        }
        if (perangkatId <= 0) {
            throw new ValidationException("Perangkat wajib dipilih.");
        }
        if (teknisiId <= 0) {
            throw new ValidationException("Teknisi penanggung jawab wajib dipilih.");
        }
        
// Validasi keberadaan pelanggan
        Pelanggan pelanggan = pelangganDAO.findById(pelangganId);
        if (pelanggan == null) {
            throw new ValidationException("Data pelanggan tidak ditemukan.");
        }

        // Validasi keberadaan perangkat
        Perangkat perangkat = perangkatDAO.findById(perangkatId);
        if (perangkat == null) {
            throw new ValidationException("Data perangkat tidak ditemukan.");
        }

        // Pastikan perangkat merupakan milik pelanggan yang dipilih
        if (perangkat.getPelangganId() != pelangganId) {
            throw new BusinessRuleException(
                    "Perangkat yang dipilih bukan milik pelanggan tersebut."
            );
        }

        // Validasi akun teknisi
        Pengguna pengguna = penggunaDAO.findById(teknisiId);
        if (!(pengguna instanceof Teknisi)) {
            throw new ValidationException(
                    "Pengguna yang dipilih bukan teknisi."
            );
        }

        // Pastikan teknisi masih aktif
        Teknisi teknisi = (Teknisi) pengguna;
        if (!teknisi.isAktif()) {
            throw new BusinessRuleException(
                    "Teknisi yang dipilih sedang tidak aktif."
            );
        }

        String cleanKeluhan = ValidationUtil.requireNonEmpty(keluhan, "Keluhan kerusakan");

        int seq = servisDAO.countTodayServis() + 1;
        String kode = CodeGenerator.generateKodeServis(seq);
        while (servisDAO.existsByKode(kode)) {
            seq++;
            kode = CodeGenerator.generateKodeServis(seq);
        }

        Servis s = new Servis();
        s.setKodeServis(kode);
        s.setPelangganId(pelangganId);
        s.setPerangkatId(perangkatId);
        s.setTeknisiId(teknisiId);
        s.setKeluhan(cleanKeluhan);
        s.setCatatanTambahan(catatan != null ? catatan.trim() : null);
        s.setStatus(StatusServis.MENUNGGU_PEMERIKSAAN);
        servisDAO.insert(s);
        return getDetail(s.getId());
    }

    /**
     * Teknisi memulai pemeriksaan perangkat.
     */
    public void mulaiPemeriksaan(int servisId) {
        Servis s = requireServis(servisId);
        if (s.getStatus() != StatusServis.MENUNGGU_PEMERIKSAAN) {
            throw new BusinessRuleException("Pemeriksaan hanya dapat dimulai dari status 'Menunggu Pemeriksaan'.");
        }
        if (s.getTeknisi() == null || !s.getTeknisi().isAktif()) {
            throw new BusinessRuleException("Teknisi yang ditugaskan tidak aktif. Silakan alihkan ke teknisi aktif.");
        }
        servisDAO.updateStatus(servisId, StatusServis.SEDANG_DIPERIKSA, null);
    }

    /**
     * Teknisi menyimpan diagnosis dan estimasi biaya -> status menjadi MENUNGGU_PERSETUJUAN.
     */
    public void simpanDiagnosisDanEstimasi(int servisId, String deskripsiDiagnosis, String tingkatKerusakan,
                                           double biayaJasa, double biayaSparepart, String catatanEstimasi) {
        Servis s = requireServis(servisId);
        if (s.getStatus() != StatusServis.MENUNGGU_PEMERIKSAAN
                && s.getStatus() != StatusServis.SEDANG_DIPERIKSA
                && s.getStatus() != StatusServis.MENUNGGU_PERSETUJUAN) {
            throw new BusinessRuleException(
                    "Diagnosis dan estimasi hanya dapat dicatat pada tahap pemeriksaan atau menunggu persetujuan.");
        }

        String desc = ValidationUtil.requireNonEmpty(deskripsiDiagnosis, "Deskripsi diagnosis");
        String tingkat = ValidationUtil.requireNonEmpty(tingkatKerusakan, "Tingkat kerusakan");
        String tingkatNormal = tingkat.toUpperCase();
        if (!tingkatNormal.equals("RINGAN")
                && !tingkatNormal.equals("SEDANG")
                && !tingkatNormal.equals("BERAT")) {
            throw new ValidationException("Tingkat kerusakan harus RINGAN, SEDANG, atau BERAT.");
        }
        ValidationUtil.validateFiniteAmount(biayaJasa, "Biaya jasa", true);
        ValidationUtil.validateFiniteAmount(biayaSparepart, "Biaya sparepart", true);
        if (biayaJasa + biayaSparepart <= 0) {
            throw new ValidationException("Total estimasi biaya harus lebih dari 0.");
        }

        Diagnosis diag = new Diagnosis();
        diag.setServisId(servisId);
        diag.setDeskripsi(desc);
        diag.setTingkatKerusakan(tingkatNormal);
        diagnosisDAO.saveOrUpdate(diag);

        EstimasiBiaya est = new EstimasiBiaya();
        est.setServisId(servisId);
        est.setBiayaJasa(biayaJasa);
        est.setBiayaSparepart(biayaSparepart);
        est.hitungTotal();
        est.setCatatan(catatanEstimasi != null ? catatanEstimasi.trim() : null);
        estimasiDAO.saveOrUpdate(est);

        servisDAO.updateStatus(servisId, StatusServis.MENUNGGU_PERSETUJUAN, null);
    }

    /**
     * Admin mencatat keputusan persetujuan atau penolakan pelanggan atas estimasi biaya.
     */
    public void catatPersetujuanPelanggan(int servisId, boolean disetujui, String catatanKeputusan) {
        Servis s = requireServis(servisId);
        if (s.getStatus() != StatusServis.MENUNGGU_PERSETUJUAN) {
            throw new BusinessRuleException("Persetujuan hanya dapat dicatat ketika status 'Menunggu Persetujuan'.");
        }
        if (s.getEstimasiBiaya() == null) {
            throw new BusinessRuleException("Estimasi biaya belum dibuat oleh teknisi.");
        }

        if (disetujui) {
            estimasiDAO.updateKeputusan(servisId, "DISETUJUI", catatanKeputusan);
            servisDAO.updateStatus(servisId, StatusServis.SEDANG_DIPERBAIKI, null);
        } else {
            estimasiDAO.updateKeputusan(servisId, "DITOLAK", catatanKeputusan);
            servisDAO.updateStatus(servisId, StatusServis.DIBATALKAN, Timestamp.from(Instant.now()));
        }
    }

    /**
     * Teknisi mencatat penggunaan sparepart selama proses perbaikan (mengurangi stok).
     */
    public void catatPenggunaanSparepart(int servisId, int sparepartId, int jumlah) {
        Servis s = requireServis(servisId);
        if (s.getStatus() != StatusServis.SEDANG_DIPERBAIKI) {
            throw new BusinessRuleException(
                    "Penggunaan sparepart hanya diperbolehkan setelah estimasi disetujui (status 'Sedang Diperbaiki').");
        }
        if (jumlah <= 0) {
            throw new ValidationException("Jumlah sparepart harus lebih dari 0.");
        }
        penggunaanDAO.catatPemakaianDanKurangiStok(servisId, sparepartId, jumlah);
    }

    /**
     * Teknisi menyelesaikan perbaikan -> status menjadi SELESAI.
     */
    public void selesaikanPerbaikan(int servisId) {
        Servis s = requireServis(servisId);
        if (s.getStatus() != StatusServis.SEDANG_DIPERBAIKI) {
            throw new BusinessRuleException("Servis hanya dapat diselesaikan dari status 'Sedang Diperbaiki'.");
        }
        servisDAO.updateStatus(servisId, StatusServis.SELESAI, Timestamp.from(Instant.now()));
    }

    /**
     * Admin membatalkan servis (hanya sebelum perbaikan selesai / dibayar).
     */
    public void batalkanServis(int servisId) {
        Servis s = requireServis(servisId);
        if (s.getStatus() == StatusServis.SELESAI
                || s.getStatus() == StatusServis.DIAMBIL_PELANGGAN
                || s.getStatus() == StatusServis.DIBATALKAN) {
            throw new BusinessRuleException("Servis dengan status '" + s.getStatus().getLabel() + "' tidak dapat dibatalkan.");
        }
        penggunaanDAO.kembalikanStokDanHapusPemakaian(servisId);
        servisDAO.updateStatus(servisId, StatusServis.DIBATALKAN, Timestamp.from(Instant.now()));
    }


    public Map<String, Integer> getStatusSummary() {
        return servisDAO.countByStatusSummary();
    }

    private Servis requireServis(int servisId) {
        Servis s = getDetail(servisId);
        if (s == null) {
            throw new BusinessRuleException("Data servis tidak ditemukan.");
        }
        return s;
    }

    private void hydrateLightweight(Servis s) {
        s.setEstimasiBiaya(estimasiDAO.findByServisId(s.getId()));
        List<PenggunaanSparepart> parts = penggunaanDAO.findByServisId(s.getId());
        s.setDaftarSparepart(parts);
    }

    private void hydrateFull(Servis s) {
        s.setDiagnosis(diagnosisDAO.findByServisId(s.getId()));
        s.setEstimasiBiaya(estimasiDAO.findByServisId(s.getId()));
        s.setDaftarSparepart(penggunaanDAO.findByServisId(s.getId()));
        s.setPembayaran(pembayaranDAO.findByServisId(s.getId()));
    }
}
