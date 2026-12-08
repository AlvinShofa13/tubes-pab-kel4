require('dotenv').config();
const path = require('path');
const express = require('express');
const cors = require('cors');
const authRoutes = require('./src/routes/authRoutes');
const { sendSuccess, sendError } = require('./src/utils/responseHelper');

const app = express();
const PORT = process.env.PORT || 3000;

app.use(cors());
app.use(express.json());
app.use(express.urlencoded({ extended: true }));

app.use('/uploads', express.static(path.join(__dirname, 'uploads')));

app.get('/api/health', (req, res) => {
  return sendSuccess(res, 200, 'Server Fotocopy Rangkuti berjalan normal', { uptime: process.uptime() });
});

app.use('/api', authRoutes);

app.use((req, res) => {
  return sendError(res, 404, 'Endpoint tidak ditemukan');
});

app.use((err, req, res, next) => {
  return sendError(res, err.status || 500, err.message || 'Terjadi kesalahan pada server');
});

app.listen(PORT, () => {
  console.log(`Server berjalan di http://localhost:${PORT}`);
});
