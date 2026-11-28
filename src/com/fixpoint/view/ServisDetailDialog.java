package com.fixpoint.view;

import com.fixpoint.controller.AppContext;
import com.fixpoint.controller.ServisController;
import com.fixpoint.model.Diagnosis;
import com.fixpoint.model.EstimasiBiaya;
import com.fixpoint.model.PenggunaanSparepart;
import com.fixpoint.model.Servis;
import com.fixpoint.model.Sparepart;
import com.fixpoint.model.StatusServis;
import com.fixpoint.util.ColorPalette;
import com.fixpoint.util.CurrencyUtil;
import com.fixpoint.util.DateUtil;
import com.fixpoint.util.ValidationUtil;
import com.fixpoint.view.components.CardPanel;
import com.fixpoint.view.components.DialogHelper;
import com.fixpoint.view.components.StyledButton;
import com.fixpoint.view.components.StyledTable;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Dialog detail dan alur kerja interaktif untuk sebuah transaksi Servis.
 * Menampilkan info pelanggan, perangkat (polimorfik), diagnosis, estimasi biaya,
 * persetujuan pelanggan, penggunaan sparepart, dan pembaruan status.
 */
public class ServisDetailDialog extends JDialog {
    private final AppContext context;
    private final ServisController controller;
    private final int servisId;
    private final Runnable onUpdated;

    private Servis servis;

    private final JLabel lblHeaderKode = new JLabel();
    private final JLabel lblHeaderStatus = new JLabel();
    private final JTextArea txtInfoRingkas = new JTextArea(6, 30);

    // Diagnosis & Estimasi
    private final JTextArea txtDiagnosis = new JTextArea(3, 25);
    private final JComboBox<String> cbTingkat = new JComboBox<>(new String[]{"RINGAN", "SEDANG", "BERAT"});
    private final JTextField txtBiayaJasa = new JTextField(12);
    private final JTextField txtBiayaPartEst = new JTextField(12);
    private final JTextField txtCatatanEst = new JTextField(20);
    private final JLabel lblStatusPersetujuan = new JLabel("-");

    // Sparepart Terpakai
    private final DefaultTableModel partModel = StyledTable.createReadOnlyModel(
            new String[]{"Sparepart", "Jumlah", "Harga Satuan", "Subtotal"});
    private final StyledTable tblPart = new StyledTable(partModel);
    private final JComboBox<Sparepart> cbSparepart = new JComboBox<>();
    private final JTextField txtQty = new JTextField("1", 5);

    private final JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));

    public ServisDetailDialog(Frame owner, AppContext context, ServisController controller,
                              int servisId, Runnable onUpdated) {
        super(owner, "Detail & Proses Servis", true);
        this.context = context;
        this.controller = controller;
        this.servisId = servisId;
        this.onUpdated = onUpdated;

        setSize(880, 680);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(ColorPalette.BG_APP);

        add(createTopBanner(), BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);
        add(createBottomBar(), BorderLayout.SOUTH);

        loadDetail();
    }

    private JPanel createTopBanner() {
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(ColorPalette.NAVY);
        banner.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        lblHeaderKode.setFont(ColorPalette.FONT_TITLE);
        lblHeaderKode.setForeground(Color.WHITE);
        lblHeaderStatus.setFont(ColorPalette.FONT_BODY_BOLD);
        lblHeaderStatus.setForeground(new Color(0x93, 0xC5, 0xFD));

        banner.add(lblHeaderKode, BorderLayout.WEST);
        banner.add(lblHeaderStatus, BorderLayout.EAST);
        return banner;
    }

    private JScrollPane createMainContent() {
        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(ColorPalette.BG_APP);
        content.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 12, 0);

        // Card 1: Info Ringkas
        CardPanel infoCard = new CardPanel(new BorderLayout(0, 8));
        JLabel lblInfoTitle = new JLabel("Informasi Pelanggan, Perangkat & Keluhan");
        lblInfoTitle.setFont(ColorPalette.FONT_SUBTITLE);
        txtInfoRingkas.setEditable(false);
        txtInfoRingkas.setFont(ColorPalette.FONT_BODY);
        txtInfoRingkas.setBackground(ColorPalette.BG_TABLE_ALT);
        txtInfoRingkas.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        infoCard.add(lblInfoTitle, BorderLayout.NORTH);
        infoCard.add(txtInfoRingkas, BorderLayout.CENTER);

        gbc.gridy = 0;
        content.add(infoCard, gbc);

        // Card 2: Diagnosis & Estimasi
        CardPanel diagCard = new CardPanel(new BorderLayout(0, 10));
        JPanel diagHeader = new JPanel(new BorderLayout());
        diagHeader.setOpaque(false);
        JLabel lblDiagTitle = new JLabel("Diagnosis Kerusakan & Estimasi Biaya");
        lblDiagTitle.setFont(ColorPalette.FONT_SUBTITLE);
        lblStatusPersetujuan.setFont(ColorPalette.FONT_BODY_BOLD);
        diagHeader.add(lblDiagTitle, BorderLayout.WEST);
        diagHeader.add(lblStatusPersetujuan, BorderLayout.EAST);

        JPanel diagForm = new JPanel(new GridBagLayout());
        diagForm.setOpaque(false);
        GridBagConstraints dg = new GridBagConstraints();
        dg.fill = GridBagConstraints.HORIZONTAL;
        dg.insets = new Insets(4, 4, 4, 8);

        txtDiagnosis.setLineWrap(true);
        txtDiagnosis.setWrapStyleWord(true);
        addFormField(diagForm, dg, 0, 0, "Diagnosis *", new JScrollPane(txtDiagnosis), 3);
        addFormField(diagForm, dg, 1, 0, "Tingkat Kerusakan", cbTingkat, 1);
        addFormField(diagForm, dg, 1, 2, "Biaya Jasa (Rp) *", txtBiayaJasa, 1);
        addFormField(diagForm, dg, 2, 0, "Est. Sparepart (Rp) *", txtBiayaPartEst, 1);
        addFormField(diagForm, dg, 2, 2, "Catatan Estimasi", txtCatatanEst, 1);

        diagCard.add(diagHeader, BorderLayout.NORTH);
        diagCard.add(diagForm, BorderLayout.CENTER);

        gbc.gridy = 1;
        content.add(diagCard, gbc);

        // Card 3: Penggunaan Sparepart
        CardPanel partCard = new CardPanel(new BorderLayout(0, 10));
        JPanel partTop = new JPanel(new BorderLayout());
        partTop.setOpaque(false);
        JLabel lblPartTitle = new JLabel("Penggunaan Sparepart Aktual");
        lblPartTitle.setFont(ColorPalette.FONT_SUBTITLE);
        partTop.add(lblPartTitle, BorderLayout.WEST);

        JPanel addPartBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        addPartBar.setOpaque(false);
        cbSparepart.setPreferredSize(new Dimension(240, 32));
        txtQty.setPreferredSize(new Dimension(50, 32));
        StyledButton btnTambahPart = new StyledButton("Pakai Sparepart", StyledButton.Variant.PRIMARY);
        btnTambahPart.addActionListener(e -> handlePakaiSparepart());
        if (context.getAuthService().isTeknisi()) {
            addPartBar.add(cbSparepart);
            addPartBar.add(new JLabel("Qty:"));
            addPartBar.add(txtQty);
            addPartBar.add(btnTambahPart);
        }
        partTop.add(addPartBar, BorderLayout.EAST);

        JScrollPane partScroll = new JScrollPane(tblPart);
        partScroll.setPreferredSize(new Dimension(0, 140));
        partScroll.setBorder(BorderFactory.createLineBorder(ColorPalette.BORDER));

        partCard.add(partTop, BorderLayout.NORTH);
        partCard.add(partScroll, BorderLayout.CENTER);

        gbc.gridy = 2;
        gbc.weighty = 1.0;
        content.add(partCard, gbc);

        JScrollPane outerScroll = new JScrollPane(content);
        outerScroll.setBorder(null);
        outerScroll.getVerticalScrollBar().setUnitIncrement(16);
        return outerScroll;
    }

    private JPanel createBottomBar() {
        actionPanel.setBackground(Color.WHITE);
        actionPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, ColorPalette.BORDER));
        return actionPanel;
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc, int row, int col,
                              String label, java.awt.Component comp, int width) {
        gbc.gridy = row;
        gbc.gridx = col;
        gbc.gridwidth = 1;
        gbc.weightx = 0.15;
        JLabel lbl = new JLabel(label);
        lbl.setFont(ColorPalette.FONT_SMALL_BOLD);
        lbl.setForeground(ColorPalette.TEXT_SECONDARY);
        panel.add(lbl, gbc);

        gbc.gridx = col + 1;
        gbc.gridwidth = width;
        gbc.weightx = 0.35;
        panel.add(comp, gbc);
    }

    private void loadDetail() {
        DialogHelper.runAsync(this, () -> {
            Servis s = controller.getDetail(servisId);
            List<Sparepart> available = controller.getAvailableSparepart();
            return new DetailBundle(s, available);
        }, bundle -> {
            this.servis = bundle.servis;
            if (servis == null) {
                DialogHelper.showError(this, "Data servis tidak ditemukan.");
                dispose();
                return;
            }
            populateUI(bundle.availableParts);
        });
    }

    private void populateUI(List<Sparepart> availableParts) {
        lblHeaderKode.setText("Servis " + servis.getKodeServis());
        lblHeaderStatus.setText("Status: " + servis.getStatus().getLabel());

        StringBuilder info = new StringBuilder();
        info.append("Pelanggan : ").append(servis.getPelanggan().getNama())
            .append(" | Telp: ").append(servis.getPelanggan().getNoTelepon()).append("\n");
        info.append("Perangkat : ").append(servis.getPerangkat().getInfoPerangkat())
            .append(" | SN: ").append(servis.getPerangkat().getSerialNumber() != null ? servis.getPerangkat().getSerialNumber() : "-")
            .append(" | Garansi Standar: ").append(servis.getPerangkat().getGaransiStandarHari()).append(" hari\n");
        info.append("Teknisi   : ").append(servis.getTeknisi().getNama())
            .append(" (").append(servis.getTeknisi().getSpesialisasi()).append(")\n");
        info.append("Masuk     : ").append(DateUtil.formatTimestamp(servis.getTanggalMasuk()))
            .append(" | Selesai: ").append(DateUtil.formatTimestamp(servis.getTanggalSelesai())).append("\n");
        info.append("Keluhan   : ").append(servis.getKeluhan());
        if (servis.getCatatanTambahan() != null && !servis.getCatatanTambahan().isBlank()) {
            info.append("\nCatatan   : ").append(servis.getCatatanTambahan());
        }
        txtInfoRingkas.setText(info.toString());

        Diagnosis d = servis.getDiagnosis();
        if (d != null) {
            txtDiagnosis.setText(d.getDeskripsi());
            cbTingkat.setSelectedItem(d.getTingkatKerusakan());
        } else {
            txtDiagnosis.setText("");
        }

        EstimasiBiaya eb = servis.getEstimasiBiaya();
        if (eb != null) {
            txtBiayaJasa.setText(String.valueOf((long) eb.getBiayaJasa()));
            txtBiayaPartEst.setText(String.valueOf((long) eb.getBiayaSparepart()));
            txtCatatanEst.setText(eb.getCatatan() != null ? eb.getCatatan() : "");
            lblStatusPersetujuan.setText("Persetujuan Pelanggan: " + eb.getStatusPersetujuan()
                    + " (Total Est: " + CurrencyUtil.formatRupiah(eb.getTotalBiaya()) + ")");
        } else {
            txtBiayaJasa.setText(String.valueOf((long) servis.getPerangkat().getBiayaPemeriksaanDasar()));
            txtBiayaPartEst.setText("0");
            txtCatatanEst.setText("");
            lblStatusPersetujuan.setText("Persetujuan Pelanggan: BELUM ADA ESTIMASI");
        }

        boolean canEditDiagnosis = context.getAuthService().isTeknisi()
                && (servis.getStatus() == StatusServis.MENUNGGU_PEMERIKSAAN
                || servis.getStatus() == StatusServis.SEDANG_DIPERIKSA
                || servis.getStatus() == StatusServis.MENUNGGU_PERSETUJUAN);
        txtDiagnosis.setEditable(canEditDiagnosis);
        cbTingkat.setEnabled(canEditDiagnosis);
        txtBiayaJasa.setEditable(canEditDiagnosis);
        txtBiayaPartEst.setEditable(canEditDiagnosis);
        txtCatatanEst.setEditable(canEditDiagnosis);

        cbSparepart.removeAllItems();
        for (Sparepart sp : availableParts) {
            cbSparepart.addItem(sp);
        }
        boolean canAddPart = context.getAuthService().isTeknisi()
                && servis.getStatus() == StatusServis.SEDANG_DIPERBAIKI;
        cbSparepart.setEnabled(canAddPart);
        txtQty.setEnabled(canAddPart);

        partModel.setRowCount(0);
        for (PenggunaanSparepart ps : servis.getDaftarSparepart()) {
            partModel.addRow(new Object[]{
                ps.getNamaSparepart(),
                ps.getJumlah(),
                CurrencyUtil.formatRupiah(ps.getHargaSatuan()),
                CurrencyUtil.formatRupiah(ps.getSubtotal())
            });
        }

        rebuildActionButtons();
    }

    private void rebuildActionButtons() {
        actionPanel.removeAll();
        boolean isAdmin = context.getAuthService().isAdmin();
        boolean isTeknisi = context.getAuthService().isTeknisi();
        StatusServis st = servis.getStatus();

        if (isTeknisi) {
            if (st == StatusServis.MENUNGGU_PEMERIKSAAN) {
                StyledButton btnMulai = new StyledButton("Mulai Pemeriksaan", StyledButton.Variant.PRIMARY);
                btnMulai.addActionListener(e -> executeAction(() -> controller.mulaiPemeriksaan(servisId),
                        "Status diperbarui menjadi Sedang Diperiksa."));
                actionPanel.add(btnMulai);
            }
            if (st == StatusServis.MENUNGGU_PEMERIKSAAN || st == StatusServis.SEDANG_DIPERIKSA
                    || st == StatusServis.MENUNGGU_PERSETUJUAN) {
                StyledButton btnSimpanDiag = new StyledButton("Simpan Diagnosis & Estimasi", StyledButton.Variant.SUCCESS);
                btnSimpanDiag.addActionListener(e -> handleSimpanDiagnosis());
                actionPanel.add(btnSimpanDiag);
            }
            if (st == StatusServis.SEDANG_DIPERBAIKI) {
                StyledButton btnSelesai = new StyledButton("Selesaikan Perbaikan", StyledButton.Variant.SUCCESS);
                btnSelesai.addActionListener(e -> {
                    if (DialogHelper.confirm(this, "Tandai perbaikan servis ini telah SELESAI?", "Konfirmasi Selesai")) {
                        executeAction(() -> controller.selesaikanPerbaikan(servisId),
                                "Perbaikan selesai! Servis siap untuk pembayaran.");
                    }
                });
                actionPanel.add(btnSelesai);
            }
        }

        if (isAdmin) {
            if (st == StatusServis.MENUNGGU_PERSETUJUAN) {
                StyledButton btnSetuju = new StyledButton("Pelanggan Setuju (Mulai Perbaikan)", StyledButton.Variant.SUCCESS);
                StyledButton btnTolak = new StyledButton("Pelanggan Menolak (Batalkan)", StyledButton.Variant.DANGER);

                btnSetuju.addActionListener(e -> {
                    if (DialogHelper.confirm(this, "Konfirmasi pelanggan MENYETUJUI estimasi biaya?", "Persetujuan Pelanggan")) {
                        executeAction(() -> controller.catatPersetujuan(servisId, true, "Disetujui pelanggan"),
                                "Estimasi disetujui. Teknisi dapat memulai perbaikan.");
                    }
                });
                btnTolak.addActionListener(e -> {
                    if (DialogHelper.confirm(this, "Konfirmasi pelanggan MENOLAK estimasi? Servis akan dibatalkan.", "Penolakan Pelanggan")) {
                        executeAction(() -> controller.catatPersetujuan(servisId, false, "Ditolak pelanggan"),
                                "Estimasi ditolak. Status servis diubah menjadi Dibatalkan.");
                    }
                });
                actionPanel.add(btnTolak);
                actionPanel.add(btnSetuju);
            }

            if (st != StatusServis.SELESAI && st != StatusServis.DIAMBIL_PELANGGAN && st != StatusServis.DIBATALKAN) {
                StyledButton btnBatalServis = new StyledButton("Batalkan Servis", StyledButton.Variant.DANGER);
                btnBatalServis.addActionListener(e -> {
                    if (DialogHelper.confirm(this, "Batalkan transaksi servis " + servis.getKodeServis() + "?", "Konfirmasi Pembatalan")) {
                        executeAction(() -> controller.batalkanServis(servisId),
                                "Servis telah dibatalkan.");
                    }
                });
                actionPanel.add(btnBatalServis);
            }
        }

        StyledButton btnTutup = new StyledButton("Tutup", StyledButton.Variant.SECONDARY);
        btnTutup.addActionListener(e -> dispose());
        actionPanel.add(btnTutup);

        actionPanel.revalidate();
        actionPanel.repaint();
    }

    private void handleSimpanDiagnosis() {
        try {
            double jasa = ValidationUtil.parsePositiveDouble(txtBiayaJasa.getText(), "Biaya jasa", true);
            double part = ValidationUtil.parsePositiveDouble(txtBiayaPartEst.getText(), "Estimasi biaya sparepart", true);
            String desc = txtDiagnosis.getText();
            String tingkat = (String) cbTingkat.getSelectedItem();
            String cat = txtCatatanEst.getText();

            executeAction(() -> controller.simpanDiagnosisDanEstimasi(servisId, desc, tingkat, jasa, part, cat),
                    "Diagnosis dan estimasi biaya berhasil disimpan. Menunggu persetujuan pelanggan.");
        } catch (Exception ex) {
            DialogHelper.showError(this, ex.getMessage());
        }
    }

    private void handlePakaiSparepart() {
        Sparepart sel = (Sparepart) cbSparepart.getSelectedItem();
        if (sel == null) {
            DialogHelper.showWarning(this, "Pilih sparepart yang digunakan.");
            return;
        }
        try {
            int qty = ValidationUtil.parsePositiveInt(txtQty.getText(), "Jumlah", false);
            executeAction(() -> controller.catatPenggunaanSparepart(servisId, sel.getId(), qty),
                    "Penggunaan sparepart dicatat dan stok berhasil dikurangi.");
        } catch (Exception ex) {
            DialogHelper.showError(this, ex.getMessage());
        }
    }

    private void executeAction(Runnable action, String successMsg) {
        DialogHelper.runAsync(this, () -> {
            action.run();
            return true;
        }, ok -> {
            DialogHelper.showSuccess(this, successMsg);
            loadDetail();
            if (onUpdated != null) {
                onUpdated.run();
            }
        });
    }

    private record DetailBundle(Servis servis, List<Sparepart> availableParts) {
    }
}
