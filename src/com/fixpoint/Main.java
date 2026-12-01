package com.fixpoint;

import com.fixpoint.util.ColorPalette;
import com.fixpoint.view.MainFrame;
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point aplikasi desktop FixPoint - Device Repair Management System.
 */
public class Main {
    public static void main(String[] args) {
        FlatLightLaf.setup();
        UIManager.put("defaultFont", ColorPalette.FONT_BODY);
        UIManager.put("Button.arc", 8);
        UIManager.put("Component.arc", 8);
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.focusedBorderColor", ColorPalette.ACCENT);
        UIManager.put("Component.borderColor", ColorPalette.BORDER_STRONG);
        UIManager.put("Table.selectionBackground", ColorPalette.ACCENT_SOFT);
        UIManager.put("Table.selectionForeground", ColorPalette.TEXT_PRIMARY);
        UIManager.put("TableHeader.separatorColor", ColorPalette.BORDER);
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.trackArc", 999);
        UIManager.put("Panel.background", Color.WHITE);

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
