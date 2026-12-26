package com.library.library_management.repository;

import com.library.library_management.entity.User;
import com.library.library_management.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    long countByRoleAndEnabledTrue(Role role);
}
