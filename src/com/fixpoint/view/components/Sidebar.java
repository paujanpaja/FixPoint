package com.fixpoint.view.components;

import com.fixpoint.util.ColorPalette;
import com.fixpoint.util.IconFactory;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Sidebar navigasi kiri FixPoint dengan identitas visual dan kontrol akses peran.
 */
public class Sidebar extends JPanel {
    private final JPanel menuContainer = new JPanel();
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private String activeKey = "";
    private final Consumer<String> onNavigate;
    private final Runnable onLogout;

    public Sidebar(Consumer<String> onNavigate, Runnable onLogout) {
        this.onNavigate = onNavigate;
        this.onLogout = onLogout;
        setLayout(new BorderLayout());
        setBackground(ColorPalette.NAVY);
        setPreferredSize(new Dimension(235, 0));

        add(createBrandHeader(), BorderLayout.NORTH);

        menuContainer.setLayout(new BoxLayout(menuContainer, BoxLayout.Y_AXIS));
        menuContainer.setBackground(ColorPalette.NAVY);
        menuContainer.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        add(menuContainer, BorderLayout.CENTER);

        add(createFooter(), BorderLayout.SOUTH);
    }

    private JPanel createBrandHeader() {
        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setBackground(ColorPalette.NAVY_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JLabel iconLabel = new JLabel(IconFactory.create(IconFactory.Type.WRENCH, ColorPalette.ACCENT, 24));

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        textPanel.setOpaque(false);
        JLabel brand = new JLabel("FixPoint");
        brand.setFont(new Font(ColorPalette.FONT_FAMILY, Font.BOLD, 19));
        brand.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Device Repair System");
        sub.setFont(ColorPalette.FONT_SMALL);
        sub.setForeground(ColorPalette.TEXT_ON_NAVY_MUTED);
        textPanel.add(brand);
        textPanel.add(sub);

        header.add(iconLabel, BorderLayout.WEST);
        header.add(textPanel, BorderLayout.CENTER);
        return header;
    }

    private JPanel createFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(ColorPalette.NAVY);
        footer.setBorder(BorderFactory.createEmptyBorder(10, 12, 16, 12));

        JButton btnLogout = createNavItem("Keluar", IconFactory.Type.LOGOUT);
        btnLogout.setForeground(new Color(0xFC, 0xA5, 0xA5));
        btnLogout.addActionListener(e -> onLogout.run());
        footer.add(btnLogout, BorderLayout.CENTER);
        return footer;
    }

    public void configureMenu(boolean isAdmin) {
        menuContainer.removeAll();
        navButtons.clear();

        addMenuItem("DASHBOARD", "Dashboard", IconFactory.Type.DASHBOARD);
        if (isAdmin) {
            addMenuItem("PELANGGAN", "Pelanggan", IconFactory.Type.CUSTOMER);
            addMenuItem("PERANGKAT", "Perangkat", IconFactory.Type.DEVICE);
            addMenuItem("TEKNISI", "Teknisi", IconFactory.Type.TECHNICIAN);
        }
        addMenuItem("SERVIS", isAdmin ? "Layanan Servis" : "Tugas Servis", IconFactory.Type.SERVICE);
        addMenuItem("SPAREPART", "Stok Sparepart", IconFactory.Type.SPAREPART);
        if (isAdmin) {
            addMenuItem("PEMBAYARAN", "Pembayaran", IconFactory.Type.PAYMENT);
        }
        addMenuItem("RIWAYAT", "Riwayat Transaksi", IconFactory.Type.HISTORY);

        menuContainer.revalidate();
        menuContainer.repaint();
    }

    private void addMenuItem(String key, String label, IconFactory.Type iconType) {
        JButton btn = createNavItem(label, iconType);
        btn.addActionListener(e -> {
            setActive(key);
            onNavigate.accept(key);
        });
        navButtons.put(key, btn);
        menuContainer.add(btn);
        menuContainer.add(Box.createVerticalStrut(4));
    }

    private JButton createNavItem(String label, IconFactory.Type iconType) {
        Icon icon = IconFactory.create(iconType, ColorPalette.TEXT_ON_NAVY, 16);
        JButton btn = new JButton(label, icon);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setIconTextGap(12);
        btn.setFont(ColorPalette.FONT_BODY);
        btn.setForeground(ColorPalette.TEXT_ON_NAVY);
        btn.setBackground(ColorPalette.NAVY);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setPreferredSize(new Dimension(210, 40));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!btn.equals(navButtons.get(activeKey))) {
                    btn.setBackground(ColorPalette.NAVY_HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!btn.equals(navButtons.get(activeKey))) {
                    btn.setBackground(ColorPalette.NAVY);
                }
            }
        });
        return btn;
    }

    public void setActive(String key) {
        this.activeKey = key;
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            JButton btn = entry.getValue();
            boolean active = entry.getKey().equals(key);
            btn.setBackground(active ? ColorPalette.ACCENT : ColorPalette.NAVY);
            btn.setFont(active ? ColorPalette.FONT_BODY_BOLD : ColorPalette.FONT_BODY);
        }
    }
}
