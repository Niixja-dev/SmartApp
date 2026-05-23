-- =========================================================
-- SmartApp - Seed (données de démonstration)
-- =========================================================
-- ATTENTION : à exécuter APRÈS 01_schema.sql
-- Les firebase_uid sont des placeholders.
-- En production, ils seront remplacés par les vrais UIDs
-- créés par Firebase Auth lors de l'inscription des comptes démo.
-- =========================================================

USE smartapp;

-- ---------------------------------------------------------
-- CATEGORIES
-- ---------------------------------------------------------
INSERT INTO categories (id, name, icon_url) VALUES
  (1, 'Marocain',    'https://cdn-icons-png.flaticon.com/512/1046/1046784.png'),
  (2, 'Pizza',       'https://cdn-icons-png.flaticon.com/512/3132/3132693.png'),
  (3, 'Burger',      'https://cdn-icons-png.flaticon.com/512/3075/3075977.png'),
  (4, 'Sushi',       'https://cdn-icons-png.flaticon.com/512/2718/2718224.png'),
  (5, 'Tacos',       'https://cdn-icons-png.flaticon.com/512/3081/3081887.png'),
  (6, 'Salade',      'https://cdn-icons-png.flaticon.com/512/3082/3082031.png'),
  (7, 'Boissons',    'https://cdn-icons-png.flaticon.com/512/2405/2405479.png'),
  (8, 'Desserts',    'https://cdn-icons-png.flaticon.com/512/3081/3081967.png');

-- ---------------------------------------------------------
-- USERS (8 restaurateurs + 2 clients démo)
-- Mot de passe Firebase commun : Demo1234!
-- ---------------------------------------------------------
INSERT INTO users (id, firebase_uid, email, name, phone, role) VALUES
  -- restaurateurs
  (1, 'seed_resto_1', 'resto1@smartapp.demo', 'Karim Benali',     '+212600000001', 'RESTAURATEUR'),
  (2, 'seed_resto_2', 'resto2@smartapp.demo', 'Fatima Zahra',     '+212600000002', 'RESTAURATEUR'),
  (3, 'seed_resto_3', 'resto3@smartapp.demo', 'Yassine Ouhaddou', '+212600000003', 'RESTAURATEUR'),
  (4, 'seed_resto_4', 'resto4@smartapp.demo', 'Sara Bennani',     '+212600000004', 'RESTAURATEUR'),
  (5, 'seed_resto_5', 'resto5@smartapp.demo', 'Hamza El Idrissi', '+212600000005', 'RESTAURATEUR'),
  (6, 'seed_resto_6', 'resto6@smartapp.demo', 'Imane Tahiri',     '+212600000006', 'RESTAURATEUR'),
  (7, 'seed_resto_7', 'resto7@smartapp.demo', 'Omar Chraibi',     '+212600000007', 'RESTAURATEUR'),
  (8, 'seed_resto_8', 'resto8@smartapp.demo', 'Nadia Lamrani',    '+212600000008', 'RESTAURATEUR'),
  -- clients démo
  (9, 'seed_client_1', 'client1@smartapp.demo', 'Abdel Demo', '+212611111111', 'CLIENT'),
  (10,'seed_client_2', 'client2@smartapp.demo', 'Layla Demo', '+212622222222', 'CLIENT');

-- ---------------------------------------------------------
-- ADDRESSES (pour les clients démo)
-- ---------------------------------------------------------
INSERT INTO addresses (client_id, label, street, city, latitude, longitude, is_default) VALUES
  (9, 'Maison',  '12 Rue Mohammed V',     'Casablanca', 33.5731, -7.5898, TRUE),
  (9, 'Bureau',  '45 Boulevard Anfa',     'Casablanca', 33.5895, -7.6325, FALSE),
  (10,'Maison',  '8 Avenue Hassan II',    'Rabat',      34.0209, -6.8417, TRUE);

-- ---------------------------------------------------------
-- RESTAURANTS (8)
-- ---------------------------------------------------------
INSERT INTO restaurants (id, owner_id, name, description, photo_url, address, latitude, longitude, phone, opening_time, closing_time, rating, is_open, is_approved) VALUES
  (1, 1, 'Dar Beida',
     'Cuisine marocaine traditionnelle, tajines et couscous fait maison.',
     'https://images.unsplash.com/photo-1540914124281-342587941389?w=800',
     '14 Rue de la Liberté, Casablanca', 33.5859, -7.6114, '+212522000001',
     '11:00:00', '23:30:00', 4.6, TRUE, TRUE),

  (2, 2, 'Pizza Roma',
     'Vraies pizzas italiennes au feu de bois.',
     'https://images.unsplash.com/photo-1513104890138-7c749659a591?w=800',
     '22 Boulevard Zerktouni, Casablanca', 33.5912, -7.6320, '+212522000002',
     '12:00:00', '00:00:00', 4.4, TRUE, TRUE),

  (3, 3, 'Atlas Burger',
     'Burgers gourmets, viande 100% locale, frites maison.',
     'https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=800',
     '7 Rue Tarik Ibn Ziad, Casablanca', 33.5750, -7.6200, '+212522000003',
     '11:30:00', '23:00:00', 4.2, TRUE, TRUE),

  (4, 4, 'Sushi Master',
     'Sushi frais préparés par notre chef japonais.',
     'https://images.unsplash.com/photo-1579871494447-9811cf80d66c?w=800',
     '30 Avenue Mohammed VI, Casablanca', 33.5620, -7.6700, '+212522000004',
     '12:00:00', '23:00:00', 4.7, TRUE, TRUE),

  (5, 5, 'Tacos de Lyon',
     'Le vrai tacos français, généreux et fondant.',
     'https://images.unsplash.com/photo-1565299585323-38d6b0865b47?w=800',
     '15 Rue Allal Ben Abdellah, Casablanca', 33.5680, -7.6050, '+212522000005',
     '11:00:00', '02:00:00', 4.0, TRUE, TRUE),

  (6, 6, 'Green Bowl',
     'Salades fraîches, bowls healthy, smoothies.',
     'https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=800',
     '5 Rue Jean Jaurès, Casablanca', 33.5800, -7.6160, '+212522000006',
     '08:00:00', '22:00:00', 4.5, TRUE, TRUE),

  (7, 7, 'Le Couscous Royal',
     'Spécialités marocaines raffinées, vendredi couscous.',
     'https://images.unsplash.com/photo-1535473895227-bdecb20fb157?w=800',
     '40 Boulevard de la Corniche, Casablanca', 33.5970, -7.6750, '+212522000007',
     '11:30:00', '23:30:00', 4.8, TRUE, TRUE),

  (8, 8, 'Sweet & Cake',
     'Pâtisseries marocaines et françaises, gâteaux sur commande.',
     'https://images.unsplash.com/photo-1550617931-e17a7b70dce2?w=800',
     '18 Rue d''Alger, Casablanca', 33.5890, -7.6180, '+212522000008',
     '09:00:00', '22:00:00', 4.6, TRUE, TRUE);

-- ---------------------------------------------------------
-- DISHES (43 plats répartis sur les 8 restaurants)
-- ---------------------------------------------------------
-- Restaurant 1 : Dar Beida (Marocain)
INSERT INTO dishes (restaurant_id, category_id, name, description, price, photo_url, is_available) VALUES
  (1, 1, 'Tajine de poulet aux olives', 'Poulet fermier, olives violettes, citron confit', 75.00,
     'https://images.unsplash.com/photo-1530469912745-a215c6b256ea?w=600', TRUE),
  (1, 1, 'Tajine kefta',                 'Boulettes de viande hachée, œuf, tomate fraîche', 70.00,
     'https://images.unsplash.com/photo-1599487488170-d11ec9c172f0?w=600', TRUE),
  (1, 1, 'Couscous aux 7 légumes',       'Semoule fine, légumes de saison, bouillon parfumé', 80.00,
     'https://images.unsplash.com/photo-1574484284002-952d92456975?w=600', TRUE),
  (1, 1, 'Pastilla au poulet',           'Feuilletée croustillante, amandes, cannelle, sucre glace', 65.00,
     'https://images.unsplash.com/photo-1571066811602-716837d681de?w=600', TRUE),
  (1, 1, 'Harira',                        'Soupe traditionnelle marocaine', 25.00,
     'https://images.unsplash.com/photo-1547592180-85f173990554?w=600', TRUE),
  (1, 8, 'Pâtisseries assorties',        'Cornes de gazelle, briouates au miel', 35.00,
     'https://images.unsplash.com/photo-1586985289688-ca3cf47d3e6e?w=600', TRUE);

-- Restaurant 2 : Pizza Roma
INSERT INTO dishes (restaurant_id, category_id, name, description, price, photo_url, is_available) VALUES
  (2, 2, 'Margherita',     'Tomate, mozzarella di bufala, basilic frais', 65.00,
     'https://images.unsplash.com/photo-1574071318508-1cdbab80d002?w=600', TRUE),
  (2, 2, 'Quattro Formaggi','4 fromages italiens fondants', 85.00,
     'https://images.unsplash.com/photo-1513104890138-7c749659a591?w=600', TRUE),
  (2, 2, 'Pepperoni',      'Sauce tomate, mozzarella, pepperoni piquant', 80.00,
     'https://images.unsplash.com/photo-1628840042765-356cda07504e?w=600', TRUE),
  (2, 2, 'Diavola',        'Sauce tomate, mozzarella, salami, piment', 85.00,
     'https://images.unsplash.com/photo-1571407970349-bc81e7e96d47?w=600', TRUE),
  (2, 7, 'Coca-Cola 33cl', 'Canette fraîche', 12.00,
     'https://images.unsplash.com/photo-1554866585-cd94860890b7?w=600', TRUE),
  (2, 8, 'Tiramisu',       'Dessert italien classique', 35.00,
     'https://images.unsplash.com/photo-1571877227200-a0d98ea607e9?w=600', TRUE);

-- Restaurant 3 : Atlas Burger
INSERT INTO dishes (restaurant_id, category_id, name, description, price, photo_url, is_available) VALUES
  (3, 3, 'Classic Burger',     'Steak 150g, cheddar, salade, tomate, sauce maison', 55.00,
     'https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=600', TRUE),
  (3, 3, 'Atlas Big',          'Double steak, double cheddar, bacon, oignons', 75.00,
     'https://images.unsplash.com/photo-1606131731446-5568d87113aa?w=600', TRUE),
  (3, 3, 'Chicken Burger',     'Poulet pané, salade, tomate, sauce barbecue', 50.00,
     'https://images.unsplash.com/photo-1606755962773-d324e0a13086?w=600', TRUE),
  (3, 3, 'Veggie Burger',      'Galette de légumes, avocat, salade', 50.00,
     'https://images.unsplash.com/photo-1525059696034-4967a8e1dca2?w=600', TRUE),
  (3, 6, 'Frites maison',       'Pommes de terre fraîches, sel de l''Atlas', 20.00,
     'https://images.unsplash.com/photo-1576107232684-1279f390859f?w=600', TRUE),
  (3, 7, 'Milkshake vanille',   'Glace vanille, lait entier', 30.00,
     'https://images.unsplash.com/photo-1572490122747-3968b75cc699?w=600', TRUE);

-- Restaurant 4 : Sushi Master
INSERT INTO dishes (restaurant_id, category_id, name, description, price, photo_url, is_available) VALUES
  (4, 4, 'California Roll x8',   'Surimi, avocat, concombre, sésame', 70.00,
     'https://images.unsplash.com/photo-1579871494447-9811cf80d66c?w=600', TRUE),
  (4, 4, 'Saumon Maki x6',       'Saumon frais, riz vinaigré, algue nori', 60.00,
     'https://images.unsplash.com/photo-1611143669185-af224c5e3252?w=600', TRUE),
  (4, 4, 'Sashimi mix x9',       'Saumon, thon, daurade', 95.00,
     'https://images.unsplash.com/photo-1583623025817-d180a2221d0a?w=600', TRUE),
  (4, 4, 'Plateau découverte',   '24 pièces variées', 180.00,
     'https://images.unsplash.com/photo-1607301405390-d831c242f59b?w=600', TRUE),
  (4, 6, 'Salade wakame',        'Algues fraîches, sésame', 35.00,
     'https://images.unsplash.com/photo-1547496502-affa22d38842?w=600', TRUE);

-- Restaurant 5 : Tacos de Lyon
INSERT INTO dishes (restaurant_id, category_id, name, description, price, photo_url, is_available) VALUES
  (5, 5, 'Tacos M (1 viande)',    'Galette, sauce blanche, frites, fromage', 45.00,
     'https://images.unsplash.com/photo-1565299585323-38d6b0865b47?w=600', TRUE),
  (5, 5, 'Tacos L (2 viandes)',   '2 viandes au choix, généreux', 55.00,
     'https://images.unsplash.com/photo-1599974579688-8dbdd335c77f?w=600', TRUE),
  (5, 5, 'Tacos XL (3 viandes)',  '3 viandes, le défi', 70.00,
     'https://images.unsplash.com/photo-1606755962773-d324e0a13086?w=600', TRUE),
  (5, 7, 'Coca-Cola 50cl',         'Bouteille fraîche 50cl', 18.00,
     'https://images.unsplash.com/photo-1554866585-cd94860890b7?w=600', TRUE);

-- Restaurant 6 : Green Bowl
INSERT INTO dishes (restaurant_id, category_id, name, description, price, photo_url, is_available) VALUES
  (6, 6, 'Caesar Bowl',           'Poulet grillé, parmesan, croûtons, sauce césar', 55.00,
     'https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=600', TRUE),
  (6, 6, 'Buddha Bowl',           'Quinoa, avocat, edamame, chou rouge, graines', 60.00,
     'https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=600', TRUE),
  (6, 6, 'Poké Bowl saumon',      'Riz, saumon mariné, avocat, mangue', 75.00,
     'https://images.unsplash.com/photo-1546069901-d5bfd2cbfb1f?w=600', TRUE),
  (6, 7, 'Smoothie vert détox',   'Épinards, banane, ananas, gingembre', 28.00,
     'https://images.unsplash.com/photo-1610970881699-44a5587cabec?w=600', TRUE),
  (6, 7, 'Jus d''orange pressé',  '50cl, frais du jour', 22.00,
     'https://images.unsplash.com/photo-1600271886742-f049cd451bba?w=600', TRUE);

-- Restaurant 7 : Le Couscous Royal
INSERT INTO dishes (restaurant_id, category_id, name, description, price, photo_url, is_available) VALUES
  (7, 1, 'Couscous Royal',         'Agneau, poulet, merguez, légumes', 110.00,
     'https://images.unsplash.com/photo-1574484284002-952d92456975?w=600', TRUE),
  (7, 1, 'Couscous Tfaya',         'Agneau, oignons confits, raisins secs', 95.00,
     'https://images.unsplash.com/photo-1535473895227-bdecb20fb157?w=600', TRUE),
  (7, 1, 'Tajine d''agneau',       'Agneau, pruneaux, amandes', 95.00,
     'https://images.unsplash.com/photo-1530469912745-a215c6b256ea?w=600', TRUE),
  (7, 1, 'Méchoui',                'Épaule d''agneau rôtie, cumin', 130.00,
     'https://images.unsplash.com/photo-1544025162-d76694265947?w=600', TRUE),
  (7, 1, 'Salade marocaine',       'Tomates, concombres, oignons, olives', 35.00,
     'https://images.unsplash.com/photo-1505253716362-afaea1d3d1af?w=600', TRUE);

-- Restaurant 8 : Sweet & Cake
INSERT INTO dishes (restaurant_id, category_id, name, description, price, photo_url, is_available) VALUES
  (8, 8, 'Mille-feuille',           'Pâte feuilletée, crème pâtissière vanille', 30.00,
     'https://images.unsplash.com/photo-1551024601-bec78aea704b?w=600', TRUE),
  (8, 8, 'Éclair au chocolat',      'Pâte à choux, crème chocolat noir', 25.00,
     'https://images.unsplash.com/photo-1614961233913-a5113a4a34ed?w=600', TRUE),
  (8, 8, 'Cheesecake fruits rouges','Biscuit, fromage frais, coulis maison', 35.00,
     'https://images.unsplash.com/photo-1567306226416-28f0efdc88ce?w=600', TRUE),
  (8, 8, 'Briouates au miel',       'Pâtisserie marocaine traditionnelle (x6)', 30.00,
     'https://images.unsplash.com/photo-1586985289688-ca3cf47d3e6e?w=600', TRUE),
  (8, 8, 'Cornes de gazelle',       'Pâte d''amande, fleur d''oranger (x6)', 35.00,
     'https://images.unsplash.com/photo-1571115177098-24ec42ed204d?w=600', TRUE),
  (8, 7, 'Thé à la menthe',         'Servi en théière (4 verres)', 20.00,
     'https://images.unsplash.com/photo-1545665225-b23b99e4d45e?w=600', TRUE);

-- ---------------------------------------------------------
-- Créer un panier vide pour les clients démo
-- ---------------------------------------------------------
INSERT INTO carts (client_id) VALUES (9), (10);
