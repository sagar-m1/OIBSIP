package com.library.library_management.controller;

import com.library.library_management.entity.Book;
import com.library.library_management.entity.Reservation;
import com.library.library_management.entity.User;
import com.library.library_management.enums.ReservationStatus;
import com.library.library_management.service.BookService;
import com.library.library_management.service.BorrowService;
import com.library.library_management.service.CategoryService;
import com.library.library_management.service.ReservationService;
import com.library.library_management.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class BookController {
    private final BookService bookService;
    private final CategoryService categoryService;
    private final BorrowService borrowService;
    private final ReservationService reservationService;
    private final UserService userService;

    public BookController(BookService bookService,
                          CategoryService categoryService,
                          BorrowService borrowService,
                          ReservationService reservationService,
                          UserService userService) {
        this.bookService = bookService;
        this.categoryService = categoryService;
        this.borrowService = borrowService;
        this.reservationService = reservationService;
        this.userService = userService;
    }

    @GetMapping("/books")
    public String books(@RequestParam(required = false) String q,
                        @RequestParam(required = false) Long categoryId,
                        Model model) {
        model.addAttribute("books", bookService.searchBooks(q, categoryId));
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("q", q == null ? "" : q.trim());
        model.addAttribute("categoryId", categoryId);
        return "books";
    }

    @GetMapping("/books/{id}")
    public String detail(@PathVariable Long id, Authentication auth, Model model) {
        Book book = bookService.getBookById(id);
        model.addAttribute("book", book);
        model.addAttribute("borrowDays", borrowService.getBorrowDays());
        model.addAttribute("finePerDay", borrowService.getFinePerDay());
        model.addAttribute("pickupDays", reservationService.getPickupDays());

        if (isAuthenticated(auth)) {
            User user = userService.getUserEntityByEmail(auth.getName());
            model.addAttribute("alreadyBorrowed", borrowService.hasActiveBorrow(user.getId(), id));
            model.addAttribute("alreadyReserved", reservationService.hasActiveReservation(user.getId(), id));
            model.addAttribute("activeBorrowCount", borrowService.getActiveBorrowings(user.getId()).size());
            model.addAttribute("maxActiveBooks", borrowService.getMaxActiveBooks());
        }
        return "book-detail";
    }

    @PostMapping("/books/{id}/borrow")
    public String borrow(@PathVariable Long id, Authentication auth, RedirectAttributes redirect) {
        User user = userService.getUserEntityByEmail(auth.getName());
        try {
            var record = borrowService.issueBook(user.getId(), id);
            redirect.addFlashAttribute("success",
                    "Book borrowed successfully. Please return it by " + record.getDueDate() + ".");
            return "redirect:/dashboard";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/books/" + id;
        }
    }

    @PostMapping("/books/{id}/reserve")
    public String reserve(@PathVariable Long id, Authentication auth, RedirectAttributes redirect) {
        User user = userService.getUserEntityByEmail(auth.getName());
        try {
            Reservation reservation = reservationService.reserveBook(user.getId(), id);
            if (reservation.getStatus() == ReservationStatus.READY_FOR_PICKUP) {
                redirect.addFlashAttribute("success",
                        "A copy has been held for you. Borrow it from the book page within "
                                + reservationService.getPickupDays() + " days.");
            } else {
                redirect.addFlashAttribute("success",
                        "You have been added to the reservation queue. We will hold a copy when one is returned.");
            }
            return "redirect:/dashboard";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/books/" + id;
        }
    }

    @PostMapping("/reservations/{id}/cancel")
    public String cancelReservation(@PathVariable Long id, Authentication auth, RedirectAttributes redirect) {
        User user = userService.getUserEntityByEmail(auth.getName());
        boolean admin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        try {
            reservationService.cancelReservation(id, user.getId(), admin);
            redirect.addFlashAttribute("success", "Reservation cancelled.");
        } catch (AccessDeniedException ex) {
            throw ex;
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return admin ? "redirect:/admin#reservations" : "redirect:/dashboard";
    }

    @GetMapping("/admin/books/new")
    public String newBook(Model model) {
        model.addAttribute("book", new Book());
        populateBookForm(model, null, false, 0);
        return "admin/book-form";
    }

    @PostMapping("/admin/books")
    public String addBook(@Valid @ModelAttribute("book") Book book,
                          BindingResult result,
                          @RequestParam(required = false) Long categoryId,
                          Model model,
                          RedirectAttributes redirect) {
        if (categoryId == null) {
            result.rejectValue("category", "category.required", "Please choose a category.");
        }
        if (result.hasErrors()) {
            model.addAttribute("selectedCategoryId", categoryId);
            populateBookForm(model, null, false, 0);
            return "admin/book-form";
        }
        try {
            bookService.addBook(book, categoryId);
            redirect.addFlashAttribute("success", "Book added to the catalogue.");
            return "redirect:/admin#books";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("selectedCategoryId", categoryId);
            populateBookForm(model, null, false, 0);
            return "admin/book-form";
        }
    }

    @GetMapping("/admin/books/{id}/edit")
    public String editBook(@PathVariable Long id, Model model) {
        Book book = bookService.getBookById(id);
        int allocated = book.getTotalQuantity() - book.getAvailableQuantity();
        model.addAttribute("book", book);
        model.addAttribute("selectedCategoryId", book.getCategory() != null ? book.getCategory().getId() : null);
        populateBookForm(model, id, true, allocated);
        return "admin/book-form";
    }

    @PostMapping("/admin/books/{id}")
    public String updateBook(@PathVariable Long id,
                             @Valid @ModelAttribute("book") Book book,
                             BindingResult result,
                             @RequestParam(required = false) Long categoryId,
                             Model model,
                             RedirectAttributes redirect) {
        Book existing = bookService.getBookById(id);
        int allocated = existing.getTotalQuantity() - existing.getAvailableQuantity();

        if (categoryId == null) {
            result.rejectValue("category", "category.required", "Please choose a category.");
        }
        if (result.hasErrors()) {
            model.addAttribute("selectedCategoryId", categoryId);
            populateBookForm(model, id, true, allocated);
            return "admin/book-form";
        }
        try {
            bookService.updateBook(id, book, categoryId);
            redirect.addFlashAttribute("success", "Book details updated.");
            return "redirect:/admin#books";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("selectedCategoryId", categoryId);
            populateBookForm(model, id, true, allocated);
            return "admin/book-form";
        }
    }

    @PostMapping("/admin/books/{id}/delete")
    public String deleteBook(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            bookService.deleteBook(id);
            redirect.addFlashAttribute("success", "Book deleted from catalogue.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin#books";
    }

    private void populateBookForm(Model model, Long bookId, boolean editing, int allocatedCopies) {
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("editing", editing);
        model.addAttribute("bookId", bookId);
        model.addAttribute("allocatedCopies", allocatedCopies);
        model.addAttribute("formAction", editing ? "/admin/books/" + bookId : "/admin/books");
    }

    private boolean isAuthenticated(Authentication auth) {
        return auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal());
    }
}
