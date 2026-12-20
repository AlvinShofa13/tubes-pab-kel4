const express = require('express');
const {
  getOpsiKatalog,
  getAllPesanan,
  getPesananById,
  createPesanan,
  uploadGambarPesanan,
  updateStatusPesanan,
  deletePesanan,
} = require('../controllers/pesananController');
const { verifyToken, authorizeRole } = require('../middlewares/authMiddleware');
const { handleUploadPesanan } = require('../middlewares/uploadMiddleware');

const router = express.Router();

// Helper read-only untuk daftar layanan/ATK pada form pemesanan
router.get('/pesanan/opsi-katalog', verifyToken, getOpsiKatalog);

// 6 Endpoint Utama Modul 3 (Pesanan, Upload Gambar & Status Pick-Up)
router.get('/pesanan', verifyToken, getAllPesanan);
router.get('/pesanan/:id', verifyToken, getPesananById);
router.post('/pesanan', verifyToken, authorizeRole('pelanggan'), createPesanan);
router.post(
  '/pesanan/:id/upload',
  verifyToken,
  authorizeRole('pelanggan'),
  handleUploadPesanan,
  uploadGambarPesanan
);
router.put(
  '/pesanan/:id/status',
  verifyToken,
  authorizeRole('admin'),
  updateStatusPesanan
);
router.delete('/pesanan/:id', verifyToken, authorizeRole('admin'), deletePesanan);

module.exports = router;
