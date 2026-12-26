package com.library.library_management;

import com.library.library_management.dto.RegisterRequest;
import com.library.library_management.dto.UserResponse;
import com.library.library_management.entity.Book;
import com.library.library_management.entity.BorrowRecord;
import com.library.library_management.entity.Category;
import com.library.library_management.entity.ContactMessage;
import com.library.library_management.entity.Fine;
import com.library.library_management.entity.Reservation;
import com.library.library_management.entity.User;
import com.library.library_management.enums.BorrowStatus;
import com.library.library_management.enums.FineStatus;
import com.library.library_management.enums.MessageStatus;
import com.library.library_management.enums.ReservationStatus;
import com.library.library_management.enums.Role;
import com.library.library_management.repository.BookRepository;
import com.library.library_management.repository.BorrowRecordRepository;
import com.library.library_management.repository.CategoryRepository;
import com.library.library_management.repository.ContactMessageRepository;
import com.library.library_management.repository.FineRepository;
import com.library.library_management.repository.ReservationRepository;
import com.library.library_management.repository.UserRepository;
import com.library.library_management.service.BookService;
import com.library.library_management.service.BorrowService;
import com.library.library_management.service.CategoryService;
import com.library.library_management.service.ContactMessageService;
import com.library.library_management.service.FineService;
import com.library.library_management.service.ReservationService;
import com.library.library_management.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class LibraryBusinessRulesIntegrationTest {

    @Autowired private UserService userService;
    @Autowired private CategoryService categoryService;
    @Autowired private BookService bookService;
    @Autowired private BorrowService borrowService;
    @Autowired private ReservationService reservationService;
    @Autowired private FineService fineService;
    @Autowired private ContactMessageService contactMessageService;
    @Autowired private PasswordEncoder passwordEncoder;

    @Autowired private FineRepository fineRepository;
    @Autowired private ReservationRepository reservationRepository;
    @Autowired private BorrowRecordRepository borrowRecordRepository;
    @Autowired private BookRepository bookRepository;
    @Autowired private CategoryRepository categoryRepository;
    @Autowired private ContactMessageRepository contactMessageRepository;
    @Autowired private UserRepository userRepository;

    private Category defaultCategory;

    @BeforeEach
    void cleanState() {
        fineRepository.deleteAll();
        reservationRepository.deleteAll();
        borrowRecordRepository.deleteAll();
        bookRepository.deleteAll();
        contactMessageRepository.deleteAll();
        userRepository.deleteAll();

        defaultCategory = categoryRepository.findAllByOrderByNameAsc().stream()
                .findFirst()
                .orElseGet(() -> categoryService.createCategory(new Category("Test Category", "Desc")));
    }

    @Test
    void registrationNormalizesEmailEncodesPasswordAndBootstrapsFirstAdminOnly() {
        UserResponse admin = userService.registerUser(
                new RegisterRequest("  Admin One  ", "  ADMIN@Example.EDU ", "StrongPass1"));
        assertThat(admin.email()).isEqualTo("admin@example.edu");
        assertThat(admin.name()).isEqualTo("Admin One");
        assertThat(admin.role()).isEqualTo(Role.ADMIN);

        User savedAdmin = userRepository.findByEmail("admin@example.edu").orElseThrow();
        assertThat(savedAdmin.getPassword()).isNotEqualTo("StrongPass1");
        assertThat(passwordEncoder.matches("StrongPass1", savedAdmin.getPassword())).isTrue();

        UserResponse member = userService.registerUser(
                new RegisterRequest("Member Two", "member@example.edu", "StrongPass2"));
        assertThat(member.role()).isEqualTo(Role.USER);

        assertThatThrownBy(() -> userService.registerUser(
                new RegisterRequest("Dup", "ADMIN@example.edu", "StrongPass3")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("already registered");
    }

    @Test
    void firstUserAdminFalseCreatesRegularUser() {
        UserService nonBootstrapService = new UserService(userRepository, passwordEncoder, false);
        UserResponse created = nonBootstrapService.registerUser(
                new RegisterRequest("Regular", "regular@example.edu", "Password123"));
        assertThat(created.role()).isEqualTo(Role.USER);
    }

    @Test
    void categoryDuplicateRejectedCaseInsensitivelyAndDeleteBlockedWhenUsed() {
        Category custom = categoryService.createCategory(new Category("  Web Systems  ", "HTTP & web"));
        assertThat(custom.getName()).isEqualTo("Web Systems");

        assertThatThrownBy(() -> categoryService.createCategory(new Category("web systems", "Dup")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("already exists");

        createBook("HTTP Guide", "Author A", "ISBN-WEB-1", 1, custom.getId());

        assertThatThrownBy(() -> categoryService.deleteCategory(custom.getId()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("books are assigned");
    }

    @Test
    void bookCreationValidatesIsbnAndQuantityAndProtectsDeletion() {
        Book book = createBook("Clean Code", "Robert Martin", "978-0132350884", 2, defaultCategory.getId());
        assertThat(book.getAvailableQuantity()).isEqualTo(2);

        assertThatThrownBy(() -> createBook("Dup Book", "Other", "978-0132350884", 1, defaultCategory.getId()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("ISBN");

        UserResponse member = registerMember("reader@example.edu");
        borrowService.issueBook(member.id(), book.getId());

        // Cannot lower total quantity below allocated (1)
        Book badUpdate = new Book();
        badUpdate.setTitle("Clean Code");
        badUpdate.setAuthor("Robert Martin");
        badUpdate.setIsbn("978-0132350884");
        badUpdate.setTotalQuantity(0);
        assertThatThrownBy(() -> bookService.updateBook(book.getId(), badUpdate, defaultCategory.getId()))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> bookService.deleteBook(book.getId()))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void borrowEnforcesAvailabilityDuplicateAndMaxThreeActiveLoans() {
        UserResponse member = registerMember("borrower@example.edu");
        Book b1 = createBook("Book 1", "A", "ISBN-1", 2, defaultCategory.getId());
        Book b2 = createBook("Book 2", "A", "ISBN-2", 1, defaultCategory.getId());
        Book b3 = createBook("Book 3", "A", "ISBN-3", 1, defaultCategory.getId());
        Book b4 = createBook("Book 4", "A", "ISBN-4", 1, defaultCategory.getId());

        borrowService.issueBook(member.id(), b1.getId());
        assertThat(bookService.getBookById(b1.getId()).getAvailableQuantity()).isEqualTo(1);

        // Cannot borrow the same book twice simultaneously
        assertThatThrownBy(() -> borrowService.issueBook(member.id(), b1.getId()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("already have an active loan");

        borrowService.issueBook(member.id(), b2.getId());
        borrowService.issueBook(member.id(), b3.getId());

        // 4th active loan blocked
        assertThatThrownBy(() -> borrowService.issueBook(member.id(), b4.getId()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Maximum 3");
    }

    @Test
    void multiCopyBookCanStillBeBorrowedWhenOneCopyIsHeldForAnotherUser() {
        UserResponse alice = registerMember("alice@example.edu");
        UserResponse bob = registerMember("bob@example.edu");
        Book book = createBook("Algorithms", "CLRS", "ISBN-ALGO", 2, defaultCategory.getId());

        // Alice holds copy 1 (available drops 2 -> 1)
        Reservation hold = reservationService.reserveBook(alice.id(), book.getId());
        assertThat(hold.getStatus()).isEqualTo(ReservationStatus.READY_FOR_PICKUP);
        assertThat(bookService.getBookById(book.getId()).getAvailableQuantity()).isEqualTo(1);

        // Bob can still borrow the remaining unallocated copy 2 (available drops 1 -> 0)
        BorrowRecord bobBorrow = borrowService.issueBook(bob.id(), book.getId());
        assertThat(bobBorrow.getStatus()).isEqualTo(BorrowStatus.ACTIVE);
        assertThat(bookService.getBookById(book.getId()).getAvailableQuantity()).isEqualTo(0);

        // Alice can borrow her held copy without double-decrementing stock
        BorrowRecord aliceBorrow = borrowService.issueBook(alice.id(), book.getId());
        assertThat(aliceBorrow.getStatus()).isEqualTo(BorrowStatus.ACTIVE);
        assertThat(reservationService.getReservationById(hold.getId()).getStatus())
                .isEqualTo(ReservationStatus.FULFILLED);
        assertThat(bookService.getBookById(book.getId()).getAvailableQuantity()).isEqualTo(0);
    }

    @Test
    void returnIsIdempotentAndCalculatesOverdueFinesAccuratelyWithoutDuplicates() {
        UserResponse member = registerMember("fines@example.edu");
        Book book = createBook("Database Internals", "Alex", "ISBN-DB", 1, defaultCategory.getId());

        // 0 overdue days -> no fine
        BorrowRecord onTime = borrowService.issueBook(member.id(), book.getId());
        borrowService.returnBook(onTime.getId());
        assertThat(bookService.getBookById(book.getId()).getAvailableQuantity()).isEqualTo(1);
        assertThat(fineRepository.findAll()).isEmpty();

        // Second return rejected and stock unchanged
        assertThatThrownBy(() -> borrowService.returnBook(onTime.getId()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("already been returned");
        assertThat(bookService.getBookById(book.getId()).getAvailableQuantity()).isEqualTo(1);

        // 1 overdue day -> ₹5.00
        BorrowRecord oneDayLate = borrowService.issueBook(member.id(), book.getId());
        oneDayLate.setDueDate(LocalDate.now().minusDays(1));
        borrowRecordRepository.save(oneDayLate);
        borrowService.returnBook(oneDayLate.getId());
        List<Fine> afterOne = fineService.getUserFines(member.id());
        assertThat(afterOne).hasSize(1);
        assertThat(afterOne.get(0).getAmount()).isEqualByComparingTo(new BigDecimal("5.00"));

        // 4 overdue days -> ₹20.00
        BorrowRecord fourDaysLate = borrowService.issueBook(member.id(), book.getId());
        fourDaysLate.setDueDate(LocalDate.now().minusDays(4));
        borrowRecordRepository.save(fourDaysLate);
        borrowService.returnBook(fourDaysLate.getId());

        assertThat(fineService.getUserFines(member.id())).hasSize(2);
        assertThat(fineService.getUserUnpaidTotal(member.id())).isEqualByComparingTo(new BigDecimal("25.00"));

        // Mark fine paid & verify idempotent protection
        Fine paid = fineService.markFineAsPaid(afterOne.get(0).getId());
        assertThat(paid.getStatus()).isEqualTo(FineStatus.PAID);
        assertThat(paid.getPaidAt()).isNotNull();
        assertThat(fineService.getUserUnpaidTotal(member.id())).isEqualByComparingTo(new BigDecimal("20.00"));

        assertThatThrownBy(() -> fineService.markFineAsPaid(paid.getId()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("already been paid");
    }

    @Test
    void reservationQueuePreventsDuplicatesPromotesFifoAndHandlesCancelAndExpiry() {
        UserResponse u1 = registerMember("u1@example.edu");
        UserResponse u2 = registerMember("u2@example.edu");
        UserResponse u3 = registerMember("u3@example.edu");
        Book book = createBook("Designing Data", "Kleppmann", "ISBN-DDIA", 1, defaultCategory.getId());

        // u1 borrows the only copy
        BorrowRecord loan = borrowService.issueBook(u1.id(), book.getId());
        assertThat(bookService.getBookById(book.getId()).getAvailableQuantity()).isEqualTo(0);

        // u2 and u3 join PENDING queue (stock stays 0)
        Reservation r2 = reservationService.reserveBook(u2.id(), book.getId());
        Reservation r3 = reservationService.reserveBook(u3.id(), book.getId());
        assertThat(r2.getStatus()).isEqualTo(ReservationStatus.PENDING);
        assertThat(r3.getStatus()).isEqualTo(ReservationStatus.PENDING);
        assertThat(r2.getReservationDate()).isEqualTo(LocalDate.now());

        // Duplicate active reservation blocked
        assertThatThrownBy(() -> reservationService.reserveBook(u2.id(), book.getId()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("already have an active reservation");

        // u3 cannot cancel u2's reservation
        assertThatThrownBy(() -> reservationService.cancelReservation(r2.getId(), u3.id(), false))
                .isInstanceOf(AccessDeniedException.class);

        // u1 returns -> promotes u2 to READY_FOR_PICKUP (stock stays 0 because held for u2)
        borrowService.returnBook(loan.getId());
        assertThat(reservationService.getReservationById(r2.getId()).getStatus())
                .isEqualTo(ReservationStatus.READY_FOR_PICKUP);
        assertThat(reservationService.getReservationById(r3.getId()).getStatus())
                .isEqualTo(ReservationStatus.PENDING);
        assertThat(bookService.getBookById(book.getId()).getAvailableQuantity()).isEqualTo(0);

        // u2's pickup expires -> u2 EXPIRED, u3 promoted to READY_FOR_PICKUP
        Reservation expiredR2 = reservationService.getReservationById(r2.getId());
        expiredR2.setExpiresAt(LocalDateTime.now().minusMinutes(5));
        reservationRepository.save(expiredR2);

        int expiredCount = reservationService.expirePickupReservations();
        assertThat(expiredCount).isEqualTo(1);
        assertThat(reservationService.getReservationById(r2.getId()).getStatus()).isEqualTo(ReservationStatus.EXPIRED);
        assertThat(reservationService.getReservationById(r3.getId()).getStatus())
                .isEqualTo(ReservationStatus.READY_FOR_PICKUP);
        assertThat(bookService.getBookById(book.getId()).getAvailableQuantity()).isEqualTo(0);

        // u3 cancels allocated hold -> copy becomes generally available (stock 0 -> 1)
        reservationService.cancelReservation(r3.getId(), u3.id(), false);
        assertThat(reservationService.getReservationById(r3.getId()).getStatus()).isEqualTo(ReservationStatus.CANCELLED);
        assertThat(bookService.getBookById(book.getId()).getAvailableQuantity()).isEqualTo(1);
    }

    @Test
    void contactMessageSubmissionReplyAndStatusUpdate() {
        ContactMessage message = new ContactMessage();
        message.setName("  Priya  ");
        message.setEmail("  PRIYA@example.edu  ");
        message.setSubject("  Hours  ");
        message.setMessage("What are weekend opening hours?");

        ContactMessage saved = contactMessageService.submitMessage(message);
        assertThat(saved.getStatus()).isEqualTo(MessageStatus.OPEN);
        assertThat(saved.getEmail()).isEqualTo("priya@example.edu");

        assertThatThrownBy(() -> contactMessageService.replyToMessage(saved.getId(), "   "))
                .isInstanceOf(IllegalArgumentException.class);

        ContactMessage inProgress = contactMessageService.updateStatus(saved.getId(), MessageStatus.IN_PROGRESS);
        assertThat(inProgress.getStatus()).isEqualTo(MessageStatus.IN_PROGRESS);

        ContactMessage replied = contactMessageService.replyToMessage(saved.getId(), "We are open 9am to 5pm.");
        assertThat(replied.getStatus()).isEqualTo(MessageStatus.RESOLVED);
        assertThat(replied.getAdminReply()).isEqualTo("We are open 9am to 5pm.");
        assertThat(replied.getRepliedAt()).isNotNull();
    }

    @Test
    void disabledUserCannotBorrowOrReserveAndLastAdminCannotBeDisabled() {
        UserResponse admin = userService.registerUser(
                new RegisterRequest("Sole Admin", "sole-admin@example.edu", "AdminPass1"));
        UserResponse member = userService.registerUser(
                new RegisterRequest("Member", "disabled-test@example.edu", "MemberPass1"));
        Book book = createBook("Spring in Action", "Craig Walls", "ISBN-SIA", 2, defaultCategory.getId());

        // Cannot disable self or the last active admin
        assertThatThrownBy(() -> userService.updateUserStatus(admin.id(), false, admin.email()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("own account");
        assertThatThrownBy(() -> userService.updateUserStatus(admin.id(), false, null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("last active administrator");

        // Disable member -> blocked from borrowing and reserving
        UserResponse disabled = userService.updateUserStatus(member.id(), false, admin.email());
        assertThat(disabled.enabled()).isFalse();

        assertThatThrownBy(() -> borrowService.issueBook(member.id(), book.getId()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("disabled");
        assertThatThrownBy(() -> reservationService.reserveBook(member.id(), book.getId()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("disabled");
    }

    private UserResponse registerMember(String email) {
        if (userRepository.count() == 0) {
            userService.registerUser(new RegisterRequest("Admin Bootstrap", "bootstrap-admin@example.edu", "AdminPass1"));
        }
        return userService.registerUser(new RegisterRequest("Member " + email, email, "MemberPass1"));
    }

    private Book createBook(String title, String author, String isbn, int qty, Long categoryId) {
        Book book = new Book();
        book.setTitle(title);
        book.setAuthor(author);
        book.setIsbn(isbn);
        book.setTotalQuantity(qty);
        return bookService.addBook(book, categoryId);
    }
}
