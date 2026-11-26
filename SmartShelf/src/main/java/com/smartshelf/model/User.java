package com.smartshelf.model;

import java.time.LocalDateTime;

/**
 * Plain data model representing a SmartShelf user account.
 */
public class User {

    private int userId;
    private String fullName;
    private String username;
    private String passwordHash;
    private String recoveryQuestion;
    private String recoveryAnswerHash;
    private LocalDateTime createdAt;

    public User() {
    }

    public User(int userId, String fullName, String username, String passwordHash,
                String recoveryQuestion, String recoveryAnswerHash, LocalDateTime createdAt) {
        this.userId = userId;
        this.fullName = fullName;
        this.username = username;
        this.passwordHash = passwordHash;
        this.recoveryQuestion = recoveryQuestion;
        this.recoveryAnswerHash = recoveryAnswerHash;
        this.createdAt = createdAt;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getRecoveryQuestion() {
        return recoveryQuestion;
    }

    public void setRecoveryQuestion(String recoveryQuestion) {
        this.recoveryQuestion = recoveryQuestion;
    }

    public String getRecoveryAnswerHash() {
        return recoveryAnswerHash;
    }

    public void setRecoveryAnswerHash(String recoveryAnswerHash) {
        this.recoveryAnswerHash = recoveryAnswerHash;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
