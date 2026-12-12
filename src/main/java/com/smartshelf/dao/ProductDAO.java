
package com.smartshelf.dao;

import com.smartshelf.config.DatabaseConnection;
import com.smartshelf.model.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    private static final String SELECT_COLUMNS = """
        SELECT product_id, user_id, product_name,
               purchase_price, original_selling_price,
               low_stock_threshold
        FROM products
        """;

    public boolean insert(Product product) {
        if (product == null || product.getUserId() <= 0) {
            return false;
        }

        String sql = """
            INSERT INTO products
            (user_id, product_name, purchase_price,
             original_selling_price, low_stock_threshold)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, product.getUserId());
            ps.setString(2, product.getProductName());
            ps.setBigDecimal(3, product.getPurchasePrice());
            ps.setBigDecimal(4, product.getOriginalSellingPrice());
            ps.setInt(5, product.getLowStockThreshold());

            int id = DaoSupport.executeInsertAndGetId(ps);

            if (id > 0) {
                product.setProductId(id);
                return true;
            }

        } catch (SQLException e) {
            DaoSupport.logSqlError("ProductDAO.insert", e);
        }

        return false;
    }

    public List<Product> findAll(int userId) {
        List<Product> products = new ArrayList<>();

        String sql = SELECT_COLUMNS
                + " WHERE user_id = ? ORDER BY product_name";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(mapRow(rs));
                }
            }

        } catch (SQLException e) {
            DaoSupport.logSqlError("ProductDAO.findAll", e);
        }

        return products;
    }

    public Product findById(int productId, int userId) {
        String sql = SELECT_COLUMNS
                + " WHERE product_id = ? AND user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, productId);
            ps.setInt(2, userId);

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

    public boolean update(Product product) {
        if (product == null || product.getUserId() <= 0) {
            return false;
        }

        String sql = """
            UPDATE products
            SET product_name = ?,
                purchase_price = ?,
                original_selling_price = ?,
                low_stock_threshold = ?
            WHERE product_id = ? AND user_id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, product.getProductName());
            ps.setBigDecimal(2, product.getPurchasePrice());
            ps.setBigDecimal(3, product.getOriginalSellingPrice());
            ps.setInt(4, product.getLowStockThreshold());
            ps.setInt(5, product.getProductId());
            ps.setInt(6, product.getUserId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            DaoSupport.logSqlError("ProductDAO.update", e);
        }

        return false;
    }

    public boolean delete(int productId, int userId) {
        String sql = """
            DELETE FROM products
            WHERE product_id = ? AND user_id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, productId);
            ps.setInt(2, userId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            DaoSupport.logSqlError("ProductDAO.delete", e);
        }

        return false;
    }

    private Product mapRow(ResultSet rs) throws SQLException {
        Product product = new Product(
                rs.getInt("product_id"),
                rs.getInt("low_stock_threshold"),
                rs.getString("product_name"),
                DaoSupport.toBigDecimal(rs, "purchase_price"),
                DaoSupport.toBigDecimal(rs, "original_selling_price")
        );

        product.setUserId(rs.getInt("user_id"));
        return product;
    }
}
