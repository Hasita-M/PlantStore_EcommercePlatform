USE plantstore;

-- =============================================
-- 1. Seed Categories
-- =============================================

INSERT INTO categories (id, name, description)
VALUES
    (1, 'Indoor Plants', 'Plants suitable for indoor spaces'),
    (2, 'Outdoor Plants', 'Plants suitable for gardens and outdoor spaces'),
    (3, 'Succulents & Cacti', 'Low-maintenance succulents and cacti'),
    (4, 'Pots & Planters', 'Decorative pots and planters'),
    (5, 'Plant Care', 'Plant care products and accessories');


-- =============================================
-- 2. Seed Products
-- =============================================

-- Indoor Plants

INSERT INTO products
(category_id, sku, name, brand, description, price, stock_quantity, image_url)
VALUES
    (1, 'IND-001', 'Monstera Deliciosa', 'GreenLeaf',
     'A tropical indoor plant with large split leaves.',
     39.99, 25, '/images/products/monstera.jpg'),

    (1, 'IND-002', 'Snake Plant', 'Urban Jungle',
     'An easy-care indoor plant with upright green leaves.',
     24.99, 30, '/images/products/snake-plant.jpg'),

    (1, 'IND-003', 'Peace Lily', 'GreenLeaf',
     'An elegant indoor plant with white flowers.',
     29.99, 18, '/images/products/peace-lily.jpg'),

    (1, 'IND-004', 'Golden Pothos', 'Plant Haven',
     'A fast-growing trailing plant suitable for beginners.',
     19.99, 40, '/images/products/pothos.jpg');


-- Outdoor Plants

INSERT INTO products
(category_id, sku, name, brand, description, price, stock_quantity, image_url)
VALUES
    (2, 'OUT-001', 'Lavender', 'Garden Bloom',
     'A fragrant flowering plant suitable for sunny gardens.',
     18.99, 35, '/images/products/lavender.jpg'),

    (2, 'OUT-002', 'Hydrangea', 'Garden Bloom',
     'A beautiful flowering shrub with large flower clusters.',
     34.99, 15, '/images/products/hydrangea.jpg'),

    (2, 'OUT-003', 'Rose Bush', 'Plant Haven',
     'A classic outdoor flowering plant with colourful roses.',
     32.99, 20, '/images/products/rose.jpg'),

    (2, 'OUT-004', 'Japanese Maple', 'GreenLeaf',
     'An ornamental tree with distinctive colourful foliage.',
     89.99, 8, '/images/products/japanese-maple.jpg');


-- Succulents & Cacti

INSERT INTO products
(category_id, sku, name, brand, description, price, stock_quantity, image_url)
VALUES
    (3, 'SUC-001', 'Aloe Vera', 'GreenLeaf',
     'A low-maintenance succulent with thick green leaves.',
     14.99, 45, '/images/products/aloe-vera.jpg'),

    (3, 'SUC-002', 'Jade Plant', 'Urban Jungle',
     'A compact succulent with thick oval-shaped leaves.',
     16.99, 28, '/images/products/jade-plant.jpg'),

    (3, 'SUC-003', 'Echeveria', 'Plant Haven',
     'A decorative succulent with rosette-shaped leaves.',
     12.99, 3, '/images/products/echeveria.jpg'),

    (3, 'SUC-004', 'Golden Barrel Cactus', 'Urban Jungle',
     'A round cactus with distinctive golden spines.',
     22.99, 0, '/images/products/barrel-cactus.jpg');


-- Pots & Planters

INSERT INTO products
(category_id, sku, name, brand, description, price, stock_quantity, image_url)
VALUES
    (4, 'POT-001', 'White Ceramic Pot', 'Terra Living',
     'A minimalist white ceramic pot for indoor plants.',
     19.99, 50, '/images/products/ceramic-pot.jpg'),

    (4, 'POT-002', 'Terracotta Pot', 'Terra Living',
     'A traditional clay pot with a drainage hole.',
     9.99, 60, '/images/products/terracotta-pot.jpg'),

    (4, 'POT-003', 'Hanging Planter', 'Urban Jungle',
     'A decorative hanging planter for trailing plants.',
     27.99, 20, '/images/products/hanging-planter.jpg'),

    (4, 'POT-004', 'Self-Watering Planter', 'Terra Living',
     'A planter with a built-in water reservoir.',
     34.99, 12, '/images/products/self-watering-planter.jpg');


-- Plant Care

INSERT INTO products
(category_id, sku, name, brand, description, price, stock_quantity, image_url)
VALUES
    (5, 'CARE-001', 'Organic Potting Soil', 'Garden Bloom',
     'Nutrient-rich potting soil for indoor and outdoor plants.',
     15.99, 80, '/images/products/potting-soil.jpg'),

    (5, 'CARE-002', 'Liquid Plant Fertilizer', 'GreenLeaf',
     'Liquid fertilizer designed to support healthy plant growth.',
     12.99, 55, '/images/products/fertilizer.jpg'),

    (5, 'CARE-003', 'Plant Watering Can', 'Terra Living',
     'A lightweight watering can with a long spout.',
     18.99, 30, '/images/products/watering-can.jpg'),

    (5, 'CARE-004', 'Pruning Shears', 'Garden Bloom',
     'Gardening shears for trimming plants and small branches.',
     24.99, 25, '/images/products/pruning-shears.jpg');


-- Demo administrator account
INSERT INTO customers (
    first_name,
    last_name,
    email,
    password_hash,
    phone,
    role
)
VALUES (
           'Admin',
           'User',
           'admin@plantstore.com',
           '{bcrypt}$2a$10$MGOI7wYyQMxzEzKbyv3TxOUtbfZ.kfwMX7IA29DBRPGEXmV1ZQGua',
           NULL,
           'ADMIN'
       );