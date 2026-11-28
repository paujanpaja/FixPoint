package com.fixpoint.view;

import com.fixpoint.controller.AppContext;
import com.fixpoint.controller.PelangganController;
import com.fixpoint.model.Pelanggan;
import com.fixpoint.util.ColorPalette;
import com.fixpoint.util.DateUtil;
import com.fixpoint.util.IconFactory;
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
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * Halaman pengelolaan data Pelanggan (CRUD).
 */
public class PelangganPanel extends JPanel implements RefreshablePanel {
    private final PelangganController controller;
    private final JTextField txtSearch = new JTextField(22);
    private final DefaultTableModel tableModel = StyledTable.createReadOnlyModel(
            new String[]{"ID", "Nama Lengkap", "No. Telepon", "Email", "Alamat", "Tgl Daftar"});
    private final StyledTable table = new StyledTable(tableModel);
    private List<Pelanggan> currentList = List.of();

    public PelangganPanel(AppContext context) {
        this.controller = new PelangganController(context);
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
        txtSearch.setPreferredSize(new Dimension(240, 36));
        txtSearch.putClientProperty("JTextField.placeholderText", "Cari nama, telepon, atau email...");
        StyledButton btnCari = new StyledButton("Cari", StyledButton.Variant.SECONDARY,
                IconFactory.create(IconFactory.Type.SEARCH, ColorPalette.TEXT_PRIMARY, 14));
        btnCari.addActionListener(e -> refreshData());
        txtSearch.addActionListener(e -> refreshData());
        left.add(txtSearch);
        left.add(btnCari);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        StyledButton btnTambah = new StyledButton("Tambah Pelanggan", StyledButton.Variant.PRIMARY,
                IconFactory.create(IconFactory.Type.ADD, Color.WHITE, 14));
        StyledButton btnUbah = new StyledButton("Ubah", StyledButton.Variant.SECONDARY,
                IconFactory.create(IconFactory.Type.EDIT, ColorPalette.TEXT_PRIMARY, 14));
        StyledButton btnHapus = new StyledButton("Hapus", StyledButton.Variant.DANGER,
                IconFactory.create(IconFactory.Type.DELETE, Color.WHITE, 14));

        btnTambah.addActionListener(e -> openFormDialog(null));
        btnUbah.addActionListener(e -> {
            Pelanggan selected = getSelected();
            if (selected == null) {
                DialogHelper.showWarning(this, "Pilih pelanggan pada tabel terlebih dahulu.");
                return;
            }
            openFormDialog(selected);
        });
        btnHapus.addActionListener(e -> handleDelete());

        right.add(btnTambah);
        right.add(btnUbah);
        right.add(btnHapus);

        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private Pelanggan getSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentList.size()) {
            return null;
        }
        return currentList.get(row);
    }

    private void handleDelete() {
        Pelanggan selected = getSelected();
        if (selected == null) {
            DialogHelper.showWarning(this, "Pilih pelanggan yang akan dihapus.");
            return;
        }
        if (!DialogHelper.confirm(this,
                "Hapus data pelanggan '" + selected.getNama() + "'?", "Konfirmasi Hapus")) {
            return;
        }
        DialogHelper.runAsync(this, () -> {
            controller.delete(selected.getId());
            return true;
        }, ok -> {
            DialogHelper.showSuccess(this, "Data pelanggan berhasil dihapus.");
            refreshData();
        });
    }

    private void openFormDialog(Pelanggan existing) {
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, existing == null ? "Tambah Pelanggan" : "Ubah Pelanggan", true);
        dlg.setSize(440, 380);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(18, 20, 12, 20));
        form.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 4, 6, 4);

        JTextField txtNama = new JTextField(existing != null ? existing.getNama() : "", 22);
        JTextField txtTelp = new JTextField(existing != null ? existing.getNoTelepon() : "", 22);
        JTextField txtEmail = new JTextField(existing != null && existing.getEmail() != null ? existing.getEmail() : "", 22);
        JTextArea txtAlamat = new JTextArea(existing != null && existing.getAlamat() != null ? existing.getAlamat() : "", 3, 22);
        txtAlamat.setLineWrap(true);
        txtAlamat.setWrapStyleWord(true);

        addRow(form, gbc, 0, "Nama Lengkap *", txtNama);
        addRow(form, gbc, 1, "No. Telepon *", txtTelp);
        addRow(form, gbc, 2, "Email", txtEmail);
        addRow(form, gbc, 3, "Alamat", new JScrollPane(txtAlamat));

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        footer.setBackground(ColorPalette.BG_TABLE_ALT);
        StyledButton btnBatal = new StyledButton("Batal", StyledButton.Variant.SECONDARY);
        StyledButton btnSimpan = new StyledButton("Simpan", StyledButton.Variant.PRIMARY);
        btnBatal.addActionListener(e -> dlg.dispose());
        btnSimpan.addActionListener(e -> {
            Pelanggan p = existing != null ? existing : new Pelanggan();
            p.setNama(txtNama.getText());
            p.setNoTelepon(txtTelp.getText());
            p.setEmail(txtEmail.getText());
            p.setAlamat(txtAlamat.getText());

            DialogHelper.runAsync(dlg, () -> controller.save(p), saved -> {
                DialogHelper.showSuccess(dlg, "Data pelanggan berhasil disimpan.");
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
        gbc.weightx = 0.3;
        JLabel lbl = new JLabel(label);
        lbl.setFont(ColorPalette.FONT_BODY_BOLD);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        panel.add(comp, gbc);
    }

    @Override
    public void refreshData() {
        String kw = txtSearch.getText();
        DialogHelper.runAsync(this, () -> controller.getAll(kw), list -> {
            currentList = list;
            tableModel.setRowCount(0);
            for (Pelanggan p : list) {
                tableModel.addRow(new Object[]{
                    p.getId(),
                    p.getNama(),
                    p.getNoTelepon(),
                    p.getEmail() != null && !p.getEmail().isBlank() ? p.getEmail() : "-",
                    p.getAlamat() != null && !p.getAlamat().isBlank() ? p.getAlamat() : "-",
                    DateUtil.formatDate(p.getTanggalDaftar() != null ? p.getTanggalDaftar().toLocalDate() : null)
                });
            }
        });
    }
}
