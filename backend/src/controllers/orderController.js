const { sequelize, Order, OrderItem, Cart, CartItem, Dish, Restaurant, Address, User } = require('../models');
const { asyncHandler, ApiError } = require('../middleware/error');

const DELIVERY_FEE = 15.00; // MAD, fixe pour le MVP

const VALID_STATUSES = ['PENDING', 'ACCEPTED', 'PREPARING', 'READY', 'DELIVERED', 'CANCELLED'];

// Transitions de statut autorisées (selon le rôle qui les déclenche)
const RESTAURATEUR_TRANSITIONS = {
  PENDING:    ['ACCEPTED', 'CANCELLED'],
  ACCEPTED:   ['PREPARING', 'CANCELLED'],
  PREPARING:  ['READY'],
  READY:      ['DELIVERED'],
};
const CLIENT_TRANSITIONS = {
  PENDING:    ['CANCELLED'],
};

/**
 * POST /api/v1/orders
 * Body : { addressId, paymentMethod }
 * Transforme le panier en commande, vide le panier, retourne la commande.
 */
exports.create = asyncHandler(async (req, res) => {
  const { addressId, paymentMethod = 'CASH' } = req.body;
  if (!addressId) throw new ApiError(400, 'MISSING_ADDRESS', 'addressId requis.');
  if (!['CASH', 'CARD'].includes(paymentMethod)) {
    throw new ApiError(400, 'BAD_PAYMENT', 'paymentMethod doit être CASH ou CARD.');
  }

  // Vérifier que l'adresse appartient bien au client
  const address = await Address.findOne({
    where: { id: addressId, clientId: req.user.id },
  });
  if (!address) throw new ApiError(404, 'ADDRESS_NOT_FOUND', 'Adresse introuvable.');

  // Récupérer le panier
  const cart = await Cart.findOne({
    where: { clientId: req.user.id },
    include: [{ model: CartItem, as: 'items', include: [{ model: Dish, as: 'dish' }] }],
  });
  if (!cart || !cart.items || cart.items.length === 0) {
    throw new ApiError(400, 'EMPTY_CART', 'Le panier est vide.');
  }
  if (!cart.restaurantId) {
    throw new ApiError(400, 'NO_RESTAURANT', 'Aucun restaurant associé au panier.');
  }

  // Calcul du total
  const itemsTotal = cart.items.reduce(
    (sum, it) => sum + parseFloat(it.dish.price) * it.quantity,
    0
  );
  const totalPrice = itemsTotal + DELIVERY_FEE;

  // Transaction : crée la commande + les items + vide le panier
  const order = await sequelize.transaction(async (t) => {
    const newOrder = await Order.create({
      clientId: req.user.id,
      restaurantId: cart.restaurantId,
      addressId,
      totalPrice,
      deliveryFee: DELIVERY_FEE,
      status: 'PENDING',
      paymentMethod,
    }, { transaction: t });

    const orderItemsPayload = cart.items.map((it) => ({
      orderId: newOrder.id,
      dishId: it.dish.id,
      dishName: it.dish.name,
      priceAtOrder: it.dish.price,
      quantity: it.quantity,
    }));
    await OrderItem.bulkCreate(orderItemsPayload, { transaction: t });

    await CartItem.destroy({ where: { cartId: cart.id }, transaction: t });
    await cart.update({ restaurantId: null }, { transaction: t });

    return newOrder;
  });

  // Recharge avec relations pour la réponse
  const full = await Order.findByPk(order.id, {
    include: [
      { model: OrderItem, as: 'items' },
      { model: Restaurant, as: 'restaurant' },
      { model: Address,    as: 'address' },
    ],
  });

  res.status(201).json({ success: true, data: full });
});

/**
 * GET /api/v1/orders
 * - CLIENT       : ses propres commandes
 * - RESTAURATEUR : les commandes de son restaurant
 * Query : ?status=PENDING (filtre optionnel)
 */
exports.list = asyncHandler(async (req, res) => {
  const { status } = req.query;
  const where = {};
  if (status && VALID_STATUSES.includes(status)) where.status = status;

  if (req.user.role === 'CLIENT') {
    where.clientId = req.user.id;
  } else if (req.user.role === 'RESTAURATEUR') {
    const resto = await Restaurant.findOne({ where: { ownerId: req.user.id } });
    if (!resto) {
      return res.json({ success: true, data: [] });
    }
    where.restaurantId = resto.id;
  }

  const orders = await Order.findAll({
    where,
    include: [
      { model: OrderItem, as: 'items' },
      { model: Restaurant, as: 'restaurant', attributes: ['id', 'name', 'photoUrl'] },
      { model: Address,    as: 'address' },
      { model: User,       as: 'client', attributes: ['id', 'name', 'phone'] },
    ],
    order: [['created_at', 'DESC']],
  });

  res.json({ success: true, data: orders });
});

/**
 * GET /api/v1/orders/:id
 * Vérifie que le user est bien lié à la commande (client ou restaurateur).
 */
exports.detail = asyncHandler(async (req, res) => {
  const order = await Order.findByPk(req.params.id, {
    include: [
      { model: OrderItem,  as: 'items' },
      { model: Restaurant, as: 'restaurant' },
      { model: Address,    as: 'address' },
      { model: User,       as: 'client', attributes: ['id', 'name', 'phone'] },
    ],
  });
  if (!order) throw new ApiError(404, 'ORDER_NOT_FOUND', 'Commande introuvable.');

  // Vérification d'appartenance
  if (req.user.role === 'CLIENT' && order.clientId !== req.user.id) {
    throw new ApiError(403, 'FORBIDDEN', 'Cette commande ne vous appartient pas.');
  }
  if (req.user.role === 'RESTAURATEUR') {
    const resto = await Restaurant.findOne({ where: { ownerId: req.user.id } });
    if (!resto || resto.id !== order.restaurantId) {
      throw new ApiError(403, 'FORBIDDEN', 'Cette commande n\'est pas la vôtre.');
    }
  }

  res.json({ success: true, data: order });
});

/**
 * PATCH /api/v1/orders/:id/status
 * Body : { status }
 * - RESTAURATEUR fait avancer le statut (PENDING → ACCEPTED → PREPARING → READY → DELIVERED)
 * - CLIENT peut seulement annuler une commande PENDING
 */
exports.updateStatus = asyncHandler(async (req, res) => {
  const { status } = req.body;
  if (!VALID_STATUSES.includes(status)) {
    throw new ApiError(400, 'BAD_STATUS', 'Statut invalide.');
  }

  const order = await Order.findByPk(req.params.id);
  if (!order) throw new ApiError(404, 'ORDER_NOT_FOUND', 'Commande introuvable.');

  // Vérification d'appartenance + transition autorisée
  let allowed = [];
  if (req.user.role === 'RESTAURATEUR') {
    const resto = await Restaurant.findOne({ where: { ownerId: req.user.id } });
    if (!resto || resto.id !== order.restaurantId) {
      throw new ApiError(403, 'FORBIDDEN', 'Pas votre commande.');
    }
    allowed = RESTAURATEUR_TRANSITIONS[order.status] || [];
  } else if (req.user.role === 'CLIENT') {
    if (order.clientId !== req.user.id) {
      throw new ApiError(403, 'FORBIDDEN', 'Pas votre commande.');
    }
    allowed = CLIENT_TRANSITIONS[order.status] || [];
  }

  if (!allowed.includes(status)) {
    throw new ApiError(
      400,
      'BAD_TRANSITION',
      `Transition ${order.status} → ${status} non autorisée pour votre rôle.`
    );
  }

  await order.update({ status });
  res.json({ success: true, data: order });
});
