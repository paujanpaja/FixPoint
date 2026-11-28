package com.fixpoint.controller;

import com.fixpoint.service.AuthService;
import com.fixpoint.service.PelangganService;
import com.fixpoint.service.PembayaranService;
import com.fixpoint.service.PerangkatService;
import com.fixpoint.service.ServisService;
import com.fixpoint.service.SparepartService;
import com.fixpoint.service.TeknisiService;

/**
 * Konteks aplikasi terpusat yang menyimpan instance service dan sesi pengguna aktif.
 */
public class AppContext {
    private final AuthService authService = new AuthService();
    private final PelangganService pelangganService = new PelangganService();
    private final PerangkatService perangkatService = new PerangkatService();
    private final TeknisiService teknisiService = new TeknisiService();
    private final SparepartService sparepartService = new SparepartService();
    private final ServisService servisService = new ServisService();
    private final PembayaranService pembayaranService = new PembayaranService();

    public AuthService getAuthService() {
        return authService;
    }

    public PelangganService getPelangganService() {
        return pelangganService;
    }

    public PerangkatService getPerangkatService() {
        return perangkatService;
    }

    public TeknisiService getTeknisiService() {
        return teknisiService;
    }

    public SparepartService getSparepartService() {
        return sparepartService;
    }

    public ServisService getServisService() {
        return servisService;
    }

    public PembayaranService getPembayaranService() {
        return pembayaranService;
    }
}
