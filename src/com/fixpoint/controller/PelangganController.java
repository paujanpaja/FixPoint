package com.fixpoint.controller;

import com.fixpoint.model.Pelanggan;
import java.util.List;

/**
 * Controller untuk pengelolaan data Pelanggan.
 */
public class PelangganController {
    private final AppContext context;

    public PelangganController(AppContext context) {
        this.context = context;
    }

    public List<Pelanggan> getAll(String keyword) {
        return context.getPelangganService().search(keyword);
    }

    public Pelanggan save(Pelanggan pelanggan) {
        return context.getPelangganService().save(pelanggan);
    }

    public void delete(int id) {
        context.getPelangganService().delete(id);
    }
}
