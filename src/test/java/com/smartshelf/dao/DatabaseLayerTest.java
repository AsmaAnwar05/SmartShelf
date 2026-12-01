
package com.smartshelf.dao;

import com.smartshelf.config.DatabaseConnection;
import com.smartshelf.model.Batch;
import com.smartshelf.model.Product;
import com.smartshelf.model.User;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for database schema initialization,
 * foreign key enforcement, CRUD operations and constraints.
 */
class DatabaseLayerTest {

    @TempDir
    Path tempDir;

    private UserDAO userDAO;
    private ProductDAO productDAO;
    private BatchDAO batchDAO;

    @BeforeEach
    void setUp() throws Exception {
        Path dbFile = tempDir.resolve("test_smartshelf.db");

        DatabaseConnection.setDatabaseUrl(
                "jdbc:sqlite:" + dbFile.toAbsolutePath()
        );

        DatabaseConnection.initializeDatabase();

        userDAO = new UserDAO();
        productDAO = new ProductDAO();
        batchDAO = new BatchDAO();
    }

    @AfterEach
    void tearDown() {
        DatabaseConnection.resetToDefaultUrl();
    }

    @Test
    void onlyRetainedTablesExistAndForeignKeysAreEnabled() throws Exception {

        Set<String> tables = new HashSet<>();

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            try (ResultSet fkRs = stmt.executeQuery("PRAGMA foreign_keys")) {
                assertTrue(fkRs.next());
                assertEquals(1, fkRs.getInt(1));
            }

            try (ResultSet rs = stmt.executeQuery(
                    "SELECT name FROM sqlite_master " +
                            "WHERE type='table' AND name NOT LIKE 'sqlite_%'")) {

                while (rs.next()) {
                    tables.add(rs.getString("name"));
                }
            }
        }

        assertEquals(Set.of("users", "products", "batches"), tables);
    }

    @Test
    void userCrudAndDuplicateUsernameRejected() {

        User user = new User(
                0,
                "Test Admin",
                "admin1",
                "hash123",
                "Favorite color?",
                "anshash",
                LocalDateTime.now().withNano(0)
        );

        assertTrue(userDAO.insert(user));
        assertTrue(user.getUserId() > 0);

        User duplicate = new User(
                0,
                "Other",
                "admin1",
                "hash456",
                "Pet?",
                "petHash",
                null
        );

        assertFalse(userDAO.insert(duplicate));

        User found = userDAO.findByUsername("admin1");

        assertNotNull(found);
        assertEquals("Test Admin", found.getFullName());

        assertTrue(
                userDAO.updatePasswordHash(found.getUserId(), "newhash999")
        );

        assertEquals(
                "newhash999",
                userDAO.findByUsername("admin1").getPasswordHash()
        );
    }

    @Test
    void productAndBatchCrudRestrictionsAndAvailability() {

        // Product insertion
        Product prod = new Product(
                0,
                10,
                "Milk 1L",
                new BigDecimal("75.00"),
                new BigDecimal("95.00")
        );

        assertTrue(productDAO.insert(prod));
        assertTrue(prod.getProductId() > 0);

        // Batch insertion
        Batch validBatch = new Batch(
                0, prod.getProductId(), 15,
                "B001", LocalDate.now().plusDays(3)
        );

        Batch todayBatch = new Batch(
                0, prod.getProductId(), 5,
                "B002", LocalDate.now()
        );

        Batch expiredBatch = new Batch(
                0, prod.getProductId(), 10,
                "B003", LocalDate.now().minusDays(1)
        );

        Batch zeroBatch = new Batch(
                0, prod.getProductId(), 0,
                "B004", LocalDate.now().plusDays(5)
        );

        assertTrue(batchDAO.insert(validBatch));
        assertTrue(batchDAO.insert(todayBatch));
        assertTrue(batchDAO.insert(expiredBatch));
        assertTrue(batchDAO.insert(zeroBatch));

        // Duplicate batch number should be rejected
        Batch duplicateBatch = new Batch(
                0,
                prod.getProductId(),
                5,
                "B001",
                LocalDate.now().plusDays(10)
        );

        assertFalse(batchDAO.insert(duplicateBatch));

        // Product cannot be deleted while batches exist
        assertFalse(productDAO.delete(prod.getProductId()));

        // Check batch retrieval
        assertEquals(
                4,
                batchDAO.findByProduct(prod.getProductId()).size()
        );

        // Only non-expired batches should be available
        List<Batch> available =
                batchDAO.findAvailableByProduct(prod.getProductId());

        assertEquals(3, available.size());

        // Negative stock update should fail
        assertFalse(
                batchDAO.updateQuantity(validBatch.getBatchId(), -1)
        );

        // Valid stock update
        assertTrue(
                batchDAO.updateQuantity(validBatch.getBatchId(), 12)
        );

        assertEquals(
                12,
                batchDAO.findById(validBatch.getBatchId()).getQuantity()
        );

        // Product update and search
        prod.setProductName("Fresh Milk 1L");

        assertTrue(productDAO.update(prod));

        assertEquals(1, productDAO.search("fresh").size());

        assertEquals(
                "Fresh Milk 1L",
                productDAO.findById(prod.getProductId()).getProductName()
        );
    }
}
