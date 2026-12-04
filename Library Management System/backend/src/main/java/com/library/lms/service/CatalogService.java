package com.library.lms.service;

import com.library.lms.dto.CatalogDtos.*;
import com.library.lms.entity.Book;
import com.library.lms.entity.BookCopy;
import com.library.lms.entity.Category;
import com.library.lms.enums.CopyCondition;
import com.library.lms.enums.CopyStatus;
import com.library.lms.enums.ReservationStatus;
import com.library.lms.exception.DuplicateResourceException;
import com.library.lms.exception.ResourceNotFoundException;
import com.library.lms.repository.BookCopyRepository;
import com.library.lms.repository.BookRepository;
import com.library.lms.repository.CategoryRepository;
import com.library.lms.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CatalogService {

    private final CategoryRepository categoryRepository;
    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;
    private final ReservationRepository reservationRepository;
    private final AuditLogService auditLogService;

    public CatalogService(
            CategoryRepository categoryRepository,
            BookRepository bookRepository,
            BookCopyRepository bookCopyRepository,
            ReservationRepository reservationRepository,
            AuditLogService auditLogService) {
        this.categoryRepository = categoryRepository;
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.reservationRepository = reservationRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional(readOnly = true)
    public List<CategoryDto> listCategories() {
        return categoryRepository.findByActiveTrueOrderByNameAsc().stream()
                .map(c -> new CategoryDto(c.getId(), c.getName(), c.getCode(), c.getDescription(), c.getActive()))
                .toList();
    }

    @Transactional
    public CategoryDto createCategory(Long actorId, CategoryRequest request) {
        if (categoryRepository.existsByNameIgnoreCase(request.name().trim())) {
            throw new DuplicateResourceException("Category already exists: " + request.name());
        }
        String code = request.code().trim().toUpperCase();
        if (categoryRepository.existsByCodeIgnoreCase(code)) {
            throw new DuplicateResourceException("Category code already exists: " + code);
        }
        Category category = new Category();
        category.setName(request.name().trim());
        category.setCode(code);
        category.setDescription(request.description());
        category.setActive(request.active() == null || request.active());
        Category saved = categoryRepository.save(category);
        auditLogService.log(actorId, "CATEGORY_CREATED", "CATEGORY", saved.getId(), "Created category " + saved.getName());
        return new CategoryDto(saved.getId(), saved.getName(), saved.getCode(), saved.getDescription(), saved.getActive());
    }

    @Transactional(readOnly = true)
    public List<BookDto> listBooks(Long categoryId, String search, boolean availableOnly, boolean activeOnly) {
        String normalizedSearch = (search == null || search.isBlank()) ? null : search.trim();
        List<Book> books = bookRepository.searchBooks(categoryId, normalizedSearch, activeOnly);
        Map<Long, List<BookCopy>> copiesByBook = bookCopyRepository.findAllWithBook().stream()
                .collect(Collectors.groupingBy(bc -> bc.getBook().getId()));

        return books.stream()
                .map(b -> toBookDto(b, copiesByBook.getOrDefault(b.getId(), List.of())))
                .filter(dto -> !availableOnly || dto.availableCopies() > 0)
                .toList();
    }

    @Transactional(readOnly = true)
    public BookDto getBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + id));
        return toBookDto(book, bookCopyRepository.findByBookIdWithBook(id));
    }

    @Transactional
    public BookDto createBook(Long actorId, BookRequest request) {
        String isbn = request.isbn().trim();
        if (bookRepository.existsByIsbnIgnoreCase(isbn)) {
            throw new DuplicateResourceException("ISBN already exists: " + isbn);
        }
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + request.categoryId()));

        Book book = new Book();
        applyBookFields(book, request, category, isbn);
        Book saved = bookRepository.saveAndFlush(book);

        int initialCopies = request.initialCopies() != null ? request.initialCopies() : 1;
        for (int i = 1; i <= initialCopies; i++) {
            BookCopy copy = new BookCopy();
            copy.setBook(saved);
            copy.setBarcode(String.format("LIB-%d-%02d", saved.getId(), i));
            copy.setConditionStatus(CopyCondition.NEW);
            copy.setStatus(CopyStatus.AVAILABLE);
            copy.setRackCode("RACK-" + saved.getShelfLocation());
            bookCopyRepository.save(copy);
        }

        auditLogService.log(actorId, "BOOK_CREATED", "BOOK", saved.getId(),
                "Added '" + saved.getTitle() + "' with " + initialCopies + " physical copies");
        return getBook(saved.getId());
    }

    @Transactional
    public BookDto updateBook(Long actorId, Long id, BookRequest request) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + id));
        String isbn = request.isbn().trim();
        if (!book.getIsbn().equalsIgnoreCase(isbn) && bookRepository.existsByIsbnIgnoreCase(isbn)) {
            throw new DuplicateResourceException("ISBN already exists: " + isbn);
        }
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + request.categoryId()));
        applyBookFields(book, request, category, isbn);
        Book saved = bookRepository.save(book);
        auditLogService.log(actorId, "BOOK_UPDATED", "BOOK", saved.getId(), "Updated '" + saved.getTitle() + "'");
        return getBook(saved.getId());
    }

    @Transactional
    public BookCopyDto addBookCopy(Long actorId, BookCopyRequest request) {
        String barcode = request.barcode().trim().toUpperCase();
        if (bookCopyRepository.existsByBarcodeIgnoreCase(barcode)) {
            throw new DuplicateResourceException("Copy barcode already exists: " + barcode);
        }
        Book book = bookRepository.findById(request.bookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + request.bookId()));

        BookCopy copy = new BookCopy();
        copy.setBook(book);
        copy.setBarcode(barcode);
        copy.setConditionStatus(request.conditionStatus() != null ? request.conditionStatus() : CopyCondition.NEW);
        copy.setStatus(CopyStatus.AVAILABLE);
        copy.setRackCode(request.rackCode().trim().toUpperCase());
        BookCopy saved = bookCopyRepository.save(copy);

        auditLogService.log(actorId, "COPY_ADDED", "BOOK_COPY", saved.getId(),
                "Added copy " + saved.getBarcode() + " for '" + book.getTitle() + "'");
        return toCopyDto(saved);
    }

    @Transactional
    public BookCopyDto updateBookCopy(Long actorId, Long copyId, BookCopyUpdateRequest request) {
        BookCopy copy = bookCopyRepository.findById(copyId)
                .orElseThrow(() -> new ResourceNotFoundException("Book copy not found: " + copyId));
        copy.setConditionStatus(request.conditionStatus());
        copy.setStatus(request.status());
        copy.setRackCode(request.rackCode().trim().toUpperCase());
        BookCopy saved = bookCopyRepository.save(copy);
        auditLogService.log(actorId, "COPY_UPDATED", "BOOK_COPY", saved.getId(),
                "Updated copy " + saved.getBarcode() + " status=" + saved.getStatus());
        return toCopyDto(saved);
    }

    private void applyBookFields(Book book, BookRequest request, Category category, String isbn) {
        book.setIsbn(isbn);
        book.setTitle(request.title().trim());
        book.setSubtitle(request.subtitle());
        book.setAuthor(request.author().trim());
        book.setPublisher(request.publisher());
        book.setPublicationYear(request.publicationYear());
        book.setLanguage(request.language() != null && !request.language().isBlank() ? request.language().trim() : "English");
        book.setEdition(request.edition());
        book.setShelfLocation(request.shelfLocation().trim());
        book.setDescription(request.description());
        book.setCategory(category);
        book.setActive(request.active() == null || request.active());
    }

    private BookDto toBookDto(Book b, List<BookCopy> copies) {
        int total = copies.size();
        int available = (int) copies.stream().filter(c -> c.getStatus() == CopyStatus.AVAILABLE).count();
        long pendingRes = reservationRepository.countByBookIdAndStatusIn(
                b.getId(), List.of(ReservationStatus.PENDING, ReservationStatus.READY_FOR_PICKUP));
        return new BookDto(
                b.getId(),
                b.getIsbn(),
                b.getTitle(),
                b.getSubtitle(),
                b.getAuthor(),
                b.getPublisher(),
                b.getPublicationYear(),
                b.getLanguage(),
                b.getEdition(),
                b.getShelfLocation(),
                b.getDescription(),
                b.getCategory().getId(),
                b.getCategory().getName(),
                b.getActive(),
                total,
                available,
                pendingRes,
                copies.stream().map(this::toCopyDto).toList());
    }

    public BookCopyDto toCopyDto(BookCopy c) {
        return new BookCopyDto(
                c.getId(),
                c.getBook().getId(),
                c.getBook().getTitle(),
                c.getBook().getIsbn(),
                c.getBarcode(),
                c.getConditionStatus(),
                c.getStatus(),
                c.getRackCode());
    }
}
