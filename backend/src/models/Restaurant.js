const { DataTypes } = require('sequelize');

module.exports = (sequelize) => {
  const Restaurant = sequelize.define('Restaurant', {
    id: { type: DataTypes.BIGINT, autoIncrement: true, primaryKey: true },
    ownerId: { type: DataTypes.BIGINT, allowNull: false, unique: true },
    name: { type: DataTypes.STRING(150), allowNull: false },
    description: { type: DataTypes.TEXT, allowNull: true },
    photoUrl: { type: DataTypes.STRING(500), allowNull: true },
    address: { type: DataTypes.STRING(255), allowNull: false },
    latitude: { type: DataTypes.DECIMAL(10, 7), allowNull: false },
    longitude: { type: DataTypes.DECIMAL(10, 7), allowNull: false },
    phone: { type: DataTypes.STRING(30), allowNull: true },
    openingTime: { type: DataTypes.TIME, allowNull: false, defaultValue: '09:00:00' },
    closingTime: { type: DataTypes.TIME, allowNull: false, defaultValue: '23:00:00' },
    rating: { type: DataTypes.FLOAT, allowNull: false, defaultValue: 0 },
    isOpen: { type: DataTypes.BOOLEAN, allowNull: false, defaultValue: true },
    isApproved: { type: DataTypes.BOOLEAN, allowNull: false, defaultValue: true },
  }, {
    tableName: 'restaurants',
  });

  return Restaurant;
};
