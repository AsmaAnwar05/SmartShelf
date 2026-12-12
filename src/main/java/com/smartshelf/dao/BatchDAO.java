
package com.smartshelf.dao;

import com.smartshelf.config.DatabaseConnection;
import com.smartshelf.model.Batch;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BatchDAO {

    private static final String SELECT_COLUMNS = """
        SELECT b.batch_id, b.product_id, b.batch_number,
               b.quantity, b.expiry_date
        FROM batches b
        JOIN products p ON b.product_id = p.product_id
        """;

    public boolean insert(Batch batch, int userId) {
        String sql = """
            INSERT INTO batches
            (product_id, batch_number, quantity, expiry_date)
            SELECT ?, ?, ?, ?
            WHERE EXISTS (
                SELECT 1 FROM products
                WHERE product_id = ? AND user_id = ?
            )
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, batch.getProductId());
            ps.setString(2, batch.getBatchNumber());
            ps.setInt(3, batch.getQuantity());
            ps.setString(4, batch.getExpiryDate().toString());
            ps.setInt(5, batch.getProductId());
            ps.setInt(6, userId);

            int id = DaoSupport.executeInsertAndGetId(ps);
            if (id > 0) {
                batch.setBatchId(id);
                return true;
            }

        } catch (SQLException e) {
            DaoSupport.logSqlError("BatchDAO.insert", e);
        }
        return false;
    }

    public Batch findById(int batchId, int userId) {
        String sql = SELECT_COLUMNS + """
            WHERE b.batch_id = ? AND p.user_id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, batchId);
            ps.setInt(2, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }

        } catch (SQLException e) {
            DaoSupport.logSqlError("BatchDAO.findById", e);
        }
        return null;
    }

    public List<Batch> findByProduct(int productId, int userId) {
        List<Batch> result = new ArrayList<>();

        String sql = SELECT_COLUMNS + """
            WHERE b.product_id = ? AND p.user_id = ?
            ORDER BY b.expiry_date, b.batch_id
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, productId);
            ps.setInt(2, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapRow(rs));
            }

        } catch (SQLException e) {
            DaoSupport.logSqlError("BatchDAO.findByProduct", e);
        }
        return result;
    }

    public List<Batch> findAvailableByProduct(int productId, int userId) {
        List<Batch> result = new ArrayList<>();

        String sql = SELECT_COLUMNS + """
            WHERE b.product_id = ?
            AND p.user_id = ?
            AND b.expiry_date >= ?
            ORDER BY b.expiry_date, b.batch_id
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, productId);
            ps.setInt(2, userId);
            ps.setString(3, LocalDate.now().toString());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapRow(rs));
            }

        } catch (SQLException e) {
            DaoSupport.logSqlError("BatchDAO.findAvailableByProduct", e);
        }
        return result;
    }

    public boolean update(Batch batch, int userId) {
        String sql = """
            UPDATE batches
            SET batch_number = ?, quantity = ?, expiry_date = ?
            WHERE batch_id = ?
            AND EXISTS (
                SELECT 1 FROM products
                WHERE products.product_id = batches.product_id
                AND products.user_id = ?
            )
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, batch.getBatchNumber());
            ps.setInt(2, batch.getQuantity());
            ps.setString(3, batch.getExpiryDate().toString());
            ps.setInt(4, batch.getBatchId());
            ps.setInt(5, userId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            DaoSupport.logSqlError("BatchDAO.update", e);
        }
        return false;
    }

    public boolean updateQuantity(int batchId, int quantity, int userId) {
        String sql = """
            UPDATE batches
            SET quantity = ?
            WHERE batch_id = ?
            AND EXISTS (
                SELECT 1 FROM products
                WHERE products.product_id = batches.product_id
                AND products.user_id = ?
            )
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, quantity);
            ps.setInt(2, batchId);
            ps.setInt(3, userId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            DaoSupport.logSqlError("BatchDAO.updateQuantity", e);
        }
        return false;
    }

    public boolean delete(int batchId, int userId) {
        String sql = """
            DELETE FROM batches
            WHERE batch_id = ?
            AND quantity = 0
            AND EXISTS (
                SELECT 1 FROM products
                WHERE products.product_id = batches.product_id
                AND products.user_id = ?
            )
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, batchId);
            ps.setInt(2, userId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            DaoSupport.logSqlError("BatchDAO.delete", e);
        }
        return false;
    }

    private Batch mapRow(ResultSet rs) throws SQLException {
        return new Batch(
                rs.getInt("batch_id"),
                rs.getInt("product_id"),
                rs.getInt("quantity"),
                rs.getString("batch_number"),
                DaoSupport.parseLocalDate(rs.getString("expiry_date"))
        );
    }
}
