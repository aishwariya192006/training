package com.library.lms.service;

import com.library.lms.dto.AnalyticsDtos.*;
import com.library.lms.entity.*;
import com.library.lms.enums.*;
import com.library.lms.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class AnalyticsService {

    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;
    private final BorrowRecordRepository borrowRecordRepository;
    private final FineRepository fineRepository;
    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    public AnalyticsService(
            BookRepository bookRepository,
            BookCopyRepository bookCopyRepository,
            BorrowRecordRepository borrowRecordRepository,
            FineRepository fineRepository,
            ReservationRepository reservationRepository,
            UserRepository userRepository,
            CategoryRepository categoryRepository) {
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.borrowRecordRepository = borrowRecordRepository;
        this.fineRepository = fineRepository;
        this.reservationRepository = reservationRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public LibraryDashboardDto getDashboard() {
        List<Book> books = bookRepository.searchBooks(null, null, false);
        List<BookCopy> copies = bookCopyRepository.findAllWithBook();
        List<BorrowRecord> loans = borrowRecordRepository.findAllFilteredWithDetails(null);
        List<Fine> fines = fineRepository.findAllWithDetails();
        List<Reservation> reservations = reservationRepository.findAllWithDetails();

        Map<CopyStatus, Long> copyCounts = new EnumMap<>(CopyStatus.class);
        for (CopyStatus s : CopyStatus.values()) {
            copyCounts.put(s, 0L);
        }
        Map<Long, Long> copyPerCategory = new HashMap<>();
        for (BookCopy bc : copies) {
            copyCounts.merge(bc.getStatus(), 1L, Long::sum);
            copyPerCategory.merge(bc.getBook().getCategory().getId(), 1L, Long::sum);
        }

        Map<Long, Long> booksPerCategory = new HashMap<>();
        for (Book b : books) {
            booksPerCategory.merge(b.getCategory().getId(), 1L, Long::sum);
        }

        List<CategoryBookCountDto> catBreakdown = categoryRepository.findByActiveTrueOrderByNameAsc().stream()
                .map(c -> new CategoryBookCountDto(
                        c.getName(),
                        booksPerCategory.getOrDefault(c.getId(), 0L),
                        copyPerCategory.getOrDefault(c.getId(), 0L)))
                .toList();

        List<CopyStatusCountDto> statusBreakdown = copyCounts.entrySet().stream()
                .map(e -> new CopyStatusCountDto(e.getKey().name(), e.getValue()))
                .toList();

        long activeLoans = loans.stream().filter(l -> l.getStatus() != LoanStatus.RETURNED).count();
        long overdueLoans = loans.stream().filter(l -> l.getStatus() == LoanStatus.OVERDUE).count();
        long pendingRes = reservations.stream()
                .filter(r -> r.getStatus() == ReservationStatus.PENDING || r.getStatus() == ReservationStatus.READY_FOR_PICKUP)
                .count();
        BigDecimal unpaidFines = fines.stream()
                .filter(f -> f.getStatus() == FineStatus.UNPAID)
                .map(Fine::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        return new LibraryDashboardDto(
                books.size(),
                copies.size(),
                copyCounts.getOrDefault(CopyStatus.AVAILABLE, 0L),
                activeLoans,
                overdueLoans,
                pendingRes,
                unpaidFines,
                userRepository.count(),
                catBreakdown,
                statusBreakdown);
    }
}
