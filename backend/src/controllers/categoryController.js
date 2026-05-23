const { Category } = require('../models');
const { asyncHandler } = require('../middleware/error');

/**
 * GET /api/v1/categories
 * Liste toutes les catégories.
 */
exports.list = asyncHandler(async (req, res) => {
  const categories = await Category.findAll({
    order: [['name', 'ASC']],
  });
  res.json({ success: true, data: categories });
});
