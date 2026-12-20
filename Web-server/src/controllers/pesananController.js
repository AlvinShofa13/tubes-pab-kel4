const fs = require('fs');
const path = require('path');
const pool = require('../config/db');
const { sendSuccess, sendError } = require('../utils/responseHelper');

const VALID_STATUS = ['Menunggu', 'Diproses', 'Siap Diambil', 'Selesai'];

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

const attachItemsToOrders = async (orders) => {
  if (!orders || orders.length === 0) return [];

  const orderIds = orders.map((o) => o.id);
  const [detailRows] = await pool.query(
    `SELECT dp.id, dp.pesanan_id, dp.katalog_id, dp.jumlah, dp.subtotal,
            kl.nama_item, kl.kategori, kl.spesifikasi, kl.harga AS harga_satuan
     FROM detail_pesanan dp
     JOIN katalog_layanan kl ON kl.id = dp.katalog_id
     WHERE dp.pesanan_id IN (?)
     ORDER BY dp.id ASC`,
    [orderIds]
  );

  const itemsByOrder = new Map();
  for (const row of detailRows) {
    if (!itemsByOrder.has(row.pesanan_id)) {
      itemsByOrder.set(row.pesanan_id, []);
    }
    itemsByOrder.get(row.pesanan_id).push({
      id: row.id,
      katalog_id: row.katalog_id,
      nama_item: row.nama_item,
      kategori: row.kategori,
      spesifikasi: row.spesifikasi,
      harga_satuan: row.harga_satuan,
      jumlah: row.jumlah,
      subtotal: row.subtotal,
    });
  }

  return orders.map((order) => {
    const items = itemsByOrder.get(order.id) || [];
    const ringkasan_item = items.map((it) => `${it.nama_item} (${it.jumlah}x)`).join(', ');
    return {
      ...order,
      ringkasan_item,
      items,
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
      `SELECT p.id, p.user_id, p.kode_pesanan, p.total_harga, p.catatan_cetak,
              p.file_gambar, p.status_pesanan, p.created_at,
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
      `SELECT p.id, p.user_id, p.kode_pesanan, p.total_harga, p.catatan_cetak,
              p.file_gambar, p.status_pesanan, p.created_at,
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
  const { catatan_cetak, items } = req.body;

  if (!Array.isArray(items) || items.length === 0) {
    return sendError(res, 400, 'Minimal satu item layanan/ATK wajib dipilih');
  }

  // Gabungkan item duplikat berdasarkan katalog_id agar stok & subtotal akurat
  const mergedItems = new Map();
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
    mergedItems.set(katalogId, (mergedItems.get(katalogId) || 0) + jumlah);
  }

  const katalogIds = Array.from(mergedItems.keys());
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
    let totalHarga = 0;
    const preparedDetails = [];

    for (const [katalogId, jumlah] of mergedItems.entries()) {
      const katalog = katalogMap.get(katalogId);
      if (!katalog) {
        await conn.rollback();
        return sendError(res, 400, `Item katalog dengan ID ${katalogId} tidak ditemukan`);
      }

      if (katalog.stok < jumlah) {
        await conn.rollback();
        return sendError(
          res,
          400,
          `Stok ${katalog.nama_item} tidak mencukupi (tersisa ${katalog.stok})`
        );
      }

      const subtotal = Number(katalog.harga) * jumlah;
      totalHarga += subtotal;
      preparedDetails.push({
        katalog_id: katalogId,
        nama_item: katalog.nama_item,
        kategori: katalog.kategori,
        spesifikasi: katalog.spesifikasi,
        harga_satuan: Number(katalog.harga),
        jumlah,
        subtotal,
      });
    }

    const tempKode = `TMP-${Date.now()}-${Math.round(Math.random() * 1e5)}`;
    const catatanBersih = typeof catatan_cetak === 'string' ? catatan_cetak.trim() : '';

    const [insertRes] = await conn.query(
      `INSERT INTO pesanan (user_id, kode_pesanan, total_harga, catatan_cetak, file_gambar, status_pesanan)
       VALUES (?, ?, ?, ?, NULL, 'Menunggu')`,
      [req.user.id, tempKode, totalHarga, catatanBersih || null]
    );

    const pesananId = insertRes.insertId;
    const year = new Date().getFullYear();
    const kodePesanan = `ORD-${year}${String(pesananId).padStart(4, '0')}`;

    await conn.query('UPDATE pesanan SET kode_pesanan = ? WHERE id = ?', [
      kodePesanan,
      pesananId,
    ]);

    for (const detail of preparedDetails) {
      await conn.query(
        `INSERT INTO detail_pesanan (pesanan_id, katalog_id, jumlah, subtotal)
         VALUES (?, ?, ?, ?)`,
        [pesananId, detail.katalog_id, detail.jumlah, detail.subtotal]
      );

      await conn.query('UPDATE katalog_layanan SET stok = stok - ? WHERE id = ?', [
        detail.jumlah,
        detail.katalog_id,
      ]);
    }

    await conn.commit();

    const [createdRows] = await pool.query(
      `SELECT p.id, p.user_id, p.kode_pesanan, p.total_harga, p.catatan_cetak,
              p.file_gambar, p.status_pesanan, p.created_at,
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
    return sendError(res, 400, 'File gambar wajib diunggah pada field gambar');
  }

  try {
    const [rows] = await pool.query(
      'SELECT id, user_id, kode_pesanan, file_gambar FROM pesanan WHERE id = ?',
      [pesananId]
    );

    if (rows.length === 0) {
      removeLocalUploadIfExists(uploadedPath);
      return sendError(res, 404, 'Pesanan tidak ditemukan');
    }

    const order = rows[0];
    if (req.user.role !== 'admin' && order.user_id !== req.user.id) {
      removeLocalUploadIfExists(uploadedPath);
      return sendError(res, 403, 'Akses ditolak: Anda tidak dapat mengunggah gambar untuk pesanan ini');
    }

    const oldFile = order.file_gambar;

    await pool.query('UPDATE pesanan SET file_gambar = ? WHERE id = ?', [
      uploadedPath,
      pesananId,
    ]);

    if (oldFile && oldFile !== uploadedPath) {
      removeLocalUploadIfExists(oldFile);
    }

    return sendSuccess(res, 200, 'Gambar lampiran pesanan berhasil diunggah', {
      id: order.id,
      kode_pesanan: order.kode_pesanan,
      file_gambar: uploadedPath,
    });
  } catch (err) {
    removeLocalUploadIfExists(uploadedPath);
    return sendError(res, 500, 'Gagal menyimpan gambar pesanan');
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
    const [existing] = await pool.query('SELECT id FROM pesanan WHERE id = ?', [pesananId]);
    if (existing.length === 0) {
      return sendError(res, 404, 'Pesanan tidak ditemukan');
    }

    await pool.query('UPDATE pesanan SET status_pesanan = ? WHERE id = ?', [
      status_pesanan,
      pesananId,
    ]);

    const [rows] = await pool.query(
      `SELECT p.id, p.user_id, p.kode_pesanan, p.total_harga, p.catatan_cetak,
              p.file_gambar, p.status_pesanan, p.created_at,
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
      'SELECT id, kode_pesanan, file_gambar, status_pesanan FROM pesanan WHERE id = ? FOR UPDATE',
      [pesananId]
    );

    if (rows.length === 0) {
      await conn.rollback();
      return sendError(res, 404, 'Pesanan tidak ditemukan');
    }

    const order = rows[0];

    // Kembalikan stok katalog jika pesanan dibatalkan sebelum selesai
    if (order.status_pesanan !== 'Selesai') {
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
    }

    await conn.query('DELETE FROM pesanan WHERE id = ?', [pesananId]);
    await conn.commit();

    removeLocalUploadIfExists(order.file_gambar);

    return sendSuccess(res, 200, 'Pesanan berhasil dibatalkan dan dihapus', {
      id: order.id,
      kode_pesanan: order.kode_pesanan,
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
  updateStatusPesanan,
  deletePesanan,
};
