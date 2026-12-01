package com.fixpoint.view.components;

import com.fixpoint.util.ColorPalette;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * Utilitas pembangun form, dialog, dan kontrol input standar agar seluruh halaman konsisten.
 */
public final class FormHelper {
    public static final int DEFAULT_LABEL_WIDTH = 155;
    private static final int INPUT_HEIGHT = 36;

    private FormHelper() {
    }

    public static JPanel createDialogHeader(String title, String subtitle) {
        JPanel header = new JPanel(new GridLayout(subtitle != null && !subtitle.isBlank() ? 2 : 1, 1, 0, 3));
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, ColorPalette.BORDER),
                BorderFactory.createEmptyBorder(16, 22, 14, 22)
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(ColorPalette.FONT_SUBTITLE);
        lblTitle.setForeground(ColorPalette.TEXT_PRIMARY);
        header.add(lblTitle);

        if (subtitle != null && !subtitle.isBlank()) {
            JLabel lblSub = new JLabel(subtitle);
            lblSub.setFont(ColorPalette.FONT_SMALL);
            lblSub.setForeground(ColorPalette.TEXT_SECONDARY);
            header.add(lblSub);
        }
        return header;
    }

    public static JPanel createDialogFooter(StyledButton... buttons) {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        footer.setBackground(ColorPalette.BG_TABLE_ALT);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, ColorPalette.BORDER),
                BorderFactory.createEmptyBorder(0, 14, 0, 14)
        ));
        for (StyledButton btn : buttons) {
            footer.add(btn);
        }
        return footer;
    }

    public static JPanel createFormContainer() {
        JPanel form = new JPanel(new java.awt.GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(18, 22, 16, 22));
        return form;
    }

    public static GridBagConstraints createFormConstraints() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.insets = new Insets(6, 0, 6, 0);
        return gbc;
    }

    public static void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, Component comp) {
        addFormRow(panel, gbc, row, label, comp, DEFAULT_LABEL_WIDTH);
    }

    public static void addFormRow(JPanel panel, GridBagConstraints gbc, int row,
                                  String label, Component comp, int labelWidth) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0.0;
        gbc.insets = new Insets(6, 0, 6, 14);
        gbc.fill = GridBagConstraints.NONE;

        JLabel lbl = new JLabel(label);
        lbl.setFont(ColorPalette.FONT_BODY_BOLD);
        lbl.setForeground(ColorPalette.TEXT_PRIMARY);
        lbl.setPreferredSize(new Dimension(labelWidth, INPUT_HEIGHT));
        lbl.setMinimumSize(new Dimension(labelWidth, INPUT_HEIGHT));
        lbl.setVerticalAlignment(comp instanceof JScrollPane ? SwingConstants.TOP : SwingConstants.CENTER);
        if (comp instanceof JScrollPane) {
            lbl.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        }
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(comp, gbc);
    }

    public static JTextField styleTextField(JTextField field, String placeholder) {
        field.setFont(ColorPalette.FONT_BODY);
        field.setPreferredSize(new Dimension(Math.max(field.getPreferredSize().width, 220), INPUT_HEIGHT));
        if (placeholder != null && !placeholder.isBlank()) {
            field.putClientProperty("JTextField.placeholderText", placeholder);
        }
        return field;
    }

    public static JPasswordField stylePasswordField(JPasswordField field, String placeholder) {
        field.setFont(ColorPalette.FONT_BODY);
        field.setPreferredSize(new Dimension(Math.max(field.getPreferredSize().width, 220), INPUT_HEIGHT));
        if (placeholder != null && !placeholder.isBlank()) {
            field.putClientProperty("JTextField.placeholderText", placeholder);
        }
        return field;
    }

    public static <T> JComboBox<T> styleComboBox(JComboBox<T> combo) {
        combo.setFont(ColorPalette.FONT_BODY);
        combo.setPreferredSize(new Dimension(Math.max(combo.getPreferredSize().width, 200), INPUT_HEIGHT));
        return combo;
    }

    public static JScrollPane styleTextArea(JTextArea area, String placeholder, int height) {
        area.setFont(ColorPalette.FONT_BODY);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        if (placeholder != null && !placeholder.isBlank()) {
            area.putClientProperty("JTextArea.placeholderText", placeholder);
        }
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(240, height));
        scroll.setMinimumSize(new Dimension(200, height));
        scroll.setBorder(BorderFactory.createLineBorder(ColorPalette.BORDER_STRONG));
        scroll.getVerticalScrollBar().setUnitIncrement(12);
        return scroll;
    }

    public static void setFieldError(JComponent comp, boolean error) {
        if (comp == null) {
            return;
        }
        comp.putClientProperty("JComponent.outline", error ? "error" : null);
        comp.repaint();
    }

    public static JLabel createErrorBanner() {
        JLabel lbl = new JLabel();
        lbl.setFont(ColorPalette.FONT_SMALL_BOLD);
        lbl.setForeground(ColorPalette.DANGER);
        lbl.setBackground(ColorPalette.DANGER_BG);
        lbl.setOpaque(true);
        lbl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ColorPalette.DANGER),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        lbl.setVisible(false);
        return lbl;
    }

    public static void showBannerError(JLabel banner, String message) {
        banner.setText("<html>" + escapeHtml(message) + "</html>");
        banner.setVisible(true);
    }

    public static void clearBannerError(JLabel banner) {
        banner.setText("");
        banner.setVisible(false);
    }

    public static JPanel createPageFooterBar(JLabel countLabel, String hintText) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.setBorder(BorderFactory.createEmptyBorder(2, 2, 0, 2));

        countLabel.setFont(ColorPalette.FONT_SMALL_BOLD);
        countLabel.setForeground(ColorPalette.TEXT_SECONDARY);
        bar.add(countLabel, BorderLayout.WEST);

        if (hintText != null && !hintText.isBlank()) {
            JLabel hint = new JLabel(hintText);
            hint.setFont(ColorPalette.FONT_SMALL);
            hint.setForeground(ColorPalette.TEXT_MUTED);
            bar.add(hint, BorderLayout.EAST);
        }
        return bar;
    }

    private static String escapeHtml(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
