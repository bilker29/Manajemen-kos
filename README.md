# Manajemen Kos - Griya Asri (SK-08)

Aplikasi desktop Java untuk pengelolaan operasional kos **"Griya Asri"** yang membantu pemilik/pengelola dalam mencatat penyewaan kamar, pembuatan tagihan bulanan otomatis, pencatatan pembayaran (termasuk cicilan dan denda keterlambatan), serta pengelolaan keluhan dan perbaikan kamar.

---

## Identitas Kelompok

- **Mata Kuliah:** IF21W0508 – Praktikum Pemrograman II
- **Dosen Pengampu:** Wanda Gusdya Purnama, S.T., M.T.
- **Kelompok:** 7

| No | Nama | NIM | Peran |
| :--- | :--- | :--- | :--- |
| 1 | Billy Wicaksono | 243040090 | Ketua |
| 2 | Afsal Prima Maula | 243040092 | Anggota |
| 3 | M Fatur Rahman | 243040094 | Anggota |

---

## Deskripsi Kasus (SK-08 Manajemen Kos)

Pemilik kos **"Griya Asri"** mengelola 30 kamar dan sering mengalami kesulitan melacak penghuni yang belum membayar sewa bulan berjalan. Aplikasi ini dibangun dengan peran **Admin** dan **Pengelola** untuk mengintegrasikan seluruh alur bisnis utama:

`Sewa kamar → Tagihan bulanan → Pembayaran → Keluhan / Perbaikan`

### Proses Bisnis Utama
1. **Sewa Kamar:** Penghuni didaftarkan ke kamar yang berstatus kosong, lalu status kamar otomatis berubah menjadi terisi.
2. **Tagihan Bulanan:** Tagihan dibuat secara otomatis per penghuni aktif setiap bulan, ditambah biaya tambahan (seperti listrik dan laundry).
3. **Pembayaran:** Tagihan dapat dilunasi sekaligus maupun dicicil. Tagihan yang melewati tanggal jatuh tempo akan dikenakan denda.
4. **Keluhan & Perbaikan:** Keluhan kamar dicatat dan ditindaklanjuti; selama proses perbaikan berlangsung, kamar tidak dapat disewakan.

### Rancangan Basis Data & OOP
- **Tabel Usulan:** `pengguna`, `penghuni`, `kamar`, `tipe_kamar`, `sewa`, `tagihan`, `detail_tagihan`, `pembayaran`, `keluhan`.
- **Laporan Berparameter:** Laporan tunggakan per bulan dan laporan pendapatan per tipe kamar per periode.
- **Penerapan OOP:** `abstract class Biaya` diturunkan ke `BiayaSewa` dan `BiayaTambahan`, serta `interface Dendaable` untuk perhitungan denda keterlambatan.

---

## Lingkungan Pengembangan

> *Sesuaikan versi di bawah ini dengan perangkat yang digunakan kelompok.*

- **JDK:** `[Isi versi JDK, misal: JDK 21]`
- **IDE:** `[Isi IDE, misal: NetBeans 22 / IntelliJ IDEA]`
- **Web Server / Environment:** Laragon `[versi]`
- **Basis Data:** MySQL `[versi]`
- **Driver JDBC:** MySQL Connector/J `[versi]`

---

## Instalasi & Konfigurasi

### 1. Impor Basis Data (MySQL / Laragon)
1. Jalankan **Laragon** dan pastikan layanan **MySQL** aktif.
2. Buat database baru di MySQL (misalnya `db_manajemen_kos`).
3. Impor file skema dan data uji:
   - `database/schema.sql`
   - `database/data_uji.sql`

### 2. Konfigurasi Koneksi (`db.properties`)
Salin file contoh konfigurasi `config/db.properties.example` menjadi `config/db.properties`, lalu sesuaikan dengan kredensial MySQL lokal Anda:

```properties
db.url=jdbc:mysql://localhost:3306/db_manajemen_kos
db.username=root
db.password=
```

> **Catatan:** Jangan mengunggah file `config/db.properties` yang berisi kredensial asli ke repositori GitHub.

### 3. Build & Jalankan Aplikasi
1. Buka proyek di IDE (`[NetBeans / IntelliJ]`).
2. Pastikan library **MySQL Connector/J** sudah ditambahkan ke classpath proyek.
3. Build proyek dan jalankan kelas utama (`Main`), atau jalankan file JAR hasil build di folder `dist/`.

### 4. Akun Dummy untuk Pengujian
Gunakan akun uji berikut setelah mengimpor `data_uji.sql`:

| Peran | Username | Password |
| :--- | :--- | :--- |
| Admin | `admin` | `admin123` |
| Pengelola | `pengelola` | `pengelola123` |

*(Sesuaikan kredensial di atas dengan data yang ada pada `data_uji.sql`.)*
