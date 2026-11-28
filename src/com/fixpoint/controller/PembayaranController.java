package com.fixpoint.controller;

import com.fixpoint.model.Pembayaran;
import com.fixpoint.model.Servis;
import java.util.List;

/**
 * Controller untuk proses pembayaran dan riwayat transaksi.
 */
public class PembayaranController {
    private final AppContext context;

    public PembayaranController(AppContext context) {
        this.context = context;
    }

    public List<Servis> getServisSiapBayar() {
        return context.getServisService().getSiapBayar();
    }

    public List<Pembayaran> getRiwayatPembayaran(String keyword, String metodeFilter) {
        return context.getPembayaranService().search(keyword, metodeFilter);
    }

    public Pembayaran prosesPembayaran(int servisId, String metodeBayar, double jumlahBayar) {
        return context.getPembayaranService().prosesPembayaran(servisId, metodeBayar, jumlahBayar);
    }
}
