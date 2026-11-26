package com.smartshelf.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages SQLite JDBC connections and schema initialization for SmartShelf.
 * Ensures PRAGMA foreign_keys = ON on every connection and creates the database
 * file and schema automatically on first use.
 */
public class DatabaseConnection {

    private static final String DEFAULT_URL = "jdbc:sqlite:database/smartshelf.db";
    private static final Path DEFAULT_SCHEMA_PATH = Paths.get("database", "schema.sql");
    private static final Path DEFAULT_SAMPLE_DATA_PATH = Paths.get("database", "sample_data.sql");

    private static String url = DEFAULT_URL;
    private static volatile boolean initialized = false;

    private static final String FALLBACK_SCHEMA_SQL = """
            PRAGMA foreign_keys = ON;

            CREATE TABLE IF NOT EXISTS users (
                user_id INTEGER PRIMARY KEY AUTOINCREMENT,
                full_name TEXT NOT NULL,
                username TEXT UNIQUE NOT NULL,
                password_hash TEXT NOT NULL,
                recovery_question TEXT,
                recovery_answer_hash TEXT,
                created_at TEXT
            );

            CREATE TABLE IF NOT EXISTS categories (
                category_id INTEGER PRIMARY KEY AUTOINCREMENT,
                category_name TEXT UNIQUE NOT NULL
            );

            CREATE TABLE IF NOT EXISTS products (
                product_id INTEGER PRIMARY KEY AUTOINCREMENT,
                category_id INTEGER NOT NULL,
                product_name TEXT NOT NULL,
                brand TEXT,
                purchase_price REAL NOT NULL DEFAULT 0 CHECK (purchase_price >= 0),
                original_selling_price REAL NOT NULL DEFAULT 0 CHECK (original_selling_price >= 0),
                low_stock_threshold INTEGER NOT NULL DEFAULT 0 CHECK (low_stock_threshold >= 0),
                FOREIGN KEY (category_id) REFERENCES categories(category_id) ON DELETE RESTRICT
            );

            CREATE TABLE IF NOT EXISTS batches (
                batch_id INTEGER PRIMARY KEY AUTOINCREMENT,
                product_id INTEGER NOT NULL,
                batch_number TEXT NOT NULL,
                quantity INTEGER NOT NULL CHECK (quantity >= 0),
                expiry_date TEXT NOT NULL,
                UNIQUE (product_id, batch_number),
                FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE RESTRICT
            );

            CREATE TABLE IF NOT EXISTS discount_rules (
                rule_id INTEGER PRIMARY KEY AUTOINCREMENT,
                product_id INTEGER NOT NULL,
                remaining_days_threshold INTEGER NOT NULL CHECK (remaining_days_threshold >= 0),
                discount_percent REAL NOT NULL CHECK (discount_percent >= 0 AND discount_percent <= 100),
                FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE
            );

            CREATE TABLE IF NOT EXISTS notifications (
                notification_id INTEGER PRIMARY KEY AUTOINCREMENT,
                message TEXT NOT NULL,
                created_at TEXT NOT NULL
            );

            CREATE INDEX IF NOT EXISTS idx_products_category_id ON products(category_id);
            CREATE INDEX IF NOT EXISTS idx_batches_product_id ON batches(product_id);
            CREATE INDEX IF NOT EXISTS idx_batches_expiry_date ON batches(expiry_date);
            CREATE INDEX IF NOT EXISTS idx_discount_rules_product_id ON discount_rules(product_id);
            """;

    private DatabaseConnection() {
    }

    /**
     * Returns an open SQLite connection with foreign key enforcement enabled.
     * Automatically initializes the database schema on first invocation.
     */
    public static Connection getConnection() throws SQLException {
        if (!initialized) {
            initializeDatabase();
        }
        return openRawConnection();
    }

    /**
     * Creates the database file (and parent directory) and executes schema.sql
     * if tables do not already exist.
     */
    public static synchronized void initializeDatabase() throws SQLException {
        if (initialized) {
            return;
        }
        ensureParentDirectoryExists(url);
        String schemaSql = loadSqlOrFallback(DEFAULT_SCHEMA_PATH, FALLBACK_SCHEMA_SQL);
        try (Connection connection = openRawConnection()) {
            executeSqlScript(connection, schemaSql);
            initialized = true;
        }
    }

    /**
     * Loads sample_data.sql into the active database for testing/demo purposes.
     */
    public static synchronized void loadSampleData() throws SQLException {
        if (!Files.exists(DEFAULT_SAMPLE_DATA_PATH)) {
            throw new SQLException("Sample data file not found: " + DEFAULT_SAMPLE_DATA_PATH.toAbsolutePath());
        }
        if (!initialized) {
            initializeDatabase();
        }
        try {
            String sampleSql = Files.readString(DEFAULT_SAMPLE_DATA_PATH, StandardCharsets.UTF_8);
            try (Connection connection = openRawConnection()) {
                executeSqlScript(connection, sampleSql);
            }
        } catch (IOException e) {
            throw new SQLException("Failed to read sample_data.sql", e);
        }
    }

    /**
     * Overrides the JDBC URL (primarily for isolated unit/integration tests)
     * and resets initialization state so the new database is initialized on next use.
     */
    public static synchronized void setDatabaseUrl(String customUrl) {
        if (customUrl == null || customUrl.isBlank()) {
            throw new IllegalArgumentException("Database URL cannot be blank.");
        }
        url = customUrl;
        initialized = false;
    }

    /**
     * Restores the default JDBC URL (jdbc:sqlite:database/smartshelf.db).
     */
    public static synchronized void resetToDefaultUrl() {
        url = DEFAULT_URL;
        initialized = false;
    }

    private static Connection openRawConnection() throws SQLException {
        ensureParentDirectoryExists(url);
        Connection connection = DriverManager.getConnection(url);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }
        return connection;
    }

    private static void ensureParentDirectoryExists(String jdbcUrl) throws SQLException {
        if (!jdbcUrl.startsWith("jdbc:sqlite:")) {
            return;
        }
        String dbPathPart = jdbcUrl.substring("jdbc:sqlite:".length());
        if (dbPathPart.isBlank() || ":memory:".equals(dbPathPart) || dbPathPart.startsWith("file:")) {
            return;
        }
        Path dbPath = Paths.get(dbPathPart);
        Path parent = dbPath.getParent();
        if (parent != null && !Files.exists(parent)) {
            try {
                Files.createDirectories(parent);
            } catch (IOException e) {
                throw new SQLException("Failed to create database directory: " + parent, e);
            }
        }
    }

    private static String loadSqlOrFallback(Path path, String fallback) {
        if (Files.exists(path)) {
            try {
                return Files.readString(path, StandardCharsets.UTF_8);
            } catch (IOException ignored) {
                return fallback;
            }
        }
        return fallback;
    }

    private static void executeSqlScript(Connection connection, String script) throws SQLException {
        StringBuilder cleaned = new StringBuilder();
        for (String line : script.split("\\R")) {
            String trimmed = line.trim();
            if (!trimmed.startsWith("--")) {
                cleaned.append(line).append('\n');
            }
        }

        String[] statements = cleaned.toString().split(";");
        try (Statement statement = connection.createStatement()) {
            for (String rawSql : statements) {
                String sql = rawSql.trim();
                if (!sql.isEmpty()) {
                    statement.execute(sql);
                }
            }
        }
    }
}
