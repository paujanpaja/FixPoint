package com.fixpoint.view;

import com.fixpoint.controller.AppContext;
import com.fixpoint.controller.TeknisiController;
import com.fixpoint.model.Teknisi;
import com.fixpoint.util.ColorPalette;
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
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * Halaman pengelolaan akun dan profil Teknisi.
 */
public class TeknisiPanel extends JPanel implements RefreshablePanel {
    private final TeknisiController controller;
    private final JTextField txtSearch = new JTextField(22);
    private final DefaultTableModel tableModel = StyledTable.createReadOnlyModel(
            new String[]{"ID", "Nama Teknisi", "Username", "Spesialisasi", "No. Telepon", "Status"});
    private final StyledTable table = new StyledTable(tableModel);
    private List<Teknisi> currentList = List.of();

    public TeknisiPanel(AppContext context) {
        this.controller = new TeknisiController(context);
        setLayout(new BorderLayout(0, 16));
        setBackground(ColorPalette.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        CardPanel card = new CardPanel(new BorderLayout(0, 14));
        card.add(createToolbar(), BorderLayout.NORTH);

        table.hideColumn(0);
        table.getColumnModel().getColumn(5).setCellRenderer(new StatusBadge());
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
        txtSearch.putClientProperty("JTextField.placeholderText", "Cari nama, username, spesialisasi...");
        StyledButton btnCari = new StyledButton("Cari", StyledButton.Variant.SECONDARY,
                IconFactory.create(IconFactory.Type.SEARCH, ColorPalette.TEXT_PRIMARY, 14));
        btnCari.addActionListener(e -> refreshData());
        txtSearch.addActionListener(e -> refreshData());
        left.add(txtSearch);
        left.add(btnCari);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        StyledButton btnTambah = new StyledButton("Tambah Teknisi", StyledButton.Variant.PRIMARY,
                IconFactory.create(IconFactory.Type.ADD, Color.WHITE, 14));
        StyledButton btnUbah = new StyledButton("Ubah", StyledButton.Variant.SECONDARY,
                IconFactory.create(IconFactory.Type.EDIT, ColorPalette.TEXT_PRIMARY, 14));
        StyledButton btnHapus = new StyledButton("Hapus", StyledButton.Variant.DANGER,
                IconFactory.create(IconFactory.Type.DELETE, Color.WHITE, 14));

        btnTambah.addActionListener(e -> openFormDialog(null));
        btnUbah.addActionListener(e -> {
            Teknisi sel = getSelected();
            if (sel == null) {
                DialogHelper.showWarning(this, "Pilih teknisi pada tabel terlebih dahulu.");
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

    private Teknisi getSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentList.size()) {
            return null;
        }
        return currentList.get(row);
    }

    private void handleDelete() {
        Teknisi sel = getSelected();
        if (sel == null) {
            DialogHelper.showWarning(this, "Pilih teknisi yang akan dihapus.");
            return;
        }
        if (!DialogHelper.confirm(this,
                "Hapus akun teknisi '" + sel.getNama() + "'?", "Konfirmasi Hapus")) {
            return;
        }
        DialogHelper.runAsync(this, () -> {
            controller.delete(sel.getId());
            return true;
        }, ok -> {
            DialogHelper.showSuccess(this, "Data teknisi berhasil dihapus.");
            refreshData();
        });
    }

    private void openFormDialog(Teknisi existing) {
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, existing == null ? "Tambah Teknisi" : "Ubah Teknisi", true);
        dlg.setSize(440, 410);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(18, 20, 12, 20));
        form.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 4, 6, 4);

        JTextField txtNama = new JTextField(existing != null ? existing.getNama() : "");
        JTextField txtUser = new JTextField(existing != null ? existing.getUsername() : "");
        JPasswordField txtPass = new JPasswordField();
        JComboBox<String> cbSpec = new JComboBox<>(new String[]{"Smartphone", "Laptop", "Smartphone & Laptop"});
        if (existing != null && existing.getSpesialisasi() != null) {
            cbSpec.setSelectedItem(existing.getSpesialisasi());
        }
        JTextField txtTelp = new JTextField(existing != null && existing.getNoTelepon() != null ? existing.getNoTelepon() : "");
        JCheckBox chkAktif = new JCheckBox("Akun Aktif", existing == null || existing.isAktif());
        chkAktif.setOpaque(false);

        addRow(form, gbc, 0, "Nama Lengkap *", txtNama);
        addRow(form, gbc, 1, "Username *", txtUser);
        addRow(form, gbc, 2, existing == null ? "Password *" : "Password Baru (opsional)", txtPass);
        addRow(form, gbc, 3, "Spesialisasi *", cbSpec);
        addRow(form, gbc, 4, "No. Telepon *", txtTelp);
        addRow(form, gbc, 5, "Status", chkAktif);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        footer.setBackground(ColorPalette.BG_TABLE_ALT);
        StyledButton btnBatal = new StyledButton("Batal", StyledButton.Variant.SECONDARY);
        StyledButton btnSimpan = new StyledButton("Simpan", StyledButton.Variant.PRIMARY);
        btnBatal.addActionListener(e -> dlg.dispose());
        btnSimpan.addActionListener(e -> {
            Teknisi t = existing != null ? existing : new Teknisi();
            t.setNama(txtNama.getText());
            t.setUsername(txtUser.getText());
            t.setSpesialisasi((String) cbSpec.getSelectedItem());
            t.setNoTelepon(txtTelp.getText());
            t.setAktif(chkAktif.isSelected());

            String pwd = new String(txtPass.getPassword());
            DialogHelper.runAsync(dlg, () -> controller.save(t, pwd), saved -> {
                DialogHelper.showSuccess(dlg, "Data teknisi berhasil disimpan.");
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
        DialogHelper.runAsync(this, () -> controller.getAll(kw), list -> {
            currentList = list;
            tableModel.setRowCount(0);
            for (Teknisi t : list) {
                tableModel.addRow(new Object[]{
                    t.getId(),
                    t.getNama(),
                    t.getUsername(),
                    t.getSpesialisasi(),
                    t.getNoTelepon(),
                    t.isAktif() ? "AKTIF" : "NONAKTIF"
                });
            }
        });
    }
}
