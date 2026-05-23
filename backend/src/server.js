require('dotenv').config();

const express = require('express');
const cors = require('cors');
const morgan = require('morgan');

const { sequelize } = require('./models');
const apiRoutes = require('./routes');
const { notFoundHandler, errorHandler } = require('./middleware/error');

const app = express();
const PORT = process.env.PORT || 3000;

// =========================================================
// MIDDLEWARES GLOBAUX
// =========================================================
app.use(cors());                    // Autorise les appels depuis Android (toutes origines)
app.use(express.json({ limit: '5mb' })); // Parse JSON body
app.use(morgan('dev'));             // Logs HTTP

// =========================================================
// ROUTES
// =========================================================
app.get('/', (req, res) => {
  res.json({
    success: true,
    data: {
      service: 'SmartApp Backend',
      version: '1.0.0',
      docs: '/api/v1/health',
    },
  });
});

app.use('/api/v1', apiRoutes);

// 404 + error handler (toujours en dernier)
app.use(notFoundHandler);
app.use(errorHandler);

// =========================================================
// DEMARRAGE
// =========================================================
async function start() {
  try {
    await sequelize.authenticate();
    console.log('✅ Connexion MySQL OK');

    app.listen(PORT, () => {
      console.log(`🚀 SmartApp Backend démarré sur http://localhost:${PORT}`);
      console.log(`   Health check : http://localhost:${PORT}/api/v1/health`);
    });
  } catch (err) {
    console.error('❌ Impossible de démarrer le serveur :', err.message);
    process.exit(1);
  }
}

start();
