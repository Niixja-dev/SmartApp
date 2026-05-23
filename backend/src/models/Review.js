const { DataTypes } = require('sequelize');

module.exports = (sequelize) => {
  const Review = sequelize.define('Review', {
    id: { type: DataTypes.BIGINT, autoIncrement: true, primaryKey: true },
    clientId: { type: DataTypes.BIGINT, allowNull: false },
    restaurantId: { type: DataTypes.BIGINT, allowNull: false },
    orderId: { type: DataTypes.BIGINT, allowNull: false, unique: true },
    rating: { type: DataTypes.TINYINT, allowNull: false, validate: { min: 1, max: 5 } },
    comment: { type: DataTypes.TEXT, allowNull: true },
  }, {
    tableName: 'reviews',
    updatedAt: false,
  });

  return Review;
};
