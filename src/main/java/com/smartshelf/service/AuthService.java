package com.smartshelf.service;

import com.smartshelf.dao.UserDAO;
import com.smartshelf.model.User;
import com.smartshelf.util.PasswordHasher;
import java.time.LocalDateTime;
import java.util.Arrays;

public class AuthService {

    private final UserDAO userDAO;

    public AuthService() {
        userDAO = new UserDAO();
    }

    public AuthService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public User register(String fullName, String username, char[] password,
                         char[] confirmPassword, String recoveryQuestion,
                         char[] recoveryAnswer) {

        if (isBlank(fullName) || isBlank(username)
                || isBlank(recoveryQuestion)) {
            throw new IllegalArgumentException("All required fields must be filled.");
        }

        if (!isValidPassword(password)) {
            throw new IllegalArgumentException("Password must contain at least 8 characters.");
        }

        if (!same(password, confirmPassword)) {
            throw new IllegalArgumentException("Passwords do not match.");
        }

        if (recoveryAnswer == null || recoveryAnswer.length == 0) {
            throw new IllegalArgumentException("Recovery answer is required.");
        }

        String cleanUsername = username.trim();

        if (userDAO.findByUsername(cleanUsername) != null) {
            throw new IllegalArgumentException("Username already exists.");
        }

        User user = new User();
        user.setFullName(fullName.trim());
        user.setUsername(cleanUsername);
        user.setPasswordHash(PasswordHasher.hash(password));
        user.setRecoveryQuestion(recoveryQuestion.trim());
        user.setRecoveryAnswerHash(PasswordHasher.hash(recoveryAnswer));
        user.setCreatedAt(LocalDateTime.now());

        if (!userDAO.insert(user)) {
            throw new IllegalStateException("Registration failed.");
        }

        return user;
    }

    public String getRecoveryQuestion(String username) {
        if (isBlank(username)) {
            throw new IllegalArgumentException("Username is required.");
        }

        User user = userDAO.findByUsername(username.trim());

        if (user == null) {
            throw new IllegalArgumentException("User not found.");
        }

        return user.getRecoveryQuestion();
    }

    public User login(String username, char[] password) {
        if (isBlank(username) || password == null || password.length == 0) {
            throw new IllegalArgumentException("Username and password are required.");
        }

        User user = userDAO.findByUsername(username.trim());

        if (user == null || !PasswordHasher.verify(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid username or password.");
        }

        return user;
    }

    public boolean verifyRecovery(String username, char[] recoveryAnswer) {
        if (isBlank(username) || recoveryAnswer == null || recoveryAnswer.length == 0) {
            return false;
        }

        User user = userDAO.findByUsername(username.trim());

        return user != null
                && PasswordHasher.verify(recoveryAnswer, user.getRecoveryAnswerHash());
    }

    public boolean resetPassword(String username, char[] recoveryAnswer,
                                 char[] newPassword, char[] confirmPassword) {

        if (isBlank(username) || recoveryAnswer == null || recoveryAnswer.length == 0) {
            throw new IllegalArgumentException("Username and recovery answer are required.");
        }

        if (!isValidPassword(newPassword)) {
            throw new IllegalArgumentException("Password must contain at least 8 characters.");
        }

        if (!same(newPassword, confirmPassword)) {
            throw new IllegalArgumentException("Passwords do not match.");
        }

        User user = userDAO.findByUsername(username.trim());

        if (user == null
                || !PasswordHasher.verify(recoveryAnswer, user.getRecoveryAnswerHash())) {
            throw new IllegalArgumentException("Incorrect username or recovery answer.");
        }

        return userDAO.updatePasswordHash(
                user.getUserId(), PasswordHasher.hash(newPassword));
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private boolean isValidPassword(char[] password) {
        return password != null && password.length >= 8;
    }

    private boolean same(char[] first, char[] second) {
        return first != null && second != null && Arrays.equals(first, second);
    }
}
