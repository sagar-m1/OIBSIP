package com.library.library_management.repository;

import com.library.library_management.entity.Reservation;
import com.library.library_management.enums.ReservationStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByBookIdAndStatusOrderByReservationDateAscCreatedAtAscIdAsc(
            Long bookId, ReservationStatus status);
    List<Reservation> findByUserId(Long userId);
    List<Reservation> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<Reservation> findAllByOrderByCreatedAtDesc();
    List<Reservation> findByBookIdAndStatus(Long bookId, ReservationStatus status);
    boolean existsByBookId(Long bookId);
    Optional<Reservation> findFirstByBookIdAndStatusOrderByReservationDateAscCreatedAtAscIdAsc(
            Long bookId, ReservationStatus status);
    boolean existsByUserIdAndBookIdAndStatus(Long userId, Long bookId, ReservationStatus status);
    List<Reservation> findByStatusAndExpiresAtBefore(ReservationStatus status, LocalDateTime time);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Reservation r where r.id = :id")
    Optional<Reservation> findByIdForUpdate(@Param("id") Long id);
}
