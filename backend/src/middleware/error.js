/**
 * Wrapper pour les controllers async, capture les erreurs et les passe à Express.
 */
const asyncHandler = (fn) => (req, res, next) => {
  Promise.resolve(fn(req, res, next)).catch(next);
};

/**
 * Classe d'erreur métier pour renvoyer un code/message contrôlé au client.
 */
class ApiError extends Error {
  constructor(statusCode, code, message) {
    super(message);
    this.statusCode = statusCode;
    this.code = code;
  }
}

/**
 * Middleware 404 (route non trouvée).
 */
const notFoundHandler = (req, res, next) => {
  res.status(404).json({
    success: false,
    error: {
      code: 'NOT_FOUND',
      message: `Route ${req.method} ${req.originalUrl} introuvable.`,
    },
  });
};

/**
 * Middleware d'erreur global. Doit être enregistré en dernier.
 */
const errorHandler = (err, req, res, next) => {
  console.error('[ERROR]', err);

  // Erreur métier connue
  if (err instanceof ApiError) {
    return res.status(err.statusCode).json({
      success: false,
      error: { code: err.code, message: err.message },
    });
  }

  // Erreur de validation Sequelize
  if (err.name === 'SequelizeValidationError' || err.name === 'SequelizeUniqueConstraintError') {
    return res.status(400).json({
      success: false,
      error: {
        code: 'VALIDATION_ERROR',
        message: err.errors?.map((e) => e.message).join(', ') || err.message,
      },
    });
  }

  // Erreur générique
  res.status(500).json({
    success: false,
    error: {
      code: 'INTERNAL_ERROR',
      message: process.env.NODE_ENV === 'development' ? err.message : 'Erreur serveur.',
    },
  });
};

module.exports = { asyncHandler, ApiError, notFoundHandler, errorHandler };
