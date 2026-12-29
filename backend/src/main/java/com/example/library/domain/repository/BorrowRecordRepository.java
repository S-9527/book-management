package com.example.library.domain.repository;

import com.example.library.domain.model.BorrowRecord;

import java.util.List;
import java.util.Optional;

/**
 * 借阅记录聚合仓储。
 */
public interface BorrowRecordRepository {

    Optional<BorrowRecord> findById(Long id);

    List<BorrowRecord> findUnreturnedByReaderAndBook(Long readerId, Long bookId);

    BorrowRecord save(BorrowRecord record);

    void markOverdueNotified(Long recordId);
}
