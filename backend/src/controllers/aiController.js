const { Restaurant, Dish, Category } = require('../models');
const { asyncHandler, ApiError } = require('../middleware/error');

const OLLAMA_URL = process.env.OLLAMA_URL || 'http://localhost:11434';
const OLLAMA_MODEL = process.env.OLLAMA_MODEL || 'llama3.2';

function compactRestaurant(restaurant) {
  const data = restaurant.toJSON();
  return {
    id: data.id,
    name: data.name,
    description: data.description,
    address: data.address,
    rating: data.rating,
    isOpen: data.isOpen,
    dishes: (data.dishes || []).slice(0, 3).map((dish) => ({
      name: dish.name,
      price: dish.price,
      category: dish.category ? dish.category.name : null,
    })),
  };
}

async function loadSmartAppContext() {
  const restaurants = await Restaurant.findAll({
    where: { isApproved: true },
    include: [{
      model: Dish,
      as: 'dishes',
      where: { isAvailable: true },
      required: false,
      include: [{ model: Category, as: 'category' }],
    }],
    order: [['rating', 'DESC']],
    limit: 5,
  });

  return {
    project: {
      name: 'SmartApp',
      domain: 'application mobile de livraison de repas',
      roles: ['CLIENT', 'RESTAURATEUR'],
      features: [
        'authentification Firebase synchronisée avec backend',
        'catalogue restaurants et plats',
        'panier mono-restaurant',
        'checkout et commandes',
        'suivi de commande sur Google Maps',
        'retour de commande avec photo caméra',
        'assistant IA local via Ollama',
      ],
    },
    restaurants: restaurants.map(compactRestaurant),
  };
}

function buildMessages(user, question, context) {
  return [
    {
      role: 'system',
      content:
        'Tu es l assistant IA local de SmartApp, une application de livraison de repas. ' +
        'Tu connais uniquement le projet et le catalogue fournis en contexte. ' +
        'Recommande des restaurants/plats pertinents, explique brièvement pourquoi, et reste utile pour un client. ' +
        'Si la question concerne le projet, explique SmartApp avec les fonctionnalités réelles du contexte. ' +
        'Réponds en français, de manière concise, sans inventer de restaurants hors catalogue.',
    },
    {
      role: 'user',
      content:
        `Utilisateur connecté: ${user ? `${user.name} (${user.role})` : 'inconnu'}\n` +
        `Contexte SmartApp JSON:\n${JSON.stringify(context)}\n\n` +
        `Question client: ${question}`,
    },
  ];
}

exports.recommend = asyncHandler(async (req, res) => {
  const { message } = req.body || {};
  if (!message || typeof message !== 'string' || message.trim().length < 2) {
    throw new ApiError(400, 'MISSING_MESSAGE', 'message requis.');
  }

  const context = await loadSmartAppContext();
  const controller = new AbortController();
  const timeout = setTimeout(() => controller.abort(), 90000);

  try {
    const response = await fetch(`${OLLAMA_URL}/api/chat`, {
      method: 'POST',
      signal: controller.signal,
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        model: OLLAMA_MODEL,
        stream: false,
        keep_alive: '10m',
        messages: buildMessages(req.user, message.trim(), context),
        options: {
          temperature: 0.2,
          num_ctx: 2048,
          num_predict: 120,
        },
      }),
    });

    if (!response.ok) {
      throw new ApiError(
        502,
        'OLLAMA_ERROR',
        `Ollama a répondu avec le statut ${response.status}. Vérifiez que le modèle ${OLLAMA_MODEL} est installé.`
      );
    }

    const data = await response.json();
    const answer = data && data.message && data.message.content
      ? data.message.content.trim()
      : 'Je n ai pas réussi à générer une réponse.';

    res.json({
      success: true,
      data: {
        answer,
        model: OLLAMA_MODEL,
        provider: 'ollama-local',
      },
    });
  } catch (err) {
    if (err.name === 'AbortError') {
      throw new ApiError(504, 'OLLAMA_TIMEOUT', 'Ollama met trop de temps à répondre.');
    }
    if (err instanceof ApiError) throw err;
    throw new ApiError(
      503,
      'OLLAMA_UNAVAILABLE',
      `Ollama local indisponible sur ${OLLAMA_URL}. Lancez: ollama serve puis ollama pull ${OLLAMA_MODEL}.`
    );
  } finally {
    clearTimeout(timeout);
  }
});
