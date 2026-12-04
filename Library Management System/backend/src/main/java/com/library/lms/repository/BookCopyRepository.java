package com.library.lms.repository;

import com.library.lms.entity.BookCopy;
import com.library.lms.enums.CopyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface BookCopyRepository extends JpaRepository<BookCopy, Long> {
    Optional<BookCopy> findByBarcodeIgnoreCase(String barcode);
    boolean existsByBarcodeIgnoreCase(String barcode);

    @Query("SELECT bc FROM BookCopy bc JOIN FETCH bc.book b WHERE b.id = :bookId ORDER BY bc.barcode ASC")
    List<BookCopy> findByBookIdWithBook(@Param("bookId") Long bookId);

    @Query("SELECT bc FROM BookCopy bc JOIN FETCH bc.book b ORDER BY bc.barcode ASC")
    List<BookCopy> findAllWithBook();

    Optional<BookCopy> findFirstByBookIdAndStatusOrderByIdAsc(Long bookId, CopyStatus status);
}
