const { DataTypes } = require('sequelize');

module.exports = (sequelize) => {
  const CartItem = sequelize.define('CartItem', {
    id: { type: DataTypes.BIGINT, autoIncrement: true, primaryKey: true },
    cartId: { type: DataTypes.BIGINT, allowNull: false },
    dishId: { type: DataTypes.BIGINT, allowNull: false },
    quantity: { type: DataTypes.INTEGER, allowNull: false, validate: { min: 1 } },
  }, {
    tableName: 'cart_items',
    timestamps: false,
  });

  return CartItem;
};
