package com.fixpoint.view;

import com.fixpoint.controller.AppContext;
import com.fixpoint.controller.PerangkatController;
import com.fixpoint.model.Laptop;
import com.fixpoint.model.Pelanggan;
import com.fixpoint.model.Perangkat;
import com.fixpoint.model.Smartphone;
import com.fixpoint.util.ColorPalette;
import com.fixpoint.util.IconFactory;
import com.fixpoint.view.components.CardPanel;
import com.fixpoint.view.components.DialogHelper;
import com.fixpoint.view.components.StyledButton;
import com.fixpoint.view.components.StyledTable;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * Halaman pengelolaan data Perangkat (Smartphone dan Laptop).
 * Menunjukkan penerapan Inheritance & Polymorphism secara langsung di UI.
 */
public class PerangkatPanel extends JPanel implements RefreshablePanel {
    private final PerangkatController controller;
    private final JTextField txtSearch = new JTextField(18);
    private final JComboBox<String> cbFilterTipe = new JComboBox<>(new String[]{"SEMUA", "SMARTPHONE", "LAPTOP"});
    private final DefaultTableModel tableModel = StyledTable.createReadOnlyModel(
            new String[]{"ID", "Pemilik", "Tipe", "Merek & Model", "Serial Number", "Spesifikasi Teknis"});
    private final StyledTable table = new StyledTable(tableModel);
    private List<Perangkat> currentList = List.of();

    public PerangkatPanel(AppContext context) {
        this.controller = new PerangkatController(context);
        setLayout(new BorderLayout(0, 16));
        setBackground(ColorPalette.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        CardPanel card = new CardPanel(new BorderLayout(0, 14));
        card.add(createToolbar(), BorderLayout.NORTH);

        table.hideColumn(0);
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
        txtSearch.putClientProperty("JTextField.placeholderText", "Cari merek, model, SN, pemilik...");
        cbFilterTipe.setPreferredSize(new Dimension(130, 36));
        StyledButton btnCari = new StyledButton("Filter", StyledButton.Variant.SECONDARY,
                IconFactory.create(IconFactory.Type.SEARCH, ColorPalette.TEXT_PRIMARY, 14));
        btnCari.addActionListener(e -> refreshData());
        cbFilterTipe.addActionListener(e -> refreshData());
        txtSearch.addActionListener(e -> refreshData());
        left.add(txtSearch);
        left.add(cbFilterTipe);
        left.add(btnCari);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        StyledButton btnTambah = new StyledButton("Tambah Perangkat", StyledButton.Variant.PRIMARY,
                IconFactory.create(IconFactory.Type.ADD, Color.WHITE, 14));
        StyledButton btnUbah = new StyledButton("Ubah", StyledButton.Variant.SECONDARY,
                IconFactory.create(IconFactory.Type.EDIT, ColorPalette.TEXT_PRIMARY, 14));
        StyledButton btnHapus = new StyledButton("Hapus", StyledButton.Variant.DANGER,
                IconFactory.create(IconFactory.Type.DELETE, Color.WHITE, 14));

        btnTambah.addActionListener(e -> openFormDialog(null));
        btnUbah.addActionListener(e -> {
            Perangkat sel = getSelected();
            if (sel == null) {
                DialogHelper.showWarning(this, "Pilih perangkat pada tabel terlebih dahulu.");
                return;
            }
            openFormDialog(sel);
        });
        btnHapus.addActionListener(e -> handleDelete());

        right.add(btnTambah);
        right.add(btnUbah);
        right.add(btnHapus);

        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private Perangkat getSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentList.size()) {
            return null;
        }
        return currentList.get(row);
    }

    private void handleDelete() {
        Perangkat sel = getSelected();
        if (sel == null) {
            DialogHelper.showWarning(this, "Pilih perangkat yang akan dihapus.");
            return;
        }
        if (!DialogHelper.confirm(this,
                "Hapus perangkat '" + sel.getMerek() + " " + sel.getModel() + "'?", "Konfirmasi Hapus")) {
            return;
        }
        DialogHelper.runAsync(this, () -> {
            controller.delete(sel.getId());
            return true;
        }, ok -> {
            DialogHelper.showSuccess(this, "Data perangkat berhasil dihapus.");
            refreshData();
        });
    }

    private void openFormDialog(Perangkat existing) {
        List<Pelanggan> pelangganList = controller.getDaftarPelanggan();
        if (pelangganList.isEmpty()) {
            DialogHelper.showWarning(this, "Tambahkan data pelanggan terlebih dahulu sebelum mendaftarkan perangkat.");
            return;
        }

        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, existing == null ? "Tambah Perangkat" : "Ubah Perangkat", true);
        dlg.setSize(470, 440);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(18, 20, 12, 20));
        form.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 4, 6, 4);

        JComboBox<Pelanggan> cbPelanggan = new JComboBox<>(pelangganList.toArray(new Pelanggan[0]));
        if (existing != null) {
            for (int i = 0; i < pelangganList.size(); i++) {
                if (pelangganList.get(i).getId() == existing.getPelangganId()) {
                    cbPelanggan.setSelectedIndex(i);
                    break;
                }
            }
        }

        JComboBox<String> cbTipe = new JComboBox<>(new String[]{"SMARTPHONE", "LAPTOP"});
        if (existing != null) {
            cbTipe.setSelectedItem(existing.getTipePerangkat());
            cbTipe.setEnabled(false);
        }

        JTextField txtMerek = new JTextField(existing != null ? existing.getMerek() : "");
        JTextField txtModel = new JTextField(existing != null ? existing.getModel() : "");
        JTextField txtSn = new JTextField(existing != null && existing.getSerialNumber() != null ? existing.getSerialNumber() : "");

        // Subclass specific fields
        JTextField txtImei = new JTextField(existing instanceof Smartphone s && s.getImei() != null ? s.getImei() : "");
        JTextField txtLayar = new JTextField(existing instanceof Smartphone s && s.getUkuranLayar() != null ? s.getUkuranLayar() : "");
        JTextField txtCpu = new JTextField(existing instanceof Laptop l && l.getProcessor() != null ? l.getProcessor() : "");
        JTextField txtRam = new JTextField(existing instanceof Laptop l && l.getRamSize() != null ? l.getRamSize() : "");

        CardLayout specCards = new CardLayout();
        JPanel specPanel = new JPanel(specCards);
        specPanel.setOpaque(false);

        JPanel phoneSpec = new JPanel(new GridBagLayout());
        phoneSpec.setOpaque(false);
        GridBagConstraints sg = new GridBagConstraints();
        sg.fill = GridBagConstraints.HORIZONTAL;
        sg.insets = new Insets(4, 0, 4, 0);
        addRow(phoneSpec, sg, 0, "IMEI *", txtImei);
        addRow(phoneSpec, sg, 1, "Ukuran Layar", txtLayar);

        JPanel laptopSpec = new JPanel(new GridBagLayout());
        laptopSpec.setOpaque(false);
        GridBagConstraints lg = new GridBagConstraints();
        lg.fill = GridBagConstraints.HORIZONTAL;
        lg.insets = new Insets(4, 0, 4, 0);
        addRow(laptopSpec, lg, 0, "Processor *", txtCpu);
        addRow(laptopSpec, lg, 1, "Kapasitas RAM *", txtRam);

        specPanel.add(phoneSpec, "SMARTPHONE");
        specPanel.add(laptopSpec, "LAPTOP");
        specCards.show(specPanel, (String) cbTipe.getSelectedItem());
        cbTipe.addActionListener(e -> specCards.show(specPanel, (String) cbTipe.getSelectedItem()));

        addRow(form, gbc, 0, "Pemilik *", cbPelanggan);
        addRow(form, gbc, 1, "Tipe Perangkat *", cbTipe);
        addRow(form, gbc, 2, "Merek *", txtMerek);
        addRow(form, gbc, 3, "Model *", txtModel);
        addRow(form, gbc, 4, "Serial Number", txtSn);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        form.add(specPanel, gbc);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        footer.setBackground(ColorPalette.BG_TABLE_ALT);
        StyledButton btnBatal = new StyledButton("Batal", StyledButton.Variant.SECONDARY);
        StyledButton btnSimpan = new StyledButton("Simpan", StyledButton.Variant.PRIMARY);
        btnBatal.addActionListener(e -> dlg.dispose());
        btnSimpan.addActionListener(e -> {
            Pelanggan selPel = (Pelanggan) cbPelanggan.getSelectedItem();
            String tipe = (String) cbTipe.getSelectedItem();
            Perangkat p;
            if ("SMARTPHONE".equals(tipe)) {
                Smartphone s = existing instanceof Smartphone es ? es : new Smartphone();
                s.setImei(txtImei.getText());
                s.setUkuranLayar(txtLayar.getText());
                p = s;
            } else {
                Laptop l = existing instanceof Laptop el ? el : new Laptop();
                l.setProcessor(txtCpu.getText());
                l.setRamSize(txtRam.getText());
                p = l;
            }
            if (existing != null) {
                p.setId(existing.getId());
            }
            p.setPelangganId(selPel != null ? selPel.getId() : 0);
            p.setMerek(txtMerek.getText());
            p.setModel(txtModel.getText());
            p.setSerialNumber(txtSn.getText());

            DialogHelper.runAsync(dlg, () -> controller.save(p), saved -> {
                DialogHelper.showSuccess(dlg, "Data perangkat berhasil disimpan.");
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
        gbc.gridwidth = 1;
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
        String tipe = (String) cbFilterTipe.getSelectedItem();
        DialogHelper.runAsync(this, () -> controller.getAll(kw, tipe), list -> {
            currentList = list;
            tableModel.setRowCount(0);
            for (Perangkat p : list) {
                tableModel.addRow(new Object[]{
                    p.getId(),
                    p.getNamaPelanggan(),
                    p.getTipePerangkat(),
                    p.getMerek() + " " + p.getModel(),
                    p.getSerialNumber() != null && !p.getSerialNumber().isBlank() ? p.getSerialNumber() : "-",
                    p.getRingkasanSpesifikasi()
                });
            }
        });
    }
}
