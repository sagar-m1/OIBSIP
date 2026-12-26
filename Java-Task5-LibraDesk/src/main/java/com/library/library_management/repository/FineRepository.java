package com.library.library_management.repository;

import com.library.library_management.entity.Fine;
import com.library.library_management.enums.FineStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FineRepository extends JpaRepository<Fine, Long> {
    List<Fine> findByUserId(Long userId);
    List<Fine> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<Fine> findAllByOrderByCreatedAtDesc();
    List<Fine> findByStatus(FineStatus status);
    List<Fine> findByUserIdAndStatus(Long userId, FineStatus status);
    boolean existsByBorrowRecordId(Long borrowRecordId);
}
