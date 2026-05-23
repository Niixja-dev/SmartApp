const { DataTypes } = require('sequelize');

module.exports = (sequelize) => {
  const Category = sequelize.define('Category', {
    id: { type: DataTypes.BIGINT, autoIncrement: true, primaryKey: true },
    name: { type: DataTypes.STRING(80), allowNull: false, unique: true },
    iconUrl: { type: DataTypes.STRING(500), allowNull: true },
  }, {
    tableName: 'categories',
    timestamps: false,
  });

  return Category;
};
