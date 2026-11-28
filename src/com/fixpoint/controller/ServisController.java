package com.fixpoint.controller;

import com.fixpoint.model.Pelanggan;
import com.fixpoint.model.Pengguna;
import com.fixpoint.model.Perangkat;
import com.fixpoint.model.Servis;
import com.fixpoint.model.Sparepart;
import com.fixpoint.model.StatusServis;
import com.fixpoint.model.Teknisi;
import java.util.List;

/**
 * Controller untuk pengelolaan alur Servis, pemeriksaan, diagnosis, estimasi, dan sparepart.
 */
public class ServisController {
    private final AppContext context;

    public ServisController(AppContext context) {
        this.context = context;
    }

    public List<Servis> getDaftarServis(String keyword, StatusServis statusFilter) {
        Pengguna current = context.getAuthService().getCurrentUser();
        Integer teknisiFilter = (current != null && context.getAuthService().isTeknisi()) ? current.getId() : null;
        return context.getServisService().search(keyword, statusFilter, teknisiFilter);
    }

    public Servis getDetail(int servisId) {
        return context.getServisService().getDetail(servisId);
    }

    public List<Pelanggan> getAllPelanggan() {
        return context.getPelangganService().getAll();
    }

    public List<Perangkat> getPerangkatByPelanggan(int pelangganId) {
        return context.getPerangkatService().getByPelanggan(pelangganId);
    }

    public List<Teknisi> getActiveTeknisi() {
        return context.getTeknisiService().getAll(true);
    }

    public List<Sparepart> getAvailableSparepart() {
        return context.getSparepartService().getAvailable();
    }

    public Servis daftarServis(int pelangganId, int perangkatId, int teknisiId, String keluhan, String catatan) {
        return context.getServisService().daftarServis(pelangganId, perangkatId, teknisiId, keluhan, catatan);
    }

    public void mulaiPemeriksaan(int servisId) {
        context.getServisService().mulaiPemeriksaan(servisId);
    }

    public void simpanDiagnosisDanEstimasi(int servisId, String deskripsi, String tingkat,
                                           double biayaJasa, double biayaSparepart, String catatan) {
        context.getServisService().simpanDiagnosisDanEstimasi(
                servisId, deskripsi, tingkat, biayaJasa, biayaSparepart, catatan);
    }

    public void catatPersetujuan(int servisId, boolean disetujui, String catatan) {
        context.getServisService().catatPersetujuanPelanggan(servisId, disetujui, catatan);
    }

    public void catatPenggunaanSparepart(int servisId, int sparepartId, int jumlah) {
        context.getServisService().catatPenggunaanSparepart(servisId, sparepartId, jumlah);
    }

    public void selesaikanPerbaikan(int servisId) {
        context.getServisService().selesaikanPerbaikan(servisId);
    }

    public void batalkanServis(int servisId) {
        context.getServisService().batalkanServis(servisId);
    }
}
