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

## 💳 Dokumentasi Modul Tagihan Bulanan (P2) & Pembayaran (P3)

Modul ini dikelola pada paket `model` (`Biaya`, `BiayaSewa`, `BiayaTambahan`, `Dendaable`, `Tagihan`, `DetailTagihan`, `Pembayaran`), `dao` / `dao.impl` (`TagihanDAO`, `DetailTagihanDAO`, `PembayaranDAO`), serta `view` (`TagihanForm`, `PembayaranForm`). Seluruh nominal uang menggunakan `BIGINT` (`long` di Java), query memakai `PreparedStatement`, dan operasi database dijalankan di latar belakang dengan `SwingWorker`.

### 🔄 Ringkasan Alur Fitur

1. **Generate Tagihan Bulanan (P2 — `TagihanForm`):**
   - Memilih `sewa` aktif, periode (`bulan`/`tahun`), dan `tanggal_jatuh_tempo` (default tanggal 10).
   - `TagihanDAOImpl.findHargaBulananBySewa(...)` mengambil tarif dari `tipe_kamar` untuk membuat objek `BiayaSewa` secara otomatis.
   - Mencegah duplikasi tagihan pada kombinasi `(id_sewa, bulan, tahun)` yang sama.
   - Penyimpanan `tagihan` dan seluruh baris `detail_tagihan` dilakukan dalam satu transaksi JDBC atomik (`setAutoCommit(false)` + `RETURN_GENERATED_KEYS`).
2. **Biaya Tambahan (P2 — `TagihanForm` & `DetailTagihanDAOImpl`):**
   - Mendukung biaya ekstra berkategori (`Listrik`, `Laundry`, `Air`, `Parkir`, `Lainnya`) baik saat pembuatan tagihan baru maupun ditambahkan ke tagihan yang sudah ada.
   - Penambahan atau penghapusan rincian otomatis menghitung ulang `tagihan.total_tagihan` dalam satu transaksi.
   - Proteksi integritas: komponen pokok `SEWA` tidak dapat dihapus, tagihan berstatus `LUNAS` tidak dapat ditambah biaya, dan tagihan yang sudah memiliki `pembayaran` tidak dapat dihapus.
3. **Cicilan & Pelunasan (P3 — `PembayaranForm` & `PembayaranDAOImpl`):**
   - Dropdown hanya menampilkan tagihan berstatus `BELUM_LUNAS` atau `CICIL` (memakai ulang `TagihanDAO.findBelumLunas()`).
   - Ringkasan otomatis menampilkan **Total Tagihan**, **Sudah Dibayar**, **Sisa Pokok**, **Jatuh Tempo**, **Denda Terbayar**, dan **Estimasi Denda Baru**.
   - Transaksi atomik `simpanPembayaranDanUpdateStatus(...)` menjalankan `INSERT INTO pembayaran` dan `UPDATE tagihan SET status = ?` (`CICIL` jika masih ada sisa pokok, `LUNAS` jika `totalSudahDibayar + jumlahBayar == totalTagihan`), serta otomatis rollback bila salah satu gagal.
4. **Denda Keterlambatan & Anti-Dobel Denda (P3):**
   - Dihitung otomatis via kontrak `Dendaable` (`TARIF_DENDA_PER_HARI = Rp 10.000/hari`). Pembayaran sebelum atau tepat pada tanggal jatuh tempo menghasilkan denda `Rp 0`.
   - Untuk mencegah denda tertagih ganda pada cicilan, sistem menghitung: `dendaTransaksi = Math.max(0, tagihan.hitungDenda(tanggalBayar) - totalDendaSudahDibayar)`.
5. **Validasi Nominal & Anti-Overpayment (P3):**
   - Input tanggal bayar divalidasi ketat dengan format `uuuu-MM-dd` (`ResolverStyle.STRICT`).
   - Nominal `<= 0` atau bukan angka bulat positif langsung ditolak.
   - Sebelum menyimpan, aplikasi membaca ulang `status`, `totalSudahDibayar`, dan `totalDendaDibayar` langsung dari database di dalam `doInBackground()`, lalu menolak nominal yang melebihi `sisaPokok`.

### 🧩 Ringkasan Penerapan 5 Konsep OOP

| Konsep OOP | Penerapan pada Kelas / Interface | Penjelasan Singkat |
| :--- | :--- | :--- |
| **Enkapsulasi** | `Biaya`, `BiayaSewa`, `BiayaTambahan`, `Tagihan`, `DetailTagihan`, `Pembayaran` | Seluruh field bersifat `private` dengan getter/setter tervalidasi (misalnya menolak `nominal <= 0`, `jumlahBulan <= 0`, `denda < 0`, `deskripsi` kosong, dan `tanggalBayar == null`). |
| **Abstraksi** | `abstract class Biaya` | Mendefinisikan kerangka umum komponen biaya tagihan dengan method abstrak `hitungNominal()` dan `getJenisBiaya()` tanpa mengikat detail perhitungannya. |
| **Pewarisan (Inheritance)** | `BiayaSewa extends Biaya`, `BiayaTambahan extends Biaya` | Mewarisi validasi `deskripsi`, `nominalDasar`, dan `getRingkasan()` dari `Biaya`, lalu menambahkan atribut spesifik (`jumlahBulan` pada `BiayaSewa`, `kategori` & `jumlah` pada `BiayaTambahan`). |
| **Polimorfisme** | `List<Biaya>` di `Tagihan` & `DetailTagihan.fromBiaya(...)` | `Tagihan.hitungTotalDariBiaya()` mengiterasi `List<Biaya>` dan memanggil `biaya.hitungNominal()` secara polimorfik, sedangkan `DetailTagihan.fromBiaya(...)` memetakan subclass `Biaya` ke baris tabel `detail_tagihan` (`'SEWA'` / `'TAMBAHAN'`). |
| **Interface & Kontrak** | `interface Dendaable` (`Tagihan implements Dendaable`) | Menetapkan kontrak perhitungan keterlambatan (`hitungHariTerlambat`, `isTerlambat`, `hitungDenda`) dan konstanta `TARIF_DENDA_PER_HARI = 10_000L` yang dipakai ulang di `PembayaranForm`. |

### 🧪 Langkah Singkat Pengujian P2 & P3 (`database/data_uji.sql`)

Data uji bawaan menyediakan 4 tagihan contoh:
- **Tagihan `#1`** — Budi Santoso (`A01`, `12/2026`, jatuh tempo `2026-12-10`, total `Rp 910.000`, `BELUM_LUNAS`)
- **Tagihan `#2`** — Andi Wijaya (`A03`, `12/2026`, jatuh tempo `2026-12-10`, total `Rp 775.000`, `CICIL`)
- **Tagihan `#3`** — Rina Kusuma (`B03`, `12/2026`, jatuh tempo `2026-12-15`, total `Rp 1.900.000`, `LUNAS`)
- **Tagihan `#4`** — Budi Santoso (`A01`, `01/2027`, jatuh tempo `2027-01-10`, total `Rp 750.000`, `BELUM_LUNAS`)

1. **Uji P2 (`Tagihan Bulanan`):**
   - Pilih Tagihan `#1` pada tabel atas untuk memverifikasi 3 rincian biaya tampil di tabel bawah (`SEWA` Rp 750.000, `Listrik` Rp 125.000, `Laundry` Rp 35.000).
   - Coba buat tagihan duplikat untuk `A01` periode `12/2026` → sistem menolak.
   - Tambah biaya tambahan (mis. `Air`, `20000`) ke Tagihan `#4` → `total_tagihan` otomatis bertambah menjadi `Rp 770.000`.
   - Coba tambah biaya ke Tagihan `#3` (`LUNAS`) atau hapus rincian `SEWA` → sistem menolak.
2. **Uji P3 (`Pembayaran`):**
   - Pastikan Tagihan `#3` (`LUNAS`) tidak muncul di dropdown **Tagihan Belum Lunas**.
   - Pilih Tagihan `#4` (jatuh tempo `2027-01-10`), isi **Tanggal Bayar** `2027-01-10` → **Estimasi Denda Baru** harus `Rp 0 (tepat waktu)`.
   - Pilih Tagihan `#1` (Rp 910.000, jatuh tempo `2026-12-10`), isi nominal `0` atau `-10000` → ditolak.
   - Cicil Tagihan `#1` pada `2026-12-13` (3 hari terlambat → denda `Rp 30.000`) sebesar `400000` → tersimpan dengan `denda = 30000`, status berubah ke `CICIL`, sisa pokok `Rp 510.000`.
   - Cicil lagi Tagihan `#1` pada tanggal yang sama (`2026-12-13`) sebesar `200000` → **Denda Terbayar** tampil `Rp 30.000`, **Estimasi Denda Baru** `Rp 0` (anti-dobel denda), sisa pokok `Rp 310.000`.
   - Coba bayar `310001` → ditolak (anti-overpayment).
   - Bayar tepat `310000` → status Tagihan `#1` berubah menjadi `LUNAS` dan otomatis hilang dari dropdown belum lunas.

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
