<div align="center">

# 🏠 Manajemen Kos (SK-08)

**Aplikasi Desktop Java untuk Pengelolaan Operasional Kos**

[![Java](https://img.shields.io/badge/Java-SE%20Desktop-orange?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![GUI](https://img.shields.io/badge/GUI-Java%20Swing-blue?style=for-the-badge)](https://docs.oracle.com/javase/tutorial/uiswing/)
[![Database](https://img.shields.io/badge/Database-MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Course](https://img.shields.io/badge/IF21W0508-Praktikum%20Pemrograman%20II-success?style=for-the-badge)](#)

*Proyek Akhir Mata Kuliah Praktikum Pemrograman II — Program Studi Teknik Informatika, Universitas Pasundan*

</div>

---

## 👥 Tim Pengembang — Kelompok 7

- **Mata Kuliah:** IF21W0508 – Praktikum Pemrograman II
- **Dosen Pengampu:** Wanda Gusdya Purnama, S.T., M.T.

| No | Nama Lengkap | NIM | Peran |
| :---: | :--- | :---: | :---: |
| 1 | **Billy Wicaksono** | `243040090` | Ketua |
| 2 | **Afsal Prima Maula** | `243040092` | Anggota |
| 3 | **M Fatur Rahman** | `243040094` | Anggota |

---

## 📖 Deskripsi Studi Kasus

Proyek ini mengambil studi kasus **SK-08: Manajemen Kos** yang berfokus pada digitalisasi pengelolaan kamar, tagihan, pembayaran, dan keluhan penghuni oleh **Admin** dan **Pengelola**.

> **Catatan:** Detail objek usaha/kos yang digunakan pada implementasi akhir akan disesuaikan lebih lanjut sesuai hasil perancangan tim.

### 🔄 Alur Proses Bisnis Inti

```mermaid
flowchart LR
    A["1. Sewa Kamar"] --> B["2. Tagihan Bulanan"]
    B --> C["3. Pembayaran"]
    C --> D["4. Keluhan / Perbaikan"]
```

1. **Sewa Kamar:** Penghuni didaftarkan ke kamar yang tersedia (kosong), lalu status kamar berubah menjadi terisi.
2. **Tagihan Bulanan:** Tagihan dibuat per penghuni aktif setiap bulan, termasuk komponen biaya tambahan (misalnya listrik, laundry, dsb.).
3. **Pembayaran:** Tagihan dapat dilunasi maupun dicicil. Tagihan yang melewati jatuh tempo akan dikenakan denda.
4. **Keluhan & Perbaikan:** Keluhan kamar dicatat dan ditindaklanjuti; selama perbaikan berlangsung, kamar tidak dapat disewakan.

---

## 🧩 Rancangan Awal (Acuan Studi Kasus)

- **Peran Pengguna:** `Admin`, `Pengelola`
- **Tabel Usulan:** `pengguna`, `penghuni`, `kamar`, `tipe_kamar`, `sewa`, `tagihan`, `detail_tagihan`, `pembayaran`, `keluhan`
- **Laporan Berparameter:**
  - Laporan tunggakan per bulan
  - Laporan pendapatan per tipe kamar per periode
- **Konsep OOP:**
  - `abstract class Biaya` diturunkan ke `BiayaSewa` dan `BiayaTambahan`
  - `interface Dendaable` untuk perhitungan denda keterlambatan

---

## 🛠️ Lingkungan Pengembangan

> *Bagian ini akan diperbarui sesuai versi perangkat lunak yang digunakan saat pengembangan.*

| Komponen | Keterangan / Versi |
| :--- | :--- |
| **JDK** | `[Akan diisi]` |
| **IDE** | `[Akan diisi]` |
| **Environment** | Laragon `[Akan diisi]` |
| **Basis Data** | MySQL `[Akan diisi]` |
| **Driver JDBC** | MySQL Connector/J `8.4.0` (`lib/mysql-connector-j-8.4.0.jar`) |

---

## 🚀 Panduan Instalasi & Menjalankan Proyek

> *Langkah-langkah di bawah ini merupakan struktur standar proyek dan akan disesuaikan setelah implementasi selesai.*

### 1. Persiapan Basis Data
1. Aktifkan layanan **MySQL** melalui **Laragon**.
2. Buat database baru pada MySQL.
3. Impor file skema dan data uji (ketika sudah tersedia):
   - `database/schema.sql`
   - `database/data_uji.sql`

### 2. Konfigurasi Koneksi
Salin file `config/db.properties.example` menjadi `config/db.properties` dan sesuaikan kredensial lokal Anda.

> ⚠️ **Penting:** File `config/db.properties` yang berisi kredensial asli **tidak boleh** diunggah ke repositori GitHub.

### 3. Build & Run
1. Buka proyek menggunakan IDE yang digunakan tim.
2. Pastikan library **MySQL Connector/J** sudah terpasang pada proyek.
3. Build dan jalankan aplikasi melalui kelas utama, atau jalankan file `.jar` pada folder `dist/`.

### 4. Akun Pengujian
Detail akun dummy untuk keperluan pengujian akan dicantumkan setelah skema basis data dan `data_uji.sql` selesai dibuat.

---

<div align="center">
<sub>Dikembangkan oleh <b>Kelompok 7</b> — IF21W0508 Praktikum Pemrograman II</sub>
</div>
