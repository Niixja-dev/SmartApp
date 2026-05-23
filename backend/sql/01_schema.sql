-- =========================================================
-- SmartApp - Schema SQL (MySQL 8+)
-- Author : Abdel Elouedrhiri
-- =========================================================

DROP DATABASE IF EXISTS smartapp;
CREATE DATABASE smartapp
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
USE smartapp;

-- ---------------------------------------------------------
-- 1. USERS
-- ---------------------------------------------------------
CREATE TABLE users (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  firebase_uid  VARCHAR(128) NOT NULL UNIQUE,
  email         VARCHAR(255) NOT NULL UNIQUE,
  name          VARCHAR(120) NOT NULL,
  phone         VARCHAR(30) NULL,
  photo_url     VARCHAR(500) NULL,
  role          ENUM('CLIENT','RESTAURATEUR') NOT NULL DEFAULT 'CLIENT',
  created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_users_role (role)
);

-- ---------------------------------------------------------
-- 2. ADDRESSES (adresses de livraison du client)
-- ---------------------------------------------------------
CREATE TABLE addresses (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  client_id   BIGINT NOT NULL,
  label       VARCHAR(60) NOT NULL,
  street      VARCHAR(255) NOT NULL,
  city        VARCHAR(100) NOT NULL,
  latitude    DECIMAL(10,7) NOT NULL,
  longitude   DECIMAL(10,7) NOT NULL,
  is_default  BOOLEAN NOT NULL DEFAULT FALSE,
  created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_addresses_client
    FOREIGN KEY (client_id) REFERENCES users(id) ON DELETE CASCADE,
  INDEX idx_addresses_client (client_id)
);

-- ---------------------------------------------------------
-- 3. CATEGORIES (Pizza, Burger, Marocain...)
-- ---------------------------------------------------------
CREATE TABLE categories (
  id        BIGINT AUTO_INCREMENT PRIMARY KEY,
  name      VARCHAR(80) NOT NULL UNIQUE,
  icon_url  VARCHAR(500) NULL
);

-- ---------------------------------------------------------
-- 4. RESTAURANTS
-- ---------------------------------------------------------
CREATE TABLE restaurants (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  owner_id      BIGINT NOT NULL UNIQUE,
  name          VARCHAR(150) NOT NULL,
  description   TEXT NULL,
  photo_url     VARCHAR(500) NULL,
  address       VARCHAR(255) NOT NULL,
  latitude      DECIMAL(10,7) NOT NULL,
  longitude     DECIMAL(10,7) NOT NULL,
  phone         VARCHAR(30) NULL,
  opening_time  TIME NOT NULL DEFAULT '09:00:00',
  closing_time  TIME NOT NULL DEFAULT '23:00:00',
  rating        FLOAT NOT NULL DEFAULT 0,
  is_open       BOOLEAN NOT NULL DEFAULT TRUE,
  is_approved   BOOLEAN NOT NULL DEFAULT TRUE,
  created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_restaurants_owner
    FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE CASCADE,
  INDEX idx_restaurants_open (is_open, is_approved)
);

-- ---------------------------------------------------------
-- 5. DISHES (plats)
-- ---------------------------------------------------------
CREATE TABLE dishes (
  id             BIGINT AUTO_INCREMENT PRIMARY KEY,
  restaurant_id  BIGINT NOT NULL,
  category_id    BIGINT NOT NULL,
  name           VARCHAR(150) NOT NULL,
  description    TEXT NULL,
  price          DECIMAL(8,2) NOT NULL,
  photo_url      VARCHAR(500) NULL,
  is_available   BOOLEAN NOT NULL DEFAULT TRUE,
  created_at     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_dishes_restaurant
    FOREIGN KEY (restaurant_id) REFERENCES restaurants(id) ON DELETE CASCADE,
  CONSTRAINT fk_dishes_category
    FOREIGN KEY (category_id) REFERENCES categories(id),
  INDEX idx_dishes_restaurant (restaurant_id),
  INDEX idx_dishes_category (category_id)
);

-- ---------------------------------------------------------
-- 6. CARTS (un panier actif par client)
-- ---------------------------------------------------------
CREATE TABLE carts (
  id             BIGINT AUTO_INCREMENT PRIMARY KEY,
  client_id      BIGINT NOT NULL UNIQUE,
  restaurant_id  BIGINT NULL,
  updated_at     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_carts_client
    FOREIGN KEY (client_id) REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT fk_carts_restaurant
    FOREIGN KEY (restaurant_id) REFERENCES restaurants(id) ON DELETE SET NULL
);

-- ---------------------------------------------------------
-- 7. CART_ITEMS
-- ---------------------------------------------------------
CREATE TABLE cart_items (
  id        BIGINT AUTO_INCREMENT PRIMARY KEY,
  cart_id   BIGINT NOT NULL,
  dish_id   BIGINT NOT NULL,
  quantity  INT NOT NULL CHECK (quantity > 0),
  CONSTRAINT fk_cart_items_cart
    FOREIGN KEY (cart_id) REFERENCES carts(id) ON DELETE CASCADE,
  CONSTRAINT fk_cart_items_dish
    FOREIGN KEY (dish_id) REFERENCES dishes(id) ON DELETE CASCADE,
  UNIQUE KEY uniq_cart_dish (cart_id, dish_id)
);

-- ---------------------------------------------------------
-- 8. ORDERS
-- ---------------------------------------------------------
CREATE TABLE orders (
  id              BIGINT AUTO_INCREMENT PRIMARY KEY,
  client_id       BIGINT NOT NULL,
  restaurant_id   BIGINT NOT NULL,
  address_id      BIGINT NOT NULL,
  total_price     DECIMAL(10,2) NOT NULL,
  delivery_fee    DECIMAL(8,2) NOT NULL DEFAULT 15.00,
  status          ENUM('PENDING','ACCEPTED','PREPARING','READY','DELIVERED','CANCELLED')
                    NOT NULL DEFAULT 'PENDING',
  payment_method  ENUM('CASH','CARD') NOT NULL DEFAULT 'CASH',
  created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_orders_client
    FOREIGN KEY (client_id) REFERENCES users(id),
  CONSTRAINT fk_orders_restaurant
    FOREIGN KEY (restaurant_id) REFERENCES restaurants(id),
  CONSTRAINT fk_orders_address
    FOREIGN KEY (address_id) REFERENCES addresses(id),
  INDEX idx_orders_client_status (client_id, status),
  INDEX idx_orders_restaurant_status (restaurant_id, status)
);

-- ---------------------------------------------------------
-- 9. ORDER_ITEMS (snapshot des plats au moment de la commande)
-- ---------------------------------------------------------
CREATE TABLE order_items (
  id              BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_id        BIGINT NOT NULL,
  dish_id         BIGINT NULL,
  dish_name       VARCHAR(150) NOT NULL,
  price_at_order  DECIMAL(8,2) NOT NULL,
  quantity        INT NOT NULL CHECK (quantity > 0),
  CONSTRAINT fk_order_items_order
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
  CONSTRAINT fk_order_items_dish
    FOREIGN KEY (dish_id) REFERENCES dishes(id) ON DELETE SET NULL,
  INDEX idx_order_items_order (order_id)
);

-- ---------------------------------------------------------
-- 10. REVIEWS (avis sur un restaurant lié à une commande)
-- ---------------------------------------------------------
CREATE TABLE reviews (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  client_id     BIGINT NOT NULL,
  restaurant_id BIGINT NOT NULL,
  order_id      BIGINT NOT NULL UNIQUE,
  rating        TINYINT NOT NULL CHECK (rating BETWEEN 1 AND 5),
  comment       TEXT NULL,
  created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_reviews_client
    FOREIGN KEY (client_id) REFERENCES users(id),
  CONSTRAINT fk_reviews_restaurant
    FOREIGN KEY (restaurant_id) REFERENCES restaurants(id),
  CONSTRAINT fk_reviews_order
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
  INDEX idx_reviews_restaurant (restaurant_id)
);

-- ---------------------------------------------------------
-- 11. NOTIFICATIONS
-- ---------------------------------------------------------
CREATE TABLE notifications (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id     BIGINT NOT NULL,
  title       VARCHAR(150) NOT NULL,
  body        TEXT NOT NULL,
  type        VARCHAR(50) NULL,
  related_id  BIGINT NULL,
  is_read     BOOLEAN NOT NULL DEFAULT FALSE,
  created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_notifications_user
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  INDEX idx_notifications_user_read (user_id, is_read)
);

-- ---------------------------------------------------------
-- 12. CHAT_MESSAGES (historique chat IA)
-- ---------------------------------------------------------
CREATE TABLE chat_messages (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  client_id   BIGINT NOT NULL,
  role        ENUM('USER','ASSISTANT') NOT NULL,
  content     TEXT NOT NULL,
  created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_chat_messages_client
    FOREIGN KEY (client_id) REFERENCES users(id) ON DELETE CASCADE,
  INDEX idx_chat_messages_client (client_id, created_at)
);

-- =========================================================
-- FCM TOKENS (pour notifications push)
-- (table technique, pas dans le diagramme de classes)
-- =========================================================
CREATE TABLE fcm_tokens (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id    BIGINT NOT NULL,
  token      VARCHAR(255) NOT NULL UNIQUE,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_fcm_tokens_user
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
