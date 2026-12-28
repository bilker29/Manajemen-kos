<div align="center">

<img src="https://readme-typing-svg.demolab.com?font=Fira+Code&weight=700&size=28&duration=3000&pause=1000&color=14B8A6&center=true&vCenter=true&width=650&lines=Manajemen+Kos+(SK-08);Aplikasi+Desktop+Java+Swing+%2B+MySQL;Praktikum+Pemrograman+II+%E2%80%94+Kelompok+7" alt="Typing SVG" />

[![Java](https://img.shields.io/badge/Java-SE%20Desktop-orange?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![GUI](https://img.shields.io/badge/GUI-Java%20Swing-14B8A6?style=for-the-badge)](https://docs.oracle.com/javase/tutorial/uiswing/)
[![Database](https://img.shields.io/badge/MySQL-8.4.3-4479A1?style=for-the-badge&logo=mysql&logoColor=white)](https://www.mysql.com/)
[![IDE](https://img.shields.io/badge/Antigravity%20IDE-2.10.0-6366F1?style=for-the-badge)](#)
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

## 📖 Deskripsi Studi Kasus (SK-08)

Aplikasi desktop Java untuk digitalisasi pengelolaan operasional kos oleh **Admin** dan **Pengelola**, mencakup manajemen master data kamar & penghuni, transaksi sewa kamar, pembuatan tagihan bulanan, pencatatan pembayaran (termasuk cicilan dan denda keterlambatan), serta pelaporan.

### 🔄 Alur Proses Bisnis Inti

```mermaid
flowchart LR
    A["1. Sewa Kamar"] --> B["2. Tagihan Bulanan"]
    B --> C["3. Pembayaran & Denda"]
    C --> D["4. Keluhan / Perbaikan"]
```

1. **Sewa Kamar:** Penghuni didaftarkan ke kamar yang berstatus `KOSONG`, lalu status kamar otomatis berubah menjadi `TERISI` (kamar `PERBAIKAN` diblokir).
2. **Tagihan Bulanan:** Tagihan dibuat per penghuni aktif beserta rincian biaya (`BiayaSewa` & `BiayaTambahan`).
3. **Pembayaran:** Tagihan dapat dilunasi sekaligus maupun dicicil; tagihan yang melewati jatuh tempo dikenakan denda melalui kontrak `Dendaable`.
4. **Keluhan & Perbaikan:** Keluhan kamar dicatat dan ditindaklanjuti; kamar dalam status perbaikan tidak dapat disewakan.

---

## 📁 Struktur Proyek

```text
Manajemen Kos/
├── config/
│   └── db.properties.example        # Template konfigurasi koneksi database
├── database/
│   ├── schema.sql                   # Skema tabel relasional (PK/FK)
│   └── data_uji.sql                 # Data contoh untuk pengujian
├── lib/
│   └── mysql-connector-j-8.4.0.jar  # Driver JDBC MySQL
└── src/manajemenkos/
    ├── Main.java                    # Entry point aplikasi
    ├── util/                        # DBConnection, PasswordUtil, UITheme
    ├── model/                       # Pengguna, TipeKamar, Kamar, Penghuni, Sewa,
    │                                # Biaya, BiayaSewa, BiayaTambahan, Dendaable,
    │                                # Tagihan, DetailTagihan, Pembayaran,
    │                                # LaporanTunggakan, LaporanPendapatanTipe
    ├── dao/ & dao/impl/             # Interface DAO & implementasi PreparedStatement
    └── view/                        # LoginForm, MainFrame, MasterDataPanel,
                                     # SewaForm, TagihanForm, PembayaranForm,
                                     # PencarianPanel, LaporanForm
```

---

## 🛠️ Lingkungan Pengembangan

| Komponen | Keterangan / Versi |
| :--- | :--- |
| **JDK** | `[Akan diisi]` |
| **IDE** | `Antigravity IDE 2.10.0` |
| **Environment** | `Laragon 2026 v8.6.1` |
| **Basis Data** | `MySQL 8.4.3` |
| **Driver JDBC** | `MySQL Connector/J 8.4.0` (`lib/mysql-connector-j-8.4.0.jar`) |

---

## 🚀 Panduan Instalasi & Menjalankan Proyek

### 1. Persiapan Basis Data
1. Jalankan **Laragon 2026 v8.6.1** dan aktifkan layanan **MySQL 8.4.3**.
2. Impor file SQL berikut secara berurutan melalui **phpMyAdmin** atau **HeidiSQL**:
   - `database/schema.sql`
   - `database/data_uji.sql`

### 2. Konfigurasi Koneksi
Salin file `config/db.properties.example` menjadi `config/db.properties`, lalu sesuaikan dengan kredensial MySQL lokal Anda:

```properties
db.url=jdbc:mysql://localhost:3306/db_manajemen_kos
db.username=root
db.password=
```

> ⚠️ **Penting:** File `config/db.properties` otomatis diabaikan oleh `.gitignore` agar kredensial asli tidak ikut terunggah ke GitHub.

### 3. Build & Run
1. Buka folder proyek di **Antigravity IDE 2.10.0**.
2. Pastikan `lib/mysql-connector-j-8.4.0.jar` sudah terdaftar pada **Referenced Libraries**.
3. Jalankan `src/manajemenkos/Main.java`.

### 4. Akun Pengujian (`data_uji.sql`)

| Peran | Username | Password | Hak Akses |
| :--- | :---: | :---: | :--- |
| **Admin** | `admin` | `admin123` | Akses penuh (Master Data & seluruh modul transaksi) |
| **Pengelola** | `pengelola` | `admin123` | Akses operasional (tanpa Master Data) |

---

<div align="center">
<sub>Dikembangkan oleh <b>Kelompok 7</b> — IF21W0508 Praktikum Pemrograman II</sub>
</div>
