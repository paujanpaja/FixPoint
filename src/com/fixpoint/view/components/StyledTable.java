package com.fixpoint.view.components;

import com.fixpoint.util.ColorPalette;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/**
 * Tabel standar FixPoint dengan tampilan bersih dan konsisten.
 */
public class StyledTable extends JTable {

    public StyledTable(DefaultTableModel model) {
        super(model);
        setFont(ColorPalette.FONT_BODY);
        setForeground(ColorPalette.TEXT_PRIMARY);
        setRowHeight(36);
        setShowVerticalLines(false);
        setShowHorizontalLines(true);
        setGridColor(ColorPalette.BORDER);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setSelectionBackground(ColorPalette.ACCENT_SOFT);
        setSelectionForeground(ColorPalette.TEXT_PRIMARY);
        setIntercellSpacing(new Dimension(8, 0));
        setFillsViewportHeight(true);

        JTableHeader header = getTableHeader();
        header.setFont(ColorPalette.FONT_SMALL_BOLD);
        header.setBackground(ColorPalette.BG_TABLE_HEADER);
        header.setForeground(ColorPalette.TEXT_SECONDARY);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 38));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer defaultRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : ColorPalette.BG_TABLE_ALT);
                }
                if (c instanceof JLabel lbl) {
                    lbl.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                }
                return c;
            }
        };
        setDefaultRenderer(Object.class, defaultRenderer);
    }

    public static DefaultTableModel createReadOnlyModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public void hideColumn(int viewColumnIndex) {
        getColumnModel().getColumn(viewColumnIndex).setMinWidth(0);
        getColumnModel().getColumn(viewColumnIndex).setMaxWidth(0);
        getColumnModel().getColumn(viewColumnIndex).setPreferredWidth(0);
    }
}
