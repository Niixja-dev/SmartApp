const { DataTypes } = require('sequelize');

module.exports = (sequelize) => {
  const OrderItem = sequelize.define('OrderItem', {
    id: { type: DataTypes.BIGINT, autoIncrement: true, primaryKey: true },
    orderId: { type: DataTypes.BIGINT, allowNull: false },
    dishId: { type: DataTypes.BIGINT, allowNull: true },
    dishName: { type: DataTypes.STRING(150), allowNull: false },
    priceAtOrder: { type: DataTypes.DECIMAL(8, 2), allowNull: false },
    quantity: { type: DataTypes.INTEGER, allowNull: false, validate: { min: 1 } },
  }, {
    tableName: 'order_items',
    timestamps: false,
  });

  return OrderItem;
};
