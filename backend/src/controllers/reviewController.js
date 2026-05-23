const { sequelize, Review, Order, Restaurant, User } = require('../models');
const { asyncHandler, ApiError } = require('../middleware/error');

/**
 * GET /api/v1/restaurants/:id/reviews
 * Liste publique des avis d'un restaurant.
 */
exports.listForRestaurant = asyncHandler(async (req, res) => {
  const reviews = await Review.findAll({
    where: { restaurantId: req.params.id },
    include: [{ model: User, as: 'client', attributes: ['id', 'name', 'photoUrl'] }],
    order: [['created_at', 'DESC']],
  });
  res.json({ success: true, data: reviews });
});

/**
 * POST /api/v1/orders/:orderId/review
 * Body : { rating (1-5), comment }
 * RG06 : seul le client de la commande peut laisser un avis,
 *        et uniquement si la commande est DELIVERED, et 1 seul avis par commande.
 */
exports.create = asyncHandler(async (req, res) => {
  const { rating, comment } = req.body;
  const orderId = req.params.orderId;

  if (!rating || rating < 1 || rating > 5) {
    throw new ApiError(400, 'BAD_RATING', 'rating doit être entre 1 et 5.');
  }

  const order = await Order.findByPk(orderId);
  if (!order) throw new ApiError(404, 'ORDER_NOT_FOUND', 'Commande introuvable.');
  if (order.clientId !== req.user.id) {
    throw new ApiError(403, 'FORBIDDEN', 'Vous n\'êtes pas le client de cette commande.');
  }
  if (order.status !== 'DELIVERED') {
    throw new ApiError(
      400,
      'ORDER_NOT_DELIVERED',
      'Vous ne pouvez laisser un avis que sur une commande livrée.'
    );
  }

  const existing = await Review.findOne({ where: { orderId } });
  if (existing) {
    throw new ApiError(409, 'REVIEW_EXISTS', 'Un avis existe déjà pour cette commande.');
  }

  // Transaction : crée le review + recalcule la moyenne du resto
  const review = await sequelize.transaction(async (t) => {
    const r = await Review.create({
      clientId: req.user.id,
      restaurantId: order.restaurantId,
      orderId: order.id,
      rating,
      comment: comment || null,
    }, { transaction: t });

    // Recalcul de la note moyenne du restaurant
    const stats = await Review.findOne({
      where: { restaurantId: order.restaurantId },
      attributes: [
        [sequelize.fn('AVG', sequelize.col('rating')), 'avg'],
      ],
      raw: true,
      transaction: t,
    });
    const newRating = Number(parseFloat(stats.avg || 0).toFixed(1));
    await Restaurant.update(
      { rating: newRating },
      { where: { id: order.restaurantId }, transaction: t }
    );

    return r;
  });

  res.status(201).json({ success: true, data: review });
});
