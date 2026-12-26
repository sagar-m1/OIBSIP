package com.library.library_management.service;

import com.library.library_management.entity.Book;
import com.library.library_management.entity.Reservation;
import com.library.library_management.entity.User;
import com.library.library_management.enums.BorrowStatus;
import com.library.library_management.enums.ReservationStatus;
import com.library.library_management.exception.ResourceNotFoundException;
import com.library.library_management.repository.BookRepository;
import com.library.library_management.repository.BorrowRecordRepository;
import com.library.library_management.repository.ReservationRepository;
import com.library.library_management.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final BorrowRecordRepository borrowRecordRepository;
    private final int pickupDays;

    public ReservationService(ReservationRepository reservationRepository,
                              UserRepository userRepository,
                              BookRepository bookRepository,
                              BorrowRecordRepository borrowRecordRepository,
                              @Value("${app.library.reservation-pickup-days:2}") int pickupDays) {
        this.reservationRepository = reservationRepository;
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
        this.borrowRecordRepository = borrowRecordRepository;
        this.pickupDays = pickupDays;
    }

    @Transactional
    public Reservation reserveBook(Long userId, Long bookId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Book book = bookRepository.findByIdForUpdate(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));

        if (!user.isEnabled()) {
            throw new IllegalStateException("User account is disabled");
        }
        if (borrowRecordRepository.existsByUserIdAndBookIdAndStatus(userId, bookId, BorrowStatus.ACTIVE)) {
            throw new IllegalStateException("You already have this book borrowed");
        }
        if (hasActiveReservation(userId, bookId)) {
            throw new IllegalStateException("You already have an active reservation for this book");
        }

        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setBook(book);
        reservation.setReservationDate(LocalDate.now());

        if (book.getAvailableQuantity() > 0) {
            book.setAvailableQuantity(book.getAvailableQuantity() - 1);
            reservation.setStatus(ReservationStatus.READY_FOR_PICKUP);
            reservation.setExpiresAt(LocalDateTime.now().plusDays(pickupDays));
        } else {
            reservation.setStatus(ReservationStatus.PENDING);
        }

        bookRepository.save(book);
        return reservationRepository.save(reservation);
    }

    @Transactional(readOnly = true)
    public Reservation getReservationById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
    }

    @Transactional(readOnly = true)
    public List<Reservation> getAllReservations() {
        return reservationRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<Reservation> getUserReservations(Long userId) {
        return reservationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public boolean hasActiveReservation(Long userId, Long bookId) {
        return reservationRepository.existsByUserIdAndBookIdAndStatus(userId, bookId, ReservationStatus.PENDING)
                || reservationRepository.existsByUserIdAndBookIdAndStatus(userId, bookId, ReservationStatus.READY_FOR_PICKUP);
    }

    @Transactional
    public Reservation cancelReservation(Long reservationId) {
        return cancelReservationInternal(reservationId, null, true);
    }

    @Transactional
    public Reservation cancelReservation(Long reservationId, Long actorUserId, boolean isAdmin) {
        return cancelReservationInternal(reservationId, actorUserId, isAdmin);
    }

    private Reservation cancelReservationInternal(Long reservationId, Long actorUserId, boolean isAdmin) {
        Reservation reservation = reservationRepository.findByIdForUpdate(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        if (!isAdmin && (actorUserId == null || !reservation.getUser().getId().equals(actorUserId))) {
            throw new AccessDeniedException("You cannot cancel another member's reservation.");
        }

        if (reservation.getStatus() != ReservationStatus.PENDING
                && reservation.getStatus() != ReservationStatus.READY_FOR_PICKUP) {
            throw new IllegalStateException("This reservation cannot be cancelled");
        }

        boolean allocated = reservation.getStatus() == ReservationStatus.READY_FOR_PICKUP;
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservation.setExpiresAt(null);

        if (allocated) {
            Book book = bookRepository.findByIdForUpdate(reservation.getBook().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Book not found"));
            book.setAvailableQuantity(book.getAvailableQuantity() + 1);
            promoteNextReservation(book);
            bookRepository.save(book);
        }
        return reservationRepository.save(reservation);
    }

    @Transactional
    public void promoteNextReservation(Book book) {
        if (book.getAvailableQuantity() <= 0) {
            return;
        }
        List<Reservation> queue = reservationRepository
                .findByBookIdAndStatusOrderByReservationDateAscCreatedAtAscIdAsc(
                        book.getId(), ReservationStatus.PENDING);
        for (Reservation candidate : queue) {
            if (!candidate.getUser().isEnabled()) {
                continue;
            }
            candidate.setStatus(ReservationStatus.READY_FOR_PICKUP);
            candidate.setExpiresAt(LocalDateTime.now().plusDays(pickupDays));
            book.setAvailableQuantity(book.getAvailableQuantity() - 1);
            reservationRepository.save(candidate);
            return;
        }
    }

    @Transactional
    @Scheduled(fixedDelayString = "${app.library.reservation-expiry-delay:PT1M}")
    public int expirePickupReservations() {
        List<Reservation> expired = reservationRepository.findByStatusAndExpiresAtBefore(
                ReservationStatus.READY_FOR_PICKUP, LocalDateTime.now());
        int count = 0;
        for (Reservation reservation : expired) {
            Reservation locked = reservationRepository.findByIdForUpdate(reservation.getId()).orElse(null);
            if (locked == null || locked.getStatus() != ReservationStatus.READY_FOR_PICKUP) {
                continue;
            }
            Book book = bookRepository.findByIdForUpdate(locked.getBook().getId()).orElse(null);
            locked.setStatus(ReservationStatus.EXPIRED);
            locked.setExpiresAt(null);
            reservationRepository.save(locked);
            count++;
            if (book != null) {
                book.setAvailableQuantity(book.getAvailableQuantity() + 1);
                promoteNextReservation(book);
                bookRepository.save(book);
            }
        }
        return count;
    }

    public int getPickupDays() {
        return pickupDays;
    }
}
