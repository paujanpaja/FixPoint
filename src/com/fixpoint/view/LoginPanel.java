package com.fixpoint.view;

import com.fixpoint.config.DatabaseConnection;
import com.fixpoint.controller.AppContext;
import com.fixpoint.controller.LoginController;
import com.fixpoint.model.Pengguna;
import com.fixpoint.util.ColorPalette;
import com.fixpoint.util.IconFactory;
import com.fixpoint.view.components.CardPanel;
import com.fixpoint.view.components.DialogHelper;
import com.fixpoint.view.components.StyledButton;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * Halaman Login FixPoint untuk Admin dan Teknisi.
 */
public class LoginPanel extends JPanel {
    private final LoginController controller;
    private final Consumer<Pengguna> onLoginSuccess;

    private final JTextField txtUsername = new JTextField(20);
    private final JPasswordField txtPassword = new JPasswordField(20);
    private final JLabel lblDbStatus = new JLabel();
    private final StyledButton btnLogin = new StyledButton("Masuk ke Sistem", StyledButton.Variant.PRIMARY);

    public LoginPanel(AppContext context, Consumer<Pengguna> onLoginSuccess) {
        this.controller = new LoginController(context);
        this.onLoginSuccess = onLoginSuccess;

        setLayout(new GridLayout(1, 2));
        add(createLeftBrandPanel());
        add(createRightFormPanel());
        checkDatabaseStatus();
    }

    private JPanel createLeftBrandPanel() {
        JPanel left = new JPanel(new GridBagLayout());
        left.setBackground(ColorPalette.NAVY);
        left.setBorder(BorderFactory.createEmptyBorder(48, 48, 48, 48));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel iconLbl = new JLabel(IconFactory.create(IconFactory.Type.WRENCH, ColorPalette.ACCENT, 44));
        JLabel title = new JLabel("FixPoint");
        title.setFont(new Font(ColorPalette.FONT_FAMILY, Font.BOLD, 34));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Device Repair Management System");
        subtitle.setFont(new Font(ColorPalette.FONT_FAMILY, Font.PLAIN, 16));
        subtitle.setForeground(ColorPalette.TEXT_ON_NAVY_MUTED);

        JLabel desc = new JLabel("<html><div style='width:320px;line-height:1.6;'>"
                + "Sistem terpadu untuk pengelolaan layanan perbaikan smartphone dan laptop, "
                + "mulai dari pendaftaran, diagnosis teknisi, estimasi biaya, manajemen stok sparepart, "
                + "hingga pencatatan pembayaran.</div></html>");
        desc.setFont(ColorPalette.FONT_BODY);
        desc.setForeground(new Color(0xCB, 0xD5, 0xE1));

        content.add(iconLbl);
        content.add(Box.createVerticalStrut(16));
        content.add(title);
        content.add(Box.createVerticalStrut(6));
        content.add(subtitle);
        content.add(Box.createVerticalStrut(24));
        content.add(desc);

        left.add(content);
        return left;
    }

    private JPanel createRightFormPanel() {
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(ColorPalette.BG_APP);

        CardPanel card = new CardPanel(new BorderLayout(0, 16));
        card.setPadding(32, 32, 32, 32);
        card.setPreferredSize(new Dimension(390, 380));

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 4));
        header.setOpaque(false);
        JLabel lblWelcome = new JLabel("Masuk Akun");
        lblWelcome.setFont(ColorPalette.FONT_TITLE);
        lblWelcome.setForeground(ColorPalette.TEXT_PRIMARY);
        JLabel lblHint = new JLabel("Gunakan akun Admin atau Teknisi yang terdaftar");
        lblHint.setFont(ColorPalette.FONT_SMALL);
        lblHint.setForeground(ColorPalette.TEXT_SECONDARY);
        header.add(lblWelcome);
        header.add(lblHint);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 6, 0);
        JLabel lUser = new JLabel("Username");
        lUser.setFont(ColorPalette.FONT_BODY_BOLD);
        form.add(lUser, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 14, 0);
        txtUsername.setPreferredSize(new Dimension(0, 38));
        txtUsername.setFont(ColorPalette.FONT_BODY);
        form.add(txtUsername, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 6, 0);
        JLabel lPass = new JLabel("Password");
        lPass.setFont(ColorPalette.FONT_BODY_BOLD);
        form.add(lPass, gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 18, 0);
        txtPassword.setPreferredSize(new Dimension(0, 38));
        txtPassword.setFont(ColorPalette.FONT_BODY);
        form.add(txtPassword, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 12, 0);
        btnLogin.setPreferredSize(new Dimension(0, 40));
        form.add(btnLogin, gbc);

        gbc.gridy = 5;
        gbc.insets = new Insets(4, 0, 0, 0);
        lblDbStatus.setFont(ColorPalette.FONT_SMALL);
        form.add(lblDbStatus, gbc);

        card.add(header, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);

        btnLogin.addActionListener(e -> handleLogin());
        txtPassword.addActionListener(e -> handleLogin());
        txtUsername.addActionListener(e -> txtPassword.requestFocusInWindow());

        right.add(card);
        return right;
    }

    public void checkDatabaseStatus() {
        boolean ok = DatabaseConnection.testConnection();
        if (ok) {
            lblDbStatus.setText("Database: Terhubung ke MySQL (fixpoint_db)");
            lblDbStatus.setForeground(ColorPalette.SUCCESS);
        } else {
            lblDbStatus.setText("Database: Tidak terhubung (periksa Laragon / MySQL)");
            lblDbStatus.setForeground(ColorPalette.DANGER);
        }
    }

    public void resetFields() {
        txtUsername.setText("");
        txtPassword.setText("");
        checkDatabaseStatus();
        txtUsername.requestFocusInWindow();
    }

    private void handleLogin() {
        String user = txtUsername.getText();
        String pass = new String(txtPassword.getPassword());
        btnLogin.setEnabled(false);

        DialogHelper.runAsync(this, () -> controller.login(user, pass), loggedIn -> {
            btnLogin.setEnabled(true);
            txtPassword.setText("");
            onLoginSuccess.accept(loggedIn);
        });
        // Pastikan tombol aktif kembali jika gagal melalui SwingWorker
        javax.swing.SwingUtilities.invokeLater(() -> btnLogin.setEnabled(true));
    }
}
