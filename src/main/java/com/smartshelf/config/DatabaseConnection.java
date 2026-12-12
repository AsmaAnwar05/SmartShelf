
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
 * Handles SQLite database connection and fresh database initialization.
 */
public final class DatabaseConnection {

    private static final String DEFAULT_URL =
            "jdbc:sqlite:database/smartshelf.db";

    private static final Path SCHEMA_PATH =
            Paths.get("database", "schema.sql");

    private static final Path SAMPLE_DATA_PATH =
            Paths.get("database", "sample_data.sql");

    private static String databaseUrl = DEFAULT_URL;
    private static boolean initialized = false;

    /*
     * This schema is used only if database/schema.sql is not found.
     * It matches the current SmartShelf project tables.
     */
    private static final String FRESH_SCHEMA = """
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
                    original_selling_price IS NULL
                    OR original_selling_price >= 0
                ),
                low_stock_threshold INTEGER CHECK (
                    low_stock_threshold IS NULL
                    OR low_stock_threshold >= 0
                ),
                FOREIGN KEY (user_id)
                    REFERENCES users(user_id)
                    ON DELETE CASCADE
            );

            CREATE TABLE IF NOT EXISTS batches (
                batch_id INTEGER PRIMARY KEY AUTOINCREMENT,
                product_id INTEGER NOT NULL,
                batch_number TEXT NOT NULL,
                quantity INTEGER NOT NULL CHECK (quantity >= 0),
                expiry_date TEXT NOT NULL,
                UNIQUE (product_id, batch_number),
                FOREIGN KEY (product_id)
                    REFERENCES products(product_id)
                    ON DELETE RESTRICT
            );

            CREATE INDEX IF NOT EXISTS idx_products_user_id
                ON products(user_id);

            CREATE INDEX IF NOT EXISTS idx_batches_product_id
                ON batches(product_id);

            CREATE INDEX IF NOT EXISTS idx_batches_expiry_date
                ON batches(expiry_date);
            """;

    private DatabaseConnection() {
        // Prevent object creation.
    }

    /**
     * Returns a database connection.
     */
    public static Connection getConnection() throws SQLException {
        if (!initialized) {
            initializeDatabase();
        }

        return openConnection();
    }

    /**
     * Creates the database and required tables if they do not exist.
     *
     * Existing database data is not deleted here.
     * To start with an empty database, delete smartshelf.db once.
     */
    public static synchronized void initializeDatabase()
            throws SQLException {

        if (initialized) {
            return;
        }

        createDatabaseDirectory();

        String schema = readSchema();

        try (Connection connection = openConnection()) {
            executeSqlScript(connection, schema);
        }

        initialized = true;
    }

    /**
     * Loads sample data from database/sample_data.sql.
     * This method is optional and is not called automatically.
     */
    public static synchronized void loadSampleData()
            throws SQLException {

        if (!initialized) {
            initializeDatabase();
        }

        if (!Files.exists(SAMPLE_DATA_PATH)) {
            throw new SQLException(
                    "sample_data.sql was not found: "
                            + SAMPLE_DATA_PATH.toAbsolutePath()
            );
        }

        try {
            String sampleSql = Files.readString(
                    SAMPLE_DATA_PATH,
                    StandardCharsets.UTF_8
            );

            try (Connection connection = openConnection()) {
                executeSqlScript(connection, sampleSql);
            }

        } catch (IOException e) {
            throw new SQLException(
                    "Could not read sample_data.sql.",
                    e
            );
        }
    }

    /**
     * Changes the database URL.
     */
    public static synchronized void setDatabaseUrl(String newUrl) {
        if (newUrl == null || newUrl.isBlank()) {
            throw new IllegalArgumentException(
                    "Database URL cannot be empty."
            );
        }

        databaseUrl = newUrl;
        initialized = false;
    }

    /**
     * Restores the default database URL.
     */
    public static synchronized void resetToDefaultUrl() {
        databaseUrl = DEFAULT_URL;
        initialized = false;
    }

    /**
     * Opens a raw SQLite connection and enables foreign keys.
     */
    private static Connection openConnection()
            throws SQLException {

        createDatabaseDirectory();

        Connection connection =
                DriverManager.getConnection(databaseUrl);

        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }

        return connection;
    }

    /**
     * Creates the database folder if it does not exist.
     */
    private static void createDatabaseDirectory()
            throws SQLException {

        if (!databaseUrl.startsWith("jdbc:sqlite:")) {
            return;
        }

        String filePath = databaseUrl.substring(
                "jdbc:sqlite:".length()
        );

        if (filePath.isBlank()
                || filePath.equals(":memory:")
                || filePath.startsWith("file:")) {
            return;
        }

        Path dbPath = Paths.get(filePath);
        Path parent = dbPath.getParent();

        if (parent != null) {
            try {
                Files.createDirectories(parent);
            } catch (IOException e) {
                throw new SQLException(
                        "Could not create database folder.",
                        e
                );
            }
        }
    }

    /**
     * Reads database/schema.sql.
     * Uses the built-in schema if the file is unavailable.
     */
    private static String readSchema() throws SQLException {

        if (!Files.exists(SCHEMA_PATH)) {
            return FRESH_SCHEMA;
        }

        try {
            return Files.readString(
                    SCHEMA_PATH,
                    StandardCharsets.UTF_8
            );
        } catch (IOException e) {
            throw new SQLException(
                    "Could not read database/schema.sql.",
                    e
            );
        }
    }

    /**
     * Executes SQL statements from a script.
     */
    private static void executeSqlScript(
            Connection connection,
            String script
    ) throws SQLException {

        StringBuilder cleanedScript = new StringBuilder();

        for (String line : script.split("\\R")) {
            String trimmedLine = line.trim();

            if (!trimmedLine.startsWith("--")) {
                cleanedScript.append(line).append('\n');
            }
        }

        String[] statements =
                cleanedScript.toString().split(";");

        try (Statement statement = connection.createStatement()) {
            for (String sql : statements) {
                String trimmedSql = sql.trim();

                if (!trimmedSql.isEmpty()) {
                    statement.execute(trimmedSql);
                }
            }
        }
    }
}
