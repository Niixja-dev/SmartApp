const { DataTypes } = require('sequelize');

module.exports = (sequelize) => {
  const Dish = sequelize.define('Dish', {
    id: { type: DataTypes.BIGINT, autoIncrement: true, primaryKey: true },
    restaurantId: { type: DataTypes.BIGINT, allowNull: false },
    categoryId: { type: DataTypes.BIGINT, allowNull: false },
    name: { type: DataTypes.STRING(150), allowNull: false },
    description: { type: DataTypes.TEXT, allowNull: true },
    price: { type: DataTypes.DECIMAL(8, 2), allowNull: false },
    photoUrl: { type: DataTypes.STRING(500), allowNull: true },
    isAvailable: { type: DataTypes.BOOLEAN, allowNull: false, defaultValue: true },
  }, {
    tableName: 'dishes',
  });

  return Dish;
};
