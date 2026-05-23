const admin = require('../config/firebase');
const { User } = require('../models');
const { ApiError, asyncHandler } = require('./error');

/**
 * Middleware d'authentification.
 * Lit le header "Authorization: Bearer <firebase_id_token>", vérifie le token,
 * puis charge l'utilisateur correspondant en BDD et l'attache à req.user.
 *
 * Si le user Firebase existe mais n'est pas encore en BDD locale (cas du tout
 * premier appel après inscription), req.user sera null et req.firebaseToken
 * contiendra le payload décodé.
 */
exports.authenticate = asyncHandler(async (req, res, next) => {
  const header = req.headers.authorization || '';
  const match = header.match(/^Bearer\s+(.+)$/i);

  if (!match) {
    throw new ApiError(401, 'NO_TOKEN', 'Token d\'authentification manquant.');
  }

  const idToken = match[1];

  let decoded;
  try {
    decoded = await admin.auth().verifyIdToken(idToken);
  } catch (err) {
    throw new ApiError(401, 'INVALID_TOKEN', 'Token invalide ou expiré.');
  }

  req.firebaseToken = decoded;

  // Recherche du user en BDD locale (peut être null si pas encore sync)
  req.user = await User.findOne({ where: { firebaseUid: decoded.uid } });

  next();
});

/**
 * Middleware qui exige que req.user existe (= user déjà synchronisé en BDD).
 * À utiliser sur les routes métier qui ont besoin d'un user complet.
 */
exports.requireUser = (req, res, next) => {
  if (!req.user) {
    return next(
      new ApiError(
        403,
        'USER_NOT_SYNCED',
        'Utilisateur non synchronisé. Appelez POST /auth/sync d\'abord.'
      )
    );
  }
  next();
};

/**
 * Middleware de vérification du rôle.
 * Usage : router.get('/restaurant/orders', authenticate, requireUser, requireRole('RESTAURATEUR'), ...)
 */
exports.requireRole = (role) => (req, res, next) => {
  if (!req.user || req.user.role !== role) {
    return next(new ApiError(403, 'FORBIDDEN', `Accès réservé aux ${role}.`));
  }
  next();
};
