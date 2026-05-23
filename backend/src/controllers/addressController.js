const { sequelize, Address } = require('../models');
const { asyncHandler, ApiError } = require('../middleware/error');

/**
 * GET /api/v1/addresses
 * Liste des adresses du client connecté.
 */
exports.list = asyncHandler(async (req, res) => {
  const addresses = await Address.findAll({
    where: { clientId: req.user.id },
    order: [['is_default', 'DESC'], ['created_at', 'DESC']],
  });
  res.json({ success: true, data: addresses });
});

/**
 * POST /api/v1/addresses
 * Body : { label, street, city, latitude, longitude, isDefault? }
 */
exports.create = asyncHandler(async (req, res) => {
  const { label, street, city, latitude, longitude, isDefault } = req.body;
  if (!label || !street || !city || latitude == null || longitude == null) {
    throw new ApiError(
      400,
      'MISSING_FIELDS',
      'label, street, city, latitude et longitude sont requis.'
    );
  }

  const address = await sequelize.transaction(async (t) => {
    if (isDefault) {
      // S'assurer qu'une seule adresse soit default
      await Address.update(
        { isDefault: false },
        { where: { clientId: req.user.id }, transaction: t }
      );
    }
    return Address.create({
      clientId: req.user.id,
      label, street, city, latitude, longitude,
      isDefault: !!isDefault,
    }, { transaction: t });
  });

  res.status(201).json({ success: true, data: address });
});

/**
 * PATCH /api/v1/addresses/:id
 */
exports.update = asyncHandler(async (req, res) => {
  const address = await Address.findOne({
    where: { id: req.params.id, clientId: req.user.id },
  });
  if (!address) throw new ApiError(404, 'ADDRESS_NOT_FOUND', 'Adresse introuvable.');

  const { label, street, city, latitude, longitude, isDefault } = req.body;
  const updates = {};
  if (label !== undefined) updates.label = label;
  if (street !== undefined) updates.street = street;
  if (city !== undefined) updates.city = city;
  if (latitude !== undefined) updates.latitude = latitude;
  if (longitude !== undefined) updates.longitude = longitude;

  await sequelize.transaction(async (t) => {
    if (isDefault === true) {
      await Address.update(
        { isDefault: false },
        { where: { clientId: req.user.id }, transaction: t }
      );
      updates.isDefault = true;
    }
    await address.update(updates, { transaction: t });
  });

  res.json({ success: true, data: address });
});

/**
 * DELETE /api/v1/addresses/:id
 */
exports.remove = asyncHandler(async (req, res) => {
  const deleted = await Address.destroy({
    where: { id: req.params.id, clientId: req.user.id },
  });
  if (!deleted) throw new ApiError(404, 'ADDRESS_NOT_FOUND', 'Adresse introuvable.');
  res.json({ success: true, data: { message: 'Adresse supprimée.' } });
});
