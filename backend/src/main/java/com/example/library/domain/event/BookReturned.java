package com.example.library.domain.event;

import java.time.Instant;

/**
 * 领域事件：图书已归还。
 */
public record BookReturned(
        Long recordId,
        Long bookId,
        String bookTitle,
        Long readerId,
        String readerName,
        String readerCardNo,
        Instant occurredAt
) {
}
