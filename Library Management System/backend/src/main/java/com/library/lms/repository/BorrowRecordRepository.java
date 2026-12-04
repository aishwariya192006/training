package com.library.lms.repository;

import com.library.lms.entity.BorrowRecord;
import com.library.lms.enums.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {

    @Query("""
        SELECT br FROM BorrowRecord br
        JOIN FETCH br.bookCopy bc
        JOIN FETCH bc.book b
        JOIN FETCH br.member m
        LEFT JOIN FETCH br.issuedBy ib
        WHERE br.member.id = :memberId
        ORDER BY br.borrowedAt DESC
        """)
    List<BorrowRecord> findByMemberIdWithDetails(@Param("memberId") Long memberId);

    @Query("""
        SELECT br FROM BorrowRecord br
        JOIN FETCH br.bookCopy bc
        JOIN FETCH bc.book b
        JOIN FETCH br.member m
        LEFT JOIN FETCH br.issuedBy ib
        WHERE (:status IS NULL OR br.status = :status)
        ORDER BY br.borrowedAt DESC
        """)
    List<BorrowRecord> findAllFilteredWithDetails(@Param("status") LoanStatus status);

    @Query("""
        SELECT br FROM BorrowRecord br
        JOIN FETCH br.bookCopy bc
        JOIN FETCH bc.book b
        JOIN FETCH br.member m
        WHERE br.id = :id
        """)
    Optional<BorrowRecord> findByIdWithDetails(@Param("id") Long id);

    long countByMemberIdAndStatusIn(Long memberId, Collection<LoanStatus> statuses);

    List<BorrowRecord> findByStatusAndDueAtBefore(LoanStatus status, LocalDateTime cutoff);
}
