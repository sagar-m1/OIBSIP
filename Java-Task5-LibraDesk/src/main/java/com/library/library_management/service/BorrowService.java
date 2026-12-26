package com.library.library_management.service;

import com.library.library_management.entity.Book;
import com.library.library_management.entity.BorrowRecord;
import com.library.library_management.entity.Fine;
import com.library.library_management.entity.Reservation;
import com.library.library_management.entity.User;
import com.library.library_management.enums.BorrowStatus;
import com.library.library_management.enums.FineStatus;
import com.library.library_management.enums.ReservationStatus;
import com.library.library_management.exception.ResourceNotFoundException;
import com.library.library_management.repository.BookRepository;
import com.library.library_management.repository.BorrowRecordRepository;
import com.library.library_management.repository.FineRepository;
import com.library.library_management.repository.ReservationRepository;
import com.library.library_management.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class BorrowService {
    private final int maxActiveBooks;
    private final int borrowDays;
    private final BigDecimal finePerDay;

    private final BorrowRecordRepository borrowRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final FineRepository fineRepository;
    private final ReservationRepository reservationRepository;
    private final ReservationService reservationService;

    public BorrowService(BorrowRecordRepository borrowRepository,
                         UserRepository userRepository,
                         BookRepository bookRepository,
                         FineRepository fineRepository,
                         ReservationRepository reservationRepository,
                         ReservationService reservationService,
                         @Value("${app.library.max-active-books:3}") int maxActiveBooks,
                         @Value("${app.library.borrow-days:14}") int borrowDays,
                         @Value("${app.library.fine-per-day:5}") BigDecimal finePerDay) {
        this.borrowRepository = borrowRepository;
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
        this.fineRepository = fineRepository;
        this.reservationRepository = reservationRepository;
        this.reservationService = reservationService;
        this.maxActiveBooks = maxActiveBooks;
        this.borrowDays = borrowDays;
        this.finePerDay = finePerDay.setScale(2, RoundingMode.HALF_UP);
    }

    @Transactional
    public BorrowRecord issueBook(Long userId, Long bookId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Book book = bookRepository.findByIdForUpdate(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));

        if (!user.isEnabled()) {
            throw new IllegalStateException("User account is disabled");
        }
        if (borrowRepository.existsByUserIdAndBookIdAndStatus(userId, bookId, BorrowStatus.ACTIVE)) {
            throw new IllegalStateException("You already have an active loan for this book");
        }
        if (borrowRepository.countByUserIdAndStatus(userId, BorrowStatus.ACTIVE) >= maxActiveBooks) {
            throw new IllegalStateException("Maximum " + maxActiveBooks + " active borrowed books allowed");
        }

        List<Reservation> ready = reservationRepository.findByBookIdAndStatus(bookId, ReservationStatus.READY_FOR_PICKUP);
        Reservation myReadyReservation = ready.stream()
                .filter(r -> r.getUser().getId().equals(userId))
                .findFirst()
                .orElse(null);

        if (myReadyReservation != null) {
            // Copy was already deducted when reservation moved to READY_FOR_PICKUP.
            myReadyReservation.setStatus(ReservationStatus.FULFILLED);
            myReadyReservation.setExpiresAt(null);
            reservationRepository.save(myReadyReservation);
        } else {
            if (book.getAvailableQuantity() <= 0) {
                if (!ready.isEmpty()) {
                    throw new IllegalStateException("All remaining copies are currently reserved for pickup");
                }
                throw new IllegalStateException("Book is currently unavailable");
            }
            // Cancel any stale pending reservation by the same user if one exists (safety check)
            List<Reservation> myPending = reservationRepository.findByBookIdAndStatus(bookId, ReservationStatus.PENDING)
                    .stream()
                    .filter(r -> r.getUser().getId().equals(userId))
                    .toList();
            for (Reservation pending : myPending) {
                pending.setStatus(ReservationStatus.FULFILLED);
                reservationRepository.save(pending);
            }
            book.setAvailableQuantity(book.getAvailableQuantity() - 1);
        }

        BorrowRecord record = new BorrowRecord();
        record.setUser(user);
        record.setBook(book);
        record.setIssueDate(LocalDate.now());
        record.setDueDate(LocalDate.now().plusDays(borrowDays));
        record.setStatus(BorrowStatus.ACTIVE);

        bookRepository.save(book);
        return borrowRepository.save(record);
    }

    @Transactional
    public BorrowRecord returnBook(Long borrowId) {
        BorrowRecord record = borrowRepository.findByIdForUpdate(borrowId)
                .orElseThrow(() -> new ResourceNotFoundException("Borrow record not found"));

        if (record.getStatus() != BorrowStatus.ACTIVE) {
            throw new IllegalStateException("Book has already been returned");
        }

        Book book = bookRepository.findByIdForUpdate(record.getBook().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));

        LocalDate today = LocalDate.now();
        record.setReturnDate(today);
        record.setStatus(BorrowStatus.RETURNED);

        long overdueDays = Math.max(0, ChronoUnit.DAYS.between(record.getDueDate(), today));
        if (overdueDays > 0 && !fineRepository.existsByBorrowRecordId(record.getId())) {
            Fine fine = new Fine();
            fine.setBorrowRecord(record);
            fine.setUser(record.getUser());
            fine.setAmount(finePerDay.multiply(BigDecimal.valueOf(overdueDays)).setScale(2, RoundingMode.HALF_UP));
            fine.setStatus(FineStatus.UNPAID);
            fineRepository.save(fine);
        }

        book.setAvailableQuantity(book.getAvailableQuantity() + 1);
        reservationService.promoteNextReservation(book);
        bookRepository.save(book);
        return borrowRepository.save(record);
    }

    @Transactional(readOnly = true)
    public boolean hasActiveBorrow(Long userId, Long bookId) {
        return borrowRepository.existsByUserIdAndBookIdAndStatus(userId, bookId, BorrowStatus.ACTIVE);
    }

    @Transactional(readOnly = true)
    public List<BorrowRecord> getActiveBorrowings(Long userId) {
        return borrowRepository.findByUserIdAndStatusOrderByDueDateAsc(userId, BorrowStatus.ACTIVE);
    }

    @Transactional(readOnly = true)
    public List<BorrowRecord> getAllBorrowRecords() {
        return borrowRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<BorrowRecord> getUserBorrowRecords(Long userId) {
        return borrowRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public int getMaxActiveBooks() {
        return maxActiveBooks;
    }

    public int getBorrowDays() {
        return borrowDays;
    }

    public BigDecimal getFinePerDay() {
        return finePerDay;
    }
}
