package com.fixpoint.service;

import com.fixpoint.dao.PerangkatDAO;
import com.fixpoint.exception.BusinessRuleException;
import com.fixpoint.exception.ValidationException;
import com.fixpoint.model.Laptop;
import com.fixpoint.model.Perangkat;
import com.fixpoint.model.Smartphone;
import com.fixpoint.util.ValidationUtil;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service logika bisnis untuk pengelolaan data Perangkat (Smartphone & Laptop).
 */
public class PerangkatService {
    private final PerangkatDAO perangkatDAO = new PerangkatDAO();

    public List<Perangkat> getAll() {
        return perangkatDAO.findAll();
    }

    public List<Perangkat> getByPelanggan(int pelangganId) {
        return perangkatDAO.findByPelangganId(pelangganId);
    }

    public List<Perangkat> search(String keyword, String tipeFilter) {
        return perangkatDAO.findAll().stream()
                .filter(p -> tipeFilter == null || "SEMUA".equalsIgnoreCase(tipeFilter)
                        || tipeFilter.equalsIgnoreCase(p.getTipePerangkat()))
                .filter(p -> p.matchesKeyword(keyword))
                .collect(Collectors.toList());
    }

    public Perangkat save(Perangkat perangkat) {
        validate(perangkat);
        if (perangkat.getId() == 0) {
            perangkatDAO.insert(perangkat);
        } else {
            perangkatDAO.update(perangkat);
        }
        return perangkat;
    }

    public void delete(int id) {
        if (perangkatDAO.hasServis(id)) {
            throw new BusinessRuleException(
                    "Perangkat tidak dapat dihapus karena sudah terdaftar pada transaksi servis.");
        }
        perangkatDAO.delete(id);
    }

    private void validate(Perangkat p) {
        if (p.getPelangganId() <= 0) {
            throw new ValidationException("Pemilik perangkat (Pelanggan) wajib dipilih.");
        }
        p.setMerek(ValidationUtil.requireNonEmpty(p.getMerek(), "Merek perangkat"));
        p.setModel(ValidationUtil.requireNonEmpty(p.getModel(), "Model perangkat"));
        if (p.getSerialNumber() != null) {
            p.setSerialNumber(p.getSerialNumber().trim());
        }
        if (p instanceof Smartphone s) {
            s.setImei(ValidationUtil.requireNonEmpty(s.getImei(), "IMEI Smartphone"));
            if (s.getUkuranLayar() != null) {
                s.setUkuranLayar(s.getUkuranLayar().trim());
            }
        } else if (p instanceof Laptop l) {
            l.setProcessor(ValidationUtil.requireNonEmpty(l.getProcessor(), "Processor Laptop"));
            l.setRamSize(ValidationUtil.requireNonEmpty(l.getRamSize(), "Kapasitas RAM Laptop"));
        } else {
            throw new ValidationException("Jenis perangkat hanya mendukung Smartphone atau Laptop.");
        }
    }
}
