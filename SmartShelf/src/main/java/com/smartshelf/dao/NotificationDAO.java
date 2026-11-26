package com.smartshelf.dao;

import com.smartshelf.config.DatabaseConnection;
import com.smartshelf.model.Notification;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the notifications table.
 */
public class NotificationDAO {

    public boolean insert(Notification notification) {
        if (notification == null) {
            return false;
        }
        String sql = "INSERT INTO notifications (message, created_at) VALUES (?, ?)";
        LocalDateTime createdAt = notification.getCreatedAt() != null
                ? notification.getCreatedAt()
                : LocalDateTime.now().withNano(0);

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, notification.getMessage());
            ps.setString(2, createdAt.toString());

            int generatedId = DaoSupport.executeInsertAndGetId(ps);
            if (generatedId > 0) {
                notification.setNotificationId(generatedId);
                notification.setCreatedAt(createdAt);
                return true;
            }
            return false;
        } catch (SQLException e) {
            DaoSupport.logSqlError("NotificationDAO.insert", e);
            return false;
        }
    }

    public List<Notification> findAll() {
        String sql = """
                SELECT notification_id, message, created_at
                FROM notifications
                ORDER BY created_at DESC, notification_id DESC
                """;
        List<Notification> notifications = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                notifications.add(mapRow(rs));
            }
        } catch (SQLException e) {
            DaoSupport.logSqlError("NotificationDAO.findAll", e);
        }
        return notifications;
    }

    private Notification mapRow(ResultSet rs) throws SQLException {
        return new Notification(
                rs.getInt("notification_id"),
                rs.getString("message"),
                DaoSupport.parseLocalDateTime(rs.getString("created_at"))
        );
    }
}
