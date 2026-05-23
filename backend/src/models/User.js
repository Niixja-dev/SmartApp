const { DataTypes } = require('sequelize');

module.exports = (sequelize) => {
  const User = sequelize.define('User', {
    id: { type: DataTypes.BIGINT, autoIncrement: true, primaryKey: true },
    firebaseUid: { type: DataTypes.STRING(128), allowNull: false, unique: true },
    email: { type: DataTypes.STRING(255), allowNull: false, unique: true, validate: { isEmail: true } },
    name: { type: DataTypes.STRING(120), allowNull: false },
    phone: { type: DataTypes.STRING(30), allowNull: true },
    photoUrl: { type: DataTypes.STRING(500), allowNull: true },
    role: { type: DataTypes.ENUM('CLIENT', 'RESTAURATEUR'), allowNull: false, defaultValue: 'CLIENT' },
  }, {
    tableName: 'users',
  });

  return User;
};
