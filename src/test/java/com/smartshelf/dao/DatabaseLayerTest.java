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
 * Integration tests covering schema initialization, foreign key enforcement,
 * CRUD operations, and negative constraint cases for the retained 3-table design.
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
        DatabaseConnection.setDatabaseUrl("jdbc:sqlite:" + dbFile.toAbsolutePath());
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
                    "SELECT name FROM sqlite_master WHERE type='table' AND name NOT LIKE 'sqlite_%'")) {
                while (rs.next()) {
                    tables.add(rs.getString("name"));
                }
            }
        }

        assertEquals(Set.of("users", "products", "batches"), tables);
    }

    @Test
    void userCrudAndDuplicateUsernameRejected() {
        User user = new User(0, "Test Admin", "admin1", "hash123",
                "Favorite color?", "anshash", LocalDateTime.now().withNano(0));
        assertTrue(userDAO.insert(user));
        assertTrue(user.getUserId() > 0);

        User duplicate = new User(0, "Other", "admin1", "hash456",
                "Pet?", "petHash", null);
        assertFalse(userDAO.insert(duplicate));

        User found = userDAO.findByUsername("admin1");
        assertNotNull(found);
        assertEquals("Test Admin", found.getFullName());

        assertTrue(userDAO.updatePasswordHash(found.getUserId(), "newhash999"));
        assertEquals("newhash999", userDAO.findByUsername("admin1").getPasswordHash());
    }

    @Test
    void productAndBatchCrudRestrictionsAndAvailability() {
        Product prod = new Product(0, "Milk 1L", "Aarong",
                new BigDecimal("75.00"), new BigDecimal("95.00"), 10);
        assertTrue(productDAO.insert(prod));
        assertTrue(prod.getProductId() > 0);

        Batch validBatch = new Batch(0, prod.getProductId(), "B001", 15, LocalDate.now().plusDays(3));
        Batch todayBatch = new Batch(0, prod.getProductId(), "B002", 5, LocalDate.now());
        Batch expiredBatch = new Batch(0, prod.getProductId(), "B003", 10, LocalDate.now().minusDays(1));
        Batch zeroBatch = new Batch(0, prod.getProductId(), "B004", 0, LocalDate.now().plusDays(5));

        assertTrue(batchDAO.insert(validBatch));
        assertTrue(batchDAO.insert(todayBatch));
        assertTrue(batchDAO.insert(expiredBatch));
        assertTrue(batchDAO.insert(zeroBatch));

        // Duplicate batch number for the same product must fail
        assertFalse(batchDAO.insert(new Batch(0, prod.getProductId(), "B001", 5, LocalDate.now().plusDays(10))));

        // Product cannot be deleted while batches exist
        assertFalse(productDAO.delete(prod.getProductId()));

        // findByProduct includes expired batches; findAvailableByProduct includes only expiry_date >= today
        assertEquals(4, batchDAO.findByProduct(prod.getProductId()).size());
        List<Batch> available = batchDAO.findAvailableByProduct(prod.getProductId());
        assertEquals(3, available.size());

        // Negative stock update must fail due to CHECK constraint
        assertFalse(batchDAO.updateQuantity(validBatch.getBatchId(), -1));
        assertTrue(batchDAO.updateQuantity(validBatch.getBatchId(), 12));
        assertEquals(12, batchDAO.findById(validBatch.getBatchId()).getQuantity());

        // Product update & search
        prod.setBrand("Aarong Dairy");
        assertTrue(productDAO.update(prod));
        assertEquals(1, productDAO.search("milk").size());
        assertEquals("Aarong Dairy", productDAO.findById(prod.getProductId()).getBrand());
    }
}
