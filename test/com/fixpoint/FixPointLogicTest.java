package com.fixpoint;

import com.fixpoint.exception.InsufficientStockException;
import com.fixpoint.exception.ValidationException;
import com.fixpoint.model.Admin;
import com.fixpoint.model.EstimasiBiaya;
import com.fixpoint.model.Laptop;
import com.fixpoint.model.PenggunaanSparepart;
import com.fixpoint.model.Perangkat;
import com.fixpoint.model.Servis;
import com.fixpoint.model.Smartphone;
import com.fixpoint.model.Sparepart;
import com.fixpoint.model.StatusServis;
import com.fixpoint.model.Teknisi;
import com.fixpoint.util.CodeGenerator;
import com.fixpoint.util.CurrencyUtil;
import com.fixpoint.util.PasswordUtil;
import com.fixpoint.util.ValidationUtil;

/**
 * Pengujian otomatis logika domain, OOP, validasi, dan aturan bisnis FixPoint (12 skenario).
 */
public class FixPointLogicTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("=== FixPoint Automated Test Suite ===");

        test("1. Polymorphism Perangkat (Smartphone vs Laptop)", () -> {
            Perangkat hp = new Smartphone(1, 1, "Samsung", "S24", "SN1", "356789012345678", "6.8 inch");
            Perangkat laptop = new Laptop(2, 1, "ASUS", "ROG", "SN2", "Core i7", "16 GB");
            assertTrue(hp.getInfoPerangkat().contains("IMEI: 356789012345678"), "Smartphone info harus memuat IMEI");
            assertTrue(laptop.getInfoPerangkat().contains("CPU: Core i7"), "Laptop info harus memuat CPU");
            assertTrue(hp.getBiayaPemeriksaanDasar() != laptop.getBiayaPemeriksaanDasar(), "Biaya dasar harus berbeda");
            assertTrue(hp.getGaransiStandarHari() == 30 && laptop.getGaransiStandarHari() == 60, "Garansi standar berbeda");
        });

        test("2. Polymorphism Pengguna (Admin vs Teknisi)", () -> {
            Admin admin = new Admin(1, "Admin", "admin", "hash", "0812", true);
            Teknisi tek = new Teknisi(2, "Budi", "budi", "hash", "Smartphone", "0813", true);
            assertTrue(admin.getLabelAkses().contains("Administrator"), "Label Admin sesuai");
            assertTrue(tek.getLabelAkses().contains("Smartphone"), "Label Teknisi memuat spesialisasi");
        });

        test("3. Password Hashing & Verification (BCrypt)", () -> {
            String hash = PasswordUtil.hash("rahasia123");
            assertTrue(PasswordUtil.verify("rahasia123", hash), "Password valid harus cocok");
            assertTrue(!PasswordUtil.verify("salah", hash), "Password salah harus ditolak");
        });

        test("4. Validasi Input Kosong", () -> {
            assertThrows(ValidationException.class, () -> ValidationUtil.requireNonEmpty("   ", "Nama"));
        });

        test("5. Validasi Nomor Telepon", () -> {
            ValidationUtil.validatePhone("081234567890", "No. Telp");
            assertThrows(ValidationException.class, () -> ValidationUtil.validatePhone("abc", "No. Telp"));
        });

        test("6. Validasi Format Email Opsional", () -> {
            ValidationUtil.validateOptionalEmail("");
            ValidationUtil.validateOptionalEmail("user@fixpoint.id");
            assertThrows(ValidationException.class, () -> ValidationUtil.validateOptionalEmail("email-salah"));
        });

        test("7. Generator Kode Servis Unik", () -> {
            String k1 = CodeGenerator.generateKodeServis(1);
            String k2 = CodeGenerator.generateKodeServis(2);
            assertTrue(k1.startsWith("SRV-") && k1.endsWith("-0001"), "Format kode servis sesuai: " + k1);
            assertTrue(!k1.equals(k2), "Kode servis harus unik");
        });

        test("8. Pengurangan Stok Sparepart Berhasil", () -> {
            Sparepart sp = new Sparepart(1, "Baterai", "Baterai", 350000, 10, 3);
            sp.kurangiStok(4);
            assertTrue(sp.getStok() == 6, "Stok harus berkurang menjadi 6");
            assertTrue(!sp.isStokMenipis(), "Stok 6 > min 3 belum menipis");
            sp.kurangiStok(3);
            assertTrue(sp.isStokMenipis(), "Stok 3 <= min 3 harus menipis");
        });

        test("9. Pengurangan Stok Melebihi Tersedia Ditolak", () -> {
            Sparepart sp = new Sparepart(1, "LCD", "LCD", 2000000, 2, 1);
            assertThrows(InsufficientStockException.class, () -> sp.kurangiStok(5));
        });

        test("10. Perhitungan Estimasi Biaya & Total Tagihan Servis", () -> {
            Servis servis = new Servis();
            servis.setKodeServis("SRV-20261127-0001");
            EstimasiBiaya eb = new EstimasiBiaya(1, 1, 150000, 350000, "DISETUJUI", "OK");
            servis.setEstimasiBiaya(eb);
            assertTrue(eb.getTotalBiaya() == 500000, "Total estimasi harus 500000");

            Sparepart sp = new Sparepart(1, "Baterai", "Baterai", 350000, 5, 2);
            servis.getDaftarSparepart().add(new PenggunaanSparepart(1, sp, 1));
            assertTrue(servis.hitungTotalTagihanAktual() == 500000, "Tagihan aktual 150k + 350k = 500k");
        });

        test("11. Pencarian Searchable pada Model", () -> {
            Smartphone hp = new Smartphone(1, 1, "Apple", "iPhone 15", "SN-1", "9988776655", "6.1");
            assertTrue(hp.matchesKeyword("iphone"), "Harus cocok model");
            assertTrue(hp.matchesKeyword("998877"), "Harus cocok IMEI");
            assertTrue(!hp.matchesKeyword("xiaomi"), "Tidak boleh cocok merek lain");
        });

        test("12. Format Rupiah & StatusServis Enum", () -> {
            String rp = CurrencyUtil.formatRupiah(1500000);
            assertTrue(rp.contains("1.500.000"), "Format Rupiah: " + rp);
            assertTrue(StatusServis.fromDb("MENUNGGU_PERSETUJUAN") == StatusServis.MENUNGGU_PERSETUJUAN, "Enum mapping valid");
        });

        test("13. Estimasi Menolak Biaya Tak Valid", () -> {
            EstimasiBiaya eb = new EstimasiBiaya();
            assertThrows(ValidationException.class, () -> eb.setBiayaJasa(-1));
            assertThrows(ValidationException.class, () -> eb.setBiayaSparepart(Double.NaN));
            assertThrows(ValidationException.class, () -> eb.setBiayaJasa(Double.POSITIVE_INFINITY));
        });

        test("14. Estimasi Nol dan Perubahan Komponen", () -> {
            EstimasiBiaya eb = new EstimasiBiaya();
            eb.setBiayaJasa(0);
            eb.setBiayaSparepart(0);
            assertTrue(eb.getTotalBiaya() == 0, "Estimasi nol harus tetap dapat dihitung");

            eb.setBiayaJasa(125000);
            eb.setBiayaSparepart(275000);
            assertTrue(eb.getTotalBiaya() == 400000, "Total estimasi harus diperbarui otomatis");
        });

        test("15. Penggunaan Sparepart Menolak Jumlah Tak Valid", () -> {
            Sparepart sp = new Sparepart(1, "LCD", "LCD", 2000000, 5, 1);
            assertThrows(ValidationException.class, () -> new PenggunaanSparepart(1, sp, 0));
            assertThrows(ValidationException.class, () -> new PenggunaanSparepart(1, sp, -2));
        });

        test("16. Penambahan Stok Sparepart Berhasil dan Gagal", () -> {
            Sparepart sp = new Sparepart(1, "Baterai", "Baterai", 350000, 4, 2);
            sp.tambahStok(3);
            assertTrue(sp.getStok() == 7, "Penambahan stok harus menambah menjadi 7");
            assertThrows(ValidationException.class, () -> sp.tambahStok(0));
        });

        test("17. Pembayaran Menolak Jumlah dan Metode Tak Valid", () -> {
            assertThrows(ValidationException.class, () ->
                    ValidationUtil.validateFiniteAmount(-1, "Jumlah bayar", false));
            assertThrows(ValidationException.class, () ->
                    ValidationUtil.validateFiniteAmount(Double.NaN, "Jumlah bayar", false));
        });

        test("18. Total Tagihan Menggunakan Sparepart Aktual", () -> {
            Servis servis = new Servis();
            EstimasiBiaya eb = new EstimasiBiaya(1, 1, 150000, 300000, "DISETUJUI", "OK");
            servis.setEstimasiBiaya(eb);

            Sparepart lcd = new Sparepart(1, "LCD", "LCD", 275000, 5, 1);
            Sparepart baterai = new Sparepart(2, "Baterai", "Baterai", 100000, 5, 1);
            servis.getDaftarSparepart().add(new PenggunaanSparepart(1, lcd, 1));
            servis.getDaftarSparepart().add(new PenggunaanSparepart(1, baterai, 2));

            assertTrue(servis.hitungTotalSparepartTerpakai() == 475000,
                    "Total sparepart aktual harus 475000");
            assertTrue(servis.hitungTotalTagihanAktual() == 625000,
                    "Tagihan aktual harus jasa ditambah sparepart aktual");
        });

        test("19. Subtotal Sparepart Diperbarui Otomatis", () -> {
            PenggunaanSparepart usage = new PenggunaanSparepart();
            usage.setJumlah(3);
            usage.setHargaSatuan(75000);
            assertTrue(usage.getSubtotal() == 225000, "Subtotal harus 3 x 75000");
        });

        test("20. Pembayaran Menolak Jumlah Bayar Kurang dari Nol", () -> {
            assertThrows(IllegalArgumentException.class, () -> new com.fixpoint.model.Pembayaran(0, "TUNAI", 100000));
            assertThrows(ValidationException.class, () -> new com.fixpoint.model.Pembayaran(1, "", 100000));
            assertThrows(ValidationException.class, () -> new com.fixpoint.model.Pembayaran(1, "TUNAI", 0));
        });

        test("21. Tagihan Servis Selesai Tanpa Sparepart Terpakai (Berhasil)", () -> {
            Servis servis = new Servis();
            // Estimasi awal jasa 100rb + sparepart 250rb = 350rb
            EstimasiBiaya eb = new EstimasiBiaya(1, 1, 100000, 250000, "DISETUJUI", "OK");
            servis.setEstimasiBiaya(eb);
            // Ternyata saat diperbaiki tidak ada sparepart yang dipakai, lalu servis SELESAI
            servis.setStatus(StatusServis.SELESAI);
            assertTrue(servis.hitungTotalTagihanAktual() == 100000,
                    "Tagihan servis selesai tanpa pemakaian sparepart harus hanya biaya jasa (100000)");
        });

        test("22. Pembayaran Normalisasi Huruf & Kembalian (Berhasil)", () -> {
            com.fixpoint.model.Pembayaran p = new com.fixpoint.model.Pembayaran(1, "  qris  ", 250000);
            assertTrue("QRIS".equals(p.getMetodeBayar()), "Metode bayar harus dinormalisasi menjadi QRIS");
            assertTrue(p.getJumlahBayar() == 250000, "Jumlah bayar harus 250000");
        });

        test("23. Pembayaran Metode Tidak Terdaftar Ditolak (Gagal)", () -> {
            assertThrows(ValidationException.class, () ->
                    new com.fixpoint.model.Pembayaran(1, "KREDIT_HUTANG", 150000));
        });

        test("24. Validasi Pembayaran Kurang dari Tagihan (Gagal)", () -> {
            Servis servis = new Servis();
            servis.setStatus(StatusServis.SELESAI);
            servis.setEstimasiBiaya(new EstimasiBiaya(1, 1, 150000, 100000, "DISETUJUI", "OK"));
            double tagihan = servis.hitungTotalTagihanAktual(); // 150.000 (hanya jasa karena tidak ada part dipakai)
            double bayarKurang = 100000;
            assertTrue(bayarKurang < tagihan, "Simulasi pembayaran kurang dari tagihan harus terdeteksi");
        });

        test("25. Simulasi Pengembalian Stok Sparepart Saat Batal (Berhasil)", () -> {
            Sparepart sp = new Sparepart(1, "Konektor Cas", "Konektor", 75000, 5, 2);
            sp.kurangiStok(2); // Dipakai saat perbaikan -> sisa 3
            assertTrue(sp.getStok() == 3, "Stok berkurang menjadi 3");
            sp.tambahStok(2); // Dikembalikan saat servis dibatalkan -> kembali 5
            assertTrue(sp.getStok() == 5, "Stok harus kembali menjadi 5 setelah restock");
        });

        System.out.println("=====================================");
        System.out.println("Total Passed: " + passed + " | Failed: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
        
    }

    private static void test(String name, Runnable body) {
        try {
            body.run();
            passed++;
            System.out.println("[PASS] " + name);
        } catch (Throwable t) {
            failed++;
            System.out.println("[FAIL] " + name + " -> " + t.getMessage());
        }
    }

    private static void assertTrue(boolean cond, String msg) {
        if (!cond) {
            throw new AssertionError(msg);
        }
    }

    private static void assertThrows(Class<? extends Throwable> exType, Runnable action) {
        try {
            action.run();
        } catch (Throwable t) {
            if (exType.isInstance(t)) {
                return;
            }
            throw new AssertionError("Expected " + exType.getSimpleName() + " but got " + t.getClass().getSimpleName());
        }
        throw new AssertionError("Expected " + exType.getSimpleName() + " to be thrown");
    }
}
