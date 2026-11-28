package com.fixpoint.util;

import java.awt.Color;
import java.awt.Font;

/**
 * Sistem desain terpusat (warna, tipografi, dan jarak) untuk FixPoint.
 */
public final class ColorPalette {
    // Warna Utama
    public static final Color NAVY_DARK = new Color(0x13, 0x1E, 0x36);
    public static final Color NAVY = new Color(0x1B, 0x2A, 0x4A);
    public static final Color NAVY_LIGHT = new Color(0x24, 0x35, 0x56);
    public static final Color NAVY_HOVER = new Color(0x2B, 0x40, 0x68);

    // Aksen
    public static final Color ACCENT = new Color(0x25, 0x63, 0xEB);
    public static final Color ACCENT_HOVER = new Color(0x1D, 0x4E, 0xD8);
    public static final Color ACCENT_SOFT = new Color(0xEF, 0xF6, 0xFF);

    // Latar & Permukaan
    public static final Color BG_APP = new Color(0xF1, 0xF5, 0xF9);
    public static final Color BG_CARD = Color.WHITE;
    public static final Color BG_TABLE_ALT = new Color(0xF8, 0xFA, 0xFC);
    public static final Color BG_TABLE_HEADER = new Color(0xF1, 0xF5, 0xF9);
    public static final Color BORDER = new Color(0xE2, 0xE8, 0xF0);
    public static final Color BORDER_STRONG = new Color(0xCB, 0xD5, 0xE1);

    // Teks
    public static final Color TEXT_PRIMARY = new Color(0x0F, 0x17, 0x2A);
    public static final Color TEXT_SECONDARY = new Color(0x64, 0x74, 0x8B);
    public static final Color TEXT_MUTED = new Color(0x94, 0xA3, 0xB8);
    public static final Color TEXT_ON_NAVY = new Color(0xF8, 0xFA, 0xFC);
    public static final Color TEXT_ON_NAVY_MUTED = new Color(0x94, 0xA3, 0xB8);

    // Semantik Status
    public static final Color SUCCESS = new Color(0x16, 0xA3, 0x4A);
    public static final Color SUCCESS_BG = new Color(0xDC, 0xFC, 0xE7);
    public static final Color WARNING = new Color(0xD9, 0x77, 0x06);
    public static final Color WARNING_BG = new Color(0xFE, 0xF3, 0xC7);
    public static final Color DANGER = new Color(0xDC, 0x26, 0x26);
    public static final Color DANGER_BG = new Color(0xFE, 0xE2, 0xE2);
    public static final Color INFO = new Color(0x02, 0x84, 0xC7);
    public static final Color INFO_BG = new Color(0xE0, 0xF2, 0xFE);
    public static final Color PURPLE = new Color(0x7C, 0x3A, 0xED);
    public static final Color PURPLE_BG = new Color(0xED, 0xE9, 0xFE);

    // Tipografi
    public static final String FONT_FAMILY = "Segoe UI";
    public static final Font FONT_TITLE = new Font(FONT_FAMILY, Font.BOLD, 20);
    public static final Font FONT_SUBTITLE = new Font(FONT_FAMILY, Font.BOLD, 15);
    public static final Font FONT_SECTION = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font(FONT_FAMILY, Font.PLAIN, 11);
    public static final Font FONT_SMALL_BOLD = new Font(FONT_FAMILY, Font.BOLD, 11);
    public static final Font FONT_KPI = new Font(FONT_FAMILY, Font.BOLD, 26);

    private ColorPalette() {
    }
}
