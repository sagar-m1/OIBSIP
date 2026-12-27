package com.exampro.service;

import com.exampro.dao.UserDAO;
import com.exampro.model.User;
import com.exampro.util.PasswordUtil;
import com.exampro.util.SessionManager;
import com.exampro.util.ValidationUtil;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class UserService {

    private final UserDAO userDAO;

    public UserService() {
        this.userDAO = new UserDAO();
    }

    public List<User> getAllStudents() {
        try {
            return userDAO.findAllStudents();
        } catch (SQLException e) {
            throw new ServiceException("Failed to load students: " + e.getMessage(), e);
        }
    }

    public List<User> getAllUsers() {
        try {
            return userDAO.findAll();
        } catch (SQLException e) {
            throw new ServiceException("Failed to load users: " + e.getMessage(), e);
        }
    }

    public int countStudents() {
        try {
            return userDAO.countByRole(User.Role.STUDENT);
        } catch (SQLException e) {
            throw new ServiceException("Failed to count students: " + e.getMessage(), e);
        }
    }

    public User updateProfile(Long userId, String fullName, String email, String phone) {
        if (ValidationUtil.isBlank(fullName)) {
            throw new ServiceException("Full name cannot be empty.");
        }
        if (ValidationUtil.isBlank(email) || !ValidationUtil.isValidEmail(email)) {
            throw new ServiceException("Please enter a valid email address.");
        }
        if (!ValidationUtil.isValidPhone(phone)) {
            throw new ServiceException("Phone number format is invalid.");
        }

        try {
            User existing = userDAO.findById(userId)
                    .orElseThrow(() -> new ServiceException("User not found."));

            Optional<User> byEmail = userDAO.findByEmail(email);
            if (byEmail.isPresent() && !byEmail.get().getId().equals(userId)) {
                throw new ServiceException("Another account is already using this email address.");
            }

            existing.setFullName(fullName.trim());
            existing.setEmail(email.trim().toLowerCase());
            existing.setPhone(ValidationUtil.isBlank(phone) ? null : phone.trim());
            userDAO.updateProfile(existing);

            User refreshed = userDAO.findById(userId).orElse(existing);
            SessionManager.updateCurrentUser(refreshed);
            return refreshed;
        } catch (SQLException e) {
            throw new ServiceException("Failed to update profile: " + e.getMessage(), e);
        }
    }

    public void changePassword(Long userId, String currentPassword, String newPassword, String confirmNewPassword) {
        if (ValidationUtil.isBlank(currentPassword)) {
            throw new ServiceException("Please enter your current password.");
        }
        String strengthErr = ValidationUtil.validatePasswordStrength(newPassword);
        if (strengthErr != null) {
            throw new ServiceException(strengthErr);
        }
        if (!newPassword.equals(confirmNewPassword)) {
            throw new ServiceException("New password and confirmation do not match.");
        }

        try {
            User user = userDAO.findById(userId)
                    .orElseThrow(() -> new ServiceException("User not found."));
            if (!PasswordUtil.verifyPassword(currentPassword, user.getPasswordHash())) {
                throw new ServiceException("Current password is incorrect.");
            }
            String newHash = PasswordUtil.hashPassword(newPassword);
            userDAO.updatePassword(userId, newHash);
            user.setPasswordHash(newHash);
            SessionManager.updateCurrentUser(user);
        } catch (SQLException e) {
            throw new ServiceException("Failed to change password: " + e.getMessage(), e);
        }
    }

    public void setUserActive(Long userId, boolean active) {
        try {
            User current = SessionManager.getCurrentUser();
            if (current != null && current.getId().equals(userId) && !active) {
                throw new ServiceException("You cannot deactivate your own active admin account.");
            }
            userDAO.setActive(userId, active);
        } catch (SQLException e) {
            throw new ServiceException("Failed to update user status: " + e.getMessage(), e);
        }
    }

    public void deleteUser(Long userId) {
        try {
            User current = SessionManager.getCurrentUser();
            if (current != null && current.getId().equals(userId)) {
                throw new ServiceException("You cannot delete your own account.");
            }
            userDAO.delete(userId);
        } catch (SQLException e) {
            throw new ServiceException("Failed to delete user: " + e.getMessage(), e);
        }
    }
}
