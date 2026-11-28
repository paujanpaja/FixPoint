# FixPoint

FixPoint adalah aplikasi desktop untuk membantu pengelolaan servis dan perbaikan perangkat. Aplikasi dibuat dengan Java Swing dan MySQL, dengan antarmuka berbahasa Indonesia.

## Fitur

- Mengelola data pelanggan dan perangkat (smartphone dan laptop).
- Mencatat servis, diagnosis, estimasi biaya, dan status pengerjaan.
- Mengelola teknisi, sparepart, stok, dan penggunaan sparepart.
- Mencatat pembayaran dan melihat riwayat servis.
- Login dengan peran administrator dan teknisi.

## Teknologi

- Java 21
- Java Swing
- MySQL
- Apache Ant (struktur proyek NetBeans)
- FlatLaf dan jBCrypt

## Persiapan

1. Pasang JDK 21 dan Apache NetBeans.
2. Pasang MySQL, misalnya melalui Laragon, lalu jalankan servicenya.
3. Impor file [`sql/fixpoint_db.sql`](sql/fixpoint_db.sql) ke server MySQL menggunakan HeidiSQL, phpMyAdmin, atau client MySQL lainnya.

> **Peringatan:** Skrip SQL menghapus database `fixpoint_db` yang sudah ada sebelum membuat ulang database dan data contoh. Cadangkan data terlebih dahulu jika database tersebut sudah digunakan.

Koneksi database saat ini diatur di `src/com/fixpoint/config/DatabaseConnection.java`:

- Host: `localhost`
- Port: `3306`
- Database: `fixpoint_db`
- Username: `root`
- Password: kosong

Sesuaikan nilai tersebut dengan konfigurasi MySQL lokal sebelum menjalankan aplikasi jika berbeda.

## Menjalankan aplikasi

1. Buka Apache NetBeans, pilih **File > Open Project**, lalu pilih folder proyek FixPoint yang berisi `nbproject`.
2. Pastikan project menggunakan JDK 21.
3. Pilih **Run > Clean and Build Project**.
4. Setelah build berhasil, pilih **Run > Run Project** (atau tekan **F6**).

NetBeans akan menjalankan kelas utama `com.fixpoint.Main`. File dependensi yang diperlukan sudah tersedia di folder `lib`.

## Akun demo

Setelah mengimpor skrip database, gunakan salah satu akun contoh berikut:

| Peran | Username | Password |
|---|---|---|
| Administrator | `admin` | `admin123` |
| Teknisi | `budi` atau `rina` | `teknisi123` |

Akun ini hanya untuk pengujian lokal. Ganti atau hapus kredensial contoh sebelum menggunakan aplikasi di lingkungan nyata.
