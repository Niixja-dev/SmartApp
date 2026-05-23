const { DataTypes } = require('sequelize');

module.exports = (sequelize) => {
  const Cart = sequelize.define('Cart', {
    id: { type: DataTypes.BIGINT, autoIncrement: true, primaryKey: true },
    clientId: { type: DataTypes.BIGINT, allowNull: false, unique: true },
    restaurantId: { type: DataTypes.BIGINT, allowNull: true },
  }, {
    tableName: 'carts',
    createdAt: false,
  });

  return Cart;
};
