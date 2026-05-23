const { User, Cart } = require('../models');
const { asyncHandler, ApiError } = require('../middleware/error');

/**
 * POST /api/v1/auth/sync
 * Synchronise l'utilisateur Firebase avec la BDD locale.
 * - Si user existe en BDD : retourne le user (et met à jour name/photoUrl si différents).
 * - Sinon : crée le user + un panier vide associé (si CLIENT).
 *
 * Body : { name, role }  (optionnels, par défaut : nom Firebase, role CLIENT)
 * Auth : token Firebase requis (middleware authenticate).
 */
exports.sync = asyncHandler(async (req, res) => {
  const decoded = req.firebaseToken;
  const { name: bodyName, role: bodyRole, phone, photoUrl } = req.body || {};

  // Données venant du token Firebase
  const firebaseUid = decoded.uid;
  const email = decoded.email;
  const emailVerified = decoded.email_verified;

  if (!email) {
    throw new ApiError(400, 'NO_EMAIL', 'Le compte Firebase n\'a pas d\'email.');
  }

  let user = await User.findOne({ where: { firebaseUid } });

  if (user) {
    // Mise à jour optionnelle des champs venant du body
    const updates = {};
    if (bodyName && bodyName !== user.name) updates.name = bodyName;
    if (phone !== undefined && phone !== user.phone) updates.phone = phone;
    if (photoUrl !== undefined && photoUrl !== user.photoUrl) updates.photoUrl = photoUrl;
    if (Object.keys(updates).length > 0) await user.update(updates);
  } else {
    // Création du user
    const role = bodyRole === 'RESTAURATEUR' ? 'RESTAURATEUR' : 'CLIENT';
    user = await User.create({
      firebaseUid,
      email,
      name: bodyName || decoded.name || email.split('@')[0],
      phone: phone || decoded.phone_number || null,
      photoUrl: photoUrl || decoded.picture || null,
      role,
    });

    // Si CLIENT : créer un panier vide
    if (role === 'CLIENT') {
      await Cart.create({ clientId: user.id });
    }
  }

  res.status(201).json({
    success: true,
    data: {
      user,
      emailVerified,
    },
  });
});

/**
 * GET /api/v1/auth/me
 * Retourne le profil de l'utilisateur connecté.
 */
exports.me = asyncHandler(async (req, res) => {
  if (!req.user) {
    throw new ApiError(404, 'USER_NOT_SYNCED', 'Utilisateur non synchronisé.');
  }
  res.json({ success: true, data: req.user });
});

/**
 * POST /api/v1/auth/logout
 * Révoque les tokens Firebase de l'utilisateur (force la reconnexion).
 */
exports.logout = asyncHandler(async (req, res) => {
  const admin = require('../config/firebase');
  await admin.auth().revokeRefreshTokens(req.firebaseToken.uid);
  res.json({ success: true, data: { message: 'Déconnecté.' } });
});
