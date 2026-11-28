package com.fixpoint.controller;

import com.fixpoint.model.Pelanggan;
import com.fixpoint.model.Perangkat;
import java.util.List;

/**
 * Controller untuk pengelolaan data Perangkat (Smartphone & Laptop).
 */
public class PerangkatController {
    private final AppContext context;

    public PerangkatController(AppContext context) {
        this.context = context;
    }

    public List<Perangkat> getAll(String keyword, String tipeFilter) {
        return context.getPerangkatService().search(keyword, tipeFilter);
    }

    public List<Pelanggan> getDaftarPelanggan() {
        return context.getPelangganService().getAll();
    }

    public Perangkat save(Perangkat perangkat) {
        return context.getPerangkatService().save(perangkat);
    }

    public void delete(int id) {
        context.getPerangkatService().delete(id);
    }
}
