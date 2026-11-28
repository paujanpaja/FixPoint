package com.fixpoint.view;

import com.fixpoint.controller.AppContext;
import com.fixpoint.controller.PembayaranController;
import com.fixpoint.model.Servis;
import com.fixpoint.util.ColorPalette;
import com.fixpoint.util.CurrencyUtil;
import com.fixpoint.util.DateUtil;
import com.fixpoint.util.IconFactory;
import com.fixpoint.util.ValidationUtil;
import com.fixpoint.view.components.CardPanel;
import com.fixpoint.view.components.DialogHelper;
import com.fixpoint.view.components.StyledButton;
import com.fixpoint.view.components.StyledTable;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Halaman pencatatan Pembayaran untuk servis yang telah berstatus Selesai.
 */
public class PembayaranPanel extends JPanel implements RefreshablePanel {
    private final PembayaranController controller;

    private final DefaultTableModel tableModel = StyledTable.createReadOnlyModel(
            new String[]{"ID", "Kode Servis", "Pelanggan", "Perangkat", "Tgl Selesai", "Biaya Jasa", "Sparepart", "Total Tagihan"});
    private final StyledTable table = new StyledTable(tableModel);
    private List<Servis> readyList = List.of();

    private final JLabel lblKode = new JLabel("-");
    private final JLabel lblPelanggan = new JLabel("-");
    private final JLabel lblTotal = new JLabel("Rp 0");
    private final JComboBox<String> cbMetode = new JComboBox<>(new String[]{"TUNAI", "TRANSFER", "QRIS"});
    private final JTextField txtJumlahBayar = new JTextField(14);
    private final StyledButton btnProses = new StyledButton("Proses Pembayaran & Serahkan Perangkat",
            StyledButton.Variant.SUCCESS, IconFactory.create(IconFactory.Type.CHECK, Color.WHITE, 14));

    public PembayaranPanel(AppContext context) {
        this.controller = new PembayaranController(context);

        setLayout(new BorderLayout(0, 16));
        setBackground(ColorPalette.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        add(createTableCard(), BorderLayout.CENTER);
        add(createPaymentFormCard(), BorderLayout.SOUTH);
    }

    private CardPanel createTableCard() {
        CardPanel card = new CardPanel(new BorderLayout(0, 12));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Daftar Servis Selesai (Menunggu Pembayaran)");
        title.setFont(ColorPalette.FONT_SUBTITLE);
        StyledButton btnRefresh = new StyledButton("Muat Ulang", StyledButton.Variant.SECONDARY,
                IconFactory.create(IconFactory.Type.REFRESH, ColorPalette.TEXT_PRIMARY, 14));
        btnRefresh.addActionListener(e -> refreshData());
        header.add(title, BorderLayout.WEST);
        header.add(btnRefresh, BorderLayout.EAST);

        table.hideColumn(0);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateSelectedPayment();
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(ColorPalette.BORDER));

        card.add(header, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private CardPanel createPaymentFormCard() {
        CardPanel card = new CardPanel(new BorderLayout(0, 12));
        JLabel title = new JLabel("Proses Pembayaran");
        title.setFont(ColorPalette.FONT_SUBTITLE);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 6, 6, 16);

        lblKode.setFont(ColorPalette.FONT_BODY_BOLD);
        lblPelanggan.setFont(ColorPalette.FONT_BODY_BOLD);
        lblTotal.setFont(ColorPalette.FONT_TITLE);
        lblTotal.setForeground(ColorPalette.ACCENT);
        cbMetode.setPreferredSize(new Dimension(160, 34));
        txtJumlahBayar.setPreferredSize(new Dimension(160, 34));

        addPair(form, gbc, 0, 0, "Kode Servis:", lblKode);
        addPair(form, gbc, 0, 2, "Pelanggan:", lblPelanggan);
        addPair(form, gbc, 1, 0, "Total Tagihan:", lblTotal);
        addPair(form, gbc, 1, 2, "Metode Bayar:", cbMetode);
        addPair(form, gbc, 2, 0, "Nominal Bayar (Rp):", txtJumlahBayar);

        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btnWrap.setOpaque(false);
        btnProses.addActionListener(e -> handleProcessPayment());
        btnWrap.add(btnProses);

        card.add(title, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(btnWrap, BorderLayout.SOUTH);
        return card;
    }

    private void addPair(JPanel panel, GridBagConstraints gbc, int row, int col, String label, java.awt.Component comp) {
        gbc.gridy = row;
        gbc.gridx = col;
        gbc.weightx = 0.15;
        JLabel l = new JLabel(label);
        l.setFont(ColorPalette.FONT_SMALL_BOLD);
        l.setForeground(ColorPalette.TEXT_SECONDARY);
        panel.add(l, gbc);

        gbc.gridx = col + 1;
        gbc.weightx = 0.35;
        panel.add(comp, gbc);
    }

    private void populateSelectedPayment() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= readyList.size()) {
            lblKode.setText("-");
            lblPelanggan.setText("-");
            lblTotal.setText("Rp 0");
            txtJumlahBayar.setText("");
            return;
        }
        Servis s = readyList.get(row);
        double total = s.hitungTotalTagihanAktual();
        lblKode.setText(s.getKodeServis());
        lblPelanggan.setText(s.getPelanggan() != null ? s.getPelanggan().getNama() : "-");
        lblTotal.setText(CurrencyUtil.formatRupiah(total));
        txtJumlahBayar.setText(String.valueOf((long) total));
    }

    private void handleProcessPayment() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= readyList.size()) {
            DialogHelper.showWarning(this, "Pilih servis yang akan dibayar pada tabel.");
            return;
        }
        Servis s = readyList.get(row);
        try {
            double nominal = ValidationUtil.parsePositiveDouble(txtJumlahBayar.getText(), "Nominal bayar", false);
            double tagihan = s.hitungTotalTagihanAktual();
            if (nominal < tagihan) {
                DialogHelper.showError(this, "Nominal bayar kurang dari total tagihan (" + CurrencyUtil.formatRupiah(tagihan) + ").");
                return;
            }
            String metode = (String) cbMetode.getSelectedItem();
            double kembalian = nominal - tagihan;

            if (!DialogHelper.confirm(this,
                    "Catat pembayaran " + CurrencyUtil.formatRupiah(tagihan) + " via " + metode
                    + " untuk servis " + s.getKodeServis() + "?",
                    "Konfirmasi Pembayaran")) {
                return;
            }

            DialogHelper.runAsync(this, () -> controller.prosesPembayaran(s.getId(), metode, nominal), paid -> {
                String msg = "Pembayaran berhasil dicatat! Status servis kini 'Diambil Pelanggan'.";
                if (kembalian > 0) {
                    msg += "\nKembalian: " + CurrencyUtil.formatRupiah(kembalian);
                }
                DialogHelper.showSuccess(this, msg);
                refreshData();
            });
        } catch (Exception ex) {
            DialogHelper.showError(this, ex.getMessage());
        }
    }

    @Override
    public void refreshData() {
        DialogHelper.runAsync(this, controller::getServisSiapBayar, list -> {
            readyList = list;
            tableModel.setRowCount(0);
            for (Servis s : list) {
                double jasa = s.getEstimasiBiaya() != null ? s.getEstimasiBiaya().getBiayaJasa() : 0;
                double part = s.hitungTotalSparepartTerpakai();
                if (part == 0 && s.getEstimasiBiaya() != null) {
                    part = s.getEstimasiBiaya().getBiayaSparepart();
                }
                double total = s.hitungTotalTagihanAktual();
                tableModel.addRow(new Object[]{
                    s.getId(),
                    s.getKodeServis(),
                    s.getPelanggan() != null ? s.getPelanggan().getNama() : "-",
                    s.getPerangkat() != null ? s.getPerangkat().toString() : "-",
                    DateUtil.formatTimestamp(s.getTanggalSelesai()),
                    CurrencyUtil.formatRupiah(jasa),
                    CurrencyUtil.formatRupiah(part),
                    CurrencyUtil.formatRupiah(total)
                });
            }
            populateSelectedPayment();
        });
    }
}
