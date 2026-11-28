package com.fixpoint.service;

import com.fixpoint.dao.PenggunaDAO;
import com.fixpoint.exception.BusinessRuleException;
import com.fixpoint.exception.ValidationException;
import com.fixpoint.model.Teknisi;
import com.fixpoint.util.PasswordUtil;
import com.fixpoint.util.ValidationUtil;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service logika bisnis untuk pengelolaan data Teknisi.
 */
public class TeknisiService {
    private final PenggunaDAO penggunaDAO = new PenggunaDAO();

    public List<Teknisi> getAll(boolean onlyActive) {
        return penggunaDAO.findAllTeknisi(onlyActive);
    }

    public List<Teknisi> search(String keyword) {
        return penggunaDAO.findAllTeknisi(false).stream()
                .filter(t -> t.matchesKeyword(keyword))
                .collect(Collectors.toList());
    }

    public Teknisi save(Teknisi teknisi, String rawPassword) {
        teknisi.setNama(ValidationUtil.requireNonEmpty(teknisi.getNama(), "Nama teknisi"));
        teknisi.setUsername(ValidationUtil.requireNonEmpty(teknisi.getUsername(), "Username"));
        teknisi.setSpesialisasi(ValidationUtil.requireNonEmpty(teknisi.getSpesialisasi(), "Spesialisasi"));
        ValidationUtil.validatePhone(teknisi.getNoTelepon(), "Nomor telepon");
        teknisi.setNoTelepon(teknisi.getNoTelepon().trim());

        Integer excludeId = teknisi.getId() == 0 ? null : teknisi.getId();
        if (penggunaDAO.existsByUsername(teknisi.getUsername(), excludeId)) {
            throw new ValidationException("Username '" + teknisi.getUsername() + "' sudah digunakan.");
        }

        if (teknisi.getId() == 0) {
            String pwd = ValidationUtil.requireNonEmpty(rawPassword, "Password");
            if (pwd.length() < 6) {
                throw new ValidationException("Password minimal 6 karakter.");
            }
            teknisi.setPasswordHash(PasswordUtil.hash(pwd));
            penggunaDAO.insertTeknisi(teknisi);
        } else {
            boolean updatePwd = rawPassword != null && !rawPassword.trim().isEmpty();
            if (updatePwd) {
                if (rawPassword.trim().length() < 6) {
                    throw new ValidationException("Password minimal 6 karakter.");
                }
                teknisi.setPasswordHash(PasswordUtil.hash(rawPassword.trim()));
            }
            penggunaDAO.updateTeknisi(teknisi, updatePwd);
        }
        return teknisi;
    }

    public void delete(int id) {
        if (penggunaDAO.hasAssignedServis(id)) {
            throw new BusinessRuleException(
                    "Teknisi tidak dapat dihapus karena memiliki riwayat penanganan servis. Nonaktifkan saja status aktifnya.");
        }
        penggunaDAO.deleteTeknisi(id);
    }
}
