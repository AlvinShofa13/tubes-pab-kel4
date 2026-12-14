const express = require('express');
const { ambilSemuaKatalog } = require('../controllers/katalogController');

const router = express.Router();

router.get('/', ambilSemuaKatalog);

module.exports = router;
