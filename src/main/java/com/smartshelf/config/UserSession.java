
package com.smartshelf.config;

public final class UserSession {

    private static int currentUserId = -1;

    private UserSession() {
    }

    public static void setUserId(int userId) {
        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }
        currentUserId = userId;
    }

    public static int getUserId() {
        if (currentUserId <= 0) {
            throw new IllegalStateException("No user is logged in.");
        }
        return currentUserId;
    }

    public static boolean isLoggedIn() {
        return currentUserId > 0;
    }

    public static void clear() {
        currentUserId = -1;
    }
}

