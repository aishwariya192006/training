package com.library.lms.repository;

import com.library.lms.entity.Reservation;
import com.library.lms.enums.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    @Query("SELECT r FROM Reservation r JOIN FETCH r.book b JOIN FETCH r.member m LEFT JOIN FETCH r.assignedCopy ac WHERE r.member.id = :memberId ORDER BY r.requestedAt DESC")
    List<Reservation> findByMemberIdWithDetails(@Param("memberId") Long memberId);

    @Query("SELECT r FROM Reservation r JOIN FETCH r.book b JOIN FETCH r.member m LEFT JOIN FETCH r.assignedCopy ac ORDER BY r.requestedAt DESC")
    List<Reservation> findAllWithDetails();

    Optional<Reservation> findFirstByBookIdAndStatusOrderByRequestedAtAsc(Long bookId, ReservationStatus status);

    boolean existsByBookIdAndMemberIdAndStatusIn(Long bookId, Long memberId, Collection<ReservationStatus> statuses);

    long countByBookIdAndStatusIn(Long bookId, Collection<ReservationStatus> statuses);
}
