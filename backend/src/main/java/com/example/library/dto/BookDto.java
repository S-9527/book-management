package com.example.library.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record BookDto(
        Long id,
        String isbn,
        String title,
        String author,
        String publisher,
        LocalDate publishDate,
        Long categoryId,
        String categoryName,
        BigDecimal price,
        Integer totalCopies,
        Integer availableCopies,
        String description,
        String coverColor,
        Instant createdAt,
        Instant updatedAt
) {
}
