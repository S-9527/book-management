package com.example.library.domain.repository;

import com.example.library.domain.model.Book;
import com.example.library.domain.model.NameValue;
import com.example.library.domain.model.PageResult;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface BookRepository {

    PageResult<Book> search(String keyword, Long categoryId, boolean onlyAvailable, int page, int size);

    List<Book> findAvailable(int limit);

    Optional<Book> findById(Long id);

    boolean existsByIsbn(String isbn);

    boolean existsByIsbnExcludingId(String isbn, Long id);

    long countByCategoryId(Long categoryId);

    Book save(Book book);

    Book update(Book book);

    void deleteById(Long id);

    boolean decrementAvailableCopies(Long bookId, Instant updatedAt);

    void incrementAvailableCopies(Long bookId, Instant updatedAt);

    List<NameValue> countBooksByCategory();

    List<Book> findAllForStats();
}
