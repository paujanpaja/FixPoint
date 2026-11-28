package com.fixpoint.controller;

import com.fixpoint.model.Sparepart;
import java.util.List;

/**
 * Controller untuk pengelolaan stok Sparepart.
 */
public class SparepartController {
    private final AppContext context;

    public SparepartController(AppContext context) {
        this.context = context;
    }

    public List<Sparepart> getAll(String keyword, boolean onlyLowStock) {
        return context.getSparepartService().search(keyword, onlyLowStock);
    }

    public Sparepart save(Sparepart sp) {
        return context.getSparepartService().save(sp);
    }

    public void delete(int id) {
        context.getSparepartService().delete(id);
    }
}
