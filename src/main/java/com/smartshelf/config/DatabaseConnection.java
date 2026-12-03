package com.smartshelf.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Creates SQLite connections and initializes the SmartShelf database.
 */
public class DatabaseConnection {

    private static final String DEFAULT_URL =
            "jdbc:sqlite:database/smartshelf.db";

    private static final Path DEFAULT_SCHEMA_PATH =
            Paths.get("database", "schema.sql");

    private static final Path DEFAULT_SAMPLE_DATA_PATH =
            Paths.get("database", "sample_data.sql");

    private static String url = DEFAULT_URL;
    private static volatile boolean initialized = false;

    // Fallback schema is used if database/schema.sql cannot be found.
    private static final String FALLBACK_SCHEMA_SQL = """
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
                product_name TEXT NOT NULL,
                purchase_price REAL CHECK (purchase_price IS NULL OR purchase_price >= 0),
                original_selling_price REAL CHECK (original_selling_price IS NULL OR original_selling_price >= 0),
                low_stock_threshold INTEGER CHECK (low_stock_threshold IS NULL OR low_stock_threshold >= 0)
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

            CREATE INDEX IF NOT EXISTS idx_batches_product_id
                ON batches(product_id);

            CREATE INDEX IF NOT EXISTS idx_batches_expiry_date
                ON batches(expiry_date);
            """;

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        if (!initialized) {
            initializeDatabase();
        }
        return openRawConnection();
    }

    public static synchronized void initializeDatabase()
            throws SQLException {

        if (initialized) {
            return;
        }

        ensureParentDirectoryExists(url);

        String schemaSql = loadSqlOrFallback(
                DEFAULT_SCHEMA_PATH,
                FALLBACK_SCHEMA_SQL
        );

        try (Connection connection = openRawConnection()) {
            executeSqlScript(connection, schemaSql);

            // Remove the old Brand column from databases created earlier.
            removeOldBrandColumn(connection);

            initialized = true;
        }
    }

    public static synchronized void loadSampleData()
            throws SQLException {

        if (!Files.exists(DEFAULT_SAMPLE_DATA_PATH)) {
            throw new SQLException(
                    "Sample data file not found: "
                            + DEFAULT_SAMPLE_DATA_PATH.toAbsolutePath()
            );
        }

        if (!initialized) {
            initializeDatabase();
        }

        try {
            String sampleSql = Files.readString(
                    DEFAULT_SAMPLE_DATA_PATH,
                    StandardCharsets.UTF_8
            );

            try (Connection connection = openRawConnection()) {
                executeSqlScript(connection, sampleSql);
            }

        } catch (IOException e) {
            throw new SQLException(
                    "Failed to read sample_data.sql",
                    e
            );
        }
    }

    public static synchronized void setDatabaseUrl(String customUrl) {
        if (customUrl == null || customUrl.isBlank()) {
            throw new IllegalArgumentException(
                    "Database URL cannot be blank."
            );
        }

        url = customUrl;
        initialized = false;
    }

    public static synchronized void resetToDefaultUrl() {
        url = DEFAULT_URL;
        initialized = false;
    }

    private static Connection openRawConnection()
            throws SQLException {

        ensureParentDirectoryExists(url);

        Connection connection = DriverManager.getConnection(url);

        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }

        return connection;
    }

    private static void removeOldBrandColumn(Connection connection)
            throws SQLException {

        boolean brandExists = false;

        try (Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(
                     "PRAGMA table_info(products)")) {

            while (rs.next()) {
                if ("brand".equalsIgnoreCase(rs.getString("name"))) {
                    brandExists = true;
                    break;
                }
            }
        }

        if (brandExists) {
            try (Statement statement = connection.createStatement()) {
                statement.execute(
                        "ALTER TABLE products DROP COLUMN brand"
                );
            }
        }
    }

    private static void ensureParentDirectoryExists(String jdbcUrl)
            throws SQLException {

        if (!jdbcUrl.startsWith("jdbc:sqlite:")) {
            return;
        }

        String dbPathPart =
                jdbcUrl.substring("jdbc:sqlite:".length());

        if (dbPathPart.isBlank()
                || ":memory:".equals(dbPathPart)
                || dbPathPart.startsWith("file:")) {
            return;
        }

        Path dbPath = Paths.get(dbPathPart);
        Path parent = dbPath.getParent();

        if (parent != null && !Files.exists(parent)) {
            try {
                Files.createDirectories(parent);
            } catch (IOException e) {
                throw new SQLException(
                        "Failed to create database directory: " + parent,
                        e
                );
            }
        }
    }

    private static String loadSqlOrFallback(
            Path path,
            String fallback
    ) {
        if (Files.exists(path)) {
            try {
                return Files.readString(path, StandardCharsets.UTF_8);
            } catch (IOException ignored) {
                return fallback;
            }
        }

        return fallback;
    }

    private static void executeSqlScript(
            Connection connection,
            String script
    ) throws SQLException {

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
