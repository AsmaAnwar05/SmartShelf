package com.smartshelf.dao;

import com.smartshelf.config.DatabaseConnection;
import com.smartshelf.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;

/**
 * Data Access Object for the users table.
 */
public class UserDAO {

    public boolean insert(User user) {
        if (user == null) {
            return false;
        }
        String sql = """
                INSERT INTO users (full_name, username, password_hash, recovery_question, recovery_answer_hash, created_at)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        LocalDateTime createdAt = user.getCreatedAt() != null
                ? user.getCreatedAt()
                : LocalDateTime.now().withNano(0);

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getFullName());
            ps.setString(2, user.getUsername());
            ps.setString(3, user.getPasswordHash());
            ps.setString(4, user.getRecoveryQuestion());
            ps.setString(5, user.getRecoveryAnswerHash());
            ps.setString(6, createdAt.toString());

            int generatedId = DaoSupport.executeInsertAndGetId(ps);
            if (generatedId > 0) {
                user.setUserId(generatedId);
                user.setCreatedAt(createdAt);
                return true;
            }
            return false;
        } catch (SQLException e) {
            DaoSupport.logSqlError("UserDAO.insert", e);
            return false;
        }
    }

    public User findByUsername(String username) {
        if (username == null || username.isBlank()) {
            return null;
        }
        String sql = """
                SELECT user_id, full_name, username, password_hash, recovery_question, recovery_answer_hash, created_at
                FROM users
                WHERE username = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            DaoSupport.logSqlError("UserDAO.findByUsername", e);
        }
        return null;
    }

    public boolean updatePasswordHash(int userId, String passwordHash) {
        if (passwordHash == null || passwordHash.isBlank()) {
            return false;
        }
        String sql = "UPDATE users SET password_hash = ? WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, passwordHash);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            DaoSupport.logSqlError("UserDAO.updatePasswordHash", e);
            return false;
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("user_id"),
                rs.getString("full_name"),
                rs.getString("username"),
                rs.getString("password_hash"),
                rs.getString("recovery_question"),
                rs.getString("recovery_answer_hash"),
                DaoSupport.parseLocalDateTime(rs.getString("created_at"))
        );
    }
}
