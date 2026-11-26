package com.smartshelf.dao;

import com.smartshelf.config.DatabaseConnection;
import com.smartshelf.model.DiscountRule;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the discount_rules table.
 */
public class DiscountRuleDAO {

    public boolean insert(DiscountRule rule) {
        if (rule == null) {
            return false;
        }
        String sql = """
                INSERT INTO discount_rules (product_id, remaining_days_threshold, discount_percent)
                VALUES (?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, rule.getProductId());
            ps.setInt(2, rule.getRemainingDaysThreshold());
            ps.setDouble(3, rule.getDiscountPercent());

            int generatedId = DaoSupport.executeInsertAndGetId(ps);
            if (generatedId > 0) {
                rule.setRuleId(generatedId);
                return true;
            }
            return false;
        } catch (SQLException e) {
            DaoSupport.logSqlError("DiscountRuleDAO.insert", e);
            return false;
        }
    }

    public List<DiscountRule> findByProduct(int productId) {
        String sql = """
                SELECT rule_id, product_id, remaining_days_threshold, discount_percent
                FROM discount_rules
                WHERE product_id = ?
                ORDER BY remaining_days_threshold ASC, rule_id ASC
                """;
        List<DiscountRule> rules = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rules.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            DaoSupport.logSqlError("DiscountRuleDAO.findByProduct", e);
        }
        return rules;
    }

    public boolean update(DiscountRule rule) {
        if (rule == null) {
            return false;
        }
        String sql = """
                UPDATE discount_rules
                SET product_id = ?, remaining_days_threshold = ?, discount_percent = ?
                WHERE rule_id = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, rule.getProductId());
            ps.setInt(2, rule.getRemainingDaysThreshold());
            ps.setDouble(3, rule.getDiscountPercent());
            ps.setInt(4, rule.getRuleId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            DaoSupport.logSqlError("DiscountRuleDAO.update", e);
            return false;
        }
    }

    public boolean delete(int ruleId) {
        String sql = "DELETE FROM discount_rules WHERE rule_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, ruleId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            DaoSupport.logSqlError("DiscountRuleDAO.delete", e);
            return false;
        }
    }

    private DiscountRule mapRow(ResultSet rs) throws SQLException {
        return new DiscountRule(
                rs.getInt("rule_id"),
                rs.getInt("product_id"),
                rs.getInt("remaining_days_threshold"),
                rs.getDouble("discount_percent")
        );
    }
}
