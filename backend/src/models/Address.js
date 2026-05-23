const { DataTypes } = require('sequelize');

module.exports = (sequelize) => {
  const Address = sequelize.define('Address', {
    id: { type: DataTypes.BIGINT, autoIncrement: true, primaryKey: true },
    clientId: { type: DataTypes.BIGINT, allowNull: false },
    label: { type: DataTypes.STRING(60), allowNull: false },
    street: { type: DataTypes.STRING(255), allowNull: false },
    city: { type: DataTypes.STRING(100), allowNull: false },
    latitude: { type: DataTypes.DECIMAL(10, 7), allowNull: false },
    longitude: { type: DataTypes.DECIMAL(10, 7), allowNull: false },
    isDefault: { type: DataTypes.BOOLEAN, allowNull: false, defaultValue: false },
  }, {
    tableName: 'addresses',
    updatedAt: false,
  });

  return Address;
};
