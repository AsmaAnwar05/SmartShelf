
PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS users (
                                     user_id INTEGER PRIMARY KEY AUTOINCREMENT,
                                     full_name TEXT,
                                     username TEXT UNIQUE NOT NULL,
                                     password_hash TEXT NOT NULL,
                                     recovery_question TEXT,
                                     recovery_answer_hash TEXT,
                                     created_at TEXT
);

CREATE TABLE IF NOT EXISTS products (
                                        product_id INTEGER PRIMARY KEY AUTOINCREMENT,
                                        user_id INTEGER NOT NULL,
                                        product_name TEXT NOT NULL,
                                        purchase_price REAL CHECK (
                                        purchase_price IS NULL OR purchase_price >= 0
),
    original_selling_price REAL CHECK (
                                          original_selling_price IS NULL OR original_selling_price >= 0
                                      ),
    low_stock_threshold INTEGER CHECK (
                                          low_stock_threshold IS NULL OR low_stock_threshold >= 0
                                      ),
    FOREIGN KEY (user_id)
    REFERENCES users(user_id) ON DELETE CASCADE
    );

CREATE TABLE IF NOT EXISTS batches (
                                       batch_id INTEGER PRIMARY KEY AUTOINCREMENT,
                                       product_id INTEGER NOT NULL,
                                       batch_number TEXT NOT NULL,
                                       quantity INTEGER NOT NULL CHECK (quantity >= 0),
    expiry_date TEXT NOT NULL,
    UNIQUE(product_id, batch_number),
    FOREIGN KEY (product_id)
    REFERENCES products(product_id) ON DELETE RESTRICT
    );

CREATE INDEX IF NOT EXISTS idx_products_user_id
    ON products(user_id);

CREATE INDEX IF NOT EXISTS idx_batches_product_id
    ON batches(product_id);

CREATE INDEX IF NOT EXISTS idx_batches_expiry_date
    ON batches(expiry_date);
