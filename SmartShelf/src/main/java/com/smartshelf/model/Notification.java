package com.smartshelf.model;

import java.time.LocalDateTime;

/**
 * Plain data model representing a system alert notification.
 * Message prefixes identify the type: [EXPIRING SOON], [EXPIRED], or [LOW STOCK].
 */
public class Notification {

    private int notificationId;
    private String message;
    private LocalDateTime createdAt;

    public Notification() {
    }

    public Notification(int notificationId, String message, LocalDateTime createdAt) {
        this.notificationId = notificationId;
        this.message = message;
        this.createdAt = createdAt;
    }

    public int getNotificationId() {
        return notificationId;
    }

    public void setNotificationId(int notificationId) {
        this.notificationId = notificationId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
