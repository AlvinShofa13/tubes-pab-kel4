const express = require('express');
const {
  getOpsiKatalog,
  getAllPesanan,
  getPesananById,
  createPesanan,
  uploadGambarPesanan,
  uploadDokumenPesanan,
  updateStatusPesanan,
  deletePesanan,
} = require('../controllers/pesananController');
const { verifyToken, authorizeRole } = require('../middlewares/authMiddleware');
const { handleUploadPesanan, handleUploadDokumen } = require('../middlewares/uploadMiddleware');

const router = express.Router();

// Helper read-only untuk daftar layanan/ATK pada form pemesanan
router.get('/pesanan/opsi-katalog', verifyToken, getOpsiKatalog);

// Endpoint Modul 3 (Pesanan, Upload Gambar/Dokumen & Status Pick-Up)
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
router.post(
  '/pesanan/:id/upload-dokumen',
  verifyToken,
  authorizeRole('pelanggan'),
  handleUploadDokumen,
  uploadDokumenPesanan
);
router.put(
  '/pesanan/:id/status',
  verifyToken,
  authorizeRole('admin'),
  updateStatusPesanan
);
router.delete('/pesanan/:id', verifyToken, authorizeRole('admin'), deletePesanan);

module.exports = router;
