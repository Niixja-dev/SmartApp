/**
 * Charge tous les modèles Sequelize et configure leurs associations.
 * Exporte un objet { sequelize, User, Restaurant, Dish, ... }
 */
const sequelize = require('../config/database');

const User          = require('./User')(sequelize);
const Address       = require('./Address')(sequelize);
const Category      = require('./Category')(sequelize);
const Restaurant    = require('./Restaurant')(sequelize);
const Dish          = require('./Dish')(sequelize);
const Cart          = require('./Cart')(sequelize);
const CartItem      = require('./CartItem')(sequelize);
const Order         = require('./Order')(sequelize);
const OrderItem     = require('./OrderItem')(sequelize);
const Review        = require('./Review')(sequelize);
const Notification  = require('./Notification')(sequelize);
const ChatMessage   = require('./ChatMessage')(sequelize);
const FcmToken      = require('./FcmToken')(sequelize);

// =========================================================
// ASSOCIATIONS
// =========================================================

// User ↔ Address (1-N)
User.hasMany(Address,    { foreignKey: 'client_id', as: 'addresses', onDelete: 'CASCADE' });
Address.belongsTo(User,  { foreignKey: 'client_id', as: 'client' });

// User ↔ Restaurant (1-1, restaurateur)
User.hasOne(Restaurant,    { foreignKey: 'owner_id', as: 'restaurant' });
Restaurant.belongsTo(User, { foreignKey: 'owner_id', as: 'owner' });

// Restaurant ↔ Dish (1-N)
Restaurant.hasMany(Dish,   { foreignKey: 'restaurant_id', as: 'dishes', onDelete: 'CASCADE' });
Dish.belongsTo(Restaurant, { foreignKey: 'restaurant_id', as: 'restaurant' });

// Category ↔ Dish (1-N)
Category.hasMany(Dish,   { foreignKey: 'category_id', as: 'dishes' });
Dish.belongsTo(Category, { foreignKey: 'category_id', as: 'category' });

// User ↔ Cart (1-1)
User.hasOne(Cart,    { foreignKey: 'client_id', as: 'cart', onDelete: 'CASCADE' });
Cart.belongsTo(User, { foreignKey: 'client_id', as: 'client' });

// Restaurant ↔ Cart (1-N - panier mono-resto)
Restaurant.hasMany(Cart,   { foreignKey: 'restaurant_id', as: 'carts' });
Cart.belongsTo(Restaurant, { foreignKey: 'restaurant_id', as: 'restaurant' });

// Cart ↔ CartItem (1-N composition)
Cart.hasMany(CartItem,    { foreignKey: 'cart_id', as: 'items', onDelete: 'CASCADE' });
CartItem.belongsTo(Cart,  { foreignKey: 'cart_id', as: 'cart' });

// CartItem ↔ Dish (N-1)
CartItem.belongsTo(Dish, { foreignKey: 'dish_id', as: 'dish' });
Dish.hasMany(CartItem,   { foreignKey: 'dish_id' });

// User (client) ↔ Order (1-N)
User.hasMany(Order,    { foreignKey: 'client_id', as: 'orders' });
Order.belongsTo(User,  { foreignKey: 'client_id', as: 'client' });

// Restaurant ↔ Order (1-N)
Restaurant.hasMany(Order,   { foreignKey: 'restaurant_id', as: 'orders' });
Order.belongsTo(Restaurant, { foreignKey: 'restaurant_id', as: 'restaurant' });

// Address ↔ Order (1-N)
Address.hasMany(Order,    { foreignKey: 'address_id', as: 'orders' });
Order.belongsTo(Address,  { foreignKey: 'address_id', as: 'address' });

// Order ↔ OrderItem (1-N composition)
Order.hasMany(OrderItem,    { foreignKey: 'order_id', as: 'items', onDelete: 'CASCADE' });
OrderItem.belongsTo(Order,  { foreignKey: 'order_id', as: 'order' });

// OrderItem ↔ Dish
OrderItem.belongsTo(Dish, { foreignKey: 'dish_id', as: 'dish' });
Dish.hasMany(OrderItem,   { foreignKey: 'dish_id' });

// Review
User.hasMany(Review,        { foreignKey: 'client_id', as: 'reviews' });
Review.belongsTo(User,      { foreignKey: 'client_id', as: 'client' });
Restaurant.hasMany(Review,  { foreignKey: 'restaurant_id', as: 'reviews' });
Review.belongsTo(Restaurant,{ foreignKey: 'restaurant_id', as: 'restaurant' });
Order.hasOne(Review,        { foreignKey: 'order_id', as: 'review' });
Review.belongsTo(Order,     { foreignKey: 'order_id', as: 'order' });

// Notifications
User.hasMany(Notification,    { foreignKey: 'user_id', as: 'notifications', onDelete: 'CASCADE' });
Notification.belongsTo(User,  { foreignKey: 'user_id', as: 'user' });

// ChatMessages
User.hasMany(ChatMessage,    { foreignKey: 'client_id', as: 'chatMessages', onDelete: 'CASCADE' });
ChatMessage.belongsTo(User,  { foreignKey: 'client_id', as: 'client' });

// FCM Tokens
User.hasMany(FcmToken,    { foreignKey: 'user_id', as: 'fcmTokens', onDelete: 'CASCADE' });
FcmToken.belongsTo(User,  { foreignKey: 'user_id', as: 'user' });

module.exports = {
  sequelize,
  User,
  Address,
  Category,
  Restaurant,
  Dish,
  Cart,
  CartItem,
  Order,
  OrderItem,
  Review,
  Notification,
  ChatMessage,
  FcmToken,
};
