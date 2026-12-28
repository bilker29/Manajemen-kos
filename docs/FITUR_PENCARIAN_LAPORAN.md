# Fitur Pencarian (F5) & Laporan (F6)

- **Pencarian (`PencarianPanel`):** Filter data kamar (`KOSONG`, `TERISI`, `PERBAIKAN`, `SEMUA`) dan status tagihan (`BELUM_LUNAS`, `CICIL`, `LUNAS`, `SEMUA`) langsung dari database menggunakan `SwingWorker`.
- **Laporan (`LaporanForm`):**
  - **Tunggakan per Bulan:** Menampilkan tagihan `BELUM_LUNAS` dan `CICIL` per periode bulan/tahun beserta total tunggakan.
  - **Pendapatan per Tipe Kamar:** Rekap jumlah tagihan `LUNAS` dan total pendapatan per tipe kamar menggunakan `LEFT JOIN`.
  - Mendukung **Pratinjau** (`JDialog`) dan **Cetak** bawaan Swing (`JTable.print`).

- Status: Fitur F5 dan F6 sudah terintegrasi ke MainFrame.
