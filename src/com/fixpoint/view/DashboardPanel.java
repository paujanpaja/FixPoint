package com.fixpoint.view;

import com.fixpoint.controller.AppContext;
import com.fixpoint.controller.DashboardController;
import com.fixpoint.model.Servis;
import com.fixpoint.model.StatusServis;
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
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.table.DefaultTableModel;

/**
 * Halaman Dashboard ringkasan operasional bengkel FixPoint.
 */
public class DashboardPanel extends JPanel implements RefreshablePanel {
    private final DashboardController controller;
    private final AppContext context;

    private final JLabel lblValAktif = new JLabel("0");
    private final JLabel lblValPersetujuan = new JLabel("0");
    private final JLabel lblValStokMin = new JLabel("0");
    private final JLabel lblValPendapatan = new JLabel("Rp 0");

    private final DefaultTableModel tableModel = StyledTable.createReadOnlyModel(
            new String[]{"Kode Servis", "Pelanggan", "Perangkat", "Teknisi", "Tanggal Masuk", "Status"});
    private final StyledTable tblRecent = new StyledTable(tableModel);

    public DashboardPanel(AppContext context) {
        this.context = context;
        this.controller = new DashboardController(context);

        setLayout(new BorderLayout(0, 16));
        setBackground(ColorPalette.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        add(createTopCards(), BorderLayout.NORTH);
        add(createRecentServisCard(), BorderLayout.CENTER);
    }

    private JPanel createTopCards() {
        JPanel grid = new JPanel(new GridLayout(1, 4, 16, 0));
        grid.setOpaque(false);

        grid.add(buildKpiCard("Servis Aktif", lblValAktif, "Dalam antrean & proses", ColorPalette.ACCENT));
        grid.add(buildKpiCard("Menunggu Persetujuan", lblValPersetujuan, "Perlu konfirmasi pelanggan", ColorPalette.WARNING));
        grid.add(buildKpiCard("Stok Sparepart Menipis", lblValStokMin, "Perlu restock segera", ColorPalette.DANGER));
        grid.add(buildKpiCard("Total Pendapatan", lblValPendapatan, "Akumulasi pembayaran lunas", ColorPalette.SUCCESS));
        return grid;
    }

    private CardPanel buildKpiCard(String title, JLabel valueLabel, String hint, Color accentColor) {
        CardPanel card = new CardPanel(new BorderLayout(0, 8));
        card.setPadding(16, 18, 16, 18);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(ColorPalette.FONT_SMALL_BOLD);
        lblTitle.setForeground(ColorPalette.TEXT_SECONDARY);

        valueLabel.setFont(ColorPalette.FONT_KPI);
        valueLabel.setForeground(accentColor);

        JLabel lblHint = new JLabel(hint);
        lblHint.setFont(ColorPalette.FONT_SMALL);
        lblHint.setForeground(ColorPalette.TEXT_MUTED);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(lblHint, BorderLayout.SOUTH);
        return card;
    }

    private CardPanel createRecentServisCard() {
        CardPanel card = new CardPanel(new BorderLayout(0, 12));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Antrean & Servis Terbaru");
        title.setFont(ColorPalette.FONT_SUBTITLE);
        title.setForeground(ColorPalette.TEXT_PRIMARY);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        StyledButton btnRefresh = new StyledButton("Muat Ulang", StyledButton.Variant.SECONDARY,
                IconFactory.create(IconFactory.Type.REFRESH, ColorPalette.TEXT_PRIMARY, 14));
        btnRefresh.addActionListener(e -> refreshData());
        actions.add(btnRefresh);

        header.add(title, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);

        tblRecent.getColumnModel().getColumn(5).setCellRenderer(new StatusBadge());
        JScrollPane scroll = new JScrollPane(tblRecent);
        scroll.setBorder(BorderFactory.createLineBorder(ColorPalette.BORDER));

        card.add(header, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    @Override
    public void refreshData() {
        DialogHelper.runAsync(this, () -> {
            Map<String, Integer> summary = controller.getStatusSummary();
            int aktif = controller.countServisAktif(summary);
            int tunggu = summary.getOrDefault(StatusServis.MENUNGGU_PERSETUJUAN.name(), 0);
            int stokMin = controller.getLowStockSparepart();
            double pendapatan = context.getAuthService().isAdmin() ? controller.getTotalPendapatan() : 0;
            List<Servis> recent = controller.getRecentServis();
            return new DashboardData(aktif, tunggu, stokMin, pendapatan, recent);
        }, data -> {
            lblValAktif.setText(String.valueOf(data.aktif));
            lblValPersetujuan.setText(String.valueOf(data.tunggu));
            lblValStokMin.setText(String.valueOf(data.stokMin));
            if (context.getAuthService().isAdmin()) {
                lblValPendapatan.setText(CurrencyUtil.formatRupiah(data.pendapatan));
            } else {
                lblValPendapatan.setText(controller.getTotalPelanggan() + " Pelanggan");
            }

            tableModel.setRowCount(0);
            for (Servis s : data.recent) {
                tableModel.addRow(new Object[]{
                    s.getKodeServis(),
                    s.getPelanggan() != null ? s.getPelanggan().getNama() : "-",
                    s.getPerangkat() != null ? s.getPerangkat().toString() : "-",
                    s.getTeknisi() != null ? s.getTeknisi().getNama() : "-",
                    DateUtil.formatTimestamp(s.getTanggalMasuk()),
                    s.getStatus().getLabel()
                });
            }
        });
    }

    private record DashboardData(int aktif, int tunggu, int stokMin, double pendapatan, List<Servis> recent) {
    }
}
