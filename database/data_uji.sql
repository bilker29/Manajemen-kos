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
