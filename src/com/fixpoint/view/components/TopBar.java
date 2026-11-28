package com.fixpoint.view.components;

import com.fixpoint.model.Pengguna;
import com.fixpoint.util.ColorPalette;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Top navigation bar yang menampilkan judul halaman aktif dan info akun pengguna.
 */
public class TopBar extends JPanel {
    private final JLabel lblTitle = new JLabel("Dashboard");
    private final JLabel lblSubtitle = new JLabel("Ringkasan operasional bengkel");
    private final JLabel lblUserName = new JLabel("-");
    private final JLabel lblUserRole = new JLabel("-");

    public TopBar() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(0, 74)); // Dinaikkan dari 64 ke 74
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, ColorPalette.BORDER),
                BorderFactory.createEmptyBorder(10, 24, 10, 24)
        ));

        JPanel left = new JPanel();
        left.setLayout(new javax.swing.BoxLayout(left, javax.swing.BoxLayout.Y_AXIS));
        left.setOpaque(false);
        lblTitle.setFont(ColorPalette.FONT_TITLE);
        lblTitle.setForeground(ColorPalette.TEXT_PRIMARY);
        lblSubtitle.setFont(ColorPalette.FONT_SMALL);
        lblSubtitle.setForeground(ColorPalette.TEXT_SECONDARY);
        left.add(lblTitle);
        left.add(javax.swing.Box.createVerticalStrut(3));
        left.add(lblSubtitle);


        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);
        JPanel userBox = new JPanel(new GridLayout(2, 1, 0, 2));
        userBox.setOpaque(false);
        lblUserName.setFont(ColorPalette.FONT_BODY_BOLD);
        lblUserName.setForeground(ColorPalette.TEXT_PRIMARY);
        lblUserName.setHorizontalAlignment(JLabel.RIGHT);
        lblUserRole.setFont(ColorPalette.FONT_SMALL);
        lblUserRole.setForeground(ColorPalette.ACCENT);
        lblUserRole.setHorizontalAlignment(JLabel.RIGHT);
        userBox.add(lblUserName);
        userBox.add(lblUserRole);
        right.add(userBox);

        add(left, BorderLayout.WEST);
        add(right, BorderLayout.EAST);
    }

    public void setPageInfo(String title, String subtitle) {
        lblTitle.setText(title);
        lblSubtitle.setText(subtitle);
    }

    public void setUser(Pengguna user) {
        if (user == null) {
            lblUserName.setText("-");
            lblUserRole.setText("-");
        } else {
            lblUserName.setText(user.getNama());
            lblUserRole.setText(user.getLabelAkses());
        }
    }
}
