const express = require('express');
const router = express.Router();
const { computeRoot } = require('../controllers/computeController');

router.post('/compute/root', computeRoot);

module.exports = router;
