package com.fixpoint.view;

import com.fixpoint.controller.AppContext;
import com.fixpoint.controller.PembayaranController;
import com.fixpoint.model.Pembayaran;
import com.fixpoint.util.ColorPalette;
import com.fixpoint.util.CurrencyUtil;
import com.fixpoint.util.DateUtil;
import com.fixpoint.util.IconFactory;
import com.fixpoint.view.components.CardPanel;
import com.fixpoint.view.components.DialogHelper;
import com.fixpoint.view.components.StatusBadge;
import com.fixpoint.view.components.StyledButton;
import com.fixpoint.view.components.StyledTable;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Halaman Riwayat Transaksi Pembayaran FixPoint.
 */
public class RiwayatPanel extends JPanel implements RefreshablePanel {
    private final PembayaranController controller;

    private final JTextField txtSearch = new JTextField(20);
    private final JComboBox<String> cbMetode = new JComboBox<>(new String[]{"SEMUA", "TUNAI", "TRANSFER", "QRIS"});
    private final JLabel lblTotalTransaksi = new JLabel("Total: Rp 0");

    private final DefaultTableModel tableModel = StyledTable.createReadOnlyModel(
            new String[]{"ID", "Kode Servis", "Pelanggan", "Metode Bayar", "Jumlah Bayar", "Tanggal Bayar", "Status"});
    private final StyledTable table = new StyledTable(tableModel);

    public RiwayatPanel(AppContext context) {
        this.controller = new PembayaranController(context);

        setLayout(new BorderLayout(0, 16));
        setBackground(ColorPalette.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        CardPanel card = new CardPanel(new BorderLayout(0, 14));
        card.add(createToolbar(), BorderLayout.NORTH);

        table.hideColumn(0);
        table.getColumnModel().getColumn(6).setCellRenderer(new StatusBadge());
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(ColorPalette.BORDER));
        card.add(scroll, BorderLayout.CENTER);

        add(card, BorderLayout.CENTER);
    }

    private JPanel createToolbar() {
        JPanel bar = new JPanel(new BorderLayout(12, 0));
        bar.setOpaque(false);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        txtSearch.setPreferredSize(new Dimension(220, 36));
        txtSearch.putClientProperty("JTextField.placeholderText", "Cari kode servis atau pelanggan...");
        cbMetode.setPreferredSize(new Dimension(130, 36));
        cbMetode.addActionListener(e -> refreshData());

        StyledButton btnCari = new StyledButton("Filter", StyledButton.Variant.SECONDARY,
                IconFactory.create(IconFactory.Type.SEARCH, ColorPalette.TEXT_PRIMARY, 14));
        btnCari.addActionListener(e -> refreshData());
        txtSearch.addActionListener(e -> refreshData());

        left.add(txtSearch);
        left.add(cbMetode);
        left.add(btnCari);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);
        lblTotalTransaksi.setFont(ColorPalette.FONT_SUBTITLE);
        lblTotalTransaksi.setForeground(ColorPalette.SUCCESS);

        StyledButton btnRefresh = new StyledButton("Muat Ulang", StyledButton.Variant.SECONDARY,
                IconFactory.create(IconFactory.Type.REFRESH, ColorPalette.TEXT_PRIMARY, 14));
        btnRefresh.addActionListener(e -> refreshData());

        right.add(lblTotalTransaksi);
        right.add(btnRefresh);

        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    @Override
    public void refreshData() {
        String kw = txtSearch.getText();
        String metode = (String) cbMetode.getSelectedItem();

        DialogHelper.runAsync(this, () -> controller.getRiwayatPembayaran(kw, metode), (List<Pembayaran> list) -> {
            tableModel.setRowCount(0);
            double sum = 0;
            for (Pembayaran p : list) {
                if ("LUNAS".equalsIgnoreCase(p.getStatus())) {
                    sum += p.getJumlahBayar();
                }
                tableModel.addRow(new Object[]{
                    p.getId(),
                    p.getKodeServis(),
                    p.getNamaPelanggan(),
                    p.getMetodeBayar(),
                    CurrencyUtil.formatRupiah(p.getJumlahBayar()),
                    DateUtil.formatTimestamp(p.getTanggalBayar()),
                    p.getStatus()
                });
            }
            lblTotalTransaksi.setText("Total (" + list.size() + " transaksi): " + CurrencyUtil.formatRupiah(sum));
        });
    }
}
