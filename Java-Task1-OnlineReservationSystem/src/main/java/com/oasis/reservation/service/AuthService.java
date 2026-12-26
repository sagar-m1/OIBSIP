
package com.oasis.reservation.service;

import com.oasis.reservation.dao.UserDAO;
import com.oasis.reservation.model.User;
import org.mindrot.jbcrypt.BCrypt;

public class AuthService {

    private final UserDAO userDAO = new UserDAO();

    public User register(String username, String password, String fullName)
            throws Exception {

        // Basic input validation
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username is required.");
        }

        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException(
                    "Password must contain at least 6 characters."
            );
        }

        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name is required.");
        }

        username = username.trim();
        fullName = fullName.trim();

        // Check whether username already exists
        User existingUser = userDAO.findByUsername(username);

        if (existingUser != null) {
            throw new IllegalArgumentException("Username is already taken.");
        }

        // Hash password before saving
        String passwordHash = BCrypt.hashpw(
                password,
                BCrypt.gensalt(12)
        );

        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(passwordHash);
        user.setFullName(fullName);

        userDAO.save(user);

        return user;
    }

    public User login(String username, String password) throws Exception {

        if (username == null || password == null) {
            throw new IllegalArgumentException("Enter username and password.");
        }

        User user = userDAO.findByUsername(username.trim());

        if (user == null) {
            throw new IllegalArgumentException("Invalid username or password.");
        }

        boolean passwordMatches = BCrypt.checkpw(
                password,
                user.getPasswordHash()
        );

        if (!passwordMatches) {
            throw new IllegalArgumentException("Invalid username or password.");
        }

        return user;
    }
}
