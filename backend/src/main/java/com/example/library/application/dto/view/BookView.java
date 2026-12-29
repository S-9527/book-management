package com.example.library.application.dto.view;

import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookView {

    private Long id;
    private String isbn;
    private String title;
    private String author;
    private String publisher;
    private LocalDate publishDate;
    private Long categoryId;
    private String categoryName;
    private BigDecimal price;
    private Integer totalCopies;
    private Integer availableCopies;
    private String description;
    private String coverColor;
    private Instant createdAt;
    private Instant updatedAt;
}
