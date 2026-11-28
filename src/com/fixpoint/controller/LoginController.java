package com.fixpoint.controller;

import com.fixpoint.model.Pengguna;

/**
 * Controller untuk proses autentikasi Login dan Logout.
 */
public class LoginController {
    private final AppContext context;

    public LoginController(AppContext context) {
        this.context = context;
    }

    public Pengguna login(String username, String password) {
        return context.getAuthService().login(username, password);
    }

    public void logout() {
        context.getAuthService().logout();
    }
}
