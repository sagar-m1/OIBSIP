package com.library.library_management.controller;

import com.library.library_management.dto.RegisterRequest;
import com.library.library_management.dto.UserResponse;
import com.library.library_management.entity.ContactMessage;
import com.library.library_management.entity.User;
import com.library.library_management.enums.BorrowStatus;
import com.library.library_management.enums.Role;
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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
public class PageController {
    private final UserService userService;
    private final BookService bookService;
    private final CategoryService categoryService;
    private final BorrowService borrowService;
    private final ReservationService reservationService;
    private final FineService fineService;
    private final ContactMessageService contactMessageService;

    public PageController(UserService userService,
                          BookService bookService,
                          CategoryService categoryService,
                          BorrowService borrowService,
                          ReservationService reservationService,
                          FineService fineService,
                          ContactMessageService contactMessageService) {
        this.userService = userService;
        this.bookService = bookService;
        this.categoryService = categoryService;
        this.borrowService = borrowService;
        this.reservationService = reservationService;
        this.fineService = fineService;
        this.contactMessageService = contactMessageService;
    }

    @GetMapping("/")
    public String home(Model model) {
        var allBooks = bookService.getAllBooks();
        model.addAttribute("books", allBooks.stream().limit(6).toList());
        model.addAttribute("totalBooks", allBooks.size());
        model.addAttribute("totalCategories", categoryService.getAllCategories().size());
        model.addAttribute("maxActiveBooks", borrowService.getMaxActiveBooks());
        model.addAttribute("borrowDays", borrowService.getBorrowDays());
        return "index";
    }

    @GetMapping("/login")
    public String login(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getPrincipal())) {
            return "redirect:/dashboard";
        }
        return "login";
    }

    @GetMapping("/register")
    public String register(Model model, Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getPrincipal())) {
            return "redirect:/dashboard";
        }
        model.addAttribute("registerRequest", new RegisterRequest("", "", ""));
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("registerRequest") RegisterRequest request,
                               BindingResult result,
                               RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "register";
        }
        try {
            UserResponse created = userService.registerUser(request);
            if (created.role() == Role.ADMIN) {
                redirect.addFlashAttribute("success",
                        "Administrator account created. Please sign in with your email and password.");
            } else {
                redirect.addFlashAttribute("success",
                        "Account created successfully. Please sign in to browse and borrow books.");
            }
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            result.rejectValue("email", "duplicate", ex.getMessage());
            return "register";
        }
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        User user = userService.getUserEntityByEmail(authentication.getName());
        if (user.getRole() == Role.ADMIN) {
            return "redirect:/admin";
        }
        var allBorrowings = borrowService.getUserBorrowRecords(user.getId());
        var activeBorrowings = borrowService.getActiveBorrowings(user.getId());
        var returnedBorrowings = allBorrowings.stream()
                .filter(b -> b.getStatus() == BorrowStatus.RETURNED)
                .toList();

        model.addAttribute("user", user);
        model.addAttribute("activeBorrowings", activeBorrowings);
        model.addAttribute("returnedBorrowings", returnedBorrowings);
        model.addAttribute("borrowings", allBorrowings);
        model.addAttribute("reservations", reservationService.getUserReservations(user.getId()));
        model.addAttribute("fines", fineService.getUserFines(user.getId()));
        model.addAttribute("unpaidFineTotal", fineService.getUserUnpaidTotal(user.getId()));
        model.addAttribute("maxActiveBooks", borrowService.getMaxActiveBooks());
        model.addAttribute("finePerDay", borrowService.getFinePerDay());
        model.addAttribute("today", LocalDate.now());
        return "dashboard";
    }

    @GetMapping("/contact")
    public String contact(Model model) {
        model.addAttribute("contactMessage", new ContactMessage());
        return "contact";
    }

    @PostMapping("/contact")
    public String submitContact(@Valid @ModelAttribute("contactMessage") ContactMessage contactMessage,
                                BindingResult result,
                                RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "contact";
        }
        contactMessageService.submitMessage(contactMessage);
        redirect.addFlashAttribute("success",
                "Thank you for reaching out. Your message has been received by the library team.");
        return "redirect:/contact";
    }

    @GetMapping("/access-denied")
    public String denied() {
        return "access-denied";
    }
}
