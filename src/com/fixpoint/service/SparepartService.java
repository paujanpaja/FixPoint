package com.fixpoint.service;

import com.fixpoint.dao.SparepartDAO;
import com.fixpoint.exception.BusinessRuleException;
import com.fixpoint.exception.ValidationException;
import com.fixpoint.model.Sparepart;
import com.fixpoint.util.ValidationUtil;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service logika bisnis untuk pengelolaan stok Sparepart.
 */
public class SparepartService {
    private final SparepartDAO sparepartDAO = new SparepartDAO();

    public List<Sparepart> getAll() {
        return sparepartDAO.findAll();
    }

    public List<Sparepart> getAvailable() {
        return sparepartDAO.findAvailable();
    }

    public List<Sparepart> search(String keyword, boolean onlyLowStock) {
        return sparepartDAO.findAll().stream()
                .filter(sp -> !onlyLowStock || sp.isStokMenipis())
                .filter(sp -> sp.matchesKeyword(keyword))
                .collect(Collectors.toList());
    }

    public Sparepart save(Sparepart sp) {
        sp.setNama(ValidationUtil.requireNonEmpty(sp.getNama(), "Nama sparepart"));
        sp.setKategori(ValidationUtil.requireNonEmpty(sp.getKategori(), "Kategori"));
        if (sp.getHargaSatuan() <= 0) {
            throw new ValidationException("Harga satuan harus lebih dari 0.");
        }
        if (sp.getStok() < 0) {
            throw new ValidationException("Stok tidak boleh negatif.");
        }
        if (sp.getStokMinimum() < 0) {
            throw new ValidationException("Stok minimum tidak boleh negatif.");
        }

        if (sp.getId() == 0) {
            sparepartDAO.insert(sp);
        } else {
            sparepartDAO.update(sp);
        }
        return sp;
    }

    public void delete(int id) {
        if (sparepartDAO.isUsedInServis(id)) {
            throw new BusinessRuleException(
                    "Sparepart tidak dapat dihapus karena sudah pernah digunakan dalam transaksi servis.");
        }
        sparepartDAO.delete(id);
    }

    public int countLowStock() {
        return sparepartDAO.countLowStock();
    }
}
