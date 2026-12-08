const sendSuccess = (res, statusCode = 200, message = 'Berhasil', data = null) => {
  return res.status(statusCode).json({
    status: true,
    message,
    data,
  });
};

const sendError = (res, statusCode = 500, message = 'Terjadi kesalahan pada server', data = null) => {
  return res.status(statusCode).json({
    status: false,
    message,
    data,
  });
};

module.exports = {
  sendSuccess,
  sendError,
};
