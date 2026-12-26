package com.library.library_management.service;

import com.library.library_management.dto.RegisterRequest;
import com.library.library_management.dto.UserResponse;
import com.library.library_management.entity.User;
import com.library.library_management.enums.Role;
import com.library.library_management.exception.ResourceNotFoundException;
import com.library.library_management.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final boolean firstUserAdmin;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       @Value("${app.security.first-user-admin:true}") boolean firstUserAdmin) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.firstUserAdmin = firstUserAdmin;
    }

    @Transactional
    public UserResponse registerUser(RegisterRequest request) {
        String email = normalizeEmail(request.email());

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email is already registered");
        }

        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(firstUserAdmin && userRepository.count() == 0 ? Role.ADMIN : Role.USER);
        user.setEnabled(true);

        User savedUser = userRepository.save(user);
        return convertToResponse(savedUser);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return convertToResponse(user);
    }

    @Transactional(readOnly = true)
    public User getUserEntityByEmail(String email) {
        return userRepository.findByEmail(normalizeEmail(email))
                .orElseThrow(() -> new ResourceNotFoundException("User account not found"));
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional
    public UserResponse updateUserStatus(Long id, boolean enabled) {
        return updateUserStatus(id, enabled, null);
    }

    @Transactional
    public UserResponse updateUserStatus(Long id, boolean enabled, String actorEmail) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!enabled) {
            if (actorEmail != null && user.getEmail().equalsIgnoreCase(normalizeEmail(actorEmail))) {
                throw new IllegalStateException("You cannot disable your own account");
            }
            if (user.getRole() == Role.ADMIN
                    && user.isEnabled()
                    && userRepository.countByRoleAndEnabledTrue(Role.ADMIN) <= 1) {
                throw new IllegalStateException("Cannot disable the last active administrator account");
            }
        }

        user.setEnabled(enabled);
        return convertToResponse(userRepository.save(user));
    }

    private String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        return email.trim().toLowerCase();
    }

    private UserResponse convertToResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.isEnabled(),
                user.getCreatedAt()
        );
    }
}
