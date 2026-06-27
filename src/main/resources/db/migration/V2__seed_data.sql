-- Demo user: demo@shop.com / password
INSERT INTO users (email, password_hash, full_name)
VALUES (
    'demo@shop.com',
    '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG',
    'Demo Customer'
);

INSERT INTO products (name, description, category, price, stock) VALUES
('Nike Air Max Shoes', 'Comfortable running shoes with cushioned sole', 'shoes', 4999.00, 50),
('Adidas Ultraboost', 'Premium lifestyle sneakers', 'shoes', 8999.00, 30),
('HP Pavilion Laptop', '15.6 inch laptop, 16GB RAM, 512GB SSD', 'laptop', 64999.00, 20),
('Lenovo IdeaPad', 'Lightweight laptop for everyday use, 8GB RAM', 'laptop', 54999.00, 25),
('Dell Inspiron 15', 'Business laptop with Intel i5 processor', 'laptop', 69999.00, 15),
('Samsung Galaxy Buds', 'Wireless earbuds with noise cancellation', 'electronics', 7999.00, 100),
('Apple Watch SE', 'Fitness tracking smartwatch', 'electronics', 24999.00, 40);

INSERT INTO faqs (category, question, answer) VALUES
('returns', 'How do I return a product?', 'You can return most items within 30 days of delivery. Go to My Orders, select the item, and click Return. Items must be unused and in original packaging.'),
('returns', 'What is the return window?', 'Our standard return window is 30 days from the delivery date. Electronics may have a 15-day return window.'),
('refunds', 'When will I receive my refund?', 'Refunds are processed within 5-7 business days after we receive your returned item. The amount will be credited to your original payment method.'),
('refunds', 'How long do refunds take?', 'Once approved, refunds typically appear in your account within 5-7 business days depending on your bank.'),
('shipping', 'How can I track my order?', 'Once your order ships, you will receive a tracking number. You can also ask our support agent for the latest status.'),
('shipping', 'What are the delivery times?', 'Standard delivery takes 3-5 business days. Express delivery is available in select cities within 1-2 business days.'),
('products', 'Do you offer product recommendations?', 'Yes! Ask our AI assistant to recommend products by category and budget, for example laptops under a specific price.');

INSERT INTO orders (user_id, status, total_amount, tracking_number, expected_delivery, created_at) VALUES
(1, 'SHIPPED', 4999.00, 'TRK-NIKE-1001', CURRENT_DATE + INTERVAL '2 days', NOW() - INTERVAL '3 days'),
(1, 'RETURN_REQUESTED', 8999.00, 'TRK-ADIDAS-1002', CURRENT_DATE - INTERVAL '5 days', NOW() - INTERVAL '20 days'),
(1, 'REFUNDED', 24999.00, 'TRK-APPLE-1003', CURRENT_DATE - INTERVAL '10 days', NOW() - INTERVAL '45 days');

INSERT INTO order_items (order_id, product_id, quantity, unit_price) VALUES
(1, 1, 1, 4999.00),
(2, 2, 1, 8999.00),
(3, 7, 1, 24999.00);
