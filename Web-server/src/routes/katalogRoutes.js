const express = require('express');
const {
  ambilSemuaKatalog,
  ambilDetailKatalog,
  tambahKatalog,
  ubahKatalog,
  hapusKatalog,
} = require('../controllers/katalogController');
const { verifyToken, authorizeRole } = require('../middlewares/authMiddleware');
const { handleUploadKatalog } = require('../middlewares/uploadMiddleware');

const router = express.Router();

// Katalog dapat dibaca publik agar tamu dapat melihat layanan sebelum login.
router.get('/', ambilSemuaKatalog);
router.get('/:id', ambilDetailKatalog);

// Operasi tulis katalog wajib token admin.
router.post('/', verifyToken, authorizeRole('admin'), handleUploadKatalog, tambahKatalog);
router.put('/:id', verifyToken, authorizeRole('admin'), handleUploadKatalog, ubahKatalog);
router.delete('/:id', verifyToken, authorizeRole('admin'), hapusKatalog);

module.exports = router;
