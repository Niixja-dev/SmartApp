const { Cart, CartItem, Dish, Restaurant } = require('../models');
const { asyncHandler, ApiError } = require('../middleware/error');

/**
 * Récupère (ou crée) le panier du client connecté, items inclus.
 */
async function getOrCreateCart(clientId) {
  let cart = await Cart.findOne({
    where: { clientId },
    include: [
      {
        model: CartItem,
        as: 'items',
        include: [{ model: Dish, as: 'dish' }],
      },
      { model: Restaurant, as: 'restaurant' },
    ],
  });
  if (!cart) {
    cart = await Cart.create({ clientId });
    cart = await Cart.findByPk(cart.id, {
      include: [
        { model: CartItem, as: 'items', include: [{ model: Dish, as: 'dish' }] },
        { model: Restaurant, as: 'restaurant' },
      ],
    });
  }
  return cart;
}

/**
 * Calcule le total du panier (somme prix * quantité).
 */
function computeTotal(cart) {
  if (!cart.items || cart.items.length === 0) return 0;
  return cart.items.reduce(
    (sum, item) => sum + parseFloat(item.dish.price) * item.quantity,
    0
  );
}

/**
 * GET /api/v1/cart
 * Retourne le panier du client + total calculé.
 */
exports.get = asyncHandler(async (req, res) => {
  const cart = await getOrCreateCart(req.user.id);
  const total = computeTotal(cart);
  res.json({
    success: true,
    data: {
      ...cart.toJSON(),
      total: Number(total.toFixed(2)),
    },
  });
});

/**
 * POST /api/v1/cart/items
 * Body : { dishId, quantity }
 * Règle : panier mono-resto. Si on ajoute un plat d'un autre resto, on vide le panier.
 */
exports.addItem = asyncHandler(async (req, res) => {
  const { dishId, quantity = 1 } = req.body;
  if (!dishId) throw new ApiError(400, 'MISSING_DISH', 'dishId requis.');
  if (quantity < 1) throw new ApiError(400, 'BAD_QUANTITY', 'quantity doit être >= 1.');

  const dish = await Dish.findByPk(dishId);
  if (!dish) throw new ApiError(404, 'DISH_NOT_FOUND', 'Plat introuvable.');
  if (!dish.isAvailable) {
    throw new ApiError(400, 'DISH_UNAVAILABLE', 'Ce plat n\'est plus disponible.');
  }

  const cart = await getOrCreateCart(req.user.id);

  // Règle mono-resto : si le panier contient des items d'un autre resto, on vide.
  if (cart.restaurantId && cart.restaurantId !== dish.restaurantId) {
    await CartItem.destroy({ where: { cartId: cart.id } });
    await cart.update({ restaurantId: dish.restaurantId });
  } else if (!cart.restaurantId) {
    await cart.update({ restaurantId: dish.restaurantId });
  }

  // Si l'item existe déjà, on incrémente la quantité.
  const existing = await CartItem.findOne({
    where: { cartId: cart.id, dishId },
  });
  if (existing) {
    await existing.update({ quantity: existing.quantity + quantity });
  } else {
    await CartItem.create({ cartId: cart.id, dishId, quantity });
  }

  const refreshed = await getOrCreateCart(req.user.id);
  res.status(201).json({
    success: true,
    data: {
      ...refreshed.toJSON(),
      total: Number(computeTotal(refreshed).toFixed(2)),
    },
  });
});

/**
 * PATCH /api/v1/cart/items/:itemId
 * Body : { quantity }
 */
exports.updateItem = asyncHandler(async (req, res) => {
  const { quantity } = req.body;
  if (!quantity || quantity < 1) {
    throw new ApiError(400, 'BAD_QUANTITY', 'quantity doit être >= 1.');
  }

  const cart = await Cart.findOne({ where: { clientId: req.user.id } });
  if (!cart) throw new ApiError(404, 'CART_NOT_FOUND', 'Panier introuvable.');

  const item = await CartItem.findOne({
    where: { id: req.params.itemId, cartId: cart.id },
  });
  if (!item) throw new ApiError(404, 'ITEM_NOT_FOUND', 'Item introuvable.');

  await item.update({ quantity });

  const refreshed = await getOrCreateCart(req.user.id);
  res.json({
    success: true,
    data: {
      ...refreshed.toJSON(),
      total: Number(computeTotal(refreshed).toFixed(2)),
    },
  });
});

/**
 * DELETE /api/v1/cart/items/:itemId
 */
exports.removeItem = asyncHandler(async (req, res) => {
  const cart = await Cart.findOne({ where: { clientId: req.user.id } });
  if (!cart) throw new ApiError(404, 'CART_NOT_FOUND', 'Panier introuvable.');

  const deleted = await CartItem.destroy({
    where: { id: req.params.itemId, cartId: cart.id },
  });
  if (!deleted) throw new ApiError(404, 'ITEM_NOT_FOUND', 'Item introuvable.');

  // Si plus d'items, on reset le restaurant_id.
  const remaining = await CartItem.count({ where: { cartId: cart.id } });
  if (remaining === 0) await cart.update({ restaurantId: null });

  const refreshed = await getOrCreateCart(req.user.id);
  res.json({
    success: true,
    data: {
      ...refreshed.toJSON(),
      total: Number(computeTotal(refreshed).toFixed(2)),
    },
  });
});

/**
 * DELETE /api/v1/cart
 * Vide complètement le panier.
 */
exports.clear = asyncHandler(async (req, res) => {
  const cart = await Cart.findOne({ where: { clientId: req.user.id } });
  if (!cart) throw new ApiError(404, 'CART_NOT_FOUND', 'Panier introuvable.');

  await CartItem.destroy({ where: { cartId: cart.id } });
  await cart.update({ restaurantId: null });

  res.json({
    success: true,
    data: { message: 'Panier vidé.' },
  });
});

module.exports.getOrCreateCart = getOrCreateCart;
module.exports.computeTotal = computeTotal;
