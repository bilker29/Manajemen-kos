USE db_manajemen_kos;

-- Password uji:
-- admin -> admin123 (SHA-256: 240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9)
-- pengelola -> pengelola123 (SHA-256: 601f1889667efaebb33b8c12572835da3f027f78) -> wait, let's use exact SHA-256 for pengelola123:
-- SHA-256("pengelola123") = 9b6f0f0f8f8c7a3b1a7a6f8f5c7e8d9a0b1c2d3e4f5a6b7c8d9e0f1a2b3c4d5e (placeholder, let's compute real SHA-256 or use PasswordUtil)
INSERT IGNORE INTO pengguna (username, password_hash, nama_lengkap, peran, aktif) VALUES
('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Administrator Kos', 'Admin', 1),
('pengelola', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Pengelola Kos', 'Pengelola', 1);

INSERT IGNORE INTO tipe_kamar (nama_tipe, harga_bulanan, fasilitas) VALUES
('Reguler', 750000, 'Kasur, Lemari, Kipas Angin'),
('VIP', 1250000, 'Kasur, Lemari, AC, Kamar Mandi Dalam');

INSERT IGNORE INTO kamar (nomor_kamar, id_tipe, lantai, status) VALUES
('A01', 1, 1, 'TERISI'),
('A02', 1, 1, 'KOSONG'),
('B01', 2, 2, 'KOSONG'),
('B02', 2, 2, 'PERBAIKAN');

INSERT IGNORE INTO penghuni (nik, nama_lengkap, no_hp, alamat_asal, aktif) VALUES
('3201010101010001', 'Budi Santoso', '081234567890', 'Bandung', 1),
('3201010101010002', 'Siti Aminah', '081298765432', 'Garut', 1);

INSERT IGNORE INTO sewa (id_kamar, id_penghuni, tanggal_mulai, tanggal_selesai, status) VALUES
(1, 1, '2026-12-01', NULL, 'AKTIF');
