package com.exampro.util;

import com.exampro.model.User;

public final class SessionManager {

    private static User currentUser;

    private SessionManager() {
    }

    public static synchronized void login(User user) {
        currentUser = user;
    }

    public static synchronized void logout() {
        currentUser = null;
    }

    public static synchronized User getCurrentUser() {
        return currentUser;
    }

    public static synchronized boolean isLoggedIn() {
        return currentUser != null;
    }

    public static synchronized boolean isAdmin() {
        return currentUser != null && currentUser.getRole() == User.Role.ADMIN;
    }

    public static synchronized boolean isStudent() {
        return currentUser != null && currentUser.getRole() == User.Role.STUDENT;
    }

    public static synchronized void updateCurrentUser(User updated) {
        if (currentUser != null && updated != null && currentUser.getId().equals(updated.getId())) {
            currentUser = updated;
        }
    }
}
