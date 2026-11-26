package com.smartshelf.dao;

import com.smartshelf.config.DatabaseConnection;
import com.smartshelf.model.Batch;
import com.smartshelf.model.Category;
import com.smartshelf.model.DiscountRule;
import com.smartshelf.model.Notification;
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
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests covering schema initialization, foreign key enforcement,
 * CRUD operations, and negative constraint cases for Member 1 DAOs.
 */
class DatabaseLayerTest {

    @TempDir
    Path tempDir;

    private UserDAO userDAO;
    private CategoryDAO categoryDAO;
    private ProductDAO productDAO;
    private BatchDAO batchDAO;
    private DiscountRuleDAO discountRuleDAO;
    private NotificationDAO notificationDAO;

    @BeforeEach
    void setUp() throws Exception {
        Path dbFile = tempDir.resolve("test_smartshelf.db");
        DatabaseConnection.setDatabaseUrl("jdbc:sqlite:" + dbFile.toAbsolutePath());
        DatabaseConnection.initializeDatabase();

        userDAO = new UserDAO();
        categoryDAO = new CategoryDAO();
        productDAO = new ProductDAO();
        batchDAO = new BatchDAO();
        discountRuleDAO = new DiscountRuleDAO();
        notificationDAO = new NotificationDAO();
    }

    @AfterEach
    void tearDown() {
        DatabaseConnection.resetToDefaultUrl();
    }

    @Test
    void foreignKeysAreEnabledOnEveryConnection() throws Exception {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("PRAGMA foreign_keys")) {
            assertTrue(rs.next());
            assertEquals(1, rs.getInt(1));
        }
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
    void categoryProductBatchRestrictionsAndAvailability() {
        Category cat = new Category(0, "Dairy");
        assertTrue(categoryDAO.insert(cat));
        assertFalse(categoryDAO.insert(new Category(0, "Dairy"))); // duplicate

        Product prod = new Product(0, cat.getCategoryId(), "Milk 1L", "Aarong",
                new BigDecimal("75.00"), new BigDecimal("95.00"), 10);
        assertTrue(productDAO.insert(prod));
        assertFalse(categoryDAO.delete(cat.getCategoryId())); // blocked by FK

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

        // Available batches exclude expired and zero-quantity batches
        List<Batch> available = batchDAO.findAvailableByProduct(prod.getProductId());
        assertEquals(2, available.size());

        // Negative stock update must fail due to CHECK constraint
        assertFalse(batchDAO.updateQuantity(validBatch.getBatchId(), -1));
        assertTrue(batchDAO.updateQuantity(validBatch.getBatchId(), 12));
        assertEquals(12, batchDAO.findById(validBatch.getBatchId()).getQuantity());

        // Search and category lookup
        assertEquals(1, productDAO.search("milk").size());
        assertEquals(1, productDAO.findByCategory(cat.getCategoryId()).size());
    }

    @Test
    void discountRulesAndNotificationsCrud() {
        Category cat = new Category(0, "Bakery");
        assertTrue(categoryDAO.insert(cat));
        Product prod = new Product(0, cat.getCategoryId(), "Bread", "Bakers",
                new BigDecimal("40.00"), new BigDecimal("60.00"), 5);
        assertTrue(productDAO.insert(prod));

        DiscountRule r1 = new DiscountRule(0, prod.getProductId(), 5, 15.0);
        DiscountRule r2 = new DiscountRule(0, prod.getProductId(), 2, 30.0);
        assertTrue(discountRuleDAO.insert(r1));
        assertTrue(discountRuleDAO.insert(r2));
        assertFalse(discountRuleDAO.insert(new DiscountRule(0, prod.getProductId(), 2, 120.0))); // > 100%

        List<DiscountRule> rules = discountRuleDAO.findByProduct(prod.getProductId());
        assertEquals(2, rules.size());
        assertEquals(2, rules.get(0).getRemainingDaysThreshold());

        r1.setDiscountPercent(20.0);
        assertTrue(discountRuleDAO.update(r1));
        assertTrue(discountRuleDAO.delete(r2.getRuleId()));
        assertEquals(1, discountRuleDAO.findByProduct(prod.getProductId()).size());

        Notification n = new Notification(0, "[EXPIRING SOON] Bread - Batch B01 expires in 2 days.",
                LocalDateTime.now().withNano(0));
        assertTrue(notificationDAO.insert(n));
        assertEquals(1, notificationDAO.findAll().size());
    }
}
