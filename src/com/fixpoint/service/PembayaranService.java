package com.fixpoint.service;

import com.fixpoint.dao.PembayaranDAO;
import com.fixpoint.exception.BusinessRuleException;
import com.fixpoint.exception.ValidationException;
import com.fixpoint.model.Pembayaran;
import com.fixpoint.model.Servis;
import com.fixpoint.model.StatusServis;
import com.fixpoint.util.ValidationUtil;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service logika bisnis untuk pencatatan pembayaran dan riwayat transaksi.
 */
public class PembayaranService {
    private final PembayaranDAO pembayaranDAO = new PembayaranDAO();
    private final ServisService servisService = new ServisService();

    public List<Pembayaran> getAll() {
        return pembayaranDAO.findAll();
    }

    public List<Pembayaran> search(String keyword, String metodeFilter) {
        return pembayaranDAO.findAll().stream()
                .filter(p -> metodeFilter == null || "SEMUA".equalsIgnoreCase(metodeFilter)
                        || metodeFilter.equalsIgnoreCase(p.getMetodeBayar()))
                .filter(p -> {
                    if (keyword == null || keyword.trim().isEmpty()) {
                        return true;
                    }
                    String k = keyword.toLowerCase();
                    return (p.getKodeServis() != null && p.getKodeServis().toLowerCase().contains(k))
                            || (p.getNamaPelanggan() != null && p.getNamaPelanggan().toLowerCase().contains(k));
                })
                .collect(Collectors.toList());
    }

    public Pembayaran prosesPembayaran(int servisId, String metodeBayar, double jumlahBayar) {
        Servis s = servisService.getDetail(servisId);
        if (s == null) {
            throw new BusinessRuleException("Data servis tidak ditemukan.");
        }
        if (s.getStatus() != StatusServis.SELESAI) {
            throw new BusinessRuleException(
                    "Pembayaran hanya dapat dilakukan setelah servis berstatus 'Selesai'.");
        }
        if (pembayaranDAO.findByServisId(servisId) != null) {
            throw new BusinessRuleException("Servis ini sudah memiliki catatan pembayaran.");
        }

        String metode = ValidationUtil.requireNonEmpty(metodeBayar, "Metode pembayaran").toUpperCase();
        if (!metode.equals("TUNAI") && !metode.equals("TRANSFER") && !metode.equals("QRIS")) {
            throw new ValidationException("Metode pembayaran harus TUNAI, TRANSFER, atau QRIS.");
        }
        ValidationUtil.validateFiniteAmount(jumlahBayar, "Jumlah bayar", false);
        double totalTagihan = s.hitungTotalTagihanAktual();
        if (totalTagihan <= 0) {
            throw new BusinessRuleException("Total tagihan tidak valid (Rp 0). Periksa kembali biaya jasa/sparepart.");
        }
        if (jumlahBayar < totalTagihan) {
            throw new ValidationException("Jumlah bayar tidak boleh kurang dari total tagihan.");
        }


        Pembayaran p = new Pembayaran(servisId, metode, totalTagihan);
        pembayaranDAO.prosesPembayaran(p);
        return pembayaranDAO.findByServisId(servisId);
    }

    public double getTotalPendapatan() {
        return pembayaranDAO.sumTotalPendapatan();
    }
}
