-- SmartShelf Sample Data for Testing (SQLite)
-- Member 1: Database & Foundation
-- Note: Dates use ISO yyyy-MM-dd and ISO date-time text.

PRAGMA foreign_keys = ON;

INSERT OR IGNORE INTO products (product_id, product_name, brand, purchase_price, original_selling_price, low_stock_threshold) VALUES
    (1, 'Fresh Milk 1L', 'Aarong', 75.00, 95.00, 10),
    (2, 'Orange Juice 1L', 'Pran', 110.00, 140.00, 8),
    (3, 'Miniket Rice 5kg', 'ACI', 340.00, 390.00, 10),
    (4, 'Whole Wheat Bread', 'Bakers', 45.00, 65.00, 6);

-- Sample batches: valid, expiring soon, expired, and zero-quantity
INSERT OR IGNORE INTO batches (batch_id, product_id, batch_number, quantity, expiry_date) VALUES
    (1, 1, 'B001', 15, '2026-12-02'),
    (2, 1, 'B002', 20, '2026-12-20'),
    (3, 2, 'B003', 12, '2026-11-20'),
    (4, 3, 'B004', 5, '2027-06-30'),
    (5, 4, 'B005', 0, '2026-12-05');
