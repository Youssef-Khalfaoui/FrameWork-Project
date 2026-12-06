-- ============================================================
-- Shopizer Admin REST API - MySQL Schema & Seed Data
-- ESCT / ISAMM - Mini-projet Spring Boot 2026-2027
-- ============================================================

CREATE DATABASE IF NOT EXISTS shopizer_admin
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE shopizer_admin;

DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS customer_orders;
DROP TABLE IF EXISTS product_categories;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS customers;
DROP TABLE IF EXISTS merchant_stores;

CREATE TABLE merchant_stores (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(32) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    currency VARCHAR(3) NOT NULL DEFAULT 'EUR',
    default_language VARCHAR(5) NOT NULL DEFAULT 'fr',
    email VARCHAR(120) NOT NULL,
    phone VARCHAR(30),
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    description VARCHAR(500),
    sort_order INT NOT NULL DEFAULT 0,
    visible BOOLEAN NOT NULL DEFAULT TRUE,
    store_id BIGINT NOT NULL,
    CONSTRAINT fk_category_store FOREIGN KEY (store_id) REFERENCES merchant_stores(id)
);

CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sku VARCHAR(64) NOT NULL UNIQUE,
    name VARCHAR(160) NOT NULL,
    description VARCHAR(1000),
    price DECIMAL(12, 2) NOT NULL,
    stock_quantity INT NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    image_url VARCHAR(500),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    store_id BIGINT NOT NULL,
    CONSTRAINT fk_product_store FOREIGN KEY (store_id) REFERENCES merchant_stores(id)
);

CREATE TABLE product_categories (
    product_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    PRIMARY KEY (product_id, category_id),
    CONSTRAINT fk_pc_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
    CONSTRAINT fk_pc_category FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE CASCADE
);

CREATE TABLE customers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(80) NOT NULL,
    last_name VARCHAR(80) NOT NULL,
    email VARCHAR(140) NOT NULL UNIQUE,
    phone VARCHAR(30),
    billing_address VARCHAR(250) NOT NULL,
    city VARCHAR(80) NOT NULL,
    country VARCHAR(80) NOT NULL,
    store_id BIGINT NOT NULL,
    CONSTRAINT fk_customer_store FOREIGN KEY (store_id) REFERENCES merchant_stores(id)
);

CREATE TABLE customer_orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_number VARCHAR(40) NOT NULL UNIQUE,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    total_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    shipping_address VARCHAR(250) NOT NULL,
    order_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    store_id BIGINT NOT NULL,
    customer_id BIGINT NOT NULL,
    CONSTRAINT fk_order_store FOREIGN KEY (store_id) REFERENCES merchant_stores(id),
    CONSTRAINT fk_order_customer FOREIGN KEY (customer_id) REFERENCES customers(id)
);

CREATE TABLE order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    quantity INT NOT NULL,
    unit_price DECIMAL(12, 2) NOT NULL,
    line_total DECIMAL(12, 2) NOT NULL,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    CONSTRAINT fk_item_order FOREIGN KEY (order_id) REFERENCES customer_orders(id) ON DELETE CASCADE,
    CONSTRAINT fk_item_product FOREIGN KEY (product_id) REFERENCES products(id)
);

-- Seed Data
INSERT INTO merchant_stores (code, name, currency, default_language, email, phone, active) VALUES
('SHOPIZER-MAIN', 'Shopizer Flagship Store', 'EUR', 'fr', 'ops@shopizer-flagship.tn', '+216 71 450 200', TRUE),
('TUNIS-OUTLET', 'Tunis Tech Outlet', 'TND', 'fr', 'contact@tunis-outlet.tn', '+216 71 890 110', TRUE);

INSERT INTO categories (code, name, description, sort_order, visible, store_id) VALUES
('CAT-LAPTOPS', 'Workstations & Laptops', 'High-performance developer laptops and mobile workstations', 1, TRUE, 1),
('CAT-AUDIO', 'Studio Audio', 'Reference headphones, DACs, and desktop microphones', 2, TRUE, 1),
('CAT-ACC', 'Desk Accessories', 'Mechanical keyboards, docks, and ergonomic stands', 3, TRUE, 1),
('CAT-OUTLET', 'Refurbished Gear', 'Certified refurbished monitors and peripherals', 1, TRUE, 2);

INSERT INTO products (sku, name, description, price, stock_quantity, active, store_id) VALUES
('SKU-MBP-14', 'ThinkPad X1 Carbon Gen 12', '14-inch 2.8K OLED, Intel Core Ultra 7, 32GB RAM, 1TB NVMe', 1890.00, 14, TRUE, 1),
('SKU-KEY-75', 'Keychron Q1 Pro Mechanical', 'CNC aluminum 75% wireless mechanical keyboard with tactile switches', 199.00, 4, TRUE, 1),
('SKU-HD-650', 'Sennheiser HD 660S2', 'Open-back audiophile reference headphones', 499.00, 9, TRUE, 1),
('SKU-DOCK-TB4', 'CalDigit TS4 Thunderbolt 4 Dock', '18-port desktop connectivity hub with 98W host charging', 369.00, 3, TRUE, 1),
('SKU-MON-27', 'Dell UltraSharp U2723QE (Refurb)', '27-inch 4K IPS Black USB-C Hub Monitor', 1450.00, 6, TRUE, 2);

INSERT INTO product_categories (product_id, category_id) VALUES
(1, 1), (2, 3), (3, 2), (4, 1), (4, 3), (5, 4);

INSERT INTO customers (first_name, last_name, email, phone, billing_address, city, country, store_id) VALUES
('Amine', 'Ben Salah', 'amine.bensalah@esct.tn', '+216 22 340 112', '18 Avenue Habib Bourguiba', 'Tunis', 'Tunisia', 1),
('Salma', 'Trabelsi', 'salma.trabelsi@isamm.tn', '+216 55 812 904', '42 Rue de la Liberte, Manouba', 'Manouba', 'Tunisia', 1),
('Youssef', 'Khelifi', 'youssef.khelifi@techmail.tn', '+216 98 411 007', '7 Impasse des Jasmins, La Marsa', 'Tunis', 'Tunisia', 2);

INSERT INTO customer_orders (order_number, status, total_amount, shipping_address, store_id, customer_id) VALUES
('ORD-2026-1001', 'CONFIRMED', 2288.00, '18 Avenue Habib Bourguiba, Tunis', 1, 1),
('ORD-2026-1002', 'PENDING', 499.00, '42 Rue de la Liberte, Manouba', 1, 2);

INSERT INTO order_items (quantity, unit_price, line_total, order_id, product_id) VALUES
(1, 1890.00, 1890.00, 1, 1),
(2, 199.00, 398.00, 1, 2),
(1, 499.00, 499.00, 2, 3);
