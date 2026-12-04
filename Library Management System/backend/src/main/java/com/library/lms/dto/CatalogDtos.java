package com.library.lms.dto;

import com.library.lms.enums.CopyCondition;
import com.library.lms.enums.CopyStatus;
import jakarta.validation.constraints.*;
import java.util.List;

public class CatalogDtos {

    public record CategoryDto(
            Long id,
            String name,
            String code,
            String description,
            Boolean active
    ) {}

    public record CategoryRequest(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Size(max = 30) String code,
            String description,
            Boolean active
    ) {}

    public record BookCopyDto(
            Long id,
            Long bookId,
            String bookTitle,
            String isbn,
            String barcode,
            CopyCondition conditionStatus,
            CopyStatus status,
            String rackCode
    ) {}

    public record BookCopyRequest(
            @NotNull Long bookId,
            @NotBlank @Size(max = 40) String barcode,
            CopyCondition conditionStatus,
            @NotBlank @Size(max = 40) String rackCode
    ) {}

    public record BookCopyUpdateRequest(
            @NotNull CopyCondition conditionStatus,
            @NotNull CopyStatus status,
            @NotBlank @Size(max = 40) String rackCode
    ) {}

    public record BookDto(
            Long id,
            String isbn,
            String title,
            String subtitle,
            String author,
            String publisher,
            Integer publicationYear,
            String language,
            String edition,
            String shelfLocation,
            String description,
            Long categoryId,
            String categoryName,
            Boolean active,
            int totalCopies,
            int availableCopies,
            long pendingReservations,
            List<BookCopyDto> copies
    ) {}

    public record BookRequest(
            @NotBlank @Size(max = 30) String isbn,
            @NotBlank @Size(max = 200) String title,
            @Size(max = 200) String subtitle,
            @NotBlank @Size(max = 160) String author,
            @Size(max = 120) String publisher,
            @Min(1400) @Max(2100) Integer publicationYear,
            @Size(max = 50) String language,
            @Size(max = 50) String edition,
            @NotBlank @Size(max = 60) String shelfLocation,
            String description,
            @NotNull Long categoryId,
            @Min(0) @Max(20) Integer initialCopies,
            Boolean active
    ) {}
}
