USE plantstore;

-- =============================================
-- 1. Customers
-- =============================================
CREATE TABLE IF NOT EXISTS customers (
                                         id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                         first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    phone VARCHAR(30),
    role ENUM('CUSTOMER', 'ADMIN') NOT NULL DEFAULT 'CUSTOMER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    ON UPDATE CURRENT_TIMESTAMP
    );

-- =============================================
-- 2. Addresses
-- =============================================
CREATE TABLE IF NOT EXISTS addresses (
                                         id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                         customer_id BIGINT NOT NULL,
                                         recipient_name VARCHAR(200) NOT NULL,
    street VARCHAR(255) NOT NULL,
    apartment VARCHAR(50),
    city VARCHAR(100) NOT NULL,
    province VARCHAR(100) NOT NULL,
    postal_code VARCHAR(20) NOT NULL,
    country VARCHAR(100) NOT NULL DEFAULT 'Canada',
    phone VARCHAR(30),
    address_type ENUM('SHIPPING', 'BILLING') NOT NULL,
    is_default BOOLEAN NOT NULL DEFAULT FALSE,

    FOREIGN KEY (customer_id)
    REFERENCES customers(id) ON DELETE CASCADE
    );

-- =============================================
-- 3. Payment Methods (Simulated)
-- =============================================
CREATE TABLE IF NOT EXISTS payment_methods (
                                               id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                               customer_id BIGINT NOT NULL,
                                               cardholder_name VARCHAR(200) NOT NULL,
    card_type VARCHAR(30) NOT NULL,
    card_last_four CHAR(4) NOT NULL,
    expiry_month INT NOT NULL,
    expiry_year INT NOT NULL,
    mock_payment_token VARCHAR(100) NOT NULL UNIQUE,
    is_default BOOLEAN NOT NULL DEFAULT FALSE,

    CHECK (expiry_month BETWEEN 1 AND 12),

    FOREIGN KEY (customer_id)
    REFERENCES customers(id) ON DELETE CASCADE
    );

-- =============================================
-- 4. Categories
-- =============================================
CREATE TABLE IF NOT EXISTS categories (
                                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                          name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(500)
    );

-- =============================================
-- 5. Products
-- =============================================
CREATE TABLE IF NOT EXISTS products (
                                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                        category_id BIGINT NOT NULL,
                                        sku VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(200) NOT NULL,
    brand VARCHAR(100) NOT NULL,
    description TEXT NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    stock_quantity INT NOT NULL DEFAULT 0,
    image_url VARCHAR(500) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    ON UPDATE CURRENT_TIMESTAMP,

    CHECK (price >= 0),
    CHECK (stock_quantity >= 0),

    FOREIGN KEY (category_id)
    REFERENCES categories(id),

    INDEX idx_product_name (name),
    INDEX idx_product_brand (brand),
    INDEX idx_product_price (price)
    );

-- =============================================
-- 6. Shopping Carts
-- =============================================
CREATE TABLE IF NOT EXISTS carts (
                                     id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                     customer_id BIGINT UNIQUE,
                                     session_id VARCHAR(255) UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    ON UPDATE CURRENT_TIMESTAMP,

    CHECK (
              customer_id IS NOT NULL
              OR session_id IS NOT NULL
          ),

    FOREIGN KEY (customer_id)
    REFERENCES customers(id) ON DELETE CASCADE
    );

-- =============================================
-- 7. Cart Items
-- =============================================
CREATE TABLE IF NOT EXISTS cart_items (
                                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                          cart_id BIGINT NOT NULL,
                                          product_id BIGINT NOT NULL,
                                          quantity INT NOT NULL DEFAULT 1,
                                          added_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

                                          CHECK (quantity > 0),

    UNIQUE (cart_id, product_id),

    FOREIGN KEY (cart_id)
    REFERENCES carts(id) ON DELETE CASCADE,

    FOREIGN KEY (product_id)
    REFERENCES products(id)
    );

-- =============================================
-- 8. Orders
-- =============================================
CREATE TABLE IF NOT EXISTS orders (
                                      id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                      order_number VARCHAR(50) NOT NULL UNIQUE,
    customer_id BIGINT NOT NULL,

    subtotal DECIMAL(12, 2) NOT NULL,
    total_amount DECIMAL(12, 2) NOT NULL,

    order_status ENUM(
                         'PENDING',
                         'CONFIRMED',
                         'CANCELLED'
                     ) NOT NULL DEFAULT 'PENDING',

    payment_status ENUM(
                           'PENDING',
                           'APPROVED',
                           'DECLINED'
                       ) NOT NULL DEFAULT 'PENDING',

    payment_card_last_four CHAR(4),

    shipping_name VARCHAR(200) NOT NULL,
    shipping_street VARCHAR(255) NOT NULL,
    shipping_apartment VARCHAR(50),
    shipping_city VARCHAR(100) NOT NULL,
    shipping_province VARCHAR(100) NOT NULL,
    shipping_postal_code VARCHAR(20) NOT NULL,
    shipping_country VARCHAR(100) NOT NULL,
    shipping_phone VARCHAR(30),

    billing_address TEXT NOT NULL,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CHECK (subtotal >= 0),
    CHECK (total_amount >= 0),

    FOREIGN KEY (customer_id)
    REFERENCES customers(id),

    INDEX idx_order_date (created_at)
    );

-- =============================================
-- 9. Order Items
-- =============================================
CREATE TABLE IF NOT EXISTS order_items (
                                           id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                           order_id BIGINT NOT NULL,
                                           product_id BIGINT NOT NULL,
                                           product_name VARCHAR(200) NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,
    quantity INT NOT NULL,

    CHECK (unit_price >= 0),
    CHECK (quantity > 0),

    UNIQUE (order_id, product_id),

    FOREIGN KEY (order_id)
    REFERENCES orders(id),

    FOREIGN KEY (product_id)
    REFERENCES products(id)
    );