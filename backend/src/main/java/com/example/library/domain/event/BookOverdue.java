package com.example.library.domain.event;

import java.time.Instant;

/**
 * 领域事件：图书借阅已逾期。
 */
public record BookOverdue(
        Long recordId,
        Long bookId,
        String bookTitle,
        Long readerId,
        String readerName,
        String readerCardNo,
        long overdueDays,
        Instant occurredAt
) {
}
