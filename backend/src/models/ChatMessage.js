const { DataTypes } = require('sequelize');

module.exports = (sequelize) => {
  const ChatMessage = sequelize.define('ChatMessage', {
    id: { type: DataTypes.BIGINT, autoIncrement: true, primaryKey: true },
    clientId: { type: DataTypes.BIGINT, allowNull: false },
    role: { type: DataTypes.ENUM('USER', 'ASSISTANT'), allowNull: false },
    content: { type: DataTypes.TEXT, allowNull: false },
  }, {
    tableName: 'chat_messages',
    updatedAt: false,
  });

  return ChatMessage;
};
