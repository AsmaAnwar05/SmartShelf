package com.smartshelf.dao;

import com.smartshelf.config.DatabaseConnection;
import com.smartshelf.model.Batch;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the batches table.
 */
public class BatchDAO {

    private static final String SELECT_COLUMNS = """
            SELECT batch_id, product_id, batch_number, quantity, expiry_date
            FROM batches
            """;

    public boolean insert(Batch batch) {
        if (batch == null || batch.getExpiryDate() == null) {
            return false;
        }
        String sql = """
                INSERT INTO batches (product_id, batch_number, quantity, expiry_date)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, batch.getProductId());
            ps.setString(2, batch.getBatchNumber());
            ps.setInt(3, batch.getQuantity());
            ps.setString(4, batch.getExpiryDate().toString());

            int generatedId = DaoSupport.executeInsertAndGetId(ps);
            if (generatedId > 0) {
                batch.setBatchId(generatedId);
                return true;
            }
            return false;
        } catch (SQLException e) {
            DaoSupport.logSqlError("BatchDAO.insert", e);
            return false;
        }
    }

    public Batch findById(int batchId) {
        String sql = SELECT_COLUMNS + " WHERE batch_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, batchId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            DaoSupport.logSqlError("BatchDAO.findById", e);
        }
        return null;
    }

    public List<Batch> findByProduct(int productId) {
        String sql = SELECT_COLUMNS + " WHERE product_id = ? ORDER BY expiry_date ASC, batch_id ASC";
        List<Batch> batches = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    batches.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            DaoSupport.logSqlError("BatchDAO.findByProduct", e);
        }
        return batches;
    }

    /**
     * Returns unexpired batches (expiry_date >= today) with positive quantity for the product.
     */
    public List<Batch> findAvailableByProduct(int productId) {
        String sql = SELECT_COLUMNS + """
                WHERE product_id = ? AND quantity > 0 AND expiry_date >= ?
                ORDER BY expiry_date ASC, batch_id ASC
                """;
        List<Batch> batches = new ArrayList<>();
        String todayIso = LocalDate.now().toString();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, productId);
            ps.setString(2, todayIso);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    batches.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            DaoSupport.logSqlError("BatchDAO.findAvailableByProduct", e);
        }
        return batches;
    }

    public boolean update(Batch batch) {
        if (batch == null || batch.getExpiryDate() == null) {
            return false;
        }
        String sql = """
                UPDATE batches
                SET product_id = ?, batch_number = ?, quantity = ?, expiry_date = ?
                WHERE batch_id = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, batch.getProductId());
            ps.setString(2, batch.getBatchNumber());
            ps.setInt(3, batch.getQuantity());
            ps.setString(4, batch.getExpiryDate().toString());
            ps.setInt(5, batch.getBatchId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            DaoSupport.logSqlError("BatchDAO.update", e);
            return false;
        }
    }

    public boolean updateQuantity(int batchId, int quantity) {
        String sql = "UPDATE batches SET quantity = ? WHERE batch_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, quantity);
            ps.setInt(2, batchId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            DaoSupport.logSqlError("BatchDAO.updateQuantity", e);
            return false;
        }
    }

    public boolean delete(int batchId) {
        String sql = "DELETE FROM batches WHERE batch_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, batchId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            DaoSupport.logSqlError("BatchDAO.delete", e);
            return false;
        }
    }

    private Batch mapRow(ResultSet rs) throws SQLException {
        return new Batch(
                rs.getInt("batch_id"),
                rs.getInt("product_id"),
                rs.getString("batch_number"),
                rs.getInt("quantity"),
                DaoSupport.parseLocalDate(rs.getString("expiry_date"))
        );
    }
}
