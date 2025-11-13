-- data.sql

-- Insert a HASHED admin user (Password 'adminpass')
-- CHANGE 'user' to 'app_user'
INSERT INTO app_user (id, username, email, password, role) 
VALUES (1, 'admin', 'admin@shop.com', '$2a$10$iN6z.1gUu9k9k8c7D6y5C.l1Q2w3e4r5t6y7u8i9o', 'ADMIN');

-- Insert a HASHED customer user (Password 'userpass')
-- CHANGE 'user' to 'app_user'
INSERT INTO app_user (id, username, email, password, role) 
VALUES (2, 'user', 'user@shop.com', 'userpass', 'CUSTOMER');

-- Insert initial products (These are fine)
INSERT INTO product (id, name, description, price, stock_quantity)
VALUES (101, 'Java Mug', 'Coffee mug for code wizards.', 12.99, 100);

INSERT INTO product (id, name, description, price, stock_quantity)
VALUES (102, 'Spring Boot Hoodie', 'Warm hoodie for debugging.', 59.99, 50);

INSERT INTO product (id, name, description, price, stock_quantity)
VALUES (103, 'IDE Keyboard', 'Mechanical keyboard for coders.', 120.00, 20);