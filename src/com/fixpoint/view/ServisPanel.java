package com.fixpoint.view;

import com.fixpoint.controller.AppContext;
import com.fixpoint.controller.ServisController;
import com.fixpoint.model.Pelanggan;
import com.fixpoint.model.Perangkat;
import com.fixpoint.model.Servis;
import com.fixpoint.model.StatusServis;
import com.fixpoint.model.Teknisi;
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
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * Halaman daftar layanan servis, pendaftaran servis baru (Admin), dan akses detail proses.
 */
public class ServisPanel extends JPanel implements RefreshablePanel {
    private final AppContext context;
    private final ServisController controller;

    private final JTextField txtSearch = new JTextField(18);
    private final JComboBox<Object> cbStatusFilter = new JComboBox<>();
    private final DefaultTableModel tableModel = StyledTable.createReadOnlyModel(
            new String[]{"ID", "Kode Servis", "Pelanggan", "Perangkat", "Teknisi", "Tgl Masuk", "Est. / Tagihan", "Status"});
    private final StyledTable table = new StyledTable(tableModel);
    private List<Servis> currentList = List.of();

    public ServisPanel(AppContext context) {
        this.context = context;
        this.controller = new ServisController(context);

        setLayout(new BorderLayout(0, 16));
        setBackground(ColorPalette.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        CardPanel card = new CardPanel(new BorderLayout(0, 14));
        card.add(createToolbar(), BorderLayout.NORTH);

        table.hideColumn(0);
        table.getColumnModel().getColumn(7).setCellRenderer(new StatusBadge());
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    openSelectedDetail();
                }
            }
        });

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
        txtSearch.setPreferredSize(new Dimension(210, 36));
        txtSearch.putClientProperty("JTextField.placeholderText", "Cari kode, pelanggan, perangkat...");

        cbStatusFilter.addItem("SEMUA STATUS");
        for (StatusServis st : StatusServis.values()) {
            cbStatusFilter.addItem(st);
        }
        cbStatusFilter.setPreferredSize(new Dimension(180, 36));
        cbStatusFilter.addActionListener(e -> refreshData());

        StyledButton btnCari = new StyledButton("Filter", StyledButton.Variant.SECONDARY,
                IconFactory.create(IconFactory.Type.SEARCH, ColorPalette.TEXT_PRIMARY, 14));
        btnCari.addActionListener(e -> refreshData());
        txtSearch.addActionListener(e -> refreshData());

        left.add(txtSearch);
        left.add(cbStatusFilter);
        left.add(btnCari);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);

        if (context.getAuthService().isAdmin()) {
            StyledButton btnDaftar = new StyledButton("Daftar Servis Baru", StyledButton.Variant.PRIMARY,
                    IconFactory.create(IconFactory.Type.ADD, Color.WHITE, 14));
            btnDaftar.addActionListener(e -> openDaftarServisDialog());
            right.add(btnDaftar);
        }

        StyledButton btnDetail = new StyledButton("Proses / Detail Servis", StyledButton.Variant.SUCCESS,
                IconFactory.create(IconFactory.Type.WRENCH, Color.WHITE, 14));
        btnDetail.addActionListener(e -> openSelectedDetail());
        right.add(btnDetail);

        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private void openSelectedDetail() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentList.size()) {
            DialogHelper.showWarning(this, "Pilih baris servis terlebih dahulu.");
            return;
        }
        Servis sel = currentList.get(row);
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        ServisDetailDialog dlg = new ServisDetailDialog(owner, context, controller, sel.getId(), this::refreshData);
        dlg.setVisible(true);
    }

    private void openDaftarServisDialog() {
        List<Pelanggan> pelangganList = controller.getAllPelanggan();
        List<Teknisi> teknisiList = controller.getActiveTeknisi();
        if (pelangganList.isEmpty()) {
            DialogHelper.showWarning(this, "Data pelanggan masih kosong. Tambahkan pelanggan terlebih dahulu.");
            return;
        }
        if (teknisiList.isEmpty()) {
            DialogHelper.showWarning(this, "Tidak ada teknisi aktif. Tambahkan atau aktifkan teknisi terlebih dahulu.");
            return;
        }

        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, "Pendaftaran Servis Baru", true);
        dlg.setSize(490, 440);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(18, 20, 12, 20));
        form.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 4, 6, 4);

        JComboBox<Pelanggan> cbPelanggan = new JComboBox<>(pelangganList.toArray(new Pelanggan[0]));
        JComboBox<Perangkat> cbPerangkat = new JComboBox<>();
        JComboBox<Teknisi> cbTeknisi = new JComboBox<>(teknisiList.toArray(new Teknisi[0]));
        JTextArea txtKeluhan = new JTextArea(3, 22);
        txtKeluhan.setLineWrap(true);
        txtKeluhan.setWrapStyleWord(true);
        JTextField txtCatatan = new JTextField();

        Runnable loadPerangkat = () -> {
            cbPerangkat.removeAllItems();
            Pelanggan selPel = (Pelanggan) cbPelanggan.getSelectedItem();
            if (selPel != null) {
                for (Perangkat p : controller.getPerangkatByPelanggan(selPel.getId())) {
                    cbPerangkat.addItem(p);
                }
            }
        };
        cbPelanggan.addActionListener(e -> loadPerangkat.run());
        loadPerangkat.run();

        addRow(form, gbc, 0, "Pelanggan *", cbPelanggan);
        addRow(form, gbc, 1, "Perangkat *", cbPerangkat);
        addRow(form, gbc, 2, "Teknisi Ditugaskan *", cbTeknisi);
        addRow(form, gbc, 3, "Keluhan Kerusakan *", new JScrollPane(txtKeluhan));
        addRow(form, gbc, 4, "Catatan Tambahan", txtCatatan);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        footer.setBackground(ColorPalette.BG_TABLE_ALT);
        StyledButton btnBatal = new StyledButton("Batal", StyledButton.Variant.SECONDARY);
        StyledButton btnSimpan = new StyledButton("Daftarkan Servis", StyledButton.Variant.PRIMARY);
        btnBatal.addActionListener(e -> dlg.dispose());
        btnSimpan.addActionListener(e -> {
            Pelanggan pel = (Pelanggan) cbPelanggan.getSelectedItem();
            Perangkat per = (Perangkat) cbPerangkat.getSelectedItem();
            Teknisi tek = (Teknisi) cbTeknisi.getSelectedItem();
            if (per == null) {
                DialogHelper.showWarning(dlg, "Pelanggan ini belum memiliki perangkat terdaftar. Tambahkan perangkat di menu Perangkat terlebih dahulu.");
                return;
            }
            DialogHelper.runAsync(dlg, () -> controller.daftarServis(
                    pel.getId(), per.getId(), tek.getId(), txtKeluhan.getText(), txtCatatan.getText()),
                    created -> {
                        DialogHelper.showSuccess(dlg,
                                "Servis berhasil didaftarkan!\nKode Servis: " + created.getKodeServis());
                        dlg.dispose();
                        refreshData();
                    });
        });

        footer.add(btnBatal);
        footer.add(btnSimpan);

        dlg.add(form, BorderLayout.CENTER);
        dlg.add(footer, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, java.awt.Component comp) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.35;
        JLabel lbl = new JLabel(label);
        lbl.setFont(ColorPalette.FONT_BODY_BOLD);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        panel.add(comp, gbc);
    }

    @Override
    public void refreshData() {
        String kw = txtSearch.getText();
        Object selFilter = cbStatusFilter.getSelectedItem();
        StatusServis statusFilter = selFilter instanceof StatusServis st ? st : null;

        DialogHelper.runAsync(this, () -> controller.getDaftarServis(kw, statusFilter), list -> {
            currentList = list;
            tableModel.setRowCount(0);
            for (Servis s : list) {
                double tagihan = s.hitungTotalTagihanAktual();
                tableModel.addRow(new Object[]{
                    s.getId(),
                    s.getKodeServis(),
                    s.getPelanggan() != null ? s.getPelanggan().getNama() : "-",
                    s.getPerangkat() != null ? s.getPerangkat().toString() : "-",
                    s.getTeknisi() != null ? s.getTeknisi().getNama() : "-",
                    DateUtil.formatTimestamp(s.getTanggalMasuk()),
                    tagihan > 0 ? CurrencyUtil.formatRupiah(tagihan) : "-",
                    s.getStatus().getLabel()
                });
            }
        });
    }
}
