INSERT INTO coupons (id, code, type, details, expiration_date, active, created_at, updated_at)
VALUES (1, 'CART10', 'CART_WISE', '{ "threshold": 100, "discountPercent": 10 }', NULL, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO coupons (id, code, type, details, expiration_date, active, created_at, updated_at)
VALUES (2, 'PROD20', 'PRODUCT_WISE', '{ "productId": 123, "discountPercent": 20 }', NULL, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO coupons (id, code, type, details, expiration_date, active, created_at, updated_at)
VALUES (3, 'BUY2GET1', 'BXGY',
        '{ "buyProducts":[{"productId":1,"quantity":2}], "getProducts":[{"productId":2,"quantity":1}] }',
        NULL, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
