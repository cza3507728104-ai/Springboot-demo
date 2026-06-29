USE order_demo;

INSERT INTO product (name, price, stock)
SELECT 'Spring Boot 实战课', 99.00, 100
WHERE NOT EXISTS (SELECT 1 FROM product WHERE name = 'Spring Boot 实战课');

INSERT INTO product (name, price, stock)
SELECT 'Redis 入门课', 59.00, 80
WHERE NOT EXISTS (SELECT 1 FROM product WHERE name = 'Redis 入门课');
