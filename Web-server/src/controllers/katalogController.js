const fs = require('fs');
const path = require('path');
const pool = require('../config/db');
const { sendSuccess, sendError } = require('../utils/responseHelper');

const KATEGORI_VALID = ['ATK', 'Printing', 'Penjilidan'];

const parseNonNegativeInt = (value) => {
  if (value === undefined || value === null || value === '') return null;
  const num = Number(value);
  if (!Number.isInteger(num) || num < 0) return null;
  return num;
};

const parseId = (value) => {
  const num = Number(value);
  if (!Number.isInteger(num) || num <= 0) return null;
  return num;
};

const removeLocalKatalogFile = (relativeUrl) => {
  if (!relativeUrl || typeof relativeUrl !== 'string') return;
  if (!relativeUrl.startsWith('/uploads/katalog/')) return;
  const fileName = path.basename(relativeUrl);
  const fullPath = path.join(__dirname, '..', '..', 'uploads', 'katalog', fileName);
  if (fs.existsSync(fullPath)) {
    fs.unlink(fullPath, () => {});
  }
};

const validateKatalogPayload = (body, existing = null) => {
  const namaItem = (body.nama_item ?? existing?.nama_item ?? '').toString().trim();
  const kategori = (body.kategori ?? existing?.kategori ?? '').toString().trim();
  const spesifikasi = (body.spesifikasi ?? existing?.spesifikasi ?? '').toString().trim();
  const harga = body.harga !== undefined && body.harga !== ''
    ? parseNonNegativeInt(body.harga)
    : existing?.harga ?? null;
  const stok = body.stok !== undefined && body.stok !== ''
    ? parseNonNegativeInt(body.stok)
    : existing?.stok ?? null;

  if (!namaItem) return { error: 'Nama item wajib diisi' };
  if (namaItem.length > 150) return { error: 'Nama item maksimal 150 karakter' };
  if (!KATEGORI_VALID.includes(kategori)) {
    return { error: `Kategori tidak valid (pilih ${KATEGORI_VALID.join(', ')})` };
  }
  if (!spesifikasi) return { error: 'Spesifikasi wajib diisi' };
  if (spesifikasi.length > 150) return { error: 'Spesifikasi maksimal 150 karakter' };
  if (harga === null) return { error: 'Harga harus berupa bilangan bulat tidak negatif' };
  if (stok === null) return { error: 'Stok harus berupa bilangan bulat tidak negatif' };

  return { data: { nama_item: namaItem, kategori, spesifikasi, harga, stok } };
};

const ambilSemuaKatalog = async (req, res) => {
  const kataKunci = req.query.search ? req.query.search.trim() : '';
  const kategori = req.query.kategori ? req.query.kategori.trim() : '';

  if (kategori && !KATEGORI_VALID.includes(kategori)) {
    return sendError(res, 400, 'Kategori tidak valid (pilih ATK, Printing, atau Penjilidan)');
  }

  let halaman = Number(req.query.page) || 1;
  let batas = Number(req.query.limit) || 20;
  if (halaman < 1) halaman = 1;
  if (batas < 1) batas = 20;
  if (batas > 100) batas = 100;
  const offset = (halaman - 1) * batas;

  const daftarKondisi = [];
  const daftarParameter = [];

  if (kataKunci) {
    daftarKondisi.push('(nama_item LIKE ? OR spesifikasi LIKE ?)');
    daftarParameter.push(`%${kataKunci}%`, `%${kataKunci}%`);
  }

  if (kategori) {
    daftarKondisi.push('kategori = ?');
    daftarParameter.push(kategori);
  }

  let querySql =
    'SELECT id, nama_item, kategori, spesifikasi, harga, stok, gambar_url, created_at FROM katalog_layanan';
  if (daftarKondisi.length > 0) {
    querySql += ' WHERE ' + daftarKondisi.join(' AND ');
  }
  querySql += ' ORDER BY id DESC LIMIT ? OFFSET ?';
  daftarParameter.push(batas, offset);

  try {
    const [daftarKatalog] = await pool.query(querySql, daftarParameter);
    return sendSuccess(res, 200, 'Daftar katalog berhasil diambil', daftarKatalog);
  } catch (err) {
    return sendError(res, 500, 'Gagal mengambil daftar katalog');
  }
};

const ambilDetailKatalog = async (req, res) => {
  const id = parseId(req.params.id);
  if (!id) return sendError(res, 400, 'ID katalog tidak valid');

  try {
    const [rows] = await pool.query(
      'SELECT id, nama_item, kategori, spesifikasi, harga, stok, gambar_url, created_at FROM katalog_layanan WHERE id = ?',
      [id]
    );
    if (rows.length === 0) {
      return sendError(res, 404, 'Item katalog tidak ditemukan');
    }
    return sendSuccess(res, 200, 'Detail katalog berhasil diambil', rows[0]);
  } catch (err) {
    return sendError(res, 500, 'Gagal mengambil detail katalog');
  }
};

const tambahKatalog = async (req, res) => {
  const uploadedPath = req.file ? `/uploads/katalog/${req.file.filename}` : null;
  const validation = validateKatalogPayload(req.body || {});

  if (validation.error) {
    removeLocalKatalogFile(uploadedPath);
    return sendError(res, 400, validation.error);
  }

  const { nama_item, kategori, spesifikasi, harga, stok } = validation.data;
  const gambarUrl = uploadedPath || (req.body?.gambar_url ? String(req.body.gambar_url).trim() : null);

  try {
    const [result] = await pool.query(
      `INSERT INTO katalog_layanan (nama_item, kategori, spesifikasi, harga, stok, gambar_url)
       VALUES (?, ?, ?, ?, ?, ?)`,
      [nama_item, kategori, spesifikasi, harga, stok, gambarUrl || null]
    );

    const [rows] = await pool.query(
      'SELECT id, nama_item, kategori, spesifikasi, harga, stok, gambar_url, created_at FROM katalog_layanan WHERE id = ?',
      [result.insertId]
    );
    return sendSuccess(res, 201, 'Item katalog berhasil ditambahkan', rows[0]);
  } catch (err) {
    removeLocalKatalogFile(uploadedPath);
    return sendError(res, 500, 'Gagal menambahkan item katalog');
  }
};

const ubahKatalog = async (req, res) => {
  const id = parseId(req.params.id);
  const uploadedPath = req.file ? `/uploads/katalog/${req.file.filename}` : null;

  if (!id) {
    removeLocalKatalogFile(uploadedPath);
    return sendError(res, 400, 'ID katalog tidak valid');
  }

  try {
    const [existingRows] = await pool.query(
      'SELECT id, nama_item, kategori, spesifikasi, harga, stok, gambar_url FROM katalog_layanan WHERE id = ?',
      [id]
    );
    if (existingRows.length === 0) {
      removeLocalKatalogFile(uploadedPath);
      return sendError(res, 404, 'Item katalog tidak ditemukan');
    }

    const existing = existingRows[0];
    const validation = validateKatalogPayload(req.body || {}, existing);
    if (validation.error) {
      removeLocalKatalogFile(uploadedPath);
      return sendError(res, 400, validation.error);
    }

    const { nama_item, kategori, spesifikasi, harga, stok } = validation.data;
    let gambarUrl = existing.gambar_url;
    if (uploadedPath) {
      gambarUrl = uploadedPath;
    } else if (req.body && Object.prototype.hasOwnProperty.call(req.body, 'gambar_url')) {
      const rawGambar = req.body.gambar_url ? String(req.body.gambar_url).trim() : '';
      gambarUrl = rawGambar || null;
    }

    await pool.query(
      `UPDATE katalog_layanan
       SET nama_item = ?, kategori = ?, spesifikasi = ?, harga = ?, stok = ?, gambar_url = ?
       WHERE id = ?`,
      [nama_item, kategori, spesifikasi, harga, stok, gambarUrl || null, id]
    );

    if (existing.gambar_url && existing.gambar_url !== gambarUrl) {
      removeLocalKatalogFile(existing.gambar_url);
    }

    const [rows] = await pool.query(
      'SELECT id, nama_item, kategori, spesifikasi, harga, stok, gambar_url, created_at FROM katalog_layanan WHERE id = ?',
      [id]
    );
    return sendSuccess(res, 200, 'Item katalog berhasil diperbarui', rows[0]);
  } catch (err) {
    removeLocalKatalogFile(uploadedPath);
    return sendError(res, 500, 'Gagal memperbarui item katalog');
  }
};

const hapusKatalog = async (req, res) => {
  const id = parseId(req.params.id);
  if (!id) return sendError(res, 400, 'ID katalog tidak valid');

  try {
    const [rows] = await pool.query('SELECT id, gambar_url FROM katalog_layanan WHERE id = ?', [id]);
    if (rows.length === 0) {
      return sendError(res, 404, 'Item katalog tidak ditemukan');
    }

    try {
      await pool.query('DELETE FROM katalog_layanan WHERE id = ?', [id]);
    } catch (err) {
      if (err && (err.code === 'ER_ROW_IS_REFERENCED_2' || err.errno === 1451)) {
        return sendError(
          res,
          409,
          'Item katalog tidak dapat dihapus karena sudah digunakan pada pesanan'
        );
      }
      throw err;
    }

    removeLocalKatalogFile(rows[0].gambar_url);
    return sendSuccess(res, 200, 'Item katalog berhasil dihapus', { id });
  } catch (err) {
    return sendError(res, 500, 'Gagal menghapus item katalog');
  }
};

module.exports = {
  ambilSemuaKatalog,
  ambilDetailKatalog,
  tambahKatalog,
  ubahKatalog,
  hapusKatalog,
};
