package com.fixpoint.controller;

import com.fixpoint.model.Pengguna;
import com.fixpoint.model.Servis;
import com.fixpoint.model.StatusServis;
import java.util.List;
import java.util.Map;

/**
 * Controller untuk memuat data ringkasan Dashboard.
 */
public class DashboardController {
    private final AppContext context;

    public DashboardController(AppContext context) {
        this.context = context;
    }

    public Map<String, Integer> getStatusSummary() {
        return context.getServisService().getStatusSummary();
    }

    public int getTotalPelanggan() {
        return context.getPelangganService().countAll();
    }

    public int getLowStockSparepart() {
        return context.getSparepartService().countLowStock();
    }

    public double getTotalPendapatan() {
        return context.getPembayaranService().getTotalPendapatan();
    }

    public List<Servis> getRecentServis() {
        Pengguna user = context.getAuthService().getCurrentUser();
        List<Servis> list = (user != null && context.getAuthService().isTeknisi())
                ? context.getServisService().getByTeknisi(user.getId())
                : context.getServisService().getAll();
        return list.size() > 8 ? list.subList(0, 8) : list;
    }

    public int countServisAktif(Map<String, Integer> summary) {
        return summary.getOrDefault(StatusServis.MENUNGGU_PEMERIKSAAN.name(), 0)
                + summary.getOrDefault(StatusServis.SEDANG_DIPERIKSA.name(), 0)
                + summary.getOrDefault(StatusServis.MENUNGGU_PERSETUJUAN.name(), 0)
                + summary.getOrDefault(StatusServis.SEDANG_DIPERBAIKI.name(), 0);
    }
}
