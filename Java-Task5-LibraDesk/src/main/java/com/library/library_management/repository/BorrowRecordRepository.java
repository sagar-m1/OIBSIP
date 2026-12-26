package com.library.library_management.repository;

import com.library.library_management.entity.BorrowRecord;
import com.library.library_management.enums.BorrowStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {
    List<BorrowRecord> findByUserId(Long userId);
    List<BorrowRecord> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<BorrowRecord> findAllByOrderByCreatedAtDesc();
    List<BorrowRecord> findByBookId(Long bookId);
    boolean existsByBookId(Long bookId);
    List<BorrowRecord> findByStatus(BorrowStatus status);
    List<BorrowRecord> findByUserIdAndStatus(Long userId, BorrowStatus status);
    List<BorrowRecord> findByUserIdAndStatusOrderByDueDateAsc(Long userId, BorrowStatus status);
    boolean existsByUserIdAndBookIdAndStatus(Long userId, Long bookId, BorrowStatus status);
    long countByUserIdAndStatus(Long userId, BorrowStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from BorrowRecord r where r.id = :id")
    Optional<BorrowRecord> findByIdForUpdate(@Param("id") Long id);
}
