package com.library.lms.controller;

import com.library.lms.dto.CatalogDtos.*;
import com.library.lms.security.UserPrincipal;
import com.library.lms.service.CatalogService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/categories")
    public ResponseEntity<List<CategoryDto>> listCategories() {
        return ResponseEntity.ok(catalogService.listCategories());
    }

    @PostMapping("/categories")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public ResponseEntity<CategoryDto> createCategory(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogService.createCategory(principal.getId(), request));
    }

    @GetMapping("/books")
    public ResponseEntity<List<BookDto>> listBooks(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "false") boolean availableOnly,
            @RequestParam(defaultValue = "true") boolean activeOnly) {
        return ResponseEntity.ok(catalogService.listBooks(categoryId, search, availableOnly, activeOnly));
    }

    @GetMapping("/books/{id}")
    public ResponseEntity<BookDto> getBook(@PathVariable Long id) {
        return ResponseEntity.ok(catalogService.getBook(id));
    }

    @PostMapping("/books")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public ResponseEntity<BookDto> createBook(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody BookRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogService.createBook(principal.getId(), request));
    }

    @PutMapping("/books/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public ResponseEntity<BookDto> updateBook(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody BookRequest request) {
        return ResponseEntity.ok(catalogService.updateBook(principal.getId(), id, request));
    }

    @PostMapping("/copies")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public ResponseEntity<BookCopyDto> addBookCopy(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody BookCopyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogService.addBookCopy(principal.getId(), request));
    }

    @PutMapping("/copies/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public ResponseEntity<BookCopyDto> updateBookCopy(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody BookCopyUpdateRequest request) {
        return ResponseEntity.ok(catalogService.updateBookCopy(principal.getId(), id, request));
    }
}
