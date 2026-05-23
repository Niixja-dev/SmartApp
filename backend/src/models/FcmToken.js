const { DataTypes } = require('sequelize');

module.exports = (sequelize) => {
  const FcmToken = sequelize.define('FcmToken', {
    id: { type: DataTypes.BIGINT, autoIncrement: true, primaryKey: true },
    userId: { type: DataTypes.BIGINT, allowNull: false },
    token: { type: DataTypes.STRING(255), allowNull: false, unique: true },
  }, {
    tableName: 'fcm_tokens',
    updatedAt: false,
  });

  return FcmToken;
};
