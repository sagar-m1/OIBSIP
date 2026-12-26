package com.library.library_management;

import com.library.library_management.dto.RegisterRequest;
import com.library.library_management.dto.UserResponse;
import com.library.library_management.entity.Book;
import com.library.library_management.entity.Category;
import com.library.library_management.entity.Reservation;
import com.library.library_management.repository.BookRepository;
import com.library.library_management.repository.BorrowRecordRepository;
import com.library.library_management.repository.CategoryRepository;
import com.library.library_management.repository.ContactMessageRepository;
import com.library.library_management.repository.FineRepository;
import com.library.library_management.repository.ReservationRepository;
import com.library.library_management.repository.UserRepository;
import com.library.library_management.service.BookService;
import com.library.library_management.service.ReservationService;
import com.library.library_management.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
class WebSecurityAndMvcIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserService userService;
    @Autowired private BookService bookService;
    @Autowired private ReservationService reservationService;
    @Autowired private CategoryRepository categoryRepository;
    @Autowired private BookRepository bookRepository;
    @Autowired private BorrowRecordRepository borrowRecordRepository;
    @Autowired private ReservationRepository reservationRepository;
    @Autowired private FineRepository fineRepository;
    @Autowired private ContactMessageRepository contactMessageRepository;
    @Autowired private UserRepository userRepository;

    private UserResponse admin;
    private UserResponse memberA;
    private UserResponse memberB;
    private Category category;
    private Book book;

    @BeforeEach
    void setUp() {
        fineRepository.deleteAll();
        reservationRepository.deleteAll();
        borrowRecordRepository.deleteAll();
        bookRepository.deleteAll();
        contactMessageRepository.deleteAll();
        userRepository.deleteAll();

        admin = userService.registerUser(new RegisterRequest("Admin", "admin@lib.edu", "AdminPass1"));
        memberA = userService.registerUser(new RegisterRequest("Alice", "alice@lib.edu", "AlicePass1"));
        memberB = userService.registerUser(new RegisterRequest("Bob", "bob@lib.edu", "BobPass123"));

        category = categoryRepository.findAllByOrderByNameAsc().get(0);
        Book draft = new Book();
        draft.setTitle("Effective Java");
        draft.setAuthor("Joshua Bloch");
        draft.setIsbn("978-0134685991");
        draft.setTotalQuantity(2);
        draft.setDescription("Best practices for the Java platform.");
        book = bookService.addBook(draft, category.getId());
    }

    @Test
    void publicPagesRenderSuccessfully() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(content().string(containsString("Effective Java")));

        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"))
                .andExpect(content().string(containsString("name=\"email\"")));

        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"));

        mockMvc.perform(get("/contact"))
                .andExpect(status().isOk())
                .andExpect(view().name("contact"));

        mockMvc.perform(get("/books").param("q", "Effective").param("categoryId", String.valueOf(category.getId())))
                .andExpect(status().isOk())
                .andExpect(view().name("books"))
                .andExpect(content().string(containsString("Effective Java")));

        mockMvc.perform(get("/books/" + book.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("book-detail"))
                .andExpect(content().string(containsString("Joshua Bloch")));
    }

    @Test
    void unauthenticatedAndMemberAccessEnforced() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));

        mockMvc.perform(get("/admin"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));

        mockMvc.perform(get("/admin").with(user(memberA.email()).roles("USER")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/admin/categories").with(user(memberA.email()).roles("USER")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/admin/books/new").with(user(memberA.email()).roles("USER")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/dashboard").with(user(memberA.email()).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard"))
                .andExpect(content().string(containsString("Alice")));
    }

    @Test
    void adminViewsRenderAndCategoriesPageWorks() throws Exception {
        mockMvc.perform(get("/admin").with(user(admin.email()).roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dashboard"))
                .andExpect(content().string(containsString("Effective Java")))
                .andExpect(content().string(containsString("Reservations")));

        mockMvc.perform(get("/admin/categories").with(user(admin.email()).roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/categories"))
                .andExpect(content().string(containsString(category.getName())));

        mockMvc.perform(get("/admin/books/new").with(user(admin.email()).roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/book-form"))
                .andExpect(content().string(containsString(category.getName())));

        mockMvc.perform(get("/admin/books/" + book.getId() + "/edit").with(user(admin.email()).roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/book-form"))
                .andExpect(content().string(containsString("/admin/books/" + book.getId())));
    }

    @Test
    void editBookValidationErrorKeepsEditFormAction() throws Exception {
        mockMvc.perform(post("/admin/books/" + book.getId())
                        .with(user(admin.email()).roles("ADMIN"))
                        .with(csrf())
                        .param("title", "")
                        .param("author", "Joshua Bloch")
                        .param("isbn", book.getIsbn())
                        .param("categoryId", String.valueOf(category.getId()))
                        .param("totalQuantity", "2"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/book-form"))
                .andExpect(content().string(containsString("action=\"/admin/books/" + book.getId() + "\"")));
    }

    @Test
    void csrfIsRequiredForStateChangingPosts() throws Exception {
        mockMvc.perform(post("/books/" + book.getId() + "/borrow")
                        .with(user(memberA.email()).roles("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void memberCannotCancelAnotherMembersReservationViaHttp() throws Exception {
        Reservation res = reservationService.reserveBook(memberA.id(), book.getId());

        mockMvc.perform(post("/reservations/" + res.getId() + "/cancel")
                        .with(user(memberB.email()).roles("USER"))
                        .with(csrf()))
                .andExpect(status().isForbidden())
                .andExpect(view().name("access-denied"));
    }

    @Test
    void registerAndContactValidationErrorsRenderInline() throws Exception {
        mockMvc.perform(post("/register").with(csrf())
                        .param("name", "")
                        .param("email", "not-an-email")
                        .param("password", "123"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"));

        mockMvc.perform(post("/contact").with(csrf())
                        .param("name", "")
                        .param("email", "bad")
                        .param("subject", "")
                        .param("message", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("contact"));
    }

    @Test
    @WithMockUser(username = "admin@lib.edu", roles = "ADMIN")
    void missingBookReturnsFriendly404() throws Exception {
        mockMvc.perform(get("/books/999999"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error"));
    }

    @Test
    void memberCanBorrowFromHttpEndpointAndRedirectToDashboard() throws Exception {
        mockMvc.perform(post("/books/" + book.getId() + "/borrow")
                        .with(user(memberA.email()).roles("USER"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));
    }

    @Test
    void disabledUserCannotAuthenticate() throws Exception {
        userService.updateUserStatus(memberA.id(), false, admin.email());

        mockMvc.perform(post("/login").with(csrf())
                        .param("email", memberA.email())
                        .param("password", "AlicePass1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));
    }
}
