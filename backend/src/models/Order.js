const { DataTypes } = require('sequelize');

module.exports = (sequelize) => {
  const Order = sequelize.define('Order', {
    id: { type: DataTypes.BIGINT, autoIncrement: true, primaryKey: true },
    clientId: { type: DataTypes.BIGINT, allowNull: false },
    restaurantId: { type: DataTypes.BIGINT, allowNull: false },
    addressId: { type: DataTypes.BIGINT, allowNull: false },
    totalPrice: { type: DataTypes.DECIMAL(10, 2), allowNull: false },
    deliveryFee: { type: DataTypes.DECIMAL(8, 2), allowNull: false, defaultValue: 15.00 },
    status: {
      type: DataTypes.ENUM('PENDING', 'ACCEPTED', 'PREPARING', 'READY', 'DELIVERED', 'CANCELLED'),
      allowNull: false,
      defaultValue: 'PENDING',
    },
    paymentMethod: {
      type: DataTypes.ENUM('CASH', 'CARD'),
      allowNull: false,
      defaultValue: 'CASH',
    },
  }, {
    tableName: 'orders',
  });

  return Order;
};
