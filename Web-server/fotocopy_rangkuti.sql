CREATE DATABASE IF NOT EXISTS fotocopy_rangkuti;
USE fotocopy_rangkuti;

-- 1. Tabel users
CREATE TABLE IF NOT EXISTS users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nama VARCHAR(100) NOT NULL,
  email VARCHAR(100) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  no_hp VARCHAR(20) NOT NULL,
  role ENUM('admin', 'pelanggan') NOT NULL DEFAULT 'pelanggan',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Tabel katalog_layanan
CREATE TABLE IF NOT EXISTS katalog_layanan (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nama_item VARCHAR(150) NOT NULL,
  kategori ENUM('ATK', 'Printing', 'Penjilidan') NOT NULL,
  spesifikasi VARCHAR(255) NOT NULL,
  harga INT NOT NULL,
  stok INT NOT NULL DEFAULT 0,
  gambar_url VARCHAR(255) NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 3. Tabel pesanan
CREATE TABLE IF NOT EXISTS pesanan (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL,
  kode_pesanan VARCHAR(50) NOT NULL UNIQUE,
  total_harga INT NOT NULL,
  catatan_cetak TEXT,
  file_gambar VARCHAR(255) NULL,
  status_pesanan ENUM('Menunggu', 'Diproses', 'Siap Diambil', 'Selesai') NOT NULL DEFAULT 'Menunggu',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_pesanan_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 4. Tabel detail_pesanan
CREATE TABLE IF NOT EXISTS detail_pesanan (
  id INT AUTO_INCREMENT PRIMARY KEY,
  pesanan_id INT NOT NULL,
  katalog_id INT NOT NULL,
  jumlah INT NOT NULL,
  subtotal INT NOT NULL,
  CONSTRAINT fk_detail_pesanan FOREIGN KEY (pesanan_id) REFERENCES pesanan(id) ON DELETE CASCADE,
  CONSTRAINT fk_detail_katalog FOREIGN KEY (katalog_id) REFERENCES katalog_layanan(id) ON DELETE RESTRICT
);

-- Seed Data: Akun Admin & Pelanggan (password: password)
INSERT INTO users (nama, email, password, no_hp, role) VALUES
('Admin Rangkuti', 'admin@rangkuti.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '081234567890', 'admin'),
('Budi Santoso', 'budi@pelanggan.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '081298765432', 'pelanggan')
ON DUPLICATE KEY UPDATE nama = VALUES(nama), no_hp = VALUES(no_hp);

-- Seed Data: Katalog Layanan (ATK, Printing, Penjilidan)
-- Hanya menambah item yang belum ada, agar script aman dijalankan ulang.
INSERT INTO katalog_layanan (nama_item, kategori, spesifikasi, harga, stok, gambar_url)
SELECT * FROM (
  SELECT 'Print Hitam Putih A4' AS nama_item, 'Printing' AS kategori, 'Kertas HVS A4 80 gsm' AS spesifikasi, 500 AS harga, 1000 AS stok, NULL AS gambar_url
  UNION ALL SELECT 'Print Warna A4', 'Printing', 'Kertas HVS A4 80 gsm Full Color', 1500, 1000, NULL
  UNION ALL SELECT 'Print Poster A3', 'Printing', 'Art Paper A3 150 gsm', 5000, 500, NULL
  UNION ALL SELECT 'Jilid Spiral Kawat', 'Penjilidan', 'Maksimal 100 lembar + Cover Mika', 12000, 200, NULL
  UNION ALL SELECT 'Jilid Soft Cover', 'Penjilidan', 'Skripsi/Laporan + Laminasi Doff', 25000, 150, NULL
  UNION ALL SELECT 'Pulpen Gel Hitam 0.5mm', 'ATK', 'Tinta cepat kering', 3500, 120, NULL
  UNION ALL SELECT 'Buku Tulis 58 Lembar', 'ATK', 'Ukuran Kuarto', 4500, 80, NULL
) AS seed
WHERE NOT EXISTS (
  SELECT 1 FROM katalog_layanan k WHERE k.nama_item = seed.nama_item
);
