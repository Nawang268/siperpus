-- =====================================================================
-- SiperPus - Sistem Informasi Peminjaman Koleksi Perpustakaan Prodi
-- DDL 5 tabel (InnoDB) + data contoh. Jalankan ulang kapan saja untuk reset.
-- Cara: mysql -u root -p < sql/siperpus.sql
-- =====================================================================
CREATE DATABASE IF NOT EXISTS siperpus CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE siperpus;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS detail_peminjaman;
DROP TABLE IF EXISTS peminjaman;
DROP TABLE IF EXISTS koleksi;
DROP TABLE IF EXISTS anggota;
DROP TABLE IF EXISTS petugas;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE petugas (
  id        INT AUTO_INCREMENT PRIMARY KEY,
  username  VARCHAR(30)  NOT NULL UNIQUE,
  password  CHAR(64)     NOT NULL,            -- SHA-256 heksadesimal
  nama      VARCHAR(60)  NOT NULL
) ENGINE=InnoDB;

CREATE TABLE anggota (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  nama        VARCHAR(60)  NOT NULL,
  no_hp       VARCHAR(15)  NOT NULL,
  jenis       ENUM('MAHASISWA','DOSEN') NOT NULL,
  nomor_induk VARCHAR(20)  NOT NULL UNIQUE,   -- NIM (mahasiswa) / NIDN (dosen)
  prodi_unit  VARCHAR(60)  NOT NULL           -- prodi (mahasiswa) / unit (dosen)
) ENGINE=InnoDB;

CREATE TABLE koleksi (
  kode       VARCHAR(10)  PRIMARY KEY,
  judul      VARCHAR(150) NOT NULL,
  pengarang  VARCHAR(80)  NOT NULL,           -- pengarang (buku) / penulis (skripsi)
  stok       INT          NOT NULL,           -- jumlah eksemplar tersedia
  jenis      ENUM('BUKU','SKRIPSI') NOT NULL,
  CONSTRAINT ck_koleksi_stok CHECK (stok >= 0)
) ENGINE=InnoDB;

CREATE TABLE peminjaman (
  no_peminjaman   VARCHAR(20) PRIMARY KEY,
  tanggal         DATE NOT NULL,
  tgl_jatuh_tempo DATE NOT NULL,
  id_anggota      INT  NOT NULL,
  id_petugas      INT  NOT NULL,
  status          ENUM('DIPINJAM','KEMBALI') NOT NULL DEFAULT 'DIPINJAM',
  CONSTRAINT fk_pinjam_anggota FOREIGN KEY (id_anggota) REFERENCES anggota(id),
  CONSTRAINT fk_pinjam_petugas FOREIGN KEY (id_petugas) REFERENCES petugas(id)
) ENGINE=InnoDB;

CREATE TABLE detail_peminjaman (
  id             INT AUTO_INCREMENT PRIMARY KEY,
  no_peminjaman  VARCHAR(20) NOT NULL,
  kode_koleksi   VARCHAR(10) NOT NULL,
  jumlah         INT  NOT NULL,
  tgl_kembali    DATE NULL,
  denda          INT  NOT NULL DEFAULT 0,
  CONSTRAINT ck_detail_jumlah CHECK (jumlah > 0),
  CONSTRAINT fk_detail_pinjam   FOREIGN KEY (no_peminjaman) REFERENCES peminjaman(no_peminjaman) ON DELETE CASCADE,
  CONSTRAINT fk_detail_koleksi  FOREIGN KEY (kode_koleksi)  REFERENCES koleksi(kode)
) ENGINE=InnoDB;

-- ---------------------------- DATA CONTOH ----------------------------
-- Login: admin / admin123  dan  petugas1 / petugas123
INSERT INTO petugas (username, password, nama) VALUES
  ('admin',    SHA2('admin123', 256),    'Administrator Perpustakaan'),
  ('petugas1', SHA2('petugas123', 256),  'Petugas Perpustakaan 1');

INSERT INTO anggota (nama, no_hp, jenis, nomor_induk, prodi_unit) VALUES
  ('Budi Santoso',     '081234567801', 'MAHASISWA', '202351001',  'Sistem Informasi'),
  ('Siti Aminah',      '081234567802', 'MAHASISWA', '202351002',  'Sistem Informasi'),
  ('Rina Wulandari',   '081234567803', 'MAHASISWA', '202351003',  'Sistem Informasi'),
  ('Agus Pratama',     '081234567804', 'MAHASISWA', '202351004',  'Sistem Informasi'),
  ('Dr. Hendra Wijaya','081234567805', 'DOSEN',     '0620108001', 'Sistem Informasi'),
  ('Dewi Lestari',     '081234567806', 'DOSEN',     '0605058502', 'Sistem Informasi');

-- stok sudah memperhitungkan peminjaman yang masih aktif (BK-004 dan SK-002)
INSERT INTO koleksi (kode, judul, pengarang, stok, jenis) VALUES
  ('BK-001', 'Pemrograman Java Dasar',               'Budi Raharjo',     8, 'BUKU'),
  ('BK-002', 'Basis Data dan SQL',                   'Fathansyah',       6, 'BUKU'),
  ('BK-003', 'Rekayasa Perangkat Lunak',             'Roger Pressman',   5, 'BUKU'),
  ('BK-004', 'Analisis dan Perancangan Sistem',      'Kendall',          4, 'BUKU'),
  ('SK-001', 'Sistem Informasi Penjualan Berbasis Web', 'Rina Wulandari', 2, 'SKRIPSI'),
  ('SK-002', 'Aplikasi Peminjaman Alat Laboratorium',   'Andi Kurniawan', 2, 'SKRIPSI');

INSERT INTO peminjaman (no_peminjaman, tanggal, tgl_jatuh_tempo, id_anggota, id_petugas, status) VALUES
  ('PJ20261201-001', '2026-12-01', '2026-12-08', 1, 1, 'KEMBALI'),   -- Mahasiswa: lama 7 hari
  ('PJ20261203-001', '2026-12-03', '2026-12-17', 5, 2, 'KEMBALI'),   -- Dosen: lama 14 hari
  ('PJ20261210-001', '2026-12-10', '2026-12-17', 2, 1, 'DIPINJAM');  -- masih dipinjam

INSERT INTO detail_peminjaman (no_peminjaman, kode_koleksi, jumlah, tgl_kembali, denda) VALUES
  ('PJ20261201-001', 'BK-001', 1, '2026-12-10', 2000),   -- buku: 2 hari x 1 x 1.000
  ('PJ20261201-001', 'SK-001', 1, '2026-12-11', 9000),   -- skripsi: 3 hari x 1 x 3.000
  ('PJ20261203-001', 'BK-002', 2, '2026-12-16', 0),
  ('PJ20261203-001', 'BK-003', 1, '2026-12-18', 1000),   -- buku: 1 hari x 1 x 1.000
  ('PJ20261210-001', 'BK-004', 1, NULL, 0),
  ('PJ20261210-001', 'SK-002', 1, NULL, 0);
