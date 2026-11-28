package com.fixpoint.service;

import com.fixpoint.dao.PelangganDAO;
import com.fixpoint.exception.BusinessRuleException;
import com.fixpoint.model.Pelanggan;
import com.fixpoint.util.ValidationUtil;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service logika bisnis untuk pengelolaan data Pelanggan.
 */
public class PelangganService {
    private final PelangganDAO pelangganDAO = new PelangganDAO();

    public List<Pelanggan> getAll() {
        return pelangganDAO.findAll();
    }

    public List<Pelanggan> search(String keyword) {
        return pelangganDAO.findAll().stream()
                .filter(p -> p.matchesKeyword(keyword))
                .collect(Collectors.toList());
    }

    public Pelanggan save(Pelanggan pelanggan) {
        validate(pelanggan);
        if (pelanggan.getId() == 0) {
            pelangganDAO.insert(pelanggan);
        } else {
            pelangganDAO.update(pelanggan);
        }
        return pelanggan;
    }

    public void delete(int id) {
        if (pelangganDAO.hasActiveDependencies(id)) {
            throw new BusinessRuleException(
                    "Pelanggan tidak dapat dihapus karena masih memiliki data perangkat atau riwayat servis.");
        }
        pelangganDAO.delete(id);
    }

    public int countAll() {
        return pelangganDAO.countAll();
    }

    private void validate(Pelanggan p) {
        p.setNama(ValidationUtil.requireNonEmpty(p.getNama(), "Nama pelanggan"));
        ValidationUtil.validatePhone(p.getNoTelepon(), "Nomor telepon");
        p.setNoTelepon(p.getNoTelepon().trim());
        ValidationUtil.validateOptionalEmail(p.getEmail());
        if (p.getEmail() != null) {
            p.setEmail(p.getEmail().trim());
        }
        if (p.getAlamat() != null) {
            p.setAlamat(p.getAlamat().trim());
        }
    }
}
