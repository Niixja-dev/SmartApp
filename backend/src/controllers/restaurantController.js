const { Op } = require('sequelize');
const { Restaurant, Dish, Category } = require('../models');
const { asyncHandler, ApiError } = require('../middleware/error');

/**
 * GET /api/v1/restaurants
 * Filtres optionnels :
 *   ?search=        recherche textuelle (name LIKE)
 *   ?categoryId=    filtre par catégorie (= au moins un plat de cette catégorie)
 *   ?isOpen=true    uniquement les ouverts
 */
exports.list = asyncHandler(async (req, res) => {
  const { search, categoryId, isOpen } = req.query;

  const where = { isApproved: true };
  if (search) where.name = { [Op.like]: `%${search}%` };
  if (isOpen === 'true') where.isOpen = true;

  const include = [];
  if (categoryId) {
    include.push({
      model: Dish,
      as: 'dishes',
      where: { categoryId },
      attributes: [],
      required: true,
    });
  }

  const restaurants = await Restaurant.findAll({
    where,
    include,
    order: [['rating', 'DESC']],
  });

  res.json({ success: true, data: restaurants });
});

/**
 * GET /api/v1/restaurants/:id
 */
exports.detail = asyncHandler(async (req, res) => {
  const restaurant = await Restaurant.findByPk(req.params.id);
  if (!restaurant) {
    throw new ApiError(404, 'RESTAURANT_NOT_FOUND', 'Restaurant introuvable.');
  }
  res.json({ success: true, data: restaurant });
});

/**
 * GET /api/v1/restaurants/:id/dishes
 * Renvoie les plats du resto, groupés par catégorie.
 */
exports.dishes = asyncHandler(async (req, res) => {
  const restaurant = await Restaurant.findByPk(req.params.id);
  if (!restaurant) {
    throw new ApiError(404, 'RESTAURANT_NOT_FOUND', 'Restaurant introuvable.');
  }

  const dishes = await Dish.findAll({
    where: { restaurantId: req.params.id },
    include: [{ model: Category, as: 'category' }],
    order: [['categoryId', 'ASC'], ['name', 'ASC']],
  });

  res.json({ success: true, data: dishes });
});
