# Skenario Pengujian — Modul Tagihan Bulanan (P2) & Pembayaran (P3)

Dokumen ini disusun berdasarkan implementasi aktual pada:
- `src/manajemenkos/view/TagihanForm.java`
- `src/manajemenkos/view/PembayaranForm.java`
- `src/manajemenkos/dao/impl/TagihanDAOImpl.java`
- `src/manajemenkos/dao/impl/PembayaranDAOImpl.java`
- `src/manajemenkos/model/Tagihan.java` & `src/manajemenkos/model/Dendaable.java`

Acuan data awal menggunakan `database/data_uji.sql`:
- **Tagihan `#1`** — Budi Santoso (`A01`, Reguler Rp 750.000), periode `12/2026`, jatuh tempo `2026-12-10`, total `Rp 910.000`, status `BELUM_LUNAS`.
- **Tagihan `#2`** — Andi Wijaya (`A03`, Reguler Rp 750.000), periode `12/2026`, jatuh tempo `2026-12-10`, total `Rp 775.000`, status `CICIL`.
- **Tagihan `#3`** — Rina Kusuma (`B03`, Eksklusif Rp 1.650.000), periode `12/2026`, jatuh tempo `2026-12-15`, total `Rp 1.900.000`, status `LUNAS`.
- **Tagihan `#4`** — Budi Santoso (`A01`, Reguler Rp 750.000), periode `01/2027`, jatuh tempo `2027-01-10`, total `Rp 750.000`, status `BELUM_LUNAS`.

Tarif denda keterlambatan sesuai `Dendaable.TARIF_DENDA_PER_HARI` = **Rp 10.000 / hari**.

---

## Tabel Skenario Pengujian

| Kode Uji | Fitur | Jenis Kasus | Input | Hasil Harapan | Hasil Aktual | Status |
| :---: | :--- | :---: | :--- | :--- | :--- | :---: |
| `U-P2-01` | Buat Tagihan Baru (`TagihanForm` → `TagihanDAOImpl.createWithDetails`) | Normal | Sewa aktif: `A03 - Andi Wijaya (Sewa #2)`, Bulan: `1`, Tahun: `2027`, Jatuh Tempo: `2027-01-10`, Kategori: `Listrik`, Deskripsi: `Token bulanan`, Nominal: `100000`. | Muncul dialog `"Tagihan bulanan #<id> berhasil dibuat."`. Baris baru masuk ke tabel `tagihan` dengan `total_tagihan = 850000` (`750000` SEWA + `100000` TAMBAHAN) dan `status = BELUM_LUNAS`. Kedua baris `detail_tagihan` tersimpan atomik. | `[Diisi saat pengujian]` | `Belum Diuji` |
| `U-P2-02` | Buat Tagihan Tanpa Biaya Tambahan | Normal | Sewa aktif: `B03 - Rina Kusuma (Sewa #3)`, Bulan: `1`, Tahun: `2027`, Jatuh Tempo: `2027-01-10`, Deskripsi Tambahan: *(kosong)*, Nominal Tambahan: *(kosong)*. | Tagihan baru berhasil dibuat hanya dengan 1 rincian `SEWA` sebesar `Rp 1.650.000` (`total_tagihan = 1650000`, `status = BELUM_LUNAS`). | `[Diisi saat pengujian]` | `Belum Diuji` |
| `U-P2-03` | Cegah Duplikasi Periode (`TagihanDAOImpl.createWithDetails`) | Salah | Sewa aktif: `A01 - Budi Santoso (Sewa #1)`, Bulan: `12`, Tahun: `2026`, Jatuh Tempo: `2026-12-10` (kombinasi sudah ada pada Tagihan `#1`). | Transaksi di-rollback dan muncul dialog `"Gagal membuat tagihan: Tagihan untuk sewa #1 periode 12/2026 sudah ada."`. Tidak ada baris duplikat pada tabel `tagihan`. | `[Diisi saat pengujian]` | `Belum Diuji` |
| `U-P2-04` | Tolak Nominal Biaya Tambahan Negatif / Nol | Salah | Pada form buat tagihan: pilih Sewa `#2`, Bulan `2`, Tahun `2027`, Jatuh Tempo `2027-02-10`, Deskripsi: `Laundry`, Nominal: `-25000` (ulangi juga dengan `0`). | Ditolak di EDT sebelum query DB dengan pesan `"Nominal biaya tambahan harus berupa angka > 0."`. Data tidak tersimpan. | `[Diisi saat pengujian]` | `Belum Diuji` |
| `U-P2-05` | Proteksi Tambah Biaya pada Tagihan `LUNAS` | Salah | Pilih baris Tagihan `#3` (`LUNAS`), isi Kategori `Air`, Deskripsi `Galon`, Nominal `20000`, klik **Tambah Biaya ke Tagihan Dipilih**. | Muncul dialog `"Tagihan yang sudah LUNAS tidak dapat ditambah biaya."`. Tidak ada perubahan di `detail_tagihan` maupun `tagihan`. | `[Diisi saat pengujian]` | `Belum Diuji` |
| `U-P2-06` | Proteksi Hapus Komponen `SEWA` Pokok | Salah | Pilih Tagihan `#1`, lalu pada tabel rincian pilih baris `SEWA` (`Sewa Kamar A01 (12/2026)`), klik **Hapus Rincian Dipilih**. | Muncul dialog `"Komponen biaya pokok SEWA tidak boleh dihapus."`. Data tetap utuh. | `[Diisi saat pengujian]` | `Belum Diuji` |
| `U-P3-01` | Tolak Pembayaran `<= 0` | Salah | Pada `PembayaranForm`: pilih Tagihan `#1` (`A01`, Rp 910.000), Tanggal Bayar: `2026-12-10`, Jumlah Bayar: `0` (ulangi dengan `-50000`). | Ditolak di EDT dengan pesan `"Nominal pembayaran harus lebih dari Rp 0"`. Tombol tetap aktif kembali, tidak ada baris masuk ke `pembayaran`. | `[Diisi saat pengujian]` | `Belum Diuji` |
| `U-P3-02` | Tolak Pembayaran Melebihi Sisa Pokok (Anti-Overpayment) | Batas | Pilih Tagihan `#1` (total `Rp 910.000`, sudah dibayar `0`, sisa pokok `Rp 910.000`), Tanggal Bayar: `2026-12-10`, Jumlah Bayar: `910001`. | Ditolak oleh pengecekan DB di `doInBackground()` dengan pesan `"Nominal melebihi sisa tagihan (maks: Rp 910.000)"`. Status tetap `BELUM_LUNAS`. | `[Diisi saat pengujian]` | `Belum Diuji` |
| `U-P3-03` | Tolak Format Tanggal Tidak Valid (Strict Date) | Salah | Pilih Tagihan `#4`, isi Tanggal Bayar: `2027-02-30`, Jumlah Bayar: `100000`, klik **Simpan Pembayaran**. | Label estimasi menampilkan `"Format tanggal invalid"` dan penyimpanan ditolak dengan pesan `"Pilih tagihan dan tanggal bayar yang valid (format YYYY-MM-DD)."`. | `[Diisi saat pengujian]` | `Belum Diuji` |
| `U-P3-04` | Cicilan Tepat Jatuh Tempo (Denda `0`, Status `CICIL`) | Batas | Pilih Tagihan `#4` (`A01`, total `Rp 750.000`, jatuh tempo `2027-01-10`), Tanggal Bayar: `2027-01-10`, Jumlah Bayar: `300000`, Keterangan: `Cicilan 1`. | **Estimasi Denda Baru** tampil `Rp 0 (tepat waktu)`. Tersimpan di `pembayaran` dengan `denda = 0`, `jumlah_bayar = 300000`. Status Tagihan `#4` berubah dari `BELUM_LUNAS` → `CICIL` dengan sisa pokok `Rp 450.000`. | `[Diisi saat pengujian]` | `Belum Diuji` |
| `U-P3-05` | Cicilan Lewat Jatuh Tempo & Anti-Dobel Denda | Batas | Pilih Tagihan `#1` (Rp 910.000, jatuh tempo `2026-12-10`). **(1)** Bayar `400000` pada `2026-12-13` (3 hari terlambat). **(2)** Bayar lagi `200000` pada `2026-12-13`. | Transaksi **(1)** menyimpan `denda = 30000`, status → `CICIL`, sisa `Rp 510.000`. Pada transaksi **(2)**, **Denda Terbayar** tampil `Rp 30.000` dan **Estimasi Denda Baru** tampil `Rp 0`, tersimpan dengan `denda = 0` (tidak tertagih dobel), sisa `Rp 310.000`. | `[Diisi saat pengujian]` | `Belum Diuji` |
| `U-P3-06` | Pelunasan Lewat Jatuh Tempo (Denda Otomatis, Status `LUNAS`) | Normal | Melanjutkan Tagihan `#1` setelah `U-P3-05` (sisa pokok `Rp 310.000`, jatuh tempo `2026-12-10`, denda terbayar `Rp 30.000`). Bayar `310000` pada `2026-12-15` (5 hari terlambat → total denda `Rp 50.000`). | Transaksi menyimpan selisih denda `denda = 20000` (`50000 - 30000`), `jumlah_bayar = 310000`. Status Tagihan `#1` berubah menjadi `LUNAS` dan otomatis hilang dari dropdown **Tagihan Belum Lunas**. | `[Diisi saat pengujian]` | `Belum Diuji` |
| `U-P3-07` | Rollback Transaksi Atomik (`PembayaranDAOImpl.simpanPembayaranDanUpdateStatus`) | Salah | Panggil `simpanPembayaranDanUpdateStatus(p, "CICIL")` dengan `id_tagihan` yang tidak ada di database (mis. `9999`) agar `UPDATE tagihan` mengembalikan `0` baris. | Melempar `SQLException("Gagal memperbarui status tagihan #9999 ...")` dan memanggil `conn.rollback()`. Tidak ada baris yatim tersimpan di tabel `pembayaran`. | `[Diisi saat pengujian]` | `Belum Diuji` |
| `U-LM-01` | Konsistensi Lintas Modul: `TagihanForm` → `PembayaranForm` → `TagihanForm` | Lintas Modul | **(1)** Buat tagihan baru di `TagihanForm` (dari `U-P2-01`). **(2)** Klik **Muat Ulang** di `PembayaranForm` dan lunasi penuh tagihan tersebut. **(3)** Kembali ke `TagihanForm` dan coba hapus tagihan atau tambah biaya. | Tagihan baru langsung muncul di dropdown `PembayaranForm`, berubah menjadi `LUNAS` setelah dilunasi, lalu di `TagihanForm` muncul sebagai `LUNAS`, ditolak saat ditambah biaya, dan ditolak saat dihapus (`"Tagihan tidak dapat dihapus karena sudah memiliki pembayaran."`). | `[Diisi saat pengujian]` | `Belum Diuji` |
| `U-LM-02` | Penyaringan Tagihan `LUNAS` dari Dropdown Pembayaran | Lintas Modul | Buka `PembayaranForm` dengan data uji awal (`database/data_uji.sql`). | Tagihan `#3` (`Rina Kusuma / B03`, status `LUNAS`) **tidak muncul** di dropdown **Tagihan Belum Lunas** (`TagihanDAO.findBelumLunas()`). Hanya Tagihan `#1`, `#2`, dan `#4` yang tampil. | `[Diisi saat pengujian]` | `Belum Diuji` |

---

## Ringkasan Cakupan Pengujian

- **Total skenario:** `15` kasus (`3` Normal, `7` Salah, `3` Batas, `2` Lintas Modul — ditambah variasi input pada `U-P2-04`, `U-P3-01`, dan `U-P3-05`).
- **Perilaku transaksi yang diuji:** `TagihanDAOImpl.createWithDetails`, `DetailTagihanDAOImpl.insert/delete`, `TagihanDAOImpl.delete`, dan `PembayaranDAOImpl.simpanPembayaranDanUpdateStatus`.
- **Konsep OOP yang diverifikasi:** `Biaya` / `BiayaSewa` / `BiayaTambahan` (pembuatan & penjumlahan polimorfik di `Tagihan`), `DetailTagihan.fromBiaya(...)`, dan `Dendaable.hitungDenda(LocalDate)` (tepat waktu `0`, terlambat `hari * 10_000L`, anti-dobel denda).
