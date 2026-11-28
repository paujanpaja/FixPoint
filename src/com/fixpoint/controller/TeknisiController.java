package com.fixpoint.controller;

import com.fixpoint.model.Teknisi;
import java.util.List;

/**
 * Controller untuk pengelolaan data Teknisi.
 */
public class TeknisiController {
    private final AppContext context;

    public TeknisiController(AppContext context) {
        this.context = context;
    }

    public List<Teknisi> getAll(String keyword) {
        return context.getTeknisiService().search(keyword);
    }

    public Teknisi save(Teknisi teknisi, String rawPassword) {
        return context.getTeknisiService().save(teknisi, rawPassword);
    }

    public void delete(int id) {
        context.getTeknisiService().delete(id);
    }
}
