package com.fixpoint.util;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.Icon;

/**
 * Pabrik ikon vektor 2D untuk antarmuka FixPoint (tanpa emoji).
 */
public final class IconFactory {
    public enum Type {
        DASHBOARD, CUSTOMER, DEVICE, TECHNICIAN, SERVICE, SPAREPART,
        PAYMENT, HISTORY, LOGOUT, SEARCH, ADD, EDIT, DELETE, REFRESH, CHECK, WRENCH
    }

    private IconFactory() {
    }

    public static Icon create(Type type, Color color, int size) {
        return new VectorIcon(type, color, size);
    }

    public static Icon loadLogo(int targetHeight) {
        java.net.URL url = IconFactory.class.getResource("/resources/logo.png");
        if (url == null) {
            return create(Type.WRENCH, ColorPalette.ACCENT, targetHeight);
        }
        javax.swing.ImageIcon raw = new javax.swing.ImageIcon(url);
        int origW = raw.getIconWidth();
        int origH = raw.getIconHeight();
        int targetWidth = (origH > 0) ? (int) Math.round((double) origW / origH * targetHeight) : targetHeight;

        java.awt.Image img = raw.getImage()
                .getScaledInstance(targetWidth, targetHeight, java.awt.Image.SCALE_SMOOTH);
        return new javax.swing.ImageIcon(img);
    }


    public static java.awt.Image loadLogoImage() {
        java.net.URL url = IconFactory.class.getResource("/resources/logo.png");
        return url != null ? new javax.swing.ImageIcon(url).getImage() : null;
    }

    private static final class VectorIcon implements Icon {
        private final Type type;
        private final Color color;
        private final int size;

        VectorIcon(Type type, Color color, int size) {
            this.type = type;
            this.color = color;
            this.size = size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.translate(x, y);

            int s = size;
            int p = 2;
            int w = s - 2 * p;

            switch (type) {
                case DASHBOARD -> {
                    int box = (w - 3) / 2;
                    g2.drawRoundRect(p, p, box, box, 2, 2);
                    g2.drawRoundRect(p + box + 3, p, box, box, 2, 2);
                    g2.drawRoundRect(p, p + box + 3, box, box, 2, 2);
                    g2.drawRoundRect(p + box + 3, p + box + 3, box, box, 2, 2);
                }
                case CUSTOMER -> {
                    g2.drawOval(s / 2 - 3, p, 6, 6);
                    g2.drawArc(p + 1, s / 2, w - 2, w / 2 + 2, 0, 180);
                }
                case DEVICE -> {
                    g2.drawRoundRect(p + 2, p, w - 4, w, 2, 2);
                    g2.drawLine(s / 2 - 1, s - p - 2, s / 2 + 1, s - p - 2);
                }
                case TECHNICIAN -> {
                    g2.drawOval(s / 2 - 3, p, 6, 6);
                    g2.drawLine(p + 2, s - p - 1, s - p - 2, s - p - 1);
                    g2.drawArc(p + 2, s / 2, w - 4, w / 2, 0, 180);
                }
                case SERVICE, WRENCH -> {
                    g2.drawLine(p + 2, s - p - 2, s - p - 3, p + 3);
                    g2.drawOval(s - p - 6, p, 6, 6);
                }
                case SPAREPART -> {
                    g2.drawRect(p + 1, p + 3, w - 2, w - 4);
                    g2.drawLine(p + 1, p + 6, s - p - 1, p + 6);
                }
                case PAYMENT -> {
                    g2.drawRoundRect(p, p + 2, w, w - 4, 2, 2);
                    g2.drawLine(p, p + 6, s - p, p + 6);
                }
                case HISTORY -> {
                    g2.drawOval(p + 1, p + 1, w - 2, w - 2);
                    g2.drawLine(s / 2, p + 4, s / 2, s / 2);
                    g2.drawLine(s / 2, s / 2, s / 2 + 3, s / 2 + 2);
                }
                case LOGOUT -> {
                    g2.drawLine(p + 1, p + 1, p + 1, s - p - 1);
                    g2.drawLine(p + 1, p + 1, s / 2 + 1, p + 1);
                    g2.drawLine(p + 1, s - p - 1, s / 2 + 1, s - p - 1);
                    g2.drawLine(p + 5, s / 2, s - p - 1, s / 2);
                    g2.drawLine(s - p - 4, s / 2 - 3, s - p - 1, s / 2);
                    g2.drawLine(s - p - 4, s / 2 + 3, s - p - 1, s / 2);
                }
                case SEARCH -> {
                    g2.drawOval(p + 1, p + 1, w - 5, w - 5);
                    g2.drawLine(s - p - 4, s - p - 4, s - p - 1, s - p - 1);
                }
                case ADD -> {
                    g2.drawLine(s / 2, p + 1, s / 2, s - p - 1);
                    g2.drawLine(p + 1, s / 2, s - p - 1, s / 2);
                }
                case EDIT -> {
                    g2.drawLine(p + 2, s - p - 2, s - p - 2, p + 2);
                    g2.drawLine(p + 1, s - p - 1, p + 4, s - p - 1);
                }
                case DELETE -> {
                    g2.drawLine(p + 2, p + 3, s - p - 2, p + 3);
                    g2.drawRect(p + 3, p + 3, w - 6, w - 4);
                }
                case REFRESH -> {
                    g2.drawArc(p + 1, p + 1, w - 2, w - 2, 30, 290);
                }
                case CHECK -> {
                    g2.drawLine(p + 2, s / 2, s / 2 - 1, s - p - 3);
                    g2.drawLine(s / 2 - 1, s - p - 3, s - p - 2, p + 3);
                }
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }
}
