const fs = require('fs');
const path = require('path');
const multer = require('multer');
const { sendError } = require('../utils/responseHelper');

const UPLOAD_DIR = path.join(__dirname, '..', '..', 'uploads', 'pesanan');

if (!fs.existsSync(UPLOAD_DIR)) {
  fs.mkdirSync(UPLOAD_DIR, { recursive: true });
}

const ALLOWED_MIME_TYPES = new Set(['image/jpeg', 'image/jpg', 'image/png']);
const ALLOWED_EXTENSIONS = new Set(['.jpg', '.jpeg', '.png']);
const MAX_FILE_SIZE = 5 * 1024 * 1024; // 5 MB

const storage = multer.diskStorage({
  destination: (req, file, cb) => {
    if (!fs.existsSync(UPLOAD_DIR)) {
      fs.mkdirSync(UPLOAD_DIR, { recursive: true });
    }
    cb(null, UPLOAD_DIR);
  },
  filename: (req, file, cb) => {
    const ext = path.extname(file.originalname || '').toLowerCase() || '.jpg';
    const safeExt = ALLOWED_EXTENSIONS.has(ext) ? ext : '.jpg';
    const orderId = req.params.id ? String(req.params.id).replace(/[^0-9]/g, '') : '0';
    const uniqueSuffix = `${Date.now()}-${Math.round(Math.random() * 1e6)}`;
    cb(null, `pesanan-${orderId}-${uniqueSuffix}${safeExt}`);
  },
});

const fileFilter = (req, file, cb) => {
  const mime = (file.mimetype || '').toLowerCase();
  const ext = path.extname(file.originalname || '').toLowerCase();

  if (ALLOWED_MIME_TYPES.has(mime) && (!ext || ALLOWED_EXTENSIONS.has(ext))) {
    return cb(null, true);
  }

  const err = new Error('Format file tidak didukung. Hanya gambar JPG dan PNG yang diperbolehkan');
  err.status = 400;
  return cb(err, false);
};

const upload = multer({
  storage,
  fileFilter,
  limits: { fileSize: MAX_FILE_SIZE },
});

const handleUploadPesanan = (req, res, next) => {
  upload.single('gambar')(req, res, (err) => {
    if (!err) {
      return next();
    }

    if (err instanceof multer.MulterError) {
      if (err.code === 'LIMIT_FILE_SIZE') {
        return sendError(res, 400, 'Ukuran file gambar maksimal 5 MB');
      }
      return sendError(res, 400, `Gagal mengunggah gambar: ${err.message}`);
    }

    return sendError(res, err.status || 400, err.message || 'File gambar tidak valid');
  });
};

module.exports = {
  handleUploadPesanan,
  UPLOAD_DIR,
};
