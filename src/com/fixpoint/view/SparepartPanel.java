package com.fixpoint.view;

import com.fixpoint.controller.AppContext;
import com.fixpoint.controller.SparepartController;
import com.fixpoint.model.Sparepart;
import com.fixpoint.util.ColorPalette;
import com.fixpoint.util.CurrencyUtil;
import com.fixpoint.util.IconFactory;
import com.fixpoint.util.ValidationUtil;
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
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * Halaman pengelolaan stok Sparepart (Admin dapat CRUD penuh, Teknisi dapat memantau).
 */
public class SparepartPanel extends JPanel implements RefreshablePanel {
    private final SparepartController controller;
    private final AppContext context;
    private final JTextField txtSearch = new JTextField(20);
    private final JCheckBox chkLowStock = new JCheckBox("Hanya Stok Menipis");
    private final DefaultTableModel tableModel = StyledTable.createReadOnlyModel(
            new String[]{"ID", "Nama Sparepart", "Kategori", "Harga Satuan", "Stok", "Stok Min", "Kondisi"});
    private final StyledTable table = new StyledTable(tableModel);
    private List<Sparepart> currentList = List.of();

    public SparepartPanel(AppContext context) {
        this.context = context;
        this.controller = new SparepartController(context);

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
        txtSearch.putClientProperty("JTextField.placeholderText", "Cari nama atau kategori sparepart...");
        chkLowStock.setOpaque(false);
        chkLowStock.setFont(ColorPalette.FONT_BODY);
        chkLowStock.addActionListener(e -> refreshData());

        StyledButton btnCari = new StyledButton("Cari", StyledButton.Variant.SECONDARY,
                IconFactory.create(IconFactory.Type.SEARCH, ColorPalette.TEXT_PRIMARY, 14));
        btnCari.addActionListener(e -> refreshData());
        txtSearch.addActionListener(e -> refreshData());

        left.add(txtSearch);
        left.add(chkLowStock);
        left.add(btnCari);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);

        boolean isAdmin = context.getAuthService().isAdmin();
        if (isAdmin) {
            StyledButton btnTambah = new StyledButton("Tambah Sparepart", StyledButton.Variant.PRIMARY,
                    IconFactory.create(IconFactory.Type.ADD, Color.WHITE, 14));
            StyledButton btnUbah = new StyledButton("Ubah", StyledButton.Variant.SECONDARY,
                    IconFactory.create(IconFactory.Type.EDIT, ColorPalette.TEXT_PRIMARY, 14));
            StyledButton btnHapus = new StyledButton("Hapus", StyledButton.Variant.DANGER,
                    IconFactory.create(IconFactory.Type.DELETE, Color.WHITE, 14));

            btnTambah.addActionListener(e -> openFormDialog(null));
            btnUbah.addActionListener(e -> {
                Sparepart sel = getSelected();
                if (sel == null) {
                    DialogHelper.showWarning(this, "Pilih sparepart pada tabel terlebih dahulu.");
                    return;
                }
                openFormDialog(sel);
            });
            btnHapus.addActionListener(e -> handleDelete());

            right.add(btnTambah);
            right.add(btnUbah);
            right.add(btnHapus);
        } else {
            StyledButton btnRefresh = new StyledButton("Muat Ulang", StyledButton.Variant.SECONDARY,
                    IconFactory.create(IconFactory.Type.REFRESH, ColorPalette.TEXT_PRIMARY, 14));
            btnRefresh.addActionListener(e -> refreshData());
            right.add(btnRefresh);
        }

        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private Sparepart getSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentList.size()) {
            return null;
        }
        return currentList.get(row);
    }

    private void handleDelete() {
        Sparepart sel = getSelected();
        if (sel == null) {
            DialogHelper.showWarning(this, "Pilih sparepart yang akan dihapus.");
            return;
        }
        if (!DialogHelper.confirm(this,
                "Hapus sparepart '" + sel.getNama() + "'?", "Konfirmasi Hapus")) {
            return;
        }
        DialogHelper.runAsync(this, () -> {
            controller.delete(sel.getId());
            return true;
        }, ok -> {
            DialogHelper.showSuccess(this, "Data sparepart berhasil dihapus.");
            refreshData();
        });
    }

    private void openFormDialog(Sparepart existing) {
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, existing == null ? "Tambah Sparepart" : "Ubah Sparepart", true);
        dlg.setSize(440, 360);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(18, 20, 12, 20));
        form.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 4, 6, 4);

        JTextField txtNama = new JTextField(existing != null ? existing.getNama() : "");
        JComboBox<String> cbKategori = new JComboBox<>(new String[]{
            "LCD", "Baterai", "Keyboard", "Storage", "RAM", "Charger", "Konektor", "Lainnya"
        });
        cbKategori.setEditable(true);
        if (existing != null && existing.getKategori() != null) {
            cbKategori.setSelectedItem(existing.getKategori());
        }
        JTextField txtHarga = new JTextField(existing != null ? String.valueOf((long) existing.getHargaSatuan()) : "");
        JTextField txtStok = new JTextField(existing != null ? String.valueOf(existing.getStok()) : "0");
        JTextField txtMin = new JTextField(existing != null ? String.valueOf(existing.getStokMinimum()) : "5");

        addRow(form, gbc, 0, "Nama Sparepart *", txtNama);
        addRow(form, gbc, 1, "Kategori *", cbKategori);
        addRow(form, gbc, 2, "Harga Satuan (Rp) *", txtHarga);
        addRow(form, gbc, 3, "Stok Saat Ini *", txtStok);
        addRow(form, gbc, 4, "Stok Minimum *", txtMin);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        footer.setBackground(ColorPalette.BG_TABLE_ALT);
        StyledButton btnBatal = new StyledButton("Batal", StyledButton.Variant.SECONDARY);
        StyledButton btnSimpan = new StyledButton("Simpan", StyledButton.Variant.PRIMARY);
        btnBatal.addActionListener(e -> dlg.dispose());
        btnSimpan.addActionListener(e -> {
            try {
                double harga = ValidationUtil.parsePositiveDouble(txtHarga.getText(), "Harga satuan", false);
                int stok = ValidationUtil.parsePositiveInt(txtStok.getText(), "Stok", true);
                int stokMin = ValidationUtil.parsePositiveInt(txtMin.getText(), "Stok minimum", true);

                Sparepart sp = existing != null ? existing : new Sparepart();
                sp.setNama(txtNama.getText());
                sp.setKategori(cbKategori.getSelectedItem() != null ? cbKategori.getSelectedItem().toString() : "");
                sp.setHargaSatuan(harga);
                sp.setStok(stok);
                sp.setStokMinimum(stokMin);

                DialogHelper.runAsync(dlg, () -> controller.save(sp), saved -> {
                    DialogHelper.showSuccess(dlg, "Data sparepart berhasil disimpan.");
                    dlg.dispose();
                    refreshData();
                });
            } catch (Exception ex) {
                DialogHelper.showError(dlg, ex.getMessage());
            }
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
        gbc.weightx = 0.38;
        JLabel lbl = new JLabel(label);
        lbl.setFont(ColorPalette.FONT_BODY_BOLD);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.62;
        panel.add(comp, gbc);
    }

    @Override
    public void refreshData() {
        String kw = txtSearch.getText();
        boolean low = chkLowStock.isSelected();
        DialogHelper.runAsync(this, () -> controller.getAll(kw, low), list -> {
            currentList = list;
            tableModel.setRowCount(0);
            for (Sparepart sp : list) {
                tableModel.addRow(new Object[]{
                    sp.getId(),
                    sp.getNama(),
                    sp.getKategori(),
                    CurrencyUtil.formatRupiah(sp.getHargaSatuan()),
                    sp.getStok(),
                    sp.getStokMinimum(),
                    sp.isStokMenipis() ? "STOK MENIPIS" : "AKTIF"
                });
            }
        });
    }
}
