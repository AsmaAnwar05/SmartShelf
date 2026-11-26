-- SmartShelf Sample Data for Testing (SQLite)
-- Member 1: Database & Foundation
-- Note: Dates use ISO yyyy-MM-dd and ISO date-time text.

PRAGMA foreign_keys = ON;

INSERT OR IGNORE INTO categories (category_id, category_name) VALUES
    (1, 'Dairy'),
    (2, 'Beverages'),
    (3, 'Grains & Rice'),
    (4, 'Bakery');

INSERT OR IGNORE INTO products (product_id, category_id, product_name, brand, purchase_price, original_selling_price, low_stock_threshold) VALUES
    (1, 1, 'Fresh Milk 1L', 'Aarong', 75.00, 95.00, 10),
    (2, 2, 'Orange Juice 1L', 'Pran', 110.00, 140.00, 8),
    (3, 3, 'Miniket Rice 5kg', 'ACI', 340.00, 390.00, 10),
    (4, 4, 'Whole Wheat Bread', 'Bakers', 45.00, 65.00, 6);

-- Sample batches: valid, expiring soon, and expired (relative to 2026-11-25)
INSERT OR IGNORE INTO batches (batch_id, product_id, batch_number, quantity, expiry_date) VALUES
    (1, 1, 'B001', 15, '2026-11-28'),
    (2, 1, 'B002', 20, '2026-12-15'),
    (3, 2, 'B003', 12, '2026-11-20'),
    (4, 3, 'B004', 5, '2027-06-30'),
    (5, 4, 'B005', 0, '2026-11-30');

-- Sample discount rules (matches blueprint example for Milk)
INSERT OR IGNORE INTO discount_rules (rule_id, product_id, remaining_days_threshold, discount_percent) VALUES
    (1, 1, 7, 10.0),
    (2, 1, 5, 15.0),
    (3, 1, 3, 20.0),
    (4, 1, 1, 30.0),
    (5, 4, 2, 25.0);

-- Sample notifications with standard prefix tags
INSERT OR IGNORE INTO notifications (notification_id, message, created_at) VALUES
    (1, '[EXPIRING SOON] Fresh Milk 1L - Batch B001 expires in 3 days.', '2026-11-25T09:00:00'),
    (2, '[EXPIRED] Orange Juice 1L - Batch B003 has expired.', '2026-11-25T09:00:00'),
    (3, '[LOW STOCK] Miniket Rice 5kg has only 5 units remaining.', '2026-11-25T09:00:00');
