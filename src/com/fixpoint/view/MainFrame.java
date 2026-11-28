package com.fixpoint.view;

import com.fixpoint.controller.AppContext;
import com.fixpoint.controller.LoginController;
import com.fixpoint.model.Pengguna;
import com.fixpoint.view.components.DialogHelper;
import com.fixpoint.view.components.Sidebar;
import com.fixpoint.view.components.TopBar;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JFrame;
import javax.swing.JPanel;

/**
 * Frame utama aplikasi FixPoint yang mengelola navigasi Login dan Workspace.
 */
public class MainFrame extends JFrame {
    private static final String ROOT_LOGIN = "LOGIN";
    private static final String ROOT_WORKSPACE = "WORKSPACE";

    private final AppContext context = new AppContext();
    private final LoginController loginController = new LoginController(context);

    private final CardLayout rootLayout = new CardLayout();
    private final JPanel rootPanel = new JPanel(rootLayout);

    private final LoginPanel loginPanel;
    private final JPanel workspacePanel = new JPanel(new BorderLayout());
    private final Sidebar sidebar;
    private final TopBar topBar = new TopBar();
    private final CardLayout contentLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(contentLayout);

    private final Map<String, RefreshablePanel> pageMap = new LinkedHashMap<>();

        public MainFrame() {
        setTitle("FixPoint – Device Repair Management System");
        java.awt.Image appIcon = com.fixpoint.util.IconFactory.loadLogoImage();
        if (appIcon != null) {
            setIconImage(appIcon);
        }
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1080, 680));
        setSize(1280, 780);
        setLocationRelativeTo(null);

        this.loginPanel = new LoginPanel(context, this::onLoginSuccess);
        this.sidebar = new Sidebar(this::navigateTo, this::handleLogout);

        JPanel mainRight = new JPanel(new BorderLayout());
        mainRight.add(topBar, BorderLayout.NORTH);
        mainRight.add(contentPanel, BorderLayout.CENTER);

        workspacePanel.add(sidebar, BorderLayout.WEST);
        workspacePanel.add(mainRight, BorderLayout.CENTER);

        rootPanel.add(loginPanel, ROOT_LOGIN);
        rootPanel.add(workspacePanel, ROOT_WORKSPACE);
        setContentPane(rootPanel);

        rootLayout.show(rootPanel, ROOT_LOGIN);
    }

    private void onLoginSuccess(Pengguna user) {
        boolean isAdmin = context.getAuthService().isAdmin();
        topBar.setUser(user);
        sidebar.configureMenu(isAdmin);
        rebuildPages(isAdmin);

        rootLayout.show(rootPanel, ROOT_WORKSPACE);
        sidebar.setActive("DASHBOARD");
        navigateTo("DASHBOARD");
    }

    private void rebuildPages(boolean isAdmin) {
        contentPanel.removeAll();
        pageMap.clear();

        registerPage("DASHBOARD", new DashboardPanel(context));
        if (isAdmin) {
            registerPage("PELANGGAN", new PelangganPanel(context));
            registerPage("PERANGKAT", new PerangkatPanel(context));
            registerPage("TEKNISI", new TeknisiPanel(context));
        }
        registerPage("SERVIS", new ServisPanel(context));
        registerPage("SPAREPART", new SparepartPanel(context));
        if (isAdmin) {
            registerPage("PEMBAYARAN", new PembayaranPanel(context));
        }
        registerPage("RIWAYAT", new RiwayatPanel(context));
    }

    private void registerPage(String key, JPanel panel) {
        contentPanel.add(panel, key);
        if (panel instanceof RefreshablePanel rp) {
            pageMap.put(key, rp);
        }
    }

    private void navigateTo(String key) {
        contentLayout.show(contentPanel, key);
        updateTopBarTitle(key);
        RefreshablePanel rp = pageMap.get(key);
        if (rp != null) {
            rp.refreshData();
        }
    }

    private void updateTopBarTitle(String key) {
        switch (key) {
            case "DASHBOARD" -> topBar.setPageInfo("Dashboard", "Ringkasan operasional dan antrean servis terkini");
            case "PELANGGAN" -> topBar.setPageInfo("Data Pelanggan", "Kelola profil dan kontak pemilik perangkat");
            case "PERANGKAT" -> topBar.setPageInfo("Data Perangkat", "Kelola perangkat Smartphone dan Laptop pelanggan");
            case "TEKNISI" -> topBar.setPageInfo("Data Teknisi", "Kelola akun dan spesialisasi teknisi bengkel");
            case "SERVIS" -> topBar.setPageInfo("Layanan Servis", "Pendaftaran, pemeriksaan, diagnosis, estimasi & status perbaikan");
            case "SPAREPART" -> topBar.setPageInfo("Stok Sparepart", "Pantau persediaan dan kelola katalog suku cadang");
            case "PEMBAYARAN" -> topBar.setPageInfo("Pembayaran", "Catat pelunasan servis selesai dan penyerahan perangkat");
            case "RIWAYAT" -> topBar.setPageInfo("Riwayat Transaksi", "Arsip seluruh pembayaran servis yang telah diproses");
            default -> topBar.setPageInfo("FixPoint", "");
        }
    }

    private void handleLogout() {
        if (!DialogHelper.confirm(this, "Apakah Anda yakin ingin keluar dari sesi ini?", "Konfirmasi Keluar")) {
            return;
        }
        loginController.logout();
        loginPanel.resetFields();
        rootLayout.show(rootPanel, ROOT_LOGIN);
    }
}
