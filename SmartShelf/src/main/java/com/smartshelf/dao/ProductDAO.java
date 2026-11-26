package com.smartshelf.dao;

import com.smartshelf.config.DatabaseConnection;
import com.smartshelf.model.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the products table.
 */
public class ProductDAO {

    private static final String SELECT_COLUMNS = """
            SELECT product_id, category_id, product_name, brand,
                   purchase_price, original_selling_price, low_stock_threshold
            FROM products
            """;

    public boolean insert(Product product) {
        if (product == null) {
            return false;
        }
        String sql = """
                INSERT INTO products (category_id, product_name, brand, purchase_price, original_selling_price, low_stock_threshold)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, product.getCategoryId());
            ps.setString(2, product.getProductName());
            ps.setString(3, product.getBrand());
            ps.setBigDecimal(4, product.getPurchasePrice());
            ps.setBigDecimal(5, product.getOriginalSellingPrice());
            ps.setInt(6, product.getLowStockThreshold());

            int generatedId = DaoSupport.executeInsertAndGetId(ps);
            if (generatedId > 0) {
                product.setProductId(generatedId);
                return true;
            }
            return false;
        } catch (SQLException e) {
            DaoSupport.logSqlError("ProductDAO.insert", e);
            return false;
        }
    }

    public List<Product> findAll() {
        String sql = SELECT_COLUMNS + " ORDER BY product_name ASC, product_id ASC";
        List<Product> products = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(mapRow(rs));
            }
        } catch (SQLException e) {
            DaoSupport.logSqlError("ProductDAO.findAll", e);
        }
        return products;
    }

    public Product findById(int productId) {
        String sql = SELECT_COLUMNS + " WHERE product_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            DaoSupport.logSqlError("ProductDAO.findById", e);
        }
        return null;
    }

    public List<Product> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return findAll();
        }
        String sql = SELECT_COLUMNS + """
                WHERE LOWER(product_name) LIKE ? OR LOWER(COALESCE(brand, '')) LIKE ?
                ORDER BY product_name ASC, product_id ASC
                """;
        String pattern = "%" + keyword.trim().toLowerCase() + "%";
        List<Product> products = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            DaoSupport.logSqlError("ProductDAO.search", e);
        }
        return products;
    }

    public List<Product> findByCategory(int categoryId) {
        String sql = SELECT_COLUMNS + " WHERE category_id = ? ORDER BY product_name ASC, product_id ASC";
        List<Product> products = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            DaoSupport.logSqlError("ProductDAO.findByCategory", e);
        }
        return products;
    }

    public boolean update(Product product) {
        if (product == null) {
            return false;
        }
        String sql = """
                UPDATE products
                SET category_id = ?, product_name = ?, brand = ?,
                    purchase_price = ?, original_selling_price = ?, low_stock_threshold = ?
                WHERE product_id = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, product.getCategoryId());
            ps.setString(2, product.getProductName());
            ps.setString(3, product.getBrand());
            ps.setBigDecimal(4, product.getPurchasePrice());
            ps.setBigDecimal(5, product.getOriginalSellingPrice());
            ps.setInt(6, product.getLowStockThreshold());
            ps.setInt(7, product.getProductId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            DaoSupport.logSqlError("ProductDAO.update", e);
            return false;
        }
    }

    public boolean delete(int productId) {
        String sql = "DELETE FROM products WHERE product_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, productId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            DaoSupport.logSqlError("ProductDAO.delete", e);
            return false;
        }
    }

    private Product mapRow(ResultSet rs) throws SQLException {
        return new Product(
                rs.getInt("product_id"),
                rs.getInt("category_id"),
                rs.getString("product_name"),
                rs.getString("brand"),
                DaoSupport.toBigDecimal(rs, "purchase_price"),
                DaoSupport.toBigDecimal(rs, "original_selling_price"),
                rs.getInt("low_stock_threshold")
        );
    }
}
