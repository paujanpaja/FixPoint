package com.fixpoint.service;

import com.fixpoint.dao.PenggunaDAO;
import com.fixpoint.exception.AuthenticationException;
import com.fixpoint.exception.ValidationException;
import com.fixpoint.model.Pengguna;
import com.fixpoint.util.PasswordUtil;
import com.fixpoint.util.ValidationUtil;

/**
 * Service untuk autentikasi dan manajemen sesi pengguna aktif.
 */
public class AuthService {
    private final PenggunaDAO penggunaDAO = new PenggunaDAO();
    private Pengguna currentUser;

    public Pengguna login(String username, String password) {
        String cleanUser = ValidationUtil.requireNonEmpty(username, "Username");
        if (password == null || password.isEmpty()) {
            throw new ValidationException("Password wajib diisi.");
        }

        Pengguna user = penggunaDAO.findByUsername(cleanUser);
        if (user == null) {
            throw new AuthenticationException("Username atau password salah.");
        }
        if (!user.isAktif()) {
            throw new AuthenticationException("Akun ini sedang dinonaktifkan. Hubungi Administrator.");
        }
        if (!PasswordUtil.verify(password, user.getPasswordHash())) {
            throw new AuthenticationException("Username atau password salah.");
        }

        this.currentUser = user;
        return user;
    }

    public void logout() {
        this.currentUser = null;
    }

    public Pengguna getCurrentUser() {
        return currentUser;
    }

    public boolean isAdmin() {
        return currentUser != null && "ADMIN".equalsIgnoreCase(currentUser.getRole());
    }

    public boolean isTeknisi() {
        return currentUser != null && "TEKNISI".equalsIgnoreCase(currentUser.getRole());
    }
}
