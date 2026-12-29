package com.example.library.domain.repository;

import com.example.library.domain.model.Book;

import java.util.Optional;

/**
 * 图书聚合仓储：仅负责聚合的持久化与领域语义查询，读模型由 BookQueryPort 提供。
 */
public interface BookRepository {

    Optional<Book> findById(Long id);

    Optional<Book> findByIsbn(String isbn);

    /** 为借阅加悲观锁读取聚合，避免并发超借。 */
    Optional<Book> findByIdForUpdate(Long id);

    Book save(Book book);

    void deleteById(Long id);
}
