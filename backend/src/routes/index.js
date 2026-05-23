const express = require('express');

const categoryController   = require('../controllers/categoryController');
const restaurantController = require('../controllers/restaurantController');
const authController       = require('../controllers/authController');
const cartController       = require('../controllers/cartController');
const orderController      = require('../controllers/orderController');
const reviewController     = require('../controllers/reviewController');
const addressController    = require('../controllers/addressController');
const aiController         = require('../controllers/aiController');

const { authenticate, requireUser } = require('../middleware/auth');

const router = express.Router();

// =========================================================
// Health
// =========================================================
router.get('/health', (req, res) => {
  res.json({
    success: true,
    data: { status: 'OK', timestamp: new Date().toISOString() },
  });
});

// =========================================================
// Auth
// =========================================================
router.post('/auth/sync',   authenticate, authController.sync);
router.get('/auth/me',      authenticate, authController.me);
router.post('/auth/logout', authenticate, authController.logout);

// =========================================================
// Public (catalogue)
// =========================================================
router.get('/categories',                       categoryController.list);
router.get('/restaurants',                      restaurantController.list);
router.get('/restaurants/:id',                  restaurantController.detail);
router.get('/restaurants/:id/dishes',           restaurantController.dishes);
router.get('/restaurants/:id/reviews',          reviewController.listForRestaurant);

// =========================================================
// Cart (CLIENT)
// =========================================================
router.get   ('/cart',                 authenticate, requireUser, cartController.get);
router.post  ('/cart/items',           authenticate, requireUser, cartController.addItem);
router.patch ('/cart/items/:itemId',   authenticate, requireUser, cartController.updateItem);
router.delete('/cart/items/:itemId',   authenticate, requireUser, cartController.removeItem);
router.delete('/cart',                 authenticate, requireUser, cartController.clear);

// =========================================================
// Addresses (CLIENT)
// =========================================================
router.get   ('/addresses',     authenticate, requireUser, addressController.list);
router.post  ('/addresses',     authenticate, requireUser, addressController.create);
router.patch ('/addresses/:id', authenticate, requireUser, addressController.update);
router.delete('/addresses/:id', authenticate, requireUser, addressController.remove);

// =========================================================
// Orders (CLIENT crée + voit, RESTAURATEUR fait avancer)
// =========================================================
router.post ('/orders',                  authenticate, requireUser, orderController.create);
router.get  ('/orders',                  authenticate, requireUser, orderController.list);
router.get  ('/orders/:id',              authenticate, requireUser, orderController.detail);
router.patch('/orders/:id/status',       authenticate, requireUser, orderController.updateStatus);

// =========================================================
// Reviews (CLIENT, après commande livrée)
// =========================================================
router.post('/orders/:orderId/review', authenticate, requireUser, reviewController.create);

// =========================================================
// AI Assistant (Ollama local)
// =========================================================
router.post('/ai/recommend', authenticate, requireUser, aiController.recommend);

module.exports = router;
