package com.library.library_management.controller;

import com.library.library_management.entity.Category;
import com.library.library_management.enums.BorrowStatus;
import com.library.library_management.enums.MessageStatus;
import com.library.library_management.enums.ReservationStatus;
import com.library.library_management.service.BookService;
import com.library.library_management.service.BorrowService;
import com.library.library_management.service.CategoryService;
import com.library.library_management.service.ContactMessageService;
import com.library.library_management.service.FineService;
import com.library.library_management.service.ReservationService;
import com.library.library_management.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final BookService bookService;
    private final UserService userService;
    private final BorrowService borrowService;
    private final FineService fineService;
    private final ReservationService reservationService;
    private final ContactMessageService messageService;
    private final CategoryService categoryService;

    public AdminController(BookService bookService,
                           UserService userService,
                           BorrowService borrowService,
                           FineService fineService,
                           ReservationService reservationService,
                           ContactMessageService messageService,
                           CategoryService categoryService) {
        this.bookService = bookService;
        this.userService = userService;
        this.borrowService = borrowService;
        this.fineService = fineService;
        this.reservationService = reservationService;
        this.messageService = messageService;
        this.categoryService = categoryService;
    }

    @GetMapping
    public String dashboard(Model model, Authentication auth) {
        var books = bookService.getAllBooks();
        var borrowings = borrowService.getAllBorrowRecords();
        var reservations = reservationService.getAllReservations();
        var messages = messageService.getAllMessages();

        long activeLoansCount = borrowings.stream().filter(b -> b.getStatus() == BorrowStatus.ACTIVE).count();
        long openReservationsCount = reservations.stream()
                .filter(r -> r.getStatus() == ReservationStatus.PENDING
                        || r.getStatus() == ReservationStatus.READY_FOR_PICKUP)
                .count();
        long openMessagesCount = messages.stream()
                .filter(m -> m.getStatus() != MessageStatus.RESOLVED)
                .count();

        model.addAttribute("books", books);
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("borrowings", borrowings);
        model.addAttribute("activeLoansCount", activeLoansCount);
        model.addAttribute("fines", fineService.getAllFines());
        model.addAttribute("unpaidFineTotal", fineService.getAllUnpaidTotal());
        model.addAttribute("reservations", reservations);
        model.addAttribute("openReservationsCount", openReservationsCount);
        model.addAttribute("messages", messages);
        model.addAttribute("openMessagesCount", openMessagesCount);
        model.addAttribute("messageStatuses", MessageStatus.values());
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("category", new Category());
        model.addAttribute("currentAdminEmail", auth != null ? auth.getName() : "");
        model.addAttribute("today", LocalDate.now());
        return "admin/dashboard";
    }

    @GetMapping("/categories")
    public String categories(Model model) {
        populateCategoriesModel(model, new Category());
        return "admin/categories";
    }

    @PostMapping("/categories")
    public String addCategory(@Valid @ModelAttribute("category") Category category,
                              BindingResult result,
                              Model model,
                              RedirectAttributes redirect) {
        if (result.hasErrors()) {
            populateCategoriesModel(model, category);
            return "admin/categories";
        }
        try {
            categoryService.createCategory(category);
            redirect.addFlashAttribute("success", "Category added successfully.");
            return "redirect:/admin/categories";
        } catch (IllegalArgumentException ex) {
            result.rejectValue("name", "duplicate", ex.getMessage());
            populateCategoriesModel(model, category);
            return "admin/categories";
        }
    }

    @PostMapping("/categories/{id}/delete")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            categoryService.deleteCategory(id);
            redirect.addFlashAttribute("success", "Category deleted.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/categories";
    }

    @PostMapping("/borrowings/{id}/return")
    public String returnBook(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            var returned = borrowService.returnBook(id);
            redirect.addFlashAttribute("success",
                    "Book return processed for '" + returned.getBook().getTitle() + "'.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin#borrowings";
    }

    @PostMapping("/fines/{id}/paid")
    public String markPaid(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            fineService.markFineAsPaid(id);
            redirect.addFlashAttribute("success", "Fine marked as paid.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin#fines";
    }

    @PostMapping("/users/{id}/status")
    public String userStatus(@PathVariable Long id,
                             @RequestParam boolean enabled,
                             Authentication auth,
                             RedirectAttributes redirect) {
        try {
            userService.updateUserStatus(id, enabled, auth.getName());
            redirect.addFlashAttribute("success",
                    enabled ? "Member account enabled." : "Member account disabled.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin#members";
    }

    @PostMapping("/messages/{id}/reply")
    public String reply(@PathVariable Long id,
                        @RequestParam String reply,
                        RedirectAttributes redirect) {
        try {
            messageService.replyToMessage(id, reply);
            redirect.addFlashAttribute("success", "Reply saved and message marked resolved.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin#messages";
    }

    @PostMapping("/messages/{id}/status")
    public String messageStatus(@PathVariable Long id,
                                @RequestParam MessageStatus status,
                                RedirectAttributes redirect) {
        try {
            messageService.updateStatus(id, status);
            redirect.addFlashAttribute("success", "Message status updated.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin#messages";
    }

    private void populateCategoriesModel(Model model, Category category) {
        var categories = categoryService.getAllCategories();
        Map<Long, Long> bookCounts = new LinkedHashMap<>();
        for (Category c : categories) {
            bookCounts.put(c.getId(), (long) bookService.searchBooks(null, c.getId()).size());
        }
        model.addAttribute("categories", categories);
        model.addAttribute("categoryBookCounts", bookCounts);
        model.addAttribute("category", category);
    }
}
