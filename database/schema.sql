CREATE DATABASE IF NOT EXISTS db_manajemen_kos;
USE db_manajemen_kos;

CREATE TABLE IF NOT EXISTS pengguna (
    id_pengguna INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(64) NOT NULL,
    nama_lengkap VARCHAR(100) NOT NULL,
    peran ENUM('Admin', 'Pengelola') NOT NULL,
    aktif TINYINT(1) NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS tipe_kamar (
    id_tipe INT AUTO_INCREMENT PRIMARY KEY,
    nama_tipe VARCHAR(50) NOT NULL UNIQUE,
    harga_bulanan BIGINT NOT NULL,
    fasilitas VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS kamar (
    id_kamar INT AUTO_INCREMENT PRIMARY KEY,
    nomor_kamar VARCHAR(10) NOT NULL UNIQUE,
    id_tipe INT NOT NULL,
    lantai INT NOT NULL DEFAULT 1,
    status ENUM('KOSONG', 'TERISI', 'PERBAIKAN') NOT NULL DEFAULT 'KOSONG',
    CONSTRAINT fk_kamar_tipe FOREIGN KEY (id_tipe) REFERENCES tipe_kamar(id_tipe)
);

CREATE TABLE IF NOT EXISTS penghuni (
    id_penghuni INT AUTO_INCREMENT PRIMARY KEY,
    nik VARCHAR(20) NOT NULL UNIQUE,
    nama_lengkap VARCHAR(100) NOT NULL,
    no_hp VARCHAR(20) NOT NULL,
    alamat_asal VARCHAR(255),
    aktif TINYINT(1) NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS sewa (
    id_sewa INT AUTO_INCREMENT PRIMARY KEY,
    id_kamar INT NOT NULL,
    id_penghuni INT NOT NULL,
    tanggal_mulai DATE NOT NULL,
    tanggal_selesai DATE NULL,
    status ENUM('AKTIF', 'SELESAI') NOT NULL DEFAULT 'AKTIF',
    CONSTRAINT fk_sewa_kamar FOREIGN KEY (id_kamar) REFERENCES kamar(id_kamar),
    CONSTRAINT fk_sewa_penghuni FOREIGN KEY (id_penghuni) REFERENCES penghuni(id_penghuni)
);

CREATE TABLE IF NOT EXISTS tagihan (
    id_tagihan INT AUTO_INCREMENT PRIMARY KEY,
    id_sewa INT NOT NULL,
    bulan INT NOT NULL,
    tahun INT NOT NULL,
    tanggal_jatuh_tempo DATE NOT NULL,
    total_tagihan BIGINT NOT NULL DEFAULT 0,
    status ENUM('BELUM_LUNAS', 'CICIL', 'LUNAS') NOT NULL DEFAULT 'BELUM_LUNAS',
    CONSTRAINT fk_tagihan_sewa FOREIGN KEY (id_sewa) REFERENCES sewa(id_sewa)
);

CREATE TABLE IF NOT EXISTS detail_tagihan (
    id_detail INT AUTO_INCREMENT PRIMARY KEY,
    id_tagihan INT NOT NULL,
    jenis_biaya ENUM('SEWA', 'TAMBAHAN') NOT NULL,
    deskripsi VARCHAR(100) NOT NULL,
    nominal BIGINT NOT NULL,
    CONSTRAINT fk_detail_tagihan FOREIGN KEY (id_tagihan) REFERENCES tagihan(id_tagihan)
);

CREATE TABLE IF NOT EXISTS pembayaran (
    id_pembayaran INT AUTO_INCREMENT PRIMARY KEY,
    id_tagihan INT NOT NULL,
    tanggal_bayar DATE NOT NULL,
    jumlah_bayar BIGINT NOT NULL,
    denda BIGINT NOT NULL DEFAULT 0,
    keterangan VARCHAR(255),
    CONSTRAINT fk_pembayaran_tagihan FOREIGN KEY (id_tagihan) REFERENCES tagihan(id_tagihan)
);

CREATE TABLE IF NOT EXISTS keluhan (
    id_keluhan INT AUTO_INCREMENT PRIMARY KEY,
    id_kamar INT NOT NULL,
    tanggal_lapor DATE NOT NULL,
    deskripsi VARCHAR(255) NOT NULL,
    status ENUM('BARU', 'DIPROSES', 'SELESAI') NOT NULL DEFAULT 'BARU',
    CONSTRAINT fk_keluhan_kamar FOREIGN KEY (id_kamar) REFERENCES kamar(id_kamar)
);
