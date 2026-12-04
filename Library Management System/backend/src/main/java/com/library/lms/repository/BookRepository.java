package com.library.lms.repository;

import com.library.lms.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {
    boolean existsByIsbnIgnoreCase(String isbn);

    @Query("""
        SELECT DISTINCT b FROM Book b
        JOIN FETCH b.category c
        WHERE (:activeOnly = false OR b.active = true)
          AND (:categoryId IS NULL OR c.id = :categoryId)
          AND (:search IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(b.author) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(b.isbn) LIKE LOWER(CONCAT('%', :search, '%')))
        ORDER BY b.title ASC
        """)
    List<Book> searchBooks(
            @Param("categoryId") Long categoryId,
            @Param("search") String search,
            @Param("activeOnly") boolean activeOnly);
}
