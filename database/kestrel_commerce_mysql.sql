-- ============================================================================
-- Kestrel Commerce — Export SQL MySQL (Schéma + Données de test)
-- Base cible : shopizer_admin (profil application-mysql.properties)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS `shopizer_admin` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `shopizer_admin`;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS `order_items`;
DROP TABLE IF EXISTS `customer_orders`;
DROP TABLE IF EXISTS `product_categories`;
DROP TABLE IF EXISTS `products`;
DROP TABLE IF EXISTS `categories`;
DROP TABLE IF EXISTS `customers`;
DROP TABLE IF EXISTS `merchant_stores`;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE `merchant_stores` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `code` VARCHAR(32) NOT NULL,
  `name` VARCHAR(120) NOT NULL,
  `currency` VARCHAR(3) NOT NULL,
  `default_language` VARCHAR(5) NOT NULL,
  `email` VARCHAR(120) NOT NULL,
  `phone` VARCHAR(30) DEFAULT NULL,
  `active` BIT(1) NOT NULL DEFAULT b'1',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_merchant_stores_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `categories` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `code` VARCHAR(50) NOT NULL,
  `name` VARCHAR(120) NOT NULL,
  `description` VARCHAR(500) DEFAULT NULL,
  `sort_order` INT NOT NULL DEFAULT 0,
  `visible` BIT(1) NOT NULL DEFAULT b'1',
  `store_id` BIGINT NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_categories_code` (`code`),
  KEY `idx_categories_store` (`store_id`),
  CONSTRAINT `fk_categories_store` FOREIGN KEY (`store_id`) REFERENCES `merchant_stores` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `products` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `sku` VARCHAR(64) NOT NULL,
  `name` VARCHAR(160) NOT NULL,
  `description` VARCHAR(1000) DEFAULT NULL,
  `price` DECIMAL(12,2) NOT NULL,
  `stock_quantity` INT NOT NULL,
  `active` BIT(1) NOT NULL DEFAULT b'1',
  `image_url` VARCHAR(500) DEFAULT NULL,
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `store_id` BIGINT NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_products_sku` (`sku`),
  KEY `idx_products_store` (`store_id`),
  CONSTRAINT `fk_products_store` FOREIGN KEY (`store_id`) REFERENCES `merchant_stores` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `product_categories` (
  `product_id` BIGINT NOT NULL,
  `category_id` BIGINT NOT NULL,
  PRIMARY KEY (`product_id`, `category_id`),
  KEY `idx_pc_category` (`category_id`),
  CONSTRAINT `fk_pc_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`),
  CONSTRAINT `fk_pc_category` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `customers` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `first_name` VARCHAR(80) NOT NULL,
  `last_name` VARCHAR(80) NOT NULL,
  `email` VARCHAR(140) NOT NULL,
  `phone` VARCHAR(30) DEFAULT NULL,
  `billing_address` VARCHAR(250) NOT NULL,
  `city` VARCHAR(80) NOT NULL,
  `country` VARCHAR(80) NOT NULL,
  `store_id` BIGINT NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_customers_email` (`email`),
  KEY `idx_customers_store` (`store_id`),
  CONSTRAINT `fk_customers_store` FOREIGN KEY (`store_id`) REFERENCES `merchant_stores` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `customer_orders` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `order_number` VARCHAR(40) NOT NULL,
  `status` VARCHAR(20) NOT NULL,
  `total_amount` DECIMAL(12,2) NOT NULL,
  `shipping_address` VARCHAR(250) NOT NULL,
  `order_date` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `store_id` BIGINT NOT NULL,
  `customer_id` BIGINT NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_customer_orders_number` (`order_number`),
  KEY `idx_orders_store` (`store_id`),
  KEY `idx_orders_customer` (`customer_id`),
  CONSTRAINT `fk_orders_store` FOREIGN KEY (`store_id`) REFERENCES `merchant_stores` (`id`),
  CONSTRAINT `fk_orders_customer` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `order_items` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `quantity` INT NOT NULL,
  `unit_price` DECIMAL(12,2) NOT NULL,
  `line_total` DECIMAL(12,2) NOT NULL,
  `order_id` BIGINT NOT NULL,
  `product_id` BIGINT NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_order_items_order` (`order_id`),
  KEY `idx_order_items_product` (`product_id`),
  CONSTRAINT `fk_order_items_order` FOREIGN KEY (`order_id`) REFERENCES `customer_orders` (`id`),
  CONSTRAINT `fk_order_items_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Données de test : merchant_stores (3)
INSERT INTO `merchant_stores` (`id`, `code`, `name`, `currency`, `default_language`, `email`, `phone`, `active`) VALUES
  (1, 'KESTREL-EU', 'Kestrel Flagship Europe', 'EUR', 'fr', 'ops@kestrel-commerce.eu', '+33 1 86 95 40 10', b'1'),
  (2, 'TUNIS-TECH', 'Kestrel Tunis Tech Hub', 'TND', 'fr', 'contact@kestrel-tunis.tn', '+216 71 890 110', b'1'),
  (3, 'KESTREL-LUX', 'Kestrel Horology & Atelier', 'EUR', 'en', 'atelier@kestrel-lux.ch', '+41 22 518 09 40', b'1');

-- Données de test : categories (8)
INSERT INTO `categories` (`id`, `code`, `name`, `description`, `sort_order`, `visible`, `store_id`) VALUES
  (1, 'CAT-LAPTOPS', 'Laptops & Workstations', 'Flagship developer and creator notebooks', 1, b'1', 1),
  (2, 'CAT-PHONES', 'Smartphones', 'Unlocked 5G flagship smartphones', 2, b'1', 1),
  (3, 'CAT-ACC', 'Audio & Accessories', 'Wireless audio, chargers, and studio mounts', 3, b'1', 1),
  (4, 'CAT-OUTLET', 'Tunis Tech Essentials', 'High-demand mobile and desk gear in Tunis', 1, b'1', 2),
  (5, 'CAT-WATCHES', 'Luxury Timepieces', 'Swiss mechanical and collector watches', 1, b'1', 3),
  (6, 'CAT-HOME', 'Home & Studio Decor', 'Minimalist interior and desk decor', 4, b'1', 1),
  (7, 'CAT-FASHION', 'Footwear & Leather', 'Designer sneakers, bags, and travel packs', 5, b'1', 1),
  (8, 'CAT-FRAGRANCE', 'Fine Fragrances', 'Signature eau de parfum and unisex scents', 6, b'1', 1);

-- Données de test : products (47)
INSERT INTO `products` (`id`, `sku`, `name`, `description`, `price`, `stock_quantity`, `active`, `image_url`, `created_at`, `store_id`) VALUES
  (1, 'LAP-APP-MBP14', 'Apple MacBook Pro 14" Space Grey', 'Apple M1 Pro chip, Liquid Retina XDR display, 16GB unified memory, 512GB SSD', 1999.99, 14, b'1', '/images/products/LAP-APP-MBP14.jpg', NOW(), 1),
  (2, 'LAP-ASU-ZEN15', 'Asus Zenbook Pro Duo 15', 'Dual-screen 4K OLED creator workstation with Intel Core i9 and RTX graphics', 1799.99, 4, b'1', '/images/products/LAP-ASU-ZEN15.jpg', NOW(), 1),
  (3, 'LAP-HUA-MBX', 'Huawei MateBook X Pro', 'Ultra-slim 3.1K touchscreen ultrabook with magnesium-alloy unibody', 1399.99, 18, b'1', '/images/products/LAP-HUA-MBX.jpg', NOW(), 1),
  (4, 'LAP-DEL-XPS13', 'Dell XPS 13 9300', 'Compact 13.4-inch InfinityEdge display, machined aluminum chassis', 1499.99, 11, b'1', '/images/products/LAP-DEL-XPS13.jpg', NOW(), 1),
  (5, 'LAP-LEN-Y920', 'Lenovo Yoga 920 Convertible', '2-in-1 convertible ultrabook with watchband hinge and active pen support', 1099.99, 3, b'1', '/images/products/LAP-LEN-Y920.jpg', NOW(), 1),
  (6, 'SMA-APP-IP13P', 'Apple iPhone 13 Pro', '6.1-inch Super Retina XDR ProMotion display, A15 Bionic, triple 12MP Pro camera', 1099.99, 22, b'1', '/images/products/SMA-APP-IP13P.jpg', NOW(), 1),
  (7, 'SMA-APP-IPX', 'Apple iPhone X', '5.8-inch bezel-less OLED Super Retina display with Face ID', 899.99, 9, b'1', '/images/products/SMA-APP-IPX.jpg', NOW(), 1),
  (8, 'SMA-OPP-A57', 'Oppo A57 5G', '6.56-inch display, 5000mAh battery with 33W SUPERVOOC fast charging', 249.99, 28, b'1', '/images/products/SMA-OPP-A57.jpg', NOW(), 2),
  (9, 'MOB-PRO-STU12', 'TV Studio Camera Pedestal', 'Professional-grade hydraulic camera support system for broadcast studios', 499.99, 2, b'1', '/images/products/MOB-PRO-STU12.jpg', NOW(), 1),
  (10, 'MOB-GAD-LAMP', 'Clip-On Studio Ring Light', 'Portable bi-color LED key light for mobile video calls and creator desks', 29.99, 45, b'1', '/images/products/MOB-GAD-LAMP.jpg', NOW(), 1),
  (11, 'MOB-TEC-MONO', 'Carbon Travel Monopod', 'Lightweight extendable camera and smartphone stabilizer', 39.99, 31, b'1', '/images/products/MOB-TEC-MONO.jpg', NOW(), 2),
  (12, 'WAT-LON-MC01', 'Longines HydroConquest', 'Automatic Swiss diver''s timepiece with cobalt-blue ceramic bezel and two-tone steel bracelet', 1499.99, 7, b'1', '/images/products/WAT-LON-MC01.jpg', NOW(), 3),
  (13, 'WAT-ROL-SUB01', 'Rolex Submariner Oystersteel', '41mm Oystersteel dive watch with Cerachrom bezel and Calibre 3230', 13999.99, 2, b'1', '/images/products/WAT-ROL-SUB01.jpg', NOW(), 3),
  (14, 'WAT-ROL-DJ41', 'Rolex Datejust 41', 'Iconic Oyster Perpetual timepiece with fluted bezel, diamond-set dial, and Jubilee bracelet', 10999.99, 5, b'1', '/images/products/WAT-ROL-DJ41.jpg', NOW(), 3),
  (15, 'WAT-ROL-MOON', 'Rolex Datejust Two-Tone', 'Classic Oyster Perpetual dress watch in 18k gold and steel with silver sunburst dial', 12999.99, 1, b'1', '/images/products/WAT-ROL-MOON.jpg', NOW(), 3),
  (16, 'WAT-FAS-BRN02', 'Heritage Leather Strap Watch', 'Minimalist brushed-steel case with full-grain brown calfskin strap', 149.99, 19, b'1', '/images/products/WAT-FAS-BRN02.jpg', NOW(), 2),
  (17, 'TAB-APP-IPA-159', 'iPad Mini 2021 Starlight', 'The iPad Mini 2021 in Starlight is a compact and powerful tablet from Apple. Featuring a stunning Retina display, powerful A-series chip, and a sleek design, it offers a premium tablet experience.', 499.99, 47, b'1', '/images/products/TAB-APP-IPA-159.jpg', NOW(), 1),
  (18, 'TAB-SAM-SAM-160', 'Samsung Galaxy Tab S8 Plus Grey', 'The Samsung Galaxy Tab S8 Plus in Grey is a high-performance Android tablet by Samsung. With a large AMOLED display, powerful processor, and S Pen support, it''s ideal for productivity and entertainment.', 599.99, 62, b'1', '/images/products/TAB-SAM-SAM-160.jpg', NOW(), 1),
  (19, 'TAB-SAM-SAM-161', 'Samsung Galaxy Tab White', 'The Samsung Galaxy Tab in White is a sleek and versatile Android tablet. With a vibrant display, long-lasting battery, and a range of features, it offers a great user experience for various tasks.', 349.99, 92, b'1', '/images/products/TAB-SAM-SAM-161.jpg', NOW(), 1),
  (20, 'SUN-FAS-BLA-154', 'Black Sun Glasses', 'The Black Sun Glasses are a classic and stylish choice, featuring a sleek black frame and tinted lenses. They provide both UV protection and a fashionable look.', 29.99, 60, b'1', '/images/products/SUN-FAS-BLA-154.jpg', NOW(), 1),
  (21, 'SUN-FAS-CLA-155', 'Classic Sun Glasses', 'The Classic Sun Glasses offer a timeless design with a neutral frame and UV-protected lenses. These sunglasses are versatile and suitable for various occasions.', 24.99, 1, b'1', '/images/products/SUN-FAS-CLA-155.jpg', NOW(), 1),
  (22, 'SUN-FAS-GRE-156', 'Green and Black Glasses', 'The Green and Black Glasses feature a bold combination of green and black colors, adding a touch of vibrancy to your eyewear collection. They are both stylish and eye-catching.', 34.99, 24, b'1', '/images/products/SUN-FAS-GRE-156.jpg', NOW(), 1),
  (23, 'SUN-FAS-PAR-157', 'Party Glasses', 'The Party Glasses are designed to add flair to your party outfit. With unique shapes or colorful frames, they''re perfect for adding a playful touch to your look during celebrations.', 19.99, 86, b'1', '/images/products/SUN-FAS-PAR-157.jpg', NOW(), 1),
  (24, 'SPO-BRD-AME-137', 'American Football', 'The American Football is a classic ball used in American football games. It is designed for throwing and catching, making it an essential piece of equipment for the sport.', 19.99, 53, b'1', '/images/products/SPO-BRD-AME-137.jpg', NOW(), 2),
  (25, 'SPO-BRD-BAS-138', 'Baseball Ball', 'The Baseball Ball is a standard baseball used in baseball games. It features a durable leather cover and is designed for pitching, hitting, and fielding in the game of baseball.', 8.99, 100, b'1', '/images/products/SPO-BRD-BAS-138.jpg', NOW(), 2),
  (26, 'SPO-BRD-BAS-139', 'Baseball Glove', 'The Baseball Glove is a protective glove worn by baseball players. It is designed to catch and field the baseball, providing players with comfort and control during the game.', 24.99, 22, b'1', '/images/products/SPO-BRD-BAS-139.jpg', NOW(), 2),
  (27, 'SPO-BRD-BAS-140', 'Basketball', 'The Basketball is a standard ball used in basketball games. It is designed for dribbling, shooting, and passing in the game of basketball, suitable for both indoor and outdoor play.', 14.99, 75, b'1', '/images/products/SPO-BRD-BAS-140.jpg', NOW(), 2),
  (28, 'HOM-BRD-DEC-043', 'Decoration Swing', 'The Decoration Swing is a charming addition to your home decor. Crafted with intricate details, it adds a touch of elegance and whimsy to any room.', 59.99, 47, b'1', '/images/products/HOM-BRD-DEC-043.jpg', NOW(), 1),
  (29, 'HOM-BRD-FAM-044', 'Family Tree Photo Frame', 'The Family Tree Photo Frame is a sentimental and stylish way to display your cherished family memories. With multiple photo slots, it tells the story of your loved ones.', 29.99, 77, b'1', '/images/products/HOM-BRD-FAM-044.jpg', NOW(), 1),
  (30, 'HOM-BRD-HOU-045', 'House Showpiece Plant', 'The House Showpiece Plant is an artificial plant that brings a touch of nature to your home without the need for maintenance. It adds greenery and style to any space.', 39.99, 28, b'1', '/images/products/HOM-BRD-HOU-045.jpg', NOW(), 1),
  (31, 'HOM-BRD-PLA-046', 'Stoneware Vase & Dried Botanicals', 'A textured stoneware vase paired with natural dried botanical stems on a decorative wooden trivet, bringing warm organic character to any shelf or table.', 14.99, 59, b'1', '/images/products/HOM-BRD-PLA-046.jpg', NOW(), 1),
  (32, 'WOM-IWC-ING-190', 'IWC Ingenieur Automatic Steel', 'The IWC Ingenieur Automatic Steel watch is a durable and sophisticated timepiece. With a stainless steel case and automatic movement, it combines precision and style for watch enthusiasts.', 4999.99, 90, b'1', '/images/products/WOM-IWC-ING-190.jpg', NOW(), 3),
  (33, 'WOM-ROL-ROL-191', 'Rolex Cellini Moonphase Women', 'The Rolex Cellini Moonphase watch is a masterpiece of horology. Featuring a moon phase complication, it showcases the craftsmanship and elegance that Rolex is renowned for.', 15999.99, 52, b'1', '/images/products/WOM-ROL-ROL-191.jpg', NOW(), 3),
  (34, 'WOM-ROL-ROL-192', 'Rolex Datejust Women', 'The Rolex Datejust Women''s watch is an iconic timepiece designed for women. With a timeless design and a date complication, it offers both elegance and functionality.', 10999.99, 4, b'1', '/images/products/WOM-ROL-ROL-192.jpg', NOW(), 3),
  (35, 'WOM-FAS-WAT-193', 'Watch Gold for Women', 'The Gold Women''s Watch is a stunning accessory that combines luxury and style. Featuring a gold-plated case and a chic design, it adds a touch of glamour to any outfit.', 799.99, 0, b'1', '/images/products/WOM-FAS-WAT-193.jpg', NOW(), 3),
  (36, 'WOM-FAS-BLU-172', 'Slate Grey Leather Satchel', 'A structured pebbled grey leather satchel with gold-tone double buckle straps and top handle, designed for polished everyday carry.', 49.99, 76, b'1', '/images/products/WOM-FAS-BLU-172.jpg', NOW(), 1),
  (37, 'WOM-HES-HES-173', 'Cognac Full-Grain Leather Backpack', 'A handcrafted cognac-brown leather backpack featuring a spacious front zip pocket, reinforced top handle, and durable stitched seams.', 129.99, 99, b'1', '/images/products/WOM-HES-HES-173.jpg', NOW(), 1),
  (38, 'WOM-PRA-PRA-174', 'Minimalist Black Flap Backpack', 'A sleek matte-black leather flap backpack with center strap closure and compact silhouette, ideal for city commuting.', 599.99, 75, b'1', '/images/products/WOM-PRA-PRA-174.jpg', NOW(), 1),
  (39, 'WOM-URB-WHI-175', 'Saddle Brown Leather Backpack', 'A warm saddle-brown leather backpack with gusseted side pockets and front zip compartment for travel and daily essentials.', 39.99, 39, b'1', '/images/products/WOM-URB-WHI-175.jpg', NOW(), 1),
  (40, 'MEN-NIK-NIK-088', 'Nike Flyknit Crimson Runner', 'Lightweight crimson-red Nike Flyknit running sneaker engineered with a breathable knit upper and cushioned white foam sole.', 149.99, 7, b'1', '/images/products/MEN-NIK-NIK-088.jpg', NOW(), 1),
  (41, 'MEN-NIK-NIK-089', 'Nike Air Force 1 Pastel Shadow', 'Layered pastel-toned Nike low-top leather sneakers combining soft lilac, blush, and cream panels with a chunky cushioned sole.', 79.99, 12, b'1', '/images/products/MEN-NIK-NIK-089.jpg', NOW(), 1),
  (42, 'MEN-PUM-PUM-090', 'Nike Metcon Black & White Trainer', 'Low-profile black and white athletic training shoe with breathable hex-mesh upper, supportive heel clip, and crisp white Swoosh.', 89.99, 90, b'1', '/images/products/MEN-PUM-PUM-090.jpg', NOW(), 1),
  (43, 'MEN-OFF-SPO-091', 'Nike White & Black Air Runner', 'Breathable white knit running sneakers featuring a bold black Swoosh, padded collar, and visible Air heel cushioning.', 119.99, 17, b'1', '/images/products/MEN-OFF-SPO-091.jpg', NOW(), 1),
  (44, 'FRA-CAL-CAL-006', 'Valentino Amber Eau De Parfum', 'Warm amber fragrance housed in a faceted glass flacon with a dark geometric cap, blending rich vanilla and woody notes.', 49.99, 29, b'1', '/images/products/FRA-CAL-CAL-006.jpg', NOW(), 1),
  (45, 'FRA-CHA-CHA-007', 'Gabrielle Chanel Eau De Parfum', 'Luminous solar floral fragrance in a square-cut Chanel glass flacon, combining jasmine, ylang-ylang, and orange blossom.', 129.99, 58, b'1', '/images/products/FRA-CHA-CHA-007.jpg', NOW(), 1),
  (46, 'FRA-DIO-DIO-008', 'Midnight Noir Rose Parfum', 'Mysterious evening fragrance in a sleek dark glass flacon with metallic cap, accented by velvety black-rose and musk notes.', 89.99, 98, b'1', '/images/products/FRA-DIO-DIO-008.jpg', NOW(), 1),
  (47, 'FRA-DOL-DOL-009', 'Gucci Mémoire Eau De Parfum', 'Botanical unisex fragrance presented in a fluted emerald-green glass bottle with a brushed gold cap and herbal chamomile notes.', 69.99, 4, b'1', '/images/products/FRA-DOL-DOL-009.jpg', NOW(), 1);

-- Données de test : product_categories (47)
INSERT INTO `product_categories` (`product_id`, `category_id`) VALUES
  (1, 1),
  (2, 1),
  (3, 1),
  (4, 1),
  (5, 1),
  (6, 2),
  (7, 2),
  (8, 4),
  (9, 3),
  (10, 3),
  (11, 4),
  (12, 5),
  (13, 5),
  (14, 5),
  (15, 5),
  (16, 4),
  (17, 1),
  (18, 1),
  (19, 1),
  (20, 3),
  (21, 3),
  (22, 3),
  (23, 3),
  (24, 4),
  (25, 4),
  (26, 4),
  (27, 4),
  (28, 6),
  (29, 6),
  (30, 6),
  (31, 6),
  (32, 5),
  (33, 5),
  (34, 5),
  (35, 5),
  (36, 7),
  (37, 7),
  (38, 7),
  (39, 7),
  (40, 7),
  (41, 7),
  (42, 7),
  (43, 7),
  (44, 8),
  (45, 8),
  (46, 8),
  (47, 8);

-- Données de test : customers (7)
INSERT INTO `customers` (`id`, `first_name`, `last_name`, `email`, `phone`, `billing_address`, `city`, `country`, `store_id`) VALUES
  (1, 'Amine', 'Ben Salah', 'amine.bensalah@esct.tn', '+216 22 340 112', '18 Avenue Habib Bourguiba', 'Tunis', 'Tunisia', 1),
  (2, 'Salma', 'Trabelsi', 'salma.trabelsi@isamm.tn', '+216 55 812 904', '42 Rue de la Liberte', 'Manouba', 'Tunisia', 1),
  (3, 'Claire', 'Moreau', 'claire.moreau@atelier-paris.fr', '+33 6 42 18 77 09', '14 Rue des Martyrs', 'Paris', 'France', 1),
  (4, 'Youssef', 'Khelifi', 'youssef.khelifi@techmail.tn', '+216 98 411 007', '7 Impasse des Jasmins, La Marsa', 'Tunis', 'Tunisia', 2),
  (5, 'Mehdi', 'Jaziri', 'mehdi.jaziri@sfax-dev.tn', '+216 24 709 331', '105 Route de Gremda', 'Sfax', 'Tunisia', 2),
  (6, 'Marc', 'Delacroix', 'marc.delacroix@geneva-private.ch', '+41 79 310 44 20', '22 Rue du Rhone', 'Geneva', 'Switzerland', 3),
  (7, 'Ines', 'Bouazizi', 'ines.bouazizi@sousse-studio.tn', '+216 50 912 440', '8 Boulevard du 14 Janvier', 'Sousse', 'Tunisia', 1);

-- Données de test : customer_orders (8)
INSERT INTO `customer_orders` (`id`, `order_number`, `status`, `total_amount`, `shipping_address`, `order_date`, `store_id`, `customer_id`) VALUES
  (1, 'ORD-2026-1001', 'DELIVERED', 2059.97, '18 Avenue Habib Bourguiba, Tunis', NOW(), 1, 1),
  (2, 'ORD-2026-1002', 'SHIPPED', 1599.98, '42 Rue de la Liberte, Manouba', NOW(), 1, 2),
  (3, 'ORD-2026-1003', 'CONFIRMED', 3299.98, '14 Rue des Martyrs, Paris', NOW(), 1, 3),
  (4, 'ORD-2026-1004', 'PENDING', 2299.98, '8 Boulevard du 14 Janvier, Sousse', NOW(), 1, 7),
  (5, 'ORD-2026-1005', 'DELIVERED', 539.97, '7 Impasse des Jasmins, La Marsa', NOW(), 2, 4),
  (6, 'ORD-2026-1006', 'PENDING', 299.98, '105 Route de Gremda, Sfax', NOW(), 2, 5),
  (7, 'ORD-2026-1007', 'CONFIRMED', 15499.98, '22 Rue du Rhone, Geneva', NOW(), 3, 6),
  (8, 'ORD-2026-1008', 'CANCELLED', 1099.99, '14 Rue des Martyrs, Paris', NOW(), 1, 3);

-- Données de test : order_items (14)
INSERT INTO `order_items` (`id`, `quantity`, `unit_price`, `line_total`, `order_id`, `product_id`) VALUES
  (1, 1, 1999.99, 1999.99, 1, 1),
  (2, 2, 29.99, 59.98, 1, 10),
  (3, 1, 1099.99, 1099.99, 2, 6),
  (4, 1, 499.99, 499.99, 2, 9),
  (5, 1, 1799.99, 1799.99, 3, 2),
  (6, 1, 1499.99, 1499.99, 3, 4),
  (7, 1, 1399.99, 1399.99, 4, 3),
  (8, 1, 899.99, 899.99, 4, 7),
  (9, 2, 249.99, 499.98, 5, 8),
  (10, 1, 39.99, 39.99, 5, 11),
  (11, 2, 149.99, 299.98, 6, 16),
  (12, 1, 13999.99, 13999.99, 7, 13),
  (13, 1, 1499.99, 1499.99, 7, 12),
  (14, 1, 1099.99, 1099.99, 8, 5);
