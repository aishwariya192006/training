package com.library.lms.service;

import com.library.lms.dto.CirculationDtos.*;
import com.library.lms.entity.*;
import com.library.lms.enums.*;
import com.library.lms.exception.BusinessRuleException;
import com.library.lms.exception.ResourceNotFoundException;
import com.library.lms.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class CirculationService {

    private final BorrowRecordRepository borrowRecordRepository;
    private final BookCopyRepository bookCopyRepository;
    private final UserRepository userRepository;
    private final FineRepository fineRepository;
    private final ReservationRepository reservationRepository;
    private final FineCalculationService fineCalculationService;
    private final AuditLogService auditLogService;
    private final int maxRenewals;
    private final int renewalExtensionDays;

    public CirculationService(
            BorrowRecordRepository borrowRecordRepository,
            BookCopyRepository bookCopyRepository,
            UserRepository userRepository,
            FineRepository fineRepository,
            ReservationRepository reservationRepository,
            FineCalculationService fineCalculationService,
            AuditLogService auditLogService,
            @Value("${app.library.max-renewals:2}") int maxRenewals,
            @Value("${app.library.renewal-extension-days:7}") int renewalExtensionDays) {
        this.borrowRecordRepository = borrowRecordRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.userRepository = userRepository;
        this.fineRepository = fineRepository;
        this.reservationRepository = reservationRepository;
        this.fineCalculationService = fineCalculationService;
        this.auditLogService = auditLogService;
        this.maxRenewals = maxRenewals;
        this.renewalExtensionDays = renewalExtensionDays;
    }

    @Transactional
    public BorrowRecordDto issueLoan(Long issuerId, IssueLoanRequest request) {
        User member = userRepository.findById(request.memberId())
                .orElseThrow(() -> new ResourceNotFoundException("Member not found: " + request.memberId()));
        if (member.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new BusinessRuleException("Member account is suspended and cannot borrow books");
        }
        if (fineRepository.countByMemberIdAndStatus(member.getId(), FineStatus.UNPAID) > 0) {
            throw new BusinessRuleException("Member has unpaid overdue fines that must be settled before borrowing");
        }
        long activeCount = borrowRecordRepository.countByMemberIdAndStatusIn(
                member.getId(), List.of(LoanStatus.BORROWED, LoanStatus.OVERDUE));
        if (activeCount >= member.getMaxBorrowLimit()) {
            throw new BusinessRuleException("Member has reached borrow limit (" + member.getMaxBorrowLimit() + " active books)");
        }

        BookCopy copy = resolveCopyForIssue(request, member.getId());

        // Fulfill READY_FOR_PICKUP reservation if assigned to this member
        Reservation readyReservation = reservationRepository.findFirstByBookIdAndStatusOrderByRequestedAtAsc(
                copy.getBook().getId(), ReservationStatus.READY_FOR_PICKUP).orElse(null);
        if (readyReservation != null && readyReservation.getMember().getId().equals(member.getId())) {
            readyReservation.setStatus(ReservationStatus.FULFILLED);
            reservationRepository.save(readyReservation);
        }

        copy.setStatus(CopyStatus.BORROWED);
        bookCopyRepository.save(copy);

        User issuer = issuerId != null ? userRepository.findById(issuerId).orElse(null) : null;
        LocalDateTime now = LocalDateTime.now();

        BorrowRecord record = new BorrowRecord();
        record.setLoanCode("LN-TMP-" + UUID.randomUUID().toString().substring(0, 10));
        record.setBookCopy(copy);
        record.setMember(member);
        record.setIssuedBy(issuer);
        record.setBorrowedAt(now);
        record.setDueAt(now.plusDays(member.getLoanDaysAllowed()));
        record.setRenewalCount(0);
        record.setStatus(LoanStatus.BORROWED);
        record.setRemarks(request.remarks());

        BorrowRecord saved = borrowRecordRepository.saveAndFlush(record);
        saved.setLoanCode(String.format("LN-%d-%05d", LocalDate.now().getYear(), saved.getId()));
        saved = borrowRecordRepository.save(saved);

        auditLogService.log(issuerId != null ? issuerId : member.getId(), "LOAN_ISSUED", "BORROW_RECORD", saved.getId(),
                saved.getLoanCode() + " (" + copy.getBarcode() + ") -> " + member.getMembershipCode());
        return toLoanDto(saved);
    }

    @Transactional
    public BorrowRecordDto renewLoan(Long requesterId, boolean isStaff, Long loanId) {
        BorrowRecord record = borrowRecordRepository.findByIdWithDetails(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found: " + loanId));

        if (!isStaff && !record.getMember().getId().equals(requesterId)) {
            throw new BusinessRuleException("You can only renew your own loans");
        }
        if (record.getStatus() == LoanStatus.RETURNED) {
            throw new BusinessRuleException("Cannot renew a loan that has already been returned");
        }
        LocalDateTime now = LocalDateTime.now();
        if (record.getStatus() == LoanStatus.OVERDUE || record.getDueAt().isBefore(now)) {
            throw new BusinessRuleException("Overdue loans cannot be renewed; please return the book at the desk");
        }
        if (record.getRenewalCount() >= maxRenewals) {
            throw new BusinessRuleException("Maximum renewals (" + maxRenewals + ") reached for this loan");
        }
        long waiting = reservationRepository.countByBookIdAndStatusIn(
                record.getBookCopy().getBook().getId(), List.of(ReservationStatus.PENDING));
        if (waiting > 0) {
            throw new BusinessRuleException("Cannot renew because another member has an active hold reservation");
        }

        record.setDueAt(record.getDueAt().plusDays(renewalExtensionDays));
        record.setRenewalCount(record.getRenewalCount() + 1);
        BorrowRecord saved = borrowRecordRepository.save(record);

        auditLogService.log(requesterId, "LOAN_RENEWED", "BORROW_RECORD", saved.getId(),
                saved.getLoanCode() + " extended by " + renewalExtensionDays + " days");
        return toLoanDto(saved);
    }

    @Transactional
    public BorrowRecordDto returnLoan(Long actorId, Long loanId, ReturnLoanRequest request) {
        BorrowRecord record = borrowRecordRepository.findByIdWithDetails(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found: " + loanId));
        if (record.getStatus() == LoanStatus.RETURNED) {
            throw new BusinessRuleException("This loan has already been returned");
        }

        LocalDateTime now = LocalDateTime.now();
        record.setReturnedAt(now);
        record.setStatus(LoanStatus.RETURNED);
        if (request != null && request.remarks() != null && !request.remarks().isBlank()) {
            record.setRemarks(request.remarks().trim());
        }
        BorrowRecord saved = borrowRecordRepository.save(record);

        BookCopy copy = record.getBookCopy();
        if (request != null && request.conditionOnReturn() != null) {
            copy.setConditionStatus(request.conditionOnReturn());
        }

        if (copy.getConditionStatus() == CopyCondition.DAMAGED) {
            copy.setStatus(CopyStatus.MAINTENANCE);
        } else {
            Reservation nextHold = reservationRepository.findFirstByBookIdAndStatusOrderByRequestedAtAsc(
                    copy.getBook().getId(), ReservationStatus.PENDING).orElse(null);
            if (nextHold != null) {
                copy.setStatus(CopyStatus.RESERVED);
                nextHold.setAssignedCopy(copy);
                nextHold.setStatus(ReservationStatus.READY_FOR_PICKUP);
                nextHold.setReadyAt(now);
                nextHold.setExpiresAt(now.plusDays(3));
                reservationRepository.save(nextHold);
            } else {
                copy.setStatus(CopyStatus.AVAILABLE);
            }
        }
        bookCopyRepository.save(copy);

        long daysOverdue = fineCalculationService.calculateDaysOverdue(record.getDueAt(), now);
        if (daysOverdue > 0) {
            Fine fine = new Fine();
            fine.setBorrowRecord(saved);
            fine.setMember(saved.getMember());
            fine.setDaysOverdue((int) daysOverdue);
            fine.setDailyRate(fineCalculationService.getDailyFineRate());
            fine.setAmount(fineCalculationService.calculateFineAmount(daysOverdue));
            fine.setStatus(FineStatus.UNPAID);
            fine.setNotes("Late return of " + copy.getBook().getTitle() + " (" + daysOverdue + " days overdue)");
            fineRepository.save(fine);
        }

        auditLogService.log(actorId, "LOAN_RETURNED", "BORROW_RECORD", saved.getId(),
                saved.getLoanCode() + " returned, daysOverdue=" + daysOverdue);
        return toLoanDto(saved);
    }

    @Transactional
    public int syncOverdueLoans(Long actorId) {
        List<BorrowRecord> overdue = borrowRecordRepository.findByStatusAndDueAtBefore(LoanStatus.BORROWED, LocalDateTime.now());
        for (BorrowRecord br : overdue) {
            br.setStatus(LoanStatus.OVERDUE);
            borrowRecordRepository.save(br);
        }
        if (!overdue.isEmpty()) {
            auditLogService.log(actorId, "OVERDUE_SYNC", "SYSTEM", null, "Flagged " + overdue.size() + " loans as OVERDUE");
        }
        return overdue.size();
    }

    @Transactional(readOnly = true)
    public List<BorrowRecordDto> listMyLoans(Long memberId) {
        return borrowRecordRepository.findByMemberIdWithDetails(memberId).stream()
                .map(this::toLoanDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BorrowRecordDto> listAllLoans(LoanStatus status) {
        return borrowRecordRepository.findAllFilteredWithDetails(status).stream()
                .map(this::toLoanDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<FineDto> listMyFines(Long memberId) {
        return fineRepository.findByMemberIdWithDetails(memberId).stream().map(this::toFineDto).toList();
    }

    @Transactional(readOnly = true)
    public List<FineDto> listAllFines() {
        return fineRepository.findAllWithDetails().stream().map(this::toFineDto).toList();
    }

    @Transactional
    public FineDto payFine(Long actorId, boolean isStaff, Long fineId) {
        Fine fine = fineRepository.findById(fineId)
                .orElseThrow(() -> new ResourceNotFoundException("Fine not found: " + fineId));
        if (!isStaff && !fine.getMember().getId().equals(actorId)) {
            throw new BusinessRuleException("You can only pay your own fines");
        }
        if (fine.getStatus() != FineStatus.UNPAID) {
            throw new BusinessRuleException("Fine is already " + fine.getStatus());
        }
        fine.setStatus(FineStatus.PAID);
        fine.setPaidAt(LocalDateTime.now());
        Fine saved = fineRepository.save(fine);
        auditLogService.log(actorId, "FINE_PAID", "FINE", saved.getId(), "Paid fine " + saved.getAmount());
        return toFineDto(saved);
    }

    @Transactional
    public FineDto waiveFine(Long staffId, Long fineId, FineActionRequest request) {
        Fine fine = fineRepository.findById(fineId)
                .orElseThrow(() -> new ResourceNotFoundException("Fine not found: " + fineId));
        if (fine.getStatus() != FineStatus.UNPAID) {
            throw new BusinessRuleException("Fine is already " + fine.getStatus());
        }
        User staff = userRepository.findById(staffId).orElse(null);
        fine.setStatus(FineStatus.WAIVED);
        fine.setWaivedBy(staff);
        if (request != null && request.notes() != null && !request.notes().isBlank()) {
            fine.setNotes(request.notes().trim());
        }
        Fine saved = fineRepository.save(fine);
        auditLogService.log(staffId, "FINE_WAIVED", "FINE", saved.getId(), "Waived fine " + saved.getAmount());
        return toFineDto(saved);
    }

    private BookCopy resolveCopyForIssue(IssueLoanRequest request, Long memberId) {
        if (request.bookCopyId() != null) {
            BookCopy copy = bookCopyRepository.findById(request.bookCopyId())
                    .orElseThrow(() -> new ResourceNotFoundException("Book copy not found: " + request.bookCopyId()));
            if (copy.getStatus() == CopyStatus.AVAILABLE) {
                return copy;
            }
            if (copy.getStatus() == CopyStatus.RESERVED) {
                Reservation hold = reservationRepository.findFirstByBookIdAndStatusOrderByRequestedAtAsc(
                        copy.getBook().getId(), ReservationStatus.READY_FOR_PICKUP).orElse(null);
                if (hold != null && hold.getMember().getId().equals(memberId)) {
                    return copy;
                }
            }
            throw new BusinessRuleException("Book copy " + copy.getBarcode() + " is not available (status: " + copy.getStatus() + ")");
        }
        if (request.bookId() == null) {
            throw new BusinessRuleException("Either bookId or bookCopyId must be provided");
        }
        // Check if member has READY_FOR_PICKUP copy reserved for them first
        Reservation hold = reservationRepository.findFirstByBookIdAndStatusOrderByRequestedAtAsc(
                request.bookId(), ReservationStatus.READY_FOR_PICKUP).orElse(null);
        if (hold != null && hold.getMember().getId().equals(memberId) && hold.getAssignedCopy() != null) {
            return hold.getAssignedCopy();
        }
        return bookCopyRepository.findFirstByBookIdAndStatusOrderByIdAsc(request.bookId(), CopyStatus.AVAILABLE)
                .orElseThrow(() -> new BusinessRuleException("No physical copies currently available for this book; place a reservation instead"));
    }

    private BorrowRecordDto toLoanDto(BorrowRecord br) {
        LocalDateTime ref = br.getReturnedAt() != null ? br.getReturnedAt() : LocalDateTime.now();
        long daysOverdue = fineCalculationService.calculateDaysOverdue(br.getDueAt(), ref);
        Fine existingFine = fineRepository.findByBorrowRecordId(br.getId()).orElse(null);
        BigDecimal fineAmount = existingFine != null
                ? existingFine.getAmount()
                : fineCalculationService.calculateFineAmount(daysOverdue);

        return new BorrowRecordDto(
                br.getId(),
                br.getLoanCode(),
                br.getBookCopy().getBook().getId(),
                br.getBookCopy().getBook().getTitle(),
                br.getBookCopy().getBook().getAuthor(),
                br.getBookCopy().getId(),
                br.getBookCopy().getBarcode(),
                br.getMember().getId(),
                br.getMember().getFullName(),
                br.getMember().getMembershipCode(),
                br.getIssuedBy() != null ? br.getIssuedBy().getFullName() : "Self-Service",
                br.getBorrowedAt(),
                br.getDueAt(),
                br.getReturnedAt(),
                br.getRenewalCount(),
                br.getStatus(),
                daysOverdue,
                fineAmount,
                br.getRemarks());
    }

    private FineDto toFineDto(Fine f) {
        return new FineDto(
                f.getId(),
                f.getBorrowRecord().getId(),
                f.getBorrowRecord().getLoanCode(),
                f.getBorrowRecord().getBookCopy().getBook().getTitle(),
                f.getMember().getId(),
                f.getMember().getFullName(),
                f.getMember().getMembershipCode(),
                f.getDaysOverdue(),
                f.getDailyRate(),
                f.getAmount(),
                f.getStatus(),
                f.getPaidAt(),
                f.getWaivedBy() != null ? f.getWaivedBy().getFullName() : null,
                f.getNotes(),
                f.getCreatedAt());
    }
}
