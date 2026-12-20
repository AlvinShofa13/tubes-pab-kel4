const pool = require('../config/db');
const { sendSuccess, sendError } = require('../utils/responseHelper');

const KATEGORI_VALID = ['ATK', 'Printing', 'Penjilidan'];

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
  if (batas > 50) batas = 50;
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

module.exports = {
  ambilSemuaKatalog,
};
