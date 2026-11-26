package com.smartshelf.dao;

import com.smartshelf.config.DatabaseConnection;
import com.smartshelf.model.Category;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the categories table.
 */
public class CategoryDAO {

    public boolean insert(Category category) {
        if (category == null) {
            return false;
        }
        String sql = "INSERT INTO categories (category_name) VALUES (?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, category.getCategoryName());
            int generatedId = DaoSupport.executeInsertAndGetId(ps);
            if (generatedId > 0) {
                category.setCategoryId(generatedId);
                return true;
            }
            return false;
        } catch (SQLException e) {
            DaoSupport.logSqlError("CategoryDAO.insert", e);
            return false;
        }
    }

    public List<Category> findAll() {
        String sql = "SELECT category_id, category_name FROM categories ORDER BY category_name ASC";
        List<Category> categories = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                categories.add(mapRow(rs));
            }
        } catch (SQLException e) {
            DaoSupport.logSqlError("CategoryDAO.findAll", e);
        }
        return categories;
    }

    public Category findById(int categoryId) {
        String sql = "SELECT category_id, category_name FROM categories WHERE category_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            DaoSupport.logSqlError("CategoryDAO.findById", e);
        }
        return null;
    }

    public boolean update(Category category) {
        if (category == null) {
            return false;
        }
        String sql = "UPDATE categories SET category_name = ? WHERE category_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, category.getCategoryName());
            ps.setInt(2, category.getCategoryId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            DaoSupport.logSqlError("CategoryDAO.update", e);
            return false;
        }
    }

    public boolean delete(int categoryId) {
        String sql = "DELETE FROM categories WHERE category_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, categoryId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            DaoSupport.logSqlError("CategoryDAO.delete", e);
            return false;
        }
    }

    private Category mapRow(ResultSet rs) throws SQLException {
        return new Category(
                rs.getInt("category_id"),
                rs.getString("category_name")
        );
    }
}
