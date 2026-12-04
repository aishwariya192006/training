package com.library.lms.service;

import com.library.lms.dto.CirculationDtos.ReservationDto;
import com.library.lms.entity.Book;
import com.library.lms.entity.BookCopy;
import com.library.lms.entity.Reservation;
import com.library.lms.entity.User;
import com.library.lms.enums.CopyStatus;
import com.library.lms.enums.ReservationStatus;
import com.library.lms.exception.BusinessRuleException;
import com.library.lms.exception.ResourceNotFoundException;
import com.library.lms.repository.BookCopyRepository;
import com.library.lms.repository.BookRepository;
import com.library.lms.repository.ReservationRepository;
import com.library.lms.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    public ReservationService(
            ReservationRepository reservationRepository,
            BookRepository bookRepository,
            BookCopyRepository bookCopyRepository,
            UserRepository userRepository,
            AuditLogService auditLogService) {
        this.reservationRepository = reservationRepository;
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public ReservationDto createReservation(Long memberId, Long bookId) {
        User member = userRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found"));
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + bookId));

        if (bookCopyRepository.findFirstByBookIdAndStatusOrderByIdAsc(bookId, CopyStatus.AVAILABLE).isPresent()) {
            throw new BusinessRuleException("A copy is currently available on shelf (" + book.getShelfLocation() + "); borrow directly instead of reserving");
        }
        if (reservationRepository.existsByBookIdAndMemberIdAndStatusIn(
                bookId, memberId, List.of(ReservationStatus.PENDING, ReservationStatus.READY_FOR_PICKUP))) {
            throw new BusinessRuleException("You already have an active reservation for this title");
        }

        Reservation reservation = new Reservation();
        reservation.setBook(book);
        reservation.setMember(member);
        reservation.setStatus(ReservationStatus.PENDING);
        Reservation saved = reservationRepository.save(reservation);

        auditLogService.log(memberId, "RESERVATION_PLACED", "RESERVATION", saved.getId(),
                "Reserved '" + book.getTitle() + "' by " + member.getMembershipCode());
        return toDto(saved);
    }

    @Transactional
    public ReservationDto cancelReservation(Long actorId, boolean isStaff, Long reservationId) {
        Reservation res = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found: " + reservationId));
        if (!isStaff && !res.getMember().getId().equals(actorId)) {
            throw new BusinessRuleException("You can only cancel your own reservations");
        }
        if (res.getStatus() == ReservationStatus.FULFILLED || res.getStatus() == ReservationStatus.CANCELLED) {
            throw new BusinessRuleException("Reservation is already " + res.getStatus());
        }
        if (res.getAssignedCopy() != null && res.getStatus() == ReservationStatus.READY_FOR_PICKUP) {
            BookCopy copy = res.getAssignedCopy();
            copy.setStatus(CopyStatus.AVAILABLE);
            bookCopyRepository.save(copy);
            res.setAssignedCopy(null);
        }
        res.setStatus(ReservationStatus.CANCELLED);
        Reservation saved = reservationRepository.save(res);
        auditLogService.log(actorId, "RESERVATION_CANCELLED", "RESERVATION", saved.getId(), "Cancelled reservation #" + saved.getId());
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<ReservationDto> listMyReservations(Long memberId) {
        return reservationRepository.findByMemberIdWithDetails(memberId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<ReservationDto> listAllReservations() {
        return reservationRepository.findAllWithDetails().stream().map(this::toDto).toList();
    }

    private ReservationDto toDto(Reservation r) {
        return new ReservationDto(
                r.getId(),
                r.getBook().getId(),
                r.getBook().getTitle(),
                r.getBook().getAuthor(),
                r.getMember().getId(),
                r.getMember().getFullName(),
                r.getMember().getMembershipCode(),
                r.getAssignedCopy() != null ? r.getAssignedCopy().getBarcode() : null,
                r.getStatus(),
                r.getRequestedAt(),
                r.getReadyAt(),
                r.getExpiresAt());
    }
}
