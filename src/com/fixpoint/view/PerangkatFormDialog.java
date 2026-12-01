package com.fixpoint.view;

import com.fixpoint.controller.PerangkatController;
import com.fixpoint.model.Laptop;
import com.fixpoint.model.Pelanggan;
import com.fixpoint.model.Perangkat;
import com.fixpoint.model.Smartphone;
import com.fixpoint.util.ColorPalette;
import com.fixpoint.util.CurrencyUtil;
import com.fixpoint.view.components.DialogHelper;
import com.fixpoint.view.components.FormHelper;
import com.fixpoint.view.components.StyledButton;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Dialog form terpadu untuk menambah atau mengubah data Perangkat (Smartphone & Laptop).
 */
public class PerangkatFormDialog extends JDialog {
    private final PerangkatController controller;
    private final Perangkat existing;
    private final Consumer<Perangkat> onSaved;

    private final JComboBox<Pelanggan> cbPelanggan = new JComboBox<>();
    private final JComboBox<String> cbTipe = new JComboBox<>(new String[]{"SMARTPHONE", "LAPTOP"});
    private final JTextField txtMerek = new JTextField();
    private final JTextField txtModel = new JTextField();
    private final JTextField txtSn = new JTextField();

    private final JTextField txtImei = new JTextField();
    private final JTextField txtLayar = new JTextField();
    private final JTextField txtCpu = new JTextField();
    private final JTextField txtRam = new JTextField();

    private final JLabel lblSpecHint = new JLabel();
    private final JLabel lblError = FormHelper.createErrorBanner();
    private final StyledButton btnSimpan = new StyledButton("Simpan Perangkat", StyledButton.Variant.PRIMARY);

    public PerangkatFormDialog(Frame owner, PerangkatController controller,
                               List<Pelanggan> pelangganList, Perangkat existing,
                               Integer preselectedPelangganId, Consumer<Perangkat> onSaved) {
        super(owner, existing == null ? "Tambah Perangkat" : "Ubah Perangkat", true);
        this.controller = controller;
        this.existing = existing;
        this.onSaved = onSaved;

        setLayout(new BorderLayout());
        setMinimumSize(new Dimension(520, 480));
        setResizable(false);

        add(FormHelper.createDialogHeader(
                existing == null ? "Tambah Data Perangkat" : "Ubah Data Perangkat",
                "Pilih pemilik, tipe perangkat, dan lengkapi spesifikasi teknis"), BorderLayout.NORTH);

        initFields(pelangganList, preselectedPelangganId);
        add(buildFormPanel(), BorderLayout.CENTER);

        StyledButton btnBatal = new StyledButton("Batal", StyledButton.Variant.SECONDARY);
        btnBatal.addActionListener(e -> dispose());
        btnSimpan.addActionListener(e -> handleSave());
        add(FormHelper.createDialogFooter(btnBatal, btnSimpan), BorderLayout.SOUTH);

        pack();
        setSize(540, Math.max(getHeight(), 520));
        setLocationRelativeTo(owner);
    }

    private void initFields(List<Pelanggan> pelangganList, Integer preselectedPelangganId) {
        for (Pelanggan pel : pelangganList) {
            cbPelanggan.addItem(pel);
        }
        Integer targetPelId = existing != null ? Integer.valueOf(existing.getPelangganId()) : preselectedPelangganId;
        if (targetPelId != null) {
            for (int i = 0; i < pelangganList.size(); i++) {
                if (pelangganList.get(i).getId() == targetPelId) {
                    cbPelanggan.setSelectedIndex(i);
                    break;
                }
            }
        }
        if (preselectedPelangganId != null && existing == null) {
            cbPelanggan.setEnabled(false);
        }

        if (existing != null) {
            cbTipe.setSelectedItem(existing.getTipePerangkat());
            cbTipe.setEnabled(false);
        }

        FormHelper.styleComboBox(cbPelanggan);
        FormHelper.styleComboBox(cbTipe);
        FormHelper.styleTextField(txtMerek, "Contoh: Samsung, Apple, ASUS");
        FormHelper.styleTextField(txtModel, "Contoh: Galaxy S24, ThinkPad X1");
        FormHelper.styleTextField(txtSn, "Opsional — nomor seri pabrikan");
        FormHelper.styleTextField(txtImei, "Wajib diisi (contoh: 356789012345678)");
        FormHelper.styleTextField(txtLayar, "Opsional (contoh: 6.7 inch AMOLED)");
        FormHelper.styleTextField(txtCpu, "Wajib diisi (contoh: Intel Core i7)");
        FormHelper.styleTextField(txtRam, "Wajib diisi (contoh: 16 GB DDR5)");

        if (existing != null) {
            txtMerek.setText(existing.getMerek());
            txtModel.setText(existing.getModel());
            txtSn.setText(existing.getSerialNumber() != null ? existing.getSerialNumber() : "");
            if (existing instanceof Smartphone s) {
                txtImei.setText(s.getImei() != null ? s.getImei() : "");
                txtLayar.setText(s.getUkuranLayar() != null ? s.getUkuranLayar() : "");
            } else if (existing instanceof Laptop l) {
                txtCpu.setText(l.getProcessor() != null ? l.getProcessor() : "");
                txtRam.setText(l.getRamSize() != null ? l.getRamSize() : "");
            }
        }
    }

    private JPanel buildFormPanel() {
        JPanel form = FormHelper.createFormContainer();
        GridBagConstraints gbc = FormHelper.createFormConstraints();

        CardLayout specCards = new CardLayout();
        JPanel specPanel = new JPanel(specCards);
        specPanel.setOpaque(false);

        JPanel phoneSpec = new JPanel(new GridBagLayout());
        phoneSpec.setOpaque(false);
        GridBagConstraints sg = FormHelper.createFormConstraints();
        FormHelper.addFormRow(phoneSpec, sg, 0, "IMEI *", txtImei);
        FormHelper.addFormRow(phoneSpec, sg, 1, "Ukuran Layar", txtLayar);

        JPanel laptopSpec = new JPanel(new GridBagLayout());
        laptopSpec.setOpaque(false);
        GridBagConstraints lg = FormHelper.createFormConstraints();
        FormHelper.addFormRow(laptopSpec, lg, 0, "Processor *", txtCpu);
        FormHelper.addFormRow(laptopSpec, lg, 1, "Kapasitas RAM *", txtRam);

        specPanel.add(phoneSpec, "SMARTPHONE");
        specPanel.add(laptopSpec, "LAPTOP");

        lblSpecHint.setFont(ColorPalette.FONT_SMALL_BOLD);
        lblSpecHint.setForeground(ColorPalette.ACCENT);
        lblSpecHint.setBackground(ColorPalette.ACCENT_SOFT);
        lblSpecHint.setOpaque(true);
        lblSpecHint.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xBF, 0xDB, 0xFE)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        Runnable updateTypeView = () -> {
            String tipe = (String) cbTipe.getSelectedItem();
            specCards.show(specPanel, tipe);
            Perangkat sample = "LAPTOP".equals(tipe) ? new Laptop() : new Smartphone();
            lblSpecHint.setText(String.format("%s  •  Biaya Periksa Dasar: %s  •  Garansi Standar: %d hari",
                    "LAPTOP".equals(tipe) ? "Laptop" : "Smartphone",
                    CurrencyUtil.formatRupiah(sample.getBiayaPemeriksaanDasar()),
                    sample.getGaransiStandarHari()));
            clearValidationVisuals();
        };
        cbTipe.addActionListener(e -> updateTypeView.run());
        updateTypeView.run();

        FormHelper.addFormRow(form, gbc, 0, "Pemilik *", cbPelanggan);
        FormHelper.addFormRow(form, gbc, 1, "Tipe Perangkat *", cbTipe);
        FormHelper.addFormRow(form, gbc, 2, "Merek *", txtMerek);
        FormHelper.addFormRow(form, gbc, 3, "Model *", txtModel);
        FormHelper.addFormRow(form, gbc, 4, "Serial Number", txtSn);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 0, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        form.add(specPanel, gbc);

        gbc.gridy = 6;
        gbc.insets = new Insets(10, 0, 0, 0);
        form.add(lblSpecHint, gbc);

        gbc.gridy = 7;
        gbc.insets = new Insets(10, 0, 0, 0);
        form.add(lblError, gbc);

        return form;
    }

    private void clearValidationVisuals() {
        FormHelper.clearBannerError(lblError);
        FormHelper.setFieldError(cbPelanggan, false);
        FormHelper.setFieldError(txtMerek, false);
        FormHelper.setFieldError(txtModel, false);
        FormHelper.setFieldError(txtImei, false);
        FormHelper.setFieldError(txtCpu, false);
        FormHelper.setFieldError(txtRam, false);
    }

    private void handleSave() {
        clearValidationVisuals();

        Pelanggan selPel = (Pelanggan) cbPelanggan.getSelectedItem();
        if (selPel == null) {
            FormHelper.setFieldError(cbPelanggan, true);
            FormHelper.showBannerError(lblError, "Pemilik perangkat (Pelanggan) wajib dipilih.");
            cbPelanggan.requestFocusInWindow();
            return;
        }
        String merek = txtMerek.getText().trim();
        if (merek.isEmpty()) {
            FormHelper.setFieldError(txtMerek, true);
            FormHelper.showBannerError(lblError, "Merek perangkat wajib diisi.");
            txtMerek.requestFocusInWindow();
            return;
        }
        String model = txtModel.getText().trim();
        if (model.isEmpty()) {
            FormHelper.setFieldError(txtModel, true);
            FormHelper.showBannerError(lblError, "Model perangkat wajib diisi.");
            txtModel.requestFocusInWindow();
            return;
        }

        String tipe = (String) cbTipe.getSelectedItem();
        Perangkat perangkat;
        if ("SMARTPHONE".equals(tipe)) {
            String imei = txtImei.getText().trim();
            if (imei.isEmpty()) {
                FormHelper.setFieldError(txtImei, true);
                FormHelper.showBannerError(lblError, "IMEI Smartphone wajib diisi.");
                txtImei.requestFocusInWindow();
                return;
            }
            Smartphone s = existing instanceof Smartphone es ? es : new Smartphone();
            s.setImei(imei);
            s.setUkuranLayar(txtLayar.getText().trim());
            perangkat = s;
        } else {
            String cpu = txtCpu.getText().trim();
            if (cpu.isEmpty()) {
                FormHelper.setFieldError(txtCpu, true);
                FormHelper.showBannerError(lblError, "Processor Laptop wajib diisi.");
                txtCpu.requestFocusInWindow();
                return;
            }
            String ram = txtRam.getText().trim();
            if (ram.isEmpty()) {
                FormHelper.setFieldError(txtRam, true);
                FormHelper.showBannerError(lblError, "Kapasitas RAM Laptop wajib diisi.");
                txtRam.requestFocusInWindow();
                return;
            }
            Laptop l = existing instanceof Laptop el ? el : new Laptop();
            l.setProcessor(cpu);
            l.setRamSize(ram);
            perangkat = l;
        }

        if (existing != null) {
            perangkat.setId(existing.getId());
        }
        perangkat.setPelangganId(selPel.getId());
        perangkat.setMerek(merek);
        perangkat.setModel(model);
        perangkat.setSerialNumber(txtSn.getText().trim());

        DialogHelper.runAsync(this, () -> controller.save(perangkat), saved -> {
            DialogHelper.showSuccess(this, "Data perangkat berhasil disimpan.");
            dispose();
            if (onSaved != null) {
                onSaved.accept(saved);
            }
        });
    }
}
