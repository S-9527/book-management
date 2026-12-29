package com.example.library.domain.model;

import com.example.library.domain.exception.DomainException;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Getter
@Setter(lombok.AccessLevel.PRIVATE)
@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
@AllArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public class Book {

    public static final String DEFAULT_COVER_COLOR = "#2563eb";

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

    public static Book create(String isbn, String title, String author, String publisher,
                              java.time.LocalDate publishDate, Long categoryId, java.math.BigDecimal price,
                              Integer totalCopies, String description, String coverColor) {
        Book book = new Book();
        book.changeDetails(isbn, title, author, publisher, publishDate, categoryId,
                price, totalCopies, description, coverColor);
        book.setAvailableCopies(book.getTotalCopies());
        return book;
    }

    public void changeDetails(String isbn, String title, String author, String publisher,
                              LocalDate publishDate, Long categoryId, BigDecimal price,
                              Integer totalCopies, String description, String coverColor) {
        String normalizedIsbn = requireText(isbn, "ISBN");
        String normalizedTitle = requireText(title, "书名");
        String normalizedAuthor = requireText(author, "作者");
        if (categoryId == null) {
            throw new DomainException("请选择图书分类");
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new DomainException("价格不能为负数");
        }
        if (totalCopies == null || totalCopies < 0) {
            throw new DomainException("馆藏数量不能为负数");
        }
        int borrowed = borrowedCopies();
        if (totalCopies < borrowed) {
            throw new DomainException("馆藏数量不能小于当前借出数量（" + borrowed + " 本）");
        }
        this.isbn = normalizedIsbn;
        this.title = normalizedTitle;
        this.author = normalizedAuthor;
        this.publisher = publisher;
        this.publishDate = publishDate;
        this.categoryId = categoryId;
        this.price = price;
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies - borrowed;
        this.description = description;
        this.coverColor = coverColor == null || coverColor.isBlank() ? DEFAULT_COVER_COLOR : coverColor;
        this.updatedAt = Instant.now();
    }

    public void borrowOne(Instant now) {
        if (availableCopies == null || availableCopies <= 0) {
            throw new DomainException("该图书库存不足，无法借阅");
        }
        this.availableCopies -= 1;
        this.updatedAt = now;
    }

    public void returnOne(Instant now) {
        if (totalCopies != null && availableCopies != null && availableCopies >= totalCopies) {
            throw new DomainException("归还数量超过馆藏总数");
        }
        this.availableCopies = (availableCopies == null ? 0 : availableCopies) + 1;
        this.updatedAt = now;
    }

    public void ensureCanDelete(long activeBorrowCount, long totalBorrowCount) {
        if (activeBorrowCount > 0) {
            throw new DomainException("该图书有未归还的借阅记录，无法删除");
        }
        if (totalBorrowCount > 0) {
            throw new DomainException("该图书存在历史借阅记录，无法删除");
        }
    }

    public int borrowedCopies() {
        return (totalCopies == null ? 0 : totalCopies) - (availableCopies == null ? 0 : availableCopies);
    }

    public boolean isAvailable() {
        return availableCopies != null && availableCopies > 0;
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new DomainException(fieldName + " 不能为空");
        }
        return value.trim();
    }

    public static Book reconstitute(Long id, String isbn, String title, String author, String publisher, java.time.LocalDate publishDate, Long categoryId, String categoryName, java.math.BigDecimal price, Integer totalCopies, Integer availableCopies, String description, String coverColor, java.time.Instant createdAt, java.time.Instant updatedAt) {
        Book o = new Book();
        o.id = id;
        o.isbn = isbn;
        o.title = title;
        o.author = author;
        o.publisher = publisher;
        o.publishDate = publishDate;
        o.categoryId = categoryId;
        o.categoryName = categoryName;
        o.price = price;
        o.totalCopies = totalCopies;
        o.availableCopies = availableCopies;
        o.description = description;
        o.coverColor = coverColor;
        o.createdAt = createdAt;
        o.updatedAt = updatedAt;
        return o;
    }
}
