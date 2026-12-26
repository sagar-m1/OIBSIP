package com.library.library_management.service;

import com.library.library_management.entity.Book;
import com.library.library_management.entity.Category;
import com.library.library_management.exception.ResourceNotFoundException;
import com.library.library_management.repository.BookRepository;
import com.library.library_management.repository.BorrowRecordRepository;
import com.library.library_management.repository.CategoryRepository;
import com.library.library_management.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.util.List;

@Service
public class BookService {
    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;
    private final BorrowRecordRepository borrowRecordRepository;
    private final ReservationRepository reservationRepository;

    public BookService(BookRepository bookRepository,
                       CategoryRepository categoryRepository,
                       BorrowRecordRepository borrowRecordRepository,
                       ReservationRepository reservationRepository) {
        this.bookRepository = bookRepository;
        this.categoryRepository = categoryRepository;
        this.borrowRecordRepository = borrowRecordRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional
    public Book addBook(Book book, Long categoryId) {
        if (categoryId == null) {
            throw new IllegalArgumentException("Please choose a category");
        }
        String isbn = requireText(book.getIsbn(), "ISBN is required");
        if (bookRepository.existsByIsbn(isbn)) {
            throw new IllegalArgumentException("Book with this ISBN already exists");
        }
        if (book.getTotalQuantity() == null || book.getTotalQuantity() < 1) {
            throw new IllegalArgumentException("Total quantity must be at least 1");
        }
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Selected category was not found"));

        book.setTitle(requireText(book.getTitle(), "Title is required"));
        book.setAuthor(requireText(book.getAuthor(), "Author is required"));
        book.setIsbn(isbn);
        book.setDescription(trimToNull(book.getDescription()));
        book.setCoverImageUrl(validateCoverUrl(book.getCoverImageUrl()));
        book.setCategory(category);
        book.setAvailableQuantity(book.getTotalQuantity());
        return bookRepository.save(book);
    }

    @Transactional(readOnly = true)
    public List<Book> getAllBooks() {
        return bookRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public Book getBookById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));
    }

    @Transactional(readOnly = true)
    public List<Book> searchBooks(String keyword) {
        return searchBooks(keyword, null);
    }

    @Transactional(readOnly = true)
    public List<Book> searchBooks(String keyword, Long categoryId) {
        String term = trimToNull(keyword);
        return bookRepository.searchByKeywordAndCategory(term, categoryId);
    }

    @Transactional
    public Book updateBook(Long id, Book input, Long categoryId) {
        if (categoryId == null) {
            throw new IllegalArgumentException("Please choose a category");
        }
        Book current = bookRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));

        String isbn = requireText(input.getIsbn(), "ISBN is required");
        if (!current.getIsbn().equalsIgnoreCase(isbn) && bookRepository.existsByIsbn(isbn)) {
            throw new IllegalArgumentException("Another book already uses this ISBN");
        }
        if (input.getTotalQuantity() == null || input.getTotalQuantity() < 1) {
            throw new IllegalArgumentException("Total quantity must be at least 1");
        }
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Selected category was not found"));

        int allocatedCopies = current.getTotalQuantity() - current.getAvailableQuantity();
        if (input.getTotalQuantity() < allocatedCopies) {
            throw new IllegalArgumentException("Total quantity cannot be less than currently borrowed/reserved copies ("
                    + allocatedCopies + ")");
        }

        current.setTitle(requireText(input.getTitle(), "Title is required"));
        current.setAuthor(requireText(input.getAuthor(), "Author is required"));
        current.setIsbn(isbn);
        current.setDescription(trimToNull(input.getDescription()));
        current.setCoverImageUrl(validateCoverUrl(input.getCoverImageUrl()));
        current.setCategory(category);
        current.setTotalQuantity(input.getTotalQuantity());
        current.setAvailableQuantity(input.getTotalQuantity() - allocatedCopies);
        return bookRepository.save(current);
    }

    @Transactional
    public void deleteBook(Long id) {
        Book book = bookRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));
        if (!book.getAvailableQuantity().equals(book.getTotalQuantity())) {
            throw new IllegalStateException("Cannot delete a book with active borrowings or allocated reservations");
        }
        if (borrowRecordRepository.existsByBookId(id)) {
            throw new IllegalStateException("Cannot delete a book that has borrowing history records");
        }
        if (reservationRepository.existsByBookId(id)) {
            throw new IllegalStateException("Cannot delete a book that has reservation records");
        }
        bookRepository.delete(book);
    }

    private String validateCoverUrl(String rawUrl) {
        String url = trimToNull(rawUrl);
        if (url == null) {
            return null;
        }
        if (url.startsWith("/")) {
            return url;
        }
        try {
            URI uri = URI.create(url);
            String scheme = uri.getScheme();
            if (scheme == null || (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https"))) {
                throw new IllegalArgumentException("Cover image URL must start with http://, https://, or /");
            }
            return url;
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Please enter a valid cover image URL (http:// or https://)");
        }
    }

    private String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
