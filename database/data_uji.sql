USE db_manajemen_kos;

INSERT IGNORE INTO pengguna (username, password_hash, nama_lengkap, peran, aktif) VALUES
('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Administrator Kos', 'Admin', 1),
('pengelola', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Pengelola Kos', 'Pengelola', 1);

INSERT IGNORE INTO tipe_kamar (nama_tipe, harga_bulanan, fasilitas) VALUES
('Reguler', 750000, 'Kasur, Lemari, Kipas Angin'),
('VIP', 1250000, 'Kasur, Lemari, AC, Kamar Mandi Dalam'),
('Eksklusif', 1650000, 'Kasur Queen, Lemari, AC, TV, Kamar Mandi Dalam, WiFi'),
('Suite', 2100000, 'Kasur King, AC, TV, Kulkas Mini, Balkon, Kamar Mandi Dalam');

INSERT IGNORE INTO kamar (nomor_kamar, id_tipe, lantai, status) VALUES
('A01', 1, 1, 'TERISI'),
('A02', 1, 1, 'KOSONG'),
('A03', 1, 1, 'TERISI'),
('A04', 2, 1, 'KOSONG'),
('B01', 2, 2, 'KOSONG'),
('B02', 2, 2, 'PERBAIKAN'),
('B03', 3, 2, 'TERISI'),
('C01', 4, 3, 'KOSONG');

INSERT IGNORE INTO penghuni (nik, nama_lengkap, no_hp, alamat_asal, aktif) VALUES
('3201010101010001', 'Budi Santoso', '081234567890', 'Bandung', 1),
('3201010101010002', 'Siti Aminah', '081298765432', 'Garut', 1),
('3201010101010003', 'Andi Wijaya', '081345678901', 'Jakarta', 1),
('3201010101010004', 'Rina Kusuma', '085612345678', 'Tasikmalaya', 1),
('3201010101010005', 'Dimas Pratama', '087812345679', 'Cimahi', 1);

INSERT IGNORE INTO sewa (id_kamar, id_penghuni, tanggal_mulai, tanggal_selesai, status) VALUES
(1, 1, '2026-12-01', NULL, 'AKTIF'),
(3, 3, '2026-12-05', NULL, 'AKTIF'),
(7, 4, '2026-12-10', NULL, 'AKTIF');

-- Data uji tagihan & detail_tagihan (Proses 2)
INSERT INTO tagihan (id_tagihan, id_sewa, bulan, tahun, tanggal_jatuh_tempo, total_tagihan, status) VALUES
(1, 1, 12, 2026, '2026-12-10', 910000, 'BELUM_LUNAS'),
(2, 2, 12, 2026, '2026-12-10', 775000, 'CICIL'),
(3, 3, 12, 2026, '2026-12-15', 1900000, 'LUNAS'),
(4, 1, 1, 2027, '2027-01-10', 750000, 'BELUM_LUNAS')
ON DUPLICATE KEY UPDATE id_tagihan = VALUES(id_tagihan);

INSERT INTO detail_tagihan (id_detail, id_tagihan, jenis_biaya, deskripsi, nominal) VALUES
(1, 1, 'SEWA', 'Sewa Kamar A01 (12/2026)', 750000),
(2, 1, 'TAMBAHAN', 'Listrik - Token listrik bulanan', 125000),
(3, 1, 'TAMBAHAN', 'Laundry - Cuci setrika 5 kg', 35000),
(4, 2, 'SEWA', 'Sewa Kamar A03 (12/2026)', 750000),
(5, 2, 'TAMBAHAN', 'Parkir - Parkir motor bulanan', 25000),
(6, 3, 'SEWA', 'Sewa Kamar B03 (12/2026)', 1650000),
(7, 3, 'TAMBAHAN', 'Listrik - Kelebihan pemakaian AC', 180000),
(8, 3, 'TAMBAHAN', 'Air - Iuran air galon isi ulang', 40000),
(9, 3, 'TAMBAHAN', 'Laundry - Laundry kilat 3 kg', 30000),
(10, 4, 'SEWA', 'Sewa Kamar A01 (01/2027)', 750000)
ON DUPLICATE KEY UPDATE id_detail = VALUES(id_detail);
