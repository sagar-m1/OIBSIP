package com.library.library_management.repository;

import com.library.library_management.entity.Book;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {
    Optional<Book> findByIsbn(String isbn);
    boolean existsByIsbn(String isbn);
    boolean existsByCategoryId(Long categoryId);
    List<Book> findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCaseOrIsbnContainingIgnoreCase(
            String title, String author, String isbn);
    List<Book> findByCategoryId(Long categoryId);
    List<Book> findByAvailableQuantityGreaterThan(Integer quantity);
    List<Book> findAllByOrderByCreatedAtDesc();

    @Query("""
            select b from Book b join fetch b.category c
            where (:categoryId is null or c.id = :categoryId)
              and (:term is null or lower(b.title) like lower(concat('%', :term, '%'))
                   or lower(b.author) like lower(concat('%', :term, '%'))
                   or lower(b.isbn) like lower(concat('%', :term, '%'))
                   or lower(c.name) like lower(concat('%', :term, '%')))
            order by b.createdAt desc, b.id desc
            """)
    List<Book> searchByKeywordAndCategory(@Param("term") String term, @Param("categoryId") Long categoryId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Book b where b.id = :id")
    Optional<Book> findByIdForUpdate(@Param("id") Long id);
}
