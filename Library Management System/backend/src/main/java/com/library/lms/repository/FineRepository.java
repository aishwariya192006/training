package com.library.lms.repository;

import com.library.lms.entity.Fine;
import com.library.lms.enums.FineStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface FineRepository extends JpaRepository<Fine, Long> {

    @Query("SELECT f FROM Fine f JOIN FETCH f.borrowRecord br JOIN FETCH br.bookCopy bc JOIN FETCH bc.book JOIN FETCH f.member WHERE f.member.id = :memberId ORDER BY f.createdAt DESC")
    List<Fine> findByMemberIdWithDetails(@Param("memberId") Long memberId);

    @Query("SELECT f FROM Fine f JOIN FETCH f.borrowRecord br JOIN FETCH br.bookCopy bc JOIN FETCH bc.book JOIN FETCH f.member ORDER BY f.createdAt DESC")
    List<Fine> findAllWithDetails();

    Optional<Fine> findByBorrowRecordId(Long borrowRecordId);

    long countByMemberIdAndStatus(Long memberId, FineStatus status);
}
