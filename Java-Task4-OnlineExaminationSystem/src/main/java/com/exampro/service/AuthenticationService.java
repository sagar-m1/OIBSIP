package com.exampro.service;

import com.exampro.config.AppConfig;
import com.exampro.dao.UserDAO;
import com.exampro.model.User;
import com.exampro.util.PasswordUtil;
import com.exampro.util.SessionManager;
import com.exampro.util.ValidationUtil;

import java.sql.SQLException;
import java.util.Optional;

public class AuthenticationService {

    private final UserDAO userDAO;

    public AuthenticationService() {
        this.userDAO = new UserDAO();
    }

    public AuthenticationService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public User registerStudent(String fullName, String email, String username,
                                String password, String confirmPassword, String phone) {
        if (ValidationUtil.isBlank(fullName)) {
            throw new ServiceException("Full name is required.");
        }
        if (ValidationUtil.isBlank(email) || !ValidationUtil.isValidEmail(email)) {
            throw new ServiceException("Please enter a valid email address.");
        }
        if (ValidationUtil.isBlank(username) || !ValidationUtil.isValidUsername(username)) {
            throw new ServiceException("Username must be " + AppConfig.MIN_USERNAME_LENGTH +
                    "-60 characters and contain only letters, digits, dots, underscores, or hyphens.");
        }
        if (!ValidationUtil.isValidPhone(phone)) {
            throw new ServiceException("Phone number format is invalid.");
        }
        String passwordError = ValidationUtil.validatePasswordStrength(password);
        if (passwordError != null) {
            throw new ServiceException(passwordError);
        }
        if (!password.equals(confirmPassword)) {
            throw new ServiceException("Password and Confirm Password do not match.");
        }

        try {
            if (userDAO.existsByUsername(username)) {
                throw new ServiceException("Username '" + username.trim() + "' is already taken.");
            }
            if (userDAO.existsByEmail(email)) {
                throw new ServiceException("An account with this email address already exists.");
            }

            User user = new User();
            user.setFullName(fullName.trim());
            user.setEmail(email.trim().toLowerCase());
            user.setUsername(username.trim());
            user.setPasswordHash(PasswordUtil.hashPassword(password));
            user.setPhone(ValidationUtil.isBlank(phone) ? null : phone.trim());
            user.setRole(User.Role.STUDENT);
            user.setActive(true);

            return userDAO.create(user);
        } catch (SQLException e) {
            throw new ServiceException("Database error during registration: " + e.getMessage(), e);
        }
    }

    public User login(String usernameOrEmail, String password) {
        if (ValidationUtil.isBlank(usernameOrEmail)) {
            throw new ServiceException("Please enter your username or email.");
        }
        if (password == null || password.isEmpty()) {
            throw new ServiceException("Please enter your password.");
        }

        try {
            Optional<User> optUser = userDAO.findByUsernameOrEmail(usernameOrEmail);
            if (optUser.isEmpty()) {
                throw new ServiceException("Invalid username/email or password.");
            }

            User user = optUser.get();
            if (!user.isActive()) {
                throw new ServiceException("Your account has been deactivated. Please contact the administrator.");
            }
            if (!PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
                throw new ServiceException("Invalid username/email or password.");
            }

            SessionManager.login(user);
            return user;
        } catch (SQLException e) {
            throw new ServiceException("Database error during login: " + e.getMessage(), e);
        }
    }

    public void logout() {
        SessionManager.logout();
    }
}
