-- Categories
INSERT INTO categories (name, description, display_order) VALUES
('Coffee', 'Espresso-based coffee beverages', 1),
('Non-Coffee', 'Refreshing non-coffee drinks', 2),
('Pastry', 'Freshly baked pastries', 3),
('Snacks', 'Light bites and snacks', 4),
('Specialty', 'Chef''s special beverages', 5);

-- Users (password: admin123 / cashier123 / barista123 — BCrypt)
INSERT INTO users (username, password_hash, full_name, role) VALUES
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Admin Fair Cafe', 'ADMIN'),
('cashier1', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Aina Cashier', 'CASHIER'),
('cashier2', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Budi Cashier', 'CASHIER'),
('barista1', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Clara Barista', 'BARISTA'),
('manager', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Doni Manager', 'MANAGER');

-- Menu Items
INSERT INTO menu_items (category_id, name, description, price) VALUES
(1, 'Espresso', 'Double shot espresso', 25000),
(1, 'Cafe Latte', 'Espresso with steamed milk', 35000),
(1, 'Cappuccino', 'Espresso with foamed milk', 35000),
(1, 'Caramel Macchiato', 'Vanilla steamed milk with espresso and caramel', 42000),
(1, 'Cold Brew', '12-hour cold brewed coffee', 38000),
(2, 'Matcha Latte', 'Ceremonial matcha with steamed milk', 40000),
(2, 'Chocolate Bliss', 'Rich hot chocolate', 38000),
(2, 'Fresh Orange Juice', 'Squeezed to order', 30000),
(2, 'Lychee Tea', 'Iced lychee green tea', 32000),
(3, 'Croissant', 'Butter croissant, flaky', 18000),
(3, 'Banana Bread', 'Homemade banana loaf slice', 22000),
(3, 'Cinnamon Roll', 'With cream cheese frosting', 25000),
(4, 'Tuna Sandwich', 'Grilled tuna melt sandwich', 28000),
(4, 'Caesar Wrap', 'Chicken caesar wrap', 30000),
(5, 'Affogato', 'Vanilla ice cream with hot espresso', 35000);

-- Modifier Groups
INSERT INTO modifier_groups (name, selection_type, is_required, display_order) VALUES
('Milk Type', 'SINGLE', FALSE, 1),
('Size', 'SINGLE', TRUE, 2),
('Extra Shot', 'SINGLE', FALSE, 3),
('Sweetness Level', 'SINGLE', FALSE, 4);

-- Modifiers
INSERT INTO modifiers (modifier_group_id, name, price_adjustment, is_default, display_order) VALUES
(1, 'Whole Milk', 0, TRUE, 1),
(1, 'Oat Milk', 5000, FALSE, 2),
(1, 'Almond Milk', 5000, FALSE, 3),
(1, 'Soy Milk', 3000, FALSE, 4),
(2, 'Regular', 0, TRUE, 1),
(2, 'Large', 5000, FALSE, 2),
(3, 'Extra Shot', 5000, FALSE, 1),
(4, 'Normal', 0, TRUE, 1),
(4, 'Less Sweet', 0, FALSE, 2),
(4, 'No Sugar', 0, FALSE, 3);

-- Link modifier groups to menu items
INSERT INTO item_modifier_groups (menu_item_id, modifier_group_id)
SELECT mi.id, mg.id FROM menu_items mi, modifier_groups mg
WHERE mi.category_id IN (1, 2, 5) AND mg.name IN ('Milk Type', 'Size', 'Sweetness Level');

INSERT INTO item_modifier_groups (menu_item_id, modifier_group_id)
SELECT mi.id, mg.id FROM menu_items mi, modifier_groups mg
WHERE mi.category_id IN (1, 2, 5) AND mg.name = 'Extra Shot';
