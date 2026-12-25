const fs = require('fs');
const path = require('path');
const pool = require('../config/db');
const { sendSuccess, sendError } = require('../utils/responseHelper');

const VALID_STATUS = ['Menunggu', 'Diproses', 'Siap Diambil', 'Selesai'];
const VALID_METODE_PEMBAYARAN = ['Bayar di Toko', 'Transfer Bank', 'QRIS'];
const MAX_DOKUMEN_PER_PESANAN = 10;

// Tarif tambahan per lembar/rangkap untuk layanan Printing
const TARIF_UKURAN_KERTAS = {
  A5: 0,
  A4: 0,
  F4: 200,
  A3: 1500,
};

const TARIF_KETEBALAN_KERTAS = {
  '70': 0,
  '80': 100,
  '100': 300,
  '160': 1500,
  '200': 2500,
};

const removeLocalUploadIfExists = (relativeUrl) => {
  if (!relativeUrl || typeof relativeUrl !== 'string') return;
  const cleanRel = relativeUrl.replace(/^\/+/, '');
  if (!cleanRel.startsWith('uploads/')) return;

  const fullPath = path.join(__dirname, '..', '..', cleanRel);
  if (fs.existsSync(fullPath)) {
    fs.unlink(fullPath, () => {});
  }
};

const parsePositiveInt = (value) => {
  const num = Number(value);
  if (!Number.isInteger(num) || num <= 0) return null;
  return num;
};

// Atribut turunan (tidak disimpan di DB agar bebas redundansi)
const formatKodePesanan = (id, createdAt) => {
  const year = createdAt ? new Date(createdAt).getFullYear() : new Date().getFullYear();
  return `ORD-${year}${String(id).padStart(4, '0')}`;
};

const attachItemsToOrders = async (orders) => {
  if (!orders || orders.length === 0) return [];

  const orderIds = orders.map((o) => o.id);

  const [detailRows] = await pool.query(
    `SELECT dp.id, dp.pesanan_id, dp.katalog_id, dp.ukuran_kertas, dp.ketebalan_kertas,
            dp.harga_satuan, dp.jumlah,
            kl.nama_item, kl.kategori, kl.spesifikasi
     FROM detail_pesanan dp
     JOIN katalog_layanan kl ON kl.id = dp.katalog_id
     WHERE dp.pesanan_id IN (?)
     ORDER BY dp.id ASC`,
    [orderIds]
  );

  const [dokumenRows] = await pool.query(
    `SELECT id, pesanan_id, nama_file, file_path, jumlah_halaman
     FROM dokumen_pesanan
     WHERE pesanan_id IN (?)
     ORDER BY id ASC`,
    [orderIds]
  );

  const itemsByOrder = new Map();
  for (const row of detailRows) {
    if (!itemsByOrder.has(row.pesanan_id)) {
      itemsByOrder.set(row.pesanan_id, []);
    }
    const hargaSatuan = Number(row.harga_satuan);
    const jumlah = Number(row.jumlah);
    itemsByOrder.get(row.pesanan_id).push({
      id: row.id,
      katalog_id: row.katalog_id,
      nama_item: row.nama_item,
      kategori: row.kategori,
      spesifikasi: row.spesifikasi,
      ukuran_kertas: row.ukuran_kertas,
      ketebalan_kertas: row.ketebalan_kertas,
      harga_satuan: hargaSatuan,
      jumlah,
      subtotal: hargaSatuan * jumlah,
    });
  }

  const docsByOrder = new Map();
  for (const doc of dokumenRows) {
    if (!docsByOrder.has(doc.pesanan_id)) {
      docsByOrder.set(doc.pesanan_id, []);
    }
    docsByOrder.get(doc.pesanan_id).push({
      id: doc.id,
      nama_file: doc.nama_file,
      file_path: doc.file_path,
      jumlah_halaman: doc.jumlah_halaman,
    });
  }

  return orders.map((order) => {
    const items = itemsByOrder.get(order.id) || [];
    const dokumen = docsByOrder.get(order.id) || [];
    const ringkasan_item = items.map((it) => `${it.nama_item} (${it.jumlah}x)`).join(', ');
    return {
      ...order,
      kode_pesanan: formatKodePesanan(order.id, order.created_at),
      ringkasan_item,
      items,
      dokumen,
    };
  });
};

const getOpsiKatalog = async (req, res) => {
  try {
    const [rows] = await pool.query(
      `SELECT id, nama_item, kategori, spesifikasi, harga, stok, gambar_url
       FROM katalog_layanan
       ORDER BY FIELD(kategori, 'Printing', 'Penjilidan', 'ATK'), id ASC`
    );
    return sendSuccess(res, 200, 'Daftar opsi katalog berhasil diambil', rows);
  } catch (err) {
    return sendError(res, 500, 'Gagal mengambil daftar opsi katalog');
  }
};

const getAllPesanan = async (req, res) => {
  const { status } = req.query;

  if (status && !VALID_STATUS.includes(status)) {
    return sendError(
      res,
      400,
      `Filter status tidak valid. Pilihan: ${VALID_STATUS.join(', ')}`
    );
  }

  try {
    const conditions = [];
    const params = [];

    if (req.user.role !== 'admin') {
      conditions.push('p.user_id = ?');
      params.push(req.user.id);
    }

    if (status) {
      conditions.push('p.status_pesanan = ?');
      params.push(status);
    }

    const whereClause = conditions.length > 0 ? `WHERE ${conditions.join(' AND ')}` : '';

    const [orders] = await pool.query(
      `SELECT p.id, p.user_id, p.total_harga, p.metode_pembayaran,
              p.bukti_pembayaran, p.catatan, p.status_pesanan, p.created_at,
              u.nama AS nama_pelanggan, u.email AS email_pelanggan, u.no_hp AS no_hp_pelanggan
       FROM pesanan p
       JOIN users u ON u.id = p.user_id
       ${whereClause}
       ORDER BY p.created_at DESC, p.id DESC`,
      params
    );

    const enriched = await attachItemsToOrders(orders);
    return sendSuccess(res, 200, 'Daftar pesanan berhasil diambil', enriched);
  } catch (err) {
    return sendError(res, 500, 'Gagal mengambil daftar pesanan');
  }
};

const getPesananById = async (req, res) => {
  const pesananId = parsePositiveInt(req.params.id);
  if (!pesananId) {
    return sendError(res, 400, 'ID pesanan tidak valid');
  }

  try {
    const [rows] = await pool.query(
      `SELECT p.id, p.user_id, p.total_harga, p.metode_pembayaran,
              p.bukti_pembayaran, p.catatan, p.status_pesanan, p.created_at,
              u.nama AS nama_pelanggan, u.email AS email_pelanggan, u.no_hp AS no_hp_pelanggan
       FROM pesanan p
       JOIN users u ON u.id = p.user_id
       WHERE p.id = ?`,
      [pesananId]
    );

    if (rows.length === 0) {
      return sendError(res, 404, 'Pesanan tidak ditemukan');
    }

    const order = rows[0];
    if (req.user.role !== 'admin' && order.user_id !== req.user.id) {
      return sendError(res, 403, 'Akses ditolak: Anda tidak memiliki izin melihat pesanan ini');
    }

    const [enriched] = await attachItemsToOrders([order]);
    return sendSuccess(res, 200, 'Detail pesanan berhasil diambil', enriched);
  } catch (err) {
    return sendError(res, 500, 'Gagal mengambil detail pesanan');
  }
};

const createPesanan = async (req, res) => {
  const {
    metode_pembayaran,
    catatan,
    items,
    ukuran_kertas,
    ketebalan_kertas,
  } = req.body;

  if (!Array.isArray(items) || items.length === 0) {
    return sendError(res, 400, 'Minimal satu item layanan/ATK wajib dipilih');
  }

  const metodeBayar = metode_pembayaran ? String(metode_pembayaran).trim() : 'Bayar di Toko';
  if (!VALID_METODE_PEMBAYARAN.includes(metodeBayar)) {
    return sendError(
      res,
      400,
      `metode_pembayaran tidak valid. Pilihan: ${VALID_METODE_PEMBAYARAN.join(', ')}`
    );
  }

  const defaultUkuran = ukuran_kertas ? String(ukuran_kertas).trim().toUpperCase() : null;
  const defaultKetebalan = ketebalan_kertas ? String(ketebalan_kertas).trim() : null;

  if (defaultUkuran && !(defaultUkuran in TARIF_UKURAN_KERTAS)) {
    return sendError(res, 400, 'Ukuran kertas tidak valid (pilih A5, A4, F4, atau A3)');
  }
  if (defaultKetebalan && !(defaultKetebalan in TARIF_KETEBALAN_KERTAS)) {
    return sendError(res, 400, 'Ketebalan kertas tidak valid (pilih 70, 80, 100, 160, atau 200)');
  }

  const normalizedItems = [];
  const katalogIdSet = new Set();
  for (const item of items) {
    const katalogId = parsePositiveInt(item?.katalog_id);
    const jumlah = parsePositiveInt(item?.jumlah);
    if (!katalogId || !jumlah) {
      return sendError(
        res,
        400,
        'Setiap item wajib memiliki katalog_id dan jumlah berupa bilangan bulat positif'
      );
    }

    const itemUkuran = item?.ukuran_kertas
      ? String(item.ukuran_kertas).trim().toUpperCase()
      : defaultUkuran;
    const itemKetebalan = item?.ketebalan_kertas
      ? String(item.ketebalan_kertas).trim()
      : defaultKetebalan;

    if (itemUkuran && !(itemUkuran in TARIF_UKURAN_KERTAS)) {
      return sendError(res, 400, 'Ukuran kertas tidak valid (pilih A5, A4, F4, atau A3)');
    }
    if (itemKetebalan && !(itemKetebalan in TARIF_KETEBALAN_KERTAS)) {
      return sendError(res, 400, 'Ketebalan kertas tidak valid (pilih 70, 80, 100, 160, atau 200)');
    }

    katalogIdSet.add(katalogId);
    normalizedItems.push({
      katalog_id: katalogId,
      jumlah,
      ukuran_kertas: itemUkuran,
      ketebalan_kertas: itemKetebalan,
    });
  }

  const katalogIds = Array.from(katalogIdSet);
  const conn = await pool.getConnection();

  try {
    await conn.beginTransaction();

    const [katalogRows] = await conn.query(
      `SELECT id, nama_item, kategori, spesifikasi, harga, stok
       FROM katalog_layanan
       WHERE id IN (?)
       FOR UPDATE`,
      [katalogIds]
    );

    const katalogMap = new Map(katalogRows.map((row) => [row.id, row]));
    const stockUsage = new Map();
    let totalHarga = 0;
    const preparedDetails = [];

    for (const item of normalizedItems) {
      const katalog = katalogMap.get(item.katalog_id);
      if (!katalog) {
        await conn.rollback();
        return sendError(res, 400, `Item katalog dengan ID ${item.katalog_id} tidak ditemukan`);
      }

      const usedSoFar = (stockUsage.get(item.katalog_id) || 0) + item.jumlah;
      if (katalog.stok < usedSoFar) {
        await conn.rollback();
        return sendError(
          res,
          400,
          `Stok ${katalog.nama_item} tidak mencukupi (tersisa ${katalog.stok})`
        );
      }
      stockUsage.set(item.katalog_id, usedSoFar);

      const isPrinting = katalog.kategori === 'Printing';
      const ukuranFinal = isPrinting ? item.ukuran_kertas : null;
      const ketebalanFinal = isPrinting ? item.ketebalan_kertas : null;
      const extraPerUnit = isPrinting
        ? (ukuranFinal ? TARIF_UKURAN_KERTAS[ukuranFinal] : 0) +
          (ketebalanFinal ? TARIF_KETEBALAN_KERTAS[ketebalanFinal] : 0)
        : 0;

      const hargaSatuanEfektif = Number(katalog.harga) + extraPerUnit;
      totalHarga += hargaSatuanEfektif * item.jumlah;

      preparedDetails.push({
        katalog_id: item.katalog_id,
        ukuran_kertas: ukuranFinal,
        ketebalan_kertas: ketebalanFinal,
        harga_satuan: hargaSatuanEfektif,
        jumlah: item.jumlah,
      });
    }

    const catatanBersih = typeof catatan === 'string' ? catatan.trim().slice(0, 500) : '';

    const [insertRes] = await conn.query(
      `INSERT INTO pesanan (user_id, total_harga, metode_pembayaran, bukti_pembayaran, catatan, status_pesanan)
       VALUES (?, ?, ?, NULL, ?, 'Menunggu')`,
      [req.user.id, totalHarga, metodeBayar, catatanBersih || null]
    );

    const pesananId = insertRes.insertId;

    for (const detail of preparedDetails) {
      await conn.query(
        `INSERT INTO detail_pesanan (pesanan_id, katalog_id, ukuran_kertas, ketebalan_kertas, harga_satuan, jumlah)
         VALUES (?, ?, ?, ?, ?, ?)`,
        [
          pesananId,
          detail.katalog_id,
          detail.ukuran_kertas,
          detail.ketebalan_kertas,
          detail.harga_satuan,
          detail.jumlah,
        ]
      );
    }

    for (const [katalogId, totalUsed] of stockUsage.entries()) {
      await conn.query('UPDATE katalog_layanan SET stok = stok - ? WHERE id = ?', [
        totalUsed,
        katalogId,
      ]);
    }

    await conn.commit();

    const [createdRows] = await pool.query(
      `SELECT p.id, p.user_id, p.total_harga, p.metode_pembayaran,
              p.bukti_pembayaran, p.catatan, p.status_pesanan, p.created_at,
              u.nama AS nama_pelanggan, u.email AS email_pelanggan, u.no_hp AS no_hp_pelanggan
       FROM pesanan p
       JOIN users u ON u.id = p.user_id
       WHERE p.id = ?`,
      [pesananId]
    );

    const [enriched] = await attachItemsToOrders(createdRows);
    return sendSuccess(res, 201, 'Pesanan berhasil dibuat', enriched);
  } catch (err) {
    await conn.rollback();
    return sendError(res, 500, 'Gagal membuat pesanan baru');
  } finally {
    conn.release();
  }
};

const uploadGambarPesanan = async (req, res) => {
  const pesananId = parsePositiveInt(req.params.id);
  const uploadedPath = req.file ? `/uploads/pesanan/${req.file.filename}` : null;

  if (!pesananId) {
    removeLocalUploadIfExists(uploadedPath);
    return sendError(res, 400, 'ID pesanan tidak valid');
  }

  if (!req.file) {
    return sendError(res, 400, 'File bukti pembayaran wajib diunggah pada field gambar');
  }

  try {
    const [rows] = await pool.query(
      'SELECT id, user_id, bukti_pembayaran, created_at FROM pesanan WHERE id = ?',
      [pesananId]
    );

    if (rows.length === 0) {
      removeLocalUploadIfExists(uploadedPath);
      return sendError(res, 404, 'Pesanan tidak ditemukan');
    }

    const order = rows[0];
    if (req.user.role !== 'admin' && order.user_id !== req.user.id) {
      removeLocalUploadIfExists(uploadedPath);
      return sendError(res, 403, 'Akses ditolak: Anda tidak dapat mengunggah bukti untuk pesanan ini');
    }

    const oldFile = order.bukti_pembayaran;

    await pool.query('UPDATE pesanan SET bukti_pembayaran = ? WHERE id = ?', [
      uploadedPath,
      pesananId,
    ]);

    if (oldFile && oldFile !== uploadedPath) {
      removeLocalUploadIfExists(oldFile);
    }

    return sendSuccess(res, 200, 'Bukti pembayaran berhasil diunggah', {
      id: order.id,
      kode_pesanan: formatKodePesanan(order.id, order.created_at),
      bukti_pembayaran: uploadedPath,
    });
  } catch (err) {
    removeLocalUploadIfExists(uploadedPath);
    return sendError(res, 500, 'Gagal menyimpan bukti pembayaran');
  }
};

const uploadDokumenPesanan = async (req, res) => {
  const pesananId = parsePositiveInt(req.params.id);
  const uploadedPath = req.file ? `/uploads/dokumen/${req.file.filename}` : null;

  if (!pesananId) {
    removeLocalUploadIfExists(uploadedPath);
    return sendError(res, 400, 'ID pesanan tidak valid');
  }

  if (!req.file) {
    return sendError(res, 400, 'File dokumen wajib diunggah pada field dokumen');
  }

  try {
    const [rows] = await pool.query(
      'SELECT id, user_id, created_at FROM pesanan WHERE id = ?',
      [pesananId]
    );

    if (rows.length === 0) {
      removeLocalUploadIfExists(uploadedPath);
      return sendError(res, 404, 'Pesanan tidak ditemukan');
    }

    const order = rows[0];
    if (req.user.role !== 'admin' && order.user_id !== req.user.id) {
      removeLocalUploadIfExists(uploadedPath);
      return sendError(res, 403, 'Akses ditolak: Anda tidak dapat mengunggah dokumen untuk pesanan ini');
    }

    const [[countRow]] = await pool.query(
      'SELECT COUNT(*) AS total FROM dokumen_pesanan WHERE pesanan_id = ?',
      [pesananId]
    );
    if (Number(countRow.total) >= MAX_DOKUMEN_PER_PESANAN) {
      removeLocalUploadIfExists(uploadedPath);
      return sendError(
        res,
        400,
        `Maksimal ${MAX_DOKUMEN_PER_PESANAN} file dokumen per pesanan`
      );
    }

    const namaFile = (req.body?.nama_file || req.file.originalname || req.file.filename)
      .toString()
      .trim()
      .slice(0, 255);
    const jumlahHalaman = parsePositiveInt(req.body?.jumlah_halaman);

    const [insertRes] = await pool.query(
      `INSERT INTO dokumen_pesanan (pesanan_id, nama_file, file_path, jumlah_halaman)
       VALUES (?, ?, ?, ?)`,
      [pesananId, namaFile, uploadedPath, jumlahHalaman]
    );

    return sendSuccess(res, 200, 'File dokumen cetak berhasil diunggah', {
      id: insertRes.insertId,
      pesanan_id: order.id,
      nama_file: namaFile,
      file_path: uploadedPath,
      jumlah_halaman: jumlahHalaman,
    });
  } catch (err) {
    removeLocalUploadIfExists(uploadedPath);
    return sendError(res, 500, 'Gagal menyimpan file dokumen cetak');
  }
};

const updateStatusPesanan = async (req, res) => {
  const pesananId = parsePositiveInt(req.params.id);
  const { status_pesanan } = req.body;

  if (!pesananId) {
    return sendError(res, 400, 'ID pesanan tidak valid');
  }

  if (!status_pesanan || !VALID_STATUS.includes(status_pesanan)) {
    return sendError(
      res,
      400,
      `status_pesanan tidak valid. Pilihan: ${VALID_STATUS.join(', ')}`
    );
  }

  try {
    const [existing] = await pool.query(
      'SELECT id, status_pesanan FROM pesanan WHERE id = ?',
      [pesananId]
    );
    if (existing.length === 0) {
      return sendError(res, 404, 'Pesanan tidak ditemukan');
    }

    if (existing[0].status_pesanan === 'Selesai') {
      return sendError(res, 400, 'Pesanan yang sudah Selesai tidak dapat diubah statusnya');
    }

    await pool.query('UPDATE pesanan SET status_pesanan = ? WHERE id = ?', [
      status_pesanan,
      pesananId,
    ]);

    const [rows] = await pool.query(
      `SELECT p.id, p.user_id, p.total_harga, p.metode_pembayaran,
              p.bukti_pembayaran, p.catatan, p.status_pesanan, p.created_at,
              u.nama AS nama_pelanggan, u.email AS email_pelanggan, u.no_hp AS no_hp_pelanggan
       FROM pesanan p
       JOIN users u ON u.id = p.user_id
       WHERE p.id = ?`,
      [pesananId]
    );

    const [enriched] = await attachItemsToOrders(rows);
    return sendSuccess(res, 200, 'Status pesanan berhasil diperbarui', enriched);
  } catch (err) {
    return sendError(res, 500, 'Gagal memperbarui status pesanan');
  }
};

const deletePesanan = async (req, res) => {
  const pesananId = parsePositiveInt(req.params.id);
  if (!pesananId) {
    return sendError(res, 400, 'ID pesanan tidak valid');
  }

  const conn = await pool.getConnection();
  try {
    await conn.beginTransaction();

    const [rows] = await conn.query(
      'SELECT id, bukti_pembayaran, status_pesanan, created_at FROM pesanan WHERE id = ? FOR UPDATE',
      [pesananId]
    );

    if (rows.length === 0) {
      await conn.rollback();
      return sendError(res, 404, 'Pesanan tidak ditemukan');
    }

    const order = rows[0];

    if (order.status_pesanan === 'Selesai') {
      await conn.rollback();
      return sendError(res, 400, 'Pesanan yang sudah Selesai tidak dapat dibatalkan atau dihapus');
    }

    const [dokRows] = await conn.query(
      'SELECT file_path FROM dokumen_pesanan WHERE pesanan_id = ?',
      [pesananId]
    );

    const [details] = await conn.query(
      'SELECT katalog_id, jumlah FROM detail_pesanan WHERE pesanan_id = ?',
      [pesananId]
    );
    for (const d of details) {
      await conn.query('UPDATE katalog_layanan SET stok = stok + ? WHERE id = ?', [
        d.jumlah,
        d.katalog_id,
      ]);
    }

    await conn.query('DELETE FROM pesanan WHERE id = ?', [pesananId]);
    await conn.commit();

    removeLocalUploadIfExists(order.bukti_pembayaran);
    for (const d of dokRows) {
      removeLocalUploadIfExists(d.file_path);
    }

    return sendSuccess(res, 200, 'Pesanan berhasil dibatalkan dan dihapus', {
      id: order.id,
      kode_pesanan: formatKodePesanan(order.id, order.created_at),
    });
  } catch (err) {
    await conn.rollback();
    return sendError(res, 500, 'Gagal menghapus pesanan');
  } finally {
    conn.release();
  }
};

module.exports = {
  getOpsiKatalog,
  getAllPesanan,
  getPesananById,
  createPesanan,
  uploadGambarPesanan,
  uploadDokumenPesanan,
  updateStatusPesanan,
  deletePesanan,
};
