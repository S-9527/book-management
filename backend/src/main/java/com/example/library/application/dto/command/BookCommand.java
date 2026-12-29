package com.example.library.application.dto.command;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BookCommand(
        String isbn,
        String title,
        String author,
        String publisher,
        LocalDate publishDate,
        Long categoryId,
        BigDecimal price,
        Integer totalCopies,
        String description,
        String coverColor
) {
}
