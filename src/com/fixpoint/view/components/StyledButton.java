package com.fixpoint.view.components;

import com.fixpoint.util.ColorPalette;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;

/**
 * Tombol standar FixPoint dengan variasi gaya konsisten.
 */
public class StyledButton extends JButton {
    public enum Variant {
        PRIMARY, SECONDARY, SUCCESS, DANGER, WARNING
    }

    private Color baseBg;
    private Color hoverBg;
    private Color borderColor;
    private boolean hovered = false;

    public StyledButton(String text, Variant variant) {
        this(text, variant, null);
    }

    public StyledButton(String text, Variant variant, Icon icon) {
        super(text);
        if (icon != null) {
            setIcon(icon);
            setIconTextGap(8);
        }
        applyVariant(variant);
        setFont(ColorPalette.FONT_BODY_BOLD);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        setPreferredSize(new Dimension(getPreferredSize().width, 36));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                repaint();
            }
        });
    }

    private void applyVariant(Variant variant) {
        switch (variant) {
            case PRIMARY -> {
                baseBg = ColorPalette.ACCENT;
                hoverBg = ColorPalette.ACCENT_HOVER;
                borderColor = baseBg;
                setForeground(Color.WHITE);
            }
            case SUCCESS -> {
                baseBg = ColorPalette.SUCCESS;
                hoverBg = new Color(0x15, 0x80, 0x3D);
                borderColor = baseBg;
                setForeground(Color.WHITE);
            }
            case DANGER -> {
                baseBg = ColorPalette.DANGER;
                hoverBg = new Color(0xB9, 0x1C, 0x1C);
                borderColor = baseBg;
                setForeground(Color.WHITE);
            }
            case WARNING -> {
                baseBg = ColorPalette.WARNING;
                hoverBg = new Color(0xB4, 0x53, 0x09);
                borderColor = baseBg;
                setForeground(Color.WHITE);
            }
            case SECONDARY -> {
                baseBg = Color.WHITE;
                hoverBg = ColorPalette.BG_TABLE_ALT;
                borderColor = ColorPalette.BORDER_STRONG;
                setForeground(ColorPalette.TEXT_PRIMARY);
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color bg = !isEnabled() ? ColorPalette.BORDER : (hovered ? hoverBg : baseBg);
        g2.setColor(bg);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
        if (borderColor != null) {
            g2.setColor(isEnabled() ? borderColor : ColorPalette.BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
