package com.example.library.domain.repository;

import com.example.library.domain.model.BorrowRecord;
import com.example.library.domain.model.BorrowStatus;
import com.example.library.domain.model.PageResult;
import com.example.library.domain.model.TopBook;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface BorrowRecordRepository {

    PageResult<BorrowRecord> search(String keyword, BorrowStatus status, Long readerId, int page, int size);

    Optional<BorrowRecord> findById(Long id);

    List<BorrowRecord> findRecent(int limit);

    List<TopBook> findTopBorrowedBooks(int limit);

    List<BorrowRecord> findOverdueUnnotified(Instant now, int limit);

    long countByStatus(BorrowStatus status);

    long countByStatusAndDueBefore(BorrowStatus status, Instant dueBefore);

    long countByBookIdAndStatus(Long bookId, BorrowStatus status);

    boolean existsByReaderIdAndBookIdAndStatus(Long readerId, Long bookId, BorrowStatus status);

    long countByReaderIdAndStatus(Long readerId, BorrowStatus status);

    long countByBookId(Long bookId);

    long countByReaderId(Long readerId);

    BorrowRecord save(BorrowRecord record);

    void update(BorrowRecord record);

    void markOverdueNotified(Long recordId);
}
