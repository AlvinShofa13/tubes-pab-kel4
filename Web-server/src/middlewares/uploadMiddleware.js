const fs = require('fs');
const path = require('path');
const multer = require('multer');
const { sendError } = require('../utils/responseHelper');

const UPLOAD_DIR = path.join(__dirname, '..', '..', 'uploads', 'pesanan');
const UPLOAD_DOC_DIR = path.join(__dirname, '..', '..', 'uploads', 'dokumen');
const UPLOAD_KATALOG_DIR = path.join(__dirname, '..', '..', 'uploads', 'katalog');

if (!fs.existsSync(UPLOAD_DIR)) {
  fs.mkdirSync(UPLOAD_DIR, { recursive: true });
}
if (!fs.existsSync(UPLOAD_DOC_DIR)) {
  fs.mkdirSync(UPLOAD_DOC_DIR, { recursive: true });
}
if (!fs.existsSync(UPLOAD_KATALOG_DIR)) {
  fs.mkdirSync(UPLOAD_KATALOG_DIR, { recursive: true });
}

const ALLOWED_IMAGE_MIMES = new Set(['image/jpeg', 'image/jpg', 'image/png']);
const ALLOWED_IMAGE_EXTS = new Set(['.jpg', '.jpeg', '.png']);
const MAX_IMAGE_SIZE = 5 * 1024 * 1024; // 5 MB

const ALLOWED_DOC_MIMES = new Set([
  'application/pdf',
  'application/msword',
  'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
  'image/jpeg',
  'image/jpg',
  'image/png',
]);
const ALLOWED_DOC_EXTS = new Set(['.pdf', '.doc', '.docx', '.jpg', '.jpeg', '.png']);
const MAX_DOC_SIZE = 10 * 1024 * 1024; // 10 MB

const imageStorage = multer.diskStorage({
  destination: (req, file, cb) => {
    if (!fs.existsSync(UPLOAD_DIR)) {
      fs.mkdirSync(UPLOAD_DIR, { recursive: true });
    }
    cb(null, UPLOAD_DIR);
  },
  filename: (req, file, cb) => {
    const ext = path.extname(file.originalname || '').toLowerCase() || '.jpg';
    const safeExt = ALLOWED_IMAGE_EXTS.has(ext) ? ext : '.jpg';
    const orderId = req.params.id ? String(req.params.id).replace(/[^0-9]/g, '') : '0';
    const uniqueSuffix = `${Date.now()}-${Math.round(Math.random() * 1e6)}`;
    cb(null, `pesanan-${orderId}-${uniqueSuffix}${safeExt}`);
  },
});

const imageFilter = (req, file, cb) => {
  const mime = (file.mimetype || '').toLowerCase();
  const ext = path.extname(file.originalname || '').toLowerCase();

  if (ALLOWED_IMAGE_MIMES.has(mime) && (!ext || ALLOWED_IMAGE_EXTS.has(ext))) {
    return cb(null, true);
  }

  const err = new Error('Format file tidak didukung. Hanya gambar JPG dan PNG yang diperbolehkan');
  err.status = 400;
  return cb(err, false);
};

const docStorage = multer.diskStorage({
  destination: (req, file, cb) => {
    if (!fs.existsSync(UPLOAD_DOC_DIR)) {
      fs.mkdirSync(UPLOAD_DOC_DIR, { recursive: true });
    }
    cb(null, UPLOAD_DOC_DIR);
  },
  filename: (req, file, cb) => {
    const ext = path.extname(file.originalname || '').toLowerCase() || '.pdf';
    const safeExt = ALLOWED_DOC_EXTS.has(ext) ? ext : '.pdf';
    const orderId = req.params.id ? String(req.params.id).replace(/[^0-9]/g, '') : '0';
    const uniqueSuffix = `${Date.now()}-${Math.round(Math.random() * 1e6)}`;
    cb(null, `dokumen-${orderId}-${uniqueSuffix}${safeExt}`);
  },
});

const docFilter = (req, file, cb) => {
  const mime = (file.mimetype || '').toLowerCase();
  const ext = path.extname(file.originalname || '').toLowerCase();

  if (ALLOWED_DOC_EXTS.has(ext) || ALLOWED_DOC_MIMES.has(mime)) {
    return cb(null, true);
  }

  const err = new Error(
    'Format dokumen tidak didukung. Gunakan PDF, DOC, DOCX, JPG, atau PNG'
  );
  err.status = 400;
  return cb(err, false);
};

const katalogStorage = multer.diskStorage({
  destination: (req, file, cb) => {
    if (!fs.existsSync(UPLOAD_KATALOG_DIR)) {
      fs.mkdirSync(UPLOAD_KATALOG_DIR, { recursive: true });
    }
    cb(null, UPLOAD_KATALOG_DIR);
  },
  filename: (req, file, cb) => {
    const ext = path.extname(file.originalname || '').toLowerCase() || '.jpg';
    const safeExt = ALLOWED_IMAGE_EXTS.has(ext) ? ext : '.jpg';
    const uniqueSuffix = `${Date.now()}-${Math.round(Math.random() * 1e6)}`;
    cb(null, `katalog-${uniqueSuffix}${safeExt}`);
  },
});

const uploadImage = multer({
  storage: imageStorage,
  fileFilter: imageFilter,
  limits: { fileSize: MAX_IMAGE_SIZE },
});

const uploadDoc = multer({
  storage: docStorage,
  fileFilter: docFilter,
  limits: { fileSize: MAX_DOC_SIZE },
});

const uploadKatalog = multer({
  storage: katalogStorage,
  fileFilter: imageFilter,
  limits: { fileSize: MAX_IMAGE_SIZE },
});

const handleUploadPesanan = (req, res, next) => {
  uploadImage.single('gambar')(req, res, (err) => {
    if (!err) return next();

    if (err instanceof multer.MulterError) {
      if (err.code === 'LIMIT_FILE_SIZE') {
        return sendError(res, 400, 'Ukuran file gambar maksimal 5 MB');
      }
      return sendError(res, 400, `Gagal mengunggah gambar: ${err.message}`);
    }

    return sendError(res, err.status || 400, err.message || 'File gambar tidak valid');
  });
};

const handleUploadDokumen = (req, res, next) => {
  uploadDoc.single('dokumen')(req, res, (err) => {
    if (!err) return next();

    if (err instanceof multer.MulterError) {
      if (err.code === 'LIMIT_FILE_SIZE') {
        return sendError(res, 400, 'Ukuran file dokumen maksimal 10 MB');
      }
      return sendError(res, 400, `Gagal mengunggah dokumen: ${err.message}`);
    }

    return sendError(res, err.status || 400, err.message || 'File dokumen tidak valid');
  });
};

const handleUploadKatalog = (req, res, next) => {
  uploadKatalog.single('gambar')(req, res, (err) => {
    if (!err) return next();

    if (err instanceof multer.MulterError) {
      if (err.code === 'LIMIT_FILE_SIZE') {
        return sendError(res, 400, 'Ukuran file gambar maksimal 5 MB');
      }
      return sendError(res, 400, `Gagal mengunggah gambar katalog: ${err.message}`);
    }

    return sendError(res, err.status || 400, err.message || 'File gambar tidak valid');
  });
};

module.exports = {
  handleUploadPesanan,
  handleUploadDokumen,
  handleUploadKatalog,
  UPLOAD_DIR,
  UPLOAD_DOC_DIR,
  UPLOAD_KATALOG_DIR,
};
