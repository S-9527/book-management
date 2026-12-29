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

    public static BookView from(com.example.library.domain.model.Book b) {
        return new BookView(b.getId(), b.getIsbn(), b.getTitle(), b.getAuthor(), b.getPublisher(),
                b.getPublishDate(), b.getCategoryId(), b.getCategoryName(), b.getPrice(),
                b.getTotalCopies(), b.getAvailableCopies(), b.getDescription(), b.getCoverColor(),
                b.getCreatedAt(), b.getUpdatedAt());
    }
}
