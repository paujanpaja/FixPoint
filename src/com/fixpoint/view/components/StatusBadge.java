package com.fixpoint.view.components;

import com.fixpoint.model.StatusServis;
import com.fixpoint.util.ColorPalette;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.TableCellRenderer;

/**
 * Renderer sel tabel berbentuk badge warna untuk status servis dan status lainnya.
 */
public class StatusBadge extends JLabel implements TableCellRenderer {
    private Color badgeBg = ColorPalette.INFO_BG;
    private Color badgeFg = ColorPalette.INFO;

    public StatusBadge() {
        setOpaque(true);
        setHorizontalAlignment(SwingConstants.CENTER);
        setFont(ColorPalette.FONT_SMALL_BOLD);
        setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
                                                   boolean isSelected, boolean hasFocus, int row, int column) {
        String text = value != null ? value.toString() : "-";
        setText(text);
        resolveColors(text);
        setForeground(badgeFg);
        setBackground(isSelected ? table.getSelectionBackground() : (row % 2 == 0 ? Color.WHITE : ColorPalette.BG_TABLE_ALT));
        return this;
    }

    private void resolveColors(String text) {
        String upper = text.toUpperCase();
        if (upper.contains("MENUNGGU PEMERIKSAAN") || upper.equals(StatusServis.MENUNGGU_PEMERIKSAAN.name())) {
            badgeBg = ColorPalette.INFO_BG;
            badgeFg = ColorPalette.INFO;
        } else if (upper.contains("SEDANG DIPERIKSA") || upper.equals(StatusServis.SEDANG_DIPERIKSA.name())) {
            badgeBg = ColorPalette.PURPLE_BG;
            badgeFg = ColorPalette.PURPLE;
        } else if (upper.contains("MENUNGGU PERSETUJUAN") || upper.equals("MENUNGGU")) {
            badgeBg = ColorPalette.WARNING_BG;
            badgeFg = ColorPalette.WARNING;
        } else if (upper.contains("SEDANG DIPERBAIKI") || upper.contains("DISETUJUI")) {
            badgeBg = ColorPalette.ACCENT_SOFT;
            badgeFg = ColorPalette.ACCENT;
        } else if (upper.contains("SELESAI") || upper.contains("DIAMBIL") || upper.contains("LUNAS") || upper.contains("AKTIF")) {
            badgeBg = ColorPalette.SUCCESS_BG;
            badgeFg = ColorPalette.SUCCESS;
        } else if (upper.contains("DIBATALKAN") || upper.contains("DITOLAK") || upper.contains("NONAKTIF") || upper.contains("MENIPIS")) {
            badgeBg = ColorPalette.DANGER_BG;
            badgeFg = ColorPalette.DANGER;
        } else {
            badgeBg = ColorPalette.BG_TABLE_HEADER;
            badgeFg = ColorPalette.TEXT_SECONDARY;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setColor(getBackground());
        g2.fillRect(0, 0, getWidth(), getHeight());

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int padX = 6;
        int padY = 5;
        g2.setColor(badgeBg);
        g2.fillRoundRect(padX, padY, getWidth() - 2 * padX, getHeight() - 2 * padY, 12, 12);
        g2.dispose();

        setOpaque(false);
        super.paintComponent(g);
        setOpaque(true);
    }
}
