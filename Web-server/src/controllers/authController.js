const bcrypt = require('bcryptjs');
const jwt = require('jsonwebtoken');
const pool = require('../config/db');
const { sendSuccess, sendError } = require('../utils/responseHelper');

const register = async (req, res) => {
  const { nama, email, password, no_hp } = req.body;

  if (!nama || !email || !password || !no_hp) {
    return sendError(res, 400, 'Semua field (nama, email, password, no_hp) wajib diisi');
  }

  try {
    const [existing] = await pool.query('SELECT id FROM users WHERE email = ?', [email]);
    if (existing.length > 0) {
      return sendError(res, 400, 'Email sudah terdaftar');
    }

    const hashedPassword = await bcrypt.hash(password, 10);
    const role = 'pelanggan';

    const [result] = await pool.query(
      'INSERT INTO users (nama, email, password, no_hp, role) VALUES (?, ?, ?, ?, ?)',
      [nama, email, hashedPassword, no_hp, role]
    );

    return sendSuccess(res, 201, 'Registrasi berhasil', {
      id: result.insertId,
      nama,
      email,
      no_hp,
      role,
    });
  } catch (err) {
    return sendError(res, 500, 'Gagal melakukan registrasi');
  }
};

const login = async (req, res) => {
  const { email, password } = req.body;

  if (!email || !password) {
    return sendError(res, 400, 'Email dan password wajib diisi');
  }

  try {
    const [rows] = await pool.query(
      'SELECT id, nama, email, password, no_hp, role, created_at FROM users WHERE email = ?',
      [email]
    );

    if (rows.length === 0) {
      return sendError(res, 401, 'Email atau password salah');
    }

    const user = rows[0];
    const isMatch = await bcrypt.compare(password, user.password);
    if (!isMatch) {
      return sendError(res, 401, 'Email atau password salah');
    }

    const token = jwt.sign(
      { id: user.id, email: user.email, role: user.role },
      process.env.JWT_SECRET,
      { expiresIn: process.env.JWT_EXPIRES_IN || '7d' }
    );

    return sendSuccess(res, 200, 'Login berhasil', {
      token,
      user: {
        id: user.id,
        nama: user.nama,
        email: user.email,
        no_hp: user.no_hp,
        role: user.role,
        created_at: user.created_at,
      },
    });
  } catch (err) {
    return sendError(res, 500, 'Gagal melakukan login');
  }
};

const logout = async (req, res) => {
  return sendSuccess(res, 200, 'Logout berhasil', null);
};

const getProfile = async (req, res) => {
  try {
    const [rows] = await pool.query(
      'SELECT id, nama, email, no_hp, role, created_at FROM users WHERE id = ?',
      [req.user.id]
    );

    if (rows.length === 0) {
      return sendError(res, 404, 'User tidak ditemukan');
    }

    return sendSuccess(res, 200, 'Profil berhasil diambil', rows[0]);
  } catch (err) {
    return sendError(res, 500, 'Gagal mengambil profil');
  }
};

const updateProfile = async (req, res) => {
  const { nama, email, no_hp } = req.body;

  if (!nama || !email || !no_hp) {
    return sendError(res, 400, 'Field nama, email, dan no_hp wajib diisi');
  }

  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
    return sendError(res, 400, 'Format email tidak valid');
  }

  try {
    const [existing] = await pool.query(
      'SELECT id FROM users WHERE email = ? AND id <> ?',
      [email, req.user.id]
    );
    if (existing.length > 0) {
      return sendError(res, 400, 'Email sudah digunakan akun lain');
    }

    await pool.query(
      'UPDATE users SET nama = ?, email = ?, no_hp = ? WHERE id = ?',
      [nama, email, no_hp, req.user.id]
    );

    const [rows] = await pool.query(
      'SELECT id, nama, email, no_hp, role, created_at FROM users WHERE id = ?',
      [req.user.id]
    );

    return sendSuccess(res, 200, 'Profil berhasil diperbarui', rows[0]);
  } catch (err) {
    return sendError(res, 500, 'Gagal memperbarui profil');
  }
};

const updatePassword = async (req, res) => {
  const { password_lama, password_baru } = req.body;

  if (!password_lama || !password_baru) {
    return sendError(res, 400, 'Password lama dan password baru wajib diisi');
  }

  if (String(password_baru).length < 8) {
    return sendError(res, 400, 'Password baru minimal 8 karakter');
  }

  if (password_lama === password_baru) {
    return sendError(res, 400, 'Password baru tidak boleh sama dengan password lama');
  }

  try {
    const [rows] = await pool.query(
      'SELECT password FROM users WHERE id = ?',
      [req.user.id]
    );

    if (rows.length === 0) {
      return sendError(res, 404, 'User tidak ditemukan');
    }

    const isMatch = await bcrypt.compare(password_lama, rows[0].password);
    if (!isMatch) {
      // Gunakan 400 (bukan 401) agar sesi login Android tidak ikut terhapus.
      return sendError(res, 400, 'Password lama tidak sesuai');
    }

    const hashedPassword = await bcrypt.hash(password_baru, 10);
    await pool.query('UPDATE users SET password = ? WHERE id = ?', [hashedPassword, req.user.id]);

    return sendSuccess(res, 200, 'Password berhasil diperbarui', null);
  } catch (err) {
    return sendError(res, 500, 'Gagal memperbarui password');
  }
};

module.exports = {
  register,
  login,
  logout,
  getProfile,
  updateProfile,
  updatePassword,
};
